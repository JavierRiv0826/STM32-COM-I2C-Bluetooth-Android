# 🐍  Bluetooth SPP Debug Tool (Python)
A professional serial debugging and control tool for the STM32 Environmental Monitor Project.

This tool communicates with the STM32 firmware over Bluetooth SPP (HC-05) using a custom binary protocol with CRC16 validation.

---
## 🚀 Features
* 📥 Real-time telemetry streaming
* 📤 Command transmission (Stream ON/OFF, Set sampling rate)
* 🔁 Automatic reconnection
* 🧵 Background listener thread
* 📦 Frame parsing with state machine
* 🔐 CRC16 (CCITT) validation
* 🖥️ Interactive and RX-only modes
* 💻 Cross-platform (Windows, Linux, macOS)
---
## 🔌 Communication Overview
The Python tool communicates with the STM32 over:
* HC-05 Bluetooth module
* Bluetooth SPP (Serial Port Profile)
* Virtual COM port on PC
* 9600 baud (configurable)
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

This matches the STM32 firmware implementation.

---
## 🧰 Requirements
- Python 3.7+
- pyserial
```bash
pip install pyserial
```

---
## 💡 How to Run 🧪
### `Before running the Python tool, the HC-05 Bluetooth module must be paired with the computer.`
### 1. Clone the Repository
```bash
git clone https://github.com/JavierRiv0826/STM32-COM-I2C-Bluetooth-Android.git
```
### 2. Run the script:
```bash
python bluetooth_spp_tool.py
```
### 3. The tool will list available COM ports
Example port list
```bash
[0] COM6 - Serie estándar sobre el vínculo Bluetooth (COM6)
[1] COM4 - Serie estándar sobre el vínculo Bluetooth (COM4)
[2] COM5 - Serie estándar sobre el vínculo Bluetooth (COM5)
[3] COM7 - Serie estándar sobre el vínculo Bluetooth (COM7)
```
### 4. You select the target port from a list
```bash
Select COM port: : 0
```
### 5. After is ✔ Connected!
### 6. You can introduce the commands:
```bash
1 → Stream ON
2 → Stream OFF
3 → Set rate (ms)
4 → RX only mode (Ctrl+C to stop)
q → Quit
```
### 7. Rx only mode runs until stopped (Ctrl+C)


---

## 📖 Read Rx only Mode
### Continuous telemetry streaming.
```bash
BMP: 28.06 °C | P: 78410 Pa | Alt: 2110.86 m | AHT: 27.30 °C | Hum: 40.12 %
BMP: 28.06 °C | P: 78414 Pa | Alt: 2110.45 m | AHT: 27.31 °C | Hum: 40.11 %
BMP: 28.06 °C | P: 78414 Pa | Alt: 2110.45 m | AHT: 27.32 °C | Hum: 40.10 %
```
📌 Notes:
- Make sure you have started the streaming before go into RX only mode (opcion 1)
- Non-blocking read is used to avoid freezes

## ✍️ Command Mode
### Send control commands to the STM32 firmware over Bluetooth SPP.
| Command | Description                      |
|---------|----------------------------------|
| `1`     | Enable data streaming from STM32 |
| `2`     | Disable data streaming           |
| `3`     | Set sampling rate (ms)           |
| `4`     | Enter RX-only monitoring mode    |
| `q`     | Quit application                 |

## 🔄 Frame Handling

When a valid frame is received:
* It is validated (header + length + CRC).
* The parsed payload is pushed into a thread-safe queue.
* The main thread can process or display it.

This separation ensures:
* No blocking during reception
* No data loss during user input
* Clean concurrency model

---
## 🏗 Design Philosophy

The Python module is structured to mirror real embedded communication stacks:
```bash
Transport Layer  → Serial (SPP)
Protocol Layer   → Frame + CRC + Parser
Application Layer → Command Interface
```
---

## 👤 Author
**Javier Rivera**  
GitHub: *JavierRiv0826*