package com.revolarp.simulator.data

import android.content.Context
import com.revolarp.simulator.data.db.AppDatabase
import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.data.model.VirtualCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class RevolarpRepository(context: Context) {
    private val db = AppDatabase.get(context)
    private val txDao = db.transactionDao()
    private val cardDao = db.cardDao()
    private val accountDao = db.accountDao()

    val transactions: Flow<List<Transaction>> = txDao.getAll()
    val cards: Flow<List<VirtualCard>> = cardDao.getAll()
    val accounts: Flow<List<Account>> = accountDao.getAll()

    suspend fun ensureSeeded() {
        if (accountDao.getAll().first().isEmpty()) {
            DemoData.accounts.forEach { accountDao.upsert(it) }
            DemoData.cards.forEach { cardDao.insert(it) }
            DemoData.sampleTransactions().forEach { txDao.insert(it) }
        }
    }

    suspend fun addTransaction(tx: Transaction) {
        txDao.insert(tx)
        // Update main EUR balance for simplicity
        val main = accountDao.get("EUR") ?: return
        val newBal = main.balance + tx.amount
        accountDao.updateBalance("EUR", newBal, newBal)
    }

    suspend fun deleteTransaction(id: Long) {
        val tx = txDao.getById(id) ?: return
        txDao.deleteById(id)
        val main = accountDao.get("EUR") ?: return
        val newBal = main.balance - tx.amount
        accountDao.updateBalance("EUR", newBal, newBal)
    }

    fun search(q: String) = txDao.search(q)

    suspend fun updateCard(card: VirtualCard) = cardDao.update(card)

    suspend fun setBalance(currency: String, amount: Double) {
        accountDao.updateBalance(currency, amount, amount)
    }

    suspend fun convert(amount: Double, from: String, to: String): Double {
        val fromRate = DemoData.demoRates[from] ?: 1.0
        val toRate = DemoData.demoRates[to] ?: 1.0
        return amount / fromRate * toRate
    }

    suspend fun spendingByCategory(from: Long): Map<TransactionCategory, Double> {
        val all = txDao.getAll().first().filter { it.timestamp >= from && it.amount < 0 }
        return all.groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { -it.amount } }
    }
}
