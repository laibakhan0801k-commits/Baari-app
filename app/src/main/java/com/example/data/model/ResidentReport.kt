package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resident_reports")
data class ResidentReport(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val utilityType: String, // "ELECTRICITY", "GAS", "WATER"
    val reportType: String, // "Outage", "Low Pressure/Voltage", "Water Supply Delay", "Restoration", "Contamination"
    val mohallaBlock: String,
    val city: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val description: String,
    val severity: String, // "LOW", "MEDIUM", "HIGH", "CRITICAL"
    val timestamp: Long = System.currentTimeMillis(),
    val reporterName: String = "Mohalla Resident",
    val photoUri: String? = null,
    val upvotes: Int = 1,
    val isVerifiedByCommunity: Boolean = false,
    val isResolved: Boolean = false
)
