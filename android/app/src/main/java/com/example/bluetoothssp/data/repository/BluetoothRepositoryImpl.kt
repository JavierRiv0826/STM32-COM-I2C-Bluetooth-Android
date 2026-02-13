package com.example.bluetoothssp.data.repository

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.annotation.RequiresPermission
import com.example.bluetoothssp.data.bluetooth.Stm32Data
import com.example.bluetoothssp.domain.model.BluetoothDeviceModel
import com.example.bluetoothssp.domain.model.ConnectionState
import com.example.bluetoothssp.domain.model.ScanState
import com.example.bluetoothssp.domain.repository.BluetoothRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import java.io.IOException
import java.io.OutputStream

@Singleton
class BluetoothRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : BluetoothRepository {

    private val bluetoothAdapter: BluetoothAdapter? =
        BluetoothAdapter.getDefaultAdapter()

    private val _discoveredDevices =
        MutableSharedFlow<BluetoothDeviceModel>()

    override val discoveredDevices: SharedFlow<BluetoothDeviceModel> =
        _discoveredDevices.asSharedFlow()

    private val _scanState =
        MutableStateFlow<ScanState>(ScanState.Idle)

    override val scanState: StateFlow<ScanState> =
        _scanState.asStateFlow()

    private val foundDevices = mutableSetOf<String>()

    private var receiver: BroadcastReceiver? = null

    private var socket: BluetoothSocket? = null

    //Connection

    private val _connectionState =
        MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

    override val connectionState: StateFlow<ConnectionState> =
        _connectionState.asStateFlow()

    private val SPP_UUID: UUID =
        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    //Reading

    private val _incomingData = MutableSharedFlow<Stm32Data>()
    override val incomingData = _incomingData.asSharedFlow()

    private var readerJob: Job? = null

    private val SYNC1 = 0xAA
    private val SYNC2 = 0x55

    private val STATE_SYNC1 = 0
    private val STATE_SYNC2 = 1
    private val STATE_LEN = 2
    private val STATE_DATA = 3
    private val STATE_CRC_L = 4
    private val STATE_CRC_H = 5

    private var state = STATE_SYNC1
    private var length = 0
    private val dataBuffer = mutableListOf<Int>()
    private var index = 0
    private var crcLow = 0

    //Write

    private var outputStream: OutputStream? = null


    // ---------------------------
    // Paired Devices
    // ---------------------------

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun getPairedDevices(): List<BluetoothDeviceModel> {

        val bondedDevices = bluetoothAdapter?.bondedDevices ?: emptySet()

        return bondedDevices.map {
            BluetoothDeviceModel(
                name = it.name ?: "Unknown Device",
                address = it.address
            )
        }
    }

    // ---------------------------
    // Start Discovery
    // ---------------------------

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    override fun startDiscovery() {

        val adapter = bluetoothAdapter ?: return

        if (adapter.isDiscovering) {
            adapter.cancelDiscovery()
        }

        foundDevices.clear()
        _scanState.value = ScanState.Scanning

        registerReceiver()

        try {
            val started = adapter.startDiscovery()
            Log.d("BT_DEBUG", "Discovery started: $started")

            if (!started) {
                _scanState.value =
                    ScanState.Error("Failed to start discovery")
                return
            }

            CoroutineScope(Dispatchers.IO).launch {
                delay(12000)
                stopDiscovery()
            }

        } catch (_: SecurityException) {
            _scanState.value =
                ScanState.Error("Bluetooth permission denied")
        }
    }

    // ---------------------------
    // Stop Discovery
    // ---------------------------

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    override fun stopDiscovery() {

        bluetoothAdapter?.cancelDiscovery()

        try {
            receiver?.let {
                context.unregisterReceiver(it)
            }
        } catch (_: Exception) {
        }

        receiver = null
        _scanState.value = ScanState.Finished
    }

    // ---------------------------
    // Receiver
    // ---------------------------

