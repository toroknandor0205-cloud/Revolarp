package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.ui.Screen
import com.revolarp.simulator.ui.components.*
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun HomeScreen(vm: MainViewModel, nav: NavController) {
    val accounts by vm.accounts.collectAsState()
    val transactions by vm.transactions.collectAsState()
    val main = accounts.find { it.currency == "EUR" }

    Column(Modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        SimulatorBanner()
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Revolarp",
                    style = MaterialTheme.typography.headlineMedium,
                    color = RevolarpText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Text(
                    "Simulator account",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RevolarpMuted,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(RevolarpPurple)
                        .padding(24.dp)
                ) {
                    Column {
                        Text("Total balance", color = Color.White.copy(0.8f), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "€${"%.2f".format(main?.balance ?: 0.0)}",
                            color = Color.White,
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Available €${"%.2f".format(main?.available ?: 0.0)}",
                            color = Color.White.copy(0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { QuickAction(Icons.Default.SwapHoriz, "Send") { nav.navigate(Screen.Transfers.route) } }
                    item { QuickAction(Icons.Default.CreditCard, "Cards") { nav.navigate(Screen.Cards.route) } }
                    item { QuickAction(Icons.Default.Analytics, "Insights") { nav.navigate(Screen.Analytics.route) } }
                    item { QuickAction(Icons.Default.AccountBalanceWallet, "Activity") { nav.navigate(Screen.Transactions.route) } }
                }
            }

            item { SectionTitle("Currencies") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(accounts) { acc ->
                        RevolarpCard(modifier = Modifier.width(140.dp)) {
                            Text(acc.currency, color = RevolarpMuted, style = MaterialTheme.typography.labelSmall)
                            Text(
                                "${acc.currency} ${"%.2f".format(acc.balance)}",
                                color = RevolarpText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item { SectionTitle("Recent") }
            items(transactions.take(6)) { tx ->
                TransactionRow(tx) { nav.navigate(Screen.TxDetail.create(tx.id)) }
            }
        }
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(RevolarpCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = RevolarpPurple)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = RevolarpText, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun TransactionRow(tx: com.revolarp.simulator.data.model.Transaction, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(categoryColor(tx.category).copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                categoryIcon(tx.category),
                contentDescription = null,
                tint = categoryColor(tx.category),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(tx.title, color = RevolarpText, style = MaterialTheme.typography.titleMedium)
            Text(tx.merchant + " · " + formatDate(tx.timestamp), color = RevolarpMuted, style = MaterialTheme.typography.bodyMedium)
        }
        MoneyText(tx.amount)
    }
}

fun categoryColor(c: TransactionCategory) = when (c) {
    TransactionCategory.FOOD -> Color(0xFFFF9F43)
    TransactionCategory.SHOPPING -> Color(0xFF54A0FF)
    TransactionCategory.TRANSPORT -> Color(0xFF5F27CD)
    TransactionCategory.ENTERTAINMENT -> Color(0xFFFF6B6B)
    TransactionCategory.BILLS -> Color(0xFF10AC84)
    TransactionCategory.TRANSFER -> RevolarpPurple
    TransactionCategory.INCOME -> RevolarpGreen
    TransactionCategory.OTHER -> RevolarpGray
}

fun categoryIcon(c: TransactionCategory) = when (c) {
    TransactionCategory.FOOD -> Icons.Default.Restaurant
    TransactionCategory.SHOPPING -> Icons.Default.ShoppingBag
    TransactionCategory.TRANSPORT -> Icons.Default.DirectionsCar
    TransactionCategory.ENTERTAINMENT -> Icons.Default.Movie
    TransactionCategory.BILLS -> Icons.Default.Receipt
    TransactionCategory.TRANSFER -> Icons.Default.SwapHoriz
    TransactionCategory.INCOME -> Icons.Default.TrendingUp
    TransactionCategory.OTHER -> Icons.Default.MoreHoriz
}
