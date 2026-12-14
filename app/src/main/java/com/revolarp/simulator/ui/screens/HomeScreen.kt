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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.ui.components.RevolutAvatar
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

private enum class Overlay { NONE, REQUEST, MOVE, MORE, ACCOUNTS, SEND, CARDS }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(vm: MainViewModel) {
    val accounts by vm.accounts.collectAsState()
    val transactions by vm.transactions.collectAsState()
    val main = accounts.find { it.currency == "HUF" }
    val vac = accounts.find { it.currency == "VAC" }
    var overlay by remember { mutableStateOf(Overlay.NONE) }
    var showEditBalance by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var detailTx by remember { mutableStateOf<Transaction?>(null) }
    var editTx by remember { mutableStateOf<Transaction?>(null) }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0B1220), Color(0xFF080A10), Color(0xFF06080D))))) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 110.dp)) {
            item { TopBar(onAvatar = { showProfile = true }, onCards = { overlay = Overlay.CARDS }) }
            item {
                Column(Modifier.fillMaxWidth().padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Main · HUF", color = RevolarpMuted, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(formatHuf(main?.balance ?: 0.0), color = Color.White, fontSize = 46.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp,
                        modifier = Modifier.combinedClickable(onClick = {}, onLongClick = { showEditBalance = true }))
                    Spacer(Modifier.height(16.dp))
                    Box(Modifier.clip(RoundedCornerShape(22.dp)).background(Color(0xFF3A4252)).clickable { overlay = Overlay.ACCOUNTS }.padding(horizontal = 22.dp, vertical = 11.dp)) {
                        Text("Accounts", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 28.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ActionBtn(Icons.AutoMirrored.Filled.ArrowBack, "Request") { overlay = Overlay.REQUEST }
                    ActionBtn(Icons.Default.SwapHoriz, "Move") { overlay = Overlay.MOVE }
                    ActionBtn(Icons.Default.MoreHoriz, "More") { overlay = Overlay.MORE }
                }
            }
            if (transactions.isEmpty()) item { EmptyTxCard() } else {
                items(transactions, key = { it.id }) { tx -> TxRow(tx, onClick = { detailTx = tx }, onLongClick = { editTx = tx }) }
                item { Text("Show all", color = RevolarpMuted, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center) }
            }
        }
        if (overlay == Overlay.MORE) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { overlay = Overlay.NONE })
            Box(Modifier.align(Alignment.Center).offset(y = (-20).dp).padding(horizontal = 56.dp)) {
                Column(Modifier.clip(RoundedCornerShape(18.dp)).background(Color(0xFF252A33)).padding(vertical = 6.dp).widthIn(min = 210.dp)) {
                    MoreMenuRow(Icons.Default.Share, "Share link") { overlay = Overlay.NONE }
                    MoreMenuRow(Icons.AutoMirrored.Filled.ArrowForward, "Send") { overlay = Overlay.SEND }
                    MoreMenuRow(Icons.Default.Tune, "Customize") { overlay = Overlay.NONE; showEditBalance = true }
                }
            }
        }
    }
    when (overlay) {
        Overlay.REQUEST -> SimpleOverlay("Request money", main?.balance ?: 0.0, false, { overlay = Overlay.NONE }) { a, n ->
            vm.addTransaction("From ZSUZSANNA", "ZSUZSANNA", a, TransactionCategory.TRANSFER, note = n); overlay = Overlay.NONE
        }
        Overlay.SEND -> SimpleOverlay("Send money", main?.balance ?: 0.0, true, { overlay = Overlay.NONE }) { a, n ->
            vm.addTransaction("To $n", n, -a, TransactionCategory.TRANSFER); overlay = Overlay.NONE
        }
        Overlay.MOVE -> SimpleOverlay("Move money", main?.balance ?: 0.0, false, { overlay = Overlay.NONE }) { a, n ->
            vm.moveMoney("HUF", "VAC", a, n); overlay = Overlay.NONE
        }
        Overlay.ACCOUNTS -> AccountsSimple(main?.balance ?: 0.0, { overlay = Overlay.NONE }) { overlay = Overlay.NONE; showEditBalance = true }
        Overlay.CARDS -> CardsOverlay(onBack = { overlay = Overlay.NONE })
        else -> {}
    }
    if (showProfile) ProfileOverlay(onClose = { showProfile = false })
    if (showEditBalance) EditBalanceDialog(main?.balance ?: 0.0, { showEditBalance = false }) { vm.setBalance("HUF", it); showEditBalance = false }
    detailTx?.let { tx -> TxDetailDialog(tx, { detailTx = null }) { detailTx = null; editTx = tx } }
    editTx?.let { tx ->
        EditTransactionDialog(tx, { editTx = null }, { merchant, amount, timestamp ->
            vm.deleteTransaction(tx.id)
            vm.addTransaction(if (amount < 0) "To $merchant" else "From $merchant", merchant, amount, tx.category, timestamp = timestamp)
            editTx = null
        }, { vm.deleteTransaction(tx.id); editTx = null })
    }
}

