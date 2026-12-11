package dev.luma.keyboard.settings

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.engine.EnabledLanguages
import java.io.IOException
import org.json.JSONObject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.keyboardStore by preferencesDataStore(name = "keyboard_settings")
enum class KeyboardTheme { SYSTEM, LIGHT, DARK }
enum class OneHand { OFF, LEFT, RIGHT }

internal const val MAX_BOTTOM_SPACING_DP = 32
private val bottomSpacingKey = intPreferencesKey("bottomSpacingDp")
private val typingOptionsKey = stringPreferencesKey("options")
private val updateHistorySeenKey = intPreferencesKey("updateHistorySeenVersion")

data class KeyboardPreferences(
    val language: InputLanguage = InputLanguage.TELEX,
    val enabledLanguages: List<InputLanguage> = EnabledLanguages.defaults,
    val theme: KeyboardTheme = KeyboardTheme.SYSTEM,
    val themeId: String = KeyboardThemes.LAYOUT,
    val keyBorders: Boolean = false,
    val rowHeight: Int = 54,
    val keyScale: Int = 100,
    val landscapeRowHeight: Int = 36,
    val verticalGap: Int = 6,
    val sound: Boolean = false,
    val haptics: Boolean = true,
    val hapticStrength: Int = 35,
    val autoCap: Boolean = true,
    val doubleSpace: Boolean = true,
    val preview: Boolean = true,
    val oneHand: OneHand = OneHand.OFF,
    val recentEmoji: List<String> = emptyList(),
    val glide: Boolean = true,
    val handwritingTag: String = "zh-Hans",
    val options: TypingOptions=TypingOptions(),
    val bottomSpacingDp: Int = 0,
)

class SettingsStore(context: Context) {
    private val store = context.applicationContext.keyboardStore
    internal val updateHistorySeenVersion = store.data
        .catch { if (it !is IOException) throw it }
        .map { it[updateHistorySeenKey] ?: 0 }

    internal suspend fun markUpdateHistorySeen(versionCode: Int) {
        try {
            store.edit { prefs ->
                if ((prefs[updateHistorySeenKey] ?: 0) < versionCode) {
                    prefs[updateHistorySeenKey] = versionCode
                }
            }
        } catch (error: IOException) {
            Log.w("SettingsStore", "Could not save update history version", error)
        }
    }

    val preferences = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }.map(::decodeKeyboardPreferences)
    suspend fun current(): KeyboardPreferences = preferences.first()
    suspend fun save(p: KeyboardPreferences) { store.edit { it.writeKeyboardPreferences(p) } }
    suspend fun setBottomSpacing(dp: Int) {
        store.edit { it[bottomSpacingKey] = dp.coerceIn(0, MAX_BOTTOM_SPACING_DP) }
    }
    suspend fun updateTypingOptions(update: (TypingOptions) -> TypingOptions) {
        store.edit { preferences ->
            preferences[typingOptionsKey] = OptionsCodec.encode(update(OptionsCodec.decode(preferences[typingOptionsKey])))
        }
    }
    suspend fun updateFeedback(sound: Boolean? = null, haptics: Boolean? = null, strength: Int? = null) {
        store.edit { preferences ->
            sound?.let { preferences[booleanPreferencesKey("sound")] = it }
            haptics?.let { preferences[booleanPreferencesKey("haptics")] = it }
            strength?.let { preferences[intPreferencesKey("strength")] = it }
        }
    }
    suspend fun setLanguage(language: InputLanguage) { store.edit {
        val key=stringPreferencesKey("enabledLanguages")
        val enabled=EnabledLanguages.normalize(it[key]?.split('|')?.mapNotNull { name -> InputLanguage.entries.find { l -> l.name==name } } ?: EnabledLanguages.defaults)
        it[key]=(enabled+language).distinct().joinToString("|") { l -> l.name }
        it[stringPreferencesKey("language")] = language.name
    } }
    suspend fun setEnabled(language: InputLanguage,enabled: Boolean) { store.edit {
        val key=stringPreferencesKey("enabledLanguages")
        val old=EnabledLanguages.normalize(it[key]?.split('|')?.mapNotNull { name -> InputLanguage.entries.find { l -> l.name==name } } ?: EnabledLanguages.defaults)
        val updated=if(enabled) (old+language).distinct() else old.filter { l -> l!=language }.ifEmpty { old }
        it[key]=updated.joinToString("|") { l -> l.name }
        val active=enumValue(it[stringPreferencesKey("language")],InputLanguage.TELEX)
        it[stringPreferencesKey("language")]=EnabledLanguages.active(active,updated).name
    } }
    suspend fun rememberEmoji(emoji: String) { store.edit {
        val key = stringPreferencesKey("recent")
        val old = it[key]?.split('|') ?: emptyList()
        it[key] = (listOf(emoji) + old.filter { oldEmoji -> oldEmoji != emoji }).take(32).joinToString("|")
    } }
    suspend fun clearRecent() { store.edit { it.remove(stringPreferencesKey("recent")) } }
}

