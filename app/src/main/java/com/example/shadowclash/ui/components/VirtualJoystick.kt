package com.example.shadowclash.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.shadowclash.ui.theme.ShadowGold
import com.example.shadowclash.ui.theme.ShadowPurple
import kotlin.math.sqrt

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (x: Float, y: Float) -> Unit
) {
    val baseRadius = 60f
    val knobRadius = 26f
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(150.dp)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dragVector = offset - center
                        val dist = dragVector.getDistance()
                        val clampedOffset = if (dist > baseRadius) {
                            dragVector * (baseRadius / dist)
                        } else {
                            dragVector
                        }
                        knobOffset = clampedOffset
                        onMove(clampedOffset.x / baseRadius, clampedOffset.y / baseRadius)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val newOffset = knobOffset + dragAmount
                        val dist = newOffset.getDistance()
                        val clampedOffset = if (dist > baseRadius) {
                            newOffset * (baseRadius / dist)
                        } else {
                            newOffset
                        }
                        knobOffset = clampedOffset
                        onMove(clampedOffset.x / baseRadius, clampedOffset.y / baseRadius)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer Base Ring
            drawCircle(
                color = Color(0x33000000),
                radius = baseRadius + 14f,
                center = center
            )
            drawCircle(
                color = Color(0x664C1D95),
                radius = baseRadius,
                center = center
            )
            drawCircle(
                color = ShadowPurple.copy(alpha = 0.5f),
                radius = baseRadius,
                center = center,
                style = Stroke(width = 2.5f)
            )

            // Crosshair lines
            drawLine(
                color = ShadowPurple.copy(alpha = 0.25f),
                start = Offset(center.x - baseRadius + 10f, center.y),
                end = Offset(center.x + baseRadius - 10f, center.y),
                strokeWidth = 1.5f
            )
            drawLine(
                color = ShadowPurple.copy(alpha = 0.25f),
                start = Offset(center.x, center.y - baseRadius + 10f),
                end = Offset(center.x, center.y + baseRadius - 10f),
                strokeWidth = 1.5f
            )

            // Inner Thumb Knob
            val currentKnobCenter = center + knobOffset
            drawCircle(
                color = Color(0x881E1B4B),
                radius = knobRadius + 4f,
                center = currentKnobCenter
            )
            drawCircle(
                color = ShadowGold.copy(alpha = 0.85f),
                radius = knobRadius,
                center = currentKnobCenter
            )
            drawCircle(
                color = Color.White,
                radius = knobRadius * 0.45f,
                center = currentKnobCenter
            )
        }
    }
}
