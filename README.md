# 📡 Bluetooth Environmental Monitoring System

**I2C Sensors + Bluetooth SPP + Android + Python + Custom Binary Protocol**

A complete cross-platform embedded systems project built around the STM32F103C6T6 (Blue Pill), integrating:
* 🌡️ I2C environmental sensors
* 📡 Bluetooth Classic (SPP) via HC-05
* 📱 Android application (Jetpack Compose)
* 🐍 Python desktop debugging tool
* 📦 Custom binary protocol with CRC16-CCITT

This project demonstrates professional embedded architecture, layered firmware design, real-time telemetry, and cross-platform protocol consistency.

---
## 🧠 System Architecture
```bash
         +------------------+
         |   Android App    |
         |  (Jetpack Compose)
         |     /Python      |
         +------------------+
                    ↑
         Bluetooth SPP (RFCOMM)
                    ↓
         +------------------+
         |     HC-05        |
         +------------------+
                    ↑
                UART + DMA
                    ↓
         +------------------+
         |     STM32        |
         |  I2C + Protocol  |
         +------------------+
                    ↑
               I2C Bus
         +------------------+
         | BMP280 + AHT20   |
         +------------------+
```
---
## 📁 Repository Structure

```bash
/firmware
  └── stm32-bluepill
/android
  └── BluetoothSPP_App
/python
  └── bluetooth_spp_tool
/protocol
  └── protocol.md
README.md
```
Each module implements the same binary protocol, ensuring full compatibility.

---
## 📡 Communication Protocol
Full specification:
>📄 /protocol/protocol.md

### Frame Format

```bash
| 0xAA | 0x55 | LEN | TYPE | PAYLOAD | CRC16 |
```
**Field Description**

| Field   | Size | Description        |
|---------|------|--------------------|
| SOF1    | 1B   | 0xAA               |
| SOF2    | 1B   | 0x55               |
| LEN     | 1B   | Payload length     |
| TYPE    | 1B   | Message identifier |
| PAYLOAD | N    | Variable           |
| CRC16   | 2B   | CRC16-CCITT        |

### CRC Parameters
* Polynomial: 0x1021
* Initial value: 0xFFFF
* No reflection
* MSB first
* CRC calculated over: LEN + TYPE + PAYLOAD

### 📦 Message Types

| TYPE | Direction    | Description       |
|------|--------------|-------------------|
| 0x01 | STM32 → Host | Telemetry         |
| 0x02 | Host → STM32 | Stream ON         |
| 0x03 | Host → STM32 | Stream OFF        |
| 0x04 | Host → STM32 | Set sampling rate |
| 0x05 | STM32 → Host | ACK               |
| 0x06 | STM32 → Host | NACK              |

### 🌡️ Sensor Payload (Telemetry)
Sensors used:
* BMP280 → Pressure + Temperature + Altitude
* AHT20 → Humidity + Temperature

**Telemetry Payload Structure**

| Field        | Type   | Unit    |
|--------------|--------|---------|
| BMP Temp     | int16  | °C ×100 |
| BMP Pressure | uint32 | Pa      |
| BMP Altitude | int16  | m ×100  |
| AHT Temp     | int16  | °C ×100 |
| AHT Humidity | uint16 | % ×100  |

>All values transmitted Big-Endian.

--- 
## 🔧 Firmware (STM32)

>Located in: /firmware/stm32-bluepill

### Architecture Layers
* Application Layer → Stream control, command handling
* Protocol Layer → FSM parser + frame builder
* Transport Layer → UART + DMA Circular
* Drivers → BMP280, AHT20, HC-05
* Utilities → CRC16, Ring buffer
### Key Features
* USART1 + DMA RX (circular mode)
* Non-blocking reception
* Finite State Machine parser
* Modular drivers
* Clean separation of concerns
### Development Tools
* STM32CubeIDE
* STM32CubeMX

---
## 📱 Android Application

>Located in: /android/Bluetooth SSP

Built with:

* Android Studio
* Jetpack Compose
* Kotlin + MVVM + Clean Architecture
### Features
* Bluetooth Classic (SPP) connection
* RFCOMM socket
* Background coroutine byte parser
* SharedFlow telemetry stream
* StateFlow connection state
* Real-time UI recomposition
> `⚠ Requires physical Android device (SPP not supported in emulator).`

---
## 🐍 Python Debug Tool

>Located in: /python/bluetooth_spp_tool

### Features
* Interactive CLI
* RX-only monitoring mode
* Background listener thread
* Thread-safe queue
* CRC16 validation
* Automatic reconnection
* Cross-platform (Windows/Linux/macOS)
### Requirements
```bash
pip install pyserial
```
Before running:
>✔ Pair HC-05 with your PC.

Run
```bash
python bluetooth_spp_tool.py
```
---
## 🔌 Hardware Wiring
### I2C (Sensors)
| STM32 | Sensor |
|-------|--------|
| PB7   | SDA    |
| PB6   | SCL    |
| 3.3V  | VCC    |
| GND   | GND    |
>`⚠ 4.7kΩ pull-ups required.`

### UART (HC-05)
| STM32 | HC-05 |
|-------|-------|
| PA10  | TXD   |
| PA9   | RXD   |
| 5V    | VCC   |
| GND   | GND   |
>`⚠ Use voltage divider if required.`

---
## 🚀 How to Run the Complete System
### Clone the Repository
```bash
git clone https://github.com/JavierRiv0826/STM32-COM-I2C-Bluetooth-Android.git
```
### 1. Flash STM32 firmware.
### 2. Power the board.
### 3. Pair HC-05 with:
   * Android phone OR
   * PC
### 4. Open Android app or Python tool.
### 5. Connect.
### 6. Press Stream ON.
### 7. Monitor telemetry in real time.

---
# 🛠 Development Stack
* STM32 (C)
* Kotlin (Android)
* Python 3
* Git & GitHub
* Bluetooth Classic (SPP)
* I2C
* UART + DMA

---

## 👨‍💻 Author
**Javier Rivera**  
GitHub: *JavierRiv0826*

---

## 📄 License

This project is licensed under the **MIT License**.

You are free to use, modify, and distribute it.