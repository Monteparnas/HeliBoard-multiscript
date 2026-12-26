# Independent Debug Handoff — HeliBoard Multiscript

**Purpose:** give a second, qualitatively distinct agent a reproducible scope for debugging. This is an evaluation task, not permission to implement fixes.

## Repository and boundaries
- Repository: https://github.com/Monteparnas/HeliBoard-multiscript
- Branch: workbench/multiscript-foundation
- Debug APK under owner test: workflow run #41, source commit dec0b75d24703ac4259846c238c8956fc57dec17.
- Documentation head at handoff creation: see latest branch commit.
- Original upstream HeliBoard is not to be modified. The owner considers it sound for the inspected scope and wants its documented rationale preserved.
- Do not modify AI_USAGE.md under any circumstances.
- Do not remove or disable inherited features without explicit owner approval.
- Do not change app name or IDs.
- Do not trigger/rerun workflows or publish releases as part of this evaluation unless separately authorized.
- Distribution target remains GitHub Actions artifacts and possibly GitHub Releases; never Google Play. F-Droid is aspirational.

## Owner-reported device observations
1. Owner installed the debug APK and is currently typing from it.
2. During the setup flow, selecting the action to make the keyboard active causes the phone to restart.
3. Pressing Android Recent/Overview independently causes the same reported restart. Owner says this is a previously unknown issue and may not be caused by the app.
4. Expansion setup and export work; expansion does not appear among suggestions.
5. Japanese romaji-to-hiragana works.

These are owner reports, not independently reproduced. Do not assume “restart” means full reboot until uptime/boot time is checked. The Recent/Overview symptom is a competing control observation, not proof of OS fault.

## Questions for independent diagnosis
### Restart
- Identify the failing process/service and distinguish full reboot, SystemUI crash, launcher crash, Settings crash, IME service crash, and app process crash.
- Inspect Android input-method activation path and any fork-specific manifest/provider/authority differences.
- Determine whether activation and Recent/Overview share a common Android/OEM subsystem.
- Do not recommend invasive system changes before collecting evidence.
- Provide a minimal, low-risk test matrix and recovery plan.

### Expansion
- Trace entry creation → persistence → matching → separator handling → InputConnection commit → suggestion generation/strip display.
- The original automatic separator commitment works. The owner has authorized a default high-priority suggestion candidate, with automatic commitment as an alternate setting. Initial implementation is in TextExpansionStore, TextExpansionsScreen and InputLogic; review candidate ordering, manual selection, separator-without-selection and autocorrection suppression. Do not reopen the product decision.
- Preserve exact case-sensitive complete-token matching and separator-triggered behavior.

### Japanese
- Verify the current converter's coverage and known edge cases against Japanese romanization conventions.
- Distinguish kana composition from kanji conversion. Do not claim a Man'yōgana prototype proves modern kana-kanji conversion.
- Implement the approved Ateji layout as a Level-2 one-to-many mora candidate table; include modern kana, Unicode-encoded hentaigana/other historical kana and attested phonetic kanji. Do not implement semantic/contextual conversion or level-3 historical orthography. See JAPANESE_ATEJI_INPUT.md.

### CI
- Unit-test workflow run #22 failed during dependency resolution with HTTP 429 for org.robolectric:nativeruntime-dist-compat:1.0.18 after Kotlin/Java compilation. No assertion failure was reported.
- Sonatype states 429 blocks are temporary but provides no fixed clearance clock; repeated overconsumption can renew/escalate blocks.
- Do not repeatedly retry or change source to evade the limit.

## Owner requirements that must remain invariants
- Korean: retain all four upstream layouts and add separate North Korean KPS 9256 mapping.
- South Korean Dubeolsik is not a default. First Korean enablement requires explicit selection among all Korean layouts with no preselected option.
- Preserve all upstream layouts/features unless owner explicitly approves removal.
- Expansions: exact, case-sensitive, complete-token and separator-triggered.
- Shared Android User Dictionary: opt-in first-enable selector, no default; keyboard uses its own dictionary; only dictionary layer may contact shared provider.
- When sharing disabled, separate repeatable import action on a no-input surface may briefly open read access, copy into durable app-owned storage, update rebuildable local cache, then close access.
- Keep app name/IDs.
- GitHub artifacts/releases only; no Google Play; F-Droid aspirational.
- Explicitly identify AI-generated/AI-assisted code in documentation.
- Do not modify original HeliBoard or AI_USAGE.md.

