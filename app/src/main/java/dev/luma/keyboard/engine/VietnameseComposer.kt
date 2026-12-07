package dev.luma.keyboard.engine

import java.text.Normalizer

/** What the word is typed right after: [CODE] is `_`, or `.`/`/` after a code word (my_var, self.bar); [DIGIT] is a number (100W). */
enum class WordGlue { NONE, CODE, DIGIT }

/** Owns only the active, uncommitted word. Backspace undoes a keystroke, including a tone. */
class VietnameseComposer {
    private val raw = StringBuilder()
    private var reopened = false
    val isEmpty get() = raw.isEmpty()
    val length get() = raw.length
    val rawText get() = raw.toString()
    fun clear() {
        raw.setLength(0)
        reopened = false
    }
    fun append(char: Char, language: InputLanguage): String {
        raw.append(char)
        return render(raw.toString(), language)
    }
    fun backspace(language: InputLanguage): String {
        if (raw.isNotEmpty()) raw.deleteCharAt(raw.lastIndex)
        if (raw.isEmpty()) reopened = false
        return render(raw.toString(), language)
    }
    fun text(language: InputLanguage) = render(raw.toString(), language)
    /**
     * The text to commit instead of [rendered] at a word boundary, or null to keep it: usually the raw keys, or for a
     * name with initials the name plus the initials (NguyeenXJ → NguyênXJ). Only restores real keystrokes, and
     * respects an explicit escape or mark removal. [glue] is what the word is typed right after.
     */
    fun foreignKeys(language: InputLanguage, rendered: String, glue: WordGlue = WordGlue.NONE): String? {
        if (reopened || isEmpty) return null
        val keys = rawText
        if (keys == rendered) return null
        val telex = language == InputLanguage.TELEX
        if (telex) {
            initialsSplit(keys)?.let { split -> return (render(keys.substring(0, split), language) + keys.substring(split)).takeUnless { it == rendered } }
            if (EnglishWords.capsAcronym(keys) || glueRestores(keys, rendered, glue)) return keys
        }
        var deliberate = false; var trailingEscape = false
        render(keys, language) { adjacent, at -> if (adjacent) deliberate = true; if (at == keys.lastIndex) trailingEscape = true }
        // A common English word (office, message, more) goes back to its keys even after a double-letter escape,
        // unless the screen shows a real Vietnamese word (filtered into EnglishWords), or the escape was the last
        // key: the screen already showed "pas" for pass, so commit what was seen (passs gives pass).
        if (telex && !trailingEscape && EnglishWords.restores(keys)) return keys
        if (telex && rareCapsAcronym(keys, rendered)) return keys
        if (VietnameseSpelling.valid(rendered)) return null
        // Consonant-only abbreviations keep their đ, as in UniKey (đc, vnđ, hđnd).
        if (Normalizer.normalize(rendered, Normalizer.Form.NFD).none { vowel(it) }) return null
        // A deliberate escape is a doubled key (hoass, tessted), z/0 or a mark escape (gooogle, thuwongw). A tone undone
        // by a key typed further on (posts → pots, costs → cots, basis → bais) is English spelling, not an escape.
        return keys.takeUnless { deliberate }
    }
    /**
     * A Title-case name followed by 2–4 capital initials (PhuwowngTH, DDinhNV, HungfNV): the raw index where the
     * initials start, so the name keeps its Telex and the initials stay. One capital is camelCase (SaaS, PhD), and a
     * code acronym (MaxID, PosURL) is not initials.
     */
    private fun initialsSplit(keys: String): Int? {
        if (keys.length < 4 || keys[0] !in 'A'..'Z') return null
        var split = keys.length
        while (split > 0 && keys[split - 1] in 'A'..'Z') split--
        if (keys.length - split !in 2..4 || split < 2) return null
        // The head is lowercase after its capital, except the second D of Đ (DDinh).
        for (i in 1 until split) if (keys[i] !in 'a'..'z' && !(i == 1 && keys[0] == 'D' && keys[1] == 'D')) return null
        if (keys.substring(1, split).none { it in 'a'..'z' } || EnglishWords.codeAcronym(keys.substring(split))) return null
        val head = keys.substring(0, split)
        var escaped = false
        val name = render(head, InputLanguage.TELEX) { _, _ -> escaped = true }
        // A name types its circumflex as a doubled vowel (Tuaans, Kieen); Data → Dât is an identifier (DataDB).
        val circumflex = Normalizer.normalize(name, Normalizer.Form.NFD).contains('̂')
        if (circumflex && listOf("aa", "ee", "oo").none { head.contains(it, ignoreCase = true) }) return null
        return split.takeIf { !escaped && name != head && VietnameseSpelling.valid(name) }
    }

