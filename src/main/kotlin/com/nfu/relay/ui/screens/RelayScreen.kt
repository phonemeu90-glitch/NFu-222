package com.nfu.relay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import com.nfu.relay.ui.viewmodel.RelayViewModel
import com.nfu.relay.network.ConnectionState

@Composable
fun RelayScreen(
    navController: NavHostController,
    viewModel: RelayViewModel = hiltViewModel()
) {
    val connectionState = viewModel.connectionState.collectAsState()
    val apduLogs = viewModel.apduLogs.collectAsState()
    val isHceActive = viewModel.isHceActive.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.relay_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text("←")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // HCE Status Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.relay_hce_status),
                        style = MaterialTheme.typography.titleMedium
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val hceStatus = if (isHceActive.value) {
                            stringResource(R.string.relay_hce_active)
                        } else {
                            stringResource(R.string.relay_hce_inactive)
                        }
                        
                        val hceColor = if (isHceActive.value) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                        
                        Surface(
                            modifier = Modifier
                                .size(12.dp)
                                .background(hceColor),
                            shape = MaterialTheme.shapes.small,
                            color = hceColor
                        ) {}
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Text(
                            text = hceStatus,
                            style = MaterialTheme.typography.bodyMedium,
                            color = hceColor
                        )
                    }
                }
            }

            // Room ID Display
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.relay_room_id),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = viewModel.roomId.value,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // APDU Log Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.relay_apdu_log),
                    style = MaterialTheme.typography.titleMedium
                )
                
                IconButton(
                    onClick = { viewModel.clearLogs() },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.relay_clear_log),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // APDU Log List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.shapes.small
                    )
                    .padding(8.dp)
            ) {
                items(apduLogs.value.size) { index ->
                    val log = apduLogs.value[index]
                    Text(
                        text = log,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.connect() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    enabled = connectionState.value != ConnectionState.Connected
                ) {
                    Text(stringResource(R.string.relay_connect))
                }
                
                Button(
                    onClick = { viewModel.disconnect() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    enabled = connectionState.value == ConnectionState.Connected
                ) {
                    Text(stringResource(R.string.relay_disconnect))
                }
            }
        }
    }
}
