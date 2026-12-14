package com.revolarp.simulator.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.revolarp.simulator.data.RevolarpRepository
import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.data.model.VirtualCard
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repo: RevolarpRepository) : ViewModel() {

    val transactions: StateFlow<List<Transaction>> = repo.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cards: StateFlow<List<VirtualCard>> = repo.cards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accounts: StateFlow<List<Account>> = repo.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch { repo.ensureSeeded() }
    }

    fun addTransaction(
        title: String,
        merchant: String,
        amount: Double,
        category: TransactionCategory,
        currency: String = "HUF",
        note: String = "",
        timestamp: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            repo.addTransaction(
                Transaction(
                    title = title,
                    merchant = merchant,
                    amount = amount,
                    currency = currency,
                    category = category,
                    note = note,
                    timestamp = timestamp
                )
            )
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch { repo.deleteTransaction(id) }
    }

    fun setBalance(currency: String, amount: Double) {
        viewModelScope.launch { repo.setBalance(currency, amount) }
    }

    fun moveMoney(from: String, to: String, amount: Double, note: String) {
        viewModelScope.launch { repo.moveBetween(from, to, amount, note) }
    }
}

class MainViewModelFactory(private val repo: RevolarpRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}
