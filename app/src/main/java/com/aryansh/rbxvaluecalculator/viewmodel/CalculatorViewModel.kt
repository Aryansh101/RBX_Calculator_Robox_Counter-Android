package com.aryansh.rbxvaluecalculator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aryansh.rbxvaluecalculator.data.AppDatabase
import com.aryansh.rbxvaluecalculator.data.HistoryEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).historyDao()

    val history: StateFlow<List<HistoryEntity>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addHistory(type: String, summary: String) {
        viewModelScope.launch { dao.insert(HistoryEntity(type = type, summary = summary)) }
    }

    fun deleteHistory(entry: HistoryEntity) {
        viewModelScope.launch { dao.delete(entry) }
    }

    fun clearHistory() {
        viewModelScope.launch { dao.clearAll() }
    }
}

