package com.lansatortv.app

import android.content.Context
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import com.lansatortv.app.colorCompat
import com.lansatortv.app.dp
import com.lansatortv.app.drawableCompat

internal class ArrowButtonView(
    context: Context,
    private val iconRes: Int,
    description: String,
) : RoundedFocusView(context) {
    init {
        id = View.generateViewId()
        layoutParams = LinearLayout.LayoutParams(context.dp(50), context.dp(50))
        cornerRadiusDp = 17f
        contentDescription = description
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        val icon = ImageView(context).apply {
            setImageDrawable(context.drawableCompat(iconRes))
            imageTintList = ColorStateList.valueOf(context.colorCompat(R.color.text_secondary))
            scaleType = ImageView.ScaleType.FIT_CENTER
            val padding = context.dp(11)
            setPadding(padding, padding, padding, padding)
        }
        addView(
            icon,
            FrameLayout.LayoutParams(-1, -1).apply { gravity = Gravity.CENTER },
        )
    }
}