    private fun registerReceiver() {

        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {

                if (intent?.action == BluetoothDevice.ACTION_FOUND) {

                    val device: BluetoothDevice? =
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)

                    device?.let {

                        try {
                            if (foundDevices.add(it.address)) {

                                val model = BluetoothDeviceModel(
                                    name = it.name ?: "Unknown Device",
                                    address = it.address
                                )

                                CoroutineScope(Dispatchers.IO).launch {
                                    _discoveredDevices.emit(model)
                                }

                                Log.d("BT_DEBUG",
                                    "Device found: ${model.name} - ${model.address}")
                            }
                        }catch (_: SecurityException) {

                        }

                    }
                }
            }
        }

        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        context.registerReceiver(receiver, filter)
    }

    // ---------------------------
    // Connect
    // ---------------------------

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    override suspend fun connect(address: String) {

        val adapter = bluetoothAdapter ?: return

        _connectionState.value = ConnectionState.Connecting

        try {

            val tmpSocket = withContext(Dispatchers.IO) {

                stopDiscovery()

                val device = adapter.getRemoteDevice(address)

                val socket =
                    device.createRfcommSocketToServiceRecord(SPP_UUID)

                adapter.cancelDiscovery()

                socket.connect()

                socket
            }

            socket = tmpSocket
            _connectionState.value = ConnectionState.Connected
            startReading()

        } catch (_: IOException) {

            socket?.close()
            socket = null

            _connectionState.value =
                ConnectionState.Error("Connection failed")
        }
    }

    override fun disconnect() {

        try {
            socket?.close()
            readerJob?.cancel()
            readerJob = null
        } catch (_: IOException) {
        }

        socket = null
        _connectionState.value = ConnectionState.Disconnected
    }

    // ---------------------------
    // Read
    // ---------------------------

    private fun startReading() {

        val inputStream = socket?.inputStream ?: return
        outputStream = socket?.outputStream

        readerJob = CoroutineScope(Dispatchers.IO).launch {

            val buffer = ByteArray(64)

            while (isActive && socket != null) {

                try {
                    val bytesRead = inputStream.read(buffer)

                    if (bytesRead > 0) {
                        for (i in 0 until bytesRead) {
                            parseByte(buffer[i])
                        }
                    }

                } catch (_: Exception) {
                    break
                }
            }
        }
    }

    private fun parseByte(byte: Byte) {

        val b = byte.toInt() and 0xFF

        when (state) {

            STATE_SYNC1 -> {
                if (b == SYNC1) {
                    state = STATE_SYNC2
                }
            }

            STATE_SYNC2 -> {
                if (b == SYNC2) {
                    state = STATE_LEN
                } else {
                    resetParser()
                }
            }

            STATE_LEN -> {
                length = b
                dataBuffer.clear()
                index = 0
                state = STATE_DATA
            }

            STATE_DATA -> {
                dataBuffer.add(b)
                index++
                if (index >= length) {
                    state = STATE_CRC_L
                }
            }

            STATE_CRC_L -> {
                crcLow = b
                state = STATE_CRC_H
            }

            STATE_CRC_H -> {
                val receivedCrc = crcLow or (b shl 8)

                val calculatedCrc = crc16(
                    listOf(length) + dataBuffer
                )

                if (receivedCrc == calculatedCrc) {
                    handleFrame(dataBuffer)
                }

                resetParser()
            }
        }
    }

    private fun resetParser() {
        state = STATE_SYNC1
        dataBuffer.clear()
        index = 0
    }

    private fun crc16(data: List<Int>): Int {

        var crc = 0xFFFF

        for (b in data) {
            crc = crc xor (b shl 8)
            repeat(8) {
                crc = if (crc and 0x8000 != 0) {
                    (crc shl 1) xor 0x1021
                } else {
                    crc shl 1
                }
                crc = crc and 0xFFFF
            }
        }

        return crc
    }

    private fun handleFrame(data: List<Int>) {

        val msgType = data[0]
        val payload = data
            .drop(1)
            .map { it.toByte() }
            .toByteArray()


        if (msgType == 1 && payload.size == 18) {

            val buffer = java.nio.ByteBuffer
                .wrap(payload)
                .order(java.nio.ByteOrder.LITTLE_ENDIAN)

            val bmpTemp = buffer.int / 100f
            val bmpPressure = buffer.int.toUInt()
            val bmpAltitude = buffer.int / 100f
            val ahtTemp = buffer.int / 100f
            val ahtHumidity = buffer.short.toUShort().toFloat() / 100f

            val parsed = Stm32Data(
                bmpTemp,
                bmpPressure,
                bmpAltitude,
                ahtTemp,
                ahtHumidity
            )

            CoroutineScope(Dispatchers.Main).launch {
                _incomingData.emit(parsed)
            }
        }
    }

    // ---------------------------
    // Write
    // ---------------------------

    override suspend fun send(data: ByteArray) {
        try {
            outputStream?.write(data)
            outputStream?.flush()
        } catch (e: IOException) {
            _connectionState.emit(
                ConnectionState.Error("Write failed: ${e.message}")
            )
        }
    }


}