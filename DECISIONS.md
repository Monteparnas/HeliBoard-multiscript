# Decision Log

This file records durable project decisions and their evidence. Proposed ideas are marked as proposals, not settled decisions.

## Confirmed constraints

### D-001 — Android-only owner workflow
**Decision:** Build and test through GitHub-hosted automation; do not make local PC or command-line setup a prerequisite.
**Status:** Confirmed by owner.

### D-002 — Offline/private operation
**Decision:** Normal keyboard operation, prediction and personal data must remain on-device and must not depend on remote services.
**Status:** Confirmed by owner.
**Evidence:** Upstream README states that HeliBoard does not use the Android Internet permission. The fork adds an APK-level CI check for INTERNET and disables automatic cloud backup and device-to-device data extraction; personal exports remain user-initiated.

### D-003 — Deterministic prediction, not an SLM
**Decision:** Use editable dictionaries and deterministic prediction rather than an SLM/LLM prediction engine.
**Status:** Confirmed by owner.

### D-004 — Dedicated text expansions
**Decision:** Provide user-defined trigger-to-output replacements, with priority above ordinary dictionary suggestions.
**Status:** Confirmed by owner.
**Format:** Portable JSON uses `trigger` and `output`; the store starts empty.

### D-005 — Native script input
**Decision:** Provide direct script entry for relevant writing systems; Japanese and Korean require composition-aware approaches rather than merely Latin-keyboard workarounds.
**Status:** Confirmed. Priority order and current upstream coverage are recorded in `LANGUAGE_SUPPORT_MATRIX.md`; retain additional upstream support.

### D-006 — Fork identity
**Decision:** Keep the existing fork application ID `org.monteparnas.heliboard.multiscript` and display name “HeliBoard Multiscript”.
**Status:** Confirmed by owner. Do not rename or repackage without explicit approval.

### D-007 — Optional Android shared User Dictionary integration
**Decision:** Shared Android User Dictionary communication is opt-in. On the keyboard's first enablement, show a selector with neither option preselected. The keyboard continues talking to its own dictionary; only that dictionary layer communicates with Android's shared dictionary. When sharing is disabled, close that communication gate without rerouting ordinary keyboard operations. While disabled, show a separate, repeatable Import shared dictionary button on a dedicated no-input screen/section. The button briefly opens read access, copies entries into durable app-owned storage, updates the rebuildable binary dictionary cache, and closes the gate. It must not write to the shared dictionary. The local import store must survive cache recreation and must remain distinct from the upstream personalized-dictionary enable/disable preference. The existing PersonalDictionaryScreen provider-management path must also obey the gate and must not be the import UI.
**Status:** Confirmed by owner on 2026-12-26.
**Implementation caution:** Audit settings UI and every provider path as well as the suggestion-loading path. A disabled setting is not effective if another screen still queries or writes to the provider.

### D-008 — Korean national-layout parity
**Decision:** Retain every existing upstream Korean layout and add a separate North Korean-standard two-set mapping. South Korean Dubeolsik must not be treated as the default or universal Korean arrangement. Any material key-position or input-convention difference requires a separately selectable alternative. When Korean input is first enabled and no layout preference exists, require an explicit choice among all available Korean layouts with no preselected option. Do not rely on resource order or replace the South Korean default by moving KPS 9256 to first position.
**Status:** Confirmed by owner on 2026-12-26.
**Evidence:** The fork's `korean.json` matches the South Korean Dubeolsik arrangement. A key-by-key KPS 9256 transcription differs in both consonant and vowel positions (e.g. W=ㅁ rather than ㅈ, R=ㄹ rather than ㄱ, A=ㅈ rather than ㅁ, and Y=ㅕ rather than ㅛ). The current `method.xml` puts `korean` first, and `SubtypeSettings.getDefaultEnabledSubtypes()` chooses the first resource subtype for a system locale; this creates an implicit South Korean default that must be replaced by explicit first-use selection. The technical comparison, Layouts Wiki transcription/source implementation and a 2016 journal paper consistently identify KPS 9256-93. An earlier museum caption/extraction appears to show 9265-93; treat that as a transcription discrepancy pending the original standard, not a competing identifier. Full comparison and sources are in `LANGUAGE_SUPPORT_MATRIX.md`.

