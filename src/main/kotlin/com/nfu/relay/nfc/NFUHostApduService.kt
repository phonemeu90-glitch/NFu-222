package com.nfu.relay.nfc

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import timber.log.Timber
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.nfu.relay.data.repository.RelayRepository

/**
 * Host-based Card Emulation (HCE) Service for NFU Relay
 * 
 * This service handles NFC APDU commands from NFC readers and relays them
 * through WebSocket to the remote device.
 */
@AndroidEntryPoint
class NFUHostApduService : HostApduService() {

    @Inject
    lateinit var relayRepository: RelayRepository

    private val apduProcessor = APDUProcessor()

    override fun processCommandApdu(commandApdu: ByteArray, extras: Bundle?): ByteArray? {
        Timber.d("Received APDU: ${commandApdu.toHexString()}")

        return try {
            // Process the APDU command
            val response = apduProcessor.processApdu(commandApdu)
            
            // Send APDU through WebSocket relay
            relayRepository.sendApdu(commandApdu)
            
            Timber.d("Sending response: ${response.toHexString()}")
            response
        } catch (e: Exception) {
            Timber.e(e, "Error processing APDU")
            // Return error response
            byteArrayOf(0x6F, 0x00) // "Unknown error" response
        }
    }

    override fun onDeactivated(reason: Int) {
        val reasonStr = when (reason) {
            DEACTIVATION_LINK_LOSS -> "Link loss"
            DEACTIVATION_DESELECTED -> "Deselected"
            else -> "Unknown"
        }
        Timber.d("HCE Deactivated: $reasonStr")
    }

    private fun ByteArray.toHexString(): String {
        return joinToString("") { "%02X".format(it) }
    }
}
