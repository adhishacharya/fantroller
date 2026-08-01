package com.fantroller.pad.bluetooth

import com.fantroller.pad.controller.GamepadState
import org.junit.Assert.assertEquals
import org.junit.Test

class HidReportEncoderTest {

    @Test
    fun testNeutralStateEncoding() {
        val state = GamepadState()
        val report = HidReportEncoder.encode(state)

        assertEquals(9, report.size)
        assertEquals(0x00.toByte(), report[0]) // Buttons 1..8
        assertEquals(0x00.toByte(), report[1]) // Buttons 9..16
        assertEquals(0x08.toByte(), report[2]) // Hat center = 8
        assertEquals(0x00.toByte(), report[3]) // LX
        assertEquals(0x00.toByte(), report[4]) // LY
        assertEquals(0x00.toByte(), report[5]) // RX
        assertEquals(0x00.toByte(), report[6]) // RY
        assertEquals(0x00.toByte(), report[7]) // LT
        assertEquals(0x00.toByte(), report[8]) // RT
    }

    @Test
    fun testButtonAAndBEncoding() {
        val state = GamepadState()
            .withButton(GamepadState.BUTTON_A, true)
            .withButton(GamepadState.BUTTON_B, true)

        val report = HidReportEncoder.encode(state)

        // Button A (bit 0 = 1) + Button B (bit 1 = 2) => 3
        assertEquals(3.toByte(), report[0])
        assertEquals(0.toByte(), report[1])
    }

    @Test
    fun testButtonSelectAndStartEncoding() {
        val state = GamepadState()
            .withButton(GamepadState.BUTTON_SELECT, true)
            .withButton(GamepadState.BUTTON_START, true)

        val report = HidReportEncoder.encode(state)

        // BUTTON_SELECT is bit 8 (0x01 in byte 1), BUTTON_START is bit 9 (0x02 in byte 1) => 3
        assertEquals(0.toByte(), report[0])
        assertEquals(3.toByte(), report[1])
    }

    @Test
    fun testAnalogSticksAndTriggersEncoding() {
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

        assertEquals(1.toByte(), report[2]) // HAT_UP_RIGHT = 1
        assertEquals((-127).toByte(), report[3]) // Left Stick X
        assertEquals(127.toByte(), report[4])   // Left Stick Y
        assertEquals(64.toByte(), report[5])    // Right Stick X (0.5 * 127 = 63.5 -> 64)
        assertEquals((-63).toByte(), report[6])  // Right Stick Y (-0.5 * 127 = -63.5 -> -63)
        assertEquals((-1).toByte(), report[7])   // Left Trigger (1.0 * 255 = 255 -> 0xFF -> -1)
        assertEquals(128.toByte(), report[8])   // Right Trigger (0.5 * 255 = 127.5 -> 128)
    }
}
