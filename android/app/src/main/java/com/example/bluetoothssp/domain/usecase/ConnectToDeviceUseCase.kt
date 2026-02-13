package com.example.bluetoothssp.domain.usecase

import com.example.bluetoothssp.domain.repository.BluetoothRepository
import javax.inject.Inject

class ConnectToDeviceUseCase @Inject constructor(
    private val repository: BluetoothRepository
) {
    suspend operator fun invoke(address: String) {
        repository.connect(address)
    }
}