@Composable private fun MoreMenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(16.dp))
        Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable fun TopBar(onAvatar: () -> Unit, onCards: (() -> Unit)? = null, onAdd: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.clickable(onClick = onAvatar)) { RevolutAvatar(size = 42.dp) }
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(21.dp)).background(Color(0xFF1C212B)), contentAlignment = Alignment.CenterStart) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 14.dp)) {
                Icon(Icons.Default.Search, null, tint = RevolarpMuted, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                Text("Search", color = RevolarpMuted, fontSize = 15.sp)
            }
        }
        Spacer(Modifier.width(8.dp))
        if (onAdd == null) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF1C212B)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.BarChart, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(8.dp))
        }
        Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF1C212B)).clickable { onCards?.invoke(); onAdd?.invoke() }, contentAlignment = Alignment.Center) {
            Icon(if (onAdd != null) Icons.Default.Add else Icons.Default.CreditCard, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable private fun EmptyTxCard() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(18.dp)).background(RevolarpCard).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(RevolarpPill), contentAlignment = Alignment.Center) { Icon(Icons.Default.Search, null, tint = RevolarpMuted) }
            Spacer(Modifier.width(14.dp)); Text("No transactions yet", color = RevolarpMuted, fontSize = 15.sp)
        }
    }
}

@Composable private fun ActionBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFF3A4252)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(10.dp)); Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable fun TxRow(tx: Transaction, onClick: () -> Unit, onLongClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).clip(CircleShape).background(RevolarpPill), contentAlignment = Alignment.Center) {
            Text(tx.merchant.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(if (tx.amount < 0) "To ${tx.merchant.uppercase()}" else "From ${tx.merchant.uppercase()}", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            Text(formatDate(tx.timestamp), color = RevolarpMuted, fontSize = 13.sp)
        }
        Text(formatHuf(tx.amount), color = if (tx.amount < 0) Color.White else RevolarpGreen, fontWeight = FontWeight.Medium, fontSize = 15.sp)
    }
}

@Composable private fun AccountsSimple(balance: Double, onClose: () -> Unit, onEdit: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF0E0F12)).statusBarsPadding().padding(16.dp)) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF2A2F36)).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(20.dp)); Text("Main", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF1C212B)).clickable(onClick = onEdit).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Hungarian Forint", color = Color.White, modifier = Modifier.weight(1f)); Text(formatHuf(balance), color = Color.White)
        }
    }
}

