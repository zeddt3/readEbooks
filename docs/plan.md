# Phần 2 — Plan triển khai

## Quy trình làm việc với AI agent

Plan này viết cho mô hình một kỹ sư Android điều phối AI coding agent (ví dụ Claude Code): người chọn task, duyệt kế hoạch và review PR; agent lập kế hoạch, viết test, viết code và mở PR.

```mermaid
flowchart LR
    A["Chọn task<br/>(người; phụ thuộc đã merge)"] --> B["Lập kế hoạch<br/>(agent đọc spec)"]
    B --> C{"Duyệt kế hoạch?<br/>(người)"}
    C -- "sửa kế hoạch" --> B
    C -- "đạt" --> D["Viết test AT<br/>chạy thấy đỏ"]
    D --> E["Viết code<br/>tới khi test xanh"]
    E --> F["Mở PR<br/>CI chạy kiểm chứng"]
    F --> G{"Review đạt?<br/>(người)"}
    G -- "yêu cầu sửa" --> E
    G -- "đạt" --> H["Merge<br/>cập nhật progress.md"]
```

Hai cổng do người nắm giữ — duyệt kế hoạch trước khi code và review PR — là nơi bắt lỗi hiểu sai spec rẻ nhất; test AT được viết trước code nên agent không thể “xanh” mà sai yêu cầu.

**Chuẩn bị một lần**

1. Xuất Specs và Plan ra Markdown, đặt vào `docs/specs.md`, `docs/plan.md`; tạo `docs/progress.md` (bảng ID task · trạng thái · PR) và `docs/questions.md` rỗng.
2. Thêm CLAUDE.md theo mẫu bên dưới.
3. Bật branch protection: PR cần CI xanh và 1 review của người.
4. Giao T0.1 bằng mẫu prompt; sau cổng “Hợp đồng chốt” có thể chạy 2–3 agent song song trên các task khác module.

## File hướng dẫn agent (CLAUDE.md / AGENTS.md)

Đặt file này ở gốc repo trong T0.1 — `CLAUDE.md` cho Claude Code, `AGENTS.md` cho các agent khác (một file, file kia là symlink). Specs và Plan xuất ra Markdown, lưu tại `docs/specs.md` và `docs/plan.md`.

```markdown
# readEbooks — hướng dẫn cho AI agent

## Nguồn sự thật
- docs/specs.md: yêu cầu, hợp đồng code, kịch bản AT. Chỉ đọc các mục task nêu.
- docs/plan.md: danh sách task, phụ thuộc, lệnh kiểm chứng.
- docs/progress.md: trạng thái task (cập nhật khi xong).
- docs/questions.md: ghi câu hỏi khi spec thiếu hoặc mâu thuẫn.

## Lệnh
- Build: ./gradlew assembleDebug
- Unit test một module: ./gradlew :<module>:testDebugUnitTest
- Instrumented: ./gradlew :<module>:connectedDebugAndroidTest (emulator API 34)
- Sinh fixtures: ./gradlew :core:testing:generateFixtures
- Kiểm tra trước PR: ./gradlew spotlessCheck detekt lintDebug testDebugUnitTest

## Quy tắc
- Một task = một nhánh `task/<ID>-<slug>` = một PR.
- Chỉ sửa các module task cho phép. Cần sửa ngoài phạm vi: dừng và hỏi.
- Không đổi interface trong :core:model, :engine:api, :domain nếu task không ghi rõ.
- Không thêm dependency ngoài gradle/libs.versions.toml; không tự nâng version.
- Không xóa, @Ignore hay nới lỏng test để cho pass.
- Tên test chứa mã AT hoặc spec: AT_13_highlightSurvivesFontChange().
- Kotlin: không dùng !!, GlobalScope; dispatcher inject qua Hilt.
- UI: Compose + Material 3; chuỗi trong strings.xml (vi, en); mỗi màn hình có @Preview.
- Commit: Conventional Commits, tiếng Anh, có mã task, ví dụ
  feat(reader): T1.6 open EPUB with Readium

## Khi xong task
1. Chạy lệnh kiểm tra trước PR và lệnh kiểm chứng của task: tất cả xanh.
2. Cập nhật docs/progress.md.
3. Mô tả PR: mã task, spec, AT đã pass, ảnh chụp nếu có UI, việc còn bỏ ngỏ.
```

## Mẫu prompt giao task

Mỗi task chạy trong một phiên agent mới (context sạch); chép mẫu dưới đây và điền từ dòng tương ứng trong bảng task. Ví dụ cho T1.6:

```markdown
Task: T1.6 — Đọc EPUB bằng Readium: lật trang, cuộn, vùng chạm
Spec cần đọc (docs/specs.md): FMT-01, RDR-01, "Hợp đồng code", "Màn hình & điều hướng"
AT phải pass: AT-07, AT-10 (AT-09 chỉ cần chạy được, người sẽ đo trên máy thật)
Phụ thuộc đã xong: T0.5, T0.6
Được sửa: :engine:epub, :feature:reader, gradle/libs.versions.toml (chỉ thêm Readium)
Không được sửa: :core:model, :engine:api, :domain

Cách làm:
1. Đọc spec và code liên quan. Viết kế hoạch ngắn (file sẽ tạo/sửa, test sẽ viết) rồi chờ tôi duyệt.
2. Viết test AT trước, chạy để thấy test đỏ.
3. Hiện thực cho tới khi test xanh.
4. Chạy lệnh kiểm chứng của task rồi lệnh kiểm tra trước PR trong CLAUDE.md.
5. Cập nhật docs/progress.md, mở PR theo mẫu.
Spec không rõ: ghi vào docs/questions.md và hỏi tôi, không tự đoán.
```

- Task cỡ L: yêu cầu agent tách thành 2–3 PR nhỏ ở bước 1 trước khi code.
- Task không phụ thuộc nhau (cùng giai đoạn, khác module) có thể chạy song song, mỗi agent một git worktree.

## Kiến trúc & tech stack

App dùng Clean Architecture 4 lớp (UI → Domain → Data/Engine → lưu trữ); mọi định dạng sách đi qua một giao diện `DocumentEngine`, nên thêm định dạng mới chỉ là thêm một engine hoặc bộ chuyển đổi.

```mermaid
flowchart TB
    subgraph UI["Giao diện · Jetpack Compose (:feature:*)"]
        L[Thư viện] --- R[Trình đọc] --- AN[Chú thích] --- T["TTS (service)"] --- S[Cài đặt]
    end
    UI --> DOM["Domain · use case (:domain)<br/>ScanLibrary · OpenBook · SaveProgress · AddAnnotation · SearchInBook"]
    DOM --> DATA
    DOM --> ENG
    subgraph DATA["Data (:data:*)"]
        REPO["Repository<br/>Thư viện · Chú thích · Sao lưu"] --> STORE["Lưu trữ cục bộ<br/>Room + FTS · DataStore · SAF / MediaStore"]
    end
    subgraph ENG["Engine (:engine:*)"]
        API["DocumentEngine · API chung<br/>Publication · Navigator · Locator · Search"] --> RD["Readium<br/>EPUB, XHTML"]
        API --> PF["Pdfium<br/>PDF"]
        API --> DJ["DjVuLibre<br/>DjVu · JNI (hoãn)"]
        CV["Bộ chuyển đổi (:engine:convert)<br/>TXT, FB2, MOBI, AZW3, DOCX, ODT → EPUB nội bộ"] --> RD
    end
```

Các định dạng reflow ngoài EPUB được chuyển sang EPUB nội bộ rồi hiển thị bằng Readium, nên chỉ cần một trình đọc reflow và một hệ locator cho chú thích.

| Hạng mục | Thư viện / công cụ | Ghi chú |
| --- | --- | --- |
| UI | Jetpack Compose, Material 3, Navigation Compose | Layout thích ứng theo window size class |
| DI | Hilt | Multibinding cho danh sách engine |
| Bất đồng bộ | Kotlin Coroutines, Flow |  |
| Cơ sở dữ liệu | Room (KSP), FTS4 |  |
| Cài đặt | Proto DataStore |  |
| Tác vụ nền | WorkManager | Quét thư viện, sao lưu, đồng bộ |
| EPUB | Readium Kotlin Toolkit | BSD-3; có sẵn navigator, search, TTS |
| PDF | PdfiumAndroid (bản fork còn bảo trì) | Apache-2.0 |
| MOBI / AZW3 | libmobi qua NDK | LGPL-3, link động |
| DjVu | DjVuLibre qua NDK | GPL-2, chờ quyết định license |
| DOCX / ODT / FB2 | Parser tự viết (XmlPullParser + java.util.zip) |  |
| Ảnh bìa | Coil |  |
| TTS | `android.speech.tts`, Media3 MediaSession |  |
| Kiểm thử | JUnit 5, MockK, Turbine, Roborazzi, Macrobenchmark |  |
| CI | GitHub Actions |  |

**Phiên bản:** bảng trên không ghi số phiên bản cố ý. Ở T0.1 agent tra Maven Central / Google Maven, chọn bản stable mới nhất tương thích nhau, ghi vào `gradle/libs.versions.toml`; từ đó về sau chỉ người được nâng version, bằng PR riêng. API của Readium và Pdfium PHẢI đối chiếu tài liệu của đúng version đã khoá, không viết theo trí nhớ.

