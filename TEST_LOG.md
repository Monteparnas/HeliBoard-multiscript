# Test Log — Multiscript Device Evaluation

**Started:** 2026-12-26  
**Branch:** workbench/multiscript-foundation  
**APK under owner test:** Debug APK from workflow run #41, source commit dec0b75d24703ac4259846c238c8956fc57dec17  
**Last previously recorded branch head:** b6d3c053f60ca1ca8cfbb6c4d34db952c835e284 (documentation-only at that point)  
**Rule:** Every test must check the intended result AND plausible collateral failures. Record device model, Android version/build, app APK/version, exact steps, result, and whether the symptom was reproducible. Do not infer a root cause from correlation alone.

## Status vocabulary
- **PASS (owner report):** owner reports successful behavior; not independently reproduced.
- **FAIL (owner report):** owner reports failure; not yet independently reproduced.
- **PENDING:** not run or result not supplied.
- **BLOCKED:** cannot complete because a prerequisite or external dependency is unavailable.
- **INCONCLUSIVE:** test result does not isolate the cause.

## Completed / reported

| ID | Test | Result | Evidence / limits |
|---|---|---|---|
| T-001 | Install and launch debug APK | PASS (owner report) | Owner is currently typing from the installed APK. Exact install path/device build not recorded. |
| T-002 | Enable keyboard from setup flow | INCONCLUSIVE (owner report; low-confidence anomaly) | Owner clarified that the phone instantly goes black and boots from zero, but the same rare full reboot is triggered by the unsupported Recent/Overview button in KISS Launcher. Enabling the keyboard itself works; only the transition to active through the wizard appears associated. No evidence currently establishes an app defect. Do not count as a confirmed bug. |
| T-003 | KISS Launcher Recent/Overview unsupported control | INCONCLUSIVE (owner report; likely device/launcher interaction) | KISS UI does not support the Recent/Overview button; it usually does nothing, but occasionally triggers an immediate complete reboot. The wizard symptom is identical. Treat as a competing device-level explanation, not a confirmed application bug. |
| T-004 | Create/configure text expansion | PASS (owner report) | Setup works. No detailed trigger/output sample recorded. |
| T-005 | Export expansion JSON | PASS (owner report) | Export works. Import, round-trip, malformed files and duplicate semantics not yet reported. |
| T-006 | Expansion appears as suggestion while typing | FEATURE CHANGE AUTHORIZED | Original behavior is separator-triggered commitment and works. Owner now requires a high-priority selectable suggestion by default, with a setting to switch to automatic commitment. Implementation has begun; build/device validation pending. |
| T-007 | Japanese romaji-to-hiragana | PASS (owner report) | Basic use works. Edge cases, candidate behavior and editor compatibility remain untested. |
| T-008 | Maven Central unit-test workflow | BLOCKED | Run #22 failed at dependency resolution with HTTP 429 for org.robolectric:nativeruntime-dist-compat:1.0.18. Kotlin/Java compilation completed; no assertion failure was reported. |

## Battery A — Restart / keyboard activation / navigation

**Objective:** distinguish a device/OS navigation failure from an IME activation failure, while checking that the setup action does not introduce other regressions.

### A1. Establish the event identity
- Record device manufacturer/model, Android version, build number, security patch, navigation mode (gesture/3-button), launcher, and whether OEM battery/security/gesture tools are active.
- Before each test, record uptime or boot timestamp if accessible.
- After the event, check whether uptime reset / boot timestamp changed. If not, classify as likely UI/process restart rather than full device reboot.
- If available, capture Android bug report or logcat around the event. Look for SystemUI, launcher, InputMethodManagerService, Settings, HeliBoard process, watchdog, fatal exception, kernel panic or reboot reason.
- Record whether the screen shows boot animation, lock screen, launcher redraw, or merely closes the setup activity.

**Failure points to watch:** actual full reboot; SystemUI crash/restart; launcher crash/restart; Settings crash; keyboard process crash; input-method service crash; navigation gesture handler crash; watchdog; ANR; transient screen blank; loss of unsaved settings; keyboard not registered after recovery; repeated restart loop; device data loss.

### A2. Control matrix
Run only when the device is stable enough; do not deliberately repeat a potentially disruptive event excessively.

