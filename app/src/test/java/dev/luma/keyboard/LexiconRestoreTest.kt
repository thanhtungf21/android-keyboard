package dev.luma.keyboard

import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.engine.VietnameseComposer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** "Restore keys on a wrong syllable" must never turn a Vietnamese lexicon word back into its Telex keys. */
class LexiconRestoreTest {
    @Test fun vietnameseLexiconWordsAreNeverRestored() {
        val words = File("src/main/assets/glide/vi.tsv").readLines().map { it.substringBefore('\t') }
        val restored = sortedSetOf<String>(); var checked = 0
        for (word in words) {
            val encoder = VietnameseComposer()
            if (!encoder.restore(word, InputLanguage.TELEX)) continue
            val keys = encoder.rawText
            val variants = mutableSetOf(keys)
            // Also type the tone mid-word, right after the last vowel (tieesng, cast).
            if (keys.last() in "sfrxj" && keys.length > 2) {
                val body = keys.dropLast(1); val vowel = body.indexOfLast { it.lowercaseChar() in "aeiouy" }
                if (vowel >= 0) variants.add(body.substring(0, vowel + 1) + keys.last() + body.substring(vowel + 1))
            }
            for (typed in variants) {
                val composer = VietnameseComposer(); typed.forEach { composer.append(it, InputLanguage.TELEX) }
                val shown = composer.text(InputLanguage.TELEX); checked++
                if (shown == word && composer.foreignKeys(InputLanguage.TELEX, shown) != null) restored.add(word)
            }
        }
        assertTrue(checked > 10_000)
        // Known: multi-syllable loanwords written as one token are not a single valid syllable.
        assertEquals(sortedSetOf("lăk", "lênin", "rôma", "tôma", "ôliu", "đak", "đăk", "đôla"), restored)
    }
}
