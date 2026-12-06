package dev.luma.keyboard.ui

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow
import android.widget.TextView
import kotlin.math.min
import kotlin.math.roundToInt

internal class KeyPreviewPopup(private val anchor: View) {
    private val dp = anchor.resources.displayMetrics.density
    private val location = IntArray(2)
    private val screenLocation = IntArray(2)
    private val outline = GradientDrawable().apply { cornerRadius = 12 * dp }
    private val label = TextView(anchor.context).apply {
        gravity = Gravity.CENTER
        includeFontPadding = false
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        background = outline
    }
    private val popup = PopupWindow(label).apply {
        isTouchable = false
        isFocusable = false
        animationStyle = 0
        elevation = 4 * dp
    }
    private val dismiss = Runnable { hide() }
    private val bounds = RectF()
    private var borderColor: Int? = null

    @SuppressLint("RtlHardcoded") // The x coordinate is measured from the window's physical left edge.
    fun show(key: RectF, character: String, typeface: Typeface, textSize: Float, fill: Int, ink: Int, dark: Boolean) {
        if (!anchor.isAttachedToWindow || !anchor.isShown || anchor.windowVisibility != View.VISIBLE) return
        val margin = dp.roundToInt()
        val preferredWidth = (key.width() + 10 * dp).coerceIn(40 * dp, 62 * dp).roundToInt()
        val width = min(preferredWidth, anchor.width - 2 * margin)
        if (width <= 0) return
        val height = (46 * dp).roundToInt()
        val left = (key.centerX() - width / 2f).roundToInt().coerceIn(margin, anchor.width - margin - width)
        val above = (key.top + 2 * dp).roundToInt() - height
        // Clamp against the display, then position the attached popup in the parent window.
        anchor.getLocationOnScreen(screenLocation)
        val top = above.coerceAtLeast(margin - screenLocation[1])
        anchor.getLocationInWindow(location)
        val x = location[0] + left
        val y = location[1] + top
        anchor.removeCallbacks(dismiss)
        if (label.text != character) label.text = character
        if (label.typeface != typeface) label.typeface = typeface
        if (label.textSize != textSize) label.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
        if (label.currentTextColor != ink) label.setTextColor(ink)
        if (outline.color?.defaultColor != fill) outline.setColor(fill)
        val border = if (dark) Color.argb(105, 255, 255, 255) else Color.argb(80, 0, 0, 0)
        if (borderColor != border) {
            outline.setStroke(margin, border)
            borderColor = border
        }
        if (popup.isShowing) {
            if (bounds.left != x.toFloat() || bounds.top != y.toFloat() || bounds.width() != width.toFloat()) {
                popup.update(x, y, width, height)
            }
        } else {
            popup.width = width
            popup.height = height
            try {
                popup.showAtLocation(anchor, Gravity.TOP or Gravity.LEFT, x, y)
            } catch (_: WindowManager.BadTokenException) {
                // The IME window can close between handling touch and attaching the preview.
                hide()
            }
        }
        bounds.set(x.toFloat(), y.toFloat(), (x + width).toFloat(), (y + height).toFloat())
    }

    fun release() {
        if (popup.isShowing) {
            anchor.removeCallbacks(dismiss)
            anchor.postDelayed(dismiss, 60)
        }
    }

    fun hide() {
        anchor.removeCallbacks(dismiss)
        popup.dismiss()
    }
}
