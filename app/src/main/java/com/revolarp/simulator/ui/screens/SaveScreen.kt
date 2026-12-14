package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.ui.components.RevolutBackground
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SaveScreen(vm: MainViewModel) {
    val accounts by vm.accounts.collectAsState()
    val vault = accounts.find { it.currency == "HUF" }

    var showAddMoney by remember { mutableStateOf(false) }
    var showMove by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }
    var showAccountDetails by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }

    RevolutBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(RevolarpAvatar),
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
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(RevolarpSearch),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CreditCard, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 36.dp),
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
                    modifier = Modifier.combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showAccountDetails = true },
                        onLongClick = { showEdit = true }
                    )
                )
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(RevolarpPill)
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { showAccountDetails = true },
                            onLongClick = { showEdit = true }
                        )
                        .padding(horizontal = 22.dp, vertical = 11.dp)
                ) {
                    Text("Accounts", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }
            }

            // Add money · Move · More
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 28.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SaveAction(Icons.Default.ArrowUpward, "Add money") { showAddMoney = true }
                SaveAction(Icons.Default.SwapHoriz, "Move") { showMove = true }
                SaveAction(Icons.Default.MoreHoriz, "More") { showMore = true }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(RevolarpCard.copy(alpha = 0.7f))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(RevolarpPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Search, null, tint = RevolarpMuted, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Text("No transactions yet", color = RevolarpMuted, fontSize = 15.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(RevolarpCard.copy(alpha = 0.7f))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(RevolarpPill),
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(RevolarpCard.copy(alpha = 0.7f))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(RevolarpPill),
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
                Icon(Icons.Default.KeyboardArrowUp, null, tint = RevolarpMuted, modifier = Modifier.size(22.dp))
            }
        }
    }

    if (showAddMoney) AddMoneySheet(vm) { showAddMoney = false }
    if (showMove) MoveSheet(vm) { showMove = false }
    if (showMore) {
        MoreSheet(
            onDismiss = { showMore = false },
            onAccountDetails = { showAccountDetails = true }
        )
    }
    if (showAccountDetails) {
        AccountDetailsSheet(
            name = "Vacations",
            balance = vault?.balance ?: 0.0,
            currency = "HUF",
            onDismiss = { showAccountDetails = false }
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SaveAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(RevolarpPill)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
