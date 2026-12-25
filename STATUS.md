# Project Status

**Last updated:** 2026-12-25  
**Working branch:** `workbench/multiscript-foundation`  
**Default branch:** `main`  
**Latest source-validation commit:** `dec0b75d24703ac4259846c238c8956fc57dec17` (subsequent commits update documentation only).  
**Project specification:** Approved working specification; scope clarified 2026-12-25.

## Current state

### Repository and access
- Public fork: `Monteparnas/HeliBoard-multiscript`.
- GitHub connector write access is active.
- Work remains on `workbench/multiscript-foundation`; `main` remains untouched.
- Owner-maintained `AI_USAGE.md` was read on 2026-12-25 and must never be modified.

### Build and test status
- Feature APK build run #36: **success**. The packaged-permission audit passed; APK artifact `HeliBoard-Multiscript-debug` was uploaded (artifact ID `17859398822`, expires 2027-01-08 16:42 UTC). This artifact predates the later `trigger`/`output` JSON schema update, so it is not the latest source build.
  - Run: https://github.com/Monteparnas/HeliBoard-multiscript/actions/runs/51815569258
- Test run #17: **failed at test-source compilation**, not test execution. Existing upstream `InputTest.kt:101` dereferenced nullable `mainKeyboardView`.
  - Run: https://github.com/Monteparnas/HeliBoard-multiscript/actions/runs/51815570399
- Corrected the test helper to use `checkNotNull` with an explicit setup message.
- Latest validation for the current code (source changes through commit `dec0b75d24703ac4259846c238c8956fc57dec17`; later commits were documentation-only):
  - APK build run #41: **in progress**, currently at `Build debug APK`; permission audit and artifact upload pending.
  - Unit-test run #22: **in progress**, Gradle test task running after the nullable test helper fix.
  - Run #37/#18 were canceled by newer commits before completion; do not treat those as failures or passes.
- No real-device installation, typing, upgrade-signing or offline-network test has been completed.

### Implemented fork work
- Distinct provisional application ID: `org.monteparnas.heliboard.multiscript`.
- Provisional display label: HeliBoard Multiscript.
- Fork-specific provider authorities.
- Text expansion store and CRUD UI; starts empty with no seeded examples.
- Canonical portable JSON uses `trigger` and `output`; import accepts the earlier `replacement` key for compatibility.
- Current prototype matching remains exact, case-sensitive, single-token and separator-triggered; those semantics remain open to validation and later owner decisions.
- Expansion precedence is before ordinary autocorrection.
- Japanese romaji-to-hiragana prototype and `ja-JP` subtype.
- Existing upstream layouts/combiners are reused rather than duplicated.
- Automatic Android backup and device-to-device app-data extraction are disabled; manual export/import remains user-initiated.
- Packaged APK permission audit rejects INTERNET and passed on run #36.

### Priority and audit documents
- `LANGUAGE_SUPPORT_MATRIX.md`: owner priority list cross-referenced against existing upstream subtypes/layouts, with a Korean primer and validation caveats.
- `FEATURE_RETENTION_AUDIT.md`: preliminary keep/remove-candidate review; no upstream features removed.
- `UPSTREAM_CHANGE_LOG.md`: records original rationale, expected gains/losses and validation for inherited changes.
- `PROJECT.md`, `DECISIONS.md`, `ROADMAP.md` updated to reflect the 2026-12-25 scope clarification.
- `AI_USAGE.md` remains unchanged.

## Direct Boot storage finding

HeliBoard's README explains that its Direct Boot storage choice exists so settings and layout files can be read before the device is unlocked (for example, at boot). Android's AOSP documentation says `defaultToDeviceProtectedStorage` is available only to system apps; ordinary apps normally use credential-encrypted storage by default. The effective storage domain therefore depends on install mode/platform behavior and must be verified on the intended device. The expansion store uses the app's existing context and blocks access until first unlock; that gate does not itself change the encryption domain. See `UPSTREAM_CHANGE_LOG.md` U-003 and `TECHNICAL_AUDIT.md`.

## Immediate next actions
1. Verify run #41 APK build and packaged permission audit.
2. Verify run #22 unit tests; fix any remaining compile/test failures narrowly.
3. Validate the expansion UI, JSON round trip and commit behavior in real Android editors.
4. Implement optional Android shared User Dictionary integration and explicit import-or-skip behavior when opted out.
5. Continue the language priority plan: Japanese kana flick/12-key and kanji conversion; new scripts in the matrix; validate inherited layouts instead of reimplementing them.
6. Resolve whether the NLnet gesture-data collection phase is closed before removing its temporary gathering subsystem.
7. Complete package-identity, signing, distribution and install/upgrade orientation before any release.

## Cautions
- The APK build is not proof of device-level correctness.
- A stable release signing key must be handled separately from ephemeral CI debug signing; never commit a private key to the public repository.
- Do not merge to `main` or publish a release without owner review.
- Every inherited behavior change must have an impact-log entry. Never edit `AI_USAGE.md`.
