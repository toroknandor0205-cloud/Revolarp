package com.revolarp.simulator.data

import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.data.model.VirtualCard

object DemoData {
    val accounts = listOf(
        Account("EUR", 2847.52, 2847.52, "Main · EUR"),
        Account("USD", 412.18, 412.18, "USD"),
        Account("GBP", 89.40, 89.40, "GBP")
    )

    val cards = listOf(
        VirtualCard(
            name = "Revolarp Virtual",
            lastFour = "4821",
            holderName = "Alex Morgan",
            expiry = "09/28",
            colorHex = "#191C1F",
            spendingLimit = 2500.0,
            spentThisMonth = 342.80
        ),
        VirtualCard(
            name = "Travel Card",
            lastFour = "0193",
            holderName = "Alex Morgan",
            expiry = "03/27",
            colorHex = "#7B61FF",
            spendingLimit = 1000.0,
            spentThisMonth = 128.50
        )
    )

    fun sampleTransactions(): List<Transaction> {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        return listOf(
            Transaction(title = "Salary", merchant = "Employer Inc", amount = 3200.00, category = TransactionCategory.INCOME, timestamp = now - 2 * day),
            Transaction(title = "Grocery", merchant = "Fresh Market", amount = -48.32, category = TransactionCategory.FOOD, timestamp = now - day),
            Transaction(title = "Coffee", merchant = "Café Luna", amount = -4.50, category = TransactionCategory.FOOD, timestamp = now - day + 3_600_000),
            Transaction(title = "Uber", merchant = "Uber", amount = -12.80, category = TransactionCategory.TRANSPORT, timestamp = now - day + 7_200_000),
            Transaction(title = "Netflix", merchant = "Netflix", amount = -15.99, category = TransactionCategory.ENTERTAINMENT, timestamp = now - 3 * day),
            Transaction(title = "Spotify", merchant = "Spotify", amount = -9.99, category = TransactionCategory.ENTERTAINMENT, timestamp = now - 4 * day),
            Transaction(title = "Amazon", merchant = "Amazon", amount = -67.40, category = TransactionCategory.SHOPPING, timestamp = now - 5 * day),
            Transaction(title = "Electricity", merchant = "City Power", amount = -78.20, category = TransactionCategory.BILLS, timestamp = now - 6 * day),
            Transaction(title = "Transfer in", merchant = "Sam K.", amount = 50.00, category = TransactionCategory.TRANSFER, timestamp = now - 7 * day),
            Transaction(title = "Restaurant", merchant = "Bistro 12", amount = -36.70, category = TransactionCategory.FOOD, timestamp = now - 8 * day),
            Transaction(title = "Train", merchant = "Rail Co", amount = -22.50, category = TransactionCategory.TRANSPORT, timestamp = now - 9 * day),
            Transaction(title = "Bookstore", merchant = "Page & Co", amount = -18.90, category = TransactionCategory.SHOPPING, timestamp = now - 10 * day)
        )
    }

    // Demo conversion rates (clearly fictional / demonstration only)
    val demoRates = mapOf(
        "EUR" to 1.0,
        "USD" to 1.08,
        "GBP" to 0.86,
        "HUF" to 395.0
    )
}
