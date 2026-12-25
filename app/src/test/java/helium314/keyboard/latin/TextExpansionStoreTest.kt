package helium314.keyboard.latin

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TextExpansionStoreTest {
    private lateinit var context: Context
    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("multiscript_text_expansions", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun startsWithNoBuiltInExpansions() {
        assertTrue(TextExpansionStore.getAll(context).isEmpty())
    }

    @Test
    fun exactTriggerLookupIsCaseSensitive() {
        TextExpansionStore.put(context, "memail", "person@example.test")
        assertEquals("person@example.test", TextExpansionStore.findExpansion(context, "memail"))
        assertNull(TextExpansionStore.findExpansion(context, "MEmail"))
        assertNull(TextExpansionStore.findExpansion(context, "memailx"))
    }

    @Test
    fun puttingSameTriggerReplacesExistingEntry() {
        TextExpansionStore.put(context, "addr", "First address")
        TextExpansionStore.put(context, "addr", "Second address")
        assertEquals("Second address", TextExpansionStore.findExpansion(context, "addr"))
        assertEquals(1, TextExpansionStore.getAll(context).size)
    }

    @Test
    fun rejectsEmptyOrMultiTokenTriggersAndEmptyReplacements() {
        assertThrows(IllegalArgumentException::class.java) {
            TextExpansionStore.put(context, "", "replacement")
        }
        assertThrows(IllegalArgumentException::class.java) {
            TextExpansionStore.put(context, "two words", "replacement")
        }
        assertThrows(IllegalArgumentException::class.java) {
            TextExpansionStore.put(context, "trigger", "")
        }
    }

    @Test
    fun removeDeletesOnlyMatchingTrigger() {
        TextExpansionStore.put(context, "one", "1")
        TextExpansionStore.put(context, "two", "2")
        assertTrue(TextExpansionStore.remove(context, "one"))
        assertFalse(TextExpansionStore.remove(context, "missing"))
        assertNull(TextExpansionStore.findExpansion(context, "one"))
        assertEquals("2", TextExpansionStore.findExpansion(context, "two"))
    }

    @Test
    fun exportAndImportRoundTrip() {
        TextExpansionStore.put(context, "memail", "person@example.test")
        val exported = TextExpansionStore.exportJson(context)
        assertTrue(exported.contains("\\\"output\\\""))
        assertFalse(exported.contains("\\\"replacement\\\""))
        context.getSharedPreferences("multiscript_text_expansions", Context.MODE_PRIVATE)
            .edit().clear().commit()
        assertEquals(1, TextExpansionStore.importJson(context, exported, true))
        assertEquals("person@example.test", TextExpansionStore.findExpansion(context, "memail"))
    }
}
