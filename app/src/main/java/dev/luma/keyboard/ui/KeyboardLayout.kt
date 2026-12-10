package dev.luma.keyboard.ui

import dev.luma.keyboard.engine.EditorPolicy
import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.settings.KeyboardPreferences
import dev.luma.keyboard.settings.KeyboardLayoutStyle

enum class LayoutMode { LETTERS, NUMBERS, SYMBOLS, NUMBER_PAD, EMOJI }
data class KeySpec(val value: String, val weight: Float = 1f, val label: String = value, val longPressAction: String? = null)
object KeyboardLayout {
    fun usesCompactRows(policy: EditorPolicy, prefs: KeyboardPreferences, emojiSearch: Boolean = false): Boolean =
        prefs.options.layoutStyle == KeyboardLayoutStyle.LABAN && usesStandardTextRows(policy, emojiSearch)

    private fun usesStandardTextRows(policy: EditorPolicy, emojiSearch: Boolean): Boolean =
        !emojiSearch && !policy.password && !policy.numeric && !policy.email && !policy.url

    fun rows(mode: LayoutMode, policy: EditorPolicy,language: InputLanguage=InputLanguage.TELEX,prefs: KeyboardPreferences=KeyboardPreferences(), emojiSearch: Boolean = false): List<List<KeySpec>> {
        fun letters(s: String) = s.map { KeySpec(it.toString()) }
        val alphabet=(if(policy.email || policy.url || policy.password) InputLanguage.ENGLISH else language).letterRows
        val o=prefs.options
        val compact = usesCompactRows(policy, prefs, emojiSearch)
        val androidRows0 = o.layoutStyle == KeyboardLayoutStyle.GBOARD
        val androidRows = o.layoutStyle == KeyboardLayoutStyle.GBOARD && usesStandardTextRows(policy, emojiSearch)
        val mergeCommaAndEmoji = o.commaKey && o.emojiKey && o.mergeEmojiComma && !emojiSearch
        val commaHold = if (mergeCommaAndEmoji) "EMOJI" else null
        // Gboard keeps "?123" in the fields that fall back to the standard rows (password, email, web, emoji search).
        val modeLabel = if (o.layoutStyle == KeyboardLayoutStyle.GBOARD) "?123" else "123"
        val bottom = if(androidRows) buildList {
            // Gboard style: emoji hides on long-press of comma (merged) or gets its own key beside it (split).
            val splitEmoji = o.emojiKey && !o.mergeEmojiComma && !emojiSearch
            add(KeySpec("MODE", 1.5f, modeLabel))
            add(KeySpec(",", 1f, longPressAction = if (o.emojiKey && o.mergeEmojiComma) "EMOJI" else null))
            if (splitEmoji) add(KeySpec("EMOJI", 1f, "Emoji"))
            add(KeySpec("SPACE", if (splitEmoji) 3.9f else 4.9f, "space"))
            add(KeySpec(".", 1f))
            add(KeySpec("RETURN", 1.6f, policy.actionLabel))
        } else if(compact) listOf(
            KeySpec("MODE", 1.5f, "123", longPressAction = if (o.emojiKey) "SETTINGS" else null),
            KeySpec(",", longPressAction = commaHold),
            KeySpec("SPACE", 4.75f, "space"),
            KeySpec("."),
            KeySpec("RETURN", 1.75f, policy.actionLabel, longPressAction = if (o.emojiKey && !mergeCommaAndEmoji) "EMOJI" else null)
        ) else if(policy.password) listOf(KeySpec("MODE",1.5f,modeLabel),KeySpec("SPACE",6f,"space"),KeySpec("RETURN",2.5f,policy.actionLabel)) else buildList {
            add(KeySpec("MODE",1.25f,modeLabel))
            val emojiWeight = if (o.emojiKey && !mergeCommaAndEmoji) 1.25f else 0f
            val commaWeight = if (mergeCommaAndEmoji) 1.25f else if (o.commaKey) .8f else 0f
            val periodWeight = if (o.periodKey) .8f else 0f
            if (emojiWeight > 0f) add(KeySpec("EMOJI", emojiWeight, "Emoji"))
            if (commaWeight > 0f) add(KeySpec(",", commaWeight, longPressAction = commaHold))
            add(KeySpec("SPACE", 6.25f - emojiWeight - commaWeight - periodWeight, "space"))
            if(o.periodKey)add(KeySpec(".",.8f))
            add(KeySpec("RETURN",2.5f,policy.actionLabel))
        }
        fun rowWithEdgeKeys(leading: String, center: List<KeySpec>, label: String = leading): List<KeySpec> {
            val edgeWeight = if (androidRows) 1.5f else if (compact) 1.3f else 1.25f
            val gap = if (androidRows) emptyList()
                else if (compact) listOf(KeySpec("EMPTY", .2f))
                else if (leading == "SHIFT") listOf(KeySpec("EMPTY", .25f)) else emptyList()
            return listOf(KeySpec(leading, edgeWeight, label)) + gap + center + gap + KeySpec("DELETE", edgeWeight)
        }
        fun symbolRow(label: String) = rowWithEdgeKeys(
            "SYMBOLS",
            letters(".,?!'").map { it.copy(weight = if (compact) 1.4f else 1.5f) },
            label
        )
        return when(mode) {
            LayoutMode.LETTERS -> (if(numberRow(policy,prefs))listOf(letters("1234567890"))else emptyList()) + listOf(letters(alphabet[0]), letters(alphabet[1]), rowWithEdgeKeys("SHIFT", letters(alphabet[2])),
                // Like Gboard/AOSP LatinIME: "/" for web addresses, "@" for email; hold "." for domain endings.
                if((policy.email || policy.url) && androidRows0) buildList {
                    // Gboard: "/" or "@" hugs the left of space; "." and ".com" sit together on the right.
                    add(KeySpec("MODE",1.5f,modeLabel))
                    add(KeySpec(if(policy.url) "/" else "@"))
                    add(KeySpec("SPACE",if(policy.url) 3.6f else 4.9f,"space"))
                    add(KeySpec("."))
                    if(policy.url) add(KeySpec(".com",1.3f))
                    add(KeySpec("RETURN",1.6f,policy.actionLabel))
                } else if(policy.email || policy.url) listOf(KeySpec("MODE",1.2f,modeLabel),KeySpec(if(policy.url) "/" else "@"),KeySpec("."),KeySpec("SPACE",4f,"space"),KeySpec("RETURN",2.5f,policy.actionLabel)) else bottom)
            LayoutMode.NUMBERS -> listOf(letters("1234567890"), letters("-/:;()₫&@\""), symbolRow("#+="), bottom.map { if(it.value=="MODE") it.copy(label="ABC") else it })
            LayoutMode.SYMBOLS -> listOf(letters("[]{}#%^*+="), letters("_\\|~<>€£¥•"),symbolRow("123"),bottom.map { if(it.value=="MODE") it.copy(label="ABC") else it })
            LayoutMode.NUMBER_PAD -> listOf(letters("123"),letters("456"),letters("789"),listOf(
                KeySpec(if(policy.phone) "+" else if(policy.decimal) "." else if(policy.signed) "-" else "EMPTY"),KeySpec("0"),KeySpec("DELETE")),
                if(policy.phone) listOf(KeySpec("*"),KeySpec("#"),KeySpec("RETURN",label=policy.actionLabel)) else if(policy.signed && policy.decimal) listOf(KeySpec("-"),KeySpec("RETURN",2f,policy.actionLabel)) else listOf(KeySpec("RETURN",label=policy.actionLabel)))
            LayoutMode.EMOJI -> emptyList()
        }
    }
    /** Offered when holding "." in web address and email fields; the first one is typed on a plain release. */
    val DOMAIN_ENDINGS = listOf(".com", ".vn", ".com.vn", ".net", ".org", ".edu")
    fun numberRow(policy: EditorPolicy,prefs: KeyboardPreferences)=if(policy.password)prefs.options.passwordNumberRow else prefs.options.numberRow
    fun symbolFor(key: String): String? {
        val chars="qwertyuiopasdfghjklzxcvbnm"
        val symbols=listOf("1","2","3","4","5","6","7","8","9","0","@","#","$","%","&","*","-","+","=","_","/",":",";","!","?",".")
        return chars.indexOf(key.lowercase()).takeIf { it>=0 }?.let { symbols[it] }
    }
    fun alternativeCharacters(key: String): List<String> = when(key.lowercase()) {
        "a" -> listOf("a","à","á","ả","ã","ạ","ă","â","ä","å","ą")
        "e" -> listOf("e","è","é","ẻ","ẽ","ẹ","ê","ë","ę")
        "i" -> listOf("i","ì","í","ỉ","ĩ","ị")
        "o" -> listOf("o","ò","ó","ỏ","õ","ọ","ô","ơ","ö","ø")
        "u" -> listOf("u","ù","ú","ủ","ũ","ụ","ư","ü")
        "y" -> listOf("y","ỳ","ý","ỷ","ỹ","ỵ")
        "d" -> listOf("d","đ")
        "n" -> listOf("n","ñ","ń")
        "c" -> listOf("c","ç","ć","č")
        "s" -> listOf("s","ß","ś","š")
        "l" -> listOf("l","ł")
        "z" -> listOf("z","ź","ż","ž")
        "е" -> listOf("е","ё")
        "и" -> listOf("и","й")
        "і" -> listOf("і","ї")
        "." -> listOf(".","…")
        "-" -> listOf("-","–","—")
        "₫" -> listOf("₫","$","€","£","¥")
        else -> emptyList()
    }
}
