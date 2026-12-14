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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun MoveMoneyScreen(vm: MainViewModel, onBack: () -> Unit) {
    val accounts by vm.accounts.collectAsState()
    val huf = accounts.find { it.currency == "HUF" }
    val vac = accounts.find { it.currency == "VAC" }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var fromHuf by remember { mutableStateOf(true) }

    val amountVal = amount.toDoubleOrNull() ?: 0.0
    val fromBal = if (fromHuf) huf?.balance ?: 0.0 else vac?.balance ?: 0.0
    val toBal = if (fromHuf) vac?.balance ?: 0.0 else huf?.balance ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RevolarpBlack)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(RevolarpPill)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("Move money", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(28.dp))

        Box {
            Column {
                // From card
                MoveAccountCard(
                    isHuf = fromHuf,
                    balance = fromBal,
                    amountPrefix = "-",
                    amount = amount,
                    onAmountChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    showCursor = true
                )
                Spacer(Modifier.height(10.dp))
                // To card
                MoveAccountCard(
                    isHuf = !fromHuf,
                    balance = toBal,
                    amountPrefix = "+",
                    amount = amount,
                    onAmountChange = {},
                    showCursor = false
                )
            }
            // Swap button
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { fromHuf = !fromHuf },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowDownward, null, tint = Color.Black, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(RevolarpCard)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            BasicTextField(
                value = note,
                onValueChange = { note = it },
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (note.isEmpty()) Text("Add note", color = RevolarpMuted, fontSize = 15.sp)
                    inner()
                }
            )
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = {
                if (amountVal > 0) {
                    val from = if (fromHuf) "HUF" else "VAC"
                    val to = if (fromHuf) "VAC" else "HUF"
                    vm.moveMoney(from, to, amountVal, note)
                    onBack()
                }
            },
            enabled = amountVal > 0,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .height(54.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RevolarpPill,
                disabledContainerColor = RevolarpCard,
                contentColor = Color.White,
                disabledContentColor = RevolarpMuted
            )
        ) {
            Text("Move", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MoveAccountCard(
    isHuf: Boolean,
    balance: Double,
    amountPrefix: String,
    amount: String,
    onAmountChange: (String) -> Unit,
    showCursor: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(RevolarpCard)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isHuf) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFCE2939), Color.White, Color(0xFF477050))
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4A9EFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AccountBalanceWallet,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isHuf) "HUF" else "Vacations",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Icon(Icons.Default.KeyboardArrowDown, null, tint = RevolarpMuted, modifier = Modifier.size(18.dp))
            }
            Text("Balance: ${formatHuf(balance)}", color = RevolarpMuted, fontSize = 13.sp)
        }
        if (showCursor) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(amountPrefix, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Text("Ft", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                BasicTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(RevolarpPurple),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.widthIn(min = 24.dp),
                    decorationBox = { inner ->
                        if (amount.isEmpty()) Text("0", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                        inner()
                    }
                )
            }
        } else {
            Text(
                "$amountPrefix${formatHuf(amount.toDoubleOrNull() ?: 0.0).removePrefix("Ft ").let { "Ft$it" }}",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
