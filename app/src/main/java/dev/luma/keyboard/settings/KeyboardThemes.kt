package dev.luma.keyboard.settings

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import kotlin.math.pow

/** Colours of one keyboard surface. Key shapes (radius, shadow) still come from the layout style. */
data class KeyboardColors(
    val background: Int,
    val key: Int,
    val specialKey: Int,
    val keyText: Int,
    val action: Int,
    val actionText: Int,
    val pressedKey: Int = blend(key, keyText, .25f),
    /** Special keys beside the space bar when Hàng phím gọn is on. */
    val compactSpecialKey: Int = specialKey,
    val selectedGroup: Int = blend(background, keyText, .18f),
    val spaceText: Int = keyText,
    val pressedSpaceText: Int = spaceText,
    /** Hover outline, selected alternative and selected emoji group. */
    val accent: Int = action,
    val accentText: Int = actionText,
    val keyBorder: Int? = null,
    val isDark: Boolean,
)

/**
 * A theme. [light] and [dark] together follow Tự động / Sáng / Tối; a theme with only one variant ignores that choice.
 * Colours are inspired by common keyboards and public palettes (Nord, Dracula, Catppuccin; MIT). No vendor artwork.
 */
class ThemePreset(
    val id: String,
    val name: String,
    val light: KeyboardColors?,
    val dark: KeyboardColors?,
) {
    val fixed get() = light == null || dark == null
    fun variant(dark: Boolean): KeyboardColors = (if (dark) this.dark ?: light else light ?: this.dark)!!
}

object KeyboardThemes {
    const val LAYOUT = "layout"
    const val DYNAMIC = "dynamic"

    // Legacy colours that the keyboard drew before themes existed. "layout" picks among these by layout style.
    private val iosClassicLight = KeyboardColors(rgb(213, 215, 223), rgb(250, 250, 252), rgb(232, 234, 240), rgb(18, 18, 20),
        rgb(0, 122, 255), WHITE, pressedKey = rgb(184, 190, 200), compactSpecialKey = rgb(200, 205, 216),
        selectedGroup = rgb(190, 196, 208), spaceText = rgb(43, 43, 48), accent = rgb(0, 122, 255), accentText = WHITE, isDark = false)
    private val iosClassicDark = KeyboardColors(rgb(51, 51, 51), rgb(115, 115, 115), rgb(79, 79, 79), WHITE,
        rgb(0, 122, 255), WHITE, pressedKey = rgb(120, 126, 125), compactSpecialKey = rgb(58, 58, 64),
        selectedGroup = rgb(76, 76, 82), spaceText = rgb(231, 231, 235), pressedSpaceText = rgb(43, 43, 48), accent = rgb(0, 122, 255), accentText = WHITE, isDark = true)
    private val iosLight = iosClassicLight.copy(background = rgb(222, 224, 230), key = WHITE, specialKey = WHITE)
    private val iosDark = iosClassicDark.copy(background = rgb(36, 36, 38), key = rgb(78, 78, 82), specialKey = rgb(78, 78, 82))
    private val materialLight = iosClassicLight.copy(background = rgb(228, 235, 231), key = WHITE, specialKey = rgb(201, 220, 211),
        action = rgb(0, 103, 80), actionText = WHITE)
    private val materialDark = iosClassicDark.copy(background = rgb(29, 33, 32), key = rgb(54, 61, 59), specialKey = rgb(67, 78, 74),
        action = rgb(165, 221, 199), actionText = rgb(18, 49, 39))

    private fun solid(background: Int, key: Int, special: Int, text: Int, action: Int, actionText: Int, dark: Boolean) =
        KeyboardColors(background, key, special, text, action, actionText, isDark = dark)

