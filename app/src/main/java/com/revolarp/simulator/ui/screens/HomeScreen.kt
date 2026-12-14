package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(vm: MainViewModel) {
    val accounts by vm.accounts.collectAsState()
    val transactions by vm.transactions.collectAsState()
    val main = accounts.find { it.currency == "HUF" }
    var showEditBalance by remember { mutableStateOf(false) }
    var showAddTx by remember { mutableStateOf(false) }
    var editTx by remember { mutableStateOf<Transaction?>(null) }
    var balanceInput by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4A9EFF))
                            .clickable { showEditBalance = true },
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
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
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
            }

            // Balance
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        main?.name ?: "Main · HUF",
                        color = RevolarpMuted,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        formatHuf(main?.balance ?: 0.0),
                        color = Color.White,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            balanceInput = (main?.balance ?: 0.0).toLong().toString()
                            showEditBalance = true
                        }
                    )
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(RevolarpPill)
                            .clickable { showEditBalance = true }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text("Accounts", color = Color.White, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Actions
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ActionBtn(Icons.Default.ArrowUpward, "Add money") { showAddTx = true }
                    ActionBtn(Icons.AutoMirrored.Filled.CompareArrows, "Move") { showAddTx = true }
                    ActionBtn(Icons.Default.MoreHoriz, "More") { showEditBalance = true }
                }
            }

            // Transactions
            if (transactions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(RevolarpCard)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(RevolarpPill),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Search, null, tint = RevolarpMuted, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text("No transactions yet", color = RevolarpMuted)
                        }
                    }
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    TxRow(tx, onClick = { editTx = tx })
                }
                item {
                    Text(
                        "Show all",
                        color = RevolarpMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable { },
                        fontSize = 14.sp
                    )
                }
            }

            // SIMULATOR note
            item {
                Text(
                    "SIMULATOR · LOCAL ONLY",
                    color = RevolarpPurple.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showEditBalance) {
        EditBalanceDialog(
            current = main?.balance ?: 0.0,
            onDismiss = { showEditBalance = false },
            onSave = { amount ->
                vm.setBalance("HUF", amount)
                showEditBalance = false
            }
        )
    }

    if (showAddTx) {
        EditTransactionDialog(
            existing = null,
            onDismiss = { showAddTx = false },
            onSave = { title, merchant, amount ->
                vm.addTransaction(title, merchant, amount, TransactionCategory.TRANSFER)
                showAddTx = false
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

@Composable
private fun ActionBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(RevolarpPill)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color.White, fontSize = 13.sp)
    }
}

@Composable
fun TxRow(tx: Transaction, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(RevolarpPill),
            contentAlignment = Alignment.Center
        ) {
            Text(
                tx.merchant.take(2).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (tx.amount < 0) "To ${tx.merchant}" else "From ${tx.merchant}",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
            Text(
                formatDate(tx.timestamp),
                color = RevolarpMuted,
                fontSize = 13.sp
            )
        }
        Text(
            formatHuf(tx.amount),
            color = if (tx.amount < 0) Color.White else RevolarpGreen,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )
    }
}

@Composable
fun EditBalanceDialog(current: Double, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var input by remember { mutableStateOf(current.toLong().toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Egyenleg módosítása (SIMULATOR)") },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.filter { c -> c.isDigit() || c == '-' || c == '.' } },
                label = { Text("Ft összeg") },
                singleLine = true,
                colors = fieldColors()
            )
        },
        confirmButton = {
            Button(
                onClick = { input.toDoubleOrNull()?.let(onSave) },
                colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
            ) { Text("Mentés") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Mégse") }
        },
        containerColor = RevolarpSurface,
        titleContentColor = RevolarpText,
        textContentColor = RevolarpMuted
    )
}

@Composable
fun EditTransactionDialog(
    existing: Transaction?,
    onDismiss: () -> Unit,
    onSave: (title: String, merchant: String, amount: Double) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var merchant by remember { mutableStateOf(existing?.merchant ?: "") }
    var amount by remember { mutableStateOf(existing?.let { kotlin.math.abs(it.amount).toLong().toString() } ?: "") }
    var isExpense by remember { mutableStateOf(existing?.let { it.amount < 0 } ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Tranzakció hozzáadása" else "Tranzakció szerkesztése") },
        text = {
            Column {
                Text("SIMULATOR only", color = RevolarpPurple, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = merchant,
                    onValueChange = { merchant = it },
                    label = { Text("Név / címzett") },
                    singleLine = true,
                    colors = fieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Összeg (Ft)") },
                    singleLine = true,
                    colors = fieldColors()
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = isExpense,
                        onClick = { isExpense = true },
                        label = { Text("Kiadás") }
                    )
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        selected = !isExpense,
                        onClick = { isExpense = false },
                        label = { Text("Bevétel") }
                    )
                }
            }
        },
        confirmButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Törlés", color = RevolarpRed)
                    }
                }
                Button(
                    onClick = {
                        val v = amount.toDoubleOrNull() ?: return@Button
                        val signed = if (isExpense) -v else v
                        onSave(
                            if (isExpense) "To $merchant" else "From $merchant",
                            merchant.ifBlank { "Unknown" },
                            signed
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
                ) { Text("Mentés") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Mégse") }
        },
        containerColor = RevolarpSurface,
        titleContentColor = RevolarpText,
        textContentColor = RevolarpMuted
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RevolarpPurple,
    unfocusedBorderColor = RevolarpCard,
    focusedTextColor = RevolarpText,
    unfocusedTextColor = RevolarpText,
    focusedLabelColor = RevolarpPurple,
    unfocusedLabelColor = RevolarpMuted,
    cursorColor = RevolarpPurple
)

fun formatHuf(amount: Double): String {
    val abs = kotlin.math.abs(amount)
    val formatted = NumberFormat.getNumberInstance(Locale("hu", "HU")).format(abs.toLong())
    val sign = if (amount < 0) "-" else if (amount > 0) "" else ""
    return "${sign}Ft $formatted"
}

fun formatDate(ts: Long): String {
    return SimpleDateFormat("MMM d, HH:mm", Locale.ENGLISH).format(Date(ts))
}