/** Reads the user-facing settings from the store. Shared by the live flow and backup import, so both clamp values the same way. */
internal fun decodeKeyboardPreferences(p: Preferences): KeyboardPreferences {
    val enabled=EnabledLanguages.normalize(p[stringPreferencesKey("enabledLanguages")]?.split('|')?.mapNotNull { name -> InputLanguage.entries.find { it.name==name } } ?: EnabledLanguages.defaults)
    return KeyboardPreferences(
        language = EnabledLanguages.active(enumValue(p[stringPreferencesKey("language")], InputLanguage.TELEX),enabled),
        enabledLanguages=enabled,
        theme = enumValue(p[stringPreferencesKey("theme")], KeyboardTheme.SYSTEM),
    themeId = p[stringPreferencesKey("themeId")]?.takeIf { id -> KeyboardThemes.presets.any { it.id == id } } ?: KeyboardThemes.LAYOUT,
    keyBorders = p[booleanPreferencesKey("keyBorders")] ?: false,
        rowHeight = (p[intPreferencesKey("height")] ?: 54).coerceIn(42, 76),
        keyScale = (p[intPreferencesKey("keyScale")] ?: 100).coerceIn(70, 115),
        landscapeRowHeight=(p[intPreferencesKey("landscapeHeight")] ?: minOf((p[intPreferencesKey("height")] ?: 54)*2/3,40)).coerceIn(28,48),
        verticalGap=(p[intPreferencesKey("verticalGap")] ?: 6).coerceIn(2,12),
        sound = p[booleanPreferencesKey("sound")] ?: false,
        haptics = p[booleanPreferencesKey("haptics")] ?: true,
        hapticStrength = (p[intPreferencesKey("strength")] ?: 35).coerceIn(1, 100),
        autoCap = p[booleanPreferencesKey("autoCap")] ?: true,
        doubleSpace = p[booleanPreferencesKey("doubleSpace")] ?: true,
        preview = p[booleanPreferencesKey("preview")] ?: true,
        oneHand = enumValue(p[stringPreferencesKey("oneHand")], OneHand.OFF),
        recentEmoji = p[stringPreferencesKey("recent")]?.split('|')?.filter { it.isNotBlank() }?.take(32) ?: emptyList(),
        glide=p[booleanPreferencesKey("glide")] ?: true,
        handwritingTag=p[stringPreferencesKey("handwritingTag")] ?: "zh-Hans",
        options=OptionsCodec.decode(p[typingOptionsKey]),
        bottomSpacingDp = (p[bottomSpacingKey] ?: 0).coerceIn(0, MAX_BOTTOM_SPACING_DP),
    )
}

