package dev.luma.keyboard.settings

enum class KeyboardLayoutStyle(val label: String) {
    LABAN("Laban Key"),
    IOS("iOS"),
    GBOARD("Gboard style")
}

enum class KeySoundStyle(val label: String) {
    // Default, ported from VietTelex "Nhẹ nhàng" (audio/KeySoundSynth.kt).
    SUBTLE("Nhẹ nhàng"),
    TKEYBOARD("default TKeyboard sound"),
    LIGHT("Tiếng nhẹ"),
    DEEP("Tiếng trầm"),
    // Synthesized at run time from VietTelex recipes (audio/KeySoundSynth.kt).
    WOOD("Gõ gỗ"),
    MECHANICAL("Bàn phím cơ"),
    TYPEWRITER("Máy chữ"),
    BUBBLE("Bong bóng"),
    /** The phone's own key click: plays only when the system "Touch sounds" setting is on. */
    SYSTEM("Âm của máy")
}

/** Independent switches; defaults preserve the existing iPhone-like layout. */
data class TypingOptions(
    val numberRow: Boolean=false,
    val passwordNumberRow: Boolean=false,
    val emojiKey: Boolean=true,
    val languageKey: Boolean=true,
    val commaKey: Boolean=false,
    val periodKey: Boolean=false,
    val font: String="Inter",
    val systemFontSize: Boolean=true,
    val fontSize: Int=100,
    val emojiSize: Int=100,
    val suggestionStrip: Boolean=false,
    val autoSpacePunctuation: Boolean=false,
    val apostropheReturn: Boolean=true,
    val longPressSymbols: Boolean=false,
    val flickSymbols: Boolean=false,
    val flickThreshold: Int=24,
    val soundVolume: Int=50,
    val longPressDelay: Int=420,
    val capsLock: Boolean=true,
    val deleteGlideWord: Boolean=true,
    val autoCorrection: Boolean=false,
    val checkSpelling: Boolean=false,
    val checkGrammar: Boolean=false,
    val blockOffensive: Boolean=true,
    val suggestWords: Boolean=true,
    val clipboardEnabled: Boolean=false,
    val clipboardSuggestions: Boolean=true,
    val clipboardEntities: Boolean=true,
    val clipboardScreenshots: Boolean=false,
    val voiceEnabled: Boolean=false,
    val smartTouch: Boolean=true,
    val trackpadDelay: Int=350,
    val directTyping: Boolean=true,
    /** Password fields switch to English letters (true) or keep Telex/VNI (false). */
    val passwordEnglish: Boolean=true,
    val restoreInvalidVietnamese: Boolean = false,
    /** iOS 26 look: rounded keyboard top, uniform rounder keys without shadow, blank space, grey ↵ return. */
    val ios26Style: Boolean=true,
    /** iOS Smart Punctuation: curly quotes/apostrophes and -- → — in prose fields. */
    val smartPunctuation: Boolean=true,
    /** iOS 26 Liquid Glass: translucent, blurred backdrop (Android 12+ with cross-window blur). */
    val glassBackground: Boolean=true,
    /** Recent emoji in an empty suggestion strip (iOS 26 style). Off by default. */
    val recentEmojiStrip: Boolean=false,
    val layoutStyle: KeyboardLayoutStyle=KeyboardLayoutStyle.IOS,
    val translationEnabled: Boolean=false,
    val keySoundStyle: KeySoundStyle = KeySoundStyle.SUBTLE,
    /** Small corner hints on keys (digits, symbols, emoji badge); long-press still works when off. */
    val keyHints: Boolean = true,
    /** Emoji on long-press of the comma key (true) or as its own key beside it (false). */
    val mergeEmojiComma: Boolean = true,
    /** Key haptics through the phone's keyboard-tap effect and its settings instead of the strength slider. */
    val systemHaptics: Boolean = false,
) {
    val roundedIos get() = layoutStyle == KeyboardLayoutStyle.IOS && ios26Style
    val usesGlass get() = layoutStyle == KeyboardLayoutStyle.IOS && glassBackground
}
