package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.revolarp.simulator.ui.components.SimulatorBanner
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun ProfileScreen(vm: MainViewModel) {
    val accounts by vm.accounts.collectAsState()
    var editBalance by remember { mutableStateOf(false) }
    var balanceInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RevolarpBlack)
            .verticalScroll(rememberScrollState())
    ) {
        SimulatorBanner()
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(RevolarpPurple),
                contentAlignment = Alignment.Center
            ) {
                Text("AM", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("Alex Morgan", color = RevolarpText, style = MaterialTheme.typography.titleLarge)
            Text("simulator@revolarp.local", color = RevolarpMuted)
        }

        SettingsSection("Account") {
            SettingsRow(Icons.Default.Person, "Profile details", "Demo user")
            SettingsRow(Icons.Default.Language, "Primary currency", "EUR")
            SettingsRow(Icons.Default.DarkMode, "Appearance", "Dark (system)")
        }

        SettingsSection("Simulation controls") {
            SettingsRow(Icons.Default.AccountBalance, "Edit EUR balance", "Tap to change") {
                balanceInput = accounts.find { it.currency == "EUR" }?.balance?.toInt()?.toString() ?: ""
                editBalance = true
            }
            SettingsRow(Icons.Default.Info, "Demo rates", "EUR 1 · USD 1.08 · GBP 0.86")
        }

        SettingsSection("Security (demo)") {
            SettingsRow(Icons.Default.Lock, "App lock", "Demonstration only")
            SettingsRow(Icons.Default.Fingerprint, "Biometrics", "Not connected")
            SettingsRow(Icons.Default.Notifications, "Alerts", "Local only")
        }

        SettingsSection("About") {
            SettingsRow(Icons.Default.Info, "Version", "1.0.0")
            SettingsRow(Icons.Default.Warning, "Disclaimer", "LOCAL SIMULATOR")
        }

        Text(
            "Revolarp is a fictional banking simulator.\n" +
                "It does not connect to real banks, process payments,\n" +
                "or provide financial services. All data stays on device.",
            color = RevolarpMuted,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(24.dp)
        )
    }

    if (editBalance) {
        AlertDialog(
            onDismissRequest = { editBalance = false },
            title = { Text("Set simulated EUR balance") },
            text = {
                OutlinedTextField(
                    value = balanceInput,
                    onValueChange = { balanceInput = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RevolarpPurple,
                        focusedTextColor = RevolarpText,
                        unfocusedTextColor = RevolarpText
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        balanceInput.toDoubleOrNull()?.let { vm.setBalance("EUR", it) }
                        editBalance = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RevolarpPurple)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editBalance = false }) { Text("Cancel") }
            },
            containerColor = RevolarpSurface,
            titleContentColor = RevolarpText,
            textContentColor = RevolarpMuted
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(
        title,
        color = RevolarpMuted,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp)
    )
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(RevolarpCard),
        content = content
    )
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = RevolarpPurple, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = RevolarpText, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = RevolarpMuted, style = MaterialTheme.typography.bodyMedium)
        }
        if (onClick != null) {
            Icon(Icons.Default.ChevronRight, null, tint = RevolarpMuted)
        }
    }
}

// local import helper
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
