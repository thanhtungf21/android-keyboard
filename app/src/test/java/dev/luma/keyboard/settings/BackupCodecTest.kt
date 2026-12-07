package dev.luma.keyboard.settings

import org.robolectric.RuntimeEnvironment
import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.engine.PersonalWord
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class BackupCodecTest {
    private val custom = KeyboardPreferences(
        language = InputLanguage.VNI,
        enabledLanguages = listOf(InputLanguage.TELEX, InputLanguage.VNI),
        theme = KeyboardTheme.DARK,
        rowHeight = 60,
        sound = true,
        oneHand = OneHand.LEFT,
        recentEmoji = listOf("😀"),
        options = TypingOptions().copy(layoutStyle = KeyboardLayoutStyle.GBOARD, periodKey = true, soundVolume = 60),
        bottomSpacingDp = 12,
    )
    private val words = listOf(PersonalWord("id-1", "tungnt", "tn", "vi"), PersonalWord("id-2", "keyboard", "", "en"))

    @Test fun roundTripKeepsSettingsAndDictionary() {
        val text = BackupCodec.encode(custom, words, "0.8.0", "2026-12-07T00:00:00Z")
        val back = BackupCodec.decode(text)
        assertEquals(custom.copy(recentEmoji = emptyList()), back.settings)
        assertEquals(listOf("tungnt" to "tn", "keyboard" to ""), back.dictionary.map { it.word to it.shortcut })
        assertEquals("0.8.0", back.appVersion)
    }

    @Test fun fileLeavesOutRecentEmojiIdsAndPrivateData() {
        val root = JSONObject(BackupCodec.encode(custom, words, "0.8.0", "2026-12-07T00:00:00Z"))
        val values = root.getJSONObject("settings").getJSONObject("values")
        assertFalse(values.has("recent"))
        assertFalse(values.has("updateHistorySeenVersion"))
        assertTrue(values.get("options") is JSONObject)
        assertFalse(root.toString().contains("apiKey"))
        assertFalse(root.getJSONObject("personalDictionary").getJSONArray("entries").getJSONObject(0).has("id"))
    }

    @Test fun rejectsForeignBrokenAndNewerFiles() {
        assertError("không phải bản sao lưu hợp lệ") { BackupCodec.decode("not json") }
        assertError("không phải bản sao lưu của bàn phím") { BackupCodec.decode("""{"format":"other","schema":1}""") }
        assertError("phiên bản mới hơn") { BackupCodec.decode("""{"format":"tkeyboard-backup","schema":99}""") }
        assertError("bị hỏng") { BackupCodec.decode("""{"format":"tkeyboard-backup"}""") }
    }

    @Test fun badValuesFallBackToDefaultsAndAreClamped() {
        val back = BackupCodec.decode("""
            {"format":"tkeyboard-backup","schema":1,"settings":{"version":1,"values":{
              "sound":"true","height":999,"theme":"NEON","unknownKey":1,"options":"not an object","haptics":false}}}
        """.trimIndent())
        val settings = back.settings!!
        assertFalse(settings.sound)
        assertEquals(76, settings.rowHeight)
        assertEquals(KeyboardTheme.SYSTEM, settings.theme)
        assertEquals(TypingOptions(), settings.options)
        assertFalse(settings.haptics)
        assertTrue(back.dictionary.isEmpty())
    }

    @Test fun dictionaryEntriesAreCleanedAndDeduplicated() {
        val back = BackupCodec.decode("""
            {"format":"tkeyboard-backup","schema":1,"personalDictionary":{"version":1,"entries":[
              {"word":"  xin chào ","shortcut":"xc","language":"vi"},
              {"word":"xin chào","shortcut":"other","language":"vi"},
              {"word":"   "},
              "bad",
              {"word":"hello"}]}}
        """.trimIndent())
        assertNull(back.settings)
        assertEquals(listOf(Triple("xin chào", "xc", "vi"), Triple("hello", "", "vi")), back.dictionary.map { Triple(it.word, it.shortcut, it.language) })
    }

    @Test fun mergeKeepsExistingWordsAndAddsNewOnes() = runBlocking {
        val dictionary = PersonalDictionary(RuntimeEnvironment.getApplication())
        dictionary.put("tungnt", "old", "vi", id = "keep-me")
        dictionary.put("local only", "", "vi")
        val added = dictionary.merge(listOf(PersonalWord("", "tungnt", "tn", "vi"), PersonalWord("", "keyboard", "", "en")))
        val entries = dictionary.entries.first()
        assertEquals(1, added)
        assertEquals(3, entries.size)
        val kept = entries.single { it.word == "tungnt" }
        assertEquals("keep-me", kept.id)
        assertEquals("tn", kept.shortcut)
        assertTrue(entries.single { it.word == "keyboard" }.id.isNotEmpty())
    }

    private fun assertError(fragment: String, block: () -> Unit) {
        val error = runCatching(block).exceptionOrNull()
        assertTrue("expected BackupFormatException, got $error", error is BackupFormatException)
        assertTrue(error!!.message, error.message!!.contains(fragment))
    }
}
