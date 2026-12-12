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
- **T0.6 · AT-16 và `tiny.epub`:** bảng fixtures gán `tiny.epub` (3 chương, mục lục 2 cấp → 6 mục) cho AT-16, nhưng AT-16 nói "nhảy tới chương 5". Đề xuất: AT-16 hiểu là "mục thứ 5 trong mục lục" (2.1. Cuốn sổ tay) hoặc dùng `large-5mb.epub` (nhiều chương). Cần chốt trước T-task hiện thực AT-16.
- **T0.6 · Vị trí fixtures cho instrumented test:** fixtures nhỏ chỉ commit một lần trong `core/testing/src/main/resources/fixtures/`; bản assets (`fixtures/<tên>`) được task Gradle `copyFixtureAssets` sinh lúc build, nên không có thư mục `src/main/assets/fixtures/` trong git (tránh lưu hai lần). Fixtures lớn (`fixtures/generated/`) không đóng gói vào AAR; test đọc từ đĩa và tự bỏ qua nếu thiếu. Xác nhận cách này thay cho đường dẫn assets ghi trong spec?

## Đã trả lời

- **12/12/2026 · Quyết định mặc định:** giữ mặc định: đóng mã, không GPL/AGPL, hoãn DjVu; chỉ SAF + MediaStore; miễn phí hoàn toàn, không Billing; giao diện vi + en.
- **12/12/2026 · Package / applicationId:** `ze.ebooks.reader.zddt3`.
