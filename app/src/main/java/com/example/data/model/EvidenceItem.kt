package com.example.data.model

data class EvidenceItem(
    val id: String,
    val sourceType: String, // "RESIDENT_REPORT", "OFFICIAL_UTILITY_FEED", "HISTORICAL_RECORD", "WEATHER_CONTEXT"
    val title: String,
    val detail: String,
    val timestamp: Long,
    val reliabilityLabel: String, // "LIVE / REAL DATA", "USER REPORT", "DEMO / SIMULATED UTILITY FEED", "HISTORICAL DATA"
    val isVerifiedSignal: Boolean
)

data class EvaluatedOutageState(
    val status: OutageStatus,
    val confidence: String, // "HIGH", "MEDIUM", "LOW"
    val summaryTitle: String,
    val evidenceList: List<EvidenceItem>,
    val reasoningBullets: List<String>,
    val recommendedAction: String,
    val activeReportCount: Int,
    val officialFeedStatus: String,
    val lastVerifiedTimestamp: Long
)
