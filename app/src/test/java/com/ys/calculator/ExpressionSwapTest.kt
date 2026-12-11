package com.ys.calculator

import com.ys.calculator.logic.Evaluator
import com.ys.calculator.logic.ExpressionSwap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExpressionSwapTest {

    private fun swap(expression: String) = ExpressionSwap.swap(expression)

    @Test
    fun swapsTheTwoOperandsOfASubtraction() {
        assertEquals("10−25", swap("25−10"))
    }

    @Test
    fun swapsTheTwoOperandsOfADivision() {
        assertEquals("2÷8", swap("8÷2"))
    }

    @Test
    fun splitsAroundTheLoosestOperatorNotTheLastOne() {
        // 2 + 3 × 4 is built around the "+", so the whole product becomes the left operand.
        assertEquals("3×4+2", swap("2+3×4"))
        assertEquals("2×3−10", swap("10−2×3"))
    }

    @Test
    fun takesTheRightmostOperatorOfEqualPrecedence() {
        assertEquals("3−1−2", swap("1−2−3"))
    }

    @Test
    fun keepsFunctionsAndBracketsAsWholeOperands() {
        assertEquals("2+sin(30)", swap("sin(30)+2"))
        assertEquals("(−2)−10", swap("10−(−2)"))
        assertEquals("(10−25)", swap("(25−10)"))
    }

    @Test
    fun bracketsANegativeOperandSoItStillParses() {
        assertEquals("3+(−5)", swap("−5+3"))
    }

    @Test
    fun ignoresExpressionsWithoutTwoOperands() {
        assertNull(swap(""))
        assertNull(swap("25"))
        assertNull(swap("25−"))
        assertNull(swap("sin("))
        assertNull(swap("(25−10"))
    }

    @Test
    fun swappedExpressionEvaluatesToTheSwappedResult() {
        fun evaluate(expression: String) = Evaluator.evaluate(expression, degrees = false)

        assertEquals(-15.0, evaluate(swap("25−10")!!), 1e-9)
        assertEquals(0.25, evaluate(swap("8÷2")!!), 1e-9)
        assertEquals(14.0, evaluate(swap("2+3×4")!!), 1e-9)
        assertEquals(-4.0, evaluate(swap("10−2×3")!!), 1e-9)
    }
}
