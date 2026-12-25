# Language and Input Support Matrix

**Working priority order supplied by the owner (2026-12-25).** This is an inventory of the current upstream/fork source, not a claim that every listed layout has passed functional or native-speaker testing. “Present” means an enabled subtype/layout is present in the inspected source unless a caveat is stated.

Legend:
- ~~Strikethrough~~ — HeliBoard already contains the relevant baseline support; preserve it and test it rather than reimplementing it.
- **Partial** — some input path exists, but the requested scope is not complete.
- **Missing** — no matching subtype/layout/composition path was found in the inspected source.
- **Audit** — source contains a layout but also contains a warning or contradictory comment.

| Priority | Language / script | Current source status | Work remaining |
|---:|---|---|---|
| 01 | Japanese — kana flick/12-key + romaji | **Partial.** The fork adds a romaji-to-hiragana prototype; upstream had no Japanese subtype. No kana flick/12-key path. | Build a native kana flick/12-key layout; validate romaji composition and editing. |
| 02 | Japanese Kanji support | **Missing.** No kanji conversion or candidate-conversion engine. | Design local/offline conversion and candidate workflow; this is a major separate feature, not a keyboard-layout task. |
| 03 | ~~Standard Arabic~~ | Upstream has Arabic, Arabic PC and Hijai layouts. | Preserve. Validate RTL, punctuation, cursor movement, mixed-script editing and dictionaries. |
| 04 | ~~Russian Cyrillic~~ | Upstream has Russian, Russian Extended and Russian Student layouts. | Preserve. Validate input and dictionary behavior. |
| 05 | ~~Modern Greek~~ | Upstream Greek layout/subtype exists. | Preserve and validate. |
| 06 | ~~Hindi~~ | Upstream has Hindi, Hindi Compact and Hindi Phonetic layouts. | Preserve; test conjuncts, matras, reordering and dictionary behavior. |
| 07 | ~~Bengali~~ | Upstream has multiple layouts (including Unijoy, Akkhor, Probhat, InScript, Baishakhi) and a Khipro combiner path. | Preserve; validate composition and regional conventions. |
| 08 | ~~Telugu~~ | Upstream Telugu layout/subtype exists. | Preserve; validate vowel signs, conjuncts and editing. |
| 09 | Ge'ez | **Missing.** No Ge'ez/Ethiopic subtype or layout found. | Design script coverage and input method; do not equate glyph coverage with a usable layout. |
| 10 | Traditional Chinese | **Missing.** No Chinese subtype or input engine found. | Decide which input methods are in scope (e.g. Zhuyin, Cangjie, Pinyin-to-Traditional conversion); offline candidate conversion is a substantial feature. |
| 11 | ~~Korean~~ | Upstream has four Korean layouts and a Hangul composition engine. | Preserve. Owner requested a layout primer; compare the four choices before selecting defaults. |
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

## Korean layout primer

Hangul syllables are composed from three roles: **초성 (choseong, initial consonant), 중성 (jungseong, medial vowel), and 종성 (jongseong, optional final consonant/coda)**. The visible syllable block is assembled from those parts. The IME must handle compound vowels, tense consonants, final clusters, and resyllabification when a following vowel causes a final consonant to become the next syllable's initial.

HeliBoard exposes four mappings:

1. **Korean (korean) — 두벌식 / Dubeolsik, two-set.** The mainstream standard arrangement. Consonants and vowels form the two sets; the same consonant key can serve as an initial or final according to composition context. On HeliBoard's phone layout, the mapping follows the familiar QWERTY sequence across three rows. This is the sensible reference layout for learning Korean input and compatibility with common Korean keyboards.
2. **Korean Phonetic (korean_phonetic).** A phonetic/sound-oriented rearrangement of compatibility jamo. It is an alternative mapping, not a different Hangul writing system or the standard two-set layout. The actual key positions should be inspected and tested before recommending it.
3. **Sebeolsik 390 (korean_sebeolsik_390) — 세벌식 390, three-set.** Initial consonants, vowels and final consonants are represented as distinct key groups. Its symbol arrangement is designed to retain much of the familiar QWERTY punctuation/symbol placement in Korean mode, but some final clusters require sequences rather than a single dedicated key.
4. **Sebeolsik Final (korean_sebeolsik_final) — 세벌식 최종, three-set.** Another three-set layout. It provides all 27 final-consonant forms on the keyboard, while its number and symbol arrangement differs from 390. It is more directly complete for final-cluster entry, at the cost of a less familiar symbol/number layout.

The distinction is substantive: two-set does not label initial and final consonants separately, while three-set does. The Hangul combiner has separate combination tables for Dubeolsik and Sebeolsik input. Thus layout selection is not merely visual: each layout must emit the correct jamo categories for the composer.

**Practical orientation:** if you already know no Korean layout, start by learning Dubeolsik. It is the common standard and best baseline. Keep the other three available; a user already trained on Sebeolsik may prefer 390 or Final. Do not choose a single default beyond Dubeolsik without your preference and actual typing tests.

Sources for the distinctions and layouts:
- [Hancom Korean keyboard layout reference](https://help.hancom.com/hoffice/multi/ko_kr/finder/insert/keyboard/keyboard%28korea%29.htm) (Korean-language documentation for 390 and Final).
- [National Institute of Korean Language research on Hangul keyboard layouts](https://www.korean.go.kr/common/download.do?c_file_name=f79afb81-a760-4a5d-bbd6-8d6e467242b3_0.pdf&file_path=reportData&o_file_name=%EC%BB%B4%ED%93%A8%ED%84%B0+%ED%82%A4%EB%B3%B4%EB%93%9C%EC%9D%98+%ED%95%9C%EA%B8%80%EB%B0%B0%EC%97%B4%EC%97%B0%EA%B5%AC.pdf) (Korean-language research).
## General acceptance rule

A subtype or layout is not “supported” solely because it exists in method.xml or an asset directory. Each script needs:
- correct character/key mapping;
- composition and Unicode normalization where applicable;
- cursor, backspace, selection and deletion behavior;
- punctuation and mixed-script behavior;
- dictionary and autocorrection behavior appropriate to the script;
- font/glyph rendering on actual target devices;
- manual native-speaker review for layouts and language conventions.
