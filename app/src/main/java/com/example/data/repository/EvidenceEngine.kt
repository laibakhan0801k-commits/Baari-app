package com.example.data.repository

import com.example.data.model.EvaluatedOutageState
import com.example.data.model.EvidenceItem
import com.example.data.model.OfficialOutageData
import com.example.data.model.OutageStatus
import com.example.data.model.ResidentReport

class EvidenceEngine(
    private val utilityService: UtilityService,
    private val geminiAiService: GeminiAiService
) {

    suspend fun evaluateNeighborhoodStatus(
        mohallaBlock: String,
        city: String,
        latitude: Double,
        longitude: Double,
        reports: List<ResidentReport>,
        officialOutages: List<OfficialOutageData>
    ): EvaluatedOutageState {
        val currentTime = System.currentTimeMillis()
        val recentCutoff = currentTime - (3 * 3600 * 1000L) // 3 hours

        // Filter active reports for current sector
        val activeReports = reports.filter { report ->
            !report.isResolved && report.timestamp >= recentCutoff
        }

        val restorationReports = activeReports.filter { it.reportType.contains("Restoration", ignoreCase = true) }
        val outageReports = activeReports.filter { !it.reportType.contains("Restoration", ignoreCase = true) }

        // Fetch official utility feed status
        val officialResult = utilityService.getElectricityStatus(latitude, longitude, mohallaBlock, city, officialOutages)

        val evidenceList = mutableListOf<EvidenceItem>()

        // 1. Add Resident Report Signals
        outageReports.forEach { report ->
            evidenceList.add(
                EvidenceItem(
                    id = "REP-${report.id}",
                    sourceType = "RESIDENT_REPORT",
                    title = "Resident Outage Signal (${report.reportType})",
                    detail = "\"${report.description.ifBlank { "Unscheduled power loss reported" }}\" — ${report.reporterName}",
                    timestamp = report.timestamp,
                    reliabilityLabel = "USER REPORT",
                    isVerifiedSignal = report.isVerifiedByCommunity || report.upvotes > 2
                )
            )
        }

        restorationReports.forEach { report ->
            evidenceList.add(
                EvidenceItem(
                    id = "REST-${report.id}",
                    sourceType = "RESIDENT_REPORT",
                    title = "Power Restoration Signal",
                    detail = "\"${report.description.ifBlank { "Power restored in sector" }}\" — ${report.reporterName}",
                    timestamp = report.timestamp,
                    reliabilityLabel = "USER REPORT",
                    isVerifiedSignal = true
                )
            )
        }

        // 2. Add Official Utility Feed Signal
        if (officialResult.isAvailable && officialResult.outage != null) {
            val official = officialResult.outage
            evidenceList.add(
                EvidenceItem(
                    id = official.id,
                    sourceType = "OFFICIAL_UTILITY_FEED",
                    title = "Official Utility Feed (${official.utilityProvider})",
                    detail = "${official.status} — ${official.cause} (Affected: ${official.affectedSubscribers} subscribers)",
                    timestamp = official.startTime,
                    reliabilityLabel = officialResult.feedSource,
                    isVerifiedSignal = true
                )
            )
        } else {
            evidenceList.add(
                EvidenceItem(
                    id = "OFF-UNAVAIL",
                    sourceType = "OFFICIAL_UTILITY_FEED",
                    title = "External Utility Feed Status",
                    detail = "Official confirmation currently unavailable from grid SCADA API.",
                    timestamp = currentTime,
                    reliabilityLabel = "EXTERNAL FEED STATUS",
                    isVerifiedSignal = false
                )
            )
        }

        // 3. Add Weather Context
        evidenceList.add(
            EvidenceItem(
                id = "WX-01",
                sourceType = "WEATHER_CONTEXT",
                title = "Regional Micro-Climate Signal",
                detail = "38°C Peak Summer Heat — Elevated transformer thermal stress.",
                timestamp = currentTime,
                reliabilityLabel = "CONTEXTUAL DATA",
                isVerifiedSignal = true
            )
        )

        // Evaluate Decision Matrix Rule
        val preliminaryStatus = when {
            restorationReports.isNotEmpty() && outageReports.isEmpty() -> OutageStatus.RESTORATION_REPORTED
            outageReports.isNotEmpty() && officialResult.isAvailable && officialResult.outage != null -> OutageStatus.CONFIRMED_OUTAGE
            outageReports.size >= 2 -> OutageStatus.POSSIBLE_OUTAGE
            outageReports.size == 1 -> OutageStatus.POSSIBLE_ISSUE
            officialResult.isAvailable && officialResult.outage != null && outageReports.isEmpty() -> OutageStatus.UTILITY_REPORTED
            outageReports.isEmpty() && !officialResult.isAvailable -> OutageStatus.NO_VERIFIED_OUTAGE
            else -> OutageStatus.NO_VERIFIED_OUTAGE
        }

        // Send to Gemini AI for reasoning and verification
        val geminiResult = geminiAiService.evaluateEvidence(
            mohallaBlock = mohallaBlock,
            city = city,
            evidenceItems = evidenceList,
            preliminaryStatus = preliminaryStatus
        )

        val lastVerifiedTime = (outageReports.maxOfOrNull { it.timestamp }
            ?: officialResult.outage?.startTime
            ?: currentTime)

        return EvaluatedOutageState(
            status = geminiResult.status,
            confidence = geminiResult.confidence,
            summaryTitle = geminiResult.status.title,
            evidenceList = evidenceList,
            reasoningBullets = geminiResult.reasoningBullets,
            recommendedAction = geminiResult.recommendedAction,
            activeReportCount = outageReports.size,
            officialFeedStatus = if (officialResult.isAvailable && officialResult.outage != null) officialResult.outage.status else "Official confirmation unavailable",
            lastVerifiedTimestamp = lastVerifiedTime
        )
    }
}
