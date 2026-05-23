package com.example.voltvise.model

data class User(
    val username: String,
    val firstName: String = "",
    val middleName: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val expertise: String = "Beginner"
)
