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

    @Test fun vietTelexThemesFollowLightAndDark() {
        val ids = listOf("vt-peach", "vt-sky", "vt-lavender", "vt-sage", "vt-neutral", "vt-typewriter")
        for (id in ids) {
            val preset = KeyboardThemes.preset(id)
            assertEquals(id, preset.id); assertFalse(id, preset.fixed)
            assertFalse(id, preset.variant(false).isDark); assertTrue(id, preset.variant(true).isDark)
        }
        assertTrue(KeyboardThemes.preset("vt-neon").fixed)
        // Function keys use VietTelex "fn" when it has one; borders keep their alpha.
        assertEquals(0xFFA9BFA3.toInt(), KeyboardThemes.preset("vt-sage").variant(false).specialKey)
        assertEquals(0x668A7356, KeyboardThemes.preset("vt-typewriter").variant(false).keyBorder)
        assertEquals(KeyboardThemes.presets.size, KeyboardThemes.presets.map { it.id }.toSet().size)
    }

    @Test fun settingsPaletteTextReadsOnBackgroundAndCards() {
        fun argb(c: androidx.compose.ui.graphics.Color) = (c.value shr 32).toInt()
        for (p in listOf(LightPalette, DarkPalette)) for (surface in listOf(p.background, p.surface)) {
            assertTrue(contrast(argb(p.text), argb(surface)) >= 7.0)
            // Footnotes are 13 sp: normal text threshold.
            assertTrue("secondary ${contrast(argb(p.secondary), argb(surface))}", contrast(argb(p.secondary), argb(surface)) >= 4.5)
            assertTrue("accent ${contrast(argb(p.accent), argb(surface))}", contrast(argb(p.accent), argb(surface)) >= 4.5)
        }
        // Switch thumb (onAccent) on the accent track: non-text contrast.
        for (p in listOf(LightPalette, DarkPalette)) assertTrue(contrast(argb(p.onAccent), argb(p.accent)) >= 3.0)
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
