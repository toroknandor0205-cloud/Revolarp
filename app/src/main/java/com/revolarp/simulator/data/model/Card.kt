package com.revolarp.simulator.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class VirtualCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val lastFour: String,
    val holderName: String,
    val expiry: String,
    val colorHex: String = "#191C1F",
    val isFrozen: Boolean = false,
    val spendingLimit: Double = 2000.0,
    val spentThisMonth: Double = 0.0,
    val isVirtual: Boolean = true
)
