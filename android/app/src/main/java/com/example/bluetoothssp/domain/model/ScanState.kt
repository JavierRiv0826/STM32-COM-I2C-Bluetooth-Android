package com.example.bluetoothssp.domain.model

sealed class ScanState {
    object Idle : ScanState()
    object Scanning : ScanState()
    object Finished : ScanState()
    data class Error(val message: String) : ScanState()
}