package com.balaadithya123.app1.data.domain

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.seed.*
import org.junit.Test
import org.junit.Assert.*

class LocationDirectoryTest {

    @Test
    fun searchPrefixCReturnsChennaiFirst() {
        val results = LocationDirectory.search("c")
        assertTrue("Should start with Chennai", results.first().name == "Chennai")
        val names = results.map { it.name }
        assertTrue("Coimbatore should be suggested for 'c'", names.contains("Coimbatore"))
        assertTrue("Cuddalore should be suggested for 'c'", names.contains("Cuddalore"))
        assertTrue("Chidambaram should be suggested for 'c'", names.contains("Chidambaram"))
        assertTrue("Result count should be capped", results.size <= 8)
    }

    @Test
    fun searchIsCaseAndSpaceInsensitive() {
        assertEquals(LocationDirectory.search(" C H E N N AI ").size, LocationDirectory.search("chennai").size)
    }

    @Test
    fun searchVReturnsOnlyPlacesStartingWithV() {
        val names = LocationDirectory.search("v").map { it.name }
        assertTrue("Vellore should be suggested for 'v'", names.contains("Vellore"))
        assertFalse("Thanjavur must not match a mid-word 'v'", names.contains("Thanjavur"))
        assertFalse("Tirunelveli must not match a mid-word 'v'", names.contains("Tirunelveli"))
    }

    @Test
    fun searchIncludesLocalitiesForPrefix() {
        val names = LocationDirectory.search("vel").map { it.name }
        assertTrue("Velachery should be suggested", names.contains("Velachery"))
        assertTrue("Vellore should be suggested", names.contains("Vellore"))
    }

    @Test
    fun searchEmptyReturnsNothing() {
        assertTrue(LocationDirectory.search("").isEmpty())
        assertTrue(LocationDirectory.search("   ").isEmpty())
    }

    @Test
    fun resolveFullLabelWithLocality() {
        val chennai = LocationDirectory.resolve("T. Nagar, Chennai")
        assertNotNull(chennai)
        assertEquals("Chennai", chennai?.name)
    }

    @Test
    fun resolveCityOnly() {
        assertEquals("Coimbatore", LocationDirectory.resolve("Coimbatore")?.name)
    }

    @Test
    fun resolveUnknownReturnsNull() {
        assertNull(LocationDirectory.resolve("Nowhere Ville Xyz"))
    }

    @Test
    fun haversineSamePlaceIsZero() {
        val chennai = LocationDirectory.resolve("Chennai")!!
        assertEquals(0.0, LocationDirectory.haversineKm(chennai, chennai), 0.01)
    }

    @Test
    fun haversineChennaiToCuddaloreIsOver60km() {
        val chennai = LocationDirectory.resolve("Chennai")!!
        val cuddalore = LocationDirectory.resolve("Cuddalore")!!
        val d = LocationDirectory.haversineKm(chennai, cuddalore)
        assertTrue("Chennai to Cuddalore should be well beyond 60 km, was $d km", d > 60.0)
    }

    @Test
    fun coordinatesOfPrefersLocalityOverCity() {
        assertEquals("T. Nagar", LocationDirectory.coordinatesOf("T. Nagar, Chennai")?.name)
        assertEquals("Adyar", LocationDirectory.coordinatesOf("Adyar, Chennai")?.name)
        assertEquals("Chennai", LocationDirectory.coordinatesOf("Chennai")?.name)
    }

    @Test
    fun formatDistanceNeverShowsZero() {
        assertEquals("Nearby", LocationDirectory.formatDistance(0.0))
        assertEquals("<1 km", LocationDirectory.formatDistance(0.4))
        assertEquals("6.4 km", LocationDirectory.formatDistance(6.43))
    }
}
