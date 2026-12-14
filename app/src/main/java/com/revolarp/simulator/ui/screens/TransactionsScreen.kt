package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.ui.Screen
import com.revolarp.simulator.ui.components.*
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun TransactionsScreen(vm: MainViewModel, nav: NavController) {
    val transactions by vm.transactions.collectAsState()
    val query by vm.searchQuery.collectAsState()
    val results by vm.searchResults.collectAsState()
    var filter by remember { mutableStateOf<TransactionCategory?>(null) }

    val list = when {
        query.isNotBlank() -> results
        filter != null -> transactions.filter { it.category == filter }
        else -> transactions
    }

    Column(modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        SimulatorBanner()
        Text(
            "Activity",
            style = MaterialTheme.typography.headlineMedium,
            color = RevolarpText,
            modifier = Modifier.padding(20.dp)
        )

        OutlinedTextField(
            value = query,
            onValueChange = { vm.setSearch(it) },
            placeholder = { Text("Search merchants or titles", color = RevolarpMuted) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = RevolarpMuted) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RevolarpPurple,
                unfocusedBorderColor = RevolarpCard,
                focusedTextColor = RevolarpText,
                unfocusedTextColor = RevolarpText,
                cursorColor = RevolarpPurple
            ),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filter == null,
                onClick = { filter = null },
                label = { Text("All") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RevolarpPurple,
                    selectedLabelColor = Color.White
                )
            )
            TransactionCategory.entries.take(4).forEach { cat ->
                FilterChip(
                    selected = filter == cat,
                    onClick = { filter = if (filter == cat) null else cat },
                    label = { Text(cat.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RevolarpPurple,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyColumn(contentPadding = PaddingValues(vertical = 12.dp)) {
            items(list, key = { it.id }) { tx ->
                TransactionRow(tx) { nav.navigate(Screen.TxDetail.create(tx.id)) }
            }
            if (list.isEmpty()) {
                item {
                    Text(
                        "No transactions found",
                        color = RevolarpMuted,
                        modifier = Modifier.padding(40.dp).fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionDetailScreen(vm: MainViewModel, id: Long, nav: NavController) {
    val transactions by vm.transactions.collectAsState()
    val tx = transactions.find { it.id == id }

    Column(modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        SimulatorBanner()
        if (tx == null) {
            Text("Transaction not found", color = RevolarpMuted, modifier = Modifier.padding(24.dp))
        } else {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(tx.title, style = MaterialTheme.typography.headlineMedium, color = RevolarpText)
                Spacer(Modifier.height(8.dp))
                MoneyText(tx.amount, large = true)
                Spacer(Modifier.height(24.dp))
                DetailRow("Merchant", tx.merchant)
                DetailRow("Category", tx.category.name)
                DetailRow("Date", formatDate(tx.timestamp))
                DetailRow("Currency", tx.currency)
                if (tx.note.isNotBlank()) DetailRow("Note", tx.note)
                DetailRow("Type", if (tx.isSimulation) "SIMULATION" else "—")
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = {
                        vm.deleteTransaction(tx.id)
                        nav.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RevolarpRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Delete, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete (simulation)")
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { nav.popBackStack() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RevolarpText)
                ) {
                    Text("Back")
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = RevolarpMuted)
        Text(value, color = RevolarpText, style = MaterialTheme.typography.titleMedium)
    }
}
