package net.topvl.qrnmerge.qr

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.util.Base64
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import net.topvl.qrnmerge.util.BitmapLoader
import kotlin.math.max
import kotlin.math.roundToInt

sealed interface QrScanOutcome {
    data class Found(val value: String) : QrScanOutcome
    data object Cancelled : QrScanOutcome
    data object NotFound : QrScanOutcome
    /** Paste was tapped but the clipboard holds no image. */
    data object ClipboardEmpty : QrScanOutcome
    data class Error(val message: String) : QrScanOutcome
}

object QrScanner {
    private const val MAX_SIDE = 2048
    private const val MAX_PDF_PAGES = 5

    /** Google code scanner: camera UI provided by Play services, no CAMERA permission needed. */
    suspend fun scanWithCamera(context: Context): QrScanOutcome = try {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .enableAutoZoom()
            .build()
        val barcode = GmsBarcodeScanning.getClient(context, options).startScan().await()
        barcode.rawValue?.let { QrScanOutcome.Found(it) } ?: QrScanOutcome.NotFound
    } catch (e: kotlinx.coroutines.CancellationException) {
        // Task cancelled by the user (back pressed) surfaces as CancellationException.
        QrScanOutcome.Cancelled
    } catch (e: Exception) {
        if (e.message?.contains("cancel", ignoreCase = true) == true) QrScanOutcome.Cancelled
        else QrScanOutcome.Error(e.message ?: e.javaClass.simpleName)
    }

    /** Reads a QR code / barcode from an image or PDF picked from the gallery or the file manager. */
    suspend fun scanImage(context: Context, uri: Uri): QrScanOutcome = try {
        val mime = context.contentResolver.getType(uri).orEmpty()
        if (mime == "application/pdf" || uri.toString().endsWith(".pdf", ignoreCase = true)) {
            scanPdf(context, uri)
        } else {
            val bitmap = withContext(Dispatchers.IO) { BitmapLoader.decode(context, uri, MAX_SIDE) }
            if (bitmap != null) scanBitmap(bitmap)
            else detect(InputImage.fromFilePath(context, uri)) // let ML Kit try formats BitmapFactory can't read
        }
    } catch (e: Exception) {
        QrScanOutcome.Error(e.message ?: e.javaClass.simpleName)
    }

    /**
     * Reads the image currently on the clipboard ("Copy image" in a browser, chat app, gallery or
     * screenshot editor). Must be called while the app is in the foreground, e.g. from a button tap.
     */
    suspend fun scanClipboard(context: Context): QrScanOutcome = try {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        val clip = clipboard?.primaryClip
        var outcome: QrScanOutcome = QrScanOutcome.ClipboardEmpty
        if (clip != null) {
            for (i in 0 until clip.itemCount) {
                val item = clip.getItemAt(i)
                val uri = item.uri
                val result = when {
                    uri != null -> {
                        val type = context.contentResolver.getType(uri)
                        // Skip non-image clips (contacts, text files…); unknown types are still tried.
                        if (type == null || type.startsWith("image/") || type == "application/pdf") scanImage(context, uri) else null
                    }
                    else -> {
                        val text = item.text?.toString() ?: item.htmlText
                        val payload = text?.let { ClipboardImage.base64Payload(it) }
                        if (payload != null) decodeBase64Image(payload)?.let { scanBitmap(it) } else null
                    }
                } ?: continue
                outcome = result
                if (result is QrScanOutcome.Found) break
            }
        }
        outcome
    } catch (e: SecurityException) {
        // Clipboard URI we are not allowed to read (source app revoked access).
        QrScanOutcome.Error(e.message ?: e.javaClass.simpleName)
    } catch (e: Exception) {
        QrScanOutcome.Error(e.message ?: e.javaClass.simpleName)
    }

    private suspend fun decodeBase64Image(payload: String): Bitmap? = withContext(Dispatchers.Default) {
        runCatching {
            val bytes = Base64.decode(payload, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { BitmapLoader.scaleDown(it, MAX_SIDE) }
        }.getOrNull()
    }

    private suspend fun scanPdf(context: Context, uri: Uri): QrScanOutcome = withContext(Dispatchers.IO) {
        val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return@withContext QrScanOutcome.NotFound
        val renderer = try {
            PdfRenderer(pfd)
        } catch (e: Exception) {
            pfd.close()
            throw e
        }
        renderer.use {
            for (index in 0 until minOf(renderer.pageCount, MAX_PDF_PAGES)) {
                val bitmap = renderer.openPage(index).use { page ->
                    val scale = MAX_SIDE.toFloat() / max(page.width, page.height)
                    val w = (page.width * scale).roundToInt().coerceAtLeast(1)
                    val h = (page.height * scale).roundToInt().coerceAtLeast(1)
                    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                        it.eraseColor(Color.WHITE)
                        page.render(it, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                }
                val result = scanBitmap(bitmap)
                if (result !is QrScanOutcome.NotFound) return@withContext result
            }
        }
        QrScanOutcome.NotFound
    }

    /** Detects on the bitmap; if nothing is found, retries with inverted colours (light-on-dark codes). */
    private suspend fun scanBitmap(bitmap: Bitmap): QrScanOutcome {
        val first = detect(InputImage.fromBitmap(bitmap, 0))
        if (first !is QrScanOutcome.NotFound) return first
        val inverted = withContext(Dispatchers.Default) { invert(bitmap) }
        return detect(InputImage.fromBitmap(inverted, 0))
    }

    private suspend fun detect(image: InputImage): QrScanOutcome {
        val client = BarcodeScanning.getClient()
        return try {
            val codes = client.process(image).await()
            codes.firstNotNullOfOrNull { it.rawValue }?.let { QrScanOutcome.Found(it) } ?: QrScanOutcome.NotFound
        } finally {
            client.close()
        }
    }

    private fun invert(src: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val matrix = ColorMatrix(
            floatArrayOf(
                -1f, 0f, 0f, 0f, 255f,
                0f, -1f, 0f, 0f, 255f,
                0f, 0f, -1f, 0f, 255f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        Canvas(out).drawBitmap(src, 0f, 0f, Paint().apply { colorFilter = ColorMatrixColorFilter(matrix) })
        return out
    }
}

/** Pure helpers for clipboard content (unit tested). */
object ClipboardImage {
    private val DATA_URI = Regex("""data:image/[a-zA-Z0-9.+-]+;base64,([A-Za-z0-9+/=_\-\s]+)""")

    /**
     * Returns the base64 payload of an inline `data:image/...;base64,...` image found in [text]
     * (plain text or the `src` of an `<img>` in copied HTML), or null when there is none.
     */
    fun base64Payload(text: String): String? =
        DATA_URI.find(text)?.groupValues?.get(1)?.filterNot { it.isWhitespace() }?.takeIf { it.length >= 16 }
}
