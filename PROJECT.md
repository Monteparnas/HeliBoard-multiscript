# HeliBoard Multiscript — Project Definition

> **Status:** Approved working specification, updated 2026-12-26. This document is the governing project brief; implementation details remain subject to evidence from source inspection and testing.

## 1. Purpose

Develop a privacy-preserving, offline Android keyboard based on the HeliBoard codebase, extending it with reliable deterministic text prediction, user-defined text expansions, and practical input methods for scripts that are poorly served by a Latin-layout-plus-copy/paste workflow.

The project is an application fork, not a new keyboard engine. Preserve useful upstream functionality unless there is a clear technical or privacy reason to change it. Do not remove inherited features without a specific, verified rationale and owner approval.

## 2. User-facing goals

1. **Offline operation:** no network-dependent typing, prediction, telemetry, or remote services. The shipped app must not require Internet access for normal operation.
2. **Deterministic prediction:** provide editable local dictionaries, prefix completion and local vocabulary learning. Do not introduce an SLM/LLM as the prediction engine.
3. **Text expansion:** let users define trigger → output pairs. Expansions must take precedence over ordinary dictionary suggestions and must not be accidentally autocorrected.
4. **Direct script input:** provide usable native-script layouts for scripts such as Greek, Cyrillic, Arabic and Hebrew, rather than requiring copy/paste or a Latin keyboard as the only practical route.
5. **Composition-based input:** support scripts whose ordinary input requires composition/transliteration, notably Japanese and Korean. A simple alternate character layout is not sufficient for these.
6. **National-layout parity:** where a writing system has distinct national standards or materially different key arrangements, represent those arrangements separately. Korean must include a North Korean-standard layout as well as all retained upstream layouts. South Korean arrangements must not be treated as the universal/default Korean standard.
7. **Privacy and control:** keep personal dictionaries, expansions and learned data on-device; make data import/export and deletion understandable and user-controlled.

## 3. Platform and delivery constraints

- Android application, derived from HeliBoard.
- The owner works from an Android device and does not want a local PC/command-line setup as a prerequisite.
- Use GitHub Actions for builds and tests; provide installable APK artifacts for manual installation.
- GitHub Releases may be used for eventual distribution after owner review, stable signing and validation.
- **Google Play Store distribution is explicitly excluded.**
- F-Droid is an aspiration, not a current commitment or release requirement.
- Keep repository work reviewable through branches and commits. Do not silently publish releases.
- Keep the existing fork application ID `org.monteparnas.heliboard.multiscript` and display name “HeliBoard Multiscript”. Do not rename or repackage without explicit owner approval.
- Preserve signing continuity for future updates to this fork. Debug builds are suitable for testing, not a stable release-signing strategy.

## 4. Architectural direction

### 4.1 Prediction and dictionaries

Use a deterministic local pipeline:
- dictionary lookup and prefix completion;
- configurable ranking/frequency signals;
- locally learned vocabulary where appropriate;
- explicit precedence rules for expansions;
- no network calls and no generative model dependency.

The keyboard should communicate with its own dictionary layer. That dictionary layer is responsible for communication with Android's shared User Dictionary. Do not make ordinary keyboard input paths communicate with the Android provider independently.

### 4.2 Text expansion

Implement a dedicated app-owned expansion store and matching layer rather than relying solely on Android's shared User Dictionary shortcut mechanism.

The feature starts with an empty store: no built-in or sample trigger/output pairs. It supports add/edit/delete and a portable JSON format using `trigger` and `output`.

**Matching rule is fixed for the current prototype:** exact match, case-sensitive, and separator-triggered. Do not introduce case folding, normalization, fuzzy matching, prefix matching, partial-token matching or implicit expansion. The trigger must match the complete token and expansion occurs only when a separator is committed. Keep this behavior unchanged unless the owner explicitly revises it.

