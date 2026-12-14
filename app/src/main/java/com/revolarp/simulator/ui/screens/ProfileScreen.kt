package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.ui.components.RevolutAvatar
import com.revolarp.simulator.ui.theme.RevolarpMuted
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileOverlay(onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C10))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF2A2F36))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }

        Spacer(Modifier.height(16.dp))
        Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
            RevolutAvatar(size = 88.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1C212B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Nandor Torok",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("@nandortorok", color = RevolarpMuted, fontSize = 15.sp)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Default.QrCode, null, tint = RevolarpMuted, modifier = Modifier.size(16.dp))
        }

        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Link,
                title = "Get paid",
                subtitle = "Share your\npayment link"
            )
            ProfileCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.PersonAdd,
                title = "Invite friends",
                subtitle = "Share link"
            )
        }

        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C212B))
                .padding(vertical = 8.dp)
        ) {
            ProfileRow(Icons.Default.Person, "Account")
            ProfileRow(Icons.Default.Security, "Security and privacy")
            ProfileRow(Icons.Default.Tune, "Appearance")
            ProfileRow(Icons.Default.Accessibility, "Accessibility")
            ProfileRow(Icons.Default.Campaign, "Share feedback")
            ProfileRow(Icons.AutoMirrored.Filled.HelpOutline, "Help")
        }

        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C212B))
                .padding(vertical = 8.dp)
        ) {
            ProfileRow(Icons.AutoMirrored.Filled.MenuBook, "Open source licenses")
            ProfileRow(Icons.AutoMirrored.Filled.Logout, "Log out")
        }

        Spacer(Modifier.height(28.dp))
        Text(
            "Version 5.138",
            color = RevolarpMuted,
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Last login ${SimpleDateFormat("HH:mm MMM d, yyyy", Locale.ENGLISH).format(Date())}",
            color = RevolarpMuted,
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun ProfileCard(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF1C212B))
            .padding(16.dp)
            .heightIn(min = 110.dp)
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Text(subtitle, color = RevolarpMuted, fontSize = 13.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}