### D-009 — Exact text-expansion matching
**Decision:** Preserve the current prototype semantics exactly: exact match, case-sensitive, complete-token match, and expansion only when a separator is committed. No case folding, normalization, fuzzy/prefix/partial matching or implicit expansion.
**Status:** Confirmed by owner on 2026-12-26.

### D-010 — Distribution
**Decision:** Use GitHub Actions artifacts for development/testing and possibly GitHub Releases later. Google Play Store distribution is excluded. F-Droid is aspirational, not a current commitment.
**Status:** Confirmed by owner on 2026-12-26.

### D-011 — Upstream feature retention
**Decision:** Do not remove upstream features. Preserve optional features by default; investigate their rationale and effects before proposing any change. No removal without explicit owner approval.
**Status:** Confirmed by owner on 2026-12-26.

## Technical findings (not owner decisions)

### F-001 — Upstream already has substantial offline functionality
The upstream README describes dictionary suggestions, custom dictionaries, layouts, multilingual typing, clipboard history, backup/restore and no Internet permission. Avoid reimplementing existing capabilities without a demonstrated gap.

### F-002 — Android User Dictionary shortcuts are not a standalone expansion engine
The inspected `UserBinaryDictionary` implementation reads Android User Dictionary words and shortcuts into a local binary dictionary cache. It assigns shortcut frequency 14 to avoid autocorrection. The cache is stored under the app's files directory but is rebuildable: a recreated dictionary calls `loadInitialContentsLocked()` again, and the upstream personalized-dictionary preference can delete the cache. A durable app-owned import snapshot is therefore needed if imported entries must remain available while provider access is disabled. The fork's text-expansion feature remains separate because it requires guaranteed expansion precedence.

### F-003 — Script support requires different mechanisms
Greek/Cyrillic generally need direct Unicode layouts; Arabic/Hebrew need RTL-aware behavior; Japanese requires kana composition/transliteration and potentially conversion; Korean requires Hangul composition. These are different engineering problems.

### F-004 — Upstream permissions need auditing
The inspected manifest declares READ_USER_DICTIONARY, RECEIVE_BOOT_COMPLETED, VIBRATE, WRITE_USER_DICTIONARY and READ_CONTACTS. Their necessity must be established individually. The preliminary keep/remove review is in `FEATURE_RETENTION_AUDIT.md`.

### F-005 — Direct Boot is a functional requirement, not merely a storage preference
HeliBoard's README explicitly says settings and layout files must be readable before unlock (for example, at boot), which is why the application declares Direct Boot awareness and defaults storage toward device-protected storage. Android distinguishes DE data available before unlock from CE data available only after unlock. AOSP documentation also says `defaultToDeviceProtectedStorage` is available only to system apps, so the effective storage domain must be verified for the intended installation mode. See `UPSTREAM_CHANGE_LOG.md` U-003.

### F-006 — Temporary gesture data gathering has a lifecycle boundary
The upstream source comments say the NLnet gesture-data gathering feature will be removed when the project finishes; the manifest says remove the export provider when data gathering ends. The collection period was extended to the end of 2026, and maintainers were still discussing processing/closure on 2026-12-20. Do not remove it before verifying closure. Preserve gesture typing itself separately. See `FEATURE_RETENTION_AUDIT.md`.

### F-007 — Broad package-visibility queries have two distinct, documented purposes
The manifest's wildcard intent query is tied to upstream issue [#1340](https://github.com/HeliBorg/HeliBoard/issues/1340): Android package-visibility behavior caused HeliBoard's custom IME picker to omit third-party keyboards, while the system picker listed them. The custom picker is used because the system picker does not expose all dynamically managed HeliBoard subtypes. The wildcard workaround was tried by the maintainer, but a later MIUI report described a keyboard-picker failure. Do not remove or narrow the wildcard without compatibility testing and a verified alternative.

The launcher-activity query is used by `AppsUtils` to enumerate installed launcher app labels; `AppsBinaryDictionary` loads those labels into the app-name dictionary. The helper also exposes package names, labels and icons for UI use. Do not remove or narrow this query until every caller and the relevant package-visibility behavior are verified.

## Approved implementation direction