Expansion presentation defaults to a high-priority selectable suggestion immediately after the typed trigger. The trigger remains visible for confirmation. Selecting the candidate substitutes the configured output; pressing a separator without selecting commits the trigger unchanged and suppresses ordinary autocorrection for that exact trigger. A setting switches to the existing automatic separator-triggered commitment mode. Preserve output exactly as stored; test punctuation, whitespace, cursor position, composing text and multi-word output without weakening the matching rule.

### 4.3 Script and input modes

Treat input methods as distinct technical classes:
- **Direct Unicode layouts:** Greek, Cyrillic and other alphabetic scripts.
- **RTL-aware direct layouts:** Arabic and Hebrew, including cursor and bidirectional-text behavior.
- **Transliteration/composition:** Japanese romaji-to-hiragana composition.
- **Mora candidate input:** Japanese Ateji layout: a Level-2 one-to-many table mapping each mora to modern kana and attested historical sound-writing candidates. This is direct sound delivery, not semantic kanji conversion or a contextual historical orthography engine. See `JAPANESE_ATEJI_INPUT.md`.
- **Syllable composition:** Korean Hangul composition, including correct handling of initial, medial and final jamo.
- **National layout variants:** separate layouts where the key mapping or input conventions differ by national standard.

For Korean:
- Retain all four existing upstream mappings: Korean/Dubeolsik, Korean Phonetic, Sebeolsik 390 and Sebeolsik Final.
- Add a separate North Korean-standard two-set keyboard mapping.
- Do not designate the South Korean Dubeolsik layout as a universal or preselected default. Implement KPS 9256 first while retaining all four upstream mappings. After the mapping exists, add an explicit first-enable selector only for devices whose system locale would otherwise preselect Korean; no option may be preselected. When another language is already preselected, adding Korean is an explicit layout choice and the user chooses the desired Korean layout at that point.
- Compare all layouts against source documentation; do not assume the existing alternatives are country-neutral or equivalent.
- Use the existing Hangul composition engine where it correctly supports the additional mapping; validate emitted jamo categories and composition.

Do not claim a language is supported merely because its characters can be placed on keys. Input behavior, text editing, dictionaries and system integration must be tested.

### 4.4 Android shared User Dictionary consent and import

Shared User Dictionary integration is optional, but the user must explicitly choose. There is **no default selection**.

- On the first time the keyboard is enabled, show a selector that requires the user to choose whether shared Android User Dictionary communication is enabled or disabled. Neither option is preselected.
- Keep the keyboard's ordinary communication with its own dictionary unchanged.
- The app-owned dictionary layer is the only component that opens communication with the Android shared User Dictionary. The keyboard continues to use this dictionary layer regardless of the sharing choice; do not add a second provider path from the keyboard or UI.
- When sharing is enabled, the dictionary layer may read the shared dictionary as part of normal dictionary operation, according to the existing architecture.
- When sharing is disabled, close the provider communication gate. Do not reroute keyboard operations or disable the app-owned dictionary.
- The existing binary dictionary file is a rebuildable cache, not the durable source of truth for imported entries. Persist imported entries in an app-private SQLite database independent of that cache, and repopulate/refresh the cache from the app-owned store when it is recreated. The implementation design is in `SHARED_DICTIONARY_STORAGE.md`. The shared-provider gate must not be conflated with the separate upstream personalized-dictionary enable/disable preference.
- Only while sharing is disabled, show a distinct **Import shared dictionary** button in a dedicated no-input screen/section. It is not a typing field or an automatic migration prompt. Do not place the import action inside a text-entry flow.
- Pressing that button briefly opens the read gate, reads and copies shared entries into the app's own dictionary using the existing copying mechanism, then closes the gate. It must not write to or modify the shared dictionary.
- The import button remains available whenever sharing is disabled; it is not a one-time-only control. Repeated use must be safe and must not create uncontrolled duplicates. The import action must read the provider, persist a durable app-owned copy, update/rebuild the local binary cache as needed, and then close the provider gate.
- The import screen/action must not present a text-entry field that causes the keyboard to appear during the import operation.
- Audit every provider read/write path, including `PersonalDictionaryScreen`, so disabling sharing actually closes all shared-provider communication. That upstream screen currently reads, adds and deletes shared-provider entries and has text-entry controls; it must not bypass the gate. The import button must remain separate from that text-entry UI.

