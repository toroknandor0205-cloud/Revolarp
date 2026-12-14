package com.revolarp.simulator.data.db

import androidx.room.*
import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.VirtualCard
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): Transaction?

    @Query("SELECT * FROM transactions WHERE title LIKE '%' || :q || '%' OR merchant LIKE '%' || :q || '%' ORDER BY timestamp DESC")
    fun search(q: String): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE category = :category ORDER BY timestamp DESC")
    fun byCategory(category: String): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: Transaction): Long

    @Delete
    suspend fun delete(tx: Transaction)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT SUM(amount) FROM transactions WHERE amount < 0 AND timestamp >= :from")
    suspend fun totalSpentSince(from: Long): Double?
}

@Dao
interface CardDao {
    @Query("SELECT * FROM cards")
    fun getAll(): Flow<List<VirtualCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: VirtualCard): Long

    @Update
    suspend fun update(card: VirtualCard)

    @Delete
    suspend fun delete(card: VirtualCard)
}

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts")
    fun getAll(): Flow<List<Account>>

    @Query("SELECT * FROM accounts WHERE currency = :currency LIMIT 1")
    suspend fun get(currency: String): Account?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: Account)

    @Query("UPDATE accounts SET balance = :balance, available = :available WHERE currency = :currency")
    suspend fun updateBalance(currency: String, balance: Double, available: Double)
}
