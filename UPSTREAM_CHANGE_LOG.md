# Upstream Change Impact Log

This log records changes to inherited HeliBoard behavior and code. It is deliberately separate from `AI_USAGE.md`, which is owner-maintained and must not be edited by automation or assistants.

## Required review rule

Before changing an inherited feature or behavior:

1. Inspect the original implementation, nearby comments, README/docs, and relevant upstream discussion where available.
2. Record the original rationale. If no rationale is documented or discoverable, say so explicitly rather than inventing one.
3. Explain in plain language what the change is expected to gain and what it may lose or break.
4. State how the change will be validated and whether it is reversible.
5. Keep additive features separate from upstream changes where practical. Do not remove an optional feature merely because it is unused by this owner; retain it when disabling it has no material cost or privacy/security impact.

## Recorded changes

### U-001 — Distinct Android application identity
- **Inherited behavior:** Upstream package identity is `helium314.keyboard`.
- **Original rationale:** No upstream rationale for the package ID was found; it is the upstream app's established identity.
- **Fork change:** Use `org.monteparnas.heliboard.multiscript` (debug adds the normal `.debug` suffix).
- **Expected gain:** The fork can be installed alongside upstream without replacing it or sharing app-private data.
- **Expected loss/risk:** Settings, dictionaries and data are not automatically shared with upstream. A later package-ID change would create another app identity and complicate migration. Installed updates also require a consistent signing certificate.
- **Validation:** Confirm the final merged manifest, install alongside upstream, verify provider authorities and update installation continuity.
- **Status:** Implemented; real-device installation not yet verified.

### U-002 — Fork display name and provider authorities
- **Inherited behavior:** Upstream uses its own app label and content-provider authority names.
- **Original rationale:** Authorities identify internal providers; no separate upstream explanation for their exact strings was found.
- **Fork change:** Give the app the provisional label “HeliBoard Multiscript” and namespace the fork's provider authorities.
- **Expected gain:** Users can distinguish the fork, and internal providers do not collide with upstream when both apps are installed.
- **Expected loss/risk:** External automation that hard-coded upstream provider authorities would not address the fork; the label remains provisional.
- **Validation:** Inspect merged manifest/resources and test internal clipboard/gesture-file provider flows.
- **Status:** Implemented; provider flows and final branding still need review.

### U-003 — Direct Boot and default storage
- **Inherited behavior:** The manifest declares `android:directBootAware="true"` and `android:defaultToDeviceProtectedStorage="true"`.
- **Original rationale:** HeliBoard's README explicitly says that settings and layout files need to be readable before the device is unlocked (for example, at boot); it notes that files may therefore reside under `/data/user_de/0/<package_id>/`. Android documentation distinguishes device-encrypted (DE) storage, available during Direct Boot, from credential-encrypted (CE) storage, available after unlock.
- **Fork change:** Preserve the inherited application storage configuration. The expansion store uses the app's ordinary application context and refuses lookup/editing until `UserManager.isUserUnlocked()`. An attempted explicit CE-context call was removed because the public SDK used by this project does not expose that method.
- **Expected gain:** Existing settings/layout behavior is not broadly relocated, and expansions are not read or edited during the pre-unlock period.
- **Expected loss/risk:** This is not a guarantee that expansion data is always CE-protected. The effective default storage depends on how the app is installed and how the platform applies the manifest attribute; if it is DE, the data is not protected by the user's lock-screen credential. The unlock gate controls access in the app but does not change the encryption domain.
- **Validation:** Confirm storage behavior on the actual distribution/install mode and target Android versions. Do not claim CE protection until demonstrated.
- **Status:** Inherited Direct Boot configuration retained; runtime storage-domain verification pending.

### U-004 — Automatic backup and device transfer exclusions
- **Inherited behavior:** The fork adds explicit backup exclusions for app data and device-to-device transfer.
- **Original rationale:** No upstream comment explaining a conflicting backup policy was identified during the initial audit.
- **Fork change:** Set `allowBackup=false` and add legacy plus Android 12+ extraction rules excluding app data; retain explicit user-initiated JSON export/import for expansions.
- **Expected gain:** App-private typing data is not silently copied through Android cloud backup or device transfer; users retain deliberate export control.
- **Expected loss/risk:** Reinstalling or migrating devices will not automatically restore app settings/data. Users must use explicit export/import where supported.
- **Validation:** Inspect the merged manifest and test backup/restore behavior on supported Android versions and OEMs.
- **Status:** Implemented; platform/OEM behavior still needs device validation.

