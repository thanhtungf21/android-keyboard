package dev.luma.keyboard

import android.media.AudioManager
import dev.luma.keyboard.audio.HapticPlan
import dev.luma.keyboard.audio.HapticPlan.Plan
import dev.luma.keyboard.audio.KeySound
import dev.luma.keyboard.audio.KeyboardSounds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyHapticsTest {
    @Test fun primitivesPickTickUpTo70PercentThenClick() {
        assertEquals(Plan.Primitive(true, 0.3f), HapticPlan.plan(10, 30, primitivesSupported = true, amplitudeControl = true))
        val top = HapticPlan.plan(70, 33, primitivesSupported = true, amplitudeControl = false) as Plan.Primitive
        assertEquals(true, top.tick)
        assertEquals(1f, top.scale, 1e-6f)
        val strong = HapticPlan.plan(100, 35, primitivesSupported = true, amplitudeControl = true) as Plan.Primitive
        assertEquals(false, strong.tick)
        assertEquals(1f, strong.scale, 1e-6f)
    }

    @Test fun primitivesNeedApi30() {
        assertEquals(Plan.OneShot(9, 89), HapticPlan.plan(35, 29, primitivesSupported = true, amplitudeControl = true))
    }

    @Test fun amplitudeMotorsGetShortPulsesWhoseStrengthFollowsThePercentage() {
        assertEquals(Plan.OneShot(7, 26), HapticPlan.plan(10, 35, primitivesSupported = false, amplitudeControl = true))
        assertEquals(Plan.OneShot(16, 255), HapticPlan.plan(100, 35, primitivesSupported = false, amplitudeControl = true))
    }

    @Test fun oldMotorsChangeOnlyTheLength() {
        assertEquals(Plan.OneShot(5, -1), HapticPlan.plan(10, 26, primitivesSupported = false, amplitudeControl = false))
        assertEquals(Plan.OneShot(30, -1), HapticPlan.plan(100, 26, primitivesSupported = false, amplitudeControl = false))
        val lengths = (10..100 step 5).map { (HapticPlan.plan(it, 26, false, false) as Plan.OneShot).ms }
        assertTrue(lengths.zipWithNext().all { (a, b) -> b >= a })
        assertTrue(lengths.last() > lengths.first())
    }

    @Test fun savedValuesOutsideTheRangeAreClamped() {
        assertEquals(HapticPlan.plan(10, 35, false, true), HapticPlan.plan(1, 35, false, true))
        assertEquals(HapticPlan.plan(100, 35, true, true), HapticPlan.plan(250, 35, true, true))
    }

    @Test fun systemSoundsMatchTheKeyKind() {
        assertEquals(AudioManager.FX_KEYPRESS_STANDARD, KeyboardSounds.systemEffect(KeySound.PRESS))
        assertEquals(AudioManager.FX_KEYPRESS_SPACEBAR, KeyboardSounds.systemEffect(KeySound.SPACE))
        assertEquals(AudioManager.FX_KEYPRESS_DELETE, KeyboardSounds.systemEffect(KeySound.DELETE))
        assertEquals(AudioManager.FX_KEYPRESS_RETURN, KeyboardSounds.systemEffect(KeySound.RETURN))
        assertEquals(AudioManager.FX_KEYPRESS_STANDARD, KeyboardSounds.systemEffect(KeySound.MODIFIER))
        assertEquals(0.25f, KeyboardSounds.gain(50), 1e-6f)
        assertEquals(1f, KeyboardSounds.gain(100), 1e-6f)
    }
}
