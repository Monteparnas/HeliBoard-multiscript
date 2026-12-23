# Roadmap

> Working sequence; priorities and scope remain subject to owner review of `PROJECT.md`.

## Phase 0 — Fork foundation
- [x] Confirm repository fork and upstream baseline.
- [x] Verify GitHub connector write access.
- [x] Establish project documentation and obtain owner approval.
- [x] Give the fork a distinct Android application ID and display identity.
- [x] Establish a reproducible GitHub Actions debug APK build.
- [ ] Confirm packaged APK has no INTERNET permission (CI guard added; latest run pending) and continue dependency/manifest review.
- [x] Build baseline fork APK successfully (debug artifact uploaded; manual device installation still pending).

## Phase 1 — Deterministic dictionary and prediction
- [x] Initial map of suggestion assembly, dictionary loading, ranking and personal vocabulary paths; deeper integration audit remains in progress.
- [x] Preserve upstream dictionary/prefix prediction and ranking pipeline; no SLM/LLM dependency added.
- [ ] Document and test deterministic prediction precedence where upstream behavior needs adjustment.
- [ ] Add focused regression tests before changing upstream suggestion behavior.
- [x] Avoid duplicating upstream dictionary and prediction features; remaining gaps are being assessed.
- [ ] Test multilingual dictionary coexistence and regression behavior.

## Phase 2 — User-defined text expansions
- [x] Specify initial trigger semantics and precedence: exact, case-sensitive, single-token match on a real word separator; expansion precedes autocorrection. Advanced matching modes remain open.
- [x] Implement app-local SharedPreferences persistence and JSON backup/restore foundation.
- [x] Implement local expansion storage and CRUD UI.
- [x] Integrate exact whole-token expansion at word commit, before dictionary autocorrection.
- [ ] Expand tests for punctuation, spaces, casing, cursor movement, composing text, multi-word replacements and deletion (core store tests added; integration tests pending).
- [x] Add JSON import/export through Android document picker.

## Phase 3 — Direct Unicode scripts
- [x] Initial inventory: upstream already has Greek, Hebrew, Arabic, Korean and multiple Cyrillic subtypes/layouts (including Russian, Ukrainian, Belarusian, Bulgarian, Serbian and Macedonian). Japanese subtype/layout was absent upstream; the fork now adds a romaji-to-hiragana subtype.
- [x] Reuse upstream Greek and Cyrillic layouts; verify individual layout behavior on-device before claiming full support.
- [x] Reuse upstream Arabic and Hebrew layouts; RTL/bidi editing tests remain pending.
- [ ] Verify shaping, punctuation, numerals, selection and cursor behavior in real target apps.

## Phase 4 — Composition input methods
- [x] Implement initial romaji-to-hiragana composition and Japanese subtype; kanji conversion and katakana mode remain out of scope pending later decisions.
- [x] Reuse upstream Hangul jamo composition and its existing Korean layouts; regression validation remains pending.
- [ ] Evaluate dictionary requirements and licensing for each language.
- [ ] Test with varied Android text fields and editor actions.

## Phase 5 — Integration, privacy and release readiness
- [ ] Run unit tests, lint and debug/release builds.
- [ ] Review merged manifest, permissions, exported components and dependencies.
- [ ] Test offline operation with network unavailable.
- [ ] Verify install/upgrade behavior and signing continuity.
- [ ] Document supported languages, limitations, backup/restore and APK installation.
- [ ] Owner review before any release or publication.

## Working rule

Prefer small, testable changes over a broad rewrite. Audit upstream behavior before implementing a feature: if HeliBoard already does it adequately, preserve and document it rather than duplicating it.
