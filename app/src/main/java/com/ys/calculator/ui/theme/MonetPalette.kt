package com.ys.calculator.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.cbrt
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * A compact Material You ("Monet") palette generator.
 *
 * The seed colour is converted to CIELAB, then every Material 3 tonal role is rebuilt as an
 * LCh colour at the matching tone (lightness). Chroma is attenuated towards the extremes of the
 * tonal range and gamut-mapped per role, which is what makes the result read as "Monet" instead of
 * a flat tint of the seed.
 *
 * Keeping this in-house means the app gets a full dynamic palette on every Android version, not
 * only on Android 12+ where `dynamicColorScheme` exists.
 */
object MonetPalette {

    /** Seed used when the user has not picked an accent and the OS has no wallpaper colours. */
    const val DEFAULT_SEED: Long = 0xFF2C6BE8

    /**
     * Error red. Kept as a fixed hue so it never drifts with the seed, and expressed in radians
     * because [tone] works in radians like the rest of the LCh code.
     */
    private val ERROR_HUE = Math.toRadians(34.0)
    private const val ERROR_CHROMA = 72.0

    /**
     * Building a scheme is not free: every role goes through LCh -> sRGB with a gamut-mapping loop.
     * The appearance sheet draws one swatch per accent, so without a cache it rebuilt seven full
     * palettes on every recomposition and the sheet dropped frames while it slid in. Palettes are
     * pure functions of (seed, dark), so a tiny LRU is enough.
     */
    private const val CACHE_SIZE = 32
    private val cache = object : LinkedHashMap<Long, ColorScheme>(CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, ColorScheme>): Boolean =
            size > CACHE_SIZE
    }

    fun scheme(seedArgb: Long, dark: Boolean): ColorScheme {
        val key = seedArgb * 2 + if (dark) 1 else 0
        synchronized(cache) { cache[key] }?.let { return it }

        val seed = Seed.from(seedArgb)
        val scheme = if (dark) seed.darkScheme() else seed.lightScheme()
        synchronized(cache) { cache[key] = scheme }
        return scheme
    }

    // ---------------------------------------------------------------------------------------
    // Roles
    // ---------------------------------------------------------------------------------------

    private fun Seed.lightScheme(): ColorScheme {
        val n = { t: Double -> neutral(t) }
        return lightColorScheme(
            primary = accent(40.0),
            onPrimary = n(100.0),
            primaryContainer = accent(90.0),
            onPrimaryContainer = accent(10.0),
            inversePrimary = accent(80.0),

            secondary = accent(40.0, chromaScale = 0.36),
            onSecondary = n(100.0),
            secondaryContainer = accent(90.0, chromaScale = 0.36),
            onSecondaryContainer = accent(10.0, chromaScale = 0.36),

            tertiary = accent(40.0, chromaScale = 0.66, hueShift = 62.0),
            onTertiary = n(100.0),
            tertiaryContainer = accent(90.0, chromaScale = 0.66, hueShift = 62.0),
            onTertiaryContainer = accent(10.0, chromaScale = 0.66, hueShift = 62.0),

            error = tone(ERROR_HUE, ERROR_CHROMA, 40.0),
            onError = n(100.0),
            errorContainer = tone(ERROR_HUE, ERROR_CHROMA, 90.0),
            onErrorContainer = tone(ERROR_HUE, ERROR_CHROMA, 10.0),

            background = n(99.0),
            onBackground = n(10.0),
            surface = n(99.0),
            onSurface = n(10.0),
            surfaceVariant = neutral(90.0, 0.36),
            onSurfaceVariant = neutral(30.0, 0.36),
            surfaceTint = accent(40.0),
            inverseSurface = n(20.0),
            inverseOnSurface = n(95.0),

            outline = neutral(50.0, 0.28),
            outlineVariant = neutral(80.0, 0.28),
            scrim = Color.Black,

            surfaceBright = n(98.0),
            surfaceDim = n(87.0),
            surfaceContainerLowest = n(100.0),
            surfaceContainerLow = n(96.0),
            surfaceContainer = n(94.0),
            surfaceContainerHigh = n(92.0),
            surfaceContainerHighest = n(90.0),
        )
    }

    private fun Seed.darkScheme(): ColorScheme {
        val n = { t: Double -> neutral(t) }
        // One UI leans towards true black in dark mode, so the surface ladder starts lower than
        // the default Material 3 tone 6.
        return darkColorScheme(
            primary = accent(80.0),
            onPrimary = accent(20.0),
            primaryContainer = accent(30.0),
            onPrimaryContainer = accent(90.0),
            inversePrimary = accent(40.0),

            secondary = accent(80.0, chromaScale = 0.36),
            onSecondary = accent(20.0, chromaScale = 0.36),
            secondaryContainer = accent(30.0, chromaScale = 0.36),
            onSecondaryContainer = accent(90.0, chromaScale = 0.36),

            tertiary = accent(80.0, chromaScale = 0.66, hueShift = 62.0),
            onTertiary = accent(20.0, chromaScale = 0.66, hueShift = 62.0),
            tertiaryContainer = accent(30.0, chromaScale = 0.66, hueShift = 62.0),
            onTertiaryContainer = accent(90.0, chromaScale = 0.66, hueShift = 62.0),

            error = tone(ERROR_HUE, ERROR_CHROMA, 80.0),
            onError = tone(ERROR_HUE, ERROR_CHROMA, 20.0),
            errorContainer = tone(ERROR_HUE, ERROR_CHROMA, 30.0),
            onErrorContainer = tone(ERROR_HUE, ERROR_CHROMA, 90.0),

            background = n(4.0),
            onBackground = n(90.0),
            surface = n(4.0),
            onSurface = n(90.0),
            surfaceVariant = neutral(30.0, 0.36),
            onSurfaceVariant = neutral(80.0, 0.36),
            surfaceTint = accent(80.0),
            inverseSurface = n(90.0),
            inverseOnSurface = n(20.0),

            outline = neutral(60.0, 0.28),
            outlineVariant = neutral(30.0, 0.28),
            scrim = Color.Black,

            surfaceBright = n(24.0),
            surfaceDim = n(4.0),
            surfaceContainerLowest = n(2.0),
            surfaceContainerLow = n(9.0),
            surfaceContainer = n(12.0),
            surfaceContainerHigh = n(16.0),
            surfaceContainerHighest = n(21.0),
        )
    }

    // ---------------------------------------------------------------------------------------
    // Seed -> tonal palettes
    // ---------------------------------------------------------------------------------------

    private class Seed(val hue: Double, val chroma: Double) {

        fun accent(tone: Double, chromaScale: Double = 1.0, hueShift: Double = 0.0): Color {
            val profile = 0.42 + 0.58 * sin(Math.PI * (tone / 100.0).coerceIn(0.0, 1.0))
            val target = (chroma * chromaScale * profile).coerceIn(0.0, 120.0)
            return tone(hue + hueShift, target, tone)
        }

        /** Nearly grey, only faintly tinted by the seed hue - used for surfaces and outlines. */
        fun neutral(tone: Double, tint: Double = 0.07): Color =
            tone(hue, (chroma * tint).coerceIn(0.0, 5.0), tone)

        companion object {
            fun from(argb: Long): Seed {
                val r = ((argb shr 16) and 0xFF) / 255.0
                val g = ((argb shr 8) and 0xFF) / 255.0
                val b = (argb and 0xFF) / 255.0
                val lab = rgbToLab(r, g, b)
                val h = atan2(lab.b, lab.a)
                val c = hypot(lab.a, lab.b).coerceIn(6.0, 105.0)
                return Seed(h, c)
            }
        }
    }

    /** LCh -> sRGB, gamut mapped by shrinking chroma until the colour fits. */
    private fun tone(hueRad: Double, chroma: Double, lightness: Double): Color {
        var lo = 0.0
        var hi = chroma
        repeat(16) {
            val mid = (lo + hi) / 2.0
            if (inGamut(lightness, mid, hueRad)) lo = mid else hi = mid
        }
        val (r, g, b) = labToRgb(lightness, lo * cos(hueRad), lo * sin(hueRad))
        return Color(
            red = r.coerceIn(0.0, 1.0).toFloat(),
            green = g.coerceIn(0.0, 1.0).toFloat(),
            blue = b.coerceIn(0.0, 1.0).toFloat(),
        )
    }

    private fun inGamut(l: Double, c: Double, h: Double): Boolean {
        val (r, g, b) = labToRgb(l, c * cos(h), c * sin(h))
        return r >= -0.001 && r <= 1.001 && g >= -0.001 && g <= 1.001 && b >= -0.001 && b <= 1.001
    }

    // ---------------------------------------------------------------------------------------
    // Colour space conversions (sRGB <-> XYZ D65 <-> CIELAB)
    // ---------------------------------------------------------------------------------------

    private class Lab(val l: Double, val a: Double, val b: Double)

    private fun srgbToLinear(c: Double): Double =
        if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun linearToSrgb(c: Double): Double =
        if (c <= 0.0031308) c * 12.92 else 1.055 * abs(c).pow(1.0 / 2.4) * sign(c) - 0.055

    private fun sign(x: Double) = if (x < 0) -1.0 else 1.0

    private fun rgbToLab(r: Double, g: Double, b: Double): Lab {
        val rl = srgbToLinear(r)
        val gl = srgbToLinear(g)
        val bl = srgbToLinear(b)

        val x = (0.4124564 * rl + 0.3575761 * gl + 0.1804375 * bl) / 0.95047
        val y = (0.2126729 * rl + 0.7151522 * gl + 0.0721750 * bl)
        val z = (0.0193339 * rl + 0.1191920 * gl + 0.9503041 * bl) / 1.08883

        fun f(t: Double) = if (t > 0.008856) cbrt(t) else 7.787 * t + 16.0 / 116.0
        val fx = f(x)
        val fy = f(y)
        val fz = f(z)

        return Lab(116.0 * fy - 16.0, 500.0 * (fx - fy), 200.0 * (fy - fz))
    }

    private fun labToRgb(l: Double, a: Double, b: Double): Triple<Double, Double, Double> {
        val fy = (l + 16.0) / 116.0
        val fx = fy + a / 500.0
        val fz = fy - b / 200.0

        fun finv(t: Double) = if (t * t * t > 0.008856) t * t * t else (t - 16.0 / 116.0) / 7.787
        val x = finv(fx) * 0.95047
        val y = finv(fy)
        val z = finv(fz) * 1.08883

        val rl = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z
        val gl = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z
        val bl = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z

        return Triple(linearToSrgb(rl), linearToSrgb(gl), linearToSrgb(bl))
    }
}
