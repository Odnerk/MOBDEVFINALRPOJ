package com.example.voltvise.login
import com.example.voltvise.R
import com.example.voltvise.model.*

data class LoginModel(
    val username: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
