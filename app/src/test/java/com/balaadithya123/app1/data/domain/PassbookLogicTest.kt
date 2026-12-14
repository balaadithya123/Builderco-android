package com.balaadithya123.app1.data.domain

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.seed.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PassbookLogicTest {

    @Test
    fun percentileReturnsNaNForEmptyInput() {
        assertTrue(PassbookLogic.percentile(emptyList(), 0.5).isNaN())
    }

    @Test
    fun percentileReturnsSingleValue() {
        assertEquals(42.0, PassbookLogic.percentile(listOf(42.0), 0.5), 0.0001)
    }

    @Test
    fun percentileInterpolatesMedian() {
        assertEquals(20.0, PassbookLogic.percentile(listOf(10.0, 20.0, 30.0), 0.5), 0.0001)
    }

    @Test
    fun summarizeRatesNeedsEnoughSamples() {
        val result = PassbookLogic.summarizeRates(
            unit = RateUnit.DAY,
            jobRates = listOf(800, 900),
            listedMidpoints = listOf(850)
        )
        assertEquals("none", result.source)
        assertNull(result.typical)
    }

    @Test
    fun summarizeRatesUsesJobsWhenThresholdMet() {
        val result = PassbookLogic.summarizeRates(
            unit = RateUnit.DAY,
            jobRates = listOf(700, 800, 900, 1000, 1100),
            listedMidpoints = emptyList()
        )
        assertEquals("jobs", result.source)
        assertEquals(900, result.typical)
    }

    @Test
    fun validateJobSlipAcceptsValidInput() {
        val error = PassbookLogic.validateJobSlip(
            serviceLabel = "Fix kitchen tap",
            description = "Replace washer",
            jobDateStr = LocalDate.now().toString(),
            agreedRate = 500,
            advance = 100
        )
        assertNull(error)
    }

    @Test
    fun validateJobSlipRejectsShortLabel() {
        val error = PassbookLogic.validateJobSlip(
            serviceLabel = "X",
            description = "",
            jobDateStr = LocalDate.now().toString(),
            agreedRate = 500,
            advance = 0
        )
        assertEquals("Describe the job in 2 to 60 characters.", error)
    }

    @Test
    fun validateWorkerRateRejectsInvertedRange() {
        val error = PassbookLogic.validateWorkerRate("Wiring", 900, 500)
        assertEquals("The lowest rate cannot be above the highest.", error)
    }

    @Test
    fun computeDueDateAddsIntervalMonths() {
        val due = HomeRemindersLogic.computeDueDate("2026-01-31", 1)
        assertEquals(LocalDate.of(2026, 2, 28), due)
    }

    @Test
    fun pincodeValidationRequiresSixDigits() {
        assertTrue(MaterialsLogic.isValidPincode("600001"))
        assertTrue(!MaterialsLogic.isValidPincode("60001"))
    }
}