1. Press Recent/Overview with HeliBoard not selected and not visible.
2. Press Recent/Overview with HeliBoard enabled but not selected.
3. Open Android Settings → Languages/Input Methods without activating the fork.
4. Select HeliBoard Multiscript as active using Android Settings, not the app's setup shortcut, if that path is available.
5. If safe, switch to another already-installed keyboard and back.
6. Test the setup wizard action once after recording baseline.
7. Compare with a different navigation mode only if the device offers it and changing it is reversible.

For each: compare uptime, visible crash/restart, selected IME state, default IME state, app process survival and whether other keyboards remain usable.

**Failure points:** only Recent fails; only IME selection fails; both fail; failures depend on gesture vs button navigation; failure occurs before IME service bind; failure occurs after bind; keyboard selected but not shown; selection silently reverts; Settings becomes unusable; other keyboards also fail; repeated failure leaves device in boot/recovery loop.

### A3. Recovery and persistence
- After any event, verify device boots/returns normally.
- Verify the selected keyboard and enabled subtype preferences are unchanged or changed only as intended.
- Verify expansion entries and settings survive.
- Verify no upstream keyboard app or other input method was disabled or replaced.

**Do not** factory-reset, clear all app data, uninstall the original HeliBoard, or alter system packages as part of this battery.

## Battery B — Text expansion end-to-end

**Contract:** exact match, case-sensitive, complete-token, separator-triggered. No normalization, fuzzy/prefix/partial matching or implicit expansion. Expansion must take precedence over ordinary autocorrection. Product decision pending on whether expansion must also appear in the suggestion strip.

### B1. Basic trigger and boundary matrix
Use a harmless test trigger and output; record the exact pair. Test:
- exact lower-case trigger;
- uppercase and mixed-case variants;
- trigger embedded in a longer token;
- trigger at start/end of text;
- trigger after punctuation;
- trigger after space, newline, tab and editor action;
- trigger followed by punctuation characters individually (comma, period, semicolon, colon, question/exclamation, brackets, quote, slash, hyphen);
- trigger typed with hardware keyboard if available.

**Expected:** only exact complete-token trigger expands when a supported separator is committed. No match on case variants or substrings.

**Failure points:** case folding; Unicode normalization; accidental substring/prefix match; separator class omitted; punctuation duplicated/lost; separator inserted before replacement; expansion occurs while still composing; expansion fires on cursor movement; trigger at token boundary missed; trigger inside URL/email/identifier expands unexpectedly; separator is swallowed; output is autocorrected or recased.

### B2. Editor and cursor behavior
Test in at least: plain text field, messaging composer, browser search/address field, email subject/body, notes app, password field (should not expose or alter password entry), numeric field, multiline field, code/editor field, and a rich-text/contenteditable field where available.

Test cursor at end, middle of existing text, selection replacing text, cursor moved away after trigger, backspace before separator, delete after separator, undo if supported, and app switching while composing.

**Failure points:** text inserted at wrong cursor; selection deleted incorrectly; replacement eats adjacent character; separator lost/doubled; composing region corrupted; stale surrounding-text read; incorrect batch edit; unexpected undo behavior; replacement into password/number field; crash/ANR; editor-specific incompatibility.

### B3. Precedence and suggestion UI
- Compare expansion trigger with a normal dictionary word and a likely autocorrection candidate.
- Test autocorrection enabled and disabled.
- Observe suggestion strip before separator, after separator, after punctuation, and after cursor reposition.
- Record whether the expansion is expected to be a selectable candidate, automatic commit replacement, or both (owner decision pending).

**Failure points:** expansion does not execute on separator; executes twice; suggestion appears but selection inserts trigger instead of output; suggestion displaces ordinary predictions; ordinary autocorrection overrides expansion; expansion replaces a longer word; stale candidate survives after editing trigger; suggestion appears for a non-exact case; separator commits but output is lost.

### B4. Persistence, import/export and data integrity
- Add, edit, overwrite same trigger, delete and restart app.
- Export, inspect JSON fields (canonical trigger/output), import into empty store, export again and compare.
- Test malformed JSON, empty array, wrong types, missing fields, whitespace-only trigger, multi-token trigger, empty output, duplicate triggers, legacy replacement field, very large but reasonable file, cancellation and denied document access.
- Confirm export does not mutate the store; failed import does not partially destroy existing entries.

**Failure points:** silent truncation; duplicate accumulation; wrong conflict policy; malformed import wipes existing data; export includes internal/legacy key unexpectedly; Unicode corruption; newline/whitespace corruption in output; storage write not committed; app process death loses edits; file-provider cancellation leaves stale state; crash/ANR.

## Battery C — Japanese romaji-to-hiragana

