package com.bignote.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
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
            val prefs = context.getSharedPreferences("bignote", Context.MODE_PRIVATE)
            val text = prefs.getString("text", "") ?: ""

            val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val isDark = uiMode == Configuration.UI_MODE_NIGHT_YES

            val views = RemoteViews(context.packageName, R.layout.widget_note)
            views.setTextViewText(R.id.widget_text, text.ifEmpty { "Write it down…" })

            if (isDark) {
                views.setInt(R.id.widget_container, "setBackgroundResource", R.drawable.widget_background_dark)
                views.setTextColor(R.id.widget_text, 0xFFFFFFFF.toInt())
            } else {
                views.setInt(R.id.widget_container, "setBackgroundResource", R.drawable.widget_background_light)
                views.setTextColor(R.id.widget_text, 0xFF111111.toInt())
            }

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
