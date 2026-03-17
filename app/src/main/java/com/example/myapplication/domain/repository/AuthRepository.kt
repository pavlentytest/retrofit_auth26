package com.example.myapplication.domain.repository

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<String> // token
    suspend fun getToken(): String?
    suspend fun clearToken()
}