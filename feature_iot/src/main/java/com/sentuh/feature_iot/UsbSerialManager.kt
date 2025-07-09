package com.sentuh.feature_iot

import android.content.Context
import android.hardware.usb.UsbManager
import android.util.Log
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber

object UsbSerialManager {
    private var port: UsbSerialPort? = null
    private var port2: UsbSerialPort? = null
    fun openPort(context: Context): UsbSerialPort? {
        if (port == null) {
            val manager = context.getSystemService(Context.USB_SERVICE) as UsbManager
            val availableDrivers = UsbSerialProber.getDefaultProber().findAllDrivers(manager)
            if (availableDrivers.isNotEmpty()) {
                val driver = availableDrivers[0]
                val connection = manager.openDevice(driver.device)
                port = driver.ports[0]
                port?.open(connection)
                port?.setParameters(115200, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)
                Log.e("UsbSerial1", "Port ${driver.device.deviceName} opened")
            } else {
                Log.e("UsbSerial1", "No available drivers")
            }
        }
        return port
    }

    fun closePort() {
        port?.close()
        port = null
        Log.e("UsbSerial1", "Port Closed")
    }
    fun readPort(onNewData: (ByteArray) -> Unit) {
        if (port != null)
        {
            val response = ByteArray(50) // Adjust buffer size as needed
            try {
                    val len = port?.read(response, 100)
                    if (len != null && len > 0) {
                        onNewData(response)
                    }
                }
                catch (e: Exception) {
                    Log.e("UsbSerial1", "Error reading from port", e)
                }
        }
        else {
            Log.e("UsbSerial1", "Port is not open")
        }
    }

    fun writePort(data: ByteArray) {
        port?.write(data, 1000) //data "1" = on, "2" = off
        val datanya = String(data)
        Log.e("UsbSerial1", "Sending data to USBSerial1: $datanya")
    }

    fun openPort2(context: Context): UsbSerialPort? {
        if (port2 == null) {
            val manager = context.getSystemService(Context.USB_SERVICE) as UsbManager
            val availableDrivers = UsbSerialProber.getDefaultProber().findAllDrivers(manager)
            if (availableDrivers.isNotEmpty()) {
                val driver = availableDrivers[1]
                val connection = manager.openDevice(driver.device)
                port2 = driver.ports[0]
                port2?.open(connection)
                port2?.setParameters(115200, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)
                Log.e("UsbSerial2", "Port ${driver.device.deviceName} opened")
            } else {
                Log.e("UsbSerial2", "No available drivers")
            }
        }
        return port2
    }

    fun closePort2() {
        port2?.close()
        port2 = null
        Log.e("UsbSerial2", "Port Closed")
    }
    fun readPort2(onNewData: (ByteArray) -> Unit) {
        if (port2 != null)
        {
            val response = ByteArray(50) // Adjust buffer size as needed
            try {
                val len = port2?.read(response, 800)
                if (len != null && len > 0) {
                    onNewData(response)
                }
            }
            catch (e: Exception) {
                Log.e("UsbSerial2", "Error reading from port", e)
            }
        }
        else {
            Log.e("UsbSerial2", "Port is not open")
        }
    }

    fun writePort2(data: ByteArray) {
        port2?.write(data, 1000) //data "1" = on, "2" = off
        val datanya = String(data)
        Log.e("UsbSerial2", "Sending data to USBSerial2: $datanya")
    }

}