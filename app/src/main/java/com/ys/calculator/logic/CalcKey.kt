package com.ys.calculator.logic

/** Every key the calculator keypad can emit. */
sealed interface CalcKey {
    data class Digit(val value: Char) : CalcKey
    data class Operator(val symbol: Char) : CalcKey
    data object Decimal : CalcKey
    data object Percent : CalcKey
    data object Parenthesis : CalcKey
    data object Clear : CalcKey
    data object Backspace : CalcKey
    data object Sign : CalcKey
    data object Equals : CalcKey

    // Scientific row
    data class Function(val name: String) : CalcKey
    data object ConstantPi : CalcKey
    data object ConstantE : CalcKey
    data object Square : CalcKey
    data object Power : CalcKey
    data object Exponential : CalcKey
    data object Reciprocal : CalcKey
    data object Absolute : CalcKey
    data object AngleMode : CalcKey
    data object Swap : CalcKey
    data object Reset : CalcKey
}

object Symbols {
    const val PLUS = '+'
    const val MINUS = '−'   // U+2212, matches the glyph drawn on the keypad
    const val TIMES = '×'
    const val DIVIDE = '÷'
    const val PERCENT = '%'
    const val POWER = '^'

    fun isOperator(c: Char) = c == PLUS || c == MINUS || c == TIMES || c == DIVIDE || c == POWER
}
