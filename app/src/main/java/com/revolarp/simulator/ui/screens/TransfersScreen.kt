package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.revolarp.simulator.ui.components.SimulatorBanner
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun TransfersScreen(vm: MainViewModel) {
    var recipient by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }
    val result by vm.transferResult.collectAsState()
    val accounts by vm.accounts.collectAsState()
    val balance = accounts.find { it.currency == "EUR" }?.available ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RevolarpBlack)
            .verticalScroll(rememberScrollState())
    ) {
        SimulatorBanner()
        Text(
            "Send money",
            style = MaterialTheme.typography.headlineMedium,
            color = RevolarpText,
            modifier = Modifier.padding(20.dp)
        )
        Text(
            "SIMULATION ONLY — no real transfer occurs",
            color = RevolarpPurple,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(20.dp))

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text("Available (simulated)", color = RevolarpMuted)
            Text("€${"%.2f".format(balance)}", color = RevolarpText, style = MaterialTheme.typography.titleLarge)

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = recipient,
                onValueChange = { recipient = it },
                label = { Text("Recipient name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Amount (EUR)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (recipient.isNotBlank() && amount.toDoubleOrNull() != null) {
                        showConfirm = true
                    }
                },
                enabled = recipient.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
            ) {
                Text("Continue", style = MaterialTheme.typography.titleMedium)
            }

            result?.let {
                Spacer(Modifier.height(16.dp))
                Text(it, color = RevolarpGreen, style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { vm.clearTransferResult() }) {
                    Text("Dismiss", color = RevolarpMuted)
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Confirm SIMULATION") },
            text = {
                Column {
                    Text("This is a LOCAL SIMULATION only.")
                    Text("No real money will move.")
                    Spacer(Modifier.height(8.dp))
                    Text("Send €${amount} to $recipient?")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.simulateTransfer(recipient, amount.toDoubleOrNull() ?: 0.0, note)
                        showConfirm = false
                        recipient = ""
                        amount = ""
                        note = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
                ) {
                    Text("Simulate transfer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) {
                    Text("Cancel")
                }
            },
            containerColor = RevolarpSurface,
            titleContentColor = RevolarpText,
            textContentColor = RevolarpMuted
        )
    }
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
