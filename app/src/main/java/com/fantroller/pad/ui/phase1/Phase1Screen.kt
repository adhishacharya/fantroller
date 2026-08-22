package com.fantroller.pad.ui.phase1

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fantroller.pad.bluetooth.BluetoothHidManager
import com.fantroller.pad.bluetooth.HidConnectionState
import com.fantroller.pad.bluetooth.HidReportEncoder
import com.fantroller.pad.controller.GamepadState
import com.fantroller.pad.ui.theme.AccentGreen
import com.fantroller.pad.ui.theme.AccentRed
import com.fantroller.pad.ui.theme.ElectricBlue
import com.fantroller.pad.ui.theme.NeonCyan
import com.fantroller.pad.ui.theme.SlateCard
import com.fantroller.pad.ui.theme.TextSecondary

@Composable
fun Phase1Screen(
    hidManager: BluetoothHidManager,
    onRequestPermissions: () -> Unit,
    onOpenGamepad: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val connectionState by hidManager.connectionState.collectAsState()
    var currentGamepadState by remember { mutableStateOf(GamepadState()) }
    var rawReportHex by remember { mutableStateOf("00 00 08 00 00 00 00 00 00") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Title & Back Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Button(
                onClick = onOpenGamepad,
                colors = ButtonDefaults.buttonColors(containerColor = SlateCard),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Default.BluetoothConnected,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "DEVICE CONNECTION",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Pair & Connect Bluetooth Host",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bluetooth HID Connection Status Card
        ConnectionStatusCard(
            state = connectionState,
            onRequestPermissions = onRequestPermissions
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Navigation Action Buttons Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onOpenGamepad,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Default.Gamepad, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.size(8.dp))
                Text("VIRTUAL GAMEPAD", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onOpenSettings,
                colors = ButtonDefaults.buttonColors(containerColor = SlateCard),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Paired Host Selection Card
        if (connectionState is HidConnectionState.Registered || connectionState is HidConnectionState.Connected) {
            val paired = (connectionState as? HidConnectionState.Registered)?.pairedDevices
                ?: hidManager.getPairedDevices()
            PairedDevicesCard(
                devices = paired,
                currentState = connectionState,
                onConnectDevice = { hidManager.connectDevice(it) },
                onDisconnect = { hidManager.disconnectDevice() }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Test Input & Report Payload Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TEST CONTROLLER INPUT",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Test Button A
                val isPressed = (currentGamepadState.buttons and GamepadState.BUTTON_A) != 0

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(if (isPressed) AccentGreen else ElectricBlue)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    currentGamepadState = currentGamepadState.withButton(
                                        GamepadState.BUTTON_A,
                                        true
                                    )
                                    val bytes = HidReportEncoder.encode(currentGamepadState)
                                    rawReportHex = bytes.toHexString()
                                    hidManager.sendReport(currentGamepadState)

                                    tryAwaitRelease()

                                    currentGamepadState = currentGamepadState.withButton(
                                        GamepadState.BUTTON_A,
                                        false
                                    )
                                    val releaseBytes = HidReportEncoder.encode(currentGamepadState)
                                    rawReportHex = releaseBytes.toHexString()
                                    hidManager.sendReport(currentGamepadState)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isPressed) "BUTTON A PRESSED" else "HOLD BUTTON A TO TEST",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isPressed) AccentGreen else TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Raw HID Bytes Preview
                Text(
                    text = "Raw HID Report Bytes (Hex):",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = rawReportHex,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = NeonCyan,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ConnectionStatusCard(
    state: HidConnectionState,
    onRequestPermissions: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statusColor = when (state) {
                is HidConnectionState.Connected -> AccentGreen
                is HidConnectionState.Registered -> NeonCyan
                is HidConnectionState.PermissionsMissing,
                is HidConnectionState.Error,
                is HidConnectionState.Unsupported -> AccentRed
                else -> ElectricBlue
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                when (state) {
                    is HidConnectionState.Connected -> Icon(Icons.Default.BluetoothConnected, null, tint = AccentGreen)
                    is HidConnectionState.Registered -> Icon(Icons.Default.CheckCircle, null, tint = NeonCyan)
                    is HidConnectionState.Initializing,
                    is HidConnectionState.RegisteringApp,
                    is HidConnectionState.Connecting -> CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = ElectricBlue)
                    else -> Icon(Icons.Default.Error, null, tint = AccentRed)
                }
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bluetooth HID Status",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = when (state) {
                        is HidConnectionState.BluetoothDisabled -> "Bluetooth Disabled"
                        is HidConnectionState.Initializing -> "Initializing Proxy..."
                        is HidConnectionState.RegisteringApp -> "Registering SDP App..."
                        is HidConnectionState.Registered -> "Registered & Ready"
                        is HidConnectionState.Connecting -> "Connecting to Host..."
                        is HidConnectionState.Connected -> "Connected to PC/Host"
                        is HidConnectionState.Disconnected -> "Disconnected"
                        is HidConnectionState.PermissionsMissing -> "Permissions Missing"
                        is HidConnectionState.Unsupported -> "HID Unsupported on Device/ROM"
                        is HidConnectionState.Error -> "Error: ${state.message}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            if (state is HidConnectionState.PermissionsMissing) {
                Button(
                    onClick = onRequestPermissions,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                ) {
                    Text("Grant")
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun PairedDevicesCard(
    devices: List<BluetoothDevice>,
    currentState: HidConnectionState,
    onConnectDevice: (BluetoothDevice) -> Unit,
    onDisconnect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PAIRED BLUETOOTH HOSTS",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )

                if (currentState is HidConnectionState.Connected) {
                    Button(
                        onClick = onDisconnect,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Disconnect", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (devices.isEmpty()) {
                Text(
                    text = "No paired Bluetooth hosts found. Please pair your PC in Android Bluetooth Settings first.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.height(140.dp)) {
                    items(devices) { device ->
                        val deviceName = device.name ?: device.address
                        val isConnected = (currentState as? HidConnectionState.Connected)?.device == device

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Bluetooth, null, tint = ElectricBlue)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = deviceName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                            }

                            if (!isConnected) {
                                Button(
                                    onClick = { onConnectDevice(device) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Connect", fontSize = 12.sp)
                                }
                            } else {
                                Text(
                                    text = "Connected",
                                    color = AccentGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun ByteArray.toHexString(): String {
    return joinToString(" ") { String.format("%02X", it) }
}
