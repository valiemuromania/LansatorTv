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

internal class PillButton(
    context: Context,
    text: String,
    iconRes: Int,
    widthDp: Int = 122,
) : RoundedFocusView(context) {
    init {
        layoutParams = LinearLayout.LayoutParams(context.dp(widthDp), context.dp(42))
        cornerRadiusDp = 21f
        contentDescription = text

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER)
        }
        val icon = ImageView(context).apply {
            setImageDrawable(context.drawableCompat(iconRes))
            imageTintList = ColorStateList.valueOf(context.colorCompat(R.color.accent))
        }
        val label = textView(
            context = context,
            text = text,
            sizeSp = 13f,
            color = context.colorCompat(R.color.text_primary),
            bold = true,
        ).apply {
            maxLines = 1
        }
        content.addView(icon, LinearLayout.LayoutParams(context.dp(18), context.dp(18)))
        content.addView(
            label,
            LinearLayout.LayoutParams(-2, -2).apply { marginStart = context.dp(8) },
        )
        addView(content, FrameLayout.LayoutParams(-1, -1))
    }
}
