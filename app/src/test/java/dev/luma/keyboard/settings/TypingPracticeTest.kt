package dev.luma.keyboard.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TypingPracticeTest {
    @Test fun emptyInputHasNoProgress() {
        val p = TypingPractice.progress("Xin chào", "")
        assertEquals(0, p.matched); assertNull(p.wrongAt); assertFalse(p.done)
    }

    @Test fun correctPrefixCountsAndIsNotAnError() {
        val p = TypingPractice.progress("Xin chào", "Xin ch")
        assertEquals(6, p.matched); assertNull(p.wrongAt); assertFalse(p.done)
    }

    @Test fun caseIsIgnoredSoAutoCapitalisationNeverFails() {
        assertTrue(TypingPractice.progress("Xin chào", "xin chào").done)
    }

    @Test fun firstWrongCharacterIsReported() {
        val p = TypingPractice.progress("Xin chào", "Xin chao")
        assertEquals(6, p.matched); assertEquals(6, p.wrongAt); assertFalse(p.done)
    }

    @Test fun extraTextAfterTheTargetIsNotDone() {
        val p = TypingPractice.progress("Tiếng Việt", "Tiếng Việt!")
        assertFalse(p.done)
    }

    @Test fun surroundingSpacesAreIgnored() {
        assertTrue(TypingPractice.progress("Tiếng Việt", " Tiếng Việt ").done)
    }

    @Test fun everySampleCompletesWithItsOwnExpectedText() {
        TypingPractice.samples.forEach { assertTrue(it.expected, TypingPractice.progress(it.expected, it.expected).done) }
    }
}
