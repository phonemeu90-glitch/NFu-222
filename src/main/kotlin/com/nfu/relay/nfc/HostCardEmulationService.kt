package com.nfu.relay.nfc

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import timber.log.Timber
import javax.inject.Inject

class HostCardEmulationService : HostApduService() {

    companion object {
        private const val TAG = "HCE_Service"
        
        // Response APDUs
        private val SELECT_OK = byteArrayOf(0x90.toByte(), 0x00.toByte())
        private val UNKNOWN_CMD = byteArrayOf(0x6F.toByte(), 0x00.toByte())
        private val SELECT_AID = byteArrayOf(
            0x00.toByte(), 0xA4.toByte(), 0x04.toByte(), 0x00.toByte()
        )
    }

    private var apduCallback: ((ByteArray) -> Unit)? = null

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        Timber.d("$TAG: Received APDU: ${commandApdu?.toHexString()}")
        
        if (commandApdu == null) {
            return UNKNOWN_CMD
        }

        // Check if it's a SELECT command
        if (commandApdu.size >= 2 && commandApdu[0] == 0x00.toByte() && commandApdu[1] == 0xA4.toByte()) {
            Timber.d("$TAG: SELECT command received")
            apduCallback?.invoke(commandApdu)
            return SELECT_OK
        }

        // Process other APDU commands
        when {
            commandApdu.size >= 4 -> {
                val cla = commandApdu[0]
                val ins = commandApdu[1]
                val p1 = commandApdu[2]
                val p2 = commandApdu[3]
                
                Timber.d("$TAG: CLA=$cla, INS=$ins, P1=$p1, P2=$p2")
                
                // Relay APDU to server
                apduCallback?.invoke(commandApdu)
                
                // Return success response
                return byteArrayOf(0x90.toByte(), 0x00.toByte())
            }
            else -> {
                Timber.w("$TAG: Invalid APDU length")
                return UNKNOWN_CMD
            }
        }
    }

    override fun onDeactivated(reason: Int) {
        Timber.d("$TAG: Card deactivated, reason: $reason")
    }

    fun setApduCallback(callback: (ByteArray) -> Unit) {
        this.apduCallback = callback
    }

    private fun ByteArray.toHexString(): String {
        return joinToString("") { "%02X".format(it) }
    }
}
