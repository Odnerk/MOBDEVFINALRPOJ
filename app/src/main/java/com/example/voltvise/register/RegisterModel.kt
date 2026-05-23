package com.example.voltvise.register
import com.example.voltvise.R
import com.example.voltvise.model.*

data class RegisterModel(
    val username: String = "",
    val email: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)
