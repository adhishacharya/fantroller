package com.fantroller.pad.bluetooth

import com.fantroller.pad.controller.GamepadState
import kotlin.math.roundToInt

/**
 * Encodes a [GamepadState] into a standard 9-byte HID report matching [HidDescriptor].
 */
object HidReportEncoder {

    /**
     * Encodes [state] into a 9-byte HID Gamepad report payload.
     *
     * @param state The current controller input state.
     * @param buffer Optional target ByteArray (must be size >= 9) to avoid garbage allocation.
     * @return 9-byte ByteArray containing the encoded HID report.
     */
    fun encode(state: GamepadState, buffer: ByteArray = ByteArray(HidDescriptor.REPORT_LENGTH)): ByteArray {
        require(buffer.size >= HidDescriptor.REPORT_LENGTH) {
            "Buffer size must be at least ${HidDescriptor.REPORT_LENGTH} bytes"
        }

        // Byte 0: Buttons 1..8
        buffer[0] = (state.buttons and 0xFF).toByte()

        // Byte 1: Buttons 9..16
        buffer[1] = ((state.buttons shr 8) and 0xFF).toByte()

        // Byte 2: D-Pad Hat Switch (Bits 0..3 = Hat 0..8, Bits 4..7 = 0)
        val hatValue = (state.dpadHat.toInt() and 0x0F)
        buffer[2] = hatValue.toByte()

        // Byte 3: Left Stick X (-127 to +127)
        buffer[3] = scaleSignedAxis(state.leftStickX)

        // Byte 4: Left Stick Y (-127 to +127)
        buffer[4] = scaleSignedAxis(state.leftStickY)

        // Byte 5: Right Stick X (-127 to +127)
        buffer[5] = scaleSignedAxis(state.rightStickX)

        // Byte 6: Right Stick Y (-127 to +127)
        buffer[6] = scaleSignedAxis(state.rightStickY)

        // Byte 7: Left Trigger (0 to 255)
        buffer[7] = scaleUnsignedTrigger(state.leftTrigger)

        // Byte 8: Right Trigger (0 to 255)
        buffer[8] = scaleUnsignedTrigger(state.rightTrigger)

        return buffer
    }

    private fun scaleSignedAxis(value: Float): Byte {
        val clamped = value.coerceIn(-1.0f, 1.0f)
        return (clamped * 127.0f).roundToInt().coerceIn(-127, 127).toByte()
    }

    private fun scaleUnsignedTrigger(value: Float): Byte {
        val clamped = value.coerceIn(0.0f, 1.0f)
        return (clamped * 255.0f).roundToInt().coerceIn(0, 255).toByte()
    }
}
