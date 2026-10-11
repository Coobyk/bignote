package com.coobyk.bignote

import android.app.PendingIntent
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.view.ContextThemeWrapper
import android.widget.RemoteViews
import com.google.android.material.R

class NoteWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, NoteWidget::class.java))
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun resolveColor(context: Context, attr: Int): Int {
            val ta = context.obtainStyledAttributes(intArrayOf(attr))
            val color = ta.getColor(0, 0)
            ta.recycle()
            return color
        }

        private fun deriveSurfaceFromWallpaper(context: Context): Int? {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return null
            return try {
                val wm = WallpaperManager.getInstance(context)
                val colors = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) ?: return null
                val primary = colors.primaryColor
                // Derive a light tinted surface from the wallpaper's primary color
                val hsv = FloatArray(3)
                Color.colorToHSV(primary.toArgb(), hsv)
                // Keep hue, reduce saturation for subtlety, high lightness for surface
                hsv[1] = hsv[1] * 0.12f  // very subtle saturation
                hsv[2] = 0.96f            // light surface
                Color.HSVToColor(hsv)
            } catch (e: Exception) {
                null
            }
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences("bignote", Context.MODE_PRIVATE)
            val text = prefs.getString("text", "") ?: ""

            val themed = ContextThemeWrapper(context, com.coobyk.bignote.R.style.Theme_BigNote)

            // Try wallpaper-derived color first, fall back to theme color
            val surface = deriveSurfaceFromWallpaper(context)
                ?: resolveColor(themed, R.attr.colorSurfaceContainer)
            val onSurface = resolveColor(themed, R.attr.colorOnSurface)

            val views = RemoteViews(context.packageName, com.coobyk.bignote.R.layout.widget_note)
            views.setTextViewText(com.coobyk.bignote.R.id.widget_text, text.ifEmpty { "Write it down…" })
            views.setInt(com.coobyk.bignote.R.id.widget_content, "setBackgroundColor", surface)
            views.setTextColor(com.coobyk.bignote.R.id.widget_text, onSurface)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(com.coobyk.bignote.R.id.widget_container, pendingIntent)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
