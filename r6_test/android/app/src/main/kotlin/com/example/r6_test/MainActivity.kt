package com.example.r6_test

import android.bluetooth.BluetoothDevice
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.rscja.deviceapi.RFIDWithUHFBLE
import com.rscja.deviceapi.entity.UHFTAGInfo
import com.rscja.deviceapi.interfaces.*
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {

    private val METHOD_CHANNEL = "rfid_channel"
    private val EVENT_CHANNEL = "rfid_stream"

    private lateinit var uhf: RFIDWithUHFBLE
    private var eventSink: EventChannel.EventSink? = null
    private val handler = Handler(Looper.getMainLooper())

    private var mode = "IDLE"
    private var pendingWriteData: String? = null

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        // 🔹 EVENT CHANNEL
        EventChannel(flutterEngine.dartExecutor.binaryMessenger, EVENT_CHANNEL)
            .setStreamHandler(object : EventChannel.StreamHandler {
                override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
                    eventSink = events
                    send("EVENT CHANNEL CONNECTED")
                }
                override fun onCancel(arguments: Any?) {}
            })

        // 🔹 METHOD CHANNEL
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, METHOD_CHANNEL)
            .setMethodCallHandler { call, result ->

                when (call.method) {

                    "scanDevices" -> {
                        scanDevices()
                        result.success(true)
                    }

                    "connectDevice" -> {
                        val address = call.argument<String>("address")!!
                        connectDevice(address)
                        result.success(true)
                    }

                    "startSingleRead" -> {
                        mode = "READ"
                        send("MODE: READ")
                        result.success(true)
                    }

                    "prepareWrite" -> {
                        val data = call.argument<String>("data")!!
                        pendingWriteData = data
                        mode = "WRITE"
                        send("MODE: WRITE READY")
                        result.success(true)
                    }

                    else -> result.notImplemented()
                }
            }

        initSDK()
    }

    // 🔹 INIT SDK
    private fun initSDK() {
        uhf = RFIDWithUHFBLE.getInstance()
        uhf.init(this)

        send("SDK INIT DONE")

        uhf.setConnectionStatusCallback(object : ConnectionStatusCallback<Any> {
            override fun getStatus(status: ConnectionStatus, device: Any?) {
                send("CONNECTION: $status")
            }
        })

        // 🔹 TRIGGER HANDLING
        uhf.setKeyEventCallback(object : KeyEventCallback {
            override fun onKeyDown(key: Int) {
                send("TRIGGER PRESSED")

                when (mode) {
                    "READ" -> performRead()
                    "WRITE" -> performWrite()
                    else -> send("IDLE MODE")
                }
            }

            override fun onKeyUp(key: Int) {
                send("TRIGGER RELEASED")
            }
        })
    }

    // 🔹 SCAN DEVICES
    private fun scanDevices() {
        try {
            send("SCANNING DEVICES...")

            uhf.startScanBTDevices(object : ScanBTCallback {
                override fun getDevices(
                    device: BluetoothDevice?,
                    rssi: Int,
                    scanRecord: ByteArray?
                ) {
                    if (device != null) {
                        val name = device.name ?: "UNKNOWN"
                        val address = device.address ?: "NO_MAC"
                        send("DEVICE:$name|$address")
                    }
                }
            })

        } catch (e: Exception) {
            send("SCAN ERROR: ${e.message}")
        }
    }

    // 🔹 CONNECT + FREQUENCY SET
    private fun connectDevice(address: String) {
        try {
            send("CONNECTING TO: $address")

            uhf.stopScanBTDevices()
            uhf.connect(address)

            handler.postDelayed({

                try {
                    uhf.setPower(30)
                    send("POWER SET")

                    // 🔥 RF INIT
                    uhf.startInventoryTag()
                    send("TEMP INVENTORY START")

                    handler.postDelayed({

                        uhf.stopInventory()
                        send("TEMP INVENTORY STOP")

                        // 🔥 SET EU FREQUENCY
                        val success = uhf.setFrequencyMode(0x04)

                        if (success) {
                            send("FREQUENCY SET: EU")
                        } else {
                            send("FREQUENCY SET FAILED ❌")
                        }

                        val current = uhf.getFrequencyMode()
                        send("CURRENT FRE MODE: $current")

                        send("READY FOR READ/WRITE ✅")

                    }, 1000)

                } catch (e: Exception) {
                    send("CONFIG ERROR: ${e.message}")
                }

            }, 2000)

        } catch (e: Exception) {
            send("CONNECT ERROR: ${e.message}")
        }
    }

    // 🔹 SINGLE READ
    private fun performRead() {
        try {
            val tag: UHFTAGInfo? = uhf.inventorySingleTag()

            if (tag == null) {
                send("NO TAG FOUND")
                return
            }

            send("EPC: ${tag.epc}")

        } catch (e: Exception) {
            send("READ ERROR: ${e.message}")
        }
    }

    // 🔹 WRITE (DEMO APP CORRECT METHOD)
    private fun performWrite() {
        try {
            val data = pendingWriteData ?: return

            val success = uhf.writeData(
                "00000000", // password
                3,          // USER memory
                0,
                data.length / 4,
                data
            )

            send("WRITE RESULT: $success")

            pendingWriteData = null
            mode = "IDLE"

        } catch (e: Exception) {
            send("WRITE ERROR: ${e.message}")
        }
    }

    // 🔹 LOGGER
    private fun send(msg: String) {
        Log.e("RFID_DEBUG", msg)
        runOnUiThread {
            eventSink?.success(msg)
        }
    }
}  