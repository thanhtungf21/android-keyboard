package dev.luma.keyboard.ui

import android.annotation.SuppressLint
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow
import kotlin.math.roundToInt

/**
 * Long-press alternatives drawn in their own window, like [KeyPreviewPopup], so the bubble for the
 * top letter row floats above the keyboard instead of being clamped onto the row itself.
 * The popup is not touchable: the keyboard view keeps tracking the finger and only tells it
 * which cell is selected.
 */
internal class AlternativesPopup(private val anchor: View) {
    private val dp = anchor.resources.displayMetrics.density
    private val location = IntArray(2)
    private val screenLocation = IntArray(2)
    private val content = Cells()
    private val popup = PopupWindow(content).apply {
        isTouchable = false
        isFocusable = false
        animationStyle = 0
        elevation = 4 * dp
    }
    private var shownX = Int.MIN_VALUE
    private var shownY = Int.MIN_VALUE
    private var shownWidth = 0
    private var shownHeight = 0

    val isShowing get() = popup.isShowing

    /**
     * Shows [items] over [bubble], given in anchor coordinates; only its horizontal extent and
     * height are used, the bubble is placed above [keyTop]. Returns false when it could not be shown.
     */
    @SuppressLint("RtlHardcoded") // The x coordinate is measured from the window's physical left edge.
    fun show(
        bubble: RectF, keyTop: Float, items: List<String>, selected: Int, typeface: Typeface, textSize: Float,
        fill: Int, ink: Int, accent: Int, accentInk: Int, dark: Boolean,
    ): Boolean {
        if (!anchor.isAttachedToWindow || !anchor.isShown || anchor.windowVisibility != View.VISIBLE) return false
        val width = bubble.width().roundToInt()
        val height = bubble.height().roundToInt()
        if (width <= 0 || height <= 0) return false
        val margin = dp.roundToInt()
        val above = (keyTop - 2 * dp).roundToInt() - height
        anchor.getLocationOnScreen(screenLocation)
        val top = above.coerceAtLeast(margin - screenLocation[1])
        anchor.getLocationInWindow(location)
        val x = location[0] + bubble.left.roundToInt()
        val y = location[1] + top
        content.set(items, selected, typeface, textSize, fill, ink, accent, accentInk, dark)
        if (popup.isShowing) {
            if (x != shownX || y != shownY || width != shownWidth || height != shownHeight) popup.update(x, y, width, height)
        } else {
            popup.width = width
            popup.height = height
            try {
                popup.showAtLocation(anchor, Gravity.TOP or Gravity.LEFT, x, y)
            } catch (_: WindowManager.BadTokenException) {
                hide()
                return false
            }
        }
        shownX = x; shownY = y; shownWidth = width; shownHeight = height
        return true
    }

    fun hide() {
        if (popup.isShowing) popup.dismiss()
        shownX = Int.MIN_VALUE
    }

    private inner class Cells : View(anchor.context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        private val rect = RectF()
        private var items: List<String> = emptyList()
        private var selected = 0
        private var fill = Color.WHITE
        private var ink = Color.BLACK
        private var accent = Color.BLUE
        private var accentInk = Color.WHITE
        private var dark = false

        init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO }

        fun set(items: List<String>, selected: Int, typeface: Typeface, textSize: Float, fill: Int, ink: Int, accent: Int, accentInk: Int, dark: Boolean) {
            if (this.items == items && this.selected == selected && paint.typeface == typeface && paint.textSize == textSize &&
                this.fill == fill && this.ink == ink && this.accent == accent && this.accentInk == accentInk && this.dark == dark) return
            this.items = items; this.selected = selected; this.fill = fill; this.ink = ink
            this.accent = accent; this.accentInk = accentInk; this.dark = dark
            paint.typeface = typeface; paint.textSize = textSize
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            if (items.isEmpty()) return
            val stroke = dp
            rect.set(stroke / 2, stroke / 2, width - stroke / 2, height - stroke / 2)
            paint.style = Paint.Style.FILL; paint.color = fill
            canvas.drawRoundRect(rect, 8 * dp, 8 * dp, paint)
            paint.style = Paint.Style.STROKE; paint.strokeWidth = stroke
            paint.color = if (dark) Color.argb(105, 255, 255, 255) else Color.argb(80, 0, 0, 0)
            canvas.drawRoundRect(rect, 8 * dp, 8 * dp, paint)
            paint.style = Paint.Style.FILL
            val cell = width.toFloat() / items.size
            val offset = -(paint.ascent() + paint.descent()) / 2
            items.forEachIndexed { i, s ->
                if (i == selected) {
                    paint.color = accent
                    rect.set(i * cell + 2 * dp, 2 * dp, (i + 1) * cell - 2 * dp, height - 2 * dp)
                    canvas.drawRoundRect(rect, 6 * dp, 6 * dp, paint)
                }
                paint.color = if (i == selected) accentInk else ink
                canvas.drawText(s, (i + .5f) * cell, height / 2f + offset, paint)
            }
        }
    }
}
