package com.nfu.relay.nfc

import timber.log.Timber

class ApduProcessor {

    companion object {
        private const val TAG = "ApduProcessor"
        
        // APDU Commands
        const val SELECT_CMD = 0xA4
        const val READ_BINARY = 0xB0
        const val UPDATE_BINARY = 0xD6
        const val GET_RESPONSE = 0xC0
        const val VERIFY = 0x20
        const val GET_CHALLENGE = 0x84
    }

    fun processApdu(apdu: ByteArray): ByteArray {
        if (apdu.size < 4) {
            Timber.w("$TAG: Invalid APDU length: ${apdu.size}")
            return createErrorResponse(0x6700) // Incorrect length
        }

        val cla = apdu[0]
        val ins = apdu[1]
        val p1 = apdu[2]
        val p2 = apdu[3]
        val lc = if (apdu.size > 4) apdu[4].toInt() and 0xFF else 0

        Timber.d("$TAG: Processing APDU - CLA:0x${cla.toHexString()}, INS:0x${ins.toHexString()}, P1:0x${p1.toHexString()}, P2:0x${p2.toHexString()}, LC:$lc")

        return when (ins) {
            SELECT_CMD.toByte() -> handleSelect(apdu, p1, p2)
            READ_BINARY.toByte() -> handleReadBinary(apdu, p1, p2)
            UPDATE_BINARY.toByte() -> handleUpdateBinary(apdu, p1, p2)
            GET_RESPONSE.toByte() -> handleGetResponse(apdu, p1, p2)
            VERIFY.toByte() -> handleVerify(apdu, p1, p2)
            GET_CHALLENGE.toByte() -> handleGetChallenge(apdu, p1, p2)
            else -> {
                Timber.w("$TAG: Unknown instruction: 0x${ins.toHexString()}")
                createErrorResponse(0x6D00) // Instruction not supported
            }
        }
    }

    private fun handleSelect(apdu: ByteArray, p1: Byte, p2: Byte): ByteArray {
        Timber.d("$TAG: SELECT command")
        
        // Check if it's selecting by AID
        if (p1 == 0x04.toByte()) {
            val lc = if (apdu.size > 4) apdu[4].toInt() and 0xFF else 0
            if (apdu.size >= 5 + lc) {
                val aid = apdu.slice(5 until 5 + lc).toByteArray()
                Timber.d("$TAG: SELECT AID: ${aid.toHexString()}")
            }
        }
        
        return createSuccessResponse()
    }

    private fun handleReadBinary(apdu: ByteArray, p1: Byte, p2: Byte): ByteArray {
        Timber.d("$TAG: READ BINARY command")
        val offset = ((p1.toInt() and 0xFF) shl 8) or (p2.toInt() and 0xFF)
        Timber.d("$TAG: Reading from offset: $offset")
        
        // Return dummy data for now
        val data = ByteArray(32) { 0x00 }
        return data + createSuccessResponse()
    }

    private fun handleUpdateBinary(apdu: ByteArray, p1: Byte, p2: Byte): ByteArray {
        Timber.d("$TAG: UPDATE BINARY command")
        val offset = ((p1.toInt() and 0xFF) shl 8) or (p2.toInt() and 0xFF)
        val lc = if (apdu.size > 4) apdu[4].toInt() and 0xFF else 0
        Timber.d("$TAG: Writing $lc bytes at offset: $offset")
        
        if (apdu.size >= 5 + lc) {
            val data = apdu.slice(5 until 5 + lc).toByteArray()
            Timber.d("$TAG: Data: ${data.toHexString()}")
        }
        
        return createSuccessResponse()
    }

    private fun handleGetResponse(apdu: ByteArray, p1: Byte, p2: Byte): ByteArray {
        Timber.d("$TAG: GET RESPONSE command")
        return createSuccessResponse()
    }

    private fun handleVerify(apdu: ByteArray, p1: Byte, p2: Byte): ByteArray {
        Timber.d("$TAG: VERIFY command")
        return createSuccessResponse()
    }

    private fun handleGetChallenge(apdu: ByteArray, p1: Byte, p2: Byte): ByteArray {
        Timber.d("$TAG: GET CHALLENGE command")
        val challengeLength = if (apdu.size > 4) apdu[4].toInt() and 0xFF else 8
        val challenge = ByteArray(challengeLength) { (Math.random() * 256).toByte() }
        return challenge + createSuccessResponse()
    }

    private fun createSuccessResponse(): ByteArray {
        return byteArrayOf(0x90.toByte(), 0x00.toByte())
    }

    private fun createErrorResponse(code: Int): ByteArray {
        val sw1 = ((code shr 8) and 0xFF).toByte()
        val sw2 = (code and 0xFF).toByte()
        return byteArrayOf(sw1, sw2)
    }

    private fun Byte.toHexString(): String = "%02X".format(this)
    
    private fun ByteArray.toHexString(): String {
        return joinToString("") { "%02X".format(it) }
    }
}
