package com.lansatortv.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Space
import android.widget.TextView
import android.widget.Toast
import com.lansatortv.app.colorCompat
import com.lansatortv.app.dp
import com.lansatortv.app.drawableCompat
import com.lansatortv.app.sp
import com.lansatortv.app.textView
import java.util.Calendar

internal class MainActivity : Activity() {
    private enum class OverlayMode { SETTINGS, ADD_APPS, ALL_APPS }

    private lateinit var root: FrameLayout
    private lateinit var mainContent: LinearLayout
    private lateinit var settingsButton: PillButton
    private lateinit var favoritesScroll: HorizontalScrollView
    private lateinit var favoritesRow: LinearLayout
    private lateinit var favoriteCount: TextView
    private lateinit var emptyFavorites: TextView

    private lateinit var store: FavoriteStore
    private var installedApps: List<AppEntry> = emptyList()
    private var favoriteApps: List<AppEntry> = emptyList()
    private var overlayRoot: FrameLayout? = null
    private var lastMainFocus: View? = null
    private var resetArmed = false
    private var initialized = false
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        configureWindow()
        store = FavoriteStore(this)
        buildShell()
        refreshInstalledApps(initial = true)
        initialized = true
        favoritesRow.post { (firstMainTarget() ?: settingsButton).requestFocus() }
    }

    override fun onResume() {
        super.onResume()
        if (initialized && overlayRoot == null) {
            refreshInstalledApps(initial = false)
        }
    }

    override fun onDestroy() {
        mainHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (overlayRoot != null) {
            closeOverlay()
        } else {
            moveTaskToBack(true)
        }
    }

    @Suppress("DEPRECATION")
    private fun configureWindow() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_FULLSCREEN
    }

    private fun buildShell() {
        root = FrameLayout(this).apply {
            setBackgroundColor(colorCompat(R.color.background))
            addView(
                GradientBackgroundView(this@MainActivity),
                FrameLayout.LayoutParams(-1, -1),
            )
        }

        mainContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val horizontalPadding = dp(44)
            setPadding(horizontalPadding, dp(26), horizontalPadding, dp(20))
            clipChildren = false
            clipToPadding = false
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_VERTICAL)
        }
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_VERTICAL)
        }
        val brandIcon = ImageView(this).apply {
            setImageDrawable(drawableCompat(R.drawable.ic_launcher_foreground))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        brand.addView(brandIcon, LinearLayout.LayoutParams(dp(38), dp(38)))
        val brandText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(this@MainActivity.dp(11), 0, 0, 0)
        }
        brandText.addView(
            textView(this, getString(R.string.app_name), 18f, colorCompat(R.color.text_primary), bold = true),
            LinearLayout.LayoutParams(-2, -2),
        )
        brandText.addView(
            textView(this, getString(R.string.home_overline), 10f, colorCompat(R.color.text_muted), bold = true).apply {
                letterSpacing = 0.16f
            },
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(3) },
        )
        brand.addView(brandText)
        header.addView(brand)
        header.addView(Space(this), LinearLayout.LayoutParams(0, 1, 1f))

        settingsButton = PillButton(this, getString(R.string.settings), R.drawable.ic_settings, 126).apply {
            id = View.generateViewId()
            setOnClickListener { showOverlay(OverlayMode.SETTINGS) }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus()) lastMainFocus = this }
        }
        header.addView(settingsButton)
        mainContent.addView(header, LinearLayout.LayoutParams(-1, dp(52)))

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, this@MainActivity.dp(34), 0, 0)
        }
        hero.addView(
            textView(this, greeting(), 38f, colorCompat(R.color.text_primary), bold = true),
            LinearLayout.LayoutParams(-2, -2),
        )
        hero.addView(
            textView(this, getString(R.string.choose_favorite), 15f, colorCompat(R.color.text_secondary)),
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) },
        )
        mainContent.addView(hero)
        mainContent.addView(Space(this), LinearLayout.LayoutParams(0, 0, 1f))

        val favoritesHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_VERTICAL)
        }
        favoritesHeader.addView(
            textView(this, getString(R.string.favorites), 16f, colorCompat(R.color.text_primary), bold = true),
            LinearLayout.LayoutParams(-2, -2),
        )
        favoriteCount = TextView(this).apply {
            textSize = this@MainActivity.sp(10.5f)
            setTextColor(this@MainActivity.colorCompat(R.color.text_secondary))
            includeFontPadding = false
            setGravity(Gravity.CENTER)
            setPadding(this@MainActivity.dp(10), this@MainActivity.dp(4), this@MainActivity.dp(10), this@MainActivity.dp(4))
            background = GradientDrawable().apply {
                setCornerRadius(this@MainActivity.dp(10).toFloat())
                setColor(0xFF182131.toInt())
            }
        }
        favoritesHeader.addView(
            favoriteCount,
            LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(10) },
        )
        favoritesHeader.addView(Space(this), LinearLayout.LayoutParams(0, 1, 1f))
        favoritesHeader.addView(
            textView(this, getString(R.string.navigation_hint), 10.5f, colorCompat(R.color.text_muted)),
            LinearLayout.LayoutParams(-2, -2),
        )
        mainContent.addView(favoritesHeader, LinearLayout.LayoutParams(-1, -2))

        emptyFavorites = TextView(this).apply {
            text = getString(R.string.no_favorites)
            textSize = this@MainActivity.sp(13f)
            setTextColor(this@MainActivity.colorCompat(R.color.text_secondary))
            setGravity(Gravity.CENTER)
            includeFontPadding = false
            visibility = View.GONE
        }

        favoritesScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
            clipToPadding = false
            clipChildren = false
            setPadding(this@MainActivity.dp(5), this@MainActivity.dp(10), this@MainActivity.dp(5), this@MainActivity.dp(10))
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
        }
        favoritesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_VERTICAL)
            clipChildren = false
            clipToPadding = false
        }
        favoritesScroll.addView(
            favoritesRow,
            FrameLayout.LayoutParams(-2, -2),
        )
        mainContent.addView(
            emptyFavorites,
            LinearLayout.LayoutParams(-1, dp(26)).apply { topMargin = dp(4) },
        )
        mainContent.addView(
            favoritesScroll,
            LinearLayout.LayoutParams(-1, dp(156)).apply { topMargin = dp(5) },
        )

        root.addView(mainContent, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun refreshInstalledApps(initial: Boolean) {
        val previousPackages = installedApps.map { it.packageName }
        val previousFavorites = favoriteApps.map { it.packageName }
        installedApps = InstalledApps.load(this)
        val favoritePackages = store.loadPackages(installedApps)
        val byPackage = installedApps.associateBy { it.packageName }
        favoriteApps = favoritePackages.mapNotNull(byPackage::get)

        if (
            initial ||
            previousPackages != installedApps.map { it.packageName } ||
            previousFavorites != favoriteApps.map { it.packageName }
        ) {
            renderFavorites(preserveFocus = !initial)
        }
    }

    private fun renderFavorites(preserveFocus: Boolean) {
        val focusedTag = lastMainFocus?.tag as? String
        favoritesRow.removeAllViews()

        val tiles = favoriteApps.map { entry ->
            AppTileView(this, entry, AppTileView.Kind.APP, store.compactMode).apply {
                tag = entry.packageName
                glowEnabled = this@MainActivity.store.glowEnabled
                setOnClickListener { launchApp(entry) }
                setOnFocusChangeListener { _, hasFocus -> if (hasFocus()) lastMainFocus = this }
            }
        }
        val addTile = AppTileView(this, null, AppTileView.Kind.ADD, store.compactMode).apply {
            tag = TAG_ADD
            glowEnabled = this@MainActivity.store.glowEnabled
            setOnClickListener { showOverlay(OverlayMode.ADD_APPS) }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus()) lastMainFocus = this }
        }
        val allTile = AppTileView(this, null, AppTileView.Kind.ALL, store.compactMode).apply {
            tag = TAG_ALL
            glowEnabled = this@MainActivity.store.glowEnabled
            setOnClickListener { showOverlay(OverlayMode.ALL_APPS) }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus()) lastMainFocus = this }
        }

        val allTiles = tiles + addTile + allTile
        allTiles.forEachIndexed { index, tile ->
            if (index > 0) tile.nextFocusLeftId = allTiles[index - 1].id
            tile.nextFocusUpId = settingsButton.id
            favoritesRow.addView(tile)
            if (index < allTiles.lastIndex) {
                favoritesRow.addView(
                    Space(this),
                    LinearLayout.LayoutParams(dp(if (store.compactMode) 8 else 12), 1),
                )
            }
        }
        if (allTiles.isNotEmpty()) {
            allTiles.first().nextFocusLeftId = settingsButton.id
            settingsButton.nextFocusDownId = allTiles.first().id
        }

        favoriteCount.text = resources.getQuantityString(
            R.plurals.favorite_count,
            favoriteApps.size,
            favoriteApps.size,
        )
        favoriteCount.visibility = if (favoriteApps.isEmpty()) View.GONE else View.VISIBLE
        emptyFavorites.visibility = if (favoriteApps.isEmpty()) View.VISIBLE else View.GONE
        favoritesScroll.visibility = View.VISIBLE

        if (focusedTag != null) {
            val replacement = findTile(focusedTag)
            if (replacement != null) lastMainFocus = replacement
            if (preserveFocus) {
                favoritesRow.post { replacement?.requestFocus() }
            }
        }
    }

    private fun firstMainTarget(): View? =
        findTile(favoriteApps.firstOrNull()?.packageName ?: TAG_ADD)

    @Suppress("REDUNDANT_CAST")
    private fun findTile(tag: String): View? = favoritesRow.findViewWithTag(tag) as? View

    private fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return getString(
            when {
                hour in 5 until 12 -> R.string.greeting_morning
                hour in 12 until 18 -> R.string.greeting_afternoon
                else -> R.string.greeting_evening
            },
        )
    }

    private fun launchApp(entry: AppEntry) {
        try {
            startActivity(entry.launchIntent)
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.launch_error, entry.label), Toast.LENGTH_SHORT).show()
        }
    }

    private fun showOverlay(mode: OverlayMode) {
        if (overlayRoot != null) return
        lastMainFocus = currentFocus ?: lastMainFocus
        mainContent.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        mainContent.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS

        val scrim = View(this).apply {
            setBackgroundColor(colorCompat(R.color.scrim))
            isClickable = true
        }
        val overlay = FrameLayout(this).apply {
            addView(scrim, FrameLayout.LayoutParams(-1, -1))
        }

        val isSettings = mode == OverlayMode.SETTINGS
        val maxWidth = if (isSettings) 760 else 880
        val maxHeight = if (isSettings) 500 else 430
        val panelWidth = minOf(maxWidth, resources.configuration.screenWidthDp - 64)
        val panelHeight = minOf(maxHeight, resources.configuration.screenHeightDp - 44)
        val panel = FrameLayout(this).apply {
            elevation = this@MainActivity.dp(18).toFloat()
            background = GradientDrawable().apply {
                setCornerRadius(this@MainActivity.dp(26).toFloat())
                setColors(intArrayOf(0xFF131C2B.toInt(), 0xFF0D1420.toInt()))
                orientation = GradientDrawable.Orientation.TOP_BOTTOM
                setStroke(this@MainActivity.dp(1), 0xFF303C52.toInt())
            }
            isClickable = true
            clipChildren = false
            clipToPadding = false
        }
        val panelParams = FrameLayout.LayoutParams(dp(panelWidth), dp(panelHeight)).apply {
            gravity = if (isSettings) Gravity.CENTER else Gravity.BOTTOM
            if (!isSettings) bottomMargin = dp(28)
        }
        overlay.addView(panel, panelParams)

        val target = when (mode) {
            OverlayMode.SETTINGS -> buildSettingsPanel(panel)
            OverlayMode.ADD_APPS -> buildPickerPanel(panel, addMode = true)
            OverlayMode.ALL_APPS -> buildPickerPanel(panel, addMode = false)
        }

        overlayRoot = overlay
        root.addView(overlay, FrameLayout.LayoutParams(-1, -1))
        panel.alpha = 0f
        panel.translationY = if (isSettings) dp(12).toFloat() else dp(28).toFloat()
        panel.animate().alpha(1f).translationY(0f).setDuration(190).start()
        target.post {
            if (target is GridView) {
                target.requestFocus()
                target.setSelection(0)
                target.getChildAt(0)?.requestFocus()
            } else {
                target.requestFocus()
            }
        }
    }

    private fun closeOverlay(focusTag: String? = null) {
        val overlay = overlayRoot ?: return
        overlayRoot = null
        mainHandler.removeCallbacksAndMessages(null)
        resetArmed = false
        root.removeView(overlay)
        mainContent.descendantFocusability = ViewGroup.FOCUS_BEFORE_DESCENDANTS
        mainContent.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO

        val target = focusTag?.let(::findTile)
            ?: lastMainFocus?.takeIf { it.isAttachedToWindow }
            ?: firstMainTarget()
            ?: settingsButton
        target.post {
            target.requestFocus()
            lastMainFocus = target
        }
    }

    private fun overlayHeader(
        panel: FrameLayout,
        title: String,
        subtitle: String,
    ): Pair<FrameLayout, PillButton> {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_VERTICAL)
            setPadding(this@MainActivity.dp(24), this@MainActivity.dp(20), this@MainActivity.dp(24), this@MainActivity.dp(17))
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        texts.addView(
            textView(this@MainActivity, title, 22f, colorCompat(R.color.text_primary), bold = true),
            LinearLayout.LayoutParams(-2, -2),
        )
        texts.addView(
            textView(this@MainActivity, subtitle, 12f, colorCompat(R.color.text_secondary)),
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(5) },
        )
        header.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        val close = PillButton(this, getString(R.string.back), R.drawable.ic_arrow_back, 108).apply {
            id = View.generateViewId()
            setOnClickListener { closeOverlay() }
        }
        header.addView(close)
        container.addView(header, LinearLayout.LayoutParams(-1, -2))
        container.addView(
            View(this).apply { setBackgroundColor(0xFF273247.toInt()) },
            LinearLayout.LayoutParams(-1, dp(1)).apply {
                marginStart = dp(24)
                marginEnd = dp(24)
            },
        )
        val content = FrameLayout(this)
        container.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        panel.addView(container, FrameLayout.LayoutParams(-1, -1))
        return content to close
    }

    private fun buildSettingsPanel(panel: FrameLayout): View {
        val (content, close) = overlayHeader(
            panel,
            getString(R.string.settings_title),
            getString(R.string.settings_subtitle),
        )
        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            isFocusable = false
            clipToPadding = false
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(this@MainActivity.dp(24), this@MainActivity.dp(18), this@MainActivity.dp(24), this@MainActivity.dp(18))
        }

        val glowRow = SettingRow(
            this,
            getString(R.string.glow_title),
            getString(R.string.glow_subtitle),
            SettingRow.Mode.TOGGLE,
        ).apply {
            id = View.generateViewId()
            setChecked(store.glowEnabled)
            setOnClickListener {
                val enabled = !store.glowEnabled
                store.glowEnabled = enabled
                setChecked(enabled)
                for (index in 0 until favoritesRow.childCount) {
                    (favoritesRow.getChildAt(index) as? AppTileView)?.glowEnabled = enabled
                }
            }
        }
        val compactRow = SettingRow(
            this,
            getString(R.string.compact_title),
            getString(R.string.compact_subtitle),
            SettingRow.Mode.TOGGLE,
        ).apply {
            id = View.generateViewId()
            setChecked(store.compactMode)
            setOnClickListener {
                store.compactMode = !store.compactMode
                setChecked(store.compactMode)
                renderFavorites(preserveFocus = false)
            }
        }
        val homeRow = SettingRow(
            this,
            getString(R.string.home_title),
            getString(R.string.home_subtitle),
            SettingRow.Mode.ACTION,
        ).apply {
            id = View.generateViewId()
            setActionText(getString(R.string.home_action))
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                } catch (_: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.choose_home_error),
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
        val clearRow = SettingRow(
            this,
            getString(R.string.reset_title),
            getString(R.string.reset_subtitle),
            SettingRow.Mode.ACTION,
        ).apply {
            id = View.generateViewId()
            setActionText(getString(R.string.reset_action))
            setOnClickListener { handleResetFavorites(this) }
        }

        val rows = listOf(glowRow, compactRow, homeRow, clearRow)
        rows.forEachIndexed { index, row ->
            if (index > 0) {
                column.addView(Space(this), LinearLayout.LayoutParams(-1, dp(10)))
            }
            column.addView(row)
            row.nextFocusUpId = if (index == 0) close.id else rows[index - 1].id
            if (index < rows.lastIndex) row.nextFocusDownId = rows[index + 1].id
            row.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    row.post {
                        scroll.requestChildRectangleOnScreen(row, Rect(0, 0, row.width, row.height), true)
                    }
                }
            }
        }
        close.nextFocusDownId = glowRow.id
        column.addView(
            textView(this, getString(R.string.about_footer), 10.5f, colorCompat(R.color.text_muted)).apply {
                setGravity(Gravity.CENTER)
            },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) },
        )
        scroll.addView(column, FrameLayout.LayoutParams(-1, -2))
        content.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        return glowRow
    }

    private fun handleResetFavorites(row: SettingRow) {
        if (favoriteApps.isEmpty()) {
            Toast.makeText(this, getString(R.string.reset_empty), Toast.LENGTH_SHORT).show()
            return
        }
        if (!resetArmed) {
            resetArmed = true
            row.setActionText(getString(R.string.reset_confirm), danger = true)
            mainHandler.postDelayed({
                resetArmed = false
                row.setActionText(getString(R.string.reset_action))
            }, RESET_CONFIRMATION_MS)
            return
        }

        resetArmed = false
        mainHandler.removeCallbacksAndMessages(null)
        store.savePackages(emptyList())
        favoriteApps = emptyList()
        renderFavorites(preserveFocus = false)
        row.setActionText(getString(R.string.reset_action))
        Toast.makeText(this, getString(R.string.reset_done), Toast.LENGTH_SHORT).show()
    }

    private fun buildPickerPanel(panel: FrameLayout, addMode: Boolean): View {
        val title = getString(if (addMode) R.string.add_apps else R.string.all_apps)
        val subtitle = getString(
            if (addMode) R.string.add_apps_subtitle else R.string.all_apps_subtitle,
        )
        val (content, close) = overlayHeader(panel, title, subtitle)
        var items = if (addMode) {
            val favoritePackages = favoriteApps.map { it.packageName }.toSet()
            installedApps.filterNot { it.packageName in favoritePackages }
        } else {
            installedApps
        }

        val empty = textView(
            this,
            getString(if (addMode) R.string.no_more_apps else R.string.no_apps),
            13f,
            colorCompat(R.color.text_secondary),
        ).apply {
            setGravity(Gravity.CENTER)
            setPadding(this@MainActivity.dp(30), this@MainActivity.dp(20), this@MainActivity.dp(30), this@MainActivity.dp(20))
        }
        content.addView(empty, FrameLayout.LayoutParams(-1, -1))

        if (items.isEmpty()) {
            empty.visibility = View.VISIBLE
            close.nextFocusDownId = View.NO_ID
            return close
        }
        empty.visibility = View.GONE

        val grid = GridView(this).apply {
            isVerticalScrollBarEnabled = false
            isSmoothScrollbarEnabled = true
            clipToPadding = false
            clipChildren = false
            setPadding(this@MainActivity.dp(3), this@MainActivity.dp(3), this@MainActivity.dp(3), this@MainActivity.dp(3))
            selector = ColorDrawable(Color.TRANSPARENT)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            setGravity(Gravity.TOP)
            horizontalSpacing = this@MainActivity.dp(12)
            verticalSpacing = this@MainActivity.dp(12)
            id = View.generateViewId()
        }
        val availableWidth = (panel.layoutParams.width - dp(48)).coerceAtLeast(dp(240))
        val columns = (availableWidth / dp(148)).coerceIn(3, 6)
        val spacing = dp(12)
        val cellWidth = ((availableWidth - spacing * (columns - 1)) / columns).coerceAtLeast(dp(80))
        val cellHeight = dp(94)
        grid.numColumns = columns

        val adapter = object : BaseAdapter() {
            override fun getCount(): Int = items.size
            override fun getItem(position: Int): Any = items[position]
            override fun getItemId(position: Int): Long = items[position].packageName.hashCode().toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View =
                PickerAppView(
                    this@MainActivity,
                    items[position],
                    showFavorite = !addMode && favoriteApps.any { it.packageName == items[position].packageName },
                    addMode = addMode,
                ).apply {
                    layoutParams = AbsListView.LayoutParams(cellWidth, cellHeight)
                    glowEnabled = store.glowEnabled
                    if (position < columns) nextFocusUpId = close.id
                    setOnClickListener { clicked ->
                        grid.performItemClick(clicked, position, getItemId(position))
                    }
                }
        }
        grid.adapter = adapter
        grid.setOnItemClickListener { _, _, position, _ ->
            val entry = items.getOrNull(position) ?: return@setOnItemClickListener
            if (addMode) {
                addFavorite(entry)
                items = items.filterNot { it.packageName == entry.packageName }
                adapter.notifyDataSetChanged()
                if (items.isEmpty()) {
                    grid.visibility = View.GONE
                    empty.visibility = View.VISIBLE
                    close.requestFocus()
                } else {
                    grid.post {
                        val next = position.coerceAtMost(items.lastIndex)
                        grid.setSelection(next)
                        grid.requestFocus()
                        grid.getChildAt(next - grid.firstVisiblePosition)?.requestFocus()
                    }
                }
            } else {
                closeOverlay()
                launchApp(entry)
            }
        }
        grid.nextFocusUpId = close.id
        close.nextFocusDownId = grid.id
        content.addView(grid, FrameLayout.LayoutParams(-1, -1))
        return grid
    }

    private fun addFavorite(entry: AppEntry) {
        if (favoriteApps.any { it.packageName == entry.packageName }) return
        favoriteApps = favoriteApps + entry
        store.savePackages(favoriteApps.map { it.packageName })
        renderFavorites(preserveFocus = false)
        lastMainFocus = favoritesRow.findViewWithTag(entry.packageName)
        Toast.makeText(this, getString(R.string.added_to_favorites, entry.label), Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val TAG_ADD = "add_apps"
        const val TAG_ALL = "all_apps"
        const val RESET_CONFIRMATION_MS = 4_000L
    }
}
