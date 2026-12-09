package com.lansatortv.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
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
import android.widget.Space
import com.lansatortv.app.colorCompat
import com.lansatortv.app.dp
import com.lansatortv.app.drawableCompat

internal class MainActivity : Activity() {
    private enum class OverlayMode { SETTINGS, ADD_APPS, ALL_APPS }

    private lateinit var root: FrameLayout
    private lateinit var mainContent: LinearLayout
    private lateinit var settingsButton: SettingIconView
    private lateinit var leftArrow: ArrowButtonView
    private lateinit var rightArrow: ArrowButtonView
    private lateinit var favoritesScroll: HorizontalScrollView
    private lateinit var favoritesRow: LinearLayout

    private lateinit var store: FavoriteStore
    private var installedApps: List<AppEntry> = emptyList()
    private var favoriteApps: List<AppEntry> = emptyList()
    private var overlayRoot: FrameLayout? = null
    private var lastMainFocus: View? = null
    private var resetButton: SettingIconView? = null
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
        if (overlayRoot != null) closeOverlay() else moveTaskToBack(true)
    }

    @Suppress("DEPRECATION")
    private fun configureWindow() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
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
            addView(GradientBackgroundView(this@MainActivity), FrameLayout.LayoutParams(-1, -1))
        }

        mainContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val horizontalPadding = dp(36)
            setPadding(horizontalPadding, dp(24), horizontalPadding, dp(24))
            clipChildren = false
            clipToPadding = false
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_VERTICAL)
        }
        val brandIcon = ImageView(this).apply {
            setImageDrawable(drawableCompat(R.drawable.ic_tv))
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        header.addView(brandIcon, LinearLayout.LayoutParams(dp(30), dp(30)))
        header.addView(Space(this), LinearLayout.LayoutParams(0, 1, 1f))

        settingsButton = SettingIconView(
            this,
            R.drawable.ic_settings,
            getString(R.string.settings),
            showState = false,
        ).apply {
            layoutParams = LinearLayout.LayoutParams(dp(50), dp(50))
            setOnClickListener { showOverlay(OverlayMode.SETTINGS) }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus()) lastMainFocus = this }
        }
        header.addView(settingsButton)
        mainContent.addView(header, LinearLayout.LayoutParams(-1, dp(50)))
        mainContent.addView(Space(this), LinearLayout.LayoutParams(0, 0, 1f))

        leftArrow = ArrowButtonView(
            this,
            R.drawable.ic_chevron_left,
            getString(R.string.scroll_left),
        ).apply {
            setOnClickListener { scrollFavorites(forward = false) }
            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus()) {
                    lastMainFocus = this
                    alpha = 1f
                } else {
                    updateArrowAlpha()
                }
            }
        }
        rightArrow = ArrowButtonView(
            this,
            R.drawable.ic_chevron_right,
            getString(R.string.scroll_right),
        ).apply {
            setOnClickListener { scrollFavorites(forward = true) }
            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus()) {
                    lastMainFocus = this
                    alpha = 1f
                } else {
                    updateArrowAlpha()
                }
            }
        }

        favoritesScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
            setFillViewport(true)
            clipToPadding = false
            clipChildren = false
            setPadding(0, dp(8), 0, dp(8))
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
        }
        favoritesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_HORIZONTAL)
            clipChildren = false
            clipToPadding = false
        }
        favoritesScroll.addView(favoritesRow, FrameLayout.LayoutParams(-2, -2))
        favoritesScroll.viewTreeObserver.addOnScrollChangedListener { updateArrowAlpha() }

        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER_VERTICAL)
            clipChildren = false
            clipToPadding = false
        }
        bottomBar.addView(leftArrow)
        bottomBar.addView(
            favoritesScroll,
            LinearLayout.LayoutParams(0, dp(92), 1f).apply {
                marginStart = dp(10)
                marginEnd = dp(10)
            },
        )
        bottomBar.addView(rightArrow)
        mainContent.addView(bottomBar, LinearLayout.LayoutParams(-1, dp(92)))

        settingsButton.nextFocusDownId = leftArrow.id
        leftArrow.nextFocusUpId = settingsButton.id
        rightArrow.nextFocusUpId = settingsButton.id
        root.addView(mainContent, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun refreshInstalledApps(initial: Boolean) {
        val previousPackages = installedApps.map { it.packageName }
        val previousFavorites = favoriteApps.map { it.packageName }
        installedApps = InstalledApps.load(this)
        val byPackage = installedApps.associateBy { it.packageName }
        favoriteApps = store.loadPackages(installedApps).mapNotNull(byPackage::get)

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

        val favoriteTiles = favoriteApps.map { entry ->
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

        val tiles = favoriteTiles + addTile + allTile
        val spacing = if (store.compactMode) 8 else 10
        tiles.forEachIndexed { index, tile ->
            tile.nextFocusUpId = settingsButton.id
            if (index > 0) {
                tile.nextFocusLeftId = tiles[index - 1].id
                favoritesRow.addView(Space(this), LinearLayout.LayoutParams(dp(spacing), 1))
            }
            favoritesRow.addView(tile)
        }
        if (tiles.isNotEmpty()) {
            tiles.first().nextFocusLeftId = leftArrow.id
            tiles.last().nextFocusRightId = rightArrow.id
            leftArrow.nextFocusRightId = tiles.first().id
            rightArrow.nextFocusLeftId = tiles.last().id
        }

        if (focusedTag != null) {
            val replacement = findTile(focusedTag)
            if (replacement != null) lastMainFocus = replacement
            if (preserveFocus) favoritesRow.post { replacement?.requestFocus() }
        }
        favoritesRow.post { updateArrowAlpha() }
    }

    private fun updateArrowAlpha() {
        val maxScroll = (favoritesRow.width - favoritesScroll.width).coerceAtLeast(0)
        leftArrow.alpha = if (favoritesScroll.scrollX <= 1) 0.35f else 1f
        rightArrow.alpha = if (favoritesScroll.scrollX >= maxScroll - 1) 0.35f else 1f
    }

    private fun scrollFavorites(forward: Boolean) {
        val distance = (favoritesScroll.width * 0.75f).toInt().coerceAtLeast(dp(120))
        val target = if (forward) favoritesScroll.scrollX + distance else favoritesScroll.scrollX - distance
        favoritesScroll.smoothScrollTo(target, 0)
        haptic()
    }

    private fun firstMainTarget(): View? =
        findTile(favoriteApps.firstOrNull()?.packageName ?: TAG_ADD)

    private fun findTile(tag: String): View? {
        val view: View? = favoritesRow.findViewWithTag(tag)
        return view
    }

    private fun launchApp(entry: AppEntry) {
        try {
            startActivity(entry.launchIntent)
        } catch (_: Exception) {
            haptic()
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
        val maxWidth = if (isSettings) 520 else 920
        val maxHeight = if (isSettings) 240 else 620
        val panelWidth = minOf(maxWidth, resources.configuration.screenWidthDp - 48)
        val panelHeight = minOf(maxHeight, resources.configuration.screenHeightDp - 40)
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
        overlay.addView(
            panel,
            FrameLayout.LayoutParams(dp(panelWidth), dp(panelHeight)).apply { gravity = Gravity.CENTER },
        )

        val target = when (mode) {
            OverlayMode.SETTINGS -> buildSettingsPanel(panel)
            OverlayMode.ADD_APPS -> buildPickerPanel(panel, addMode = true)
            OverlayMode.ALL_APPS -> buildPickerPanel(panel, addMode = false)
        }

        overlayRoot = overlay
        root.addView(overlay, FrameLayout.LayoutParams(-1, -1))
        panel.alpha = 0f
        panel.scaleX = 0.97f
        panel.scaleY = 0.97f
        panel.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(170).start()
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
        resetButton = null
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

    private fun overlayHeader(panel: FrameLayout, modeIconRes: Int): Pair<FrameLayout, ArrowButtonView> {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
        }
        val header = FrameLayout(this).apply {
            setPadding(dp(18), dp(8), dp(18), dp(8))
        }
        val modeIcon = ImageView(this).apply {
            setImageDrawable(drawableCompat(modeIconRes))
            scaleType = ImageView.ScaleType.FIT_CENTER
            alpha = 0.75f
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        header.addView(
            modeIcon,
            FrameLayout.LayoutParams(dp(28), dp(28)).apply { gravity = Gravity.CENTER_VERTICAL },
        )
        val close = ArrowButtonView(this, R.drawable.ic_arrow_back, getString(R.string.back)).apply {
            layoutParams = FrameLayout.LayoutParams(dp(46), dp(46)).apply {
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
            }
            setOnClickListener { closeOverlay() }
        }
        header.addView(close)
        container.addView(header, LinearLayout.LayoutParams(-1, dp(62)))
        container.addView(
            View(this).apply { setBackgroundColor(0xFF273247.toInt()) },
            LinearLayout.LayoutParams(-1, dp(1)).apply {
                marginStart = dp(18)
                marginEnd = dp(18)
            },
        )
        val content = FrameLayout(this)
        container.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        panel.addView(container, FrameLayout.LayoutParams(-1, -1))
        return content to close
    }

    private fun buildSettingsPanel(panel: FrameLayout): View {
        val (content, close) = overlayHeader(panel, R.drawable.ic_settings)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setGravity(Gravity.CENTER)
            clipChildren = false
        }

        val glowButton = SettingIconView(
            this,
            R.drawable.ic_sparkles,
            getString(R.string.glow_title),
            showState = true,
        ).apply {
            setChecked(store.glowEnabled)
            setOnClickListener {
                store.glowEnabled = !store.glowEnabled
                setChecked(store.glowEnabled)
                updateGlowPreference()
                haptic()
            }
        }
        val compactButton = SettingIconView(
            this,
            R.drawable.ic_apps,
            getString(R.string.compact_title),
            showState = true,
        ).apply {
            setChecked(store.compactMode)
            setOnClickListener {
                store.compactMode = !store.compactMode
                setChecked(store.compactMode)
                renderFavorites(preserveFocus = false)
                haptic()
            }
        }
        val homeButton = SettingIconView(
            this,
            R.drawable.ic_home,
            getString(R.string.home_title),
            showState = false,
        ).apply {
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                } catch (_: Exception) {
                    haptic()
                }
            }
        }
        val reset = SettingIconView(
            this,
            R.drawable.ic_refresh,
            getString(R.string.reset_title),
            showState = false,
        ).apply {
            setOnClickListener { handleResetFavorites(this) }
        }
        resetButton = reset

        val buttons = listOf(glowButton, compactButton, homeButton, reset)
        buttons.forEachIndexed { index, button ->
            button.nextFocusUpId = close.id
            if (index > 0) {
                button.nextFocusLeftId = buttons[index - 1].id
                row.addView(Space(this), LinearLayout.LayoutParams(dp(16), 1))
            }
            if (index < buttons.lastIndex) button.nextFocusRightId = buttons[index + 1].id
            row.addView(button)
        }
        close.nextFocusDownId = glowButton.id
        content.addView(
            row,
            FrameLayout.LayoutParams(-1, -1).apply { gravity = Gravity.CENTER },
        )
        return glowButton
    }

    private fun updateGlowPreference() {
        for (index in 0 until favoritesRow.childCount) {
            (favoritesRow.getChildAt(index) as? AppTileView)?.glowEnabled = store.glowEnabled
        }
    }

    private fun handleResetFavorites(button: SettingIconView) {
        if (favoriteApps.isEmpty()) {
            haptic()
            return
        }
        if (!resetArmed) {
            resetArmed = true
            button.alpha = 0.55f
            haptic()
            mainHandler.postDelayed({
                resetArmed = false
                button.alpha = 1f
            }, RESET_CONFIRMATION_MS)
            return
        }

        resetArmed = false
        mainHandler.removeCallbacksAndMessages(null)
        button.alpha = 1f
        store.savePackages(emptyList())
        favoriteApps = emptyList()
        renderFavorites(preserveFocus = false)
        haptic()
    }

    private fun buildPickerPanel(panel: FrameLayout, addMode: Boolean): View {
        val modeIcon = if (addMode) R.drawable.ic_add else R.drawable.ic_apps
        val (content, close) = overlayHeader(panel, modeIcon)
        var items = if (addMode) {
            val favoritePackages = favoriteApps.map { it.packageName }.toSet()
            installedApps.filterNot { it.packageName in favoritePackages }
        } else {
            installedApps
        }

        val emptyIcon = ImageView(this).apply {
            setImageDrawable(drawableCompat(modeIcon))
            scaleType = ImageView.ScaleType.FIT_CENTER
            alpha = 0.35f
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        content.addView(
            emptyIcon,
            FrameLayout.LayoutParams(dp(64), dp(64)).apply { gravity = Gravity.CENTER },
        )
        if (items.isEmpty()) {
            close.nextFocusDownId = View.NO_ID
            return close
        }
        emptyIcon.visibility = View.GONE

        val grid = GridView(this).apply {
            isVerticalScrollBarEnabled = false
            isSmoothScrollbarEnabled = true
            clipToPadding = false
            clipChildren = false
            setPadding(dp(8), dp(8), dp(8), dp(8))
            selector = ColorDrawable(Color.TRANSPARENT)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            gravity = Gravity.TOP
            horizontalSpacing = dp(14)
            verticalSpacing = dp(14)
            id = View.generateViewId()
        }
        val availableWidth = (panel.layoutParams.width - dp(32)).coerceAtLeast(dp(240))
        val columns = (availableWidth / dp(84)).coerceIn(5, 12)
        val spacing = dp(14)
        val cellWidth = ((availableWidth - spacing * (columns - 1)) / columns).coerceAtLeast(dp(64))
        val cellHeight = cellWidth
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
                    emptyIcon.visibility = View.VISIBLE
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
        lastMainFocus = findTile(entry.packageName)
        haptic()
    }

    private fun haptic() {
        window.decorView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    private companion object {
        const val TAG_ADD = "add_apps"
        const val TAG_ALL = "all_apps"
        const val RESET_CONFIRMATION_MS = 4_000L
    }
}
