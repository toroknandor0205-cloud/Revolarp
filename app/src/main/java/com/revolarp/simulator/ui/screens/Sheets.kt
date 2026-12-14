package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestSheet(vm: MainViewModel, onDismiss: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    var from by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RevolarpSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(Modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp).padding(bottom = 32.dp)) {
            Text("Request", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Ask someone to send you money", color = RevolarpMuted, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = from,
                onValueChange = { from = it },
                label = { Text("From") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = sheetFieldColors()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Amount (Ft)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = sheetFieldColors()
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val v = amount.toDoubleOrNull() ?: return@Button
                    if (from.isBlank()) return@Button
                    vm.addTransaction("From $from", from, v, TransactionCategory.TRANSFER)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
            ) {
                Text("Request Ft ${amount.ifBlank { "0" }}", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoveSheet(vm: MainViewModel, onDismiss: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RevolarpSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp).padding(bottom = 32.dp)) {
            Text("Move", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Send money to someone", color = RevolarpMuted, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = to,
                onValueChange = { to = it },
                label = { Text("To") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = sheetFieldColors()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Amount (Ft)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = sheetFieldColors()
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val v = amount.toDoubleOrNull() ?: return@Button
                    if (to.isBlank()) return@Button
                    vm.addTransaction("To $to", to, -v, TransactionCategory.TRANSFER)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
            ) {
                Text("Send Ft ${amount.ifBlank { "0" }}", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMoneySheet(vm: MainViewModel, onDismiss: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RevolarpSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(Modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp).padding(bottom = 32.dp)) {
            Text("Add money", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Top up your balance", color = RevolarpMuted, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            listOf("Bank transfer", "Card", "Google Pay").forEach { method ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(RevolarpCard)
                        .clickable { }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(RevolarpPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBalance, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(method, color = Color.White, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Amount (Ft)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = sheetFieldColors()
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val v = amount.toDoubleOrNull() ?: return@Button
                    vm.addTransaction("Top up", "Bank transfer", v, TransactionCategory.INCOME)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
            ) {
                Text("Add Ft ${amount.ifBlank { "0" }}", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreSheet(onDismiss: () -> Unit, onAccountDetails: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RevolarpSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).padding(bottom = 32.dp)) {
            Text(
                "More",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            )
            MoreRow(Icons.Default.Info, "Account details") {
                onDismiss()
                onAccountDetails()
            }
            MoreRow(Icons.Default.Description, "Statements") { onDismiss() }
            MoreRow(Icons.Default.CurrencyExchange, "Exchange") { onDismiss() }
            MoreRow(Icons.Default.Receipt, "Transaction list") { onDismiss() }
            MoreRow(Icons.Default.Settings, "Account settings") { onDismiss() }
        }
    }
}

@Composable
private fun MoreRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(RevolarpPill),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailsSheet(
    name: String,
    balance: Double,
    currency: String,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RevolarpSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp).padding(bottom = 32.dp)) {
            Text("Account details", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            DetailLine("Name", name)
            DetailLine("Currency", currency)
            DetailLine("Balance", formatHuf(balance))
            DetailLine("Account type", "Current")
            DetailLine("Status", "Active")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailsSheet(
    tx: Transaction,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RevolarpSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(RevolarpPill),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tx.merchant.take(2).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                formatHuf(tx.amount),
                color = if (tx.amount < 0) Color.White else RevolarpGreen,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (tx.amount < 0) "To ${tx.merchant}" else "From ${tx.merchant}",
                color = RevolarpMuted,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(24.dp))
            DetailLine("Date", formatDate(tx.timestamp))
            DetailLine("Category", tx.category.name.lowercase().replaceFirstChar { it.uppercase() })
            DetailLine("Currency", tx.currency)
            if (tx.note.isNotBlank()) DetailLine("Note", tx.note)
            DetailLine("Reference", "REV-${tx.id.toString().padStart(6, '0')}")
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = RevolarpMuted, fontSize = 14.sp)
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun sheetFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RevolarpPurple,
    unfocusedBorderColor = RevolarpCard,
    focusedTextColor = RevolarpText,
    unfocusedTextColor = RevolarpText,
    focusedLabelColor = RevolarpPurple,
    unfocusedLabelColor = RevolarpMuted,
    cursorColor = RevolarpPurple
)
