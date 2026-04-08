package com.example.r6_test

import android.content.Context
import android.util.Log
import com.rscja.deviceapi.RFIDWithUHFBLE
import com.rscja.deviceapi.interfaces.ConnectionStatus
import com.rscja.deviceapi.interfaces.ConnectionStatusCallback
import com.rscja.deviceapi.interfaces.KeyEventCallback

class RfidManager(private val context: Context) {

    private val uhf = RFIDWithUHFBLE.getInstance()

    var eventCallback: ((String) -> Unit)? = null

    fun init() {
        uhf.init(context)

        send("SDK INIT DONE")

        // 🔥 Connection status
        uhf.setConnectionStatusCallback(object : ConnectionStatusCallback<Any> {
            override fun getStatus(status: ConnectionStatus, device: Any?) {
                send("CONNECTION: $status")
            }
        })

        // 🔥 Trigger button
        uhf.setKeyEventCallback(object : KeyEventCallback {
            override fun onKeyDown(key: Int) {
                send("TRIGGER PRESSED")
                startScan()
            }

            override fun onKeyUp(key: Int) {
                send("TRIGGER RELEASED")
                stopScan()
            }
        })
    }

    fun connect(address: String) {
    try {
        send("Connecting to $address")

        // 🔥 Defensive check
        if (address.isEmpty()) {
            send("ERROR: Empty MAC address")
            return
        }

        val result = uhf.connect(address)

        send("connect() called")

        uhf.setPower(30)
        uhf.setFrequencyMode(0x08)

    } catch (e: Exception) {
        send("CONNECT EXCEPTION: ${e.message}")
    } catch (e: Error) {
        send("CONNECT CRASH: ${e.message}")
    }
}

    fun startScan() {
        try {
            send("SCAN STARTED")

            uhf.setInventoryCallback { tag ->
                val epc = tag.epc ?: "NO EPC"
                send("EPC: $epc")
            }

            uhf.startInventoryTag()

        } catch (e: Exception) {
            send("SCAN ERROR: ${e.message}")
        }
    }

    fun stopScan() {
        try {
            uhf.stopInventory()
            send("SCAN STOPPED")
        } catch (e: Exception) {
            send("STOP ERROR")
        }
    }

    private fun send(msg: String) {
        Log.e("RFID_DEBUG", msg)
        eventCallback?.invoke(msg)
    }
}