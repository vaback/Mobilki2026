package com.example.pokemonevolution

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface PokemonDetailUiState {
    data object Loading : PokemonDetailUiState

    data class Ready(
        val result: PokemonResult,
        val types: List<String>,
        val stats: Map<String, Int>
    ) : PokemonDetailUiState

    data class Error(val message: String) : PokemonDetailUiState
}

class PokemonDetailViewModel(
    private val repository: PokemonRepository
) : ViewModel() {

    private val gson = Gson()
    private val statsType = object : TypeToken<Map<String, Int>>() {}.type

    private val _uiState =
        MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    private var requestedKey: String? = null
    private var loadJob: Job? = null

    fun showResult(result: PokemonResult) {
        loadJob?.cancel()
        requestedKey = result.pokemon.id.toString()
        _uiState.value = toUiState(result)
    }

    fun loadPokemon(idOrName: String, force: Boolean = false) {
        if (requestedKey == idOrName && !force) return

        loadJob?.cancel()
        requestedKey = idOrName
        _uiState.value = PokemonDetailUiState.Loading

        loadJob = viewModelScope.launch {
            _uiState.value = try {
                toUiState(repository.getPokemon(idOrName))
            } catch (error: HttpException) {
                val message = if (error.code() == 404) {
                    "Покемон не найден."
                } else {
                    "PokéAPI вернул ошибку HTTP ${error.code()}."
                }
                PokemonDetailUiState.Error(message)
            } catch (error: IOException) {
                PokemonDetailUiState.Error("Не удалось загрузить карточку покемона.")
            } catch (error: JsonParseException) {
                PokemonDetailUiState.Error("Не удалось прочитать данные покемона.")
            } catch (error: SQLiteException) {
                PokemonDetailUiState.Error("Не удалось обратиться к локальной базе.")
            }
        }
    }

    private fun toUiState(result: PokemonResult): PokemonDetailUiState {
        return try {
            val pokemon = result.pokemon
            val types = gson.fromJson(pokemon.types, Array<String>::class.java)
                ?.toList()
                .orEmpty()
            val stats = gson.fromJson<Map<String, Int>>(pokemon.statsJson, statsType)
                .orEmpty()

            PokemonDetailUiState.Ready(result, types, stats)
        } catch (error: JsonParseException) {
            PokemonDetailUiState.Error("Не удалось прочитать характеристики покемона.")
        }
    }

    companion object {
        fun factory(repository: PokemonRepository): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer { PokemonDetailViewModel(repository) }
            }
        }
    }
}