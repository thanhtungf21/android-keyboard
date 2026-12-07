package dev.luma.keyboard.engine

import java.text.Normalizer

/**
 * Structural check for one Vietnamese syllable (initial + vowel cluster + final), used to undo Telex on foreign
 * words such as "google" → "gôgle". Tones are ignored; elongated vowels ("lộiii") count as valid.
 */
object VietnameseSpelling {
    private val initials=listOf("ngh","ng","nh","ch","gh","gi","kh","ph","qu","th","tr","b","c","d","đ","g","h","k","l","m","n","p","r","s","t","v","x")
    private val vowels=setOf(
        "a","ă","â","e","ê","i","o","ô","ơ","u","ư","y",
        "ai","ao","au","ay","âu","ây","eo","êu","ia","iê","iu","oa","oă","oe","oi","ôi","ơi","oo","ua","uâ","uê","ui","uô","uơ","uy","ưa","ưi","ươ","ưu","yê",
        "iêu","yêu","oai","oay","oeo","uây","uôi","ươi","ươu","uya","uyê","uyu","oao")
    /** Clusters ending in a glide cannot take a final consonant. */
    private val open=setOf("ai","ao","au","ay","âu","ây","eo","êu","ia","iu","oi","ôi","ơi","ua","ui","ưa","ưi","ưu","iêu","yêu","oai","oay","oeo","uây","uôi","ươi","ươu","uya","uyu","oao")
    private val finals=listOf("ng","nh","ch","c","m","n","p","t")
    private val stopFinals=setOf("c","ch","p","t")
    private val vowelChars="aăâeêioôơuưy"
    private fun stripTones(word: String): String {
        val decomposed=Normalizer.normalize(word.lowercase(),Normalizer.Form.NFD)
        // Keep breve/circumflex/horn (U+0306, U+0302, U+031B); drop the five tone marks.
        val kept=decomposed.filterNot {it in "̣̀́̃̉"}
        return Normalizer.normalize(kept,Normalizer.Form.NFC)
    }
    private fun base(c: Char)=when(c) { 'ă','â'->'a';'ê'->'e';'ô','ơ'->'o';'ư'->'u';'đ'->'d';else->c }
    private fun collapse(value: String): String {
        var rest=value
        while(rest.length>1 && rest.last()==rest[rest.length-2] && rest.last() in "aeiouy")rest=rest.dropLast(1)
        return rest
    }
    /** Every valid untoned syllable, sorted, with and without vowel shapes; a prefix is found by binary search. */
    private class Syllables(val shaped: Array<String>, val plain: Array<String>)
    private val syllables: Syllables by lazy {
        val shaped=ArrayList<String>(8192)
        for(i in initials+"")for(v in vowels)for(f in finals+"")if(allowed(i,v,f))shaped.add(i+v+f)
        val plain=shaped.map { c -> String(CharArray(c.length) { base(c[it]) }) }
        Syllables(shaped.toTypedArray().apply { sort() },plain.toTypedArray().apply { sort() })
    }
    private fun Array<String>.hasPrefix(value: String): Boolean {
        val at=binarySearch(value)
        val next=if(at>=0)return true else -at-1
        return next<size && this[next].startsWith(value)
    }
    /** Builds the syllable table off the typing path (call from a background thread at startup). */
    fun warmUp() { syllables }
    /** Like [prefix] but vowel shapes count (mânh is not a start of anything); an unfinished ưo counts as ươ. */
    fun shapedPrefix(word: CharSequence): Boolean = syllables.shaped.hasPrefix(collapse(stripTones(word.toString()).replace("ưo","ươ")))
    /** True while [word] can still grow into a Vietnamese syllable; tones and vowel shapes are ignored. */
    fun prefix(word: CharSequence): Boolean {
        val plain=stripTones(word.toString()).map(::base).joinToString("")
        return syllables.plain.hasPrefix(collapse(plain))
    }
    private val palatalVowels=setOf("a","ê","i","y","oa","uê","uy")
    private fun allowed(initial: String,cluster: String,final: String): Boolean {
        if(cluster !in vowels)return false
        if(final.isNotEmpty() && cluster in open)return false
        if(initial=="qu" && cluster.startsWith("u"))return false
        // Vietnamese writes -inh, never -ing (things, kings are foreign).
        if(cluster=="i" && final=="ng")return false
        // -nh/-ch follow only a, ê, i, y (anh, ếch, kính, oanh, khuếch, huỳnh); mânh, ônh are not Vietnamese.
        if((final=="nh" || final=="ch") && cluster !in palatalVowels)return false
        return true
    }
    fun valid(word: String): Boolean {
        val w=stripTones(word)
        if(w.isEmpty() || w.any {!it.isLetter()})return false
        val initial=initials.firstOrNull {w.startsWith(it) && (it!="gi" || w.length==2 || w[2] in vowelChars)} ?: ""
        var rest=w.substring(initial.length)
        if(rest.isEmpty())return initial=="gi"
        // Elongated typing ("lộiii", "điiii") repeats the last vowel; collapse before matching.
        while(rest.length>1 && rest.last()==rest[rest.length-2] && rest.last() in vowelChars)rest=rest.dropLast(1)
        val final=finals.firstOrNull {rest.endsWith(it) && rest.length>it.length} ?: ""
        val cluster=rest.dropLast(final.length)
        if(!allowed(initial,cluster,final))return false
        // Syllables closed by p/t/c/ch carry only sắc or nặng (tốt, hợp; never tỏt, hỏp, thãc, sàch).
        if(final in stopFinals && Normalizer.normalize(word.lowercase(),Normalizer.Form.NFD).any {it in "\u0300\u0309\u0303"})return false
        return true
    }
}