    /**
     * A word glued to code or a number (VietTelex glue rule). After `_`, or `.`/`/` after a code word, a tone-only
     * result is code (my_var, not my_vả; self.bar); one with â ê ô ă ơ ư đ was typed on purpose (ok.ddi → ok.đi).
     * After a digit, an ư made by a lone w is a unit (100W, 10kW); 5trăm, 2tiếng, 100đ stay Vietnamese.
     */
    private fun glueRestores(keys: String, rendered: String, glue: WordGlue): Boolean {
        val decomposed = Normalizer.normalize(rendered, Normalizer.Form.NFD)
        if (decomposed.none { it.code > 127 }) return false
        return when (glue) {
            WordGlue.NONE -> false
            WordGlue.CODE -> decomposed.none { it in "̛̂̆đĐ" }
            WordGlue.DIGIT -> keys.none { it == 'u' || it == 'U' } && decomposed.contains("ư", ignoreCase = true)
        }
    }

    /**
     * An ALL-CAPS token of 2–3 keys whose Telex reading is a valid but rare syllable is an acronym: NAS → NÁ, OS → Ó,
     * AWS → Ắ go back to their keys. Common syllables stay (CÓ, ĐI, Ở), one letter is not an acronym (Â, Đ), and a
     * tone typed before the last key is Vietnamese spelling (DAJA → DẠA). Longer English words are in [EnglishWords].
     */
    private fun rareCapsAcronym(keys: String, rendered: String): Boolean {
        if (keys.length !in 2..3 || keys.any { it !in 'A'..'Z' }) return false
        val decomposed = Normalizer.normalize(rendered, Normalizer.Form.NFD)
        val toned = decomposed.any { it in tones }
        // Only đ changed (ĐU, ĐO): acronyms are rarely typed with DD.
        if (rendered.length + (if (toned) 1 else 0) < 2 || decomposed.none { it.code > 127 && it != 'đ' && it != 'Đ' } || decomposed.none { vowel(it) }) return false
        if (toned && keys.last().lowercaseChar() !in "sfrxj") return false
        return VietnameseSpelling.valid(rendered) && !CommonSyllables.commonShort(rendered)
    }

    /** Reconstruct editing state from an existing word; never accepts a lossy Latin/modifier conversion. */
    fun restore(text: String,language: InputLanguage): Boolean {
        if(!language.vietnamese || text.isEmpty() || text.length>64)return false
        val decomposed=Normalizer.normalize(text,Normalizer.Form.NFD)
        val encoded=StringBuilder();var tone=0;var toneCount=0;var i=0
        while(i<decomposed.length) {
            val base=decomposed[i++]
            if(!base.isLetter())return false
            var shape='\u0000'
            while(i<decomposed.length && Character.getType(decomposed[i])==Character.NON_SPACING_MARK.toInt()) {
                val mark=decomposed[i++];val index=tones.indexOf(mark)
                if(index>0){tone=index;toneCount++}else if(mark in listOf('\u0302','\u0306','\u031b'))shape=mark else return false
            }
            if(base.lowercaseChar()=='đ') {
                encoded.append(if(base.isUpperCase())'D'else'd').append(if(language==InputLanguage.TELEX)'d'else'9')
            }else {
                encoded.append(base)
                if(shape!='\u0000') {
                    if(language==InputLanguage.TELEX)encoded.append(if(shape=='\u0302')base.lowercaseChar()else'w')
                    else encoded.append(when(shape){'\u0302'->'6';'\u0306'->'8';else->'7'})
                }
            }
        }
        if(toneCount>1)return false
        if(tone>0)encoded.append(if(language==InputLanguage.TELEX)"sfrxj"[tone-1]else '0'+tone)
        if(encoded.length>=64)return false
        val candidate=encoded.toString();val rendered=render(candidate,language)
        fun withoutTone(value: String)=Normalizer.normalize(Normalizer.normalize(value,Normalizer.Form.NFD).filterNot {it in tones},Normalizer.Form.NFC)
        if(withoutTone(rendered)!=withoutTone(text))return false
        raw.setLength(0);raw.append(candidate);reopened=true;return true
    }

