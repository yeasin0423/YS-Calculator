package com.ys.calculator.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.ys.calculator.logic.CalcKey
import com.ys.calculator.ui.theme.OneUi
import kotlinx.coroutines.launch

private enum class AppScreen { Calculator, Converter, Appearance }

/** Slide is long enough to read as movement, short enough that a fast back-tap never waits on it. */
private const val SCREEN_SLIDE = 280
private const val SCREEN_FADE = 160

@Composable
fun CalculatorApp(
    state: CalcState,
    converter: ConverterState,
    onKey: (CalcKey) -> Unit,
    onToggleScientific: () -> Unit,
    onHistorySelect: (com.ys.calculator.data.HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onThemeMode: (com.ys.calculator.ui.theme.ThemeMode) -> Unit,
    onAccent: (String) -> Unit,
    onCategory: (com.ys.calculator.logic.UnitCategory) -> Unit,
    onFromUnit: (Int) -> Unit,
    onToUnit: (Int) -> Unit,
    onConverterDigit: (Char) -> Unit,
    onConverterDecimal: () -> Unit,
    onConverterClear: () -> Unit,
    onConverterBackspace: () -> Unit,
    onConverterSign: () -> Unit,
    onSwapUnits: () -> Unit,
) {
    val colors = OneUi.colors
    var screen by remember { mutableStateOf(AppScreen.Calculator) }
    var showHistory by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    SyncSystemBars(dark = colors.isDark)

    BackHandler(enabled = screen != AppScreen.Calculator) { screen = AppScreen.Calculator }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AnimatedContent(
            targetState = screen,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                // Pushed screens come in from the right and leave the same way, the calculator only
                // drifts a fifth of the width to make room - the same spatial model the system uses,
                // so the back gesture matches what the eye expects.
                val forward = targetState != AppScreen.Calculator
                if (forward) {
                    (slideInHorizontally(tween(SCREEN_SLIDE, easing = FastOutSlowInEasing)) { it } +
                        fadeIn(tween(SCREEN_FADE))) togetherWith
                        (slideOutHorizontally(tween(SCREEN_SLIDE, easing = FastOutSlowInEasing)) { -it / 5 } +
                            fadeOut(tween(SCREEN_FADE)))
                } else {
                    (slideInHorizontally(tween(SCREEN_SLIDE, easing = FastOutSlowInEasing)) { -it / 5 } +
                        fadeIn(tween(SCREEN_FADE))) togetherWith
                        (slideOutHorizontally(tween(SCREEN_SLIDE, easing = FastOutSlowInEasing)) { it } +
                            fadeOut(tween(SCREEN_FADE)))
                }
            },
            label = "screen",
        ) { target ->
            when (target) {
                AppScreen.Calculator -> CalculatorScreen(
                    state = state,
                    onKey = onKey,
                    onToggleScientific = onToggleScientific,
                    onOpenHistory = { showHistory = true },
                    onOpenConverter = { screen = AppScreen.Converter },
                    onOpenAppearance = { screen = AppScreen.Appearance },
                )

                AppScreen.Appearance -> AppearanceScreen(
                    mode = state.settings.themeMode,
                    accentId = state.settings.accentId,
                    onModeChange = onThemeMode,
                    onAccentChange = onAccent,
                    onBack = { screen = AppScreen.Calculator },
                )

                AppScreen.Converter -> ConverterScreen(
                    state = converter,
                    onBack = { screen = AppScreen.Calculator },
                    onCategory = onCategory,
                    onFromUnit = onFromUnit,
                    onToUnit = onToUnit,
                    onDigit = onConverterDigit,
                    onDecimal = onConverterDecimal,
                    onClear = onConverterClear,
                    onBackspace = onConverterBackspace,
                    onSign = onConverterSign,
                    onSwap = onSwapUnits,
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
        )
    }

    if (showHistory) {
        HistorySheet(
            history = state.history,
            onDismiss = { showHistory = false },
            onSelect = {
                onHistorySelect(it)
                showHistory = false
                scope.launch { snackbarHostState.showSnackbar("Loaded into the calculator") }
            },
            onClear = onClearHistory,
        )
    }

}

/** Keeps the status/navigation bar icons legible when the in-app theme overrides the system one. */
@Composable
private fun SyncSystemBars(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return

    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}
