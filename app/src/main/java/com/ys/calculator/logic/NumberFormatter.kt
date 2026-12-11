package com.ys.calculator.logic

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/** Number presentation rules tuned to feel like the stock One UI calculator. */
object NumberFormatter {

    private val symbols = DecimalFormatSymbols(Locale.US)
    private val grouped = DecimalFormat("#,##0", symbols)

    /** Formats a computed value with thousands separators and at most [maxDecimals] decimals. */
    fun format(value: Double, maxDecimals: Int = 10): String {
        if (value.isNaN() || value.isInfinite()) return "Error"

        val magnitude = abs(value)
        if (magnitude != 0.0 && (magnitude >= 1e12 || magnitude < 1e-9)) {
            return scientific(value)
        }

        val rounded = BigDecimal.valueOf(value)
            .setScale(maxDecimals, RoundingMode.HALF_UP)
            .stripTrailingZeros()

        val decimals = rounded.scale().coerceIn(0, maxDecimals)
        val pattern = if (decimals == 0) "#,##0" else "#,##0." + "#".repeat(decimals)
        return DecimalFormat(pattern, symbols).format(rounded)
    }

    private fun scientific(value: Double): String {
        val text = String.format(Locale.US, "%.6E", value)
        val (mantissa, exponent) = text.split("E")
        val trimmed = if (mantissa.contains('.')) {
            mantissa.trimEnd('0').trimEnd('.')
        } else {
            mantissa
        }
        return trimmed + "E" + exponent.toInt()
    }

    /**
     * Adds thousands separators to the digit groups of an expression, leaving operators alone.
     * `1234+56.7` -> `1,234+56.7`
     */
    fun groupExpression(expression: String): String {
        if (expression.isEmpty()) return expression
        val out = StringBuilder(expression.length + 8)
        val number = StringBuilder()

        fun flush() {
            if (number.isEmpty()) return
            val text = number.toString()
            val dot = text.indexOf('.')
            val integerPart = if (dot >= 0) text.substring(0, dot) else text
            val fraction = if (dot >= 0) text.substring(dot) else ""
            out.append(if (integerPart.isEmpty()) "0" else grouped.format(integerPart.toLongOrNull() ?: 0L))
            out.append(fraction)
            number.clear()
        }

        for (c in expression) {
            if (c.isDigit() || c == '.') {
                number.append(c)
            } else {
                flush()
                out.append(c)
            }
        }
        flush()
        return out.toString()
    }

    /** Plain, machine-readable version of a result (no grouping) for chaining operations. */
    fun plain(value: Double): String =
        BigDecimal.valueOf(value).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
}
