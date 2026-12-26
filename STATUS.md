# Project Status

**Last updated:** 2026-12-26  
**Working branch:** `workbench/multiscript-foundation`  
**Default branch:** `main` (untouched)  
**Current branch head:** `cfae50b91e723931a07e680e4cbd0e0bb189ca4e` (documentation-only head).  
**Latest source commit:** `37df32327d` (KPS 9256 composition test); source changes after run #41 have not been validated.  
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
- Latest unit-test run #22: **failed at test task dependency resolution** with Maven Central HTTP 429 for `org.robolectric:nativeruntime-dist-compat:1.0.18`; no assertion failure was reported. Later push-triggered test run `52020375242` failed earlier during Kotlin compilation at `PersonalDictionaryScreen.kt:184` because the refactor had removed `getSpecificallySortedLocales`. That inherited helper was restored in commit `316dec3b76`, but no later build has validated the restoration or current KPS/SQLite/expansion source.
  - Run: https://github.com/Monteparnas/HeliBoard-multiscript/actions/runs/51858750966
- Earlier test-source compilation issue at `InputTest.kt:101` was fixed with an explicit `checkNotNull`; the latest run passed compilation and reached the unit-test task.
- Owner reports installing and typing with run #41 APK; Japanese romaji-to-hiragana works, and expansion setup/export work. New source changes after run #41 have not been installed or tested on device.

### Implemented fork work
- Distinct application ID: `org.monteparnas.heliboard.multiscript` (debug build has the normal `.debug` suffix).
- Display name: “HeliBoard Multiscript”.
- Fork-specific provider authorities.
- Text expansion store and CRUD UI; starts empty with no seeded examples.
- Canonical portable JSON uses `trigger` and `output`; import accepts the earlier `replacement` key for compatibility.
- Matching remains exact, case-sensitive, complete-token and separator-triggered. Presentation now defaults to a high-priority selectable suggestion; automatic separator commitment is an explicit alternate mode.
- Expansion precedence is before ordinary autocorrection.
- Japanese romaji-to-hiragana prototype and `ja-JP` subtype; no kana flick/12-key or kanji conversion yet.
- Privacy hardening: `allowBackup=false`, backup rules and Android 12+ data-extraction exclusions for cloud backup/device transfer.
- Packaged APK permission audit rejects INTERNET and passed on run #41.

### Owner-confirmed requirements and current implementation status
- **Korean:** all four upstream layout assets remain unchanged. A separate `korean_kps_9256.json` layout, `ko-KP` subtype and matching hardware decoder have been added; automated mapping/JSON/composition tests are authored but unexecuted. The first-enable selector is deferred until after layout validation and applies only where Korean would otherwise be preselected by system locale; it must show all five choices with no default. The inherited first-subtype fallback remains unresolved for Korean-locale devices; Dubeolsik default handling is not yet complete.
- **Shared Android User Dictionary:** tri-state no-default consent selector is in the first-use wizard and Personal Dictionaries settings. Provider access is centralized in `SharedUserDictionaryAccess`; the binary dictionary reads the provider only when explicitly enabled. When disabled, a repeatable no-editor import action copies provider entries into credential-encrypted app-private SQLite and persists per-locale cache invalidation markers. Backup remains disabled/excluded. Source and tests are present; validation pending.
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


## Device evaluation update — 2026-12-26 (owner-reported)

The owner is currently typing from the debug APK produced by source-validation build run #41 (source commit dec0b75d24703ac4259846c238c8956fc57dec17). The earlier branch head at the start of this evaluation was c8bcc713ded0236c6a79fb052647c5b185b8f7e8. This evaluation added documentation-only commits; no application source was changed and no workflow was triggered.

### Owner-reported observations
- Installation/setup flow: selecting the action to make HeliBoard Multiscript the active keyboard causes the phone to restart.
- Independent control: pressing Android's Recent/Overview navigation button also causes the same reported restart. The owner notes this as a pre-existing, previously unknown device issue. This is a competing system-level hypothesis, not proof that the keyboard is uninvolved.
- Text expansion setup and JSON export work. During typing, an expansion does not appear in the suggestion strip. The current source implements expansion at commit time in InputLogic.commitTyped() via commitTextExpansionIfPresent(); it does not add expansion candidates to the suggestion strip. Whether the desired behavior is suggestion-only, automatic separator expansion, or both requires owner decision.
- Japanese romaji-to-hiragana composition works in the installed APK.

### Interpretation boundaries
- “Phone restarts” is recorded as owner-reported. It has not yet been distinguished from a full device reboot, SystemUI/launcher crash, navigation process restart, or keyboard process restart using uptime/boot-time evidence.
- The matching Recent/Overview symptom increases the plausibility of an Android navigation/SystemUI/OEM issue, but does not establish causality. Do not dismiss a possible IME interaction until isolated tests are run.
- Expansion setup/export success does not validate matching, candidate-strip integration, separator commit, editor compatibility, or persistence after process death.
- Japanese kana composition is validated by owner report only; edge cases and regressions remain untested.