/** Writes every user-facing setting. Recent emoji and the update-history marker are not written here, so backups leave them out. */
internal fun MutablePreferences.writeKeyboardPreferences(p: KeyboardPreferences) {
    this[stringPreferencesKey("language")] = p.language.name
    this[stringPreferencesKey("enabledLanguages")]=EnabledLanguages.normalize(p.enabledLanguages).joinToString("|") { language -> language.name }
    this[stringPreferencesKey("theme")] = p.theme.name
    this[stringPreferencesKey("themeId")] = p.themeId
    this[booleanPreferencesKey("keyBorders")] = p.keyBorders
    this[intPreferencesKey("height")] = p.rowHeight
    this[intPreferencesKey("keyScale")] = p.keyScale
    this[intPreferencesKey("landscapeHeight")]=p.landscapeRowHeight
    this[intPreferencesKey("verticalGap")]=p.verticalGap
    this[booleanPreferencesKey("sound")] = p.sound
    this[booleanPreferencesKey("haptics")] = p.haptics
    this[intPreferencesKey("strength")] = p.hapticStrength
    this[booleanPreferencesKey("autoCap")] = p.autoCap
    this[booleanPreferencesKey("doubleSpace")] = p.doubleSpace
    this[booleanPreferencesKey("preview")] = p.preview
    this[stringPreferencesKey("oneHand")] = p.oneHand.name
    this[booleanPreferencesKey("glide")]=p.glide
    this[stringPreferencesKey("handwritingTag")]=p.handwritingTag
    this[typingOptionsKey]=OptionsCodec.encode(p.options)
    this[bottomSpacingKey] = p.bottomSpacingDp.coerceIn(0, MAX_BOTTOM_SPACING_DP)
}

private inline fun <reified E : Enum<E>> enumValue(value: String?, fallback: E) = enumValues<E>().find { it.name == value } ?: fallback

