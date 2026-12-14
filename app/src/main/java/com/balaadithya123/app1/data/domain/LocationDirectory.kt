package com.balaadithya123.app1.data.domain

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.seed.*
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Curated offline place directory used for the location typeahead and the
 * 60 km service-radius filter. No network, no API key, fully testable.
 *
 * Every locality in [SeedDirectory.popularLocalities] (plus the user-named
 * cities/towns) is mapped to its city centre coordinates so a radius check
 * still works even when only the city name is typed.
 */
object LocationDirectory {

    /** Agreed service radius in kilometres. */
    const val SERVICE_RADIUS_KM = 60.0

    data class Place(
        val name: String,        // e.g. "Chennai", "Coimbatore"
        val region: String,      // e.g. "Tamil Nadu", "Karnataka"
        val lat: Double,
        val lng: Double
    )

    private val allPlaces = listOf(
        // Tamil Nadu
        Place("Chennai", "Tamil Nadu", 13.0827, 80.2707),
        Place("Coimbatore", "Tamil Nadu", 11.0168, 76.9558),
        Place("Cuddalore", "Tamil Nadu", 11.7464, 79.7735),
        Place("Chidambaram", "Tamil Nadu", 11.3991, 79.6919),
        Place("Madurai", "Tamil Nadu", 9.9252, 78.1198),
        Place("Tiruchirappalli", "Tamil Nadu", 10.7905, 78.7047),
        Place("Salem", "Tamil Nadu", 11.6643, 78.1460),
        Place("Erode", "Tamil Nadu", 11.3410, 77.7172),
        Place("Vellore", "Tamil Nadu", 12.9165, 79.1325),
        Place("Kanchipuram", "Tamil Nadu", 12.8342, 79.7036),
        Place("Puducherry", "Puducherry", 11.9416, 79.8083),
        Place("Thanjavur", "Tamil Nadu", 10.7870, 79.1378),
        Place("Tirunelveli", "Tamil Nadu", 8.7139, 77.7567),
        Place("Kanyakumari", "Tamil Nadu", 8.0883, 77.5385),
        // Karnataka
        Place("Bangalore", "Karnataka", 12.9716, 77.5946),
        Place("Mysore", "Karnataka", 12.2958, 76.6394),
        Place("Mangalore", "Karnataka", 12.9141, 74.8560),

        // Chennai localities (region = parent city) so typeahead + distance are precise.
        Place("Adyar", "Chennai", 13.0067, 80.2570),
        Place("Anna Nagar", "Chennai", 13.0850, 80.2101),
        Place("T. Nagar", "Chennai", 13.0418, 80.2341),
        Place("Velachery", "Chennai", 12.9791, 80.2210),
        Place("Vadapalani", "Chennai", 13.0503, 80.2121),
        Place("Mylapore", "Chennai", 13.0339, 80.2699),

        // Bangalore localities.
        Place("Indiranagar", "Bangalore", 12.9719, 77.6412),
        Place("Koramangala", "Bangalore", 12.9352, 77.6245),
        Place("HSR Layout", "Bangalore", 12.9116, 77.6389),
        Place("Whitefield", "Bangalore", 12.9698, 77.7500),
        Place("Jayanagar", "Bangalore", 12.9250, 77.5938)
    )

    /** Locality -> city resolution so "T. Nagar, Chennai" resolves to Chennai coords. */
    private val localityToCity = mapOf(
        "Adyar" to "Chennai",
        "T. Nagar" to "Chennai",
        "Velachery" to "Chennai",
        "Anna Nagar" to "Chennai",
        "Mylapore" to "Chennai",
        "Indiranagar" to "Bangalore",
        "Koramangala" to "Bangalore",
        "HSR Layout" to "Bangalore",
        "Whitefield" to "Bangalore",
        "Jayanagar" to "Bangalore"
    )

    private val placeByName: Map<String, Place> =
        allPlaces.associateBy { it.name.lowercase() }

    /**
     * Typeahead suggestions. Only places whose name/region *starts with* the
     * typed letters are returned, so typing "v" never suggests Thanjavur or
     * Tirunelveli just because they contain a "v". Case & space-insensitive,
     * deduped, capped at 8 results.
     */
    fun search(query: String): List<Place> {
        val q = query.trim().lowercase().replace(" ", "")
        if (q.isEmpty()) return emptyList()

        return allPlaces
            .filter { it.normalizedKey().startsWith(q) }
            .distinctBy { it.name.lowercase() }
            .take(8)
    }

    /** Resolve a free-text label like "T. Nagar, Chennai" or "Coimbatore" to a Place. */
    fun resolve(label: String): Place? {
        val trimmed = label.trim()
        if (trimmed.isEmpty()) return null

        val parts = trimmed.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return null

        // Prefer the city part (last token) for "Locality, City" inputs.
        val cityPart = parts.last()
        placeByName[cityPart.lowercase()]?.let { return it }

        // Fall back: match the first token as a locality alias.
        localityToCity[parts.first().lowercase()]?.let { city ->
            return placeByName[city.lowercase()]
        }

        // Last resort: direct place name match.
        return placeByName[parts.first().lowercase()]
    }

    private fun Place.normalizedKey(): String =
        (name + " " + region).lowercase().replace(" ", "")

    /**
     * Best coordinates for a free-text label. Prefers a known locality token
     * ("T. Nagar", "Adyar", "Velachery") over the parent city so that two
     * listings in the same city don't all collapse to a 0.0 km distance.
     */
    fun coordinatesOf(label: String): Place? {
        val parts = label.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return null
        for (part in parts) {
            placeByName[part.lowercase()]?.let { return it }
        }
        return resolve(label)
    }

    /** Human-readable distance: never prints "0.0 km". */
    fun formatDistance(km: Double): String = when {
        km.isNaN() || km <= 0.0 -> "Nearby"
        km < 1.0 -> "<1 km"
        else -> String.format(java.util.Locale.US, "%.1f km", km)
    }

    /**
     * Great-circle distance between two places (haversine), kilometres.
     */
    fun haversineKm(a: Place, b: Place): Double {
        val lat1 = Math.toRadians(a.lat)
        val lat2 = Math.toRadians(b.lat)
        val deltaLat = Math.toRadians(b.lat - a.lat)
        val deltaLng = Math.toRadians(b.lng - a.lng)

        val h = sin(deltaLat / 2) * sin(deltaLat / 2) +
            cos(lat1) * cos(lat2) * sin(deltaLng / 2) * sin(deltaLng / 2)
        return 2 * 6371.0 * asin(sqrt(h.coerceIn(0.0, 1.0)))
    }
}
