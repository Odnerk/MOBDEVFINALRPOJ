package com.example.voltvise.dashboard
import com.example.voltvise.R
import com.example.voltvise.model.*

/**
 * Extension properties for DashboardModel to provide formatted strings and helper logic.
 */
val DashboardModel.formattedVoltage: String
    get() = "${currentVoltage}V"

val DashboardModel.formattedPowerUsage: String
    get() = "${powerUsage}kWh"

val DashboardModel.isStatusOptimal: Boolean
    get() = status.contains("Optimal", ignoreCase = true)

val DashboardModel.statusColorRes: Int
    get() = if (isStatusOptimal) android.R.color.holo_green_dark else android.R.color.holo_red_dark