    val presets: List<ThemePreset> = listOf(
        ThemePreset(LAYOUT, "Theo bố cục", null, null),
        ThemePreset("ios", "Kiểu iOS", iosLight, iosDark),
        ThemePreset("ios-classic", "iOS cổ điển", iosClassicLight, iosClassicDark),
        ThemePreset("gboard", "Kiểu Gboard",
            solid(rgb(232, 234, 237), WHITE, rgb(218, 220, 224), rgb(32, 33, 36), rgb(26, 115, 232), WHITE, false),
            solid(rgb(32, 33, 36), rgb(60, 64, 67), rgb(48, 49, 52), rgb(232, 234, 237), rgb(138, 180, 248), rgb(32, 33, 36), true)),
        ThemePreset("material", "Material xanh lá", materialLight, materialDark),
        ThemePreset(DYNAMIC, "Theo hình nền", null, null),
        ThemePreset("contrast", "Tương phản cao",
            solid(rgb(240, 240, 240), WHITE, rgb(205, 205, 205), BLACK, rgb(0, 64, 221), WHITE, false).copy(keyBorder = BLACK),
            solid(BLACK, rgb(20, 20, 20), rgb(52, 52, 52), WHITE, rgb(255, 214, 10), BLACK, true).copy(keyBorder = WHITE)),
        ThemePreset("amoled", "Đen AMOLED", null,
            solid(BLACK, rgb(28, 28, 30), rgb(44, 44, 46), WHITE, rgb(0, 122, 255), WHITE, true)),
        ThemePreset("catppuccin", "Catppuccin",
            solid(rgb(230, 233, 239), rgb(239, 241, 245), rgb(204, 208, 218), rgb(76, 79, 105), rgb(136, 57, 239), WHITE, false),
            solid(rgb(30, 30, 46), rgb(49, 50, 68), rgb(69, 71, 90), rgb(205, 214, 244), rgb(203, 166, 247), rgb(30, 30, 46), true)),
        ThemePreset("nord", "Nord", null,
            solid(rgb(46, 52, 64), rgb(59, 66, 82), rgb(67, 76, 94), rgb(236, 239, 244), rgb(136, 192, 208), rgb(46, 52, 64), true)),
        ThemePreset("dracula", "Dracula", null,
            solid(rgb(40, 42, 54), rgb(68, 71, 90), rgb(52, 55, 70), rgb(248, 248, 242), rgb(189, 147, 249), rgb(40, 42, 54), true)),
        ThemePreset("midnight", "Xanh đêm", null,
            solid(rgb(22, 33, 62), rgb(40, 56, 96), rgb(31, 45, 79), WHITE, rgb(100, 160, 255), rgb(10, 20, 40), true)),
        ThemePreset("violet", "Tím", null,
            solid(rgb(38, 28, 58), rgb(62, 48, 92), rgb(50, 38, 76), WHITE, rgb(190, 150, 255), rgb(30, 15, 50), true)),
        ThemePreset("pink", "Hồng", solid(rgb(252, 228, 236), WHITE, rgb(248, 200, 218), rgb(60, 20, 35), rgb(194, 41, 117), WHITE, false), null),
        ThemePreset("mint", "Bạc hà", solid(rgb(220, 242, 234), WHITE, rgb(190, 228, 214), rgb(15, 50, 40), rgb(0, 122, 86), WHITE, false), null),
        ThemePreset("sand", "Cát", solid(rgb(238, 229, 210), rgb(250, 245, 234), rgb(222, 208, 180), rgb(60, 45, 25), rgb(150, 90, 20), WHITE, false), null),
    )

    fun preset(id: String): ThemePreset = presets.firstOrNull { it.id == id } ?: presets.first()

    /** Themes shown in Settings. Theo hình nền needs Android 12 system colours. */
    fun available(sdk: Int = Build.VERSION.SDK_INT): List<ThemePreset> = presets.filter { it.id != DYNAMIC || sdk >= 31 }

    fun systemDark(context: Context) =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    /** Whether the user's light/dark choice asks for dark, before a fixed theme overrides it. */
    fun wantsDark(prefs: KeyboardPreferences, systemDark: Boolean) = when (prefs.theme) {
        KeyboardTheme.DARK -> true
        KeyboardTheme.LIGHT -> false
        KeyboardTheme.SYSTEM -> systemDark
    }

