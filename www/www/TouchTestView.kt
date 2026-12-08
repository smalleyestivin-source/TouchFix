package com.smalley.touchfix

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View

class TouchTestView(context: Context) : View(context) {
    private val paths = mutableListOf<Path>()
    private var current: Path? = null
    private var samples = 0
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(25, 115, 230); strokeWidth = 8f
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(220, 228, 239); strokeWidth = 2f
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(35, 48, 68); textSize = 34f
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(Color.rgb(247, 249, 253))
        var x = 0f
        while (x < width) { c.drawLine(x, 0f, x, height.toFloat(), grid); x += 65f }
        var y = 0f
        while (y < height) { c.drawLine(0f, y, width.toFloat(), y, grid); y += 65f }
        paths.forEach { c.drawPath(it, line) }
        current?.let { c.drawPath(it, line) }
        c.drawText("Desliza por toda la cuadrícula", 18f, 42f, text)
        c.drawText("Muestras recibidas: $samples", 18f, 82f, text)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { current = Path().apply { moveTo(e.x, e.y) }; samples++ }
            MotionEvent.ACTION_MOVE -> { current?.lineTo(e.x, e.y); samples++ }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { current?.let { paths.add(it) }; current = null }
        }
        invalidate()
        return true
    }

    fun clear() { paths.clear(); current = null; samples = 0; invalidate() }
}
