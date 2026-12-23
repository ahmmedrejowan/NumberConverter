package com.rejowan.numberconverter.data.converter

import com.rejowan.numberconverter.data.local.datastore.PreferencesManager
import com.rejowan.numberconverter.data.repository.ConverterRepositoryImpl
import com.rejowan.numberconverter.domain.model.NumberBase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PointAtTheEndsTest {

    private val repository = ConverterRepositoryImpl(
        mockk<PreferencesManager> { every { decimalPlaces } returns flowOf(10) }
    )

    private suspend fun convert(input: String, to: NumberBase) =
        repository.convert(input, NumberBase.DECIMAL, to).getOrThrow().output

    @Test
    fun `a number may start or end with the point`() = runTest {
        assertEquals("0.1", convert(".5", NumberBase.BINARY))
        assertEquals("101", convert("5.", NumberBase.BINARY))
        assertEquals("-0.1", convert("-.5", NumberBase.BINARY))
        assertEquals("0.5", convert(".5", NumberBase.DECIMAL))
        assertEquals("5", repository.explain("5.", NumberBase.DECIMAL, NumberBase.BINARY)
            .map { "5" }.getOrThrow())
    }

    @Test
    fun `a point alone is not a number`() {
        assertFalse(BaseConverter.isValidInput(".", NumberBase.DECIMAL))
        assertFalse(BaseConverter.isValidInput("-.", NumberBase.DECIMAL))
    }
}
