package com.balaadithya123.app1.data.domain

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.seed.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactValidationTest {

    @Test
    fun plainTenDigitsAreValid() {
        assertTrue(ContactValidation.isValidMobile("9876543210"))
    }

    @Test
    fun numberWithCountryCodeIsNormalised() {
        assertEquals("9876543210", ContactValidation.normalizeMobile("+91 98765 43210"))
        assertTrue(ContactValidation.isValidMobile("+919876543210"))
    }

    @Test
    fun leadingZeroIsStripped() {
        assertEquals("9876543210", ContactValidation.normalizeMobile("09876543210"))
        assertTrue(ContactValidation.isValidMobile("09876543210"))
    }

    @Test
    fun lettersAndSymbolsAreRemoved() {
        assertEquals("9876543210", ContactValidation.normalizeMobile("98-76-54-3210"))
        assertTrue(ContactValidation.isValidMobile("98-76-54-3210"))
    }

    @Test
    fun tooShortIsInvalid() {
        assertFalse(ContactValidation.isValidMobile("123456"))
        assertEquals("Enter a 10-digit mobile number", ContactValidation.mobileError("123456"))
    }

    @Test
    fun elevenDigitsWithNoCountryCodeIsInvalid() {
        assertFalse(ContactValidation.isValidMobile("98765432101"))
    }

    @Test
    fun emptyIsNotFlaggedAsErrorSoTheFieldDoesNotShoutOnOpen() {
        assertFalse(ContactValidation.isValidMobile(""))
        assertNull(ContactValidation.mobileError(""))
    }

    @Test
    fun liveInputFilterKeepsOnlyTenDigits() {
        assertEquals("9876543210", ContactValidation.sanitizeMobileInput("+91 98765-43210 extra"))
        assertEquals("12345", ContactValidation.sanitizeMobileInput("12a3b4c5"))
    }
}
