package com.ys.calculator.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ys.calculator.data.AppSettings
import com.ys.calculator.data.CalculatorStore
import com.ys.calculator.data.HistoryEntry
import com.ys.calculator.logic.CalcKey
import com.ys.calculator.logic.Evaluator
import com.ys.calculator.logic.ExpressionSwap
import com.ys.calculator.logic.NumberFormatter
import com.ys.calculator.logic.Symbols
import com.ys.calculator.logic.UnitCategory
import com.ys.calculator.logic.Units
import com.ys.calculator.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Everything the calculator screen draws. Marked [Immutable] so Compose can skip subtrees that only
 * depend on parts of it - the state is always replaced wholesale through `copy()`.
 */
@Immutable
data class CalcState(
    val expression: String = "",
    val preview: String? = null,
    val result: String = "0",
    val justEvaluated: Boolean = false,
    val invalid: Boolean = false,
    val lastValue: Double = 0.0,
    val scientific: Boolean = false,
    val degrees: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    val settings: AppSettings = AppSettings(),
) {
    // Grouping the expression is the only real work in here, and it used to run on every
    // recomposition (every animation frame while the caret blinked). Computed once per state instead.
    val prettyExpression: String = NumberFormatter.groupExpression(expression)

    /** The big line on the display. */
    val primaryText: String = when {
        justEvaluated -> result
        expression.isEmpty() -> "0"
        else -> prettyExpression
    }

    /** Live result shown under the expression while typing. */
    val previewText: String? =
        if (!justEvaluated && !invalid && preview != null && preview != primaryText) preview else null

    val hasInput: Boolean = expression.isNotEmpty() || justEvaluated
}

@Immutable
data class ConverterState(
    val category: UnitCategory = UnitCategory.Area,
    val fromIndex: Int = 0,
    val toIndex: Int = 1,
    val input: String = "",
) {
    val units get() = Units.units(category)
    val from get() = units[fromIndex.coerceIn(units.indices)]
    val to get() = units[toIndex.coerceIn(units.indices)]

    private val value: Double get() = input.toDoubleOrNull() ?: 0.0

    val fromText: String get() = if (input.isEmpty()) "0" else NumberFormatter.groupExpression(input)
    val toText: String get() = NumberFormatter.format(Units.convert(value, from, to))
}

class CalculatorViewModel(app: Application) : AndroidViewModel(app) {

    private val store = CalculatorStore(app)