## Cấu trúc module

Dự án chia thành 4 lớp module Gradle; engine đọc sách tách riêng để thêm định dạng mà không đụng tới UI.

| Module | Trách nhiệm | Spec liên quan |
| --- | --- | --- |
| `:app` | Entry point, navigation graph, Hilt root, intent-filter mở file | RDR-07 |
| `:core:model` | Data class thuần Kotlin: Book, Annotation, Locator, ReaderSettings | — |
| `:core:common` | Dispatchers, Result, logging, tiện ích file/URI, fingerprint | LIB-05 |
| `:core:database` | Room DB, DAO, FTS, migration | Mô hình dữ liệu |
| `:core:datastore` | Cài đặt app và hiển thị mặc định (Proto DataStore) | SET-01, DSP-\* |
| `:core:designsystem` | Theme Material 3, component dùng chung, icon | NFR-10 |
| `:core:testing` | Fake repository, file sách mẫu, rule test | — |
| `:domain` | Use case: ScanLibrary, OpenBook, SaveProgress, AddAnnotation, SearchInBook… | — |
| `:data:library` | Scanner (MediaStore + SAF + File), parser metadata, repository sách | LIB-01..07 |
| `:data:annotation` | Repository chú thích, xuất Markdown/TXT | ANN-01..04 |
| `:data:backup` | Sao lưu/nhập `.bak`, sau này đồng bộ Drive | BAK-01, SYN-01 |
| `:engine:api` | Giao diện `DocumentEngine`, `Publication`, `Navigator`, `SearchService` | FMT-01 |
| `:engine:epub` | Readium Kotlin Toolkit: EPUB + XHTML nội bộ | FMT-01 |
| `:engine:pdf` | PdfiumAndroid, render tile, crop lề | RDR-05, DSP-04 |
| `:engine:djvu` | JNI DjVuLibre (tùy license) | FMT-01 |
| `:engine:convert` | Bộ chuyển TXT, FB2, MOBI/AZW3 (libmobi), DOCX, ODT, RTF, DOC, CHM → EPUB nội bộ | FMT-01, FMT-02, RDR-04 |
| `:feature:library` | Màn hình thư viện, tab nhóm, tìm kiếm, bộ sưu tập | LIB-\* |
| `:feature:reader` | Màn hình đọc, menu, thanh tiến độ, panel hiển thị, tìm trong sách | RDR-*, DSP-*, NAV-\* |
| `:feature:annotations` | Thanh công cụ chọn chữ, trung tâm chú thích | ANN-\* |
| `:feature:tts` | Service TTS, MediaSession, UI điều khiển | UTL-01, UTL-02 |
| `:feature:settings` | Màn hình cài đặt, sao lưu | SET-01, BAK-01 |
| :benchmark | Macrobenchmark và sinh Baseline Profile; chạy trên máy thật | NFR-01..04, AT loại B |

**Quy tắc phụ thuộc:** `feature` → `domain` → `data`/`engine:api` → `core`; feature không phụ thuộc lẫn nhau; engine cụ thể chỉ được nối vào qua Hilt multibinding trong `:app`.

## Lộ trình theo giai đoạn

Bản 1.0 gồm 49 task chia 4 giai đoạn, do một kỹ sư Android điều phối AI agent; tốc độ phụ thuộc chủ yếu vào thời gian review, nên đo số PR merge mỗi tuần sau giai đoạn 0 rồi mới chốt ngày phát hành. Ước tính thô: khoảng 60 PR (task cỡ L được tách), ở nhịp 5 PR/tuần là khoảng 12–14 tuần.

```mermaid
flowchart LR
    P0["GĐ0 Nền tảng<br/>8 task: repo, CI, DB, hợp đồng code"] -->|"Cổng: Hợp đồng chốt · CI xanh"| P1["GĐ1 MVP<br/>19 task: EPUB, PDF, TXT, thư viện, ghi chú"]
    P1 -->|"Cổng: Alpha nội bộ · AT-01..18 xanh"| P2["GĐ2 Định dạng<br/>9 task: FB2, MOBI, DOCX, ODT, ZIP"]
    P2 --> P3["GĐ3 Bản 1.0<br/>13 task: TTS, sao lưu, beta, phát hành"]
    P3 -->|"Cổng: Phát hành 1.0 · checklist đạt"| P4["GĐ4 Sau 1.0 (P2)<br/>đồng bộ Drive, DOC, RTF, CHM"]
```

Mỗi giai đoạn chỉ bắt đầu khi cổng trước đó đạt:

