package com.lansatortv.app

import android.content.Context
import org.json.JSONArray

internal class FavoriteStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun loadPackages(available: List<AppEntry>): List<String> {
        if (!preferences.contains(FAVORITES_KEY)) {
            val initial = available.take(DEFAULT_FAVORITE_COUNT).map { it.packageName }
            savePackages(initial)
            return initial
        }

        val saved = preferences.getString(FAVORITES_KEY, "[]").orEmpty()
        return runCatching {
            val array = JSONArray(saved)
            buildList {
                for (index in 0 until array.length()) {
                    add(array.getString(index))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun savePackages(packages: List<String>) {
        val array = JSONArray()
        packages.forEach(array::put)
        preferences.edit().putString(FAVORITES_KEY, array.toString()).apply()
    }

    var glowEnabled: Boolean
        get() = preferences.getBoolean(GLOW_KEY, true)
        set(value) = preferences.edit().putBoolean(GLOW_KEY, value).apply()

    var compactMode: Boolean
        get() = preferences.getBoolean(COMPACT_KEY, false)
        set(value) = preferences.edit().putBoolean(COMPACT_KEY, value).apply()

    private companion object {
        const val PREFERENCES = "lansator_tv_preferences"
        const val FAVORITES_KEY = "favorite_packages"
        const val GLOW_KEY = "selector_glow"
        const val COMPACT_KEY = "compact_mode"
        const val DEFAULT_FAVORITE_COUNT = 4
    }
}
