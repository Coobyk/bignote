package com.coobyk.bignote

import android.app.WallpaperManager
import android.content.Context
import android.content.res.Configuration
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
 *
 * Palettes are generated for light and dark mode separately, sharing
 * the wallpaper's source color.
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

    private var cachedSourceColor: Int = 0
    private var cachedLight: Tint? = null
    private var cachedDark: Tint? = null
    private var cachedWpHash: Int = 0
    private val lock = Any()

    fun isDarkMode(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

    fun get(context: Context): Tint = get(context, isDarkMode(context))

    fun get(context: Context, dark: Boolean): Tint {
        synchronized(lock) {
            val wpHash = wallpaperHash(context)
            if (wpHash != cachedWpHash) {
                cachedWpHash = wpHash
                cachedSourceColor = 0
                cachedLight = null
                cachedDark = null
            }

            val cached = if (dark) cachedDark else cachedLight
            cached?.let { if (it.sourceColor != 0) return it }

            val tint = try {
                compute(context, dark)
            } catch (e: Exception) {
                fallback(dark)
            }
            if (dark) cachedDark = tint else cachedLight = tint
            return tint
        }
    }

    fun invalidate() {
        synchronized(lock) {
            cachedLight = null
            cachedDark = null
        }
    }

    private fun wallpaperHash(context: Context): Int = try {
        val wpInfo = WallpaperManager.getInstance(context).wallpaperInfo
        (wpInfo?.serviceName ?: "static").hashCode()
    } catch (e: Exception) {
        "static".hashCode()
    }

    private fun compute(context: Context, dark: Boolean): Tint {
        if (cachedSourceColor == 0) {
            val bitmap = loadWallpaperBitmap(context)
            cachedSourceColor = extractSourceColor(bitmap)
            bitmap.recycle()
        }

        val scheme = SchemeTonalSpot(Hct.fromInt(cachedSourceColor), dark, 0.0)
        val colors = MaterialDynamicColors(false)

        return Tint(
            sourceColor = cachedSourceColor,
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

    /** Neutral fallback palette used when the wallpaper can't be read. */
    private fun fallback(dark: Boolean): Tint = if (dark) Tint(
        sourceColor = 0,
        surface = 0xFF131316.toInt(),
        surfaceContainerLowest = 0xFF0E0E11.toInt(),
        surfaceContainerLow = 0xFF1B1B1F.toInt(),
        surfaceContainer = 0xFF1F1F24.toInt(),
        surfaceContainerHigh = 0xFF2A2A30.toInt(),
        surfaceContainerHighest = 0xFF35353B.toInt(),
        onSurface = 0xFFE4E2E9.toInt(),
        surfaceVariant = 0xFF47464F.toInt(),
        onSurfaceVariant = 0xFFC8C5D0.toInt(),
        primaryContainer = 0xFF4A2F44.toInt(),
        onPrimaryContainer = 0xFFF9EBF4.toInt(),
        secondaryContainer = 0xFF34323C.toInt(),
        onSecondaryContainer = 0xFFE8DEF8.toInt(),
        tertiaryContainer = 0xFF4C2237.toInt(),
        onTertiaryContainer = 0xFFFBEDF3.toInt(),
    ) else Tint(
        sourceColor = 0,
        surface = 0xFFF7F5F9.toInt(),
        surfaceContainerLowest = 0xFFFEFBFF.toInt(),
        surfaceContainerLow = 0xFFF2EDF6.toInt(),
        surfaceContainer = 0xFFEEF0F7.toInt(),
        surfaceContainerHigh = 0xFFEAEBF5.toInt(),
        surfaceContainerHighest = 0xFFE4E5EF.toInt(),
        onSurface = 0xFF1B1B21.toInt(),
        surfaceVariant = 0xFFE2E1EC.toInt(),
        onSurfaceVariant = 0xFF46464F.toInt(),
        primaryContainer = 0xFFF9EBF4.toInt(),
        onPrimaryContainer = 0xFF39222F.toInt(),
        secondaryContainer = 0xFFE8DEF8.toInt(),
        onSecondaryContainer = 0xFF1D1924.toInt(),
        tertiaryContainer = 0xFFFBEDF3.toInt(),
        onTertiaryContainer = 0xFF3B1129.toInt(),
    )
}
