import serial
import time
import threading
from typing import List
import serial.tools.list_ports
import struct


class STM32Protocol:

    SYNC1 = 0xAA
    SYNC2 = 0x55

    STATE_SYNC1 = 0
    STATE_SYNC2 = 1
    STATE_LEN   = 2
    STATE_DATA  = 3
    STATE_CRC_L = 4
    STATE_CRC_H = 5

    def __init__(self, port, baudrate=9600, retries=5):

        self.port = port
        self.baudrate = baudrate
        self.retries = retries

        self.ser = None
        self.running = False
        self.pause = False
        self.listener_thread = None

        self.tx_lock = threading.Lock()

        # State machine
        self.state = self.STATE_SYNC1
        self.length = 0
        self.buffer: List[int] = []
        self.index = 0
        self.crc_low = 0

        self.connect()

    # ==================================================
    # CONNECTION
    # ==================================================

    def connect(self):

        attempt = 0
        delay = 1

        while attempt < self.retries:
            try:
                print(f"Opening {self.port} (attempt {attempt+1})...")

                self.ser = serial.Serial(
                    self.port,
                    self.baudrate,
                    timeout=0.1  # small timeout for non-blocking read
                )

                print("✔ Connected!")

                self.running = True
                self.listener_thread = threading.Thread(
                    target=self._listen_,
                    daemon=True
                )
                self.listener_thread.start()

                return

            except serial.SerialException as e:
                print(f"❌ Failed: {e}")
                attempt += 1
                time.sleep(delay)
                delay *= 2

        raise RuntimeError("Could not open serial port after retries")

    def stop(self):
        print("Stopping protocol...")
        self.running = False

        if self.listener_thread:
            self.listener_thread.join()

        if self.ser and self.ser.is_open:
            self.ser.close()

        print("Disconnected.")

    # ==================================================
    # LISTENER
    # ==================================================

    def _listen_(self):
        print("Listening...")

        while self.running:
            if(self.pause == False):
                continue
            try:
                data = self.ser.read(64)  # read chunk

                for byte in data:
                    self.parse_byte(byte)

            except serial.SerialException:
                print("⚠ Serial error. Reconnecting...")
                self.running = False
                self.reconnect()

    # ==================================================
    # RECONNECT
    # ==================================================

    def reconnect(self):
        try:
            if self.ser:
                self.ser.close()
        except:
            pass

        self.connect()

    # ==================================================
    # SAFE WRITE
    # ==================================================

    def safe_write(self, data: bytes):
        with self.tx_lock:
            try:
                self.ser.write(data)
            except serial.SerialException:
                print("⚠ Write failed. Reconnecting...")
                self.reconnect()

    # ==================================================
    # STATE MACHINE
    # ==================================================

    def reset(self):
        self.state = self.STATE_SYNC1
        self.buffer.clear()
        self.index = 0

    def parse_byte(self, byte: int):

        if self.state == self.STATE_SYNC1:
            if byte == self.SYNC1:
                self.state = self.STATE_SYNC2

        elif self.state == self.STATE_SYNC2:
            if byte == self.SYNC2:
                self.state = self.STATE_LEN
            else:
                self.reset()

        elif self.state == self.STATE_LEN:
            self.length = byte
            self.buffer.clear()
            self.index = 0
            self.state = self.STATE_DATA

        elif self.state == self.STATE_DATA:
            self.buffer.append(byte)
            self.index += 1
            if self.index >= self.length:
                self.state = self.STATE_CRC_L

        elif self.state == self.STATE_CRC_L:
            self.crc_low = byte
            self.state = self.STATE_CRC_H

        elif self.state == self.STATE_CRC_H:
            crc_high = byte
            received_crc = self.crc_low | (crc_high << 8)

            calculated_crc = self.crc16([self.length] + self.buffer)

            if received_crc == calculated_crc:
                self.handle_frame(self.buffer)
            else:
                print("❌ CRC ERROR")

            self.reset()

    # ==================================================
    # CRC
    # ==================================================

    @staticmethod
    def crc16(data: List[int]) -> int:
        crc = 0xFFFF
        for b in data:
            crc ^= b << 8
            for _ in range(8):
                if crc & 0x8000:
                    crc = (crc << 1) ^ 0x1021
                else:
                    crc <<= 1
                crc &= 0xFFFF
        return crc

    # ==================================================
    # COMMANDS
    # ==================================================

    def send_stream_on(self):
        self.safe_write(self.build_frame(0x02))

    def send_stream_off(self):
        self.safe_write(self.build_frame(0x03))

    def send_set_rate(self, rate_ms: int):
        payload = [(rate_ms >> 8) & 0xFF,
                   rate_ms & 0xFF]
        self.safe_write(self.build_frame(0x04, payload))

    def build_frame(self, msg_type: int, payload: List[int] = None) -> bytes:

        if payload is None:
            payload = []

        frame = bytearray()

        frame.append(self.SYNC1)
        frame.append(self.SYNC2)

        length = 1 + len(payload)
        frame.append(length)
        frame.append(msg_type)
        frame.extend(payload)

        crc = self.crc16([length] + [msg_type] + payload)

        frame.append(crc & 0xFF)
        frame.append((crc >> 8) & 0xFF)

        return bytes(frame)

    def handle_frame(self, data: List[int]):
        msg_type = data[0]
        payload = bytes(data[1:])   # 👈 convert to bytes

        if msg_type == 1:

            if len(payload) != 18:
                print("Invalid payload size:", len(payload))
                return

            bmp_temp_x100, \
            bmp_pressure_pa, \
            bmp_alt_x100, \
            aht_temp_x100, \
            aht_hum_x100 = struct.unpack('<iIiiH', payload)

            print(
                f"BMP: {bmp_temp_x100/100:.2f} °C | "
                f"P: {bmp_pressure_pa} Pa | "
                f"Alt: {bmp_alt_x100/100:.2f} m | "
                f"AHT: {aht_temp_x100/100:.2f} °C | "
                f"Hum: {aht_hum_x100/100:.2f} %"
            )

        
        #Uncomment for raw payload
        #print(f"✔ TYPE: {msg_type:02X} | PAYLOAD: {payload}")


