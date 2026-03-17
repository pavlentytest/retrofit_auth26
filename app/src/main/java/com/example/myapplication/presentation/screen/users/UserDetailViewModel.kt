package com.example.myapplication.presentation.screen.users


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.AuthRepositoryImpl
import com.example.myapplication.data.repository.UserRepositoryImpl
import com.example.myapplication.domain.entity.User
import com.example.myapplication.domain.repository.AuthRepository
import com.example.myapplication.domain.repository.UserRepository
import com.example.myapplication.domain.usecase.GetUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserDetailViewModel(
    private val userId: Int,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UserDetailUiState>(UserDetailUiState.Loading)
    val uiState: StateFlow<UserDetailUiState> = _uiState.asStateFlow()

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            _uiState.value = UserDetailUiState.Loading
            val token = authRepository.getToken() ?: run {
                _uiState.value = UserDetailUiState.Error("Не авторизован")
                return@launch
            }
            userRepository.getUser(token, userId).fold(
                onSuccess = { user ->
                    _uiState.value = UserDetailUiState.Success(user)
                },
                onFailure = { e ->
                    _uiState.value = UserDetailUiState.Error(e.message ?: "Ошибка загрузки")
                }
            )
        }
    }
}

sealed class UserDetailUiState {
    data object Loading : UserDetailUiState()
    data class Success(val user: User) : UserDetailUiState()
    data class Error(val message: String) : UserDetailUiState()
}


class UserDetailViewModelFactory(
    private val userId: Int,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return UserDetailViewModel(userId, userRepository, authRepository) as T
    }
}


