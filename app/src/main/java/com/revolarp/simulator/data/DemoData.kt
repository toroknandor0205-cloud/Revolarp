package com.revolarp.simulator.data

import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.data.model.VirtualCard

object DemoData {
    val accounts = listOf(
        Account("HUF", 0.0, 0.0, "Hungarian Forint"),
        Account("VAC", 0.0, 0.0, "Vacations")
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
                merchant = "ZSUZSANNA",
                amount = -10000.0,
                currency = "HUF",
                category = TransactionCategory.TRANSFER,
                timestamp = now - 12 * day,
                note = ""
            ),
            Transaction(
                title = "To ZSUZSANNA",
                merchant = "ZSUZSANNA",
                amount = -30000.0,
                currency = "HUF",
                category = TransactionCategory.TRANSFER,
                timestamp = now - 17 * day,
                note = ""
            )
        )
    }
}
