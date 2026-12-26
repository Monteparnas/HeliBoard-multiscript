# Project Status

**Last updated:** 2026-12-26  
**Working branch:** `workbench/multiscript-foundation`  
**Default branch:** `main` (untouched)  
**Documentation:** refreshed 2026-12-26; commits after the latest source-validation commit are documentation-only.  
**Latest source-validation commit:** `dec0b75d24703ac4259846c238c8956fc57dec17`  
**Project specification:** Approved working specification; scope clarified 2026-12-26.

## Current state

### Repository and access
- Public fork: `Monteparnas/HeliBoard-multiscript`.
- GitHub connector write access is active.
- All work remains on `workbench/multiscript-foundation`; `main` remains untouched.
- Owner-maintained `AI_USAGE.md` was not modified and must never be modified.

### Build and test status
- Latest debug APK build run #41: **success**. The packaged-permission audit passed and the installable APK artifact was uploaded.
  - Run: https://github.com/Monteparnas/HeliBoard-multiscript/actions/runs/51858750994
  - Artifact ID: `17876329950`
  - SHA-256: `c4b71682e0d2da9b4ceeed7930b207b45fe1c3e3830613341fd27d9f699fa84c`
  - Artifact expires: 2027-01-08 22:45 UTC.
- Latest unit-test run #22: **failed at test task dependency resolution**, after main and test Kotlin/Java compilation completed. Maven Central returned HTTP 429 (Too Many Requests) while Gradle tried to download `org.robolectric:nativeruntime-dist-compat:1.0.18`. This is a repository rate-limit/dependency-download failure, not a reported source compilation or assertion failure.
  - Run: https://github.com/Monteparnas/HeliBoard-multiscript/actions/runs/51858750966
- Earlier test-source compilation issue at `InputTest.kt:101` was fixed with an explicit `checkNotNull`; the latest run passed compilation and reached the unit-test task.
- No real-device installation, typing, upgrade-signing or offline-network test has been completed.

### Implemented fork work
- Distinct application ID: `org.monteparnas.heliboard.multiscript` (debug build has the normal `.debug` suffix).
- Display name: “HeliBoard Multiscript”.
- Fork-specific provider authorities.
- Text expansion store and CRUD UI; starts empty with no seeded examples.
- Canonical portable JSON uses `trigger` and `output`; import accepts the earlier `replacement` key for compatibility.
- Current prototype matching is exact, case-sensitive, complete-token and separator-triggered. This is now a confirmed owner requirement.
- Expansion precedence is before ordinary autocorrection.
- Japanese romaji-to-hiragana prototype and `ja-JP` subtype; no kana flick/12-key or kanji conversion yet.
- Privacy hardening: `allowBackup=false`, backup rules and Android 12+ data-extraction exclusions for cloud backup/device transfer.
- Packaged APK permission audit rejects INTERNET and passed on run #41.

### Owner-confirmed requirements and current implementation status
- **Korean:** retain all four upstream layouts and add KPS 9256 as a separate fifth mapping. The KPS 9256 key positions have been transcribed and compared with the fork's current `korean.json`; no North Korean mapping has been implemented yet. A further source audit found an implicit South Korean default: `method.xml` lists `korean` first and `SubtypeSettings.getDefaultEnabledSubtypes()` selects the first subtype for a Korean system locale. The implementation must replace that with explicit first-use selection among all Korean layouts, with no preselected option.
- **Shared Android User Dictionary:** first-enable selector with no default; all provider communication gated; separate repeatable, read-only import button appears only while sharing is disabled. Design is documented but not implemented. A source inspection found that the local binary dictionary is a rebuildable cache and `PersonalDictionaryScreen` directly reads/adds/deletes provider entries. A durable app-owned import store is therefore required; the import button must be on a separate no-input surface, and both provider paths must obey the gate.
- **Feature retention:** no upstream features removed. Optional features remain in scope for preservation.
- **Package visibility:** wildcard IME query and launcher query were traced to their upstream issue/call sites. Both remain unchanged pending compatibility verification.
- **Identity and distribution:** keep app name and ID. Use GitHub Actions artifacts; GitHub Releases may follow. Google Play is excluded; F-Droid remains aspirational.

### Updated project documents
- `LANGUAGE_SUPPORT_MATRIX.md`: adds the North Korean-standard layout requirement and corrects the Korean default-selection guidance.
- `PROJECT.md`: records the exact expansion semantics, first-enable dictionary selector, import gate, Korean parity and distribution constraints.
- `DECISIONS.md`: records the owner-confirmed decisions and package-query findings.
- `ROADMAP.md`: separates the Korean addition, dictionary gate/import, package-query investigation and release work.
- `FEATURE_RETENTION_AUDIT.md`: confirms no removals; records provider access paths and both package-visibility query purposes.
- `UPSTREAM_CHANGE_LOG.md`: records package-query review and the planned Korean/dictionary additions, with rationale, risks and validation.
- `AI_USAGE.md` remains unchanged.

## Direct Boot storage finding

HeliBoard's README explains that its Direct Boot storage choice exists so settings and layout files can be read before the device is unlocked (for example, at boot). Android's AOSP documentation says `defaultToDeviceProtectedStorage` is available only to system apps; ordinary apps normally use credential-encrypted storage by default. The effective storage domain therefore depends on install mode/platform behavior and must be verified on the intended device. The expansion store uses the app's ordinary context and blocks access until first unlock; that gate does not itself change the encryption domain. See `UPSTREAM_CHANGE_LOG.md` U-003 and `TECHNICAL_AUDIT.md`.

## Immediate next actions
1. Retry unit-test validation after the Maven Central rate limit has cleared; do not change source to work around a transient HTTP 429 without evidence.
2. Implement the first-enable shared User Dictionary selector, full provider gate and repeatable read-only import action.
3. Transcribe and validate the North Korean-standard keyboard arrangement, then add it as a separate layout without removing any existing Korean mapping.
4. Complete the package-visibility caller/compatibility review; keep both manifest queries unchanged until a safe narrower alternative is verified.
5. Validate expansion UI, JSON round trip and commit behavior in real Android editors.
6. Continue the remaining language priority plan.
7. Complete real-device, signing and offline validation before any release.

## Cautions
- The APK build is not proof of device-level correctness.
- A stable release signing key must be handled separately from ephemeral CI debug signing; never commit a private key to the public repository.
- Do not merge to `main` or publish a release without owner review.
- Every inherited behavior change must have an impact-log entry. Never edit `AI_USAGE.md`.
