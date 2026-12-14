package com.balaadithya123.app1.data.remote

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.seed.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

/**
 * PostgREST row fetchers & JSON record mappers used by [SupabaseRepository].
 */
internal class SupabaseRecordClient(
    private val httpClient: OkHttpClient,
    private val supabaseUrl: String,
    private val publishableKey: String,
    private val json: Json
) {
    fun fetchWorkerRow(accessToken: String, workerId: String, phone: String): Worker? {
        val filter = when {
            workerId.isNotBlank() -> "id=eq.${URLEncoder.encode(workerId, "UTF-8")}"
            phone.isNotBlank() -> "phone=eq.${URLEncoder.encode(phone.filter { it.isDigit() }.takeLast(10), "UTF-8")}"
            else -> return null
        }
        val (code, raw) = get("$supabaseUrl/rest/v1/workers?$filter&limit=1", accessToken)
        if (code !in 200..299 || raw.isBlank()) return null
        val arr = runCatching { json.parseToJsonElement(raw) as? JsonArray }.getOrNull() ?: return null
        val obj = arr.firstOrNull() as? JsonObject ?: return null
        return parseWorkerRecord(obj)
    }

    fun fetchAgencyRow(accessToken: String, userId: String, agencyId: String): Agency? {
        val filter = when {
            userId.isNotBlank() -> "user_id=eq.${URLEncoder.encode(userId, "UTF-8")}"
            agencyId.isNotBlank() -> "id=eq.${URLEncoder.encode(agencyId, "UTF-8")}"
            else -> return null
        }
        val (code, raw) = get("$supabaseUrl/rest/v1/agencies?$filter&limit=1", accessToken)
        if (code !in 200..299 || raw.isBlank()) return null
        val arr = runCatching { json.parseToJsonElement(raw) as? JsonArray }.getOrNull() ?: return null
        val obj = arr.firstOrNull() as? JsonObject ?: return null
        return parseAgencyRecord(obj)
    }

    fun fetchCustomerMetadata(session: AuthSession): AuthSession? {
        val (code, raw) = get("$supabaseUrl/auth/v1/user", session.accessToken)
        if (code !in 200..299 || raw.isBlank()) return null
        val user = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return null
        val meta = user["user_metadata"] as? JsonObject ?: return null
        return session.copy(
            name = meta["name"]?.jsonPrimitive?.contentOrNull ?: session.name,
            phone = meta["phone"]?.jsonPrimitive?.contentOrNull ?: session.phone,
            location = meta["location"]?.jsonPrimitive?.contentOrNull ?: session.location
        )
    }

    fun parseWorkerRecord(obj: JsonObject): Worker? {
        val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return null
        val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: return null
        val exp = obj["experience"]?.jsonPrimitive?.intOrNull
            ?: obj["experience"]?.jsonPrimitive?.contentOrNull?.filter { it.isDigit() }?.toIntOrNull()
            ?: 3
        val services = (obj["services"] as? JsonArray)
            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
            ?.takeIf { it.isNotEmpty() }
            ?: obj["services"]?.jsonPrimitive?.contentOrNull
                ?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }
            ?: listOf("General Service")

        return Worker(
            id = id,
            name = name,
            category = obj["category"]?.jsonPrimitive?.contentOrNull ?: "Electrician",
            locality = obj["locality"]?.jsonPrimitive?.contentOrNull ?: "Chennai",
            experienceYears = exp,
            rating = 4.8,
            reviewsCount = 12,
            verified = obj["phone_verified"]?.jsonPrimitive?.booleanOrNull ?: false,
            availableToday = obj["available_today"]?.jsonPrimitive?.booleanOrNull ?: true,
            urgentToday = obj["urgent_today"]?.jsonPrimitive?.booleanOrNull ?: false,
            awayUntil = obj["away_until"]?.jsonPrimitive?.contentOrNull,
            phone = obj["phone"]?.jsonPrimitive?.contentOrNull ?: id,
            dailyRate = 800,
            about = obj["about"]?.jsonPrimitive?.contentOrNull ?: "",
            services = services
        )
    }

    fun parseAgencyRecord(obj: JsonObject): Agency? {
        val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return null
        val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: return null
        val locations = (obj["service_locations"] as? JsonArray)
            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
            ?: obj["location"]?.jsonPrimitive?.contentOrNull?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }
            ?: emptyList()
        val categories = (obj["categories"] as? JsonArray)
            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf("Electrician")

        return Agency(
            id = id,
            name = name,
            contactPersonName = obj["contact_person_name"]?.jsonPrimitive?.contentOrNull ?: name,
            phone = obj["phone"]?.jsonPrimitive?.contentOrNull ?: "",
            email = obj["email"]?.jsonPrimitive?.contentOrNull ?: "",
            location = obj["location"]?.jsonPrimitive?.contentOrNull?.ifBlank { locations.joinToString(", ") }
                ?: locations.joinToString(", ").ifBlank { "Chennai" },
            categories = categories,
            serviceLocations = locations,
            teamSizeBand = obj["team_size_band"]?.jsonPrimitive?.contentOrNull ?: "2-5",
            verified = obj["verified"]?.jsonPrimitive?.booleanOrNull ?: false,
            description = obj["description"]?.jsonPrimitive?.contentOrNull?.ifBlank { "Verified service crew on Builderco." }
                ?: "Verified service crew on Builderco.",
            agencyCode = obj["agency_code"]?.jsonPrimitive?.contentOrNull ?: "AGN-0000",
            businessRegistrationNumber = obj["business_registration_number"]?.jsonPrimitive?.contentOrNull ?: "",
            logoUrl = obj["logo_url"]?.jsonPrimitive?.contentOrNull ?: ""
        )
    }

    private fun get(url: String, accessToken: String): Pair<Int, String> = runCatching {
        val request = Request.Builder()
            .url(url)
            .get()
            .addHeader("apikey", publishableKey)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("Accept", "application/json")
            .build()
        httpClient.newCall(request).execute().use { resp ->
            resp.code to resp.body?.string().orEmpty()
        }
    }.getOrElse { -1 to (it.message ?: "") }
}
