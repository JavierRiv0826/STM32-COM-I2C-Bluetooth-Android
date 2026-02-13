package com.example.bluetoothssp.data.bluetooth

data class Stm32Data(
    val bmpTemp: Float,
    val bmpPressure: UInt,
    val bmpAltitude: Float,
    val ahtTemp: Float,
    val ahtHumidity: Float
)