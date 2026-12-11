package dev.luma.keyboard

import dev.luma.keyboard.engine.*
import org.junit.Assert.*
import org.junit.Test

/** Address bars report URL + NO_SUGGESTIONS + NO_PERSONALIZED_LEARNING (Brave: inputType 0x80011, imeOptions 0x12000002). */
class BrowserFieldTest {
    private class Field: EditorPort {
        var committed="";var composing=""
        val text get()=committed+composing
        override fun commit(text: String): Boolean {committed+=text;return true}
        override fun compose(text: String): Boolean {composing=text;return true}
        override fun finish(){committed+=composing;composing=""}
        override fun beforeCursor(max: Int)=text.takeLast(max)
        override fun deletePrevious(){if(composing.isNotEmpty())composing=composing.dropLast(1)else committed=committed.dropLast(1)}
        override fun moveCursor(direction: Int){}
        override fun enter(){}
        override fun capsMode()=false
        override fun rewriteBefore(expected: String,replacement: String): Boolean {
            if(!text.endsWith(expected))return false
            finish();committed=committed.dropLast(expected.length)+replacement;return true
        }
    }
    private fun typing(keys: String): String {
        val field=Field();val session=InputSession(field)
        session.reset(EditorPolicy(0x80011,0x12000002));session.autoCap=false
        keys.forEach {session.type(it.toString())};session.finish()
        return field.text
    }
    @Test fun addressBarAllowsVietnameseSearch() {
        assertTrue(EditorPolicy(0x80011,0x12000002).vietnameseInUrl);assertFalse(EditorPolicy(0x80011,0x12000002).compose)
        assertEquals("chào bạn",typing("chaof banj"))
        assertEquals("tiếng việt",typing("tieengs vieetj"))
    }
    @Test fun domainsAndPathsStayLiteral() {
        assertEquals("google.com",typing("google.com"))
        assertEquals("www.facebook.com/abc",typing("www.facebook.com/abc"))
        assertEquals("https://vnexpress.net",typing("https://vnexpress.net"))
        assertEquals("me@mail.com",typing("me@mail.com"))
    }
    @Test fun emailAndPasswordStillRaw() {
        assertFalse(EditorPolicy(0x21).compose);assertFalse(EditorPolicy(0x81).compose)
    }
    private fun passwordTyping(inputType: Int,keys: String,vietnamese: Boolean): String {
        val field=Field();val session=InputSession(field)
        session.reset(EditorPolicy(inputType));session.autoCap=false;session.directWrite=true;session.vietnameseInPassword=vietnamese
        keys.forEach {session.type(it.toString())};session.finish()
        return field.text
    }
    @Test fun passwordFieldsTypeEnglishByDefault() {
        assertEquals("tieengs",passwordTyping(0x91,"tieengs",false))
        assertEquals("tieengs",passwordTyping(0x81,"tieengs",false))
    }
    /** Shopee-like fields marked VISIBLE_PASSWORD only to hide suggestions: the option keeps Telex there. */
    @Test fun passwordFieldsCanKeepVietnamese() {
        assertEquals("tiếng việt",passwordTyping(0x91,"tieengs vieetj",true))
        assertEquals("tiếng",passwordTyping(0x20091,"tieengs",true))
        assertEquals("chào",passwordTyping(0x81,"chaof",true))
        // Numeric PINs stay literal; no learning/suggestion path opens.
        assertEquals("12",passwordTyping(0x12,"12",true))
        assertFalse(EditorPolicy(0x91).compose);assertFalse(EditorPolicy(0x91).smartTyping);assertTrue(EditorPolicy(0x91).noLearning)
    }
    @Test fun englishWordsInAddressBarAreRestoredOnSpace() {
        assertEquals("google ",typing("google "));assertEquals("facebook ",typing("facebook "));assertEquals("youtube ",typing("youtube "))
        assertEquals("chào bạn ",typing("chaof banj "));assertEquals("người việt ",typing("nguwowif vieetj "))
    }
    @Test fun syllableCheckerAcceptsVietnameseAndRejectsForeign() {
        listOf("tiếng","việt","người","gì","quyển","nghiêng","khuya","lội","lộiii","oẳn","xoong","đường","tốt","hợp","sách","thạch","huỳnh","oanh","ếch","khuếch","huênh").forEach {assertTrue(it,VietnameseSpelling.valid(it))}
        listOf("gôgle","facebôk","vnẽpress","ưw","bôk","tiêngs","tỏt","hỏp","sàch","thãc","thing","mânh","ônh").forEach {assertFalse(it,VietnameseSpelling.valid(it))}
    }
}
