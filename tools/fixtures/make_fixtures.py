#!/usr/bin/env python3
"""Generate the readEbooks test fixtures (docs/specs.md, "Dữ liệu test (fixtures)").

Usage (normally via ./gradlew :core:testing:generateFixtures):

    tools/fixtures/.venv/bin/python -I tools/fixtures/make_fixtures.py [--small | --large | --all]

--small (default) writes the committed fixtures to core/testing/src/main/resources/fixtures/.
--large writes the big, uncommitted fixtures to core/testing/src/main/resources/fixtures/generated/
(gitignored).

All text is original, written for this project (no copyrighted material). Output is
deterministic: fixed timestamps and identifiers, seeded randomness and ZIP entries with a
fixed date. See tools/fixtures/README.md for format notes and byte-stability caveats.
"""

from __future__ import annotations

import argparse
import base64
import io
import random
import re
import struct
import sys
import unicodedata
import zipfile
import zlib
from dataclasses import dataclass, field
from pathlib import Path
from xml.sax.saxutils import escape

REPO_ROOT = Path(__file__).resolve().parents[2]
DEFAULT_OUT = REPO_ROOT / "core" / "testing" / "src" / "main" / "resources" / "fixtures"

# Fixed values that keep regenerated files byte-identical.
ZIP_DATE = (2026, 1, 1, 0, 0, 0)
MODIFIED_ISO = "2026-01-01T00:00:00Z"
BOOK_UUID = "urn:uuid:5f0c6f4e-6b1a-4c39-9a51-0d7e2b3c4a10"
SEED = 20261212

SMALL_FIXTURES = [
    "tiny.epub",
    "truncated.epub",
    "vi-cp1258.txt",
    "vi-utf16.txt",
    "small.pdf",
    "sample.fb2",
    "sample.docx",
    "sample.odt",
]


# --------------------------------------------------------------------------------------------
# Original text (self-written for this project).
# --------------------------------------------------------------------------------------------

@dataclass
class Section:
    title: str
    paragraphs: list[str]
    anchor: str = ""


@dataclass
class Chapter:
    title: str
    paragraphs: list[str]
    sections: list[Section] = field(default_factory=list)


BOOK_TITLE = "Chuyện Nhỏ Bên Bờ Sông"
BOOK_AUTHOR = "Nhóm readEbooks"

CHAPTERS = [
    Chapter(
        title="Chương 1. Buổi sáng ở bến đò",
        paragraphs=[
            "Trời vừa hửng sáng, sương còn đọng trên những tàu lá chuối sau nhà. "
            "Bà Tư đã nhóm bếp, mùi khói rơm quyện với mùi cơm mới thơm cả một góc xóm.",
            "Ở bến đò, ông lái đò già ngồi vấn thuốc, mắt nhìn ra dòng sông đục ngầu phù sa. "
            "Ông bảo nước năm nay lên sớm, mùa màng chắc sẽ khá hơn năm ngoái.",
        ],
        sections=[
            Section(
                title="1.1. Người khách lạ",
                anchor="s1-1",
                paragraphs=[
                    "Một người khách lạ đeo chiếc ba lô cũ bước xuống đò. Anh hỏi đường lên chợ huyện, "
                    "giọng nói pha chút âm điệu miền Trung.",
                    "Những đứa trẻ đứng trên bờ tò mò nhìn theo, thì thầm đoán xem anh từ đâu tới.",
                ],
            ),
            Section(
                title="1.2. Chiếc đồng hồ quả quýt",
                anchor="s1-2",
                paragraphs=[
                    "Khi đò cập bến bên kia, người khách móc ra chiếc đồng hồ quả quýt bằng đồng, "
                    "nắp đã mòn vẹt. Anh nói đó là kỷ vật duy nhất ông nội để lại.",
                    "Ông lái đò gật đầu, không hỏi thêm. Trên sông này, ai cũng mang theo một câu chuyện riêng.",
                ],
            ),
        ],
    ),
    Chapter(
        title="Chương 2. Phiên chợ quê",
        paragraphs=[
            "Chợ huyện họp từ tinh mơ. Tiếng rao hàng, tiếng cười nói, tiếng gà vịt kêu inh ỏi "
            "làm cho cả con đường đất đỏ như bừng tỉnh.",
            "Người khách dừng lại trước sạp sách cũ của cô Hạnh. Những cuốn sách ố vàng xếp chồng lên nhau, "
            "gáy sách in đủ thứ chữ.",
        ],
        sections=[
            Section(
                title="2.1. Cuốn sổ tay",
                anchor="s2-1",
                paragraphs=[
                    "Anh tìm thấy một cuốn sổ tay bìa da, bên trong là những dòng chữ viết tay nghiêng nghiêng. "
                    "Trang đầu ghi một địa chỉ ở làng bên kia sông.",
                    "Cô Hạnh kể cuốn sổ được một ông lão gửi bán từ mùa nước nổi năm trước.",
                ],
            ),
        ],
    ),
    Chapter(
        title="Chương 3. Trở về",
        paragraphs=[
            "Chiều xuống, nắng vàng trải dài trên mặt sông. Người khách quay lại bến đò, "
            "tay cầm cuốn sổ tay và chiếc đồng hồ quả quýt.",
            "Anh kể cho ông lái đò nghe về địa chỉ trong cuốn sổ. Ông lặng đi một lúc rồi bảo: "
            "đó chính là căn nhà cũ của gia đình ông, đã bỏ hoang từ lâu.",
            "Hai người ngồi bên nhau cho đến khi mặt trời khuất hẳn sau rặng tre. "
            "Câu chuyện về những người đã đi xa cứ thế được kể tiếp, chậm rãi như dòng nước.",
            "Đêm ấy, xóm nhỏ bên bờ sông sáng đèn muộn hơn mọi ngày. "
            "Người ta bảo, có những cuộc gặp gỡ tưởng tình cờ nhưng thật ra đã được chờ đợi rất lâu.",
            "Sáng hôm sau, người khách không đi nữa. Anh ở lại giúp ông lái đò sửa lại mái nhà, "
            "và chiếc đồng hồ quả quýt lại bắt đầu chạy.",
        ],
    ),
]

