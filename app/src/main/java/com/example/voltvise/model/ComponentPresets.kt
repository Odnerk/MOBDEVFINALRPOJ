package com.example.voltvise.model

object ComponentPresets {
    val library = listOf(
        Component(
            id = "esp32",
            name = "ESP32 DevKit",
            category = "microcontroller",
            minV = 3.0,
            maxV = 3.6,
            current = 240,
            qty = 1,
            description = "3.3V dual-core Wi-Fi & Bluetooth microcontroller. Extremely sensitive to overvoltage."
        ),
        Component(
            id = "arduino_uno",
            name = "Arduino Uno R3",
            category = "microcontroller",
            minV = 5.0,
            maxV = 5.0,
            current = 200,
            qty = 1,
            description = "Standard 5V microcontroller. Digital pins supply up to 40mA max per pin (200mA board ceiling)."
        ),
        Component(
            id = "raspberry_pico",
            name = "Raspberry Pi Pico",
            category = "microcontroller",
            minV = 3.0,
            maxV = 3.6,
            current = 100,
            qty = 1,
            description = "Dual-core ARM Cortex-M0+ microcontroller. Operates strictly on 3.3V logic supply."
        ),
        Component(
            id = "sg90_servo",
            name = "SG90 Micro Servo",
            category = "actuator",
            minV = 4.8,
            maxV = 6.0,
            current = 650,
            qty = 1,
            description = "Tiny 9g servo. Current spikes up to 650mA under mechanical load. Often resets microcontrollers."
        ),
        Component(
            id = "n20_motor",
            name = "N20 Geared Motor (12V)",
            category = "actuator",
            minV = 6.0,
            maxV = 12.0,
            current = 1200,
            qty = 1,
            description = "High-torque metal geared motor. Draw spikes to 1.2A. Requires external H-bridge or transistor driver."
        ),
        Component(
            id = "red_led",
            name = "Standard Red LED (5mm)",
            category = "led",
            minV = 1.8,
            maxV = 2.2,
            current = 20,
            qty = 1,
            description = "Standard forward current indicator. Always requires a series resistor to prevent burning out."
        ),
        Component(
            id = "neopixel_led",
            name = "WS2812B NeoPixel RGB",
            category = "led",
            minV = 4.5,
            maxV = 5.5,
            current = 60,
            qty = 1,
            description = "Smart addressable RGB LED. Draws 60mA at maximum brightness (white color)."
        ),
        Component(
            id = "dht11",
            name = "DHT11 Temp/Humidity",
            category = "sensor",
            minV = 3.0,
            maxV = 5.5,
            current = 3,
            qty = 1,
            description = "Basic digital relative humidity and temperature sensor. Minimal load."
        ),
        Component(
            id = "hcsr04",
            name = "HC-SR04 Ultrasonic",
            category = "sensor",
            minV = 4.5,
            maxV = 5.5,
            current = 15,
            qty = 1,
            description = "Ultrasonic sonar rangefinder. Operates strictly at 5V. Needs level shifter for 3.3V MCUs."
        ),
        Component(
            id = "solenoid_12v",
            name = "12V Solenoid Valve",
            category = "actuator",
            minV = 10.0,
            maxV = 12.0,
            current = 500,
            qty = 1,
            description = "Normally closed fluid valve. Requires magnetic inductive kickback protection diode."
        )
    )
}
