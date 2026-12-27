# Project Status

**Last updated:** 2026-12-27  
**Working branch:** `workbench/multiscript-foundation`  
**Default branch:** `main` (untouched)  
**Latest implementation commit:** b7a4d2f5c0df3b306e24105b916d95ab9a419c7a; latest test addition e63edf84f015b57c045974a3bee6267f08e06d3d (later documentation-only commits may follow).  
**Latest implementation:** U+202F split action covers ordinary, CJK, ZWNJ and Keshida spacebar variants; Japanese/East Asian Unicode spaces are recognized as word separators. Japanese symbol layers are implemented. Debug APK workflow #104 succeeded; test-build workflow #79 remains in progress with JDK 21.  
**Latest source-validation commit:** e63edf84f015b57c045974a3bee6267f08e06d3d (validation in progress; no result yet)  
**Project specification:** Approved working specification; scope clarified 2026-12-26.

## Current state

### Repository and access
- Public fork: `Monteparnas/HeliBoard-multiscript`.
- GitHub connector write access is active.
- All work remains on `workbench/multiscript-foundation`; `main` remains untouched.
- Owner-maintained `AI_USAGE.md` was not modified and must never be modified.

### Build and test status
- Latest completed debug APK build run #99: **success**. Build and packaged-permission audit passed; artifact is an intermediate build superseded by later all-spacebar-variant refinements.
  - Run: https://github.com/Monteparnas/HeliBoard-multiscript/actions/runs/52177539445
  - Artifact ID: `18003705415`; name: `HeliBoard-Multiscript-debug`
  - APK SHA-256: `7a4f2487c20354480e1cabd677e90b53df035ca51863a37b889d2c80ea4a0e8c`
  - Artifact expires: 2027-01-10 22:02 UTC.
- Latest owner-test APK: run #104, artifact ID `18004885250`, `HeliBoard_4.3-beta2-debug.apk`; SHA-256 `8d45d5ebe8e5f682c33bea28f52ec1feaf046f32d4da808345a8e4c6f708a393`. Artifact expires 2027-01-10 22:09 UTC. Last owner-installed and device-tested APK remains run #41.
- Latest previous unit-test run #22: **failed at test task dependency resolution** with Maven Central HTTP 429 for `org.robolectric:nativeruntime-dist-compat:1.0.18`; no assertion failure was reported. Later push-triggered run `52020375242` failed during Kotlin compilation at `PersonalDictionaryScreen.kt:184` because the refactor had removed `getSpecificallySortedLocales`. The helper was restored in commit `316dec3b76`.
- Controlled validation after the owner's explicit approval: debug APK workflow #104 (`52178321340`) **succeeded**, including packaged-permission audit and artifact upload. Test-build workflow #79 (`52178321381`) is still running with JDK 21. The test workflow uses Gradle (`testRunTestsUnitTest`), not Maven. The prior #58 run compiled but Robolectric initialization failed because it used JDK 17 with Android SDK 36; the workflow was corrected to JDK 21. Intermediate debug run #99 succeeded and passed the packaged-permission audit, but was superseded by the later all-spacebar-variant and Unicode-space refinements.
  - Current test run: https://github.com/Monteparnas/HeliBoard-multiscript/actions/runs/52178321381
  - Current debug APK run: https://github.com/Monteparnas/HeliBoard-multiscript/actions/runs/52178321340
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
- **Korean:** all four upstream layout assets remain unchanged. A separate `korean_kps_9256.json` layout, `ko-KP` subtype and matching hardware decoder are present. The Wizard now displays all five Korean layouts without a preselected option when Korean is the system language and blocks completion until a choice is saved. If the Wizard is abandoned, phonetic Hangul is the silent fallback; South Korean Dubeolsik is not selected automatically. CI validation is in progress; device validation remains pending.
- **Shared Android User Dictionary:** tri-state no-default consent selector is in the first-use wizard and Personal Dictionaries settings. Provider access is centralized in `SharedUserDictionaryAccess`; the binary dictionary reads the provider only when explicitly enabled. If the Wizard is abandoned before consent, shared access remains off (UNSET fails closed). When disabled or still UNSET after an abandoned Wizard, a repeatable no-editor import action (requiring an explicit button press) copies provider entries into app-private SQLite using the ordinary application context and persists per-locale cache invalidation markers. For normal GitHub APK installs this is credential-protected storage. Backup remains disabled/excluded. Source and tests are present; validation pending.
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

Android AOSP documentation states that `defaultToDeviceProtectedStorage` is available only to system apps, while `directBootAware` is available to ordinary apps. The manifest retains the upstream attribute, but the GitHub-distributed app is installed as a normal APK, so that system-only attribute does not switch its default storage context to DE. The ordinary application context therefore uses credential-encrypted storage for normal sideloads. `Context.createCredentialProtectedStorageContext()` is a system API, not part of the public SDK, which explains the Java compilation error; no such call is needed for a normal install. The app-owned store blocks use until the first unlock. Verify the actual context on device. See https://source.android.com/docs/security/features/encryption/file-based.

