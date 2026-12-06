package dev.luma.keyboard.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import dev.luma.keyboard.R
import dev.luma.keyboard.settings.KeySoundStyle

/** Owned by the IME or settings screen and called on the main thread. */
internal class KeyboardSounds(private val context: Context) {
    private data class Samples(val press: Int, val delete: Int)

    private val audio by lazy { context.getSystemService(AudioManager::class.java) }
    private val samples = mutableMapOf<KeySoundStyle, Samples>()
    private val loaded = mutableSetOf<Int>()
    private var pool: SoundPool? = null

    fun preload() {
        if (pool != null) return
        val player = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build())
            .build()
        pool = player
        player.setOnLoadCompleteListener { source, sample, status ->
            if (source === pool && status == 0) loaded.add(sample)
        }
        samples[KeySoundStyle.LIGHT] = Samples(
            player.load(context, R.raw.key_light_press, 1),
            player.load(context, R.raw.key_light_delete, 1),
        )
        samples[KeySoundStyle.DEEP] = Samples(
            player.load(context, R.raw.key_deep_press, 1),
            player.load(context, R.raw.key_deep_delete, 1),
        )
    }

    fun play(style: KeySoundStyle, volume: Int, delete: Boolean = false) {
        if (volume == 0 || audio.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        val pair = samples[style] ?: return
        val sample = if (delete) pair.delete else pair.press
        if (sample in loaded) {
            val gain = volume / 100f
            pool?.play(sample, gain, gain, 1, 0, 1f)
        }
    }

    fun close() {
        pool?.release()
        pool = null
        samples.clear()
        loaded.clear()
    }
}
