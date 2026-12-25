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
