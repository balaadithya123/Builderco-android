package com.balaadithya123.app1.data.remote

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.seed.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class VercelSyncResult(
    val connected: Boolean,
    val message: String,
    val workers: List<Worker>? = null,
    val agencies: List<Agency>? = null
)

data class VercelChatResult(
    val ok: Boolean,
    val text: String = "",
    val matchedWorkerIds: List<String> = emptyList()
)

/** Result of creating or claiming a supplier account on Builderco. */
data class SupplierSyncResult(
    val ok: Boolean,
    val supplierId: String = "",
    val message: String = ""
)

/** Result of loading the signed-in supplier's workspace. */
data class SupplierDashboardResult(
    val ok: Boolean,
    val supplier: Supplier? = null,
    val message: String = ""
)

/** Result of reading or writing the shared account profile. */
data class ProfileResult(
    val ok: Boolean,
    val profile: UserProfile? = null,
    val message: String = ""
)

/**
 * Live HTTP client connecting the native Android UI to https://builderco.vercel.app.
 * All Supabase credentials, service-role keys, and AI secrets stay exclusively on Vercel.
 */
object VercelApiClient {
    private val json = Json {
        ignoreUnknownKeys = false
        isLenient = false
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val httpClient = HttpClientProvider.client

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isBlank()) return ""
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    suspend fun syncDirectory(baseUrlRaw: String): VercelSyncResult = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank()) {
            return@withContext VercelSyncResult(false, "Vercel base URL is empty")
        }

        val workersResp = getJson("$baseUrl/api/workers")
        val agenciesResp = getJson("$baseUrl/api/agencies")

        val liveWorkers = if (workersResp.first in 200..299 && workersResp.second.isNotBlank()) {
            parseWorkersJson(workersResp.second)
        } else null

        val liveAgencies = if (agenciesResp.first in 200..299 && agenciesResp.second.isNotBlank()) {
            parseAgenciesJson(agenciesResp.second)
        } else null

        if (liveWorkers != null || liveAgencies != null) {
            return@withContext VercelSyncResult(
                connected = true,
                message = "Synced live data from $baseUrl",
                workers = liveWorkers,
                agencies = liveAgencies
            )
        }

        val pingResp = getJson("$baseUrl/api/ping")
        if (pingResp.first in 200..299) {
            return@withContext VercelSyncResult(true, "Connected to $baseUrl")
        }

        val code = if (workersResp.first > 0) "HTTP ${workersResp.first}" else "Network unreachable"
        VercelSyncResult(false, "Could not reach Vercel API ($code)")
    }

    suspend fun postCallback(baseUrlRaw: String, cb: CallbackRequest): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank()) return@withContext false
        val body = buildJsonObject {
            put("workerId", cb.workerId)
            put("workerName", cb.workerName)
            put("clientName", cb.clientName)
            put("clientPhone", cb.clientPhone)
            put("serviceNeeded", cb.serviceNeeded)
            put("preferredTime", cb.preferredTime)
            put("notes", cb.notes)
        }.toString()
        postJson("$baseUrl/api/callback-requests", body).first in 200..299
    }

    suspend fun postChatMessage(baseUrlRaw: String, message: String, location: String): VercelChatResult = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank()) return@withContext VercelChatResult(false)
        val body = buildJsonObject {
            put(
                "messages",
                kotlinx.serialization.json.buildJsonArray {
                    add(
                        buildJsonObject {
                            put("role", "user")
                            put("content", message)
                        }
                    )
                }
            )
            put("location", location)
        }.toString()
        val (code, raw) = postJson("$baseUrl/api/chat", body)
        if (code in 200..299 && raw.isNotBlank()) {
            val parsed = runCatching {
                val obj = json.parseToJsonElement(raw).jsonObject
                val reply = obj["text"]?.jsonPrimitive?.contentOrNull
                    ?: obj["reply"]?.jsonPrimitive?.contentOrNull
                    ?: obj["message"]?.jsonPrimitive?.contentOrNull
                    ?: obj["response"]?.jsonPrimitive?.contentOrNull
                    ?: obj["answer"]?.jsonPrimitive?.contentOrNull
                    ?: ""
                val matchedIds = (obj["matchedWorkers"] as? JsonArray)?.mapNotNull { el ->
                    (el as? JsonObject)?.get("id")?.jsonPrimitive?.contentOrNull
                }.orEmpty()
                reply to matchedIds
            }.getOrNull()
            if (parsed != null && parsed.first.isNotBlank()) {
                return@withContext VercelChatResult(true, parsed.first, parsed.second)
            }
        }
        VercelChatResult(false)
    }

    data class WorkerDashboardFetchResult(
        val ok: Boolean,
        val stats: WorkerStats? = null,
        val callbacks: List<CallbackRequest> = emptyList(),
        val affiliation: WorkerAffiliation? = null,
        val projects: List<AgencyProject> = emptyList(),
        val portfolio: List<WorkerPortfolioPhoto> = emptyList(),
        val errorMessage: String? = null
    )

    data class AgencyDashboardFetchResult(
        val ok: Boolean,
        val payload: AgencyDashboardPayload = AgencyDashboardPayload(),
        val errorMessage: String? = null
    )

    suspend fun fetchWorkerDashboard(baseUrlRaw: String, accessToken: String): WorkerDashboardFetchResult =
        withContext(Dispatchers.IO) {
            val baseUrl = normalizeBaseUrl(baseUrlRaw)
            if (baseUrl.isBlank() || accessToken.isBlank()) {
                return@withContext WorkerDashboardFetchResult(ok = false, errorMessage = "Not signed in")
            }

            val ts = System.currentTimeMillis()
            val (statsCode, statsRaw) = authedRequest("GET", "$baseUrl/api/worker-stats?t=$ts", accessToken)
            val stats = if (statsCode in 200..299) parseWorkerStats(statsRaw) else null

            val (cbCode, cbRaw) = authedRequest("GET", "$baseUrl/api/callback-requests?_=$ts", accessToken)
            val callbacks = if (cbCode in 200..299) parseCallbacksJson(cbRaw) else emptyList()

            val (pfCode, pfRaw) = authedRequest("GET", "$baseUrl/api/workers/portfolio/my", accessToken)
            val portfolio = if (pfCode in 200..299) parsePortfolioPhotos(pfRaw) else emptyList()

            val workerId = stats?.workerId.orEmpty()
            val phone = stats?.phone.orEmpty()
            val affUrl = "$baseUrl/api/agencies/worker-affiliation?phone=${java.net.URLEncoder.encode(phone, "UTF-8")}&workerId=${java.net.URLEncoder.encode(workerId, "UTF-8")}"
            val (affCode, affRaw) = authedRequest("GET", affUrl, accessToken)
            val affiliation = if (affCode in 200..299) parseAffiliation(affRaw) else null

            val projUrl = "$baseUrl/api/workers/projects?workerId=${java.net.URLEncoder.encode(workerId, "UTF-8")}&phone=${java.net.URLEncoder.encode(phone, "UTF-8")}"
            val (projCode, projRaw) = authedRequest("GET", projUrl, accessToken)
            val projects = if (projCode in 200..299) parseProjectsJson(projRaw) else emptyList()

            WorkerDashboardFetchResult(
                ok = statsCode in 200..299 || cbCode in 200..299,
                stats = stats,
                callbacks = callbacks,
                affiliation = affiliation,
                projects = projects,
                portfolio = portfolio,
                errorMessage = if (statsCode == 401 || cbCode == 401) "Session expired. Please sign in again." else null
            )
        }

    suspend fun updateWorkerAvailability(
        baseUrlRaw: String,
        accessToken: String,
        availableToday: Boolean,
        urgentToday: Boolean,
        awayFrom: String? = null,
        awayUntil: String? = null
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = buildJsonObject {
            put("available_today", availableToday)
            put("urgent_today", if (availableToday) urgentToday else false)
            if (awayFrom != null) put("away_from", awayFrom) else put("away_from", kotlinx.serialization.json.JsonNull)
            if (awayUntil != null) put("away_until", awayUntil) else put("away_until", kotlinx.serialization.json.JsonNull)
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/workers/availability", accessToken, body)
        if (code in 200..299) true to "Availability updated"
        else false to parseServerMessage(raw, "Could not update availability (HTTP $code)")
    }

    suspend fun joinAgencyByCode(
        baseUrlRaw: String,
        accessToken: String,
        workerId: String,
        phone: String,
        agencyCode: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val cleanCode = agencyCode.trim()
        val body = buildJsonObject {
            put("workerId", workerId)
            put("agencyCode", cleanCode)
            put("agencyId", cleanCode)
            put("phone", phone)
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/agencies/join", accessToken, body)
        if (code in 200..299) true to "Joined agency $cleanCode"
        else false to parseServerMessage(raw, "Could not join agency (HTTP $code)")
    }

    suspend fun leaveAgency(
        baseUrlRaw: String,
        accessToken: String,
        workerId: String,
        phone: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = buildJsonObject {
            put("workerId", workerId)
            put("phone", phone)
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/agencies/leave", accessToken, body)
        if (code in 200..299) true to "Left agency"
        else false to parseServerMessage(raw, "Could not leave agency (HTTP $code)")
    }

    suspend fun updateWorkerProjectStatus(
        baseUrlRaw: String,
        accessToken: String,
        projectId: String,
        status: String
    ): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank()) return@withContext false
        val encId = java.net.URLEncoder.encode(projectId, "UTF-8")
        val body = buildJsonObject { put("status", status) }.toString()
        authedRequest("PATCH", "$baseUrl/api/workers/projects/$encId/status", accessToken, body).first in 200..299
    }

    suspend fun updateWorkerCallbackStatus(
        baseUrlRaw: String,
        accessToken: String,
        callbackId: String,
        status: String
    ): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false
        val encId = java.net.URLEncoder.encode(callbackId, "UTF-8")
        val body = buildJsonObject { put("status", status) }.toString()
        authedRequest("PATCH", "$baseUrl/api/callback-requests/$encId", accessToken, body).first in 200..299
    }

    suspend fun deleteWorkerCallback(
        baseUrlRaw: String,
        accessToken: String,
        callbackId: String
    ): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false
        val encId = java.net.URLEncoder.encode(callbackId, "UTF-8")
        authedRequest("DELETE", "$baseUrl/api/callback-requests/$encId", accessToken).first in 200..299
    }

    suspend fun fetchAgencyDashboard(baseUrlRaw: String, accessToken: String): AgencyDashboardFetchResult =
        withContext(Dispatchers.IO) {
            val baseUrl = normalizeBaseUrl(baseUrlRaw)
            if (baseUrl.isBlank() || accessToken.isBlank()) {
                return@withContext AgencyDashboardFetchResult(ok = false, errorMessage = "Not signed in")
            }

            val (code, raw) = authedRequest("GET", "$baseUrl/api/agencies/dashboard", accessToken)
            if (code !in 200..299 || raw.isBlank()) {
                return@withContext AgencyDashboardFetchResult(
                    ok = false,
                    errorMessage = parseServerMessage(raw, "Unable to load agency dashboard (HTTP $code)")
                )
            }

            val parsed = runCatching {
                val root = json.parseToJsonElement(raw).jsonObject
                val agencyObj = root["agency"] as? JsonObject
                val agency = agencyObj?.let { parseSingleAgency(it, 0) }
                val workers = (root["workers"] as? JsonArray)?.let { arr ->
                    parseWorkersArray(arr)
                }.orEmpty()
                val callbacks = (root["callbacks"] as? JsonArray)?.let { arr ->
                    parseCallbacksArray(arr)
                }.orEmpty()
                Triple(agency, workers, callbacks)
            }.getOrNull() ?: return@withContext AgencyDashboardFetchResult(
                ok = false,
                errorMessage = "Could not parse agency dashboard"
            )

            val agencyId = parsed.first?.id.orEmpty()
            val projUrl = "$baseUrl/api/agencies/projects?agencyId=${java.net.URLEncoder.encode(agencyId.ifBlank { "agency-admin" }, "UTF-8")}"
            val (projCode, projRaw) = authedRequest("GET", projUrl, accessToken)
            val projects = if (projCode in 200..299) parseProjectsJson(projRaw) else emptyList()

            AgencyDashboardFetchResult(
                ok = true,
                payload = AgencyDashboardPayload(
                    agency = parsed.first,
                    workers = parsed.second,
                    callbacks = parsed.third,
                    projects = projects
                )
            )
        }

    suspend fun createAgencyProject(
        baseUrlRaw: String,
        accessToken: String,
        agencyId: String,
        title: String,
        clientName: String,
        clientPhone: String,
        workerId: String,
        workerName: String,
        service: String,
        location: String,
        deadline: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = buildJsonObject {
            put("title", title.trim())
            put("client_name", clientName.trim())
            put("client_phone", clientPhone.trim())
            put("worker_id", workerId)
            put("worker_name", workerName)
            put("service", service.trim())
            put("location", location.trim())
            put("deadline", deadline.trim())
            put("agency_id", agencyId)
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/agencies/projects", accessToken, body)
        if (code in 200..299) true to "Project assigned to $workerName"
        else false to parseServerMessage(raw, "Could not assign project (HTTP $code)")
    }

    suspend fun deleteAgencyProject(baseUrlRaw: String, accessToken: String, projectId: String): Boolean =
        withContext(Dispatchers.IO) {
            val baseUrl = normalizeBaseUrl(baseUrlRaw)
            if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false
            val enc = java.net.URLEncoder.encode(projectId, "UTF-8")
            authedRequest("DELETE", "$baseUrl/api/agencies/projects/$enc", accessToken).first in 200..299
        }

    suspend fun removeWorkerFromAgency(
        baseUrlRaw: String,
        accessToken: String,
        workerId: String,
        phone: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = buildJsonObject {
            put("workerId", workerId)
            put("phone", phone)
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/agencies/remove-worker", accessToken, body)
        if (code in 200..299) true to "Worker removed from roster"
        else false to parseServerMessage(raw, "Could not remove worker (HTTP $code)")
    }

    suspend fun updateAgencyCallbackStatus(
        baseUrlRaw: String,
        accessToken: String,
        callbackId: String,
        status: String
    ): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false
        val enc = java.net.URLEncoder.encode(callbackId, "UTF-8")
        val body = buildJsonObject { put("status", status) }.toString()
        authedRequest("PATCH", "$baseUrl/api/agencies/callbacks/$enc/status", accessToken, body).first in 200..299
    }

    suspend fun registerWorkerOnVercel(
        baseUrlRaw: String,
        accessToken: String,
        fullName: String,
        phone: String,
        category: String,
        location: String,
        experience: Int,
        services: String = "General Service",
        about: String = "",
        email: String = "",
        addressLine1: String = "",
        addressLine2: String = "",
        city: String = "",
        state: String = "",
        postalPincode: String = ""
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val cleanCategory = category.trim()
        val cleanLocation = location.trim()
        val cleanServices = services.trim().ifBlank { "General Service" }
        val cleanAbout = about.trim().ifBlank { "Verified $cleanCategory serving $cleanLocation." }
        val body = buildJsonObject {
            put("fullName", fullName.trim())
            put("phone", phone.trim())
            put("category", cleanCategory)
            put("location", cleanLocation)
            put("experience", experience.toString())
            put("services", cleanServices)
            put("about", cleanAbout)
            if (email.isNotBlank()) put("email", email.trim())
            if (addressLine1.isNotBlank()) put("addressLine1", addressLine1.trim())
            if (addressLine2.isNotBlank()) put("addressLine2", addressLine2.trim())
            if (city.isNotBlank()) put("city", city.trim())
            if (state.isNotBlank()) put("state", state.trim())
            if (postalPincode.isNotBlank()) put("postalPincode", postalPincode.trim())
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/workers/register", accessToken, body)
        if (code in 200..299) true to "Worker profile saved to Builderco"
        else false to parseServerMessage(raw, "Profile sync failed (HTTP $code)")
    }

    suspend fun registerAgencyOnVercel(
        baseUrlRaw: String,
        accessToken: String,
        name: String,
        contactPersonName: String,
        phone: String,
        email: String,
        categories: List<String>,
        serviceLocations: List<String>,
        teamSizeBand: String,
        description: String,
        addressLine1: String = "",
        addressLine2: String = "",
        city: String = "",
        state: String = "",
        postalPincode: String = ""
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = buildJsonObject {
            put("name", name.trim())
            put("contactPersonName", contactPersonName.trim())
            put("phone", phone.trim())
            put("email", email.trim())
            put("categories", kotlinx.serialization.json.buildJsonArray {
                categories.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) }
            })
            put("serviceLocations", kotlinx.serialization.json.buildJsonArray {
                serviceLocations.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) }
            })
            put("teamSizeBand", teamSizeBand)
            put("description", description.trim())
            if (addressLine1.isNotBlank()) put("addressLine1", addressLine1.trim())
            if (addressLine2.isNotBlank()) put("addressLine2", addressLine2.trim())
            if (city.isNotBlank()) put("city", city.trim())
            if (state.isNotBlank()) put("state", state.trim())
            if (postalPincode.isNotBlank()) put("postalPincode", postalPincode.trim())
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/agencies/register", accessToken, body)
        if (code in 200..299) true to "Agency registered on Builderco"
        else false to parseServerMessage(raw, "Agency registration failed (HTTP $code)")
    }

    /**
     * Creates or updates the signed-in supplier's depot row, contact and product
     * list. The endpoint requires a confirmed email, so call it with the token
     * returned by Supabase only after sign-up or sign-in succeeds.
     */
    suspend fun registerSupplierOnVercel(
        baseUrlRaw: String,
        accessToken: String,
        name: String,
        category: String,
        description: String,
        addressLine1: String,
        addressLine2: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String,
        servicePincodes: List<String>,
        deliveryRadiusKm: Int,
        contactName: String,
        whatsapp: String,
        products: List<SupplierProduct>
    ): SupplierSyncResult = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) {
            return@withContext SupplierSyncResult(false, message = "Not signed in")
        }
        val body = buildJsonObject {
            supplierBody(
                name = name,
                category = category,
                description = description,
                addressLine1 = addressLine1,
                addressLine2 = addressLine2,
                area = area,
                city = city,
                state = state,
                postalPincode = postalPincode,
                servicePincodes = servicePincodes,
                deliveryRadiusKm = deliveryRadiusKm,
                contactName = contactName,
                whatsapp = whatsapp
            ).forEach { (key, value) -> put(key, value) }
            put("products", kotlinx.serialization.json.buildJsonArray {
                products.forEach { product ->
                    add(buildJsonObject {
                        put("name", product.name)
                        put("unit", product.unit)
                        product.indicativePrice?.let { put("indicativePrice", it) }
                    })
                }
            })
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/suppliers/register", accessToken, body)
        if (code in 200..299) {
            val supplierId = runCatching {
                json.parseToJsonElement(raw).jsonObject["supplierId"]?.jsonPrimitive?.contentOrNull
            }.getOrNull().orEmpty()
            SupplierSyncResult(true, supplierId = supplierId, message = "Supplier account created")
        } else {
            SupplierSyncResult(
                false,
                message = parseServerMessage(raw, "Supplier registration failed (HTTP $code)")
            )
        }
    }

    /** Loads the depot, products and quotes for the signed-in supplier. */
    suspend fun fetchSupplierDashboard(
        baseUrlRaw: String,
        accessToken: String
    ): SupplierDashboardResult = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) {
            return@withContext SupplierDashboardResult(false, message = "Not signed in")
        }
        val (code, raw) = authedRequest("GET", "$baseUrl/api/supplier/dashboard", accessToken)
        if (code !in 200..299) {
            return@withContext SupplierDashboardResult(
                false,
                message = parseServerMessage(raw, "Supplier dashboard failed (HTTP $code)")
            )
        }
        val supplier = runCatching {
            val root = json.parseToJsonElement(raw).jsonObject
            parseSupplier(root["supplier"]?.jsonObject ?: root)
        }.getOrNull()
        SupplierDashboardResult(
            ok = supplier != null,
            supplier = supplier,
            message = if (supplier == null) "Unexpected dashboard payload" else ""
        )
    }

    suspend fun saveSupplierProfileOnVercel(
        baseUrlRaw: String,
        accessToken: String,
        name: String,
        category: String,
        description: String,
        addressLine1: String,
        addressLine2: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String,
        servicePincodes: List<String>,
        deliveryRadiusKm: Int,
        contactName: String,
        whatsapp: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = supplierBody(
            name, category, description, addressLine1, addressLine2, area, city, state,
            postalPincode, servicePincodes, deliveryRadiusKm, contactName, whatsapp
        ).toString()
        val (code, raw) = authedRequest("PUT", "$baseUrl/api/supplier/profile", accessToken, body)
        if (code in 200..299) true to "Supplier profile saved"
        else false to parseServerMessage(raw, "Profile sync failed (HTTP $code)")
    }

    suspend fun saveSupplierProductOnVercel(
        baseUrlRaw: String,
        accessToken: String,
        productId: String?,
        name: String,
        unit: String,
        price: Int?
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = buildJsonObject {
            put("name", name.trim())
            put("unit", unit.trim())
            price?.let { put("indicativePrice", it) }
        }.toString()
        val url = if (productId.isNullOrBlank()) {
            "$baseUrl/api/supplier/products"
        } else {
            "$baseUrl/api/supplier/products/${java.net.URLEncoder.encode(productId, "UTF-8")}"
        }
        val (code, raw) = authedRequest(
            if (productId.isNullOrBlank()) "POST" else "PATCH",
            url,
            accessToken,
            body
        )
        if (code in 200..299) true to "Catalogue synced"
        else false to parseServerMessage(raw, "Catalogue sync failed (HTTP $code)")
    }

    suspend fun deleteSupplierProductOnVercel(
        baseUrlRaw: String,
        accessToken: String,
        productId: String
    ): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false
        val enc = java.net.URLEncoder.encode(productId, "UTF-8")
        authedRequest("DELETE", "$baseUrl/api/supplier/products/$enc", accessToken).first in 200..299
    }

    /** Reads the shared account row (`public.user_profiles`) for the signed-in user. */
    suspend fun fetchProfile(baseUrlRaw: String, accessToken: String): ProfileResult =
        withContext(Dispatchers.IO) {
            val baseUrl = normalizeBaseUrl(baseUrlRaw)
            if (baseUrl.isBlank() || accessToken.isBlank()) {
                return@withContext ProfileResult(false, message = "Not signed in")
            }
            val (code, raw) = authedRequest("GET", "$baseUrl/api/profile", accessToken)
            if (code !in 200..299) {
                return@withContext ProfileResult(
                    false,
                    message = parseServerMessage(raw, "Profile load failed (HTTP $code)")
                )
            }
            val profile = runCatching {
                val root = json.parseToJsonElement(raw).jsonObject
                parseProfile(root["profile"]?.jsonObject ?: root)
            }.getOrNull()
            ProfileResult(
                ok = profile != null,
                profile = profile,
                message = if (profile == null) "Unexpected profile payload" else ""
            )
        }

    /** Writes the account row; the server rejects a malformed phone, PIN or address. */
    suspend fun saveProfile(
        baseUrlRaw: String,
        accessToken: String,
        profile: UserProfile
    ): ProfileResult = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) {
            return@withContext ProfileResult(false, message = "Not signed in")
        }
        val body = buildJsonObject {
            put("fullName", profile.fullName.trim())
            put("phone", profile.phone.trim())
            put("contactEmail", profile.contactEmail.trim())
            put("addressLine1", profile.addressLine1.trim())
            put("addressLine2", profile.addressLine2.trim())
            put("area", profile.area.trim())
            put("city", profile.city.trim())
            put("state", profile.state.trim())
            put("postalPincode", profile.postalPincode.trim())
        }.toString()
        val (code, raw) = authedRequest("PUT", "$baseUrl/api/profile", accessToken, body)
        if (code !in 200..299) {
            return@withContext ProfileResult(
                false,
                profile = profile,
                message = parseServerMessage(raw, "Profile save failed (HTTP $code)")
            )
        }
        val saved = runCatching {
            val root = json.parseToJsonElement(raw).jsonObject
            parseProfile(root["profile"]?.jsonObject ?: root)
        }.getOrNull() ?: profile
        ProfileResult(true, profile = saved, message = "Profile saved")
    }

    /** Asks the server to tick phone verification after a real OTP check. */
    suspend fun markPhoneVerified(
        baseUrlRaw: String,
        accessToken: String,
        phone: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = buildJsonObject { put("phone", phone.trim()) }.toString()
        val (code, raw) = authedRequest(
            "POST",
            "$baseUrl/api/profile/phone-verified",
            accessToken,
            body
        )
        if (code in 200..299) true to "Phone verified"
        else false to parseServerMessage(raw, "Phone verification failed (HTTP $code)")
    }

    private fun parseProfile(obj: JsonObject): UserProfile {
        fun text(vararg keys: String): String {
            keys.forEach { key ->
                obj[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }?.let { return it }
            }
            return ""
        }
        return UserProfile(
            userId = text("id", "userId", "user_id"),
            fullName = text("fullName", "full_name", "name"),
            phone = text("phone"),
            contactEmail = text("contactEmail", "contact_email", "email"),
            addressLine1 = text("addressLine1", "address_line1"),
            addressLine2 = text("addressLine2", "address_line2"),
            area = text("area"),
            city = text("city"),
            state = text("state"),
            postalPincode = text("postalPincode", "postal_pincode", "pincode"),
            phoneVerified = obj["phoneVerified"]?.jsonPrimitive?.booleanOrNull
                ?: obj["phone_verified"]?.jsonPrimitive?.booleanOrNull
                ?: false
        )
    }

    private fun supplierBody(
        name: String,
        category: String,
        description: String,
        addressLine1: String,
        addressLine2: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String,
        servicePincodes: List<String>,
        deliveryRadiusKm: Int,
        contactName: String,
        whatsapp: String
    ): JsonObject = buildJsonObject {
        put("name", name.trim())
        put("category", category.trim())
        put("description", description.trim())
        put("addressLine1", addressLine1.trim())
        put("addressLine2", addressLine2.trim())
        put("area", area.trim())
        put("city", city.trim())
        put("state", state.trim())
        put("postalPincode", postalPincode.trim())
        put("servicePincodes", kotlinx.serialization.json.buildJsonArray {
            servicePincodes.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) }
        })
        put("deliveryRadiusKm", deliveryRadiusKm)
        put("contactName", contactName.trim())
        put("whatsapp", whatsapp.trim())
    }

    private fun parseSupplier(obj: JsonObject): Supplier {
        fun text(key: String) = obj[key]?.jsonPrimitive?.contentOrNull.orEmpty()
        fun number(key: String) = obj[key]?.jsonPrimitive?.intOrNull
        val products = obj["products"]?.jsonArray?.mapNotNull { el ->
            val p = el as? JsonObject ?: return@mapNotNull null
            SupplierProduct(
                id = p["id"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                name = p["name"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                unit = p["unit"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                indicativePrice = p["indicativePrice"]?.jsonPrimitive?.intOrNull,
                priceUpdatedAt = p["priceUpdatedAt"]?.jsonPrimitive?.contentOrNull.orEmpty()
            )
        }.orEmpty()
        return Supplier(
            id = text("id"),
            name = text("name"),
            category = text("category"),
            description = text("description"),
            area = text("area"),
            city = text("city"),
            deliveryRadiusKm = number("deliveryRadiusKm") ?: 20,
            servicePincodes = obj["servicePincodes"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            contactName = text("contactName"),
            phone = text("phone"),
            rating = obj["rating"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
            products = products,
            reviewsCount = number("reviewsCount") ?: 0,
            email = text("email"),
            addressLine1 = text("addressLine1"),
            addressLine2 = text("addressLine2"),
            state = text("state"),
            postalPincode = text("postalPincode"),
            ownerUserId = text("ownerUserId"),
            isVerified = obj["isVerified"]?.jsonPrimitive?.booleanOrNull ?: false
        )
    }

    suspend fun uploadWorkerPortfolioPhoto(
        baseUrlRaw: String,
        accessToken: String,
        dataUri: String,
        fileName: String
    ): Pair<Boolean, List<WorkerPortfolioPhoto>> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to emptyList()
        val body = buildJsonObject {
            put(
                "images",
                kotlinx.serialization.json.buildJsonArray {
                    add(
                        buildJsonObject {
                            put("data", dataUri)
                            put("name", fileName)
                        }
                    )
                }
            )
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/workers/portfolio", accessToken, body)
        if (code in 200..299) true to parsePortfolioPhotos(raw)
        else false to emptyList()
    }

    suspend fun deleteWorkerPortfolioPhoto(
        baseUrlRaw: String,
        accessToken: String,
        photoId: String
    ): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false
        val enc = java.net.URLEncoder.encode(photoId, "UTF-8")
        authedRequest("DELETE", "$baseUrl/api/workers/portfolio/$enc", accessToken).first in 200..299
    }

    data class PassbookMineResult(
        val ok: Boolean,
        val jobs: List<JobSlip> = emptyList(),
        val rates: List<WorkerRate> = emptyList(),
        val errorMessage: String? = null
    )

    suspend fun fetchMyPassbook(baseUrlRaw: String, accessToken: String): PassbookMineResult =
        withContext(Dispatchers.IO) {
            val baseUrl = normalizeBaseUrl(baseUrlRaw)
            if (baseUrl.isBlank() || accessToken.isBlank()) {
                return@withContext PassbookMineResult(false, errorMessage = "Not signed in")
            }
            val (code, raw) = authedRequest("GET", "$baseUrl/api/passbook/mine", accessToken)
            if (code !in 200..299 || raw.isBlank()) {
                return@withContext PassbookMineResult(
                    ok = false,
                    errorMessage = parseServerMessage(raw, "Could not load Work Passbook (HTTP $code)")
                )
            }
            val parsed = runCatching {
                val root = json.parseToJsonElement(raw).jsonObject
                val jobsArr = (root["jobs"] as? JsonArray) ?: JsonArray(emptyList())
                val ratesArr = (root["rates"] as? JsonArray) ?: JsonArray(emptyList())
                val jobs = jobsArr.mapIndexedNotNull { idx, el ->
                    val o = el as? JsonObject ?: return@mapIndexedNotNull null
                    val unitStr = o["rate_unit"]?.jsonPrimitive?.contentOrNull ?: "job"
                    val unit = when (unitStr.lowercase()) {
                        "day" -> RateUnit.DAY
                        "hour" -> RateUnit.HOUR
                        else -> RateUnit.JOB
                    }
                    val statusStr = o["status"]?.jsonPrimitive?.contentOrNull?.uppercase() ?: "PENDING"
                    val status = runCatching { JobStatus.valueOf(statusStr) }.getOrDefault(JobStatus.PENDING)
                    JobSlip(
                        id = o["id"]?.jsonPrimitive?.contentOrNull ?: "pb-j-$idx",
                        workerId = o["worker_id"]?.jsonPrimitive?.contentOrNull ?: "",
                        workerName = o["worker_name"]?.jsonPrimitive?.contentOrNull ?: "Me",
                        workerCategory = o["worker_category"]?.jsonPrimitive?.contentOrNull ?: "Specialist",
                        serviceLabel = o["service_label"]?.jsonPrimitive?.contentOrNull ?: "Job",
                        description = o["description"]?.jsonPrimitive?.contentOrNull ?: "",
                        agreedRate = o["agreed_rate"]?.jsonPrimitive?.intOrNull ?: 0,
                        rateUnit = unit,
                        advance = o["advance"]?.jsonPrimitive?.intOrNull ?: 0,
                        jobDate = o["job_date"]?.jsonPrimitive?.contentOrNull ?: "",
                        locality = o["locality"]?.jsonPrimitive?.contentOrNull ?: "",
                        status = status,
                        claimToken = o["claim_token"]?.jsonPrimitive?.contentOrNull ?: ""
                    )
                }
                val rates = ratesArr.mapIndexedNotNull { idx, el ->
                    val o = el as? JsonObject ?: return@mapIndexedNotNull null
                    val unitStr = o["rate_unit"]?.jsonPrimitive?.contentOrNull ?: "job"
                    val unit = when (unitStr.lowercase()) {
                        "day" -> RateUnit.DAY
                        "hour" -> RateUnit.HOUR
                        else -> RateUnit.JOB
                    }
                    WorkerRate(
                        id = o["id"]?.jsonPrimitive?.contentOrNull ?: "pb-r-$idx",
                        workerId = o["worker_id"]?.jsonPrimitive?.contentOrNull ?: "",
                        category = o["category"]?.jsonPrimitive?.contentOrNull ?: "",
                        locality = o["locality"]?.jsonPrimitive?.contentOrNull ?: "",
                        serviceLabel = o["service_label"]?.jsonPrimitive?.contentOrNull ?: "",
                        rateMin = o["rate_min"]?.jsonPrimitive?.intOrNull ?: 0,
                        rateMax = o["rate_max"]?.jsonPrimitive?.intOrNull ?: 0,
                        rateUnit = unit
                    )
                }
                jobs to rates
            }.getOrNull()

            if (parsed != null) {
                PassbookMineResult(ok = true, jobs = parsed.first, rates = parsed.second)
            } else {
                PassbookMineResult(ok = false, errorMessage = "Unable to parse Work Passbook response")
            }
        }

    suspend fun createPassbookJob(
        baseUrlRaw: String,
        accessToken: String,
        serviceLabel: String,
        description: String,
        jobDate: String,
        agreedRate: Int,
        rateUnit: RateUnit,
        advance: Int
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val unitKey = when (rateUnit) {
            RateUnit.DAY -> "day"
            RateUnit.HOUR -> "hour"
            RateUnit.JOB -> "job"
        }
        val body = buildJsonObject {
            put("service_label", serviceLabel.trim())
            if (description.isNotBlank()) put("description", description.trim())
            else put("description", kotlinx.serialization.json.JsonNull)
            put("job_date", jobDate.trim())
            put("agreed_rate", agreedRate)
            put("rate_unit", unitKey)
            put("advance", advance)
        }.toString()
        val (code, raw) = authedRequest("POST", "$baseUrl/api/passbook/jobs", accessToken, body)
        if (code in 200..299) true to "Job slip created on Builderco"
        else false to parseServerMessage(raw, "Could not create job slip (HTTP $code)")
    }

    suspend fun cancelPassbookJob(baseUrlRaw: String, accessToken: String, jobId: String): Boolean =
        withContext(Dispatchers.IO) {
            val baseUrl = normalizeBaseUrl(baseUrlRaw)
            if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false
            val enc = java.net.URLEncoder.encode(jobId, "UTF-8")
            authedRequest("POST", "$baseUrl/api/passbook/jobs/$enc/cancel", accessToken, "{}").first in 200..299
        }

    suspend fun savePassbookRates(
        baseUrlRaw: String,
        accessToken: String,
        rates: List<WorkerRate>
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeBaseUrl(baseUrlRaw)
        if (baseUrl.isBlank() || accessToken.isBlank()) return@withContext false to "Not signed in"
        val body = buildJsonObject {
            put(
                "rates",
                kotlinx.serialization.json.buildJsonArray {
                    rates.forEach { r ->
                        add(
                            buildJsonObject {
                                put("service_label", r.serviceLabel.trim())
                                put("rate_min", r.rateMin)
                                put("rate_max", r.rateMax)
                                put(
                                    "rate_unit",
                                    when (r.rateUnit) {
                                        RateUnit.DAY -> "day"
                                        RateUnit.HOUR -> "hour"
                                        RateUnit.JOB -> "job"
                                    }
                                )
                            }
                        )
                    }
                }
            )
        }.toString()
        val (code, raw) = authedRequest("PUT", "$baseUrl/api/passbook/rates", accessToken, body)
        if (code in 200..299) true to "Rates saved to Builderco"
        else false to parseServerMessage(raw, "Could not save rates (HTTP $code)")
    }

    private fun parseWorkersJson(raw: String): List<Worker> = runCatching {
        val root = json.parseToJsonElement(raw)
        val array: JsonArray = when {
            root is JsonArray -> root
            root is JsonObject && root["workers"] is JsonArray -> root["workers"]!!.jsonArray
            root is JsonObject && root["data"] is JsonArray -> root["data"]!!.jsonArray
            else -> return@runCatching emptyList()
        }
        parseWorkersArray(array)
    }.getOrElse { emptyList() }

    private fun parseWorkersArray(array: JsonArray): List<Worker> =
        array.mapIndexedNotNull { index, el ->
            val obj = el as? JsonObject ?: return@mapIndexedNotNull null
            val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: return@mapIndexedNotNull null

            val expYears = obj["experienceYears"]?.jsonPrimitive?.intOrNull
                ?: obj["experience"]?.jsonPrimitive?.intOrNull
                ?: obj["experience"]?.jsonPrimitive?.contentOrNull?.filter { it.isDigit() }?.toIntOrNull()
                ?: 5

            val available = obj["available_today"]?.jsonPrimitive?.booleanOrNull
                ?: obj["availableToday"]?.jsonPrimitive?.booleanOrNull
                ?: true

            val urgent = obj["urgent_today"]?.jsonPrimitive?.booleanOrNull
                ?: obj["urgentToday"]?.jsonPrimitive?.booleanOrNull
                ?: false

            val verified = obj["phone_verified"]?.jsonPrimitive?.booleanOrNull
                ?: obj["verified"]?.jsonPrimitive?.booleanOrNull
                ?: false

            Worker(
                id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "vercel-w-$index",
                name = name,
                category = obj["category"]?.jsonPrimitive?.contentOrNull ?: "Electrician",
                locality = obj["locality"]?.jsonPrimitive?.contentOrNull
                    ?: obj["location"]?.jsonPrimitive?.contentOrNull
                    ?: "Chennai",
                experienceYears = expYears,
                rating = obj["rating"]?.jsonPrimitive?.doubleOrNull ?: 4.8,
                reviewsCount = obj["reviewsCount"]?.jsonPrimitive?.intOrNull
                    ?: obj["reviews_count"]?.jsonPrimitive?.intOrNull
                    ?: 12,
                verified = verified,
                availableToday = available,
                urgentToday = urgent,
                awayUntil = obj["away_until"]?.jsonPrimitive?.contentOrNull,
                phone = obj["phone"]?.jsonPrimitive?.contentOrNull ?: com.balaadithya123.app1.data.seed.SeedDirectory.DUMMY_PHONE,
                dailyRate = obj["dailyRate"]?.jsonPrimitive?.intOrNull
                    ?: obj["daily_rate"]?.jsonPrimitive?.intOrNull
                    ?: 800,
                about = obj["about"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                    ?: "Registered professional serving local requests.",
                services = (obj["services"] as? JsonArray)?.mapNotNull { it.jsonPrimitive.contentOrNull }
                    ?.takeIf { it.isNotEmpty() }
                    ?: listOf("General Service"),
                confirmedJobs = obj["confirmedJobs"]?.jsonPrimitive?.intOrNull ?: 5
            )
        }

    private fun parseAgenciesJson(raw: String): List<Agency> = runCatching {
        val root = json.parseToJsonElement(raw)
        val array: JsonArray = when {
            root is JsonArray -> root
            root is JsonObject && root["agencies"] is JsonArray -> root["agencies"]!!.jsonArray
            root is JsonObject && root["data"] is JsonArray -> root["data"]!!.jsonArray
            else -> return@runCatching emptyList()
        }
        array.mapIndexedNotNull { index, el ->
            val obj = el as? JsonObject ?: return@mapIndexedNotNull null
            parseSingleAgency(obj, index)
        }
    }.getOrElse { emptyList() }

    private fun parseSingleAgency(obj: JsonObject, index: Int): Agency? {
        val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: return null
        return Agency(
            id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "vercel-ag-$index",
            name = name,
            contactPersonName = obj["contactPersonName"]?.jsonPrimitive?.contentOrNull
                ?: obj["contact_person_name"]?.jsonPrimitive?.contentOrNull
                ?: name,
            phone = obj["phone"]?.jsonPrimitive?.contentOrNull ?: "",
            email = obj["email"]?.jsonPrimitive?.contentOrNull ?: "",
            location = obj["location"]?.jsonPrimitive?.contentOrNull?.ifBlank { "Chennai" } ?: "Chennai",
            categories = (obj["categories"] as? JsonArray)?.mapNotNull { it.jsonPrimitive.contentOrNull }
                ?: listOf("Electrician"),
            serviceLocations = (obj["service_locations"] as? JsonArray)?.mapNotNull { it.jsonPrimitive.contentOrNull }
                ?: emptyList(),
            teamSizeBand = obj["team_size_band"]?.jsonPrimitive?.contentOrNull
                ?: obj["teamSizeBand"]?.jsonPrimitive?.contentOrNull
                ?: "2-5",
            verified = obj["verified"]?.jsonPrimitive?.booleanOrNull ?: false,
            description = obj["description"]?.jsonPrimitive?.contentOrNull?.ifBlank { "Verified service crew on Builderco." }
                ?: "Verified service crew on Builderco.",
            agencyCode = obj["agency_code"]?.jsonPrimitive?.contentOrNull
                ?: obj["agencyCode"]?.jsonPrimitive?.contentOrNull
                ?: "AGN-0000",
            businessRegistrationNumber = obj["business_registration_number"]?.jsonPrimitive?.contentOrNull ?: "",
            logoUrl = obj["logo_url"]?.jsonPrimitive?.contentOrNull ?: ""
        )
    }

    private fun parseWorkerStats(raw: String): WorkerStats? = runCatching {
        val obj = json.parseToJsonElement(raw).jsonObject
        val w = obj["worker"] as? JsonObject
        val servicesText = (w?.get("services") as? JsonArray)
            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
            ?.joinToString(", ")
            ?: w?.get("services")?.jsonPrimitive?.contentOrNull
            ?: ""
        val expInt = w?.get("experience")?.jsonPrimitive?.intOrNull
            ?: w?.get("experience")?.jsonPrimitive?.contentOrNull?.filter { it.isDigit() }?.toIntOrNull()
            ?: 0
        WorkerStats(
            profileViewsTotal = obj["profileViewsTotal"]?.jsonPrimitive?.intOrNull ?: 0,
            profileViewsThisWeek = obj["profileViewsThisWeek"]?.jsonPrimitive?.intOrNull ?: 0,
            referralCode = obj["referralCode"]?.jsonPrimitive?.contentOrNull ?: "",
            phoneVerified = obj["phoneVerified"]?.jsonPrimitive?.booleanOrNull
                ?: w?.get("phone_verified")?.jsonPrimitive?.booleanOrNull
                ?: false,
            workerId = w?.get("id")?.jsonPrimitive?.contentOrNull ?: "",
            workerName = w?.get("name")?.jsonPrimitive?.contentOrNull ?: "",
            category = w?.get("category")?.jsonPrimitive?.contentOrNull ?: "",
            locality = w?.get("locality")?.jsonPrimitive?.contentOrNull ?: "",
            availableToday = w?.get("available_today")?.jsonPrimitive?.booleanOrNull ?: false,
            urgentToday = w?.get("urgent_today")?.jsonPrimitive?.booleanOrNull ?: false,
            awayFrom = w?.get("away_from")?.jsonPrimitive?.contentOrNull,
            awayUntil = w?.get("away_until")?.jsonPrimitive?.contentOrNull,
            phone = w?.get("phone")?.jsonPrimitive?.contentOrNull ?: "",
            about = w?.get("about")?.jsonPrimitive?.contentOrNull ?: "",
            services = servicesText,
            experienceYears = expInt
        )
    }.getOrNull()

    private fun parseCallbacksJson(raw: String): List<CallbackRequest> = runCatching {
        val root = json.parseToJsonElement(raw)
        val array = when {
            root is JsonArray -> root
            root is JsonObject && root["requests"] is JsonArray -> root["requests"]!!.jsonArray
            root is JsonObject && root["callbacks"] is JsonArray -> root["callbacks"]!!.jsonArray
            root is JsonObject && root["data"] is JsonArray -> root["data"]!!.jsonArray
            else -> return@runCatching emptyList()
        }
        parseCallbacksArray(array)
    }.getOrElse { emptyList() }

    private fun parseCallbacksArray(array: JsonArray): List<CallbackRequest> =
        array.mapIndexedNotNull { idx, el ->
            val obj = el as? JsonObject ?: return@mapIndexedNotNull null
            CallbackRequest(
                id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "cb-$idx",
                workerId = obj["worker_id"]?.jsonPrimitive?.contentOrNull
                    ?: obj["workerId"]?.jsonPrimitive?.contentOrNull
                    ?: "",
                workerName = obj["worker_name"]?.jsonPrimitive?.contentOrNull
                    ?: obj["workerName"]?.jsonPrimitive?.contentOrNull
                    ?: "Worker",
                clientName = obj["client_name"]?.jsonPrimitive?.contentOrNull
                    ?: obj["clientName"]?.jsonPrimitive?.contentOrNull
                    ?: "Client",
                clientPhone = obj["client_phone"]?.jsonPrimitive?.contentOrNull
                    ?: obj["clientPhone"]?.jsonPrimitive?.contentOrNull
                    ?: "",
                serviceNeeded = obj["service_needed"]?.jsonPrimitive?.contentOrNull
                    ?: obj["serviceNeeded"]?.jsonPrimitive?.contentOrNull
                    ?: "Service inquiry",
                preferredTime = obj["preferred_time"]?.jsonPrimitive?.contentOrNull
                    ?: obj["preferredTime"]?.jsonPrimitive?.contentOrNull
                    ?: "Today",
                notes = obj["notes"]?.jsonPrimitive?.contentOrNull ?: "",
                status = obj["status"]?.jsonPrimitive?.contentOrNull ?: "new"
            )
        }

    private fun parseAffiliation(raw: String): WorkerAffiliation? = runCatching {
        val root = json.parseToJsonElement(raw).jsonObject
        val ag = (root["agency"] as? JsonObject) ?: return@runCatching null
        val name = ag["name"]?.jsonPrimitive?.contentOrNull ?: return@runCatching null
        WorkerAffiliation(
            agencyId = ag["id"]?.jsonPrimitive?.contentOrNull ?: "",
            agencyName = name,
            agencyCode = ag["agency_code"]?.jsonPrimitive?.contentOrNull
                ?: ag["agencyCode"]?.jsonPrimitive?.contentOrNull
                ?: "",
            agencyLocation = ag["location"]?.jsonPrimitive?.contentOrNull ?: "",
            agencyPhone = ag["phone"]?.jsonPrimitive?.contentOrNull ?: "",
            verified = ag["verified"]?.jsonPrimitive?.booleanOrNull ?: false
        )
    }.getOrNull()

    private fun parseProjectsJson(raw: String): List<AgencyProject> = runCatching {
        val root = json.parseToJsonElement(raw)
        val array = when {
            root is JsonArray -> root
            root is JsonObject && root["projects"] is JsonArray -> root["projects"]!!.jsonArray
            root is JsonObject && root["data"] is JsonArray -> root["data"]!!.jsonArray
            else -> return@runCatching emptyList()
        }
        array.mapIndexedNotNull { idx, el ->
            val obj = el as? JsonObject ?: return@mapIndexedNotNull null
            AgencyProject(
                id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "proj-$idx",
                title = obj["title"]?.jsonPrimitive?.contentOrNull ?: "Project",
                clientName = obj["client_name"]?.jsonPrimitive?.contentOrNull
                    ?: obj["clientName"]?.jsonPrimitive?.contentOrNull
                    ?: "",
                workerName = obj["worker_name"]?.jsonPrimitive?.contentOrNull
                    ?: obj["workerName"]?.jsonPrimitive?.contentOrNull
                    ?: "",
                service = obj["service"]?.jsonPrimitive?.contentOrNull ?: "General Service",
                location = obj["location"]?.jsonPrimitive?.contentOrNull ?: "",
                deadline = obj["deadline"]?.jsonPrimitive?.contentOrNull ?: "",
                status = obj["status"]?.jsonPrimitive?.contentOrNull ?: "pending",
                workerId = obj["worker_id"]?.jsonPrimitive?.contentOrNull ?: "",
                clientPhone = obj["client_phone"]?.jsonPrimitive?.contentOrNull ?: ""
            )
        }
    }.getOrElse { emptyList() }

    private fun parsePortfolioPhotos(raw: String): List<WorkerPortfolioPhoto> = runCatching {
        val root = json.parseToJsonElement(raw).jsonObject
        val arr = root["photos"] as? JsonArray ?: return@runCatching emptyList()
        arr.mapIndexedNotNull { idx, el ->
            val obj = el as? JsonObject ?: return@mapIndexedNotNull null
            WorkerPortfolioPhoto(
                id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "pf-$idx",
                url = obj["image_url"]?.jsonPrimitive?.contentOrNull
                    ?: obj["url"]?.jsonPrimitive?.contentOrNull
                    ?: "",
                caption = obj["caption"]?.jsonPrimitive?.contentOrNull ?: "",
                moderationStatus = obj["moderation_status"]?.jsonPrimitive?.contentOrNull ?: "approved"
            )
        }
    }.getOrElse { emptyList() }

    private fun parseServerMessage(raw: String, fallback: String): String = runCatching {
        val obj = json.parseToJsonElement(raw).jsonObject
        obj["message"]?.jsonPrimitive?.contentOrNull
            ?: obj["error"]?.jsonPrimitive?.contentOrNull
            ?: fallback
    }.getOrElse { fallback }

    private fun getJson(urlStr: String): Pair<Int, String> = runCatching {
        val request = Request.Builder()
            .url(urlStr)
            .get()
            .addHeader("Accept", "application/json")
            .build()
        httpClient.newCall(request).execute().use { resp ->
            resp.code to resp.body?.string().orEmpty()
        }
    }.getOrElse { -1 to (it.message ?: "") }

    private fun postJson(urlStr: String, body: String): Pair<Int, String> =
        authedRequest("POST", urlStr, "", body)

    private fun authedRequest(
        method: String,
        urlStr: String,
        accessToken: String,
        body: String? = null
    ): Pair<Int, String> = runCatching {
        val reqBody = when {
            body != null -> body.toRequestBody(jsonMediaType)
            method.equals("POST", true) || method.equals("PUT", true) || method.equals("PATCH", true) ->
                "{}".toRequestBody(jsonMediaType)
            else -> null
        }
        val builder = Request.Builder()
            .url(urlStr)
            .method(method, reqBody)
            .addHeader("Accept", "application/json")
        if (accessToken.isNotBlank()) {
            builder.addHeader("Authorization", "Bearer $accessToken")
        }
        if (reqBody != null) {
            builder.addHeader("Content-Type", "application/json")
        }
        httpClient.newCall(builder.build()).execute().use { resp ->
            resp.code to resp.body?.string().orEmpty()
        }
    }.getOrElse { -1 to (it.message ?: "") }
}