### C1. Composition and transliteration
Test all vowels; k/g/s/z/t/d/n/h/b/p/m/r rows; yōon; shi/chi/tsu/fu/ji alternatives; small kana; sokuon (double consonants); moraic n before vowels/consonants/end; n' disambiguation; long vowels; punctuation; uppercase romaji; unknown sequences; incomplete prefixes; backspace at every intermediate point.

**Failure points:** wrong kana; premature conversion; stuck Latin sequence; lost pending consonant; doubled/missing ん; incorrect small kana; inability to correct before commit; separator lost/duplicated; case-dependent output; unsupported sequence silently becomes wrong kana; crash.

### C2. Editing and application compatibility
Test space/punctuation/enter/tab/functional keys; cursor movement; selection; backspace; editor restart; app switching; orientation change; multiline; messaging, browser, notes and email fields; hardware keyboard if available.

**Failure points:** composing text diverges from editor text; backspace deletes whole token; cursor jumps; commit inserts stale text; text is committed twice; composition lost on focus change; editor action swallowed; regression to non-Japanese layouts.

### C3. Regression controls
Switch between Japanese and English, then Greek/Cyrillic/Arabic/Hebrew and Korean layouts available in the APK. Verify ordinary Latin typing, dictionary suggestions, autocorrection, punctuation and subtype switching still work.

## Battery D — Korean layout parity and first-enable choice

**Acceptance constraints:** retain all four upstream layouts; add separate KPS 9256 mapping; South Korean Dubeolsik is not default; first Korean enablement requires explicit choice among all Korean layouts with no preselected option.

- Verify selector shows every existing layout plus KPS 9256; none selected initially.
- Attempt continue without choice; it must not silently select one.
- Choose each layout individually and verify the selected layout is persisted.
- Reopen settings and change layout.
- Clear only the relevant preference in a controlled test environment to verify first-use flow returns.
- Compare every key position with the authoritative mapping; test initial/medial/final jamo, compound vowels, tense consonants, final clusters and resyllabification.
- Confirm all four upstream layouts remain selectable and function as before.

**Failure points:** hidden layout; wrong layout label; implicit resource-order fallback; South Korean Dubeolsik preselected; no-choice path silently continues; saved choice not restored; one layout aliases another; KPS 9256 mapping uses wrong key positions; Hangul composition differs by layout; font glyph missing; dictionary/suggestions regress; subtype switch resets composition unexpectedly.

## Battery E — Shared Android User Dictionary (future implementation; do not test as implemented until code exists)

- First enable: selector has no default; no provider access before explicit choice.
- Decline/disable: no provider read or write from any app path.
- Enable: only app-owned dictionary layer communicates with provider; keyboard uses its own dictionary API.
- Disabled import button appears on a separate no-input surface; activating it does not show keyboard or focus a text field.
- Import opens read-only access briefly, copies entries into durable app-owned storage, updates cache, closes gate on success, cancellation, exception, process death and all early returns.
- Repeat imports are idempotent or follow an explicitly documented duplicate policy.
- Rebuild/delete binary cache and confirm durable entries repopulate it.
- Provider unavailable/permission denied/empty database/malformed cursor/large dataset/duplicate shortcut/locale-specific entries all handled safely.
- Verify no writes/deletes to shared provider, no provider calls from keyboard UI/input path, no network permission, no backup leakage, and correct storage encryption domain.

**Failure points:** default opt-in; provider queried before consent; gate bypass through PersonalDictionaryScreen; writes to shared provider; import UI opens IME; gate remains open after failure; cache survives but durable source does not; durable source exists but cache misses; duplicates inflate; wrong locale; partial import; lock/unlock storage inconsistency; accidental backup or transfer; app crash.

## Battery F — General regression and preservation

- Install alongside original HeliBoard; verify neither replaces nor shares app-private state with the other.
- Confirm application ID, display name and fork provider authorities remain stable.
- Exercise clipboard history, themes, custom layouts, number pad, one-handed/split modes, gesture typing when supported, emoji search, dictionary management, backup/export and restore/import.
- Test all retained upstream language layouts named in LANGUAGE_SUPPORT_MATRIX.md and a sample of other upstream layouts not on the priority list.
- Test RTL mixed-script cursor and punctuation; Indic combining/reordering; Thai marks; Cyrillic/Greek; Korean and Japanese subtype changes.
- Confirm offline behavior with network disabled; inspect packaged permissions for absence of INTERNET.
- Confirm no upstream feature disappeared, no manifest package-visibility query was narrowed without approval, and app name/IDs remain unchanged.
- Verify install/update/signing continuity separately from debug installation; do not publish a release.

