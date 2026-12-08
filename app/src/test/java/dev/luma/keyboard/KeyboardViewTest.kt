package dev.luma.keyboard

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.Insets
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import dev.luma.keyboard.engine.EditorPolicy
import dev.luma.keyboard.engine.InputLanguage
import dev.luma.keyboard.settings.KeyboardLayoutStyle
import dev.luma.keyboard.settings.KeyboardPreferences
import dev.luma.keyboard.settings.KeyboardTheme
import dev.luma.keyboard.settings.OneHand
import dev.luma.keyboard.settings.TypingOptions
import dev.luma.keyboard.ui.IosKeyboardView
import dev.luma.keyboard.ui.ImeInsetFrame
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="w393dp-h873dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class KeyboardViewTest {
    @Test fun bottomSpacingMovesKeysWhileGlobeStaysAboveSystemInsets() {
        val context = RuntimeEnvironment.getApplication()
        val frame = ImeInsetFrame(context)
        val keyboard = create()
        frame.addView(keyboard, android.widget.FrameLayout.LayoutParams(-1, -2))
        frame.onApplyWindowInsets(WindowInsets.Builder()
            .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, 24))
            .setInsets(WindowInsets.Type.captionBar(), Insets.of(0, 0, 0, 48))
            .build())
        fun measureFrame(height: Int) {
            frame.measure(View.MeasureSpec.makeMeasureSpec(786, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.AT_MOST))
            frame.layout(0, 0, frame.measuredWidth, frame.measuredHeight)
        }

        measureFrame(1200)
        val originalHeight = frame.measuredHeight
        fun globeFromBottom() = frame.height - center(keyboard, "Đổi ngôn ngữ").second
        fun rowFromBottom() = frame.height - center(keyboard, "q").second
        val originalGlobe = globeFromBottom()
        val originalRow = rowFromBottom()
        val originalBody = keyboard.movableHeightPx
        assertEquals(48, originalHeight - keyboard.height)
        keyboard.updateState(keyboard.preferences.copy(bottomSpacingDp = 32), keyboard.policy, false, false)
        measureFrame(1200)
        assertEquals(originalHeight + 64, frame.measuredHeight)
        assertEquals(originalBody, keyboard.movableHeightPx)
        assertEquals(originalGlobe, globeFromBottom(), 1f)
        assertEquals(originalRow + 64, rowFromBottom(), 1f)
        val keys = mutableListOf<String>()
        keyboard.onKey = { keys.add(it) }
        val (x, y) = center(keyboard, "Đổi ngôn ngữ")
        val gapY = originalBody + 32f
        event(keyboard, MotionEvent.ACTION_DOWN, x, gapY)
        event(keyboard, MotionEvent.ACTION_UP, x, gapY)
        assertTrue(keys.isEmpty())
        event(keyboard, MotionEvent.ACTION_DOWN, x, y)
        event(keyboard, MotionEvent.ACTION_UP, x, y)
        assertEquals(listOf("LANG"), keys)

        measureFrame(originalHeight + 10)
        assertEquals(originalHeight + 10, frame.measuredHeight)
        assertEquals(originalBody, keyboard.movableHeightPx)
        assertEquals(originalGlobe, globeFromBottom(), 1f)
    }

    @Test fun passwordFieldsLeaveTheSpaceBarBlank() {
        val view=create()
        fun labels()=(0..100).mapNotNull { view.accessibilityNodeProvider.createAccessibilityNodeInfo(it) }
            .mapNotNull { if(android.os.Build.VERSION.SDK_INT>=30) it.stateDescription?.toString() else null }
        for(type in listOf(0x81,0x91,0xe1)) {
            view.updateState(KeyboardPreferences(),EditorPolicy(type),false,false)
            assertEquals(listOf(""),labels())
        }
        view.updateState(KeyboardPreferences(),EditorPolicy(1),false,false)
        assertEquals(listOf("Tiếng Việt"),labels())
    }

    private fun create(width: Int=786, options: TypingOptions=TypingOptions()): IosKeyboardView {
        val c: Context=RuntimeEnvironment.getApplication()
        return IosKeyboardView(c).apply {
            updateState(KeyboardPreferences(options=options),EditorPolicy(1),false,false)
            measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1000,View.MeasureSpec.AT_MOST))
            layout(0,0,measuredWidth,measuredHeight)
        }
    }
    private fun event(v: IosKeyboardView,action: Int,x: Float,y: Float) {
        val e=MotionEvent.obtain(1,1,action,x,y,0);v.onTouchEvent(e);e.recycle()
    }
    private fun center(view: IosKeyboardView,label: String): Pair<Float,Float> {
        for(id in 0..100) {
            val node=view.accessibilityNodeProvider.createAccessibilityNodeInfo(id) ?: continue
            if(node.text?.toString()==label) {
                val bounds=android.graphics.Rect();node.getBoundsInScreen(bounds)
                return bounds.exactCenterX() to bounds.exactCenterY()
            }
        }
        error("Missing key $label")
    }
    @Test @Config(sdk=[26]) @GraphicsMode(GraphicsMode.Mode.LEGACY)
    fun api26SoftwareRenderingKeepsTypingAndCandidateUpdates() {
        val view=create(options=TypingOptions(suggestionStrip=true));val committed=mutableListOf<String>();view.onKey={committed.add(it)}
        view.setCandidates(listOf("xin","chào","bạn"))
        val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val (x,y)=center(view,"q")
        event(view,MotionEvent.ACTION_DOWN,x,y);view.draw(Canvas(bitmap))
        event(view,MotionEvent.ACTION_UP,x,y)
        assertEquals(listOf("q"),committed)
        view.updateState(view.preferences.copy(theme=KeyboardTheme.DARK),view.policy,true,true)
        view.draw(Canvas(bitmap))
        bitmap.recycle()
    }
    @Test fun tapsBesideTheInsetMiddleRowGoToTheEdgeKeys() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        fun bounds(label: String): android.graphics.Rect {
            for(id in 0..100) {
                val node=view.accessibilityNodeProvider.createAccessibilityNodeInfo(id) ?: continue
                if(node.text?.toString()==label) return android.graphics.Rect().also(node::getBoundsInScreen)
            }
            error("Missing key $label")
        }
        val a=bounds("a");val l=bounds("l");val q=bounds("q")
        assertTrue("middle row should be inset",a.left>q.left+4)
        event(view,MotionEvent.ACTION_DOWN,q.left+2f,a.exactCenterY());event(view,MotionEvent.ACTION_UP,q.left+2f,a.exactCenterY())
        event(view,MotionEvent.ACTION_DOWN,view.width-3f,l.exactCenterY());event(view,MotionEvent.ACTION_UP,view.width-3f,l.exactCenterY())
        assertEquals(listOf("a","l"),keys)
    }
    @Test fun nearestKeyFallbackStaysInsideTheKeyRows() {
        val rects=listOf(floatArrayOf(10f,0f,30f,40f),floatArrayOf(30f,0f,50f,40f),floatArrayOf(20f,40f,40f,80f),floatArrayOf(0f,100f,20f,130f))
        fun near(x: Float,y: Float)=dev.luma.keyboard.ui.KeyHit.nearest(rects.size,{rects[it][0]},{rects[it][1]},{rects[it][2]},{rects[it][3]},x,y,0f,80f,5f)
        assertEquals(0,near(2f,20f))      // margin left of the first key
        assertEquals(2,near(12f,60f))     // inset row: same-row key beats the row above
        assertEquals(2,near(48f,70f))
        assertEquals(-1,near(2f,90f))     // below the rows: footer tool is never a fallback
        assertEquals(-1,near(2f,-1f))     // suggestion strip
        assertEquals(-1,near(70f,20f))    // beyond reach (max(5, .6*20)=12)
    }
    @Test fun liftToUpperRowGivesTheGapBelowARowToThatRow() {
        fun lift(y: Float)=dev.luma.keyboard.ui.KeyHit.liftToUpperRow(y,100f,300f,10f,6f)
        assertEquals(105f,lift(115f),0f)  // moves up by the drawn inset
        assertEquals(100f,lift(103f),0f)  // never above the first row
        assertEquals(294f,lift(304f),0f)  // just under the last row still hits it
        assertEquals(307f,lift(307f),0f)  // past the allowed reach: unchanged, stays dead
        assertEquals(50f,lift(50f),0f)    // suggestion strip untouched
    }
    @Test fun gboardStyleGivesTheRowGapToTheUpperKeyAndIosSplitsIt() {
        // Taps at D's x: once on the row above, once just inside the top of D's cell (the drawn gap under that row).
        fun typed(style: KeyboardLayoutStyle): Pair<String,String> {
            val view=create(options=TypingOptions(layoutStyle=style,smartTouch=false));val keys=mutableListOf<String>();view.onKey={keys.add(it)}
            val (_,ey)=center(view,"e");val (dx,dy)=center(view,"d")
            for(y in listOf(ey,(ey+dy)/2+2f)) { event(view,MotionEvent.ACTION_DOWN,dx,y);event(view,MotionEvent.ACTION_UP,dx,y) }
            return keys[0] to keys[1]
        }
        val (gboardUpper,gboardGap)=typed(KeyboardLayoutStyle.GBOARD)
        assertEquals(gboardUpper,gboardGap)
        assertEquals("d",typed(KeyboardLayoutStyle.IOS).second)
    }
    @Test fun tapCommitsExactlyOnceAndCancelDoesNotCommit() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        val (x,y)=center(view,"q")
        event(view,MotionEvent.ACTION_DOWN,x,y);assertTrue(keys.isEmpty())
        event(view,MotionEvent.ACTION_UP,x,y);assertEquals(listOf("q"),keys)
        event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_CANCEL,x,y)
        assertEquals(listOf("q"),keys)
    }
    @Test fun characterPreviewFloatsAboveTopRowAndKeepsTypingFocus() {
        Robolectric.buildActivity(Activity::class.java).setup().use { controller ->
            val activity = controller.get()
            val view = IosKeyboardView(activity).apply { glass = true }
            val host = FrameLayout(activity).apply { addView(view, FrameLayout.LayoutParams(786,-2)) }
            activity.setContentView(host)
            host.measure(View.MeasureSpec.makeMeasureSpec(786, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1400, View.MeasureSpec.EXACTLY))
            host.layout(0,300,786,1700)
            val q = checkNotNull(view.accessibilityNodeProvider.createAccessibilityNodeInfo(0))
            val bounds = Rect().also(q::getBoundsInParent)
            val x = bounds.exactCenterX()
            val y = bounds.exactCenterY()
            event(view,MotionEvent.ACTION_DOWN,x,y)
            val popup = shadowOf(RuntimeEnvironment.getApplication()).latestPopupWindow
            assertTrue(popup.isShowing)
            assertFalse(popup.isTouchable)
            assertFalse(popup.isFocusable)
            assertEquals("q",(popup.contentView as TextView).text.toString())
            val location = IntArray(2).also(view::getLocationInWindow)
            val window = popup.contentView.rootView.layoutParams as WindowManager.LayoutParams
            assertTrue(window.y + window.height / 2 < location[1] + bounds.top)
            event(view,MotionEvent.ACTION_CANCEL,x,y)
            assertFalse(popup.isShowing)
            view.updateState(view.preferences.copy(preview=false),view.policy,false,false)
            event(view,MotionEvent.ACTION_DOWN,x,y)
            assertFalse(popup.isShowing)
            event(view,MotionEvent.ACTION_CANCEL,x,y)
        }
    }
    @Test fun spaceLongPressEntersCursorModeWithoutInsertingSpace() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        val (x,y)=center(view,"Dấu cách. Giữ để di chuyển con trỏ")
        event(view,MotionEvent.ACTION_DOWN,x,y)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(430))
        event(view,MotionEvent.ACTION_MOVE,x+60,y);event(view,MotionEvent.ACTION_UP,x+60,y)
        assertTrue(keys.contains("CURSOR_START"));assertTrue(keys.any { it.startsWith("CURSOR:") });assertFalse(keys.contains("SPACE"))
    }
    @Test fun spaceShowsTheCurrentLanguageInTheAddressBar() {
        val view = create(options = TypingOptions(ios26Style = true, suggestionStrip = false))
        val addressBar = EditorPolicy(android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI)
        val prefs = view.preferences.copy(theme = KeyboardTheme.DARK)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        fun render(language: InputLanguage, label: String): List<Int> {
            view.updateState(prefs.copy(language = language), addressBar, false, false)
            val space = (0..100).asSequence()
                .mapNotNull(view.accessibilityNodeProvider::createAccessibilityNodeInfo)
                .first { it.text?.toString() == "Dấu cách. Giữ để di chuyển con trỏ" }
            assertEquals(label, space.stateDescription.toString())
            val bounds = Rect().also(space::getBoundsInScreen)
            view.draw(Canvas(bitmap))
            return (bounds.centerY() - 14..bounds.centerY() + 14).flatMap { y ->
                (bounds.centerX() - 45..bounds.centerX() + 45).map { x -> bitmap.getPixel(x, y) }
            }
        }
        val telex = render(InputLanguage.TELEX, "Tiếng Việt")
        assertEquals(telex, render(InputLanguage.VNI, "Tiếng Việt"))
        assertNotEquals(telex, render(InputLanguage.ENGLISH, "English"))
        bitmap.recycle()
    }
    @Test fun compactReturnTapAndHoldDoDifferentActions() {
        val view = create()
        val prefs = view.preferences
        val compactPrefs = prefs.copy(options = prefs.options.copy(layoutStyle = KeyboardLayoutStyle.LABAN))
        view.updateState(compactPrefs, EditorPolicy(1), false, false)
        val actions = mutableListOf<String>()
        view.onKey = { actions.add(it) }
        val (x, y) = center(view, "Xuống dòng")
        event(view, MotionEvent.ACTION_DOWN, x, y)
        event(view, MotionEvent.ACTION_UP, x, y)
        assertEquals(listOf("RETURN"), actions)
        val (modeX, modeY) = center(view, "123")
        event(view, MotionEvent.ACTION_DOWN, modeX, modeY)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        event(view, MotionEvent.ACTION_UP, modeX, modeY)
        assertEquals(listOf("RETURN", "SETTINGS"), actions)
        view.updateState(compactPrefs.copy(options = compactPrefs.options.copy(emojiKey = false)), EditorPolicy(1), false, false)
        event(view, MotionEvent.ACTION_DOWN, x, y)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        event(view, MotionEvent.ACTION_UP, x, y)
        assertEquals(listOf("RETURN", "SETTINGS", "RETURN"), actions)
        view.updateState(compactPrefs, EditorPolicy(1), false, false)
        event(view, MotionEvent.ACTION_DOWN, x, y)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        event(view, MotionEvent.ACTION_UP, x, y)
        assertEquals(listOf("RETURN", "SETTINGS", "RETURN", "FINISH"), actions)
        center(view, "Tìm emoji")
    }
    @Test fun sharedCommaTapsNormallyAndOpensEmojiOnHoldOrAccessibleLongClick() {
        for (style in KeyboardLayoutStyle.entries) {
            val view = create(options = TypingOptions(
                commaKey = style != KeyboardLayoutStyle.GBOARD, emojiKey = true, layoutStyle = style, longPressSymbols = false
            ))
            val actions = mutableListOf<String>()
            view.onKey = { actions.add(it) }
            val (x, y) = center(view, ",")
            event(view, MotionEvent.ACTION_DOWN, x, y)
            event(view, MotionEvent.ACTION_UP, x, y)
            assertEquals(listOf(","), actions)
            event(view, MotionEvent.ACTION_DOWN, x, y)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
            center(view, "Tìm emoji")
            event(view, MotionEvent.ACTION_UP, x, y)
            assertEquals(listOf(",", "FINISH"), actions)

            view.resetTouchState()
            val provider = view.accessibilityNodeProvider
            val commaId = (0..100).first { provider.createAccessibilityNodeInfo(it)?.text?.toString() == "," }
            val comma = checkNotNull(provider.createAccessibilityNodeInfo(commaId))
            val longClick = android.view.accessibility.AccessibilityNodeInfo.ACTION_LONG_CLICK
            assertTrue(comma.isLongClickable)
            assertEquals("Mở emoji", comma.actionList.single { it.id == longClick }.label.toString())
            assertTrue(provider.performAction(commaId, longClick, null))
            center(view, "Tìm emoji")
            assertEquals(listOf(",", "FINISH", "FINISH"), actions)
        }
    }
    @Test fun gboardKeepsToolsBelowTheKeysAndShowsSuggestionsWhenEnabled() {
        val view = create(options = TypingOptions(
            layoutStyle = KeyboardLayoutStyle.GBOARD, clipboardEnabled = true, voiceEnabled = true
        ))
        val (_, qY) = center(view, "q")
        assertEquals(center(create(), "q").second, qY)
        val (_, commaY) = center(view, ",")
        assertTrue(center(view, "Bảng nhớ tạm").second > commaY)
        assertTrue(center(view, "Nhập bằng giọng nói").second > commaY)

        val prefs = view.preferences
        view.updateState(prefs.copy(options = prefs.options.copy(suggestionStrip = true)), view.policy, false, false)
        view.setCandidates(listOf("xin", "chào"))
        assertTrue(center(view, "q").second > qY)
        assertTrue(center(view, "xin").second < center(view, "q").second)
    }
    @Test fun slidingOnSpaceEntersTrackpadImmediatelyAndEndsOnRelease() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        val (x,y)=center(view,"Dấu cách. Giữ để di chuyển con trỏ")
        event(view,MotionEvent.ACTION_DOWN,x,y)
        event(view,MotionEvent.ACTION_MOVE,x+40,y);event(view,MotionEvent.ACTION_MOVE,x+120,y)
        event(view,MotionEvent.ACTION_MOVE,x-60,y);event(view,MotionEvent.ACTION_UP,x-60,y)
        assertEquals("CURSOR_START",keys.first());assertEquals("CURSOR_END",keys.last());assertFalse(keys.contains("SPACE"))
        val moves=keys.filter { it.startsWith("CURSOR:") }.map { it.substringAfter(':').toInt() }
        assertTrue(moves.any { it>0 });assertTrue(moves.any { it<0 })
        keys.clear();event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_UP,x,y);assertEquals(listOf("SPACE"),keys)
    }
    @Test fun trackpadMovesBetweenLinesWhenDraggingUpAndDown() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        val (x,y)=center(view,"Dấu cách. Giữ để di chuyển con trỏ")
        event(view,MotionEvent.ACTION_DOWN,x,y)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(430))
        event(view,MotionEvent.ACTION_MOVE,x,y-60);event(view,MotionEvent.ACTION_MOVE,x,y-140)
        event(view,MotionEvent.ACTION_MOVE,x,y+40);event(view,MotionEvent.ACTION_UP,x,y+40)
        val lines=keys.filter { it.startsWith("CURSOR_V:") }.map { it.substringAfter(':').toInt() }
        assertTrue("up then down: $keys",lines.any { it<0 } && lines.any { it>0 })
        assertFalse(keys.contains("SPACE"));assertEquals("CURSOR_END",keys.last())
    }
    @Test fun spaceAfterASymbolReturnsToLettersButSpaceAloneStays() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        fun tap(label: String){ val (x,y)=center(view,label);event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_UP,x,y) }
        fun labels()=(0..100).mapNotNull { view.accessibilityNodeProvider.createAccessibilityNodeInfo(it)?.text?.toString() }
        tap("123");assertTrue("numbers shown","1" in labels())
        tap("Dấu cách. Giữ để di chuyển con trỏ");assertTrue("space alone keeps numbers","1" in labels())
        tap("?");tap("Dấu cách. Giữ để di chuyển con trỏ")
        assertFalse("back to letters","1" in labels());assertTrue("q" in labels() || "Q" in labels())
        assertEquals(listOf("SPACE","?","SPACE"),keys)
    }
    @Test fun holdDeleteRepeatsAndStopsAfterRelease() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        val feedback = mutableListOf<Pair<String, Boolean>>()
        view.onFeedback = { key, repeat -> feedback.add(key to repeat) }
        val (x,y)=center(view,"Xóa")
        event(view,MotionEvent.ACTION_DOWN,x,y)
        assertEquals(listOf("DELETE" to false), feedback)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        event(view,MotionEvent.ACTION_UP,x,y)
        val count=keys.count { it=="DELETE" };assertTrue(count>=3)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300))
        assertEquals(count,keys.count { it=="DELETE" })
        assertEquals(List(count) { "DELETE" to (it > 0) }, feedback)
    }
    @Test fun deleteInBackGestureBandActsOnLiftAndIgnoresCancelledSwipes() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        val feedback = mutableListOf<Pair<String, Boolean>>()
        view.onFeedback = { key, repeat -> feedback.add(key to repeat) }
        view.gestureInsets={0 to view.resources.displayMetrics.widthPixels}
        val (x,y)=center(view,"Xóa")
        // Tap: nothing on touch-down, one delete on lift.
        event(view,MotionEvent.ACTION_DOWN,x,y);assertEquals(emptyList<String>(),keys);assertEquals(emptyList<Pair<String,Boolean>>(),feedback)
        event(view,MotionEvent.ACTION_UP,x,y);assertEquals(listOf("DELETE"),keys);assertEquals(listOf("DELETE" to false),feedback)
        // The system takes the swipe as Back: cancelled, nothing deleted.
        keys.clear();event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_CANCEL,x,y)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500));assertEquals(emptyList<String>(),keys)
        // A swipe inward that the system did not cancel types neither ⌫ nor the key it ends on.
        event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_MOVE,x-120,y);event(view,MotionEvent.ACTION_UP,x-120,y)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500));assertEquals(emptyList<String>(),keys)
        // Holding still repeats.
        feedback.clear();event(view,MotionEvent.ACTION_DOWN,x,y);shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500));event(view,MotionEvent.ACTION_UP,x,y)
        val count=keys.count { it=="DELETE" };assertTrue(count>=3);assertEquals(List(count) { "DELETE" to (it > 0) }, feedback)
    }
    @Test fun deleteOutsideGestureBandStillActsOnTouchDown() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        view.gestureInsets={0 to 1}
        val (x,y)=center(view,"Xóa")
        event(view,MotionEvent.ACTION_DOWN,x,y);assertEquals(listOf("DELETE"),keys)
        event(view,MotionEvent.ACTION_UP,x,y);assertEquals(listOf("DELETE"),keys)
    }
    @Test fun passwordLongPressNeverShowsAlternateGlyph() {
        val view=create();view.updateState(KeyboardPreferences(),EditorPolicy(0x81),false,false)
        val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        val (x,y)=center(view,"a")
        event(view,MotionEvent.ACTION_DOWN,x,y)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        event(view,MotionEvent.ACTION_UP,x,y)
        assertEquals(listOf("a"),keys)
    }
    @Test fun overlappingThumbsKeepDownOrderWhenReleasedInReverse() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        val (qx,qy)=center(view,"q");val (wx,wy)=center(view,"w")
        event(view,MotionEvent.ACTION_DOWN,qx,qy)
        fun multi(action: Int) {
            val props=arrayOf(MotionEvent.PointerProperties().apply { id=0;toolType=MotionEvent.TOOL_TYPE_FINGER },MotionEvent.PointerProperties().apply { id=1;toolType=MotionEvent.TOOL_TYPE_FINGER })
            val coords=arrayOf(MotionEvent.PointerCoords().apply { x=qx;y=qy;pressure=1f;size=1f },MotionEvent.PointerCoords().apply { x=wx;y=wy;pressure=1f;size=1f })
            val e=MotionEvent.obtain(1,2,action,2,props,coords,0,0,1f,1f,0,0,0,0);view.onTouchEvent(e);e.recycle()
        }
        multi(MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT))
        multi(MotionEvent.ACTION_POINTER_UP or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT))
        event(view,MotionEvent.ACTION_UP,qx,qy)
        assertEquals(listOf("q","w"),keys)
    }
    @Test fun renderBothThemesAndOneHandFromRealView() {
        val view=create()
        val dir=File("build/test-screenshots").apply { mkdirs() }
        for((name,p) in listOf("keyboard-light" to KeyboardPreferences(theme=KeyboardTheme.LIGHT),"keyboard-dark" to KeyboardPreferences(theme=KeyboardTheme.DARK),"keyboard-one-hand" to KeyboardPreferences(oneHand=OneHand.RIGHT))) {
            view.updateState(p,EditorPolicy(1),false,false)
            val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            File(dir,"$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
            assertTrue(bitmap.getPixel(0,0)!=0)
            bitmap.recycle()
        }
    }
    @Test @Config(qualifiers="w375dp-h812dp-xhdpi") fun smallPhoneKeysRemainInsideView() {
        val view=create(750)
        val provider=view.accessibilityNodeProvider
        for(i in 0 until 35) {
            val node=provider.createAccessibilityNodeInfo(i) ?: continue
            val bounds=android.graphics.Rect();node.getBoundsInScreen(bounds)
            assertTrue(bounds.left>=0);assertTrue(bounds.right<=view.width)
        }
    }
    @Test @Config(qualifiers="w873dp-h393dp-land-xhdpi") fun landscapeRendersAtCompactHeight() {
        val view=create(1746)
        val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap));assertTrue(view.height<600)
        File("build/test-screenshots/keyboard-landscape.png").apply { parentFile?.mkdirs() }
            .outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        bitmap.recycle()
    }
    @Test fun toolsSitInTheBottomRowBesideTheGlobeNeverAboveTheKeys() {
        val view=create();val keys=mutableListOf<String>();view.onKey={keys.add(it)}
        fun nodes()=(0..100).mapNotNull { view.accessibilityNodeProvider.createAccessibilityNodeInfo(it)?.let { n -> (n.text?.toString() ?: "") to android.graphics.Rect().also { r -> n.getBoundsInScreen(r) } } }
        view.setCandidates(listOf("là","và","có"))
        assertTrue(nodes().none { it.first in listOf("Dịch văn bản","Nhập bằng giọng nói","là","và","có") })
        for(strip in listOf(false,true)) {
            view.updateState(KeyboardPreferences(options=TypingOptions(suggestionStrip=strip,clipboardEnabled=true,voiceEnabled=true,translationEnabled=true)),EditorPolicy(1),false,false)
            if(strip)view.setCandidates(listOf("là","và","có"))
            val all=nodes();val globe=all.first { it.first=="Đổi ngôn ngữ" }.second;val q=all.first { it.first=="q" || it.first=="Q" }.second
            for(label in listOf("Dịch văn bản","Bảng nhớ tạm","Nhập bằng giọng nói")) {
                val b=all.first { it.first==label }.second
                assertEquals(label,globe.centerY(),b.centerY());assertTrue("$label below the keys",b.top>q.bottom)
            }
            assertFalse(all.any { it.first.startsWith("Công cụ") })
        }
        val (tx,ty)=center(view,"Dịch văn bản");event(view,MotionEvent.ACTION_DOWN,tx,ty);event(view,MotionEvent.ACTION_UP,tx,ty)
        assertEquals(listOf("TRANSLATE"),keys)
    }
    @Test fun hanziHandwritingIsOnlyAvailableInChineseTextFields() {
        val view=create()
        fun labels()=(0..100).mapNotNull { view.accessibilityNodeProvider.createAccessibilityNodeInfo(it)?.text?.toString() }
        for(language in dev.luma.keyboard.engine.InputLanguage.entries) {
            view.updateState(KeyboardPreferences(language=language,options=dev.luma.keyboard.settings.TypingOptions(suggestionStrip=false)),EditorPolicy(1),false,false)
            if(labels().any { it.startsWith("Công cụ:") }) { val (x,y)=center(view,"Công cụ: dịch, bảng nhớ tạm, giọng nói");event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_UP,x,y) }
            assertEquals(language.name,language==dev.luma.keyboard.engine.InputLanguage.CHINESE_PINYIN,"Viết tay chữ Hán" in labels())
        }
        view.updateState(KeyboardPreferences(language=dev.luma.keyboard.engine.InputLanguage.CHINESE_PINYIN),EditorPolicy(0x81),false,false)
        assertFalse("Viết tay chữ Hán" in labels())
    }
    @Test @Config(qualifiers="w873dp-h393dp-land-xhdpi") fun landscapeCentersBothOneHandPreferencesAndKeepsAllKeysInside() {
        val view=create(1746)
        for(side in OneHand.entries) {
            view.updateState(KeyboardPreferences(oneHand=side),EditorPolicy(1),false,false)
            view.measure(View.MeasureSpec.makeMeasureSpec(1746,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(786,View.MeasureSpec.AT_MOST))
            view.layout(0,0,view.measuredWidth,view.measuredHeight)
            assertTrue("Leave space for the editor",view.height<=420)
            val nodes=(0..100).mapNotNull { view.accessibilityNodeProvider.createAccessibilityNodeInfo(it)?.let { n -> (n.text?.toString() ?: "") to android.graphics.Rect().also { n.getBoundsInScreen(it) } } }
            val bounds=nodes.map { it.second }
            assertTrue(bounds.all { it.left>=0 && it.right<=view.width && it.top>=0 && it.bottom<=view.height })
            val board=nodes.filter { it.first.length==1 }.map { it.second }
            val left=board.minOf { it.left };val right=board.maxOf { it.right }
            assertTrue("Centered in landscape",kotlin.math.abs(left-(view.width-right))<=2)
            assertTrue("iPhone-style side margins",left>view.width*.08f)
            val globe=nodes.first { it.first=="Đổi ngôn ngữ" }.second;val space=nodes.first { it.first.startsWith("dấu cách") || it.first=="Dấu cách. Giữ để di chuyển con trỏ" }.second
            assertTrue("Globe sits below the space row",globe.top>=space.bottom && globe.right<=left)
        }
        val originalGlobe = view.height - center(view, "Đổi ngôn ngữ").second
        val originalRow = view.height - center(view, "q").second
        view.updateState(view.preferences.copy(bottomSpacingDp = 16), view.policy, false, false)
        view.measure(View.MeasureSpec.makeMeasureSpec(1746, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(786, View.MeasureSpec.AT_MOST))
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        assertEquals(originalGlobe, view.height - center(view, "Đổi ngôn ngữ").second, 1f)
        assertEquals(originalRow + 32, view.height - center(view, "q").second, 1f)
    }
    @Test fun glideProducesOneStrokeWithoutCommittingCrossedLettersAndPasswordRejectsIt() {
        val view=create();val keys=mutableListOf<String>();val strokes=mutableListOf<List<dev.luma.keyboard.engine.StrokePoint>>()
        view.onKey={keys.add(it)};view.onGlide={strokes.add(it)}
        fun gesture() {
            val (hx,hy)=center(view,"h");val (ex,ey)=center(view,"e");val (lx,ly)=center(view,"l");val (ox,oy)=center(view,"o")
            event(view,MotionEvent.ACTION_DOWN,hx,hy)
            event(view,MotionEvent.ACTION_MOVE,ex,ey);event(view,MotionEvent.ACTION_MOVE,lx,ly);event(view,MotionEvent.ACTION_MOVE,ox,oy)
            event(view,MotionEvent.ACTION_UP,ox,oy)
        }
        gesture();assertEquals(1,strokes.size);assertTrue(keys.isEmpty())
        view.updateState(KeyboardPreferences(),EditorPolicy(0x81),false,false)
        gesture();assertEquals(1,strokes.size)
    }
    @Test fun numberPageResizesWhenCandidateStripDisappearsAndNewEditorStartsWithLetters() {
        val view=create(options=TypingOptions(suggestionStrip=true));val originalHeight=view.height
        val (x,y)=center(view,"123");event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_UP,x,y)
        assertTrue(view.isLayoutRequested)
        view.measure(View.MeasureSpec.makeMeasureSpec(786,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1000,View.MeasureSpec.AT_MOST))
        view.layout(0,0,view.measuredWidth,view.measuredHeight)
        assertTrue(view.height<originalHeight)
        val emitted=mutableListOf<String>();view.onKey={emitted.add(it)}
        val (sixX,sixY)=center(view,"6");event(view,MotionEvent.ACTION_DOWN,sixX,sixY);event(view,MotionEvent.ACTION_UP,sixX,sixY)
        assertEquals(listOf("6"),emitted)
        view.resetTouchState();assertEquals(dev.luma.keyboard.ui.LayoutMode.LETTERS,view.mode)
    }
    @Test fun emojiSearchHasLargeTopTargetKeepsQueryOutOfEditorAndClosesToGrid() {
        val view=create();view.repository=dev.luma.keyboard.emoji.EmojiRepository.load(RuntimeEnvironment.getApplication())
        view.setCandidates(listOf("stale suggestion"))
        val emitted=mutableListOf<String>();view.onKey={emitted.add(it)}
        fun tap(label: String) { val (x,y)=center(view,label);event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_UP,x,y) }
        fun layout() { view.measure(View.MeasureSpec.makeMeasureSpec(786,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1400,View.MeasureSpec.AT_MOST));view.layout(0,0,view.measuredWidth,view.measuredHeight) }
        tap("Emoji");layout();tap("Tìm emoji");layout()
        val labels=(0..100).mapNotNull { view.accessibilityNodeProvider.createAccessibilityNodeInfo(it)?.text?.toString() }
        assertFalse(labels.contains("stale suggestion"));assertFalse(labels.contains("Đổi ngôn ngữ"))
        for(c in "heart")tap(c.toString())
        assertEquals(listOf("FINISH"),emitted)
        tap("❤️");assertEquals("EMOJI:❤️",emitted.last())
        tap("Đóng tìm emoji");layout();assertEquals(dev.luma.keyboard.ui.LayoutMode.EMOJI,view.mode)
        val (_,y)=center(view,"Tìm emoji");assertTrue(y<100)
        tap("ABC");assertEquals(dev.luma.keyboard.ui.LayoutMode.LETTERS,view.mode)
    }
    @Test fun emojiSearchUnderstandsTelexKeysAndKeepsQueryAfterPick() {
        val view=create();view.repository=dev.luma.keyboard.emoji.EmojiRepository.load(RuntimeEnvironment.getApplication())
        val emitted=mutableListOf<String>();view.onKey={emitted.add(it)}
        fun tap(label: String) { val (x,y)=center(view,label);event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_UP,x,y) }
        fun layout() { view.measure(View.MeasureSpec.makeMeasureSpec(786,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1400,View.MeasureSpec.AT_MOST));view.layout(0,0,view.measuredWidth,view.measuredHeight) }
        fun results()=(0..100).mapNotNull { view.accessibilityNodeProvider.createAccessibilityNodeInfo(it) }.filter { it.text?.toString()?.firstOrNull()?.isLetter()==false && it.text.length<=8 }.map { it.text.toString() }
        tap("Emoji");layout();tap("Tìm emoji");layout()
        for(c in "khocs")tap(c.toString())
        assertEquals("😭",results().first())
        tap("😭");tap("😭")
        assertEquals(listOf("EMOJI:😭","EMOJI:😭"),emitted.filter { it.startsWith("EMOJI:") })
        assertEquals("😭",results().first())
    }
    @Test fun emojiCategoryTabsSwitchContentAndHorizontalDragDoesNotInsertText() {
        val view=create();val out=mutableListOf<String>();view.onKey=out::add
        val entries=listOf(1 to "😀",2 to "👋",4 to "🐵",5 to "🍇",6 to "🌍",7 to "🎃",8 to "👓",9 to "🏧",10 to "🏁")
        view.repository=dev.luma.keyboard.emoji.EmojiRepository(entries.map {dev.luma.keyboard.emoji.EmojiEntry(it.second,it.first,"")})
        fun layout(){view.measure(View.MeasureSpec.makeMeasureSpec(786,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1300,View.MeasureSpec.AT_MOST));view.layout(0,0,view.measuredWidth,view.measuredHeight)}
        fun tap(label: String){val(x,y)=center(view,label);event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_UP,x,y)}
        tap("Emoji");layout();assertEquals(listOf("FINISH"),out)
        tap("Động vật và thiên nhiên")
        assertNotNull(center(view,"🐵"))
        val (x,y)=center(view,"Đồ ăn")
        event(view,MotionEvent.ACTION_DOWN,x,y)
        for(delta in 10..280 step 10)event(view,MotionEvent.ACTION_MOVE,x-delta,y)
        event(view,MotionEvent.ACTION_UP,x-280,y)
        assertEquals(listOf("FINISH"),out)
        val provider=view.accessibilityNodeProvider
        for((id,glyph)in entries) {
            val label=view.repository!!.groups[id]
            val index=(0..100).first {provider.createAccessibilityNodeInfo(it)?.text?.toString()==label}
            assertTrue(provider.performAction(index,android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK,null))
            assertTrue(provider.createAccessibilityNodeInfo(index)!!.isSelected)
            assertNotNull(center(view,glyph))
        }
        tap("Gần đây")
        val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888);view.draw(Canvas(bitmap));bitmap.recycle()
        assertEquals(listOf("FINISH"),out)
        tap("ABC");assertEquals(dev.luma.keyboard.ui.LayoutMode.LETTERS,view.mode)
    }
    @Test fun optionalNumberRowAndDedicatedPunctuationRespectPasswordPolicy() {
        val p=KeyboardPreferences(options=dev.luma.keyboard.settings.TypingOptions(numberRow=true,commaKey=true,periodKey=true,emojiKey=false))
        val normal=dev.luma.keyboard.ui.KeyboardLayout.rows(dev.luma.keyboard.ui.LayoutMode.LETTERS,EditorPolicy(1),p.language,p)
        assertEquals("1234567890",normal[0].joinToString(""){it.value});assertTrue(normal.last().any{it.value==","});assertFalse(normal.last().any{it.value=="EMOJI"})
        val password=dev.luma.keyboard.ui.KeyboardLayout.rows(dev.luma.keyboard.ui.LayoutMode.LETTERS,EditorPolicy(0x81),p.language,p)
        assertEquals("qwertyuiop",password[0].joinToString(""){it.value})
        val enabled=p.copy(options=p.options.copy(passwordNumberRow=true))
        assertEquals("1234567890",dev.luma.keyboard.ui.KeyboardLayout.rows(dev.luma.keyboard.ui.LayoutMode.LETTERS,EditorPolicy(0x81),enabled.language,enabled)[0].joinToString(""){it.value})
    }
    @Test fun flickSymbolCommitsOneSymbolAndDoesNotStartGlide() {
        val view=create();view.updateState(KeyboardPreferences(options=dev.luma.keyboard.settings.TypingOptions(flickSymbols=true)),EditorPolicy(1),false,false)
        val emitted=mutableListOf<String>();view.onKey={emitted.add(it)};var glides=0;view.onGlide={glides++}
        val (x,y)=center(view,"q");event(view,MotionEvent.ACTION_DOWN,x,y)
        for(delta in 2..80 step 2)event(view,MotionEvent.ACTION_MOVE,x,y+delta)
        event(view,MotionEvent.ACTION_UP,x,y+80)
        assertEquals(listOf("LITERAL:1"),emitted);assertEquals(0,glides)
    }
    @Test fun candidatePagerUpdateKeepsHeldLetterHighlightedAndCommitsOriginalKey() {
        val view=create(options=TypingOptions(suggestionStrip=true));val events=ArrayList<String>();view.onKey=events::add
        view.setCandidates(listOf("one","two","three"))
        val (x,y)=center(view,"q");event(view,MotionEvent.ACTION_DOWN,x,y)
        view.setCandidates(listOf("a","b","c","d"))
        val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888);view.draw(Canvas(bitmap))
        assertEquals(android.graphics.Color.rgb(184,190,200),bitmap.getPixel((x-10).toInt(),(y+18).toInt()))
        event(view,MotionEvent.ACTION_UP,x,y);assertEquals(listOf("q"),events)
    }

    @Test fun adaptiveTouchIsSeparateFromSuggestionsAndNeverChangesProtectedFieldsOrCenters() {
        val view=create();val out=ArrayList<String>();view.onKey=out::add
        val priors=mapOf('e' to .999,'r' to .001)
        fun atBoundary(policy: EditorPolicy,enabled: Boolean=true): String {
            out.clear();view.resetTouchState()
            view.updateState(KeyboardPreferences(options=dev.luma.keyboard.settings.TypingOptions(smartTouch=enabled,suggestWords=false,suggestionStrip=false)),policy,false,false)
            view.measure(View.MeasureSpec.makeMeasureSpec(786,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1200,View.MeasureSpec.AT_MOST));view.layout(0,0,view.measuredWidth,view.measuredHeight)
            view.setTouchPriors(priors)
            val (ex,ey)=center(view,"e");val (rx,_)=center(view,"r");val x=(ex+rx)/2+(rx-ex)*.035f
            event(view,MotionEvent.ACTION_DOWN,x,ey);event(view,MotionEvent.ACTION_UP,x,ey)
            return out.single()
        }
        assertEquals("e",atBoundary(EditorPolicy(1)))
        assertEquals("r",atBoundary(EditorPolicy(1),false))
        for(policy in listOf(EditorPolicy(0x81),EditorPolicy(0x21),EditorPolicy(0x11),EditorPolicy(1,0x1000000)))assertEquals("r",atBoundary(policy))
        atBoundary(EditorPolicy(1));out.clear();val (x,y)=center(view,"r")
        event(view,MotionEvent.ACTION_DOWN,x,y);event(view,MotionEvent.ACTION_UP,x,y);assertEquals(listOf("r"),out)
    }
    @Test fun downwardSymbolFlickUsesPhysicalKeyEvenWhenTapWouldDecodeNeighbor() {
        val view=create();val out=ArrayList<String>();view.onKey=out::add
        view.updateState(KeyboardPreferences(options=dev.luma.keyboard.settings.TypingOptions(flickSymbols=true,smartTouch=true)),EditorPolicy(1),false,false)
        view.setTouchPriors(mapOf('q' to .001,'w' to .999))
        val (qx,y)=center(view,"q");val (wx,_)=center(view,"w");val x=(qx+wx)/2-(wx-qx)*.035f
        event(view,MotionEvent.ACTION_DOWN,x,y)
        for(d in 2..80 step 2)event(view,MotionEvent.ACTION_MOVE,x,y+d)
        event(view,MotionEvent.ACTION_UP,x,y+80)
        assertEquals(listOf("LITERAL:1"),out)
    }

}
