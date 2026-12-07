package dev.luma.keyboard.settings

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dev.luma.keyboard.engine.PersonalWord
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

internal const val MAX_PERSONAL_WORDS=2000
private val Context.personalDictionaryStore by preferencesDataStore(name="personal_dictionary")
class PersonalDictionary(context: Context) {
    private val data=context.applicationContext.personalDictionaryStore
    private val key=stringPreferencesKey("entries")
    val entries=data.data.catch { if(it is IOException)emit(emptyPreferences())else throw it }.map { decode(it[key]) }
    suspend fun put(word: String,shortcut: String,language: String,id: String=UUID.randomUUID().toString()) {
        val clean=word.trim().take(300);if(clean.isEmpty())return
        data.edit { p ->
            val entries=decode(p[key]).filter { it.id!=id && !(it.language==language && it.word==clean) }
            p[key]=encode((entries+PersonalWord(id,clean,shortcut.trim().take(40),language)).takeLast(MAX_PERSONAL_WORDS))
        }
    }
    /** Adds backup entries. A word already saved in the same language keeps its id and takes the imported shortcut. Returns how many words were new. */
    suspend fun merge(words: List<PersonalWord>): Int {
        var added=0
        data.edit { p ->
            val current=decode(p[key])
            val incoming=words.associateBy { it.language to it.word }
            val existingKeys=current.map { it.language to it.word }.toSet()
            val updated=current.map { old -> incoming[old.language to old.word]?.let { old.copy(shortcut=it.shortcut) } ?: old }
            val fresh=incoming.values.filter { (it.language to it.word) !in existingKeys }.map { it.copy(id=UUID.randomUUID().toString()) }
            added=fresh.size
            p[key]=encode((updated+fresh).takeLast(MAX_PERSONAL_WORDS))
        }
        return added
    }
    suspend fun delete(id: String) { data.edit { it[key]=encode(decode(it[key]).filter { word -> word.id!=id }) } }
    private fun encode(values: List<PersonalWord>)=JSONArray().apply { values.forEach { put(JSONObject().put("id",it.id).put("word",it.word).put("shortcut",it.shortcut).put("language",it.language)) } }.toString()
    private fun decode(raw: String?): List<PersonalWord> = runCatching {
        val a=JSONArray(raw ?: "[]");(0 until a.length()).mapNotNull { i -> a.optJSONObject(i)?.let { PersonalWord(it.getString("id"),it.getString("word"),it.optString("shortcut"),it.optString("language","vi")) } }
    }.getOrDefault(emptyList())
}
