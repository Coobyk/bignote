package com.coobyk.bignote

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.widget.RemoteViews
import kotlin.reflect.full.memberProperties

class ColorPickerWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId, -1)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_CYCLE) {
            val appWidgetId = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                val prefs = context.getSharedPreferences("colorpicker", Context.MODE_PRIVATE)
                val idx = prefs.getInt("idx_$appWidgetId", -1)
                val newIdx = (idx + 1) % COLORS.size
                prefs.edit().putInt("idx_$appWidgetId", newIdx).apply()
                val manager = AppWidgetManager.getInstance(context)
                updateWidget(context, manager, appWidgetId, newIdx)
            }
        }
    }

    companion object {
        const val ACTION_CYCLE = "com.coobyk.bignote.ACTION_CYCLE_COLOR"

        /**
         * Each entry names a field on NothingTintEngine.Tint.
         * Tint is generated live from wallpaper via SchemeTonalSpot.
         */
        data class ColorEntry(val name: String, val tintField: String)

        val COLORS = listOf(
            ColorEntry("source", "sourceColor"),
            ColorEntry("surface", "surface"),
            ColorEntry("surfaceContainerLowest", "surfaceContainerLowest"),
            ColorEntry("surfaceContainerLow", "surfaceContainerLow"),
            ColorEntry("surfaceContainer", "surfaceContainer"),
            ColorEntry("surfaceContainerHigh", "surfaceContainerHigh"),
            ColorEntry("surfaceContainerHighest", "surfaceContainerHighest"),
            ColorEntry("onSurface", "onSurface"),
            ColorEntry("surfaceVariant", "surfaceVariant"),
            ColorEntry("onSurfaceVariant", "onSurfaceVariant"),
            ColorEntry("primaryContainer", "primaryContainer"),
            ColorEntry("onPrimaryContainer", "onPrimaryContainer"),
            ColorEntry("secondaryContainer", "secondaryContainer"),
            ColorEntry("onSecondaryContainer", "onSecondaryContainer"),
            ColorEntry("tertiaryContainer", "tertiaryContainer"),
            ColorEntry("onTertiaryContainer", "onTertiaryContainer"),
        )

        fun updateAll(context: Context) {
            NothingTintEngine.invalidate()
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ColorPickerWidget::class.java))
            val prefs = context.getSharedPreferences("colorpicker", Context.MODE_PRIVATE)
            for (id in ids) {
                val idx = prefs.getInt("idx_$id", -1)
                updateWidget(context, manager, id, idx)
            }
        }

        private fun resolveTintColor(tint: NothingTintEngine.Tint, field: String): Int {
            val prop = NothingTintEngine.Tint::class.memberProperties.find { it.name == field }
            return prop?.get(tint) as? Int ?: tint.surface
        }

        private fun luminance(color: Int): Double =
            (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int,
            colorIndex: Int
        ) {
            try {
                applyWidget(context, manager, appWidgetId, colorIndex)
            } catch (e: Exception) {
                android.util.Log.e("ColorPickerWidget", "Widget update failed", e)
                manager.updateAppWidget(appWidgetId, fallbackViews(context))
            }
        }

        private fun fallbackViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, com.coobyk.bignote.R.layout.widget_color_picker)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                views.setColorInt(
                    com.coobyk.bignote.R.id.color_widget_container, "setBackgroundColor",
                    0xFFF2EDF6.toInt(), 0xFF1F1F24.toInt()
                )
                views.setColorInt(
                    com.coobyk.bignote.R.id.color_name, "setTextColor",
                    0xFF1B1B21.toInt(), 0xFFE4E2E9.toInt()
                )
            } else if (NothingTintEngine.isDarkMode(context)) {
                views.setInt(com.coobyk.bignote.R.id.color_widget_container, "setBackgroundColor", 0xFF1F1F24.toInt())
                views.setTextColor(com.coobyk.bignote.R.id.color_name, 0xFFE4E2E9.toInt())
            } else {
                views.setInt(com.coobyk.bignote.R.id.color_widget_container, "setBackgroundColor", 0xFFF2EDF6.toInt())
                views.setTextColor(com.coobyk.bignote.R.id.color_name, 0xFF1B1B21.toInt())
            }
            views.setTextViewText(com.coobyk.bignote.R.id.color_name, "Tap to cycle")
            return views
        }

        private fun applyWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int,
            colorIndex: Int
        ) {
            val views = RemoteViews(context.packageName, com.coobyk.bignote.R.layout.widget_color_picker)

            if (colorIndex >= 0 && colorIndex < COLORS.size) {
                val entry = COLORS[colorIndex]
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val light = NothingTintEngine.get(context, false)
                    val dark = NothingTintEngine.get(context, true)
                    val bgLight = resolveTintColor(light, entry.tintField)
                    val bgDark = resolveTintColor(dark, entry.tintField)
                    val fgLight = if (luminance(bgLight) > 0.5) light.onSurface else light.surface
                    val fgDark = if (luminance(bgDark) > 0.5) dark.onSurface else dark.surface
                    views.setColorInt(
                        com.coobyk.bignote.R.id.color_widget_container,
                        "setBackgroundColor", bgLight, bgDark
                    )
                    views.setColorInt(
                        com.coobyk.bignote.R.id.color_name, "setTextColor", fgLight, fgDark
                    )
                } else {
                    val tint = NothingTintEngine.get(context)
                    val bg = resolveTintColor(tint, entry.tintField)
                    views.setInt(com.coobyk.bignote.R.id.color_widget_container, "setBackgroundColor", bg)
                    val fg = if (luminance(bg) > 0.5) tint.onSurface else tint.surface
                    views.setTextColor(com.coobyk.bignote.R.id.color_name, fg)
                }
                views.setTextViewText(com.coobyk.bignote.R.id.color_name, entry.name)
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val light = NothingTintEngine.get(context, false)
                    val dark = NothingTintEngine.get(context, true)
                    views.setColorInt(
                        com.coobyk.bignote.R.id.color_widget_container,
                        "setBackgroundColor", light.surface, dark.surface
                    )
                    views.setColorInt(
                        com.coobyk.bignote.R.id.color_name, "setTextColor",
                        light.onSurface, dark.onSurface
                    )
                } else {
                    val tint = NothingTintEngine.get(context)
                    views.setInt(com.coobyk.bignote.R.id.color_widget_container, "setBackgroundColor", tint.surface)
                    views.setTextColor(com.coobyk.bignote.R.id.color_name, tint.onSurface)
                }
                views.setTextViewText(com.coobyk.bignote.R.id.color_name, "Tap to cycle")
            }

            val intent = Intent(context, ColorPickerWidget::class.java).apply {
                action = ACTION_CYCLE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, appWidgetId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(com.coobyk.bignote.R.id.color_widget_container, pendingIntent)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
