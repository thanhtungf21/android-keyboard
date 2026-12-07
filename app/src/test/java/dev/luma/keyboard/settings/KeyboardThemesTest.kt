package dev.luma.keyboard.settings

import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class KeyboardThemesTest {
    private val variants = KeyboardThemes.presets.flatMap { preset ->
        listOf(false, true).map { dark -> "${preset.id}/${if (dark) "dark" else "light"}" to KeyboardThemes.resolve(KeyboardPreferences(themeId = preset.id), dark) }
    }

    @Test fun everyThemeKeepsKeyLabelsReadable() {
        for ((name, c) in variants) {
            assertTrue("$name key text ${contrast(c.keyText, c.key)}", contrast(c.keyText, c.key) >= 4.5)
            assertTrue("$name special key text ${contrast(c.keyText, c.specialKey)}", contrast(c.keyText, c.specialKey) >= 4.5)
            // Return shows an icon or a short bold word: WCAG large-text / graphics threshold.
            assertTrue("$name action ${contrast(c.actionText, c.action)}", contrast(c.actionText, c.action) >= 3.0)
        }
    }

    @Test fun highContrastThemeReachesSevenToOne() {
        for (dark in listOf(false, true)) {
            val c = KeyboardThemes.resolve(KeyboardPreferences(themeId = "contrast"), dark)
            assertTrue(contrast(c.keyText, c.key) >= 7.0)
            assertNotNull(c.keyBorder)
        }
    }

    @Test fun defaultThemeKeepsTheColoursEachLayoutAlreadyHad() {
        val ios26 = KeyboardThemes.resolve(KeyboardPreferences(), dark = false)
        assertEquals(rgb(222, 224, 230), ios26.background)
        assertEquals(WHITE, ios26.specialKey)
        val classicDark = KeyboardThemes.resolve(KeyboardPreferences(options = TypingOptions().copy(ios26Style = false)), dark = true)
        assertEquals(rgb(51, 51, 51), classicDark.background)
        assertEquals(rgb(115, 115, 115), classicDark.key)
        val gboardDark = KeyboardThemes.resolve(KeyboardPreferences(options = TypingOptions().copy(layoutStyle = KeyboardLayoutStyle.GBOARD)), dark = true)
        assertEquals(rgb(165, 221, 199), gboardDark.action)
        assertEquals(rgb(18, 49, 39), gboardDark.actionText)
        assertEquals(WHITE, gboardDark.accentText)
    }

    @Test fun fixedThemesIgnoreLightDarkChoice() {
        val amoled = KeyboardPreferences(themeId = "amoled")
        assertTrue(KeyboardThemes.resolve(amoled, dark = false).isDark)
        assertFalse(KeyboardThemes.resolve(KeyboardPreferences(themeId = "pink"), dark = true).isDark)
    }

    @Test fun keyBordersAndFallbacks() {
        assertNull(KeyboardThemes.resolve(KeyboardPreferences(themeId = "ios"), false).keyBorder)
        assertNotNull(KeyboardThemes.resolve(KeyboardPreferences(themeId = "ios", keyBorders = true), false).keyBorder)
        // Without a wallpaper palette (old Android, tests) the wallpaper theme uses the Gboard-style colours.
        assertEquals(KeyboardThemes.preset("gboard").variant(true), KeyboardThemes.resolve(KeyboardPreferences(themeId = KeyboardThemes.DYNAMIC), true))
        assertFalse(KeyboardThemes.available(sdk = 30).any { it.id == KeyboardThemes.DYNAMIC })
    }

    @Test fun themeChoiceTravelsInBackups() {
        val prefs = KeyboardPreferences(themeId = "nord", keyBorders = true)
        val back = BackupCodec.decode(BackupCodec.encode(prefs, emptyList(), "0.9.0", "2026-12-07T00:00:00Z")).settings!!
        assertEquals("nord", back.themeId)
        assertTrue(back.keyBorders)
        val unknown = BackupCodec.decode("""{"format":"tkeyboard-backup","schema":1,"settings":{"values":{"themeId":"from-the-future"}}}""").settings!!
        assertEquals(KeyboardThemes.LAYOUT, unknown.themeId)
    }
}
