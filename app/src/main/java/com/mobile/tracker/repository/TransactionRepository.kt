package com.mobile.tracker.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.tracker.model.Transaction
import java.time.LocalDate

object TransactionRepository {

    private val _transactions = mutableSetOf<String>()
    private val _list = mutableListOf<Transaction>()
    private val _liveData = MutableLiveData<List<Transaction>>(emptyList())

    val liveData: LiveData<List<Transaction>> = _liveData

    fun add(transaction: Transaction) {
        if (_transactions.add(transaction.id)) {
            _list.add(0, transaction)
            _liveData.postValue(_list.toList())
        }
    }

    fun getTodayTransactions(): List<Transaction> {
        val today = LocalDate.now()
        return _list.filter { it.date == today }
    }

    fun clear() {
        _transactions.clear()
        _list.clear()
        _liveData.postValue(emptyList())
    }
}
