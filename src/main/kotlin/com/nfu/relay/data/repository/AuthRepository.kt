package com.nfu.relay.data.repository

import com.nfu.relay.network.ApiService
import com.nfu.relay.network.LoginRequest
import com.nfu.relay.network.LoginResponse
import com.nfu.relay.network.UserConfigRequest
import com.nfu.relay.network.UserConfigResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService
) {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val _userConfig = MutableStateFlow<UserConfigState>(UserConfigState.Idle)
    val userConfig: StateFlow<UserConfigState> = _userConfig

    private var currentToken: String? = null
    private var currentUid: Int? = null

    suspend fun login(
        account: String,
        password: String,
        uuid: String
    ): Result<LoginResponse> {
        return try {
            _loginState.value = LoginState.Loading
            
            val request = LoginRequest(
                account = account,
                password = password,
                uuid = uuid
            )
            
            Timber.d("Attempting login for account: $account")
            val response = apiService.login(request)
            
            if (response.code == 1 && response.data != null) {
                currentToken = response.data.token
                currentUid = response.data.uid
                _loginState.value = LoginState.Success(response)
                Timber.d("Login successful for UID: ${response.data.uid}")
                Result.success(response)
            } else {
                _loginState.value = LoginState.Error(response.msg ?: "Unknown error")
                Timber.e("Login failed: ${response.msg}")
                Result.failure(Exception(response.msg))
            }
        } catch (e: Exception) {
            _loginState.value = LoginState.Error(e.message ?: "Unknown error")
            Timber.e(e, "Login exception")
            Result.failure(e)
        }
    }

    suspend fun getUserConfig(): Result<UserConfigResponse> {
        return try {
            _userConfig.value = UserConfigState.Loading
            
            val token = currentToken ?: return Result.failure(Exception("No token available"))
            val request = UserConfigRequest(token = token)
            
            Timber.d("Fetching user config")
            val response = apiService.getUserConfig(request)
            
            if (response.code == 1 && response.data != null) {
                _userConfig.value = UserConfigState.Success(response)
                Timber.d("User config fetched successfully")
                Result.success(response)
            } else {
                _userConfig.value = UserConfigState.Error(response.msg ?: "Unknown error")
                Timber.e("Failed to fetch user config: ${response.msg}")
                Result.failure(Exception(response.msg))
            }
        } catch (e: Exception) {
            _userConfig.value = UserConfigState.Error(e.message ?: "Unknown error")
            Timber.e(e, "User config exception")
            Result.failure(e)
        }
    }

    fun getToken(): String? = currentToken
    
    fun getUid(): Int? = currentUid

    fun logout() {
        currentToken = null
        currentUid = null
        _loginState.value = LoginState.Idle
        _userConfig.value = UserConfigState.Idle
        Timber.d("Logged out")
    }

    fun isLoggedIn(): Boolean = currentToken != null
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val response: LoginResponse) : LoginState()
    data class Error(val message: String) : LoginState()
}

sealed class UserConfigState {
    object Idle : UserConfigState()
    object Loading : UserConfigState()
    data class Success(val response: UserConfigResponse) : UserConfigState()
    data class Error(val message: String) : UserConfigState()
}
