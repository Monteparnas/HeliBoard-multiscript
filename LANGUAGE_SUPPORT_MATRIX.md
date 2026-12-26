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
| 11a | Korean — North Korean standard | **Addition required.** Upstream has no identified North Korean-standard key mapping. North and South Korean two-set layouts use different Hangul key positions. | Add a separate North Korean-standard layout after transcribing and verifying the authoritative arrangement. Do not replace or remove any existing layout. |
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

HeliBoard currently exposes four Korean mappings:
1. **Korean (korean) — 두벌식 / Dubeolsik, two-set.** The current source's two-set mapping. It is associated with the common South Korean standard arrangement, but it must not be treated as the project's default or as a substitute for the North Korean standard.
2. **Korean Phonetic (korean_phonetic).** A phonetic/sound-oriented rearrangement of compatibility jamo. Its precise intended user convention and key positions need source inspection and testing; do not assume it represents either national standard.
3. **Sebeolsik 390 (korean_sebeolsik_390) — 세벌식 390, three-set.** Initial consonants, vowels and final consonants are represented as distinct key groups. Its symbol arrangement is designed to retain much of the familiar QWERTY punctuation/symbol placement in Korean mode, but some final clusters require sequences rather than a single dedicated key.
4. **Sebeolsik Final (korean_sebeolsik_final) — 세벌식 최종, three-set.** Another three-set layout. It provides all 27 final-consonant forms on the keyboard, while its number and symbol arrangement differs from 390.

**No Korean layout is to be selected as the universal default.** Retain all four current mappings. A user must be able to choose among the mappings, and the North Korean standard must be available as its own separately named and selectable layout.

### North Korean standard: distinct two-set mapping

Research identifies a separate North Korean two-set computer keyboard arrangement, generally referenced as **KPS/국규 9256-93** in technical accounts. Hancom's Korean-language documentation explicitly lists “두벌식 북한” as the layout used as the North Korean standard in 2001. The National Hangeul Museum's comparison shows separate South Korean KS 5715 and North Korean keyboard diagrams. A DPRK computer textbook also reproduces a “국규표준” keyboard diagram.

The distinction is not merely national labeling: the two systems place Hangul jamo on different Latin-key positions. Both use two-set input, but a user trained on one arrangement cannot assume the other arrangement's key positions. This establishes that an additional layout is necessary.

**Identifier discrepancy to resolve:** the National Hangeul Museum webzine's image caption appears to read “국규 9265-93”, while other technical accounts identify the North Korean standard as “국규/KPS 9256-93”. Do not hard-code the standard number into UI or source comments until the original standard/document image is checked. The arrangement itself is the target; the exact standard identifier requires source reconciliation.

Implementation requirements:
- Transcribe the North Korean layout directly from a reliable primary or institutional diagram; do not infer it by rearranging the South Korean layout.
- Verify every unshifted/shifted jamo assignment, punctuation/symbol placement and any special input sequence.
- Preserve QWERTY Latin positions only where the source standard confirms them.
- Feed the correct jamo categories into the existing Hangul composition engine; test initial/medial/final behavior, compound vowels, tense consonants, final clusters and resyllabification.
- Give the layout a distinct name identifying the North Korean standard, without implying it is the sole or default Korean layout.
- Retain the four existing upstream mappings and their behavior.
- Compare actual key positions side by side with the South Korean KS X 5002 arrangement and validate with speakers familiar with the respective standards.

Sources:
- [National Hangeul Museum: South Korean KS 5715, North Korean national layout and joint layout comparison](https://www.hangeul.go.kr/webzine/201806/sub1_1.html) (Korean).
- [Hancom: Korean keyboard layouts, including “두벌식 북한”](https://help.hancom.com/docs/ko-KR/mergedProjects/hoffice_hwp/topics/hancomoffice/hwp/insert/keyboard/keyboard%28korea%29.htm) (Korean).
- [DPRK computer textbook: “국규표준” keyboard diagram](https://mirror.adversec.com/dprk/dprk-34c4/DPRK-34C3-PDFs/Education/Genius/1/computer.pdf#page=85) (Korean).
- [Technical discussion of North Korean KPS 9256-93 and its differences from the South Korean two-set layout](https://pat.im/1027) (Korean; secondary technical source).
- [National Institute of Korean Language research on Hangul keyboard layouts](https://www.korean.go.kr/common/download.do?c_file_name=f79afb81-a760-4a5d-bbd6-8d6e467242b3_0.pdf&file_path=reportData&o_file_name=%EC%BB%B4%ED%93%A8%ED%84%B0+%ED%82%A4%EB%B3%B4%EB%93%9C+%EC%9D%98+%ED%95%9C%EA%B8%80%EB%B0%B0%EC%97%B4%EC%97%B0%EA%B5%AC.pdf) (Korean).

## General acceptance rule

A subtype or layout is not “supported” solely because it exists in method.xml or an asset directory. Each script needs:
- correct character/key mapping;
- composition and Unicode normalization where applicable;
- cursor, backspace, selection and deletion behavior;
- punctuation and mixed-script behavior;
- dictionary and autocorrection behavior appropriate to the script;
- font/glyph rendering on actual target devices;
- manual native-speaker review for layouts and language conventions.
