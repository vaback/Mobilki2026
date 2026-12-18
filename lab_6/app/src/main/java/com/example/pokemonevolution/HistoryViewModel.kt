package com.example.pokemonevolution

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: PokemonRepository
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val history: StateFlow<List<SearchHistoryEntity>> =
        repository.observeHistory(limit = 20)
            .catch { error ->
                if (error is SQLiteException) {
                    _errorMessage.value = "Не удалось прочитать историю поиска."
                } else {
                    throw error
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun deleteEntry(query: String) {
        updateHistory("Не удалось удалить запись.") {
            repository.deleteHistoryEntry(query)
        }
    }

    fun clearHistory() {
        updateHistory("Не удалось очистить историю.") {
            repository.clearHistory()
        }
    }

    private fun updateHistory(
        messageOnFailure: String,
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _errorMessage.value = null

            try {
                operation()
            } catch (error: SQLiteException) {
                _errorMessage.value = messageOnFailure
            }
        }
    }

    companion object {
        fun factory(repository: PokemonRepository): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer { HistoryViewModel(repository) }
            }
        }
    }
}