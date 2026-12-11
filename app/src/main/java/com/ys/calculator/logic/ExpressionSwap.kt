package com.ys.calculator.logic

/**
 * Swaps the two operands of an expression's main binary operation, keeping the operator:
 * `25 − 10` becomes `10 − 25`, `8 ÷ 2` becomes `2 ÷ 8`.
 *
 * "Main" means the outermost operation the expression is built around - the loosest-binding operator
 * that sits outside every bracket, and the rightmost of those, which is the one the user typed last.
 * So `2 + 3 × 4` swaps around the `+` (giving `3 × 4 + 2`) rather than around the `×`, which is what
 * makes the key feel like it is operating on the whole calculation instead of a fragment of it.
 *
 * Anything without two operands - an empty display, a bare number, a dangling operator, a half-typed
 * bracket - returns null, and the caller leaves the state alone.
 */
object ExpressionSwap {

    fun swap(expression: String): String? {
        val expr = expression.trim()
        if (expr.isEmpty()) return null

        // A trailing operator or bracket means the second operand does not exist yet.
        if (Symbols.isOperator(expr.last()) || expr.last() == '(') return null

        // "(25−10)" has no top-level operator, but the expression inside the brackets does.
        if (expr.length > 2 && expr.first() == '(' && expr.last() == ')' && isWrapped(expr)) {
            val inner = expr.substring(1, expr.length - 1)
            return swap(inner)?.let { "($it)" }
        }

        val split = mainOperatorIndex(expr) ?: return null
        val left = operand(expr.substring(0, split))
        val right = operand(expr.substring(split + 1))
        if (left.isEmpty() || right.isEmpty()) return null

        return right + expr[split] + left
    }

    /** Index of the operator the swap happens around, or null when there is no usable one. */
    private fun mainOperatorIndex(expr: String): Int? {
        var depth = 0
        var best = -1
        var bestRank = Int.MAX_VALUE

        expr.forEachIndexed { index, c ->
            when {
                c == '(' -> depth++
                c == ')' -> depth = (depth - 1).coerceAtLeast(0)
                depth == 0 && Symbols.isOperator(c) && !isUnary(expr, index) -> {
                    val rank = rank(c)
                    // "<=" rather than "<": among equally loose operators the rightmost wins.
                    if (rank <= bestRank) {
                        bestRank = rank
                        best = index
                    }
                }
            }
        }
        return best.takeIf { it >= 0 }
    }

    /** A sign at the start of an expression or after another operator is unary, not a binary op. */
    private fun isUnary(expr: String, index: Int): Boolean {
        val previous = expr.getOrNull(index - 1) ?: return true
        return Symbols.isOperator(previous) || previous == '('
    }

    /** `+ −` bind loosest, then `× ÷`, then `^`. Mirrors the parser's own grammar. */
    private fun rank(c: Char): Int = when (c) {
        Symbols.PLUS, Symbols.MINUS -> 0
        Symbols.TIMES, Symbols.DIVIDE -> 1
        else -> 2
    }

    /**
     * Trims an operand and brackets it when it starts with a sign, so a swapped `−5 + 3` reads
     * `3 + (−5)` instead of `3 + −5`.
     */
    private fun operand(raw: String): String {
        val text = raw.trim()
        return if (text.isNotEmpty() && Symbols.isOperator(text.first())) "($text)" else text
    }

    /** True when the leading bracket closes only at the very last character. */
    private fun isWrapped(expr: String): Boolean {
        var depth = 0
        expr.forEachIndexed { index, c ->
            if (c == '(') depth++
            if (c == ')') {
                depth--
                if (depth == 0 && index != expr.lastIndex) return false
            }
        }
        return depth == 0
    }
}
