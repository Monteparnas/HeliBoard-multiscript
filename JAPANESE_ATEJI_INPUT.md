# Japanese Ateji Input — Data and Behavior Specification

**Status:** Owner-authorized design and implementation.  
**Scope:** A deterministic mora-to-character candidate table, not a semantic kanji conversion engine.

## Product model

The feature is an **Ateji input layout**. The user types/selects a mora; the layout presents the set of historically attested Japanese writing symbols used to represent that same mora. It does not perform lexical analysis, semantic interpretation, POS tagging, word segmentation, contextual kanji conversion, or language-model ranking.

For this feature, まんようがな, そうがな, ひらがな, かたかな and へんたいがな are not modeled as separate orthographic conventions. They are candidate ways to deliver the same mora inventory. There was no single universally enforced choice of kana glyph for each sound before the 1900 reform established a school standard. The feature exposes the attested multiplicity rather than inventing a historical convention. The app does not infer meaning from a Chinese character selected for its sound.

This is an input mode in its own right and a proof of concept for generic candidate selection. It is not a replacement for a future modern kana-to-kanji conversion engine.

## Candidate inventory

For every supported mora, provide a candidate list including:

1. Modern hiragana.
2. Modern katakana.
3. Unicode-encoded historical/variant kana, including attested hentaigana and archaic kana.
4. Historically attested phonetic kanji used as Man'yōgana / sound-kana.
5. Other historically attested kana forms and written variants where a reliable source establishes the sound value.

The modern hiragana candidate is first by default, followed by modern katakana. Historical forms follow; order within historical candidates should be stable and documented, not guessed from model familiarity. The UI may later expose grouping/filtering by writing tradition or period, but the core data model remains a flat candidate list per mora.

The key is a mora identifier, not a word, semantic reading, or arbitrary character. A candidate can be one Unicode code point or a multi-code-point sequence where the historical/modern representation requires it. The data model must not assume one glyph equals one code point.

## Phonological coverage

- The core key inventory follows the Japanese mora inventory used by the input method.
- All five kana families use the same mora inventory and perform the same sound-delivery function. Do not create additional historical mora keys or a separate phonological conversion layer. Historical source distinctions may be preserved as provenance notes, but each selectable candidate must map to one of the shared mora keys.
- Small kana and digraph combinations must be represented according to their function within the shared mora inventory, not treated as arbitrary string fragments or used to invent extra historical mora keys.
- Voicing, semi-voicing, small kana and archaic Unicode forms require explicit mapping records to the shared mora inventory. Never synthesize a candidate by applying a generic Unicode offset or by assuming a voiced form exists.
- If a candidate's sound value is disputed, period-dependent or insufficiently evidenced, mark it uncertain and keep it out of the default selectable inventory until reviewed.

## Data record

Each candidate record should contain:
- `mora_id`: stable identifier for the mora/value;
- `display_text`: exact Unicode output;
- `unicode_codepoints`: one or more code points, when encoded;
- `script_family`: modern hiragana, modern katakana, hentaigana, archaic kana, Man'yōgana/phonetic kanji, other;
- `period_or_attestation_range`: sourced date/range where possible;
- `phonetic_value`: source-attested sound value, not a semantic gloss;
- `source_reference`: bibliography, manuscript/catalogue or authoritative dataset;
- `confidence`: verified / probable / uncertain;
- `notes`: only necessary source/reading distinctions.

The database must preserve provenance per candidate. A character appearing in a Unicode chart is not, by itself, sufficient evidence for assigning it to a particular mora: Unicode names and source derivations establish encoding identity/shape, while historical phonetic value must be supported by linguistic or manuscript evidence.

## Input behavior

