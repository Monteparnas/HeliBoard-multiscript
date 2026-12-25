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
**Decision:** Provide user-defined trigger-to-text replacements, with priority above ordinary dictionary suggestions.
**Status:** Confirmed by owner.
**Example:** `memail` → a full email address.

### D-005 — Native script input
**Decision:** Provide direct script entry for relevant writing systems; Japanese and Korean require composition-aware approaches rather than merely Latin-keyboard workarounds.
**Status:** Confirmed. Priority order and current upstream coverage are recorded in `LANGUAGE_SUPPORT_MATRIX.md`; retain additional upstream coverage.

### D-006 — Fork should install alongside upstream
**Decision:** Change the application ID from upstream's `helium314.keyboard` so the fork can coexist with the original app.
**Status:** Implemented in the working branch as `org.monteparnas.heliboard.multiscript`; package identity remains provisional until the first device install.

### D-007 — Optional Android shared User Dictionary integration\n**Decision:** Preserve Android shared User Dictionary integration as an optional feature. If the owner opts out, offer a separate explicit choice to import the existing shared entries into the app's own dictionary or skip import.\n**Status:** Confirmed at feature level; default toggle state and detailed consent flow remain open.\n\n## Technical findings (not owner decisions)

### F-001 — Upstream already has substantial offline functionality
The upstream README describes dictionary suggestions, custom dictionaries, layouts, multilingual typing, clipboard history, backup/restore and no Internet permission. Avoid reimplementing existing capabilities without a demonstrated gap.

### F-002 — Android User Dictionary shortcuts are insufficient as the sole expansion engine
The inspected `UserBinaryDictionary` implementation reads Android User Dictionary shortcuts and assigns shortcut frequency 14 to avoid autocorrection. This does not establish the required guaranteed expansion precedence. A dedicated expansion layer is therefore the current implementation hypothesis.

### F-003 — Script support requires different mechanisms
Greek/Cyrillic generally need direct Unicode layouts; Arabic/Hebrew need RTL-aware behavior; Japanese requires kana composition/transliteration and potentially conversion; Korean requires Hangul composition. These are different engineering problems.

### F-004 — Upstream permissions need auditing
The inspected manifest declares READ_USER_DICTIONARY, RECEIVE_BOOT_COMPLETED, VIBRATE, WRITE_USER_DICTIONARY and READ_CONTACTS. Their necessity must be established individually. The preliminary keep/remove review is in `FEATURE_RETENTION_AUDIT.md`.

### F-005 — Direct Boot is a functional requirement, not merely a storage preference
HeliBoard's README explicitly says settings and layout files must be readable before unlock (for example, at boot), which is why the application declares Direct Boot awareness and defaults storage toward device-protected storage. Android distinguishes DE data available before unlock from CE data available only after unlock. AOSP documentation also says `defaultToDeviceProtectedStorage` is available only to system apps, so the effective storage domain must be verified for the intended installation mode. See `UPSTREAM_CHANGE_LOG.md` U-003.

### F-006 — Temporary gesture data gathering has a lifecycle boundary
The upstream source comments say the NLnet gesture-data gathering feature will be removed when the project finishes; the manifest says remove the export provider when data gathering ends, and the upstream tutorial states the collection period ends 2026-11-30. This is a strong removal candidate, but verify project closure before deleting it. Preserve gesture typing itself separately. See `FEATURE_RETENTION_AUDIT.md`.

## Approved implementation direction (owner approval: 2026-12-23; scope clarified 2026-12-25)

- Use app-local storage for text expansions.
- Keep the upstream engine and integrate at its suggestion/input-connection boundaries rather than rewriting it.
- Deliver language support incrementally, with tests per script/input mode; preserve existing upstream support. Use the ordered coverage matrix in `LANGUAGE_SUPPORT_MATRIX.md`.\n- Keep Android shared User Dictionary integration optional, with explicit import-or-skip behavior when opted out.\n- Start the expansion store empty and export JSON with `trigger` and `output`.
- Use a separate package ID and a stable signing strategy for installed updates.

The owner approved proceeding with the proposed implementation direction. This approval does not close the remaining open product decisions listed in `PROJECT.md`; those remain intentionally deferred.

## Implementation defaults (revisitable; not permanent product decisions)

- The expansion store starts empty; no trigger/output examples are preloaded. The current prototype uses exact, case-sensitive, single-token triggers and expands when a real word separator is committed. This matching behavior is an implementation default to validate, not a permanent owner decision.
- Japanese first implementation is romaji-to-hiragana composition only. It does not perform kanji conversion or offer a katakana mode. This is an incremental implementation, not a claim of full Japanese IME parity.
- Reuse upstream Greek, Arabic, Hebrew, Cyrillic and Korean layouts/combiners wherever available rather than duplicating them.

## Change log

- Initial consolidation created on 2026-12-23 from the project brief and repository inspection available in the active work session.\n- 2026-12-25: added the language priority matrix, empty expansion-store requirement, `trigger`/`output` JSON format and optional Android User Dictionary integration.
