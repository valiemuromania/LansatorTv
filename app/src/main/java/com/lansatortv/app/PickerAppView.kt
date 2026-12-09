package com.lansatortv.app

import android.content.Context
import android.content.res.ColorStateList
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import com.lansatortv.app.colorCompat
import com.lansatortv.app.dp
import com.lansatortv.app.drawableCompat

internal class PickerAppView(
    context: Context,
    private val entry: AppEntry,
    private val showFavorite: Boolean,
    private val addMode: Boolean,
) : RoundedFocusView(context) {
    init {
        cornerRadiusDp = 18f
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        val icon = ImageView(context).apply {
            setImageDrawable(entry.icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            val padding = context.dp(17)
            setPadding(padding, padding, padding, padding)
        }
        addView(
            icon,
            FrameLayout.LayoutParams(-1, -1).apply { gravity = Gravity.CENTER },
        )

        if (showFavorite || addMode) {
            val badge = ImageView(context).apply {
                setImageDrawable(
                    context.drawableCompat(if (addMode) R.drawable.ic_add else R.drawable.ic_star),
                )
                imageTintList = ColorStateList.valueOf(context.colorCompat(R.color.accent))
            }
            addView(
                badge,
                FrameLayout.LayoutParams(context.dp(12), context.dp(12)).apply {
                    gravity = Gravity.TOP or Gravity.END
                    topMargin = context.dp(6)
                    marginEnd = context.dp(6)
                },
            )
        }

        contentDescription = context.getString(
            if (addMode) R.string.add_app_to_favorites else R.string.open_app,
            entry.label,
        )
    }
}