### Pending technical evaluations
- Evaluate a curated Level-2 Man'yōgana (万葉仮名) phonetic candidate mode as a historical feature and candidate-selection proof of concept. Keep it distinct from modern kana-to-kanji conversion; it cannot establish lexical segmentation, POS analysis or modern conversion quality.
- Maven Central HTTP 429 has no predictable fixed clearance time. Sonatype says blocks are temporary and automatically expire; repeated overconsumption can trigger renewed and longer blocks. Do not promise a specific recovery time or repeatedly retry.
- Durable app-owned imported-dictionary storage has low expected data-volume cost but moderate implementation/maintenance cost: transactional import, duplicate handling, deletion semantics, cache rebuild, failure recovery, privacy/backup policy and storage encryption-domain verification.

### Documentation and authorship
- AI-generated and AI-assisted code must be explicitly identified in project documentation. See AI_CODE_PROVENANCE.md.
- The original HeliBoard repository is considered sound for the inspected scope; no upstream-origin change is authorized. Preserve upstream features and rationale. All future work remains confined to this fork and must be additive unless the owner explicitly approves otherwise.
- Detailed test history and comprehensive regression/failure-point batteries are in TEST_LOG.md; independent-agent handoff is in DEBUG_HANDOFF.md.


## Owner clarification and authorized work — 2026-12-26 evening

### Device test interpretation
- No confirmed application bugs currently block backlog work.
- Owner clarified that KISS UI does not support the Recent/Overview control. It usually does nothing but occasionally causes an immediate complete device reboot (screen black; initialization from zero).
- The initial wizard's make-active transition has the same reported symptom. Enabling the keyboard itself succeeds; the make-active transition does not complete. The already-enabled keyboard can be made active through regular Android channels.
- Classification: unconfirmed, currently improbable application defect; retain a low-priority diagnosis pipeline. Do not modify activation code without evidence.

### Owner-authorized implementation
- Text expansions: default high-priority suggestion, trigger remains visible, selecting the candidate substitutes output; without selection, separator commits the original trigger unchanged. Add explicit setting for automatic separator commitment. Initial source/UI implementation committed; tests/build/device validation pending.
- Japanese: build an Ateji layout using a Level-2 mora-to-candidate table. Include modern hiragana/katakana and attested Man'yōgana, sōgana, hentaigana and other Unicode-encoded historical kana. No semantic reading or level-3 contextual engine. Design: `JAPANESE_ATEJI_INPUT.md`.
- Shared dictionary: SQLite is approved as durable app-owned storage; binary dictionary remains rebuildable cache. Design: `SHARED_DICTIONARY_STORAGE.md`. Implementation pending.
- Korean: prioritize KPS 9256 mapping while retaining all four upstream layouts. Defer first-enable selector until mapping is implemented. Selector applies only when Korean would otherwise be preselected by system locale; when another locale is preselected, choosing Korean is itself an explicit layout choice.

### Maven Central
The test workflow requires Robolectric runtime dependencies to execute the Android/JVM unit tests. Maven Central HTTP 429 blocked the prior test run after compilation. Do not repeatedly retry. Continue code work; when tests are needed, first use any already-cached dependency/artifact if available, otherwise wait for the rate limit to clear and run one controlled validation. No Maven mirror or rate-limit workaround is authorized by default.

### Documentation
- `TEST_LOG.md` updated: restart is inconclusive, no confirmed bug; new expansion suggestion, Ateji and SQLite batteries added.
- `JAPANESE_ATEJI_INPUT.md` and `SHARED_DICTIONARY_STORAGE.md` created.
- `AI_CODE_PROVENANCE.md` records AI-assisted source changes and designs.


## Source implementation update — 2026-12-26

- Expansion: source/UI change adds default suggestion mode, persisted toggle, high-priority exact candidate, and no-autocorrect protection for exact triggers. Unit test added for mode default/persistence. Build and device verification pending.
- Shared dictionary: `ImportedUserDictionaryStore.java` adds SQLite durable storage; `SharedUserDictionaryAccess.java` centralizes provider access and tri-state consent. `UserBinaryDictionary.java` reads app-owned rows and only queries provider through the gated service. `PersonalDictionaryScreen.kt` and `DictionaryFacilitatorImpl.kt` route provider operations through the service. `PersonalDictionariesScreen.kt` provides explicit no-default consent choice and disabled-state repeatable import. Database/consent tests added; build and device verification pending.
- No workflow was manually dispatched. Source pushes did trigger the repository's configured push workflows automatically; see the CI section below. Maven Central HTTP 429 was an earlier dependency-resolution failure; the latest CI failures were Kotlin compilation errors, not 429 responses.


### Ateji source data update — 2026-12-26
- [x] Added the raw CC0 Unicode hentaigana source CSV and provenance README.
- [ ] Cross-check all readings, cross-uses and source-character relationships against NINJAL/CODH.
- [ ] Add attested phonetic-kanji options from scholarly/manuscript sources; do not infer them from modern readings alone.
- [ ] Generate the runtime mora candidate table only after source review.


