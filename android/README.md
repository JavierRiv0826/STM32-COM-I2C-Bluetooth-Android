# 📱 Android SSP Bluetooth (Jetpack Compose)

A real-time Bluetooth telemetry application built with **Kotlin + Jetpack Compose** that communicates with an STM32 device using a custom binary protocol with CRC16 validation.

---
## ✨ Features
This project implements a full bidirectional protocol including:

- ᚼᛒ Bidirectional Bluetooth communication
- 📥 Real-time telemetry streaming
- 📤 Command transmission (Stream ON/OFF, Set sampling Rate)
- 🔐 CRC16-CCITT frame validation
- 🧠 Clean Architecture (MVVM)
- 🔄 Reactive UI with StateFlow & SharedFlow
- 💉 Hilt dependency injection
---
## 🧩 System Overview

### Architecture Flow

STM32 → Bluetooth SPP → Android InputStream → Frame Parser → SharedFlow → ViewModel → Compose UI

The app uses a custom binary protocol identical to the Python CLI tool version.

---

## 📦 Protocol Specification

### Frame Format

| Field    | Size | Description                         |
|----------|------|-------------------------------------|
| SYNC1    | 1    | 0xAA                                |
| SYNC2    | 1    | 0x55                                |
| LENGTH   | 1    | Number of bytes (msgType + payload) |
| MSG TYPE | 1    | Message identifier                  |
| PAYLOAD  | N    | Optional                            |
| CRC LOW  | 1    | CRC16-CCITT                         |
| CRC HIGH | 1    | CRC16-CCITT                         |

### CRC

CRC16-CCITT (Polynomial 0x1021, Initial value 0xFFFF)

---

## 📡 Telemetry Message (Type 0x01)

Payload (18 bytes, little-endian):

```
<iIiiH
```

| Field           | Type   | Description      |
|-----------------|--------|------------------|
| bmp_temp_x100   | int32  | Temperature ×100 |
| bmp_pressure_pa | uint32 | Pressure in Pa   |
| bmp_alt_x100    | int32  | Altitude ×100    |
| aht_temp_x100   | int32  | Temperature ×100 |
| aht_hum_x100    | uint16 | Humidity ×100    |

---

## 📤 Commands

| Command    | Type | Description            |
|------------|------|------------------------|
| Stream ON  | 0x02 | Start telemetry        |
| Stream OFF | 0x03 | Stop telemetry         |
| Set Rate   | 0x04 | Set sampling rate (ms) |

Set Rate payload:
```
[rate_high_byte, rate_low_byte]
```

---

## 🏗️ Project Architecture

This project follows Clean Architecture principles:

```
com.example.bluetoothssp
│
├── data
│   ├── bluetooth
│   │     Stm32Data.kt
│   ├── protocol
│   │     Stm32CommandBuilder.kt
│   └── repository
│         BluetoothRepositoryImpl.kt
│
├── domain
│   ├── model
│   │     BluetoothDeviceModel.kt
│   │     ConnectionState.kt
│   │     ScanState.kt
│   ├── repository
│   │     BluetoothRepository.kt
│   └── usecase
│         ConnectToDeviceUseCase.kt
│         SendStream.kt
│
├── presentation
│   ├── connection
│   │     ConnectionScreen.kt
│   │     ConnectionViewModel.kt
│   ├── screen
│   │     ScanScreen.kt
│   └── viewmodel
│         AppModule.kt
│         ScanViewModel.kt
│
└── MainActivity.kt

```

### Reactive Flow

- `SharedFlow<Stm32Data>` → Incoming telemetry stream
- `StateFlow<ConnectionState>` → Connection status
- Compose automatically recomposes when state changes

---

## 🧠 How It Works

1. The app connects to the selected Bluetooth device using Bluetooth Classic (SPP).
2. When the connection is initiated:
    * Discovery is cancelled to speed up connection.
    * An RFCOMM socket is created using the device UUID.
    * The socket connection is established.
3. After connection is successful:
    * The InputStream is opened for receiving telemetry data.
    * The OutputStream is opened for sending commands.
    * The connection state is updated using StateFlow.
4. A background coroutine continuously reads bytes from the InputStream.
5. Incoming bytes are processed by a state machine parser:
    * SYNC1 (0xAA) is detected
    * SYNC2 (0x55) is detected
    * LENGTH byte is read
    * Payload is collected
    * CRC16-CCITT is validated
6. If the CRC is valid:
    * The frame is decoded into structured telemetry data.
    * The parsed data is emitted through a SharedFlow.
7. The ViewModel collects telemetry data and exposes it as a StateFlow.
8. Jetpack Compose observes the StateFlow and automatically recomposes the UI when new telemetry arrives.
9. When the user presses control buttons:
    * A binary frame is built (SYNC + LENGTH + TYPE + PAYLOAD + CRC).
    * The frame is written to the Bluetooth OutputStream.
    * The STM32 receives and processes the command.

## 🛠 Requirements

* Android 8.0 (API 26) or higher
* Bluetooth Classic (SPP)
* Bluetooth SPP module (e.g., HC-05 configured for 9600 baud)
* STM32 firmware implementing the same protocol (STM32-bluepill)

---

## ▶️ How to Run

Clone the repository:
```bash
git clone https://github.com/JavierRiv0826/STM32-COM-I2C-Bluetooth-Android.git
```
1. Open the project in Android Studio
2. Run the app on a physical Android device (Android 8.0+).
    * ⚠️ Bluetooth Classic does not work on emulators.
3. Pair your phone with the STM32 Bluetooth module:
   * Open Android Bluetooth settings
   * Find your device (e.g., HC-05 / HC-06 / BT module)
   * Pair using the default PIN (usually 1234 or 0000)
4. Open the app and select the paired device.
5. Press Connect.
6. Once connected:
    * Press Stream ON → Telemetry starts
    * Enter a value and press Set → Sampling rate updates
    * Press Stream OFF → Telemetry stops
7. Disconnect when finished.

---

## 📄 License

This project is licensed under the **MIT License**.

You are free to use, modify, and distribute it.

---

## 👨‍💻 Author
**Javier Rivera**  
GitHub: *JavierRiv0826*