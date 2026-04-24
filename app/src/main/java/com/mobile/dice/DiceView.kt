package com.mobile.dice

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class DiceView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var face: Int = 1
        set(value) {
            field = value.coerceIn(1, 6)
            invalidate()
        }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        setShadowLayer(16f, 0f, 6f, 0x40000000)
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#212121")
        style = Paint.Style.FILL
    }

    // Dot positions [col, row] normalized to thirds: 0.25, 0.5, 0.75
    private val dotPositions = mapOf(
        1 to listOf(Pair(0.5f, 0.5f)),
        2 to listOf(Pair(0.75f, 0.25f), Pair(0.25f, 0.75f)),
        3 to listOf(Pair(0.75f, 0.25f), Pair(0.5f, 0.5f), Pair(0.25f, 0.75f)),
        4 to listOf(Pair(0.25f, 0.25f), Pair(0.75f, 0.25f), Pair(0.25f, 0.75f), Pair(0.75f, 0.75f)),
        5 to listOf(Pair(0.25f, 0.25f), Pair(0.75f, 0.25f), Pair(0.5f, 0.5f), Pair(0.25f, 0.75f), Pair(0.75f, 0.75f)),
        6 to listOf(Pair(0.25f, 0.25f), Pair(0.75f, 0.25f), Pair(0.25f, 0.5f), Pair(0.75f, 0.5f), Pair(0.25f, 0.75f), Pair(0.75f, 0.75f))
    )

    override fun onDraw(canvas: Canvas) {
        val size = minOf(width, height).toFloat()
        val margin = size * 0.05f
        val radius = size * 0.15f
        val rect = RectF(margin, margin, size - margin, size - margin)

        setLayerType(LAYER_TYPE_SOFTWARE, null)
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        val dotR = size * 0.085f
        val positions = dotPositions[face] ?: return
        for ((cx, cy) in positions) {
            canvas.drawCircle(
                margin + cx * (size - 2 * margin),
                margin + cy * (size - 2 * margin),
                dotR,
                dotPaint
            )
        }
    }
}
