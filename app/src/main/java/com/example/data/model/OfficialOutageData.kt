package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "official_outages")
data class OfficialOutageData(
    @PrimaryKey
    val id: String, // e.g. "OFF-KE-8021"
    val utilityType: String, // "ELECTRICITY", "GAS", "WATER"
    val utilityProvider: String, // e.g. "K-Electric", "LESCO", "SNGPL", "KWSB"
    val mohallaBlock: String,
    val city: String,
    val status: String, // "Scheduled Load Shedding", "Grid Tripping", "Pipeline Maintenance", "Restored"
    val cause: String, // e.g., "Feeder 11kV Overload", "Pressure Valve Maintenance"
    val startTime: Long,
    val estimatedRestorationTime: Long,
    val affectedSubscribers: Int = 1200,
    val officialNoticeUrl: String = "",
    val severity: String = "HIGH"
)
