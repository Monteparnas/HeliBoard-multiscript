/*
 * Copyright (C) 2012 The Android Open Source Project
 * modified
 * SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only
 */

package helium314.keyboard.latin.dictionary;

import static helium314.keyboard.latin.dictionary.DictionaryUtilsKt.createPersonalDictionaryRequest;

import android.content.Context;

import com.android.inputmethod.latin.BinaryDictionary;

import helium314.keyboard.latin.define.DebugFlags;
import helium314.keyboard.latin.utils.Log;

import java.io.File;
import java.util.Arrays;
import java.util.Locale;

/**
 * An expandable dictionary that stores the words in the user dictionary provider into a binary
 * dictionary file to use it from native code.
 */
public class UserBinaryDictionary extends ExpandableBinaryDictionary {
    private static final String TAG = UserBinaryDictionary.class.getSimpleName();

    private static final int HISTORICAL_DEFAULT_USER_DICTIONARY_FREQUENCY = 250;
    private static final int LATINIME_DEFAULT_USER_DICTIONARY_FREQUENCY = 160;
    // Shortcut frequency is 0~15, with 15 = whitelist. We don't want user dictionary entries
    // to auto-correct, so we set this to the highest frequency that won't, i.e. 14.
    private static final int USER_DICT_SHORTCUT_FREQUENCY = 14;

    public static final String NAME = "userunigram";

    final private boolean mAlsoUseMoreRestrictiveLocales;

    protected UserBinaryDictionary(Context context, Locale locale, boolean alsoUseMoreRestrictiveLocales, File dictFile, String name) {
        super(context, getDictName(name, locale, dictFile), locale, TYPE_USER, dictFile);
        mAlsoUseMoreRestrictiveLocales = alsoUseMoreRestrictiveLocales;

        reloadDictionaryIfRequired();
    }

    public static UserBinaryDictionary getDictionary(Context context, Locale locale, File dictFile, String dictNamePrefix) {
        return new UserBinaryDictionary(context, locale, true, dictFile, dictNamePrefix + NAME);
    }

    @Override
    public void loadInitialContentsLocked() {
        try {
            for (ImportedUserDictionaryStore.Entry entry : ImportedUserDictionaryStore.getInstance(mContext)
                    .getEntries(mLocale, mAlsoUseMoreRestrictiveLocales)) {
                addEntryLocked(entry.word, entry.shortcut, entry.frequency);
            }
            var requestAndArgs = createPersonalDictionaryRequest(mLocale, mAlsoUseMoreRestrictiveLocales);
            if (DebugFlags.DEBUG_ENABLED)
                Log.d(TAG, "checking shared User Dictionary consent and locales " + Arrays.asList(requestAndArgs.component2()));
            for (ImportedUserDictionaryStore.Entry entry : SharedUserDictionaryAccess.readForDictionary(
                    mContext, requestAndArgs.component1(), requestAndArgs.component2())) {
                addEntryLocked(entry.word, entry.shortcut, entry.frequency);
            }
        } catch (Exception e) {
            Log.i(TAG, "error adding app-owned/shared words to personal dictionary", e);
        }
    }

    private void addEntryLocked(String word, String shortcut, int frequency) {
        if (word == null || word.length() > MAX_WORD_LENGTH) return;
        int adjustedFrequency = scaleFrequencyFromDefaultToLatinIme(frequency);
        runGCIfRequiredLocked(true);
        addUnigramLocked(word, adjustedFrequency, null, 0, false, false, BinaryDictionary.NOT_A_VALID_TIMESTAMP);
        if (shortcut != null && !shortcut.isEmpty() && shortcut.length() <= MAX_WORD_LENGTH) {
            runGCIfRequiredLocked(true);
            addUnigramLocked(shortcut, adjustedFrequency, word, USER_DICT_SHORTCUT_FREQUENCY, true, false, BinaryDictionary.NOT_A_VALID_TIMESTAMP);
        }
    }

    private static int scaleFrequencyFromDefaultToLatinIme(int defaultFrequency) {
        // The default frequency for the user dictionary is 250 for historical reasons.
        // Latin IME considers a good value for the default user dictionary frequency
        // is about 160 considering the scale we use. So we are scaling down the values.
        if (defaultFrequency > Integer.MAX_VALUE / LATINIME_DEFAULT_USER_DICTIONARY_FREQUENCY) {
            return (defaultFrequency / HISTORICAL_DEFAULT_USER_DICTIONARY_FREQUENCY)
                    * LATINIME_DEFAULT_USER_DICTIONARY_FREQUENCY;
        }
        return (defaultFrequency * LATINIME_DEFAULT_USER_DICTIONARY_FREQUENCY)
                / HISTORICAL_DEFAULT_USER_DICTIONARY_FREQUENCY;
    }

    private void addWordsLocked(Cursor cursor) {
        if (cursor == null) return;
        if (cursor.moveToFirst()) {
            int indexWord = cursor.getColumnIndex(Words.WORD);
            int indexShortcut = cursor.getColumnIndex(Words.SHORTCUT);
            int indexFrequency = cursor.getColumnIndex(Words.FREQUENCY);
            while (!cursor.isAfterLast()) {
                String word = cursor.getString(indexWord);
                String shortcut = cursor.getString(indexShortcut);
                int frequency = cursor.getInt(indexFrequency);
                int adjustedFrequency = scaleFrequencyFromDefaultToLatinIme(frequency);
                // Safeguard against adding really long words.
                if (word.length() <= MAX_WORD_LENGTH) {
                    runGCIfRequiredLocked(true);
                    addUnigramLocked(word, adjustedFrequency, null, 0,
                        false, false, BinaryDictionary.NOT_A_VALID_TIMESTAMP);
                    if (null != shortcut && shortcut.length() <= MAX_WORD_LENGTH) {
                        runGCIfRequiredLocked(true);
                        addUnigramLocked(shortcut, adjustedFrequency, word, USER_DICT_SHORTCUT_FREQUENCY,
                            true, false, BinaryDictionary.NOT_A_VALID_TIMESTAMP);
                    }
                }
                cursor.moveToNext();
            }
        }
    }
}
