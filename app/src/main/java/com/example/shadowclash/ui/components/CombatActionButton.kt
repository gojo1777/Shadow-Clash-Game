package com.example.shadowclash.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shadowclash.ui.theme.ShadowDark
import com.example.shadowclash.ui.theme.TextPrimary

@Composable
fun CombatActionButton(
    icon: ImageVector,
    label: String,
    primaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
    isEnabled: Boolean = true,
    energyRatio: Float = 1.0f,
    isHighlighted: Boolean = false,
    testTag: String = "combat_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.88f else 1.0f, label = "button_scale")

    val bgBrush = if (isEnabled) {
        if (isHighlighted) {
            Brush.radialGradient(
                colors = listOf(primaryColor, primaryColor.copy(alpha = 0.6f), ShadowDark)
            )
        } else {
            Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.45f), ShadowDark, Color(0xFF09090E))
            )
        }
    } else {
        Brush.radialGradient(
            colors = listOf(Color(0xFF26262E), Color(0xFF131317))
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = if (isHighlighted) 2.5.dp else 1.5.dp,
                color = if (isEnabled) (if (isHighlighted) primaryColor else primaryColor.copy(alpha = 0.7f)) else Color(0xFF3F3F4E),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = isEnabled,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isEnabled) (if (isHighlighted) Color.White else primaryColor) else Color(0xFF71717A),
                modifier = Modifier.size(size * 0.44f)
            )
            if (label.isNotEmpty()) {
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isEnabled) TextPrimary else Color(0xFF71717A),
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}
