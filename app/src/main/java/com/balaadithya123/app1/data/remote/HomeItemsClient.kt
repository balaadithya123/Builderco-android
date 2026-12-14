package com.balaadithya123.app1.data.remote

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.BuildConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * PostgREST client for the `home_items` table, mirroring the web app's
 * `client/lib/home-items.ts`. Rows are private per user and protected by
 * `auth.uid() = user_id` RLS policies, so the user's access token is required.
 *
 * Unlike most mutations, this talks to Supabase directly (not Vercel) because the
 * table is already user-scoped and needs no service-role key.
 */
internal object HomeItemsClient {
    private val json = Json { ignoreUnknownKeys = true }
    private val httpClient = HttpClientProvider.client
    private val mediaType = "application/json; charset=utf-8".toMediaType()
    private val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    fun fetch(accessToken: String): List<HomeReminder> {
        if (baseUrl.isBlank() || accessToken.isBlank()) return emptyList()
        val url = "$baseUrl/rest/v1/home_items" +
            "?select=id,item_type,label,last_serviced_date,interval_months,category_slug" +
            "&order=created_at.desc"
        val request = Request.Builder()
            .url(url)
            .get()
            .addHeader("apikey", apiKey)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("Accept", "application/json")
            .build()
        return runCatching {
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val raw = resp.body?.string().orEmpty()
                val arr = json.parseToJsonElement(raw) as? JsonArray ?: return@use emptyList()
                arr.mapNotNull { it as? JsonObject }.mapNotNull { obj ->
                    val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                    HomeReminder(
                        id = id,
                        itemType = obj["item_type"]?.jsonPrimitive?.contentOrNull ?: "",
                        label = obj["label"]?.jsonPrimitive?.contentOrNull ?: "",
                        intervalMonths = obj["interval_months"]?.jsonPrimitive?.intOrNull ?: 1,
                        lastServicedDate = obj["last_serviced_date"]?.jsonPrimitive?.contentOrNull ?: "",
                        categorySlug = obj["category_slug"]?.jsonPrimitive?.contentOrNull ?: ""
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun insert(accessToken: String, userId: String, reminder: HomeReminder): Boolean {
        if (baseUrl.isBlank() || accessToken.isBlank() || userId.isBlank()) return false
        val body = buildJsonObject {
            put("id", reminder.id)
            put("user_id", userId)
            put("item_type", reminder.itemType)
            put("label", reminder.label)
            put("last_serviced_date", reminder.lastServicedDate)
            put("interval_months", reminder.intervalMonths)
            put("category_slug", reminder.categorySlug)
        }.toString()
        return send("POST", "$baseUrl/rest/v1/home_items", accessToken, body)
    }

    fun updateLastServiced(accessToken: String, reminderId: String, lastServicedDate: String): Boolean {
        if (baseUrl.isBlank() || accessToken.isBlank()) return false
        if (!isUuid(reminderId)) return false
        val body = buildJsonObject { put("last_serviced_date", lastServicedDate) }.toString()
        return send("PATCH", "$baseUrl/rest/v1/home_items?id=eq.${encode(reminderId)}", accessToken, body)
    }

    fun delete(accessToken: String, reminderId: String): Boolean {
        if (baseUrl.isBlank() || accessToken.isBlank()) return false
        if (!isUuid(reminderId)) return false
        return send("DELETE", "$baseUrl/rest/v1/home_items?id=eq.${encode(reminderId)}", accessToken, null)
    }

    private fun send(method: String, url: String, accessToken: String, body: String?): Boolean = runCatching {
        val builder = Request.Builder()
            .url(url)
            .addHeader("apikey", apiKey)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("Accept", "application/json")
            .addHeader("Prefer", "return=minimal")
        when (method) {
            "POST" -> builder.post(requireNotNull(body).toRequestBody(mediaType))
            "PATCH" -> builder.patch(requireNotNull(body).toRequestBody(mediaType))
            "DELETE" -> builder.delete()
            else -> return false
        }
        httpClient.newCall(builder.build()).execute().use { it.isSuccessful }
    }.getOrElse { false }

    private fun isUuid(value: String): Boolean =
        runCatching { java.util.UUID.fromString(value) }.isSuccess

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}
