package com.example.voltvise.model

data class PowerSource(
    var voltage: Double = 5.0,
    var maxCurrent: Double = 2.0, // in Amperes
    var isCustom: Boolean = false
) {
    val maxCurrentMa: Double
        get() = maxCurrent * 1000.0
}

data class Component(
    val id: String,
    val name: String,
    val category: String, // "microcontroller" | "actuator" | "sensor" | "led" | "other"
    val minV: Double,
    val maxV: Double,
    val current: Int, // in mA
    var qty: Int = 1,
    val description: String = ""
)

data class Project(
    val id: String,
    var name: String,
    var date: String,
    var powerSource: PowerSource = PowerSource(),
    val components: MutableList<Component> = mutableListOf()
)
