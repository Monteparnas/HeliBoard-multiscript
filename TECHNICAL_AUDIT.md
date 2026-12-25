# Technical Audit — Upstream HeliBoard Baseline

**Repository:** `Monteparnas/HeliBoard-multiscript`  
**Audit date:** 2026-12-23  
**Scope:** Initial upstream inspection plus incremental fork implementation audit; not a complete security audit.

## 1. Build identity and Android compatibility

Inspected `app/build.gradle.kts`:
- `applicationId = "helium314.keyboard"`
- `namespace = "helium314.keyboard.latin"`
- `compileSdk = 37`
- `targetSdk = 37`
- `minSdk = 21`
- `versionCode = 4301`
- `versionName = "4.3-beta2"`

**Change made in working branch:** application ID is now provisionally `org.monteparnas.heliboard.multiscript`. Namespace/package references remain `helium314.keyboard.latin`; they should not be mechanically renamed because application ID and Kotlin namespace serve different purposes. Debug variants already append `.debug`.

**Verification still required:** build and install the fork, then verify provider authorities and any application-ID-dependent resource placeholders.

## 2. Offline claim and permissions

The upstream README states that HeliBoard does not use Android's Internet permission and is 100% offline.

Inspected `app/src/main/AndroidManifest.xml`. Declared permissions:
- `android.permission.READ_USER_DICTIONARY`
- `android.permission.RECEIVE_BOOT_COMPLETED`
- `android.permission.VIBRATE`
- `android.permission.WRITE_USER_DICTIONARY`
- `android.permission.READ_CONTACTS`

No `android.permission.INTERNET` declaration appears in this manifest.

**Permission purpose audit (source inspection):**
- `READ_CONTACTS`: supports the optional Contacts dictionary. `ContactsUtils` checks the runtime permission before querying contacts; this permission should remain optional and the feature should remain user-controllable.
- `READ_USER_DICTIONARY` / `WRITE_USER_DICTIONARY`: support Android's shared User Dictionary integration and personal-dictionary editing. This is separate from the new app-private expansion store.
- `RECEIVE_BOOT_COMPLETED`: used by `SystemBroadcastReceiver` to handle boot/package-replacement behavior and setup-icon visibility on older Android versions, and locale-change cache invalidation.
- `VIBRATE`: supports haptic feedback.
These permissions have identifiable upstream feature purposes; none is equivalent to Internet access.

**Local-data protection changes:** the fork sets `allowBackup=false`, supplies Android 12+ `dataExtractionRules` excluding app data from both cloud backup and device-to-device transfer, and supplies legacy `fullBackupContent` exclusions for Android 11 and lower. HeliBoard's README explains its Direct Boot choice: settings and layout files should be readable before the device is unlocked (for example, at boot), and manual backups may therefore find data under `/data/user_de/0/<package_id>/`. Android's AOSP documentation says `defaultToDeviceProtectedStorage` is available only to system apps; ordinary apps normally use credential-encrypted storage by default. Consequently, the effective storage domain must be verified for the actual installation mode and target device rather than assumed from the manifest alone. The expansion store uses the app's existing context and gates lookup/editing on `UserManager.isUserUnlocked()`, so it is not accessed before first unlock. This gate does not change the storage encryption domain. An attempted explicit credential-protected-context call failed compilation because the API is not exposed in this project's public SDK; it was removed. Manual JSON export/import remains available by explicit user action.

**Verification:** The fork-specific GitHub Actions workflow inspects the packaged APK with Android's `aapt dump permissions` and fails if `android.permission.INTERNET` is present. Feature build run #36 completed successfully and the packaged-permission audit passed; artifact: `HeliBoard-Multiscript-debug`. This is not a real-device offline test.

## 3. Existing prediction and dictionaries

Upstream already provides:
- dictionary suggestions and spell checking;
- user-provided dictionaries;
- multilingual typing;
- personal vocabulary/history backup and restore.

Inspected implementation paths from the initial audit:
- `app/src/main/java/helium314/keyboard/latin/dictionary/UserBinaryDictionary.java`
- `app/src/main/java/helium314/keyboard/latin/suggestions/Suggest.kt`

The Android User Dictionary shortcut path assigns shortcuts a frequency of 14 to avoid autocorrection. That behavior is not equivalent to a dedicated, guaranteed-first text-expansion feature.

**Next audit:** Trace candidate construction and commit paths end-to-end, including composing text, cursor selection, separators, autocorrection and suggestion-strip UI. Identify the narrowest safe integration point before implementation.

