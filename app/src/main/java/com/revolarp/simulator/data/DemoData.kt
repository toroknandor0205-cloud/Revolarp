package com.revolarp.simulator.data

import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.data.model.VirtualCard

object DemoData {
    val accounts = listOf(
        Account(currency = "HUF", balance = 0.0, available = 0.0, name = "Main · HUF"),
        Account(currency = "VAC", balance = 0.0, available = 0.0, name = "Vacations")
    )

    val cards = listOf(
        VirtualCard(
            name = "Virtual",
            lastFour = "4821",
            holderName = "Revolarp User",
            expiry = "12/28",
            isFrozen = false,
            isVirtual = true
        )
    )

    fun sampleTransactions(): List<Transaction> {
        val now = System.currentTimeMillis()
        return listOf(
            Transaction(
                title = "To ZSUZSANNA",
                merchant = "ZSUZSANNA",
                amount = -10000.0,
                currency = "HUF",
                category = TransactionCategory.TRANSFER,
                note = "O",
                timestamp = now - 1000L * 60 * 60 * 24 * 42
            ),
            Transaction(
                title = "To ZSUZSANNA",
                merchant = "ZSUZSANNA",
                amount = -30000.0,
                currency = "HUF",
                category = TransactionCategory.TRANSFER,
                note = "O",
                timestamp = now - 1000L * 60 * 60 * 24 * 47
            )
        )
    }
}
