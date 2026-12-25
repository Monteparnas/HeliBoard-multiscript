# Roadmap

 > Working sequence; priorities follow `PROJECT.md` and `LANGUAGE_SUPPORT_MATRIX.md` (updated 2026-12-25).

## Phase 0 — Fork foundation
- [x] Confirm repository fork and upstream baseline.
- [x] Verify GitHub connector write access.
- [x] Establish project documentation and obtain owner approval.
- [x] Give the fork a distinct Android application ID and display identity.
- [x] Establish a reproducible GitHub Actions debug APK build.
- [x] Confirm feature APK has no INTERNET permission (run #36 packaged-permission audit passed); continue dependency/manifest review.
- [x] Build baseline fork APK successfully (debug artifact uploaded; manual device installation still pending).

## Phase 1 — Deterministic dictionary and prediction
- [x] Initial map of suggestion assembly, dictionary loading, ranking and personal vocabulary paths; deeper integration audit remains in progress.
- [x] Preserve upstream dictionary/prefix prediction and ranking pipeline; no SLM/LLM dependency added.
- [ ] Document and test deterministic prediction precedence where upstream behavior needs adjustment.
- [ ] Add focused regression tests before changing upstream suggestion behavior.
- [x] Avoid duplicating upstream dictionary and prediction features; remaining gaps are being assessed.
- [ ] Test multilingual dictionary coexistence and regression behavior.

## Phase 2 — User-defined text expansions
- [x] Implement an initially empty expansion store; no built-in triggers. Portable JSON uses `trigger` and `output`. The current prototype's exact/case-sensitive/word-boundary matching remains provisional.
- [x] Implement app-local SharedPreferences persistence and JSON backup/restore foundation.
- [x] Implement local expansion storage and CRUD UI.
- [x] Integrate exact whole-token expansion at word commit, before dictionary autocorrection.
- [ ] Expand tests for punctuation, spaces, casing, cursor movement, composing text, multi-word replacements and deletion (core store tests added; integration tests pending).
- [x] Add JSON import/export through Android document picker.\n- [ ] Make Android shared User Dictionary integration optional and add explicit import-or-skip migration when opted out.

## Phase 3 — Direct Unicode scripts\n\nThe full priority and coverage inventory is in `LANGUAGE_SUPPORT_MATRIX.md`. Existing upstream layouts (Arabic, Russian, Greek, Hindi, Bengali, Telugu, Korean, Thai, Gujarati, Kannada, Malayalam, Tamil and Khmer) are preservation/validation work, not reimplementation. Sinhala is present but requires source-comment and behavior audit. Ge'ez, Traditional Chinese, Myanmar, Odia and Gurmukhi are new support work.
- [x] Initial inventory: upstream already has Greek, Hebrew, Arabic, Korean and multiple Cyrillic subtypes/layouts (including Russian, Ukrainian, Belarusian, Bulgarian, Serbian and Macedonian). Japanese subtype/layout was absent upstream; the fork now adds a romaji-to-hiragana subtype.
- [x] Reuse upstream Greek and Cyrillic layouts; verify individual layout behavior on-device before claiming full support.
- [x] Reuse upstream Arabic and Hebrew layouts; RTL/bidi editing tests remain pending.
- [ ] Verify shaping, punctuation, numerals, selection and cursor behavior in real target apps.

## Phase 4 — Composition input methods
- [x] Implement initial romaji-to-hiragana composition and Japanese subtype.\n- [ ] Implement kana flick/12-key.\n- [ ] Design offline Japanese kanji conversion and candidate selection.
- [x] Reuse upstream Hangul jamo composition and all four existing Korean layouts; regression validation remains pending.\n- [ ] Provide a Korean layout primer and validate font/glyph coverage.
- [ ] Evaluate dictionary requirements and licensing for each language.
- [ ] Test with varied Android text fields and editor actions.

## Phase 5 — Integration, privacy and release readiness
- [ ] Run unit tests, lint and debug/release builds.
- [ ] Review merged manifest, permissions, exported components and dependencies.
- [ ] Test offline operation with network unavailable.
- [ ] Verify install/upgrade behavior and signing continuity.
- [ ] Document supported languages, limitations, backup/restore and APK installation.
- [ ] Owner review before any release or publication.

## Working rule\n\nEvery change to inherited upstream behavior must be recorded in `UPSTREAM_CHANGE_LOG.md`, including upstream rationale/comments, expected gain, expected loss/risk and validation. Never edit `AI_USAGE.md`.

Prefer small, testable changes over a broad rewrite. Audit upstream behavior before implementing a feature: if HeliBoard already does it adequately, preserve and document it rather than duplicating it.
