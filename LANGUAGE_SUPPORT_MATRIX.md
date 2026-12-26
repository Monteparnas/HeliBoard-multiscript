# Language and Input Support Matrix

**Working priority order supplied by the owner (2026-12-25), with Korean scope clarified 2026-12-26.** This is an inventory of the current upstream/fork source, not a claim that every listed layout has passed functional or native-speaker testing. “Present” means an enabled subtype/layout is present in the inspected source unless a caveat is stated.

Legend:
- ~~Strikethrough~~ — HeliBoard already contains relevant baseline support; preserve it and test it rather than reimplementing it.
- **Partial** — some input path exists, but the requested scope is not complete.
- **Missing** — no matching subtype/layout/composition path was found in the inspected source.
- **Audit** — source contains a layout but also contains a warning or contradictory comment.
- **Addition required** — current upstream support does not cover a requested national/script convention.

| Priority | Language / script | Current source status | Work remaining |
|---:|---|---|---|
| 01 | Japanese — kana flick/12-key + romaji | **Partial.** The fork adds a romaji-to-hiragana prototype; upstream had no Japanese subtype. No kana flick/12-key path. | Build native kana flick/12-key; validate romaji composition and editing. |
| 02 | Japanese Kanji support | **Missing.** No kanji conversion or candidate-conversion engine. | Design local/offline conversion and candidate workflow; this is a major separate feature, not a keyboard-layout task. |
| 03 | ~~Standard Arabic~~ | Upstream has Arabic, Arabic PC and Hijai layouts. | Preserve. Validate RTL, punctuation, cursor movement, mixed-script editing and dictionaries. |
| 04 | ~~Russian Cyrillic~~ | Upstream has Russian, Russian Extended and Russian Student layouts. | Preserve. Validate input and dictionary behavior. |
| 05 | ~~Modern Greek~~ | Upstream Greek layout/subtype exists. | Preserve and validate. |
| 06 | ~~Hindi~~ | Upstream has standard, compact and phonetic layouts. | Preserve; test conjuncts, matras, reordering and dictionary behavior. |
| 07 | ~~Bengali~~ | Upstream has multiple layouts (including Unijoy, Akkhor, Probhat, InScript, Baishakhi) and a Khipro combiner path. | Preserve; validate composition and regional conventions. |
| 08 | ~~Telugu~~ | Upstream Telugu layout/subtype exists. | Preserve; validate vowel signs, conjuncts and editing. |
| 09 | Ge'ez | **Missing.** No Ge'ez/Ethiopic subtype or layout found. | Design script coverage and input method; do not equate glyph coverage with a usable layout. |
| 10 | Traditional Chinese | **Missing.** No Chinese subtype or input engine found. | Decide which input methods are in scope (e.g. Zhuyin, Cangjie, Pinyin-to-Traditional conversion); offline candidate conversion is a substantial feature. |
| 11 | ~~Korean — existing upstream layouts~~ | Upstream has four Korean layouts and a Hangul composition engine. These are retained, but their mapping provenance and exact national conventions need comparison. | Preserve all four. Do not designate South Korean Dubeolsik as the universal/default layout. Add the separate North Korean standard mapping below. |
| 11a | Korean — North Korean KPS 9256 | **Implemented in source; validation pending.** A separate `ko-KP` subtype and `korean_kps_9256` software/hardware mapping have been added. All four upstream layouts remain. | Run automated mapping/composition tests and device validation. Add the conditional first-enable selector afterwards; do not preselect any Korean layout when that selector is shown. |
| 12 | ~~Thai~~ | Upstream Thai layout/subtype exists. | Preserve; validate tone marks, combining order and editing. |
| 13 | ~~Gujarati~~ | Upstream Gujarati layout/subtype exists. | Preserve; validate vowel signs, conjuncts and editing. |
| 14 | ~~Kannada~~ | Upstream Kannada and Kannada Extended layouts exist. | Preserve; validate. |
| 15 | ~~Malayalam~~ | Upstream Malayalam layout/subtype exists. | Preserve; validate. |
| 16 | ~~Tamil~~ | Upstream Tamil layout/subtypes exist (India and Singapore). The Sri Lanka subtype is commented out. | Preserve enabled layouts; do not claim the disabled Sri Lankan variant is supported. |
| 17 | Myanmar | **Missing.** No Myanmar/Burmese subtype or layout found. | Design a Unicode-aware layout and test stacked consonants/medials and visual ordering. |
| 18 | Odia | **Missing.** No Odia subtype or layout found. | Design and validate. |
| 19 | Gurmukhi | **Missing.** No Punjabi/Gurmukhi subtype or layout found. | Design and validate; distinguish Gurmukhi from Shahmukhi (Arabic-derived Punjabi). |
| 20 | Sinhala | **Audit.** A Sinhala layout and subtype are present, but the source labels the layout preliminary/not based on the final specification and separately comments that the subtype is disabled for lack of combination rules, despite the subtype element being uncommented. | Resolve the source inconsistency and validate actual behavior before treating it as supported. |
| 21 | ~~Khmer~~ | Upstream Khmer layout/subtype exists. | Preserve; validate dependent-vowel/diacritic ordering and editing. |
| 22 | ~~Korean Hangul~~ | Same underlying script/composition support as item 11, not a separate language feature. | Font/glyph coverage audit on target Android versions and devices; do not assume a font change is needed before testing. |

