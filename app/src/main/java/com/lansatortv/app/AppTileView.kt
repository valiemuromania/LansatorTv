package com.lansatortv.app

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.lansatortv.app.colorCompat
import com.lansatortv.app.dp
import com.lansatortv.app.drawableCompat
import com.lansatortv.app.sp

internal class AppTileView(
    context: Context,
    private val entry: AppEntry?,
    private val kind: Kind,
    compact: Boolean,
) : RoundedFocusView(context) {
    enum class Kind { APP, ADD, ALL }

    private val widthDp = if (compact) 96 else 112
    private val heightDp = if (compact) 120 else 136

    init {
        id = View.generateViewId()
        layoutParams = LinearLayout.LayoutParams(context.dp(widthDp), context.dp(heightDp))
        cornerRadiusDp = 20f

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setGravity(Gravity.CENTER_HORIZONTAL)
            setPadding(context.dp(8), context.dp(12), context.dp(8), context.dp(8))
        }

        val badgeSize = if (compact) 62 else 72
        val iconBadge = FrameLayout(context).apply {
            background = GradientDrawable().apply {
                setCornerRadius(context.dp(20).toFloat())
                setColor(0xFF1B2536.toInt())
                setStroke(context.dp(1), 0xFF2B3850.toInt())
            }
        }
        val icon = ImageView(context).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            val padding = if (compact) 8 else 10
            setPadding(context.dp(padding), context.dp(padding), context.dp(padding), context.dp(padding))
            when (kind) {
                Kind.APP -> setImageDrawable(entry?.icon ?: context.drawableCompat(R.drawable.ic_app_default))
                Kind.ADD -> {
                    setImageDrawable(context.drawableCompat(R.drawable.ic_add))
                    imageTintList = ColorStateList.valueOf(context.colorCompat(R.color.accent))
                }
                Kind.ALL -> {
                    setImageDrawable(context.drawableCompat(R.drawable.ic_apps))
                    imageTintList = ColorStateList.valueOf(context.colorCompat(R.color.accent))
                }
            }
        }
        iconBadge.addView(icon, FrameLayout.LayoutParams(-1, -1))

        val label = TextView(context).apply {
            text = when (kind) {
                Kind.APP -> entry?.label.orEmpty()
                Kind.ADD -> context.getString(R.string.add_apps)
                Kind.ALL -> context.getString(R.string.all_apps)
            }
            textSize = context.sp(if (compact) 11f else 12f)
            setTextColor(
                context.colorCompat(
                    if (kind == Kind.APP) R.color.text_primary else R.color.accent,
                ),
            )
            setGravity(Gravity.CENTER)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            includeFontPadding = false
            typeface = android.graphics.Typeface.create(
                "sans-serif",
                if (kind == Kind.APP) android.graphics.Typeface.NORMAL else android.graphics.Typeface.BOLD,
            )
        }

        content.addView(iconBadge, LinearLayout.LayoutParams(context.dp(badgeSize), context.dp(badgeSize)))
        val labelParams = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = context.dp(9)
        }
        content.addView(label, labelParams)
        addView(content, FrameLayout.LayoutParams(-1, -1))

        contentDescription = when (kind) {
            Kind.APP -> context.getString(R.string.open_app, entry?.label.orEmpty())
            Kind.ADD -> context.getString(R.string.add_apps)
            Kind.ALL -> context.getString(R.string.all_apps)
        }
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
    }
}
