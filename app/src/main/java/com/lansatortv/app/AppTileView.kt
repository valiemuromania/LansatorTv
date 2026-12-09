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

internal class AppTileView(
    context: Context,
    private val entry: AppEntry?,
    private val kind: Kind,
    compact: Boolean,
) : RoundedFocusView(context) {
    enum class Kind { APP, ADD, ALL }

    private val tileSizeDp = if (compact) 64 else 74

    init {
        id = View.generateViewId()
        layoutParams = LinearLayout.LayoutParams(context.dp(tileSizeDp), context.dp(tileSizeDp))
        cornerRadiusDp = 20f

        val icon = ImageView(context).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            val iconPadding = if (compact) 13 else 16
            setPadding(
                context.dp(iconPadding),
                context.dp(iconPadding),
                context.dp(iconPadding),
                context.dp(iconPadding),
            )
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
        addView(
            icon,
            FrameLayout.LayoutParams(-1, -1).apply { gravity = Gravity.CENTER },
        )

        contentDescription = when (kind) {
            Kind.APP -> context.getString(R.string.open_app, entry?.label.orEmpty())
            Kind.ADD -> context.getString(R.string.add_apps)
            Kind.ALL -> context.getString(R.string.all_apps)
        }
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }
}
