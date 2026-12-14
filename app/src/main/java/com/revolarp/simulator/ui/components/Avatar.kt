package com.revolarp.simulator.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val AVATAR_B64: String =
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
    }
}
