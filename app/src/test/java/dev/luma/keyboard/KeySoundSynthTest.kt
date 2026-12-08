package dev.luma.keyboard

import dev.luma.keyboard.audio.KeySoundSynth
import dev.luma.keyboard.audio.KeySoundSynth.Kind
import dev.luma.keyboard.settings.KeySoundStyle
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class KeySoundSynthTest {
    private fun peak(x: FloatArray) = x.maxOf { abs(it) }

    @Test fun everySynthesizedClickIsShortAudibleAndNormalized() {
        for (style in KeySoundSynth.styles) for (kind in Kind.entries) {
            val samples = KeySoundSynth.samples(style, kind)
            val expected = KeySoundSynth.recipe(style, kind)
            assertEquals("$style $kind", Math.round(expected.duration * KeySoundSynth.SAMPLE_RATE).toInt(), samples.size)
            assertTrue("$style $kind lasts under 60 ms", samples.size < KeySoundSynth.SAMPLE_RATE * 0.06)
            assertEquals("$style $kind", expected.peak, peak(samples).toDouble(), 1e-4)
            assertTrue("$style $kind fades out", abs(samples.last()) < 1e-3f)
        }
    }

    @Test fun renderingIsDeterministic() {
        for (style in KeySoundSynth.styles) assertArrayEquals(KeySoundSynth.samples(style, Kind.LETTER), KeySoundSynth.samples(style, Kind.LETTER), 0f)
    }

    @Test fun eachStyleAndKeyKindSoundsDifferent() {
        val all = KeySoundSynth.styles.flatMap { style -> Kind.entries.map { KeySoundSynth.samples(style, it).toList() } }
        assertEquals(all.size, all.toSet().size)
        for (style in KeySoundSynth.styles) assertTrue(KeySoundSynth.recipe(style, Kind.MODIFIER).duration > KeySoundSynth.recipe(style, Kind.LETTER).duration)
    }

    @Test fun onlyTheTypewriterRingsABellOnReturn() {
        val bell = KeySoundSynth.returnSamples(KeySoundStyle.TYPEWRITER)
        assertNotNull(bell)
        assertTrue(bell!!.size > KeySoundSynth.samples(KeySoundStyle.TYPEWRITER, Kind.MODIFIER).size * 5)
        for (style in KeySoundSynth.styles - KeySoundStyle.TYPEWRITER) assertNull(KeySoundSynth.returnSamples(style))
    }

    @Test fun wavIsSixteenBitMonoPcm() {
        val samples = floatArrayOf(0f, 0.5f, -1f, 2f)
        val wav = ByteBuffer.wrap(KeySoundSynth.wav(samples)).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(44 + samples.size * 2, wav.capacity())
        assertEquals("RIFF", String(wav.array(), 0, 4))
        assertEquals("WAVE", String(wav.array(), 8, 4))
        assertEquals(1.toShort(), wav.getShort(20))
        assertEquals(1.toShort(), wav.getShort(22))
        assertEquals(KeySoundSynth.SAMPLE_RATE, wav.getInt(24))
        assertEquals(16.toShort(), wav.getShort(34))
        assertEquals(samples.size * 2, wav.getInt(40))
        assertEquals(16383.toShort(), wav.getShort(46))
        assertEquals((-32767).toShort(), wav.getShort(48))
        assertEquals(32767.toShort(), wav.getShort(50))
    }
}
