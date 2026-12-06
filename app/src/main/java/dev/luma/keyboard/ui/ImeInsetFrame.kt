package dev.luma.keyboard.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.widget.FrameLayout
import dev.luma.keyboard.settings.MAX_BOTTOM_SPACING_DP
import kotlin.math.roundToInt

internal val Resources.keyboardHeightLimitPx: Float
    get() {
        val fraction = if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) .72f else .62f
        return configuration.screenHeightDp * displayMetrics.density * fraction
    }

/** IME caption bars contain the system hide/switch buttons, beyond the gesture strip. */
class ImeInsetFrame(context: Context): FrameLayout(context) {
    var bottomSpacingDp: Int = 0
        set(value) {
            val spacing = value.coerceIn(0, MAX_BOTTOM_SPACING_DP)
            if (field == spacing) return
            field = spacing
            requestLayout()
        }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (bottomSpacingDp == 0 || View.MeasureSpec.getMode(heightMeasureSpec) == View.MeasureSpec.EXACTLY) return

        // Children are top-aligned. Measure their natural height first so the spacer yields before any keys.
        val systemPadding = paddingTop + paddingBottom
        val room = (resources.keyboardHeightLimitPx.roundToInt() + systemPadding - measuredHeight)
            .coerceAtLeast(0)
        val spacing = (bottomSpacingDp * resources.displayMetrics.density).roundToInt().coerceAtMost(room)
        setMeasuredDimension(measuredWidthAndState, resolveSizeAndState(measuredHeight + spacing, heightMeasureSpec, 0))
    }

    init { if(android.os.Build.VERSION.SDK_INT>=29)isForceDarkAllowed=false }
    override fun onAttachedToWindow() { super.onAttachedToWindow();requestApplyInsets() }
    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        if(Build.VERSION.SDK_INT>=30) {
            val bars=WindowInsets.Type.navigationBars() or WindowInsets.Type.captionBar()
            // In landscape the window spans the short-edge camera area; keep system controls safe.
            val landscape=resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE
            val safe=insets.getInsets(bars or if(landscape)0 else WindowInsets.Type.displayCutout())
            if(paddingLeft!=safe.left || paddingRight!=safe.right || paddingBottom!=safe.bottom)setPadding(safe.left,0,safe.right,safe.bottom)
        } else {
            @Suppress("DEPRECATION")
            if(paddingLeft!=insets.systemWindowInsetLeft || paddingRight!=insets.systemWindowInsetRight || paddingBottom!=insets.systemWindowInsetBottom)setPadding(insets.systemWindowInsetLeft,0,insets.systemWindowInsetRight,insets.systemWindowInsetBottom)
        }
        return super.onApplyWindowInsets(insets)
    }
}
