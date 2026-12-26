package helium314.keyboard.latin.dictionary

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale
import java.io.File

@RunWith(RobolectricTestRunner::class)
class ImportedUserDictionaryStoreTest {
    private lateinit var context: Context
    private lateinit var store: ImportedUserDictionaryStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        store = ImportedUserDictionaryStore.getInstance(context)
        store.clearImportedEntries()
        context.getSharedPreferences("multiscript_shared_user_dictionary", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun importedEntriesAreDurableAndLocaleFiltered() {
        store.importEntries(listOf(
            ImportedUserDictionaryStore.Entry("en_US", "color", "clr", 180, 1L),
            ImportedUserDictionaryStore.Entry("", "global", "", 160, 1L),
            ImportedUserDictionaryStore.Entry("pt_BR", "cor", "", 170, 1L)
        ))
        val english = store.getEntries(Locale.US, false)
        assertEquals(setOf("color", "global"), english.map { it.word }.toSet())
        assertEquals(3, store.entryCount)
    }

    @Test
    fun repeatedImportUpsertsExactKeys() {
        store.importEntries(listOf(ImportedUserDictionaryStore.Entry("en_US", "color", "clr", 150, 1L)))
        store.importEntries(listOf(ImportedUserDictionaryStore.Entry("en_US", "color", "clr", 220, 2L)))
        val entries = store.getEntries(Locale.US, false)
        assertEquals(1, entries.size)
        assertEquals(220, entries.single().frequency)
    }

    @Test
    fun consentStartsUnsetAndRequiresExplicitChoice() {
        assertEquals(SharedUserDictionaryAccess.ConsentState.UNSET,
            SharedUserDictionaryAccess.getConsentState(context))
        assertFalse(SharedUserDictionaryAccess.isSharingEnabled(context))
        SharedUserDictionaryAccess.setConsentState(context, SharedUserDictionaryAccess.ConsentState.DISABLED)
        assertEquals(SharedUserDictionaryAccess.ConsentState.DISABLED,
            SharedUserDictionaryAccess.getConsentState(context))
        SharedUserDictionaryAccess.setConsentState(context, SharedUserDictionaryAccess.ConsentState.ENABLED)
        assertTrue(SharedUserDictionaryAccess.isSharingEnabled(context))
    }

    @Test
    fun cacheInvalidationMarkerPersistsPerLocaleDictionary() {
        val dictionaryDirectory = File(context.filesDir, "userunigram_en_US.dict")
        dictionaryDirectory.mkdirs()
        ExpandableDictionaryUtils.setNeedsUpdate(context, UserBinaryDictionary.NAME)
        assertTrue(File(context.filesDir, "userunigram_en_US.needs_update").exists())
        dictionaryDirectory.deleteRecursively()
        File(context.filesDir, "userunigram_en_US.needs_update").delete()
    }

    @Test
    fun disabledConsentPreventsDictionaryProviderReads() {
        SharedUserDictionaryAccess.setConsentState(context, SharedUserDictionaryAccess.ConsentState.DISABLED)
        assertTrue(SharedUserDictionaryAccess.readForDictionary(context, null, null).isEmpty())
    }
}
