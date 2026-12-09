package dev.luma.keyboard.audio

import dev.luma.keyboard.settings.KeySoundStyle
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Deterministic key clicks for the synthesized styles, ported from VietTelex `KeySoundSynth`
 * (MIT, see licenses/VIETTELEX-MIT.txt). Each sound is a few decaying sine tones plus filtered
 * noise, low-passed so it never sounds shrill. The same recipe and seed always give the same
 * samples, so the WAV files written to the cache only change when [VERSION] does.
 */
internal object KeySoundSynth {
    const val SAMPLE_RATE = 44_100
    /** Bump when a recipe or the renderer changes, so cached WAV files are rewritten. */
    const val VERSION = 1

    /** Letter keys, Delete, and function keys (Space, Return, Shift…), which sound lower and longer. */
    enum class Kind { LETTER, DELETE, MODIFIER }

    data class Tone(val amp: Double, val delay: Double, val f0: Double, val fEnd: Double, val glide: Double, val tau: Double)
    data class Noise(val amp: Double, val delay: Double, val hp: Double, val lp: Double, val tau: Double)
    data class Recipe(val tones: List<Tone>, val noises: List<Noise>, val attack: Double, val duration: Double, val outLP: Double, val peak: Double)

    private fun t(amp: Double, f0: Double, fEnd: Double, glide: Double = 0.008, tau: Double, delay: Double = 0.0) = Tone(amp, delay, f0, fEnd, glide, tau)
    private fun n(amp: Double, hp: Double = 120.0, lp: Double, tau: Double, delay: Double = 0.0) = Noise(amp, delay, hp, lp, tau)

    val styles = listOf(KeySoundStyle.SUBTLE, KeySoundStyle.WOOD, KeySoundStyle.MECHANICAL, KeySoundStyle.TYPEWRITER, KeySoundStyle.BUBBLE)

    fun baseRecipe(style: KeySoundStyle): Recipe = when (style) {
        KeySoundStyle.SUBTLE -> Recipe(
            listOf(t(1.0, 500.0, 360.0, tau = 0.007), t(0.24, 1050.0, 900.0, tau = 0.0025)),
            listOf(n(0.30, lp = 1900.0, tau = 0.002)), 0.0016, 0.032, 2600.0, 0.80)
        KeySoundStyle.WOOD -> Recipe(
            listOf(t(1.0, 640.0, 590.0, tau = 0.009), t(0.28, 640 * 2.72, 590 * 2.72, tau = 0.0026)),
            listOf(n(0.30, lp = 2400.0, tau = 0.0014)), 0.0009, 0.042, 3800.0, 0.80)
        KeySoundStyle.MECHANICAL -> Recipe(
            listOf(t(1.0, 230.0, 180.0, glide = 0.010, tau = 0.012), t(0.55, 520.0, 450.0, tau = 0.0045),
                t(0.45, 300.0, 280.0, tau = 0.005, delay = 0.007)),
            listOf(n(0.55, hp = 90.0, lp = 1300.0, tau = 0.0035), n(0.28, hp = 90.0, lp = 1300.0, tau = 0.002, delay = 0.007)),
            0.0014, 0.046, 2400.0, 0.80)
        KeySoundStyle.TYPEWRITER -> Recipe(
            listOf(t(0.35, 1050.0, 850.0, glide = 0.004, tau = 0.003), t(0.55, 260.0, 240.0, tau = 0.008)),
            listOf(n(0.95, hp = 500.0, lp = 2600.0, tau = 0.0028), n(0.30, hp = 500.0, lp = 2600.0, tau = 0.0018, delay = 0.011)),
            0.0008, 0.044, 3200.0, 0.85)
        KeySoundStyle.BUBBLE -> Recipe(
            listOf(t(1.0, 260.0, 720.0, glide = 0.009, tau = 0.009), t(0.08, 520.0, 1440.0, glide = 0.009, tau = 0.006)),
            emptyList(), 0.003, 0.036, 3000.0, 0.80)
        else -> throw IllegalArgumentException("$style is not synthesized")
    }

    /** Delete a little lower; function keys lower and longer. */
    fun recipe(style: KeySoundStyle, kind: Kind): Recipe {
        val r = baseRecipe(style)
        val (pitch, decay, extra) = when (kind) {
            Kind.LETTER -> return r
            Kind.DELETE -> Triple(0.86, 1.0, 0.0)
            Kind.MODIFIER -> Triple(0.74, 1.2, 0.006)
        }
        return r.copy(
            tones = r.tones.map { it.copy(f0 = it.f0 * pitch, fEnd = it.fEnd * pitch, tau = it.tau * decay) },
            noises = r.noises.map { it.copy(lp = it.lp * pitch, tau = it.tau * decay) },
            duration = r.duration + extra)
    }

