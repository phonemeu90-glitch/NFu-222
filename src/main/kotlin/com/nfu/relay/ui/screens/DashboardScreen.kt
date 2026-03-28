package com.nfu.relay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.nfu.relay.R
import com.nfu.relay.ui.viewmodel.DashboardViewModel
import com.nfu.relay.network.ConnectionState

@Composable
fun DashboardScreen(
    navController: NavHostController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val connectionState = viewModel.connectionState.collectAsState()
    val rooms = viewModel.rooms.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dashboard_title)) },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Connection Status Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.dashboard_status),
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val (statusText, statusColor) = when (connectionState.value) {
                                ConnectionState.Connected -> {
                                    stringResource(R.string.dashboard_connected) to MaterialTheme.colorScheme.primary
                                }
                                ConnectionState.Connecting -> {
                                    "Connecting..." to MaterialTheme.colorScheme.tertiary
                                }
                                ConnectionState.Disconnected -> {
                                    stringResource(R.string.dashboard_disconnected) to MaterialTheme.colorScheme.error
                                }
                                is ConnectionState.Error -> {
                                    "Error" to MaterialTheme.colorScheme.error
                                }
                            }
                            
                            Surface(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(statusColor),
                                shape = MaterialTheme.shapes.small,
                                color = statusColor
                            ) {}
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = statusColor
                            )
                        }
                    }
                }
            }

            // Rooms Section
            item {
                Text(
                    text = stringResource(R.string.dashboard_rooms),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(rooms.value.size) { index ->
                val room = rooms.value[index]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Room: ${room.id}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Devices: ${room.deviceCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        Button(
                            onClick = { navController.navigate("relay") }
                        ) {
                            Text(stringResource(R.string.dashboard_join_room))
                        }
                    }
                }
            }

            // Create Room Button
            item {
                Button(
                    onClick = { viewModel.createRoom() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(top = 16.dp)
                ) {
                    Text(stringResource(R.string.dashboard_create_room))
                }
            }
        }
    }
}

data class RoomItem(
    val id: String,
    val deviceCount: Int
)
