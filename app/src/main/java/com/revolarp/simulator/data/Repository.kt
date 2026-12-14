package com.revolarp.simulator.data

import android.content.Context
import com.revolarp.simulator.data.db.AppDatabase
import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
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
        } else {
            // ensure Vacations pocket exists for older installs
            if (accountDao.get("VAC") == null) {
                accountDao.upsert(Account("VAC", 0.0, 0.0, "Vacations"))
            }
        }
    }

    suspend fun addTransaction(tx: Transaction) {
        txDao.insert(tx)
        val cur = tx.currency.ifBlank { "HUF" }
        val main = accountDao.get(cur) ?: accountDao.get("HUF") ?: return
        val newBal = main.balance + tx.amount
        accountDao.updateBalance(main.currency, newBal, newBal)
    }

    suspend fun deleteTransaction(id: Long) {
        val tx = txDao.getById(id) ?: return
        txDao.deleteById(id)
        val cur = tx.currency.ifBlank { "HUF" }
        val main = accountDao.get(cur) ?: return
        val newBal = main.balance - tx.amount
        accountDao.updateBalance(main.currency, newBal, newBal)
    }

    fun search(q: String) = txDao.search(q)

    suspend fun setBalance(currency: String, amount: Double) {
        accountDao.updateBalance(currency, amount, amount)
    }

    /** Move amount from one pocket to another */
    suspend fun moveBetween(from: String, to: String, amount: Double, note: String) {
        if (amount <= 0) return
        val src = accountDao.get(from) ?: return
        val dst = accountDao.get(to) ?: return
        accountDao.updateBalance(from, src.balance - amount, src.balance - amount)
        accountDao.updateBalance(to, dst.balance + amount, dst.balance + amount)
        txDao.insert(
            Transaction(
                title = "Move to ${dst.name}",
                merchant = dst.name,
                amount = -amount,
                currency = from,
                category = com.revolarp.simulator.data.model.TransactionCategory.TRANSFER,
                note = note
            )
        )
        txDao.insert(
            Transaction(
                title = "Move from ${src.name}",
                merchant = src.name,
                amount = amount,
                currency = to,
                category = com.revolarp.simulator.data.model.TransactionCategory.TRANSFER,
                note = note
            )
        )
    }
}
