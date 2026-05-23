package com.example.voltvise.dashboard
import com.example.voltvise.R
import com.example.voltvise.model.*

data class DashboardModel(
    val welcomeMessage: String,
    val currentVoltage: Double,
    val powerUsage: Double,
    val status: String
)
