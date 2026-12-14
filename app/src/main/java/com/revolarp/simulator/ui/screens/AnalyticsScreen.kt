package com.revolarp.simulator.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.ui.components.RevolarpCard
import com.revolarp.simulator.ui.components.SectionTitle
import com.revolarp.simulator.ui.components.SimulatorBanner
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

@Composable
fun AnalyticsScreen(vm: MainViewModel) {
    val spending by vm.spendingByCategory.collectAsState()
    val total = spending.values.sum()

    Column(modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        SimulatorBanner()
        Text(
            "Insights",
            style = MaterialTheme.typography.headlineMedium,
            color = RevolarpText,
            modifier = Modifier.padding(20.dp)
        )
        Text(
            "Last 30 days · simulated data",
            color = RevolarpMuted,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RevolarpCard {
                    Text("Total spent", color = RevolarpMuted)
                    Text(
                        "€${"%.2f".format(total)}",
                        color = RevolarpText,
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                if (spending.isNotEmpty()) {
                    RevolarpCard {
                        Text("By category", color = RevolarpText, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(16.dp))
                        SimpleBarChart(spending)
                    }
                }
            }

            spending.entries.sortedByDescending { it.value }.forEach { (cat, amount) ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RevolarpCard, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(categoryColor(cat), RoundedCornerShape(3.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            cat.name.lowercase().replaceFirstChar { it.uppercase() },
                            color = RevolarpText,
                            modifier = Modifier.weight(1f)
                        )
                        Text("€${"%.2f".format(amount)}", color = RevolarpText, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${if (total > 0) "%.0f".format(amount / total * 100) else 0}%",
                            color = RevolarpMuted
                        )
                    }
                }
            }

            if (spending.isEmpty()) {
                item {
                    Text("No spending data yet", color = RevolarpMuted, modifier = Modifier.padding(40.dp))
                }
            }
        }
    }
}

@Composable
private fun SimpleBarChart(data: Map<TransactionCategory, Double>) {
    val max = data.values.maxOrNull() ?: 1.0
    val entries = data.entries.sortedByDescending { it.value }.take(6)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        entries.forEach { (cat, value) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    cat.name.take(4),
                    color = RevolarpMuted,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.width(40.dp)
                )
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(18.dp)
                ) {
                    val w = (size.width * (value / max).toFloat()).coerceAtLeast(4f)
                    drawRoundRect(
                        color = categoryColor(cat),
                        topLeft = Offset(0f, 2f),
                        size = Size(w, size.height - 4f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                }
            }
        }
    }
}
