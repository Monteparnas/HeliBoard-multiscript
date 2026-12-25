# Upstream Feature Retention Audit

**Audit date:** 2026-12-25  
**Scope:** Initial source-level review of features, permissions and temporary project-specific code. This is not a complete security or privacy audit. No upstream feature has been removed as a result of this document.

## Retention rule

Preserve an upstream feature when it is user-controllable, has no meaningful cost or side effect while disabled, and does not create an unavoidable privacy, security, maintenance or compatibility problem. Do not remove features simply because this owner does not use them. Prefer disabling, making optional, or narrowing a permission over deleting a complete subsystem.

## Keep / preserve

| Feature | Evidence and original purpose | Assessment |
|---|---|---|
| Contacts dictionary | Contacts dictionary code checks READ_CONTACTS before querying. It ranks names and caps the number included. | Keep. Ensure it remains opt-in, request permission only when enabled, and do not query when disabled. |
| Android shared User Dictionary | UserBinaryDictionary reads Android's shared user-word provider. Its comments explain frequency scaling and shortcut frequency 14 to prevent shortcut autocorrection. | Keep as an optional integration. When opted out, offer an explicit one-time import into the app dictionary or skip. No silent import. |
| Clipboard history | Dedicated history manager, database, UI and file/image clipboard support exist. | Keep. Clipboard contents are highly sensitive, so preserve clear enable/disable, clear/delete and backup controls; don't remove the feature solely because it is optional. |
| Manual backup/restore | Existing UI explicitly creates/restores a ZIP; the implementation includes user dictionaries, history, preferences, custom layouts, fonts and clipboard data. | Keep as user-initiated. The fork's separate disabling of automatic Android backup/device transfer does not require removing manual backup. Make the contents and sensitivity clear. |
| Haptic feedback | Manifest VIBRATE permission supports keyboard haptics. | Keep; user-configurable and low impact when disabled. |
| Boot/package/locale receiver | SystemBroadcastReceiver handles boot, package replacement, locked boot and locale-change behavior, including setup-icon and cache/process handling. | Preserve unless each receiver action is proven unnecessary. Do not remove RECEIVE_BOOT_COMPLETED as a blanket privacy cleanup. |
| Spell checker service | Separate Android SpellCheckerService and settings activity are declared. | Keep; it is a distinct user-selectable integration. |
| Emoji search, custom layouts/fonts/themes and other settings | Existing configurable UI/resource features. | Preserve where disabled behavior has no material cost. Audit any bundled resource/dependency separately. |
| Gesture typing | The actual gesture recognizer can depend on an externally supplied proprietary library; upstream README/tutorial explains that the user may need to load it. | Preserve the optional feature path, but do not bundle a closed-source library or add network fetching. The data-gathering subsystem is a separate question below. |

## Removal candidate requiring lifecycle confirmation

### Gesture data gathering and its export provider

**Source evidence**
- Upstream tracking issue: https://github.com/HeliBorg/HeliBoard/issues/2226
- NLnet project page: https://nlnet.nl/project/GestureTyping/
- Upstream data-contribution tutorial and collection end date: https://github.com/HeliBorg/HeliBoard/wiki/Tutorial:-How-to-Contribute-Gesture-Data
- The source files `GestureDataGathering.kt`, `GestureDataGatheringSettings.kt`, `GestureDataScreen.kt` and `Share.kt` repeatedly describe this as an NLnet Gesture Typing project feature “to be removed once the project is finished”.
- The manifest's GestureFileProvider comment says to remove it when the data-gathering phase is done, “end of 2026 latest”.
- The source implements active and background collection. Background collection defaults off, is explicitly enabled by the user, shows an indicator, supports word/app exclusions, review/redaction and discard-by-default. It filters password/no-learning/email fields, incognito mode and contact-dictionary suggestions.
- The data can include target words, gesture pointer coordinates, keyboard geometry/key mapping, suggestion metadata, dictionary metadata and app/version information. It is not ordinary keyboard operation data and is sensitive.
- The upstream contribution tutorial originally stated the collection period ended **2026-11-30**, but maintainers extended it to the end of 2026. In issue #2226, a maintainer confirmed on 2026-12-11 that newer builds extend the deadline to year-end; on 2026-12-20 they said they already had a lot of data, had not processed all of it yet, and were confident they had enough. The current in-app cutoff is reported as **2027-01-01**. See the latest issue discussion: https://github.com/HeliBorg/HeliBoard/issues/2226.

**Assessment**
This is the strongest removal candidate because it is temporary project infrastructure, not a general keyboard capability, and its stated collection period has passed. However, the collection deadline alone does not prove that the broader NLnet project is finished or that maintainers no longer accept data.

**Recommendation**
Do not remove the gathering subsystem on 2026-12-25: the upstream collection window has been extended to 2026-12-31/2027-01-01, and maintainers were still discussing it on 2026-12-20. Keep gesture typing itself regardless. After the cutoff, verify whether the data-gathering project is formally complete and whether the resulting open gesture library has replaced the current dependency. If collection is closed, remove the data-gathering UI, background/active collection code, database/export workflow and GestureFileProvider together; leaving an orphaned provider or settings entry would be poor cleanup. If collection is extended or the owner wants to contribute, retain it as an opt-in feature. Do not silently collect or submit anything.

## Review candidates — investigate before changing

### Package visibility queries
The manifest has an intent query with wildcard action and comments explaining it was changed to help detect other keyboard apps; another query detects launcher activities/app names. This may be broader than strictly necessary. Trace every caller and determine whether explicit InputMethod/launcher queries can replace the wildcard without breaking keyboard-switcher or gesture-data app-exclusion behavior. Prefer narrowing over deleting app discovery.

### Automatic backup versus manual backup
The fork disables Android automatic cloud backup and device-to-device transfer, while retaining manual ZIP backup/restore. These are different behaviors. Keep that distinction; do not remove manual backup merely because automatic backup is disabled.

### Gesture library loader
The loader is an optional path for users who supply a library. Audit its file validation, storage and license boundaries; do not treat the absent proprietary library as a reason to remove the rest of gesture typing.

## Permission posture

- READ_CONTACTS: keep only as an optional Contacts dictionary capability.
- READ_USER_DICTIONARY / WRITE_USER_DICTIONARY: keep for optional shared User Dictionary integration; ensure the app does not query or write when the feature is opted out. A one-time import path should be separate and explicit.
- RECEIVE_BOOT_COMPLETED: preserve while the receiver's boot/locked-boot behavior remains.
- VIBRATE: preserve for optional haptics.
- INTERNET: must remain absent from the packaged APK; the fork CI audit now checks this.

## Next verification steps

1. Confirm the NLnet gesture-data collection closure and whether the replacement gesture library is complete/usable.
2. Trace all package-visibility query callers; propose the narrowest equivalent manifest query.
3. Trace shared User Dictionary read/write paths and design the opt-in toggle plus import-or-skip flow.
4. Check every retained optional feature has a working off state and does not request permissions or access data while disabled.
5. Record each eventual upstream removal/change in UPSTREAM_CHANGE_LOG.md with upstream rationale, expected gain, expected loss/risk and validation.
