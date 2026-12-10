package dev.luma.keyboard

import dev.luma.keyboard.engine.EditorPolicy
import dev.luma.keyboard.settings.KeyboardLayoutStyle
import dev.luma.keyboard.settings.KeyboardPreferences
import dev.luma.keyboard.settings.TypingOptions
import dev.luma.keyboard.ui.*
import org.junit.Assert.*
import org.junit.Test

class KeyboardLayoutTest {
    @Test fun emojiAndCommaShareTheBottomKeyOnlyWhenBothOptionsAreEnabled() {
        for (mode in listOf(LayoutMode.LETTERS, LayoutMode.NUMBERS, LayoutMode.SYMBOLS)) {
            for (compact in listOf(false, true)) {
                for (comma in listOf(false, true)) {
                    for (emoji in listOf(false, true)) {
                        val prefs = KeyboardPreferences(options = TypingOptions(
                            commaKey = comma, emojiKey = emoji, layoutStyle = if (compact) KeyboardLayoutStyle.LABAN else KeyboardLayoutStyle.IOS
                        ))
                        val rows = KeyboardLayout.rows(mode, EditorPolicy(1), prefs = prefs)
                        val bottom = rows.last()
                        val merged = comma && emoji
                        assertEquals(comma || compact, bottom.any { it.value == "," })
                        assertEquals(emoji && !compact && !merged, bottom.any { it.value == "EMOJI" })
                        assertEquals(if (merged) "EMOJI" else null, bottom.find { it.value == "," }?.longPressAction)
                        assertEquals(if (compact && emoji && !merged) "EMOJI" else null, bottom.last().longPressAction)
                        assertTrue(rows.dropLast(1).flatten().none { it.longPressAction == "EMOJI" })
                    }
                }
            }
        }
    }

    @Test fun compactRowsSizeBottomAndEdgeKeysAcrossTextPages() {
        val prefs = KeyboardPreferences(options = TypingOptions(layoutStyle = KeyboardLayoutStyle.LABAN, numberRow = true))
        for (mode in listOf(LayoutMode.LETTERS, LayoutMode.NUMBERS, LayoutMode.SYMBOLS)) {
            val rows = KeyboardLayout.rows(mode, EditorPolicy(1), prefs = prefs)
            val bottom = rows.last()
            assertEquals(listOf("MODE", ",", "SPACE", ".", "RETURN"), bottom.map { it.value })
            assertEquals(listOf(1.5f, 1f, 4.75f, 1f, 1.75f), bottom.map { it.weight })
            assertEquals(if (mode == LayoutMode.LETTERS) "123" else "ABC", bottom.first().label)
            val edgeRow = rows[rows.lastIndex - 1]
            assertEquals(if (mode == LayoutMode.LETTERS) "SHIFT" else "SYMBOLS", edgeRow.first().value)
            assertEquals("DELETE", edgeRow.last().value)
            assertEquals("EMPTY", edgeRow[1].value)
            assertEquals("EMPTY", edgeRow[edgeRow.lastIndex - 1].value)
        }
    }

    @Test fun compactRowsPreserveSpecialEditorAndEmojiSearchLayouts() {
        val prefs = KeyboardPreferences(options = TypingOptions(layoutStyle = KeyboardLayoutStyle.LABAN))
        for (type in listOf(0x81, 0x21, 0x11, 2, 3)) {
            val policy = EditorPolicy(type)
            val mode = if (policy.numeric) LayoutMode.NUMBER_PAD else LayoutMode.LETTERS
            assertEquals(KeyboardLayout.rows(mode, policy), KeyboardLayout.rows(mode, policy, prefs = prefs))
        }
        assertEquals(
            KeyboardLayout.rows(LayoutMode.LETTERS, EditorPolicy(1)),
            KeyboardLayout.rows(LayoutMode.LETTERS, EditorPolicy(1), prefs = prefs, emojiSearch = true)
        )
    }

