package com.revolarp.simulator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revolarp.simulator.ui.theme.RevolarpGreen
import com.revolarp.simulator.ui.theme.RevolarpPurple
import com.revolarp.simulator.ui.theme.RevolarpRed
import com.revolarp.simulator.ui.theme.RevolarpText
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

@Composable
fun SimulatorBanner(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(RevolarpPurple.copy(alpha = 0.2f))
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "SIMULATOR · LOCAL ONLY · NO REAL MONEY",
            color = RevolarpPurple,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
fun MoneyText(
    amount: Double,
    currency: String = "EUR",
    large: Boolean = false,
    modifier: Modifier = Modifier
) {
    val color = when {
        amount > 0 -> RevolarpGreen
        amount < 0 -> RevolarpRed
        else -> RevolarpText
    }
    val fmt = NumberFormat.getCurrencyInstance(Locale.GERMANY).apply {
        this.currency = Currency.getInstance(currency)
    }
    Text(
        text = fmt.format(amount),
        color = color,
        style = if (large) MaterialTheme.typography.displayLarge else MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = RevolarpText,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}

@Composable
fun RevolarpCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        content = content
    )
}

fun formatDate(ts: Long): String {
    val sdf = java.text.SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault())
    return sdf.format(java.util.Date(ts))
}
