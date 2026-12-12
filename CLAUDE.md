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

## Môi trường & quy ước dự án
- Package gốc / applicationId: `ze.ebooks.reader.zddt3`; namespace module tự suy ra từ đường dẫn (`:feature:reader` → `ze.ebooks.reader.zddt3.feature.reader`).
- Gradle chạy bằng JDK 17+ (máy chủ dự án: `export JAVA_HOME=/opt/android-studio/jbr`); code biên dịch ra Java 17.
- AGP 9 dùng built-in Kotlin: không áp plugin `org.jetbrains.kotlin.android`.
- Cấu hình chung nằm trong convention plugin ở `build-logic/`: `readebooks.android.application`, `readebooks.android.library`, `readebooks.android.library.compose`, `readebooks.android.feature`, `readebooks.hilt`, `readebooks.jvm.library`.
- `:core:model` và `:domain` là module Kotlin/JVM thuần, không phụ thuộc Android.
- Test local chạy JUnit 5 (Jupiter); vintage engine giữ cho test JUnit 4 / Robolectric chạy được.
