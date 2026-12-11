package com.ys.calculator.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ThemeMode(val id: String, val label: String) {
    System("system", "System"),
    Light("light", "Light"),
    Dark("dark", "Dark");

    companion object {
        fun fromId(id: String?): ThemeMode = entries.firstOrNull { it.id == id } ?: System
    }
}

/**
 * Accent choices. A null seed means "follow the wallpaper" (Android 12+ Monet), anything else is
 * run through [MonetPalette] so the whole scheme is regenerated from that colour.
 */
data class AccentOption(val id: String, val label: String, val seed: Long?)

val AccentOptions = listOf(
    AccentOption("wallpaper", "Wallpaper", null),
    AccentOption("blue", "Blue", 0xFF2C6BE8),
    AccentOption("violet", "Violet", 0xFF6A4BE8),
    AccentOption("green", "Green", 0xFF1F8A56),
    AccentOption("teal", "Teal", 0xFF00838F),
    AccentOption("orange", "Orange", 0xFFD2691E),
    AccentOption("pink", "Pink", 0xFFC2185B),
    AccentOption("red", "Red", 0xFFB3261E),
    AccentOption("graphite", "Graphite", 0xFF4A4A52),
)

fun accentById(id: String?): AccentOption =
    AccentOptions.firstOrNull { it.id == id } ?: AccentOptions.first()

/**
 * One UI specific surface roles. Material 3 describes tonal elevation; Samsung's calculator uses a
 * flatter model - a light grey canvas, white "card" keys and grey operator keys - so the roles are
 * mapped explicitly instead of reusing `surfaceContainer*` at every call site.
 */
@Immutable
data class OneUiColors(
    val background: Color,
    val key: Color,
    val keyPressed: Color,
    val keyLabel: Color,
    val operatorKey: Color,
    val operatorLabel: Color,
    val functionKey: Color,
    val functionLabel: Color,
    val accent: Color,
    val onAccent: Color,
    val danger: Color,
    val divider: Color,
    val shadow: Color,
    val isDark: Boolean,
) {
    companion object {
        fun from(scheme: ColorScheme, dark: Boolean): OneUiColors = if (dark) {
            // `secondaryContainer` is a tonal role: on a dark scheme it lands a few percent away from
            // the background, and onSecondaryContainer (tone 90 of a muted secondary hue) is dimmer
            // than onSurface. That pairing left the scientific pills reading as empty keys next to
            // the white digits, so the pill is mixed towards the operator tone for separation and the
            // label borrows the full-strength onSurface.
            val sciKey = lerp(scheme.secondaryContainer, scheme.surfaceContainerHigh, 0.55f)
            OneUiColors(
                background = scheme.surface,
                key = scheme.surfaceContainer,
                keyPressed = scheme.surfaceContainerHigh,
                keyLabel = scheme.onSurface,
                operatorKey = scheme.surfaceContainerHighest,
                operatorLabel = scheme.onSurface,
                functionKey = sciKey,
                functionLabel = scheme.onSurface,
                accent = scheme.primary,
                onAccent = scheme.onPrimary,
                danger = scheme.error,
                divider = scheme.outlineVariant.copy(alpha = 0.45f),
                shadow = Color.Transparent,
                isDark = true,
            )
        } else {
            OneUiColors(
                background = scheme.surfaceContainerLow,
                key = scheme.surfaceContainerLowest,
                keyPressed = scheme.surfaceContainerHigh,
                keyLabel = scheme.onSurface,
                operatorKey = scheme.surfaceContainerHighest,
                operatorLabel = scheme.onSurface,
                functionKey = scheme.secondaryContainer,
                functionLabel = scheme.onSecondaryContainer,
                accent = scheme.primary,
                onAccent = scheme.onPrimary,
                danger = scheme.error,
                divider = scheme.outlineVariant.copy(alpha = 0.55f),
                shadow = Color.Black.copy(alpha = 0.16f),
                isDark = false,
            )
        }
    }
}

val LocalOneUiColors = staticCompositionLocalOf<OneUiColors> {
    error("OneUiColors not provided - wrap the content in CalculatorTheme")
}

object OneUi {
    val colors: OneUiColors
        @Composable get() = LocalOneUiColors.current
}

private val OneUIShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

private val CalcTypography = androidx.compose.material3.Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Light,
            fontSize = 44.sp,
            letterSpacing = (-0.5).sp,
        ),
        headlineMedium = base.headlineMedium.copy(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 26.sp,
        ),
        titleMedium = base.titleMedium.copy(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp,
        ),
        bodyLarge = base.bodyLarge.copy(
            fontFamily = FontFamily.SansSerif,
            fontSize = 16.sp,
        ),
    )
}

/** Keypad glyph style - One UI keeps a regular weight even at large sizes. */
val KeyTextStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 30.sp,
    letterSpacing = 0.sp,
)

@Composable
fun CalculatorTheme(
    mode: ThemeMode = ThemeMode.System,
    accentId: String? = null,
    content: @Composable () -> Unit,
) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    val context = LocalContext.current
    val accent = accentById(accentId)
    val seed = accent.seed

    val colorScheme = remember(seed, dark) {
        when {
            // Real Monet: pull the palette straight from the wallpaper.
            seed == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

            // Wallpaper palette requested on Android 11 and below -> fall back to the default seed.
            seed == null -> MonetPalette.scheme(MonetPalette.DEFAULT_SEED, dark)

            else -> MonetPalette.scheme(seed, dark)
        }
    }

    val oneUiColors = remember(colorScheme, dark) { OneUiColors.from(colorScheme, dark) }

    CompositionLocalProvider(LocalOneUiColors provides oneUiColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalcTypography,
            shapes = OneUIShapes,
            content = content,
        )
    }
}