- A mora is the unit selected by the user.
- Selecting a candidate emits that candidate exactly; it does not trigger semantic conversion.
- The default candidate is modern hiragana.
- The user can choose modern katakana, a historical kana form, or a phonetic kanji candidate.
- Candidate selection must not change the mora sequence already composed.
- Backspace removes the previous mora, not an arbitrary Unicode code unit.
- Cursor movement, selection, editor actions and separator handling must not corrupt a partially composed mora.
- No online service or runtime download is required. The curated table ships offline.

## Unicode coverage audit

At minimum inspect:
- Hiragana: U+3040–U+309F.
- Katakana: U+30A0–U+30FF.
- Katakana Phonetic Extensions: U+31F0–U+31FF (include only candidates whose documented phonetic function fits the feature).
- Kana Extended-B: U+1AFF0–U+1AFFF.
- Kana Supplement: U+1B000–U+1B0FF.
- Kana Extended-A: U+1B100–U+1B12F.
- Small Kana Extension: U+1B130–U+1B16F.
- Halfwidth Katakana U+FF65–U+FF9F only if there is a concrete compatibility/use case; it may be better treated as a rendering/input compatibility representation rather than a separate historical candidate.

Unicode 18's character charts describe Kana Supplement and Kana Extended-A as containing historical/variant kana, including hentaigana. Unicode also documents archaic E and archaic YE as historical values, and the Small Kana Extension as containing attested small variants, including Old Japanese forms. Verify the final range and individual assigned characters against the current Unicode names list before including them.

## Sources and research basis

- Unicode 18, Chapter 18, Hiragana/Katakana and historic kana: https://unicode.org/versions/Unicode18.0.0/core-spec/chapter-18/
- Unicode 18 Kana Supplement names list: https://unicode.org/Public/18.0.0/charts/nameslist/1b000/
- Unicode Kana Extended-A names list: https://www.unicode.org/charts/nameslist/c_1B100.html
- J-STAGE, 「変体仮名のこれまでとこれから 情報交換のための標準化」: https://www.jstage.jst.go.jp/article/johokanri/58/6/58_438/_html/-char/ja/
- Agency for Cultural Affairs, history of kana orthography and phonetic use: https://www.bunka.go.jp/kokugo_nihongo/sisaku/joho/joho/kakuki/15/tosin01/02.html (records the earlier absence of a unified rule for selecting among homophonous phonetic characters and later standardization).
- J-STAGE article also documents that premodern usage had no single-character selection rule and that multiple glyphs for the same phonetic value coexisted: https://www.jstage.jst.go.jp/article/johokanri/58/6/58_438/_html/-char/ja/
- National Institute for Japanese Language and Linguistics (NINJAL), Hentaigana character-shape database: https://cid.ninjal.ac.jp/hentaiganaDB/ (groups historical forms by phonetic value, source character and Unicode; links individual glyphs to source materials).
- NINJAL, Academic Hentaigana list: https://cid.ninjal.ac.jp/kana/list/ (phonetic value, 字母, Unicode and notes; the official list includes cross-use notes such as characters also used for another kana value).
- CODH, Unicode Hentaigana list: https://codh.rois.ac.jp/char-shape/hentaigana/ (286 encoded variants grouped by modern hiragana and source character).
- CC0 source CSV imported into `data/japanese/ateji/Unicode_hentaigana-source.csv` from https://github.com/snowdrops89/Unicode_hentaigana; provenance and cross-check rules are in `data/japanese/ateji/README.md`.
- Kotobank / 日本大百科全書, 「仮名」: https://kotobank.jp/word/仮名-45691
- Kotobank / 世界大百科事典, 「万葉仮名」: https://kotobank.jp/word/万葉仮名-636777 (describes one-character/one-sound phonetic use and multiple kanji options for the same sound).
- J-STAGE article on kana standardization: https://www.jstage.jst.go.jp/article/johokanri/58/6/58_438/_html/-char/ja/ (1900 school regulation selected one hiragana glyph per phonetic value; it was a school-teaching standard, not a general ban on other forms).

## Data curation method

