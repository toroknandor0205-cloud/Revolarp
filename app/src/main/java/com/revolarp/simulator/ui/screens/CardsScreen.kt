package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.data.model.VirtualCard
import com.revolarp.simulator.ui.components.SimulatorBanner
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun CardsScreen(vm: MainViewModel) {
    val cards by vm.cards.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        SimulatorBanner()
        Text(
            "Cards",
            style = MaterialTheme.typography.headlineMedium,
            color = RevolarpText,
            modifier = Modifier.padding(20.dp)
        )
        Text(
            "Virtual simulation cards only · no real payment credentials",
            color = RevolarpMuted,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(cards) { card ->
                CardItem(card, onFreeze = { vm.toggleFreeze(card) }, onLimit = { limit ->
                    vm.updateLimit(card, limit)
                })
            }
        }
    }
}

@Composable
private fun CardItem(
    card: VirtualCard,
    onFreeze: () -> Unit,
    onLimit: (Double) -> Unit
) {
    var showLimit by remember { mutableStateOf(false) }
    var limitText by remember { mutableStateOf(card.spendingLimit.toInt().toString()) }

    val baseColor = try {
        Color(android.graphics.Color.parseColor(card.colorHex))
    } catch (_: Exception) {
        RevolarpBlack
    }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(baseColor, baseColor.copy(alpha = 0.7f), RevolarpPurple.copy(alpha = 0.4f))
                    )
                )
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(card.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                    if (card.isFrozen) {
                        Text("FROZEN", color = RevolarpRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "••••  ••••  ••••  ${card.lastFour}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("CARDHOLDER", color = Color.White.copy(0.6f), fontSize = 10.sp)
                        Text(card.holderName, color = Color.White, fontSize = 13.sp)
                    }
                    Column {
                        Text("EXPIRES", color = Color.White.copy(0.6f), fontSize = 10.sp)
                        Text(card.expiry, color = Color.White, fontSize = 13.sp)
                    }
                    Column {
                        Text("CVV", color = Color.White.copy(0.6f), fontSize = 10.sp)
                        Text("•••", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "Spent €${"%.2f".format(card.spentThisMonth)} of €${"%.0f".format(card.spendingLimit)} limit",
            color = RevolarpMuted,
            style = MaterialTheme.typography.bodyMedium
        )
        LinearProgressIndicator(
            progress = { (card.spentThisMonth / card.spendingLimit).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = RevolarpPurple,
            trackColor = RevolarpCard
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onFreeze,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (card.isFrozen) RevolarpGreen else RevolarpCard
                ),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    if (card.isFrozen) Icons.Default.LockOpen else Icons.Default.AcUnit,
                    null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (card.isFrozen) "Unfreeze" else "Freeze")
            }
            OutlinedButton(
                onClick = { showLimit = !showLimit },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RevolarpText)
            ) {
                Text("Limit")
            }
        }

        if (showLimit) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("New limit (EUR)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RevolarpPurple,
                        focusedTextColor = RevolarpText,
                        unfocusedTextColor = RevolarpText
                    )
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        limitText.toDoubleOrNull()?.let { onLimit(it) }
                        showLimit = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
                ) {
                    Text("Set")
                }
            }
        }
    }
}
