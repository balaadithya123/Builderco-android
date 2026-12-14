package com.balaadithya123.app1.data.seed

import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedSupplierPincodeTest {

    private val expectedPrefixByCity = mapOf(
        "Chennai" to "600",
        "Bangalore" to "560"
    )

    @Test
    fun everySeedSupplierPincodeMatchesItsCityPrefix() {
        SeedDirectory.suppliers.forEach { supplier ->
            val expected = expectedPrefixByCity[supplier.city]
                ?: error("Unexpected seed city: ${supplier.city}")
            supplier.servicePincodes.forEach { pincode ->
                assertEquals(
                    "${supplier.id} (${supplier.city}) serves $pincode",
                    expected,
                    pincode.take(3)
                )
            }
        }
    }

    @Test
    fun chennaiPincodeFilterNeverReturnsBangaloreDepots() {
        val results = MaterialsLogic.filterSuppliers(
            suppliers = SeedDirectory.suppliers,
            category = "All",
            place = "",
            pincode = "600020"
        )
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.city == "Chennai" })
    }

    @Test
    fun bangalorePincodeFilterNeverReturnsChennaiDepots() {
        val results = MaterialsLogic.filterSuppliers(
            suppliers = SeedDirectory.suppliers,
            category = "All",
            place = "",
            pincode = "560102"
        )
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.city == "Bangalore" })
    }
}
