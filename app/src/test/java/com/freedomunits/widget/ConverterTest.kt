package com.freedomunits.widget

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ConverterTest {

    private fun unit(cat: Category, symbol: String) =
        (cat.imperial + cat.metric).first { it.symbol == symbol }

    private fun conv(cat: Category, v: Double, from: String, to: String) =
        Converter.convert(v, unit(cat, from), unit(cat, to))

    @Test fun speed() {
        assertEquals(96.56064, conv(Category.SPEED, 60.0, "mph", "km/h"), 1e-9)
        assertEquals(0.3048, conv(Category.SPEED, 1.0, "ft/s", "m/s"), 1e-12)
        assertEquals(1.852, conv(Category.SPEED, 1.0, "kn", "km/h"), 1e-12)
    }

    @Test fun distance() {
        assertEquals(2.54, conv(Category.DISTANCE, 1.0, "in", "cm"), 1e-12)
        assertEquals(1.609344, conv(Category.DISTANCE, 1.0, "mi", "km"), 1e-12)
        assertEquals(1.8288, conv(Category.DISTANCE, 6.0, "ft", "m"), 1e-12)
        assertEquals(91.44, conv(Category.DISTANCE, 100.0, "yd", "m"), 1e-9)
    }

    @Test fun volume() {
        assertEquals(3.785411784, conv(Category.VOLUME, 1.0, "gal", "L"), 1e-12)
        assertEquals(236.5882365, conv(Category.VOLUME, 1.0, "cup", "mL"), 1e-9)
        assertEquals(29.5735295625, conv(Category.VOLUME, 1.0, "fl oz", "mL"), 1e-9)
        assertEquals(3.0, conv(Category.VOLUME, 1.0, "tbsp", "tsp"), 1e-12)
    }

    @Test fun temperature() {
        assertEquals(0.0, conv(Category.TEMPERATURE, 32.0, "°F", "°C"), 1e-12)
        assertEquals(100.0, conv(Category.TEMPERATURE, 212.0, "°F", "°C"), 1e-12)
        assertEquals(-40.0, conv(Category.TEMPERATURE, -40.0, "°F", "°C"), 1e-12)
        assertEquals(273.15, conv(Category.TEMPERATURE, 32.0, "°F", "K"), 1e-9)
        assertEquals(98.6, conv(Category.TEMPERATURE, 37.0, "°C", "°F"), 1e-9)
    }

    @Test fun area() {
        assertEquals(0.09290304, conv(Category.AREA, 1.0, "ft²", "m²"), 1e-12)
        assertEquals(0.40468564224, conv(Category.AREA, 1.0, "ac", "ha"), 1e-12)
        assertEquals(2.589988110336, conv(Category.AREA, 1.0, "mi²", "km²"), 1e-12)
        assertEquals(6.4516, conv(Category.AREA, 1.0, "in²", "cm²"), 1e-12)
    }

    @Test fun weight() {
        assertEquals(0.45359237, conv(Category.WEIGHT, 1.0, "lb", "kg"), 1e-12)
        assertEquals(68.0388555, conv(Category.WEIGHT, 150.0, "lb", "kg"), 1e-9)
        assertEquals(28.349523125, conv(Category.WEIGHT, 1.0, "oz", "g"), 1e-9)
        assertEquals(16.0, conv(Category.WEIGHT, 1.0, "lb", "oz"), 1e-12)
        assertEquals(0.90718474, conv(Category.WEIGHT, 1.0, "ton", "t"), 1e-12)
    }

    @Test fun heightFeetAndInches() {
        val es = Locale.forLanguageTag("es-ES")
        val ftIn = Category.HEIGHT.imperial[0]
        val inches = Converter.parseFeetInches("5", "9")!!
        assertEquals(69.0, inches, 0.0)
        assertEquals(175.26, conv(Category.HEIGHT, inches, "ft + in", "cm"), 1e-9)
        assertEquals("5′ 9″", Converter.format(69.0, ftIn, es))
        assertEquals("6′ 0″", Converter.format(71.98, ftIn, es))       // sin "5′ 12″"
        assertEquals("5′ 9,5″", Converter.format(69.5, ftIn, es))
        assertEquals("5′ 10,9″", Converter.format(Converter.convert(180.0, Category.HEIGHT.metric[0], ftIn), ftIn, es))
        assertEquals(6.0, Converter.parseFeetInches("", "6")!!, 0.0)
        assertEquals(72.0, Converter.parseFeetInches("6", "")!!, 0.0)
        assertEquals(null, Converter.parseFeetInches("", ""))
        assertEquals(null, Converter.parseFeetInches("x", "3"))
    }

    @Test fun roundTrip() {
        for (cat in Category.entries) for (i in cat.imperial) for (m in cat.metric) {
            assertEquals(12.5, Converter.convert(Converter.convert(12.5, i, m), m, i), 1e-9)
        }
    }

    @Test fun formatAndParse() {
        val es = Locale.forLanguageTag("es-ES")
        assertEquals("96,561", Converter.format(96.56064, es))
        assertEquals("1.609,3", Converter.format(1609.344, es))
        assertEquals("0", Converter.format(-0.0000, es))
        assertEquals(3.5, Converter.parse("3,5")!!, 0.0)
        assertEquals(-40.0, Converter.parse(" -40 ")!!, 0.0)
        assertEquals(null, Converter.parse("abc"))
        assertEquals("96.56064", Converter.editable(96.56064))
        assertEquals("1000", Converter.editable(1000.0))
    }
}
