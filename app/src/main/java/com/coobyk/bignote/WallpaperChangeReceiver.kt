package com.coobyk.bignote

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WallpaperChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_WALLPAPER_CHANGED) {
            NothingTintEngine.invalidate()
            NoteWidget.updateAll(context)
            ColorPickerWidget.updateAll(context)
        }
    }
}
