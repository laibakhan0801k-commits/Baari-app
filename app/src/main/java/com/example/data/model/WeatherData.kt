package com.example.data.model

data class WeatherData(
    val temperatureC: Double,
    val humidity: Int = 50,
    val weatherCode: Int = 0,
    val conditionText: String = "Clear",
    val windSpeedKmh: Double = 10.0,
    val isHeatSpike: Boolean = false,
    val demandContext: String = "Normal Grid Demand",
    val lastUpdatedTime: String = "Just now"
)
