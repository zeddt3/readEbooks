# readEbooks

Ứng dụng đọc ebook offline cho Android: đọc EPUB, PDF, TXT, FB2, MOBI, AZW3, DOCX, ODT…, tự quét thư viện sách trên máy, không quảng cáo, không cần tài khoản.

## Tài liệu

- [docs/specs.md](docs/specs.md): yêu cầu, hợp đồng code, kịch bản kiểm thử chấp nhận.
- [docs/plan.md](docs/plan.md): kiến trúc, module, lộ trình và danh sách task.
- [docs/progress.md](docs/progress.md): trạng thái từng task.
- [docs/questions.md](docs/questions.md): câu hỏi mở cho chủ dự án.
- [CLAUDE.md](CLAUDE.md) (= `AGENTS.md`): hướng dẫn cho AI coding agent.

## Build

Yêu cầu: JDK 17+ (có thể dùng JBR đi kèm Android Studio), Android SDK với platform `android-37.1`.

```bash
./gradlew assembleDebug                                   # build app
./gradlew testDebugUnitTest # unit test mọi module
```
