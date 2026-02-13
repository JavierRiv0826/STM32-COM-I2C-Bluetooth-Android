package com.example.bluetoothssp.presentation.connection

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.bluetoothssp.domain.model.ConnectionState

@Composable
fun ConnectionScreen(
    address: String,
    onBack: () -> Unit,
    viewModel: ConnectionViewModel = hiltViewModel()
) {

    val connectionState by viewModel.connectionState.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.connect(address)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Device: $address",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (connectionState) {

            is ConnectionState.Connecting -> {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Connecting...")
            }

            is ConnectionState.Connected -> {

                Text("✅ Connected")

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.disconnect()
                        onBack()
                    }
                ) {
                    Text("Disconnect")
                }

                Spacer(modifier = Modifier.height(16.dp))

                telemetry?.let { data ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text("BMP Temperature: ${data.bmpTemp} °C")
                            Text("Pressure: ${data.bmpPressure} Pa")
                            Text("Altitude: ${data.bmpAltitude} m")

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("AHT Temperature: ${data.ahtTemp} °C")
                            Text("Humidity: ${data.ahtHumidity} %")
                        }
                    }
                } ?: Text("Waiting for data...")

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(onClick = { viewModel.streamOn() }) {
                        Text("Stream ON")
                    }

                    Button(onClick = { viewModel.streamOff() }) {
                        Text("Stream OFF")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                var rateInput by remember { mutableStateOf("") }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = { rateInput = it },
                        label = { Text("Rate (ms)") },
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            rateInput.toIntOrNull()?.let {
                                viewModel.setRate(it)
                            }
                            rateInput = ""
                        }
                    ) {
                        Text("Set")
                    }
                }

            }

            is ConnectionState.Error -> {
                Text("❌ Connection Failed")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    (connectionState as ConnectionState.Error).message
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        viewModel.connect(address)
                    }
                ) {
                    Text("Retry")
                }
            }

            is ConnectionState.Disconnected -> {
                Text("Disconnected")
            }
        }
    }
}