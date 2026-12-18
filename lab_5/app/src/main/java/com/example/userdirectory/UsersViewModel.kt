package com.example.userdirectory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface UsersUiState {
    data object Loading : UsersUiState
    data class Success(val users: List<User>) : UsersUiState
    data class Error(val message: String) : UsersUiState
}

class UsersViewModel(
    private val repository: UserRepository = UserRepository(RetrofitClient.userApi)
) : ViewModel() {

    private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Loading)
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun retry() {
        if (_uiState.value is UsersUiState.Error) {
            loadUsers()
        }
    }

    private fun loadUsers() {
        _uiState.value = UsersUiState.Loading

        viewModelScope.launch {
            _uiState.value = try {
                val users = repository.getUsers()
                UsersUiState.Success(users)
            } catch (error: HttpException) {
                UsersUiState.Error("Сервер вернул ошибку ${error.code()}.")
            } catch (error: JsonParseException) {
                UsersUiState.Error("Не удалось прочитать ответ сервера.")
            } catch (error: IOException) {
                UsersUiState.Error("Не удалось загрузить пользователей. Проверь подключение к интернету.")
            }
        }
    }
}