## Other upstream coverage to preserve

The inspected subtype/layout inventory also includes support beyond this requested list, including Hebrew, Urdu, Nepali, Marathi, Armenian, Georgian, Mongolian, Ukrainian, Serbian and numerous other language/layout variants. The list above is a priority order, not a replacement list. Do not remove or hide unrelated upstream language support merely because it is not named here.

## Korean layout inventory and acceptance

Hangul syllables are composed from three roles: **초성 (choseong, initial consonant), 중성 (jungseong, medial vowel), and 종성 (jongseong, optional final consonant/coda)**. The visible syllable block is assembled from those parts. The IME must handle compound vowels, tense consonants, final clusters, and resyllabification when a following vowel causes a final consonant to become the next syllable's initial.

HeliBoard now exposes five Korean mappings (four inherited plus one additive fork layout):
1. **Korean (korean) — 두벌식 / Dubeolsik, two-set.** The current source's two-set mapping. It is associated with the common South Korean standard arrangement, but it must not be treated as the project's default or as a substitute for the North Korean standard.
2. **Korean Phonetic (korean_phonetic).** A phonetic/sound-oriented rearrangement of compatibility jamo. Its precise intended user convention and key positions need source inspection and testing; do not assume it represents either national standard.
3. **Sebeolsik 390 (korean_sebeolsik_390) — 세벌식 390, three-set.** Initial consonants, vowels and final consonants are represented as distinct key groups. Its symbol arrangement is designed to retain much of the familiar QWERTY punctuation/symbol placement in Korean mode, but some final clusters require sequences rather than a single dedicated key.
4. **Sebeolsik Final (korean_sebeolsik_final) — 세벌식 최종, three-set.** Another three-set layout. It provides all 27 final-consonant forms on the keyboard, while its number and symbol arrangement differs from 390.
5. **KPS 9256 (korean_kps_9256) — 국규 9256-93, North Korean two-set.** Added as a distinct `ko-KP` subtype. Its software layout uses compatibility jamo so the existing HangulCombiner can resolve initial/final consonants; `HangulEventDecoder` mirrors the same map for hardware keyboards.

**No Korean layout is to be selected as the universal default.** Retain all four current mappings. A user must be able to choose among the mappings, and the North Korean standard must be available as its own separately named and selectable layout. After KPS 9256 mapping, add the explicit selector only on devices where Korean would otherwise be preselected by the system locale. The selector must include all five layouts and have no preselected option. When another language is already preselected, enabling Korean is itself an explicit layout choice and the user selects the Korean layout then. The current source still has an implicit first-layout fallback: `method.xml` lists `korean` first and `SubtypeSettings.getDefaultEnabledSubtypes()` selects the first subtype for a matching system locale. This remains a pending selector task; do not simply move KPS 9256 to the first position.