- Use app-local storage for text expansions.
- Keep the upstream engine and integrate at its suggestion/input-connection boundaries rather than rewriting it.
- Deliver language support incrementally, with tests per script/input mode; preserve existing upstream support. Use the ordered coverage matrix in `LANGUAGE_SUPPORT_MATRIX.md`.
- Implement the shared User Dictionary consent and gate behavior in D-007.
- Keep the expansion store empty and export JSON with `trigger` and `output`.
- Preserve the exact matching rule in D-009.
- Retain all current Korean mappings and add the North Korean-standard mapping in D-008.
- Use the existing package ID and display name in D-006.
- Use GitHub Actions artifacts and possibly GitHub Releases; never distribute through Google Play.

## Implementation status and validation notes

- The expansion store starts empty; no trigger/output examples are preloaded. The current prototype uses exact, case-sensitive, complete-token triggers and expands when a separator is committed. This is now a confirmed requirement, not a provisional implementation default.
- Japanese first implementation is romaji-to-hiragana composition only. It does not perform kanji conversion or offer a kana flick/12-key mode. This is an incremental implementation, not a claim of full Japanese IME parity.
- Reuse upstream Greek, Arabic, Hebrew, Cyrillic and Korean layouts/combiners wherever they adequately match the required conventions. Do not assume that reuse is sufficient for the North Korean keyboard standard.
- Shared User Dictionary code currently has a provider query in `UserBinaryDictionary` and direct provider access in `PersonalDictionaryScreen` (listing, add, delete and existence checks). The screen includes text-entry controls, so it is not the dedicated no-input import surface. Both paths must be accounted for when implementing the communication gate and import control; imported entries must survive rebuilds of the binary cache.

## Change log

- 2026-12-23: initial consolidation from the project brief and repository inspection.
- 2026-12-25: added the language priority matrix, empty expansion-store requirement, `trigger`/`output` JSON format and optional Android User Dictionary integration.
- 2026-12-26: confirmed exact separator-triggered matching; specified first-enable no-default selector and temporary read-only import action; required a distinct North Korean-standard Korean layout; confirmed feature retention and distribution exclusions; recorded package-visibility query evidence.


### D-012 — Separate evaluation from implementation; preserve upstream
**Decision:** The original HeliBoard repository is considered sound for the inspected scope, has documented rationale for its decisions, and is not to be modified. Work and evaluation remain confined to the multiscript fork. Do not remove inherited features or silently alter scope; require explicit owner approval for removals or material scope changes.
**Status:** Confirmed by owner on 2026-12-26.

### D-013 — AI-code provenance in project documentation
**Decision:** Project documentation must clearly identify code that is AI-generated or AI-assisted. Do not treat Git commit author metadata as proof of human authorship. Keep AI_USAGE.md untouched because it is owner-maintained.
**Status:** Confirmed by owner on 2026-12-26.

### D-014 — Historical Man'yōgana evaluation (proposal, not approved implementation)
**Proposal:** Evaluate a curated Man'yōgana phonetic candidate mode as a distinct historical Japanese input feature and candidate-selection proof of concept. It is not a substitute for modern kana-to-kanji conversion. No implementation is authorized by this proposal alone.
**Status:** Superseded by D-016; implementation is now owner-authorized.

### F-008 — Expansion implementation does not currently populate suggestion strip
Source inspection shows InputLogic.commitTyped() calls commitTextExpansionIfPresent() before the ordinary commit path. The helper performs a lookup against the exact typed token. This is commit-time expansion, not a suggestion-strip candidate source. The owner reports setup/export success but no expansion suggestion appears while typing. Whether suggestion-strip display is required is an unresolved product decision; do not silently change matching/commit semantics.

### F-009 — Device restart symptom has a competing system-level observation
The owner reports that selecting “make this keyboard active” during setup restarts the phone, and that Android Recent/Overview independently causes the same reported restart. This correlation makes a device navigation/SystemUI/OEM hypothesis plausible but not proven. No uptime, boot timestamp, logcat or crash evidence has yet isolated the failing process. Record as unclassified pending controlled tests.


