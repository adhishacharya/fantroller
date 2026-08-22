package com.fantroller.pad.bluetooth

import com.fantroller.pad.controller.GamepadState
import org.junit.Assert.assertEquals
import org.junit.Test

class HidReportEncoderTest {

    @Test
    fun testDefaultGamepadStateEncodesToNeutralReport() {
        val state = GamepadState()
        val report = HidReportEncoder.encode(state)

        assertEquals(9, report.size)
        assertEquals(0.toByte(), report[0]) // Buttons 1..8
        assertEquals(0.toByte(), report[1]) // Buttons 9..16
        assertEquals(GamepadState.HAT_CENTER, report[2]) // D-Pad Hat released (8)
        assertEquals(0.toByte(), report[3]) // Left Stick X
        assertEquals(0.toByte(), report[4]) // Left Stick Y
        assertEquals(0.toByte(), report[5]) // Right Stick X
        assertEquals(0.toByte(), report[6]) // Right Stick Y
        assertEquals(0.toByte(), report[7]) // Left Trigger (0)
        assertEquals(0.toByte(), report[8]) // Right Trigger (0)
    }

    @Test
    fun testButtonBitmaskEncoding() {
        val state = GamepadState()
            .withButton(GamepadState.BUTTON_A, true)
            .withButton(GamepadState.BUTTON_START, true)
            .withButton(GamepadState.BUTTON_L3, true)

        val report = HidReportEncoder.encode(state)

        assertEquals(129.toByte(), report[0]) // Button A (Bit 0 = 1) + Button START (Bit 7 = 128) = 129
        assertEquals(1.toByte(), report[1])   // Button L3 (Bit 8 -> Byte 1 Bit 0) = 1
    }

    @Test
    fun testAnalogSticksAndTriggersScaling() {
        val state = GamepadState(
            leftStickX = -1.0f,
            leftStickY = 1.0f,
            rightStickX = 0.5f,
            rightStickY = -0.5f,
            leftTrigger = 1.0f,
            rightTrigger = 0.5f,
            dpadHat = GamepadState.HAT_UP_RIGHT
        )

        val report = HidReportEncoder.encode(state)

        assertEquals(GamepadState.HAT_UP_RIGHT, report[2])
        assertEquals((-127).toByte(), report[3]) // Left Stick X: -1.0 -> -127
        assertEquals(127.toByte(), report[4])   // Left Stick Y: 1.0 -> 127
        assertEquals(64.toByte(), report[5])    // Right Stick X: 0.5 -> 64
        assertEquals((-63).toByte(), report[6]) // Right Stick Y: -0.5 -> -63
        assertEquals(255, report[7].toInt() and 0xFF) // Left Trigger: 1.0 -> 255
        assertEquals(128, report[8].toInt() and 0xFF) // Right Trigger: 0.5 -> 128 (approx)
    }
}