## Required deliverable from the independent agent
1. Findings classified as confirmed, likely, possible, or unknown.
2. Exact source paths/line references and commit SHA.
3. Reproduction steps with expected and actual results.
4. Competing hypotheses and tests that discriminate between them.
5. Full collateral-regression test list, not just the predicted failure.
6. Minimal proposed fixes separated from optional redesigns.
7. No code changes, workflow runs, release actions, or scope changes.


## Owner clarification — 2026-12-26 evening

No confirmed app bug currently blocks backlog work. The restart is an unconfirmed, currently improbable application defect. KISS UI does not support Recent/Overview; the button usually does nothing but sometimes causes an immediate complete reboot. The wizard's make-active transition appears to cause the same symptom; enabling the keyboard itself succeeds, and regular Android channels can make the enabled keyboard active. Diagnose through uptime/boot reason and controlled activation paths; do not modify activation code without evidence.

Expansion suggestion mode is now authorized and initial implementation exists. It is a feature enhancement, not a confirmed bug. Default is a high-priority selectable expansion suggestion with trigger visible; pressing separator without selecting commits the original trigger unchanged; automatic expansion remains a selectable alternate mode.

Japanese work is now specified as an Ateji layout: Level-2 one-to-many mora candidate table including modern kana, Unicode historical kana and attested phonetic kanji; no semantic conversion or level-3 contextual engine. See JAPANESE_ATEJI_INPUT.md.

SQLite durable imported-dictionary storage is approved; binary dictionary remains rebuildable cache. See SHARED_DICTIONARY_STORAGE.md.

Korean priority: implement KPS 9256 mapping first, retain all four upstream layouts; defer first-enable selector until after the mapping. The selector only applies where Korean is otherwise preselected by system locale.


## Implementation status update — 2026-12-26

Initial expansion suggestion and SQLite shared-dictionary code has been committed, but no CI build or tests have been run on these changes. Source review should verify that every provider access path goes through SharedUserDictionaryAccess. The Ateji implementation remains a source-curation and layout task. The Korean selector is deferred until after KPS 9256 mapping and only applies when the system locale would otherwise preselect Korean.


The shared-dictionary first-use selector is now integrated into WelcomeWizard's final step: both Enabled and Disabled are unselected initially, and Finish is withheld until a choice is saved. Personal Dictionaries settings permits later changes and provides repeatable import while Disabled. Review that no provider access occurs before consent and that import leaves the consent state Disabled.


## Latest CI regression
CI runs 52019813816 and 52019813822 failed at Kotlin compilation because `getSpecificallySortedLocales` had been accidentally removed from PersonalDictionaryScreen.kt during the provider refactor. The inherited helper was restored in commit 316dec3b76700b55572a3964eac20abf10a93540. Current branch head after the correction has not been built; no unit tests executed. Treat the restore as unverified and inspect this helper plus adjacent provider-screen code during independent review.


## Restart diagnosis status clarified by owner
Treat the restart as an unconfirmed, low-priority device-level hypothesis, not a confirmed application defect or backlog blocker. KISS Recent/Overview can independently trigger the same immediate full reboot; initial enable succeeds; regular Android Settings activation of the already-enabled keyboard succeeds. Keep the diagnosis pipeline available and do not change activation code without evidence.


## Korean KPS 9256 implementation update

- New software asset: `app/src/main/assets/layouts/main/korean_kps_9256.json`.
- New IME subtype: `ko-KP`, `KeyboardLayoutSet=MAIN:korean_kps_9256`, subtype ID `0x92560001`.
- New hardware decoder map: `HangulEventDecoder.LAYOUT_KPS_9256`; compatibility jamo are used so the existing HangulCombiner can treat consonants as initial/final forms.
- All four inherited Korean layout asset blobs were verified unchanged against the pre-change source commit. The new subtype ID is unique; five layout names are registered.
- Test source `Kps9256LayoutTest.kt` checks all 26 letter positions, shifted forms, software JSON parity and `dPfkrshq` → `예닐곱`. It has not been executed.
- Keymap sources: Korean technical analysis https://pat.im/1027 and https://pat.im/1235; independent OHI transcription https://github.com/pat-al/Online-HanGeul-IME/blob/f7829493eab4b409e2771f753e92f327ded2b41f/keyboard_layouts.js. The original official KPS standard document has not been obtained; record this evidence gap.
- The first-enable selector is deliberately deferred until after mapping validation. It must appear only on devices where Korean would otherwise be system-preselected, offer all five layouts with no default, and not interfere with devices whose preselected languages are other languages. The current inherited first-subtype fallback remains unresolved for Korean-locale devices.