### North Korean standard: distinct two-set mapping

Research identifies a separate North Korean two-set computer keyboard arrangement, generally referenced as **KPS/국규 9256-93** in technical accounts. Hancom's Korean-language documentation explicitly lists “두벌식 북한” as the layout used as the North Korean standard in 2001. The National Hangeul Museum's comparison shows separate South Korean KS 5715 and North Korean keyboard diagrams. A DPRK computer textbook also reproduces a “국규표준” keyboard diagram.

The distinction is not merely national labeling: the two systems place Hangul jamo on different Latin-key positions. Both use two-set input, but a user trained on one arrangement cannot assume the other arrangement's key positions. This establishes that an additional layout is necessary.

**Standard identifier:** the detailed technical source and independent layout transcription identify the North Korean standard as **국규/KPS 9256-93** (1993). An earlier extraction/caption appears to read 9265-93; treat that as a transcription/OCR discrepancy, not as evidence for a second standard. The original 1993 standard document has not yet been obtained. The owner has approved the KPS 9256 label; primary-standard verification remains a research gap.

### Key-position comparison (unshifted / shifted)

The current upstream `korean.json` is the South Korean Dubeolsik arrangement: the first consonant row places ㅂ, ㅈ, ㄷ, ㄱ, ㅅ together; the home row places ㅁ, ㄴ, ㅇ, ㄹ, ㅎ. KPS 9256 distributes these consonants differently. The mapping below is transcribed from the KPS 9256 layout data and cross-checked against the published technical comparison:

| Physical key | South Korean Dubeolsik (current upstream `korean`) | North Korean KPS 9256 |
|---|---|---|
| Q | ㅂ / ㅃ | ㅂ / ㅃ |
| W | ㅈ / ㅉ | ㅁ |
| E | ㄷ / ㄸ | ㄷ / ㄸ |
| R | ㄱ / ㄲ | ㄹ |
| T | ㅅ / ㅆ | ㅎ |
| Y | ㅛ | ㅕ |
| U | ㅕ | ㅜ |
| I | ㅑ | ㅓ |
| O | ㅐ / ㅒ | ㅐ / ㅒ |
| P | ㅔ / ㅖ | ㅔ / ㅖ |
| A | ㅁ | ㅈ / ㅉ |
| S | ㄴ | ㄱ / ㄲ |
| D | ㅇ | ㅇ |
| F | ㄹ | ㄴ |
| G | ㅎ | ㅅ / ㅆ |
| H | ㅗ | ㅗ |
| J | ㅓ | ㅏ |
| K | ㅏ | ㅣ |
| L | ㅣ | ㅡ |
| Z | ㅋ | ㅋ |
| X | ㅌ | ㅌ |
| C | ㅊ | ㅊ |
| V | ㅍ | ㅍ |
| B | ㅠ | ㅠ |
| N | ㅜ | ㅛ |
| M | ㅡ | ㅑ |

This is a substantial mapping difference, not a naming distinction. The North Korean arrangement spreads the ㄱ/ㄷ/ㅂ/ㅅ/ㅈ consonant group across multiple rows; it also changes several vowel positions. It is therefore not adequately represented by the current `korean.json`.

