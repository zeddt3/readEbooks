# Phần 1 — Specs

## Tổng quan & phạm vi

Ứng dụng đọc ebook offline cho Android, lấy ReadEra làm chuẩn tham chiếu: mở được hầu hết định dạng sách và tài liệu phổ biến, tự xây thư viện từ file có sẵn trên máy, không cần tài khoản, không quảng cáo.

**Mục tiêu sản phẩm**

- Đọc mượt 12 định dạng: EPUB, MOBI, AZW3, PDF, DjVu, DOC, DOCX, RTF, ODT, FB2, TXT, CHM, kể cả file nằm trong ZIP.
- Tự phát hiện sách trên thiết bị và nhóm theo tác giả, bộ sách, bộ sưu tập, thư mục.
- Bookmark, trích dẫn, ghi chú không bị mất khi file bị đổi chỗ, xóa rồi tải lại.
- Chạy hoàn toàn offline; đồng bộ đám mây là tính năng tùy chọn.

**Người dùng mục tiêu:** người đọc sách điện tử, sinh viên đọc giáo trình PDF/DjVu, người đi làm đọc tài liệu Word.

**Giả định kỹ thuật**

| Hạng mục | Lựa chọn đề xuất |
| --- | --- |
| Nền tảng | Android 8.0+ (minSdk 26), targetSdk 36 |
| Ngôn ngữ / UI | Kotlin, Jetpack Compose, Material 3 |
| Kiến trúc | MVVM + Clean Architecture, đa module Gradle |
| Lưu trữ | Room (SQLite + FTS), DataStore cho cài đặt |
| DI / bất đồng bộ | Hilt, Coroutines + Flow, WorkManager |
| Engine sách reflow | Readium Kotlin Toolkit (EPUB); MOBI/AZW3/FB2/DOCX/ODT/RTF/TXT/CHM chuyển sang XHTML nội bộ rồi hiển thị cùng engine |
| Engine trang cố định | PDF: PdfiumAndroid; DjVu: DjVuLibre qua JNI |

**Quy ước:** mỗi tính năng có mã (ví dụ LIB-01) để Plan tham chiếu; ưu tiên P0 = MVP, P1 = bản 1.0, P2 = sau 1.0. Mỗi nhóm có tiêu chí chấp nhận (AC).

## Quy tắc cho AI agent

Specs là nguồn sự thật cho AI coding agent: agent chỉ hiện thực đúng các mã spec được giao trong task, không tự thêm hành vi ngoài tài liệu này.

- **PHẢI** = bắt buộc, có test kiểm chứng. **NÊN** = mặc định, được làm khác nếu ghi lý do trong PR. **CÓ THỂ** = tuỳ chọn, chỉ làm khi task ghi rõ.
- Mọi ngưỡng số trong AC (thời gian, bộ nhớ, số lượng) là yêu cầu PHẢI, kiểm bằng test hoặc benchmark theo mục Kiểm thử của Plan.
- Spec thiếu hoặc mâu thuẫn: agent dừng phần đó, ghi câu hỏi vào `docs/questions.md` kèm mã spec, làm tiếp phần không phụ thuộc. Không đoán hành vi.
- Không thêm thư viện ngoài bảng tech stack của Plan khi chưa được duyệt.
- Không đổi chữ ký trong mục Hợp đồng code nếu task không ghi rõ; cần đổi thì mở PR riêng chỉ cho thay đổi đó.
- Mã spec (ví dụ `LIB-01`) PHẢI xuất hiện trong tên test hoặc KDoc của code hiện thực nó, để truy vết hai chiều.
- Chuỗi hiển thị PHẢI nằm trong `strings.xml` (vi + en); không hard-code chữ trong Composable.

**Quyết định mặc định** — chủ dự án đã xác nhận ngày 12/12/2026 (giữ mặc định về mã nguồn, quyền bộ nhớ, kinh doanh; package đổi thành `ze.ebooks.reader.zddt3`). Chỉ đổi khi chủ dự án yêu cầu:

| Vấn đề | Mặc định agent dùng |
| --- | --- |
| Mã nguồn | Đóng → không nhúng thư viện GPL/AGPL; DjVu hoãn sang sau 1.0 |
| Quyền bộ nhớ | Chỉ SAF + MediaStore; không khai báo `MANAGE_EXTERNAL_STORAGE` |
| Kinh doanh | Miễn phí hoàn toàn ở bản 1.0; không tích hợp Billing |
| Ngôn ngữ giao diện | Tiếng Việt (mặc định), Tiếng Anh |
| applicationId / package gốc | `ze.ebooks.reader.zddt3` (chủ dự án chốt 12/12/2026) |
| minSdk / targetSdk / JVM | 26 / 36 / Java 17 |
| Ngôn ngữ code, comment, commit | Tiếng Anh; tài liệu người dùng bằng tiếng Việt |

## Danh sách tính năng tham khảo từ ReadEra

