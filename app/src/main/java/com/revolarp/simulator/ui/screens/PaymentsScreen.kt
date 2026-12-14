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
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun PaymentsScreen(vm: MainViewModel) {
    val transactions by vm.transactions.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var editTx by remember { mutableStateOf<com.revolarp.simulator.data.model.Transaction?>(null) }

    // Unique recipients from transfers
    val people = transactions
        .filter { it.category == TransactionCategory.TRANSFER }
        .groupBy { it.merchant }
        .map { (name, list) -> name to list.sumOf { it.amount } }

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
                Row(Modifier = Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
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
                    .background(RevolarpSearch)
                    .clickable { showAdd = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, null, tint = RevolarpText)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 100.dp)
        ) {
            items(people) { (name, total) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(RevolarpCard)
                        .clickable {
                            transactions.find { it.merchant == name }?.let { editTx = it }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RevolarpPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name.uppercase(), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(formatHuf(total), color = RevolarpMuted, fontSize = 13.sp)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(RevolarpCard)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RevolarpPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Contacts, null, tint = RevolarpMuted)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Enable contact permissions", color = Color.White, fontWeight = FontWeight.Medium)
                        Text("Send and receive money with friends", color = RevolarpMuted, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    if (showAdd) {
        EditTransactionDialog(
            existing = null,
            onDismiss = { showAdd = false },
            onSave = { title, merchant, amount ->
                vm.addTransaction(title, merchant, amount, TransactionCategory.TRANSFER)
                showAdd = false
            }
        )
    }

    editTx?.let { tx ->
        EditTransactionDialog(
            existing = tx,
            onDismiss = { editTx = null },
            onSave = { title, merchant, amount ->
                vm.deleteTransaction(tx.id)
                vm.addTransaction(title, merchant, amount, tx.category)
                editTx = null
            },
            onDelete = {
                vm.deleteTransaction(tx.id)
                editTx = null
            }
        )
    }
}
