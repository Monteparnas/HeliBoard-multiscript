package helium314.keyboard.keyboard.internal.keyboard_parser

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.TextKeyData
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class JapaneseSymbolsLayoutTest {
    @Test
    fun japaneseSymbolLayersParseAndExposeEastAsianPunctuationAndSpaces() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val main = context.assets.open("layouts/symbols/symbols_japanese.json")
            .bufferedReader().use { it.readText() }
        val shifted = context.assets.open("layouts/more_symbols/symbols_shifted_japanese.json")
            .bufferedReader().use { it.readText() }

        val mainKeys = LayoutParser.parseJsonString(main).flatten().mapNotNull { it as? TextKeyData }
        val shiftedKeys = LayoutParser.parseJsonString(shifted).flatten().mapNotNull { it as? TextKeyData }

        assertTrue(mainKeys.any { it.code == 0x3000 && it.label == "全" })
        assertTrue(mainKeys.any { it.label == "、" })
        assertTrue(mainKeys.any { it.label == "〒" })
        assertTrue(shiftedKeys.any { it.label == "！" })
        assertTrue(shiftedKeys.any { it.label == "♯" })
    }
}
