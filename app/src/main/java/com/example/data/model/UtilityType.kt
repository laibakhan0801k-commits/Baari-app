package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class UtilityType(
    val displayName: String,
    val localizedName: String,
    val iconName: String,
    val defaultColorHex: Long
) {
    ELECTRICITY(
        displayName = "Electricity",
        localizedName = "Bijli (K-Electric / LESCO)",
        iconName = "Bolt",
        defaultColorHex = 0xFFFF9800 // Amber / Orange
    ),
    GAS(
        displayName = "Sui Gas",
        localizedName = "Sui Gas (SNGPL / SSGC)",
        iconName = "LocalFireDepartment",
        defaultColorHex = 0xFFE53935 // Flame Red
    ),
    WATER(
        displayName = "Water Supply",
        localizedName = "Paani (KWSB / WASA / Tanker)",
        iconName = "WaterDrop",
        defaultColorHex = 0xFF1E88E5 // Water Blue
    );

    val primaryColor: Color
        get() = Color(defaultColorHex)
}

enum class Severity(val label: String, val levelColorHex: Long) {
    LOW("Low Impact", 0xFF4CAF50),
    MEDIUM("Moderate Disruption", 0xFFFF9800),
    HIGH("Major Outage", 0xFFF44336),
    CRITICAL("Emergency Grid Failure", 0xFFB71C1C)
}

enum class OutageStatus(
    val title: String,
    val badgeText: String,
    val colorHex: Long,
    val description: String
) {
    NO_VERIFIED_OUTAGE(
        title = "POWER AVAILABLE",
        badgeText = "🟢 Power Available",
        colorHex = 0xFF059669,
        description = "Grid is operating normally. No active outage signals logged in your neighborhood."
    ),
    POSSIBLE_ISSUE(
        title = "POSSIBLE OUTAGE",
        badgeText = "🟠 Possible Outage (1 Report)",
        colorHex = 0xFFF97316,
        description = "1 resident report logged. Official grid feed is pending, classified as a possible outage."
    ),
    POSSIBLE_OUTAGE(
        title = "POSSIBLE OUTAGE",
        badgeText = "🟠 Possible Outage",
        colorHex = 0xFFEA580C,
        description = "Multiple nearby residents reported an outage. Awaiting official DISCO confirmation."
    ),
    CONFIRMED_OUTAGE(
        title = "CONFIRMED OUTAGE",
        badgeText = "🔴 Confirmed Outage",
        colorHex = 0xFFEF4444,
        description = "Outage verified by resident community reports and DISCO utility feed."
    ),
    CONFIRMATION_UNAVAILABLE(
        title = "POWER AVAILABLE (STATUS UNCHECKED)",
        badgeText = "🟢 Power Available",
        colorHex = 0xFF059669,
        description = "No active resident outage reports in your sector. DISCO feed status operational."
    ),
    RESTORATION_REPORTED(
        title = "POWER RESTORED",
        badgeText = "🟢 Power Available (Restored)",
        colorHex = 0xFF059669,
        description = "Neighbors confirm electricity service has been fully restored."
    ),
    UTILITY_REPORTED(
        title = "OFFICIAL DISCO NOTICE",
        badgeText = "🔴 Confirmed Outage (DISCO Notice)",
        colorHex = 0xFFDC2626,
        description = "Official DISCO grid feed logged an active outage on your feeder."
    )
}

data class MohallaLocation(
    val mohallaBlock: String,
    val city: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isGpsDetected: Boolean = false,
    val customLocalityLabel: String? = null
) {
    val fullAddress: String get() = customLocalityLabel ?: "$mohallaBlock, $city"
    val locationSourceLabel: String
        get() = if (isGpsDetected) "GPS Detected (Real Location)" else "Manually Selected Sector"
}

val POPULAR_MOHALLAS = listOf(
    MohallaLocation("G-11/2 Sector", "Islamabad", 33.6844, 73.0479),
    MohallaLocation("PECHS Block 6", "Karachi", 24.8716, 67.0598),
    MohallaLocation("Gulberg III", "Lahore", 31.5204, 74.3587),
    MohallaLocation("F-7/2 Sector", "Islamabad", 33.7215, 73.0560),
    MohallaLocation("DHA Phase 5", "Karachi", 24.8016, 67.0681),
    MohallaLocation("Model Town Block C", "Lahore", 31.4880, 74.3211),
    MohallaLocation("Peoples Colony", "Faisalabad", 31.4180, 73.0790),
    MohallaLocation("Hayatabad Phase 3", "Peshawar", 33.9980, 71.4390),
    MohallaLocation("Saddar Cantt", "Rawalpindi", 33.5970, 73.0470)
)