ReadEra có khoảng 35 tính năng chia thành 9 nhóm; bản miễn phí đã đủ dùng, bản Premium (mua một lần) thêm đồng bộ Google Drive, màu trích dẫn và TTS chạy nền. Nguồn: [trang Google Play của ReadEra](https://play.google.com/store/apps/details?id=org.readera&hl=en), [trang ReadEra Premium](https://readera.org/premium).

| Nhóm | Tính năng của ReadEra | Bản | Mã spec |
| --- | --- | --- | --- |
| Định dạng | EPUB, MOBI, AZW3, PDF, DjVu, DOC, DOCX, RTF, ODT, FB2, TXT, CHM | Free | FMT-01 |
| Định dạng | Mở sách nằm trong ZIP mà không cần giải nén | Free | FMT-02 |
| Thư viện | Tự phát hiện sách và tài liệu đã tải về máy | Free | LIB-01 |
| Thư viện | Duyệt theo thư mục; nhóm theo tác giả và bộ sách | Free | LIB-02 |
| Thư viện | Danh sách đọc: Muốn đọc, Đã đọc, Yêu thích | Free | LIB-03 |
| Thư viện | Bộ sưu tập (kệ sách) tùy chỉnh, một sách thuộc nhiều bộ | Free | LIB-04 |
| Thư viện | Không sao chép file; phát hiện trùng lặp | Free | LIB-05 |
| Thư viện | Thùng rác, tìm kiếm trong thư viện, mục Tải về | Free | LIB-06 |
| Thư viện | Lưu dữ liệu trên thẻ SD | Free | LIB-07 |
| Trình đọc | Lật trang ngang hoặc cuộn dọc | Free | RDR-01 |
| Trình đọc | Chế độ nhiều tài liệu, chia đôi màn hình | Free | RDR-02 |
| Trình đọc | Chú thích cuối trang (footnote) hiện ngay dưới trang | Free | RDR-03 |
| Trình đọc | Tự tạo mục lục theo heading cho file Word | Free | RDR-04 |
| Trình đọc | PDF: cắt lề, tách trang scan đôi, hỗ trợ file lớn | Free | RDR-05 |
| Trình đọc | Hiển thị ruby/furigana (tiếng Nhật), TXT tiếng Trung | Free | RDR-06 |
| Trình đọc | Mở file từ ứng dụng khác, file đính kèm email | Free | RDR-07 |
| Hiển thị | Chủ đề màu: ngày, đêm, sepia, console | Free | DSP-01 |
| Hiển thị | Font chữ, cỡ chữ, độ đậm, giãn dòng, gạch nối từ | Free | DSP-02 |
| Hiển thị | Lề trang, độ sáng, hướng màn hình | Free | DSP-03 |
| Hiển thị | Phóng to PDF và DjVu | Free | DSP-04 |
| Hiển thị | Font riêng, tùy chỉnh giao diện thư viện | Premium | DSP-05 |
| Chú thích | Bookmark | Free | ANN-01 |
| Chú thích | Trích dẫn (highlight) và ghi chú, chia sẻ trích dẫn | Free | ANN-02 |
| Chú thích | Màu cho trích dẫn | Premium | ANN-03 |
| Chú thích | Mục tổng hợp mọi trích dẫn, ghi chú, bookmark, nhận xét | Premium | ANN-04 |
| Điều hướng | Mục lục, lịch sử trang | Free | NAV-01 |
| Điều hướng | Con trỏ trang, thanh tiến độ để nhảy nhanh | Free | NAV-02 |
| Điều hướng | Tổng số trang, số trang của chương hiện tại | Free | NAV-03 |
| Điều hướng | Tìm kiếm trong sách | Free | NAV-04 |
| Tiện ích | Đọc thành tiếng (TTS) | Free | UTL-01 |
| Tiện ích | TTS chạy nền | Premium | UTL-02 |
| Tiện ích | Tra từ điển / dịch qua ứng dụng ngoài | Free | UTL-03 |
| Đồng bộ | Đồng bộ sách, tiến độ, bookmark, trích dẫn qua Google Drive | Premium | SYN-01 |
| Đồng bộ | Giữ bookmark và trang cuối kể cả khi file bị xóa rồi tải lại | Free | SYN-02 |
| Quyền riêng tư | Không đăng ký, không quảng cáo, chạy offline | Free | NFR |

## Spec: Thư viện & quản lý tài liệu

Thư viện là màn hình mặc định: tự quét máy, hiển thị sách theo nhiều cách nhóm, không bao giờ sao chép hay sửa file gốc.

| Mã | Tính năng | Ưu tiên |
| --- | --- | --- |
| LIB-01 | Tự quét và phát hiện sách | P0 |
| LIB-02 | Nhóm theo thư mục, tác giả, bộ sách | P0 (thư mục), P1 (tác giả, bộ) |
| LIB-03 | Danh sách Muốn đọc / Đang đọc / Đã đọc / Yêu thích | P0 |
| LIB-04 | Bộ sưu tập tùy chỉnh | P1 |
| LIB-05 | Nhận diện trùng lặp, không sao chép file | P1 |
| LIB-06 | Tìm kiếm, sắp xếp, lọc, thùng rác | P0 (tìm, sắp xếp), P1 (thùng rác) |
| LIB-07 | Lưu dữ liệu trên thẻ SD | P2 |

**LIB-01 Tự quét sách**

- Lần mở đầu tiên, app xin quyền truy cập file rồi quét các thư mục chung (Download, Documents, Books, thẻ SD).
- Android 11+: dùng `MANAGE_EXTERNAL_STORAGE` chỉ khi chủ dự án đổi quyết định mặc định; mặc định dùng Storage Access Framework để người dùng chọn thư mục; MediaStore làm nguồn bổ sung.
- Quét lại tự động khi mở app (incremental, theo thời gian sửa đổi) và khi người dùng kéo để làm mới.
- Với mỗi file: đọc metadata (tiêu đề, tác giả, bộ sách, số thứ tự, ngôn ngữ, ảnh bìa), tính fingerprint.
- AC: 1.000 file được quét xong dưới 30 giây trên máy tầm trung; UI không bị chặn trong lúc quét; file không đọc được vẫn hiện, gắn nhãn lỗi.

**LIB-02 Nhóm và duyệt**

- Tab: Đang đọc, Tất cả, Tác giả, Bộ sách, Bộ sưu tập, Thư mục, Tải về.
- Tác giả được chuẩn hóa (bỏ khoảng trắng thừa, đảo "Họ, Tên"); người dùng có thể sửa tay metadata.
- Bộ sách sắp theo số thứ tự trong bộ.
- AC: đổi tác giả của một sách thì sách chuyển nhóm ngay, không cần quét lại.

**LIB-03 Danh sách đọc**

- Trạng thái mặc định: Chưa đọc. Mở sách lần đầu chuyển thành Đang đọc. Đọc tới 100% gợi ý đánh dấu Đã đọc.
- Yêu thích là cờ độc lập với trạng thái.

**LIB-04 Bộ sưu tập**

- Tạo, đổi tên, xóa bộ sưu tập; một sách thuộc nhiều bộ (quan hệ n–n).
- Xóa bộ sưu tập không xóa sách.

**LIB-05 Trùng lặp và nhận diện file**

- Fingerprint = SHA-1 của 64 KB đầu + 64 KB cuối + kích thước file, đủ nhanh cho file 1 GB.
- Cùng fingerprint ở nhiều đường dẫn → hiển thị một sách, có danh sách bản sao.
- File bị đổi tên hoặc di chuyển → khớp lại bằng fingerprint, giữ nguyên tiến độ và chú thích.

**LIB-06 Tìm kiếm, sắp xếp, thùng rác**

- Tìm theo tiêu đề, tác giả, tên file (FTS); kết quả cập nhật khi gõ, trễ dưới 100 ms với 10.000 sách.
- Sắp xếp: mới mở, mới thêm, tên, tác giả, kích thước; chế độ xem lưới hoặc danh sách.
- Xóa sách: chọn "chỉ ẩn khỏi thư viện" hoặc "xóa file"; file xóa vào thùng rác 30 ngày nếu app có quyền.

**LIB-07 Thẻ SD:** cho phép đặt thư mục cache (bìa, dữ liệu render) trên thẻ SD.

## Spec: Trình đọc & định dạng hỗ trợ

Mọi định dạng đi qua một giao diện `DocumentEngine` chung, chia hai loại: reflow (chữ chảy lại theo màn hình) và fixed-layout (trang cố định như PDF).

**FMT-01 Định dạng hỗ trợ**

| Định dạng | Loại | Cách xử lý đề xuất | Ưu tiên |
| --- | --- | --- | --- |
| EPUB 2/3 | Reflow | Readium Kotlin Toolkit, hiển thị trực tiếp | P0 |
| PDF | Fixed | PdfiumAndroid, render tile theo zoom | P0 |
| TXT | Reflow | Tự nhận diện encoding (UTF-8, UTF-16, Windows-1258, GB18030…), tách chương theo mẫu "Chương N" | P0 |
| FB2 | Reflow | Parse XML → XHTML nội bộ | P1 |
| MOBI, AZW3 | Reflow | libmobi qua JNI → XHTML nội bộ; không hỗ trợ file có DRM | P1 |
| DOCX, ODT | Reflow | Parse XML trong ZIP → XHTML, giữ heading, bảng, ảnh, footnote | P1 |
| DOC, RTF | Reflow | Bộ chuyển đổi riêng (Apache POI HWPF cho DOC, parser RTF) → XHTML | P2 |
| DjVu | Fixed | DjVuLibre qua JNI | P1 |
| CHM | Reflow | chmlib qua JNI → HTML | P2 |

- AC: file hỏng hoặc có DRM → thông báo rõ lý do, không crash.
- Kết quả chuyển đổi được cache theo fingerprint; mở lại lần hai dưới 1 giây.

**FMT-02 File trong ZIP:** đọc trực tiếp từ ZIP qua stream (không giải nén ra bộ nhớ ngoài); ZIP chứa nhiều sách → mỗi sách là một mục trong thư viện. P1.

**RDR-01 Chế độ đọc**

- Lật trang ngang (hiệu ứng trượt hoặc không hiệu ứng) và cuộn dọc liên tục; chuyển đổi không mất vị trí đọc.
- Chạm vùng trái/phải để lật trang, vùng giữa để hiện menu; phím âm lượng lật trang (tùy chọn).
- Chế độ toàn màn hình, xử lý tai thỏ và edge-to-edge của Android 15+.
- Hai trang song song khi xoay ngang trên máy tính bảng. P1.
- AC: lật trang dưới 100 ms; mở EPUB 5 MB dưới 2 giây.

**RDR-02 Nhiều tài liệu:** mở nhiều sách cùng lúc, chuyển qua lại; hỗ trợ split-screen của Android và nhiều cửa sổ (Activity `documentLaunchMode`). P2.

**RDR-03 Footnote:** chạm vào liên kết chú thích → hiện popup hoặc khung dưới trang, không nhảy sang trang khác (EPUB, MOBI, DOCX, FB2). P1.

**RDR-04 Mục lục cho file Word:** dựng mục lục từ các style Heading 1–3. P1.

**RDR-05 Công cụ PDF**

- Cắt lề tự động (phát hiện vùng trắng) và thủ công. P1.
- Tách trang scan hai trang thành hai trang đơn. P2.
- File 500 MB / 2.000 trang vẫn mở được, bộ nhớ dưới 300 MB nhờ render tile và giải phóng trang ngoài màn hình. P0.

**RDR-06 Ngôn ngữ đặc biệt:** hỗ trợ ruby/furigana, văn bản dọc (CJK), chữ phải-sang-trái (Ả Rập, Do Thái). P2.

**RDR-07 Mở từ ứng dụng khác:** đăng ký intent-filter `ACTION_VIEW` cho mọi MIME type hỗ trợ; mở được file đính kèm email và `content://` URI. P0.

## Spec: Tùy chỉnh hiển thị

Cài đặt hiển thị có hai tầng: mặc định toàn app và ghi đè riêng từng sách; thay đổi áp dụng ngay, không cần mở lại sách.

| Mã | Tùy chọn | Phạm vi áp dụng | Ưu tiên |
| --- | --- | --- | --- |
| DSP-01 | Chủ đề: Ngày, Đêm, Sepia, Console (chữ xanh nền đen) | Mọi định dạng; PDF/DjVu dùng đảo màu hoặc lọc màu | P0 |
| DSP-02 | Font, cỡ chữ (12–40 sp), độ đậm, giãn dòng (1.0–2.5), căn lề, gạch nối từ | Định dạng reflow | P0 (font, cỡ, giãn dòng), P1 (độ đậm, gạch nối) |
| DSP-03 | Lề trang, độ sáng trong app, khóa hướng màn hình, giữ màn hình sáng | Mọi định dạng | P0 |
| DSP-04 | Phóng to bằng hai ngón, chạm đúp, vừa chiều rộng / vừa trang | PDF, DjVu | P0 |
| DSP-05 | Nạp font riêng (TTF/OTF), chủ đề màu tự tạo, kiểu hiển thị thư viện | Toàn app | P2 |

**Tiêu chí chấp nhận**

- Đổi cỡ chữ giữ nguyên vị trí đọc (theo locator văn bản, không theo số trang).
- Gạch nối dùng từ điển theo ngôn ngữ của sách; có gạch nối cho tiếng Anh, tiếng Nga, tiếng Đức ở P1.
- Chế độ Đêm tự bật theo chủ đề hệ thống (tùy chọn).
- Độ sáng trong app chỉ ảnh hưởng cửa sổ đọc, khôi phục khi thoát.

## Spec: Bookmark, trích dẫn, ghi chú

Mọi chú thích được neo bằng locator độc lập với bố cục (vị trí văn bản, không phải số trang), nên vẫn đúng chỗ sau khi đổi cỡ chữ hay chuyển thiết bị.

**ANN-01 Bookmark (P0)**

- Chạm góc trên phải trang hoặc nút trong menu để thêm/bỏ bookmark; biểu tượng ruy băng hiện trên trang có bookmark.
- Mỗi bookmark lưu: locator, đoạn trích 100 ký tự, chương, thời điểm tạo, tiêu đề do người dùng đặt (tùy chọn).

**ANN-02 Trích dẫn và ghi chú (P0)**

- Nhấn giữ để chọn văn bản, kéo hai tay nắm để chỉnh vùng chọn; thanh công cụ: Trích dẫn, Ghi chú, Sao chép, Chia sẻ, Từ điển, Dịch, Tìm.
- Trích dẫn lưu: locator đầu/cuối, văn bản đã chọn, ngữ cảnh trước/sau 50 ký tự (để neo lại nếu locator lệch), ghi chú kèm theo.
- PDF/DjVu: chọn chữ dựa trên lớp text; file scan không có text thì cho đánh dấu vùng hình chữ nhật (P2).
- Chia sẻ trích dẫn dạng văn bản: “nội dung” — Tác giả, Tên sách.

**ANN-03 Màu trích dẫn (P1):** 5 màu cố định + gạch chân; đổi màu sau khi tạo.

**ANN-04 Trung tâm chú thích (P1)**

- Trong sách: một màn hình có tab Mục lục, Bookmark, Trích dẫn, Ghi chú; chạm để nhảy tới vị trí.
- Toàn app: mục Trích dẫn liệt kê chú thích của mọi sách, lọc theo sách/màu, tìm kiếm toàn văn.
- Xuất chú thích của một sách ra Markdown hoặc TXT (P1), HTML (P2).

**Tiêu chí chấp nhận**

- Đổi cỡ chữ, font, lề rồi mở lại: 100% trích dẫn vẫn tô đúng đoạn văn.
- Xóa sách khỏi thư viện rồi thêm lại cùng file: chú thích trở lại nhờ fingerprint (SYN-02).
- Hoàn tác (Undo) có trong 5 giây sau khi xóa chú thích.

## Spec: Điều hướng & tìm kiếm

Người đọc luôn biết mình đang ở đâu (chương, trang, phần trăm) và quay lại được vị trí trước sau mọi cú nhảy.

**NAV-01 Mục lục và lịch sử trang (P0)**

- Mục lục dạng cây nhiều cấp, đánh dấu chương đang đọc, tự cuộn tới mục hiện tại.
- Lịch sử nhảy trang: mỗi lần nhảy qua mục lục, liên kết, tìm kiếm → lưu vị trí cũ; nút Quay lại / Tiến tới trong menu đọc.

**NAV-02 Thanh tiến độ (P0)**

- Thanh trượt ở menu đọc; khi kéo hiện số trang + tên chương; có vạch chia chương trên thanh.
- Nhập số trang để nhảy tới.

**NAV-03 Thông tin trang (P0)**

- Chân trang hiển thị (tùy bật/tắt): trang hiện tại / tổng trang, số trang còn lại của chương, phần trăm, giờ, pin.
- Sách reflow: số trang tính theo cài đặt hiển thị hiện tại, tính lại ngầm khi đổi cỡ chữ; trong lúc tính hiển thị phần trăm.

**NAV-04 Tìm kiếm trong sách (P0)**

- Tìm toàn văn, không phân biệt hoa thường và dấu (“nguoi” khớp “người”) — tùy chọn.
- Kết quả hiển thị dần theo luồng (streaming), mỗi kết quả có ngữ cảnh và tên chương; tô sáng từ khóa trên trang; nút kết quả trước/sau.
- AC: kết quả đầu tiên hiện dưới 1 giây với sách 1.000 trang; có thể hủy giữa chừng.

## Spec: Tiện ích (TTS, từ điển, dịch)

TTS dùng engine có sẵn trên máy (Android `TextToSpeech`), từ điển và dịch chuyển sang ứng dụng ngoài, nên app không cần mạng hay dịch vụ trả phí.

**UTL-01 Đọc thành tiếng (P1)**

- Đọc từ vị trí hiện tại hoặc từ đoạn được chọn; tô sáng câu đang đọc và tự lật trang theo.
- Điều khiển: phát/dừng, câu trước/sau, tốc độ 0.5×–3×, cao độ, chọn giọng/ngôn ngữ theo ngôn ngữ sách.
- Hẹn giờ tắt (15/30/60 phút, hết chương).
- Chỉ áp dụng cho định dạng có lớp text; PDF scan báo không hỗ trợ.

**UTL-02 TTS chạy nền (P1)**

- Tiếp tục đọc khi tắt màn hình hoặc chuyển app: foreground service loại `mediaPlayback` + `MediaSession` (điều khiển từ thông báo, màn hình khóa, tai nghe Bluetooth).
- Tạm dừng khi có cuộc gọi hoặc mất audio focus.

**UTL-03 Từ điển và dịch (P1)**

- Từ thanh công cụ chọn văn bản: gửi `ACTION_PROCESS_TEXT` / `ACTION_TRANSLATE` tới app từ điển hoặc Google Dịch; chạm đúp một từ để tra nhanh (tùy chọn).
- Người dùng chọn app từ điển mặc định trong Cài đặt; có lối tắt tra Wikipedia (mở trình duyệt).
- Từ điển offline tích hợp (StarDict) để ở P2.

## Spec: Đồng bộ, sao lưu, cài đặt

Dữ liệu người dùng (tiến độ, chú thích, bộ sưu tập) gắn với fingerprint của file, không gắn với đường dẫn, nên sống sót qua di chuyển file, cài lại app và đổi máy.

**SYN-02 Giữ dữ liệu khi file thay đổi (P0)**

- File biến mất → sách chuyển trạng thái “Không tìm thấy file”, giữ nguyên dữ liệu trong 180 ngày.
- File cùng fingerprint xuất hiện lại ở bất kỳ đâu → tự gắn lại với dữ liệu cũ.

**BAK-01 Sao lưu cục bộ (P1)**

- Xuất toàn bộ dữ liệu ra một file `.bak` (ZIP chứa JSON) vào thư mục người dùng chọn; nhập lại theo kiểu gộp (merge), không ghi đè.
- Tự sao lưu hằng tuần, giữ 5 bản gần nhất.
- Bật Android Auto Backup cho database và cài đặt.

**SYN-01 Đồng bộ Google Drive (P2)**

- Đăng nhập Google, lưu dữ liệu vào thư mục `appDataFolder` (ẩn với người dùng); tùy chọn đồng bộ cả file sách.
- Đồng bộ theo nhật ký thay đổi (change log) có timestamp; xung đột: tiến độ đọc lấy vị trí mới nhất, chú thích gộp theo ID, xóa dùng tombstone.
- Chạy qua WorkManager khi có mạng, và ngay khi đóng sách.
- AC: đọc tới trang 120 trên máy A, mở máy B sau đồng bộ → nhảy đúng trang 120.

**SET-01 Cài đặt (P0)**

- Nhóm: Thư viện (thư mục quét, thư mục loại trừ), Đọc (cử chỉ, vùng chạm, phím âm lượng), Hiển thị mặc định, TTS, Sao lưu, Giới thiệu.
- Ngôn ngữ giao diện: Tiếng Việt, Tiếng Anh ở bản 1.0; dùng per-app language của Android 13+.

**Freemium (quyết định kinh doanh, xem Câu hỏi mở):** nếu có bản trả phí, khóa ANN-03, ANN-04 (toàn app), UTL-02, SYN-01, DSP-05 qua Google Play Billing, mua một lần.

## Yêu cầu phi chức năng

Các ngưỡng dưới đây đo trên máy tham chiếu tầm trung (ví dụ Samsung Galaxy A35, 6 GB RAM) và là điều kiện phát hành.

| Mã | Hạng mục | Yêu cầu |
| --- | --- | --- |
| NFR-01 | Khởi động | Cold start tới thư viện ≤ 1,5 giây; dùng Baseline Profiles |
| NFR-02 | Mở sách | EPUB 5 MB ≤ 2 giây; PDF 100 MB trang đầu ≤ 1,5 giây; mở lại từ cache ≤ 1 giây |
| NFR-03 | Mượt | Lật trang, cuộn, zoom ở 60 fps; tỷ lệ khung hình giật < 1% |
| NFR-04 | Bộ nhớ | Đỉnh RAM ≤ 300 MB khi đọc PDF lớn; không rò rỉ (LeakCanary sạch) |
| NFR-05 | Ổn định | Crash-free users ≥ 99,5%; ANR < 0,2% |
| NFR-06 | Pin | TTS nền 1 giờ tiêu tốn ≤ 5% pin |
| NFR-07 | Kích thước app | APK/AAB tải về ≤ 30 MB mỗi ABI (có thư viện native) |
| NFR-08 | Offline & riêng tư | Mọi tính năng trừ đồng bộ chạy không mạng; không quảng cáo, không bắt đăng ký; analytics chỉ gửi crash/hiệu năng ẩn danh, có nút tắt |
| NFR-09 | Bảo toàn file | App không bao giờ sửa hoặc sao chép file sách gốc (trừ khi người dùng chọn xóa) |
| NFR-10 | Trợ năng | TalkBack đọc được thư viện và menu; vùng chạm ≥ 48 dp; tương phản WCAG AA |
| NFR-11 | Thiết bị | Điện thoại, máy tính bảng, máy gập; layout thích ứng theo window size class |
| NFR-12 | Bảo mật | Kiểm tra đường dẫn trong ZIP (chống zip-slip); WebView đọc sách tắt JavaScript từ nội dung sách, chặn tải tài nguyên mạng; parser native chạy có fuzz test |

## Mô hình dữ liệu

Trục của mô hình là `Book` định danh bằng fingerprint; đường dẫn file chỉ là thuộc tính có thể thay đổi. Mọi bảng dữ liệu người dùng có `uuid`, `updatedAt`, `deleted` để phục vụ sao lưu và đồng bộ.

| Bảng (Room) | Trường chính | Ghi chú |
| --- | --- | --- |
| `book` | id, fingerprint (unique), title, language, format, seriesId, seriesIndex, coverPath, status (UNREAD/READING/FINISHED), favorite, addedAt, lastOpenedAt, hidden | Một dòng cho mỗi sách logic |
| `book_file` | id, bookId, uri, path, size, mtime, archiveEntry, missingSince | Nhiều file cùng fingerprint = bản sao (LIB-05) |
| `author`, `book_author` | id, name, sortName; bookId + authorId | Quan hệ n–n |
| `series` | id, name |  |
| `collection`, `book_collection` | id, name, sortOrder; bookId + collectionId | LIB-04 |
| `reading_progress` | bookId, locator (JSON), progression 0–1, updatedAt | Một dòng mỗi sách |
| `annotation` | uuid, bookId, type (BOOKMARK/HIGHLIGHT/NOTE), startLocator, endLocator, text, contextBefore, contextAfter, color, note, createdAt, updatedAt, deleted | ANN-01..04 |
| `page_history` | bookId, locator, createdAt | NAV-01, giới hạn 50 mục/sách |
| `book_settings` | bookId, JSON ghi đè cài đặt hiển thị | DSP-\* |
| `book_fts`, `annotation_fts` | FTS4 trên title/author và text/note | LIB-06, ANN-04 |
| `sync_change` | entity, uuid, op, payload, timestamp, synced | SYN-01 |

**Locator** theo chuẩn Readium: `{href, type, locations: {progression, totalProgression, position, cssSelector?, page?}, text: {before, highlight, after}}`. Với PDF/DjVu, `page` + toạ độ chuẩn hóa 0–1.

## Hợp đồng code (Kotlin)

Các chữ ký dưới đây được tạo ở giai đoạn 0 (T0.5) và cố định; mọi module sau đó code theo chúng, nên nhiều agent có thể làm song song mà không đụng nhau.

**Quy ước chung**

- Package: `ze.ebooks.reader.zddt3.<lớp>.<module>`, ví dụ `ze.ebooks.reader.zddt3.engine.pdf`, `ze.ebooks.reader.zddt3.feature.reader`.
- Lỗi nghiệp vụ trả về qua `Res<T>`, không ném exception ra ngoài module; `CancellationException` luôn được ném lại.
- I/O chạy trên dispatcher inject bằng `@IoDispatcher`; code native của mỗi tài liệu chạy trên một dispatcher đơn luồng riêng.
- Không dùng `GlobalScope`, `runBlocking` (trừ test), `!!` trong code sản phẩm.

**`:core:model`**

```kotlin
enum class BookFormat { EPUB, PDF, TXT, FB2, MOBI, AZW3, DOCX, ODT, DOC, RTF, DJVU, CHM }
enum class ReadingStatus { UNREAD, READING, FINISHED }
enum class Theme { DAY, NIGHT, SEPIA, CONSOLE }

@JvmInline value class Fingerprint(val hex: String) // 40 ký tự hex, SHA-1

sealed interface Res<out T> {
    data class Ok<T>(val value: T) : Res<T>
    data class Err(val error: ReaderError) : Res<Nothing>
}

sealed interface ReaderError {
    data object FileNotFound : ReaderError
    data object PermissionDenied : ReaderError
    data object DrmProtected : ReaderError
    data object PasswordRequired : ReaderError
    data object OutOfMemory : ReaderError
    data class Corrupted(val detail: String) : ReaderError
    data class UnsupportedFormat(val mimeOrExt: String?) : ReaderError
}

/** Vị trí độc lập bố cục, tương thích Readium Locator. */
data class Locator(
    val href: String,               // reflow: đường dẫn chương; fixed: "page"
    val mediaType: String,
    val progression: Double,        // 0..1 trong href
    val totalProgression: Double,   // 0..1 toàn sách
    val page: Int? = null,          // chỉ PDF/DjVu, đếm từ 1
    val textBefore: String? = null, // 50 ký tự, dùng để neo lại
    val textHighlight: String? = null,
    val textAfter: String? = null,
)

data class TocItem(val title: String, val locator: Locator, val children: List<TocItem> = emptyList())

data class BookMetadata(
    val title: String,
    val authors: List<String>,
    val language: String?,
    val series: String?,
    val seriesIndex: Float?,
)

data class ReaderSettings(
    val theme: Theme = Theme.DAY,
    val fontFamily: String? = null,   // null = font mặc định của sách
    val fontSizeSp: Int = 18,         // 12..40
    val fontWeight: Int = 400,        // 300..700
    val lineHeight: Float = 1.4f,     // 1.0..2.5
    val marginDp: Int = 16,           // 0..64
    val justify: Boolean = true,
    val hyphenate: Boolean = false,
    val scroll: Boolean = false,      // false = lật trang
    val twoPageLandscape: Boolean = true,
)
```

**`:engine:api`**

```kotlin
sealed interface BookSource {
    data class Content(val uri: android.net.Uri) : BookSource
    data class ZipEntry(val archive: android.net.Uri, val entryPath: String) : BookSource
}

interface DocumentEngine {
    val formats: Set<BookFormat>
    suspend fun readMetadata(source: BookSource, format: BookFormat): Res<BookMetadata>
    suspend fun open(source: BookSource, format: BookFormat): Res<Publication>
}

interface Publication : AutoCloseable {
    val metadata: BookMetadata
    val toc: List<TocItem>
    val isFixedLayout: Boolean
    suspend fun cover(maxWidthPx: Int): android.graphics.Bitmap?
    /** NAV-04: trả kết quả dần, huỷ được bằng cách huỷ collector. */
    fun search(query: String, ignoreDiacritics: Boolean): Flow<SearchHit>
    fun createNavigator(initial: Locator?, settings: ReaderSettings): ReaderNavigator
}

data class SearchHit(val locator: Locator, val chapterTitle: String?, val snippet: String)
data class TextSelection(val locator: Locator, val text: String)
data class Decoration(val id: String, val locator: Locator, val style: Style, val colorArgb: Int) {
    enum class Style { HIGHLIGHT, UNDERLINE, SEARCH_HIT, TTS_SENTENCE }
}
sealed interface NavigatorEvent {
    data object CenterTapped : NavigatorEvent
    data class FootnoteRequested(val html: String) : NavigatorEvent
    data class ExternalLink(val url: String) : NavigatorEvent
}

interface ReaderNavigator {
    val currentLocator: StateFlow<Locator>
    val selection: StateFlow<TextSelection?>
    val events: Flow<NavigatorEvent>
    @Composable fun Content(modifier: Modifier)
    suspend fun go(locator: Locator, animated: Boolean = false): Boolean
    fun goForward(): Boolean
    fun goBackward(): Boolean
    fun submitSettings(settings: ReaderSettings)
    fun setDecorations(group: String, decorations: List<Decoration>)
    fun clearSelection()
}

/** Chuyển định dạng reflow bất kỳ sang EPUB 3 nội bộ để Readium hiển thị. */
interface BookConverter {
    val inputFormats: Set<BookFormat>
    val version: Int // tăng khi đổi output → cache cũ bị bỏ
    suspend fun convert(input: java.io.InputStream, format: BookFormat, output: java.io.File): Res<Unit>
}
```

**`:domain` — repository**

```kotlin
interface LibraryRepository {
    fun observeBooks(query: LibraryQuery): Flow<List<BookSummary>>
    suspend fun scan(incremental: Boolean = true): ScanReport
    suspend fun setStatus(bookId: Long, status: ReadingStatus)
    suspend fun setFavorite(bookId: Long, favorite: Boolean)
    suspend fun hide(bookId: Long)
    suspend fun deleteFile(bookId: Long): Res<Unit>
}

interface ProgressRepository {
    fun observe(bookId: Long): Flow<Locator?>
    suspend fun save(bookId: Long, locator: Locator) // nơi gọi debounce 1 giây
}

interface AnnotationRepository {
    fun observe(bookId: Long): Flow<List<Annotation>>
    suspend fun upsert(annotation: Annotation)
    suspend fun softDelete(uuid: String)   // Undo trong 5 giây
    suspend fun restore(uuid: String)
    suspend fun exportMarkdown(bookId: Long, out: java.io.OutputStream)
}
```

**Fingerprint (LIB-05)** — thuật toán PHẢI cố định vì dữ liệu người dùng gắn vào nó: SHA-1 của chuỗi byte = kích thước file (8 byte, big-endian) + 64 KiB đầu + 64 KiB cuối; file nhỏ hơn 128 KiB thì dùng toàn bộ file thay cho hai đoạn.

## Màn hình & điều hướng

App có 9 đích điều hướng dùng Navigation Compose type-safe (route là `@Serializable` class); mỗi màn hình có một ViewModel phát ra một `StateFlow<UiState>` duy nhất.

| Route | Màn hình | ViewModel | Nội dung chính | Spec |
| --- | --- | --- | --- | --- |
| `Onboarding` | Xin quyền, chọn thư mục sách (SAF) | `OnboardingViewModel` | Chỉ hiện lần đầu hoặc khi mất quyền | LIB-01 |
| `Library` | Thư viện (màn hình gốc) | `LibraryViewModel` | Tab, lưới/danh sách, tìm kiếm, sắp xếp, trạng thái quét | LIB-01..06 |
| `BookList(kind, key)` | Danh sách lọc theo tác giả / bộ / bộ sưu tập / thư mục | `BookListViewModel` | `kind` ∈ AUTHOR, SERIES, COLLECTION, FOLDER | LIB-02, LIB-04 |
| `BookDetails(bookId)` | Chi tiết sách | `BookDetailsViewModel` | Metadata (sửa được), bản sao, bộ sưu tập, xóa/ẩn | LIB-02..05 |
| `Reader(bookId, locator?)` | Trình đọc | `ReaderViewModel` | Navigator, menu, thanh tiến độ, các panel | RDR, DSP, NAV, ANN |
| `Annotations` | Trích dẫn toàn app | `AnnotationsViewModel` | Lọc theo sách/màu, tìm kiếm, xuất | ANN-04 |
| `Settings` | Cài đặt | `SettingsViewModel` | Các nhóm cài đặt | SET-01 |
| `Backup` | Sao lưu / khôi phục | `BackupViewModel` | Xuất, nhập, lịch tự sao lưu | BAK-01 |
| `About` | Giới thiệu, giấy phép mã nguồn mở | — | Danh sách license | Checklist phát hành |

Intent `ACTION_VIEW` từ app khác (RDR-07) → nhập sách vào thư viện → mở thẳng `Reader(bookId)`; nút Back quay về app gọi.

**Trạng thái Trình đọc** — các panel là bottom sheet trong cùng route, không phải route riêng:

```kotlin
sealed interface ReaderUiState {
    data object Loading : ReaderUiState
    data class Error(val error: ReaderError) : ReaderUiState
    data class Ready(
        val title: String,
        val navigator: ReaderNavigator,
        val settings: ReaderSettings,
        val chromeVisible: Boolean,      // thanh trên/dưới
        val panel: ReaderPanel?,         // null = không mở panel nào
        val pageInfo: PageInfo,          // NAV-03
        val isBookmarked: Boolean,       // ANN-01
    ) : ReaderUiState
}
enum class ReaderPanel { DISPLAY, CONTENTS, SEARCH, TTS }
data class PageInfo(val page: Int?, val totalPages: Int?, val pagesLeftInChapter: Int?, val percent: Int)
```

**Cử chỉ mặc định trong Trình đọc:** chạm 30% mép trái = trang trước, 30% mép phải = trang sau, 40% giữa = ẩn/hiện menu; nhấn giữ = chọn chữ; chụm hai ngón = phóng to (PDF/DjVu).

## Kịch bản kiểm thử chấp nhận

18 kịch bản dưới đây biến AC của các spec P0 thành test tự động; task chỉ xong khi test mang đúng mã AT chạy xanh. Loại test: **U** = unit (JVM), **I** = instrumented trên emulator, **B** = Macrobenchmark trên máy thật.

| ID | Spec | Kịch bản (Cho → Khi → Thì) | Loại · lớp test |
| --- | --- | --- | --- |
| AT-01 | LIB-01 | Thư mục SAF có 3 EPUB, 2 PDF, 1 TXT, 1 JPG → quét đầy đủ → thư viện có đúng 6 sách, mỗi sách có tiêu đề, JPG bị bỏ qua | I · `LibraryScannerTest` |
| AT-02 | LIB-01 | 1.000 file sách → quét → xong dưới 30 giây, không frame nào trên Main quá 100 ms | B · `ScanBenchmark` |
| AT-03 | LIB-05 | Cùng một file ở 2 thư mục → quét → 1 sách, 2 dòng `book_file` | U · `DuplicateDetectionTest` |
| AT-04 | LIB-05, SYN-02 | Sách có tiến độ 42% và 3 trích dẫn → file bị chuyển sang thư mục khác rồi quét lại → cùng `bookId`, tiến độ và 3 trích dẫn còn nguyên | I · `FileMoveRecoveryTest` |
| AT-05 | LIB-03 | Sách UNREAD → mở trong Trình đọc → trạng thái thành READING | U · `ReaderViewModelTest` |
| AT-06 | LIB-06 | 10.000 sách trong DB → tìm “tolstoy” → có kết quả trong 100 ms | I · `LibrarySearchPerfTest` |
| AT-07 | FMT-01 | EPUB bị cắt cụt → mở → `ReaderUiState.Error(Corrupted)`, app không crash | U · `EpubEngineTest` |
| AT-08 | FMT-01 | TXT tiếng Việt mã Windows-1258 và UTF-16 → mở → hiển thị đúng dấu, tách đúng chương “Chương 1”.. “Chương 3” | U · `TxtConverterTest` |
| AT-09 | RDR-01, NFR-02 | EPUB 5 MB → mở lần đầu → trang đầu hiện trong 2 giây; mở lại trong 1 giây | B · `OpenBookBenchmark` |
| AT-10 | RDR-01 | Đang ở 37% → chuyển lật trang sang cuộn dọc → `totalProgression` lệch dưới 0,001 | I · `ReadingModeSwitchTest` |
| AT-11 | RDR-05, NFR-04 | PDF 2.000 trang → lướt nhanh qua 100 trang → đỉnh bộ nhớ (PSS) dưới 300 MB | B · `PdfMemoryBenchmark` |
| AT-12 | RDR-07 | App khác gửi `ACTION_VIEW` với `content://` EPUB → Trình đọc mở ở trang đầu, sách xuất hiện trong thư viện | I · `OpenFromIntentTest` |
| AT-13 | ANN-02, DSP-02 | Trích dẫn ở chương 3 → đổi cỡ chữ 18 → 28 rồi mở lại sách → vùng tô phủ đúng đoạn văn cũ | I · `AnnotationAnchoringTest` |
| AT-14 | ANN-01 | Thêm bookmark → kill app rồi mở lại → bookmark còn, có đoạn trích 100 ký tự | I · `BookmarkPersistenceTest` |
| AT-15 | ANN-02 | Xóa trích dẫn → bấm Hoàn tác trong 5 giây → trích dẫn trở lại đúng vị trí | U · `AnnotationUndoTest` |
| AT-16 | NAV-01 | Nhảy tới chương 5 qua mục lục → bấm Quay lại → về đúng vị trí trước khi nhảy | I · `PageHistoryTest` |
| AT-17 | NAV-04 | Sách 1.000 trang, tìm “nguoi” bỏ dấu → khớp “người”; kết quả đầu tiên trong 1 giây; huỷ được giữa chừng | U · `InBookSearchTest` |
| AT-18 | SYN-02 | Đọc tới 63% → thoát Trình đọc, kill app → mở lại sách → về đúng 63% | I · `ProgressRestoreTest` |

Spec P1/P2 thêm kịch bản AT mới theo cùng mẫu trong chính PR hiện thực chúng, đánh số tiếp từ AT-19.

## Dữ liệu test (fixtures)

File nhỏ (dưới 1 MB) được sinh bằng script và commit; file lớn sinh lúc chạy test, không commit; corpus thực tế do người cung cấp. Nội dung fixture PHẢI là văn bản tự viết hoặc thuộc phạm vi công cộng — không đưa sách có bản quyền vào repo.

- Vị trí: `core/testing/src/main/resources/fixtures/` (unit test) và `core/testing/src/main/assets/fixtures/` (instrumented).
- Script sinh: `tools/fixtures/make_fixtures.py` (Python 3; ebooklib, reportlab, python-docx, odfpy), chạy bằng `./gradlew :core:testing:generateFixtures`.

| File | Dùng cho | Cách có | Commit? |
| --- | --- | --- | --- |
| `tiny.epub` — 3 chương, mục lục 2 cấp, 1 footnote, 1 ảnh | AT-07, AT-13, AT-16, RDR-03 | Script | Có |
| `truncated.epub` — 60% byte đầu của `tiny.epub` | AT-07 | Script | Có |
| `vi-cp1258.txt`, `vi-utf16.txt` — 3 chương tiếng Việt | AT-08 | Script | Có |
| `small.pdf` — 10 trang có lớp text, có outline | Test engine PDF | Script | Có |
| `sample.fb2`, `sample.docx`, `sample.odt` | Bộ chuyển đổi giai đoạn 2 | Script | Có |
| `sample.mobi`, `sample.azw3` | Bộ chuyển đổi MOBI | Người tạo từ `tiny.epub` bằng Calibre `ebook-convert` | Có |
| `large-5mb.epub` | AT-09 | Script, lặp nội dung | Không |
| `book-1000p.txt` | AT-17 | Script | Không |
| `big-2000p.pdf` | AT-11 | Script | Không |
| `scan-1000/` — 1.000 file nhỏ nhiều định dạng | AT-02 | Script | Không |
| Corpus thực tế ≥ 200 file | Golden test T2.9 | Người cung cấp (Project Gutenberg, Wikisource); đường dẫn khai báo bằng `fixtures.corpus.dir` trong `local.properties`; test tự bỏ qua nếu thiếu | Không |

## Ngoài phạm vi & câu hỏi mở

**Ngoài phạm vi bản 1.0**

- Cửa hàng sách, bán sách, catalog OPDS.
- Mở sách có DRM (Adobe ADEPT, Kindle DRM, Readium LCP).
- Chỉnh sửa nội dung tài liệu, ký PDF, điền form PDF.
- Đọc truyện tranh CBZ/CBR, audiobook.
- Ứng dụng iOS, web, đồng bộ qua máy chủ riêng.

**Câu hỏi mở**

- [x] Mô hình kinh doanh: miễn phí hoàn toàn, hay miễn phí + Premium mua một lần như ReadEra? — mặc định: miễn phí hoàn toàn.
- [x] Mã nguồn đóng hay mở? DjVuLibre (GPL-2) và MuPDF (AGPL) buộc mở mã nếu nhúng. — mặc định: đóng mã, hoãn DjVu.
- [x] Có xin quyền `MANAGE_EXTERNAL_STORAGE` và giải trình với Google Play không? — mặc định: không, chỉ SAF + MediaStore.
- [ ] Ngôn ngữ giao diện ngoài Tiếng Việt và Tiếng Anh? — mặc định: chỉ hai ngôn ngữ này.
- [ ] Có cần hỗ trợ Android TV / Chromebook không? — mặc định: không.
- [ ] Thương hiệu: tên app, icon, bảng màu (không dùng tên hay giao diện của ReadEra). — package đã chốt `ze.ebooks.reader.zddt3`; tên hiển thị tạm “readEbooks”, màu Material 3 mặc định; icon chưa có.

**Nguồn**

- [ReadEra trên Google Play](https://play.google.com/store/apps/details?id=org.readera&hl=en)
- [ReadEra Premium](https://readera.org/premium)
- [ReadEra Premium — mô tả tính năng (fanli)](https://app.fanli.com/app/readera-premium-ebook-reader)
- [ReadEra Premium — đồng bộ Google Drive (clickyourapp)](https://clickyourapp.com/gb/charts/google-play/org.readera.premium/)
