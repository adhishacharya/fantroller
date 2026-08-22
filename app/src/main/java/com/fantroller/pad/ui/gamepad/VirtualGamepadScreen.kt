package com.fantroller.pad.ui.gamepad

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothSearching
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fantroller.pad.bluetooth.BluetoothHidManager
import com.fantroller.pad.bluetooth.HidConnectionState
import com.fantroller.pad.bluetooth.HidReportEncoder
import com.fantroller.pad.controller.GamepadState
import com.fantroller.pad.ui.components.TouchJoystick
import com.fantroller.pad.ui.haptics.HapticManager
import com.fantroller.pad.ui.theme.AccentGreen
import com.fantroller.pad.ui.theme.AccentRed
import com.fantroller.pad.ui.theme.ElectricBlue
import com.fantroller.pad.ui.theme.NeonCyan
import com.fantroller.pad.ui.theme.SlateCard

import com.fantroller.pad.data.ControllerLayout
import com.fantroller.pad.data.ProfileRepository

@Composable
fun VirtualGamepadScreen(
    hidManager: BluetoothHidManager,
    onOpenSettings: () -> Unit = {},
    onOpenConnectDevice: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { ProfileRepository(context) }
    val currentLayout by repository.virtualLayout.collectAsState(initial = ControllerLayout.XBOX)
    val connectionState by hidManager.connectionState.collectAsState()
    val hapticManager = remember { HapticManager(context) }

    var gamepadState by remember { mutableStateOf(GamepadState()) }

    fun updateState(newState: GamepadState) {
        gamepadState = newState
        if (connectionState is HidConnectionState.Connected) {
            hidManager.sendReport(gamepadState)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar: Connection status & System controls
            TopControlHeader(
                connectionState = connectionState,
                onOpenSettings = onOpenSettings,
                onOpenConnectDevice = onOpenConnectDevice
            )

            // Main Controller Layout Body
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Wing: Left Joystick & D-Pad
                LeftControllerWing(
                    onLeftStickMoved = { x, y ->
                        updateState(gamepadState.copy(leftStickX = x, leftStickY = y))
                    },
                    onDpadChanged = { hat ->
                        hapticManager.performClick()
                        updateState(gamepadState.copy(dpadHat = hat))
                    },
                    onL1Changed = { pressed ->
                        hapticManager.performClick()
                        updateState(gamepadState.withButton(GamepadState.BUTTON_LB, pressed))
                    },
                    onL2Changed = { valFloat ->
                        hapticManager.performTick()
                        val pressed = valFloat > 0.1f
                        updateState(
                            gamepadState
                                .copy(leftTrigger = valFloat)
                                .withButton(GamepadState.BUTTON_LT_DIGITAL, pressed)
                        )
                    }
                )

                // Center Console: Select, Start, Home, Share, L3, R3
                CenterUtilityConsole(
                    onButtonChanged = { mask, pressed ->
                        hapticManager.performClick()
                        updateState(gamepadState.withButton(mask, pressed))
                    }
                )

                // Right Wing: ABXY Face Buttons & Right Joystick
                RightControllerWing(
                    layout = currentLayout,
                    onRightStickMoved = { x, y ->
                        updateState(gamepadState.copy(rightStickX = x, rightStickY = y))
                    },
                    onFaceButtonClicked = { mask, pressed ->
                        hapticManager.performClick()
                        updateState(gamepadState.withButton(mask, pressed))
                    },
                    onR1Changed = { pressed ->
                        hapticManager.performClick()
                        updateState(gamepadState.withButton(GamepadState.BUTTON_RB, pressed))
                    },
                    onR2Changed = { valFloat ->
                        hapticManager.performTick()
                        val pressed = valFloat > 0.1f
                        updateState(
                            gamepadState
                                .copy(rightTrigger = valFloat)
                                .withButton(GamepadState.BUTTON_RT_DIGITAL, pressed)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun TopControlHeader(
    connectionState: HidConnectionState,
    onOpenSettings: () -> Unit,
    onOpenConnectDevice: () -> Unit
) {
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Gamepad,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "FANTROLLER",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Connection Status Badge & Devices Button
            val (statusText, statusColor) = when (connectionState) {
                is HidConnectionState.Connected -> Pair("CONNECTED", AccentGreen)
                is HidConnectionState.Connecting -> Pair("CONNECTING...", ElectricBlue)
                is HidConnectionState.Registered -> Pair("READY / PAIRED", NeonCyan)
                else -> Pair("DISCONNECTED", AccentRed)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Clickable Bluetooth Connection Badge
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenConnectDevice() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.BluetoothConnected,
                            contentDescription = "Bluetooth Devices",
                            tint = statusColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Settings Gear Button
                androidx.compose.material3.IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LeftControllerWing(
    onLeftStickMoved: (Float, Float) -> Unit,
    onDpadChanged: (Byte) -> Unit,
    onL1Changed: (Boolean) -> Unit,
    onL2Changed: (Float) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Shoulder Buttons L1 / L2
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GamepadButton(text = "L2", color = SlateCard, onStateChanged = { pressed -> onL2Changed(if (pressed) 1.0f else 0.0f) })
            GamepadButton(text = "L1", color = SlateCard, onStateChanged = onL1Changed)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Left Stick
            TouchJoystick(
                size = 140.dp,
                knobColor = NeonCyan,
                onMoved = onLeftStickMoved
            )

            Spacer(modifier = Modifier.width(16.dp))

            // D-Pad
            DpadControl(onDpadChanged = onDpadChanged)
        }
    }
}

@Composable
private fun RightControllerWing(
    layout: ControllerLayout,
    onRightStickMoved: (Float, Float) -> Unit,
    onFaceButtonClicked: (Int, Boolean) -> Unit,
    onR1Changed: (Boolean) -> Unit,
    onR2Changed: (Float) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Shoulder Buttons R1 / R2
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GamepadButton(text = "R1", color = SlateCard, onStateChanged = onR1Changed)
            GamepadButton(text = "R2", color = SlateCard, onStateChanged = { pressed -> onR2Changed(if (pressed) 1.0f else 0.0f) })
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            // ABXY Face Buttons
            AbxyCluster(
                layout = layout,
                onFaceButtonClicked = onFaceButtonClicked
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Right Stick
            TouchJoystick(
                size = 140.dp,
                knobColor = ElectricBlue,
                onMoved = onRightStickMoved
            )
        }
    }
}

@Composable
private fun CenterUtilityConsole(
    onButtonChanged: (Int, Boolean) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallUtilityButton(text = "SELECT", onStateChanged = { pressed -> onButtonChanged(GamepadState.BUTTON_SELECT, pressed) })
            SmallUtilityButton(text = "HOME", color = NeonCyan, onStateChanged = { pressed -> onButtonChanged(GamepadState.BUTTON_HOME, pressed) })
            SmallUtilityButton(text = "START", onStateChanged = { pressed -> onButtonChanged(GamepadState.BUTTON_START, pressed) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallUtilityButton(text = "L3", color = ElectricBlue, onStateChanged = { pressed -> onButtonChanged(GamepadState.BUTTON_L3, pressed) })
            SmallUtilityButton(text = "SHARE", onStateChanged = { pressed -> onButtonChanged(GamepadState.BUTTON_SHARE, pressed) })
            SmallUtilityButton(text = "R3", color = ElectricBlue, onStateChanged = { pressed -> onButtonChanged(GamepadState.BUTTON_R3, pressed) })
        }
    }
}

@Composable
private fun AbxyCluster(
    layout: ControllerLayout,
    onFaceButtonClicked: (Int, Boolean) -> Unit
) {
    Box(
        modifier = Modifier.size(140.dp),
        contentAlignment = Alignment.Center
    ) {
        // Top Button
        Box(modifier = Modifier.align(Alignment.TopCenter)) {
            CircleButton(text = layout.topLabel, color = layout.topColor, onStateChanged = { pressed -> onFaceButtonClicked(GamepadState.BUTTON_Y, pressed) })
        }
        // Bottom Button
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            CircleButton(text = layout.bottomLabel, color = layout.bottomColor, onStateChanged = { pressed -> onFaceButtonClicked(GamepadState.BUTTON_A, pressed) })
        }
        // Left Button
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            CircleButton(text = layout.leftLabel, color = layout.leftColor, onStateChanged = { pressed -> onFaceButtonClicked(GamepadState.BUTTON_X, pressed) })
        }
        // Right Button
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            CircleButton(text = layout.rightLabel, color = layout.rightColor, onStateChanged = { pressed -> onFaceButtonClicked(GamepadState.BUTTON_B, pressed) })
        }
    }
}

@Composable
private fun DpadControl(onDpadChanged: (Byte) -> Unit) {
    Box(
        modifier = Modifier.size(130.dp),
        contentAlignment = Alignment.Center
    ) {
        // Up
        Box(modifier = Modifier.align(Alignment.TopCenter)) {
            SmallUtilityButton(text = "▲", onStateChanged = { pressed -> onDpadChanged(if (pressed) GamepadState.HAT_UP else GamepadState.HAT_CENTER) })
        }
        // Down
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            SmallUtilityButton(text = "▼", onStateChanged = { pressed -> onDpadChanged(if (pressed) GamepadState.HAT_DOWN else GamepadState.HAT_CENTER) })
        }
        // Left
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            SmallUtilityButton(text = "◀", onStateChanged = { pressed -> onDpadChanged(if (pressed) GamepadState.HAT_LEFT else GamepadState.HAT_CENTER) })
        }
        // Right
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            SmallUtilityButton(text = "▶", onStateChanged = { pressed -> onDpadChanged(if (pressed) GamepadState.HAT_RIGHT else GamepadState.HAT_CENTER) })
        }
    }
}

@Composable
private fun CircleButton(
    text: String,
    color: Color,
    onStateChanged: (Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (isPressed) color else SlateCard)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        onStateChanged(true)
                        tryAwaitRelease()
                        isPressed = false
                        onStateChanged(false)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (isPressed) Color.Black else color
        )
    }
}

@Composable
private fun GamepadButton(
    text: String,
    color: Color,
    onStateChanged: (Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Surface(
        color = if (isPressed) NeonCyan else color,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .size(width = 64.dp, height = 36.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        onStateChanged(true)
                        tryAwaitRelease()
                        isPressed = false
                        onStateChanged(false)
                    }
                )
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (isPressed) Color.Black else Color.White
            )
        }
    }
}

@Composable
private fun SmallUtilityButton(
    text: String,
    color: Color = SlateCard,
    onStateChanged: (Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Surface(
        color = if (isPressed) NeonCyan else color,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier
            .size(width = 44.dp, height = 28.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        onStateChanged(true)
                        tryAwaitRelease()
                        isPressed = false
                        onStateChanged(false)
                    }
                )
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (isPressed) Color.Black else Color.White
            )
        }
    }
}