### D-015 — Expansion presentation mode
**Decision:** Default to a high-priority selectable suggestion for an exact matching trigger. Keep the typed trigger visible. Selecting the candidate replaces the trigger with its configured output. In suggestion mode, separator input without selection commits the trigger unchanged and suppresses ordinary autocorrection for that exact trigger. Provide a setting to switch to the existing automatic separator-triggered commitment mode.
**Status:** Confirmed and implementation authorized by owner on 2026-12-26. Initial code changes committed; build and device validation pending.

### D-016 — Japanese Ateji input model
**Decision:** Implement a Level-2 mora-to-candidate table. For each mora, include modern hiragana and katakana plus historically attested phonetic writing options: Man'yōgana, sōgana, hentaigana and other Unicode-encoded historical kana where evidence supports the mapping. Treat these as kana-like sound delivery; no semantic/contextual kanji conversion, lexical segmentation or level-3 historical orthography engine. Modern hiragana is the first/default candidate. Preserve provenance for every historical candidate.
**Status:** Confirmed and implementation authorized by owner on 2026-12-26. Data specification created in JAPANESE_ATEJI_INPUT.md.

### D-017 — Durable shared-dictionary import storage
**Decision:** Use a small app-private SQLite database as the durable store for imported Android User Dictionary entries. The existing binary dictionary remains a rebuildable runtime cache. Only the app-owned dictionary layer may contact the Android provider. Use tri-state consent and the separate repeatable read-only import action specified in SHARED_DICTIONARY_STORAGE.md.
**Status:** Confirmed and implementation authorized by owner on 2026-12-26. Architecture documented; implementation pending.

### D-018 — Device restart diagnosis priority
**Decision:** No confirmed application bug currently blocks backlog work. The restart report is an unconfirmed, currently improbable app defect and remains a low-priority diagnosis task. The owner reports KISS UI does not support Recent/Overview; that control usually does nothing but sometimes causes an immediate complete reboot. The setup wizard's make-active transition appears identical; enabling the keyboard succeeds, and regular Android channels can subsequently make the enabled keyboard active successfully.
**Status:** Confirmed by owner on 2026-12-26. Build a diagnosis pipeline; do not change activation code absent evidence.

### D-019 — Korean implementation order and selector scope
**Decision:** Implement the KPS 9256 layout mapping first while preserving all four upstream Korean layouts. Defer the first-enable selector until after the layout exists. The selector is relevant only where Korean is preselected by the device/system locale; when another language is already preselected, enabling Korean is an explicit layout choice and the user chooses the Korean layout then.
**Status:** Confirmed by owner on 2026-12-26.

### F-010 — Expansion suggestion work is an authorized enhancement, not a confirmed bug
The original exact separator-triggered expansion works as designed. The owner requests a default selectable suggestion mode for collision avoidance and visual confirmation. Implementation has begun in TextExpansionStore, TextExpansionsScreen and InputLogic; verification pending.

### F-011 — Restart symptom classification updated
The owner clarified the device behavior as an immediate full reboot, not merely a process/UI restart. The same behavior occurs rarely on the unsupported Recent/Overview control in KISS UI. Keyboard enabling succeeds; the make-active wizard action appears associated with the reboot, but the same keyboard can be made active through regular Android channels. The evidence makes an application defect improbable but does not exclude it. No app bug is confirmed.


### F-012 — Shared dictionary source implementation started
`ImportedUserDictionaryStore` provides an app-private SQLite table with exact locale/word/shortcut keys and transactional upsert. `SharedUserDictionaryAccess` centralizes provider reads/writes and tri-state consent. `UserBinaryDictionary` loads imported local rows and gates live provider reads; the settings UI routes provider operations through the service. Tests were added but have not been executed. Review all provider call sites and build before treating the feature as complete.

### F-013 — Expansion suggestion implementation started
`InputLogic.performUpdateSuggestionStripSync` inserts an exact expansion candidate after the typed trigger, disables autocorrection for that trigger in suggestion mode, and leaves the typed trigger intact unless the candidate is selected. The settings screen offers suggestion (default) and automatic separator commitment. Tests/build/device validation remain pending.


