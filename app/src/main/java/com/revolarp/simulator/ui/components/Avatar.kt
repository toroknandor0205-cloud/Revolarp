package com.revolarp.simulator.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Revolut-style 3D cartoon avatar approximation */
@Composable
fun RevolutAvatar(modifier: Modifier = Modifier, size: Dp = 42.dp) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension
        // Blue circle background
        drawCircle(Color(0xFF3BA0FF), radius = s / 2f)
        // Neck
        drawOval(
            Color(0xFFE8B89A),
            topLeft = Offset(s * 0.38f, s * 0.72f),
            size = Size(s * 0.24f, s * 0.22f)
        )
        // Face
        drawOval(
            Color(0xFFF0C4A8),
            topLeft = Offset(s * 0.22f, s * 0.28f),
            size = Size(s * 0.56f, s * 0.52f)
        )
        // Hair
        val hair = Path().apply {
            moveTo(s * 0.18f, s * 0.42f)
            cubicTo(s * 0.15f, s * 0.18f, s * 0.35f, s * 0.12f, s * 0.5f, s * 0.14f)
            cubicTo(s * 0.7f, s * 0.12f, s * 0.88f, s * 0.2f, s * 0.82f, s * 0.42f)
            cubicTo(s * 0.78f, s * 0.28f, s * 0.22f, s * 0.28f, s * 0.18f, s * 0.42f)
            close()
        }
        drawPath(hair, Color(0xFF5C3A28))
        // Eyes
        drawCircle(Color(0xFF2A1A12), radius = s * 0.035f, center = Offset(s * 0.38f, s * 0.48f))
        drawCircle(Color(0xFF2A1A12), radius = s * 0.035f, center = Offset(s * 0.62f, s * 0.48f))
        // Brows
        drawLine(
            Color(0xFF3A2418),
            Offset(s * 0.3f, s * 0.42f),
            Offset(s * 0.44f, s * 0.40f),
            strokeWidth = s * 0.03f
        )
        drawLine(
            Color(0xFF3A2418),
            Offset(s * 0.56f, s * 0.40f),
            Offset(s * 0.7f, s * 0.42f),
            strokeWidth = s * 0.03f
        )
        // Mouth (slight frown)
        drawLine(
            Color(0xFF8B5A4A),
            Offset(s * 0.42f, s * 0.62f),
            Offset(s * 0.58f, s * 0.62f),
            strokeWidth = s * 0.025f
        )
    }
}
