package dev.luma.keyboard.ui

import kotlin.math.max

/**
 * Chooses the key for a touch that lands outside every key rectangle, the way Gboard/LatinIME do:
 * the margin left of A, right of L (the inset middle row), and slivers between rows go to the nearest key.
 *
 * Only touches inside the key rows count ([rowsTop]..[rowsBottom]); the suggestion strip, bottom spacing and
 * footer tools stay dead so a stray tap never opens the microphone or language switch. Distance is measured to
 * the rectangle edge, so a key in the same row (dy = 0) wins over one in a neighbouring row. The reach is capped
 * at [reachRatio] of the candidate key's width but never below [minReach] px, so it covers the half-key inset
 * of the middle row on phones and tablets but not the wide one-handed or tablet side margins.
 */
internal object KeyHit {
    const val REACH_RATIO = .6f
    const val MIN_REACH_DP = 21f

    fun nearest(
        count: Int,
        left: (Int) -> Float, top: (Int) -> Float, right: (Int) -> Float, bottom: (Int) -> Float,
        x: Float, y: Float,
        rowsTop: Float, rowsBottom: Float,
        minReach: Float, reachRatio: Float = REACH_RATIO,
        first: Int = 0,
    ): Int {
        if(!x.isFinite() || !y.isFinite() || rowsBottom<=rowsTop || y<rowsTop || y>=rowsBottom) return -1
        var best=-1;var bestDistance=Float.MAX_VALUE
        for(i in first until count) {
            val l=left(i);val t=top(i);val r=right(i);val b=bottom(i)
            // Keys outside the rows band (candidate strip, footer tools) are never fallback targets.
            if(r<=l || b<=t || b<=rowsTop || t>=rowsBottom) continue
            val dx=max(max(l-x,0f),x-r);val dy=max(max(t-y,0f),y-b)
            val reach=max(minReach,(r-l)*reachRatio)
            if(dx>reach || dy>reach) continue
            val distance=dx*dx+dy*dy
            if(distance<bestDistance) { best=i;bestDistance=distance }
        }
        return best
    }

    /**
     * Gboard-style row ownership: moves a touch up by [lift] (the drawn vertical inset), so the gap between two
     * rows belongs to the upper key. Touches up to [below] under the last row map to that row. Touches outside
     * the rows band, or below it by more than [below], are returned unchanged.
     */
    fun liftToUpperRow(y: Float,rowsTop: Float,rowsBottom: Float,lift: Float,below: Float): Float {
        if(!y.isFinite() || rowsBottom<=rowsTop || y<rowsTop || lift<=0f || y>=rowsBottom+max(0f,below)) return y
        return (y-lift).coerceIn(rowsTop,rowsBottom-1f)
    }
}
