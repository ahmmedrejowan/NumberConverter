package com.rejowan.numberconverter.data.converter

import com.rejowan.numberconverter.domain.model.NumberBase
import com.rejowan.numberconverter.domain.model.Operation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class ExactStepsTest {

    private fun steps(input: String, base: NumberBase) = CalculatorExplanationGenerator
        .generate(input, base, "0", NumberBase.DECIMAL, Operation.ADD, NumberBase.DECIMAL, "0")
        .input1Conversion!!.steps.joinToString("\n") { it.description.text }

    @Test
    fun `large positions are worked out exactly`() {
        // 16^16 does not fit in a Long.
        val text = steps("F0000000000000000", NumberBase.HEXADECIMAL)

        assertTrue(text, text.contains("F × 16^16 = 276701161105643274240"))
    }

    @Test
    fun `digits after the point are part of the working`() {
        val text = steps("1.8", NumberBase.HEXADECIMAL)

        assertTrue(text, text.contains("8 × 16^-1 = 0.5"))
    }

    @Test
    fun `a long fraction keeps every digit on the way to decimal`() {
        val digits = "000000000000000000000000000000000000000000000000000000000001"

        val (_, fraction) = BaseConverter.toBaseTen("0.$digits", NumberBase.BINARY)

        assertEquals(0, fraction!!.compareTo(BigDecimal.ONE.divide(BigDecimal(2).pow(60))))
    }
}
