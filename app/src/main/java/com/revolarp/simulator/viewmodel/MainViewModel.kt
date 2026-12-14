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

    private val _spendingByCategory = MutableStateFlow<Map<TransactionCategory, Double>>(emptyMap())
    val spendingByCategory = _spendingByCategory.asStateFlow()

    private val _transferResult = MutableStateFlow<String?>(null)
    val transferResult = _transferResult.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            refreshAnalytics()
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
                    category = category
                )
            )
            refreshAnalytics()
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repo.deleteTransaction(id)
            refreshAnalytics()
        }
    }

    fun toggleFreeze(card: VirtualCard) {
        viewModelScope.launch {
            repo.updateCard(card.copy(isFrozen = !card.isFrozen))
        }
    }

    fun updateLimit(card: VirtualCard, limit: Double) {
        viewModelScope.launch {
            repo.updateCard(card.copy(spendingLimit = limit))
        }
    }

    fun setBalance(currency: String, amount: Double) {
        viewModelScope.launch {
            repo.setBalance(currency, amount)
        }
    }

    fun simulateTransfer(recipient: String, amount: Double, note: String) {
        viewModelScope.launch {
            if (amount <= 0) {
                _transferResult.value = "Amount must be positive"
                return@launch
            }
            val main = accounts.value.find { it.currency == "EUR" }
            if (main == null || main.available < amount) {
                _transferResult.value = "Insufficient simulated balance"
                return@launch
            }
            repo.addTransaction(
                Transaction(
                    title = "Transfer to $recipient",
                    merchant = recipient,
                    amount = -amount,
                    category = TransactionCategory.TRANSFER,
                    note = note.ifBlank { "Simulated transfer" }
                )
            )
            _transferResult.value = "SIMULATION complete · €${"%.2f".format(amount)} to $recipient"
            refreshAnalytics()
        }
    }

    fun clearTransferResult() {
        _transferResult.value = null
    }

    private suspend fun refreshAnalytics() {
        val monthAgo = System.currentTimeMillis() - 30L * 86_400_000
        _spendingByCategory.value = repo.spendingByCategory(monthAgo)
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
