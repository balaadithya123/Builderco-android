package com.balaadithya123.app1.data.remote

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.time.Instant
import java.util.concurrent.TimeUnit

data class AuthResult(
    val ok: Boolean,
    val session: AuthSession? = null,
    val needsEmailConfirmation: Boolean = false,
    val message: String = ""
)

/**
 * Direct Supabase GoTrue & PostgREST client matching the web app's auth configuration.
 * Uses only the public Supabase URL and publishable key; no server secrets are stored on device.
 */
object SupabaseAuthClient {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val httpClient = HttpClientProvider.client

    // Serializes refresh-token usage. Supabase refresh tokens are single-use:
    // concurrent refreshes with the same token would invalidate each other.
    private val refreshMutex = Mutex()
    private var lastRefreshedToken: String = ""
    private var lastRefreshResult: AuthResult? = null

    suspend fun signInWithPassword(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        if (baseUrl.isBlank() || apiKey.isBlank()) {
            return@withContext AuthResult(false, message = "Auth is not configured.")
        }

        val body = buildJsonObject {
            put("email", email.trim())
            put("password", password)
        }.toString()

        val (code, raw) = postAuth("$baseUrl/auth/v1/token?grant_type=password", apiKey, body)
        if (code in 200..299 && raw.isNotBlank()) {
            val session = parseSessionResponse(raw)
            if (session != null) {
                return@withContext AuthResult(ok = true, session = session)
            }
        }
        val err = parseErrorMessage(raw, code)
        val friendly = if (err.contains("Invalid login credentials", ignoreCase = true)) {
            "Incorrect email or password."
        } else err
        AuthResult(ok = false, message = friendly)
    }