### U-005 — Dedicated text expansion layer
- **Inherited behavior:** HeliBoard has Android shared User Dictionary integration; its shortcut path does not guarantee the requested highest-priority expansion behavior.
- **Original rationale:** The upstream implementation treats shortcut entries as low-frequency candidates to avoid autocorrection, rather than as a guaranteed expansion engine.
- **Fork change:** Add an app-owned local expansion store and a commit-time expansion path before ordinary autocorrection. The store starts empty; no sample or built-in trigger is seeded.
- **Expected gain:** Predictable, user-controlled trigger-to-output expansion with precedence over ordinary dictionary correction.
- **Expected loss/risk:** Adds another local data store and input-commit path to maintain; boundary/cursor/editor edge cases can produce surprising replacement if not tested.
- **Validation:** Test punctuation, spaces, case, cursor position, composing text, autocorrection on/off, editor types, import/export and deletion.
- **Status:** Implemented in the working branch; automated tests and real-device behavior not yet fully validated.

### U-006 — Portable expansion JSON
- **Inherited behavior:** No upstream dedicated expansion interchange format was identified.
- **Fork change:** Canonical JSON entries use `trigger` and `output`; import also accepts the earlier internal `replacement` key for compatibility. Export emits only `trigger` and `output`.
- **Expected gain:** Small, readable, tool-independent format that is easy to create or edit outside the app.
- **Expected loss/risk:** The format does not encode future matching options or metadata; any future schema extension must preserve backward compatibility.
- **Validation:** Round-trip tests, malformed-input tests, duplicate-trigger merge behavior, and manual document-picker tests.
- **Status:** Implemented; CI verification pending.

### U-007 — Japanese romaji-to-hiragana prototype
- **Inherited behavior:** The inspected upstream subtype list had no Japanese subtype or Japanese combiner.
- **Original rationale:** No upstream Japanese implementation rationale was found.
- **Fork change:** Add a Japanese romaji combiner and a `ja-JP` subtype.
- **Expected gain:** Direct kana composition without switching to another keyboard or copying text.
- **Expected loss/risk:** This is not a complete Japanese IME: no kanji conversion, candidate conversion, kana flick/12-key mode, or full Japanese conversion workflow.
- **Validation:** Test romaji edge cases, editing, punctuation, editor behavior and actual Japanese text entry. Scope kanji and flick input separately.
- **Status:** Prototype implemented; CI and device validation pending.

### U-008 — Robolectric input-test nullability compatibility
- **Inherited behavior:** An upstream test dereferenced nullable `KeyboardSwitcher.mainKeyboardView` without a null assertion.
- **Original rationale:** The test's initializer calls `onCreateInputView` before the helper uses the view; the non-null state is an invariant of this test setup.
- **Fork change:** Replace the unsafe nullable dereference with `checkNotNull` and an explicit failure message.
- **Expected gain:** Test source compiles with the current Kotlin compiler and reports a meaningful setup failure if the invariant is broken.
- **Expected loss/risk:** No production behavior changes; the test now fails explicitly rather than producing a compiler error.
- **Validation:** Re-run the unit-test workflow and confirm the input tests execute.
- **Status:** Implemented; latest CI run pending.

## Pending review items

- Optional Android shared User Dictionary integration and one-time import path.
- Language/script coverage matrix and per-layout validation.
- Upstream feature-removal audit, especially code carrying explicit temporary/data-collection comments.
- Display name, package ID finalization, release signing and distribution.
- Direct Boot storage-domain verification on a normal sideloaded install and any intended system-app install mode.


