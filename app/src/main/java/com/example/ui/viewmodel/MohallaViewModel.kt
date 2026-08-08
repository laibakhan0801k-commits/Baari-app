package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MohallaDatabase
import com.example.data.model.EvaluatedOutageState
import com.example.data.model.MohallaLocation
import com.example.data.model.OfficialOutageData
import com.example.data.model.POPULAR_MOHALLAS
import com.example.data.model.PredictiveRecommendation
import com.example.data.model.ResidentReport
import com.example.data.model.ServiceRequest
import com.example.data.model.UserFeedback
import com.example.data.repository.GeminiAiService
import com.example.data.repository.MohallaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class MohallaDashboardUiState(
    val selectedLocation: MohallaLocation = POPULAR_MOHALLAS[0], // Default initial state until GPS fix
    val selectedUtilityFilter: String = "ALL", // "ALL", "ELECTRICITY", "GAS", "WATER"
    val isSubmittingReport: Boolean = false,
    val reportSubmissionSuccess: String? = null,
    val isAnalyzingReportAi: Boolean = false,
    val aiAnalysisResult: String? = null,
    val isGeneratingCustomPrediction: Boolean = false,
    val customPredictionResult: String? = null,
    val feedbackSuccessMessage: String? = null,
    val isEvaluatingStatus: Boolean = false,
    val evaluatedOutageState: EvaluatedOutageState? = null,
    val isGpsActive: Boolean = false,
    val locationPermissionDenied: Boolean = false,
    val isGpsDisabled: Boolean = false,
    val locationErrorMessage: String? = null,
    val isFetchingLocation: Boolean = false,
    val currentWeather: com.example.data.model.WeatherData? = null,
    val isFetchingWeather: Boolean = false
)

class MohallaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = MohallaDatabase.getDatabase(application)
    private val geminiService = GeminiAiService()
    private val weatherService = com.example.data.repository.WeatherService()
    private val repository = MohallaRepository(
        residentReportDao = db.residentReportDao(),
        officialOutageDao = db.officialOutageDao(),
        userFeedbackDao = db.userFeedbackDao(),
        predictiveRecommendationDao = db.predictiveRecommendationDao(),
        serviceRequestDao = db.serviceRequestDao(),
        geminiAiService = geminiService
    )

    private val _uiState = MutableStateFlow(MohallaDashboardUiState())
    val uiState: StateFlow<MohallaDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedSampleDataIfEmpty()
            refreshNeighborhoodEvaluation()
            refreshWeather()
        }
    }

    // Observed flows
    val allReports: StateFlow<List<ResidentReport>> = repository.getAllReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOfficialOutages: StateFlow<List<OfficialOutageData>> = repository.getAllOfficialOutages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRecommendations: StateFlow<List<PredictiveRecommendation>> = repository.getAllRecommendations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFeedback: StateFlow<List<UserFeedback>> = repository.getAllFeedback()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allServiceRequests: StateFlow<List<ServiceRequest>> = repository.getAllServiceRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered lists based on current location and utility filter
    val filteredReports: StateFlow<List<ResidentReport>> = combine(
        allReports,
        _uiState
    ) { reports, state ->
        reports.filter { report ->
            val matchesLocation = report.mohallaBlock.contains(state.selectedLocation.mohallaBlock, ignoreCase = true) ||
                    report.city.contains(state.selectedLocation.city, ignoreCase = true)
            val matchesFilter = state.selectedUtilityFilter == "ALL" || report.utilityType.equals(state.selectedUtilityFilter, ignoreCase = true)
            matchesLocation && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredOfficialOutages: StateFlow<List<OfficialOutageData>> = combine(
        allOfficialOutages,
        _uiState
    ) { outages, state ->
        outages.filter { outage ->
            val matchesLocation = outage.mohallaBlock.contains(state.selectedLocation.mohallaBlock, ignoreCase = true) ||
                    outage.city.contains(state.selectedLocation.city, ignoreCase = true)
            val matchesFilter = state.selectedUtilityFilter == "ALL" || outage.utilityType.equals(state.selectedUtilityFilter, ignoreCase = true)
            matchesLocation && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredRecommendations: StateFlow<List<PredictiveRecommendation>> = combine(
        allRecommendations,
        _uiState
    ) { recs, state ->
        recs.filter { rec ->
            val matchesLocation = rec.mohallaBlock.contains(state.selectedLocation.mohallaBlock, ignoreCase = true) ||
                    rec.city.contains(state.selectedLocation.city, ignoreCase = true)
            val matchesFilter = state.selectedUtilityFilter == "ALL" || rec.utilityType.equals(state.selectedUtilityFilter, ignoreCase = true)
            matchesLocation && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun refreshWeather() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isFetchingWeather = true)
            val loc = _uiState.value.selectedLocation
            val weather = weatherService.fetchLiveWeather(loc.latitude, loc.longitude)
            _uiState.value = _uiState.value.copy(
                currentWeather = weather,
                isFetchingWeather = false
            )
        }
    }

    fun selectLocation(location: MohallaLocation) {
        _uiState.value = _uiState.value.copy(
            selectedLocation = location,
            isGpsActive = location.isGpsDetected,
            locationPermissionDenied = false,
            isGpsDisabled = false,
            locationErrorMessage = null
        )
        refreshNeighborhoodEvaluation()
        refreshWeather()
    }

    fun fetchRealDeviceLocation(context: android.content.Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isFetchingLocation = true,
                locationErrorMessage = null,
                locationPermissionDenied = false,
                isGpsDisabled = false
            )
            val locationHelper = com.example.util.LocationHelper(context)
            when (val result = locationHelper.getCurrentLocation()) {
                is com.example.util.LocationResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        selectedLocation = result.location,
                        isGpsActive = true,
                        isFetchingLocation = false,
                        locationPermissionDenied = false,
                        isGpsDisabled = false,
                        locationErrorMessage = null
                    )
                    refreshNeighborhoodEvaluation()
                    refreshWeather()
                }
                is com.example.util.LocationResult.ServicesDisabled -> {
                    _uiState.value = _uiState.value.copy(
                        isFetchingLocation = false,
                        isGpsDisabled = true,
                        locationErrorMessage = "Device Location Services (GPS) are turned off. Please turn on Location Services in settings and try again."
                    )
                }
                is com.example.util.LocationResult.PermissionDenied -> {
                    onLocationPermissionDenied()
                }
                is com.example.util.LocationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isFetchingLocation = false,
                        locationErrorMessage = result.message
                    )
                }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.value = _uiState.value.copy(
            isFetchingLocation = false,
            locationPermissionDenied = true,
            locationErrorMessage = "Location permission is required to report your location accurately."
        )
    }

    fun updateGpsLocation(lat: Double, lng: Double, localityName: String, cityName: String = "") {
        val gpsLocation = MohallaLocation(
            mohallaBlock = localityName,
            city = if (cityName.isNotBlank()) cityName else localityName,
            latitude = lat,
            longitude = lng,
            isGpsDetected = true,
            customLocalityLabel = localityName
        )
        _uiState.value = _uiState.value.copy(
            selectedLocation = gpsLocation,
            isGpsActive = true,
            isGpsDisabled = false,
            locationPermissionDenied = false
        )
        refreshNeighborhoodEvaluation()
        refreshWeather()
    }

    fun setUtilityFilter(filter: String) {
        _uiState.value = _uiState.value.copy(selectedUtilityFilter = filter)
        refreshNeighborhoodEvaluation()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            reportSubmissionSuccess = null,
            aiAnalysisResult = null,
            feedbackSuccessMessage = null
        )
    }

    fun refreshNeighborhoodEvaluation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isEvaluatingStatus = true)
            val loc = _uiState.value.selectedLocation
            val reports = filteredReports.value
            val official = filteredOfficialOutages.value

            val eval = repository.evaluateNeighborhoodStatus(
                mohallaBlock = loc.mohallaBlock,
                city = loc.city,
                latitude = loc.latitude,
                longitude = loc.longitude,
                reports = reports,
                officialOutages = official
            )

            _uiState.value = _uiState.value.copy(
                isEvaluatingStatus = false,
                evaluatedOutageState = eval
            )
        }
    }

    fun analyzeReportDraftWithAi(utilityType: String, description: String) {
        if (description.isBlank()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAnalyzingReportAi = true)
            val analysis = geminiService.analyzeUserReport(
                utilityType = utilityType,
                description = description,
                mohallaBlock = _uiState.value.selectedLocation.mohallaBlock
            )
            _uiState.value = _uiState.value.copy(
                isAnalyzingReportAi = false,
                aiAnalysisResult = analysis
            )
        }
    }

    fun submitReport(
        utilityType: String,
        reportType: String,
        description: String,
        severity: String,
        reporterName: String,
        photoUri: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmittingReport = true)
            val loc = _uiState.value.selectedLocation
            val newReport = ResidentReport(
                utilityType = utilityType,
                reportType = reportType,
                mohallaBlock = loc.mohallaBlock,
                city = loc.city,
                latitude = loc.latitude,
                longitude = loc.longitude,
                description = description,
                severity = severity,
                reporterName = reporterName.ifBlank { "Mohalla Resident" },
                photoUri = photoUri,
                timestamp = System.currentTimeMillis()
            )
            repository.submitResidentReport(newReport)

            // Auto-create service request if outage/issue
            val randomId = "MHM-" + Random.nextInt(1000, 9999)
            val isOutage = !reportType.contains("Restoration", ignoreCase = true)
            val serviceReq = ServiceRequest(
                requestId = randomId,
                utilityType = utilityType,
                issueType = if (isOutage) "Electricity Outage Signal" else "Power Restoration Check",
                mohallaBlock = loc.mohallaBlock,
                city = loc.city,
                latitude = loc.latitude,
                longitude = loc.longitude,
                evidenceSummary = "1 Resident Report (\"${description.take(40)}...\") + GPS Evidence",
                status = if (isOutage) "SUBMITTED" else "RESOLVED",
                isDemoRequest = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                assignedTeam = "Mohalla Emergency Response Cell (Demo)",
                notes = "Auto-generated Service Request from community report $randomId."
            )
            repository.submitServiceRequest(serviceReq)

            _uiState.value = _uiState.value.copy(
                isSubmittingReport = false,
                reportSubmissionSuccess = "Report submitted! Demo Service Request #$randomId created.",
                aiAnalysisResult = null
            )
            refreshNeighborhoodEvaluation()
        }
    }

    fun upvoteReport(reportId: Long) {
        viewModelScope.launch {
            repository.upvoteReport(reportId)
            refreshNeighborhoodEvaluation()
        }
    }

    fun markReportResolved(reportId: Long) {
        viewModelScope.launch {
            repository.markReportResolved(reportId)
            refreshNeighborhoodEvaluation()
        }
    }

    fun submitFeedback(
        targetId: String,
        targetType: String,
        isHelpful: Boolean,
        rating: Int,
        comments: String
    ) {
        viewModelScope.launch {
            repository.submitFeedback(
                UserFeedback(
                    targetId = targetId,
                    targetType = targetType,
                    isHelpful = isHelpful,
                    accuracyRating = rating,
                    comments = comments,
                    timestamp = System.currentTimeMillis()
                )
            )
            _uiState.value = _uiState.value.copy(
                feedbackSuccessMessage = "Thank you! Your feedback improves Mohalla Mind AI accuracy."
            )
        }
    }

    fun generateCustomAiPrediction(utilityType: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGeneratingCustomPrediction = true)
            val currentLoc = _uiState.value.selectedLocation
            val reportsCount = filteredReports.value.size
            val insight = repository.askGeminiForAdvice(
                mohallaBlock = currentLoc.mohallaBlock,
                city = currentLoc.city,
                utilityType = utilityType,
                recentReportCount = reportsCount
            )
            _uiState.value = _uiState.value.copy(
                isGeneratingCustomPrediction = false,
                customPredictionResult = insight
            )
        }
    }
}