    /** Exchanges a Google ID token for a Supabase session (Google must be enabled in Supabase). */
    suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String): AuthResult = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        if (baseUrl.isBlank() || apiKey.isBlank()) {
            return@withContext AuthResult(false, message = "Auth is not configured.")
        }

        val body = buildJsonObject {
            put("provider", "google")
            put("id_token", idToken)
            put("nonce", rawNonce)
        }.toString()

        val (code, raw) = postAuth("$baseUrl/auth/v1/token?grant_type=id_token", apiKey, body)
        if (code in 200..299 && raw.isNotBlank()) {
            val session = parseSessionResponse(raw)
            if (session != null) {
                return@withContext AuthResult(ok = true, session = session)
            }
        }
        val err = parseErrorMessage(raw, code)
        val friendly = when {
            err.contains("not enabled", ignoreCase = true) -> "Google is not switched on in Supabase yet."
            err.contains("audience", ignoreCase = true) -> "Add this Google client ID in Supabase, under the Google provider."
            else -> err
        }
        AuthResult(ok = false, message = friendly)
    }

    suspend fun signUp(
        email: String,
        password: String,
        roleKey: String,
        name: String,
        phone: String,
        extraMeta: Map<String, String> = emptyMap()
    ): AuthResult = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        if (baseUrl.isBlank() || apiKey.isBlank()) {
            return@withContext AuthResult(false, message = "Auth is not configured.")
        }

        val metaObj = buildJsonObject {
            put("role", roleKey)
            put("name", name.trim())
            put("phone", phone.trim())
            extraMeta.forEach { (k, v) -> if (v.isNotBlank()) put(k, v) }
        }
        val body = buildJsonObject {
            put("email", email.trim())
            put("password", password)
            put("data", metaObj)
        }.toString()

        val (code, raw) = postAuth("$baseUrl/auth/v1/signup", apiKey, body)
        if (code in 200..299 && raw.isNotBlank()) {
            val session = parseSessionResponse(raw)
            if (session != null) {
                return@withContext AuthResult(ok = true, session = session)
            }
            return@withContext AuthResult(
                ok = true,
                session = null,
                needsEmailConfirmation = true,
                message = "Account created. Please confirm your email, then sign in."
            )
        }
        AuthResult(ok = false, message = parseErrorMessage(raw, code))
    }

    suspend fun refreshSession(refreshToken: String): AuthResult = withContext(Dispatchers.IO) {
        if (refreshToken.isBlank()) return@withContext AuthResult(false, message = "No refresh token")
        refreshMutex.withLock {
            // A concurrent caller may have already rotated this exact token; reuse its result
            // instead of spending the single-use refresh token a second time.
            if (refreshToken == lastRefreshedToken && lastRefreshResult != null) {
                return@withLock lastRefreshResult!!
            }
            val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
            val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
            val body = buildJsonObject {
                put("refresh_token", refreshToken)
            }.toString()
            val (code, raw) = postAuth("$baseUrl/auth/v1/token?grant_type=refresh_token", apiKey, body)
            val result = if (code in 200..299 && raw.isNotBlank()) {
                val session = parseSessionResponse(raw)
                if (session != null) AuthResult(ok = true, session = session)
                else AuthResult(ok = false, message = parseErrorMessage(raw, code))
            } else {
                AuthResult(ok = false, message = parseErrorMessage(raw, code))
            }
            if (result.ok) {
                lastRefreshedToken = refreshToken
                lastRefreshResult = result
            }
            result
        }
    }

    suspend fun signOut(accessToken: String) = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) return@withContext
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        authedSupabase("POST", "$baseUrl/auth/v1/logout", apiKey, accessToken, "{}")
    }

    suspend fun updateUserMetadata(
        accessToken: String,
        name: String,
        phone: String,
        category: String,
        location: String,
        experience: String,
        services: String,
        about: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) return@withContext false to "Not signed in"
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        val dataObj = buildJsonObject {
            put("name", name.trim())
            if (phone.isNotBlank()) put("phone", phone.trim())
            if (category.isNotBlank()) put("category", category.trim())
            if (location.isNotBlank()) put("location", location.trim())
            if (experience.isNotBlank()) put("experience", experience.trim())
            put("services", services.trim())
            put("about", about.trim())
        }
        val body = buildJsonObject { put("data", dataObj) }.toString()
        val (code, raw) = authedSupabase("PUT", "$baseUrl/auth/v1/user", apiKey, accessToken, body)
        if (code in 200..299) true to "Profile updated successfully."
        else false to parseErrorMessage(raw, code)
    }

    suspend fun updateAgencyAuthMetadata(
        accessToken: String,
        name: String,
        phone: String,
        location: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) return@withContext false
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        val dataObj = buildJsonObject {
            put("name", name.trim())
            if (phone.isNotBlank()) put("phone", phone.trim())
            if (location.isNotBlank()) put("location", location.trim())
        }
        val body = buildJsonObject { put("data", dataObj) }.toString()
        val (code, _) = authedSupabase("PUT", "$baseUrl/auth/v1/user", apiKey, accessToken, body)
        code in 200..299
    }

    /**
     * Starts phone verification for the signed-in user. Used instead of
     * `signInWithOtp` because verifying an `sms` OTP would swap the session for a
     * new one; `phone_change` attaches the number to the same account.
     */
    suspend fun requestPhoneChange(accessToken: String, phone: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            if (accessToken.isBlank()) return@withContext false to "Not signed in"
            val digits = phone.filter { it.isDigit() }.takeLast(10)
            if (digits.length != 10) return@withContext false to "Enter a 10-digit mobile number"
            val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
            val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
            val e164 = "+91$digits"
            val body = buildJsonObject { put("phone", e164) }.toString()
            val (code, raw) = authedSupabase("PUT", "$baseUrl/auth/v1/user", apiKey, accessToken, body)
            if (code in 200..299) true to "OTP sent to $digits"
            else false to parseErrorMessage(raw, code)
        }

    /** Confirms the OTP sent by [requestPhoneChange]. */
    suspend fun verifyPhoneChange(
        accessToken: String,
        phone: String,
        token: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) return@withContext false to "Not signed in"
        val digits = phone.filter { it.isDigit() }.takeLast(10)
        if (digits.length != 10) return@withContext false to "Enter a 10-digit mobile number"
        if (token.length != 6) return@withContext false to "Enter the 6-digit OTP"
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        val body = buildJsonObject {
            put("type", "phone_change")
            put("phone", "+91$digits")
            put("token", token)
        }.toString()
        val (code, raw) = authedSupabase("POST", "$baseUrl/auth/v1/verify", apiKey, accessToken, body)
        if (code in 200..299) true to "Phone verified"
        else false to parseErrorMessage(raw, code)
    }

    /** Sends the Supabase password reset email. No session required. */
    suspend fun recoverPassword(email: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (!email.contains("@") || !email.contains(".")) {
            return@withContext false to "Enter a valid email"
        }
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        val body = buildJsonObject { put("email", email.trim()) }.toString()
        val (code, raw) = postAuth("$baseUrl/auth/v1/recover", apiKey, body)
        if (code in 200..299) true to "Reset link sent to ${email.trim()}"
        else false to parseErrorMessage(raw, code)
    }

    /** Deletes the user account after verification.
     *  - Verifies identity (password or Google sign-in) on the server.
     *  - Marks the account as deleted with a 7-day hold.
     *  - User can sign in within 7 days to cancel.
     *  - After 7 days, a scheduled job permanently removes data.
     *  - Calls the custom Express server API on Vercel for verification.
     */
    suspend fun deleteAccount(
        verificationType: String,
        password: String? = null,
        googleIdToken: String? = null
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (verificationType != "password" && verificationType != "google") {
            return@withContext false to "Invalid verification type"
        }

        if (verificationType == "password") {
            if (password?.isBlank() == true) {
                return@withContext false to "Password is required for password verification"
            }
            // Call the server API to verify password and mark account for deletion
            val vercelBaseUrl = BuildConfig.VERCEL_BASE_URL?.trimEnd('/') ?: ""
            if (vercelBaseUrl.isBlank()) {
                return@withContext false to "Server URL not configured"
            }
            val body = buildJsonObject {
                put("password", password)
                put("type", "password")
            }.toString()
            val (code, raw) = postAuthToVercel("$vercelBaseUrl/api/delete-account/verify", apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY, body = body)
            if (code in 200..299) {
                // Parse the server response using the existing Json parser
                val element = json.parseToJsonElement(raw)
                val ok = element.jsonObject["ok"]?.toBoolean() ?: false
                val message = element.jsonObject["message"]?.toString() ?: "Account marked for deletion"
                return@withContext true to Pair(ok, message)
            }
            return@withContext false to parseErrorMessage(raw, code)
        } else if (verificationType == "google") {
            if (googleIdToken?.isBlank() == true) {
                return@withContext false to "Google ID token is required for Google verification"
            }
            // Google verification flow - call server API
            val vercelBaseUrl = BuildConfig.VERCEL_BASE_URL?.trimEnd('/') ?: ""
            if (vercelBaseUrl.isBlank()) {
                return@withContext false to "Server URL not configured"
            }
            val body = buildJsonObject {
                put("id_token", googleIdToken)
                put("type", "google")
            }.toString()
            val (code, raw) = postAuthToVercel("$vercelBaseUrl/api/delete-account/verify", apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY, body = body)
            if (code in 200..299) {
                // Parse the server response using the existing Json parser
                val element = json.parseToJsonElement(raw)
                val ok = element.jsonObject["ok"]?.toBoolean() ?: false
                val message = element.jsonObject["message"]?.toString() ?: "Account marked for deletion"
                return@withContext true to Pair(ok, message)
            }
            return@withContext false to parseErrorMessage(raw, code)
        } else {
            return@withContext false to "Unknown verification type"
        }
    }

    /** Change the user's password by calling the server API.
     *  - Calls the Vercel Express API password-change endpoint.
     *  - Returns success/failure with a message.
     */
    suspend fun changePassword(newPassword: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (newPassword.isBlank()) {
            return@withContext false to "New password is required"
        }
        val vercelBaseUrl = BuildConfig.VERCEL_BASE_URL?.trimEnd("/") ?: ""
        if (vercelBaseUrl.isBlank()) {
            return@withContext false to "Server URL not configured"
        }
        val body = buildJsonObject {
            put("password", newPassword)
        }.toString()
        val (code, raw) = postAuthToVercel("$vercelBaseUrl/api/password-change", apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY, body = body)
        if (code in 200..299) {
            // Parse the server response using the existing Json parser
            val element = json.parseToJsonElement(raw)
            val ok = element.jsonObject["ok"]?.toBoolean() ?: false
            val message = element.jsonObject["message"]?.toString() ?: "Password changed successfully"
            return@withContext true to Pair(ok, message)
        }
        return@withContext false to parseErrorMessage(raw, code)
    }

    /** Sign out the user from all other devices/sessions.
     *  Revokes all refresh tokens for the user,
     *  keeping only the current session active.
     *  Calls the Vercel Express API sign-out-all endpoint.
     */
    suspend fun signOutAllDevices(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val vercelBaseUrl = BuildConfig.VERCEL_BASE_URL?.trimEnd('/') ?: ""
        if (vercelBaseUrl.isBlank()) {
            return@withContext false to "Server URL not configured"
        }
        val body = buildJsonObject {}
        .toString()
        val (code, raw) = postAuthToVercel("$vercelBaseUrl/api/sign-out-all", apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY, body = body)
        if (code in 200..299) {
            // Parse the server response using the existing Json parser
            val element = json.parseToJsonElement(raw)
            val ok = element.jsonObject["ok"]?.toBoolean() ?: false
            val message = element.jsonObject["message"]?.toString() ?: "Signed out from all devices"
            return@withContext true to Pair(ok, message)
        }
        return@withContext false to parseErrorMessage(raw, code)
    }

    /** POST to the Vercel-deployed Express server API. */
    private suspend fun postAuthToVercel(
        urlStr: String,
        apiKey: String,
        body: String
    ): Pair<Int, String> = withContext(Dispatchers.IO) {
        val reqBody = body.toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url(urlStr)
            .post(reqBody)
            .addHeader("apikey", apiKey)
            .addHeader("Content-Type", "application/json")
            .build()
        httpClient.newCall(request).execute().use { resp ->
            resp.code to resp.body?.string().orEmpty()
        }
    }

    suspend fun updateWorkerProfileRow(
        accessToken: String,
        workerId: String,
        matchPhone: String,
        name: String,
        phone: String,
        category: String,
        locality: String,
        experience: String,
        services: List<String>,
        about: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) return@withContext false to "Not signed in"
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        val body = buildJsonObject {
            put("name", name.trim())
            put("phone", phone.trim())
            put("category", category.trim())
            put("locality", locality.trim())
            put("experience", experience.trim())
            put("services", kotlinx.serialization.json.buildJsonArray {
                services.forEach { add(JsonPrimitive(it)) }
            })
            put("about", about.trim())
        }.toString()

        val filters = buildList {
            if (workerId.isNotBlank()) {
                add("id=eq.${URLEncoder.encode(workerId, "UTF-8")}")
            }
            val cleanOld = matchPhone.filter { it.isDigit() }.takeLast(10)
            if (cleanOld.isNotBlank()) {
                add("phone=eq.${URLEncoder.encode(cleanOld, "UTF-8")}")
                add("phone=eq.${URLEncoder.encode("+91$cleanOld", "UTF-8")}")
            }
            val cleanNew = phone.filter { it.isDigit() }.takeLast(10)
            if (cleanNew.isNotBlank() && cleanNew != cleanOld) {
                add("phone=eq.${URLEncoder.encode(cleanNew, "UTF-8")}")
            }
        }
        if (filters.isEmpty()) return@withContext false to "Missing worker identifier"

        var lastCode = 0
        var lastRaw = ""
        for (filter in filters) {
            val (code, raw) = authedSupabase(
                method = "PATCH",
                urlStr = "$baseUrl/rest/v1/workers?$filter",
                apiKey = apiKey,
                accessToken = accessToken,
                body = body,
                prefer = "return=representation"
            )
            lastCode = code
            lastRaw = raw
            if (code in 200..299 && hasUpdatedRows(raw)) {
                return@withContext true to "Worker database row updated"
            }
        }
        false to parseErrorMessage(lastRaw, lastCode).ifBlank { "No matching worker row updated (HTTP $lastCode)" }
    }

    suspend fun updateAgencyProfileRow(
        accessToken: String,
        userId: String,
        agencyId: String,
        name: String,
        contactPersonName: String,
        phone: String,
        email: String,
        categories: List<String>,
        serviceLocations: List<String>,
        teamSizeBand: String,
        regNumber: String,
        description: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) return@withContext false to "Not signed in"
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        val trimmedReg = regNumber.trim()
        val body = buildJsonObject {
            put("name", name.trim())
            put("contact_person_name", contactPersonName.trim())
            put("phone", phone.trim())
            put("email", email.trim())
            put("categories", kotlinx.serialization.json.buildJsonArray {
                categories.forEach { add(JsonPrimitive(it)) }
            })
            put("service_locations", kotlinx.serialization.json.buildJsonArray {
                serviceLocations.forEach { add(JsonPrimitive(it)) }
            })
            put("location", serviceLocations.joinToString(", "))
            put("services", categories.joinToString(", "))
            put("team_size_band", teamSizeBand)
            if (trimmedReg.isNotBlank()) {
                put("business_registration_number", trimmedReg)
            } else {
                put("business_registration_number", JsonNull)
            }
            put("description", description.trim())
            put("updated_at", Instant.now().toString())
        }.toString()

        val filters = buildList {
            if (userId.isNotBlank()) add("user_id=eq.${URLEncoder.encode(userId, "UTF-8")}")
            if (agencyId.isNotBlank()) add("id=eq.${URLEncoder.encode(agencyId, "UTF-8")}")
        }
        if (filters.isEmpty()) return@withContext false to "Missing agency user ID"

        var lastCode = 0
        var lastRaw = ""
        for (filter in filters) {
            val (code, raw) = authedSupabase(
                method = "PATCH",
                urlStr = "$baseUrl/rest/v1/agencies?$filter",
                apiKey = apiKey,
                accessToken = accessToken,
                body = body,
                prefer = "return=representation"
            )
            lastCode = code
            lastRaw = raw
            if (code in 200..299 && hasUpdatedRows(raw)) {
                return@withContext true to "Agency profile updated in Supabase."
            }
        }
        val msg = if (lastCode in 200..299) {
            "Agency record was not matched in Supabase. Check your agency registration."
        } else {
            parseErrorMessage(lastRaw, lastCode)
        }
        false to msg
    }

    private fun hasUpdatedRows(raw: String): Boolean = runCatching {
        val el = json.parseToJsonElement(raw)
        el.jsonArray.isNotEmpty()
    }.getOrDefault(false)

    private fun parseSessionResponse(raw: String): AuthSession? = runCatching {
        val root = json.parseToJsonElement(raw).jsonObject
        val accessToken = root["access_token"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: return@runCatching null
        val refreshToken = root["refresh_token"]?.jsonPrimitive?.contentOrNull ?: ""
        val expiresAt = root["expires_at"]?.jsonPrimitive?.longOrNull
            ?: (System.currentTimeMillis() / 1000L + (root["expires_in"]?.jsonPrimitive?.longOrNull ?: 3600L))
        val user = root["user"] as? JsonObject
        val userId = user?.get("id")?.jsonPrimitive?.contentOrNull ?: ""
        val email = user?.get("email")?.jsonPrimitive?.contentOrNull ?: ""
        val meta = user?.get("user_metadata") as? JsonObject
        val appMeta = user?.get("app_metadata") as? JsonObject
        val roleStr = (
            meta?.get("role")?.jsonPrimitive?.contentOrNull
                ?: meta?.get("user_role")?.jsonPrimitive?.contentOrNull
                ?: meta?.get("account_type")?.jsonPrimitive?.contentOrNull
                ?: appMeta?.get("role")?.jsonPrimitive?.contentOrNull
                ?: ""
            ).lowercase().trim()
        val role = when (roleStr) {
            "worker" -> UserRole.WORKER
            "agency" -> UserRole.AGENCY
            "supplier" -> UserRole.SUPPLIER
            else -> UserRole.CUSTOMER
        }
        val name = meta?.get("name")?.jsonPrimitive?.contentOrNull
            ?: meta?.get("full_name")?.jsonPrimitive?.contentOrNull
            ?: email.substringBefore("@").ifBlank { "Builderco User" }
        val phone = meta?.get("phone")?.jsonPrimitive?.contentOrNull ?: ""

        AuthSession(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAtEpochSec = expiresAt,
            userId = userId,
            email = email,
            name = name,
            phone = phone,
            role = role,
            category = meta?.get("category")?.jsonPrimitive?.contentOrNull ?: "",
            location = meta?.get("location")?.jsonPrimitive?.contentOrNull ?: "",
            experience = meta?.get("experience")?.jsonPrimitive?.contentOrNull ?: "",
            services = meta?.get("services")?.jsonPrimitive?.contentOrNull ?: "",
            about = meta?.get("about")?.jsonPrimitive?.contentOrNull ?: "",
            avatarUrl = meta?.get("avatar_url")?.jsonPrimitive?.contentOrNull ?: ""
        )
    }.getOrNull()

    private fun parseErrorMessage(raw: String, code: Int): String = runCatching {
        val obj = json.parseToJsonElement(raw).jsonObject
        (obj["error_description"] as? JsonPrimitive)?.contentOrNull
            ?: (obj["msg"] as? JsonPrimitive)?.contentOrNull
            ?: (obj["message"] as? JsonPrimitive)?.contentOrNull
            ?: (obj["error"] as? JsonPrimitive)?.contentOrNull
            ?: "Request failed (HTTP $code)"
    }.getOrElse {
        if (code <= 0) "Network unreachable. Please check your internet connection."
        else "Request failed (HTTP $code)"
    }

    private fun authedSupabase(
        method: String,
        urlStr: String,
        apiKey: String,
        accessToken: String,
        body: String,
        prefer: String = "return=representation"
    ): Pair<Int, String> = runCatching {
        val reqBody = body.toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url(urlStr)
            .method(method, reqBody)
            .addHeader("apikey", apiKey)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")
            .addHeader("Prefer", prefer)
            .build()
        httpClient.newCall(request).execute().use { resp ->
            resp.code to resp.body?.string().orEmpty()
        }
    }.getOrElse { -1 to (it.message ?: "") }

    private fun postAuth(urlStr: String, apiKey: String, body: String): Pair<Int, String> = runCatching {
        val reqBody = body.toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url(urlStr)
            .post(reqBody)
            .addHeader("apikey", apiKey)
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")
            .build()
        httpClient.newCall(request).execute().use { resp ->
            resp.code to resp.body?.string().orEmpty()
        }
    }.getOrElse { -1 to (it.message ?: "") }
}