1. **Hợp đồng chốt (hết GĐ0):** CI xanh, Room schema v1, chữ ký Hợp đồng code đã merge và được người duyệt; các quyết định mặc định trong Specs đã xác nhận. Từ đây nhiều agent có thể làm song song.
2. **Alpha nội bộ (hết GĐ1, T1.19):** AT-01..18 xanh trên emulator và máy thật.
3. **Closed beta (sau T3.11):** mọi spec P1 đã merge, corpus test không crash.
4. **Phát hành 1.0 (hết GĐ3, T3.13):** đạt checklist phát hành ở cuối tài liệu này.

## Chi tiết task từng giai đoạn

Mỗi dòng là một gói việc giao trọn cho một phiên agent và kết thúc bằng một PR; làm theo thứ tự ID, chỉ bắt đầu khi mọi task trong cột Phụ thuộc đã merge.

- **Cỡ:** S = một phiên agent; M = 2–3 phiên; L = agent PHẢI tách thành 2–3 PR nhỏ trước khi code.
- **Kiểm chứng:** luôn gồm lệnh kiểm tra trước PR (xem CLAUDE.md) cộng các test/AT ghi trong cột. AT loại B (benchmark) do người chạy trên máy thật; agent chỉ cần viết benchmark chạy được.
- **Người làm:** các dòng ghi “(người)” cần quyết định hoặc thiết bị thật; agent chỉ hỗ trợ.

### Giai đoạn 0 — Nền tảng (8 task)

| ID | Việc | Spec · AT | Phụ thuộc | Module được sửa | Cỡ | Kiểm chứng |
| --- | --- | --- | --- | --- | --- | --- |
| T0.1 | Khởi tạo repo: version catalog (tra Maven Central, chọn bản stable mới nhất rồi khoá), convention plugin, khung mọi module rỗng, CLAUDE.md, `docs/` | Giả định kỹ thuật | — | Toàn repo | M | `./gradlew assembleDebug` xanh; mỗi module có 1 test mẫu chạy |
| T0.2 | CI GitHub Actions: spotless, detekt, lint, unit test, build AAB, cache Gradle | — | T0.1 | `.github/`, `build-logic/` | S | Pipeline xanh trên một PR thử |
| T0.3 | Design system Material 3 (sáng/tối), khung 9 route với màn hình placeholder | NFR-10; Màn hình & điều hướng | T0.1 | `:core:designsystem`, `:app` | M | Screenshot test Roborazzi; UI test mở được mọi route |
| T0.4 | Room schema v1 đúng Mô hình dữ liệu, DAO, FTS, export schema JSON | Mô hình dữ liệu | T0.1 | `:core:database` | M | DAO test (Robolectric); schema JSON được commit |
| T0.5 | Tạo đúng chữ ký Hợp đồng code + bản fake trong `:core:testing` | Hợp đồng code | T0.1 | `:core:model`, `:engine:api`, `:domain`, `:core:testing` | S | Biên dịch; test cho fake |
| T0.6 | Script sinh fixtures + task Gradle `generateFixtures` | Dữ liệu test | T0.1 | `tools/fixtures/`, `:core:testing` | S | Sinh đủ file “Script” trong bảng fixtures |
| T0.7 | Hàm fingerprint theo thuật toán cố định | LIB-05 | T0.5 | `:core:common` | S | Unit test: vector cố định, file < 128 KiB, file 1 GB giả lập |
| T0.8 | Crash reporting opt-in, StrictMode, LeakCanary (debug) | NFR-05, NFR-08 | T0.1 | `:app` | S | Build debug và release chạy được |

### Giai đoạn 1 — MVP: EPUB, PDF, TXT (19 task)

