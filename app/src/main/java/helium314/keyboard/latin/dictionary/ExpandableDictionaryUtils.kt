// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.dictionary

import android.content.Context
import helium314.keyboard.latin.define.DebugFlags
import helium314.keyboard.latin.dictionary.contacts.ContactsBinaryDictionary
import helium314.keyboard.latin.dictionary.history.UserHistoryDictionary
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.Log
import helium314.keyboard.latin.utils.prefs

object ExpandableDictionaryUtils {
    private val upToDateDicts = hashSetOf<String>()

    /** fill with dicts from file system, so we don't recreate on app start (misses changes that were made while different keyboard were active) */
    fun initUpToDateDicts(context: Context) {
        val files = context.filesDir.listFiles {
            it.isDirectory && it.name.endsWith(".dict") && !it.name.startsWith(UserHistoryDictionary.NAME)
        }!!
        val prefs = context.prefs() // SettingsValues not initialized at this point on app start
        if (!prefs.getBoolean(Settings.PREF_USE_CONTACTS, Defaults.PREF_USE_CONTACTS))
            files.forEach { if (it.name.startsWith(ContactsBinaryDictionary.NAME)) it.deleteRecursively() }
        if (!prefs.getBoolean(Settings.PREF_KEY_USE_PERSONALIZED_DICTS, Defaults.PREF_KEY_USE_PERSONALIZED_DICTS))
            files.forEach { if (it.name.startsWith(UserBinaryDictionary.NAME)) it.deleteRecursively() }
        if (!prefs.getBoolean(Settings.PREF_USE_APPS, Defaults.PREF_USE_APPS))
            files.forEach { if (it.name.startsWith(AppsBinaryDictionary.NAME)) it.deleteRecursively() }
        val pendingDicts = context.filesDir.listFiles { file -> file.isFile && file.name.endsWith(".needs_update") }
            ?.map { it.name.removeSuffix(".needs_update") }.orEmpty()
        upToDateDicts.addAll(files.map { it.nameWithoutExtension }.filterNot { it in pendingDicts })
    }

    @JvmStatic
    fun setHasUpdated(dict: ExpandableBinaryDictionary) {
        if (dict !is UserHistoryDictionary) {
            upToDateDicts.add(dict.dictName)
            java.io.File(dict.mContext.filesDir, "${dict.dictName}.needs_update").delete()
        }
    }

    @JvmStatic
    fun needsUpdate(dict: ExpandableBinaryDictionary) = dict !is UserHistoryDictionary && !upToDateDicts.contains(dict.dictName)

    /** Persist invalidation so a process death before cache rebuild cannot lose the request. */
    fun setNeedsUpdate(context: Context, typeName: String) {
        context.filesDir.listFiles { file ->
            file.isDirectory && file.name.endsWith(".dict") && file.name.startsWith(typeName)
        }?.forEach { dictFile ->
            val marker = java.io.File(context.filesDir, "${dictFile.nameWithoutExtension}.needs_update")
            if (!marker.exists() && !marker.createNewFile())
                throw IllegalStateException("Unable to persist dictionary cache invalidation for ${dictFile.name}")
        }
        setNeedsUpdate(typeName)
    }

    fun setNeedsUpdate(typeName: String) {
        if (DebugFlags.DEBUG_ENABLED)
            Log.d("ExpandableDictionaryUtils", "Dictionary \"$typeName\" needs update")
        upToDateDicts.removeAll { it.startsWith(typeName) }
    }
}
