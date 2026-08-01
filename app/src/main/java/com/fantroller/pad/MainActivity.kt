package com.fantroller.pad

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.fantroller.pad.bluetooth.BluetoothHidManager
import com.fantroller.pad.ui.phase1.Phase1Screen
import com.fantroller.pad.ui.theme.FantrollerTheme

class MainActivity : ComponentActivity() {

    private lateinit var bluetoothHidManager: BluetoothHidManager

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            bluetoothHidManager.initialize()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bluetoothHidManager = BluetoothHidManager(this)

        if (hasRequiredPermissions()) {
            bluetoothHidManager.initialize()
        } else {
            requestRequiredPermissions()
        }

        setContent {
            FantrollerTheme {
                Phase1Screen(
                    hidManager = bluetoothHidManager,
                    onRequestPermissions = { requestRequiredPermissions() }
                )
            }
        }
    }

    private fun hasRequiredPermissions(): Boolean {
        val required = getRequiredPermissions()
        return required.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestRequiredPermissions() {
        val required = getRequiredPermissions()
        requestPermissionLauncher.launch(required.toTypedArray())
    }

    private fun getRequiredPermissions(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            listOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        bluetoothHidManager.unregister()
    }
}
