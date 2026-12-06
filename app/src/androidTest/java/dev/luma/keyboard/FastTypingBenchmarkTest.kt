package dev.luma.keyboard

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.graphics.Point
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.luma.keyboard.debug.EditorFixtureActivity
import dev.luma.keyboard.settings.KeyboardPreferences
import dev.luma.keyboard.settings.LearningStore
import dev.luma.keyboard.settings.SettingsStore
import dev.luma.keyboard.settings.TypingOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs
import kotlin.math.roundToLong

@RunWith(AndroidJUnit4::class)
class FastTypingBenchmarkTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val raw = "tieengs vieetj chaof banj ddaay laf moojt baif kieerm thuwr ".repeat(4)
    private val expected = "tiếng việt chào bạn đây là một bài kiểm thử ".repeat(4)

    @Test fun telexAtTenTapsPerSecond() = benchmark(100.0, direct = true, overlap = false)

    @Test fun directTelexAt120Wpm() = benchmark(outputInterval(), direct = true, overlap = false)

    @Test fun directTelexAt120WpmWithThumbOverlap() =
        benchmark(outputInterval(), direct = true, overlap = true)

    @Test fun composingTelexAt120WpmWithThumbOverlap() =
        benchmark(outputInterval(), direct = false, overlap = true)

    private fun outputInterval() = 100.0 * (expected.length - 1) / (raw.length - 1)

    private fun benchmark(interval: Double, direct: Boolean, overlap: Boolean) {
        val ime = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        check(ime?.startsWith("${context.packageName}/") == true) { "Select TKeyboard before the test" }
        val store = SettingsStore(context)
        val original = runBlocking {
            check(!LearningStore(context).state.first().enabled) { "Disable personal learning for the benchmark" }
            store.preferences.first()
        }
        try {
            runBlocking {
                store.save(KeyboardPreferences(autoCap = false, options = TypingOptions(directTyping = direct)))
            }
            val intent = Intent(context, EditorFixtureActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ActivityScenario.launch<EditorFixtureActivity>(intent).use { scenario ->
                val centers = awaitKeyCenters()
                val taps = raw.map(centers::getValue)
                val downs = playTrace(taps, interval, overlap)

                instrumentation.waitForIdleSync()
                var actual = ""
                val timeout = SystemClock.uptimeMillis() + 1_000
                do {
                    scenario.onActivity { actual = it.editor.text.toString() }
                    if (actual == expected) break
                    SystemClock.sleep(20)
                } while (SystemClock.uptimeMillis() < timeout)

                val elapsed = downs.last() - downs.first()
                val tapsPerSecond = (raw.length - 1) * 1_000.0 / elapsed
                val equivalentWpm = (expected.length - 1) * 12_000.0 / elapsed
                val timingErrors = downs.mapIndexed { index, timestamp ->
                    abs(timestamp - downs.first() - plannedDown(index, interval, overlap))
                }.sorted()
                val p95Error = timingErrors[(timingErrors.size - 1) * 95 / 100]
                val edits = editDistance(expected, actual)
                val summary = "direct=$direct overlap=$overlap taps=${raw.length} " +
                    "expectedChars=${expected.length} actualChars=${actual.length} edits=$edits " +
                    "elapsedMs=$elapsed tapsPerSec=$tapsPerSecond outputWpmEquivalent=$equivalentWpm " +
                    "p95ScheduleErrorMs=$p95Error"
                instrumentation.sendStatus(0, Bundle().apply { putString("stream", "\n$summary\n") })
                assertTrue(summary, abs(elapsed - plannedDown(raw.lastIndex, interval, overlap)) < elapsed * 0.05)
                assertTrue(summary, p95Error <= 15)
                assertEquals("$summary keyCenters=$centers", expected, actual)
            }
        } finally {
            runBlocking { store.save(original) }
        }
    }

    private fun awaitKeyCenters(): Map<Char, Point> {
        val automation = instrumentation.uiAutomation
        automation.serviceInfo = automation.serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        val required = raw.toSet()
        val deadline = SystemClock.uptimeMillis() + 10_000
        val centers = mutableMapOf<Char, Point>()
        var previous: Map<Char, Point> = emptyMap()
        fun collect(node: AccessibilityNodeInfo) {
            val label = node.contentDescription?.toString() ?: node.text?.toString()
            val character = if (label?.startsWith("Dấu cách.") == true) ' ' else label?.singleOrNull()?.lowercaseChar()
            if (character != null && character in required && node.isVisibleToUser) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                if (!bounds.isEmpty) centers[character] = Point(bounds.centerX(), bounds.centerY())
            }
            for (index in 0 until node.childCount) node.getChild(index)?.let(::collect)
        }
        do {
            centers.clear()
            automation.windows.filter { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }
                .forEach { it.root?.let(::collect) }
            // Virtual keys can be discoverable while the IME window is still animating.
            if (centers.keys.containsAll(required) && centers == previous) return centers
            previous = centers.toMap()
            SystemClock.sleep(400)
        } while (SystemClock.uptimeMillis() < deadline)
        error("Could not locate IME keys ${required - centers.keys}")
    }

    private fun plannedDown(index: Int, interval: Double, overlap: Boolean): Long {
        // Keep the final down on the target cadence even when the trace ends with a pair.
        if (!overlap || index >= raw.length - 2) return (index * interval).roundToLong()
        return ((index / 2) * 2 * interval).roundToLong() + (index % 2) * 30L
    }

    private fun playTrace(taps: List<Point>, interval: Double, overlap: Boolean): List<Long> {
        val automation = instrumentation.uiAutomation
        val start = SystemClock.uptimeMillis() + 100
        val downs = mutableListOf<Long>()
        var downTime = 0L
        fun inject(offset: Long, action: Int, points: List<Point>): Long {
            val wait = start + offset - SystemClock.uptimeMillis()
            if (wait > 0) SystemClock.sleep(wait)
            val now = SystemClock.uptimeMillis()
            if (action == MotionEvent.ACTION_DOWN) downTime = now
            val properties = Array(points.size) { index ->
                MotionEvent.PointerProperties().apply { id = index; toolType = MotionEvent.TOOL_TYPE_FINGER }
            }
            val coordinates = Array(points.size) { index ->
                MotionEvent.PointerCoords().apply {
                    x = points[index].x.toFloat()
                    y = points[index].y.toFloat()
                    pressure = 1f
                    size = 1f
                }
            }
            val event = MotionEvent.obtain(
                downTime, now, action, points.size, properties, coordinates,
                0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0
            )
            try {
                check(automation.injectInputEvent(event, false)) { "Touch injection failed at ${downs.size} taps" }
            } finally {
                event.recycle()
            }
            return now
        }
        var index = 0
        while (index < taps.size) {
            val first = listOf(taps[index])
            val offset = plannedDown(index, interval, overlap)
            downs += inject(offset, MotionEvent.ACTION_DOWN, first)
            if (overlap && index < taps.size - 2) {
                val pair = first + taps[index + 1]
                val pointerIndex = 1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT
                downs += inject(offset + 30, MotionEvent.ACTION_POINTER_DOWN or pointerIndex, pair)
                inject(offset + 50, MotionEvent.ACTION_POINTER_UP or pointerIndex, pair)
                inject(offset + 65, MotionEvent.ACTION_UP, first)
                index += 2
            } else {
                inject(offset + 24, MotionEvent.ACTION_UP, first)
                index++
            }
        }
        return downs
    }

    private fun editDistance(expected: String, actual: String): Int {
        var previous = IntArray(actual.length + 1) { it }
        expected.forEachIndexed { row, target ->
            val next = IntArray(actual.length + 1)
            next[0] = row + 1
            actual.forEachIndexed { column, received ->
                next[column + 1] = minOf(
                    next[column] + 1,
                    previous[column + 1] + 1,
                    previous[column] + if (target == received) 0 else 1
                )
            }
            previous = next
        }
        return previous.last()
    }
}
