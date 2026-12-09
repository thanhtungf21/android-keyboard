package dev.luma.keyboard

import dev.luma.keyboard.emoji.EmojiRepository
import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.settings.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class SettingsAndEmojiTest {
    @Test fun unsetPreferencesDefaultToTelexAndEnglishWithoutOptionalTools() = runBlocking {
        val prefs = SettingsStore(RuntimeEnvironment.getApplication()).preferences.first()
        assertEquals(InputLanguage.TELEX, prefs.language)
        assertEquals(listOf(InputLanguage.TELEX, InputLanguage.ENGLISH), prefs.enabledLanguages)
        assertFalse(prefs.options.voiceEnabled)
        assertFalse(prefs.options.translationEnabled)
        assertFalse(prefs.options.suggestionStrip)
        assertEquals(KeySoundStyle.SUBTLE, prefs.options.keySoundStyle)
    }

    @Test fun settingsAndEmojiRecentsPersistThroughDatastore() = runBlocking {
        val store=SettingsStore(RuntimeEnvironment.getApplication())
        val expected=KeyboardPreferences(language=InputLanguage.VNI,enabledLanguages=listOf(InputLanguage.TELEX,InputLanguage.VNI,InputLanguage.ENGLISH),theme=KeyboardTheme.DARK,rowHeight=60,keyScale=95,options=TypingOptions(smartTouch=false,layoutStyle=KeyboardLayoutStyle.LABAN,voiceEnabled=true,translationEnabled=true,suggestionStrip=true),sound=true,haptics=false,hapticStrength=60,autoCap=false,doubleSpace=false,preview=false,oneHand=OneHand.LEFT)
        store.save(expected)
        assertEquals(expected,store.preferences.first())
        store.updateTypingOptions { it.copy(keySoundStyle = KeySoundStyle.DEEP) }
        store.updateFeedback(sound = false)
        store.updateTypingOptions { it.copy(soundVolume = 60) }
        assertEquals(expected.copy(sound = false, options = expected.options.copy(
            keySoundStyle = KeySoundStyle.DEEP, soundVolume = 60,
        )), SettingsStore(RuntimeEnvironment.getApplication()).preferences.first())
        store.rememberEmoji("😀");store.rememberEmoji("🇻🇳");store.rememberEmoji("😀")
        assertEquals(listOf("😀","🇻🇳"),store.preferences.first().recentEmoji)
        store.clearRecent();assertTrue(store.preferences.first().recentEmoji.isEmpty())
        store.save(KeyboardPreferences())
    }
    @Test fun bundledEmojiAreUniqueAndSearchWorksOfflineInVietnameseAndEnglish() {
        val repo=EmojiRepository.load(RuntimeEnvironment.getApplication())
        assertEquals(3773,repo.entries.size)
        assertEquals(repo.entries.size,repo.entries.map { it.glyph }.distinct().size)
        assertTrue(repo.search("Việt Nam").any { it.glyph=="🇻🇳" })
        assertTrue(repo.search("Viet Nam").any { it.glyph=="🇻🇳" })
        assertTrue(repo.search("cười").isNotEmpty())
        assertTrue(repo.search("heart").any { it.glyph=="❤️" })
        assertEquals(listOf("🇻🇳"),repo.group(0,listOf("🇻🇳")).map { it.glyph })
    }
    @Test fun extendedOptionsRoundtripAndMalformedOrOutOfRangeValuesAreSafe() {
        val o=TypingOptions(numberRow=true,passwordNumberRow=true,emojiKey=false,languageKey=false,commaKey=true,periodKey=true,font="Serif",systemFontSize=false,fontSize=120,emojiSize=130,suggestionStrip=false,autoSpacePunctuation=true,apostropheReturn=false,longPressSymbols=true,flickSymbols=true,flickThreshold=36,soundVolume=70,longPressDelay=300,capsLock=false,deleteGlideWord=false)
        val enabled = o.copy(restoreInvalidVietnamese = true)
        assertEquals(enabled,OptionsCodec.decode(OptionsCodec.encode(enabled)))
        assertFalse(OptionsCodec.decode("{}").restoreInvalidVietnamese)
        assertTrue(OptionsCodec.decode("{}").keyHints)
        val hidden=o.copy(keyHints=false,mergeEmojiComma=false)
        assertTrue(OptionsCodec.decode("{}").mergeEmojiComma)
        assertEquals(hidden,OptionsCodec.decode(OptionsCodec.encode(hidden)))
        assertFalse(OptionsCodec.decode("{}").systemHaptics)
        val systemHaptics=o.copy(systemHaptics=true)
        assertEquals(systemHaptics,OptionsCodec.decode(OptionsCodec.encode(systemHaptics)))
        assertEquals(TypingOptions(),OptionsCodec.decode("broken"))
        assertEquals(KeyboardLayoutStyle.IOS, OptionsCodec.decode("{\"layoutVersion\":4}").layoutStyle)
        assertEquals(KeySoundStyle.SUBTLE, OptionsCodec.decode("""{"layoutVersion":4}""").keySoundStyle)
        assertEquals(KeySoundStyle.SUBTLE, OptionsCodec.decode("""{"keySoundStyle":"unknown"}""").keySoundStyle)
        for (style in KeySoundStyle.entries) {
            val options = o.copy(keySoundStyle = style)
            assertEquals(options, OptionsCodec.decode(OptionsCodec.encode(options)))
        }
        assertEquals(50,OptionsCodec.decode("{}").soundVolume)
        assertEquals(50,OptionsCodec.decode("""{"soundVolume":25}""").soundVolume)
        assertEquals(25,OptionsCodec.decode("""{"soundVolume":25,"soundCurve":2}""").soundVolume)
        val clamped=OptionsCodec.decode("{\"fontSize\":9999,\"longPressDelay\":-5,\"font\":\"bad\"}")
        assertEquals(140,clamped.fontSize);assertEquals(200,clamped.longPressDelay);assertEquals("Inter",clamped.font)
    }
    @Test fun legacyCompactRowsBecomeLabanAndIosOptionsStaySaved() {
        val legacy=OptionsCodec.decode("""{"layoutVersion":4,"compactRows":true,"ios26Style":false,"glassBackground":true}""")
        assertEquals(KeyboardLayoutStyle.LABAN,legacy.layoutStyle)
        assertFalse(legacy.usesGlass)
        val ios=legacy.copy(layoutStyle=KeyboardLayoutStyle.IOS)
        assertFalse(ios.roundedIos)
        assertTrue(ios.usesGlass)
        for(style in KeyboardLayoutStyle.entries) {
            val options=legacy.copy(layoutStyle=style)
            assertEquals(options,OptionsCodec.decode(OptionsCodec.encode(options)))
        }
    }
    @Test fun personalDictionarySupportsCreateUpdateDeleteAndLanguageScope() = runBlocking {
        val d=PersonalDictionary(RuntimeEnvironment.getApplication())
        d.put("by the way","btw","en","test-entry")
        assertEquals("by the way",d.entries.first().first { it.id=="test-entry" }.word)
        d.put("on my way","omw","*","test-entry")
        assertEquals(1,d.entries.first().count { it.id=="test-entry" });assertEquals("*",d.entries.first().first { it.id=="test-entry" }.language)
        d.delete("test-entry");assertFalse(d.entries.first().any { it.id=="test-entry" })
    }
}
