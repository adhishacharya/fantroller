package com.fantroller.pad.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fantroller.pad.ui.theme.NeonCyan
import com.fantroller.pad.ui.theme.SlateCard
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Ultra-responsive, smooth Compose Touch Joystick component.
 *
 * @param size Diameter of the joystick base container.
 * @param deadzone Deadzone radius fraction (0.0f..0.5f).
 * @param baseColor Base circle color.
 * @param knobColor Thumb knob color.
 * @param onMoved Callback emitting normalized x, y stick offsets (-1.0f to +1.0f).
 */
@Composable
fun TouchJoystick(
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    deadzone: Float = 0.1f,
    baseColor: Color = SlateCard,
    knobColor: Color = NeonCyan,
    onMoved: (x: Float, y: Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Canvas(
        modifier = modifier
            .size(size)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
                        val maxRadius = size.toPx() / 2f
                        val touchVector = offset - center
                        val (normX, normY, clampedKnob) = processJoystickInput(touchVector, maxRadius, deadzone)
                        knobOffset = clampedKnob
                        onMoved(normX, normY)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
                        val maxRadius = size.toPx() / 2f
                        val touchVector = change.position - center
                        val (normX, normY, clampedKnob) = processJoystickInput(touchVector, maxRadius, deadzone)
                        knobOffset = clampedKnob
                        onMoved(normX, normY)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMoved(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMoved(0f, 0f)
                    }
                )
            }
    ) {
        val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
        val radius = size.toPx() / 2f
        val knobRadius = radius * 0.4f

        // Draw Base Circle
        drawCircle(
            color = baseColor,
            radius = radius,
            center = center,
            alpha = 0.8f
        )

        // Draw Outer Accent Ring
        drawCircle(
            color = knobColor,
            radius = radius,
            center = center,
            style = Stroke(width = 2.dp.toPx()),
            alpha = 0.4f
        )

        // Draw Inner Thumb Knob
        drawCircle(
            color = knobColor,
            radius = knobRadius,
            center = center + knobOffset,
            alpha = 0.9f
        )
    }
}

private fun processJoystickInput(
    vector: Offset,
    maxRadius: Float,
    deadzone: Float
): Triple<Float, Float, Offset> {
    val distance = sqrt(vector.x * vector.x + vector.y * vector.y)
    val angle = atan2(vector.y, vector.x)

    val clampedDistance = distance.coerceAtMost(maxRadius)
    val clampedKnob = Offset(
        x = clampedDistance * cos(angle),
        y = clampedDistance * sin(angle)
    )

    val rawNormalizedRadius = clampedDistance / maxRadius
    val normalizedRadius = if (rawNormalizedRadius < deadzone) {
        0.0f
    } else {
        (rawNormalizedRadius - deadzone) / (1.0f - deadzone)
    }

    val normX = (normalizedRadius * cos(angle)).coerceIn(-1.0f, 1.0f)
    // Note: Compose Canvas Y points downwards, so invert Y to match standard gamepad axes (-1.0 top, +1.0 bottom)
    val normY = (normalizedRadius * sin(angle)).coerceIn(-1.0f, 1.0f)

    return Triple(normX, normY, clampedKnob)
}
