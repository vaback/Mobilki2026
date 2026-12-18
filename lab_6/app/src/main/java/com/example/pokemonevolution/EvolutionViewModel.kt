package com.example.pokemonevolution

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface EvolutionUiState {
    data object Loading : EvolutionUiState
    data class Ready(val steps: List<EvolutionStep>) : EvolutionUiState
    data class Error(val message: String) : EvolutionUiState
}

class EvolutionViewModel(
    private val repository: PokemonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EvolutionUiState>(EvolutionUiState.Loading)
    val uiState: StateFlow<EvolutionUiState> = _uiState.asStateFlow()

    private var requestedSpecies: String? = null
    private var loadJob: Job? = null

    fun loadChain(speciesName: String, force: Boolean = false) {
        if (requestedSpecies == speciesName && !force) return

        loadJob?.cancel()
        requestedSpecies = speciesName
        _uiState.value = EvolutionUiState.Loading

        loadJob = viewModelScope.launch {
            _uiState.value = try {
                EvolutionUiState.Ready(repository.getEvolutionChain(speciesName))
            } catch (error: NoEvolutionChainException) {
                EvolutionUiState.Error("Цепочка эволюции не найдена.")
            } catch (error: HttpException) {
                val message = if (error.code() == 404) {
                    "Цепочка эволюции не найдена."
                } else {
                    "PokéAPI вернул ошибку HTTP ${error.code()}."
                }
                EvolutionUiState.Error(message)
            } catch (error: IOException) {
                EvolutionUiState.Error(
                    "Не удалось загрузить цепочку. Проверь подключение к интернету."
                )
            } catch (error: JsonParseException) {
                EvolutionUiState.Error("Не удалось прочитать данные цепочки.")
            } catch (error: SQLiteException) {
                EvolutionUiState.Error("Не удалось обратиться к локальной базе.")
            }
        }
    }

    companion object {
        fun factory(repository: PokemonRepository): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer { EvolutionViewModel(repository) }
            }
        }
    }
}