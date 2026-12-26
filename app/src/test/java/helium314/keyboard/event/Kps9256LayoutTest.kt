package helium314.keyboard.event

import android.content.Context
import android.view.KeyEvent
import androidx.test.core.app.ApplicationProvider
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Kps9256LayoutTest {
    @Test
    fun hardwareKeyDecoderMatchesKps9256Standard() {
        val expected = mapOf(
            KeyEvent.KEYCODE_Q to (0x3142 to 0x3143),
            KeyEvent.KEYCODE_W to (0x3141 to 0x3141),
            KeyEvent.KEYCODE_E to (0x3137 to 0x3138),
            KeyEvent.KEYCODE_R to (0x3139 to 0x3139),
            KeyEvent.KEYCODE_T to (0x314e to 0x314e),
            KeyEvent.KEYCODE_Y to (0x3155 to 0x3155),
            KeyEvent.KEYCODE_U to (0x315c to 0x315c),
            KeyEvent.KEYCODE_I to (0x3153 to 0x3153),
            KeyEvent.KEYCODE_O to (0x3150 to 0x3152),
            KeyEvent.KEYCODE_P to (0x3154 to 0x3156),
            KeyEvent.KEYCODE_A to (0x3148 to 0x3149),
            KeyEvent.KEYCODE_S to (0x3131 to 0x3132),
            KeyEvent.KEYCODE_D to (0x3147 to 0x3147),
            KeyEvent.KEYCODE_F to (0x3134 to 0x3134),
            KeyEvent.KEYCODE_G to (0x3145 to 0x3146),
            KeyEvent.KEYCODE_H to (0x3157 to 0x3157),
            KeyEvent.KEYCODE_J to (0x314f to 0x314f),
            KeyEvent.KEYCODE_K to (0x3163 to 0x3163),
            KeyEvent.KEYCODE_L to (0x3161 to 0x3161),
            KeyEvent.KEYCODE_Z to (0x314b to 0x314b),
            KeyEvent.KEYCODE_X to (0x314c to 0x314c),
            KeyEvent.KEYCODE_C to (0x314a to 0x314a),
            KeyEvent.KEYCODE_V to (0x314d to 0x314d),
            KeyEvent.KEYCODE_B to (0x3160 to 0x3160),
            KeyEvent.KEYCODE_N to (0x315b to 0x315b),
            KeyEvent.KEYCODE_M to (0x3151 to 0x3151)
        )
        assertEquals(expected, HangulEventDecoder.LAYOUT_KPS_9256)
    }

    @Test
    fun kps9256SequenceUsesExistingHangulCombinerCorrectly() {
        // KPS 9256 key sequence dPfkrshq produces 예닐곱.
        val compatibilityJamo = listOf(0x3147, 0x3156, 0x3134, 0x3163, 0x3139, 0x3131, 0x3157, 0x3142)
        val combiner = HangulCombiner()
        compatibilityJamo.forEach { codePoint ->
            val event = Event.createSoftwareKeypressEvent(
                codePoint, Event.NOT_A_KEY_CODE, 0, 0, 0, false
            )
            combiner.processEvent(null, event)
        }
        assertEquals("예닐곱", combiner.combiningStateFeedback.toString())
    }

    @Test
    fun softwareLayoutJsonMatchesHardwareDecoderForEveryLetterAndShiftState() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val json = context.assets.open("layouts/main/korean_kps_9256.json")
            .bufferedReader().use { it.readText() }
        val rows = JSONArray(json)
        val expectedRows = listOf(
            listOf(0x3142 to 0x3143, 0x3141 to 0x3141, 0x3137 to 0x3138, 0x3139 to 0x3139,
                0x314e to 0x314e, 0x3155 to 0x3155, 0x315c to 0x315c, 0x3153 to 0x3153,
                0x3150 to 0x3152, 0x3154 to 0x3156),
            listOf(0x3148 to 0x3149, 0x3131 to 0x3132, 0x3147 to 0x3147, 0x3134 to 0x3134,
                0x3145 to 0x3146, 0x3157 to 0x3157, 0x314f to 0x314f, 0x3163 to 0x3163,
                0x3161 to 0x3161),
            listOf(0x314b to 0x314b, 0x314c to 0x314c, 0x314a to 0x314a, 0x314d to 0x314d,
                0x3160 to 0x3160, 0x315b to 0x315b, 0x3151 to 0x3151)
        )
        assertEquals(expectedRows.size, rows.length())
        for (rowIndex in expectedRows.indices) {
            val row = rows.getJSONArray(rowIndex)
            assertEquals(expectedRows[rowIndex].size, row.length())
            for (keyIndex in expectedRows[rowIndex].indices) {
                val key = row.getJSONObject(keyIndex)
                val defaultLabel: String
                val shiftedLabel: String
                if (key.has("$")) {
                    defaultLabel = key.getJSONObject("default").getString("label")
                    shiftedLabel = key.getJSONObject("manualOrLocked").getString("label")
                } else {
                    defaultLabel = key.getString("label")
                    shiftedLabel = defaultLabel
                }
                assertEquals(expectedRows[rowIndex][keyIndex],
                    defaultLabel.codePointAt(0) to shiftedLabel.codePointAt(0))
            }
        }
    }
}
