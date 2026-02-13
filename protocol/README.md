# 📡 Binary communication Protocol Specification

## 1️⃣ Overview

This document defines the binary communication protocol used in this project.

### The system consists of:
* 🟦 STM32 Bluepill (STM32F103)
* 📱 Android App (Bluetooth SPP)
* 🐍 Python Desktop Tool (Bluetooth Serial)
### Transport layer:
* UART (STM32)
* Bluetooth SPP (HC-05)
### This protocol provides:
* Frame synchronization
* Variable-length payload support
* Command & telemetry separation
* CRC16-CCITT error detection
* Bluetooth-safe framing
---
## 2️⃣ Frame Format
All messages follow this structure:
```bash
| 0xAA | 0x55 | LEN | TYPE | PAYLOAD | CRC16 |
```
### 📦 Field Description

| Field   | Size    | Description                |
|---------|---------|----------------------------|
| SOF1    | 1 byte  | 0xAA                       |
| SOF2    | 1 byte  | 0x55                       |
| LEN     | 1 byte  | Number of bytes in PAYLOAD |
| TYPE    | 1 byte  | Message type               |
| PAYLOAD | N bytes | Variable content           |
| CRC16   | 2 bytes | CRC16-CCITT (MSB first)    | 

SOF (Start of Frame) <br>
CRC is calculated over:
```bash
LEN + TYPE + PAYLOAD
```
The SOF bytes (0xAA 0x55) are NOT included in CRC.

---
## 3️⃣ Message Types

| TYPE | Direction    | Description       |
|------|--------------|-------------------|
| 0x01 | STM32 → Host | Telemetry         |
| 0x02 | Host → STM32 | Start Stream      |
| 0x03 | Host → STM32 | Stop Stream       |
| 0x04 | Host → STM32 | Set Sampling Rate |
| 0x05 | STM32 → Host | ACK               |
| 0x06 | STM32 → Host | NACK              |

---
## 4️⃣ Telemetry Payload (TYPE = 0x01)

| Field           | Type   | Unit    |
|-----------------|--------|---------|
| BMP280 Temp     | int16  | °C ×100 |
| BMP280 Pressure | uint32 | Pa      |
| BMP280 Altitude | int16  | m ×100  |
| AHT20 Temp      | int16  | °C ×100 |
| AHT20 Humidity  | uint16 | % ×100  |

Total: 12 bytes

All multibyte values are transmitted Big-Endian (MSB first).

---
## 5️⃣ CRC16-CCITT Specification

| Parameter     | Value     |
|---------------|-----------|
| Polynomial    | 0x1021    |
| Initial Value | 0xFFFF    |
| Reflection    | No        |
| Final XOR     | 0x0000    |
| Output        | MSB First |

Test vector:
```bash
Input: "123456789"
CRC: 0x29B1
```

---
## 6️⃣ STM32 CRC16-CCIT

Receiver State Machine (Recommended)

### States:
* WAIT_SOF1
* WAIT_SOF2
* READ_LEN
* READ_TYPE
* READ_PAYLOAD
* READ_CRC_H
* READ_CRC_L
* VALIDATE

`If CRC invalid → discard frame.`

---
## 7️⃣ Design Rationale

### Why this protocol?
* Binary → efficient
* Dual SOF → robust synchronization
* Length-based → scalable
* CRC16 → reliable error detection
* Bluetooth-safe framing
* Cross-platform identical logic

---
## 8️⃣ Compatibility

All implementations (STM32, Android, Python) must use:
* Same CRC parameters
* Same endianness
* Same frame structure

---

## 📄 License

This project is licensed under the **MIT License**.

You are free to use, modify, and distribute it.

---

## 👨‍💻 Author
**Javier Rivera**  
GitHub: *JavierRiv0826*