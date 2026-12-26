/* SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only */
package helium314.keyboard.latin.dictionary;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Build;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Durable app-owned copy of entries imported from Android's shared User Dictionary.
 * The runtime binary dictionary is only a rebuildable cache; this database is authoritative.
 */
public final class ImportedUserDictionaryStore extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "multiscript_user_dictionary.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE = "imported_entries";
    private static volatile ImportedUserDictionaryStore instance;

    public static final class Entry {
        public final String locale;
        public final String word;
        public final String shortcut;
        public final int frequency;
        public final long importedAt;

        public Entry(String locale, String word, String shortcut, int frequency, long importedAt) {
            this.locale = locale == null ? "" : locale;
            this.word = word;
            this.shortcut = shortcut == null ? "" : shortcut;
            this.frequency = frequency;
            this.importedAt = importedAt;
        }
    }

    public static ImportedUserDictionaryStore getInstance(Context context) {
        if (instance == null) {
            synchronized (ImportedUserDictionaryStore.class) {
                if (instance == null) {
                    Context app = context.getApplicationContext();
                    // Personal dictionary data belongs in credential-encrypted storage.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
                        app = app.createCredentialProtectedStorageContext();
                    instance = new ImportedUserDictionaryStore(app);
                }
            }
        }
        return instance;
    }

    private ImportedUserDictionaryStore(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY, "
                + "locale TEXT NOT NULL DEFAULT '', "
                + "word TEXT NOT NULL, "
                + "shortcut TEXT NOT NULL DEFAULT '', "
                + "frequency INTEGER NOT NULL, "
                + "imported_at INTEGER NOT NULL, "
                + "UNIQUE(locale, word, shortcut))");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Future schema changes must use explicit migrations; never discard imported entries.
    }

    /** Atomically upserts an imported batch. Exact strings are preserved without case/Unicode folding. */
    public synchronized int importEntries(List<Entry> entries) {
        if (entries == null || entries.isEmpty()) return 0;
        SQLiteDatabase db = getWritableDatabase();
        int imported = 0;
        db.beginTransaction();
        try {
            for (Entry entry : entries) {
                if (entry == null || entry.word == null || entry.word.isEmpty()) continue;
                ContentValues values = new ContentValues();
                values.put("locale", entry.locale);
                values.put("word", entry.word);
                values.put("shortcut", entry.shortcut);
                values.put("frequency", entry.frequency);
                values.put("imported_at", entry.importedAt);
                long rowId = db.insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
                if (rowId < 0) throw new android.database.SQLException("Unable to persist imported dictionary entry");
                imported++;
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return imported;
    }

    /** Uses the exact locale predicate shared with Android provider queries. */
    public synchronized List<Entry> getEntries(String providerSelection, String[] args) {
        ArrayList<Entry> result = new ArrayList<>();
        String selection = providerSelection == null ? "locale = ''"
                : providerSelection.replace("locale is NULL", "locale = ''");
        try (Cursor cursor = getReadableDatabase().query(TABLE,
                new String[] { "locale", "word", "shortcut", "frequency", "imported_at" },
                selection, args, null, null, "word COLLATE BINARY")) {
            while (cursor.moveToNext()) {
                result.add(new Entry(cursor.getString(0), cursor.getString(1), cursor.getString(2),
                        cursor.getInt(3), cursor.getLong(4)));
            }
        }
        return result;
    }

    /** Returns entries usable for this locale; global entries are always included. */
    public synchronized List<Entry> getEntries(Locale locale, boolean includeLanguageFallback) {
        ArrayList<Entry> result = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection;
        String[] args;
        if (locale == null) {
            selection = "locale = ''";
            args = null;
        } else if (includeLanguageFallback && !locale.getLanguage().isEmpty()) {
            selection = "locale = '' OR locale = ? OR locale = ?";
            args = new String[] { locale.toString(), locale.getLanguage() };
        } else {
            selection = "locale = '' OR locale = ?";
            args = new String[] { locale.toString() };
        }
        try (Cursor cursor = db.query(TABLE,
                new String[] { "locale", "word", "shortcut", "frequency", "imported_at" },
                selection, args, null, null, "word COLLATE BINARY")) {
            while (cursor.moveToNext()) {
                result.add(new Entry(cursor.getString(0), cursor.getString(1), cursor.getString(2),
                        cursor.getInt(3), cursor.getLong(4)));
            }
        }
        return result;
    }

    public synchronized int getEntryCount() {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + TABLE, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    /** Clears only app-owned imported copies; never touches Android's shared provider. */
    public synchronized void clearImportedEntries() {
        getWritableDatabase().delete(TABLE, null, null);
    }
}
