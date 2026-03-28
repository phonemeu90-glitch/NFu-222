package com.nfu.relay.nfc

import timber.log.Timber

/**
 * Processor for APDU (Application Protocol Data Unit) commands
 * 
 * Handles ISO/IEC 7816-4 APDU format:
 * - CLA (Class byte)
 * - INS (Instruction byte)
 * - P1, P2 (Parameter bytes)
 * - Lc (Length of command data)
 * - Data (Command data)
 * - Le (Expected length of response)
 */
class APDUProcessor {

    companion object {
        // APDU Response codes
        private const val SW_SUCCESS = 0x9000.toShort()
        private const val SW_FILE_NOT_FOUND = 0x6A82.toShort()
        private const val SW_WRONG_LENGTH = 0x6700.toShort()
        private const val SW_SECURITY_STATUS_NOT_SATISFIED = 0x6982.toShort()
        private const val SW_UNKNOWN_ERROR = 0x6F00.toShort()

        // APDU Instructions
        private const val INS_SELECT = 0xA4.toByte()
        private const val INS_READ_BINARY = 0xB0.toByte()
        private const val INS_UPDATE_BINARY = 0xD6.toByte()
        private const val INS_GET_RESPONSE = 0xC0.toByte()
    }

    /**
     * Process incoming APDU command and return response
     */
    fun processApdu(commandApdu: ByteArray): ByteArray {
        if (commandApdu.size < 4) {
            Timber.w("Invalid APDU length: ${commandApdu.size}")
            return createErrorResponse(SW_WRONG_LENGTH)
        }

        val cla = commandApdu[0]
        val ins = commandApdu[1]
        val p1 = commandApdu[2]
        val p2 = commandApdu[3]

        Timber.d("APDU Command: CLA=${cla.toHexString()}, INS=${ins.toHexString()}, P1=${p1.toHexString()}, P2=${p2.toHexString()}")

        return when (ins) {
            INS_SELECT -> handleSelectCommand(commandApdu)
            INS_READ_BINARY -> handleReadBinary(commandApdu)
            INS_UPDATE_BINARY -> handleUpdateBinary(commandApdu)
            INS_GET_RESPONSE -> handleGetResponse(commandApdu)
            else -> {
                Timber.w("Unknown instruction: ${ins.toHexString()}")
                createErrorResponse(SW_UNKNOWN_ERROR)
            }
        }
    }

    /**
     * Handle SELECT AID command
     * Format: 00 A4 04 00 [Lc] [AID]
     */
    private fun handleSelectCommand(apdu: ByteArray): ByteArray {
        return try {
            if (apdu.size < 5) {
                return createErrorResponse(SW_WRONG_LENGTH)
            }

            val lc = apdu[4].toInt() and 0xFF
            if (apdu.size < 5 + lc) {
                return createErrorResponse(SW_WRONG_LENGTH)
            }

            val aid = apdu.sliceArray(5 until 5 + lc)
            Timber.d("SELECT AID: ${aid.toHexString()}")

            // Validate AID
            val isValidAid = isValidAid(aid)
            if (!isValidAid) {
                Timber.w("Invalid AID: ${aid.toHexString()}")
                return createErrorResponse(SW_FILE_NOT_FOUND)
            }

            // Return success response
            createSuccessResponse()
        } catch (e: Exception) {
            Timber.e(e, "Error handling SELECT command")
            createErrorResponse(SW_UNKNOWN_ERROR)
        }
    }

    /**
     * Handle READ BINARY command
     * Format: 00 B0 [P1] [P2] [Le]
     */
    private fun handleReadBinary(apdu: ByteArray): ByteArray {
        return try {
            Timber.d("READ BINARY command")
            // For now, return empty data with success
            createSuccessResponse(byteArrayOf())
        } catch (e: Exception) {
            Timber.e(e, "Error handling READ BINARY")
            createErrorResponse(SW_UNKNOWN_ERROR)
        }
    }

    /**
     * Handle UPDATE BINARY command
     * Format: 00 D6 [P1] [P2] [Lc] [Data]
     */
    private fun handleUpdateBinary(apdu: ByteArray): ByteArray {
        return try {
            Timber.d("UPDATE BINARY command")
            createSuccessResponse()
        } catch (e: Exception) {
            Timber.e(e, "Error handling UPDATE BINARY")
            createErrorResponse(SW_UNKNOWN_ERROR)
        }
    }

    /**
     * Handle GET RESPONSE command
     * Format: 00 C0 00 00 [Le]
     */
    private fun handleGetResponse(apdu: ByteArray): ByteArray {
        return try {
            Timber.d("GET RESPONSE command")
            createSuccessResponse()
        } catch (e: Exception) {
            Timber.e(e, "Error handling GET RESPONSE")
            createErrorResponse(SW_UNKNOWN_ERROR)
        }
    }

    /**
     * Validate if AID is acceptable
     */
    private fun isValidAid(aid: ByteArray): Boolean {
        // Valid AIDs for NFU Relay
        val validAids = listOf(
            byteArrayOf(0xF0, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06),
            byteArrayOf(0xF0, 0x39, 0x41, 0x48, 0x14, 0x81, 0x00)
        )

        return validAids.any { it.contentEquals(aid) }
    }

    /**
     * Create success response APDU (0x9000)
     */
    private fun createSuccessResponse(data: ByteArray = byteArrayOf()): ByteArray {
        return data + byteArrayOf(0x90.toByte(), 0x00.toByte())
    }

    /**
     * Create error response APDU
     */
    private fun createErrorResponse(statusWord: Short): ByteArray {
        val sw1 = ((statusWord.toInt() shr 8) and 0xFF).toByte()
        val sw2 = (statusWord.toInt() and 0xFF).toByte()
        return byteArrayOf(sw1, sw2)
    }

    private fun Byte.toHexString(): String {
        return "%02X".format(this)
    }

    private fun ByteArray.toHexString(): String {
        return joinToString("") { "%02X".format(it) }
    }
}