FOOTNOTE_TEXT = "Mùa nước nổi: thời kỳ nước sông dâng cao hằng năm ở đồng bằng, thường từ tháng bảy đến tháng mười một."

ENGLISH_PARAGRAPHS = [
    "The river was calm that morning, and the ferryman counted the passengers twice before leaving the bank.",
    "A small market grew along the road every Sunday, selling fruit, rice, old books and hand-made tools.",
    "Nobody remembered who had planted the bamboo hedge, but everyone agreed it was older than the village school.",
    "Letters arrived once a week, carried in a canvas bag that smelled of rain and diesel.",
    "The old notebook listed names, dates and short notes about the weather, written in careful handwriting.",
]

VI_WORDS = (
    "người nhà sông nước đò bến chợ sách cây tre lúa đồng làng xóm trời mây gió mưa nắng chiều sáng "
    "đêm trăng sao đường phố quê hương mẹ cha con em anh chị bạn thầy trò học đọc viết kể chuyện "
    "nhớ thương vui buồn yêu mến đi về đến ở lại ngồi đứng nhìn nghe nói cười khóc hát mùa xuân hạ thu đông"
).split()


def vi_sentences(rng: random.Random, count: int) -> list[str]:
    out = []
    for _ in range(count):
        words = [rng.choice(VI_WORDS) for _ in range(rng.randint(8, 18))]
        out.append(" ".join(words).capitalize() + ".")
    return out


def vi_paragraph(rng: random.Random, sentences: int = 5) -> str:
    return " ".join(vi_sentences(rng, sentences))


# --------------------------------------------------------------------------------------------
# Helpers.
# --------------------------------------------------------------------------------------------