@Composable private fun SimpleOverlay(title: String, balance: Double, needName: Boolean, onBack: () -> Unit, onConfirm: (Double, String) -> Unit) {
    var amountText by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull() ?: 0.0
    Column(Modifier.fillMaxSize().background(Color(0xFF0A0C10)).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF2A2F36)).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
            }
            Spacer(Modifier.width(12.dp)); Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(40.dp))
        Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Text("Ft ", color = Color(0xFF6B7280), fontSize = 40.sp, fontWeight = FontWeight.Bold)
            BasicTextField(value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                textStyle = TextStyle(color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, cursorBrush = SolidColor(RevolarpPurple),
                decorationBox = { inner -> if (amountText.isEmpty()) Text("0", color = Color(0xFF6B7280), fontSize = 40.sp, fontWeight = FontWeight.Bold); inner() })
        }
        Text("Balance: ${formatHuf(balance)}", color = RevolarpMuted, fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
        if (needName) {
            Spacer(Modifier.height(24.dp))
            BasicTextField(value = name, onValueChange = { name = it }, textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF1C212B)).padding(16.dp),
                decorationBox = { inner -> if (name.isEmpty()) Text("To (name)", color = RevolarpMuted); inner() })
        }
        Spacer(Modifier.height(14.dp))
        BasicTextField(value = note, onValueChange = { note = it }, textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF1C212B)).padding(16.dp),
            decorationBox = { inner -> if (note.isEmpty()) Text("Add note", color = RevolarpMuted); inner() })
        Spacer(Modifier.weight(1f))
        Button(onClick = { onConfirm(amount, if (needName) name else note) }, enabled = amount > 0 && (!needName || name.isNotBlank()),
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(54.dp), shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2F36), disabledContainerColor = Color(0xFF1C212B))) {
            Text("Confirm", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable fun TxDetailDialog(tx: Transaction, onDismiss: () -> Unit, onEdit: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (tx.amount < 0) "To ${tx.merchant}" else "From ${tx.merchant}", fontWeight = FontWeight.Bold) },
        text = { Column { Text(formatHuf(tx.amount), fontSize = 28.sp, fontWeight = FontWeight.Bold); Text(formatDate(tx.timestamp), color = RevolarpMuted) } },
        confirmButton = { TextButton(onClick = onEdit) { Text("Edit", color = RevolarpPurple) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close", color = RevolarpMuted) } },
        containerColor = RevolarpSurface, titleContentColor = Color.White, textContentColor = RevolarpMuted)
}

@Composable fun EditBalanceDialog(current: Double, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var input by remember { mutableStateOf(current.toLong().toString()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Edit balance") },
        text = { OutlinedTextField(value = input, onValueChange = { input = it.filter { c -> c.isDigit() || c == '-' || c == '.' } }, label = { Text("Ft") }, singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RevolarpPurple, unfocusedBorderColor = RevolarpCard, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = RevolarpPurple)) },
        confirmButton = { Button(onClick = { input.toDoubleOrNull()?.let(onSave) }, colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        containerColor = RevolarpSurface, titleContentColor = Color.White, textContentColor = RevolarpMuted)
}

@Composable fun EditTransactionDialog(existing: Transaction?, onDismiss: () -> Unit, onSave: (String, Double, Long) -> Unit, onDelete: (() -> Unit)? = null) {
    var merchant by remember { mutableStateOf(existing?.merchant ?: "") }
    var amount by remember { mutableStateOf(existing?.let { kotlin.math.abs(it.amount).toLong().toString() } ?: "") }
    var isExpense by remember { mutableStateOf(existing?.let { it.amount < 0 } ?: true) }
    var dateStr by remember {
        mutableStateOf(existing?.let { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(it.timestamp)) }
            ?: SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date()))
    }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Add transaction" else "Edit transaction") },
        text = {
            Column {
                OutlinedTextField(value = merchant, onValueChange = { merchant = it }, label = { Text("Name") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RevolarpPurple, unfocusedBorderColor = RevolarpCard, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = RevolarpPurple))
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Amount (Ft)") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RevolarpPurple, unfocusedBorderColor = RevolarpCard, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = RevolarpPurple))
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = dateStr, onValueChange = { dateStr = it }, label = { Text("Date (yyyy-MM-dd HH:mm)") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RevolarpPurple, unfocusedBorderColor = RevolarpCard, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = RevolarpPurple))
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
                if (onDelete != null) TextButton(onClick = onDelete) { Text("Delete", color = RevolarpRed) }
                Button(onClick = {
                    val v = amount.toDoubleOrNull() ?: return@Button
                    val ts = try { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(dateStr)?.time ?: System.currentTimeMillis() } catch (_: Exception) { System.currentTimeMillis() }
                    onSave(merchant.ifBlank { "Unknown" }, if (isExpense) -v else v, ts)
                }, colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)) { Text("Save") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        containerColor = RevolarpSurface, titleContentColor = Color.White, textContentColor = RevolarpMuted)
}

fun formatHuf(amount: Double): String {
    val abs = kotlin.math.abs(amount)
    val formatted = NumberFormat.getNumberInstance(Locale("hu", "HU")).format(abs.toLong())
    return "${if (amount < 0) "-" else ""}Ft $formatted"
}

fun formatDate(ts: Long): String = SimpleDateFormat("MMM d, HH:mm", Locale.ENGLISH).format(Date(ts))
