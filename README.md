# Scan2PDF

> Formerly / Tên cũ: QRnMerge

**[English](#english) · [Tiếng Việt](#tiếng-việt)**

📥 **Download / Tải APK:** [Scan2PDF.apk](https://github.com/aiplus4m-cmd/QRnMerge-App/releases/latest/download/Scan2PDF.apk) · [All releases / Mọi phiên bản](../../releases)

---

## English

**Scan documents · Scan QR codes · Merge PDFs** – NhảmStudio's *MyScanner* and *PDF Merger* combined into one lightweight Android app.

| Tab | Features |
|-----|----------|
| **Scan** (default) | Document scanning with Google ML Kit Document Scanner (automatic edge detection, perspective **flattening**). Filters *Vivid colour / Grey / Black & white / Original* remove shadows, whiten the paper and **sharpen text** (Sharpness and Contrast are remembered). The **Scan more** button always sits in the bottom bar; new scans appear at the top. **Tick pages** → *Save* → choose **JPG images** (`Pictures/Scan2PDF`) or **one PDF file** (`Download/Scan2PDF`); saved pages get a *JPG/PDF* badge and are unticked to avoid duplicates. Rotating / reordering / deleting pages persists across app restarts. |
| **QR** (small tile, top right of the Scan tab) | Read QR codes and barcodes from **4 sources**: 📷 **Camera** (Google code scanner, no camera permission needed) · 🖼️ **Gallery** (photo picker) · 📁 **File** (any image *or PDF* from the file manager, Downloads, Drive… – the first 5 PDF pages are checked) · 📋 **Paste** an image copied to the clipboard (long-press an image → *Copy image* in a browser, chat app, gallery, screenshot editor…; inline `data:image` images in copied HTML also work). Light-on-dark (inverted) codes are detected too. Results are recognised as link / Wi‑Fi / email / phone / SMS / location / text with a one-tap action, plus copy, share and a recent-scans history. Includes a promo for the free QR generator https://topvl.net/qr |
| **Merge PDF** | Pick several images and/or PDFs, drag ≡ to reorder, set a name, choose the page size (A4 / fit image) → merge into one PDF saved to **`Download/Scan2PDF`**, then Open / Share / Save elsewhere. Also accepts files *Shared* from other apps. |
| **About** | Logo, Dev: NhảmStudio, Web: https://topvl.net |

### Download
- Latest build: **[Scan2PDF.apk](https://github.com/aiplus4m-cmd/QRnMerge-App/releases/latest/download/Scan2PDF.apk)** (Android 7.0+, installs over older QRnMerge/Scan2PDF versions).
- Every push to `main` makes GitHub Actions build + test, then publish the APK under **[Releases](../../releases)**.
- HTML section introducing the app for the website: [`docs/website/scan2pdf-section.html`](docs/website/scan2pdf-section.html).

### Technical
- Kotlin + Jetpack Compose (Material 3), minSdk 24 (Android 7.0), targetSdk 35.
- Scanning/QR use Google Play services (models downloaded on demand → small APK, no Camera permission).
- QR from images: ML Kit barcode scanning on the decoded bitmap (EXIF-rotated, max 2048 px), retried with inverted colours; PDFs are rendered page by page with `PdfRenderer`; the clipboard is read only when you tap *Paste*.
- PDF merging with PdfBox-Android: PDF pages are **copied intact** (not rasterised), images are embedded as JPEG.
- Files are saved via MediaStore (Android 10+) or the public folders + write permission (Android 9 and older).
- Scan filters in pure Kotlin (`ImageEnhancer`): paper background estimate (max-pool + blur) → divide by background to remove shadows → levels → unsharp mask → (B&W) adaptive threshold via an integral image.

### Testing
- `./gradlew testDebugUnitTest` – unit tests for the image filter, QR content parsing, clipboard image parsing and file names.
- `./gradlew connectedDebugAndroidTest` – on-device tests: merging PDFs + images in the right order, checking that the PDF **saved on the device** (Download/Scan2PDF) reads back with the right page count/size, duplicate names, password-protected PDFs, corrupt files, 12 × 12 MP images, JPEG saving, the QR sheet's camera / gallery / file / paste buttons, and an end-to-end UI test pressing Merge.
- CI runs on Android 9 (API 28, legacy storage) and Android 14 (API 34, MediaStore) emulators, then installs the signed release APK and opens every tab.

### APK signing
Release APKs are signed with the keystore in `app/signing/` so updates install over previous versions. To use your own keystore, add the secrets
`RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` to the repo (Settings → Secrets → Actions).

---

## Tiếng Việt

**Scan tài liệu · Quét QR · Gộp PDF** – gộp 2 app *MyScanner* và *PDF Merger* của NhảmStudio thành 1 app Android gọn nhẹ.

| Tab | Chức năng |
|-----|-----------|
| **Scan** (mặc định) | Scan tài liệu bằng Google ML Kit Document Scanner (tự nhận viền, **làm phẳng** phối cảnh). Bộ lọc *Màu sắc nét / Xám / Đen trắng / Gốc* khử bóng, làm trắng giấy, **làm nét chữ** (Độ nét, Tương phản – được ghi nhớ). Nút **Scan thêm** luôn nằm ở thanh dưới; trang mới scan hiện lên đầu. **Tích chọn trang** → *Lưu* → chọn **Ảnh JPG** (`Pictures/Scan2PDF`) hoặc **1 file PDF** (`Download/Scan2PDF`); trang đã lưu được gắn nhãn *JPG/PDF* và bỏ chọn để tránh lưu trùng. Xoay / sắp xếp / xoá trang được lưu lại kể cả khi tắt app. |
| **QR** (ô nhỏ góc phải tab Scan) | Đọc mã QR / mã vạch từ **4 nguồn**: 📷 **Camera** (trình quét của Google, không cần quyền Camera) · 🖼️ **Thư viện** (chọn ảnh) · 📁 **Tệp** (ảnh bất kỳ *hoặc file PDF* từ trình quản lý tệp, Download, Drive… – kiểm tra 5 trang PDF đầu) · 📋 **Dán** ảnh đã sao chép vào bộ nhớ tạm (nhấn giữ ảnh → *Sao chép ảnh* trong trình duyệt, Zalo/Messenger, thư viện, trình sửa ảnh chụp màn hình…; ảnh `data:image` trong HTML đã sao chép cũng đọc được). Đọc được cả mã in màu sáng trên nền tối. Kết quả được nhận dạng là liên kết / Wi‑Fi / email / số điện thoại / SMS / vị trí / văn bản kèm nút thao tác nhanh, chép, chia sẻ và lịch sử quét gần đây. Kèm quảng cáo công cụ tạo QR miễn phí https://topvl.net/qr |
| **Gộp PDF** | Chọn nhiều ảnh và/hoặc PDF, kéo ≡ để sắp xếp, đặt tên, chọn khổ trang (A4 / theo ảnh) → gộp thành 1 PDF lưu vào **`Download/Scan2PDF`**, sau đó Mở / Chia sẻ / Lưu vào vị trí khác. Nhận cả file được *Chia sẻ* từ app khác. |
| **Giới thiệu** | Logo, Dev: NhảmStudio, Web: https://topvl.net |

### Tải APK
- Bản mới nhất: **[Scan2PDF.apk](https://github.com/aiplus4m-cmd/QRnMerge-App/releases/latest/download/Scan2PDF.apk)** (Android 7.0+, cài đè được lên bản QRnMerge/Scan2PDF cũ).
- Mỗi lần push lên `main`, GitHub Actions build + test rồi đăng APK vào mục **[Releases](../../releases)**.
- Đoạn HTML giới thiệu app cho website: [`docs/website/scan2pdf-section.html`](docs/website/scan2pdf-section.html).

### Kỹ thuật
- Kotlin + Jetpack Compose (Material 3), minSdk 24 (Android 7.0), targetSdk 35.
- Scan/QR dùng Google Play services (model tải theo nhu cầu → APK nhỏ, không cần quyền Camera).
- Quét QR từ ảnh: ML Kit barcode scanning trên bitmap đã giải mã (xoay theo EXIF, tối đa 2048 px), thử lại với màu đảo ngược; PDF được render từng trang bằng `PdfRenderer`; bộ nhớ tạm chỉ được đọc khi bạn bấm *Dán*.
- Gộp PDF bằng PdfBox-Android: trang PDF được **copy nguyên vẹn** (không raster hoá), ảnh được nhúng JPEG.
- Lưu file qua MediaStore (Android 10+) hoặc thư mục công khai + quyền ghi (Android 9 trở xuống).
- Bộ lọc scan viết thuần Kotlin (`ImageEnhancer`): ước lượng nền giấy (max-pool + blur) → chia nền để khử bóng → levels → unsharp mask → (Đen trắng) ngưỡng thích nghi bằng integral image.

### Kiểm thử
- `./gradlew testDebugUnitTest` – unit test bộ lọc ảnh, phân tích nội dung QR, đọc ảnh từ bộ nhớ tạm, tên file.
- `./gradlew connectedDebugAndroidTest` – test trên thiết bị: gộp PDF+ảnh theo đúng thứ tự, kiểm tra file PDF **đã lưu trên máy** (Download/Scan2PDF) đọc lại được, đúng số trang/khổ trang, trùng tên, PDF có mật khẩu, file hỏng, 12 ảnh 12MP, lưu ảnh JPEG, các nút Camera / Thư viện / Tệp / Dán của bảng QR, và test UI end-to-end bấm nút Gộp.
- CI chạy trên emulator Android 9 (API 28, lưu kiểu cũ) và Android 14 (API 34, MediaStore), rồi cài APK release đã ký + mở thử từng tab.

### Ký APK
APK release được ký bằng keystore trong `app/signing/` để các bản cập nhật cài đè được. Muốn dùng keystore riêng, thêm các secret
`RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` vào repo (Settings → Secrets → Actions).

---

© 2026 NhảmStudio – https://topvl.net
