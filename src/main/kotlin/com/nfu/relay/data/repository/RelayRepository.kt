package com.nfu.relay.data.repository

import kotlinx.coroutines.flow.StateFlow
import com.nfu.relay.network.WebSocketManager
import com.nfu.relay.network.ConnectionState
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RelayRepository @Inject constructor(
    private val webSocketManager: WebSocketManager
) {

    val connectionState: StateFlow<ConnectionState> = webSocketManager.connectionState
    val incomingMessages: StateFlow<String> = webSocketManager.incomingMessages

    suspend fun connect(roomId: String) {
        try {
            webSocketManager.joinRoom(roomId, "device-${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Timber.e(e, "Error connecting to room")
            throw e
        }
    }

    fun disconnect() {
        webSocketManager.disconnect()
    }

    fun sendApdu(apdu: ByteArray) {
        // Will be called from HCE Service
        Timber.d("Sending APDU: ${apdu.toHexString()}")
    }

    suspend fun getAvailableRooms(): List<RoomInfo> {
        // Mock data for now
        return listOf(
            RoomInfo("room-001", 2),
            RoomInfo("room-002", 1)
        )
    }

    suspend fun createRoom(): String {
        val roomId = "room-${System.currentTimeMillis()}"
        Timber.d("Created room: $roomId")
        return roomId
    }

    private fun ByteArray.toHexString(): String {
        return joinToString("") { "%02X".format(it) }
    }
}

data class RoomInfo(
    val id: String,
    val deviceCount: Int
)
