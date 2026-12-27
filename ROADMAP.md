# Roadmap

> Working sequence; priorities follow `PROJECT.md` and `LANGUAGE_SUPPORT_MATRIX.md` (updated 2026-12-27).

## Phase 0 — Fork foundation
- [x] Confirm repository fork and upstream baseline.
- [x] Verify GitHub connector write access.
- [x] Establish project documentation and obtain owner approval.
- [x] Give the fork a distinct Android application ID and display identity; retain the current values.
- [x] Establish a GitHub Actions debug APK build.
- [x] Confirm packaged APK has no INTERNET permission (latest build run #41 audit passed).
- [x] Build current source APK successfully; artifact uploaded, manual device installation still pending.
- [ ] Complete current controlled test-build workflow #53; previous unit-test run failed on Maven Central HTTP 429. The current workflow uses Gradle; confirm the exact task before describing it as Maven or claiming test execution.
- [ ] Validate the APK on a real Android device.

## Phase 1 — Deterministic dictionary and prediction
- [x] Initial map of suggestion assembly, dictionary loading, ranking and personal vocabulary paths.
- [x] Preserve upstream dictionary/prefix prediction and ranking pipeline; no SLM/LLM dependency added.
- [ ] Document and test deterministic prediction precedence where upstream behavior needs adjustment.
- [ ] Add focused regression tests before changing upstream suggestion behavior.
- [x] Avoid duplicating upstream dictionary and prediction features; remaining gaps are being assessed.
- [ ] Test multilingual dictionary coexistence and regression behavior.

## Phase 2 — User-defined text expansions
- [x] Implement an initially empty expansion store; no built-in triggers. Portable JSON uses `trigger` and `output`.
- [x] Implement app-local SharedPreferences persistence and JSON backup/restore foundation.
- [x] Implement local expansion storage and CRUD UI.
- [x] Integrate exact whole-token expansion at word commit, before dictionary autocorrection.
- [x] Preserve exact, case-sensitive, separator-triggered matching; no normalization, fuzzy matching, prefix matching or partial-token expansion.
- [ ] Expand tests for separator classes, punctuation, casing, cursor movement, composing text, multi-word replacements and deletion (core store tests added; integration tests pending).
- [x] Add JSON import/export through Android document picker.

## Phase 3 — Android shared User Dictionary consent and import
- [x] Show a first-enable selector requiring an explicit choice; neither sharing state is preselected. Wizard abandonment leaves sharing UNSET/fail-closed.
- [x] Gate every Android shared User Dictionary read/write path behind that choice, including `UserBinaryDictionary` and `PersonalDictionaryScreen`.
- [x] Preserve keyboard → app-owned dictionary communication; only the app-owned dictionary layer communicates with the Android provider.
- [x] Add durable app-owned storage for imported shared entries; the existing binary dictionary is a rebuildable cache and can be deleted by the separate upstream personalized-dictionary preference.
- [x] When disabled, close provider communication without rerouting ordinary keyboard operations.
- [x] Show a distinct repeatable Import shared dictionary button while sharing is disabled or UNSET/fail-closed, on a dedicated no-input screen/section (not in the provider-editing screen).
- [x] On button press, briefly open read access, copy entries through the existing mechanism, then close the gate; never write to the shared dictionary.
- [x] Ensure the import action screen does not present a text field or cause the keyboard to appear.
- [ ] Test repeated imports, duplicates, cancellation, provider failure, persistence across cache recreation and gate closure on all exit paths.

## Phase 4 — Direct Unicode scripts
The full priority and coverage inventory is in `LANGUAGE_SUPPORT_MATRIX.md`. Existing upstream layouts (Arabic, Russian, Greek, Hindi, Bengali, Telugu, Korean, Thai, Gujarati, Kannada, Malayalam, Tamil and Khmer) are preservation/validation work, not reimplementation. Sinhala is present but requires source-comment and behavior audit. Ge'ez, Traditional Chinese, Myanmar, Odia and Gurmukhi are new support work.
- [x] Initial inventory: upstream already has Greek, Hebrew, Arabic, Korean and multiple Cyrillic subtypes/layouts (including Russian, Ukrainian, Belarusian, Bulgarian, Serbian and Macedonian). Japanese subtype/layout was absent upstream; the fork now adds a romaji-to-hiragana subtype.
- [x] Reuse upstream Greek and Cyrillic layouts; verify individual layout behavior on-device before claiming full support.
- [x] Reuse upstream Arabic and Hebrew layouts; RTL/bidi editing tests remain pending.
- [ ] Verify shaping, punctuation, numerals, selection and cursor behavior in real target apps.
- [ ] Add and validate new script support according to the ordered matrix.

## Phase 5 — Composition input methods
- [x] Implement initial romaji-to-hiragana composition and Japanese subtype.
- [ ] Implement Japanese kana flick/12-key.
- [ ] Design offline Japanese kanji conversion and candidate selection.
- [x] Reuse upstream Hangul jamo composition and retain all four existing Korean layouts; regression validation remains pending.
- [x] Add the North Korean KPS 9256 two-set Korean keyboard as a separate mapping; retain the four upstream layouts. Source cross-check is documented; the normative original standard itself has not been located.
- [ ] Compare the existing Korean Phonetic and three-set mappings against their intended conventions; retain all four.
- [x] Replace the implicit Korean Dubeolsik fallback with a first-use selector requiring explicit choice among all five Korean layouts, with no preselected option; persist the choice. If Wizard is abandoned, use phonetic Hangul as the silent fallback. Do not move KPS 9256 to first position.
- [ ] Audit Korean font/glyph coverage on target Android versions and devices.
- [ ] Evaluate dictionary requirements and licensing for each language.
- [ ] Test with varied Android text fields and editor actions.

## Phase 6 — Upstream feature and package-visibility audit
- [x] Preliminary feature-retention audit; no upstream features removed.
- [x] Trace the two manifest package-visibility queries to their documented purposes.
- [ ] Trace every caller of the launcher-app enumeration helper and confirm whether any narrower query can preserve the app-name dictionary and UI behavior.
- [ ] Reproduce/understand the third-party IME visibility issue and the reported MIUI regression before considering any change to the wildcard query.
- [ ] Do not modify the manifest queries until each dependency, upstream rationale and compatibility consequence is verified.
- [ ] Reassess the temporary gesture-data-gathering subsystem only after upstream confirms the collection/project lifecycle has ended; preserve gesture typing.

## Phase 7 — Integration, privacy and distribution readiness
- [ ] Run unit tests, lint and debug/release builds.
- [ ] Review merged manifest, permissions, exported components and dependencies.
- [ ] Test offline operation with network unavailable.
- [ ] Verify install/upgrade behavior and signing continuity.
- [ ] Document supported languages, limitations, backup/restore and APK installation.
- [ ] Use GitHub Actions artifacts for development/testing.
- [ ] Consider a GitHub Release only after owner review, device validation and stable signing.
- [ ] F-Droid feasibility is aspirational and can be assessed later; Google Play Store is excluded.
- [ ] Owner review before any release or publication.

## Working rule

Every change to inherited upstream behavior must be recorded in `UPSTREAM_CHANGE_LOG.md`, including upstream rationale/comments, expected gain, expected loss/risk and validation. Never edit `AI_USAGE.md`.

Prefer small, testable changes over a broad rewrite. Audit upstream behavior before implementing a feature: if HeliBoard already does it adequately, preserve and document it rather than duplicating it.


## Phase 8 — Owner device evaluation and independent debugging (2026-12-26)
- [x] Owner installed the debug APK and is actively typing with it.
- [x] Owner reports Japanese romaji-to-hiragana works.
- [x] Owner reports expansion setup and export work.
- [ ] Resolve expansion presentation contract: suggestion-strip candidate, automatic separator-triggered replacement, or both. Do not change implementation until owner decides.
- [ ] Investigate restart during “make keyboard active” setup action without assuming app fault or OS fault; compare with the independently reported Recent/Overview restart.
- [ ] Establish whether the symptom is a full reboot, SystemUI/launcher crash, IME process crash, or another navigation failure using uptime/boot-time evidence and system logs where available.
- [ ] Run the full test battery in TEST_LOG.md, recording both expected behavior and unintended regressions.
- [ ] Have a qualitatively distinct agent independently debug the same repository/commit using DEBUG_HANDOFF.md; keep that review separate from implementation.
- [ ] Evaluate historical Man'yōgana as a separately scoped Japanese phonetic candidate mode. Do not conflate it with modern kana-to-kanji conversion.
- [ ] Design durable app-owned storage for imported Android User Dictionary entries only after owner approval; keep the binary dictionary as a rebuildable cache.
- [ ] Retry unit-test validation only after the Maven Central 429 condition is reasonably believed to have cleared; do not change source or repeatedly retry merely to bypass a transient limit.

## Documentation authorship rule
- [ ] Identify AI-generated/AI-assisted code and human-authored/upstream code in AI_CODE_PROVENANCE.md; do not infer authorship from Git commit author fields alone.
- [ ] Keep AI_USAGE.md owner-maintained and untouched.


## Phase 9 — Approved backlog implementation (2026-12-26)
- [x] Owner approved expansion suggestion mode as default, with automatic separator commitment as alternate.
- [x] Add persisted mode preference (default suggestion) and settings selector.
- [x] Add initial exact-match high-priority suggestion integration; preserve trigger and suppress autocorrection for exact expansion triggers in suggestion mode.
- [ ] Add automated tests for candidate ordering, manual selection, separator-without-selection, mode persistence and regressions.
- [x] Owner approved Level-2 Japanese Ateji candidate model; specification created in `JAPANESE_ATEJI_INPUT.md`.
- [ ] Curate and source-verify mora-to-character dataset: modern kana, Unicode historical kana and attested phonetic kanji.
- [ ] Implement offline candidate layout and selection; no semantic conversion.
- [x] Owner approved SQLite as durable imported shared-dictionary store; architecture created in `SHARED_DICTIONARY_STORAGE.md`.
- [x] Implement initial SQLite store and provider access boundary with tri-state consent.
- [x] Integrate imported rows into the rebuildable UserBinaryDictionary cache.
- [x] Add repeatable read-only import action and mark the local cache for rebuild.
- [x] Route PersonalDictionaryScreen and learned-word provider writes through the dictionary-layer gate.
- [x] Add SQLite/consent unit tests; execution pending.
- [ ] Implement KPS 9256 as a separate fifth Korean layout; retain all four upstream layouts.
- [ ] After KPS 9256 implementation, add first-enable selector only for Korean system-locale preselection; no preselected option.
- [ ] Continue backlog; no confirmed application bug requires waiting.

## Low-priority diagnosis — KISS UI / activation reboot
- [ ] Design evidence collection: record device/build/navigation mode, capture uptime/boot reason before/after, and obtain bug report/logcat if available.
- [ ] Separate tests: unsupported KISS Recent/Overview control; keyboard enabled but not selected; make-active through wizard; make-active through Android Settings; switch away/back.
- [ ] Determine whether the event is an actual full reboot and whether it is reproducible from keyboard activation alone.
- [ ] Inspect Android input-method activation path only after device-level evidence exists.
- [ ] Do not change setup/activation code or alter system packages absent a reproducible app-specific trace.


## Implementation checkpoint — 2026-12-26
- [x] Expansion suggestion/commit mode source and settings UI added; test and APK verification pending.
- [x] SQLite imported dictionary store, consent state and provider access boundary added; test and APK verification pending.
- [ ] Complete Ateji dataset curation and implement the offline mora candidate layout.
- [ ] Review all provider call sites and verify no path bypasses SharedUserDictionaryAccess.
- [ ] Run automated tests after Maven Central 429 clears; do not rerun workflows merely to probe the rate limit.

- [x] Import initial CC0 Unicode hentaigana source table for Ateji curation.
- [ ] Cross-check raw hentaigana rows against NINJAL and build verified mora candidate data.

- [x] Persist per-locale cache invalidation markers so app process death cannot discard an import-triggered rebuild request.

- [x] Surface shared-dictionary tri-state consent in first-use wizard with no default and require a saved choice before Finish.
- [x] Retain settings-screen consent change and repeatable import control while Disabled.

- [x] Restore inherited `getSpecificallySortedLocales` after CI caught its accidental removal; current source fix awaits an authorized build.

- [x] Verify the existing no-backup policy excludes app database and device-protected data; new imported store explicitly uses credential-protected storage.


## Korean KPS 9256 implementation — 2026-12-26
- [x] Add `korean_kps_9256.json` as a separate software layout.
- [x] Add a separate `ko-KP` subtype without replacing the four upstream Korean subtypes.
- [x] Add hardware-keyboard mapping to `HangulEventDecoder` using compatibility jamo for the existing HangulCombiner.
- [x] Add automated tests for all 26 letter keys, shifted states, software JSON consistency and a Hangul composition sample.
- [ ] Run tests and validate on device; no current workflow validates these changes.
- [ ] Add the conditional first-enable selector after mapping validation; it is only required where Korean would otherwise be preselected by system locale, and must have no preselected option.


## Phase 10 — Owner-approved 2026-12-27 additions

### Japanese/East Asian input
- [x] Add Japanese/East Asian punctuation and graphic-sign layers; avoid US-symbol fallback for Japanese (source implementation complete; CI/device validation pending).
- [x] Add appropriate Japanese spacing, including U+3000 IDEOGRAPHIC SPACE and typographic spaces (source implementation complete; CI/device validation pending).
- [ ] Preserve kana composition and all existing upstream layout/features.

### Universal international spacing
- [x] Split the space bar into independently selectable ordinary space U+0020 and NARROW NO-BREAK SPACE U+202F regions on every layout (source implementation complete; CI/device validation pending).
- [ ] Test exact codepoint output, touch boundaries, long-press/gesture interactions, editor behavior, RTL and mixed-script use.

### Extensible Ateji candidate dictionary
- [ ] Treat Unicode CJK ideographs as a possible bulk character catalogue; verify whether a full catalogue already exists before adding a duplicate.
- [ ] Support user-added Unicode characters with arbitrary user-supplied pronunciation readings; index candidates under any mora that begins the reading.
- [ ] Keep the curated default candidate set separate from user additions and preserve provenance for historical built-ins.
- [ ] Reuse HeliBoard's manual list/edit/delete interaction for candidate management; no automated cleaning or pruning process.
- [ ] Test Unicode scalar validity, supplementary-plane characters, reading/mora indexing, persistence and cache rebuild.

### Cross-language Acronym/Names/Brands dictionary — approved design, implementation pending
- [x] Owner approved a separate global lexicon queried regardless of active language; keep it independent of language dictionaries.
- [x] Owner approved a global blocklist/control for acronym/name/brand candidates; blocking must not suppress ordinary-language homographs.
- [x] Owner approved case-aware correction that preserves all-uppercase input.
- [x] Recognize probable acronym/name/brand input and route additions to the global dictionary rather than the active language dictionary.
- [ ] Implementation and tests remain pending; this documentation update does not start implementation.

### Future idea — multilingual dictionary management during code-switching (not backlog)
- Consider detecting words from other enabled languages during mixed-language input and offering suggestions from the matching language without requiring a layout switch.
- Automatic transliteration into a distinct enabled script may be considered as part of that future design.
- Explicitly outside the current backlog; do not schedule or implement without a later owner request.
