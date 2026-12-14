package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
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
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PaymentsScreen(vm: MainViewModel) {
    val transactions by vm.transactions.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var editTx by remember { mutableStateOf<Transaction?>(null) }

    val people = remember(transactions) {
        transactions
            .filter { it.category == TransactionCategory.TRANSFER }
            .groupBy { it.merchant }
            .map { entry ->
                val latest = entry.value.maxByOrNull { it.timestamp }
                Triple(entry.key, entry.value.sumOf { it.amount }, latest)
            }
    }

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
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp)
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
                    .background(RevolarpSearch)
                    .clickable { showAdd = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 110.dp)
        ) {
            items(people.size) { index ->
                val (name, total, latest) = people[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(RevolarpCard)
                        .clickable {
                            latest?.let { editTx = it }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(RevolarpPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            name.take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            name.uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        if (latest != null) {
                            Text(
                                formatHuf(kotlin.math.abs(latest.amount)) +
                                    if (latest.note.isNotBlank()) "  ·  ${latest.note}" else "",
                                color = RevolarpMuted,
                                fontSize = 13.sp
                            )
                        }
                    }
                    if (latest != null) {
                        Text(
                            SimpleDateFormat("MMM d", Locale.ENGLISH).format(Date(latest.timestamp)),
                            color = RevolarpMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(RevolarpCard)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(RevolarpPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = RevolarpMuted)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Enable contact permissions",
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        )
                        Text(
                            "Send and receive money\nwith friends",
                            color = RevolarpMuted,
                            fontSize = 13.sp
                        )
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = RevolarpMuted)
                }
            }
        }
    }

    if (showAdd) {
        EditTransactionDialog(
            existing = null,
            onDismiss = { showAdd = false },
            onSave = { _, merchant, amount ->
                vm.addTransaction(
                    if (amount < 0) "To $merchant" else "From $merchant",
                    merchant,
                    amount,
                    TransactionCategory.TRANSFER
                )
                showAdd = false
            }
        )
    }

    editTx?.let { tx ->
        EditTransactionDialog(
            existing = tx,
            onDismiss = { editTx = null },
            onSave = { _, merchant, amount ->
                vm.deleteTransaction(tx.id)
                vm.addTransaction(
                    if (amount < 0) "To $merchant" else "From $merchant",
                    merchant,
                    amount,
                    tx.category
                )
                editTx = null
            },
            onDelete = {
                vm.deleteTransaction(tx.id)
                editTx = null
            }
        )
    }
}