    fun resolve(prefs: KeyboardPreferences, context: Context): KeyboardColors {
        val dark = wantsDark(prefs, systemDark(context))
        val dynamic = if (prefs.themeId == DYNAMIC && Build.VERSION.SDK_INT >= 31) dynamicColors(context, dark) else null
        return resolve(prefs, dark, dynamic)
    }

    /** Pure part of [resolve], used by tests: [dynamic] is the wallpaper palette when the device has one. */
    fun resolve(prefs: KeyboardPreferences, dark: Boolean, dynamic: KeyboardColors? = null): KeyboardColors {
        val base = when (prefs.themeId) {
            LAYOUT -> layoutColors(prefs.options, dark)
            DYNAMIC -> dynamic ?: preset("gboard").variant(dark)
            else -> presets.firstOrNull { it.id == prefs.themeId }?.variant(dark) ?: layoutColors(prefs.options, dark)
        }
        return if (prefs.keyBorders && base.keyBorder == null) base.copy(keyBorder = withAlpha(base.keyText, 0x59)) else base
    }

    private fun layoutColors(options: TypingOptions, dark: Boolean) = when {
        options.layoutStyle == KeyboardLayoutStyle.GBOARD -> if (dark) materialDark else materialLight
        options.roundedIos -> if (dark) iosDark else iosLight
        else -> if (dark) iosClassicDark else iosClassicLight
    }

    @androidx.annotation.RequiresApi(31)
    private fun dynamicColors(context: Context, dark: Boolean): KeyboardColors? = runCatching {
        fun c(id: Int) = context.getColor(id)
        if (dark) KeyboardColors(
            c(android.R.color.system_neutral1_900), c(android.R.color.system_neutral1_800), c(android.R.color.system_accent2_800),
            c(android.R.color.system_neutral1_50), c(android.R.color.system_accent1_200), c(android.R.color.system_accent1_800), isDark = true,
        ) else KeyboardColors(
            c(android.R.color.system_neutral2_100), c(android.R.color.system_neutral1_10), c(android.R.color.system_accent2_100),
            c(android.R.color.system_neutral1_900), c(android.R.color.system_accent1_600), c(android.R.color.system_accent1_0), isDark = false,
        )
    }.getOrNull()?.let(::readable)

    /** Wallpaper colours are not known ahead: push key text to black or white when the palette would be hard to read. */
    private fun readable(colors: KeyboardColors): KeyboardColors {
        fun ink(on: Int, wanted: Int) = if (contrast(wanted, on) >= 4.5) wanted else if (contrast(BLACK, on) >= contrast(WHITE, on)) BLACK else WHITE
        val text = ink(colors.key, colors.keyText)
        return colors.copy(keyText = text, spaceText = text, pressedSpaceText = text, pressedKey = blend(colors.key, text, .25f),
            selectedGroup = blend(colors.background, text, .18f), actionText = ink(colors.action, colors.actionText)).let { it.copy(accentText = it.actionText) }
    }
}

internal const val WHITE = -0x1
internal const val BLACK = -0x1000000
internal fun rgb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
internal fun withAlpha(color: Int, alpha: Int) = (alpha shl 24) or (color and 0xFFFFFF)

internal fun blend(from: Int, to: Int, ratio: Float): Int {
    fun channel(shift: Int) = (((from shr shift) and 0xFF) * (1 - ratio) + ((to shr shift) and 0xFF) * ratio).toInt()
    return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
}

/** WCAG 2 contrast ratio between two opaque colours. */
internal fun contrast(a: Int, b: Int): Double {
    fun luminance(color: Int): Double {
        fun linear(shift: Int): Double {
            val v = ((color shr shift) and 0xFF) / 255.0
            return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(16) + 0.7152 * linear(8) + 0.0722 * linear(0)
    }
    val (hi, lo) = luminance(a).let { la -> luminance(b).let { lb -> if (la > lb) la to lb else lb to la } }
    return (hi + 0.05) / (lo + 0.05)
}
