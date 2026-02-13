package com.example.bluetoothssp.domain.repository

import com.example.bluetoothssp.data.bluetooth.Stm32Data
import com.example.bluetoothssp.domain.model.BluetoothDeviceModel
import com.example.bluetoothssp.domain.model.ConnectionState
import com.example.bluetoothssp.domain.model.ScanState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface BluetoothRepository {

    val scanState: StateFlow<ScanState>

    val discoveredDevices: SharedFlow<BluetoothDeviceModel>

    val connectionState: StateFlow<ConnectionState>

    val incomingData: SharedFlow<Stm32Data>

    fun getPairedDevices(): List<BluetoothDeviceModel>

    fun startDiscovery()

    fun stopDiscovery()

    suspend fun connect(address: String)
    fun disconnect()

    suspend fun send(data: ByteArray)
}

