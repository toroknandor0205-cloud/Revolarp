package com.revolarp.simulator.data

import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.data.model.VirtualCard

object DemoData {
    val accounts = listOf(
        Account("HUF", 0.0, 0.0, "Main · HUF"),
        Account("EUR", 0.0, 0.0, "EUR")
    )

    val cards = listOf(
        VirtualCard(
            name = "Revolarp Virtual",
            lastFour = "4821",
            holderName = "Alex Morgan",
            expiry = "09/28",
            colorHex = "#191C1F",
            spendingLimit = 500000.0,
            spentThisMonth = 0.0
        )
    )

    fun sampleTransactions(): List<Transaction> {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        return listOf(
            Transaction(
                title = "To ZSUZSANNA",
                merchant = "ZSUZSANNA OLISER",
                amount = -10000.0,
                currency = "HUF",
                category = TransactionCategory.TRANSFER,
                timestamp = now - 12 * day,
                note = "withdrawn"
            ),
            Transaction(
                title = "To ZSUZSANNA",
                merchant = "ZSUZSANNA OLISER",
                amount = -30000.0,
                currency = "HUF",
                category = TransactionCategory.TRANSFER,
                timestamp = now - 17 * day,
                note = "withdrawn"
            )
        )
    }

    val demoRates = mapOf(
        "HUF" to 1.0,
        "EUR" to 0.0025,
        "USD" to 0.0027,
        "GBP" to 0.0021
    )
}
