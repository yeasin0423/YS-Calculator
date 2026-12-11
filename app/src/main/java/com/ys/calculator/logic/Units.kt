package com.ys.calculator.logic

/**
 * Unit converter model. Everything converts through a category base unit, which keeps the
 * table declarative; temperature is the one non-linear category so it carries its own functions.
 */
enum class UnitCategory(val label: String) {
    Area("Area"),
    Length("Length"),
    Temperature("Temperature"),
    Volume("Volume"),
}

class ConversionUnit(
    val name: String,
    val symbol: String,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double,
) {
    companion object {
        fun linear(name: String, symbol: String, factor: Double) = ConversionUnit(
            name = name,
            symbol = symbol,
            toBase = { it * factor },
            fromBase = { it / factor },
        )
    }
}

object Units {

    private val area = listOf(
        ConversionUnit.linear("Acres", "ac", 4046.8564224),
        ConversionUnit.linear("Square metres", "m²", 1.0),
        ConversionUnit.linear("Square feet", "ft²", 0.09290304),
        ConversionUnit.linear("Square yards", "yd²", 0.83612736),
        ConversionUnit.linear("Hectares", "ha", 10_000.0),
        ConversionUnit.linear("Square kilometres", "km²", 1_000_000.0),
    )

    private val length = listOf(
        ConversionUnit.linear("Metres", "m", 1.0),
        ConversionUnit.linear("Centimetres", "cm", 0.01),
        ConversionUnit.linear("Millimetres", "mm", 0.001),
        ConversionUnit.linear("Kilometres", "km", 1000.0),
        ConversionUnit.linear("Inches", "in", 0.0254),
        ConversionUnit.linear("Feet", "ft", 0.3048),
        ConversionUnit.linear("Yards", "yd", 0.9144),
        ConversionUnit.linear("Miles", "mi", 1609.344),
    )

    private val temperature = listOf(
        ConversionUnit(
            name = "Fahrenheit",
            symbol = "°F",
            toBase = { (it - 32.0) * 5.0 / 9.0 },
            fromBase = { it * 9.0 / 5.0 + 32.0 },
        ),
        ConversionUnit(
            name = "Celsius",
            symbol = "°C",
            toBase = { it },
            fromBase = { it },
        ),
        ConversionUnit(
            name = "Kelvin",
            symbol = "K",
            toBase = { it - 273.15 },
            fromBase = { it + 273.15 },
        ),
    )

    private val volume = listOf(
        ConversionUnit.linear("Litres", "L", 1.0),
        ConversionUnit.linear("Millilitres", "mL", 0.001),
        ConversionUnit.linear("Cubic metres", "m³", 1000.0),
        ConversionUnit.linear("Gallons (US)", "gal", 3.785411784),
        ConversionUnit.linear("Pints (US)", "pt", 0.473176473),
        ConversionUnit.linear("Cups (US)", "cup", 0.2365882365),
    )

    fun units(category: UnitCategory): List<ConversionUnit> = when (category) {
        UnitCategory.Area -> area
        UnitCategory.Length -> length
        UnitCategory.Temperature -> temperature
        UnitCategory.Volume -> volume
    }

    fun convert(value: Double, from: ConversionUnit, to: ConversionUnit): Double = to.fromBase(from.toBase(value))
}