### F-014 — Compile regression discovered and corrected in source, not yet verified
The refactor of `PersonalDictionaryScreen.kt` accidentally removed the inherited `getSpecificallySortedLocales` helper while replacing direct provider access. CI runs 52019813816 and 52019813822 failed at line 184 with unresolved reference. The helper was restored in commit 316dec3b76700b55572a3964eac20abf10a93540. No current build has verified the restoration; no unit tests executed. Keep this finding open until a later authorized build succeeds.


### F-015 — KPS 9256 layout added; selector deferred
The fork now contains `korean_kps_9256.json`, a `ko-KP` subtype, and hardware mapping in `HangulEventDecoder`. All four upstream Korean layouts remain unchanged. The mapping is cross-checked against Korean technical analysis and the independent OHI implementation; the official original standard has not yet been obtained. Automated tests were added but not executed. The conditional first-enable selector is intentionally deferred until after layout validation and applies only where Korean would otherwise be system-preselected.


### D-016 — Restart symptom is unconfirmed; backlog may proceed
**Decision:** The setup wizard's make-active action causes an immediate complete reboot according to owner report, but the same symptom can occur independently from KISS Recent/Overview. Initial enabling and regular Settings selection work. There is no confirmed app bug; app causality is improbable but not discarded. Design a low-risk diagnosis pipeline; do not modify activation code absent evidence. Continue authorized backlog work without waiting for this hypothesis.
**Status:** Confirmed by owner on 2026-12-26.


### D-020 — Safe interrupted-Wizard defaults
**Decision:** If first-use setup is abandoned before a Korean layout is selected, phonetic Hangul is the silent operational fallback. South Korean Dubeolsik is never silently selected. The Korean selector presents all five layouts with no preselection when Korean is the system language. If shared-dictionary consent is not explicitly selected, shared provider access remains off (UNSET/fail-closed); a separate, explicit one-time import action remains available without changing consent or enabling ongoing access.
**Status:** Confirmed by owner on 2026-12-27. Initial Wizard and subtype fallback implementation committed; CI/device validation pending.

### D-021 — Extensible Ateji candidate inventory and manual maintenance
**Decision:** Ateji may use a bulk Unicode CJK ideograph catalogue as a character inventory, with a curated default candidate set. Users may add arbitrary Unicode characters and assign user-supplied readings from any pronunciation source; a character becomes a candidate for a mora when its reading begins with that mora. Historical built-in candidates retain source provenance; user additions do not require historical attestation. Manual list navigation, edit and delete are sufficient. No automated cleaning/pruning subsystem.
**Status:** Confirmed by owner on 2026-12-27. Specification update and implementation pending.

### D-022 — Universal Narrow No-Break Space
**Decision:** Split the space bar on every layout to provide a separate tap target for U+202F NARROW NO-BREAK SPACE, while retaining ordinary U+0020 SPACE. This is a global keyboard standard, not a language-specific setting.
**Status:** Confirmed by owner on 2026-12-27. Source implementation and regression tests committed; CI/device validation pending.

### D-023 — Japanese/East Asian punctuation and spacing
**Decision:** Japanese layout must provide Japanese/East Asian spaces and graphic signs, rather than defaulting to US symbol behavior outside kana. Preserve existing kana composition. Include U+3000 IDEOGRAPHIC SPACE and appropriate Japanese punctuation/symbols in the Japanese input layers.
**Status:** Confirmed by owner on 2026-12-27. Japanese symbol/space layers implemented in source; CI/device validation pending.

### D-024 — Cross-language Acronym/Names/Brands dictionary
**Decision:** Provide a separate global Acronym/Names/Brands dictionary, independent of every language dictionary and available regardless of the active language. The approved mechanism stack is:
- Maintain a global lexicon for acronyms, proper names and brands; query it cross-language rather than merging its entries into the active language dictionary.
- Maintain a global blocklist/control so users can suppress unwanted acronym/name/brand candidates across languages. Blocking an entry in this layer must not suppress an ordinary-language homograph in a language dictionary.
- Use case-aware autocorrection that recognizes all-uppercase input and preserves it rather than fighting the user's capitalization.
- Recognize when input is probably an acronym, name or brand and route its addition to this separate dictionary, not to the active language's personal/language dictionary.
**Status:** Mechanism approved by owner on 2026-12-27. Record as an approved design, not implemented; no implementation work is authorized by this update alone.
