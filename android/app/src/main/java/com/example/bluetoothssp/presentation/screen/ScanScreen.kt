package com.example.bluetoothssp.presentation.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.bluetoothssp.domain.model.ScanState
import com.example.bluetoothssp.presentation.viewmodel.ScanViewModel

@Composable
fun ScanScreen(
    viewModel: ScanViewModel,
    onDeviceSelected: (String) -> Unit
) {

    val devices by viewModel.devices.collectAsState()
    val scanState by viewModel.scanState.collectAsState()

    val (hasPermission, requestPermission) =
        rememberBluetoothPermissionState()

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.loadPairedDevices()
        } else {
            requestPermission()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.startDiscovery() },
            enabled = scanState != ScanState.Scanning
        ) {
            Text("Scan Devices")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (scanState is ScanState.Scanning) {
            CircularProgressIndicator()
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {
            items(devices) { device ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            onDeviceSelected(device.address)
                        }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = device.name ?: "Unknown Device")
                        Text(text = device.address)
                    }
                }
            }
        }
    }
}

@Composable
fun rememberBluetoothPermissionState(): Pair<Boolean, () -> Unit> {

    val context = LocalContext.current

    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    var hasPermission by remember {
        mutableStateOf(
            permissions.all {
                ContextCompat.checkSelfPermission(
                    context,
                    it
                ) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            hasPermission = results.values.all { it }
        }

    val requestPermission = {
        launcher.launch(permissions)
    }

    return Pair(hasPermission, requestPermission)
}
