package com.coobyk.bignote

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.ContextThemeWrapper
import android.widget.RemoteViews
import com.google.android.material.R as MR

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

        data class ColorEntry(val name: String, val attr: Int, val blend: List<Int> = emptyList(), val weights: List<Float> = emptyList())

        val COLORS = listOf(
            ColorEntry("primary", MR.attr.colorPrimary),
            ColorEntry("onPrimary", MR.attr.colorOnPrimary),
            ColorEntry("primaryContainer", MR.attr.colorPrimaryContainer),
            ColorEntry("onPrimaryContainer", MR.attr.colorOnPrimaryContainer),
            ColorEntry("secondary", MR.attr.colorSecondary),
            ColorEntry("onSecondary", MR.attr.colorOnSecondary),
            ColorEntry("secondaryContainer", MR.attr.colorSecondaryContainer),
            ColorEntry("onSecondaryContainer", MR.attr.colorOnSecondaryContainer),
            ColorEntry("tertiary", MR.attr.colorTertiary),
            ColorEntry("onTertiary", MR.attr.colorOnTertiary),
            ColorEntry("tertiaryContainer", MR.attr.colorTertiaryContainer),
            ColorEntry("onTertiaryContainer", MR.attr.colorOnTertiaryContainer),
            ColorEntry("surface", MR.attr.colorSurface),
            ColorEntry("onSurface", MR.attr.colorOnSurface),
            ColorEntry("surfaceVariant", MR.attr.colorSurfaceVariant),
            ColorEntry("onSurfaceVariant", MR.attr.colorOnSurfaceVariant),
            ColorEntry("surfaceContainer", MR.attr.colorSurfaceContainer),
            ColorEntry("surfaceContainerLow", MR.attr.colorSurfaceContainerLow),
            ColorEntry("surfaceContainerHigh", MR.attr.colorSurfaceContainerHigh),
            ColorEntry("surfaceContainerHighest", MR.attr.colorSurfaceContainerHighest),
            ColorEntry("surfaceContainerLowest", MR.attr.colorSurfaceContainerLowest),
            ColorEntry("outline", MR.attr.colorOutline),
            ColorEntry("outlineVariant", MR.attr.colorOutlineVariant),
            // Best matches for Nothing OS tint (#FBEDF3)
            ColorEntry("BEST tc25 scl75", 0, listOf(MR.attr.colorTertiaryContainer, MR.attr.colorSurfaceContainerLow), listOf(0.25f, 0.75f)),
            ColorEntry("tc28 scl72", 0, listOf(MR.attr.colorTertiaryContainer, MR.attr.colorSurfaceContainerLow), listOf(0.28f, 0.72f)),
            ColorEntry("tc30 scl70", 0, listOf(MR.attr.colorTertiaryContainer, MR.attr.colorSurfaceContainerLow), listOf(0.30f, 0.70f)),
            ColorEntry("surf65 tc35", 0, listOf(MR.attr.colorSurface, MR.attr.colorTertiaryContainer), listOf(0.65f, 0.35f)),
            ColorEntry("surf62 tc38", 0, listOf(MR.attr.colorSurface, MR.attr.colorTertiaryContainer), listOf(0.62f, 0.38f)),
            ColorEntry("surf60 tc40", 0, listOf(MR.attr.colorSurface, MR.attr.colorTertiaryContainer), listOf(0.60f, 0.40f)),
            // Blends of the three containers
            ColorEntry("mix 3equal", 0, listOf(MR.attr.colorPrimaryContainer, MR.attr.colorSecondaryContainer, MR.attr.colorTertiaryContainer), listOf(1f, 1f, 1f)),
            ColorEntry("mix P60 S25 T15", 0, listOf(MR.attr.colorPrimaryContainer, MR.attr.colorSecondaryContainer, MR.attr.colorTertiaryContainer), listOf(0.60f, 0.25f, 0.15f)),
            ColorEntry("mix P40 S35 T25", 0, listOf(MR.attr.colorPrimaryContainer, MR.attr.colorSecondaryContainer, MR.attr.colorTertiaryContainer), listOf(0.40f, 0.35f, 0.25f)),
            ColorEntry("mix P25 S40 T35", 0, listOf(MR.attr.colorPrimaryContainer, MR.attr.colorSecondaryContainer, MR.attr.colorTertiaryContainer), listOf(0.25f, 0.40f, 0.35f)),
            ColorEntry("mix P15 S30 T55", 0, listOf(MR.attr.colorPrimaryContainer, MR.attr.colorSecondaryContainer, MR.attr.colorTertiaryContainer), listOf(0.15f, 0.30f, 0.55f)),
            ColorEntry("mix P50 T50", 0, listOf(MR.attr.colorPrimaryContainer, MR.attr.colorTertiaryContainer), listOf(0.50f, 0.50f)),
            ColorEntry("mix S50 T50", 0, listOf(MR.attr.colorSecondaryContainer, MR.attr.colorTertiaryContainer), listOf(0.50f, 0.50f)),
            ColorEntry("mix P50 S50", 0, listOf(MR.attr.colorPrimaryContainer, MR.attr.colorSecondaryContainer), listOf(0.50f, 0.50f)),
        )

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ColorPickerWidget::class.java))
            val prefs = context.getSharedPreferences("colorpicker", Context.MODE_PRIVATE)
            for (id in ids) {
                val idx = prefs.getInt("idx_$id", -1)
                updateWidget(context, manager, id, idx)
            }
        }

        private fun resolveColor(context: Context, attr: Int): Int {
            val ta = context.obtainStyledAttributes(intArrayOf(attr))
            val color = ta.getColor(0, 0)
            ta.recycle()
            return color
        }

        private fun blendColors(context: Context, attrs: List<Int>, weights: List<Float>): Int {
            val totalWeight = weights.sum()
            var r = 0f; var g = 0f; var b = 0f
            for ((i, attr) in attrs.withIndex()) {
                val c = resolveColor(context, attr)
                val w = weights.getOrElse(i) { 1f } / totalWeight
                r += Color.red(c) * w
                g += Color.green(c) * w
                b += Color.blue(c) * w
            }
            return Color.rgb(r.toInt().coerceIn(0, 255), g.toInt().coerceIn(0, 255), b.toInt().coerceIn(0, 255))
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int,
            colorIndex: Int
        ) {
            val dynamicContext = com.google.android.material.color.DynamicColors.wrapContextIfAvailable(context)
            val themed = ContextThemeWrapper(dynamicContext, com.coobyk.bignote.R.style.Theme_BigNote)

            val surface = resolveColor(themed, MR.attr.colorSurface)
            val onSurface = resolveColor(themed, MR.attr.colorOnSurface)

            val views = RemoteViews(context.packageName, com.coobyk.bignote.R.layout.widget_color_picker)

            if (colorIndex >= 0 && colorIndex < COLORS.size) {
                val entry = COLORS[colorIndex]
                val color = if (entry.blend.isNotEmpty()) {
                    blendColors(themed, entry.blend, entry.weights)
                } else {
                    resolveColor(themed, entry.attr)
                }
                views.setInt(com.coobyk.bignote.R.id.color_widget_container, "setBackgroundColor", color)
                val luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0
                val textColor = if (luminance > 0.5) onSurface else surface
                views.setTextColor(com.coobyk.bignote.R.id.color_name, textColor)
                views.setTextViewText(com.coobyk.bignote.R.id.color_name, entry.name)
            } else {
                views.setInt(com.coobyk.bignote.R.id.color_widget_container, "setBackgroundColor", surface)
                views.setTextColor(com.coobyk.bignote.R.id.color_name, onSurface)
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
