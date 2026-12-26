# Japanese Ateji source data

## Unicode hentaigana table

- File: `Unicode_hentaigana-source.csv`
- Upstream: https://github.com/snowdrops89/Unicode_hentaigana
- Upstream license: CC0 1.0 Universal (see upstream LICENSE).
- Scope: Unicode kana supplement / hentaigana entries with kana reading, source character (字母), Unicode code point and notes.
- This is a raw research source, not yet the final runtime candidate table.

## Verification references

- NINJAL Academic Hentaigana list: https://cid.ninjal.ac.jp/kana/list/
- NINJAL Hentaigana glyph database: https://cid.ninjal.ac.jp/hentaiganaDB/
- CODH Unicode Hentaigana list: https://codh.rois.ac.jp/char-shape/hentaigana/

The NINJAL list organizes records by phonetic value, 字母, Unicode and notes, and contains explicit cross-use notes. Compare every row against it before promoting a candidate into the runtime table. The CSV's slash-separated readings (for example あ/を or ん/も/む) must remain multi-valued until source comparison resolves them; never select one reading by assumption.

The 字母 column identifies the source character for the hentaigana glyph. It is provenance and a research lead for the phonetic-kanji candidate inventory; do not automatically treat every 字母 as a verified Man'yōgana output without checking the historical evidence.

## Licensing and attribution

The imported CSV is CC0 1.0 according to its upstream LICENSE. This project keeps the upstream URL and license record for provenance. NINJAL/CODH source data and glyph images have their own terms; do not assume the CC0 status of the CSV applies to those resources.