**Failure points:** original app replaced; provider collision; data leakage between app IDs; missing upstream settings/features; permission regressions; network permission added; broken backup/import; broken Direct Boot behavior; signing mismatch; package visibility breaks IME picker/app-name dictionary; layout parser regressions; locale/subtype fallback changes.

## Battery G — Build and CI

- Preserve run #41 APK and hash as the tested artifact baseline.
- After rate-limit recovery is reasonably established, perform one controlled unit-test workflow run; inspect dependency resolution, compilation, test execution and report artifacts separately.
- Do not interpret successful compilation as passing tests.
- Run lint/build variants only when authorized; no workflow reruns are made by this log.

**Failure points:** Maven Central 429; dependency checksum or resolution failure; Kotlin/Java compile error; Robolectric runtime failure; flaky test; test assertion failure; APK build failure; permission audit failure; missing/expired artifact; artifact built from a different commit than claimed.

## Owner decisions (2026-12-26)
- Expansion: default to a high-priority selectable suggestion; offer automatic separator-triggered commitment as an explicit alternate mode.
- Japanese Ateji: Level-2 one-to-many mora candidate table, including modern kana, Unicode-encoded historical/variant kana and attested phonetic kanji. No semantic/contextual conversion or level-3 historical orthography engine.
- Shared dictionary persistence: implement app-owned SQLite durable storage; binary dictionary remains rebuildable cache.
- Device restart: no confirmed bug; keep a low-priority diagnosis pipeline and proceed with backlog.
- Korean: implement KPS 9256 mapping first; defer first-enable selector until after layout implementation. Selector only applies where Korean is the system-preselected/default locale; otherwise Korean layout selection is an explicit layout choice when enabled.

## Evidence discipline
Record exact build/run/commit, test app and editor, input sequence, expected result, actual result, reproduction count, collateral effects, logs and confidence. Mark untested cases as pending. Never convert an owner-reported observation into an independently verified result.


## Owner clarification — 2026-12-26 evening

The owner clarified that the device symptom is an immediate full reboot: screen goes black and initialization starts from zero. KISS UI does not support the Recent/Overview control; it usually does nothing, but occasionally triggers the same complete reboot. On the keyboard setup wizard, enabling the keyboard succeeds; the subsequent make-active transition appears to trigger the same event and the active change does not complete. Regular Android channels can make the already-enabled keyboard active successfully. The reset is therefore unconfirmed as an application defect and currently considered improbable, but not discarded.

### Updated test classification
- No confirmed application bugs from the current device report.
- T-002/T-003 remain INCONCLUSIVE anomalies, not confirmed failures.
- Expansion commitment is confirmed working by owner; the requested suggestion mode is a new approved feature, not a bug fix.
- Japanese romaji-to-hiragana basic operation is PASS by owner report.

### New test battery — expansion suggestion mode
- Exact trigger match shows exactly one expansion candidate immediately after the typed trigger; trigger remains visible.
- Candidate outranks ordinary dictionary candidates but does not replace the typed-word slot or corrupt candidate order.
- Selecting candidate replaces only the composing trigger with exact output; separator/autospace behavior remains correct.
- Pressing separator without selecting commits the original trigger unchanged in suggestion mode, even if it is a dictionary word or ordinary autocorrection candidate.
- Nonmatching case, substring, prefix, cursor-middle, URL/email/password and unsupported editor contexts do not show candidate.
- Switching to automatic commitment restores separator-triggered replacement; switching back restores suggestion behavior. Preference persists across app restart and subtype/editor changes.
- Output equal to trigger, duplicate output candidate, empty trigger store, removed/edited trigger, malformed store and slow InputConnection are safe.
- Suggestion mode must not suppress ordinary dictionary suggestions for unrelated words or predictions; must not alter gesture, batch, recorrection, application completions, clipboard suggestions, emoji search or punctuation suggestions.

### New test battery — Ateji candidate mode
- Every mora key has modern hiragana first and modern katakana included where defined; historical candidates only where attested.
- Unicode output round-trips exactly, including supplementary-plane characters and multi-code-point sequences.
- No semantic lookup, lexical segmentation, POS/context conversion or model ranking occurs.
- Candidate selection emits only selected character(s); switching candidate does not change the mora sequence.
- Backspace deletes one mora; selection/cursor movement and editor changes preserve composing state.
- Unsupported or uncertain historical values are not silently invented; source/provenance is traceable per candidate.
- Test glyph rendering/font fallback across Android devices; missing glyph must not silently emit a replacement character.

