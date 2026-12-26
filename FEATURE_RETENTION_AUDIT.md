# Upstream Feature Retention Audit

**Audit date:** 2026-12-26  
**Scope:** Source-level review of existing features, permissions and package-visibility queries. This is not a complete security or privacy audit. **No upstream feature has been removed, and no removal is authorized by this audit.**

## Retention rule

Preserve upstream features, layouts, languages and optional integrations. Do not remove or hide a feature because it is outside the current priority list or unused by this owner. Optional features should remain available; their disabled state should avoid unnecessary work or data access.

Before changing inherited behavior, verify why upstream implemented it by inspecting source comments, documentation, call sites, tests and relevant upstream discussions. Record the original rationale, expected gain, expected loss/risk and validation in `UPSTREAM_CHANGE_LOG.md`. If the rationale or callers are unclear, leave the code unchanged and report the gap. No feature removal without explicit owner approval.

## Keep / preserve

| Feature | Evidence and original purpose | Assessment |
|---|---|---|
| Contacts dictionary | Contacts dictionary code checks READ_CONTACTS before querying. It ranks names and caps the number included. | Keep. Ensure it remains opt-in, request permission only when enabled, and do not query when disabled. |
| Android shared User Dictionary | `UserBinaryDictionary` queries Android's shared user-word provider and copies words/shortcuts into its own binary dictionary cache. It scales frequency and assigns shortcut frequency 14 to prevent shortcut autocorrection. `PersonalDictionaryScreen` also has direct provider read/write paths for management. | Keep as an optional integration with the owner's explicit consent flow. First keyboard enablement must show a selector with neither option preselected. Gate all provider communication. When disabled, ordinary keyboard operations continue to use the app-owned dictionary; a distinct, repeatable Import shared dictionary button on a dedicated no-input screen briefly opens read access, copies entries into durable app-owned storage, updates the rebuildable binary cache, and closes the gate. Import must not write to the shared provider. `PersonalDictionaryScreen` must obey the gate and is not the import surface. |
| Clipboard history | Dedicated history manager, database, UI and file/image clipboard support exist. | Keep. Clipboard contents are highly sensitive, so preserve clear enable/disable, clear/delete and backup controls; don't remove the feature solely because it is optional. |
| Manual backup/restore | Existing UI explicitly creates/restores a ZIP; the implementation includes user dictionaries, history, preferences, custom layouts, fonts and clipboard data. | Keep as user-initiated. The fork's separate disabling of automatic Android backup/device transfer does not require removing manual backup. Make the contents and sensitivity clear. |
| Haptic feedback | Manifest VIBRATE permission supports keyboard haptics. | Keep; user-configurable and low impact when disabled. |
| Boot/package/locale receiver | `SystemBroadcastReceiver` handles boot, package replacement, locked boot and locale-change behavior, including setup-icon and cache/process handling. | Preserve unless each receiver action is proven unnecessary. Do not remove RECEIVE_BOOT_COMPLETED as a blanket privacy cleanup. |
| Spell checker service | Separate Android SpellCheckerService and settings activity are declared. | Keep; it is a distinct user-selectable integration. |
| Emoji search, custom layouts/fonts/themes and other settings | Existing configurable UI/resource features. | Preserve where disabled behavior has no material cost. Audit any bundled resource/dependency separately. |
| Gesture typing | The actual gesture recognizer can depend on an externally supplied proprietary library; upstream README/tutorial explains that the user may need to load it. | Preserve the optional feature path, but do not bundle a closed-source library or add network fetching. |
| Gesture data gathering | Upstream's NLnet contribution subsystem is opt-in and includes controls for active/background collection, exclusions, review/redaction and discard-by-default. It is distinct from gesture typing. | Preserve. The collection project's lifecycle may be documented and monitored, but this audit does not authorize removing the feature or its provider. |

## Package visibility queries — verified purpose; no manifest changes

The manifest has two package-visibility queries. Their breadth is not sufficient reason to remove them.

### Wildcard query for other IMEs