**Source-quality note:** the Korean technical comparison at pat.im describes the exact shared and differing key positions and cites the 1995/1997 technical discussions; the Layouts Wiki publishes a KPS 9256 keymap transcription and links to its source implementation; the 2016 *Journal of Digital Convergence* paper independently includes a KPS 9256 diagram. The DPRK computer textbook's page 85 uses the label “국규표준”, but the available text extraction appears to show a different arrangement; do not use that extracted table as the implementation source until the original page image is independently inspected.
Implementation requirements:
- Transcribe the North Korean layout directly from a reliable primary or institutional diagram; do not infer it by rearranging the South Korean layout.
- Verify every unshifted/shifted jamo assignment, punctuation/symbol placement and any special input sequence.
- Preserve QWERTY Latin positions only where the source standard confirms them.
- Feed the correct jamo categories into the existing Hangul composition engine; test initial/medial/final behavior, compound vowels, tense consonants, final clusters and resyllabification.
- Give the layout a distinct name identifying the North Korean standard, without implying it is the sole or default Korean layout.
- Add an explicit first-use Korean layout selector with no preselected option; persist the user's choice and do not silently fall back to Dubeolsik.
- Retain the four existing upstream mappings and their behavior.
- Compare actual key positions side by side with the South Korean KS X 5002 arrangement and validate with speakers familiar with the respective standards.

Sources:
- [National Hangeul Museum: South Korean KS 5715, North Korean national layout and joint layout comparison](https://www.hangeul.go.kr/webzine/201806/sub1_1.html) (Korean).
- [Hancom: Korean keyboard layouts, including “두벌식 북한”](https://help.hancom.com/docs/ko-KR/mergedProjects/hoffice_hwp/topics/hancomoffice/hwp/insert/keyboard/keyboard%28korea%29.htm) (Korean).
- [Layouts Wiki: KPS 9256 layout transcription and source implementation](https://layouts.wiki/layouts/legacy/kps-9256/).
- [Online HanGeul IME KPS 9256 mapping](https://github.com/pat-al/Online-HanGeul-IME/blob/f7829493eab4b409e2771f753e92f327ded2b41f/keyboard_layouts.js) (independent software transcription; this fork re-encodes the factual mapping as compatibility jamo).
- [Korean technical comparison, KPS 9256-93](https://pat.im/1027) (Korean).
- [KPS 9256 typing example](https://pat.im/1235) (Korean): `dPfkrshq` produces `예닐곱`; the same page contrasts standard KS X 5002 and KPS 9256.
- [Technical comparison of South Korean KS X 5002 and North Korean KPS 9256-93](https://pat.im/1027) (Korean; secondary technical source with cited technical references).
- [2016 *Journal of Digital Convergence* paper showing the KPS 9256 keyboard diagram](https://koreascience.or.kr/article/JAKO201614652757272.pdf#page=2) (peer-reviewed journal article).
- [Wikimedia Commons: North Korean standard Dubeolsik layout](https://commons.wikimedia.org/wiki/File:KB_North_Korea.svg) (freely licensed diagram; creator-described as KPS/North Korean standard).
- [National Institute of Korean Language research on Hangul keyboard layouts](https://www.korean.go.kr/common/download.do?c_file_name=f79afb81-a760-4a5d-bbd6-8d6e467242b3_0.pdf&file_path=reportData&o_file_name=%EC%BB%B4%ED%93%A8%ED%84%B0+%ED%82%A4%EB%B3%B4%EB%93%9C%EC%9D%98+%ED%95%9C%EA%B8%80%EB%B0%B0%EC%97%B4%EC%97%B0%EA%B5%AC.pdf) (Korean).

## General acceptance rule

A subtype or layout is not “supported” solely because it exists in method.xml or an asset directory. Each script needs:
- correct character/key mapping;
- composition and Unicode normalization where applicable;
- cursor, backspace, selection and deletion behavior;
- punctuation and mixed-script behavior;
- dictionary and autocorrection behavior appropriate to the script;
- font/glyph rendering on actual target devices;
- manual native-speaker review for layouts and language conventions.


### Implementation note — 2026-12-26
The KPS 9256 software layout, `ko-KP` subtype and hardware key decoder are now present in the fork. The new layout is additive; no existing Korean layout asset or decoder map was replaced. The exact primary KPS 9256 standard document has not yet been obtained, so the keymap is cross-checked against Korean technical analysis and an independent OHI implementation. The first-enable selector is deliberately deferred until after the layout; the inherited first-subtype fallback remains a known pending gap for Korean-system-locale devices.
