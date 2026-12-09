package com.lansatortv.app

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import com.lansatortv.app.blendColor
import kotlin.math.min

/** Shared rounded surface, focus lift and softly pulsing selector. */
internal abstract class RoundedFocusView constructor(
    context: Context,
) : FrameLayout(context) {
    var cornerRadiusDp: Float = 18f
        set(value) {
            field = value
            invalidate()
        }

    var glowEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopPulse()
            else if (hasFocus()) startPulse()
            invalidate()
        }

    private var focusAmount = 0f
    private var pulseAmount = 0.35f
    private var shaderFocusAmount = -1f
    private var focusAnimator: ValueAnimator? = null
    private var pulseAnimator: ValueAnimator? = null
    private val rect = RectF()
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(14f * resources.displayMetrics.density, BlurMaskFilter.Blur.NORMAL)
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    init {
        isFocusable = true
        isClickable = true
        isFocusableInTouchMode = false
        setWillNotDraw(false)
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        val inset = context.dp(4).toFloat()
        rect.set(inset, inset, width - inset, height - inset)
        shaderFocusAmount = -1f
        fillPaint.shader = null
    }

    override fun onDraw(canvas: Canvas) {
        val radius = min(cornerRadiusDp, min(rect.width(), rect.height()) / 2f)
        val density = resources.displayMetrics.density

        if (fillPaint.shader == null || kotlin.math.abs(focusAmount - shaderFocusAmount) > 0.01f) {
            fillPaint.shader = LinearGradient(
                0f,
                rect.top,
                0f,
                rect.bottom,
                intArrayOf(
                    blendColor(0xFF182131.toInt(), 0xFF22314A.toInt(), focusAmount),
                    blendColor(0xFF101725.toInt(), 0xFF162033.toInt(), focusAmount),
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
            shaderFocusAmount = focusAmount
        }
        canvas.drawRoundRect(rect, radius, radius, fillPaint)

        strokePaint.strokeWidth = density
        strokePaint.color = blendColor(0xFF2A3549.toInt(), 0xFF6688B8.toInt(), focusAmount * 0.7f)
        canvas.drawRoundRect(rect, radius, radius, strokePaint)

        if (focusAmount > 0.01f) {
            val pulse = if (glowEnabled) pulseAmount else 0.65f
            shadowPaint.color = blendColor(0x005A8CFF.toInt(), 0x555A8CFF.toInt(), focusAmount * pulse)
            canvas.drawRoundRect(rect, radius, radius, shadowPaint)

            ringPaint.strokeWidth = 2.2f * density
            ringPaint.color = blendColor(0x00A8C7FA.toInt(), 0xFFA8C7FA.toInt(), focusAmount * (0.62f + pulse * 0.38f))
            canvas.drawRoundRect(rect, radius, radius, ringPaint)

            ringPaint.strokeWidth = 1f * density
            ringPaint.color = blendColor(0x00DCEAFF.toInt(), 0x66DCEAFF.toInt(), focusAmount * pulse)
            val innerRect = RectF(rect).apply {
                inset(3.5f * density, 3.5f * density)
            }
            canvas.drawRoundRect(innerRect, maxOf(0f, radius - 3.5f * density), maxOf(0f, radius - 3.5f * density), ringPaint)
        }
        super.onDraw(canvas)
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: android.graphics.Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        focusAnimator?.cancel()
        focusAnimator = ValueAnimator.ofFloat(focusAmount, if (gainFocus) 1f else 0f).apply {
            duration = 170
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                focusAmount = it.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (!gainFocus) pulseAmount = 0.35f
                }
            })
            start()
        }

        val scale = if (gainFocus) 1.055f else 1f
        animate().scaleX(scale).scaleY(scale).setDuration(170).start()

        if (gainFocus) startPulse() else stopPulse()
    }

    private fun startPulse() {
        if (!glowEnabled || !hasFocus() || pulseAnimator?.isStarted == true) return
        pulseAnimator = ValueAnimator.ofFloat(0.28f, 1f).apply {
            duration = 1150
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                pulseAmount = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun stopPulse() {
        pulseAnimator?.cancel()
        pulseAnimator = null
        pulseAmount = 0.35f
        invalidate()
    }

    override fun onDetachedFromWindow() {
        focusAnimator?.cancel()
        stopPulse()
        animate().cancel()
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility != VISIBLE) stopPulse()
        else if (hasFocus()) startPulse()
    }
}
