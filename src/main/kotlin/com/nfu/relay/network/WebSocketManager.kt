package com.nfu.relay.network

import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import timber.log.Timber
import java.util.concurrent.TimeUnit

class WebSocketManager(
    private val baseUrl: String,
    private val token: String,
    private val roomId: String
) : WebSocketListener() {

    private val gson = Gson()
    private var webSocket: WebSocket? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _messages = MutableStateFlow<List<WSMessage>>(emptyList())
    val messages: StateFlow<List<WSMessage>> = _messages

    private val _nfcInfo = MutableStateFlow<NfcInfo?>(null)
    val nfcInfo: StateFlow<NfcInfo?> = _nfcInfo

    private val _latency = MutableStateFlow<Long>(0L)
    val latency: StateFlow<Long> = _latency

    private var lastPingTime = 0L
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 5
    private val reconnectDelayMs = 3000L

    fun connect() {
        if (webSocket != null) {
            Timber.d("WebSocket already connected or connecting")
            return
        }

        scope.launch {
            try {
                _connectionState.value = ConnectionState.Connecting
                
                val client = OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()

                val wsUrl = baseUrl
                    .replace("https://", "wss://")
                    .replace("http://", "ws://")
                    .plus("?token=$token&room_id=$roomId")

                Timber.d("Connecting to WebSocket: $wsUrl")

                val request = Request.Builder()
                    .url(wsUrl)
                    .addHeader("Authorization", "Bearer $token")
                    .build()

                webSocket = client.newWebSocket(request, this@WebSocketManager)
                client.dispatcher.executorService.shutdown()
            } catch (e: Exception) {
                Timber.e(e, "Error connecting to WebSocket")
                _connectionState.value = ConnectionState.Error
                scheduleReconnect()
            }
        }
    }

    fun disconnect() {
        scope.launch {
            try {
                webSocket?.close(1000, "Normal closure")
                webSocket = null
                _connectionState.value = ConnectionState.Disconnected
                reconnectAttempts = 0
            } catch (e: Exception) {
                Timber.e(e, "Error disconnecting WebSocket")
            }
        }
    }

    fun sendMessage(message: WSMessage) {
        scope.launch {
            try {
                val json = gson.toJson(message)
                webSocket?.send(json)
                Timber.d("Message sent: $json")
            } catch (e: Exception) {
                Timber.e(e, "Error sending message")
            }
        }
    }

    fun sendApdu(apduCommand: String, channelId: Int = ChannelIds.SEND_CHANNEL) {
        val nfcInfo = NfcInfo(
            apduCommand = apduCommand,
            apduResponse = null,
            status = "pending"
        )
        val message = WSMessage(
            msgType = "apdu_command",
            channelId = channelId,
            data = gson.toJson(nfcInfo)
        )
        sendMessage(message)
    }

    fun ping() {
        scope.launch {
            try {
                lastPingTime = System.currentTimeMillis()
                val message = WSMessage(
                    msgType = "ping",
                    channelId = ChannelIds.STATUS_CHANNEL,
                    data = ""
                )
                sendMessage(message)
            } catch (e: Exception) {
                Timber.e(e, "Error sending ping")
            }
        }
    }

    override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
        Timber.d("WebSocket connected")
        _connectionState.value = ConnectionState.Connected
        reconnectAttempts = 0
        
        // Send initial handshake
        val handshake = WSMessage(
            msgType = "handshake",
            channelId = ChannelIds.STATUS_CHANNEL,
            data = "{\"version\": \"1.0.0\", \"protocol\": \"nfc_relay\"}"
        )
        sendMessage(handshake)
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        Timber.d("WebSocket message received: $text")
        scope.launch {
            try {
                val message = gson.fromJson(text, WSMessage::class.java)
                
                when (message.msgType) {
                    "pong" -> {
                        val currentTime = System.currentTimeMillis()
                        _latency.value = currentTime - lastPingTime
                        Timber.d("Latency: ${_latency.value}ms")
                    }
                    "apdu_response" -> {
                        val nfcData = gson.fromJson(message.data, NfcInfo::class.java)
                        _nfcInfo.value = nfcData
                    }
                    else -> {
                        val currentMessages = _messages.value.toMutableList()
                        currentMessages.add(message)
                        _messages.value = currentMessages
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error parsing WebSocket message")
            }
        }
    }

    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        Timber.d("WebSocket binary message received")
        onMessage(webSocket, bytes.utf8())
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        Timber.d("WebSocket closing: $code $reason")
        webSocket.close(1000, null)
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        Timber.d("WebSocket closed: $code $reason")
        this.webSocket = null
        _connectionState.value = ConnectionState.Disconnected
        scheduleReconnect()
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: okhttp3.Response?) {
        Timber.e(t, "WebSocket error")
        this.webSocket = null
        _connectionState.value = ConnectionState.Error
        scheduleReconnect()
    }

    private fun scheduleReconnect() {
        if (reconnectAttempts < maxReconnectAttempts) {
            reconnectAttempts++
            Timber.d("Scheduling reconnect attempt $reconnectAttempts/$maxReconnectAttempts in ${reconnectDelayMs}ms")
            scope.launch {
                kotlinx.coroutines.delay(reconnectDelayMs)
                connect()
            }
        } else {
            Timber.e("Max reconnect attempts reached")
            _connectionState.value = ConnectionState.Error
        }
    }
}
