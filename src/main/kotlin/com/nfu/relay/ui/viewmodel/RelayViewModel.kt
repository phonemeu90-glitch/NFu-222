package com.nfu.relay.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.nfu.relay.data.repository.RelayRepository
import com.nfu.relay.network.ConnectionState
import dagger.hilt.android.lifecycle.HiltViewModel
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class RelayViewModel @Inject constructor(
    private val relayRepository: RelayRepository
) : ViewModel() {

    val connectionState: StateFlow<ConnectionState> = relayRepository.connectionState
    
    private val _apduLogs = MutableStateFlow<List<String>>(emptyList())
    val apduLogs: StateFlow<List<String>> = _apduLogs

    private val _isHceActive = MutableStateFlow(true)
    val isHceActive: StateFlow<Boolean> = _isHceActive

    private val _roomId = MutableStateFlow("Room-${UUID.randomUUID().toString().take(8)}")
    val roomId: StateFlow<String> = _roomId

    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    init {
        viewModelScope.launch {
            relayRepository.incomingMessages.collect { message ->
                addLog("Received: $message")
            }
        }
    }

    fun connect() {
        viewModelScope.launch {
            try {
                relayRepository.connect(_roomId.value)
                addLog("Connected to room: ${_roomId.value}")
            } catch (e: Exception) {
                Timber.e(e, "Error connecting")
                addLog("Error: ${e.message}")
            }
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            relayRepository.disconnect()
            addLog("Disconnected")
        }
    }

    fun clearLogs() {
        _apduLogs.value = emptyList()
    }

    private fun addLog(message: String) {
        val timestamp = dateFormat.format(Date())
        val logEntry = "[$timestamp] $message"
        _apduLogs.value = (_apduLogs.value + logEntry).takeLast(100) // Keep last 100 logs
    }
}
