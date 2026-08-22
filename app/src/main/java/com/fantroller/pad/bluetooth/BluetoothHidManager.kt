package com.fantroller.pad.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import android.util.Log
import com.fantroller.pad.controller.GamepadState
import com.fantroller.pad.service.HidForegroundService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

/**
 * High-performance Bluetooth HID Device Manager.
 *
 * Manages the Android [BluetoothHidDevice] profile proxy, SDP gamepad app registration,
 * connection state changes, and ultra-low latency report transmission.
 */
class BluetoothHidManager(private val context: Context) {

    companion object {
        private const val TAG = "BluetoothHidManager"
        private const val APP_NAME = "Fantroller Gamepad"
        private const val APP_DESCRIPTION = "Android Bluetooth Gamepad"
        private const val APP_PROVIDER = "Fantroller"
    }

    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private var hidDeviceProxy: BluetoothHidDevice? = null
    private var connectedDevice: BluetoothDevice? = null
    private var isAppRegistered = false

    private val _connectionState = MutableStateFlow<HidConnectionState>(HidConnectionState.Initializing)
    val connectionState: StateFlow<HidConnectionState> = _connectionState.asStateFlow()

    private val executor = Executors.newSingleThreadExecutor()

    private val serviceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile?) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                Log.d(TAG, "Bluetooth HID Profile proxy connected")
                hidDeviceProxy = proxy as? BluetoothHidDevice
                registerHidApp()
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                Log.d(TAG, "Bluetooth HID Profile proxy disconnected")
                hidDeviceProxy = null
                isAppRegistered = false
                _connectionState.value = HidConnectionState.Disconnected()
            }
        }
    }

    private val hidCallback = object : BluetoothHidDevice.Callback() {
        override fun onAppStatusChanged(device: BluetoothDevice?, registered: Boolean) {
            Log.d(TAG, "onAppStatusChanged: registered = $registered, device = ${device?.name}")
            isAppRegistered = registered

            if (registered) {
                val paired = getPairedDevices()
                _connectionState.value = HidConnectionState.Registered(paired)
                HidForegroundService.start(context)
            } else {
                _connectionState.value = HidConnectionState.Error("HID App registration failed")
            }
        }

        @SuppressLint("MissingPermission")
        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            Log.d(TAG, "onConnectionStateChanged: device = ${device.name ?: device.address}, state = $state")
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> {
                    connectedDevice = device
                    _connectionState.value = HidConnectionState.Connected(device)
                    HidForegroundService.start(context)
                }
                BluetoothProfile.STATE_CONNECTING -> {
                    _connectionState.value = HidConnectionState.Connecting(device)
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    if (connectedDevice == device) {
                        connectedDevice = null
                    }
                    val paired = getPairedDevices()
                    _connectionState.value = HidConnectionState.Registered(paired)
                }
            }
        }

        override fun onGetReport(device: BluetoothDevice, type: Byte, id: Byte, bufferSize: Int) {
            Log.d(TAG, "onGetReport requested by host")
            hidDeviceProxy?.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
        }

        override fun onSetReport(device: BluetoothDevice, type: Byte, id: Byte, data: ByteArray) {
            Log.d(TAG, "onSetReport requested by host")
            hidDeviceProxy?.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
        }

        override fun onSetProtocol(device: BluetoothDevice, protocol: Byte) {
            Log.d(TAG, "onSetProtocol: $protocol")
            hidDeviceProxy?.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
        }
    }

    /**
     * Initializes the Bluetooth HID Manager.
     */
    fun initialize() {
        if (bluetoothAdapter == null) {
            _connectionState.value = HidConnectionState.BluetoothDisabled
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            _connectionState.value = HidConnectionState.BluetoothDisabled
            return
        }

        _connectionState.value = HidConnectionState.Initializing

        val success = bluetoothAdapter.getProfileProxy(
            context.applicationContext,
            serviceListener,
            BluetoothProfile.HID_DEVICE
        )

        if (!success) {
            Log.e(TAG, "getProfileProxy(HID_DEVICE) returned false. Device ROM might not support HID Device profile.")
            _connectionState.value = HidConnectionState.Unsupported
        }
    }

    @SuppressLint("MissingPermission")
    private fun registerHidApp() {
        val proxy = hidDeviceProxy ?: run {
            _connectionState.value = HidConnectionState.Error("HID proxy is null")
            return
        }

        _connectionState.value = HidConnectionState.RegisteringApp

        val sdpSettings = BluetoothHidDeviceAppSdpSettings(
            APP_NAME,
            APP_DESCRIPTION,
            APP_PROVIDER,
            0x04.toByte(),
            HidDescriptor.GAMEPAD_DESCRIPTOR
        )

        try {
            val registered = proxy.registerApp(
                sdpSettings,
                null,
                null,
                executor,
                hidCallback
            )
            if (!registered) {
                Log.e(TAG, "proxy.registerApp returned false")
                _connectionState.value = HidConnectionState.Error("HID App registration call rejected by OS")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission denied during registerApp", e)
            _connectionState.value = HidConnectionState.PermissionsMissing(listOf("BLUETOOTH_CONNECT"))
        } catch (e: Exception) {
            Log.e(TAG, "Exception during registerApp", e)
            _connectionState.value = HidConnectionState.Error(e.localizedMessage ?: "Registration error")
        }
    }

    /**
     * Sends a gamepad input state report to the connected Bluetooth host.
     *
     * @param state Current gamepad input state.
     * @return true if report was successfully submitted to Bluetooth stack.
     */
    @SuppressLint("MissingPermission")
    fun sendReport(state: GamepadState): Boolean {
        val proxy = hidDeviceProxy ?: return false
        val device = connectedDevice ?: return false

        val reportBytes = HidReportEncoder.encode(state)
        return proxy.sendReport(device, HidDescriptor.REPORT_ID_GAMEPAD.toInt(), reportBytes)
    }

    /**
     * Connects to a paired Bluetooth host device.
     */
    @SuppressLint("MissingPermission")
    fun connectDevice(device: BluetoothDevice): Boolean {
        val proxy = hidDeviceProxy ?: return false
        return proxy.connect(device)
    }

    /**
     * Disconnects from the target device.
     */
    @SuppressLint("MissingPermission")
    fun disconnectDevice(device: BluetoothDevice? = connectedDevice): Boolean {
        val proxy = hidDeviceProxy ?: return false
        val target = device ?: connectedDevice ?: return false
        return proxy.disconnect(target)
    }

    /**
     * Gets list of paired Bluetooth devices.
     */
    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<BluetoothDevice> {
        return bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
    }

    /**
     * Releases resources and unregisters SDP app.
     */
    @SuppressLint("MissingPermission")
    fun unregister() {
        try {
            if (isAppRegistered) {
                hidDeviceProxy?.unregisterApp()
                isAppRegistered = false
            }
            bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDeviceProxy)
            hidDeviceProxy = null
        } catch (e: Exception) {
            Log.e(TAG, "Error during unregister", e)
        }
    }
}