    // Settings are two preference reads, so they stay on the main thread - the first frame needs the
    // right theme. History is up to 100 JSON objects and only matters once the sheet is open, so it
    // is parsed off the main thread and folded into the state when it arrives.
    private val _state = MutableStateFlow(CalcState(settings = store.loadSettings()))
    val state: StateFlow<CalcState> = _state.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val history = store.loadHistory()
            if (history.isNotEmpty()) _state.update { it.copy(history = history) }
        }
    }

    private val _converter = MutableStateFlow(ConverterState())
    val converter: StateFlow<ConverterState> = _converter.asStateFlow()

    // ---------------------------------------------------------------------------------------
    // Calculator keys
    // ---------------------------------------------------------------------------------------

    fun onKey(key: CalcKey) {
        when (key) {
            is CalcKey.Digit -> inputDigit(key.value)
            is CalcKey.Operator -> inputOperator(key.symbol)
            CalcKey.Decimal -> inputDecimal()
            CalcKey.Percent -> appendValue(Symbols.PERCENT.toString())
            CalcKey.Parenthesis -> inputParenthesis()
            CalcKey.Clear, CalcKey.Reset -> clear()
            CalcKey.Backspace -> backspace()
            CalcKey.Sign -> toggleSign()
            CalcKey.Equals -> equals()
            is CalcKey.Function -> appendFunction(key.name)
            CalcKey.ConstantPi -> appendValue("π")
            CalcKey.ConstantE -> appendValue("e")
            CalcKey.Square -> appendValue("^2")
            CalcKey.Power -> appendValue("^")
            CalcKey.Exponential -> appendValue("e^")
            CalcKey.Reciprocal -> wrapTrailing("1÷(", ")")
            CalcKey.Absolute -> wrapTrailing("abs(", ")")
            CalcKey.AngleMode -> toggleAngleMode()
            CalcKey.Swap -> swapOperands()
        }
    }

    /**
     * Exchanges the operands of the main operation and re-previews the result, so `25 − 10` turns
     * into `10 − 25` under the user's finger. A key that cannot act - nothing typed, a bare number,
     * a dangling operator - simply leaves the display untouched.
     */
    fun swapOperands() {
        _state.update { current ->
            val swapped = ExpressionSwap.swap(current.expression) ?: return@update current
            current.withExpression(swapped)
        }
    }

    fun toggleScientific() {
        _state.update { it.copy(scientific = !it.scientific) }
    }

    private fun inputDigit(digit: Char) {
        _state.update { current ->
            val base = if (current.justEvaluated) "" else current.expression
            val number = trailingNumber(base)
            val next = when {
                number == "0" && digit != '0' -> base.dropLast(1) + digit
                number == "0" && digit == '0' -> base
                else -> base + digit
            }
            current.withExpression(next)
        }
    }

    private fun inputDecimal() {
        _state.update { current ->
            val base = if (current.justEvaluated) "" else current.expression
            val number = trailingNumber(base)
            val next = when {
                number.contains('.') -> base
                number.isEmpty() -> base + "0."
                else -> "$base."
            }
            current.withExpression(next)
        }
    }

    private fun inputOperator(symbol: Char) {
        _state.update { current ->
            var expr = if (current.justEvaluated) NumberFormatter.plain(current.lastValue) else current.expression

            when {
                expr.isEmpty() -> {
                    // Only a unary minus makes sense on an empty display.
                    if (symbol == Symbols.MINUS) expr = Symbols.MINUS.toString() else return@update current
                }

                Symbols.isOperator(expr.last()) -> {
                    expr = if (expr.length == 1 && expr.last() == Symbols.MINUS && symbol != Symbols.MINUS) {
                        return@update current
                    } else {
                        expr.dropLast(1) + symbol
                    }
                }

                expr.last() == '(' -> {
                    if (symbol == Symbols.MINUS) expr += symbol else return@update current
                }

                else -> expr += symbol
            }

            current.withExpression(expr)
        }
    }

    private fun appendValue(text: String) {
        _state.update { current ->
            val base = if (current.justEvaluated) "" else current.expression
            current.withExpression(base + text)
        }
    }

    private fun appendFunction(name: String) {
        _state.update { current ->
            val base = if (current.justEvaluated) "" else current.expression
            val last = base.lastOrNull()
            val prefix = if (last != null && (last.isDigit() || last == ')' || last == Symbols.PERCENT)) {
                Symbols.TIMES.toString()
            } else {
                ""
            }
            current.withExpression("$base$prefix$name(")
        }
    }

    /** Wraps the number being typed, e.g. `5` becomes `1÷(5)` for the 1/x key. */
    private fun wrapTrailing(prefix: String, suffix: String) {
        _state.update { current ->
            val base = if (current.justEvaluated) NumberFormatter.plain(current.lastValue) else current.expression
            val number = trailingNumber(base)
            val next = if (number.isEmpty()) {
                base + prefix
            } else {
                base.dropLast(number.length) + prefix + number + suffix
            }
            current.withExpression(next)
        }
    }

    private fun inputParenthesis() {
        _state.update { current ->
            val base = if (current.justEvaluated) "" else current.expression
            val open = base.count { it == '(' }
            val close = base.count { it == ')' }
            val last = base.lastOrNull()

            val next = when {
                base.isEmpty() -> "("
                last != null && (Symbols.isOperator(last) || last == '(') -> "$base("
                open > close -> "$base)"
                else -> "$base${Symbols.TIMES}("
            }
            current.withExpression(next)
        }
    }

    private fun backspace() {
        _state.update { current ->
            if (current.justEvaluated) {
                return@update current.withExpression("").copy(result = "0")
            }
            var next = current.expression.dropLast(1)
            // Delete a trailing function name in one go: "sin(" -> "".
            val fn = listOf("sin(", "cos(", "tan(", "log(", "ln(", "abs(", "1÷(")
                .firstOrNull { next.endsWith(it) }
            if (fn != null) next = next.dropLast(fn.length)
            current.withExpression(next)
        }
    }

    fun clear() {
        _state.update { it.withExpression("").copy(result = "0") }
    }

    private fun toggleAngleMode() {
        _state.update { current ->
            val next = current.copy(degrees = !current.degrees)
            next.withExpression(current.expression, force = true)
        }
    }

    private fun toggleSign() {
        _state.update { current ->
            val base = if (current.justEvaluated) NumberFormatter.plain(current.lastValue) else current.expression
            if (base.isEmpty()) return@update current.withExpression(Symbols.MINUS.toString())

            val numberStart = base.indexOfLast { !(it.isDigit() || it == '.') } + 1

            if (numberStart == base.length) {
                return@update current.withExpression("$base${Symbols.MINUS}")
            }

            val before = base.substring(0, numberStart)
            val number = base.substring(numberStart)

            val next = if (before.endsWith(Symbols.MINUS.toString())) {
                val preceding = before.dropLast(1)
                val minusIsUnary = preceding.isEmpty() ||
                    Symbols.isOperator(preceding.last()) ||
                    preceding.last() == '('
                if (minusIsUnary) preceding + number else before + number
            } else {
                before + Symbols.MINUS + number
            }
            current.withExpression(next)
        }
    }

    private fun equals() {
        val current = _state.value
        if (current.expression.isBlank()) return

        val prepared = autoClose(current.expression)
        try {
            val value = Evaluator.evaluate(prepared, current.degrees)
            val formatted = NumberFormatter.format(value)
            val entry = HistoryEntry(
                id = System.currentTimeMillis(),
                expression = NumberFormatter.groupExpression(prepared),
                result = formatted,
                timestamp = System.currentTimeMillis(),
            )
            val history = (listOf(entry) + current.history).take(100)
            store.saveHistory(history)

            _state.value = current.copy(
                expression = prepared,
                preview = null,
                result = formatted,
                justEvaluated = true,
                invalid = false,
                lastValue = value,
                history = history,
            )
        } catch (e: Evaluator.CalcException) {
            _state.value = current.copy(preview = null, invalid = true)
        }
    }

    // ---------------------------------------------------------------------------------------
    // Unit converter
    // ---------------------------------------------------------------------------------------

    fun selectCategory(category: UnitCategory) {
        _converter.update {
            ConverterState(category = category, fromIndex = 0, toIndex = 1, input = it.input)
        }
    }

    fun selectFromUnit(index: Int) = _converter.update { it.copy(fromIndex = index) }

    fun selectToUnit(index: Int) = _converter.update { it.copy(toIndex = index) }

    fun swapUnits() = _converter.update { it.copy(fromIndex = it.toIndex, toIndex = it.fromIndex) }

    fun converterDigit(digit: Char) = _converter.update {
        val next = when {
            it.input == "0" -> digit.toString()
            it.input.length >= 14 -> it.input
            else -> it.input + digit
        }
        it.copy(input = next)
    }

    fun converterDecimal() = _converter.update {
        if (it.input.contains('.')) it else it.copy(input = if (it.input.isEmpty()) "0." else it.input + ".")
    }

    fun converterBackspace() = _converter.update { it.copy(input = it.input.dropLast(1)) }

    fun converterClear() = _converter.update { it.copy(input = "") }

    fun converterToggleSign() = _converter.update {
        val next = when {
            it.input.isEmpty() -> "-"
            it.input.startsWith("-") -> it.input.drop(1)
            else -> "-" + it.input
        }
        it.copy(input = next)
    }

    // ---------------------------------------------------------------------------------------
    // History + settings
    // ---------------------------------------------------------------------------------------

    fun useHistoryEntry(entry: HistoryEntry) {
        val raw = entry.expression.replace(",", "")
        _state.update { it.withExpression(raw) }
    }

    fun clearHistory() {
        store.clearHistory()
        _state.update { it.copy(history = emptyList()) }
    }

    fun setThemeMode(mode: ThemeMode) {
        store.saveThemeMode(mode)
        _state.update { it.copy(settings = it.settings.copy(themeMode = mode)) }
    }

    fun setAccent(accentId: String) {
        store.saveAccent(accentId)
        _state.update { it.copy(settings = it.settings.copy(accentId = accentId)) }
    }

    // ---------------------------------------------------------------------------------------
    // Expression helpers
    // ---------------------------------------------------------------------------------------

    /** Replaces the expression and refreshes the live preview / invalid flag. */
    private fun CalcState.withExpression(expression: String, force: Boolean = false): CalcState {
        if (!force && expression == this.expression) return this
        val (preview, invalid) = analyse(expression, degrees)
        return copy(
            expression = expression,
            preview = preview,
            invalid = invalid,
            justEvaluated = false,
        )
    }

    private fun analyse(expression: String, degrees: Boolean): Pair<String?, Boolean> {
        if (expression.isBlank()) return null to false

        val hasOperation = expression.any {
            Symbols.isOperator(it) || it == '(' || it == Symbols.PERCENT || it == '√'
        }
        if (!hasOperation) return null to false

        val prepared = autoClose(expression)
        // A dangling operator or open bracket is simply unfinished, not invalid.
        val incomplete = prepared != expression
        return try {
            val value = Evaluator.evaluate(prepared, degrees)
            NumberFormatter.format(value) to false
        } catch (e: Evaluator.CalcException) {
            null to !incomplete
        }
    }

    private fun trailingNumber(expression: String): String {
        val start = expression.indexOfLast { !(it.isDigit() || it == '.') } + 1
        return expression.substring(start)
    }

    /** Drops dangling operators and closes any brackets left open. */
    private fun autoClose(expression: String): String {
        var expr = expression
        while (expr.isNotEmpty() && (Symbols.isOperator(expr.last()) || expr.last() == '(')) {
            expr = expr.dropLast(1)
        }
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        return expr + ")".repeat((open - close).coerceAtLeast(0))
    }
}
