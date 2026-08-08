package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "service_requests")
data class ServiceRequest(
    @PrimaryKey
    val requestId: String, // e.g. "MHM-1042"
    val utilityType: String, // "ELECTRICITY", "GAS", "WATER"
    val issueType: String, // e.g., "Electricity Outage", "Restoration Verification"
    val mohallaBlock: String,
    val city: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val evidenceSummary: String,
    val status: String, // "SUBMITTED", "ACKNOWLEDGED", "ASSIGNED", "IN_PROGRESS", "RESOLVED"
    val isDemoRequest: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val assignedTeam: String = "Mohalla Grid Response Cell (Demo)",
    val notes: String = "Request logged based on aggregated neighborhood signals."
)