| ID | Việc | Spec · AT | Phụ thuộc | Module được sửa | Cỡ | Kiểm chứng |
| --- | --- | --- | --- | --- | --- | --- |
| T1.1 | Onboarding: chọn thư mục sách qua SAF, giữ persisted URI permission, xử lý mất quyền | LIB-01 | T0.3 | `:feature:library`, `:data:library` | M | UI test luồng chọn thư mục |
| T1.2 | Scanner SAF + MediaStore, lọc định dạng, quét incremental theo mtime, WorkManager, ghi fingerprint, gộp bản sao | LIB-01, LIB-05 · AT-01, AT-02, AT-03 | T0.4, T0.7 | `:data:library` | M | AT-01 (I), AT-03 (U); viết AT-02 (B) |
| T1.3 | `LibraryRepository` + màn hình Thư viện: lưới/danh sách, tab Đang đọc / Tất cả / Thư mục, sắp xếp | LIB-02, LIB-06 | T1.2, T0.3 | `:data:library`, `:feature:library` | M | Unit test ViewModel; screenshot test |
| T1.4 | Trạng thái đọc và Yêu thích | LIB-03 | T1.3 | `:data:library`, `:feature:library` | S | Unit test repository |
| T1.5 | Tìm kiếm FTS trong thư viện | LIB-06 · AT-06 | T1.3 | `:core:database`, `:feature:library` | S | AT-06 (I) |
| T1.6 | Engine EPUB (Readium) + màn hình Trình đọc tối thiểu: mở sách, lật trang / cuộn, vùng chạm, ẩn/hiện menu | FMT-01, RDR-01 · AT-07, AT-09, AT-10 | T0.5, T0.6 | `:engine:epub`, `:feature:reader` | L | AT-07 (U), AT-10 (I); viết AT-09 (B) |
| T1.7 | Engine PDF phần 1: Pdfium, `readMetadata`, mục lục, bìa, render một trang | FMT-01 | T0.5, T0.6 | `:engine:pdf` | M | Unit test trên `small.pdf` |
| T1.8 | Engine PDF phần 2: navigator render tile, zoom, chế độ trang/cuộn, giải phóng bitmap ngoài màn hình | DSP-04, RDR-05 · AT-11 | T1.7, T1.6 | `:engine:pdf` | L | UI test zoom; viết AT-11 (B) |
| T1.9 | Bộ chuyển TXT → EPUB nội bộ: nhận encoding, tách chương, cache theo fingerprint | FMT-01 · AT-08 | T0.5, T0.6 | `:engine:convert` | M | AT-08 (U) |
| T1.10 | Metadata và ảnh bìa trong thư viện: gọi `readMetadata` / `cover` khi quét, cache bìa | LIB-01 | T1.2, T1.6, T1.7, T1.9 | `:data:library` | S | Unit test với engine fake + 3 fixture thật |
| T1.11 | Tiến độ đọc: lưu Locator (debounce 1 giây), khôi phục, đặt READING khi mở, gắn lại khi file đổi chỗ | SYN-02, LIB-03 · AT-04, AT-05, AT-18 | T1.2, T1.6 | `:data:library`, `:feature:reader` | M | AT-04, AT-18 (I); AT-05 (U) |
| T1.12 | Panel hiển thị: chủ đề, font, cỡ chữ, giãn dòng, lề, độ sáng, hướng màn hình; mặc định trong DataStore, ghi đè theo sách | DSP-01..03 | T1.6 | `:feature:reader`, `:core:datastore` | M | Screenshot test 4 chủ đề; unit test lưu cài đặt |
| T1.13 | Mục lục, lịch sử trang, thanh tiến độ, chân trang thông tin | NAV-01..03 · AT-16 | T1.6 | `:feature:reader` | M | AT-16 (I) |
| T1.14 | Tìm trong sách (EPUB/TXT qua Readium, PDF qua lớp text Pdfium), tuỳ chọn bỏ dấu | NAV-04 · AT-17 | T1.6, T1.8, T1.9 | `:engine:epub`, `:engine:pdf`, `:feature:reader` | M | AT-17 (U) |
| T1.15 | Bookmark | ANN-01 · AT-14 | T1.11 | `:data:annotation`, `:feature:reader` | S | AT-14 (I) |
| T1.16 | Chọn văn bản, trích dẫn, ghi chú, chia sẻ, Hoàn tác; neo lại bằng ngữ cảnh trước/sau | ANN-02 · AT-13, AT-15 | T1.15 | `:data:annotation`, `:feature:annotations`, `:feature:reader` | L | AT-13 (I), AT-15 (U) |
| T1.17 | Mở file từ app khác: intent-filter, nhập `content://` vào thư viện | RDR-07 · AT-12 | T1.11 | `:app`, `:data:library` | S | AT-12 (I) |
| T1.18 | Màn hình Cài đặt cơ bản | SET-01 | T0.3 | `:feature:settings`, `:core:datastore` | S | Unit test ViewModel |
| T1.19 | Cổng Alpha (người + agent): chạy AT-01..18 trên emulator và máy thật, đo benchmark, sửa lỗi | NFR-02, NFR-05 | T1.1–T1.18 | Theo lỗi | M | Toàn bộ AT P0 xanh; báo cáo benchmark |

### Giai đoạn 2 — Mở rộng định dạng (9 task + DjVu tuỳ chọn)

