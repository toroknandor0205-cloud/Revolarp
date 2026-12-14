package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun SaveScreen(vm: MainViewModel) {
    val accounts by vm.accounts.collectAsState()
    val vault = accounts.find { it.currency == "HUF" }
    var showEdit by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4A9EFF)),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(RevolarpSearch),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = RevolarpMuted, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Search", color = RevolarpMuted)
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(RevolarpSearch),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CreditCard, null, tint = RevolarpText, modifier = Modifier.size(20.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Vacations", color = RevolarpMuted, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                formatHuf(vault?.balance ?: 0.0),
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { showEdit = true }
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(RevolarpPill)
                    .clickable { showEdit = true }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text("Accounts", color = Color.White, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(RevolarpCard)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(RevolarpPill),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.TripOrigin, null, tint = RevolarpMuted, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Goal", color = Color.White, fontWeight = FontWeight.Medium)
                Text("Track your progress", color = RevolarpMuted, fontSize = 13.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(RevolarpPill)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Set", color = Color.White)
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(RevolarpCard)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(RevolarpPill),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FlashOn, null, tint = RevolarpMuted, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("Stash more cash", color = Color.White, fontWeight = FontWeight.Medium)
        }

        Text(
            "SIMULATOR · LOCAL ONLY",
            color = RevolarpPurple.copy(alpha = 0.6f),
            fontSize = 11.sp,
            modifier = Modifier.padding(24.dp),
            fontWeight = FontWeight.Bold
        )
    }

    if (showEdit) {
        EditBalanceDialog(
            current = vault?.balance ?: 0.0,
            onDismiss = { showEdit = false },
            onSave = {
                vm.setBalance("HUF", it)
                showEdit = false
            }
        )
    }
}
