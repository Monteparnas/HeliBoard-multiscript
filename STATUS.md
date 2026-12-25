# Project Status

**Last updated:** 2026-12-23  
**Working branch:** `workbench/multiscript-foundation`  
**Default branch:** `main`  
**Project specification:** Approved working specification; open decisions intentionally deferred.

## Current state

### Repository and access
- Public fork: `Monteparnas/HeliBoard-multiscript`.
- GitHub connector installation is active on the owner's account.
- Write access verified by creating `workbench/access-check`.
- This work is being carried out on `workbench/multiscript-foundation`, created from `main`.
- No changes have been made to `main`.

### Source baseline inspected
- Upstream README: claims no Android Internet permission and offline operation.
- Android application ID: `helium314.keyboard`.
- Namespace: `helium314.keyboard.latin`.
- compileSdk / targetSdk: 37; minSdk: 21.
- Version: 4.3-beta2 / versionCode 4301.
- Existing manual debug APK workflow: `.github/workflows/build-debug-apk.yml`.
- Existing test workflow: `.github/workflows/build-test-auto.yml`.
- Manifest currently declares READ_USER_DICTIONARY, RECEIVE_BOOT_COMPLETED, VIBRATE, WRITE_USER_DICTIONARY and READ_CONTACTS.

### Existing implementation findings
- HeliBoard already has dictionary suggestions and user-imported dictionaries.
- Existing Android User Dictionary shortcut support does not guarantee the requested highest-priority expansion behavior.
- Upstream has direct Unicode layouts for Greek, Arabic, Hebrew and several Cyrillic scripts, plus Korean Hangul composition. Japanese romaji-to-hiragana prototype has been added in the fork.

## Work completed in this branch
- [x] Created and obtained approval for the five project documentation files.
- [x] Changed the Android application ID to `org.monteparnas.heliboard.multiscript` so the fork can install alongside upstream.
- [x] Set the provisional app label to `HeliBoard Multiscript` and namespaced both manifest-declared content-provider authorities.
- [x] Added a dedicated GitHub Actions debug APK workflow with manual dispatch and branch-scoped source-change triggers.
- [x] Debug APK build verified by four successful GitHub Actions runs.
- [x] Baseline APK artifact uploaded by run `51384155308` (artifact expires 2027-01-06).
- [ ] Feature APK build (Actions run `51392935989`) failed at Java compilation because `createCredentialProtectedStorageContext()` is a hidden Android API; no APK or packaged-permission audit was produced. Unit-test run (`51392935961`) failed before test execution because AGP 9 no longer creates unit-test components for every build type by default. Both issues have been corrected in follow-up commits: expansion storage now uses the app's existing device-protected context and waits until first unlock; `gradle.properties` restores test components for the custom `runTests` build type. New CI validation is pending.

- [x] Added app-private expansion store, CRUD settings UI, JSON import/export, and exact-trigger expansion before autocorrection at word boundaries.
- [x] Added initial Japanese romaji-to-hiragana combiner and registered `ja-JP` subtype.
- [x] Reused upstream Greek, Arabic, Hebrew, Cyrillic and Korean layouts/composition rather than duplicating them.
- [x] Added a packaged-APK CI guard against the Android `INTERNET` permission.
- [x] Disabled Android automatic backup and device-to-device app-data transfer; expansion preferences use the app's existing device-protected storage context and are not accessed before first unlock. Explicit JSON export/import remains available.

## Immediate next actions
1. Verify the rerun APK build and unit-test workflow after the storage-context and AGP 9 task-generation fixes.
2. Test expansion behavior across editor types, autocorrection settings, punctuation, cursor positions and composing states.
3. Complete Japanese romaji edge-case coverage and add kana/katakana mode decisions later.
4. Audit merged manifest and runtime permissions.
5. Expand language/dictionary tests and document current limitations.

## Blockers / cautions
- Exact scope of Japanese input is not yet settled; upstream already contains Korean Hangul composition layouts.
- Expansion matching defaults will be implemented conservatively and documented; advanced semantics remain open for later owner decisions.
- Existing manifest permissions need usage-level audit before removal.
- A stable release signing key must be handled separately from debug APK signing.
- Do not merge to `main` or publish a release without owner review.
