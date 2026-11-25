package com.homies.men.data.remote

import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.engineio.client.transports.WebSocket
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketManager @Inject constructor(
    private val apiService: HomiesApiService
) {

    constructor() : this(FakeHomiesApiService())

    private fun fakeApi(): FakeHomiesApiService? = when (apiService) {
        is FakeHomiesApiService -> apiService
        is OfflineAwareApiService -> apiService.fakeApi
        else -> null
    }

    private var socket: Socket? = null
    private var localMessageListener: ((JSONObject) -> Unit)? = null
    private var localChatUpdateListener: ((JSONObject) -> Unit)? = null
    private var localStatusChangeListener: ((JSONObject) -> Unit)? = null
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    fun connect(token: String) {
        if (DemoModeConfig.isOfflineDemoEnabled) {
            Log.d("SocketManager", "Offline demo mode active; skipping live socket connection.")
            return
        }
        if (socket?.connected() == true) return

        val options = IO.Options().apply {
            transports = arrayOf(WebSocket.NAME)
            auth = mapOf("token" to token)
        }

        socket = IO.socket("https://api.homies.support", options).apply {
            on(Socket.EVENT_CONNECT) {
                Log.d("SocketManager", "Connected: ${id()}")
            }
            on(Socket.EVENT_DISCONNECT) { args ->
                Log.d("SocketManager", "Disconnected: ${args.getOrNull(0)}")
            }
            connect()
        }
    }

    fun joinChat(conversationId: String) {
        if (DemoModeConfig.isOfflineDemoEnabled) return
        socket?.emit("join_chat", conversationId)
    }

    fun leaveRoom(conversationId: String) {
        if (DemoModeConfig.isOfflineDemoEnabled) return
        val json = JSONObject().apply { put("conversationId", conversationId) }
        socket?.emit("leave_room", json)
    }

    fun sendMessage(payload: JSONObject) {
        if (DemoModeConfig.isOfflineDemoEnabled) {
            val convId = payload.optString("conversationId").ifBlank { payload.optString("convId") }
            val text = payload.optString("message")
            val senderId = payload.optString("senderId")
                .ifBlank { payload.optString("sender_id") }
                .ifBlank { "demo_user_001" }
            val userTimestamp = "2026-11-13T10:15:00.000Z"
            val simulated = JSONObject(payload.toString()).apply {
                put("_id", "demo_msg_${System.currentTimeMillis()}")
                put("sender_type", "user")
                put("timestamp", userTimestamp)
            }
            fakeApi()?.recordDemoMessage(convId, senderId, "user", text, userTimestamp)
            localMessageListener?.invoke(simulated)
            if (convId.isNotBlank()) {
                localChatUpdateListener?.invoke(
                    JSONObject().apply {
                        put("convId", convId)
                        put(
                            "lastMessage",
                            JSONObject().apply {
                                put("message", text)
                                put("createdAt", userTimestamp)
                            }
                        )
                    }
                )
            }
            mainHandler.postDelayed({
                val replyText = "Thanks for sharing that — I hear you. Want to unpack it?"
                val replyTimestamp = "2026-11-13T10:15:05.000Z"
                val reply = JSONObject().apply {
                    put("_id", "demo_reply_${System.currentTimeMillis()}")
                    put("convId", convId)
                    put("sender_id", "expert_1")
                    put("sender_type", "expert")
                    put("message", replyText)
                    put("timestamp", replyTimestamp)
                }
                fakeApi()?.recordDemoMessage(convId, "expert_1", "expert", replyText, replyTimestamp)
                fakeApi()?.updateDemoUserStatus("expert_2", "online")
                localMessageListener?.invoke(reply)
                if (convId.isNotBlank()) {
                    localChatUpdateListener?.invoke(
                        JSONObject().apply {
                            put("convId", convId)
                            put(
                                "lastMessage",
                                JSONObject().apply {
                                    put("message", replyText)
                                    put("createdAt", replyTimestamp)
                                }
                            )
                        }
                    )
                }
                localStatusChangeListener?.invoke(
                    JSONObject().apply {
                        put("userId", "expert_2")
                        put("status", "online")
                    }
                )
            }, 600L)
            return
        }
        socket?.emit("send_message", payload)
    }

    fun observeIncomingMessages(onMessageReceived: (JSONObject) -> Unit) {
        localMessageListener = onMessageReceived
        if (DemoModeConfig.isOfflineDemoEnabled) return
        socket?.off("receive_message")
        socket?.off("message:new")
        socket?.on("receive_message") { args ->
            (args.firstOrNull() as? JSONObject)?.let(onMessageReceived)
        }
        socket?.on("message:new") { args ->
            (args.firstOrNull() as? JSONObject)?.let(onMessageReceived)
        }
    }

    fun observeChatListEvents(
        onChatUpdate: (JSONObject) -> Unit,
        onStatusChange: (JSONObject) -> Unit
    ) {
        localChatUpdateListener = onChatUpdate
        localStatusChangeListener = onStatusChange
        if (DemoModeConfig.isOfflineDemoEnabled) return
        socket?.off("chat:update")
        socket?.off("status_change")
        socket?.on("chat:update") { args ->
            (args.firstOrNull() as? JSONObject)?.let(onChatUpdate)
        }
        socket?.on("status_change") { args ->
            (args.firstOrNull() as? JSONObject)?.let(onStatusChange)
        }
    }

    fun disconnect() {
        localMessageListener = null
        localChatUpdateListener = null
        localStatusChangeListener = null
        mainHandler.removeCallbacksAndMessages(null)
        socket?.disconnect()
        socket = null
    }
}
