package com.balaadithya123.app1.data.remote

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.seed.*
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Single shared [OkHttpClient] for every network layer in the app.
 *
 * Centralizing the client gives us one connection pool, consistent timeouts, and a
 * single place to add cross-cutting behaviour (retry/backoff, headers, logging).
 * Previously each repository built its own client, wasting sockets and memory and
 * making retry/timeout behaviour inconsistent across features.
 */
object HttpClientProvider {

    private const val MAX_RETRIES = 2

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .pingInterval(25, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(RetryInterceptor(MAX_RETRIES))
            .build()
    }

    /**
     * Retries idempotent-safe failures (5xx, 429, and transient IO errors) with a small
     * capped exponential backoff so brief backend blips do not surface to the user.
     */
    private class RetryInterceptor(private val maxRetries: Int) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            var attempt = 0
            var lastError: IOException? = null
            while (true) {
                try {
                    val response = chain.proceed(request)
                    val retryable = response.code == 429 || response.code in 500..599
                    if (!retryable || attempt >= maxRetries) return response
                    response.close()
                } catch (io: IOException) {
                    lastError = io
                    if (attempt >= maxRetries) throw io
                }
                attempt++
                val backoffMs = (250L shl (attempt - 1)).coerceAtMost(2_000L)
                try {
                    Thread.sleep(backoffMs)
                } catch (interrupted: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw lastError ?: IOException("Interrupted during retry")
                }
            }
        }
    }
}
