package com.rejowan.numberconverter.data.converter

import com.rejowan.numberconverter.domain.model.NumberBase
import com.rejowan.numberconverter.domain.model.Operation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StepPlacesTest {

    private fun fraction(input: String, from: NumberBase, to: NumberBase) =
        ExplanationGenerator.generateFractionalExplanation(input, from, to, 15)!!

    @Test
    fun `the steps go as far as the answer and say when they stop short`() {
        val part = fraction("0.1", NumberBase.DECIMAL, NumberBase.BINARY)

        assertTrue(part.result.text, part.result.text.contains("= 0.000110011001100 "))
        assertTrue(part.steps.last().description.text.contains("cut off after 15 places"))
    }

    @Test
    fun `a tiny fraction is written out, not in powers of ten`() {
        val part = fraction("0.00000001", NumberBase.BINARY, NumberBase.DECIMAL)

        assertEquals(
            "Fractional Part: 0.00000001 (Binary) = 0.00390625 (Decimal)",
            part.result.text
        )
        val tiny = fraction("0.000000000000000000000001", NumberBase.BINARY, NumberBase.DECIMAL)
        assertTrue(tiny.result.text, tiny.result.text.contains("= 0.000000059604644775390625 "))
    }

    @Test
    fun `the calculator's working stops where its answer stops`() {
        val operation = CalculatorExplanationGenerator.generate(
            "1", NumberBase.DECIMAL, "3", NumberBase.DECIMAL,
            Operation.DIVIDE, NumberBase.DECIMAL, "0.333", decimalPlaces = 3
        ).operation

        assertEquals("0.333", operation.result)
        assertTrue(operation.description.text.contains("cut off after 3 places"))
    }
}
