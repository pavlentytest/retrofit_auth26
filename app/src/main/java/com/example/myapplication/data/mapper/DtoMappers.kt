package com.example.myapplication.data.mapper

import com.example.myapplication.data.dto.UserDto
import com.example.myapplication.domain.entity.User


fun UserDto.toDomain() = User(
    id = id,
    firstName = firstName,
    lastName = lastName,
    email = email,
    username = username,
    image = image,
    age = age,
    gender = gender
)