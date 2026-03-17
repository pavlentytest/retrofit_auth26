package com.example.myapplication.domain.entity

data class User(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val username: String,
    val image: String,
    val age: Int,
    val gender: String
)