### New test battery — SQLite imported dictionary store
- Tri-state consent: UNSET, ENABLED, DISABLED; no default selection and no provider access before explicit choice.
- Disabled normal typing/cache init causes zero provider queries; manual import causes read-only provider query only from dictionary layer.
- Import is repeatable/idempotent; transaction rollback preserves old rows; cursor closes on every exit path.
- Imported entries survive process death, app restart, cache deletion/rebuild and upgrade; active cache refresh is verified.
- Clearing app-owned imports never deletes provider source entries; backup/Direct Boot behavior is verified.
- No provider communication from keyboard input/UI outside dictionary layer.


## Source implementation progress — 2026-12-26 (not yet executed)

- Expansion suggestion mode: source and settings UI implemented; store mode persistence test added. Pending: run unit test and full Battery B on APK.
- SQLite durable store/provider gate: source classes, UserBinaryDictionary integration, provider-gated settings UI and consent/import flow implemented. Added tests for locale filtering, exact-key upsert and tri-state consent. Pending: execute tests, verify provider access audit, cache rebuild and manual device behavior.
- Ateji: approved data/behavior specification and research sources added; dataset and runtime layout not yet implemented.
- No current CI run validates these source changes. Maven Central HTTP 429 prevented previous Robolectric runtime dependency resolution. Do not claim these tests pass until executed.


### Ateji source-data curation tests (pending)
- Every imported Unicode row must map to a valid code point and render as exactly one expected character.
- Slash-separated/multiple readings and cross-use notes must be preserved; NINJAL discrepancies must be resolved explicitly rather than guessed.
- Source character (字母) must not be auto-added as a phonetic- kanji candidate without separate evidence.
- Every candidate record must retain source URI, source identifier/code point and review status.
- Modern hiragana and katakana remain first/second candidates; historical candidates follow; no semantic or context conversion occurs.

- Additional SQLite/cache test: verifies per-locale persistent invalidation marker creation. Pending execution.
- Regression: rebuild one locale cache, kill process before rebuilding another, relaunch, and verify remaining locale marker survives and that locale's cache is rebuilt from SQLite.

- First-use wizard: verify UNSET presents both options unselected; Finish remains unavailable until explicit choice is saved; saved Enabled/Disabled choice persists across wizard/app restart; reopening wizard does not ask again unless consent is deliberately reset. Verify closing wizard without choice leaves provider access closed.
- Personal Dictionaries screen: changing consent requires a fresh explicit choice; Disabled shows repeatable import and no provider-entry editor; import does not focus search or open keyboard; import cancellation/failure leaves consent Disabled.


## CI result — 2026-12-26

| Run | Result | Finding |
|---|---|---|
| Debug APK `52019813816` | FAIL | Kotlin compile error: unresolved `getSpecificallySortedLocales` in `PersonalDictionaryScreen.kt:184`; no APK produced. Build reports artifact uploaded. |
| Test build `52019813822` | FAIL | Same Kotlin compile error during `compileRunTestsKotlin`; unit tests did not execute. |
| Later push-triggered runs `52020375248` / `52020375242` | FAIL (completed) | Both completed with Kotlin compilation failure at the missing `getSpecificallySortedLocales` helper. They target source commit `3bcd05899f50a9e3ae6091766a2563cb7804e073`, which predates the locale-helper restoration. They do not validate the corrected source. |

The missing inherited locale-ordering helper was restored in `316dec3b76700b55572a3964eac20abf10a93540`. Current source after this fix remains unverified. This compile failure is distinct from the earlier Maven Central 429 and occurred before tests ran.

- Privacy/storage audit: verify manifest remains `allowBackup=false`, backup and data-extraction rules exclude the new DB, and CE database is unavailable before unlock but readable after unlock. Ensure no Direct Boot crash and no data transfer via backup.


## KPS 9256 test battery — source added, execution pending

