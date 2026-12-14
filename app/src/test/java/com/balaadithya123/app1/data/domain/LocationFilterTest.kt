package com.balaadithya123.app1.data.domain

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.seed.*
import org.junit.Test
import org.junit.Assert.*

class LocationFilterTest {

    private fun worker(id: String, locality: String): Worker =
        Worker(
            id = id,
            name = "Pro $id",
            category = "Plumber",
            locality = locality,
            experienceYears = 5,
            rating = 4.5,
            reviewsCount = 10,
            verified = true,
            availableToday = true,
            phone = "99999$id",
            dailyRate = 800,
            about = "test pro",
            services = emptyList()
        )

    private fun agency(id: String, location: String, vararg serviceLocs: String): Agency =
        Agency(
            id = id,
            name = "Agency $id",
            contactPersonName = "Owner",
            phone = "88888$id",
            email = "a@b.com",
            location = location,
            categories = listOf("Plumbing"),
            serviceLocations = serviceLocs.toList(),
            teamSizeBand = "Small",
            verified = true,
            description = "test agency",
            agencyCode = "A$id"
        )

    @Test
    fun workerInSelectedCityIsKeptWithDistance() {
        val selected = "Chennai"
        val workers = listOf(
            worker("w1", "Adyar, Chennai"),
            worker("w2", "Coimbatore, Tamil Nadu")
        )
        val result = LocationFilter.filterWorkers(workers, selected)

        assertEquals(1, result.size)
        assertEquals("w1", result.first().item.id)
        assertTrue("distanceKm should be set", result.first().item.distanceKm >= 0.0)
    }

    @Test
    fun workerBeyond60kmIsExcluded() {
        val workers = listOf(worker("w1", "Adyar, Chennai"))
        val result = LocationFilter.filterWorkers(workers, "Cuddalore")
        assertTrue("Chennai is ~156 km from Cuddalore, should be excluded", result.isEmpty())
    }

    @Test
    fun cityWithinRadiusIsKept() {
        // Two localities both in Chennai (~0 km from each other) when Chennai is selected.
        val workers = listOf(
            worker("w1", "Adyar, Chennai"),
            worker("w2", "T. Nagar, Chennai")
        )
        val result = LocationFilter.filterWorkers(workers, "Chennai")
        assertEquals(2, result.size)
    }

    @Test
    fun unknownSelectedPlaceFallsBackToTokenMatch() {
        val workers = listOf(
            worker("w1", "Random Nagar, Nowhere"),
            worker("w2", "Chennai, Tamil Nadu")
        )
        val result = LocationFilter.filterWorkers(workers, "Random Town")
        assertEquals(1, result.size)
        assertEquals("w1", result.first().item.id)
    }

    @Test
    fun resultsAreSortedByDistance() {
        val selected = "Chennai"
        val workers = listOf(
            worker("w1", "Velachery, Chennai"),   // ~10 km
            worker("w2", "Adyar, Chennai")         // ~7 km
        )
        val result = LocationFilter.filterWorkers(workers, selected)
        assertEquals(2, result.size)
        assertTrue(result.first().distanceKm <= result.last().distanceKm)
    }

    @Test
    fun differentLocalitiesGetRealNonZeroDistance() {
        val workers = listOf(worker("w1", "Adyar, Chennai"))
        val result = LocationFilter.filterWorkers(workers, "Anna Nagar, Chennai")
        assertEquals(1, result.size)
        assertTrue("Adyar vs Anna Nagar should be several km", result.first().distanceKm > 1.0)
    }

    @Test
    fun agencyWithinRadiusIsKept() {
        val agencies = listOf(
            agency("a1", "Adyar, Chennai"),
            agency("a2", "Indiranagar, Bangalore")
        )
        val result = LocationFilter.filterAgencies(agencies, "Chennai")
        assertEquals(1, result.size)
        assertEquals("a1", result.first().item.id)
    }

    @Test
    fun agencyServiceLocationCountsForRadius() {
        val agencies = listOf(
            agency("a1", "Somewhere Else", "Velachery, Chennai")
        )
        val result = LocationFilter.filterAgencies(agencies, "Chennai")
        assertEquals(1, result.size)
    }

    @Test
    fun boundary60kmInclusive() {
        // 60 km north of Chennai
        val chennai = LocationDirectory.Place("Chennai", "TN", 13.0827, 80.2707)
        val at60km = LocationDirectory.Place("Edge", "TN", 13.0827 + 60.0 / 111.0, 80.2707)
        val beyond = LocationDirectory.Place("Beyond", "TN", 13.0827 + 70.0 / 111.0, 80.2707)

        assertTrue(LocationDirectory.haversineKm(chennai, at60km) <= LocationDirectory.SERVICE_RADIUS_KM + 1.0)
        assertTrue(LocationDirectory.haversineKm(chennai, beyond) > LocationDirectory.SERVICE_RADIUS_KM)
    }
}
