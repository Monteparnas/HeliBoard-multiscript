/* SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only */
package helium314.keyboard.latin.dictionary;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Build;
import android.os.UserManager;
import android.provider.UserDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sole provider-access boundary for the Android shared User Dictionary.
 * UI and input code call this dictionary-layer API; they never query the provider directly.
 */
public final class SharedUserDictionaryAccess {
    private static final String PREFS = "multiscript_shared_user_dictionary";
    private static final String KEY_CONSENT = "consent";
    private static final String UNSET = "unset";
    private static final String ENABLED = "enabled";
    private static final String DISABLED = "disabled";

    private SharedUserDictionaryAccess() {}

    public enum ConsentState { UNSET, ENABLED, DISABLED }

    public static final class ProviderEntry {
        public final long id;
        public final String word;
        public final String shortcut;
        public final int frequency;
        public final String locale;

        ProviderEntry(long id, String word, String shortcut, int frequency, String locale) {
            this.id = id;
            this.word = word;
            this.shortcut = shortcut;
            this.frequency = frequency;
            this.locale = locale;
        }
    }

    public static ConsentState getConsentState(Context context) {
        String value = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_CONSENT, UNSET);
        if (ENABLED.equals(value)) return ConsentState.ENABLED;
        if (DISABLED.equals(value)) return ConsentState.DISABLED;
        return ConsentState.UNSET;
    }

    public static void setConsentState(Context context, ConsentState state) {
        if (state == null || state == ConsentState.UNSET)
            throw new IllegalArgumentException("An explicit enabled or disabled choice is required");
        context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_CONSENT, state == ConsentState.ENABLED ? ENABLED : DISABLED).apply();
    }

    public static boolean isSharingEnabled(Context context) {
        return getConsentState(context) == ConsentState.ENABLED;
    }

    private static boolean isUserUnlocked(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true;
        UserManager manager = (UserManager) context.getSystemService(Context.USER_SERVICE);
        return manager == null || manager.isUserUnlocked();
    }

    /** Dictionary initialization calls this only after explicit opt-in. */
    public static List<ImportedUserDictionaryStore.Entry> readForDictionary(
            Context context, String selection, String[] selectionArgs) {
        if (!isSharingEnabled(context) || !isUserUnlocked(context)) return new ArrayList<>();
        return readProvider(context, selection, selectionArgs);
    }

    /** Explicit import is the sole provider-read path allowed while sharing is disabled. */
    public static int importProviderEntries(Context context) {
        if (getConsentState(context) != ConsentState.DISABLED)
            throw new IllegalStateException("Choose disabled shared-dictionary access before using manual import");
        if (!isUserUnlocked(context)) throw new IllegalStateException("Unlock the device before importing");
        // Persist invalidation before touching the durable store: process death after
        // the SQLite commit must never leave an old cache marked current.
        ExpandableDictionaryUtils.INSTANCE.setNeedsUpdate(context, UserBinaryDictionary.NAME);
        List<ImportedUserDictionaryStore.Entry> entries = readProvider(context, null, null);
        return ImportedUserDictionaryStore.getInstance(context).importEntries(entries);
    }

    private static List<ImportedUserDictionaryStore.Entry> readProvider(
            Context context, String selection, String[] selectionArgs) {
        ArrayList<ImportedUserDictionaryStore.Entry> entries = new ArrayList<>();
        String[] projection = {
                UserDictionary.Words.WORD,
                UserDictionary.Words.SHORTCUT,
                UserDictionary.Words.FREQUENCY,
                UserDictionary.Words.LOCALE
        };
        try (Cursor cursor = context.getContentResolver().query(
                UserDictionary.Words.CONTENT_URI, projection, selection, selectionArgs, null)) {
            if (cursor == null) return entries;
            int wordIndex = cursor.getColumnIndexOrThrow(UserDictionary.Words.WORD);
            int shortcutIndex = cursor.getColumnIndexOrThrow(UserDictionary.Words.SHORTCUT);
            int frequencyIndex = cursor.getColumnIndexOrThrow(UserDictionary.Words.FREQUENCY);
            int localeIndex = cursor.getColumnIndexOrThrow(UserDictionary.Words.LOCALE);
            long now = System.currentTimeMillis();
            while (cursor.moveToNext()) {
                String word = cursor.getString(wordIndex);
                if (word == null || word.isEmpty()) continue;
                entries.add(new ImportedUserDictionaryStore.Entry(
                        cursor.getString(localeIndex), word, cursor.getString(shortcutIndex),
                        cursor.getInt(frequencyIndex), now));
            }
        }
        return entries;
    }

    public static List<ProviderEntry> getProviderEntries(Context context, Locale locale) {
        if (!isSharingEnabled(context) || !isUserUnlocked(context)) return new ArrayList<>();
        String selection = locale == null ? UserDictionary.Words.LOCALE + " is null"
                : UserDictionary.Words.LOCALE + "=?";
        String[] args = locale == null ? null : new String[] { locale.toString() };
        ArrayList<ProviderEntry> result = new ArrayList<>();
        String[] projection = { UserDictionary.Words._ID, UserDictionary.Words.WORD,
                UserDictionary.Words.SHORTCUT, UserDictionary.Words.FREQUENCY, UserDictionary.Words.LOCALE };
        try (Cursor cursor = context.getContentResolver().query(
                UserDictionary.Words.CONTENT_URI, projection, selection, args,
                "UPPER(" + UserDictionary.Words.WORD + ")")) {
            if (cursor == null) return result;
            while (cursor.moveToNext()) {
                result.add(new ProviderEntry(cursor.getLong(0), cursor.getString(1),
                        cursor.getString(2), cursor.getInt(3), cursor.getString(4)));
            }
        }
        return result;
    }

    public static boolean doesProviderWordExist(Context context, String word, Locale locale) {
        if (!isSharingEnabled(context) || !isUserUnlocked(context)) return false;
        String selection = UserDictionary.Words.WORD + "=? AND "
                + (locale == null ? UserDictionary.Words.LOCALE + " is null" : UserDictionary.Words.LOCALE + "=?");
        String[] args = locale == null ? new String[] { word } : new String[] { word, locale.toString() };
        try (Cursor cursor = context.getContentResolver().query(UserDictionary.Words.CONTENT_URI,
                new String[] { UserDictionary.Words.WORD }, selection, args, null)) {
            return cursor != null && cursor.moveToFirst();
        }
    }

    public static void addProviderWord(Context context, String word, int frequency, String shortcut, Locale locale) {
        if (!isSharingEnabled(context) || !isUserUnlocked(context)) return;
        UserDictionary.Words.addWord(context, word, frequency, shortcut, locale);
    }

    public static void deleteProviderEntryById(Context context, long id) {
        if (!isSharingEnabled(context) || !isUserUnlocked(context) || id <= 0) return;
        context.getContentResolver().delete(UserDictionary.Words.CONTENT_URI,
                UserDictionary.Words._ID + "=?", new String[] { Long.toString(id) });
    }

    public static void deleteProviderEntry(Context context, ProviderEntry entry, Locale locale) {
        if (!isSharingEnabled(context) || !isUserUnlocked(context) || entry == null) return;
        String selection = UserDictionary.Words._ID + "=?";
        context.getContentResolver().delete(UserDictionary.Words.CONTENT_URI, selection,
                new String[] { Long.toString(entry.id) });
    }
}
