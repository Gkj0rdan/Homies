package com.homies.men.data.remote

import android.util.Log
import com.homies.men.BuildConfig
import io.socket.client.Ack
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

        socket = IO.socket(BuildConfig.SOCKET_BASE_URL, options).apply {
            on(Socket.EVENT_CONNECT) {
                Log.d("SocketManager", "Connected: ${id()}")
            }
            on(Socket.EVENT_DISCONNECT) { args ->
                Log.d("SocketManager", "Disconnected: ${args.getOrNull(0)}")
            }
            on(Socket.EVENT_CONNECT_ERROR) { args ->
                Log.e("SocketManager", "Connect error: ${args.getOrNull(0)}")
            }
            connect()
        }
    }

    fun joinChat(conversationId: String) {
        if (DemoModeConfig.isOfflineDemoEnabled) return
        val payload = JSONObject().apply { put("conversationId", conversationId) }
        socket?.emit("join_chat", payload)
    }

    fun leaveRoom(conversationId: String) {
        if (DemoModeConfig.isOfflineDemoEnabled) return
        val json = JSONObject().apply { put("conversationId", conversationId) }
        socket?.emit("leave_room", json)
    }

    fun sendMessage(
        conversationId: String,
        text: String,
        senderId: String = "",
        onAck: ((ok: Boolean, message: JSONObject?, error: String?) -> Unit)? = null
    ) {
        if (DemoModeConfig.isOfflineDemoEnabled) {
            val resolvedSender = senderId.ifBlank { "demo_user_001" }
            val userTimestamp = "2026-11-13T10:15:00.000Z"
            val simulated = JSONObject().apply {
                put("id", "demo_msg_${System.currentTimeMillis()}")
                put("conversationId", conversationId)
                put("senderId", resolvedSender)
                put("text", text)
                put("createdAt", userTimestamp)
            }
            fakeApi()?.recordDemoMessage(conversationId, resolvedSender, "user", text, userTimestamp)
            localMessageListener?.invoke(simulated)
            onAck?.invoke(true, simulated, null)
            if (conversationId.isNotBlank()) {
                localChatUpdateListener?.invoke(
                    JSONObject().apply {
                        put("conversationId", conversationId)
                        put("text", text)
                        put("createdAt", userTimestamp)
                    }
                )
            }
            mainHandler.postDelayed({
                val replyText = "Thanks for sharing that — I hear you. Want to unpack it?"
                val replyTimestamp = "2026-11-13T10:15:05.000Z"
                val reply = JSONObject().apply {
                    put("id", "demo_reply_${System.currentTimeMillis()}")
                    put("conversationId", conversationId)
                    put("senderId", "expert_1")
                    put("text", replyText)
                    put("createdAt", replyTimestamp)
                }
                fakeApi()?.recordDemoMessage(conversationId, "expert_1", "expert", replyText, replyTimestamp)
                fakeApi()?.updateDemoUserStatus("expert_2", "online")
                localMessageListener?.invoke(reply)
                if (conversationId.isNotBlank()) {
                    localChatUpdateListener?.invoke(
                        JSONObject().apply {
                            put("conversationId", conversationId)
                            put("text", replyText)
                            put("createdAt", replyTimestamp)
                        }
                    )
                }
                localStatusChangeListener?.invoke(
                    JSONObject().apply {
                        put("expertId", "expert_2")
                        put("availability", "online")
                    }
                )
            }, 600L)
            return
        }

        val payload = JSONObject().apply {
            put("conversationId", conversationId)
            put("text", text)
        }
        val activeSocket = socket
        if (activeSocket == null || !activeSocket.connected()) {
            onAck?.invoke(false, null, "Socket not connected")
            return
        }
        activeSocket.emit("send_message", payload, Ack { args ->
            val res = args.firstOrNull() as? JSONObject
            val ok = res?.optBoolean("ok", false) ?: false
            val msgObj = res?.optJSONObject("data")
            val errMsg = res?.optString("message")?.takeIf { it.isNotBlank() }
            mainHandler.post {
                if (ok && msgObj != null) {
                    localMessageListener?.invoke(msgObj)
                    localChatUpdateListener?.invoke(msgObj)
                }
                onAck?.invoke(ok, msgObj, errMsg)
            }
        })
    }

    fun observeIncomingMessages(onMessageReceived: (JSONObject) -> Unit) {
        localMessageListener = onMessageReceived
        if (DemoModeConfig.isOfflineDemoEnabled) return
        socket?.off("new_message")
        socket?.off("receive_message")
        socket?.off("message:new")
        socket?.on("new_message") { args ->
            (args.firstOrNull() as? JSONObject)?.let { json ->
                mainHandler.post { onMessageReceived(json) }
            }
        }
    }

    fun observeChatListEvents(
        onChatUpdate: (JSONObject) -> Unit,
        onStatusChange: (JSONObject) -> Unit
    ) {
        localChatUpdateListener = onChatUpdate
        localStatusChangeListener = onStatusChange
        if (DemoModeConfig.isOfflineDemoEnabled) return
        socket?.off("expert_status")
        socket?.off("chat:update")
        socket?.off("status_change")
        socket?.on("new_message") { args ->
            (args.firstOrNull() as? JSONObject)?.let { json ->
                mainHandler.post { onChatUpdate(json) }
            }
        }
        socket?.on("expert_status") { args ->
            (args.firstOrNull() as? JSONObject)?.let { json ->
                mainHandler.post { onStatusChange(json) }
            }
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
