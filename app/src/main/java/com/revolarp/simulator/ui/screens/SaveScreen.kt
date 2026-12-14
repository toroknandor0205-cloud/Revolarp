package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(RevolarpAvatar),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(RevolarpSearch),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = RevolarpMuted, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Search", color = RevolarpMuted, fontSize = 15.sp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(RevolarpSearch),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CreditCard, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Vacations", color = RevolarpMuted, fontSize = 15.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                formatHuf(vault?.balance ?: 0.0),
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                modifier = Modifier.clickable { showEdit = true }
            )
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(RevolarpPill)
                    .clickable { showEdit = true }
                    .padding(horizontal = 22.dp, vertical = 11.dp)
            ) {
                Text("Accounts", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            }
        }

        Spacer(Modifier.height(32.dp))

        // Goal card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(RevolarpCard)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(RevolarpPill),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.TripOrigin, null, tint = RevolarpMuted, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Goal", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                Text("Track your progress", color = RevolarpMuted, fontSize = 13.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(RevolarpPill)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Set", color = Color.White, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Stash more cash
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(RevolarpCard)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(RevolarpPill),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FlashOn, null, tint = RevolarpMuted, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(
                "Stash more cash",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Default.KeyboardArrowUp,
                null,
                tint = RevolarpMuted,
                modifier = Modifier.size(22.dp)
            )
        }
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
