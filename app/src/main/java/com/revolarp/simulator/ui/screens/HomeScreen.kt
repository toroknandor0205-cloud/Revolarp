package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

enum class SheetType { NONE, REQUEST, MOVE, MORE }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(vm: MainViewModel) {
    val accounts by vm.accounts.collectAsState()
    val transactions by vm.transactions.collectAsState()
    val main = accounts.find { it.currency == "HUF" }
    var sheet by remember { mutableStateOf(SheetType.NONE) }
    var showEditBalance by remember { mutableStateOf(false) }
    var detailTx by remember { mutableStateOf<Transaction?>(null) }
    var editTx by remember { mutableStateOf<Transaction?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RevolarpCoolTop, RevolarpBlack, RevolarpBlack)
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            item {
                TopBar(
                    onAvatar = { showEditBalance = true },
                    showCard = true
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp, bottom = 4.dp),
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
                            onClick = { detailTx = null; showEditBalance = false },
                            onLongClick = { showEditBalance = true }
                        )
                    )
                    Spacer(Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(RevolarpPill)
                            .clickable { showEditBalance = true }
                            .padding(horizontal = 22.dp, vertical = 11.dp)
                    ) {
                        Text("Accounts", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ActionBtn(Icons.AutoMirrored.Filled.ArrowBack, "Request") {
                        sheet = SheetType.REQUEST
                    }
                    ActionBtn(Icons.Default.SwapHoriz, "Move") {
                        sheet = SheetType.MOVE
                    }
                    ActionBtn(Icons.Default.MoreHoriz, "More") {
                        sheet = SheetType.MORE
                    }
                }
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyTxCard()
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

    if (sheet != SheetType.NONE) {
        ModalBottomSheet(
            onDismissRequest = { sheet = SheetType.NONE },
            sheetState = sheetState,
            containerColor = RevolarpSheet,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(RevolarpPill)
                )
            }
        ) {
            when (sheet) {
                SheetType.REQUEST -> RequestSheet(
                    onClose = { sheet = SheetType.NONE },
                    onSubmit = { name, amount ->
                        vm.addTransaction("From $name", name, amount, TransactionCategory.TRANSFER)
                        sheet = SheetType.NONE
                    }
                )
                SheetType.MOVE -> MoveSheet(
                    balance = main?.balance ?: 0.0,
                    onClose = { sheet = SheetType.NONE },
                    onSubmit = { name, amount ->
                        vm.addTransaction("To $name", name, -amount, TransactionCategory.TRANSFER)
                        sheet = SheetType.NONE
                    }
                )
                SheetType.MORE -> MoreSheet(
                    onClose = { sheet = SheetType.NONE },
                    onEditBalance = {
                        sheet = SheetType.NONE
                        showEditBalance = true
                    },
                    onAddTx = {
                        sheet = SheetType.NONE
                        editTx = Transaction(
                            title = "",
                            merchant = "",
                            amount = 0.0,
                            currency = "HUF",
                            category = TransactionCategory.OTHER
                        )
                    }
                )
                else -> {}
            }
        }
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
        TxDetailDialog(tx = tx, onDismiss = { detailTx = null }, onEdit = {
            detailTx = null
            editTx = tx
        })
    }

    editTx?.let { tx ->
        val isNew = tx.id == 0L && tx.merchant.isEmpty()
        EditTransactionDialog(
            existing = if (isNew) null else tx,
            onDismiss = { editTx = null },
            onSave = { _, merchant, amount ->
                if (!isNew) vm.deleteTransaction(tx.id)
                vm.addTransaction(
                    if (amount < 0) "To $merchant" else "From $merchant",
                    merchant,
                    amount,
                    if (isNew) TransactionCategory.TRANSFER else tx.category
                )
                editTx = null
            },
            onDelete = if (isNew) null else ({
                vm.deleteTransaction(tx.id)
                editTx = null
            })
        )
    }
}