    companion object {
        private val tones = charArrayOf('\u0000', '\u0301', '\u0300', '\u0309', '\u0303', '\u0323')
        private fun base(c: Char) = when (c.lowercaseChar()) {
            'ă', 'â' -> 'a'; 'ê' -> 'e'; 'ô', 'ơ' -> 'o'; 'ư' -> 'u'; 'đ' -> 'd'; else -> c.lowercaseChar()
        }
        private fun vowel(c: Char) = base(c) in "aeiouy"
        private fun matchCase(original: Char, replacement: Char) = if (original.isUpperCase()) replacement.uppercaseChar() else replacement

        fun render(raw: String, language: InputLanguage): String = render(raw, language) { _, _ -> }

        /** [onExplicitEdit] gets the key position, and false only for a tone undone by a key typed further on (posts); doubled keys, z/0 and mark escapes are deliberate. */
        private fun render(raw: String, language: InputLanguage, onExplicitEdit: (Boolean, Int) -> Unit): String {
            if (!language.vietnamese) return raw
            val word = StringBuilder()
            var tone = 0
            var hornPairEnd = -1
            var standaloneHorn = -1
            var standaloneEscaped = false
            val escapedKeys = HashSet<Char>()
            for (pos in raw.indices) {
                val key = raw[pos]
                val lower = key.lowercaseChar()
                val adjacent = pos > 0 && raw[pos - 1].lowercaseChar() == lower
                // UniKey spell check: once the word cannot be Vietnamese (class, website), keys stay literal.
                // A key that already undid a mark stays literal for the rest of the word (asss → ass, aaaa → aaa).
                // dd still makes đ in vowel-less abbreviations (vnđ, hđnd).
                val ddAbbreviation = (language == InputLanguage.TELEX && lower == 'd' || language == InputLanguage.VNI && key == '9') && word.isNotEmpty() &&
                    word.last().lowercaseChar() == 'd' && word.none { vowel(it) }
                if (lower in escapedKeys || (!ddAbbreviation && !VietnameseSpelling.prefix(word))) {
                    word.append(key)
                    continue
                }
                val before = word.toString(); val toneBefore = tone
                val hornBefore = hornPairEnd; val standaloneBefore = standaloneHorn
                var escapedNow = false
                val edit = { deliberate: Boolean -> escapedNow = true; onExplicitEdit(deliberate, pos) }
                run step@{
                    val wantedTone = if (language == InputLanguage.TELEX) when(lower) {
                        's' -> 1; 'f' -> 2; 'r' -> 3; 'x' -> 4; 'j' -> 5; else -> 0
                    } else if (key in '1'..'5') key - '0' else 0
                    if (wantedTone != 0 && word.any { vowel(it) }) {
                        if (tone == wantedTone) { tone = 0; word.append(key); escapedKeys.add(lower); edit(adjacent) } else tone = wantedTone
                        return@step
                    }
                    // As in UniKey/EVKey, z/0 removes only the tone; without a tone it is an ordinary letter (Ez, pizza, a0).
                    if (((language == InputLanguage.TELEX && lower == 'z') || (language == InputLanguage.VNI && key == '0')) && tone != 0) {
                        edit(true)
                        tone = 0
                        return@step
                    }
                    var consumed = false
                    fun change(index: Int, from: Char, to: Char, escaped: Char = key) {
                        if (index < 0) return
                        val ch = word[index]
                        if (ch.lowercaseChar() == to) {
                            word.setCharAt(index, matchCase(ch, from)); word.append(escaped); consumed = true
                            escapedKeys.add(lower); edit(true)
                        } else if (base(ch) == from) {
                            // Swap shapes within the same vowel family, retaining the separately stored tone.
                            word.setCharAt(index, matchCase(ch, to)); consumed = true
                            if (to == 'ô' && index > 0 && word[index - 1].lowercaseChar() == 'ư') {
                                word.setCharAt(index - 1, matchCase(word[index - 1], 'u'))
                            }
                        }
                    }
                    fun changeHornPair(end: Int) {
                        // An immediate second modifier in thuwow/ng still belongs to the original ươ.
                        // After a glide or a final consonant, ưo already displays as ươ.
                        val hasHorn = word[end - 1].lowercaseChar() == 'ư'
                        val revert = hasHorn && (word[end].lowercaseChar() == 'ơ' ||
                            word[end].lowercaseChar() == 'o' && end < word.lastIndex)
                        word.setCharAt(end - 1, matchCase(word[end - 1], if (revert) 'u' else 'ư'))
                        word.setCharAt(end, matchCase(word[end], if (revert) 'o' else 'ơ'))
                        if (revert) {
                            word.append(key)
                            escapedKeys.add(lower); edit(true)
                        }
                        hornPairEnd = if (revert) -1 else end
                        consumed = true
                    }
                    if (language == InputLanguage.TELEX) {
                        when(lower) {
                            'd' -> change(word.indexOfLast { base(it)=='d' }, 'd', 'đ')
                            'a', 'e', 'o' -> {
                                val index = word.indexOfLast { base(it) == lower }
                                // A deferred modifier may cross the glide in âu/ây/êu/ôi (yeue → yêu).
                                if (index >= 0 && canApplyCircumflex(word,index,lower))
                                    change(index, lower, when(lower) { 'a' -> 'â'; 'e' -> 'ê'; else -> 'ô' })
                            }
                            'w' -> {
                                val end = hornTarget(word)
                                if (standaloneHorn >= 0 && standaloneHorn == word.lastIndex) {
                                    // ww → w: the second w undoes a standalone ư and stays literal for the rest of the word.
                                    word.setCharAt(standaloneHorn, key); standaloneHorn = -1; standaloneEscaped = true
                                    consumed = true; edit(true)
                                } else if (end >= 1 && base(word[end]) == 'o' && base(word[end - 1]) == 'u' && !(end >= 2 && word[end - 2].lowercaseChar() == 'q')) {
                                    changeHornPair(end)
                                } else if (end >= 0) when(base(word[end])) {
                                    'a' -> change(end, 'a', 'ă'); 'o' -> change(end, 'o', 'ơ'); 'u' -> change(end, 'u', 'ư')
                                } else if (!standaloneEscaped && canStartHorn(word)) {
                                    // UniKey/EVKey Telex: a w with no vowel to mark is ư (w → ư, nhw → như, giwx → giữ).
                                    word.append(matchCase(key, 'ư')); standaloneHorn = word.lastIndex; consumed = true
                                }
                            }
                        }
                    } else {
                        when(key) {
                            '6' -> {
                                val end = word.indexOfLast { base(it) in "aeo" }
                                if (end >= 0 && canApplyCircumflex(word,end,base(word[end]))) change(end, base(word[end]), when(base(word[end])) { 'a' -> 'â'; 'e' -> 'ê'; else -> 'ô' })
                            }
                            '7' -> {
                                val end = hornTarget(word,false)
                                if (end >= 1 && base(word[end]) == 'o' && base(word[end - 1]) == 'u' && !(end >= 2 && word[end - 2].lowercaseChar() == 'q')) {
                                    changeHornPair(end)
                                } else if (end >= 0) change(end, base(word[end]), if (base(word[end]) == 'u') 'ư' else 'ơ')
                            }
                            '8' -> change(word.indexOfLast { base(it) == 'a' }, 'a', 'ă')
                            '9' -> change(word.indexOfLast { base(it) == 'd' }, 'd', 'đ')
                        }
                    }
                    if (!consumed) word.append(key)
                }
                // UniKey refuses a mark that leaves no Vietnamese spelling: a grave/hook/tilde on a p/t/c/ch final
                // (micro, hocr, tootf → tôtf) or a vowel shape that no rhyme has (manha, not mânha).
                val shapeKey = if (language == InputLanguage.TELEX) lower in "aeow" else key in "678"
                val badTone = tone != toneBefore && tone in 2..4 && stopFinal(word)
                val badShape = shapeKey && word.toString() != before + key && !VietnameseSpelling.shapedPrefix(word)
                if (!escapedNow && (badTone || badShape)) {
                    word.setLength(0); word.append(before).append(key)
                    tone = toneBefore; hornPairEnd = hornBefore; standaloneHorn = standaloneBefore
                }
            }
            // Accept both "thuowng" and "thuwong" without breaking the repeated-w escape.
            for(i in 1 until word.length) {
                if(word[i-1].lowercaseChar()=='ư' && word[i].lowercaseChar()=='o') word.setCharAt(i,matchCase(word[i],'ơ'))
            }
            // Vietnamese has no open ươ rhyme: a pair horn with nothing after it is uơ (thuowr → thuở, huow → huơ).
            if (hornPairEnd == word.lastIndex && hornPairEnd >= 1 && word[hornPairEnd].lowercaseChar() == 'ơ' &&
                word[hornPairEnd - 1].lowercaseChar() == 'ư') word.setCharAt(hornPairEnd - 1, matchCase(word[hornPairEnd - 1], 'u'))
            if (tone == 0) return word.toString()
            val target = toneTarget(word.toString())
            if (target < 0) return word.toString()
            val result = word.substring(0, target) + Normalizer.normalize("${word[target]}${tones[tone]}", Normalizer.Form.NFC) + word.substring(target + 1)
            return Normalizer.normalize(result, Normalizer.Form.NFC)
        }

        private fun toneTarget(word: String): Int {
            // Repeated final vowels elongate the same syllable: lội + iii must keep its tone on ô.
            var end=word.lastIndex
            if(end>=0 && vowel(word[end])) {
                val last=word[end].lowercaseChar()
                while(end>0 && word[end-1].lowercaseChar()==last)end--
            }
            var indices = (0..end).filter { vowel(word[it]) }
            if (indices.size > 1) {
                indices = indices.filterNot { (it > 0 && base(word[it]) == 'u' && word[it - 1].lowercaseChar() == 'q') ||
                    (it == 1 && base(word[it]) == 'i' && word[0].lowercaseChar() == 'g') }
            }
            if (indices.isEmpty()) return -1
            indices.lastOrNull { word[it].lowercaseChar() in "êơ" }?.let { return it }
            if (indices.size == 1) return indices[0]
            if (indices.size >= 3) return indices[indices.size - 2]
            return if (indices.last() < end) indices.last() else indices.first()
        }

        private fun stopFinal(word: CharSequence): Boolean {
            val w = word.toString().lowercase()
            val final = if (w.endsWith("ch")) 2 else if (w.isNotEmpty() && w.last() in "cpt") 1 else return false
            return w.dropLast(final).any { vowel(it) }
        }

        private fun canStartHorn(word: CharSequence): Boolean {
            val vowels = word.indices.filter { vowel(word[it]) }
            if (vowels.isEmpty()) return true
            val i = vowels.singleOrNull() ?: return false
            return i == word.lastIndex && i >= 1 && word[i].lowercaseChar() == 'i' && word[i - 1].lowercaseChar() == 'g'
        }

        private fun canApplyCircumflex(word: CharSequence,index: Int,key: Char): Boolean {
            val following=followingVowel(word,index) ?: return false
            return following=='\u0000' || when(key) {
                'a' -> following=='u' || following=='y'
                'e' -> following=='u'
                'o' -> following=='i'
                else -> false
            }
        }

        /** Null means more than one following vowel; NUL means no following vowel. */
        private fun followingVowel(word: CharSequence,index: Int): Char? {
            var found='\u0000'
            for(i in index+1 until word.length)if(vowel(word[i])) {
                if(found!='\u0000')return null
                found=word[i].lowercaseChar()
            }
            return found
        }

        private fun hornTarget(word: CharSequence,allowBreve: Boolean=true): Int {
            // The horn can be entered after the final glide: nguoiwf/huouw → người/hươu.
            for(i in word.length-1 downTo 1)if(base(word[i])=='o' && base(word[i-1])=='u' &&
                !(i>=2 && word[i-2].lowercaseChar()=='q')) {
                val following=followingVowel(word,i)
                if(following=='\u0000' || following=='i' || following=='u')return i
            }
            // ưu is formed on the first u, rather than turning uu into uư.
            for(i in word.length-2 downTo 0)if(base(word[i])=='u' && word[i+1].lowercaseChar()=='u' &&
                followingVowel(word,i)=='u' && !(i>0 && word[i-1].lowercaseChar()=='q'))return i
            // Open "ua" takes the horn on u: chuaw/luawr/vuawf → chưa/lửa/vừa (uă only exists after q: quaw → quă).
            if(word.length>=2 && base(word[word.length-2])=='u' && base(word[word.length-1])=='a' &&
                !(word.length>=3 && word[word.length-3].lowercaseChar()=='q'))return word.length-2
            for(i in word.length-1 downTo 0) {
                val following=followingVowel(word,i) ?: continue
                when(base(word[i])) {
                    'a' -> if(allowBreve && following=='\u0000')return i
                    'o' -> if(following=='\u0000' || following=='i')return i
                    'u' -> if((following=='\u0000' || following=='i') &&
                        !(following!='\u0000' && i>0 && word[i-1].lowercaseChar()=='q'))return i
                }
            }
            return -1
        }
    }
}
