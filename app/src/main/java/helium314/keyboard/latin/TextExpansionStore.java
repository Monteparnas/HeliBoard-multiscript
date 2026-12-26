/*
 * SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only
 */
package helium314.keyboard.latin;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.UserManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * App-local, offline storage for deterministic text expansions.
 *
 * Triggers are exact, case-sensitive tokens. Expansion is performed only when
 * the input engine commits the completed token at a word boundary.
 */
public final class TextExpansionStore {
    private static final String PREFS_NAME = "multiscript_text_expansions";
    private static final String KEY_ENTRIES = "entries";
    private static final String KEY_SUGGESTION_MODE = "suggestion_mode";

    private TextExpansionStore() {}

    public static final class Entry {
        public final String trigger;
        public final String replacement;

        public Entry(String trigger, String replacement) {
            this.trigger = trigger;
            this.replacement = replacement;
        }
    }

    private static SharedPreferences preferences(Context context) {
        Context storageContext = context.getApplicationContext();
        // The app defaults to device-protected storage for Direct Boot. Do not
        // expose expansion lookup or editing until the user has unlocked the device.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            UserManager userManager = (UserManager) storageContext.getSystemService(Context.USER_SERVICE);
            if (userManager != null && !userManager.isUserUnlocked()) return null;
        }
        return storageContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Suggestions are the default so a trigger is never silently replaced. */
    public static synchronized boolean isSuggestionMode(Context context) {
        SharedPreferences prefs = preferences(context);
        return prefs == null || prefs.getBoolean(KEY_SUGGESTION_MODE, true);
    }

    public static synchronized void setSuggestionMode(Context context, boolean enabled) {
        SharedPreferences prefs = preferences(context);
        if (prefs == null) throw new IllegalStateException("Text expansions are available after the device is unlocked");
        prefs.edit().putBoolean(KEY_SUGGESTION_MODE, enabled).apply();
    }

    public static synchronized List<Entry> getAll(Context context) {
        if (preferences(context) == null) return new ArrayList<>();
        JSONArray array = readArray(context);
        List<Entry> result = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) continue;
            String trigger = item.optString("trigger", "");
            String replacement = item.optString("output", item.optString("replacement", ""));
            if (isValid(trigger, replacement)) result.add(new Entry(trigger, replacement));
        }
        Collections.sort(result, (left, right) -> left.trigger.compareToIgnoreCase(right.trigger));
        return result;
    }

    public static synchronized String findExpansion(Context context, String trigger) {
        if (trigger == null || trigger.isEmpty()) return null;
        for (Entry entry : getAll(context)) {
            if (entry.trigger.equals(trigger)) return entry.replacement;
        }
        return null;
    }

    public static synchronized void put(Context context, String trigger, String replacement) {
        String normalizedTrigger = trigger == null ? "" : trigger.trim();
        String normalizedReplacement = replacement == null ? "" : replacement;
        if (!isValid(normalizedTrigger, normalizedReplacement)) {
            throw new IllegalArgumentException("Trigger must be a non-empty single token and replacement must not be empty");
        }
        SharedPreferences prefs = preferences(context);
        if (prefs == null) throw new IllegalStateException("Text expansions are available after the device is unlocked");
        JSONArray updated = new JSONArray();
        JSONArray current = readArray(context);
        boolean replaced = false;
        for (int i = 0; i < current.length(); i++) {
            JSONObject item = current.optJSONObject(i);
            if (item == null) continue;
            String existing = item.optString("trigger", "");
            if (existing.equals(normalizedTrigger)) {
                if (!replaced) {
                    updated.put(toJson(normalizedTrigger, normalizedReplacement));
                    replaced = true;
                }
            } else {
                updated.put(item);
            }
        }
        if (!replaced) updated.put(toJson(normalizedTrigger, normalizedReplacement));
        prefs.edit().putString(KEY_ENTRIES, updated.toString()).apply();
    }

    public static synchronized boolean remove(Context context, String trigger) {
        SharedPreferences prefs = preferences(context);
        if (prefs == null) return false;
        JSONArray current = readArray(context);
        JSONArray updated = new JSONArray();
        boolean removed = false;
        for (int i = 0; i < current.length(); i++) {
            JSONObject item = current.optJSONObject(i);
            if (item == null) continue;
            if (item.optString("trigger", "").equals(trigger)) {
                removed = true;
            } else {
                updated.put(item);
            }
        }
        if (removed) prefs.edit().putString(KEY_ENTRIES, updated.toString()).apply();
        return removed;
    }

    public static synchronized String exportJson(Context context) {
        JSONArray array = new JSONArray();
        for (Entry entry : getAll(context)) array.put(toJson(entry.trigger, entry.replacement));
        try {
            return array.toString(2);
        } catch (JSONException ignored) {
            return array.toString();
        }
    }

    /** Imports entries. If replaceExisting is false, imported triggers overwrite matching local triggers. */
    public static synchronized int importJson(Context context, String json, boolean replaceExisting) throws JSONException {
        SharedPreferences prefs = preferences(context);
        if (prefs == null) throw new IllegalStateException("Text expansions are available after the device is unlocked");
        JSONArray incoming = new JSONArray(json);
        JSONArray merged = replaceExisting ? new JSONArray() : readArray(context);
        int imported = 0;
        for (int i = 0; i < incoming.length(); i++) {
            JSONObject item = incoming.optJSONObject(i);
            if (item == null) continue;
            String trigger = item.optString("trigger", "").trim();
            String replacement = item.optString("output", item.optString("replacement", ""));
            if (!isValid(trigger, replacement)) continue;
            if (!replaceExisting) {
                JSONArray filtered = new JSONArray();
                for (int j = 0; j < merged.length(); j++) {
                    JSONObject old = merged.optJSONObject(j);
                    if (old != null && !old.optString("trigger", "").equals(trigger)) filtered.put(old);
                }
                merged = filtered;
            }
            merged.put(toJson(trigger, replacement));
            imported++;
        }
        prefs.edit().putString(KEY_ENTRIES, merged.toString()).apply();
        return imported;
    }

    private static JSONArray readArray(Context context) {
        SharedPreferences prefs = preferences(context);
        if (prefs == null) return new JSONArray();
        String raw = prefs.getString(KEY_ENTRIES, "[]");
        try {
            return new JSONArray(raw);
        } catch (JSONException ignored) {
            return new JSONArray();
        }
    }

    private static JSONObject toJson(String trigger, String replacement) {
        JSONObject item = new JSONObject();
        try {
            item.put("trigger", trigger);
            item.put("output", replacement);
        } catch (JSONException ignored) {
            // Both values are strings; JSONObject.put should not fail here.
        }
        return item;
    }

    private static boolean isValid(String trigger, String replacement) {
        return trigger != null && !trigger.isEmpty()
                && !trigger.matches(".*\\s+.*")
                && replacement != null && !replacement.isEmpty();
    }
}
