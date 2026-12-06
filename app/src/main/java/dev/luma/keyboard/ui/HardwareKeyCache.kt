package dev.luma.keyboard.ui

import android.annotation.TargetApi
import android.graphics.Canvas
import android.graphics.RenderNode

/** Display lists only; no bitmap textures, editor content or touch state retained. */
@TargetApi(29)
internal class HardwareKeyCache {
    private val layers = arrayOfNulls<RenderNode>(3)
    private var width = 0
    private var height = 0

    fun resize(w: Int, h: Int) {
        width = w
        height = h
        invalidate()
    }

    fun invalidate() {
        // An already submitted frame can still reference these nodes. Let HWUI retire them.
        layers.fill(null)
    }

    fun hasLayer(index: Int) = layers[index]?.hasDisplayList() == true

    fun record(index: Int, draw: (Canvas) -> Unit) {
        val node = RenderNode("Luma key faces $index")
        node.setPosition(0, 0, width, height)
        val canvas = node.beginRecording()
        try {
            draw(canvas)
        } finally {
            node.endRecording()
        }
        layers[index] = node
    }

    fun draw(canvas: Canvas, index: Int) {
        canvas.drawRenderNode(checkNotNull(layers[index]))
    }
}
