package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.OfficialOutageData
import com.example.ui.screens.AlertDetailsScreen
import com.example.ui.screens.EvidenceDetailsScreen
import com.example.ui.screens.FeedbackHistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RecommendationScreen
import com.example.ui.screens.ReportSubmissionScreen
import com.example.ui.screens.ServiceRequestsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MohallaMonitorTheme
import com.example.ui.viewmodel.MohallaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MohallaMonitorTheme {
                MohallaApp()
            }
        }
    }
}

sealed class NavRoutes(val route: String, val title: String) {
    object Splash : NavRoutes("splash", "Splash")
    object Dashboard : NavRoutes("dashboard", "Dashboard")
    object Evidence : NavRoutes("evidence_details", "Evidence & Why?")
    object ServiceRequests : NavRoutes("service_requests", "My Requests")
    object AIRecommendations : NavRoutes("recommendations", "AI Forecast")
    object ReportSubmit : NavRoutes("report_submit", "Report")
    object FeedbackHistory : NavRoutes("feedback_history", "Reputation")
    object AlertDetails : NavRoutes("alert_details", "Alert Details")
}

@Composable
fun MohallaApp(viewModel: MohallaViewModel = viewModel()) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val officialOutages by viewModel.filteredOfficialOutages.collectAsStateWithLifecycle()
    val recommendations by viewModel.filteredRecommendations.collectAsStateWithLifecycle()
    val reports by viewModel.filteredReports.collectAsStateWithLifecycle()
    val feedbackList by viewModel.allFeedback.collectAsStateWithLifecycle()
    val serviceRequests by viewModel.allServiceRequests.collectAsStateWithLifecycle()

    var selectedOutageForDetails by remember { mutableStateOf<OfficialOutageData?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            viewModel.fetchRealDeviceLocation(context)
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavRoutes.Dashboard.route

    val showBottomBar = currentRoute in listOf(
        NavRoutes.Dashboard.route,
        NavRoutes.Evidence.route,
        NavRoutes.ServiceRequests.route,
        NavRoutes.AIRecommendations.route,
        NavRoutes.FeedbackHistory.route
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = androidx.compose.ui.graphics.Color.White,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == NavRoutes.Dashboard.route,
                        onClick = { navController.navigate(NavRoutes.Dashboard.route) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_tab_dashboard")
                    )
                    NavigationBarItem(
                        selected = currentRoute == NavRoutes.AIRecommendations.route,
                        onClick = { navController.navigate(NavRoutes.AIRecommendations.route) },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Alerts & AI") },
                        label = { Text("Alerts", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_tab_recommendations")
                    )
                    NavigationBarItem(
                        selected = currentRoute == NavRoutes.ServiceRequests.route,
                        onClick = { navController.navigate(NavRoutes.ServiceRequests.route) },
                        icon = { Icon(Icons.Default.Assignment, contentDescription = "My Requests") },
                        label = { Text("My Requests", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_tab_requests")
                    )
                    NavigationBarItem(
                        selected = currentRoute == NavRoutes.FeedbackHistory.route,
                        onClick = { navController.navigate(NavRoutes.FeedbackHistory.route) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_tab_reputation")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoutes.Splash.route) {
                SplashScreen(
                    onContinue = {
                        navController.navigate(NavRoutes.Dashboard.route) {
                            popUpTo(NavRoutes.Splash.route) { inclusive = true }
                        }
                    },
                    onRequestLocation = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                        viewModel.fetchRealDeviceLocation(context)
                    },
                    isLocationPermissionGranted = uiState.selectedLocation.isGpsDetected
                )
            }

            composable(NavRoutes.Dashboard.route) {
                HomeScreen(
                    uiState = uiState,
                    officialOutages = officialOutages,
                    recommendations = recommendations,
                    reports = reports,
                    onSelectLocation = { viewModel.selectLocation(it) },
                    onFilterUtility = { viewModel.setUtilityFilter(it) },
                    onNavigateToReportSubmit = { navController.navigate(NavRoutes.ReportSubmit.route) },
                    onNavigateToEvidence = { navController.navigate(NavRoutes.Evidence.route) },
                    onAlertSelected = { outage ->
                        selectedOutageForDetails = outage
                        navController.navigate(NavRoutes.AlertDetails.route)
                    },
                    onUpvoteReport = { viewModel.upvoteReport(it) },
                    onResolveReport = { viewModel.markReportResolved(it) },
                    onSubmitFeedback = { targetId, targetType, isHelpful, rating, comments ->
                        viewModel.submitFeedback(targetId, targetType, isHelpful, rating, comments)
                    },
                    onDetectGpsLocation = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                        viewModel.fetchRealDeviceLocation(context)
                    },
                    onRefreshWeather = { viewModel.refreshWeather() },
                    onClearMessages = { viewModel.clearMessages() }
                )
            }

            composable(NavRoutes.Evidence.route) {
                EvidenceDetailsScreen(
                    evaluatedState = uiState.evaluatedOutageState
                )
            }

            composable(NavRoutes.ServiceRequests.route) {
                ServiceRequestsScreen(
                    requests = serviceRequests,
                    onSubmitFeedback = { targetId, targetType, isHelpful, rating, comments ->
                        viewModel.submitFeedback(targetId, targetType, isHelpful, rating, comments)
                    }
                )
            }

            composable(NavRoutes.ReportSubmit.route) {
                ReportSubmissionScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onSubmitReport = { utilityType, reportType, description, severity, reporterName, photoUri ->
                        viewModel.submitReport(utilityType, reportType, description, severity, reporterName, photoUri)
                    },
                    onAnalyzeWithAi = { utilityType, description ->
                        viewModel.analyzeReportDraftWithAi(utilityType, description)
                    }
                )
            }

            composable(NavRoutes.AlertDetails.route) {
                AlertDetailsScreen(
                    outage = selectedOutageForDetails,
                    onBackClick = { navController.popBackStack() },
                    onSubmitFeedback = { targetId, targetType, isHelpful, rating, comments ->
                        viewModel.submitFeedback(targetId, targetType, isHelpful, rating, comments)
                    }
                )
            }

            composable(NavRoutes.AIRecommendations.route) {
                RecommendationScreen(
                    uiState = uiState,
                    recommendations = recommendations,
                    onGenerateCustomPrediction = { utilityType ->
                        viewModel.generateCustomAiPrediction(utilityType)
                    },
                    onSubmitFeedback = { targetId, targetType, isHelpful, rating, comments ->
                        viewModel.submitFeedback(targetId, targetType, isHelpful, rating, comments)
                    }
                )
            }

            composable(NavRoutes.FeedbackHistory.route) {
                FeedbackHistoryScreen(
                    feedbackList = feedbackList
                )
            }
        }
    }
}
