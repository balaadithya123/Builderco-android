package com.balaadithya123.app1.data.remote

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.seed.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.net.URLEncoder
import java.util.concurrent.atomic.AtomicInteger

/**
 * Low-level Phoenix Channels v1 WebSocket transport for Supabase Realtime `postgres_changes`.
 */
internal class SupabaseRealtimeSocket(
    private val httpClient: OkHttpClient,
    private val supabaseUrl: String,
    private val publishableKey: String,
    private val json: Json,
    private val onStateChange: (RealtimeConnectionState, String?) -> Unit,
    private val onPostgresChange: suspend (table: String, record: JsonObject) -> Unit,
    private val onReconnected: suspend () -> Unit
) {
    private val refCounter = AtomicInteger(1)
    private var scope: CoroutineScope? = null
    private var webSocket: WebSocket? = null
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null
    private var reconnectAttempt: Int = 0
    @Volatile private var manuallyStopped: Boolean = true
    @Volatile var isSocketLive: Boolean = false
        private set

    private var accessToken: String = ""
    private var userId: String = ""
    private var workerId: String = ""
    private var agencyId: String = ""

    fun start(
        scope: CoroutineScope,
        accessToken: String,
        userId: String,
        workerId: String,
        agencyId: String
    ) {
        if (supabaseUrl.isBlank() || publishableKey.isBlank()) return
        this.scope = scope
        val identityChanged = userId != this.userId || workerId != this.workerId || agencyId != this.agencyId
        this.accessToken = accessToken
        this.userId = userId
        this.workerId = workerId
        this.agencyId = agencyId
        // Already connected: only refresh identity/token instead of opening a second socket.
        if (!manuallyStopped && webSocket != null && !identityChanged) {
            if (accessToken.isNotBlank()) pushAccessToken(accessToken)
            return
        }
        manuallyStopped = false
        reconnectAttempt = 0
        connect()
    }

    fun updateSubscription(
        accessToken: String = this.accessToken,
        userId: String = this.userId,
        workerId: String = this.workerId,
        agencyId: String = this.agencyId
    ) {
        val identityChanged = userId != this.userId || workerId != this.workerId || agencyId != this.agencyId
        val tokenChanged = accessToken != this.accessToken && accessToken.isNotBlank()
        this.accessToken = accessToken
        this.userId = userId
        this.workerId = workerId
        this.agencyId = agencyId
        if (!manuallyStopped && scope != null) {
            if (identityChanged) {
                connect()
            } else if (tokenChanged) {
                pushAccessToken(accessToken)
            }
        }
    }

    fun pushAccessToken(token: String) {
        this.accessToken = token
        val ws = webSocket ?: return
        if (token.isBlank()) return
        val msg = buildJsonObject {
            put("topic", "realtime:profile-sync")
            put("event", "access_token")
            put("payload", buildJsonObject { put("access_token", token) })
            put("ref", refCounter.getAndIncrement().toString())
        }.toString()
        ws.send(msg)
    }

    fun stop() {
        manuallyStopped = true
        isSocketLive = false
        heartbeatJob?.cancel()
        heartbeatJob = null
        reconnectJob?.cancel()
        reconnectJob = null
        webSocket?.close(1000, "Session ended")
        webSocket = null
        onStateChange(RealtimeConnectionState.DISCONNECTED, null)
    }

    private fun connect() {
        // Cancel any pending reconnect so we never accumulate overlapping connect attempts.
        reconnectJob?.cancel()
        reconnectJob = null

        val wsBase = supabaseUrl
            .replace("https://", "wss://")
            .replace("http://", "ws://")
        val wsUrl = "$wsBase/realtime/v1/websocket?apikey=${URLEncoder.encode(publishableKey, "UTF-8")}&vsn=1.0.0"

        isSocketLive = false
        heartbeatJob?.cancel()
        webSocket?.close(1000, "Reconnecting")
        webSocket = null
        onStateChange(RealtimeConnectionState.CONNECTING, null)

        val request = Request.Builder().url(wsUrl).build()
        webSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                reconnectAttempt = 0
                sendJoin(webSocket)
                startHeartbeat(webSocket)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                isSocketLive = false
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                isSocketLive = false
                heartbeatJob?.cancel()
                if (!manuallyStopped) scheduleReconnect("Realtime closed ($code)")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                isSocketLive = false
                heartbeatJob?.cancel()
                if (!manuallyStopped) scheduleReconnect(t.message ?: "Realtime socket disconnected")
            }
        })
    }

    private fun sendJoin(ws: WebSocket) {
        val changes = buildJsonArray {
            if (workerId.isNotBlank()) {
                add(buildJsonObject {
                    put("event", "*")
                    put("schema", "public")
                    put("table", "workers")
                    put("filter", "id=eq.$workerId")
                })
            } else {
                add(buildJsonObject {
                    put("event", "UPDATE")
                    put("schema", "public")
                    put("table", "workers")
                })
            }
            if (userId.isNotBlank()) {
                add(buildJsonObject {
                    put("event", "*")
                    put("schema", "public")
                    put("table", "agencies")
                    put("filter", "user_id=eq.$userId")
                })
            } else if (agencyId.isNotBlank()) {
                add(buildJsonObject {
                    put("event", "*")
                    put("schema", "public")
                    put("table", "agencies")
                    put("filter", "id=eq.$agencyId")
                })
            }
        }
        val payload = buildJsonObject {
            put("topic", "realtime:profile-sync")
            put("event", "phx_join")
            put("payload", buildJsonObject {
                put("config", buildJsonObject {
                    put("broadcast", buildJsonObject { put("self", false) })
                    put("presence", buildJsonObject { put("key", "") })
                    put("postgres_changes", changes)
                })
                if (accessToken.isNotBlank()) put("access_token", accessToken)
            })
            put("ref", refCounter.getAndIncrement().toString())
        }.toString()
        ws.send(payload)
    }

    private fun startHeartbeat(ws: WebSocket) {
        val activeScope = scope ?: return
        heartbeatJob?.cancel()
        heartbeatJob = activeScope.launch(Dispatchers.IO) {
            while (isActive && !manuallyStopped) {
                delay(25_000L)
                val hb = buildJsonObject {
                    put("topic", "phoenix")
                    put("event", "heartbeat")
                    put("payload", buildJsonObject {})
                    put("ref", refCounter.getAndIncrement().toString())
                }.toString()
                ws.send(hb)
            }
        }
    }

    private fun scheduleReconnect(reason: String) {
        val activeScope = scope ?: return
        reconnectJob?.cancel()
        reconnectAttempt = (reconnectAttempt + 1).coerceAtMost(5)
        val backoffMs = (2000L shl (reconnectAttempt - 1)).coerceAtMost(30_000L)
        onStateChange(RealtimeConnectionState.ERROR, reason)
        reconnectJob = activeScope.launch(Dispatchers.IO) {
            delay(backoffMs)
            if (!manuallyStopped) {
                connect()
                onReconnected()
            }
        }
    }

    private fun handleMessage(raw: String) {
        val root = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return
        val event = root["event"]?.jsonPrimitive?.contentOrNull ?: return
        val payload = root["payload"] as? JsonObject ?: return

        if (event == "phx_reply" && root["topic"]?.jsonPrimitive?.contentOrNull == "realtime:profile-sync") {
            if (payload["status"]?.jsonPrimitive?.contentOrNull == "ok") {
                isSocketLive = true
                onStateChange(RealtimeConnectionState.LIVE, null)
            }
            return
        }

        if (event != "postgres_changes") return
        val data = payload["data"] as? JsonObject ?: return
        val table = data["table"]?.jsonPrimitive?.contentOrNull ?: return
        val record = data["record"] as? JsonObject ?: return
        scope?.launch(Dispatchers.IO) {
            onPostgresChange(table, record)
        }
    }
}