    @Test fun gboardTextRowsUseWideSpaceAndHoldCommaForEmoji() {
        for (emoji in listOf(false,true)) {
            val prefs=KeyboardPreferences(options=TypingOptions(layoutStyle=KeyboardLayoutStyle.GBOARD,emojiKey=emoji))
            val rows=KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(1),prefs=prefs)
            assertEquals(listOf("MODE", ",", "SPACE", ".", "RETURN"),rows.last().map { it.value })
            assertEquals("?123",rows.last().first().label)
            assertEquals(listOf(1.5f,1f,4.9f,1f,1.6f),rows.last().map { it.weight })
            assertEquals(if(emoji) "EMOJI" else null,rows.last()[1].longPressAction)
            for (type in listOf(0x81,2,3)) { // URL and email rows differ on purpose (see webAddressesGetSlashAndEmailGetsAt)
                val policy=EditorPolicy(type)
                val mode=if(policy.numeric) LayoutMode.NUMBER_PAD else LayoutMode.LETTERS
                // Same rows as iOS, except Gboard keeps its "?123" label.
                val iosRows=KeyboardLayout.rows(mode,policy,prefs=prefs.copy(options=prefs.options.copy(layoutStyle=KeyboardLayoutStyle.IOS)))
                assertEquals(iosRows.map { row -> row.map { if(it.value=="MODE") it.copy(label="?123") else it } },
                    KeyboardLayout.rows(mode,policy,prefs=prefs))
            }
        }
    }

    @Test fun gboardKeepsQuestionMarkModeLabelInEveryLetterLayout() {
        val prefs=KeyboardPreferences(options=TypingOptions(layoutStyle=KeyboardLayoutStyle.GBOARD))
        fun mode(type: Int, emojiSearch: Boolean=false) = KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(type),prefs=prefs,emojiSearch=emojiSearch)
            .last().first { it.value=="MODE" }.label
        for (type in listOf(1,0x81,0x21,0x11)) assertEquals("?123",mode(type))
        assertEquals("?123",mode(1,emojiSearch=true))
        assertEquals("ABC",KeyboardLayout.rows(LayoutMode.NUMBERS,EditorPolicy(0x21),prefs=prefs).last().first().label)
    }

    @Test fun emojiCanBeSplitFromTheCommaKey() {
        val gboard=KeyboardPreferences(options=TypingOptions(layoutStyle=KeyboardLayoutStyle.GBOARD,emojiKey=true,mergeEmojiComma=false))
        val row=KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(1),prefs=gboard).last()
        assertEquals(listOf("MODE", ",", "EMOJI", "SPACE", ".", "RETURN"),row.map { it.value })
        assertEquals(null,row[1].longPressAction)
        assertEquals(10f,row.sumOf { it.weight.toDouble() }.toFloat(),.001f)
        val ios=TypingOptions(layoutStyle=KeyboardLayoutStyle.IOS,emojiKey=true,commaKey=true)
        val merged=KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(1),prefs=KeyboardPreferences(options=ios)).last()
        assertEquals(listOf("MODE", ",", "SPACE", "RETURN"),merged.map { it.value })
        assertEquals("EMOJI",merged[1].longPressAction)
        val split=KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(1),prefs=KeyboardPreferences(options=ios.copy(mergeEmojiComma=false))).last()
        assertEquals(listOf("MODE", "EMOJI", ",", "SPACE", "RETURN"),split.map { it.value })
        assertEquals(null,split[2].longPressAction)
    }

    @Test fun webAddressesGetSlashAndEmailGetsAt() {
        val g=KeyboardPreferences(options=TypingOptions(layoutStyle=KeyboardLayoutStyle.GBOARD))
        assertEquals(listOf("MODE", "/", "SPACE", ".", ".com", "RETURN"),KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(0x11),prefs=g).last().map { it.value })
        assertEquals(listOf("MODE", "@", "SPACE", ".", "RETURN"),KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(0x21),prefs=g).last().map { it.value })
        for (style in KeyboardLayoutStyle.entries - KeyboardLayoutStyle.GBOARD) {
            val prefs=KeyboardPreferences(options=TypingOptions(layoutStyle=style))
            assertEquals(listOf("MODE", "/", ".", "SPACE", "RETURN"),KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(0x11),prefs=prefs).last().map { it.value })
            for (email in listOf(0x21,0xd1))
                assertEquals(listOf("MODE", "@", ".", "SPACE", "RETURN"),KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(email),prefs=prefs).last().map { it.value })
        }
        assertEquals(".com",KeyboardLayout.DOMAIN_ENDINGS.first())
    }

    @Test fun allNormalLayoutsContainDeleteSpaceReturnAndSwitch() {
        for(mode in listOf(LayoutMode.LETTERS,LayoutMode.NUMBERS,LayoutMode.SYMBOLS)) {
            val keys=KeyboardLayout.rows(mode,EditorPolicy(1)).flatten().map { it.value }
            for(required in listOf("DELETE","SPACE","RETURN","MODE")) assertTrue("$mode $required",required in keys)
        }
    }
    @Test fun passwordAndNumericLayoutsDoNotExposeEmoji() {
        assertFalse(KeyboardLayout.rows(LayoutMode.LETTERS,EditorPolicy(0x81)).flatten().any { it.value=="EMOJI" })
        assertFalse(KeyboardLayout.rows(LayoutMode.NUMBER_PAD,EditorPolicy(2)).flatten().any { it.value=="EMOJI" })
    }
    @Test fun signedDecimalAndPhoneHaveCorrectKeys() {
        assertTrue(KeyboardLayout.rows(LayoutMode.NUMBER_PAD,EditorPolicy(0x2002)).flatten().any { it.value=="." })
        assertTrue(KeyboardLayout.rows(LayoutMode.NUMBER_PAD,EditorPolicy(0x1002)).flatten().any { it.value=="-" })
        assertTrue(KeyboardLayout.rows(LayoutMode.NUMBER_PAD,EditorPolicy(3)).flatten().any { it.value=="#" })
        val both=KeyboardLayout.rows(LayoutMode.NUMBER_PAD,EditorPolicy(0x3002)).flatten().map { it.value }
        assertTrue("." in both);assertTrue("-" in both)
    }
}
