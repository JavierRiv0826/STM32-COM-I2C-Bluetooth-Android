package com.example.bluetoothssp.domain.usecase

import com.example.bluetoothssp.data.protocol.Stm32CommandBuilder
import com.example.bluetoothssp.domain.repository.BluetoothRepository
import javax.inject.Inject

class SendStreamOnUseCase @Inject constructor(
    private val repository: BluetoothRepository
) {
    suspend operator fun invoke() {
        repository.send(
            Stm32CommandBuilder.streamOn()
        )
    }
}

class SendStreamOffUseCase @Inject constructor(
    private val repository: BluetoothRepository
) {
    suspend operator fun invoke() {
        repository.send(
            Stm32CommandBuilder.streamOff()
        )
    }
}

class SendSetRateUseCase @Inject constructor(
    private val repository: BluetoothRepository
) {
    suspend operator fun invoke(rateMs: Int) {
        repository.send(
            Stm32CommandBuilder.setRate(rateMs)
        )
    }
}
