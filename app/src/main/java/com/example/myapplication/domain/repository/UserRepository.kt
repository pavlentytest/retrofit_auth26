package com.example.myapplication.domain.repository

import com.example.myapplication.domain.entity.User

interface UserRepository {
    suspend fun getUsers(token: String): Result<List<User>>
    suspend fun getUser(token: String, id: Int): Result<User>
}