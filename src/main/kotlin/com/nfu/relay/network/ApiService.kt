package com.nfu.relay.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Data classes for API requests and responses
data class LoginRequest(
    val account: String,
    val password: String,
    val rcid: String = "android",
    val mode: String = "nfc_relay",
    val uuid: String,
    val language: String = "pt-BR",
    val version: String = "1.0.0"
)

data class LoginResponse(
    val code: Int,
    val msg: String,
    val data: LoginData?
)

data class LoginData(
    val token: String,
    val uid: Int,
    val expiry_date: String,
    val product_price: ProductPrice?
)

data class ProductPrice(
    val day: Double = 0.0,
    val week: Double = 0.0,
    val month: Double = 0.0
)

data class UserConfigRequest(
    val token: String
)

data class UserConfigResponse(
    val code: Int,
    val msg: String,
    val data: UserConfigData?
)

data class UserConfigData(
    val uid: Int,
    val account: String,
    val device_name: String,
    val room_id: String,
    val relay_server: String,
    val relay_port: Int,
    val relay_protocol: String
)

// WebSocket message structures
data class WSMessage(
    @SerializedName("msg_type")
    val msgType: String,
    @SerializedName("channel_id")
    val channelId: Int,
    @SerializedName("data")
    val data: String,
    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis()
)

data class NfcInfo(
    @SerializedName("apdu_command")
    val apduCommand: String,
    @SerializedName("apdu_response")
    val apduResponse: String?,
    @SerializedName("status")
    val status: String,
    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis()
)

// Retrofit API Service
interface ApiService {
    
    @POST("/api/user_login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
    
    @POST("/api/user_config")
    suspend fun getUserConfig(@Body request: UserConfigRequest): UserConfigResponse
    
    @GET("/api/health")
    suspend fun healthCheck(): HealthResponse
}

data class HealthResponse(
    val status: String,
    val timestamp: Long
)

// Channel IDs for WebSocket communication
object ChannelIds {
    const val FETCH_CHANNEL = 0
    const val SEND_CHANNEL = 1
    const val CARD_INFO_CHANNEL = 2
    const val DEVICE_INFO_CHANNEL = 3
    const val PAYMENT_CHANNEL = 4
    const val STATUS_CHANNEL = 5
    const val LOG_CHANNEL = 6
    const val ADMIN_CHANNEL = 7
}
