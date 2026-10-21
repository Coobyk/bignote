package com.coobyk.bignote

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.materialkolor.dynamiccolor.MaterialDynamicColors
import com.materialkolor.hct.Hct
import com.materialkolor.quantize.QuantizerCelebi
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.score.Score

/**
 * Extracts wallpaper colors and generates Material You palette using
 * SchemeTonalSpot — the same style Nothing OS uses (TONAL_SPOT overlay).
 *
 * Nothing doesn't expose its tint to 3rd-party apps, so we replicate
 * the algorithm: quantize wallpaper → score best source color →
 * build TonalSpot scheme → read container/surface colors.
 */
object NothingTintEngine {

    data class Tint(
        val sourceColor: Int,
        val surface: Int,
        val surfaceContainerLowest: Int,
        val surfaceContainerLow: Int,
        val surfaceContainer: Int,
        val surfaceContainerHigh: Int,
        val surfaceContainerHighest: Int,
        val onSurface: Int,
        val surfaceVariant: Int,
        val onSurfaceVariant: Int,
        val primaryContainer: Int,
        val onPrimaryContainer: Int,
        val secondaryContainer: Int,
        val onSecondaryContainer: Int,
        val tertiaryContainer: Int,
        val onTertiaryContainer: Int,
    )

    private var cached: Tint? = null
    private var cachedWpHash: Int = 0
    private val lock = Any()

    fun get(context: Context): Tint {
        synchronized(lock) {
            val wpManager = WallpaperManager.getInstance(context)
            val wpInfo = wpManager.wallpaperInfo
            val wpHash = (wpInfo?.serviceName ?: "static").hashCode()

            cached?.let { if (it.sourceColor != 0 && cachedWpHash == wpHash) return it }

            val tint = compute(context)
            cached = tint
            cachedWpHash = wpHash
            return tint
        }
    }

    fun invalidate() {
        synchronized(lock) { cached = null }
    }

    private fun compute(context: Context): Tint {
        val bitmap = loadWallpaperBitmap(context)
        val sourceColor = extractSourceColor(bitmap)
        bitmap.recycle()

        val scheme = SchemeTonalSpot(Hct.fromInt(sourceColor), false, 0.0)
        val colors = MaterialDynamicColors(false)

        return Tint(
            sourceColor = sourceColor,
            surface = colors.surface().getArgb(scheme),
            surfaceContainerLowest = colors.surfaceContainerLowest().getArgb(scheme),
            surfaceContainerLow = colors.surfaceContainerLow().getArgb(scheme),
            surfaceContainer = colors.surfaceContainer().getArgb(scheme),
            surfaceContainerHigh = colors.surfaceContainerHigh().getArgb(scheme),
            surfaceContainerHighest = colors.surfaceContainerHighest().getArgb(scheme),
            onSurface = colors.onSurface().getArgb(scheme),
            surfaceVariant = colors.surfaceVariant().getArgb(scheme),
            onSurfaceVariant = colors.onSurfaceVariant().getArgb(scheme),
            primaryContainer = colors.primaryContainer().getArgb(scheme),
            onPrimaryContainer = colors.onPrimaryContainer().getArgb(scheme),
            secondaryContainer = colors.secondaryContainer().getArgb(scheme),
            onSecondaryContainer = colors.onSecondaryContainer().getArgb(scheme),
            tertiaryContainer = colors.tertiaryContainer().getArgb(scheme),
            onTertiaryContainer = colors.onTertiaryContainer().getArgb(scheme),
        )
    }

    private fun loadWallpaperBitmap(context: Context): Bitmap {
        val wm = WallpaperManager.getInstance(context)
        val raw: android.graphics.drawable.Drawable = wm.drawable
            ?: return Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)

        val bmp: Bitmap = if (raw is android.graphics.drawable.BitmapDrawable && raw.bitmap != null) {
            raw.bitmap!!
        } else {
            val w = raw.intrinsicWidth.coerceIn(1, 192)
            val h = raw.intrinsicHeight.coerceIn(1, 192)
            val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(b)
            raw.setBounds(0, 0, w, h)
            raw.draw(canvas)
            b
        }
        // Downsample for quantization speed
        val size = 128
        val targetH = (bmp.height * size / bmp.width).coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bmp, size, targetH, true)
    }

    /**
     * Quantize wallpaper pixels and score them like Material You does.
     * Returns the best source color ARGB.
     */
    private fun extractSourceColor(bitmap: Bitmap): Int {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        // Quantize to at most 128 colors (Material You default is 128)
        val quantized = QuantizerCelebi.quantize(pixels, 128)

        // Score and pick the best source color
        val scored = Score.score(quantized, 4, null, true)
        val best = scored.firstOrNull() ?: pixels[pixels.size / 2]

        return best
    }
}
