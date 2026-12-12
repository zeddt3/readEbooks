# Câu hỏi mở cho chủ dự án

Ghi câu hỏi khi spec thiếu hoặc mâu thuẫn: mã spec/task, câu hỏi, phương án đề xuất. Chủ dự án trả lời ngay bên dưới, rồi chuyển câu đã trả lời xuống mục "Đã trả lời".

## Đang mở

- **T0.1 · Thương hiệu:** tên hiển thị của app? Đang dùng tạm "readEbooks" (`app/src/main/res/values/strings.xml`, `app_name`). Icon chưa có.
- **T0.8 · Backend crash reporting cho bản release (NFR-05, NFR-08):** tech stack chưa có SDK crash nào, nên T0.8 chỉ làm "seam" opt-in: interface `CrashReporter`, mặc định TẮT; khi bật thì chỉ ghi báo cáo crash cuối cùng (ẩn danh: loại exception, stack, phiên bản app, SDK int; bỏ message vì có thể chứa đường dẫn/tên sách) vào bộ nhớ riêng của app, không gửi mạng. Chủ dự án muốn backend nào cho release? (a) chỉ local như hiện tại (không đo được crash-free ≥ 99,5%); (b) Firebase Crashlytics (cần Google services/`google-services.json`, gửi dữ liệu lên Google); (c) ACRA gửi lên server riêng của chủ dự án; (d) dựa vào Play Console vitals (không cần SDK, crash/ANR ẩn danh có sẵn). Đề xuất: (d) + giữ (a), chỉ thêm SDK khi thật cần. Thêm SDK nào cũng cần duyệt vào bảng tech stack. Ghi chú: cờ opt-in đang ở SharedPreferences trong `:app`; T1.18 (Settings) cần chuyển sang DataStore (`:core:datastore`) và hiển thị nút bật/tắt.

## Đã trả lời

- **12/12/2026 · Quyết định mặc định:** giữ mặc định: đóng mã, không GPL/AGPL, hoãn DjVu; chỉ SAF + MediaStore; miễn phí hoàn toàn, không Billing; giao diện vi + en.
- **12/12/2026 · Package / applicationId:** `ze.ebooks.reader.zddt3`.