    /** Typewriter Return: the function-key clack plus a carriage-return bell. Other styles use the function-key sound. */
    fun returnRecipe(style: KeySoundStyle): Recipe? {
        if (style != KeySoundStyle.TYPEWRITER) return null
        val r = recipe(style, Kind.MODIFIER)
        return r.copy(tones = r.tones + listOf(t(0.9, 1568.0, 1568.0, tau = 0.08, delay = 0.012),
            t(0.25, 1568 * 2.76, 1568 * 2.76, tau = 0.02, delay = 0.012)), duration = 0.28, peak = 0.60)
    }

    /** VietTelex seeds by its own enum order (subtle 0, wood 1, mechanical 2, typewriter 3, bubble 4), kept so the clicks match. */
    fun seed(style: KeySoundStyle, kind: Kind): Int {
        val index = when (style) {
            KeySoundStyle.SUBTLE -> 0
            KeySoundStyle.WOOD -> 1
            KeySoundStyle.MECHANICAL -> 2
            KeySoundStyle.TYPEWRITER -> 3
            KeySoundStyle.BUBBLE -> 4
            else -> throw IllegalArgumentException("$style is not synthesized")
        }
        return (0x9E3779B9.toInt() * (index + 1)) xor (0x85EBCA6B.toInt() * (kind.ordinal + 1))
    }

    fun samples(style: KeySoundStyle, kind: Kind): FloatArray = render(recipe(style, kind), seed(style, kind))
    fun returnSamples(style: KeySoundStyle): FloatArray? = returnRecipe(style)?.let { render(it, seed(style, Kind.MODIFIER)) }

    private fun ramp(t: Double, a: Double): Double = if (a <= 0 || t >= a) 1.0 else 0.5 - 0.5 * cos(PI * t / a)

    fun render(r: Recipe, seed: Int): FloatArray {
        val sr = SAMPLE_RATE.toDouble()
        val count = (r.duration * sr).roundToInt()
        val out = DoubleArray(count)
        for (tone in r.tones) {
            var phase = 0.0
            val start = (tone.delay * sr).roundToInt()
            for (i in start until count) {
                val time = (i - start) / sr
                val f = tone.fEnd + (tone.f0 - tone.fEnd) * exp(-time / tone.glide)
                phase += 2 * PI * f / sr
                out[i] += tone.amp * sin(phase) * exp(-time / tone.tau) * ramp(time, r.attack)
            }
        }
        r.noises.forEachIndexed { layer, noise ->
            var state = seed xor (0x2545F491 * (layer + 1))
            if (state == 0) state = 0x12345678
            val hpA = exp(-2 * PI * noise.hp / sr)
            val lpA = exp(-2 * PI * noise.lp / sr)
            var hpIn = 0.0; var hpOut = 0.0; var lp1 = 0.0; var lp2 = 0.0
            val start = (noise.delay * sr).roundToInt()
            for (i in start until count) {
                val time = (i - start) / sr
                state = state xor (state shl 13); state = state xor (state ushr 17); state = state xor (state shl 5)
                val white = (state.toLong() and 0xFFFFFFFFL).toDouble() / 4294967295.0 * 2 - 1
                val hp = hpA * (hpOut + white - hpIn)
                hpIn = white; hpOut = hp
                lp1 = (1 - lpA) * hp + lpA * lp1
                lp2 = (1 - lpA) * lp1 + lpA * lp2
                out[i] += noise.amp * 2.5 * lp2 * exp(-time / noise.tau) * ramp(time, r.attack)
            }
        }
        val oA = exp(-2 * PI * r.outLP / sr)
        val dcA = exp(-2 * PI * 40 / sr)
        var y = 0.0; var dcIn = 0.0; var dcOut = 0.0
        val release = minOf(count, (0.003 * sr).toInt())
        var peak = 0.0
        for (i in 0 until count) {
            y = (1 - oA) * out[i] + oA * y
            dcOut = dcA * (dcOut + y - dcIn); dcIn = y
            var v = dcOut
            val fromEnd = count - 1 - i
            if (fromEnd < release) v *= 0.5 - 0.5 * cos(PI * fromEnd / release)
            out[i] = v
            peak = maxOf(peak, abs(v))
        }
        val norm = if (peak > 0) r.peak / peak else 0.0
        return FloatArray(count) { (out[it] * norm).toFloat() }
    }

    /** 16-bit mono PCM WAV: SoundPool only loads from files or descriptors. */
    fun wav(samples: FloatArray, sampleRate: Int = SAMPLE_RATE): ByteArray {
        val data = samples.size * 2
        val b = ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray()).putInt(36 + data).put("WAVE".toByteArray())
        b.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(1)
            .putInt(sampleRate).putInt(sampleRate * 2).putShort(2).putShort(16)
        b.put("data".toByteArray()).putInt(data)
        for (x in samples) b.putShort((x.coerceIn(-1f, 1f) * 32767f).toInt().toShort())
        return b.array()
    }
}
