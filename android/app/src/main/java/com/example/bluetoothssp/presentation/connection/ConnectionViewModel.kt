package com.example.bluetoothssp.presentation.connection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetoothssp.data.bluetooth.Stm32Data
import com.example.bluetoothssp.domain.repository.BluetoothRepository
import com.example.bluetoothssp.domain.usecase.ConnectToDeviceUseCase
import com.example.bluetoothssp.domain.usecase.SendSetRateUseCase
import com.example.bluetoothssp.domain.usecase.SendStreamOffUseCase
import com.example.bluetoothssp.domain.usecase.SendStreamOnUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConnectionViewModel @Inject constructor(
    private val connectToDeviceUseCase: ConnectToDeviceUseCase,
    private val sendStreamOnUseCase: SendStreamOnUseCase,
    private val sendStreamOffUseCase: SendStreamOffUseCase,
    private val sendSetRateUseCase: SendSetRateUseCase,
    private val repository: BluetoothRepository
) : ViewModel() {

    val connectionState = repository.connectionState

    private val _telemetry =
        MutableStateFlow<Stm32Data?>(null)

    val telemetry: StateFlow<Stm32Data?> =
        _telemetry.asStateFlow()

    init {
        observeIncomingData()
    }

    private fun observeIncomingData() {
        viewModelScope.launch {
            repository.incomingData.collect { data ->
                _telemetry.value = data
            }
        }
    }

    fun connect(address: String) {
        viewModelScope.launch {
            connectToDeviceUseCase(address)
        }
    }

    fun disconnect() {
        repository.disconnect()
    }

    fun streamOn() {
        viewModelScope.launch {
            sendStreamOnUseCase()
        }
    }

    fun streamOff() {
        viewModelScope.launch {
            sendStreamOffUseCase()
        }
    }

    fun setRate(rate: Int) {
        viewModelScope.launch {
            sendSetRateUseCase(rate)
        }
    }
}