package com.ys.calculator

import android.app.ActivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.view.doOnPreDraw
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ys.calculator.ui.CalculatorApp
import com.ys.calculator.ui.CalculatorViewModel
import com.ys.calculator.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // The launcher keeps the short label from the manifest ("Calculator"), but the recents card
        // and the taskbar should name the app properly, so the task description carries the full
        // product name instead of falling back to the activity label.
        //
        // It runs after the first frame on purpose: setTaskDescription is an ActivityManager binder
        // round-trip, and doing it inline put that round-trip between onCreate and the first draw
        // for something the user only sees when they leave the app.
        val productName = getString(R.string.app_name_full)
        window.decorView.post { applyTaskDescription(productName) }

        setContent {
            val viewModel: CalculatorViewModel = viewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            val converter by viewModel.converter.collectAsStateWithLifecycle()

            CalculatorTheme(
                mode = state.settings.themeMode,
                accentId = state.settings.accentId,
            ) {
                CalculatorApp(
                    state = state,
                    converter = converter,
                    onKey = viewModel::onKey,
                    onToggleScientific = viewModel::toggleScientific,
                    onHistorySelect = viewModel::useHistoryEntry,
                    onClearHistory = viewModel::clearHistory,
                    onThemeMode = viewModel::setThemeMode,
                    onAccent = viewModel::setAccent,
                    onCategory = viewModel::selectCategory,
                    onFromUnit = viewModel::selectFromUnit,
                    onToUnit = viewModel::selectToUnit,
                    onConverterDigit = viewModel::converterDigit,
                    onConverterDecimal = viewModel::converterDecimal,
                    onConverterClear = viewModel::converterClear,
                    onConverterBackspace = viewModel::converterBackspace,
                    onConverterSign = viewModel::converterToggleSign,
                    onSwapUnits = viewModel::swapUnits,
                )
            }
        }

        // `am start -W` stops its TotalTime clock when the window is first drawn, which for a
        // Compose app is before the keypad exists. reportFullyDrawn() moves that mark to the end of
        // the first real frame, so launch time can be measured honestly.
        window.decorView.doOnPreDraw { reportFullyDrawn() }
    }

    private fun applyTaskDescription(productName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setTaskDescription(
                ActivityManager.TaskDescription.Builder().setLabel(productName).build()
            )
        } else {
            @Suppress("DEPRECATION")
            setTaskDescription(ActivityManager.TaskDescription(productName))
        }
    }
}
