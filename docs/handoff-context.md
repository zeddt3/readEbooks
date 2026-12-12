# Bàn giao dự án: Ứng dụng đọc ebook Android (tham khảo ReadEra)

> File này gom toàn bộ bối cảnh, **Specs** và **Plan** của dự án vào một chỗ, để một phiên Claude khác (máy khác hoặc tài khoản khác) tiếp tục triển khai mà không cần đọc lại cuộc trò chuyện gốc.
> Ngày tổng hợp: 12/12/2026. Ngôn ngữ trao đổi với chủ dự án: **tiếng Việt**.

## 0. Bối cảnh & hướng dẫn cho Claude nhận bàn giao

### 0.1 Chủ dự án muốn gì

- Xây một **ứng dụng đọc ebook cho Android**, lấy [ReadEra trên Google Play](https://play.google.com/store/apps/details?id=org.readera&hl=en) làm chuẩn tham chiếu (đọc nhiều định dạng, thư viện tự quét file trên máy, offline, không quảng cáo, không cần tài khoản). Không sao chép tên, logo hay giao diện của ReadEra.
- Code sẽ do **AI coding agent** (Claude Code hoặc tương tự) viết. Một kỹ sư Android đóng vai điều phối: chọn task, duyệt kế hoạch, review PR, chạy test trên máy thật.

### 0.2 Những gì đã làm trong cuộc trò chuyện trước

1. Liệt kê tính năng của ReadEra (bảng ở Phần 1, mục “Danh sách tính năng tham khảo từ ReadEra”).
2. Viết **Specs**: mỗi tính năng có mã (LIB-xx, FMT-xx, RDR-xx, DSP-xx, ANN-xx, NAV-xx, UTL-xx, SYN-xx, BAK-01, SET-01, NFR-xx), mức ưu tiên P0 (MVP) / P1 (bản 1.0) / P2 (sau 1.0) và tiêu chí chấp nhận.
3. Viết **Plan** triển khai: kiến trúc, module, lộ trình, task, kiểm thử, rủi ro, Definition of Done.
4. Chỉnh cả hai cho **AI agent triển khai**. Specs có thêm quy tắc cho agent, quyết định mặc định, hợp đồng code Kotlin, màn hình/route, 18 kịch bản kiểm thử AT-01..18 và fixtures. Plan có thêm quy trình làm việc với agent, CLAUDE.md mẫu, mẫu prompt và 49 task dạng bảng (phụ thuộc, module được sửa, cỡ, kiểm chứng).

### 0.3 Trạng thái hiện tại

- **Chưa có dòng code nào.** Việc đầu tiên là task **T0.1** (khởi tạo repo).
- Các **quyết định mặc định** (Phần 1 → “Quy tắc cho AI agent”) chưa được chủ dự án xác nhận chính thức. Hãy hỏi lại nhanh trước T0.1, nếu không có trả lời thì dùng mặc định:
  - Đóng mã nguồn → không nhúng thư viện GPL/AGPL; **DjVu hoãn** sang sau 1.0.
  - Chỉ dùng **SAF + MediaStore**, không xin `MANAGE_EXTERNAL_STORAGE`.
  - Bản 1.0 **miễn phí hoàn toàn**, không Billing.
  - Giao diện tiếng Việt + tiếng Anh; package `app.ebookreader`; minSdk 26 / targetSdk 36 / Java 17.
- **Số phiên bản thư viện chưa khoá.** T0.1 phải tra Maven Central / Google Maven để chọn bản stable mới nhất rồi khoá trong `gradle/libs.versions.toml`. Không viết API của Readium, Pdfium hay Room theo trí nhớ.

### 0.4 Cách dùng file này

1. Trong T0.1, tách file này thành:
   - `docs/specs.md` ← Phần 1
   - `docs/plan.md` ← Phần 2
   - `CLAUDE.md` (+ symlink `AGENTS.md`) ← khối mã trong mục “File hướng dẫn agent” của Phần 2
   - `docs/progress.md` (bảng: ID task · trạng thái · PR) và `docs/questions.md` (rỗng)
2. Làm theo đúng thứ tự task trong Plan. Mỗi task là một phiên làm việc mới và một PR, giao bằng “Mẫu prompt giao task”.
3. Spec thiếu hoặc mâu thuẫn thì ghi vào `docs/questions.md` và hỏi chủ dự án, không tự đoán.
4. Ba sơ đồ trong tài liệu gốc được thay bằng sơ đồ Mermaid tương đương.

### 0.5 Mục lục

- Phần 1 — Specs: tổng quan, quy tắc cho agent, tính năng tham khảo, spec từng nhóm, yêu cầu phi chức năng, mô hình dữ liệu, hợp đồng code, màn hình, kịch bản kiểm thử, fixtures, ngoài phạm vi & câu hỏi mở.
- Phần 2 — Plan: quy trình với agent, CLAUDE.md mẫu, mẫu prompt, kiến trúc & tech stack, module, lộ trình, task từng giai đoạn, kiểm thử, rủi ro, Definition of Done.

---