**Source and upstream rationale**
- Manifest comment links upstream issue [HeliBoard #1340](https://github.com/HeliBorg/HeliBoard/issues/1340).
- The issue documents an Android package-visibility problem: HeliBoard's custom keyboard picker omitted some third-party keyboards, even though the system keyboard picker listed them. The issue author reported that a wildcard action query made the other keyboards visible.
- The custom picker enumerates `InputMethodManager.enabledInputMethodList`, loads each IME's label, resolves enabled subtypes, and lets the user switch to another IME/subtype.
- Upstream's maintainer explained that the system picker only exposes subtypes registered in the system; HeliBoard's custom picker is needed because dynamically managed subtypes may not be registered there.
- The maintainer tried the wildcard query as a workaround but explicitly warned it might cause unexpected behavior on some devices. A later report described a keyboard-picker failure on a MIUI device.

**Assessment**
The wildcard query is broad, but its purpose is real and documented. The upstream issue shows both why it was introduced and why it is risky to change. It cannot be safely narrowed or removed based only on static manifest inspection.

**Decision**
Leave the wildcard query unchanged. Before considering any alternative, reproduce the visibility problem, trace all package metadata access in the custom picker, test on multiple Android versions/OEMs (including MIUI where possible), and verify that a narrower query preserves the full picker behavior.

### Launcher-activity query for app names and app-exclusion UI

**Verified call sites**
- `AppsUtils.getCurrentNames()` queries `ACTION_MAIN` + `CATEGORY_LAUNCHER` and reads launcher activity labels.
- `AppsBinaryDictionary.loadDictionaryLocked()` consumes those labels as app-name vocabulary for suggestions.
- `AppsUtils.getPackagesWithNameAndIcon()` returns package names, labels and icons. Its UI caller is `BackgroundGatheringSettings`, which lets users configure included/excluded apps for optional gesture-data collection.

**Assessment**
The launcher query supports two separate features: app-name dictionary suggestions and the gesture-data gathering app-selection UI. Removing it would affect both. The query is already more specific than the wildcard IME query because it is limited to launcher activities.

**Decision**
Leave the launcher query unchanged. Do not narrow it until both call sites and the PackageManager visibility behavior have been verified against the intended replacement. If the gesture-data feature is ever disabled by an explicit owner decision, re-evaluate its call site separately; app-name dictionary behavior remains.

## Automatic backup versus manual backup

The fork disables Android automatic cloud backup and device-to-device transfer, while retaining manual ZIP backup/restore. These are different behaviors. Keep that distinction; do not remove manual backup merely because automatic backup is disabled.

## Gesture library loader

The loader is an optional path for users who supply a library. Audit its file validation, storage and license boundaries; do not treat the absent proprietary library as a reason to remove the rest of gesture typing.

## Permission posture

- READ_CONTACTS: keep for the optional Contacts dictionary capability; do not query when disabled.
- READ_USER_DICTIONARY / WRITE_USER_DICTIONARY: retain the upstream integration but gate all provider reads/writes behind the explicit owner-approved choice. When sharing is disabled, only the import button may briefly open read access; it must not write.
- RECEIVE_BOOT_COMPLETED: preserve while the receiver's boot/locked-boot behavior remains.
- VIBRATE: preserve for optional haptics.
- INTERNET: must remain absent from the packaged APK; the fork CI audit checks this.

## Next verification steps

1. Implement and test the first-enable shared-dictionary selector and provider gate across both `UserBinaryDictionary` and the settings UI/provider access paths.
2. Implement the distinct repeatable read-only import action on a dedicated no-input screen and verify that the read gate closes on success, cancellation and failure. Verify imported entries survive cache recreation and the separate upstream personalized-dictionary toggle.
3. Reproduce the IME visibility issue and evaluate narrower alternatives without changing the manifest prematurely.
4. Verify both launcher-query consumers: app-name dictionary and gesture-data app-exclusion UI.
5. Check that retained optional features do not access data or request permissions while disabled.
6. Record each eventual inherited behavior change in `UPSTREAM_CHANGE_LOG.md` with upstream rationale, expected gain, expected loss/risk and validation.
