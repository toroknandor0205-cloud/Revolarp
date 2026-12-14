package com.revolarp.simulator.data.db

import androidx.room.TypeConverter
import com.revolarp.simulator.data.model.TransactionCategory

class Converters {
    @TypeConverter
    fun fromCategory(value: TransactionCategory): String = value.name

    @TypeConverter
    fun toCategory(value: String): TransactionCategory =
        runCatching { TransactionCategory.valueOf(value) }.getOrDefault(TransactionCategory.OTHER)
}
