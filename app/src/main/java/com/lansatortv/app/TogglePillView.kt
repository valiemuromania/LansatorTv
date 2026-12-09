package com.lansatortv.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import com.lansatortv.app.colorCompat
import com.lansatortv.app.dp

internal class TogglePillView(context: Context) : View(context) {
    var checked: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val track = RectF()

    init {
        contentDescription = if (checked) {
            context.getString(R.string.enabled)
        } else {
            context.getString(R.string.disabled)
        }
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val radius = height / 2f
        track.set(0f, 0f, width.toFloat(), height.toFloat())
        trackPaint.color = if (checked) context.colorCompat(R.color.accent) else 0xFF344055.toInt()
        canvas.drawRoundRect(track, radius, radius, trackPaint)

        val knobRadius = height / 2f - context.dp(3)
        val knobX = if (checked) width - height / 2f else height / 2f
        knobPaint.color = if (checked) 0xFF101827.toInt() else 0xFFB9C5D8.toInt()
        canvas.drawCircle(knobX, height / 2f, knobRadius, knobPaint)
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        contentDescription = context.getString(
            if (checked) R.string.enabled else R.string.disabled,
        )
    }
}
