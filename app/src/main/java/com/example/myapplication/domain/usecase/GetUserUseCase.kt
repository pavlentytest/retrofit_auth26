package com.example.myapplication.domain.usecase


import com.example.myapplication.domain.entity.User
import com.example.myapplication.domain.repository.AuthRepository
import com.example.myapplication.domain.repository.UserRepository

class GetUsersUseCase(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<List<User>> {
        val token = authRepository.getToken() ?: return Result.failure(Exception("Не авторизован"))
        return userRepository.getUsers(token)
    }
}