| ID | Việc | Spec · AT | Phụ thuộc | Module được sửa | Cỡ | Kiểm chứng |
| --- | --- | --- | --- | --- | --- | --- |
| T2.1 | FB2 → EPUB nội bộ: metadata, footnote, ảnh base64 | FMT-01 | T1.9 | `:engine:convert` | M | Golden test `sample.fb2` |
| T2.2 | Build libmobi bằng NDK/CMake cho 4 ABI, JNI wrapper tối thiểu | FMT-01 | T0.1 | `:engine:convert` (`src/main/cpp`) | M | Build đủ 4 ABI; JNI smoke test (I) |
| T2.3 | MOBI/AZW3 → EPUB nội bộ; báo `DrmProtected` khi có DRM | FMT-01 | T2.2 | `:engine:convert` | M | Golden test `sample.mobi`, `sample.azw3` |
| T2.4 | DOCX → EPUB nội bộ: heading, bảng, ảnh, danh sách, footnote; mục lục từ Heading 1–3 | FMT-01, RDR-04 | T1.9 | `:engine:convert` | L | Golden test `sample.docx` |
| T2.5 | ODT → EPUB nội bộ (dùng lại khung của T2.4) | FMT-01 | T2.4 | `:engine:convert` | M | Golden test `sample.odt` |
| T2.6 | Đọc sách trong ZIP qua stream (`BookSource.ZipEntry`), chống zip-slip | FMT-02, NFR-12 | T1.2 | `:data:library`, `:engine:convert` | M | Unit test ZIP nhiều sách + ZIP độc (`../`) |
| T2.7 | Popup footnote trong Trình đọc | RDR-03 | T1.6 | `:engine:epub`, `:feature:reader` | M | UI test trên `tiny.epub` |
| T2.8 | Cắt lề PDF tự động và thủ công | RDR-05 | T1.8 | `:engine:pdf`, `:feature:reader` | M | Unit test phát hiện lề trên `small.pdf` |
| T2.9 | Golden test trên corpus thực tế + fuzz parser (Jazzer, libFuzzer) | NFR-12 | T2.1–T2.6 | Chỉ thư mục test, `tools/` | M | 0 crash trên corpus; fuzz 1 triệu input |
| T2.10 | DjVu qua DjVuLibre — chỉ làm khi chủ dự án chọn mở mã GPL (mặc định: hoãn) | FMT-01 | T1.8 | `:engine:djvu` | L | Unit test trên file DjVu mẫu |

### Giai đoạn 3 — Hoàn thiện bản 1.0 (13 task)

| ID | Việc | Spec · AT | Phụ thuộc | Module được sửa | Cỡ | Kiểm chứng |
| --- | --- | --- | --- | --- | --- | --- |
| T3.1 | Nhóm Tác giả, Bộ sách; sửa metadata tay | LIB-02 | T1.10 | `:data:library`, `:feature:library` | M | AT mới: đổi tác giả → sách chuyển nhóm ngay |
| T3.2 | Bộ sưu tập (quan hệ n–n) | LIB-04 | T1.3 | `:data:library`, `:feature:library` | M | AT mới: xóa bộ sưu tập không xóa sách |
| T3.3 | Giao diện bản sao, ẩn sách, thùng rác 30 ngày | LIB-05, LIB-06 | T1.3 | `:data:library`, `:feature:library` | S | Unit test thùng rác |
| T3.4 | 5 màu trích dẫn, trung tâm chú thích toàn app, xuất Markdown/TXT | ANN-03, ANN-04 | T1.16 | `:data:annotation`, `:feature:annotations` | M | Golden test file Markdown xuất ra |
| T3.5 | TTS phần 1: đọc từ vị trí hiện tại, tô sáng câu, tự lật trang, tốc độ / giọng | UTL-01 | T1.6 | `:feature:tts`, `:feature:reader` | M | Unit test tách câu; UI test với TTS giả |
| T3.6 | TTS phần 2: foreground service `mediaPlayback`, MediaSession, hẹn giờ, audio focus | UTL-02 | T3.5 | `:feature:tts` | M | I: tắt màn hình vẫn đọc; người kiểm tai nghe Bluetooth |
| T3.7 | Từ điển / dịch qua `ACTION_PROCESS_TEXT`, `ACTION_TRANSLATE` | UTL-03 | T1.16 | `:feature:annotations` | S | Espresso Intents test |
| T3.8 | Gạch nối từ, độ đậm font | DSP-02 | T1.12 | `:engine:epub`, `:feature:reader` | S | Screenshot test |
| T3.9 | Hai trang song song khi xoay ngang / máy tính bảng | RDR-01 | T1.6, T1.8 | `:engine:epub`, `:engine:pdf`, `:feature:reader` | M | Screenshot test trên thiết bị tablet ảo |
| T3.10 | Sao lưu / nhập `.bak` (gộp, không ghi đè), tự sao lưu hằng tuần | BAK-01 | T1.16 | `:data:backup`, `:feature:settings` | M | Round-trip test: xuất → xóa DB → nhập → dữ liệu y hệt |
| T3.11 | Bản địa hoá vi/en, TalkBack, layout tablet và máy gập | NFR-10, NFR-11 | T3.1–T3.10 | Chỉ `:feature:*`, `:core:designsystem` | M | Lint thiếu bản dịch = 0; Accessibility Scanner |
| T3.12 | Baseline Profiles, tối ưu bộ nhớ; người đo NFR-01..07 trên máy thật | NFR-01..07 | T3.11 | `:app`, module có vấn đề | M | Báo cáo benchmark đạt ngưỡng |
| T3.13 | Beta và phát hành (người): store listing, Data safety, chính sách quyền riêng tư; agent soạn nội dung | Checklist phát hành | T3.12 | `fastlane/` hoặc tài liệu | M | Checklist phát hành hoàn tất |

