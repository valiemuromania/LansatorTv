package com.lansatortv.app

import android.content.Context
import android.graphics.drawable.Drawable
import kotlin.math.roundToInt

internal fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

@Suppress("DEPRECATION")
internal fun Context.colorCompat(colorRes: Int): Int = resources.getColor(colorRes)

@Suppress("DEPRECATION")
internal fun Context.drawableCompat(drawableRes: Int): Drawable =
    checkNotNull(resources.getDrawable(drawableRes))

internal fun blendColor(from: Int, to: Int, fraction: Float): Int {
    val amount = fraction.coerceIn(0f, 1f)
    val a = (from ushr 24 and 0xFF) + (((to ushr 24 and 0xFF) - (from ushr 24 and 0xFF)) * amount).roundToInt()
    val r = (from ushr 16 and 0xFF) + (((to ushr 16 and 0xFF) - (from ushr 16 and 0xFF)) * amount).roundToInt()
    val g = (from ushr 8 and 0xFF) + (((to ushr 8 and 0xFF) - (from ushr 8 and 0xFF)) * amount).roundToInt()
    val b = (from and 0xFF) + (((to and 0xFF) - (from and 0xFF)) * amount).roundToInt()
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}
