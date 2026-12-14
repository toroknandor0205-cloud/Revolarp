package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.ui.components.RevolutBackground
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(vm: MainViewModel) {
    val accounts by vm.accounts.collectAsState()
    val transactions by vm.transactions.collectAsState()
    val main = accounts.find { it.currency == "HUF" }

    var showRequest by remember { mutableStateOf(false) }
    var showMove by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }
    var showAccountDetails by remember { mutableStateOf(false) }
    var showEditBalance by remember { mutableStateOf(false) }
    var detailTx by remember { mutableStateOf<Transaction?>(null) }
    var editTx by remember { mutableStateOf<Transaction?>(null) }

    RevolutBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            item {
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
                            .background(RevolarpSearch),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.BarChart, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(8.dp))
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
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 36.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        main?.name ?: "Main · HUF",
                        color = RevolarpMuted,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        formatHuf(main?.balance ?: 0.0),
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        modifier = Modifier.combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { showAccountDetails = true },
                            onLongClick = { showEditBalance = true }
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
                                onLongClick = { showEditBalance = true }
                            )
                            .padding(horizontal = 22.dp, vertical = 11.dp)
                    ) {
                        Text("Accounts", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    }
                }
            }

            // Request · Move · More
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 28.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ActionBtn(Icons.AutoMirrored.Filled.ArrowBack, "Request") { showRequest = true }
                    ActionBtn(Icons.Default.SwapHoriz, "Move") { showMove = true }
                    ActionBtn(Icons.Default.MoreHoriz, "More") { showMore = true }
                }
            }

            if (transactions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(RevolarpCard.copy(alpha = 0.7f))
                            .padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(RevolarpPill),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Search, null, tint = RevolarpMuted, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Text("No transactions yet", color = RevolarpMuted, fontSize = 15.sp)
                        }
                    }
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    TxRow(
                        tx = tx,
                        onClick = { detailTx = tx },
                        onLongClick = { editTx = tx }
                    )
                }
                item {
                    Text(
                        "Show all",
                        color = RevolarpMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (showRequest) RequestSheet(vm) { showRequest = false }
    if (showMove) MoveSheet(vm) { showMove = false }
    if (showMore) {
        MoreSheet(
            onDismiss = { showMore = false },
            onAccountDetails = { showAccountDetails = true }
        )
    }
    if (showAccountDetails) {
        AccountDetailsSheet(
            name = main?.name ?: "Main · HUF",
            balance = main?.balance ?: 0.0,
            currency = "HUF",
            onDismiss = { showAccountDetails = false }
        )
    }
    if (showEditBalance) {
        EditBalanceDialog(
            current = main?.balance ?: 0.0,
            onDismiss = { showEditBalance = false },
            onSave = {
                vm.setBalance("HUF", it)
                showEditBalance = false
            }
        )
    }
    detailTx?.let { tx ->
        TransactionDetailsSheet(tx) { detailTx = null }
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

@Composable
private fun ActionBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TxRow(tx: Transaction, onClick: () -> Unit, onLongClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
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
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(RevolarpCardElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (tx.amount < 0) "To ${tx.merchant.uppercase()}" else "From ${tx.merchant.uppercase()}",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
            Text(formatDate(tx.timestamp), color = RevolarpMuted, fontSize = 13.sp)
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
        title = { Text("Egyenleg módosítása") },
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
        dismissButton = { TextButton(onClick = onDismiss) { Text("Mégse") } },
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
    var amount by remember {
        mutableStateOf(existing?.let { kotlin.math.abs(it.amount).toLong().toString() } ?: "")
    }
    var isExpense by remember { mutableStateOf(existing?.let { it.amount < 0 } ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "Tranzakció hozzáadása" else "Tranzakció szerkesztése")
        },
        text = {
            Column {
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
                    FilterChip(selected = isExpense, onClick = { isExpense = true }, label = { Text("Kiadás") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(selected = !isExpense, onClick = { isExpense = false }, label = { Text("Bevétel") })
                }
            }
        },
        confirmButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Törlés", color = RevolarpRed) }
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
        dismissButton = { TextButton(onClick = onDismiss) { Text("Mégse") } },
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
    val sign = if (amount < 0) "-" else ""
    return "${sign}Ft $formatted"
}

fun formatDate(ts: Long): String {
    return SimpleDateFormat("MMM d, HH:mm", Locale.ENGLISH).format(Date(ts))
}
