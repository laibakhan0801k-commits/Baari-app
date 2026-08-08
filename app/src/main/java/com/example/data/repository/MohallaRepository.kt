package com.example.data.repository

import com.example.data.local.OfficialOutageDao
import com.example.data.local.PredictiveRecommendationDao
import com.example.data.local.ResidentReportDao
import com.example.data.local.ServiceRequestDao
import com.example.data.local.UserFeedbackDao
import com.example.data.model.EvaluatedOutageState
import com.example.data.model.OfficialOutageData
import com.example.data.model.PredictiveRecommendation
import com.example.data.model.ResidentReport
import com.example.data.model.ServiceRequest
import com.example.data.model.UserFeedback
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MohallaRepository(
    private val residentReportDao: ResidentReportDao,
    private val officialOutageDao: OfficialOutageDao,
    private val userFeedbackDao: UserFeedbackDao,
    private val predictiveRecommendationDao: PredictiveRecommendationDao,
    private val serviceRequestDao: ServiceRequestDao,
    private val geminiAiService: GeminiAiService
) {

    private val utilityService = UtilityService()
    val evidenceEngine = EvidenceEngine(utilityService, geminiAiService)

    fun getAllReports(): Flow<List<ResidentReport>> = residentReportDao.getAllReports()

    fun getReportsForMohalla(mohallaBlock: String, city: String): Flow<List<ResidentReport>> =
        residentReportDao.getReportsForMohalla(mohallaBlock, city)

    fun getAllOfficialOutages(): Flow<List<OfficialOutageData>> = officialOutageDao.getAllOfficialOutages()

    fun getOfficialOutagesForMohalla(mohallaBlock: String, city: String): Flow<List<OfficialOutageData>> =
        officialOutageDao.getOfficialOutagesForMohalla(mohallaBlock, city)

    fun getAllRecommendations(): Flow<List<PredictiveRecommendation>> =
        predictiveRecommendationDao.getAllRecommendations()

    fun getRecommendationsForMohalla(mohallaBlock: String, city: String): Flow<List<PredictiveRecommendation>> =
        predictiveRecommendationDao.getRecommendationsForMohalla(mohallaBlock, city)

    fun getAllFeedback(): Flow<List<UserFeedback>> = userFeedbackDao.getAllFeedback()

    fun getAllServiceRequests(): Flow<List<ServiceRequest>> = serviceRequestDao.getAllRequests()

    suspend fun submitResidentReport(report: ResidentReport): Long {
        return residentReportDao.insertReport(report)
    }

    suspend fun submitServiceRequest(request: ServiceRequest) {
        serviceRequestDao.insertRequest(request)
    }

    suspend fun updateServiceRequestStatus(id: String, status: String) {
        serviceRequestDao.updateStatus(id, status, System.currentTimeMillis())
    }

    suspend fun upvoteReport(reportId: Long) {
        residentReportDao.incrementUpvote(reportId)
    }

    suspend fun markReportResolved(reportId: Long) {
        residentReportDao.markAsResolved(reportId)
    }

    suspend fun submitFeedback(feedback: UserFeedback): Long {
        return userFeedbackDao.insertFeedback(feedback)
    }

    suspend fun evaluateNeighborhoodStatus(
        mohallaBlock: String,
        city: String,
        latitude: Double,
        longitude: Double,
        reports: List<ResidentReport>,
        officialOutages: List<OfficialOutageData>
    ): EvaluatedOutageState {
        return evidenceEngine.evaluateNeighborhoodStatus(
            mohallaBlock = mohallaBlock,
            city = city,
            latitude = latitude,
            longitude = longitude,
            reports = reports,
            officialOutages = officialOutages
        )
    }

    suspend fun askGeminiForAdvice(
        mohallaBlock: String,
        city: String,
        utilityType: String,
        recentReportCount: Int
    ): String {
        return geminiAiService.generatePredictiveInsight(
            mohallaBlock = mohallaBlock,
            city = city,
            utilityType = utilityType,
            recentReportCount = recentReportCount
        )
    }

    suspend fun seedSampleDataIfEmpty() {
        val existingOutages = officialOutageDao.getAllOfficialOutages().first()
        if (existingOutages.isEmpty()) {
            val currentTime = System.currentTimeMillis()
            val hourMs = 3600000L

            // 1. Official Outages
            val seedOfficialOutages = listOf(
                OfficialOutageData(
                    id = "OFF-KE-408",
                    utilityType = "ELECTRICITY",
                    utilityProvider = "K-Electric",
                    mohallaBlock = "PECHS Block 6",
                    city = "Karachi",
                    status = "Scheduled Load Shedding",
                    cause = "Feeder 11kV Peak Shift & Maintenance",
                    startTime = currentTime - (1 * hourMs),
                    estimatedRestorationTime = currentTime + (2 * hourMs),
                    affectedSubscribers = 3200,
                    officialNoticeUrl = "https://www.ke.com.pk/outage-notices",
                    severity = "HIGH"
                ),
                OfficialOutageData(
                    id = "OFF-LESCO-912",
                    utilityType = "ELECTRICITY",
                    utilityProvider = "LESCO",
                    mohallaBlock = "Gulberg III",
                    city = "Lahore",
                    status = "Unscheduled Grid Breakdown",
                    cause = "Transformer High Voltage Tripping at Substation B",
                    startTime = currentTime - (30 * 60000L),
                    estimatedRestorationTime = currentTime + (1.5 * hourMs).toLong(),
                    affectedSubscribers = 1850,
                    officialNoticeUrl = "https://lesco.gov.pk",
                    severity = "CRITICAL"
                ),
                OfficialOutageData(
                    id = "OFF-IESCO-101",
                    utilityType = "ELECTRICITY",
                    utilityProvider = "IESCO",
                    mohallaBlock = "G-11/2 Sector",
                    city = "Islamabad",
                    status = "Low Voltage Fluctuation",
                    cause = "Distribution Line Transformer Heat Stress",
                    startTime = currentTime - (20 * 60000L),
                    estimatedRestorationTime = currentTime + (1 * hourMs),
                    affectedSubscribers = 1400,
                    officialNoticeUrl = "https://iesco.com.pk",
                    severity = "MEDIUM"
                )
            )
            officialOutageDao.insertAll(seedOfficialOutages)

            // 2. Resident Reports
            val seedReports = listOf(
                ResidentReport(
                    utilityType = "ELECTRICITY",
                    reportType = "Outage",
                    mohallaBlock = "G-11/2 Sector",
                    city = "Islamabad",
                    description = "Entire Street 14 lost electricity completely following transformer buzzing.",
                    severity = "HIGH",
                    timestamp = currentTime - (25 * 60000L),
                    reporterName = "Zain Malik",
                    upvotes = 7,
                    isVerifiedByCommunity = true
                ),
                ResidentReport(
                    utilityType = "ELECTRICITY",
                    reportType = "Outage",
                    mohallaBlock = "G-11/2 Sector",
                    city = "Islamabad",
                    description = "Confirmed no light on Block B streetlights and houses.",
                    severity = "HIGH",
                    timestamp = currentTime - (12 * 60000L),
                    reporterName = "Saira Ahmed",
                    upvotes = 5,
                    isVerifiedByCommunity = true
                ),
                ResidentReport(
                    utilityType = "ELECTRICITY",
                    reportType = "Outage",
                    mohallaBlock = "PECHS Block 6",
                    city = "Karachi",
                    description = "Street 12 power went out suddenly after load shift.",
                    severity = "HIGH",
                    timestamp = currentTime - (45 * 60000L),
                    reporterName = "Tariq Mahmood",
                    upvotes = 14,
                    isVerifiedByCommunity = true
                )
            )
            for (report in seedReports) {
                residentReportDao.insertReport(report)
            }

            // 3. Service Requests
            val seedRequests = listOf(
                ServiceRequest(
                    requestId = "MHM-1042",
                    utilityType = "ELECTRICITY",
                    issueType = "Electricity Outage Escalation",
                    mohallaBlock = "G-11/2 Sector",
                    city = "Islamabad",
                    latitude = 33.6844,
                    longitude = 73.0479,
                    evidenceSummary = "2 resident reports logged within 15 mins + IESCO Feed Low Voltage Notice",
                    status = "IN_PROGRESS",
                    isDemoRequest = true,
                    createdAt = currentTime - (30 * 60000L),
                    updatedAt = currentTime - (10 * 60000L),
                    assignedTeam = "IESCO Emergency Patrol Unit 4 (Demo)",
                    notes = "Dispatch confirmed for transformer oil temperature check."
                ),
                ServiceRequest(
                    requestId = "MHM-1038",
                    utilityType = "ELECTRICITY",
                    issueType = "Feeder Tripping Line Check",
                    mohallaBlock = "PECHS Block 6",
                    city = "Karachi",
                    latitude = 24.8716,
                    longitude = 67.0598,
                    evidenceSummary = "14 resident reports + K-Electric Feeder 11kV notice",
                    status = "ASSIGNED",
                    isDemoRequest = true,
                    createdAt = currentTime - (2 * hourMs),
                    updatedAt = currentTime - (1 * hourMs),
                    assignedTeam = "K-Electric Rapid Response Cell (Demo)",
                    notes = "Assigned to Team Lead Tariq."
                )
            )
            for (req in seedRequests) {
                serviceRequestDao.insertRequest(req)
            }

            // 4. Predictive Recommendations
            val seedRecommendations = listOf(
                PredictiveRecommendation(
                    id = "REC-G11-01",
                    mohallaBlock = "G-11/2 Sector",
                    city = "Islamabad",
                    utilityType = "ELECTRICITY",
                    riskLevel = "High Likelihood",
                    predictedWindow = "Today 2:00 PM - 4:00 PM",
                    probabilityPercent = 85,
                    reasoning = "Historical feeder load logs show 85% probability of thermal load shed during 38°C peak hours.",
                    actionableTipsJson = "Charge UPS & backup power banks before 1:30 PM|||Switch off heavy inductive appliances like electric geysers|||Store extra drinking water in case tubewell pumps pause",
                    weatherFactor = "Peak Summer Temperature 38°C - Grid Thermal Load"
                )
            )
            predictiveRecommendationDao.insertAll(seedRecommendations)

            // 5. Sample Feedback
            userFeedbackDao.insertFeedback(
                UserFeedback(
                    targetId = "MHM-1038",
                    targetType = "ALERT",
                    isHelpful = true,
                    accuracyRating = 5,
                    comments = "App alerted us before official KE notice was published. Saved our work!"
                )
            )
        }
    }
}