- Automated `Kps9256LayoutTest`: verify all 26 QWERTY letter positions, all shifted states, software JSON mapping and hardware decoder parity.
- Verify `dPfkrshq` composes to `예닐곱` using the existing HangulCombiner.
- On device, type every initial consonant, medial vowel, final consonant, tense consonant and compound vowel; test final clusters and resyllabification after a following vowel.
- Verify shift/caps behavior on Q/E/O/P/A/S/G and unchanged keys; test shift lock, repeated presses, backspace at every composition stage, cursor movement, selection, space, punctuation and editor actions.
- Compare KPS 9256 against all four upstream layouts; verify switching layouts does not reuse stale jamo or change existing layouts' key positions.
- Verify both software keyboard and physical hardware keyboard use the same map; test external keyboard Shift, Caps Lock, number row and punctuation fall-through.
- Check label/locale `ko-KP`, subtype visibility, no duplicate subtype ID, and that all four upstream Korean subtypes remain present.
- First-enable selector battery remains pending until implemented: only show where Korean would otherwise be system-preselected; show all five options unselected; no silent Dubeolsik fallback; other system-preselected languages must not be disrupted.


## Owner clarification — restart hypothesis downgraded
No confirmed application bug is currently established. The wizard make-active transition and KISS Recent/Overview are unconfirmed, probably device/navigation-level reboot symptoms. They remain a low-priority diagnostic hypothesis, not a release blocker. Do not modify activation code without new discriminating evidence. The owner explicitly authorizes backlog work to proceed.


## CI and owner-specification update — 2026-12-27

### Verification of previously reported workflow state
The two later push-triggered workflows previously described as in progress have now been checked directly through their job records:
- Debug APK run `52020375248`: completed **FAIL**. The build step failed; packaged-permission audit and installable APK upload were skipped; diagnostic reports uploaded.
- Maven/unit-test run `52020375242`: completed **FAIL**. Gradle build step failed during Kotlin compilation; tests did not execute.
- Both failures are on pre-fix commit `3bcd05899f50a9e3ae6091766a2563cb7804e073`. They must not be rerun as a way to validate the later fix because rerunning preserves the old commit.
- No workflow was pending at the time of that earlier check. A new source push was subsequently used to execute the configured push workflows; no manual rerun of the old pre-fix runs was performed.
- Last independently confirmed successful installable APK remains run #41, artifact `17876329950`, source commit `dec0b75d24703ac4259846c238c8956fc57dec17`. Later source has not yet been validated.

### Owner clarifications — 2026-12-27
- **Korean first-use:** the first Korean enablement must explicitly ask the user to choose among all five layouts, with no preselected option. If the Wizard is abandoned before a choice is saved, use phonetic Hangul as the silent operational fallback; never silently choose South Korean Dubeolsik. Explain this fallback in the Wizard. The four upstream layouts remain untouched; KPS 9256 remains separate.
- **Shared User Dictionary:** if the Wizard is abandoned before consent, shared dictionary access remains disabled. Explain this in the Wizard. No provider access occurs without explicit opt-in; only the separate repeatable manual import action may briefly open read-only access while disabled.
- **Dictionary maintenance:** do not build an automated cleaning process. Reuse HeliBoard's existing manual added-word list, editing and deletion controls.
- **Ateji:** evaluate bulk import of the Unicode kanji repertoire followed by curation of the default candidate set. Users must be able to add characters freely and associate readings from any pronunciation source; the mora mapping is not restricted to a closed historically attested list. Preserve source/provenance where known and distinguish the default curated list from user-added candidates.
- **Japanese layout:** implement Japanese/East Asian space and graphic-symbol handling rather than falling through to the US layout for non-kana keys.
- **Universal space-bar addition:** provide U+202F NARROW NO-BREAK SPACE as an additional space-bar action on every layout, preserving the ordinary space action.
- **Acronym dictionary:** cross-language parallel dictionary is an evaluation proposal only. Keep it separate from language dictionaries; assess all-caps recognition, suggestion/correction behavior and a user-facing block/allow mechanism before implementation.
- **Chat title convention:** daily status chat titles begin with the local date as YYYYMMDD.