1. Build a canonical mora/value inventory.
2. Extract Unicode kana characters and official names/annotations from the relevant blocks.
3. Map each character to a mora only when a source supports the phonetic value.
4. Add phonetic kanji / Man'yōgana from scholarly dictionaries, manuscript editions and documented inventories.
5. Record alternate readings separately; never infer that a kanji is a phonetic candidate from its modern on/kun reading alone.
6. Have a Japanese historical-linguistics reviewer check the mapping and attestations.
7. Generate the runtime table from the reviewed source data; tests verify one-to-many mapping, exact output, Unicode integrity, and absence of semantic conversion behavior.

## Explicit non-goals

- No level-3 contextual or historical orthography engine.
- No semantic kanji reading or conversion.
- No automatic word-level interpretation.
- No model-generated guesswork to fill missing historical values.
- No claim that the initial curated table is exhaustive until its source coverage has been audited.


## Initial source-data milestone

The raw CC0 Unicode hentaigana CSV has been added under `data/japanese/ateji/`. It contains the kana reading, 字母, Unicode code point and notes. It is a research input, not yet the runtime mapping. Cross-check against the NINJAL list before accepting ambiguous/multiple readings; the 字母 field is provenance, not automatically a verified phonetic-kanji candidate. The runtime table must include only evidence-supported mora associations and preserve all documented cross-uses.


## Owner clarification — shared mora inventory

The five kana families are treated as functionally equivalent sound-delivery systems over exactly the same mora inventory. Man'yōgana, sōgana, hiragana, katakana and hentaigana do not receive separate phonological keyspaces. The feature does not preserve extra historical mora distinctions as separate selectable keys; any source-specific detail belongs in provenance notes. A candidate is simply another written representation of the same mora.


## Owner clarification — extensible character and reading dictionary (2026-12-27)

The candidate inventory must be user-extensible, not restricted to historically attested phonetic characters.

### Character catalogue
- Evaluate a bulk catalogue generated from Unicode's assigned CJK Unified Ideographs (including supplementary-plane extensions as supported by the target Unicode version).
- The catalogue is a character inventory, not a reading dictionary: Unicode character assignment does not provide a Japanese pronunciation or guarantee glyph coverage on every Android font.
- Keep the curated, evidence-backed default candidate set distinct from the complete character catalogue and from user-added candidates.
- Verify whether the repository already contains a complete Unicode kanji catalogue before generating another. No complete catalogue is currently documented among the Ateji data assets.

### User-added candidates
- The user may add any valid Unicode character, including a character absent from the curated default set.
- The user supplies the character's pronunciation/readings. Historical attestation is not required for user-created entries; provenance/source notes may be recorded but are optional.
- Index a candidate under a mora when the supplied reading begins with that mora. This permits neologisms and newly adopted readings to become valid candidates without waiting for a curated dataset update.
- Preserve the exact supplied reading and its source/notes; derive the mora index without discarding the full reading.
- A user-added candidate is available to anyone using that Ateji dictionary dataset on that installation; cross-device or shared-dataset synchronization is a separate future decision.

### Manual dictionary management
- Reuse the HeliBoard manual personal-dictionary interaction: browse the list of added candidates, select an entry, then edit or delete it.
- No automatic cleaning, pruning, deduplication or expiration process is required.
- Keep curated defaults, imported/bulk catalogue entries and user-added readings distinguishable so users can manage their own additions without accidentally deleting built-in defaults.

### Data-model implications
Each candidate record should distinguish at least:
- Unicode scalar / character;
- full user- or source-supplied reading;
- derived first-mora index (or all relevant mora-prefix indexes if the reading system supports them);
- origin (curated, catalogue, user);
- optional source/provenance and notes;
- whether it is included in the default candidate set;
- user enable/disable state.

Do not treat Unicode codepoint membership as evidence of a reading. Built-in historical candidates still require evidence and provenance. User-added candidates are explicitly user assertions and must not be presented as historically attested facts.
