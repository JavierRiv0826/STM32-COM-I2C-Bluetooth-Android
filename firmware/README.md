# 🌡️ STM32 Bluetooth Environmental Monitor

📌 Description<br>
A modular embedded systems project built on the STM32F103C6T6 (Blue Pill) featuring I2C-based environmental sensing (BMP280 for pressure/temperature and AHT20 for humidity/temperature) and Bluetooth data streaming through a custom binary communication protocol with DMA-driven UART reception.

The firmware is structured using a layered architecture:
* Sensor Drivers (I2C)
* Protocol Layer (Custom FSM-based parser)
* Transport Layer (UART + DMA Circular)
* Application Layer (Command-driven control)

This project demonstrates clean embedded design, non-blocking communication, and scalable firmware architecture.

---
## 🚀 Features
### 🌡️ I2C Environmental Sensors
* ✔ BMP280 → Pressure + Temperature
* ✔ AHT20 → Humidity + Temperature
* ✔ Shared I2C bus
* ✔ Modular sensor drivers (.c / .h)

### 📡 UART + DMA (Bluetooth HC-05)
* ✔ USART1 communication
* ✔ DMA RX in circular mode
* ✔ Non-blocking byte extraction
* ✔ Continuous streaming support

### 📦 Custom Binary Protocol
* ✔ Finite State Machine (FSM) parser
* ✔ Frame builder
* ✔ XOR checksum validation
* ✔ Command-based communication

### 🧠 Application Layer
* ✔ Stream enable / disable
* ✔ Adjustable sample rate
* ✔ Command handling abstraction
* ✔ Clean separation from transport & protocol

---
# ⚙️ STM32CubeMX Configuration
## 🔄 Clock
* HSE = 8 MHz
* PLL ×9 → SYSCLK = 72 MHz
* AHB = 72 MHz
* APB1 = 36 MHz
* APB2 = 72 MHz

## 🔗 I2C1 (Sensors)
* Mode: I2C
* Speed: 100 kHz
* Addressing: 7-bit
* SDA → PB7
* SCL → PB6 <br>

## 🔗 USART1 (HC-05)
* Mode: Asynchronous
* Baudrate: 9600 / 115200
* Word length: 8 bits
* Stop bits: 1
* Parity: None
* DMA RX: Enabled (Circular mode)

## 🔁 DMA
* USART1_RX → Circular mode
* Memory increment enabled
* Peripheral increment disabled
* Allows continuous reception without CPU blocking.

## ↔️ GPIO
* PB7 → SDA
* PB6 → SCL
* PC13 → Output (LED)
* PA10 (USART1_RX) → TX (HC-05)
* PA9  (USART1_TX) → RX (HC-05)

---
## 🔌 Wiring (I2C1 → BMP280, AHT20)
| Sensor | STM32F103 |
|--------|-----------|
| SDA    | PB7       |
| SCL    | PB6       |
| VCC    | 3.3V      |
| GND    | GND       |
> Both sensors share the same bus. <br>
>`⚠️ 4.7kΩ pull-up resistors required on SDA and SCL.`

## 🔌 Wiring (UART → HC-05 Bluetooth)
| HC-05 | STM32F103        |
|-------|------------------|
| VCC   | 5V               |
| GND   | GND              |
| TXD   | PA10 (USART1_RX) |
| RXD   | PA9  (USART1_TX) |
| EN    | Not used         |
> ⚠️ Use a voltage divider on STM32 TX → HC-05 RX if required.

---
## 📦 Sensors Overview
### BMP280 – Pressure & Temperature
* Interface: I2C
* Address: 0x76 / 0x77
* Pressure resolution: up to 20-bit
* Temperature resolution: 16-bit

Used values in streaming:
* Pressure (Pa) → uint32_t
* Temperature (°C ×100) → int16_t

### AHT20 – Humidity & Temperature
* Interface: I2C
* Address: 0x38
* Factory calibrated
* Digital humidity & temperature sensor

Used values in streaming:
* Humidity (% ×100) → uint16_t
* Temperature (°C ×100) → int16_t

---
## 📦 Frame Format

