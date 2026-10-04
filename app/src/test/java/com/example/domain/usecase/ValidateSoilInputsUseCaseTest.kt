package com.example.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ValidateSoilInputsUseCaseTest {

    private lateinit var useCase: ValidateSoilInputsUseCase

    @Before
    fun setUp() {
        useCase = ValidateSoilInputsUseCase()
    }

    @Test
    fun `valid inputs return isValid true and no errors`() {
        val result = useCase(
            nStr = "90",
            pStr = "42",
            kStr = "43",
            tempStr = "20.8",
            humidityStr = "82.0",
            phStr = "6.5",
            rainfallStr = "202.9"
        )

        assertTrue(result.isValid)
        assertNull(result.nitrogenError)
        assertNull(result.phosphorusError)
        assertNull(result.potassiumError)
        assertNull(result.temperatureError)
        assertNull(result.humidityError)
        assertNull(result.phError)
        assertNull(result.rainfallError)
    }

    @Test
    fun `empty inputs return isValid false with appropriate errors`() {
        val result = useCase(
            nStr = "",
            pStr = "",
            kStr = "",
            tempStr = "",
            humidityStr = "",
            phStr = "",
            rainfallStr = ""
        )

        assertFalse(result.isValid)
        assertNotNull(result.nitrogenError)
        assertNotNull(result.phosphorusError)
        assertNotNull(result.potassiumError)
        assertNotNull(result.temperatureError)
        assertNotNull(result.humidityError)
        assertNotNull(result.phError)
        assertNotNull(result.rainfallError)
    }

    @Test
    fun `out of range pH returns error`() {
        val result = useCase(
            nStr = "90",
            pStr = "42",
            kStr = "43",
            tempStr = "25.0",
            humidityStr = "80.0",
            phStr = "15.5", // pH > 14
            rainfallStr = "200.0"
        )

        assertFalse(result.isValid)
        assertEquals("pH range: 0.0 - 14.0", result.phError)
    }

    @Test
    fun `negative temperature below limit returns error`() {
        val result = useCase(
            nStr = "90",
            pStr = "42",
            kStr = "43",
            tempStr = "-15.0", // Below -10
            humidityStr = "80.0",
            phStr = "6.5",
            rainfallStr = "200.0"
        )

        assertFalse(result.isValid)
        assertEquals("Range: -10°C to 60°C", result.temperatureError)
    }
}
