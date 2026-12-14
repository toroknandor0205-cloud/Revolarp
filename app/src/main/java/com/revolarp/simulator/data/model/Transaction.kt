package com.revolarp.simulator.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionCategory {
    FOOD, SHOPPING, TRANSPORT, ENTERTAINMENT, BILLS, TRANSFER, INCOME, OTHER
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val merchant: String,
    val amount: Double, // negative = expense, positive = income
    val currency: String = "EUR",
    val category: TransactionCategory = TransactionCategory.OTHER,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = "",
    val isSimulation: Boolean = true
)