# ==========================
# UTILS
# ==========================

def find_n_select_stm32_port():
    ports = serial.tools.list_ports.comports()

    if not ports:
        print("No serial ports found.")
        return None

    for i, port in enumerate(ports):
        print(f"[{i}] {port.device} - {port.description}")

    try:
        idx = int(input("\nSelect COM port: "))
        return ports[idx].device
    except (ValueError, IndexError):
        print("Invalid selection.")
        return None


# ==========================
# MAIN
# ==========================

if __name__ == "__main__":

    port = find_n_select_stm32_port()

    if port is None:
        print("No valid port selected.")
        exit(1)

    protocol = None

    try:
        protocol = STM32Protocol(port, 9600, retries=10)

        print("\nCommands:")
        print("1 → Stream ON")
        print("2 → Stream OFF")
        print("3 → Set rate (ms)")
        print("4 → RX only mode (Ctrl+C to stop)")
        print("q → Quit")

        

        while True:

            try:
                
                if(protocol.pause):
                    time.sleep(1)
                    continue
                
                cmd = input("\nEnter command: ")

                if cmd == "1":
                    protocol.send_stream_on()

                elif cmd == "2":
                    protocol.send_stream_off()

                elif cmd == "3":
                    try:
                        rate = int(input("Enter rate ms: "))
                        protocol.send_set_rate(rate)
                    except ValueError:
                        print("Invalid number.")

                elif cmd == "4":
                    protocol.pause = True

                elif cmd.lower() == "q":
                    break

            except KeyboardInterrupt:
                protocol.pause = False
                print("\nCommands:")
                print("1 → Stream ON")
                print("2 → Stream OFF")
                print("3 → Set rate (ms)")
                print("4 → RX only mode (Ctrl+C to stop)")
                print("q → Quit")

    except Exception as e:
        print(f"Fatal error: {e}")

    finally:
        if protocol:
            protocol.stop()

        print("Application terminated.")
