package com.fantroller.pad.bluetooth

import android.bluetooth.BluetoothDevice

/**
 * Represents the current Bluetooth HID service and connection lifecycle state.
 */
sealed class HidConnectionState {
    /** Bluetooth adapter is turned off or not available on the device. */
    data object BluetoothDisabled : HidConnectionState()

    /** Bluetooth HID Device profile is not supported by the hardware / vendor ROM. */
    data object Unsupported : HidConnectionState()

    /** Bluetooth permissions are missing. */
    data class PermissionsMissing(val missingPermissions: List<String>) : HidConnectionState()

    /** Binding to Bluetooth HID Profile Proxy. */
    data object Initializing : HidConnectionState()

    /** Registering HID SDP Gamepad Application with Bluetooth stack. */
    data object RegisteringApp : HidConnectionState()

    /** SDP App registered. Waiting for host to connect or ready to initiate connection. */
    data class Registered(val pairedDevices: List<BluetoothDevice> = emptyList()) : HidConnectionState()

    /** Connecting to a target host device. */
    data class Connecting(val device: BluetoothDevice) : HidConnectionState()

    /** Fully connected as HID Gamepad to a target host device. */
    data class Connected(val device: BluetoothDevice) : HidConnectionState()

    /** Disconnected from host device. */
    data class Disconnected(val lastDevice: BluetoothDevice? = null) : HidConnectionState()

    /** An error occurred during HID registration or connection. */
    data class Error(val message: String) : HidConnectionState()
}