### New validation batteries — pending implementation
- Korean: first-use chooser lists all five Korean layouts with no selection; abandon/kill Wizard before choice and confirm phonetic Hangul is used without selecting Dubeolsik; re-enter Wizard and make explicit choice; verify saved choice and all upstream layouts.
- Shared dictionary: abandon/kill Wizard before consent and verify DISABLED/UNSET fail-closed behavior; no provider calls from typing, cache initialization or ordinary settings; manual import alone performs read-only provider access and closes gate on every exit path.
- Manual dictionary management: edit/delete selected added words using existing HeliBoard UI; confirm no automatic cleanup task/job or bulk pruning is introduced.
- Ateji: bulk import Unicode kanji; verify user can add arbitrary valid characters and associate arbitrary user-supplied readings; distinguish curated defaults from user-added records; verify persistence, duplicate policy, Unicode scalar/surrogate handling and cache rebuild.
- Japanese: test kana composition, Japanese punctuation, full-width/half-width symbols, Japanese/East Asian spacing and symbol layers; verify non-kana keys do not unexpectedly invoke US layout.
- U+202F: verify ordinary space remains available and a separate space-bar action inserts exactly U+202F on every layout; test editor behavior, repeated spaces, line breaks, autocorrect, RTL/mixed scripts and clipboard round-trip.
- Acronym proposal: prototype/test all-caps preservation and language-independent suggestion/block semantics separately from language dictionaries; do not merge into existing dictionaries without an explicit decision.


## Controlled validation — 2026-12-27 (source commit a9f8b587)

### Debug APK workflow #75
- Run ID: `52175625949`
- Command: `./gradlew --no-daemon assembleDebug`
- Result: **FAIL** at `:app:compileDebugKotlin`.
- Error: `WelcomeWizard.kt:88:26` — unresolved `locale()` receiver; the imported extension resolved to `Configuration.locale()`, not the InputMethodSubtype extension.
- Permission audit and installable APK upload were skipped. No debug APK was produced.
- Diagnostic artifact: `multiscript-build-reports`, artifact ID `18002107152`.

### Test-build workflow #53
- Run ID: `52175625982`
- Command: `./gradlew testRunTestsUnitTest`
- Result: **FAIL** at `:app:compileRunTestsKotlin` with the same `WelcomeWizard.kt:88:26` locale-accessor error.
- The test task did not execute. This was a Kotlin compilation failure, not a Maven Central 429 and not an assertion failure.
- The reports-upload step found no reports to upload.

### Corrective commits after the failed validation
- `09be8e9418cac429b343ca113d8410ed9a117ba1`: changed the main-layout deletion fallback to use `getMatchingMainLayoutNameForLocale`, so Korean does not silently fall back to Dubeolsik when a layout is removed.
- `d8ff7410329ed02685d70331fac87a72e8340b71`: changed the Wizard import to the actual InputMethodSubtype locale extension in `helium314.keyboard.latin.utils`.
- These corrections require a new controlled CI validation. Do not rerun the old failed jobs unchanged; they target the prior source commit.


## Second controlled validation — 2026-12-27 (source commit d8ff7410)

### Test-build workflow #55
- Run ID: `52176169880`
- Command: `./gradlew testRunTestsUnitTest`
- Kotlin compilation succeeded, including the corrected Wizard locale accessor.
- Result: **FAIL** at `:app:compileRunTestsJavaWithJavac`.
- Error: `ImportedUserDictionaryStore.java:48` calls nonexistent `Context.createCredentialProtectedStorageContext()`. The application context is already credential-protected by default; Android exposes a device-protected-context switch, not this inverse method. Remove the invalid call while preserving the default credential-protected storage context.
- Unit tests did not execute. This is a Java compile failure, not a Maven Central 429 or assertion failure.
- Debug APK workflow #77 (`52176169830`) on the same source commit was still in progress at the time of this entry; inspect its final result before updating this record.


### Corrective storage and consent commits — 2026-12-27
- `0a737fad7bdf854bd55135fa73dd0c39e1b6068d`: removed the nonexistent credential-context API call; the default application context remains credential-protected.
- `dabc0c11d42055b4fa42be373c6b03fd499bc8bc`: one-time manual import is permitted while consent is UNSET or DISABLED, but never while ongoing sharing is ENABLED. This is an explicit user-initiated import only; ordinary keyboard access remains fail-closed.
- `ec589a417b991d1fabb81eb271f3d216487dac13`: added the no-input import action to the UNSET state, with explanatory text. The selector remains unselected; the import action does not change consent state.
- New validation on commit `ec589a417b991d1fabb81eb271f3d216487dac13`: test-build workflow #58 (`52176758328`) is QUEUED; debug APK workflow #81 (`52176758333`) is IN PROGRESS. Await both results before claiming validation.


## Third controlled validation — 2026-12-27 (source commit ec589a417b)

