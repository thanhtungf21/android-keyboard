package dev.luma.keyboard

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.luma.keyboard.debug.EditorFixtureActivity
import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.settings.SettingsStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Run after manually enabling/selecting Luma. Never changes the user's default IME. */
@RunWith(AndroidJUnit4::class)
class ImeConnectedTest {
    private val instrumentation=InstrumentationRegistry.getInstrumentation()
    private val context=instrumentation.targetContext
    private fun find(label: String): AccessibilityNodeInfo? {
        fun descend(n: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if(n==null) return null
            if(n.text?.toString()==label || n.contentDescription?.toString()==label) return n
            for(i in 0 until n.childCount) { descend(n.getChild(i))?.let { return it } }
            return null
        }
        val automation=instrumentation.uiAutomation
        automation.serviceInfo=automation.serviceInfo.apply { flags=flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        return automation.windows.firstNotNullOfOrNull { descend(it.root) }
    }
    private fun waitForKey(label: String): AccessibilityNodeInfo {
        val end=SystemClock.uptimeMillis()+10000
        while(SystemClock.uptimeMillis()<end) { find(label)?.let { return it };SystemClock.sleep(100) }
        throw AssertionError("Không tìm thấy phím $label; cần chọn Luma và tắt trình đọc màn hình khác khi chạy test")
    }
    @Test fun selectedSystemImeComposesTelexInNativeEditor() {
        val current=Settings.Secure.getString(context.contentResolver,Settings.Secure.DEFAULT_INPUT_METHOD)
        assertTrue("Chọn Luma và Telex trước khi chạy",current?.startsWith("${context.packageName}/")==true)
        val intent=Intent(context,EditorFixtureActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ActivityScenario.launch<EditorFixtureActivity>(intent).use { scenario ->
            for(char in "tieengs") {
                assertTrue(waitForKey(char.toString()).performAction(AccessibilityNodeInfo.ACTION_CLICK))
                instrumentation.waitForIdleSync()
            }
            waitForKey("Dấu cách. Giữ để di chuyển con trỏ").performAction(AccessibilityNodeInfo.ACTION_CLICK)
            instrumentation.waitForIdleSync()
            scenario.onActivity { assertEquals("tiếng ",it.editor.text.toString().lowercase(java.util.Locale.ROOT)) }
        }
    }
    @Test fun telexEditsAndRestoresForeignKeysInNativeEditor() {
        val store = SettingsStore(context)
        val original = runBlocking { store.preferences.first() }
        try {
            for (direct in listOf(false, true)) {
                runBlocking {
                    store.save(original.copy(
                        language = InputLanguage.TELEX,
                        autoCap = false,
                        options = original.options.copy(directTyping = direct, restoreInvalidVietnamese = true, autoCorrection = false),
                    ))
                }
                val intent = Intent(context, EditorFixtureActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ActivityScenario.launch<EditorFixtureActivity>(intent).use { scenario ->
                    fun type(keys: String) {
                        for (key in keys) {
                            val label = if (key == ' ') "Dấu cách. Giữ để di chuyển con trỏ" else key.toString()
                            assertTrue(waitForKey(label).performAction(AccessibilityNodeInfo.ACTION_CLICK))
                            instrumentation.waitForIdleSync()
                        }
                    }
                    type("tuoiwro thuwongw thuowngw google")
                    scenario.onActivity { assertEquals("tuổi thuongw thuongw gôgle", it.editor.text.toString()) }
                    type(" ")
                    scenario.onActivity { assertEquals("tuổi thuongw thuongw google ", it.editor.text.toString()) }
                }
            }
        } finally {
            runBlocking { store.save(original) }
        }
    }
}
