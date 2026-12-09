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

internal class SettingIconView(
    context: Context,
    private val iconRes: Int,
    description: String,
    private val showState: Boolean,
) : RoundedFocusView(context) {
    private val baseDescription = description
    private val stateDot = View(context)

    init {
        id = View.generateViewId()
        layoutParams = LinearLayout.LayoutParams(context.dp(76), context.dp(76))
        cornerRadiusDp = 20f
        contentDescription = description
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        val icon = ImageView(context).apply {
            setImageDrawable(context.drawableCompat(iconRes))
            imageTintList = ColorStateList.valueOf(context.colorCompat(R.color.accent))
            scaleType = ImageView.ScaleType.FIT_CENTER
            val padding = context.dp(21)
            setPadding(padding, padding, padding, padding)
        }
        addView(
            icon,
            FrameLayout.LayoutParams(-1, -1).apply { gravity = Gravity.CENTER },
        )

        if (showState) {
            stateDot.background = android.graphics.drawable.GradientDrawable().apply {
                setShape(android.graphics.drawable.GradientDrawable.OVAL)
                setColor(context.colorCompat(R.color.text_muted))
            }
            addView(
                stateDot,
                FrameLayout.LayoutParams(context.dp(9), context.dp(9)).apply {
                    gravity = Gravity.BOTTOM or Gravity.END
                    bottomMargin = context.dp(9)
                    marginEnd = context.dp(9)
                },
            )
        }
    }

    fun setChecked(checked: Boolean) {
        if (showState) {
            stateDot.background = android.graphics.drawable.GradientDrawable().apply {
                setShape(android.graphics.drawable.GradientDrawable.OVAL)
                setColor(context.colorCompat(if (checked) R.color.accent else R.color.text_muted))
            }
            stateDot.contentDescription = context.getString(
                if (checked) R.string.enabled else R.string.disabled,
            )
        }
        contentDescription = if (showState) {
            "$baseDescription. ${context.getString(if (checked) R.string.enabled else R.string.disabled)}"
        } else {
            baseDescription
        }
    }
}