### Test-build workflow #58
- Run ID: `52176758328`
- Kotlin and Java compilation succeeded after the locale-accessor and credential-context corrections.
- The test task ran 23 test classes; 15 failed during Robolectric setup with `UnsupportedOperationException` from `DefaultSdkProvider.java:170`. The detailed report identifies the exact cause: Android SDK 36 requires Java 21, but the workflow configured Java 17.
- These are environment initialization failures, not 15 independent application assertion failures.
- Diagnostic artifact ID: `18002202711`; downloaded and inspected. The XML/HTML report confirms the JDK/SDK mismatch.

### CI configuration correction
- Commit `5e91da243a8e383242a548f311da77d13bbb2107` changes only `.github/workflows/build-test-auto.yml` to use Temurin JDK 21. No application requirements or source behavior changed.
- The workflow-file-only push did not start a new run; the next source/test push is the trigger for validation under JDK 21.

## Current validation — 2026-12-27
- Implementation commit `fbcd359640bd1c4c7eba23dbad8d3c027d56de0e` adds the universal split-spacebar U+202F action and Japanese symbol/space layers.
- Test commit `657316f54556208f99080633d843be4e216221b4` adds Japanese symbol-layout parsing coverage.
- Test-build workflow #74 (`52177539439`) is running with JDK 21.
- Debug APK workflow #99 (`52177539445`) is running with JDK 17.
- Earlier run #73 on the NNBSP source commit and debug run #98 on the symbol-layer commit were superseded by the newer commits; check their final cancellation states in the run history.


### Storage context clarification — 2026-12-27
- AOSP File-Based Encryption documentation states that `android:defaultToDeviceProtectedStorage` is available only to system apps; `android:directBootAware` is available to ordinary apps. The app is distributed as a normal GitHub APK, not a system app.
- The normal application context is therefore credential-protected for the intended sideloaded installation. The removed `createCredentialProtectedStorageContext()` call was a system-only API unavailable in the public SDK; it is unnecessary for the ordinary install path.
- Do not remove the upstream manifest attributes. The app-owned SQLite store continues to use the ordinary application context and remains gated until first unlock. Device validation should confirm `isDeviceProtectedStorage() == false` on the target install.
- AOSP reference: https://source.android.com/docs/security/features/encryption/file-based


## Interim debug artifact — run #99

- Run: `52177539445`; source/test commit: `657316f54556208f99080633d843be4e216221b4`.
- Result: **SUCCESS**. Build and packaged-permission audit passed; APK upload succeeded.
- Artifact ID: `18003705415`; name: `HeliBoard-Multiscript-debug`; expires 2027-01-10 22:02 UTC.
- APK: `HeliBoard_4.3-beta2-debug.apk`; SHA-256: `7a4f2487c20354480e1cabd677e90b53df035ca51863a37b889d2c80ea4a0e8c`.
- Artifact ZIP SHA-256: `0373d90031ad692c5fdc74226cb913962fa18ea5504462f839e1fc870742c0b1`.
- Permission audit contains no INTERNET permission and passed.
- This artifact is **intermediate, not the final owner-test APK**: it predates the refinement that applies the split to CJK_SPACE/ZWNJ/KESHIDA spacebars and recognizes U+2002/U+2003/U+2009/U+3000 as word separators. Do not treat it as final.
- Test run #74 and debug runs #100–#103 were superseded/cancelled by later source commits.

## Final controlled validation target — 2026-12-27
- Test-build workflow #79 (`52178321381`): running with JDK 21.
- Debug APK workflow #104 (`52178321340`): **SUCCESS** with JDK 17. Build, permission audit and artifact upload all passed.
- Source includes all recognized spacebar variants, Unicode-space separator handling, Japanese symbol layers and parser tests. Await these results before providing the next APK.


### Final owner-test APK — run #104

- Run ID: `52178321340`; source/test commit: `e63edf84f015b57c045974a3bee6267f08e06d3d`.
- Result: **SUCCESS**. `assembleDebug`, packaged-permission audit and artifact upload passed.
- Artifact ID: `18004885250`; name: `HeliBoard-Multiscript-debug`; expires 2027-01-10 22:09 UTC.
- APK: `HeliBoard_4.3-beta2-debug.apk`; SHA-256: `8d45d5ebe8e5f682c33bea28f52ec1feaf046f32d4da808345a8e4c6f708a393`.
- Artifact ZIP SHA-256: `2ada49cdf5f5452dc958899a6c587394da632cb81ed745b1569c876e19bd3424`.
- Permission audit passed; packaged APK has no INTERNET permission.
- Test-build workflow #79 (`52178321381`) remains in progress with JDK 21. No further source changes are planned while it runs.
