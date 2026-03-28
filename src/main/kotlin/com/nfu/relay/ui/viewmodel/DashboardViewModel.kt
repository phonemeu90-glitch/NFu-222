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
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val relayRepository: RelayRepository
) : ViewModel() {

    val connectionState: StateFlow<ConnectionState> = relayRepository.connectionState
    
    private val _rooms = MutableStateFlow<List<RoomData>>(emptyList())
    val rooms: StateFlow<List<RoomData>> = _rooms

    init {
        viewModelScope.launch {
            loadRooms()
        }
    }

    private suspend fun loadRooms() {
        try {
            val roomList = relayRepository.getAvailableRooms()
            _rooms.value = roomList.map { 
                RoomData(
                    id = it.id,
                    deviceCount = it.deviceCount
                )
            }
        } catch (e: Exception) {
            Timber.e(e, "Error loading rooms")
        }
    }

    fun createRoom() {
        viewModelScope.launch {
            try {
                relayRepository.createRoom()
                loadRooms()
            } catch (e: Exception) {
                Timber.e(e, "Error creating room")
            }
        }
    }
}

data class RoomData(
    val id: String,
    val deviceCount: Int
)
