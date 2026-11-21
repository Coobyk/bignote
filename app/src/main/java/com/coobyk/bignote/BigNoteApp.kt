package com.coobyk.bignote

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration

class BigNoteApp : Application() {

    private var lastNightMode = -1

    /**
     * The launcher doesn't re-apply widget views when the system theme
     * changes, so push fresh light/dark variants ourselves.
     */
    private val configReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val night = currentNightMode(context)
            if (night != lastNightMode) {
                lastNightMode = night
                NoteWidget.updateAll(context)
                ColorPickerWidget.updateAll(context)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        lastNightMode = currentNightMode(this)
        registerReceiver(configReceiver, IntentFilter(Intent.ACTION_CONFIGURATION_CHANGED))
    }

    private fun currentNightMode(context: Context): Int =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
}
