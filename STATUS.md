# Project Status

**Last updated:** 2026-12-23  
**Working branch:** `workbench/multiscript-foundation`  
**Default branch:** `main`  
**Project specification:** Draft pending owner review.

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
- Layout infrastructure exists; composition IMEs for Japanese/Korean require separate investigation.

## Work completed in this branch
- [x] Created project documentation draft.
- [x] Changed the Android application ID to `org.monteparnas.heliboard.multiscript` so the fork can install alongside upstream.
- [x] Set the provisional app label to `HeliBoard Multiscript` and namespaced both manifest-declared content-provider authorities.
- [x] Added a dedicated GitHub Actions debug APK workflow with manual dispatch and branch-scoped source-change triggers.
- [ ] APK build not yet verified. Four initial workflow runs were triggered by the app/workflow setup commits and are currently in progress; no successful artifact has been confirmed yet.
- [ ] No tests run yet.

## Immediate next actions
1. Owner reviews `PROJECT.md` for fidelity and reports corrections.
2. Continue source audit of application identity, settings, suggestion pipeline and input-method architecture.
3. Implement distinct application ID/display name and CI artifact workflow.
4. Build baseline APK and run tests before feature work.

## Blockers / cautions
- Exact scope of Japanese and Korean input is not yet settled.
- Expansion semantics are not yet specified in enough detail to implement safely.
- Existing manifest permissions need usage-level audit before removal.
- A stable release signing key must be handled separately from debug APK signing.
- Do not merge to `main` or publish a release without owner review.