@Composable
fun TopBar(onAvatar: () -> Unit, showCard: Boolean, onAdd: (() -> Unit)? = null) {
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
                .background(RevolarpAvatar)
                .clickable(onClick = onAvatar),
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
                .then(if (onAdd != null) Modifier.clickable { onAdd() } else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (onAdd != null) Icons.Default.Add else Icons.Default.CreditCard,
                null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EmptyTxCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(RevolarpCard)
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

@Composable
private fun ActionBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(RevolarpPill)
                .clickable(onClick = onClick),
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
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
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
fun RequestSheet(onClose: () -> Unit, onSubmit: (String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 40.dp)
    ) {
        Text("Request", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Ask someone to send you money", color = RevolarpMuted, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        SheetField(value = name, onChange = { name = it }, label = "From")
        Spacer(Modifier.height(12.dp))
        SheetField(value = amount, onChange = { amount = it.filter { c -> c.isDigit() || c == '.' } }, label = "Amount (Ft)")
        Spacer(Modifier.height(24.dp))
        SheetPrimaryButton(
            text = "Request",
            enabled = name.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0
        ) {
            onSubmit(name, amount.toDoubleOrNull() ?: 0.0)
        }
        Spacer(Modifier.height(10.dp))
        SheetSecondaryButton("Cancel", onClose)
    }
}

@Composable
fun MoveSheet(balance: Double, onClose: () -> Unit, onSubmit: (String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 40.dp)
    ) {
        Text("Move", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Available ${formatHuf(balance)}", color = RevolarpMuted, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        SheetField(value = name, onChange = { name = it }, label = "To")
        Spacer(Modifier.height(12.dp))
        SheetField(value = amount, onChange = { amount = it.filter { c -> c.isDigit() || c == '.' } }, label = "Amount (Ft)")
        Spacer(Modifier.height(24.dp))
        SheetPrimaryButton(
            text = "Send",
            enabled = name.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0
        ) {
            onSubmit(name, amount.toDoubleOrNull() ?: 0.0)
        }
        Spacer(Modifier.height(10.dp))
        SheetSecondaryButton("Cancel", onClose)
    }
}

@Composable
fun MoreSheet(onClose: () -> Unit, onEditBalance: () -> Unit, onAddTx: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 40.dp)
    ) {
        Text(
            "More",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(Modifier.height(16.dp))
        MoreRow(Icons.Default.AccountBalance, "Edit balance", onEditBalance)
        MoreRow(Icons.Default.Add, "Add transaction", onAddTx)
        MoreRow(Icons.Default.CreditCard, "Cards") { onClose() }
        MoreRow(Icons.Default.BarChart, "Analytics") { onClose() }
        MoreRow(Icons.Default.Settings, "Settings") { onClose() }
    }
}

@Composable
private fun MoreRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(RevolarpPill),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SheetField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RevolarpPurple,
            unfocusedBorderColor = RevolarpPill,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = RevolarpPurple,
            unfocusedLabelColor = RevolarpMuted,
            cursorColor = RevolarpPurple
        )
    )
}

@Composable
private fun SheetPrimaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RevolarpPurple,
            disabledContainerColor = RevolarpPill
        )
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SheetSecondaryButton(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text, color = RevolarpMuted)
    }
}

@Composable
fun TxDetailDialog(tx: Transaction, onDismiss: () -> Unit, onEdit: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (tx.amount < 0) "To ${tx.merchant}" else "From ${tx.merchant}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(formatHuf(tx.amount), color = if (tx.amount < 0) Color.White else RevolarpGreen, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                DetailLine("Date", formatDate(tx.timestamp))
                DetailLine("Category", tx.category.name)
                if (tx.note.isNotBlank()) DetailLine("Note", tx.note)
                DetailLine("Currency", tx.currency)
            }
        },
        confirmButton = {
            TextButton(onClick = onEdit) { Text("Edit", color = RevolarpPurple) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = RevolarpMuted) }
        },
        containerColor = RevolarpSurface,
        titleContentColor = Color.White,
        textContentColor = RevolarpMuted
    )
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = RevolarpMuted)
        Text(value, color = Color.White, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun EditBalanceDialog(current: Double, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var input by remember { mutableStateOf(current.toLong().toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit balance") },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.filter { c -> c.isDigit() || c == '-' || c == '.' } },
                label = { Text("Ft") },
                singleLine = true,
                colors = fieldColors()
            )
        },
        confirmButton = {
            Button(
                onClick = { input.toDoubleOrNull()?.let(onSave) },
                colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = RevolarpSurface,
        titleContentColor = Color.White,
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
        title = { Text(if (existing == null) "Add transaction" else "Edit transaction") },
        text = {
            Column {
                OutlinedTextField(
                    value = merchant,
                    onValueChange = { merchant = it },
                    label = { Text("Name") },
                    singleLine = true,
                    colors = fieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (Ft)") },
                    singleLine = true,
                    colors = fieldColors()
                )
                Spacer(Modifier.height(8.dp))
                Row {
                    FilterChip(selected = isExpense, onClick = { isExpense = true }, label = { Text("Out") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(selected = !isExpense, onClick = { isExpense = false }, label = { Text("In") })
                }
            }
        },
        confirmButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete", color = RevolarpRed) }
                }
                Button(
                    onClick = {
                        val v = amount.toDoubleOrNull() ?: return@Button
                        onSave("", merchant.ifBlank { "Unknown" }, if (isExpense) -v else v)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
                ) { Text("Save") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = RevolarpSurface,
        titleContentColor = Color.White,
        textContentColor = RevolarpMuted
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RevolarpPurple,
    unfocusedBorderColor = RevolarpCard,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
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