`All communication follows the binary protocol defined in /protocol/protocol.md.`
```bash
| 0xAA | 0x55 | LEN | TYPE | PAYLOAD | CRC_L | CRC_H |
```
| Field   | Size | Description                         |
|---------|------|-------------------------------------|
| SOF1    | 1B   | 0xAA                                |
| SOF2    | 1B   | 0x55                                |
| LEN     | 1B   | Length of TYPE + PAYLOAD            |
| TYPE    | 1B   | Message type                        |
| PAYLOAD | N    | Message payload                     |
| CRC16   | 2B   | CRC-16-CCITT (LEN + TYPE + PAYLOAD) |

## 🔐 CRC16 Algorithm
The tool uses:
* CRC-16-CCITT
* Polynomial: 0x1021
* Initial value: 0xFFFF

## 📜 Command List

| Command         | Value | Description           |
|-----------------|-------|-----------------------|
| CMD_SENSOR_DATA | 0x01  | Sensor data frame     |
| CMD_STREAM_ON   | 0x02  | Enable streaming      |
| CMD_STREAM_OFF  | 0x03  | Disable streaming     |
| CMD_SET_RATE    | 0x04  | Set sample rate (ms)  |

This matches Python/Android implementation.

## 📡 Sensor Streaming Payload (8 Bytes)

When streaming is enabled, the payload contains:

| Field           | Type   | Unit    |
|-----------------|--------|---------|
| BMP280 Temp     | int16  | °C ×100 |
| BMP280 Pressure | uint32 | Pa      |
| BMP280 Altitude | int16  | m ×100  |
| AHT20 Temp      | int16  | °C ×100 |
| AHT20 Humidity  | uint16 | % ×100  |

---
## 🏗 Firmware Architecture
```bash
+-----------------------------+
| Application Layer (app.c)   |
| - Command handling          |
| - Stream state              |
| - Sample rate control       |
| - Sensor aggregation        |
+-----------------------------+
              ↓
+-----------------------------+
| Sensor Drivers              |
| - bmp280.c                  |
| - aht20.c                   |
+-----------------------------+
              ↓
+-----------------------------+
| Protocol Layer              |
| - Frame builder             |
| - Frame parser (FSM)        |
+-----------------------------+
              ↓
+-----------------------------+
| Transport Layer             |
| - UART + DMA (HC-05)        |
| - Circular RX buffer        |
+-----------------------------+
```
main.c only orchestrates modules — no business logic inside.

---
## 🗂 Project Structure

```bash
project/
├── app/
│   ├── app.c
│   ├── app.h
│   ├── protocol.c
│   └── protocol.h
│
├── drivers/
│   ├── hc05/
│   │   ├── hc05.c
│   │   └── hc05.h
│   │
│   ├── bmp280/
│   │   ├── bmp280.c
│   │   └── bmp280.h
│   │
│   └── aht20/
│       ├── aht20.c
│       └── aht20.h
│
├── modules/
│   ├── ring_buffer.c
│   └── ring_buffer.h
│
├── utils/
│   ├── crc16.c
│   └── crc16.h
│
├── Core/              
│   ├── Inc/
│   │   └── main.h
│   └── Src/
│       └── main.c
│
└── STM32CubeIDE files
```

---
## 💡 How to Run 🧪

### 1. Clone the Repository
```bash
git clone https://github.com/JavierRiv0826/STM32-COM-I2C-Bluetooth-Android.git
```
### 2. Open in STM32CubeIDE
* File → Open Projects from File System
* Select the project folder

### 3. Build the Project
Press **Ctrl + B**  
or  
Project → Build Project

### 4. Flash the Microcontroller
* Connect ST-Link or USB-to-Serial (bootloader mode)
* Press **Debug** or **Run*

### 5. Connect via Bluetooth
### 6. Pair HC-05
### 7. Use Android App or Python tool
### 8. Enable streaming
### 9. Monitor environmental data in real-time

---
## 🧩 Hardware Overview

### **Microcontroller**
* STM32F103C6
* ARM Cortex-M3 @ 72 MHz
* 32 KB Flash, 10 KB RAM

## 🛠 Development Tools
* **STM32CubeIDE**
* **STM32CubeMX**
* **Android Studio**
* **Python 3**
* **Git & GitHub**

---

## 👤 Author
**Javier Rivera**  
GitHub: *JavierRiv0826*