### Giai đoạn 4 — Sau 1.0 (ưu tiên P2, chưa chia task)

- [ ] DOC, RTF, CHM (FMT-01)
- [ ] Đồng bộ Google Drive (SYN-01)
- [ ] Font riêng, chủ đề tự tạo (DSP-05)
- [ ] Nhiều tài liệu / chia đôi màn hình (RDR-02)
- [ ] Ruby/furigana, chữ dọc, RTL (RDR-06)
- [ ] Tách trang scan đôi trong PDF (RDR-05), từ điển StarDict offline (UTL-03)
- [ ] Google Play Billing cho gói Premium nếu chọn mô hình freemium

## Kiểm thử & QA

Mỗi task chỉ được merge khi có test tương ứng chạy xanh trên CI; tiêu chí chấp nhận (AC) trong Specs được chuyển thành test tự động khi có thể.

| Tầng | Công cụ | Phạm vi | Mục tiêu |
| --- | --- | --- | --- |
| Unit test | JUnit 5, MockK, Turbine, kotlinx-coroutines-test | Use case, repository, parser metadata, bộ chuyển định dạng | ≥ 70% coverage ở `:domain`, `:data:*`, `:engine:convert` |
| Database | Room testing, MigrationTestHelper | DAO, FTS, mọi migration | 100% migration có test |
| Golden test định dạng | Corpus ≥ 200 file (EPUB, PDF, MOBI, FB2, DOCX, DjVu, TXT nhiều encoding) | Chuyển đổi ra XHTML ổn định, không crash, đủ mục lục | 0 crash; so sánh snapshot XHTML |
| UI test | Compose UI Test, Roborazzi (screenshot) | Thư viện, menu đọc, panel hiển thị, chú thích | Luồng chính P0 có test |
| End-to-end | Maestro hoặc UI Automator trên thiết bị thật | Quét → mở sách → đọc → trích dẫn → đóng → mở lại đúng vị trí | Chạy mỗi đêm |
| Hiệu năng | Macrobenchmark, Baseline Profiles, Perfetto | Cold start, mở sách, lật trang, bộ nhớ PDF lớn | Đạt NFR-01..04 |
| Bảo mật | Fuzz test (libFuzzer cho JNI, Jazzer cho Kotlin parser) | libmobi, DjVuLibre, parser ZIP/XML | Không crash sau 1 triệu input |
| Thủ công | Checklist QA trên 7 thiết bị (Android 8, 11, 13, 15, 16; 1 tablet, 1 máy gập) | Quyền bộ nhớ, thẻ SD, TTS, xoay màn hình | Trước mỗi bản phát hành |