### Durable cache invalidation refinement — 2026-12-26
The SQLite import path now persists a `.needs_update` marker for each existing locale-specific user dictionary cache. `ExpandableDictionaryUtils` skips marked caches at startup and clears each marker only after that cache is rebuilt. This prevents process death between import and rebuild from losing the cache refresh request. A Robolectric test was added; execution remains pending.


### First-use shared dictionary selector — 2026-12-26
The tri-state consent choice is now surfaced in the final step of `WelcomeWizard` whenever consent remains UNSET. It has no preselected option and the wizard's Finish action is withheld until the user saves an explicit Enabled or Disabled choice. The Personal Dictionaries settings screen also exposes the same choice for later changes and the repeatable import button while Disabled. The import surface has no focused text editor; its search control is hidden until explicitly opened. Build and device validation pending.


## CI regression and correction — 2026-12-26

- Push-triggered debug APK run `52019813816` and test run `52019813822` both failed during Kotlin compilation at `PersonalDictionaryScreen.kt:184`: `getSpecificallySortedLocales` was unresolved. This was introduced by the refactor removing the old provider helpers; the locale-ordering helper was inadvertently removed with them.
- The inherited `getSpecificallySortedLocales` helper was restored in commit `316dec3b76700b55572a3964eac20abf10a93540` without restoring direct provider access.
- The current source after that restoration and subsequent cache-gate refinements has not been built. Do not treat the correction as verified. Later push-triggered runs at commit `3bcd05899f50a9e3ae6091766a2563cb7804e073` were still running at the last inspection and target the pre-fix source.
- This failure is a real fork-introduced compile regression; it is not a Maven Central 429. No unit tests reached execution.
- Future source commits use `[skip ci]` to avoid accidental automatic workflow runs unless the owner explicitly authorizes CI. The workflows themselves have not been modified.


### Shared dictionary privacy audit — 2026-12-26
- AndroidManifest.xml has `android:allowBackup="false"`; both `backup_rules.xml` and `data_extraction_rules.xml` exclude database, file, shared-preference and device-protected domains. The imported SQLite database is therefore excluded from cloud backup/device transfer by the existing policy.
- The new store explicitly uses `createCredentialProtectedStorageContext()` on Android N+ rather than inheriting the app's `defaultToDeviceProtectedStorage=true` setting. Personal imported entries are credential-encrypted and unavailable until unlock; keyboard initialization catches the locked-storage case.
- Provider API calls found in the current refactor are centralized in `SharedUserDictionaryAccess.java`. UI and facilitator paths delegate to it; `UserBinaryDictionary` calls its gated dictionary-layer API.


## Korean KPS 9256 source implementation — 2026-12-26

- Added `app/src/main/assets/layouts/main/korean_kps_9256.json` (10/9/7 key rows), a separate `ko-KP` subtype in `method.xml`, a subtype label, and a corresponding hardware mapping in `HangulEventDecoder.kt`.
- The mapping matches the Korean technical transcription and independent OHI map. It is encoded as compatibility jamo because the existing `HangulCombiner` uses compatibility consonants for both initial and final positions. No existing Korean layout was edited or removed.
- Added `Kps9256LayoutTest.kt`: verifies all 26 hardware letter mappings, shifted values, software layout JSON parity, and the KPS sequence `dPfkrshq` composing to `예닐곱`.
- Tests have not been executed. The current workflow runs predate the later source fixes and this KPS addition; no new workflow was manually dispatched or rerun.
- Selector intentionally deferred: after layout validation, add it only for devices where Korean would otherwise be system-preselected. On devices with another language already selected, enabling Korean should lead to an explicit layout choice. The inherited first-subtype fallback remains a pending issue for Korean-locale devices; do not claim Dubeolsik default handling is resolved yet.


## Current bug assessment — 2026-12-26
No confirmed application bug is established. The device restart is an unconfirmed and currently improbable application fault: KISS Recent/Overview can independently cause the same complete reboot; initial keyboard enabling succeeds; normal Android Settings selection of the already-enabled keyboard succeeds. Keep a diagnostic pipeline ready, but it is not a blocker for backlog work. No activation code was changed.


### Current issue classification
- Confirmed application bugs: **0**.
- Unconfirmed device restart hypothesis: 1, low priority; same immediate reboot can occur from KISS Recent/Overview. Backlog is authorized to proceed.
- Fork-introduced compile regression: discovered in CI and source-corrected; current correction is unverified because no rerun was authorized.

### CI side-effect disclosure
Source pushes unintentionally activated the repository's push-triggered workflows. Intermediate runs were cancelled by workflow concurrency; runs `52020375248` (debug APK) and `52020375242` (test build) failed on the missing locale helper at commit `3bcd05899f50a9e3ae6091766a2563cb7804e073`. I did not manually dispatch or rerun workflows. Subsequent commits use `[skip ci]`; workflows were not modified.
