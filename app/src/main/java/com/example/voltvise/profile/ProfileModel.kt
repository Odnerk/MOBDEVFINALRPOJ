package com.example.voltvise.profile
import com.example.voltvise.R
import com.example.voltvise.model.*

data class ProfileModel(
    val fullName: String,
    val username: String,
    val email: String,
    val memberSince: String = "Jan 2024"
)
