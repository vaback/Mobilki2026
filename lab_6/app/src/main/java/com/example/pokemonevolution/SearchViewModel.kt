package com.example.pokemonevolution

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Found(val result: PokemonResult) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

class SearchViewModel(
    private val repository: PokemonRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val recentSearches: StateFlow<List<SearchHistoryEntity>> =
        repository.observeHistory(limit = 5).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun onQueryChange(value: String) {
        if (_uiState.value == SearchUiState.Loading) return

        _query.value = value
        _uiState.value = SearchUiState.Idle
    }

    fun search(value: String) {
        val requestedName = value.trim()
        if (requestedName.isEmpty() || _uiState.value == SearchUiState.Loading) return

        _query.value = requestedName
        _uiState.value = SearchUiState.Loading

        viewModelScope.launch {
            _uiState.value = try {
                SearchUiState.Found(repository.search(requestedName))
            } catch (error: HttpException) {
                val message = if (error.code() == 404) {
                    "Покемон «$requestedName» не найден."
                } else {
                    "PokéAPI вернул ошибку HTTP ${error.code()}."
                }
                SearchUiState.Error(message)
            } catch (error: IOException) {
                SearchUiState.Error(
                    "Не удалось загрузить покемона. Проверь подключение к интернету."
                )
            } catch (error: JsonParseException) {
                SearchUiState.Error("Не удалось прочитать ответ PokéAPI.")
            } catch (error: SQLiteException) {
                SearchUiState.Error("Не удалось обратиться к локальной базе.")
            }
        }
    }

    companion object {
        fun factory(repository: PokemonRepository): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer { SearchViewModel(repository) }
            }
        }
    }
}