package com.revolarp.simulator.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.revolarp.simulator.data.RevolarpRepository
import com.revolarp.simulator.data.model.Account
import com.revolarp.simulator.data.model.Transaction
import com.revolarp.simulator.data.model.TransactionCategory
import com.revolarp.simulator.data.model.VirtualCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repo: RevolarpRepository) : ViewModel() {

    val transactions: StateFlow<List<Transaction>> = repo.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cards: StateFlow<List<VirtualCard>> = repo.cards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accounts: StateFlow<List<Account>> = repo.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Transaction>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    fun setSearch(q: String) {
        _searchQuery.value = q
        viewModelScope.launch {
            if (q.isBlank()) {
                _searchResults.value = emptyList()
            } else {
                repo.search(q).collect { _searchResults.value = it }
            }
        }
    }

    fun addTransaction(
        title: String,
        merchant: String,
        amount: Double,
        category: TransactionCategory
    ) {
        viewModelScope.launch {
            repo.addTransaction(
                Transaction(
                    title = title,
                    merchant = merchant,
                    amount = amount,
                    currency = "HUF",
                    category = category
                )
            )
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repo.deleteTransaction(id)
        }
    }

    fun setBalance(currency: String, amount: Double) {
        viewModelScope.launch {
            repo.setBalance(currency, amount)
        }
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
