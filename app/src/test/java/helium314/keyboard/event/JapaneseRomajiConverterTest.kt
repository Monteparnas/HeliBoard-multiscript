package helium314.keyboard.event

import org.junit.Assert.assertEquals
import org.junit.Test

class JapaneseRomajiConverterTest {
    @Test
    fun convertsBasicKanaAndDigraphs() {
        assertEquals("かな", JapaneseRomajiConverter.convert("kana", true))
        assertEquals("きょう", JapaneseRomajiConverter.convert("kyou", true))
        assertEquals("しんぶん", JapaneseRomajiConverter.convert("shinbun", true))
        assertEquals("がっこう", JapaneseRomajiConverter.convert("gakkou", true))
        assertEquals("にゃ", JapaneseRomajiConverter.convert("nya", true))
    }

    @Test
    fun handlesNasalAndPendingInput() {
        assertEquals("ん", JapaneseRomajiConverter.convert("n", true))
        assertEquals("ん", JapaneseRomajiConverter.convert("nn", true))
        assertEquals("んや", JapaneseRomajiConverter.convert("n'ya", true))
        assertEquals("k", JapaneseRomajiConverter.convert("k", false))
        assertEquals("な", JapaneseRomajiConverter.convert("na", false))
    }

    @Test
    fun supportsSmallKanaAndForeignVSound() {
        assertEquals("ぁぃぅぇぉ", JapaneseRomajiConverter.convert("x a x i x u x e x o".replace(" ", ""), true))
        assertEquals("ゔ", JapaneseRomajiConverter.convert("vu", true))
    }
}
