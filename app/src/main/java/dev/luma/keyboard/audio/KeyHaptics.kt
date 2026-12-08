package dev.luma.keyboard.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Turns the strength setting into the cheapest vibration that still changes how a tap feels.
 * Ported from VietTelex `HapticStrength` (MIT, see licenses/VIETTELEX-MIT.txt):
 *  1. API 30+ with primitives: a TICK (≤ 70 %) or CLICK (> 70 %) composition, scaled. The HAL
 *     plays a tuned, actively braked waveform.
 *  2. Amplitude control only: a short one-shot, 7–16 ms, amplitude 26–255.
 *  3. Older ERM motors without amplitude control: only the length changes, 5–30 ms. A fixed
 *     length would feel the same at every percentage there.
 */
internal object HapticPlan {
    val RANGE = 10..100

    sealed interface Plan {
        data class Primitive(val tick: Boolean, val scale: Float) : Plan
        /** [amplitude] -1 means VibrationEffect.DEFAULT_AMPLITUDE. */
        data class OneShot(val ms: Long, val amplitude: Int) : Plan
    }

    fun clamp(percent: Int) = percent.coerceIn(RANGE)
    fun amplitude(percent: Int) = Math.round(clamp(percent) * 255f / 100f).coerceIn(1, 255)
    fun amplitudeDurationMs(percent: Int) = 6L + clamp(percent) / 10
    fun durationOnlyMs(percent: Int) = 5L + Math.round((clamp(percent) - 10) * 25f / 90f)

    fun primitiveScale(percent: Int): Pair<Boolean, Float> {
        val p = clamp(percent)
        return if (p <= 70) true to (0.3f + 0.7f * (p - 10) / 60f)
        else false to (0.4f + 0.6f * (p - 70) / 30f)
    }

    fun plan(percent: Int, sdk: Int, primitivesSupported: Boolean, amplitudeControl: Boolean): Plan = when {
        sdk >= 30 && primitivesSupported -> primitiveScale(percent).let { (tick, scale) -> Plan.Primitive(tick, scale) }
        amplitudeControl -> Plan.OneShot(amplitudeDurationMs(percent), amplitude(percent))
        else -> Plan.OneShot(durationOnlyMs(percent), -1)
    }
}

/** Key-tap vibration shared by the IME and the strength preview in Settings. Main thread only. */
internal class KeyVibrator(private val context: Context) {
    // Resolved on first use: the IME constructs this before its base context is attached.
    private val appContext by lazy { context.applicationContext }
    private var loaded = false
    private var vibrator: Vibrator? = null
    private var primitives = false
    private val cache = HashMap<Int, VibrationEffect>(4)

    private fun device(): Vibrator? {
        if (!loaded) {
            loaded = true
            vibrator = runCatching {
                if (Build.VERSION.SDK_INT >= 31) appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
                else @Suppress("DEPRECATION") appContext.getSystemService(Vibrator::class.java)
            }.getOrNull()?.takeIf { it.hasVibrator() }
            primitives = Build.VERSION.SDK_INT >= 30 && vibrator?.let {
                runCatching { it.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK, VibrationEffect.Composition.PRIMITIVE_CLICK) }.getOrDefault(false)
            } == true
        }
        return vibrator
    }

    private fun build(plan: HapticPlan.Plan): VibrationEffect = when (plan) {
        is HapticPlan.Plan.Primitive -> if (Build.VERSION.SDK_INT >= 30) VibrationEffect.startComposition()
            .addPrimitive(if (plan.tick) VibrationEffect.Composition.PRIMITIVE_TICK else VibrationEffect.Composition.PRIMITIVE_CLICK, plan.scale)
            .compose() else VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE)
        is HapticPlan.Plan.OneShot -> VibrationEffect.createOneShot(plan.ms, if (plan.amplitude < 0) VibrationEffect.DEFAULT_AMPLITUDE else plan.amplitude)
    }

    /** False when the phone has no vibrator; the caller then falls back to [systemTap]. */
    fun vibrate(percent: Int): Boolean {
        val device = device() ?: return false
        val p = HapticPlan.clamp(percent)
        val effect = cache[p] ?: build(HapticPlan.plan(p, Build.VERSION.SDK_INT, primitives, device.hasAmplitudeControl()))
            .also { if (cache.size > 8) cache.clear(); cache[p] = it }
        return runCatching { device.vibrate(effect) }.isSuccess
    }

    /** One tap through the view, or the system keyboard haptic when [system] is on or no motor is found. */
    fun tap(view: View?, percent: Int, system: Boolean) {
        if (system || !vibrate(percent)) systemTap(view)
    }

    companion object {
        /** The phone's own keyboard haptic. Silent when the user turned touch feedback off in system settings. */
        fun systemTap(view: View?) {
            view?.performHapticFeedback(if (Build.VERSION.SDK_INT >= 27) HapticFeedbackConstants.KEYBOARD_TAP else HapticFeedbackConstants.VIRTUAL_KEY, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
        }
    }
}
