package dev.luma.keyboard

import android.content.ContextWrapper
import dev.luma.keyboard.audio.KeyVibrator
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class KeyVibratorInitTest {
    /** The IME builds KeyVibrator in a field initializer, before its base context is attached. */
    @Test fun constructingWithAnUnattachedContextDoesNotTouchIt() {
        KeyVibrator(ContextWrapper(null))
    }
}
