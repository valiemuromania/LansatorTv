package com.lansatortv.app

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.lansatortv.app.colorCompat
import com.lansatortv.app.dp
import com.lansatortv.app.sp

internal class SettingRow(
    context: Context,
    private val title: String,
    private val subtitle: String,
    private val mode: Mode,
) : RoundedFocusView(context) {
    enum class Mode { TOGGLE, ACTION }

    private val toggle = if (mode == Mode.TOGGLE) TogglePillView(context) else null
    private val action = if (mode == Mode.ACTION) TextView(context) else null

    init {
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(74))
        cornerRadiusDp = 16f

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_VERTICAL)
            setPadding(context.dp(18), context.dp(10), context.dp(18), context.dp(10))
        }

        val texts = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        texts.addView(
            textView(context, title, 15f, context.colorCompat(R.color.text_primary), bold = true),
            LinearLayout.LayoutParams(-1, -2),
        )
        texts.addView(
            textView(context, subtitle, 12f, context.colorCompat(R.color.text_secondary)).apply {
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = context.dp(4) },
        )
        row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))

        toggle?.let {
            it.layoutParams = LinearLayout.LayoutParams(context.dp(48), context.dp(28))
            row.addView(it)
        }
        action?.let {
            it.textSize = context.sp(12.5f)
            it.gravity = Gravity.CENTER
            it.maxLines = 1
            it.includeFontPadding = false
            it.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            it.setPadding(context.dp(14), context.dp(8), context.dp(14), context.dp(8))
            it.background = GradientDrawable().apply {
                setCornerRadius(context.dp(11).toFloat())
                setColor(0xFF1D2A40.toInt())
            }
            row.addView(it, LinearLayout.LayoutParams(-2, context.dp(34)))
        }

        addView(row, FrameLayout.LayoutParams(-1, -1))
        contentDescription = "$title. $subtitle"
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    fun setChecked(checked: Boolean) {
        toggle?.checked = checked
        action?.contentDescription = context.getString(
            if (checked) R.string.enabled else R.string.disabled,
        )
        contentDescription = "$title. $subtitle. ${
            context.getString(if (checked) R.string.enabled else R.string.disabled)
        }"
    }

    fun setActionText(text: String, danger: Boolean = false) {
        action?.text = text
        action?.setTextColor(
            context.colorCompat(if (danger) R.color.danger else R.color.accent),
        )
        contentDescription = "$title. $subtitle. $text"
    }
}
