package com.fantroller.pad.controller

/**
 * Atomic in-memory representation of game controller input state.
 *
 * This data class is latency-optimized and holds normalized physical control values:
 * - [buttons]: 16-bit bitfield where bit 0..15 map to HID Buttons 1..16.
 * - [leftStickX], [leftStickY]: Normalized left analog stick values (-1.0f to 1.0f).
 * - [rightStickX], [rightStickY]: Normalized right analog stick values (-1.0f to 1.0f).
 * - [leftTrigger], [rightTrigger]: Normalized trigger values (0.0f to 1.0f).
 * - [dpadHat]: D-Pad Hat switch state (0=Up, 1=Up-Right, 2=Right, 3=Down-Right, 4=Down, 5=Down-Left, 6=Left, 7=Up-Left, 8=Released).
 */
data class GamepadState(
    val buttons: Int = 0,
    val leftStickX: Float = 0.0f,
    val leftStickY: Float = 0.0f,
    val rightStickX: Float = 0.0f,
    val rightStickY: Float = 0.0f,
    val leftTrigger: Float = 0.0f,
    val rightTrigger: Float = 0.0f,
    val dpadHat: Byte = HAT_CENTER
) {
    companion object {
        const val HAT_UP: Byte = 0
        const val HAT_UP_RIGHT: Byte = 1
        const val HAT_RIGHT: Byte = 2
        const val HAT_DOWN_RIGHT: Byte = 3
        const val HAT_DOWN: Byte = 4
        const val HAT_DOWN_LEFT: Byte = 5
        const val HAT_LEFT: Byte = 6
        const val HAT_UP_LEFT: Byte = 7
        const val HAT_CENTER: Byte = 8

        // Individual Button Bitmasks (16-bit)
        const val BUTTON_A: Int = 1 shl 0
        const val BUTTON_B: Int = 1 shl 1
        const val BUTTON_X: Int = 1 shl 2
        const val BUTTON_Y: Int = 1 shl 3
        const val BUTTON_LB: Int = 1 shl 4
        const val BUTTON_RB: Int = 1 shl 5
        const val BUTTON_LT_DIGITAL: Int = 1 shl 6
        const val BUTTON_RT_DIGITAL: Int = 1 shl 7
        const val BUTTON_SELECT: Int = 1 shl 8
        const val BUTTON_START: Int = 1 shl 9
        const val BUTTON_L3: Int = 1 shl 10
        const val BUTTON_R3: Int = 1 shl 11
        const val BUTTON_HOME: Int = 1 shl 12
        const val BUTTON_SHARE: Int = 1 shl 13
        const val BUTTON_EXTRA1: Int = 1 shl 14
        const val BUTTON_EXTRA2: Int = 1 shl 15
    }

    /**
     * Returns a copy with the given button bit toggled on or off.
     */
    fun withButton(buttonMask: Int, pressed: Boolean): GamepadState {
        val newButtons = if (pressed) {
            buttons or buttonMask
        } else {
            buttons and buttonMask.inv()
        }
        return copy(buttons = newButtons)
    }

    /**
     * Resets all inputs to neutral/released state.
     */
    fun neutral(): GamepadState = GamepadState()
}
