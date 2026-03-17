package com.example.myapplication.data.repository


import com.example.myapplication.data.api.DummyApi
import com.example.myapplication.data.mapper.toDomain
import com.example.myapplication.domain.entity.User
import com.example.myapplication.domain.repository.UserRepository

class UserRepositoryImpl(private val api: DummyApi) : UserRepository {

    override suspend fun getUsers(token: String): Result<List<User>> = runCatching {
        api.getUsers("Bearer $token").users.map { it.toDomain() }
    }

    override suspend fun getUser(token: String, id: Int): Result<User> = runCatching {
        api.getUser("Bearer $token", id).toDomain()
    }
}