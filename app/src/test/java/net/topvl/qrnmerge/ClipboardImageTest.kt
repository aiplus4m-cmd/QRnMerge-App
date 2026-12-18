package net.topvl.qrnmerge

import net.topvl.qrnmerge.qr.ClipboardImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClipboardImageTest {
    private val png = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg=="

    @Test fun plainDataUri() {
        assertEquals(png, ClipboardImage.base64Payload("data:image/png;base64,$png"))
    }

    @Test fun dataUriInsideCopiedHtml() {
        val html = """<meta charset="utf-8"><img src="data:image/jpeg;base64,$png" alt="qr">"""
        assertEquals(png, ClipboardImage.base64Payload(html))
    }

    @Test fun lineBreaksInPayloadAreRemoved() {
        val wrapped = png.chunked(20).joinToString("\n")
        assertEquals(png, ClipboardImage.base64Payload("data:image/png;base64,$wrapped"))
    }

    @Test fun ordinaryTextIsNotAnImage() {
        assertNull(ClipboardImage.base64Payload("https://topvl.net/qr"))
        assertNull(ClipboardImage.base64Payload("data:text/plain;base64,SGVsbG8gd29ybGQgZnJvbSBTY2FuMlBERg=="))
        assertNull(ClipboardImage.base64Payload(""))
    }
}
