package com.example.data.repository

import com.example.data.model.OfficialOutageData

class UtilityService {

    fun getElectricityStatus(latitude: Double, longitude: Double, mohallaBlock: String, city: String, existingOutages: List<OfficialOutageData>): OfficialFeedResult {
        // Find matching outage in database or simulated feed
        val matchedOutage = existingOutages.firstOrNull {
            it.mohallaBlock.contains(mohallaBlock, ignoreCase = true) || it.city.contains(city, ignoreCase = true)
        }

        return if (matchedOutage != null) {
            OfficialFeedResult(
                isAvailable = true,
                feedSource = "Demo / Simulated Utility Feed (${matchedOutage.utilityProvider})",
                outage = matchedOutage,
                statusNote = "${matchedOutage.status}: ${matchedOutage.cause}"
            )
        } else {
            OfficialFeedResult(
                isAvailable = false,
                feedSource = "Official Utility API",
                outage = null,
                statusNote = "Official confirmation currently unavailable."
            )
        }
    }
}

data class OfficialFeedResult(
    val isAvailable: Boolean,
    val feedSource: String,
    val outage: OfficialOutageData?,
    val statusNote: String
)
