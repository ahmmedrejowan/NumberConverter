package com.rejowan.numberconverter.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.DecimalFormatSymbols
import java.util.Locale

class NumberInputTest {

    private fun separator(language: String, country: String) =
        DecimalFormatSymbols.getInstance(Locale(language, country)).decimalSeparator

    private val english = separator("en", "US")
    private val german = separator("de", "DE")
    private val indian = separator("en", "IN")

    private fun paste(text: String, separator: Char) = NumberInput.read("", text, separator)

    @Test
    fun `a typed comma is the decimal point, in any language`() {
        assertEquals("3.", NumberInput.read("3", "3,", english))
        assertEquals("3.", NumberInput.read("3", "3,", german))
    }

    @Test
    fun `one pasted comma goes by the language of the phone`() {
        assertEquals("1234", paste("1,234", english))
        assertEquals("1.234", paste("1,234", german))
    }

    @Test
    fun `with both signs the last one is the point`() {
        assertEquals("1234.5", paste("1,234.5", german))
        assertEquals("1234.5", paste("1.234,5", english))
        assertEquals("1234567.5", paste("12,34,567.5", indian))
        assertEquals("-1234.5", paste("\u22121,234.5", english))
    }

    @Test
    fun `the same sign several times groups`() {
        assertEquals("1234567", paste("1,234,567", german))
        assertEquals("1234567", paste("1.234.567", english))
    }

    @Test
    fun `nothing that is not understood is thrown away`() {
        assertEquals("12A3B", paste("12A3B", english))
        assertEquals("12\n34", paste("12\n34", english))
        assertEquals("1 000", paste("1 000", english))
        assertEquals("5-3", NumberInput.read("5-", "5-3", english))
        assertEquals("12", paste("  12\n", english))
    }

    @Test
    fun `a paste does not remove a point that was already there`() {
        assertEquals("1.234.5", NumberInput.read("1.", "1.234.5", english))
        assertEquals("2.5.25", NumberInput.read("2.5", "2.5.25", english))
    }

    @Test
    fun `signs that do not group digits are not removed`() {
        assertEquals("1.2.3", paste("1.2.3", english))
        assertEquals("1,2,3", paste("1,2,3", english))
        assertEquals("1,2,3.5", paste("1,2,3.5", english))
        assertEquals("1.5", paste("1,5", english))
    }
}
