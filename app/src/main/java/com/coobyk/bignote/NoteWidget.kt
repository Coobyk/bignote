package com.coobyk.bignote

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.ContextThemeWrapper
import android.widget.RemoteViews
import com.google.android.material.R
import com.google.android.material.color.DynamicColors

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

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences("bignote", Context.MODE_PRIVATE)
            val text = prefs.getString("text", "") ?: ""

            val dynamicContext = DynamicColors.wrapContextIfAvailable(context)
            val themed = ContextThemeWrapper(dynamicContext, com.coobyk.bignote.R.style.Theme_BigNote)

            // Blend surfaceContainerLow 60% + surfaceContainerHigh 40% to match Nothing OS tint (#EEF0F7)
            val scl = resolveColor(themed, R.attr.colorSurfaceContainerLow)
            val sch = resolveColor(themed, R.attr.colorSurfaceContainerHigh)
            val r = (android.graphics.Color.red(scl) * 0.60f + android.graphics.Color.red(sch) * 0.40f).toInt()
            val g = (android.graphics.Color.green(scl) * 0.60f + android.graphics.Color.green(sch) * 0.40f).toInt()
            val b = (android.graphics.Color.blue(scl) * 0.60f + android.graphics.Color.blue(sch) * 0.40f).toInt()
            val surface = android.graphics.Color.rgb(r.coerceIn(0,255), g.coerceIn(0,255), b.coerceIn(0,255))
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