## 3.1 Fork implementation: text expansions

Added `TextExpansionStore.java`, using app-private SharedPreferences and JSON import/export. The settings UI supports add/edit/delete and document-picker import/export. `InputLogic` checks exact triggers at a real word boundary in both the autocorrection and non-autocorrection commit paths, before dictionary autocorrection. The current matching default is exact, case-sensitive and whole-token. Expansion preferences use the app's existing application context; lookup and editing are gated until the user unlocks the device. Whether this context maps to DE or CE storage depends on installation mode and platform behavior. The implementation does not yet claim credential-bound encryption. The store starts empty; its canonical portable JSON fields are `trigger` and `output` (import accepts the earlier `replacement` key for compatibility). Focused persistence/matching tests have been added; CI execution remains pending.

## 4. Layouts and composition\n\nThe ordered owner priority and audited upstream coverage are recorded in `LANGUAGE_SUPPORT_MATRIX.md`. This matrix distinguishes source presence from validated usability; it also records the Sinhala source-comment inconsistency and all four existing Korean layouts.

### Confirmed upstream coverage
The current `method.xml` and asset tree show existing subtypes/layout resources for Greek (`greek`), Hebrew (`hebrew`, `hebrew_1452_2`), Arabic (including `arabic` and regional variants), and Korean (`korean`, `korean_phonetic`, `korean_sebeolsik_390`, `korean_sebeolsik_final`). These should be enabled/reused rather than reimplemented. Upstream `method.xml` has no Japanese (`ja`) subtype; the fork now adds one with a dedicated romaji-to-hiragana combiner. Cyrillic subtype references exist for Russian and related languages; confirm all referenced layout assets before claiming complete coverage.



Relevant upstream infrastructure includes `KeyboardLayoutSet.kt` and the layout parser/custom-layout resources. This should be audited before adding duplicate layouts.

The fork now adds `JapaneseCombiner` and a `ja-JP` subtype using the upstream QWERTY layout plus `CombiningRules=japanese`. This first implementation converts romaji to hiragana and commits composition at separators/functional keys. It is intentionally not a full Japanese IME: kanji conversion, candidate conversion, katakana mode, and broader IME conventions remain unimplemented.

Different script families require distinct validation:
- Greek/Cyrillic: Unicode key mapping and dictionary behavior.
- Arabic/Hebrew: right-to-left layout, bidi cursor movement, punctuation and mixed-script editing.
- Japanese: kana/romaji composition, candidate selection and potentially kanji conversion.
- Korean: Hangul jamo composition into syllable blocks.

A layout file alone does not implement a full IME composition system.

## 5. Build automation already present

- `.github/workflows/build-debug-apk.yml`: manual `workflow_dispatch`, builds `assembleDebug`, uploads APK artifact.
- `.github/workflows/build-test-auto.yml`: pull-request/manual test workflow; runs `testRunTestsUnitTest`.

A fork-specific workflow `.github/workflows/build-multiscript-apk.yml` builds `assembleDebug` on source changes in the working branch and supports manual dispatch. Four baseline runs before feature implementation completed successfully and uploaded the `HeliBoard-Multiscript-debug` artifact. Subsequent feature builds are being validated; an intermediate Java compile error in pretty JSON export was corrected. The workflow now audits packaged permissions with `aapt` and rejects `android.permission.INTERNET`.

## 6. Licensing and dependencies

The upstream README and source headers indicate a mixture of GPL-3.0-only and Apache-2.0 material. Preserve file-level notices, upstream license files and attribution. Inspect each file's header before copying code between modules or adding dependencies.

The README notes that glide typing depends on a closed-source library not included in the app. Do not introduce that library as a new dependency without explicit owner approval and a separate licensing/privacy review.

## 7. Immediate source-inspection tasks

1. Locate the actual settings root and app-name resources.
2. Trace application ID references in provider authorities, deep links and tests.
3. Inspect suggestion assembly and commit behavior around `Suggest.kt`.
4. Inspect `UserBinaryDictionary.kt` and any shortcut-specific UI.
5. Inspect backup/restore and dictionary persistence patterns to reuse established storage conventions.
6. Inspect custom layout discovery, bundled layouts and locale configuration.
7. Run baseline unit tests and debug build before functional changes.

## 8. Audit limitations

This document records only files and facts inspected so far. It is not a complete code review, threat model, dependency audit, merged-manifest audit or test report. Findings must be updated as the source is examined.
