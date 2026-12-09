package com.lansatortv.app

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import java.text.Collator
import java.util.Locale

internal data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable,
    val launchIntent: Intent,
)

internal object InstalledApps {
    fun load(context: Context): List<AppEntry> {
        val packageManager = context.packageManager
        val categories = listOf(
            Intent.CATEGORY_LAUNCHER,
            Intent.CATEGORY_LEANBACK_LAUNCHER,
        )
        val byPackage = linkedMapOf<String, AppEntry>()
        val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }

        for (category in categories) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            val resolved = try {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(query, 0)
            } catch (_: Exception) {
                emptyList()
            }

            for (resolveInfo in resolved) {
                val activityInfo = resolveInfo.activityInfo ?: continue
                val applicationInfo = activityInfo.applicationInfo ?: continue
                val activityName = activityInfo.name ?: continue
                val packageName = activityInfo.packageName ?: continue
                if (packageName == context.packageName || byPackage.containsKey(packageName)) continue

                val label = runCatching {
                    resolveInfo.loadLabel(packageManager).toString().trim()
                }.getOrDefault("").ifBlank {
                    runCatching {
                        packageManager.getApplicationLabel(applicationInfo).toString()
                    }.getOrDefault(packageName)
                }

                val icon = runCatching {
                    applicationInfo.loadIcon(packageManager)
                }.getOrNull() ?: context.drawableCompat(R.drawable.ic_app_default)

                val launchIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(category)
                    setClassName(packageName, activityName)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                }

                byPackage[packageName] = AppEntry(
                    packageName = packageName,
                    activityName = activityName,
                    label = label,
                    icon = icon,
                    launchIntent = launchIntent,
                )
            }
        }

        return byPackage.values.sortedWith { first, second ->
            collator.compare(first.label, second.label)
        }
    }
}
