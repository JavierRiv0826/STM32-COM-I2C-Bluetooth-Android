package com.example.bluetoothssp.data.protocol

object Stm32CommandBuilder {

    private const val SYNC1: Byte = 0xAA.toByte()
    private const val SYNC2: Byte = 0x55.toByte()

    fun streamOn(): ByteArray {
        return buildFrame(0x02)
    }

    fun streamOff(): ByteArray {
        return buildFrame(0x03)
    }

    fun setRate(rateMs: Int): ByteArray {
        val payload = byteArrayOf(
            ((rateMs shr 8) and 0xFF).toByte(),
            (rateMs and 0xFF).toByte()
        )
        return buildFrame(0x04, payload)
    }

    private fun buildFrame(
        msgType: Int,
        payload: ByteArray = byteArrayOf()
    ): ByteArray {

        val length = 1 + payload.size

        val frame = mutableListOf<Byte>()

        frame.add(SYNC1)
        frame.add(SYNC2)
        frame.add(length.toByte())
        frame.add(msgType.toByte())
        frame.addAll(payload.toList())

        val crc = crc16(
            byteArrayOf(length.toByte(), msgType.toByte()) + payload
        )

        frame.add((crc and 0xFF).toByte())
        frame.add(((crc shr 8) and 0xFF).toByte())

        return frame.toByteArray()
    }

    private fun crc16(data: ByteArray): Int {
        var crc = 0xFFFF

        for (b in data) {
            crc = crc xor ((b.toInt() and 0xFF) shl 8)

            repeat(8) {
                crc = if ((crc and 0x8000) != 0) {
                    (crc shl 1) xor 0x1021
                } else {
                    crc shl 1
                }
                crc = crc and 0xFFFF
            }
        }

        return crc
    }
}