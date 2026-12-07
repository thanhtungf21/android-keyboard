package dev.luma.keyboard

import dev.luma.keyboard.engine.*
import org.junit.Assert.*
import org.junit.Test

class InputSessionTest {
    private class FakePort(private val allowRecompose: Boolean = false) : EditorPort {
        var text = ""; var composing = ""; var cursor = 0; var reads = 0
        override fun commit(text: String): Boolean { this.text = this.text.substring(0,cursor) + text + this.text.substring(cursor); cursor += text.length; return true }
        override fun compose(text: String): Boolean { composing = text; return true }
        override fun finish() { if (composing.isNotEmpty()) { val old = composing; composing = ""; commit(old) } }
        override fun beforeCursor(max: Int): String { reads++; return text.take(cursor).takeLast(max) }
        override fun deletePrevious() { if (cursor > 0) { text = text.removeRange(cursor - 1, cursor); cursor-- } }
        override fun moveCursor(direction: Int) { cursor = (cursor + direction).coerceIn(0, text.length) }
        override fun enter() { commit("\n") }
        override fun capsMode() = text.isEmpty() || text.endsWith(". ")
        override fun replaceBefore(expected: String,replacement: String): Boolean {
            if(!text.take(cursor).endsWith(expected))return false
            text=text.removeRange(cursor-expected.length,cursor);cursor-=expected.length;commit(replacement);return true
        }
        override fun rewriteBefore(expected: String, replacement: String) = replaceBefore(expected, replacement)
        override fun recomposeBefore(expected: String): Boolean =
            (allowRecompose && replaceBefore(expected, "")).also { if (it) composing = expected }
    }
    @Test fun incrementalCompositionIsNotAppendedTwice() {
        val p = FakePort(); val s = InputSession(p); s.autoCap = false; s.reset(EditorPolicy(1))
        "tieengs".forEach { s.type(it.toString()) }; assertEquals("tiếng", p.composing)
        s.type(" "); assertEquals("tiếng ", p.text); assertEquals("", p.composing)
    }
    @Test fun optionalForeignRestoreWaitsForAWordBoundary() {
        for (direct in listOf(false, true)) for (boundary in listOf(" ", ",", "\n")) {
            val port = FakePort()
            val session = InputSession(port)
            session.autoCap = false
            session.directWrite = direct
            session.restoreInvalidVietnamese = true
            session.reset(EditorPolicy(1))
            "google".forEach { session.type(it.toString()) }
            assertEquals("gôgle", session.compositionText)
            assertEquals("google", session.foreignKeysAtBoundary())
            if (boundary == "\n") session.enter() else session.type(boundary)
            assertEquals("google$boundary", port.text)
        }
    }
    @Test fun foreignRestoreRespectsLanguagePolicyAndExplicitEdits() {
        fun commit(keys: String, enabled: Boolean = true, policy: EditorPolicy = EditorPolicy(1), language: InputLanguage = InputLanguage.TELEX): String {
            val port = FakePort()
            val session = InputSession(port)
            session.autoCap = false
            session.restoreInvalidVietnamese = enabled
            session.language = language
            session.reset(policy)
            keys.forEach { session.type(it.toString()) }
            session.type(" ")
            return port.text
        }
        assertEquals("gôgle ", commit("google", enabled = false))
        assertEquals("gôgle ", commit("google", policy = EditorPolicy(1, 0x1000000)))
        assertEquals("google ", commit("google", policy = EditorPolicy(0x81)))
        assertEquals("google ", commit("google", policy = EditorPolicy(0x21)))
        assertEquals("google ", commit("google", language = InputLanguage.ENGLISH))
        assertEquals("facebook ", commit("facebook"))
        assertEquals("go6gle ", commit("go6gle", language = InputLanguage.VNI))
        assertEquals("tiếng ", commit("tieengs"))
        assertEquals("googlesz ", commit("googlesz"))
        assertEquals("guitarr ", commit("guitarr"))
        // An escape on the last key commits what the screen showed; a third key gives the English word.
        assertEquals("pas ", commit("pass"))
        assertEquals("pass ", commit("passs"))
        assertEquals("Mis ", commit("Miss"))
        // Doubled-key escapes outside the English list keep what the screen shows (VietTelex rule).
        assertEquals("tested ", commit("tessted"))
        assertEquals("hoas ", commit("hoass"))
        // English words with doubled consonants come back whole (VietTelex EnglishCollisions list).
        for (word in listOf("office", "message", "password", "different", "traffic", "Session", "OFFICE"))
            assertEquals("$word ", commit(word))
        // A tone undone by a key typed further on is English spelling, not an escape.
        for (word in listOf("posts", "costs", "lists", "basis", "uses")) assertEquals("$word ", commit(word))
        // English words that look like a rare Vietnamese syllable (more → mỏe) go back to their keys...
        for (word in listOf("more", "those", "does", "post", "war")) assertEquals("$word ", commit(word))
        // ...but a real Vietnamese word always wins, including tones typed mid-word.
        assertEquals("cát ", commit("cast"))
        assertEquals("rét ", commit("rest"))
        assertEquals("tét ", commit("test"))
        assertEquals("thế ", commit("these"))
        assertEquals("mỏe ", commit("more", enabled = false))
        assertEquals("tort ", commit("tort"))
        assertEquals("đc ", commit("ddc"))
        assertEquals("vnđ ", commit("vndd"))
        assertEquals("thuongw ", commit("thuwongw"))
    }
    @Test fun foreignRestoreKeepsAcronymsCodeUnitsAndNameInitials() {
        fun commit(keys: String, enabled: Boolean = true, language: InputLanguage = InputLanguage.TELEX): String {
            val port = FakePort()
            val session = InputSession(port)
            session.autoCap = false
            session.restoreInvalidVietnamese = enabled
            session.language = language
            session.reset(EditorPolicy(1))
            keys.forEach { session.type(it.toString()) }
            session.type(" ")
            return port.text
        }
        // ALL-CAPS acronyms whose reading is a rare syllable, or that are on the closed list.
        for (word in listOf("NAS", "AWS", "OS", "SAS", "RAS", "NOW", "HOW", "ASAP", "WWDC", "USSR")) assertEquals("$word ", commit(word))
        // Common syllables in capitals stay Vietnamese; one letter is not an acronym; a tone before the last key is Vietnamese (ÚP).
        for ((keys, text) in listOf("COS" to "CÓ", "DDI" to "ĐI", "OWR" to "Ở", "OWI" to "ƠI", "AA" to "Â", "DDAF" to "ĐÀ", "USP" to "ÚP", "DAJ" to "DẠ", "DDU" to "ĐU", "UAR" to "ỦA", "MAX" to "MÃ"))
            assertEquals("$text ", commit(keys))
        assertEquals("ná ", commit("nas"))
        // Code: a tone-only word after _ or after a code word and . goes back; a letter mark stays.
        assertEquals("my_var ", commit("my_var"))
        assertEquals("self.bar ", commit("self.bar"))
        assertEquals("ok.đi ", commit("ok.ddi"))
        assertEquals("xong.vả ", commit("xong.var"))
        // Units after a number: a lone-w ư is W; Vietnamese words glued to a number stay.
        assertEquals("100W ", commit("100W"))
        assertEquals("10kW ", commit("10kW"))
        assertEquals("5trăm ", commit("5trawm"))
        assertEquals("100đ ", commit("100dd"))
        // A name with initials keeps the name's Telex and the initials.
        for ((keys, text) in listOf("PhuwowngTH" to "PhươngTH", "NguyeenXJ" to "NguyênXJ", "DDinhNV" to "ĐinhNV", "HungfVM" to "HùngVM", "TuaansPX" to "TuấnPX"))
            assertEquals("$text ", commit(keys))
        // Code acronyms after a name and camelCase stay as typed.
        assertEquals("MaxID ", commit("MaxID"))
        assertEquals("DataDB ", commit("DataDB"))
        assertEquals("MySQL ", commit("MySQL"))
        // Restore off: unchanged behaviour.
        assertEquals("NÁ ", commit("NAS", enabled = false))
        assertEquals("my_vả ", commit("my_var", enabled = false))
        assertEquals("100Ư ", commit("100W", enabled = false))
    }
    @Test fun foreignRestoreDoesNotUseSyntheticKeysOfReopenedWords() {
        val port = FakePort(allowRecompose = true)
        val session = InputSession(port)
        session.autoCap = false
        session.restoreInvalidVietnamese = true
        session.reset(EditorPolicy(1))
        port.commit("gôgle")
        session.type("s")
        assertEquals("gôgles", session.compositionText)
        session.type(" ")
        assertEquals("gôgles ", port.text)
    }
    @Test fun passwordAllVariantsRemainLiteralAndNeverReadContext() {
        for (type in listOf(0x81, 0x91, 0xe1, 0x12)) {
            val p = FakePort(); val s = InputSession(p); s.reset(EditorPolicy(type))
            "passwoord123  ".forEach { s.type(it.toString(), 100) }
            assertEquals("passwoord123  ", p.text); assertEquals(0, p.reads); assertEquals("", p.composing)
        }
    }
    @Test fun movingToMiddleDoesNotRewriteCommittedWord() {
        val p = FakePort(); val s = InputSession(p); s.autoCap = false; s.reset(EditorPolicy(1))
        "hoaf".forEach { s.type(it.toString()) }; s.type(" ")
        repeat(3) { s.move(-1) }; s.type("x"); s.finish()
        assertEquals("hxòa ", p.text)
    }
    @Test fun doubleSpaceIsTimedAndRestrictedToProse() {
        val p = FakePort(); val s = InputSession(p); s.autoCap = false; s.reset(EditorPolicy(1))
        s.type("a"); s.type(" ", 1000); s.type(" ", 1200); assertEquals("a. ", p.text)
        val email = FakePort(); val e = InputSession(email); e.reset(EditorPolicy(0x21))
        e.type("a"); e.type(" ", 1000); e.type(" ", 1200); assertEquals("a  ", email.text)
    }
    @Test fun emailFieldsKeepTelexForNamesButAddressesAsTyped() {
        fun email(keys: String, language: InputLanguage = InputLanguage.TELEX, variation: Int = 0x21): String {
            val port=FakePort();val s=InputSession(port);s.autoCap=false;s.language=language;s.reset(EditorPolicy(variation))
            keys.forEach { s.type(it.toString()) };s.finish();return port.text
        }
        // Gmail "To" searches contacts by name.
        assertEquals("Sơn",email("Sown"));assertEquals("Nguyễn Sơn",email("Nguyeexn Sown"))
        assertEquals("google ",email("google "))
        // The address part goes back to the keys typed at any non-letter, and stays literal after it.
        assertEquals("thuongw@gmail.com",email("thuongw@gmail.com"))
        assertEquals("tran.thuongw@viettel.com.vn",email("tran.thuongw@viettel.com.vn"))
        assertEquals("sown123@x.vn",email("sown123@x.vn"))
        assertEquals("nguyeen_vawn@a.io",email("nguyeen_vawn@a.io"))
        assertEquals("doof@x.vn",email("doof@x.vn",variation=0xd1))
        // VNI digits are address characters: VNI stays off here.
        assertEquals("so7n1@x.vn",email("so7n1@x.vn",InputLanguage.VNI))
        assertEquals("Sown",email("Sown",InputLanguage.VNI))
    }
    @Test fun switchingFieldDiscardsPrivateCompositionState() {
        val p = FakePort(); val s = InputSession(p); s.type("a"); s.reset(EditorPolicy(0x81))
        assertTrue(s.composer.isEmpty); assertEquals("", s.compositionText)
    }
    @Test fun policiesRespectEmailUrlNumericAndIncognito() {
        assertFalse(EditorPolicy(0x21).compose); assertFalse(EditorPolicy(0xd1).compose)
        assertFalse(EditorPolicy(0x11).smartTyping); assertFalse(EditorPolicy(0x80001).smartTyping)
        assertTrue(EditorPolicy(0x2002).decimal); assertTrue(EditorPolicy(0x1002).signed)
        assertTrue(EditorPolicy(3).phone); assertTrue(EditorPolicy(1,0x1000000).noLearning)
        assertEquals("search", EditorPolicy(1,3).actionLabel)
        assertEquals("return", EditorPolicy(0x20001,0x40000003).actionLabel)
    }
    @Test fun shortMessageWithNoSuggestionsStillComposesTelexAndVni() {
        // Actual ColorOS SMS metadata, including NO_SUGGESTIONS and NO_ENTER_ACTION.
        val policy=EditorPolicy(0xac041,0x44000004)
        assertTrue(policy.compose);assertFalse(policy.smartTyping)
        for((language,raw)in listOf(InputLanguage.TELEX to "tieengs vieetj ",InputLanguage.VNI to "tie6ng1 vie6t5 ")) {
            val port=FakePort();val session=InputSession(port)
            session.language=language;session.autoCap=false;session.reset(policy)
            raw.forEach {session.type(it.toString())}
            assertEquals(language.name,"tiếng việt ",port.text)
            assertEquals("",port.composing)
        }
    }
    @Test fun privateShortMessageAllowsDiacriticsWithoutReadingContext() {
        val port=FakePort();val session=InputSession(port)
        session.autoCap=false;session.reset(EditorPolicy(0xac041,0x45000004))
        assertTrue(session.policy.compose);assertTrue(session.policy.noLearning)
        "yeue ".forEach {session.type(it.toString())}
        assertEquals("yêu ",port.text);assertEquals(0,port.reads)
        for(type in listOf(0x81,0x91,0xe1,0x21,0xd1,0x11))assertFalse(EditorPolicy(type,0x44000004).compose)
    }
    @Test fun candidateReplacementThenDeleteRemovesOnlyTheUnacceptedWord() {
        val p=FakePort();val s=InputSession(p);s.autoCap=false;s.reset(EditorPolicy(1))
        s.insertLiteral("before ");s.offerWord("hello");s.offerWord("help")
        assertEquals("help",p.composing);s.delete()
        assertEquals("",p.composing);assertEquals("before ",p.text)
        s.offerWord("hello");s.type(" ");s.delete()
        assertEquals("before hello",p.text)
    }
    @Test fun punctuationSpaceIsOptionalAndDoesNotDuplicateExplicitSpaceOrApplyInEmail() {
        val p=FakePort();val s=InputSession(p);s.autoCap=false;s.autoSpacePunctuation=true;s.reset(EditorPolicy(1))
        s.type("a");s.type(",");s.type(" ");s.type("b");s.type("!");s.type("!")
        assertEquals("a, b!! ",p.text)
        val email=FakePort();val e=InputSession(email);e.autoSpacePunctuation=true;e.reset(EditorPolicy(0x21))
        e.type("a");e.type(".");assertEquals("a.",email.text)
    }
    @Test fun disablingDeleteWordRemovesOneLetterFromOfferedWord() {
        val p=FakePort();val s=InputSession(p);s.reset(EditorPolicy(1));s.deleteOfferedWord=false
        s.offerWord("hello");s.delete();assertEquals("hell",p.composing)
        repeat(4){s.delete()};assertEquals("",p.composing)
    }
    @Test fun deleteImmediatelyAfterCorrectionRestoresOriginalWithoutChangingPreviousWord() {
        val p=FakePort();val s=InputSession(p);s.reset(EditorPolicy(1));s.insertLiteral("before ")
        s.offerWord("hello");s.type(" ");s.rememberCorrection("helo","hello");s.delete()
        assertEquals("before helo",p.text);s.delete();assertEquals("before hel",p.text)
        s.reset(EditorPolicy(1));s.rememberCorrection("bad","other");s.delete();assertEquals("before he",p.text)
    }
}
