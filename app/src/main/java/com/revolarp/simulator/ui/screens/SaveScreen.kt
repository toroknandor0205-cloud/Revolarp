package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun SaveScreen(vm: MainViewModel) {
    val accounts by vm.accounts.collectAsState()
    val vault = accounts.find { it.currency == "VAC" }
    val main = accounts.find { it.currency == "HUF" }
    var showEdit by remember { mutableStateOf(false) }
    var showAddMoney by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A1510), RevolarpBlack, RevolarpBlack)
                    )
                )
        ) {
            TopBar(onAvatar = { showProfile = true }, onCards = { })

            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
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
                        .background(Color(0xFF4A4238))
                        .clickable { showEdit = true }
                        .padding(horizontal = 22.dp, vertical = 11.dp)
                ) {
                    Text("Accounts", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }
            }

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SaveAction(Icons.Default.ArrowUpward, "Add money") { showAddMoney = true }
                SaveAction(Icons.Default.SwapHoriz, "Move") { showEdit = true }
                SaveAction(Icons.Default.MoreHoriz, "More") { showEdit = true }
            }

            Spacer(Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(RevolarpCard)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(RevolarpPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Search, null, tint = RevolarpMuted, modifier = Modifier.size(20.dp))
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
                    .background(RevolarpCard)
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
                    .background(RevolarpCard)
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

        if (showAddMoney) {
            AddMoneyOverlay(
                vacBalance = vault?.balance ?: 0.0,
                mainBalance = main?.balance ?: 0.0,
                onBack = { showAddMoney = false },
                onAdd = { amount ->
                    if (amount > 0) {
                        // move from Main HUF into Vacations
                        vm.moveMoney("HUF", "VAC", amount, "Add money")
                    }
                    showAddMoney = false
                }
            )
        }

        if (showProfile) {
            ProfileOverlay(onClose = { showProfile = false })
        }
    }

    if (showEdit) {
        EditBalanceDialog(
            current = vault?.balance ?: 0.0,
            onDismiss = { showEdit = false },
            onSave = {
                vm.setBalance(vault?.currency ?: "VAC", it)
                showEdit = false
            }
        )
    }
}

@Composable
private fun AddMoneyOverlay(
    vacBalance: Double,
    mainBalance: Double,
    onBack: () -> Unit,
    onAdd: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull() ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C10))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2A2F36))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Vacations", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Balance: ${formatHuf(vacBalance)}", color = RevolarpMuted, fontSize = 13.sp)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4A9EFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.weight(1f))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Ft ",
                    color = if (amountText.isEmpty()) Color(0xFF6B7280) else Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
                BasicTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    cursorBrush = SolidColor(Color(0xFF4A9EFF)),
                    decorationBox = { inner ->
                        if (amountText.isEmpty()) {
                            Text("0", color = Color(0xFF6B7280), fontSize = 40.sp, fontWeight = FontWeight.Bold)
                        }
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF2A2F36))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // HU flag
                Box(modifier = Modifier.size(18.dp).clip(CircleShape)) {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFFCE2939)))
                        Box(Modifier.weight(1f).fillMaxWidth().background(Color.White))
                        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFF477050)))
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text("Main · ${formatHuf(mainBalance)}", color = Color.White, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onAdd(amount) },
            enabled = amount > 0,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .height(54.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF3A4252),
                disabledContainerColor = Color(0xFF2A2F36),
                contentColor = Color.White,
                disabledContentColor = RevolarpMuted
            )
        ) {
            Text("Add money", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SaveAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(Color(0xFF4A4238))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
