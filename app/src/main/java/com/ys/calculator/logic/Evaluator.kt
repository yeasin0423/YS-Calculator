package com.ys.calculator.logic

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Recursive-descent evaluator for the expression the keypad produces.
 *
 * Basic: `+ − × ÷`, brackets, decimals, unary minus, postfix percent.
 * Scientific: `sin cos tan ln log √ abs`, constants `π e`, and right-associative `^`.
 *
 * Percent follows the Samsung convention, so `200 + 10%` is 220 (10% *of 200*) while
 * `200 × 10%` is 20.
 */
object Evaluator {

    class CalcException(val displayMessage: String) : Exception(displayMessage)

    private val FUNCTIONS = setOf("sin", "cos", "tan", "ln", "log", "√", "sqrt", "abs")
    private val CONSTANTS = setOf("π", "pi", "e")

    fun evaluate(raw: String, degrees: Boolean = false): Double {
        val expression = raw.trim()
        if (expression.isEmpty()) return 0.0

        val tokens = tokenize(expression)
        if (tokens.isEmpty()) return 0.0

        val parser = Parser(tokens, degrees)
        val result = parser.parseExpression()
        if (parser.hasRemaining()) throw CalcException("Invalid expression")
        if (result.number.isNaN() || result.number.isInfinite()) throw CalcException("Invalid input")
        return result.number
    }

    // ---------------------------------------------------------------------------------------
    // Tokenizer
    // ---------------------------------------------------------------------------------------

    private enum class Type { Number, Ident, Plus, Minus, Times, Divide, Power, LParen, RParen, Percent }

    private class Token(val type: Type, val value: Double = 0.0, val name: String = "")

    private fun isConstant(name: String) = name in CONSTANTS

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0

        /** True when the previous token can be the left operand of an implicit multiplication. */
        fun lastIsValue(): Boolean {
            val last = tokens.lastOrNull() ?: return false
            return when (last.type) {
                Type.Number, Type.RParen, Type.Percent -> true
                Type.Ident -> isConstant(last.name)
                else -> false
            }
        }

        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++

