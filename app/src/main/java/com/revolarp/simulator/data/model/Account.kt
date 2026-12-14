package com.revolarp.simulator.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val currency: String,
    val balance: Double,
    val available: Double,
    val name: String = "Main"
)
