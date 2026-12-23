# Roadmap

> Working sequence; priorities and scope remain subject to owner review of `PROJECT.md`.

## Phase 0 — Fork foundation
- [x] Confirm repository fork and upstream baseline.
- [x] Verify GitHub connector write access.
- [x] Establish project documentation and obtain owner approval.
- [x] Give the fork a distinct Android application ID and display identity.
- [x] Establish a reproducible GitHub Actions debug APK build.
- [ ] Confirm no INTERNET permission in the merged manifest and inspect dependency/manifest contributions.
- [x] Build baseline fork APK successfully (debug artifact uploaded; manual device installation still pending).

## Phase 1 — Deterministic dictionary and prediction
- [x] Initial map of suggestion assembly, dictionary loading, ranking and personal vocabulary paths; deeper integration audit remains in progress.
- [ ] Define prediction precedence and deterministic ranking behavior.
- [ ] Add focused unit tests before changing suggestion behavior.
- [ ] Implement only the gaps not already covered by upstream HeliBoard.
- [ ] Test multilingual dictionary coexistence and regression behavior.

## Phase 2 — User-defined text expansions
- [ ] Specify trigger matching semantics and precedence.
- [x] Implement app-local SharedPreferences persistence and JSON backup/restore foundation.
- [x] Implement local expansion storage and CRUD UI.
- [x] Integrate exact whole-token expansion at word commit, before dictionary autocorrection.
- [ ] Expand tests for punctuation, spaces, casing, cursor movement, composing text, multi-word replacements and deletion (core store tests added; integration tests pending).
- [x] Add JSON import/export through Android document picker.

## Phase 3 — Direct Unicode scripts
- [x] Initial inventory: upstream already has Greek, Hebrew, Arabic, and Korean subtypes/layouts; Japanese subtype/layout is absent. Cyrillic coverage needs exact layout-file verification.
- [ ] Add or adapt Greek and Cyrillic layouts where gaps exist.
- [ ] Add Arabic and Hebrew layouts with RTL/bidi-aware editing tests.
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
