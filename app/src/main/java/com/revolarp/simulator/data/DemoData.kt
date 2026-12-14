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
        // empty by default so UI matches "No transactions yet" / user can add
        return emptyList()
    }

    val demoRates = mapOf(
        "HUF" to 1.0,
        "EUR" to 0.0025,
        "USD" to 0.0027,
        "GBP" to 0.0021
    )
}
