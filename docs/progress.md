# Tiến độ task

Trạng thái: `todo` · `in progress` · `in review` · `done` · `blocked`. Cập nhật trong chính PR của task (xem docs/plan.md).

| ID | Việc | Trạng thái | PR |
| --- | --- | --- | --- |
| T0.1 | Khởi tạo repo: version catalog (tra Maven Central, chọn bản stable mới | in review | |
| T0.2 | CI GitHub Actions: spotless, detekt, lint, unit test, build AAB, cache | todo | |
| T0.3 | Design system Material 3 (sáng/tối), khung 9 route với màn hình placeh | in review | task/T0.3-design-system-routes |
| T0.2 | CI GitHub Actions: spotless, detekt, lint, unit test, build AAB, cache | in progress | task/T0.2-ci (WIP, unverified) |
| T0.3 | Design system Material 3 (sáng/tối), khung 9 route với màn hình placeh | todo | |
| T0.4 | Room schema v1 đúng Mô hình dữ liệu, DAO, FTS, export schema JSON | todo | |
| T0.5 | Tạo đúng chữ ký Hợp đồng code + bản fake trong `:core:testing` | todo | |
| T0.6 | Script sinh fixtures + task Gradle `generateFixtures` | todo | |
| T0.7 | Hàm fingerprint theo thuật toán cố định | todo | |
| T0.8 | Crash reporting opt-in, StrictMode, LeakCanary (debug) | in review | task/T0.8-diagnostics (stacked on T0.3) |
| T1.1 | Onboarding: chọn thư mục sách qua SAF, giữ persisted URI permission, x | todo | |
| T1.2 | Scanner SAF + MediaStore, lọc định dạng, quét incremental theo mtime,  | todo | |
| T1.3 | `LibraryRepository` + màn hình Thư viện: lưới/danh sách, tab Đang đọc  | todo | |
| T1.4 | Trạng thái đọc và Yêu thích | todo | |
| T1.5 | Tìm kiếm FTS trong thư viện | todo | |
| T1.6 | Engine EPUB (Readium) + màn hình Trình đọc tối thiểu: mở sách, lật tra | todo | |
| T1.7 | Engine PDF phần 1: Pdfium, `readMetadata`, mục lục, bìa, render một tr | todo | |
| T1.8 | Engine PDF phần 2: navigator render tile, zoom, chế độ trang/cuộn, giả | todo | |
| T1.9 | Bộ chuyển TXT → EPUB nội bộ: nhận encoding, tách chương, cache theo fi | todo | |
| T1.10 | Metadata và ảnh bìa trong thư viện: gọi `readMetadata` / `cover` khi q | todo | |
| T1.11 | Tiến độ đọc: lưu Locator (debounce 1 giây), khôi phục, đặt READING khi | todo | |
| T1.12 | Panel hiển thị: chủ đề, font, cỡ chữ, giãn dòng, lề, độ sáng, hướng mà | todo | |
| T1.13 | Mục lục, lịch sử trang, thanh tiến độ, chân trang thông tin | todo | |
| T1.14 | Tìm trong sách (EPUB/TXT qua Readium, PDF qua lớp text Pdfium), tuỳ ch | todo | |
| T1.15 | Bookmark | todo | |
| T1.16 | Chọn văn bản, trích dẫn, ghi chú, chia sẻ, Hoàn tác; neo lại bằng ngữ  | todo | |
| T1.17 | Mở file từ app khác: intent-filter, nhập `content://` vào thư viện | todo | |
| T1.18 | Màn hình Cài đặt cơ bản | todo | |
| T1.19 | Cổng Alpha (người + agent): chạy AT-01..18 trên emulator và máy thật,  | todo | |
| T2.1 | FB2 → EPUB nội bộ: metadata, footnote, ảnh base64 | todo | |
| T2.2 | Build libmobi bằng NDK/CMake cho 4 ABI, JNI wrapper tối thiểu | todo | |
| T2.3 | MOBI/AZW3 → EPUB nội bộ; báo `DrmProtected` khi có DRM | todo | |
| T2.4 | DOCX → EPUB nội bộ: heading, bảng, ảnh, danh sách, footnote; mục lục t | todo | |
| T2.5 | ODT → EPUB nội bộ (dùng lại khung của T2.4) | todo | |
| T2.6 | Đọc sách trong ZIP qua stream (`BookSource.ZipEntry`), chống zip-slip | todo | |
| T2.7 | Popup footnote trong Trình đọc | todo | |
| T2.8 | Cắt lề PDF tự động và thủ công | todo | |
| T2.9 | Golden test trên corpus thực tế + fuzz parser (Jazzer, libFuzzer) | todo | |
| T2.10 | DjVu qua DjVuLibre — chỉ làm khi chủ dự án chọn mở mã GPL (mặc định: h | todo | |
| T3.1 | Nhóm Tác giả, Bộ sách; sửa metadata tay | todo | |
| T3.2 | Bộ sưu tập (quan hệ n–n) | todo | |
| T3.3 | Giao diện bản sao, ẩn sách, thùng rác 30 ngày | todo | |
| T3.4 | 5 màu trích dẫn, trung tâm chú thích toàn app, xuất Markdown/TXT | todo | |
| T3.5 | TTS phần 1: đọc từ vị trí hiện tại, tô sáng câu, tự lật trang, tốc độ  | todo | |
| T3.6 | TTS phần 2: foreground service `mediaPlayback`, MediaSession, hẹn giờ, | todo | |
| T3.7 | Từ điển / dịch qua `ACTION_PROCESS_TEXT`, `ACTION_TRANSLATE` | todo | |
| T3.8 | Gạch nối từ, độ đậm font | todo | |
| T3.9 | Hai trang song song khi xoay ngang / máy tính bảng | todo | |
| T3.10 | Sao lưu / nhập `.bak` (gộp, không ghi đè), tự sao lưu hằng tuần | todo | |
| T3.11 | Bản địa hoá vi/en, TalkBack, layout tablet và máy gập | todo | |
| T3.12 | Baseline Profiles, tối ưu bộ nhớ; người đo NFR-01..07 trên máy thật | todo | |
| T3.13 | Beta và phát hành (người): store listing, Data safety, chính sách quyề | todo | |
