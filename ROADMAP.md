# Roadmap

> Working sequence; priorities and scope remain subject to owner review of `PROJECT.md`.

## Phase 0 — Fork foundation
- [x] Confirm repository fork and upstream baseline.
- [x] Verify GitHub connector write access.
- [x] Establish project documentation and obtain owner approval.
- [x] Give the fork a distinct Android application ID and display identity.
- [x] Establish a reproducible GitHub Actions debug APK build.
- [ ] Confirm no INTERNET permission in the merged manifest and inspect dependency/manifest contributions.
- [ ] Build and install a baseline fork APK.

## Phase 1 — Deterministic dictionary and prediction
- [x] Initial map of suggestion assembly, dictionary loading, ranking and personal vocabulary paths; deeper integration audit remains in progress.
- [ ] Define prediction precedence and deterministic ranking behavior.
- [ ] Add focused unit tests before changing suggestion behavior.
- [ ] Implement only the gaps not already covered by upstream HeliBoard.
- [ ] Test multilingual dictionary coexistence and regression behavior.

## Phase 2 — User-defined text expansions
- [ ] Specify trigger matching semantics and precedence.
- [ ] Design app-local persistence and migration behavior.
- [ ] Implement CRUD UI and storage.
- [ ] Integrate expansion matches with the input connection/cursor safely.
- [ ] Add tests for punctuation, spaces, casing, cursor movement, composing text, multi-word replacements and deletion.
- [ ] Add import/export and backup behavior.

## Phase 3 — Direct Unicode scripts
- [x] Initial inventory: upstream already has Greek, Hebrew, Arabic, and Korean subtypes/layouts; Japanese subtype/layout is absent. Cyrillic coverage needs exact layout-file verification.
- [ ] Add or adapt Greek and Cyrillic layouts where gaps exist.
- [ ] Add Arabic and Hebrew layouts with RTL/bidi-aware editing tests.
- [ ] Verify shaping, punctuation, numerals, selection and cursor behavior in real target apps.

## Phase 4 — Composition input methods
- [ ] Japanese: decide v1 scope; implement composition pipeline and candidate behavior.
- [ ] Korean: implement/test Hangul jamo composition and selected keyboard layout(s).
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
