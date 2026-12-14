package com.revolarp.simulator.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Embedded Revolut-style avatar JPEG (from user screenshot). */
private const val AVATAR_B64 =
    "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"

@Composable
fun RevolutAvatar(modifier: Modifier = Modifier, size: Dp = 42.dp) {
    val bitmap = remember {
        runCatching {
            val bytes = Base64.decode(AVATAR_B64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = modifier.size(size).clip(CircleShape)
        )
    } else {
        // Safe fallback if decode fails — never crash the lock screen
        Canvas(modifier = modifier.size(size).clip(CircleShape)) {
            val s = this.size.minDimension
            drawCircle(Color(0xFF3BA0FF), radius = s / 2f)
            drawOval(
                Color(0xFFF0C4A8),
                topLeft = Offset(s * 0.22f, s * 0.28f),
                size = Size(s * 0.56f, s * 0.52f)
            )
            val hair = Path().apply {
                moveTo(s * 0.18f, s * 0.42f)
                cubicTo(s * 0.15f, s * 0.18f, s * 0.35f, s * 0.12f, s * 0.5f, s * 0.14f)
                cubicTo(s * 0.7f, s * 0.12f, s * 0.88f, s * 0.2f, s * 0.82f, s * 0.42f)
                cubicTo(s * 0.78f, s * 0.28f, s * 0.22f, s * 0.28f, s * 0.18f, s * 0.42f)
                close()
            }
            drawPath(hair, Color(0xFF5C3A28))
            drawCircle(Color(0xFF2A1A12), radius = s * 0.035f, center = Offset(s * 0.38f, s * 0.48f))
            drawCircle(Color(0xFF2A1A12), radius = s * 0.035f, center = Offset(s * 0.62f, s * 0.48f))
        }
    }
}
