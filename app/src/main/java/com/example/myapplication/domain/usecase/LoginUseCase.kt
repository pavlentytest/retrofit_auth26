package com.example.myapplication.domain.usecase


import com.example.myapplication.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): Result<String> =
        authRepository.login(username, password)
}