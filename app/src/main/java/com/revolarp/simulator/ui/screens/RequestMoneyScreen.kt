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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun RequestMoneyScreen(vm: MainViewModel, onBack: () -> Unit) {
    val accounts by vm.accounts.collectAsState()
    val huf = accounts.find { it.currency == "HUF" }?.balance ?: 0.0
    var amount by remember { mutableStateOf("") }
    var from by remember { mutableStateOf("ZSUZSANNA") }
    var note by remember { mutableStateOf("") }

    val amountVal = amount.toDoubleOrNull() ?: 0.0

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
            Text("Request money", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(48.dp))

        // Big amount input
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ft", color = RevolarpMuted, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                BasicTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    textStyle = TextStyle(
                        color = if (amount.isEmpty()) RevolarpMuted else Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(RevolarpPurple),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    decorationBox = { inner ->
                        if (amount.isEmpty()) {
                            Text("0", color = RevolarpMuted, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                        }
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Balance: ${formatHuf(huf)}", color = RevolarpMuted, fontSize = 14.sp)
        }

        Spacer(Modifier.height(28.dp))

        // From picker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(RevolarpCard)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(RevolarpPill),
                contentAlignment = Alignment.Center
            ) {
                Text(from.take(2).uppercase(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = from,
                onValueChange = { from = it },
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                singleLine = true,
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("From ", color = Color.White, fontSize = 15.sp)
                        Box { inner() }
                        Text(" · HUF", color = Color.White, fontSize = 15.sp)
                    }
                }
            )
            Icon(Icons.Default.KeyboardArrowDown, null, tint = RevolarpMuted)
        }

        Spacer(Modifier.height(14.dp))

        // Note
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(RevolarpCard)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = note,
                onValueChange = { note = it },
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                singleLine = true,
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (note.isEmpty()) Text("Add note", color = RevolarpMuted, fontSize = 15.sp)
                    inner()
                }
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(RevolarpPill)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("GIF", color = RevolarpMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = {
                if (amountVal > 0 && from.isNotBlank()) {
                    vm.addTransaction(
                        title = "From $from",
                        merchant = from,
                        amount = amountVal,
                        category = TransactionCategory.TRANSFER,
                        note = note
                    )
                    onBack()
                }
            },
            enabled = amountVal > 0 && from.isNotBlank(),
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
            Text("Send request", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
