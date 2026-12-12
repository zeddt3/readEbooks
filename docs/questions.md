# Câu hỏi mở cho chủ dự án

Ghi câu hỏi khi spec thiếu hoặc mâu thuẫn: mã spec/task, câu hỏi, phương án đề xuất. Chủ dự án trả lời ngay bên dưới, rồi chuyển câu đã trả lời xuống mục "Đã trả lời".

## Đang mở

- **T0.4 · Mô hình dữ liệu — bảng nào là "dữ liệu người dùng"** (cần `uuid`, `updatedAt`, `deleted`): agent đã chọn `book`, `collection`, `book_collection`, `reading_progress`, `annotation`, `book_settings`. Không có ba cột này: `book_file` (trạng thái máy, quét lại được), `author`, `series` (danh mục suy ra từ metadata; sửa tay đi qua `book`), `page_history` (lịch sử điều hướng cục bộ trên máy, không đồng bộ), `book_fts`/`annotation_fts` (chỉ mục), `sync_change` (chính là nhật ký). Đề xuất: giữ như vậy; nếu muốn đồng bộ lịch sử trang hay tác giả sửa tay thì thêm cột ở migration sau.
- **T0.4 · Cột ngoài bảng spec:** đã thêm `book_file.fileName` (tên hiển thị; URI SAF không có path, LIB-06 cần tìm theo tên file), `book_author.position` (giữ thứ tự tác giả), `annotation.chapter` và `annotation.title` (ANN-01 yêu cầu lưu chương và tiêu đề bookmark), `annotation.id` (rowid cho `annotation_fts` content-synced; định danh ổn định vẫn là `uuid`). `book.uuid/updatedAt/deleted` theo quy tắc trên. Đề xuất: chấp nhận; bổ sung vào bảng "Mô hình dữ liệu".
- **T0.4 · ANN-03 gạch chân:** "5 màu cố định + gạch chân" chưa có cột riêng. `annotation.color` là ARGB `Int?`. Đề xuất: T3.4 thêm cột `style` (HIGHLIGHT/UNDERLINE) bằng migration, hoặc chủ dự án chốt cách mã hoá khác.
- **T0.4 · `book_fts`:** FTS4 độc lập (không content-synced) vì tác giả và tên file nằm ở bảng khác; `rowid` = `book.id`, cột `title`, `authors`, `fileNames`, do DAO (`BookDao`, `BookFileDao`) dựng lại trong cùng transaction mỗi khi tiêu đề/tác giả/file thay đổi. Ghi trực tiếp vào bảng `book`/`book_author`/`book_file` bằng SQL ngoài DAO sẽ làm chỉ mục lệch. `annotation_fts` content-synced với `annotation` (trigger của Room). Tokenizer `unicode61`: không phân biệt hoa thường Unicode ("NGƯỜI" khớp "người"), nhưng KHÔNG bỏ được dấu tiếng Việt nhiều tầng ("nguoi" không khớp "người"; `remove_diacritics=2` cần SQLite 3.27, minSdk 26 chỉ có 3.18). Đề xuất: chấp nhận cho LIB-06; nếu muốn tìm không dấu trong thư viện thì T1.5 thêm cột đã bỏ dấu (tính bằng Kotlin) vào `book_fts` qua migration.
- **T0.4 · `book_file` không có ràng buộc unique theo vị trí:** `archiveEntry` nullable nên unique(`uri`, `archiveEntry`) không chặn được trùng với file thường (NULL khác NULL trong SQLite). Hiện chỉ có index thường trên `uri`; scanner (T1.2) tra `findByLocation` trước khi chèn. Đề xuất: chấp nhận, hoặc đổi `archiveEntry` thành `''` mặc định để thêm unique ở migration sau.
- **T0.1 · Thương hiệu:** tên hiển thị của app? Đang dùng tạm "readEbooks" (`app/src/main/res/values/strings.xml`, `app_name`). Icon chưa có.

## Đã trả lời

- **12/12/2026 · Quyết định mặc định:** giữ mặc định: đóng mã, không GPL/AGPL, hoãn DjVu; chỉ SAF + MediaStore; miễn phí hoàn toàn, không Billing; giao diện vi + en.
- **12/12/2026 · Package / applicationId:** `ze.ebooks.reader.zddt3`.
