// SPDX-License-Identifier: GPL-3.0-only

package helium314.keyboard.event

import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import java.util.ArrayList
import java.util.Locale

/**
 * Minimal offline romaji-to-hiragana composition.
 *
 * This supplies kana composition only; it intentionally does not claim kanji conversion.
 * The pending Latin sequence remains editable until a separator/functional key commits it.
 */
class JapaneseCombiner : Combiner {
    private val composingText = StringBuilder()

    override fun processEvent(previousEvents: ArrayList<Event>?, event: Event): Event {
        if (event.keyCode == KeyCode.SHIFT) return event

        if (event.keyCode == KeyCode.DELETE) {
            if (composingText.isNotEmpty()) {
                val cp = composingText.codePointBefore(composingText.length)
                composingText.delete(composingText.length - Character.charCount(cp), composingText.length)
                if (composingText.isEmpty()) {
                    reset()
                    return Event.createConsumedEvent(event)
                }
                return Event.createConsumedEvent(event)
            }
            return event
        }

        val codePoint = event.codePoint
        val valid = codePoint != Int.MAX_VALUE && Character.isValidCodePoint(codePoint)
        val isWhitespace = valid && Character.isWhitespace(codePoint)
        // Allow the standard n' disambiguation sequence inside a composing token.
        if (codePoint == '\''.code && composingText.endsWith("n")) {
            composingText.append('\'')
            return Event.createConsumedEvent(event)
        }
        if (event.isFunctionalKeyEvent || isWhitespace || (valid && codePoint < 128 && !Character.isLetter(codePoint))) {
            return commitAndReset(event)
        }
        if (!valid || codePoint >= 128 || !Character.isLetter(codePoint)) return event

        composingText.appendCodePoint(codePoint)
        return Event.createConsumedEvent(event)
    }

    override val combiningStateFeedback: CharSequence
        get() = JapaneseRomajiConverter.convert(composingText.toString(), false)

    override fun reset() {
        composingText.setLength(0)
    }

    private fun commitAndReset(event: Event): Event {
        val converted = JapaneseRomajiConverter.convert(composingText.toString(), true)
        reset()
        return if (converted.isEmpty()) event
        else Event.createSoftwareTextEvent(converted, KeyCode.MULTIPLE_CODE_POINTS, event)
    }
}

/** Deterministic, table-driven Hepburn/Kunrei-friendly kana transliteration. */
internal object JapaneseRomajiConverter {
    private val syllables = mapOf(
        "a" to "あ", "i" to "い", "u" to "う", "e" to "え", "o" to "お",
        "ka" to "か", "ki" to "き", "ku" to "く", "ke" to "け", "ko" to "こ",
        "kya" to "きゃ", "kyu" to "きゅ", "kyo" to "きょ",
        "ga" to "が", "gi" to "ぎ", "gu" to "ぐ", "ge" to "げ", "go" to "ご",
        "gya" to "ぎゃ", "gyu" to "ぎゅ", "gyo" to "ぎょ",
        "sa" to "さ", "shi" to "し", "si" to "し", "su" to "す", "se" to "せ", "so" to "そ",
        "sha" to "しゃ", "shu" to "しゅ", "sho" to "しょ", "sya" to "しゃ", "syu" to "しゅ", "syo" to "しょ",
        "za" to "ざ", "ji" to "じ", "zi" to "じ", "zu" to "ず", "ze" to "ぜ", "zo" to "ぞ",
        "ja" to "じゃ", "ju" to "じゅ", "jo" to "じょ", "jya" to "じゃ", "jyu" to "じゅ", "jyo" to "じょ",
        "ta" to "た", "chi" to "ち", "ti" to "ち", "tsu" to "つ", "tu" to "つ", "te" to "て", "to" to "と",
        "cha" to "ちゃ", "chu" to "ちゅ", "cho" to "ちょ", "tya" to "ちゃ", "tyu" to "ちゅ", "tyo" to "ちょ",
        "da" to "だ", "di" to "ぢ", "du" to "づ", "de" to "で", "do" to "ど",
        "na" to "な", "ni" to "に", "nu" to "ぬ", "ne" to "ね", "no" to "の",
        "nya" to "にゃ", "nyu" to "にゅ", "nyo" to "にょ",
        "ha" to "は", "hi" to "ひ", "fu" to "ふ", "hu" to "ふ", "he" to "へ", "ho" to "ほ",
        "hya" to "ひゃ", "hyu" to "ひゅ", "hyo" to "ひょ",
        "ba" to "ば", "bi" to "び", "bu" to "ぶ", "be" to "べ", "bo" to "ぼ",
        "bya" to "びゃ", "byu" to "びゅ", "byo" to "びょ",
        "pa" to "ぱ", "pi" to "ぴ", "pu" to "ぷ", "pe" to "ぺ", "po" to "ぽ",
        "pya" to "ぴゃ", "pyu" to "ぴゅ", "pyo" to "ぴょ",
        "ma" to "ま", "mi" to "み", "mu" to "む", "me" to "め", "mo" to "も",
        "mya" to "みゃ", "myu" to "みゅ", "myo" to "みょ",
        "ya" to "や", "yu" to "ゆ", "yo" to "よ",
        "ra" to "ら", "ri" to "り", "ru" to "る", "re" to "れ", "ro" to "ろ",
        "rya" to "りゃ", "ryu" to "りゅ", "ryo" to "りょ",
        "wa" to "わ", "wi" to "うぃ", "we" to "うぇ", "wo" to "を",
        "va" to "ゔぁ", "vi" to "ゔぃ", "vu" to "ゔ", "ve" to "ゔぇ", "vo" to "ゔぉ",
        "xa" to "ぁ", "xi" to "ぃ", "xu" to "ぅ", "xe" to "ぇ", "xo" to "ぉ",
        "xya" to "ゃ", "xyu" to "ゅ", "xyo" to "ょ", "xtsu" to "っ", "ltsu" to "っ",
        "la" to "ぁ", "li" to "ぃ", "lu" to "ぅ", "le" to "ぇ", "lo" to "ぉ",
        "lya" to "ゃ", "lyu" to "ゅ", "lyo" to "ょ"
    )
    private val keysByLength = syllables.keys.sortedByDescending { it.length }

    fun convert(input: String, flush: Boolean): String {
        val source = input.lowercase(Locale.ROOT)
        val output = StringBuilder()
        var index = 0
        while (index < source.length) {
            val remaining = source.substring(index)
            if (remaining.startsWith("n'")) {
                output.append("ん")
                index += 2
                continue
            }
            if (flush && remaining == "nn") {
                output.append("ん")
                index += 2
                continue
            }
            if (remaining.startsWith("nn")) {
                output.append("ん")
                index += 1
                continue
            }
            if (remaining[0] == 'n' && remaining.length > 1 && remaining[1] !in "aiueoy") {
                output.append("ん")
                index++
                continue
            }
            if (remaining.length >= 2 && remaining[0] == remaining[1]
                && remaining[0] in "bcdfghjklmpqrstvwxyz" && remaining[0] != 'n') {
                output.append("っ")
                index++
                continue
            }
            val match = keysByLength.firstOrNull { remaining.startsWith(it) }
            if (match != null) {
                output.append(syllables.getValue(match))
                index += match.length
                continue
            }
            val isPendingPrefix = !flush && syllables.keys.any { it.startsWith(remaining) }
            if (isPendingPrefix) {
                output.append(remaining)
                break
            }
            if (flush && remaining == "n") output.append("ん")
            else output.append(remaining[0])
            index++
        }
        return output.toString()
    }
}