### U-009 — Package-visibility query review (no code change)
- **Inherited behavior:** The manifest declares a wildcard intent query to detect other IMEs and a launcher-activity query to discover installed app labels.
- **Original rationale:** The wildcard query is explicitly tied to upstream issue [#1340](https://github.com/HeliBorg/HeliBoard/issues/1340). The issue documents third-party keyboards missing from HeliBoard's custom IME picker under Android package visibility; the system picker listed them. The custom picker exists because the system picker does not expose all dynamically managed HeliBoard subtypes. The upstream maintainer tried the wildcard workaround but warned about device-specific side effects; a later MIUI report described a keyboard-picker failure.
- **Verified callers:** The custom picker enumerates enabled IMEs and loads labels/subtypes. The launcher query is used by `AppsUtils.getCurrentNames()` for app-name dictionary suggestions and by `AppsUtils.getPackagesWithNameAndIcon()` for the app-selection UI in `BackgroundGatheringSettings`.
- **Fork change:** None. Both manifest queries remain unchanged.
- **Expected gain of a future narrowing:** Potentially reduce package visibility breadth, but only if a narrower query preserves all existing behavior.
- **Expected loss/risk:** Other keyboards may disappear from the custom picker; labels or metadata may be unavailable; app-name dictionary suggestions or gesture-data app exclusions may stop working; OEM-specific picker failures may occur.
- **Validation required before any change:** Reproduce the original third-party IME visibility problem, trace all callers, test the custom picker across Android versions/OEMs (including MIUI), verify app-name dictionary contents and gesture-data app-selection UI, and compare a proposed narrow query against the current behavior.
- **Status:** Review documented; no source or manifest change authorized or made.

### U-010 — Shared User Dictionary gate and import flow (initial implementation; validation pending)
- **Inherited behavior:** `UserBinaryDictionary` queries Android's shared User Dictionary and copies words/shortcuts into a local binary dictionary cache. `PersonalDictionaryScreen` also has direct provider reads/writes for dictionary management (list, add, delete and existence checks). The binary cache is stored under app files but can be rebuilt: `loadInitialContentsLocked()` runs again on recreation, and the upstream personalized-dictionary preference can delete the cache.
- **Original rationale:** The upstream dictionary copies provider entries into its own binary dictionary representation for suggestion use. Its shortcut frequency is deliberately set to 14 so shortcuts are not automatically autocorrected. The settings screen provides direct management of Android's shared dictionary.
- **Fork change:** Initial implementation now uses tri-state consent in WelcomeWizard and Personal Dictionaries settings, with no preselected option. Only `SharedUserDictionaryAccess` in the dictionary layer contacts the Android provider. When disabled, a repeatable Import shared dictionary button on the no-editor settings surface reads the provider, writes an app-owned SQLite snapshot, and persists per-locale binary-cache invalidation markers. The binary dictionary loads the durable snapshot and remains a rebuildable cache. Provider reads/writes from the personal-dictionary UI and learned-word path now delegate to the dictionary layer.
- **Expected gain:** User controls whether the keyboard can access the shared Android dictionary while retaining the existing local dictionary path and a deliberate import option.
- **Expected loss/risk:** If any provider path bypasses the gate, the opt-out is incomplete. If import is not idempotent, repeated use may duplicate entries. The settings UI must distinguish app-owned dictionary management from shared-provider management. A dedicated no-input screen/section is required for the import button; `PersonalDictionaryScreen` currently has text-entry controls and direct provider management paths. A durable app-owned snapshot/store is required because the binary dictionary file is a rebuildable cache, not a reliable sole source of imported data.
- **Validation required:** Trace and gate all provider access, including `UserBinaryDictionary` and `PersonalDictionaryScreen`; test first-enable consent, both choices, disabled-state behavior, repeated import, duplicate handling, cancellation and gate closure on all exit paths. Confirm that import performs reads only, that the durable local snapshot survives cache recreation and the separate personalized-dictionary preference, and that the no-input import surface does not invoke the keyboard.
- **Status:** Initial source implementation added; automated tests/build/device validation pending.

### U-011 — North Korean-standard Korean layout (initial implementation; validation pending)
- **Inherited behavior:** The fork retains upstream's four Korean layouts and Hangul composition engine. The inspected subtype/layout inventory contains no identified North Korean-standard two-set mapping.
- **Original rationale:** Upstream's Korean mappings support its existing layout choices; no upstream rationale for excluding a North Korean national-standard mapping was found.
- **Fork change:** Added `korean_kps_9256.json`, a separate `ko-KP` subtype, and a matching hardware-key decoder map. All four existing upstream layouts remain untouched. South Korean Dubeolsik must not be the universal/default Korean selection.
- **Expected gain:** Correct key-position compatibility for users trained on the North Korean standard rather than forcing them onto a South Korean arrangement.
- **Expected loss/risk:** An inaccurate transcription could be worse than no layout. The standard is consistently identified as KPS/국규 9256-93 in the technical comparison, Layouts Wiki transcription/source implementation and 2016 journal paper. One earlier museum caption/extraction appears to read 9265-93; treat that as a transcription/OCR discrepancy pending the original standard, not as a competing standard.
- **Validation required:** Use the primary/institutional layout if obtainable; the key-by-key KPS 9256 map has now been transcribed from the Layouts Wiki source implementation and cross-checked against the technical comparison and 2016 journal diagram. Compare every key and modifier with the fork's actual `korean.json`, test punctuation/symbols and jamo categories, exercise the existing Hangul composer, and obtain review from speakers familiar with the relevant layout convention; test first-enable selection with Korean system locale and verify there is no silent Dubeolsik fallback. The source implementation is GPL-2.0-or-later; prefer independently encoding the factual key assignments from the standard rather than copying implementation code.
- **Status:** Initial layout/subtype/decoder implementation committed; automated mapping/composition and device validation pending. The conditional no-default first-enable selector is deferred until after layout implementation.