internal object OptionsCodec {
    fun encode(o: TypingOptions)=JSONObject().apply {
        put("keySoundStyle", o.keySoundStyle.name)
        put("restoreInvalidVietnamese", o.restoreInvalidVietnamese)
        put("keyHints", o.keyHints)
        put("mergeEmojiComma", o.mergeEmojiComma)
        put("systemHaptics", o.systemHaptics)
        put("passwordEnglish", o.passwordEnglish)
        put("layoutVersion",4);put("numberRow",o.numberRow);put("passwordNumberRow",o.passwordNumberRow);put("emojiKey",o.emojiKey);put("languageKey",o.languageKey)
        put("commaKey",o.commaKey);put("periodKey",o.periodKey);put("font",o.font);put("systemFontSize",o.systemFontSize);put("fontSize",o.fontSize);put("emojiSize",o.emojiSize)
        put("suggestionStrip",o.suggestionStrip);put("autoSpacePunctuation",o.autoSpacePunctuation);put("apostropheReturn",o.apostropheReturn)
        put("longPressSymbols",o.longPressSymbols);put("flickSymbols",o.flickSymbols);put("flickThreshold",o.flickThreshold);put("soundVolume",o.soundVolume);put("soundCurve",2)
        put("longPressDelay",o.longPressDelay);put("capsLock",o.capsLock);put("deleteGlideWord",o.deleteGlideWord)
        put("autoCorrection",o.autoCorrection);put("checkSpelling",o.checkSpelling);put("checkGrammar",o.checkGrammar);put("blockOffensive",o.blockOffensive);put("suggestWords",o.suggestWords)
        put("clipboardEnabled",o.clipboardEnabled);put("clipboardSuggestions",o.clipboardSuggestions);put("clipboardEntities",o.clipboardEntities);put("clipboardScreenshots",o.clipboardScreenshots)
        put("voiceEnabled",o.voiceEnabled);put("smartTouch",o.smartTouch);put("trackpadDelay",o.trackpadDelay);put("directTyping",o.directTyping);put("ios26Style",o.ios26Style);put("smartPunctuation",o.smartPunctuation);put("glassBackground",o.glassBackground);put("recentEmojiStrip",o.recentEmojiStrip)
        put("layoutStyle",o.layoutStyle.name);put("compactRows",o.layoutStyle==KeyboardLayoutStyle.LABAN);put("translationEnabled",o.translationEnabled)
    }.toString()
    fun decode(raw: String?): TypingOptions=runCatching {
        val j=JSONObject(raw ?: "{}");val d=TypingOptions()
        TypingOptions(j.optBoolean("numberRow",d.numberRow),j.optBoolean("passwordNumberRow",d.passwordNumberRow),j.optBoolean("emojiKey",true),j.optBoolean("languageKey",true),
            j.optBoolean("commaKey",false),j.optBoolean("periodKey",false),j.optString("font","Inter").takeIf { it in listOf("Inter","Hệ thống","Serif","Monospace") } ?: "Inter",
            j.optBoolean("systemFontSize",true),j.optInt("fontSize",100).coerceIn(80,140),j.optInt("emojiSize",100).coerceIn(80,150),j.optBoolean("suggestionStrip",d.suggestionStrip),
            j.optBoolean("autoSpacePunctuation",false),j.optBoolean("apostropheReturn",true),j.optBoolean("longPressSymbols",false),j.optBoolean("flickSymbols",false),
            j.optInt("flickThreshold",24).coerceIn(12,48),j.optInt("soundVolume",d.soundVolume).coerceIn(0,100),j.optInt("longPressDelay",420).coerceIn(200,800),j.optBoolean("capsLock",true),j.optBoolean("deleteGlideWord",true),j.optBoolean("autoCorrection",false),j.optBoolean("checkSpelling",false),j.optBoolean("checkGrammar",false),j.optBoolean("blockOffensive",true),j.optBoolean("suggestWords",true))
    }.map { o -> val j=JSONObject(raw ?: "{}");o.copy(clipboardEnabled=j.optBoolean("clipboardEnabled",false),clipboardSuggestions=j.optBoolean("clipboardSuggestions",true),clipboardEntities=j.optBoolean("clipboardEntities",true),clipboardScreenshots=j.optBoolean("clipboardScreenshots",false),voiceEnabled=j.optBoolean("voiceEnabled",o.voiceEnabled),smartTouch=j.optBoolean("smartTouch",true),trackpadDelay=j.optInt("trackpadDelay",350).coerceIn(150,800),directTyping=j.optBoolean("directTyping",true),restoreInvalidVietnamese=j.optBoolean("restoreInvalidVietnamese",o.restoreInvalidVietnamese),ios26Style=j.optBoolean("ios26Style",true),smartPunctuation=j.optBoolean("smartPunctuation",true),glassBackground=j.optBoolean("glassBackground",true),recentEmojiStrip=j.optBoolean("recentEmojiStrip",false),layoutStyle=decodeLayoutStyle(j),translationEnabled=j.optBoolean("translationEnabled",o.translationEnabled),
        // Volume 1 was linear gain; it is squared now, so older values are converted to keep the same loudness.
        soundVolume=if(j.has("soundVolume") && j.optInt("soundCurve",1)<2) Math.round(100*Math.sqrt(o.soundVolume/100.0)).toInt() else o.soundVolume,
        keySoundStyle=KeySoundStyle.entries.firstOrNull { it.name == j.optString("keySoundStyle") } ?: o.keySoundStyle,
        keyHints=j.optBoolean("keyHints",o.keyHints),
        mergeEmojiComma=j.optBoolean("mergeEmojiComma",o.mergeEmojiComma),
        systemHaptics=j.optBoolean("systemHaptics",o.systemHaptics),
        passwordEnglish=j.optBoolean("passwordEnglish",o.passwordEnglish),
    ).let { if(j.optInt("layoutVersion",1)<4) it.copy(commaKey=false,periodKey=false) else it } }.getOrDefault(TypingOptions())

    private fun decodeLayoutStyle(json: JSONObject): KeyboardLayoutStyle =
        KeyboardLayoutStyle.entries.firstOrNull { it.name == json.optString("layoutStyle") }
            ?: if (json.optBoolean("compactRows", false)) KeyboardLayoutStyle.LABAN else KeyboardLayoutStyle.IOS
}
