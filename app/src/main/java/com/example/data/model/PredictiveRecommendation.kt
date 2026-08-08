package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "predictive_recommendations")
data class PredictiveRecommendation(
    @PrimaryKey
    val id: String,
    val mohallaBlock: String,
    val city: String,
    val utilityType: String, // "ELECTRICITY", "GAS", "WATER"
    val riskLevel: String, // "High Likelihood", "Moderate Risk", "Low Risk"
    val predictedWindow: String, // e.g. "Today 2:00 PM - 4:00 PM"
    val probabilityPercent: Int, // e.g., 85
    val reasoning: String,
    val actionableTipsJson: String, // Pipe or comma separated strings for steps
    val weatherFactor: String, // e.g., "Heatwave 39°C - Heavy Grid Load"
    val timestamp: Long = System.currentTimeMillis()
) {
    val actionableTips: List<String>
        get() = actionableTipsJson.split("|||").filter { it.isNotBlank() }
}