def make_png(width: int, height: int) -> bytes:
    """A small deterministic RGB PNG (gradient with a river-like band), stdlib only."""
    rows = bytearray()
    for y in range(height):
        rows.append(0)  # filter: none
        for x in range(width):
            if abs(y - height // 2 - (x % 16) // 4) < height // 8:
                rows += bytes((40, 110, 200))
            else:
                rows += bytes((200 - y * 100 // height, 220 - x * 60 // width, 120))

    def chunk(kind: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(bytes(rows), 9)) + chunk(
        b"IEND", b""
    )


class StableZip:
    """ZipFile wrapper writing entries with a fixed date and permissions."""

    def __init__(self, target, mode: str = "w"):
        self.zf = zipfile.ZipFile(target, mode)

    def write(self, name: str, data: bytes | str, compress: bool = True) -> None:
        if isinstance(data, str):
            data = data.encode("utf-8")
        info = zipfile.ZipInfo(name, date_time=ZIP_DATE)
        info.compress_type = zipfile.ZIP_DEFLATED if compress else zipfile.ZIP_STORED
        info.create_system = 3
        info.external_attr = 0o100644 << 16
        self.zf.writestr(info, data, compresslevel=9 if compress else None)

    def tell(self) -> int:
        return self.zf.fp.tell()

    def close(self) -> None:
        self.zf.close()


def normalize_zip(path: Path) -> None:
    """Rewrite a ZIP produced by a third-party library with fixed entry dates (order preserved)."""
    with zipfile.ZipFile(path) as src:
        entries = [(info, src.read(info)) for info in src.infolist()]
    out = StableZip(path)
    for info, data in entries:
        out.write(info.filename, data, compress=info.compress_type != zipfile.ZIP_STORED)
    out.close()


def write_bytes(path: Path, data: bytes) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)


# --------------------------------------------------------------------------------------------
# EPUB 3 (hand-built for full control over noteref/aside, mimetype order and determinism).
# --------------------------------------------------------------------------------------------

XHTML_HEAD = (
    '<?xml version="1.0" encoding="utf-8"?>\n<!DOCTYPE html>\n'
    '<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops" '
    'lang="{lang}" xml:lang="{lang}">\n<head>\n<meta charset="utf-8"/>\n<title>{title}</title>\n'
    '<link rel="stylesheet" type="text/css" href="style.css"/>\n</head>\n<body>\n'
)
XHTML_TAIL = "</body>\n</html>\n"

CSS = (
    "body { font-family: serif; line-height: 1.5; margin: 0 5%; }\n"
    "h1 { font-size: 1.6em; } h2 { font-size: 1.25em; }\n"
    "aside.footnote { font-size: 0.85em; border-top: 1px solid #888; margin-top: 2em; }\n"
    "img { max-width: 100%; }\n"
)

CONTAINER_XML = (
    '<?xml version="1.0" encoding="UTF-8"?>\n'
    '<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">\n'
    '  <rootfiles>\n'
    '    <rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/>\n'
    '  </rootfiles>\n'
    '</container>\n'
)


@dataclass
class EpubDoc:
    file: str
    title: str
    body: str
    toc_children: list[tuple[str, str]] = field(default_factory=list)  # (title, fragment)


def build_epub(
    title: str,
    author: str,
    identifier: str,
    docs: list[EpubDoc],
    images: dict[str, bytes],
    lang: str = "vi",
    cover_image: str | None = None,
    target=None,
) -> bytes | None:
    """Write an EPUB 3 (with an EPUB 2 NCX for older readers). Returns bytes when target is None."""
    buffer = io.BytesIO() if target is None else None
    z = StableZip(buffer if buffer is not None else target)
    z.write("mimetype", "application/epub+zip", compress=False)
    z.write("META-INF/container.xml", CONTAINER_XML)
    z.write("OEBPS/style.css", CSS)
    for name, data in images.items():
        z.write(f"OEBPS/images/{name}", data, compress=False)
    for doc in docs:
        z.write(f"OEBPS/{doc.file}", XHTML_HEAD.format(lang=lang, title=escape(doc.title)) + doc.body + XHTML_TAIL)

    # Navigation document (EPUB 3) with nested <ol> for the second TOC level.
    nav_items = []
    for doc in docs:
        item = f'      <li><a href="{doc.file}">{escape(doc.title)}</a>'
        if doc.toc_children:
            item += "\n        <ol>\n"
            item += "".join(
                f'          <li><a href="{doc.file}#{frag}">{escape(t)}</a></li>\n' for t, frag in doc.toc_children
            )
            item += "        </ol>\n      "
        nav_items.append(item + "</li>\n")
    nav = (
        XHTML_HEAD.format(lang=lang, title="Mục lục")
        + '<nav epub:type="toc" id="toc">\n  <h1>Mục lục</h1>\n  <ol>\n'
        + "".join(nav_items)
        + "  </ol>\n</nav>\n"
        + XHTML_TAIL
    )
    z.write("OEBPS/nav.xhtml", nav)

    # NCX (EPUB 2 fallback), nested navPoints.
    play = 0
    points = []
    for doc in docs:
        play += 1
        point = (
            f'    <navPoint id="np{play}" playOrder="{play}">\n'
            f"      <navLabel><text>{escape(doc.title)}</text></navLabel>\n"
            f'      <content src="{doc.file}"/>\n'
        )
        for t, frag in doc.toc_children:
            play += 1
            point += (
                f'      <navPoint id="np{play}" playOrder="{play}">\n'
                f"        <navLabel><text>{escape(t)}</text></navLabel>\n"
                f'        <content src="{doc.file}#{frag}"/>\n'
                "      </navPoint>\n"
            )
        points.append(point + "    </navPoint>\n")
    ncx = (
        '<?xml version="1.0" encoding="UTF-8"?>\n'
        '<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">\n'
        f'  <head>\n    <meta name="dtb:uid" content="{identifier}"/>\n    <meta name="dtb:depth" content="2"/>\n'
        '    <meta name="dtb:totalPageCount" content="0"/>\n    <meta name="dtb:maxPageNumber" content="0"/>\n  </head>\n'
        f"  <docTitle><text>{escape(title)}</text></docTitle>\n"
        "  <navMap>\n" + "".join(points) + "  </navMap>\n</ncx>\n"
    )
    z.write("OEBPS/toc.ncx", ncx)

    manifest = [
        '    <item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>',
        '    <item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>',
        '    <item id="css" href="style.css" media-type="text/css"/>',
    ]
    for i, name in enumerate(images, start=1):
        props = ' properties="cover-image"' if name == cover_image else ""
        manifest.append(f'    <item id="img{i}" href="images/{name}" media-type="image/png"{props}/>')
    for i, doc in enumerate(docs, start=1):
        manifest.append(f'    <item id="doc{i}" href="{doc.file}" media-type="application/xhtml+xml"/>')
    spine = "\n".join(f'    <itemref idref="doc{i}"/>' for i in range(1, len(docs) + 1))
    cover_meta = ""
    if cover_image is not None:
        cover_meta = f'    <meta name="cover" content="img{list(images).index(cover_image) + 1}"/>\n'
    opf = (
        '<?xml version="1.0" encoding="UTF-8"?>\n'
        '<package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="bookid" xml:lang="'
        + lang
        + '">\n'
        '  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">\n'
        f'    <dc:identifier id="bookid">{identifier}</dc:identifier>\n'
        f"    <dc:title>{escape(title)}</dc:title>\n"
        f"    <dc:creator>{escape(author)}</dc:creator>\n"
        f"    <dc:language>{lang}</dc:language>\n"
        "    <dc:publisher>readEbooks test fixtures</dc:publisher>\n"
        "    <dc:rights>Original text written for the readEbooks project; free to use in tests.</dc:rights>\n"
        f'    <meta property="dcterms:modified">{MODIFIED_ISO}</meta>\n'
        + cover_meta
        + "  </metadata>\n  <manifest>\n"
        + "\n".join(manifest)
        + '\n  </manifest>\n  <spine toc="ncx">\n'
        + spine
        + "\n  </spine>\n</package>\n"
    )
    z.write("OEBPS/content.opf", opf)
    z.close()
    return buffer.getvalue() if buffer is not None else None


def paragraphs_html(paragraphs: list[str]) -> str:
    return "".join(f"<p>{escape(p)}</p>\n" for p in paragraphs)


def tiny_epub_docs() -> list[EpubDoc]:
    docs = []
    for index, chapter in enumerate(CHAPTERS, start=1):
        body = f'<section epub:type="chapter" id="ch{index}">\n<h1>{escape(chapter.title)}</h1>\n'
        body += paragraphs_html(chapter.paragraphs)
        if index == 1:
            body += (
                '<figure id="fig1">\n<img src="images/river.png" alt="Dòng sông buổi sáng"/>\n'
                "<figcaption>Hình 1. Dòng sông buổi sáng.</figcaption>\n</figure>\n"
            )
        for section in chapter.sections:
            body += f'<section id="{section.anchor}">\n<h2>{escape(section.title)}</h2>\n'
            paras = list(section.paragraphs)
            if section.anchor == "s2-1":
                # The one footnote: EPUB 3 noteref + aside.
                last = escape(paras.pop())
                body += paragraphs_html(paras)
                body += (
                    f'<p>{last}<a epub:type="noteref" href="#fn1" id="fnref1" role="doc-noteref">1</a></p>\n'
                )
            else:
                body += paragraphs_html(paras)
            body += "</section>\n"
        if index == 2:
            body += (
                '<aside epub:type="footnote" id="fn1" role="doc-footnote" class="footnote">\n'
                f'<p><a href="#fnref1">1</a>. {escape(FOOTNOTE_TEXT)}</p>\n</aside>\n'
            )
        body += "</section>\n"
        docs.append(
            EpubDoc(
                file=f"chapter{index}.xhtml",
                title=chapter.title,
                body=body,
                toc_children=[(s.title, s.anchor) for s in chapter.sections],
            )
        )
    return docs


RIVER_PNG = make_png(48, 32)


def make_tiny_epub() -> bytes:
    data = build_epub(
        title=BOOK_TITLE,
        author=BOOK_AUTHOR,
        identifier=BOOK_UUID,
        docs=tiny_epub_docs(),
        images={"river.png": RIVER_PNG},
        cover_image="river.png",
    )
    assert data is not None
    return data


# --------------------------------------------------------------------------------------------
# TXT (Windows-1258 and UTF-16).
# --------------------------------------------------------------------------------------------

VI_TONE_MARKS = {"̀", "́", "̃", "̉", "̣"}


def to_cp1258(text: str) -> bytes:
    """Encode Vietnamese text the way Windows-1258 expects.

    cp1258 has precomposed base letters (ă â ê ô ơ ư đ and some toned letters such as à á é)
    plus combining tone marks. For each character: use the precomposed form when cp1258 has it,
    otherwise the base letter with its vowel modifier composed, followed by the combining tone mark.
    """
    out = []
    for ch in unicodedata.normalize("NFC", text):
        try:
            out.append(ch.encode("cp1258"))
            continue
        except UnicodeEncodeError:
            pass
        decomposed = unicodedata.normalize("NFD", ch)
        tones = "".join(c for c in decomposed if c in VI_TONE_MARKS)
        base = unicodedata.normalize("NFC", "".join(c for c in decomposed if c not in VI_TONE_MARKS))
        out.append((base + tones).encode("cp1258"))  # raises if still unrepresentable
    return b"".join(out)


def vi_txt_text() -> str:
    lines = [BOOK_TITLE, BOOK_AUTHOR, ""]
    for index, chapter in enumerate(CHAPTERS, start=1):
        # Plain "Chương N" heading line (FMT-01 chapter pattern), followed by the chapter name.
        lines.append(f"Chương {index}")
        lines.append(chapter.title.split(". ", 1)[1])
        lines.append("")
        paragraphs = list(chapter.paragraphs)
        for section in chapter.sections:
            paragraphs += section.paragraphs
        for p in paragraphs:
            lines.append(p)
            lines.append("")
    return "\r\n".join(lines)


def make_vi_txt() -> tuple[bytes, bytes]:
    text = vi_txt_text()
    cp1258 = to_cp1258(text)
    decoded = unicodedata.normalize("NFC", cp1258.decode("cp1258"))
    if decoded != unicodedata.normalize("NFC", text):
        raise AssertionError("cp1258 round-trip failed")
    utf16 = b"\xff\xfe" + text.encode("utf-16-le")  # little-endian with BOM
    return cp1258, utf16


# --------------------------------------------------------------------------------------------
# PDF (reportlab, invariant mode = fixed dates and document ID).
# --------------------------------------------------------------------------------------------

def make_pdf(path_or_buffer, pages: int, title: str, outline_every: int, sub_every: int) -> None:
    from reportlab.lib.pagesizes import A5
    from reportlab.lib.utils import simpleSplit
    from reportlab.pdfgen import canvas

    width, height = A5
    c = canvas.Canvas(path_or_buffer, pagesize=A5, invariant=1, pageCompression=1)
    c.setTitle(title)
    c.setAuthor(BOOK_AUTHOR)
    c.setSubject("readEbooks test fixture")
    c.setCreator("tools/fixtures/make_fixtures.py")
    c.setProducer("reportlab")
    rng = random.Random(SEED + pages)
    for page in range(1, pages + 1):
        key = f"p{page}"
        c.bookmarkPage(key)
        if (page - 1) % outline_every == 0:
            chapter = (page - 1) // outline_every + 1
            heading = f"Chapter {chapter}"
            c.addOutlineEntry(heading, key, level=0)
        elif (page - 1) % sub_every == 0:
            chapter = (page - 1) // outline_every + 1
            heading = f"Section {chapter}.{((page - 1) % outline_every) // sub_every}"
            c.addOutlineEntry(heading, key, level=1)
        else:
            heading = ""
        y = height - 50
        c.setFont("Helvetica-Bold", 14)
        c.drawString(40, y, heading or title)
        y -= 28
        c.setFont("Helvetica", 10)
        text = f"This is page {page} of {pages}. " + " ".join(
            ENGLISH_PARAGRAPHS[(page + i) % len(ENGLISH_PARAGRAPHS)] for i in range(3)
        )
        text += f" Marker word: river{page}. Random tag: {rng.randrange(10**6):06d}."
        for line in simpleSplit(text, "Helvetica", 10, width - 80):
            c.drawString(40, y, line)
            y -= 14
        c.setFont("Helvetica", 9)
        c.drawCentredString(width / 2, 30, str(page))
        c.showPage()
    c.showOutline()
    c.save()


def make_small_pdf() -> bytes:
    buffer = io.BytesIO()
    # 10 pages: Chapter 1..4 at pages 1, 4, 7, 10 (level 0); sections at pages 2, 3, 5, ... (level 1).
    make_pdf(buffer, pages=10, title="Small PDF fixture", outline_every=3, sub_every=1)
    return buffer.getvalue()


# --------------------------------------------------------------------------------------------
# FictionBook 2.
# --------------------------------------------------------------------------------------------

def fb2_paragraphs(paragraphs: list[str]) -> str:
    return "".join(f"      <p>{escape(p)}</p>\n" for p in paragraphs)


def make_fb2(title: str = BOOK_TITLE, book_id: str = "readebooks-fixture-fb2-0001", minimal: bool = False) -> bytes:
    sections = []
    chapters = CHAPTERS[:1] if minimal else CHAPTERS
    for index, chapter in enumerate(chapters, start=1):
        s = f"    <section>\n      <title><p>{escape(chapter.title)}</p></title>\n"
        if index == 1 and not minimal:
            s += '      <image l:href="#river.png"/>\n'
        s += fb2_paragraphs(chapter.paragraphs)
        for section in chapter.sections:
            s += f'      <section id="{section.anchor}">\n        <title><p>{escape(section.title)}</p></title>\n'
            paras = list(section.paragraphs)
            if section.anchor == "s2-1" and not minimal:
                last = escape(paras.pop())
                s += "".join(f"        <p>{escape(p)}</p>\n" for p in paras)
                s += f'        <p>{last}<a l:href="#n1" type="note">[1]</a></p>\n'
            else:
                s += "".join(f"        <p>{escape(p)}</p>\n" for p in paras)
            s += "      </section>\n"
        sections.append(s + "    </section>\n")
    notes = ""
    binary = ""
    coverpage = ""
    if not minimal:
        notes = (
            '  <body name="notes">\n    <title><p>Chú thích</p></title>\n'
            f'    <section id="n1">\n      <title><p>1</p></title>\n      <p>{escape(FOOTNOTE_TEXT)}</p>\n'
            "    </section>\n  </body>\n"
        )
        binary = (
            '  <binary id="river.png" content-type="image/png">'
            + base64.b64encode(RIVER_PNG).decode("ascii")
            + "</binary>\n"
        )
        coverpage = '      <coverpage><image l:href="#river.png"/></coverpage>\n'
    xml = (
        '<?xml version="1.0" encoding="UTF-8"?>\n'
        '<FictionBook xmlns="http://www.gribuser.ru/xml/fictionbook/2.0" xmlns:l="http://www.w3.org/1999/xlink">\n'
        "  <description>\n    <title-info>\n      <genre>prose_contemporary</genre>\n"
        "      <author><first-name>Nhóm</first-name><last-name>readEbooks</last-name></author>\n"
        f"      <book-title>{escape(title)}</book-title>\n"
        "      <annotation><p>Truyện ngắn tự viết dùng làm dữ liệu kiểm thử.</p></annotation>\n"
        "      <date value=\"2026-01-01\">2026</date>\n"
        + coverpage
        + "      <lang>vi</lang>\n    </title-info>\n"
        "    <document-info>\n      <author><nickname>readEbooks</nickname></author>\n"
        "      <program-used>tools/fixtures/make_fixtures.py</program-used>\n"
        '      <date value="2026-01-01">2026-01-01</date>\n'
        f"      <id>{book_id}</id>\n      <version>1.0</version>\n    </document-info>\n"
        "  </description>\n"
        f"  <body>\n    <title><p>{escape(title)}</p></title>\n"
        + "".join(sections)
        + "  </body>\n"
        + notes
        + binary
        + "</FictionBook>\n"
    )
    return xml.encode("utf-8")


# --------------------------------------------------------------------------------------------
# DOCX (python-docx; the footnote is added through the low-level OPC API).
# --------------------------------------------------------------------------------------------

FOOTNOTES_CT = "application/vnd.openxmlformats-officedocument.wordprocessingml.footnotes+xml"
FOOTNOTES_RT = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/footnotes"
W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"


def footnotes_xml(text: str) -> bytes:
    return (
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>\n'
        f'<w:footnotes xmlns:w="{W_NS}">'
        '<w:footnote w:type="separator" w:id="-1"><w:p><w:r><w:separator/></w:r></w:p></w:footnote>'
        '<w:footnote w:type="continuationSeparator" w:id="0"><w:p><w:r><w:continuationSeparator/></w:r></w:p>'
        "</w:footnote>"
        '<w:footnote w:id="1"><w:p><w:r><w:rPr><w:vertAlign w:val="superscript"/></w:rPr><w:footnoteRef/></w:r>'
        f'<w:r><w:t xml:space="preserve"> {escape(text)}</w:t></w:r></w:p></w:footnote>'
        "</w:footnotes>"
    ).encode("utf-8")


def make_docx(path: Path) -> None:
    import datetime

    from docx import Document
    from docx.opc.packuri import PackURI
    from docx.opc.part import Part
    from docx.oxml import parse_xml
    from docx.shared import Cm

    doc = Document()
    fixed = datetime.datetime(2026, 1, 1, 0, 0, 0)
    props = doc.core_properties
    props.title = BOOK_TITLE
    props.author = BOOK_AUTHOR
    props.last_modified_by = BOOK_AUTHOR
    props.created = fixed
    props.modified = fixed
    props.revision = 1
    props.language = "vi-VN"
    props.comments = "readEbooks test fixture (tools/fixtures/make_fixtures.py)"

    doc.add_heading(BOOK_TITLE, level=1)
    chapter = CHAPTERS[0]
    doc.add_heading(chapter.title, level=1)
    doc.add_paragraph(chapter.paragraphs[0])
    doc.add_heading(chapter.sections[0].title, level=2)
    p = doc.add_paragraph(chapter.sections[0].paragraphs[0])
    # Footnote reference run (python-docx 1.2 has no footnote API).
    p._p.append(
        parse_xml(
            f'<w:r xmlns:w="{W_NS}"><w:rPr><w:vertAlign w:val="superscript"/></w:rPr>'
            '<w:footnoteReference w:id="1"/></w:r>'
        )
    )
    footnotes = Part(PackURI("/word/footnotes.xml"), FOOTNOTES_CT, footnotes_xml(FOOTNOTE_TEXT), doc.part.package)
    doc.part.relate_to(footnotes, FOOTNOTES_RT)

    doc.add_heading("Chi tiết nhỏ", level=3)
    doc.add_paragraph(chapter.sections[1].paragraphs[0])
    doc.add_picture(io.BytesIO(RIVER_PNG), width=Cm(4))
    doc.add_paragraph("Hình 1. Dòng sông buổi sáng.")

    doc.add_heading("Danh sách", level=2)
    for item in ("Bến đò", "Phiên chợ", "Căn nhà cũ"):
        doc.add_paragraph(item, style="List Bullet")
    for item in ("Đọc sổ tay", "Tìm địa chỉ", "Trở về"):
        doc.add_paragraph(item, style="List Number")

    doc.add_heading("Bảng", level=2)
    rows = [("Nhân vật", "Vai trò"), ("Ông lái đò", "Chở khách qua sông"), ("Cô Hạnh", "Bán sách cũ")]
    table = doc.add_table(rows=len(rows), cols=2)
    table.style = "Table Grid"
    for r, (a, b) in enumerate(rows):
        table.cell(r, 0).text = a
        table.cell(r, 1).text = b
    doc.add_paragraph(ENGLISH_PARAGRAPHS[0])
    doc.save(str(path))
    normalize_zip(path)


# --------------------------------------------------------------------------------------------
# ODT (odfpy).
# --------------------------------------------------------------------------------------------

def make_odt(path: Path) -> None:
    from odf import dc, meta, style, table, text
    from odf.draw import Frame, Image
    from odf.opendocument import OpenDocumentText

    doc = OpenDocumentText()
    # Fixed metadata (odfpy otherwise writes the current date; it always appends its own generator).
    doc.meta.childNodes[:] = []
    doc.meta.addElement(dc.Title(text=BOOK_TITLE))
    doc.meta.addElement(dc.Creator(text=BOOK_AUTHOR))
    doc.meta.addElement(dc.Date(text="2026-01-01T00:00:00"))
    doc.meta.addElement(meta.CreationDate(text="2026-01-01T00:00:00"))
    doc.meta.addElement(dc.Language(text="vi-VN"))

    headings = {}
    for level, size in ((1, "18pt"), (2, "15pt"), (3, "13pt")):
        st = style.Style(name=f"Heading_20_{level}", displayname=f"Heading {level}", family="paragraph",
                         defaultoutlinelevel=str(level))
        st.addElement(style.TextProperties(fontsize=size, fontweight="bold"))
        doc.styles.addElement(st)
        headings[level] = st
    cell_style = style.Style(name="Cell", family="table-cell")
    cell_style.addElement(style.TableCellProperties(border="0.5pt solid #000000", padding="0.1cm"))
    doc.automaticstyles.addElement(cell_style)
    bullets = text.ListStyle(name="Bullets")
    bullets.addElement(text.ListLevelStyleBullet(level="1", bulletchar="•"))
    doc.automaticstyles.addElement(bullets)

    def h(level: int, value: str) -> None:
        doc.text.addElement(text.H(outlinelevel=str(level), stylename=headings[level], text=value))

    def p(value: str):
        para = text.P(text=value)
        doc.text.addElement(para)
        return para

    chapter = CHAPTERS[1]
    h(1, BOOK_TITLE)
    h(1, chapter.title)
    for para in chapter.paragraphs:
        p(para)
    h(2, chapter.sections[0].title)
    para = p(chapter.sections[0].paragraphs[0])
    note = text.Note(id="ftn1", noteclass="footnote")
    note.addElement(text.NoteCitation(text="1"))
    body = text.NoteBody()
    body.addElement(text.P(text=FOOTNOTE_TEXT))
    note.addElement(body)
    para.addElement(note)
    h(3, "Hình minh họa")
    href = doc.addPicture("Pictures/river.png", "image/png", RIVER_PNG)
    frame_para = text.P()
    frame = Frame(width="4cm", height="2.67cm", anchortype="as-char", name="river")
    frame.addElement(Image(href=href))
    frame_para.addElement(frame)
    doc.text.addElement(frame_para)

    h(2, "Danh sách")
    lst = text.List(stylename=bullets)
    for item in ("Bến đò", "Phiên chợ", "Căn nhà cũ"):
        li = text.ListItem()
        li.addElement(text.P(text=item))
        lst.addElement(li)
    doc.text.addElement(lst)

    h(2, "Bảng")
    tbl = table.Table(name="Characters")
    tbl.addElement(table.TableColumn(numbercolumnsrepeated="2"))
    for a, b in (("Nhân vật", "Vai trò"), ("Ông lái đò", "Chở khách qua sông"), ("Cô Hạnh", "Bán sách cũ")):
        row = table.TableRow()
        for value in (a, b):
            cell = table.TableCell(stylename=cell_style, valuetype="string")
            cell.addElement(text.P(text=value))
            row.addElement(cell)
        tbl.addElement(row)
    doc.text.addElement(tbl)
    p(ENGLISH_PARAGRAPHS[1])
    doc.save(str(path))
    normalize_zip(path)


# --------------------------------------------------------------------------------------------
# Large fixtures (not committed).
# --------------------------------------------------------------------------------------------

def make_large_epub(path: Path, target_bytes: int = 5 * 1024 * 1024) -> None:
    """EPUB of at least target_bytes: seeded random Vietnamese chapters plus noise images."""
    rng = random.Random(SEED)
    docs: list[EpubDoc] = []
    # Pre-generate content, then build once: chapters are added until the estimated size is reached.
    estimated = 0
    index = 0
    images: dict[str, bytes] = {}
    while estimated < target_bytes:
        index += 1
        paragraphs = [vi_paragraph(rng, 6) for _ in range(60)]
        body = f"<section id=\"c{index}\">\n<h1>Chương {index}</h1>\n" + paragraphs_html(paragraphs)
        if index % 10 == 1:
            name = f"noise{index:03d}.png"
            # Incompressible image data keeps the file large without huge text.
            noise = bytes(rng.getrandbits(8) for _ in range(64 * 1024))
            images[name] = noise_png(noise, 128)
            body += f'<p><img src="images/{name}" alt="Ảnh {index}"/></p>\n'
            estimated += len(images[name])
        body += "</section>\n"
        docs.append(EpubDoc(file=f"c{index:04d}.xhtml", title=f"Chương {index}", body=body))
        estimated += len(zlib.compress(body.encode("utf-8"), 9))
    with open(path, "wb") as fh:
        build_epub(
            title="Sách lớn 5 MB",
            author=BOOK_AUTHOR,
            identifier="urn:uuid:5f0c6f4e-6b1a-4c39-9a51-0d7e2b3c4a11",
            docs=docs,
            images=images,
            target=fh,
        )


def noise_png(raw: bytes, width: int) -> bytes:
    """Grayscale PNG wrapping raw bytes (incompressible pixels)."""
    height = len(raw) // width
    rows = b"".join(b"\x00" + raw[y * width:(y + 1) * width] for y in range(height))

    def chunk(kind: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 0, 0, 0, 0)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(rows, 9)) + chunk(b"IEND", b"")


def make_book_1000p_txt(path: Path) -> None:
    """~1,000 pages (about 1,800 characters each) of UTF-8 Vietnamese; contains "người" (AT-17)."""
    rng = random.Random(SEED + 1)
    lines = ["Sách một nghìn trang", BOOK_AUTHOR, ""]
    chars = 0
    chapter = 0
    target = 1000 * 1800
    while chars < target:
        chapter += 1
        lines += [f"Chương {chapter}", ""]
        for _ in range(40):
            para = vi_paragraph(rng, 5)
            lines += [para, ""]
            chars += len(para)
    path.write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")


def make_big_pdf(path: Path) -> None:
    make_pdf(str(path), pages=2000, title="Big PDF fixture (2000 pages)", outline_every=100, sub_every=10)


def make_scan_corpus(root: Path, count: int = 1000) -> None:
    """count small, distinct book files in 10 sub-folders: EPUB, PDF, TXT and FB2 (AT-02)."""
    from reportlab.lib.pagesizes import A6
    from reportlab.pdfgen import canvas

    rng = random.Random(SEED + 2)
    kinds = ["epub"] * 35 + ["pdf"] * 20 + ["txt"] * 30 + ["fb2"] * 15  # per 100 files
    for i in range(count):
        kind = kinds[i % len(kinds)]
        folder = root / f"dir-{i // 100:02d}"
        folder.mkdir(parents=True, exist_ok=True)
        title = f"Sách quét số {i + 1:04d}"
        target = folder / f"book-{i + 1:04d}.{kind}"
        para = vi_paragraph(rng, 4)
        if kind == "epub":
            body = f"<h1>{escape(title)}</h1>\n<p>{escape(para)}</p>\n"
            with open(target, "wb") as fh:
                build_epub(
                    title=title,
                    author=f"Tác giả {i % 37 + 1}",
                    identifier=f"urn:uuid:00000000-0000-4000-8000-{i + 1:012d}",
                    docs=[EpubDoc(file="c1.xhtml", title="Chương 1", body=body)],
                    images={},
                    target=fh,
                )
        elif kind == "pdf":
            c = canvas.Canvas(str(target), pagesize=A6, invariant=1)
            c.setTitle(f"Scanned PDF {i + 1:04d}")
            c.setAuthor(f"Author {i % 37 + 1}")
            c.drawString(20, 380, f"Scanned PDF {i + 1:04d}")
            c.drawString(20, 360, ENGLISH_PARAGRAPHS[i % len(ENGLISH_PARAGRAPHS)][:60])
            c.showPage()
            c.save()
        elif kind == "txt":
            target.write_text(f"{title}\n\nChương 1\n\n{para}\n", encoding="utf-8", newline="\n")
        else:
            target.write_bytes(make_fb2(title=title, book_id=f"readebooks-scan-{i + 1:04d}", minimal=True))


# --------------------------------------------------------------------------------------------
# Main.
# --------------------------------------------------------------------------------------------

def generate_small(out: Path) -> None:
    out.mkdir(parents=True, exist_ok=True)
    tiny = make_tiny_epub()
    write_bytes(out / "tiny.epub", tiny)
    write_bytes(out / "truncated.epub", tiny[: int(len(tiny) * 0.6)])
    cp1258, utf16 = make_vi_txt()
    write_bytes(out / "vi-cp1258.txt", cp1258)
    write_bytes(out / "vi-utf16.txt", utf16)
    write_bytes(out / "small.pdf", make_small_pdf())
    write_bytes(out / "sample.fb2", make_fb2())
    make_docx(out / "sample.docx")
    make_odt(out / "sample.odt")
    verify_small(out)


def verify_small(out: Path) -> None:
    """Cheap self-checks so a broken generator fails loudly."""
    import ebooklib
    from ebooklib import epub

    book = epub.read_epub(str(out / "tiny.epub"))
    chapters = [i for i in book.get_items_of_type(ebooklib.ITEM_DOCUMENT) if i.get_name().startswith("chapter")]
    assert len(chapters) == 3, chapters
    assert any(isinstance(t, tuple) for t in book.toc), "tiny.epub TOC must have two levels"
    with zipfile.ZipFile(out / "tiny.epub") as z:
        first = z.infolist()[0]
        assert first.filename == "mimetype" and first.compress_type == zipfile.ZIP_STORED
    try:
        zipfile.ZipFile(out / "truncated.epub").testzip()
    except zipfile.BadZipFile:
        pass
    else:
        raise AssertionError("truncated.epub must not be a readable ZIP")
    text = (out / "vi-utf16.txt").read_bytes().decode("utf-16")
    assert all(f"Chương {n}" in text for n in (1, 2, 3))
    assert unicodedata.normalize("NFC", (out / "vi-cp1258.txt").read_bytes().decode("cp1258")) == text
    for name in ("sample.docx", "sample.odt"):
        with zipfile.ZipFile(out / name) as z:
            assert z.testzip() is None, name
    with zipfile.ZipFile(out / "sample.docx") as z:
        assert "word/footnotes.xml" in z.namelist()
    pdf = (out / "small.pdf").read_bytes()
    assert pdf.startswith(b"%PDF-") and len(re.findall(rb"/Type /Page[^s]", pdf)) == 10, "small.pdf must have 10 pages"
    assert b"/Outlines" in pdf, "small.pdf must have an outline"


def generate_large(out: Path) -> None:
    gen = out / "generated"
    gen.mkdir(parents=True, exist_ok=True)
    make_large_epub(gen / "large-5mb.epub")
    make_book_1000p_txt(gen / "book-1000p.txt")
    make_big_pdf(gen / "big-2000p.pdf")
    scan = gen / "scan-1000"
    if scan.exists():
        for f in sorted(scan.rglob("*"), reverse=True):
            f.unlink() if f.is_file() else f.rmdir()
    make_scan_corpus(scan)
    assert (gen / "large-5mb.epub").stat().st_size >= 5 * 1024 * 1024
    assert sum(1 for f in scan.rglob("*") if f.is_file()) == 1000


def report(out: Path) -> None:
    for f in sorted(p for p in out.rglob("*") if p.is_file() and "scan-1000" not in p.parts):
        print(f"  {f.relative_to(out)}: {f.stat().st_size:,} bytes")
    scan = out / "generated" / "scan-1000"
    if scan.exists():
        files = [p for p in scan.rglob("*") if p.is_file()]
        print(f"  generated/scan-1000/: {len(files)} files, {sum(p.stat().st_size for p in files):,} bytes")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--small", action="store_true", help="committed fixtures only (default)")
    mode.add_argument("--large", action="store_true", help="large uncommitted fixtures only")
    mode.add_argument("--all", action="store_true", help="small and large fixtures")
    parser.add_argument("--out", type=Path, default=DEFAULT_OUT, help=f"output directory (default: {DEFAULT_OUT})")
    args = parser.parse_args(argv)
    small = args.small or args.all or not args.large
    large = args.large or args.all
    if small:
        generate_small(args.out)
    if large:
        generate_large(args.out)
    print(f"Fixtures in {args.out}:")
    report(args.out)
    return 0


if __name__ == "__main__":
    sys.exit(main())
