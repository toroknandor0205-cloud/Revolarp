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

/** Revolut-style 3D avatar matching the app profile icon */
@Composable
fun RevolutAvatar(modifier: Modifier = Modifier, size: Dp = 42.dp) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension
        // Bright cyan-blue circle
        drawCircle(Color(0xFF2EB0FF), radius = s / 2f)

        // Neck
        drawOval(
            Color(0xFFE8B89A),
            topLeft = Offset(s * 0.38f, s * 0.72f),
            size = Size(s * 0.24f, s * 0.20f)
        )
        // Face
        drawOval(
            Color(0xFFF0C4A8),
            topLeft = Offset(s * 0.20f, s * 0.26f),
            size = Size(s * 0.60f, s * 0.55f)
        )
        // Ears
        drawOval(Color(0xFFE8B89A), topLeft = Offset(s * 0.12f, s * 0.42f), size = Size(s * 0.12f, s * 0.16f))
        drawOval(Color(0xFFE8B89A), topLeft = Offset(s * 0.76f, s * 0.42f), size = Size(s * 0.12f, s * 0.16f))

        // Hair - short brown, flat top
        val hair = Path().apply {
            moveTo(s * 0.22f, s * 0.42f)
            cubicTo(s * 0.18f, s * 0.22f, s * 0.30f, s * 0.14f, s * 0.50f, s * 0.15f)
            cubicTo(s * 0.70f, s * 0.14f, s * 0.84f, s * 0.22f, s * 0.80f, s * 0.42f)
            cubicTo(s * 0.72f, s * 0.30f, s * 0.28f, s * 0.30f, s * 0.22f, s * 0.42f)
            close()
        }
        drawPath(hair, Color(0xFF6B4423))
        drawPath(Path().apply {
            moveTo(s * 0.28f, s * 0.36f)
            cubicTo(s * 0.35f, s * 0.28f, s * 0.50f, s * 0.26f, s * 0.65f, s * 0.30f)
            cubicTo(s * 0.55f, s * 0.34f, s * 0.40f, s * 0.34f, s * 0.28f, s * 0.36f)
        }, Color(0xFF5A3820))

        // Eyes
        drawCircle(Color(0xFF2A1A12), radius = s * 0.038f, center = Offset(s * 0.38f, s * 0.48f))
        drawCircle(Color(0xFF2A1A12), radius = s * 0.038f, center = Offset(s * 0.62f, s * 0.48f))
        // Brows angled (slightly annoyed)
        drawLine(Color(0xFF3A2418), Offset(s * 0.30f, s * 0.42f), Offset(s * 0.44f, s * 0.40f), strokeWidth = s * 0.028f)
        drawLine(Color(0xFF3A2418), Offset(s * 0.56f, s * 0.40f), Offset(s * 0.70f, s * 0.42f), strokeWidth = s * 0.028f)
        // Nose
        drawLine(Color(0xFFC9957A), Offset(s * 0.50f, s * 0.50f), Offset(s * 0.50f, s * 0.56f), strokeWidth = s * 0.015f)
        // Mouth - slight frown
        drawLine(Color(0xFF8B5A4A), Offset(s * 0.42f, s * 0.64f), Offset(s * 0.58f, s * 0.64f), strokeWidth = s * 0.022f)
    }
}
