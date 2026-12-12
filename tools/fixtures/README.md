# Test fixtures generator

Generates the "Script" fixtures from docs/specs.md ("Dữ liệu test (fixtures)"). All text is original,
written for this project; no copyrighted material.

## Run

```sh
./gradlew :core:testing:generateFixtures                       # small + large (default)
./gradlew :core:testing:generateFixtures -Pfixtures.mode=small  # committed fixtures only
./gradlew :core:testing:generateFixtures -Pfixtures.mode=large  # large fixtures only
```

The Gradle task first runs `setup_venv.py` (stdlib only), which creates `tools/fixtures/.venv` (gitignored)
and installs the pinned `requirements.txt`. It works without `ensurepip` (Debian/Ubuntu without
`python3-venv`): pip is bootstrapped from a pinned, sha256-checked wheel. Use `-Pfixtures.python=/path/to/python3`
to pick the host interpreter (Python 3.10+).

Manual run: `tools/fixtures/.venv/bin/python -I tools/fixtures/make_fixtures.py [--small|--large|--all] [--out DIR]`.

## Output

| File | Where | Committed | Notes |
| --- | --- | --- | --- |
| `tiny.epub` | `core/testing/src/main/resources/fixtures/` | yes | EPUB 3 + NCX; 3 chapters, 2-level TOC (chapters 1 and 2 have sub-sections), 1 footnote (`epub:type="noteref"` → `<aside epub:type="footnote">` in chapter 2), 1 PNG (`images/river.png`, in chapter 1, also marked `cover-image`); `mimetype` stored first |
| `truncated.epub` | same | yes | first `int(0.6 * size)` bytes of `tiny.epub` (no central directory → not a readable ZIP) |
| `vi-cp1258.txt` | same | yes | Windows-1258, CRLF; Vietnamese, headings `Chương 1`..`Chương 3` on their own line; precomposed letters where cp1258 has them, otherwise base letter + combining tone mark (as Windows does); decode + NFC equals the UTF-16 text |
| `vi-utf16.txt` | same | yes | UTF-16LE with BOM, CRLF, same text |
| `small.pdf` | same | yes | 10 A5 pages, text layer (Helvetica, English text), outline: Chapter 1–4 (level 0) + sections (level 1) |
| `sample.fb2` | same | yes | FictionBook 2: title-info/document-info, nested sections, footnote (`type="note"` → `<body name="notes">`), base64 PNG (`<binary>`, also the cover) |
| `sample.docx` | same | yes | python-docx: Heading 1–3, table, image, bullet + numbered list, 1 footnote (`word/footnotes.xml` added through the low-level OPC API: python-docx 1.2 has no footnote API) |
| `sample.odt` | same | yes | odfpy: headings 1–3, table, bullet list, image, 1 footnote |
| `large-5mb.epub` | `.../fixtures/generated/` | no | ≥ 5 MiB: ~seeded random Vietnamese chapters + incompressible images (AT-09) |
| `book-1000p.txt` | same | no | UTF-8, ~1,800,000 characters (~1,000 pages), `Chương N` chapters, contains "người" (AT-17) |
| `big-2000p.pdf` | same | no | 2,000 pages with text layer and outline (AT-11) |
| `scan-1000/` | same | no | 1,000 distinct small books in `dir-00`..`dir-09`: 350 EPUB, 200 PDF, 300 TXT, 150 FB2 (AT-02) |

Committed total: ~82 KB (limit: 1 MB).

### Unit tests vs instrumented tests

Small fixtures are committed **once**, in `core/testing/src/main/resources/fixtures/`:

- Unit tests (JVM): classpath resource `/fixtures/<name>` (e.g. `javaClass.getResourceAsStream("/fixtures/tiny.epub")`).
- Instrumented tests: the `copyFixtureAssets` task copies the same files into a generated assets root, so they are
  available as asset `fixtures/<name>` (e.g. `context.assets.open("fixtures/tiny.epub")`). There is no
  `src/main/assets/fixtures/` directory in git, which avoids storing every file twice.

Large fixtures in `fixtures/generated/` are excluded from the AAR (Java resources and assets), so they never reach
other modules' classpaths or test APKs. Tests that need them read them from disk
(`core/testing/src/main/resources/fixtures/generated/`) and should skip (`assumeTrue`) when the files are missing.
Benchmarks that need them on a device must push them (decided in the benchmark tasks).

## Determinism

Regenerating produces byte-identical files on the same toolchain: fixed ZIP entry dates (2026-01-01), fixed
identifiers and metadata dates, seeded `random.Random`, reportlab `invariant=1` (fixed PDF dates and `/ID`),
python-docx and odfpy output re-zipped with fixed dates. Caveats:

- Deflate output depends on the zlib build (e.g. zlib vs zlib-ng); a different host may produce different but
  equivalent bytes for EPUB/DOCX/ODT and compressed PDF streams.
- `sample.odt` `meta.xml` contains `ODFPY/<version>` (odfpy always appends it) and `sample.docx` contains
  python-docx's default template; bumping those pinned versions changes the bytes.
- `core/testing/.gitattributes` marks fixtures `-text` so git never rewrites line endings.

## MOBI / AZW3 (made by a human, not generated)

`sample.mobi` and `sample.azw3` are converted from `tiny.epub` with Calibre (not a project dependency):

```sh
cd core/testing/src/main/resources/fixtures
ebook-convert tiny.epub sample.mobi --mobi-file-type=old
ebook-convert tiny.epub sample.azw3
```

Commit both files next to the others and add them to `FixturesTest`.