**Lệnh kiểm chứng chuẩn** (agent chạy trước mọi PR, CI chạy lại):

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest      # bắt buộc, mọi PR
./gradlew :<module>:connectedDebugAndroidTest                    # khi task có AT loại I
./gradlew verifyRoborazziDebug                                   # khi task đổi UI
./gradlew :benchmark:connectedBenchmarkAndroidTest               # AT loại B, người chạy trên máy thật
```

## Rủi ro & giảm thiểu

Hai rủi ro lớn nhất là license thư viện native và chính sách quyền bộ nhớ của Google Play; cả hai cần chốt trước khi kết thúc giai đoạn 0.

| Rủi ro | Khả năng | Tác động | Giảm thiểu |
| --- | --- | --- | --- |
| License GPL/AGPL (DjVuLibre, MuPDF) buộc mở mã nguồn | Cao | Cao | Dùng Pdfium (Apache-2.0), Readium (BSD-3), libmobi (LGPL, link động); DjVu chỉ làm nếu chọn mở mã GPL hoặc bỏ khỏi 1.0 |
| Google Play từ chối `MANAGE_EXTERNAL_STORAGE` | Trung bình | Cao | Thiết kế scanner chạy được chỉ với SAF + MediaStore ngay từ T1.1; quyền toàn bộ là tuỳ chọn |
| Hiệu năng WebView với sách lớn (phân trang chậm) | Trung bình | Trung bình | Tải theo chương, tính số trang ngầm, đo bằng Macrobenchmark từ giai đoạn 1 |
| File thực tế đa dạng, lỗi chuẩn (EPUB sai cấu trúc, TXT lạ encoding) | Cao | Trung bình | Corpus test từ sớm, parser khoan dung lỗi, thông báo rõ thay vì crash |
| Crash trong code native (JNI) khó debug | Trung bình | Cao | Fuzz test, chạy parser native trong process riêng (`android:process`) để crash không kéo sập app |
| Locator lệch sau khi đổi engine/chuyển đổi | Trung bình | Cao (mất chú thích) | Lưu ngữ cảnh văn bản trước/sau để neo lại; version hóa bộ chuyển đổi |
| Dò rỉ bộ nhớ khi render PDF | Trung bình | Trung bình | Pool bitmap, giới hạn cache theo RAM máy, LeakCanary trong debug |
| Phạm vi phình to (12 định dạng) | Cao | Trung bình | Giữ thứ tự P0 → P1 → P2; định dạng P2 để sau 1.0 |

**Rủi ro riêng khi triển khai bằng AI agent**

| Rủi ro | Giảm thiểu |
| --- | --- |
| Agent bịa API không tồn tại của Readium / Pdfium / Room | Khoá version ở T0.1; prompt yêu cầu đọc mã nguồn hoặc tài liệu của version đó; build + test là cổng bắt buộc |
| Sửa test cho pass thay vì sửa code | Quy tắc cấm trong CLAUDE.md; reviewer xem diff thư mục test trước; CI báo lỗi khi số test giảm hoặc có `@Ignore` mới |
| Phình phạm vi, sửa lan sang module khác | Cột “Module được sửa”; CI kiểm tra file thay đổi nằm trong phạm vi khai báo ở mô tả PR |
| Đổi ngầm hợp đồng code làm vỡ module khác | `:core:model`, `:engine:api`, `:domain` có CODEOWNERS = người; binary-compatibility-validator báo khi API đổi |
| Chép code có license không tương thích (GPL) | Không dán code từ dự án khác; plugin kiểm tra license dependency chạy trong CI |
| Context quá dài, agent quên yêu cầu | Mỗi task một phiên mới; prompt chỉ trỏ tới các mục spec cần đọc; task cỡ L tách nhỏ |

## Definition of Done & checklist phát hành

**Một task được coi là xong khi**

1. Đáp ứng mọi AC của mã spec liên quan.
2. Có unit/UI test, CI xanh, lint và detekt không cảnh báo mới.
3. Được review bởi ít nhất 1 người; chuỗi hiển thị nằm trong `strings.xml` (vi + en).
4. Chạy đúng ở chế độ sáng/tối, xoay màn hình, chữ cỡ lớn của hệ thống.
5. Không làm giảm chỉ số Macrobenchmark quá 5% so với bản trước.

**Thêm cho PR do agent tạo**

- Mô tả PR ghi: mã task, mã spec, danh sách AT đã pass, lệnh đã chạy, ảnh chụp màn hình nếu đổi UI.
- Không có test bị xóa, `@Ignore` mới hay ngưỡng bị nới lỏng.
- Chỉ có file trong phạm vi module của task (trừ `docs/progress.md`, `docs/questions.md`).
- `docs/progress.md` đã cập nhật; câu hỏi còn mở nằm trong `docs/questions.md`.
- Người review đã chạy app thử ít nhất một lần với task có UI.

**Checklist phát hành bản 1.0**

- [ ] Toàn bộ spec P0 và P1 đạt AC; danh sách lỗi mở không có mức Blocker/Critical
- [ ] Đạt NFR-01..07 trên máy tham chiếu, có báo cáo số đo
- [ ] Closed beta ≥ 2 tuần, crash-free ≥ 99,5%, ANR < 0,2%
- [ ] Corpus 200 file mở được hết hoặc báo lỗi có kiểm soát
- [ ] Rà soát license mọi thư viện, màn hình “Giấy phép mã nguồn mở” trong app
- [ ] Khai báo Data safety và chính sách quyền riêng tư trên Google Play; giải trình quyền bộ nhớ nếu dùng
- [ ] Store listing vi/en: ảnh chụp, mô tả, icon theo thương hiệu riêng
- [ ] AAB ký bằng Play App Signing, bật R8, kiểm tra bản release trên thiết bị thật
- [ ] Phát hành theo staged rollout 10% → 50% → 100%, theo dõi crash sau mỗi bước
