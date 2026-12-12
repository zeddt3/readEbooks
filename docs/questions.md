# Câu hỏi mở cho chủ dự án

Ghi câu hỏi khi spec thiếu hoặc mâu thuẫn: mã spec/task, câu hỏi, phương án đề xuất. Chủ dự án trả lời ngay bên dưới, rồi chuyển câu đã trả lời xuống mục "Đã trả lời".

## Đang mở

- **T0.1 · Thương hiệu:** tên hiển thị của app? Đang dùng tạm "readEbooks" (`app/src/main/res/values/strings.xml`, `app_name`). Icon chưa có.
- **T0.5 · Hợp đồng code — kiểu chưa định nghĩa (cần chốt ở cổng "Hợp đồng chốt"):** spec dùng `Annotation`, `BookSummary`, `LibraryQuery`, `ScanReport` mà không định nghĩa. Agent đã tạo bản tối thiểu, đề xuất giữ:
  - `Annotation` (`:core:model`): đúng các trường bảng `annotation` (uuid, bookId, type, startLocator, endLocator?, text?, contextBefore?, contextAfter?, color?, note?, createdAt, updatedAt, deleted); thời gian là epoch millis (`Long`). Tên trùng `kotlin.Annotation` — giữ theo spec, file khác cần import tường minh.
  - `AnnotationType { BOOKMARK, HIGHLIGHT, NOTE }` theo bảng dữ liệu.
  - `AnnotationColor { YELLOW, GREEN, BLUE, PINK, ORANGE, UNDERLINE }` (ANN-03: 5 màu cố định + gạch chân, lưu theo tên để màu ARGB theo theme). Tên 5 màu là tạm, chủ dự án chọn lại nếu muốn.
  - ANN-01 nói bookmark lưu "chương" và "tiêu đề do người dùng đặt" nhưng bảng `annotation` không có cột này → chưa thêm vào `Annotation`. Đề xuất: thêm `title: String?` (và có thể `chapterTitle: String?`) vào cả bảng (T0.4) lẫn model, hoặc dùng `note` làm tiêu đề bookmark.
  - `BookSummary` (`:core:model`): id, fingerprint, title, authors, format, coverPath?, status, favorite, progression? (0–1), series?, seriesIndex?, addedAt, lastOpenedAt?, sizeBytes, unreadable (LIB-01 "gắn nhãn lỗi").
  - `ScanReport` (`:core:model`): added, updated, missing, errors, duration (`kotlin.time.Duration`).
  - `LibraryQuery` (`:domain`): searchText, sort (`LibrarySort`: RECENTLY_OPENED, RECENTLY_ADDED, TITLE, AUTHOR, SIZE — LIB-06), status?, favoritesOnly, group? (`BookGroup(kind, key)`, `BookGroupKind`: AUTHOR, SERIES, COLLECTION, FOLDER — khớp route `BookList(kind, key)`). Không có trường "tab": tab Đang đọc = `status = READING`, Tất cả = mặc định, Tải về = `group = FOLDER/Download`; các tab nhóm (Tác giả, Bộ sách, Bộ sưu tập, Thư mục) liệt kê nhóm chứ không phải sách, nên cần một API riêng (ví dụ `observeGroups(kind)`) — hợp đồng hiện chưa có. Chiều sắp xếp (tăng/giảm) cho TITLE/AUTHOR/SIZE chưa được spec nêu.
- **T0.5 · LIB-05 Fingerprint:** spec ghi "40 ký tự hex"; agent thêm kiểm tra trong `init` và chỉ chấp nhận chữ **thường** (để hai chuỗi của cùng một digest luôn bằng nhau). T0.7 phải xuất hex chữ thường. Xác nhận?
- **T0.5 · LIB-03 "Muốn đọc":** LIB-03 liệt kê "Muốn đọc / Đang đọc / Đã đọc / Yêu thích" nhưng `ReadingStatus` chỉ có UNREAD/READING/FINISHED. Agent giữ đúng hợp đồng; "Muốn đọc" có phải là UNREAD không, hay cần thêm trạng thái/cờ?
- **T0.7 · LIB-05 Fingerprint — thứ tự byte và ngưỡng 128 KiB:** mục LIB-05 ghi "64 KB đầu + 64 KB cuối + kích thước file", còn đoạn "Fingerprint (LIB-05)" trong Hợp đồng code ghi "kích thước (8 byte, big-endian) + 64 KiB đầu + 64 KiB cuối". Agent theo đoạn Hợp đồng code (chính xác hơn): kích thước trước, KiB (1024). Ngưỡng: đọc đúng chữ "nhỏ hơn 128 KiB" → `size < 131072` băm cả file; file đúng 128 KiB đi nhánh hai đoạn, nhưng hai đoạn 64 KiB không chồng lấn nên chính là cả file — kết quả như nhau, không có mơ hồ thực tế. File 0 byte = SHA-1 của 8 byte kích thước. Vector vàng (file 300 KiB, byte `(i*31+7) and 0xFF`): `bc74dc1150646c15b2bfa71752c041b9d838d362`. Xác nhận trước khi có dữ liệu người dùng?

## Đã trả lời

- **12/12/2026 · Quyết định mặc định:** giữ mặc định: đóng mã, không GPL/AGPL, hoãn DjVu; chỉ SAF + MediaStore; miễn phí hoàn toàn, không Billing; giao diện vi + en.
- **12/12/2026 · Package / applicationId:** `ze.ebooks.reader.zddt3`.
