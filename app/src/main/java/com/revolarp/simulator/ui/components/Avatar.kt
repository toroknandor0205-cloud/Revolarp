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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val AVATAR_PARTS = listOf("avatar_part_0.b64", "avatar_part_1.b64", "avatar_part_2.b64", "avatar_part_3.b64", "avatar_part_4.b64")

@Composable
fun RevolutAvatar(modifier: Modifier = Modifier, size: Dp = 42.dp) {
    val context = LocalContext.current
    val bitmap = remember {
        runCatching {
            val b64 = AVATAR_PARTS.joinToString("") { name ->
                context.assets.open(name).bufferedReader().use { it.readText() }
            }
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = modifier.size(size).clip(CircleShape)
        )
    }
}
