package com.fantroller.pad.bluetooth

/**
 * Standard USB/Bluetooth HID Gamepad Report Descriptor.
 *
 * Descriptor layout:
 * - Report ID: 1
 * - 16 Digital Buttons (2 bytes)
 * - 8-Direction Hat Switch / D-Pad (4 bits + 4 bits padding = 1 byte)
 * - Left Analog Stick X, Y (2 bytes, signed -127..127)
 * - Right Analog Stick X, Y (2 bytes, signed -127..127)
 * - Left Trigger & Right Trigger (2 bytes, unsigned 0..255)
 * Total report payload length: 9 bytes
 */
object HidDescriptor {
    val GAMEPAD_DESCRIPTOR = byteArrayOf(
        0x05.toByte(), 0x01.toByte(), // USAGE_PAGE (Generic Desktop)
        0x09.toByte(), 0x05.toByte(), // USAGE (Gamepad)
        0xa1.toByte(), 0x01.toByte(), // COLLECTION (Application)

        0x85.toByte(), 0x01.toByte(), //   REPORT_ID (1)

        // --- 16 Digital Buttons (2 bytes) ---
        0x05.toByte(), 0x09.toByte(), //   USAGE_PAGE (Button)
        0x19.toByte(), 0x01.toByte(), //   USAGE_MINIMUM (Button 1)
        0x29.toByte(), 0x10.toByte(), //   USAGE_MAXIMUM (Button 16)
        0x15.toByte(), 0x00.toByte(), //   LOGICAL_MINIMUM (0)
        0x25.toByte(), 0x01.toByte(), //   LOGICAL_MAXIMUM (1)
        0x75.toByte(), 0x01.toByte(), //   REPORT_SIZE (1)
        0x95.toByte(), 0x10.toByte(), //   REPORT_COUNT (16)
        0x81.toByte(), 0x02.toByte(), //   INPUT (Data,Var,Abs)

        // --- D-Pad / Hat Switch (4 bits) ---
        0x05.toByte(), 0x01.toByte(), //   USAGE_PAGE (Generic Desktop)
        0x09.toByte(), 0x39.toByte(), //   USAGE (Hat switch)
        0x15.toByte(), 0x00.toByte(), //   LOGICAL_MINIMUM (0)
        0x25.toByte(), 0x08.toByte(), //   LOGICAL_MAXIMUM (8)
        0x35.toByte(), 0x00.toByte(), //   PHYSICAL_MINIMUM (0)
        0x46.toByte(), 0x3b.toByte(), 0x01.toByte(), // PHYSICAL_MAXIMUM (315 deg)
        0x65.toByte(), 0x14.toByte(), //   UNIT (Eng Rot: Angular Pos in Deg)
        0x75.toByte(), 0x04.toByte(), //   REPORT_SIZE (4)
        0x95.toByte(), 0x01.toByte(), //   REPORT_COUNT (1)
        0x81.toByte(), 0x42.toByte(), //   INPUT (Data,Var,Abs,Null)

        // --- Hat Switch Padding (4 bits) ---
        0x75.toByte(), 0x04.toByte(), //   REPORT_SIZE (4)
        0x95.toByte(), 0x01.toByte(), //   REPORT_COUNT (1)
        0x81.toByte(), 0x03.toByte(), //   INPUT (Cnst,Var,Abs)

        // --- Analog Sticks: X, Y, Z, Rz (4 bytes, signed -127 to +127) ---
        0x05.toByte(), 0x01.toByte(), //   USAGE_PAGE (Generic Desktop)
        0x09.toByte(), 0x30.toByte(), //   USAGE (X - Left Stick X)
        0x09.toByte(), 0x31.toByte(), //   USAGE (Y - Left Stick Y)
        0x09.toByte(), 0x32.toByte(), //   USAGE (Z - Right Stick X)
        0x09.toByte(), 0x35.toByte(), //   USAGE (Rz - Right Stick Y)
        0x15.toByte(), 0x81.toByte(), //   LOGICAL_MINIMUM (-127)
        0x25.toByte(), 0x7f.toByte(), //   LOGICAL_MAXIMUM (127)
        0x75.toByte(), 0x08.toByte(), //   REPORT_SIZE (8)
        0x95.toByte(), 0x04.toByte(), //   REPORT_COUNT (4)
        0x81.toByte(), 0x02.toByte(), //   INPUT (Data,Var,Abs)

        // --- Analog Triggers: Rx, Ry (2 bytes, unsigned 0 to 255) ---
        0x05.toByte(), 0x01.toByte(), //   USAGE_PAGE (Generic Desktop)
        0x09.toByte(), 0x33.toByte(), //   USAGE (Rx - Left Trigger)
        0x09.toByte(), 0x34.toByte(), //   USAGE (Ry - Right Trigger)
        0x15.toByte(), 0x00.toByte(), //   LOGICAL_MINIMUM (0)
        0x26.toByte(), 0xff.toByte(), 0x00.toByte(), // LOGICAL_MAXIMUM (255)
        0x75.toByte(), 0x08.toByte(), //   REPORT_SIZE (8)
        0x95.toByte(), 0x02.toByte(), //   REPORT_COUNT (2)
        0x81.toByte(), 0x02.toByte(), //   INPUT (Data,Var,Abs)

        0xc0.toByte()                 // END_COLLECTION
    )

    const val REPORT_ID_GAMEPAD: Byte = 1
    const val REPORT_LENGTH: Int = 9
}