## Immediate next actions
1. Complete test workflow #79 and inspect its reports; the #104 APK and permission audit are already successful.
2. Validate the Korean five-choice selector and phonetic fallback, plus the shared-dictionary UNSET/import path, on device.
3. Continue Ateji implementation from the open Unicode catalogue/manual-curation design.
4. Extend Ateji from the curated historical candidate inventory to a user-extensible Unicode character/readings catalogue with manual edit/delete; no automated cleaning.
5. Evaluate (do not yet implement) the independent cross-language acronym dictionary.
6. Complete the package-visibility caller/compatibility review; keep both manifest queries unchanged until a safe narrower alternative is verified.
7. Validate expansion UI, JSON round trip and commit behavior in real Android editors.
8. Complete real-device, signing and offline validation before any release.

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


## Owner-requested update — 2026-12-27

### Korean first-use and fallback
The Wizard now presents all five Korean layouts without a preselected option when the system locale includes Korean. It requires an explicit selection before Wizard completion. If setup is abandoned, korean_phonetic is the unattended fallback; Dubeolsik is not the fallback. Four upstream layouts remain intact and KPS 9256 remains a separate fifth layout.

### Shared dictionary fallback
The Wizard explains that abandoning setup before consent leaves shared Android User Dictionary access off. UNSET is fail-closed. Provider access remains confined to SharedUserDictionaryAccess and the app-owned dictionary layer.

### KPS 9256 source research
The normative original KPS 9256 standard document itself was not located in publicly accessible official repositories. Evidence found:
- A Korean-language historical article identifies the standard as **KPS 9256-93**, dated **1993-04-27**, and describes it as a provisional national standard: https://pat.im/1024. This is a secondary technical-history source, not the normative standard itself.
- Unicode Consortium's X3L2 1991 document register records a ballot on “JTC1 N1282, Korean Keyboard” (X3L2/91-69, 25 June 1991): https://www.unicode.org/L2/L1991/Register-1991.html. This is a primary registry record of the 1991 proposal/ballot, not the text of the 1993 KPS standard.
- A 1994 contemporaneous Maeil Business Newspaper report describes the North Korean computer Hangul keyboard as newly revealed at an international academic conference: https://www.mk.co.kr/news/all/1414410.
- A 2016 Korean journal article includes Fig. 1, “North KSP 9256 standard keyboard layout”: https://koreascience.or.kr/article/JAKO201614652757272.pdf (DOI: 10.14400/JDC.2016.14.4.79).
- A North Korean computer textbook hosted by an external mirror documents the “국규표준” input mode and a screen keyboard diagram: https://mirror.adversec.com/dprk/dprk-34c4/DPRK-34C3-PDFs/Education/Genius/1/computer.pdf#page=85. This is an implementation/documentation artifact, not the normative standard.
- The independent OHI-derived layout reference is https://layouts.wiki/layouts/legacy/kps-9256/ and Korean technical history is https://pat.im/1027.
The 2016 academic paper labels its figure “KSP 9256,” an acronym-order inconsistency; treat it as layout corroboration, not a normative source. The current KPS mapping is cross-checked against the independent OHI implementation and available technical/academic evidence. No official normative KPS 9256-93 document has been located.

### Japanese and Ateji
- Japanese layout must gain Japanese/East Asian punctuation, graphic signs and appropriate spacing instead of falling through to US symbol behavior. Preserve the global U+0020 space and add Japanese ideographic space U+3000 where appropriate.
- Ateji candidates are no longer restricted to historically attested characters. Support arbitrary user-added Unicode characters with user-supplied readings; any candidate whose reading begins with a given mora can be offered for that mora. Keep the curated default candidate set separate from user additions. Manual list-based edit/delete is sufficient; do not build automatic cleaning.
- A full Unicode kanji inventory is not currently documented as an existing app asset. Treat the Unicode repertoire as a possible bulk character catalogue, not as a pre-existing reading dictionary. Built-in historical candidates still require provenance; user-added readings do not require historical attestation.
- U+202F NARROW NO-BREAK SPACE is a global spacebar addition on every layout, as a separate split-spacebar action; preserve ordinary U+0020.
- The separate cross-language Acronym/Names/Brands dictionary mechanism is now approved: global lexicon queried independently of active language; global blocklist that does not suppress language-dictionary homographs; all-uppercase-aware correction; probable acronym/name/brand recognition routes additions to the global dictionary. Design recorded in D-024; implementation has not started.
- Multilingual dictionary management for code-switching, potentially including automatic transliteration suggestions in another enabled script without switching layouts, is a future idea explicitly outside the current backlog.
- Owner has the latest debug APK (workflow #104) and will install it, run device tests and report results in the next contact. No new implementation was started in this update.


### Universal spacing and Japanese symbols — implementation status
- U+202F NARROW NO-BREAK SPACE is now a right-hand split-spacebar action on all recognized spacebar variants (ordinary space, CJK space, ZWNJ and Keshida), preserving each variant on the left. Input logic recognizes U+202F plus Japanese EN/EM/THIN/IDEOGRAPHIC spaces as word separators while retaining Unicode no-line-break behavior for NNBSP. Automated tests are authored; CI validation pending.
- Japanese subtype now selects dedicated primary and shifted symbol layers. They include Japanese punctuation/brackets, East Asian graphic signs, U+3000 IDEOGRAPHIC SPACE and additional typographic spaces. Kana/romaji composition remains unchanged. Layout parsing tests are authored; CI validation pending.
- Current CI test workflow uses JDK 21 because the prior JDK 17 configuration could not initialize Robolectric against Android SDK 36.