## 5. Feature retention

Preserve upstream features, layouts, languages and optional integrations by default. An optional feature that has no effect when disabled should generally remain. Do not remove a feature because it is outside the current priority list.

Before changing or removing inherited behavior, verify why upstream implemented it by inspecting source comments, documentation, call sites, tests and relevant upstream discussions. Record the original rationale, expected gains, expected losses/risks and validation in `UPSTREAM_CHANGE_LOG.md`. If the rationale is unclear, leave the code unchanged and report the gap.

## 6. Non-goals unless separately approved

- Cloud prediction, remote accounts, telemetry or server-side storage.
- SLM/LLM-based next-word generation.
- Replacing the entire HeliBoard UI or rewriting its input engine without evidence that this is necessary.
- Claiming comprehensive language support based on a keyboard layout alone.
- Shipping closed-source glide libraries as a new dependency.
- Google Play Store publication.

## 7. Privacy and permissions

The upstream manifest currently declares READ_CONTACTS, READ_USER_DICTIONARY, WRITE_USER_DICTIONARY, RECEIVE_BOOT_COMPLETED and VIBRATE. Audit each against actual feature use. Do not remove permissions blindly if doing so breaks an existing feature; do not retain them without a documented reason. Shared User Dictionary access must obey the explicit selector and communication-gate behavior in Section 4.4.

The upstream README states that HeliBoard has no Android Internet permission and is 100% offline. Verify the fork's merged manifest and built APK rather than relying on that statement alone. Any future dependency or manifest change must be checked for network access, exported components and data collection.

Disable Android automatic cloud backup and device-to-device data extraction; personal-data backup should be explicit and user-initiated through export/import.

## 8. Compatibility and licensing

- Preserve upstream copyright notices, license files and attribution.
- Upstream source includes GPL-3.0-only and Apache-2.0-licensed material; inspect file-level notices before copying or changing code.
- Keep modifications and distribution compliant with the applicable licenses.
- Maintain Android compatibility with the upstream baseline unless a change is justified and documented.

## 9. Acceptance principles

A feature is not complete merely because it compiles. Completion requires:
- automated tests where practical;
- manual input/editing tests on Android;
- regression checks for existing HeliBoard behavior;
- privacy/manifest review for relevant changes;
- documentation of limitations and supported behavior;
- native-speaker review for language/layout conventions;
- side-by-side key-position validation for national keyboard variants;
- verification that shared User Dictionary access is impossible while disabled, except for the explicit import action's temporary read window.

## 10. Change control

This file is the working source of truth for project intent. Preserve settled owner decisions and do not reopen them as implementation defaults. Record technical implementation choices and evidence in `DECISIONS.md`; update `ROADMAP.md` and `STATUS.md` when scope or implementation state changes. The owner priority list and source inventory are in `LANGUAGE_SUPPORT_MATRIX.md`; feature retention findings are in `FEATURE_RETENTION_AUDIT.md`. For every change to inherited upstream behavior, record upstream rationale/comments, expected gain, expected loss/risk and validation in `UPSTREAM_CHANGE_LOG.md`.

Never edit `AI_USAGE.md`. If source evidence conflicts with this document, report the conflict instead of silently rewriting the requirement.


## Korean KPS 9256 implementation update — 2026-12-26

A separate North Korean `ko-KP` subtype and `korean_kps_9256` layout have been added, alongside a matching hardware key decoder. The four upstream Korean layouts remain untouched. The selector is deferred until after this mapping; it applies only on devices where Korean would otherwise be system-preselected, and must show all five choices with no default. See `LANGUAGE_SUPPORT_MATRIX.md` and `UPSTREAM_CHANGE_LOG.md`.
