package com.fantroller.pad

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.fantroller.pad.bluetooth.BluetoothHidManager
import com.fantroller.pad.ui.gamepad.VirtualGamepadScreen
import com.fantroller.pad.ui.phase1.Phase1Screen
import com.fantroller.pad.ui.settings.SettingsScreen
import com.fantroller.pad.ui.splash.SplashScreen
import com.fantroller.pad.ui.theme.FantrollerTheme

import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

enum class AppScreen {
    SPLASH,
    PHASE1_DIAGNOSTICS,
    VIRTUAL_GAMEPAD,
    SETTINGS
}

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
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        hideSystemBars()

        bluetoothHidManager = BluetoothHidManager(this)

        if (hasRequiredPermissions()) {
            bluetoothHidManager.initialize()
        } else {
            requestRequiredPermissions()
        }

        setContent {
            FantrollerTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }

                when (currentScreen) {
                    AppScreen.SPLASH -> {
                        SplashScreen(
                            onSplashFinished = { currentScreen = AppScreen.VIRTUAL_GAMEPAD }
                        )
                    }
                    AppScreen.VIRTUAL_GAMEPAD -> {
                        VirtualGamepadScreen(
                            hidManager = bluetoothHidManager,
                            onOpenSettings = { currentScreen = AppScreen.SETTINGS },
                            onOpenConnectDevice = { currentScreen = AppScreen.PHASE1_DIAGNOSTICS }
                        )
                    }
                    AppScreen.PHASE1_DIAGNOSTICS -> {
                        Phase1Screen(
                            hidManager = bluetoothHidManager,
                            onRequestPermissions = { requestRequiredPermissions() },
                            onOpenGamepad = { currentScreen = AppScreen.VIRTUAL_GAMEPAD },
                            onOpenSettings = { currentScreen = AppScreen.SETTINGS }
                        )
                    }
                    AppScreen.SETTINGS -> {
                        SettingsScreen(
                            onBack = { currentScreen = AppScreen.VIRTUAL_GAMEPAD }
                        )
                    }
                }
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
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
        } else {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissions.add(Manifest.permission.BLUETOOTH)
            permissions.add(Manifest.permission.BLUETOOTH_ADMIN)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return permissions
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        bluetoothHidManager.unregister()
    }
}
