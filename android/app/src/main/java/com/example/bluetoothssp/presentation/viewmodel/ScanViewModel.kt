package com.example.bluetoothssp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetoothssp.domain.model.BluetoothDeviceModel
import com.example.bluetoothssp.domain.repository.BluetoothRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val repository: BluetoothRepository
) : ViewModel() {

    private val deviceList =
        mutableListOf<BluetoothDeviceModel>()

    private val _devices =
        MutableStateFlow<List<BluetoothDeviceModel>>(emptyList())

    val devices: StateFlow<List<BluetoothDeviceModel>> =
        _devices.asStateFlow()

    val scanState = repository.scanState

    init {
        observeDiscoveredDevices()
    }

    private fun observeDiscoveredDevices() {
        viewModelScope.launch {
            repository.discoveredDevices.collect { device ->

                if (deviceList.none { it.address == device.address }) {
                    deviceList.add(device)
                    _devices.value = deviceList.toList()
                }
            }
        }
    }

    fun loadPairedDevices() {
        val paired = repository.getPairedDevices()
        deviceList.clear()
        deviceList.addAll(paired)
        _devices.value = deviceList.toList()
    }

    fun startDiscovery() {
        repository.startDiscovery()
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopDiscovery()
    }
}