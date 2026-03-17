package com.example.myapplication.presentation.screen.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.AuthRepositoryImpl
import com.example.myapplication.data.repository.UserRepositoryImpl
import com.example.myapplication.domain.entity.User
import com.example.myapplication.domain.usecase.GetUsersUseCase
import com.example.myapplication.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsersListViewModel(
    private val getUsersUseCase: GetUsersUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Loading)
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UsersUiState.Loading
            getUsersUseCase().fold(
                onSuccess = { users ->
                    _uiState.value = UsersUiState.Success(users)
                },
                onFailure = { e ->
                    _uiState.value = UsersUiState.Error(e.message ?: "Ошибка загрузки")
                }
            )
        }
    }
    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
        }
    }
}

sealed class UsersUiState {
    data object Loading : UsersUiState()
    data class Success(val users: List<User>) : UsersUiState()
    data class Error(val message: String) : UsersUiState()
}

class UsersListViewModelFactory(
    private val userRepository: UserRepositoryImpl,
    private val authRepository: AuthRepositoryImpl
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsersListViewModel::class.java)) {
            val getUsersUseCase = GetUsersUseCase(userRepository, authRepository)
            val logoutUseCase = LogoutUseCase(authRepository)
            @Suppress("UNCHECKED_CAST")
            return UsersListViewModel(getUsersUseCase, logoutUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}