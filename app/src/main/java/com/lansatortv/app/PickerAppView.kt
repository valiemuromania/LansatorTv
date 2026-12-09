package com.lansatortv.app

import android.content.Context
import android.content.res.ColorStateList
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import com.lansatortv.app.colorCompat
import com.lansatortv.app.dp
import com.lansatortv.app.sp
import com.lansatortv.app.textView

internal class PickerAppView(
    context: Context,
    private val entry: AppEntry,
    private val showFavorite: Boolean,
    private val addMode: Boolean,
) : RoundedFocusView(context) {
    init {
        cornerRadiusDp = 16f
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setGravity(Gravity.CENTER)
            setPadding(context.dp(10), context.dp(9), context.dp(10), context.dp(7))
        }
        val icon = ImageView(context).apply {
            setImageDrawable(entry.icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        content.addView(icon, LinearLayout.LayoutParams(context.dp(38), context.dp(38)))
        content.addView(
            textView(context, entry.label, 11.5f, context.colorCompat(R.color.text_primary)).apply {
                setGravity(Gravity.CENTER)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = context.dp(5) },
        )
        addView(content, FrameLayout.LayoutParams(-1, -1))

        if (showFavorite || addMode) {
            val badge = ImageView(context).apply {
                setImageDrawable(
                    context.drawableCompat(if (addMode) R.drawable.ic_add else R.drawable.ic_star),
                )
                imageTintList = ColorStateList.valueOf(context.colorCompat(R.color.accent))
            }
            addView(
                badge,
                FrameLayout.LayoutParams(context.dp(14), context.dp(14)).apply {
                    gravity = Gravity.TOP or Gravity.END
                    topMargin = context.dp(7)
                    marginEnd = context.dp(7)
                },
            )
        }

        contentDescription = context.getString(
            if (addMode) R.string.add_app_to_favorites else R.string.open_app,
            entry.label,
        )
    }
}
