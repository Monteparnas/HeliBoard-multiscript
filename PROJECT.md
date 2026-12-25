# HeliBoard Multiscript — Project Definition

> **Status:** Approved working specification, updated 2026-12-25. Open decisions in Section 9 are intentionally deferred and do not block incremental implementation. This document is the governing project brief; implementation details remain subject to evidence from source inspection and testing.

## 1. Purpose

Develop a privacy-preserving, offline Android keyboard based on the HeliBoard codebase, extending it with reliable deterministic text prediction, user-defined text expansions, and practical input methods for scripts that are poorly served by a Latin-layout-plus-copy/paste workflow.

The project is an application fork, not a new keyboard engine. Preserve useful upstream functionality unless there is a clear technical or privacy reason to change it.

## 2. User-facing goals

1. **Offline operation:** no network-dependent typing, prediction, telemetry, or remote services. The shipped app must not require Internet access for normal operation.
2. **Deterministic prediction:** provide editable local dictionaries, prefix completion and local vocabulary learning. Do not introduce an SLM/LLM as the prediction engine.
3. **Text expansion:** let users define trigger → replacement pairs (example: `memail` → a full email address). Expansions must take precedence over ordinary dictionary suggestions and must not be accidentally autocorrected.
4. **Direct script input:** provide usable native-script layouts for scripts such as Greek, Cyrillic, Arabic and Hebrew, rather than requiring copy/paste or a Latin keyboard as the only practical route.
5. **Composition-based input:** support scripts whose ordinary input requires composition/transliteration, notably Japanese and Korean. A simple alternate character layout is not sufficient for these.
6. **Privacy and control:** keep personal dictionaries, expansions and learned data on-device; make data import/export and deletion understandable and user-controlled.

## 3. Platform and delivery constraints

- Android application, derived from HeliBoard.
- The owner works from an Android device and does not want a local PC/command-line build workflow.
- Use GitHub-hosted automation for builds and tests; provide installable APK artifacts for manual installation.
- Keep repository work reviewable through branches and commits. Do not silently publish releases.
- Change the Android application ID so the fork can coexist with the upstream HeliBoard installation.
- Preserve signing continuity for future updates to this fork. Debug builds are suitable for testing, not a stable release-signing strategy.

## 4. Architectural direction

### 4.1 Prediction

Use a deterministic local pipeline:
- dictionary lookup and prefix completion;
- configurable ranking/frequency signals;
- locally learned vocabulary where appropriate;
- explicit precedence rules for expansions;
- no network calls and no generative model dependency.

### 4.2 Text expansion

Implement a dedicated app-owned expansion store and matching layer rather than relying solely on Android's shared User Dictionary shortcut mechanism.

The feature starts with an empty store: no built-in or sample trigger/output pairs. It supports add/edit/delete and a portable JSON format using { trigger, output }. Expansion matches must have explicit priority above ordinary suggestions. Matching semantics (whole-token versus inline, case handling, punctuation boundaries, cursor behavior and multi-word outputs) must be documented and tested; the empty store does not imply seeded matching rules.

### 4.3 Script and input modes

Treat input methods as distinct technical classes:
- **Direct Unicode layouts:** Greek, Cyrillic and other alphabetic scripts.
- **RTL-aware direct layouts:** Arabic and Hebrew, including cursor and bidirectional-text behavior.
- **Transliteration/composition:** Japanese (at minimum a clearly scoped kana/romaji composition path; kanji conversion is a separate substantial feature).
- **Syllable composition:** Korean Hangul composition, including correct handling of initial, medial and final jamo.

Do not claim a language is supported merely because its characters can be placed on keys. Input behavior, text editing, dictionaries and system integration must be tested.

## 5. Non-goals unless separately approved

- Cloud prediction, remote accounts, telemetry or server-side storage.
- SLM/LLM-based next-word generation.
- Replacing the entire HeliBoard UI or rewriting its input engine without evidence that this is necessary.
- Claiming comprehensive language support based on a keyboard layout alone.
- Shipping closed-source glide libraries as a new dependency.

## 6. Privacy and permissions

The upstream manifest currently declares READ_CONTACTS, READ_USER_DICTIONARY, WRITE_USER_DICTIONARY, RECEIVE_BOOT_COMPLETED and VIBRATE. These must be individually audited against actual feature use. Android shared User Dictionary integration must remain available as an optional feature. If the owner opts out, offer a deliberate one-time choice to import shared entries into the app's own dictionary or skip import; do not silently copy data. Do not remove permissions blindly if doing so breaks an existing feature; do not retain them without a documented reason. Disable Android automatic cloud backup and device-to-device data extraction; personal-data backup should be explicit and user-initiated through export/import.

The upstream README states that HeliBoard has no Android Internet permission and is 100% offline. Verify the fork's merged manifest and built APK rather than relying on that statement alone. Any future dependency or manifest change must be checked for network access, exported components and data collection.

## 7. Compatibility and licensing

- Preserve upstream copyright notices, license files and attribution.
- Upstream source includes GPL-3.0-only and Apache-2.0-licensed material; inspect file-level notices before copying or changing code.
- Keep modifications and distribution compliant with the applicable licenses.
- Maintain Android compatibility with the upstream baseline unless a change is justified and documented.

## 8. Acceptance principles

A feature is not complete merely because it compiles. Completion requires:
- automated tests where practical;
- manual input/editing tests on Android;
- regression checks for existing HeliBoard behavior;
- privacy/manifest review for relevant changes;
- documentation of limitations and supported behavior.

## 9. Open decisions requiring owner review

These are intentionally not silently decided:
- Exact initial language/script priority and release scope.
- Whether Japanese v1 includes kanji conversion or only kana composition.
- Whether Japanese input should prioritize romaji, kana flick/12-key, or both.
- Which Korean layout(s) to support first.
- Expansion matching defaults and import/export format.
- Whether the fork should retain Android shared User Dictionary integration.
- Which upstream features, if any, should be disabled or removed after a source-level impact audit.
- Final display name (currently provisionally `HeliBoard Multiscript`) and application ID (`org.monteparnas.heliboard.multiscript`); owner may request changes before first install.
- Release signing and distribution strategy.

## 10. Change control

This file is the working source of truth for project intent. Preserve the open decisions as open; do not invent owner preferences. Record technical implementation choices and evidence in `DECISIONS.md`; update `ROADMAP.md` and `STATUS.md` when scope or implementation state changes. The owner priority list and source inventory are in `LANGUAGE_SUPPORT_MATRIX.md`; feature retention findings are in `FEATURE_RETENTION_AUDIT.md`. For every change to inherited upstream behavior, record the original rationale, expected gain, expected loss/risk and validation in `UPSTREAM_CHANGE_LOG.md`. Never edit `AI_USAGE.md`. If source evidence conflicts with this document, report the conflict instead of silently rewriting the requirement.
