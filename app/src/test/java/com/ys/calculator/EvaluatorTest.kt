package com.ys.calculator

import com.ys.calculator.logic.Evaluator
import com.ys.calculator.logic.NumberFormatter
import com.ys.calculator.logic.UnitCategory
import com.ys.calculator.logic.Units
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EvaluatorTest {

    private fun eval(expr: String, degrees: Boolean = false) = Evaluator.evaluate(expr, degrees)

    @Test
    fun `respects operator precedence`() {
        assertEquals(7.0, eval("1+2×3"), 1e-9)
        assertEquals(9.0, eval("(1+2)×3"), 1e-9)
        assertEquals(2.0, eval("10−4×2"), 1e-9)
        assertEquals(5.0, eval("20÷2÷2"), 1e-9)
    }

    @Test
    fun `handles unary minus`() {
        assertEquals(-2.0, eval("−5+3"), 1e-9)
        assertEquals(-6.0, eval("2×−3"), 1e-9)
        assertEquals(4.0, eval("−2×−2"), 1e-9)
    }

    @Test
    fun `percent is relative to the left operand`() {
        assertEquals(220.0, eval("200+10%"), 1e-9)
        assertEquals(180.0, eval("200−10%"), 1e-9)
        assertEquals(20.0, eval("200×10%"), 1e-9)
        assertEquals(0.05, eval("5%"), 1e-9)
    }

    @Test
    fun `supports implicit multiplication`() {
        assertEquals(14.0, eval("2(3+4)"), 1e-9)
        assertEquals(12.0, eval("(1+1)(2+4)"), 1e-9)
        assertEquals(2 * Math.PI, eval("2π"), 1e-9)
    }

    @Test
    fun `nested brackets`() {
        assertEquals(10.0, eval("2×(3+(10−8))"), 1e-9)
    }

    @Test
    fun `power is right associative and binds tighter than unary minus`() {
        assertEquals(512.0, eval("2^3^2"), 1e-9)
        assertEquals(-4.0, eval("−2^2"), 1e-9)
        assertEquals(8.0, eval("2^3"), 1e-9)
    }

    @Test
    fun `trigonometry honours the angle mode`() {
        assertEquals(0.5, eval("sin(30)", degrees = true), 1e-9)
        assertEquals(1.0, eval("cos(0)", degrees = true), 1e-9)
        assertEquals(1.0, eval("sin(π÷2)"), 1e-9)
        assertThrows(Evaluator.CalcException::class.java) { eval("tan(90)", degrees = true) }
    }

    @Test
    fun `logarithms and roots`() {
        assertEquals(2.0, eval("log(100)"), 1e-9)
        assertEquals(1.0, eval("ln(e)"), 1e-9)
        assertEquals(3.0, eval("√(9)"), 1e-9)
        assertEquals(4.0, eval("abs(−4)"), 1e-9)
    }

    @Test
    fun `invalid input is reported instead of returning NaN`() {
        assertThrows(Evaluator.CalcException::class.java) { eval("√(−1)") }
        assertThrows(Evaluator.CalcException::class.java) { eval("ln(0)") }
        assertThrows(Evaluator.CalcException::class.java) { eval("log(−5)") }
    }

    @Test
    fun `division by zero is reported`() {
        val error = assertThrows(Evaluator.CalcException::class.java) { eval("10÷0") }
        assertEquals("Can't divide by 0", error.displayMessage)
    }

    @Test
    fun `formats floating point noise away`() {
        assertEquals("0.3", NumberFormatter.format(eval("0.1+0.2")))
        assertEquals("0.3333333333", NumberFormatter.format(eval("1÷3")))
        assertEquals("1,234,567.891", NumberFormatter.format(eval("1234567.891")))
        assertEquals("-1", NumberFormatter.format(eval("2−3")))
    }

    @Test
    fun `uses scientific notation for extreme values`() {
        assertEquals("1E13", NumberFormatter.format(1e13))
        assertEquals("1.5E-12", NumberFormatter.format(1.5e-12))
    }

    @Test
    fun `groups digit runs in an expression`() {
        assertEquals("1,234+56.7", NumberFormatter.groupExpression("1234+56.7"))
        assertEquals("(1,000×2)", NumberFormatter.groupExpression("(1000×2)"))
        assertEquals("sin(30)", NumberFormatter.groupExpression("sin(30)"))
    }

    @Test
    fun `unit conversions round trip`() {
        val acres = Units.units(UnitCategory.Area)[0]
        val squareMetres = Units.units(UnitCategory.Area)[1]
        assertEquals(60_702.846336, Units.convert(15.0, acres, squareMetres), 1e-6)

        val fahrenheit = Units.units(UnitCategory.Temperature)[0]
        val celsius = Units.units(UnitCategory.Temperature)[1]
        assertEquals(37.0, Units.convert(98.6, fahrenheit, celsius), 1e-9)

        val kelvin = Units.units(UnitCategory.Temperature)[2]
        assertEquals(98.6, Units.convert(Units.convert(98.6, fahrenheit, kelvin), kelvin, fahrenheit), 1e-9)
    }
}
