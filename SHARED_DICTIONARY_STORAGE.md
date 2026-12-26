# Shared Android User Dictionary — Durable Storage Design

**Status:** Owner-authorized implementation direction.  
**Selected storage:** SQLite via Android's platform SQLite APIs; no Room dependency is required for this small local store.

## Responsibilities

1. Shared Android User Dictionary (provider) is an optional import source and, only when the owner explicitly opts in, an optional live source.
2. The app-owned SQLite database is the durable copy of entries imported through the explicit import action.
3. HeliBoard's existing local binary dictionary remains a rebuildable runtime cache. It is not the authoritative store for imported entries.
4. Only the app-owned dictionary layer may contact `UserDictionary.Words.CONTENT_URI`. UI screens call dictionary-layer operations; they do not query the provider directly.
5. Normal keyboard suggestion/input code uses the app's dictionary interface and never queries the Android provider itself.

## Consent state

Use a tri-state preference:
- `UNSET`: first-enable selector must be shown; no provider query.
- `SHARING_ENABLED`: explicit owner choice; dictionary layer may use provider under the agreed live-sharing behavior.
- `SHARING_DISABLED`: provider access is closed for normal keyboard operation. The separate manual import action remains available.

No state is preselected. A default boolean is not sufficient because it cannot distinguish “not yet asked” from “explicitly disabled.”

## Manual import when sharing is disabled

The import action is a repeatable button on a dedicated no-input surface. It must not open the keyboard or expose a text editor.

On activation, the dictionary layer:
1. Opens a read-only provider query.
2. Copies provider rows into a temporary in-memory batch.
3. Validates and normalizes only fields required by the local schema; preserve exact word/shortcut text and provider frequency/locale values.
4. Writes the batch to SQLite in one transaction.
5. Updates or invalidates/rebuilds the local binary dictionary cache.
6. Closes the cursor and returns to the disabled state in all success, cancellation, exception and early-return paths.

The provider is never written to by this action. It must not grant persistent URI permissions or retain a provider cursor. Repeated imports must be idempotent.

## SQLite schema

Database: `multiscript_user_dictionary.db`

Table: `imported_entries`
- `id INTEGER PRIMARY KEY`
- `locale TEXT NOT NULL DEFAULT ''` — exact provider locale string; null maps to empty string.
- `word TEXT NOT NULL`
- `shortcut TEXT NOT NULL DEFAULT ''` — exact provider shortcut; null maps to empty string.
- `frequency INTEGER NOT NULL`
- `imported_at INTEGER NOT NULL` — Unix epoch milliseconds.

Unique index: `(locale, word, shortcut)`.

Use an explicit transaction for each import. On conflict, update frequency/imported_at for that exact key; do not merge strings, case-fold, trim or Unicode-normalize word/shortcut content. A malformed row is skipped and counted; a database write failure rolls back the whole batch. Keep schema versioning and a migration path from the first release.

## Dictionary-cache integration

- At dictionary initialization, load app-owned imported rows into the binary dictionary.
- When sharing is enabled, any live provider rows are read only inside the dictionary layer and follow a documented duplicate policy against imported rows.
- When sharing is disabled, no ordinary dictionary initialization path queries the provider.
- The imported SQLite table is never deleted when the binary cache is cleared/rebuilt.
- After import, the active dictionary cache must be refreshed or rebuilt so imported entries become available without requiring an app reinstall. Cache invalidation must be durable per locale dictionary: a process death between import and rebuild must not cause the old binary cache to be treated as current. `ExpandableDictionaryUtils` therefore writes per-dictionary `.needs_update` markers and removes each marker only after that dictionary has been rebuilt.
- Do not confuse this imported-entry store with HeliBoard's separate personalized-learning database or the upstream “use personalized dictionary” preference.

## Failure handling

- Provider absent, disabled, permission denied, security exception, null cursor, missing columns, malformed row, cursor exception, empty result, database full, transaction failure, process death during import, cache rebuild failure and repeated import must all have explicit behavior.
- Close cursor in `finally`/use-style resource handling.
- Do not silently change consent state on failure.
- If DB transaction succeeds but cache rebuild fails, durable data remains and a later cache rebuild retries.
- If transaction fails, leave previous DB contents intact.
- Never fall back to provider reads from keyboard input code when the local cache is empty.

## Privacy and storage

- Database is app-private and offline.
- The store explicitly uses `createCredentialProtectedStorageContext()` on Android N+ despite the app's `defaultToDeviceProtectedStorage=true`. Verify this on target devices, especially Direct Boot startup; the database is intentionally unavailable until user unlock.
- Verified: the manifest sets `allowBackup=false`; `backup_rules.xml` and `data_extraction_rules.xml` exclude database, file, shared-preference and device-protected domains. Keep these exclusions unchanged.
- Do not add INTERNET permission or remote synchronization.
- Provide a user-visible way to clear imported copies without deleting the shared Android provider's source entries.

## Required implementation tests

- UNSET, ENABLED and DISABLED state transitions; no implicit default.
- Zero provider calls before consent.
- DISABLED keyboard typing and dictionary initialization perform zero provider calls.
- Manual import while DISABLED performs only a read-only provider query and returns to closed state.
- Repeat import is idempotent; exact duplicates update according to the documented conflict policy.
- Transaction rollback on malformed batch/database error; cursor always closes.
- Imported rows survive process death, app restart, cache deletion/rebuild and app upgrade.
- Cache refresh makes imported rows usable immediately after import.
- Clear imported rows never deletes provider rows.
- UI import surface has no editable text field and does not invoke the IME.
- No provider access outside the app-owned dictionary layer.


## Implementation note — durable cache invalidation

A per-locale marker is required because `ExpandableDictionaryUtils` otherwise reconstructs its in-memory up-to-date set from dictionary directories after process restart. The marker must be created for each existing `userunigram*.dict` cache and cleared only when that specific dictionary is successfully rebuilt. A single shared type marker must not be cleared after only one locale cache is rebuilt.


## Verified existing backup policy
The app manifest has `android:allowBackup="false"`. Both legacy full-backup rules and Android data-extraction rules exclude all database, file, shared-preference and device-protected storage domains. No backup-rule change was needed for the imported SQLite store.
