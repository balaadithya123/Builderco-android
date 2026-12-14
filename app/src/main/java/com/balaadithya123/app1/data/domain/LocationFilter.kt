package com.balaadithya123.app1.data.domain

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.data.domain.LocationDirectory.Place

/**
 * Hard radius filter for the 60 km service area. Pure and unit-testable.
 *
 * Returns items inside [LocationDirectory.SERVICE_RADIUS_KM] of the selected
 * place, sorted by distance, each carrying its computed `distanceKm`.
 *
 * When the selected place isn't in the directory (new/typed locality), fall
 * back to a locality token match so the app never shows an empty list just
 * because coordinates are missing.
 */
object LocationFilter {

    val SERVICE_RADIUS_KM: Double = LocationDirectory.SERVICE_RADIUS_KM

    data class RangedItem<T>(val item: T, val distanceKm: Double)

    private fun placeOfWorker(w: Worker): Place? = LocationDirectory.resolve(w.locality)

    private fun placeOfAgency(a: Agency): Place? =
        LocationDirectory.resolve(a.location) ?: a.serviceLocations
            .mapNotNull { LocationDirectory.resolve(it) }
            .firstOrNull()

    private fun tokenOf(location: String): String =
        // First comma-segment, then first whitespace token: "T. Nagar, Chennai" -> "t.",
        // "Random Town" -> "random". Used for the unknown-place fallback match.
        location.split(",").firstOrNull()?.trim()?.lowercase()?.let {
            it.split(" ").firstOrNull() ?: it
        } ?: ""

    /**
     * Workers within radius of `selectedLocation`, sorted by distance.
     * Each worker is returned with its real [Worker.distanceKm] set.
     */
    fun filterWorkers(workers: List<Worker>, selectedLocation: String): List<RangedItem<Worker>> {
        val selectedPlace = LocationDirectory.resolve(selectedLocation)
        val token = tokenOf(selectedLocation)

        val result = mutableListOf<RangedItem<Worker>>()
        for (w in workers) {
            val place = placeOfWorker(w)
            val inRange = if (place != null && selectedPlace != null) {
                LocationDirectory.haversineKm(selectedPlace, place) <= SERVICE_RADIUS_KM
            } else {
                // Unknown selected place: fall back to locality token match.
                token.isNotEmpty() && w.locality.lowercase().contains(token)
            }
            if (inRange) {
                val distance = distanceFor(w, selectedLocation)
                result.add(RangedItem(w.copy(distanceKm = distance), distance))
            }
        }
        return result.sortedBy { it.distanceKm }
    }

    /**
     * Distance from the selected location to a worker. Uses locality
     * coordinates when known, then the worker's seeded distance as a fallback.
     */
    fun distanceFor(worker: Worker, selectedLocation: String): Double {
        val selectedCoords = LocationDirectory.coordinatesOf(selectedLocation)
        val workerCoords = LocationDirectory.coordinatesOf(worker.locality)
        return if (selectedCoords != null && workerCoords != null) {
            LocationDirectory.haversineKm(selectedCoords, workerCoords)
        } else {
            worker.distanceKm
        }
    }

    /**
     * Agencies within radius of `selectedLocation`, sorted by distance.
     * Agency location is resolved from [Agency.location], then its
     * [Agency.serviceLocations].
     */
    fun filterAgencies(agencies: List<Agency>, selectedLocation: String): List<RangedItem<Agency>> {
        val selectedPlace = LocationDirectory.resolve(selectedLocation)
        val selectedCoords = LocationDirectory.coordinatesOf(selectedLocation)
        val token = tokenOf(selectedLocation)

        val result = mutableListOf<RangedItem<Agency>>()
        for (a in agencies) {
            val place = placeOfAgency(a)
            val inRange = if (place != null && selectedPlace != null) {
                LocationDirectory.haversineKm(selectedPlace, place) <= SERVICE_RADIUS_KM
            } else {
                token.isNotEmpty() &&
                    (a.location.lowercase().contains(token) ||
                        a.serviceLocations.any { it.lowercase().contains(token) })
            }
            if (inRange) {
                val agencyLabel = a.location.ifBlank { a.serviceLocations.firstOrNull().orEmpty() }
                val agencyCoords = LocationDirectory.coordinatesOf(agencyLabel)
                val distance = if (selectedCoords != null && agencyCoords != null) {
                    LocationDirectory.haversineKm(selectedCoords, agencyCoords)
                } else {
                    0.0
                }
                result.add(RangedItem(a, distance))
            }
        }
        return result.sortedBy { it.distanceKm }
    }
}
