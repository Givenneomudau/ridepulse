package com.ridepulse.app.data.network

import com.google.gson.Gson
import com.ridepulse.app.BuildConfig
import com.ridepulse.app.data.local.TokenManager
import com.ridepulse.app.data.model.BusPositionUpdate
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

/**
 * Opens a live WebSocket connection to the backend's real-time bus-tracking
 * endpoint and emits a [BusPositionUpdate] every time the server pushes a
 * new GPS tick (roughly every 2 seconds). Used by the Live Track screen to
 * animate the bus marker on the map without polling.
 */
class WebSocketManager(
    private val tokenManager: TokenManager,
    private val client: OkHttpClient = OkHttpClient()
) {
    private val gson = Gson()
    private var webSocket: WebSocket? = null

    fun observeBusPosition(routeId: String): Flow<BusPositionUpdate> = callbackFlow {
        val token = tokenManager.getToken().orEmpty()
        val url = "${BuildConfig.WS_BASE_URL}?token=$token&routeId=$routeId"
        val request = Request.Builder().url(url).build()

        val listener = object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching { gson.fromJson(text, BusPositionUpdate::class.java) }
                    .onSuccess { update -> trySend(update) }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                close(t)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                close()
            }
        }

        webSocket = client.newWebSocket(request, listener)

        awaitClose {
            webSocket?.close(1000, "Screen closed")
            webSocket = null
        }
    }

    fun disconnect() {
        webSocket?.close(1000, "Manual disconnect")
        webSocket = null
    }
}
