package dev.luma.keyboard.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import dev.luma.keyboard.engine.PersonalWord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream

/** What a backup file holds once it has been read and checked. Nothing is written until the user confirms. */
internal data class BackupContent(
    val appVersion: String,
    val createdAt: String,
    val settings: KeyboardPreferences?,
    val dictionary: List<PersonalWord>,
)

internal class BackupFormatException(message: String) : Exception(message)

/**
 * JSON format of `tkeyboard-backup`. Schema 1 holds keyboard settings and the personal dictionary only:
 * no learned words, clipboard, translation API key, typed text or recent emoji.
 */
internal object BackupCodec {
    const val FORMAT = "tkeyboard-backup"
    const val SCHEMA = 1
    const val MAX_BYTES = 5 * 1024 * 1024
    private const val OPTIONS_KEY = "options"

    /** DataStore keys a backup may carry, with their default value, taken from what the settings writer itself produces. */
    private val settingKeys: Map<String, Pair<Preferences.Key<*>, Any>> by lazy {
        mutablePreferencesOf().apply { writeKeyboardPreferences(KeyboardPreferences()) }
            .asMap().entries.associate { (key, value) -> key.name to (key to value) }
    }

    fun encode(settings: KeyboardPreferences, dictionary: List<PersonalWord>, appVersion: String, createdAt: String): String {
        val values = JSONObject()
        mutablePreferencesOf().apply { writeKeyboardPreferences(settings) }.asMap().forEach { (key, value) ->
            if (key.name == OPTIONS_KEY) values.put(key.name, JSONObject(value as String)) else values.put(key.name, value)
        }
        val words = JSONArray()
        dictionary.forEach { words.put(JSONObject().put("word", it.word).put("shortcut", it.shortcut).put("language", it.language)) }
        return JSONObject()
            .put("format", FORMAT)
            .put("schema", SCHEMA)
            .put("appVersion", appVersion)
            .put("createdAt", createdAt)
            .put("settings", JSONObject().put("version", 1).put("values", values))
            .put("personalDictionary", JSONObject().put("version", 1).put("entries", words))
            .toString(2)
    }

    fun decode(raw: String): BackupContent {
        val root = try { JSONObject(raw) } catch (_: JSONException) { throw BackupFormatException("Tệp không phải bản sao lưu hợp lệ.") }
        if (root.optString("format") != FORMAT) throw BackupFormatException("Tệp không phải bản sao lưu của bàn phím này.")
        val schema = root.optInt("schema", 0)
        if (schema < 1) throw BackupFormatException("Tệp sao lưu bị hỏng.")
        if (schema > SCHEMA) throw BackupFormatException("Tệp được tạo bởi phiên bản mới hơn. Hãy cập nhật ứng dụng rồi thử lại.")
        return BackupContent(
            appVersion = root.optString("appVersion").take(32),
            createdAt = root.optString("createdAt").take(40),
            settings = root.optJSONObject("settings")?.optJSONObject("values")?.let(::decodeSettings),
            dictionary = root.optJSONObject("personalDictionary")?.optJSONArray("entries")?.let(::decodeWords).orEmpty(),
        )
    }

    private fun decodeSettings(values: JSONObject): KeyboardPreferences {
        val prefs = mutablePreferencesOf()
        values.keys().forEach { name ->
            val (key, default) = settingKeys[name] ?: return@forEach
            val value = values.get(name)
            // A value whose type does not match the setting (for example "true" as text) is skipped, so that setting keeps its default.
            @Suppress("UNCHECKED_CAST")
            when {
                name == OPTIONS_KEY -> if (value is JSONObject) prefs[key as Preferences.Key<String>] = value.toString()
                default is String && value is String -> prefs[key as Preferences.Key<String>] = value.take(if (name == "handwritingTag") 16 else 512)
                default is Boolean && value is Boolean -> prefs[key as Preferences.Key<Boolean>] = value
                default is Int && value is Number -> prefs[key as Preferences.Key<Int>] = value.toInt()
            }
        }
        return decodeKeyboardPreferences(prefs)
    }

    private fun decodeWords(entries: JSONArray): List<PersonalWord> =
        (0 until entries.length()).mapNotNull { i ->
            val item = entries.optJSONObject(i) ?: return@mapNotNull null
            val word = item.optString("word").trim().take(300)
            if (word.isEmpty()) return@mapNotNull null
            val language = item.optString("language", "vi").trim().take(16).ifEmpty { "vi" }
            PersonalWord(id = "", word = word, shortcut = item.optString("shortcut").trim().take(40), language = language)
        }.distinctBy { it.language to it.word }.take(MAX_PERSONAL_WORDS)
}

internal data class ImportResult(val settingsRestored: Boolean, val wordsAdded: Int, val wordsTotal: Int)

/** Reads and writes backups through streams from the system file picker. App needs no storage or network permission. */
internal class BackupRepository(context: Context) {
    private val settings = SettingsStore(context.applicationContext)
    private val dictionary = PersonalDictionary(context.applicationContext)

    suspend fun export(output: OutputStream, appVersion: String) {
        val text = BackupCodec.encode(settings.current(), dictionary.entries.first(), appVersion, java.time.Instant.now().toString())
        withContext(Dispatchers.IO) { output.use { it.write(text.toByteArray(Charsets.UTF_8)) } }
    }

    suspend fun read(input: InputStream): BackupContent {
        val bytes = withContext(Dispatchers.IO) {
            input.use { stream ->
                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(16 * 1024)
                while (true) {
                    val count = stream.read(chunk)
                    if (count < 0) break
                    buffer.write(chunk, 0, count)
                    if (buffer.size() > BackupCodec.MAX_BYTES) throw BackupFormatException("Tệp quá lớn để là bản sao lưu.")
                }
                buffer.toByteArray()
            }
        }
        return withContext(Dispatchers.Default) { BackupCodec.decode(bytes.toString(Charsets.UTF_8)) }
    }

    suspend fun apply(content: BackupContent): ImportResult {
        content.settings?.let { settings.save(it) }
        val added = if (content.dictionary.isEmpty()) 0 else dictionary.merge(content.dictionary)
        return ImportResult(content.settings != null, added, content.dictionary.size)
    }
}