                c.isDigit() || c == '.' -> {
                    val start = i
                    var dots = 0
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.' && ++dots > 1) throw CalcException("Invalid number")
                        i++
                    }
                    val value = input.substring(start, i).toDoubleOrNull()
                        ?: throw CalcException("Invalid number")
                    if (lastIsValue()) tokens.add(Token(Type.Times))
                    tokens.add(Token(Type.Number, value))
                }

                c.isLetter() || c == '√' || c == 'π' -> {
                    val start = i
                    if (c == '√' || c == 'π') {
                        i++
                    } else {
                        while (i < input.length && input[i].isLetter()) i++
                    }
                    val name = input.substring(start, i).lowercase()
                    if (name !in FUNCTIONS && name !in CONSTANTS) {
                        throw CalcException("Invalid function")
                    }
                    if (lastIsValue()) tokens.add(Token(Type.Times))
                    tokens.add(Token(Type.Ident, name = name))
                }

                c == '(' -> {
                    if (lastIsValue()) tokens.add(Token(Type.Times))
                    tokens.add(Token(Type.LParen))
                    i++
                }

                c == ')' -> { tokens.add(Token(Type.RParen)); i++ }
                c == '+' -> { tokens.add(Token(Type.Plus)); i++ }
                c == '-' || c == '−' -> { tokens.add(Token(Type.Minus)); i++ }
                c == '*' || c == '×' || c == '·' -> { tokens.add(Token(Type.Times)); i++ }
                c == '/' || c == '÷' -> { tokens.add(Token(Type.Divide)); i++ }
                c == '^' -> { tokens.add(Token(Type.Power)); i++ }
                c == '%' -> { tokens.add(Token(Type.Percent)); i++ }

                else -> throw CalcException("Invalid character")
            }
        }
        return tokens
    }

    // ---------------------------------------------------------------------------------------
    // Parser
    // ---------------------------------------------------------------------------------------

    private class Value(val number: Double, val isPercent: Boolean = false)

    private class Parser(private val tokens: List<Token>, private val degrees: Boolean) {

        private var position = 0

        fun hasRemaining() = position < tokens.size

        private fun peek(): Type? = tokens.getOrNull(position)?.type

        private fun peekIdent(): String? = tokens.getOrNull(position)?.takeIf { it.type == Type.Ident }?.name

        private fun next(): Token = tokens[position++]

        fun parseExpression(): Value {
            var left = parseTerm()
            while (peek() == Type.Plus || peek() == Type.Minus) {
                val op = next().type
                val right = parseTerm()
                // "a + b%" means a plus b percent *of a*.
                val amount = if (right.isPercent) left.number * right.number else right.number
                left = Value(if (op == Type.Plus) left.number + amount else left.number - amount)
            }
            return left
        }

        private fun parseTerm(): Value {
            var left = parseUnary()
            while (peek() == Type.Times || peek() == Type.Divide) {
                val op = next().type
                val right = parseUnary()
                left = if (op == Type.Times) {
                    Value(left.number * right.number)
                } else {
                    if (right.number == 0.0) throw CalcException("Can't divide by 0")
                    Value(left.number / right.number)
                }
            }
            return left
        }

        private fun parseUnary(): Value = when (peek()) {
            Type.Minus -> {
                next()
                val inner = parseUnary()
                Value(-inner.number, inner.isPercent)
            }

            Type.Plus -> {
                next()
                parseUnary()
            }

            else -> parsePower()
        }

        /** `^` is right-associative and binds tighter than unary minus: −2^2 = −4. */
        private fun parsePower(): Value {
            val base = parsePostfix()
            if (peek() == Type.Power) {
                next()
                val exponent = parseUnary()
                return Value(base.number.pow(exponent.number))
            }
            return base
        }

        private fun parsePostfix(): Value {
            val primary = parsePrimary()
            if (peek() == Type.Percent) {
                next()
                return Value(primary.number / 100.0, isPercent = true)
            }
            return primary
        }

        private fun parsePrimary(): Value {
            when (peek()) {
                Type.Number -> return Value(next().value)

                Type.Ident -> {
                    val name = peekIdent()!!
                    next()

                    if (isConstant(name)) {
                        return Value(if (name == "e") Math.E else Math.PI)
                    }

                    if (peek() != Type.LParen) throw CalcException("Missing (")
                    next()
                    val argument = parseExpression()
                    if (peek() != Type.RParen) throw CalcException("Missing )")
                    next()
                    return Value(applyFunction(name, argument.number))
                }

                Type.LParen -> {
                    next()
                    val inner = parseExpression()
                    if (peek() != Type.RParen) throw CalcException("Missing )")
                    next()
                    // Inside brackets a percent is already resolved, so it is no longer
                    // relative to an outer operand.
                    return Value(inner.number)
                }

                else -> throw CalcException("Incomplete expression")
            }
        }

        private fun applyFunction(name: String, argument: Double): Double {
            val toRadians = if (degrees) Math.toRadians(argument) else argument
            return when (name) {
                "sin" -> sin(toRadians)
                "cos" -> cos(toRadians)
                "tan" -> {
                    // Exact 90° would otherwise produce 1.6e16 instead of an error.
                    if (degrees && abs((argument % 180.0) - 90.0) < 1e-9) {
                        throw CalcException("Invalid input")
                    }
                    tan(toRadians)
                }
                "ln" -> if (argument <= 0) throw CalcException("Invalid input") else ln(argument)
                "log" -> if (argument <= 0) throw CalcException("Invalid input") else log10(argument)
                "√", "sqrt" -> if (argument < 0) throw CalcException("Invalid input") else sqrt(argument)
                "abs" -> abs(argument)
                else -> throw CalcException("Invalid function")
            }
        }
    }
}
