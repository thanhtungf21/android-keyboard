package dev.luma.keyboard.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.SystemClock
import dev.luma.keyboard.R
import dev.luma.keyboard.settings.KeySoundStyle

internal enum class KeySound { PRESS, SPACE, DELETE, RETURN }

/** Owned by the IME or settings screen and called on the main thread. */
internal class KeyboardSounds(private val context: Context) {
    private data class Samples(val press: Int, val delete: Int, val space: Int = press)

    private val audio by lazy { context.getSystemService(AudioManager::class.java) }
    private val samples = mutableMapOf<KeySoundStyle, Samples>()
    private val loaded = mutableSetOf<Int>()
    private var pool: SoundPool? = null
    private var ringerNormal = true
    private var ringerCheckedAt = Long.MIN_VALUE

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
        samples[KeySoundStyle.TKEYBOARD] = Samples(
            press = player.load(context, R.raw.key_tkeyboard_press, 1),
            delete = player.load(context, R.raw.key_tkeyboard_delete, 1),
            space = player.load(context, R.raw.key_tkeyboard_space, 1),
        )
        samples[KeySoundStyle.LIGHT] = Samples(
            player.load(context, R.raw.key_light_press, 1),
            player.load(context, R.raw.key_light_delete, 1),
        )
        samples[KeySoundStyle.DEEP] = Samples(
            player.load(context, R.raw.key_deep_press, 1),
            player.load(context, R.raw.key_deep_delete, 1),
        )
    }

    fun play(style: KeySoundStyle, volume: Int, key: KeySound = KeySound.PRESS) {
        if (volume == 0) return
        if (style == KeySoundStyle.SYSTEM) {
            // The system checks Touch sounds and the ringer itself; no SoundPool is needed.
            audio.playSoundEffect(systemEffect(key), volume / 100f)
            return
        }
        if (!ringerNormal()) return
        val styleSamples = samples[style] ?: return
        val sample = when (key) {
            KeySound.PRESS -> styleSamples.press
            KeySound.SPACE -> styleSamples.space
            KeySound.DELETE -> styleSamples.delete
            KeySound.RETURN -> styleSamples.press
        }
        if (sample in loaded) {
            val gain = volume / 100f
            pool?.play(sample, gain, gain, 1, 0, 1f)
        }
    }

    /** Stops a click that is still ringing when the keyboard hides. Samples stay loaded so the first key after showing sounds at once. */
    fun pause() {
        pool?.autoPause()
    }

    /** Ringer mode read at most once every 2 s rather than on every key. */
    private fun ringerNormal(): Boolean {
        val now = SystemClock.uptimeMillis()
        if (ringerCheckedAt == Long.MIN_VALUE || now - ringerCheckedAt >= RINGER_RECHECK_MS) {
            ringerCheckedAt = now
            ringerNormal = runCatching { audio.ringerMode == AudioManager.RINGER_MODE_NORMAL }.getOrDefault(true)
        }
        return ringerNormal
    }

    fun close() {
        pool?.release()
        pool = null
        samples.clear()
        loaded.clear()
    }

    companion object {
        const val RINGER_RECHECK_MS = 2_000L

        fun systemEffect(key: KeySound) = when (key) {
            KeySound.PRESS -> AudioManager.FX_KEYPRESS_STANDARD
            KeySound.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
            KeySound.DELETE -> AudioManager.FX_KEYPRESS_DELETE
            KeySound.RETURN -> AudioManager.FX_KEYPRESS_RETURN
        }
    }
}
