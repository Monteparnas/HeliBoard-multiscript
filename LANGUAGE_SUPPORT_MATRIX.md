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

Korean Hangul is typed as a sequence of jamo (consonant and vowel components) that the IME composes into syllable blocks. A syllable generally has an initial consonant (choseong), a medial vowel (jungseong), and an optional final consonant (jongseong). Correct composition must handle double consonants, compound vowels, final clusters, and moving a final consonant to the next syllable when a vowel follows.

HeliBoard currently exposes these four choices:

1. **Korean (korean) — two-set / Dubeolsik.** The mainstream standard physical-keyboard arrangement. Consonants are mainly on the left and vowels on the right; shifted keys provide tense consonants and related forms. This is the best baseline to learn first if the goal is compatibility with common Korean typing conventions.
2. **Korean Phonetic (korean_phonetic).** A sound-oriented rearrangement of jamo. It is an alternative mapping, not a different Hangul writing system.
3. **Sebeolsik 390 (korean_sebeolsik_390).** A three-set arrangement with distinct positions for initial consonants, vowels and final consonants. It can reduce some same-hand alternation and has a different learning curve; it is less familiar to users trained on the mainstream two-set layout.
4. **Sebeolsik Final (korean_sebeolsik_final).** Another three-set arrangement, with its own allocation of jamo and shifted alternatives.

The shared Hangul combiner recognizes both Dubeolsik-style compatibility jamo and separate modern initial/medial/final jamo. It contains distinct combination tables for two-set and three-set input. Thus layout selection is not merely visual: the key map must emit the correct jamo categories for the combiner.

**Recommendation for initial validation:** keep all four; treat two-set/Dubeolsik as the reference baseline, then test the phonetic and two three-set variants separately. Do not choose one as the only supported Korean layout without the owner's preference and testing.

## General acceptance rule

A subtype or layout is not “supported” solely because it exists in method.xml or an asset directory. Each script needs:
- correct character/key mapping;
- composition and Unicode normalization where applicable;
- cursor, backspace, selection and deletion behavior;
- punctuation and mixed-script behavior;
- dictionary and autocorrection behavior appropriate to the script;
- font/glyph rendering on actual target devices;
- manual native-speaker review for layouts and language conventions.
