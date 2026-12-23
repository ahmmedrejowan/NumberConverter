package com.rejowan.numberconverter.data.converter

import com.rejowan.numberconverter.util.NumberInput
import com.rejowan.numberconverter.data.local.datastore.PreferencesManager
import com.rejowan.numberconverter.data.repository.ConverterRepositoryImpl
import com.rejowan.numberconverter.domain.model.NumberBase
import com.rejowan.numberconverter.domain.model.Operation
import com.rejowan.numberconverter.domain.usecase.calculator.CalculateUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NegativeNumbersTest {

    private val preferences = mockk<PreferencesManager> {
        every { decimalPlaces } returns flowOf(10)
    }
    private val repository = ConverterRepositoryImpl(preferences)

    private suspend fun convert(input: String, from: NumberBase, to: NumberBase) =
        repository.convert(input, from, to).getOrThrow().output

    @Test
    fun `the minus stays with the number in every base`() = runTest {
        assertEquals("-101", convert("-5", NumberBase.DECIMAL, NumberBase.BINARY))
        assertEquals("-255", convert("-FF", NumberBase.HEXADECIMAL, NumberBase.DECIMAL))
        assertEquals("-0.4", convert("-0.5", NumberBase.DECIMAL, NumberBase.OCTAL))
        assertEquals("0", convert("-0", NumberBase.DECIMAL, NumberBase.BINARY))
    }

    @Test
    fun `typing a minus keeps it, and only at the front is it a number`() {
        assertEquals("-5", NumberInput.read("", "\u22125"))
        assertFalse(BaseConverter.isValidInput("5-3", NumberBase.DECIMAL))
        assertFalse(BaseConverter.isValidInput("-", NumberBase.DECIMAL))
    }

    @Test
    fun `the calculator takes negative numbers`() {
        val result = CalculateUseCase()(
            "-101", NumberBase.BINARY, "-0.8", NumberBase.HEXADECIMAL,
            Operation.ADD, NumberBase.DECIMAL
        )

        assertEquals("-5.5", result.getOrThrow())
    }
}
