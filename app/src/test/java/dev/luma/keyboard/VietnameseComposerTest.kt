package dev.luma.keyboard

import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.engine.VietnameseComposer
import org.junit.Assert.*
import org.junit.Test
import java.text.Normalizer

class VietnameseComposerTest {
    private fun check(language: InputLanguage, vararg pairs: Pair<String, String>) {
        pairs.forEach { (raw, result) -> assertEquals(raw, result, VietnameseComposer.render(raw, language)) }
    }
    @Test fun telexWordsAndToneRelocation() = check(InputLanguage.TELEX,
        "tieengs" to "tiếng", "Vieetj" to "Việt", "ddawng" to "đăng", "DDawng" to "Đăng",
        "ddooj" to "độ", "nguowif" to "người", "thuwowng" to "thương", "thuwong" to "thương", "thuowng" to "thương", "truwongf" to "trường", "truwowngf" to "trường",
        "dduwowngf" to "đường", "chuyeenr" to "chuyển", "nghieeng" to "nghiêng", "nghieengx" to "nghiễng",
        "hoaf" to "hòa", "hoangf" to "hoàng", "hoanf" to "hoàn", "quas" to "quá", "quys" to "quý",
        "quyeens" to "quyến", "gias" to "giá", "gif" to "gì", "giaof" to "giào",
        "thuyr" to "thủy", "khoer" to "khỏe", "tuis" to "túi", "tieeus" to "tiếu",
        "asng" to "áng", "aans" to "ấn", "oocs" to "ốc", "DDIEENJ" to "ĐIỆN")
    @Test fun vniWords() = check(InputLanguage.VNI,
        "tie6ng1" to "tiếng", "Vie6t5" to "Việt", "d9a8ng" to "đăng", "d9o65" to "độ",
        "nguoi72" to "người", "truong72" to "trường", "chuyen63" to "chuyển",
        "hoa2" to "hòa", "hoang2" to "hoàng", "qua1" to "quá", "D9IE6N5" to "ĐIỆN")
    @Test fun telexCircumflexCanFollowTheFinalGlide() = check(InputLanguage.TELEX,
        "yeeu" to "yêu", "yeue" to "yêu", "Yeue" to "Yêu", "YEUE" to "YÊU",
        "yeues" to "yếu", "yeuse" to "yếu", "yeufe" to "yều",
        "tieue" to "tiêu", "tieuse" to "tiếu", "chieuef" to "chiều",
        "saua" to "sâu", "caay" to "cây", "caya" to "cây",
        "loio" to "lôi", "loijo" to "lội", "loioj" to "lội",
        "theoe" to "theoe", "naoa" to "naoa")
    @Test fun repeatedFinalVowelsKeepTheToneOnTheOriginalSyllable() {
        val marks=mapOf('s' to "lối",'f' to "lồi",'r' to "lổi",'x' to "lỗi",'j' to "lội")
        for((key,word)in marks)for(count in 1..12) {
            val extra="i".repeat(count)
            assertEquals("loo i$key/$count",word+extra,VietnameseComposer.render("looi"+key+extra,InputLanguage.TELEX))
            assertEquals(word+extra,VietnameseComposer.render("loo"+key+"i"+extra,InputLanguage.TELEX))
        }
        check(InputLanguage.TELEX,"LOOIJIIII" to "LỘIIIII", "maisi" to "máii", "huysi" to "huýi",
            "khuyruuuu" to "khuỷuuuu", "loojiiiiis" to "lốiiiii")
        check(InputLanguage.VNI,"lo6i5iiii" to "lộiiiii", "loi65iiii" to "lộiiiii")
    }
    @Test fun flexibleOrderAndElongationStillUndoOneRawKeyAtATime() {
        val c=VietnameseComposer()
        "yeue".forEach {c.append(it,InputLanguage.TELEX)}
        assertEquals("yêu",c.text(InputLanguage.TELEX));assertEquals("yeu",c.backspace(InputLanguage.TELEX))
        c.clear();"looijiiii".forEach {c.append(it,InputLanguage.TELEX)}
        assertEquals("lộiiiii",c.text(InputLanguage.TELEX))
        repeat(4){c.backspace(InputLanguage.TELEX)};assertEquals("lội",c.text(InputLanguage.TELEX))
        assertEquals("lôi",c.backspace(InputLanguage.TELEX))
    }
    @Test fun escapingAndRemovingMarks() = check(InputLanguage.TELEX,
        "aaa" to "aa", "eee" to "ee", "ooo" to "oo", "ddd" to "dd", "ass" to "as",
        "aww" to "aw", "uoww" to "uow", "asz" to "a", "ddawngz" to "đăngz", "ddawngfz" to "đăng", "asf" to "à")
    @Test fun nonVietnameseWordsStayLiteralLikeUniKeySpellCheck() {
        check(InputLanguage.TELEX, "class" to "class", "press" to "press", "staff" to "staff", "website" to "ưebsite",
            "address" to "address", "david" to "david", "james" to "james", "for" to "for", "newsz" to "newsz",
            "windows" to "ưindows", "google" to "gôgle", "tort" to "tỏt",
            "nguoiwf" to "người", "duongdfwz" to "đương", "tieengs" to "tiếng", "quyeets" to "quyết", "looij" to "lội", "looijii" to "lộiii")
        check(InputLanguage.VNI, "class1" to "class1", "tie6ng1" to "tiếng", "vnd9" to "vnđ", "hoc3" to "hoc3")
        // A mark that no Vietnamese spelling allows stays a letter, as in UniKey.
        check(InputLanguage.TELEX, "micro" to "micro", "metro" to "metro", "hocr" to "hocr", "tootf" to "tôtf", "sachf" to "sachf",
            "manha" to "manha", "things" to "things", "toots" to "tốt", "hocj" to "học", "chinhs" to "chính", "oanhf" to "oành",
            "thuowr" to "thuở", "chuaw" to "chưa", "quaw" to "quă", "lowmso" to "lốm", "yeue" to "yêu")
    }
    @Test fun keyThatUndidAMarkStaysLiteral() {
        check(InputLanguage.TELEX, "asss" to "ass", "esss" to "ess", "offf" to "off", "aaaa" to "aaa", "oooo" to "ooo", "dddd" to "ddd")
    }
    @Test fun ddMakesDInVowelLessAbbreviations() {
        check(InputLanguage.TELEX, "ddc" to "đc", "vndd" to "vnđ", "hddnd" to "hđnd", "ddt" to "đt", "add" to "add")
    }
    @Test fun markRemovalKeyIsLiteralWhenThereIsNothingToRemove() {
        check(InputLanguage.TELEX, "Ez" to "Ez", "ez" to "ez", "az" to "az", "Pizza" to "Pizza", "Jazz" to "Jazz",
            "quiz" to "quiz", "hz" to "hz", "aszz" to "az", "vieetjz" to "viêt", "aaz" to "âz", "googlez" to "gôglez")
        check(InputLanguage.VNI, "a0" to "a0", "a10" to "a", "Pi0" to "Pi0")
        val c = VietnameseComposer()
        "Pizza".forEach { c.append(it, InputLanguage.TELEX) }
        assertEquals("Pizza", c.text(InputLanguage.TELEX))
        assertEquals("Pizz", c.backspace(InputLanguage.TELEX))
    }
    @Test fun standaloneWIsHornedU() {
        check(InputLanguage.TELEX, "w" to "ư", "W" to "Ư", "nhw" to "như", "NHW" to "NHƯ", "tw" to "tư", "nhws" to "nhứ",
            "giwx" to "giữ", "ww" to "w", "nhww" to "nhw", "www" to "ww", "wa" to "ưa", "uw" to "ư", "aw" to "ă", "hiw" to "hiw", "aiw" to "aiw", "yew" to "yew")
        val c = VietnameseComposer()
        "nhw".forEach { c.append(it, InputLanguage.TELEX) }
        assertEquals("nh", c.backspace(InputLanguage.TELEX))
    }
    @Test fun openHornPairWithoutFinalIsUo() {
        check(InputLanguage.TELEX, "thuowr" to "thuở", "Thuowr" to "Thuở", "huow" to "huơ", "thuorw" to "thuở",
            "huowng" to "hương", "nguoiwf" to "người", "huouw" to "hươu", "dduowcj" to "được", "uoww" to "uow")
        check(InputLanguage.VNI, "thuo73" to "thuở", "huo7ng" to "hương")
        val c = VietnameseComposer()
        "thuowng".forEach { c.append(it, InputLanguage.TELEX) }
        assertEquals("thương", c.text(InputLanguage.TELEX))
        c.backspace(InputLanguage.TELEX); assertEquals("thuơ", c.backspace(InputLanguage.TELEX))
    }
    @Test fun unconvertibleModifiersRemainLiteral() = check(InputLanguage.VNI, "123" to "123", "b6" to "b6", "a9" to "a9")
    @Test fun englishRemainsExact() = check(InputLanguage.ENGLISH, "password123" to "password123", "coffee" to "coffee", "DDIEENJ" to "DDIEENJ")
    @Test fun backspaceUndoesModifiersInsteadOfDestroyingWord() {
        val c = VietnameseComposer()
        "tieengs".forEach { c.append(it, InputLanguage.TELEX) }
        assertEquals("tiêng", c.backspace(InputLanguage.TELEX))
        assertEquals("tiên", c.backspace(InputLanguage.TELEX))
        assertEquals("tiê", c.backspace(InputLanguage.TELEX))
        assertEquals("tie", c.backspace(InputLanguage.TELEX))
        c.clear(); assertTrue(c.isEmpty)
        assertEquals("", c.backspace(InputLanguage.TELEX))
    }
    @Test fun everyVietnameseVowelToneAndCaseIsNfc() {
        val forms = mapOf("a" to "a", "aw" to "ă", "aa" to "â", "e" to "e", "ee" to "ê", "i" to "i", "o" to "o", "oo" to "ô", "ow" to "ơ", "u" to "u", "uw" to "ư", "y" to "y")
        val marks = mapOf('s' to '\u0301', 'f' to '\u0300', 'r' to '\u0309', 'x' to '\u0303', 'j' to '\u0323')
        forms.forEach { (raw, vowel) -> marks.forEach { (key, mark) ->
            for (upper in listOf(false, true)) {
                val input = if (upper) raw.uppercase() else raw
                val expected = Normalizer.normalize((if (upper) vowel.uppercase() else vowel) + mark, Normalizer.Form.NFC)
                assertEquals(input + key, expected, VietnameseComposer.render(input + key, InputLanguage.TELEX))
            }
        } }
    }
    @Test fun editingByUndoAndRetypingChangesTone() {
        val c = VietnameseComposer()
        "hoas".forEach { c.append(it, InputLanguage.TELEX) }
        assertEquals("hóa", c.text(InputLanguage.TELEX))
        c.backspace(InputLanguage.TELEX)
        assertEquals("hòa", c.append('f', InputLanguage.TELEX))
        assertEquals("hoàn", c.append('n', InputLanguage.TELEX))
    }
    @Test fun everyVniVowelToneAndCaseIsNfc() {
        val forms=mapOf("a" to "a","a8" to "ă","a6" to "â","e" to "e","e6" to "ê","i" to "i","o" to "o","o6" to "ô","o7" to "ơ","u" to "u","u7" to "ư","y" to "y")
        val marks=listOf('\u0301','\u0300','\u0309','\u0303','\u0323')
        forms.forEach { (raw,vowel) -> marks.forEachIndexed { index,mark ->
            for(upper in listOf(false,true)) {
                val input=(if(upper) raw.uppercase() else raw)+(index+1)
                val expected=Normalizer.normalize((if(upper) vowel.uppercase() else vowel)+mark,Normalizer.Form.NFC)
                assertEquals(input,expected,VietnameseComposer.render(input,InputLanguage.VNI))
            }
        } }
    }
    @Test fun hornAfterOpenUaLandsOnU() {
        check(InputLanguage.TELEX,"chuaw" to "chưa","luawr" to "lửa","vuawf" to "vừa","muaw" to "mưa","cuawr" to "cửa","Chuaw" to "Chưa",
            "chuwa" to "chưa","quaw" to "quă","quawng" to "quăng","chuaww" to "chuaw")
        check(InputLanguage.VNI,"chua7" to "chưa","lua73" to "lửa")
    }
}
