package com.balaadithya123.app1.data.domain

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.seed.*
/**
 * Shared contact validation. Kept small and dependency-free so both the UI and
 * the view model can apply the same rules.
 */
object ContactValidation {

    fun digitsOnly(raw: String): String = raw.filter { it.isDigit() }

    /**
     * Normalises a typed number to subscriber digits: strips spaces, dashes, a
     * leading +91/91 or a leading 0. Does NOT truncate oversized numbers so that
     * an 11-digit mistype is reported as invalid rather than silently accepted.
     */
    fun normalizeMobile(raw: String): String {
        var digits = digitsOnly(raw)
        if (digits.length == 12 && digits.startsWith("91")) {
            digits = digits.drop(2)
        } else if (digits.length == 11 && digits.startsWith("0")) {
            digits = digits.drop(1)
        }
        return digits
    }

    fun isValidMobile(raw: String): Boolean = normalizeMobile(raw).length == 10

    fun mobileError(raw: String): String? =
        if (raw.isBlank() || isValidMobile(raw)) null else "Enter a 10-digit mobile number"

    /**
     * Live input filter used by phone fields: removes a pasted +91/0 prefix,
     * keeps digits only and caps the field at 10 so it never overflows.
     */
    fun sanitizeMobileInput(raw: String): String {
        var digits = digitsOnly(raw)
        if (digits.length > 10) {
            if (digits.startsWith("91")) {
                digits = digits.drop(2)
            } else if (digits.startsWith("0")) {
                digits = digits.drop(1)
            }
        }
        return digits.take(10)
    }
}
