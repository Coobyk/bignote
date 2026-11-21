package com.coobyk.bignote

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews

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

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            try {
                applyWidget(context, manager, appWidgetId)
            } catch (e: Exception) {
                android.util.Log.e("NoteWidget", "Widget update failed", e)
                manager.updateAppWidget(appWidgetId, fallbackViews(context))
            }
        }

        private fun fallbackViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, com.coobyk.bignote.R.layout.widget_note)
            views.setTextViewText(com.coobyk.bignote.R.id.widget_text, "Write it down…")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                views.setColorInt(
                    com.coobyk.bignote.R.id.widget_content, "setBackgroundColor",
                    0xFFF2EDF6.toInt(), 0xFF1F1F24.toInt()
                )
                views.setColorInt(
                    com.coobyk.bignote.R.id.widget_text, "setTextColor",
                    0xFF1B1B21.toInt(), 0xFFE4E2E9.toInt()
                )
            } else if (NothingTintEngine.isDarkMode(context)) {
                views.setInt(com.coobyk.bignote.R.id.widget_content, "setBackgroundColor", 0xFF1F1F24.toInt())
                views.setTextColor(com.coobyk.bignote.R.id.widget_text, 0xFFE4E2E9.toInt())
            } else {
                views.setInt(com.coobyk.bignote.R.id.widget_content, "setBackgroundColor", 0xFFF2EDF6.toInt())
                views.setTextColor(com.coobyk.bignote.R.id.widget_text, 0xFF1B1B21.toInt())
            }
            return views
        }

        private fun applyWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences("bignote", Context.MODE_PRIVATE)
            val text = prefs.getString("text", "") ?: ""

            val views = RemoteViews(context.packageName, com.coobyk.bignote.R.layout.widget_note)
            views.setTextViewText(com.coobyk.bignote.R.id.widget_text, text.ifEmpty { "Write it down…" })

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val light = NothingTintEngine.get(context, false)
                val dark = NothingTintEngine.get(context, true)
                views.setColorInt(
                    com.coobyk.bignote.R.id.widget_content, "setBackgroundColor",
                    light.surfaceContainer, dark.surfaceContainer
                )
                views.setColorInt(
                    com.coobyk.bignote.R.id.widget_text, "setTextColor",
                    light.onSurface, dark.onSurface
                )
            } else {
                val tint = NothingTintEngine.get(context)
                views.setInt(com.coobyk.bignote.R.id.widget_content, "setBackgroundColor", tint.surfaceContainer)
                views.setTextColor(com.coobyk.bignote.R.id.widget_text, tint.onSurface)
            }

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
