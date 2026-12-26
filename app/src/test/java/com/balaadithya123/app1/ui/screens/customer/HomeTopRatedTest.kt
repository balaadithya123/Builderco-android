package com.balaadithya123.app1.ui.screens.customer

import com.balaadithya123.app1.data.seed.SeedDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeTopRatedTest {

    @Test
    fun chennaiExcludesWorkersOutside60km() {
        val result = topRatedNearby(SeedDirectory.workers, "Chennai")

        assertTrue("Chennai workers should be shown", result.isNotEmpty())
        assertFalse(
            "Manoj Reddy (Indiranagar, Bangalore, ~285 km away) must not appear for Chennai",
            result.any { it.id == "w4" || it.locality.contains("Bangalore") }
        )
        assertEquals(setOf("w1", "w2", "w3", "w5"), result.map { it.id }.toSet())
    }

    @Test
    fun chennaiResultsAreSortedByRatingDescending() {
        val ratings = topRatedNearby(SeedDirectory.workers, "Chennai").map { it.rating }

        assertEquals(ratings.sortedDescending(), ratings)
    }

    @Test
    fun coimbatoreWithNoNearbyWorkersIsEmpty() {
        assertTrue(topRatedNearby(SeedDirectory.workers, "Coimbatore").isEmpty())
    }

    @Test
    fun bangaloreShowsOnlyNearbyBangaloreWorker() {
        val result = topRatedNearby(SeedDirectory.workers, "Bangalore")

        assertEquals(listOf("w4"), result.map { it.id })
    }
}
