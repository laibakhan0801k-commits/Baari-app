package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactSupport
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.EvaluatedOutageState
import com.example.data.model.MohallaLocation
import com.example.data.model.OfficialOutageData
import com.example.data.model.OutageStatus
import com.example.data.model.PredictiveRecommendation
import com.example.data.model.ResidentReport
import com.example.data.model.UtilityType
import com.example.ui.components.AlertCard
import com.example.ui.components.FeedbackDialog
import com.example.ui.components.LiveWeatherWidget
import com.example.ui.components.MohallaSelectorBar
import com.example.ui.components.RecommendationCard
import com.example.ui.components.ReportItemCard
import com.example.ui.components.UtilityStatusCard
import com.example.ui.theme.BaariGold
import com.example.ui.theme.BaariPakistaniGreen
import com.example.ui.viewmodel.MohallaDashboardUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: MohallaDashboardUiState,
    officialOutages: List<OfficialOutageData>,
    recommendations: List<PredictiveRecommendation>,
    reports: List<ResidentReport>,
    onSelectLocation: (MohallaLocation) -> Unit,
    onFilterUtility: (String) -> Unit,
    onNavigateToReportSubmit: () -> Unit,
    onNavigateToEvidence: () -> Unit,
    onAlertSelected: (OfficialOutageData) -> Unit,
    onUpvoteReport: (Long) -> Unit,
    onResolveReport: (Long) -> Unit,
    onSubmitFeedback: (targetId: String, targetType: String, isHelpful: Boolean, rating: Int, comments: String) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onRefreshWeather: () -> Unit = {},
    onClearMessages: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var activeFeedbackTarget by remember { mutableStateOf<Pair<String, String>?>(null) } // Pair(targetId, title)
    
    // Menu Dialog States
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showEmergencyHelplineDialog by remember { mutableStateOf(false) }
    var showContactSupportDialog by remember { mutableStateOf(false) }
    var showArchitectureInfoDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.reportSubmissionSuccess, uiState.feedbackSuccessMessage) {
        val msg = uiState.reportSubmissionSuccess ?: uiState.feedbackSuccessMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearMessages()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(310.dp)
            ) {
                // Drawer Top Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BaariPakistaniGreen)
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = BaariGold
                            ) {
                                Text(
                                    text = "B",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "● Gemini AI Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Mohalla Mind",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )

                        Text(
                            text = "Aap ki gali sach jaanti hai",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = uiState.selectedLocation.fullAddress,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Navigation Items
                Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text(
                        text = "APP NAVIGATION & TOOLS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = null, tint = BaariPakistaniGreen) },
                        label = { Text("Sector & GPS Settings", fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showSettingsDialog = true
                        },
                        colors = NavigationDrawerItemDefaults.colors()
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Notifications, contentDescription = null, tint = BaariPakistaniGreen) },
                        label = { Text("Notification Preferences", fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showNotificationsDialog = true
                        },
                        colors = NavigationDrawerItemDefaults.colors()
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFFD32F2F)) },
                        label = { Text("Emergency Utility Desk", fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showEmergencyHelplineDialog = true
                        },
                        colors = NavigationDrawerItemDefaults.colors()
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.ContactSupport, contentDescription = null, tint = BaariPakistaniGreen) },
                        label = { Text("Contact Support & Feedback", fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showContactSupportDialog = true
                        },
                        colors = NavigationDrawerItemDefaults.colors()
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Shield, contentDescription = null, tint = BaariGold) },
                        label = { Text("System Architecture", fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showArchitectureInfoDialog = true
                        },
                        colors = NavigationDrawerItemDefaults.colors()
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = "Zero personal data collected.\nGround-truth verified street network.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch { drawerState.open() }
                            },
                            modifier = Modifier.testTag("btn_open_menu_drawer")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Navigation Menu",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    title = {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Mohalla Mind",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Community Power & Grid Intelligence",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.testTag("btn_top_settings")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = BaariPakistaniGreen
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = BaariPakistaniGreen,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "B",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToReportSubmit,
                    icon = { Icon(Icons.Default.Bolt, contentDescription = "Report Electricity Outage") },
                    text = { Text("Report Electricity Issue", fontWeight = FontWeight.Bold) },
                    containerColor = BaariPakistaniGreen,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("fab_report_outage")
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .testTag("home_screen_dashboard"),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                // Header Banner Image
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_neighborhood_banner_1786180948368),
                            contentDescription = "Neighborhood Smart Grid Header",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = "⚡ Real-Time Multi-Signal Outage Intelligence",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BaariPakistaniGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Location Bar
                item {
                    MohallaSelectorBar(
                        currentLocation = uiState.selectedLocation,
                        onLocationSelected = onSelectLocation,
                        onDetectGpsLocation = onDetectGpsLocation,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                // Live Weather & Grid Context Card
                item {
                    LiveWeatherWidget(
                        weather = uiState.currentWeather,
                        isFetching = uiState.isFetchingWeather,
                        onRefreshWeather = onRefreshWeather,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // Location Permission / GPS Status Notice
                if (uiState.locationPermissionDenied || uiState.locationErrorMessage != null) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "📍 Location & GPS Status",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = uiState.locationErrorMessage ?: "Location permission denied. Tap retry or select manual sector.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = onDetectGpsLocation,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text("Retry GPS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Evaluated Outage Hero Status Banner
                uiState.evaluatedOutageState?.let { eval ->
                    item {
                        EvaluatedHeroBanner(
                            evaluatedState = eval,
                            onViewEvidenceClick = onNavigateToEvidence,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                // Utility Filter Chips
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Text(
                            text = "FILTER BY UTILITY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val filters = listOf(
                                "ALL" to "All Utilities",
                                "ELECTRICITY" to "⚡ Bijli (Electricity)",
                                "GAS" to "🔥 Sui Gas",
                                "WATER" to "💧 Water"
                            )
                            items(filters) { (key, label) ->
                                FilterChip(
                                    selected = uiState.selectedUtilityFilter == key,
                                    onClick = { onFilterUtility(key) },
                                    label = { Text(label, fontWeight = FontWeight.SemiBold) },
                                    modifier = Modifier.testTag("filter_chip_$key")
                                )
                            }
                        }
                    }
                }

                // Real-time Utility Meters
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(
                            text = "REAL-TIME UTILITY STATUS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val elecOutages = officialOutages.count { it.utilityType.equals("ELECTRICITY", true) }
                        val elecReports = reports.count { it.utilityType.equals("ELECTRICITY", true) && !it.isResolved }

                        if (uiState.selectedUtilityFilter == "ALL" || uiState.selectedUtilityFilter == "ELECTRICITY") {
                            UtilityStatusCard(
                                utilityType = UtilityType.ELECTRICITY,
                                statusText = uiState.evaluatedOutageState?.status?.badgeText ?: if (elecOutages > 0) "OUTAGE DETECTED" else "POWER GRID NORMAL",
                                hasActiveOutage = (uiState.evaluatedOutageState?.status == OutageStatus.CONFIRMED_OUTAGE || uiState.evaluatedOutageState?.status == OutageStatus.POSSIBLE_OUTAGE),
                                reportCount = elecReports,
                                providerName = if (uiState.selectedLocation.city == "Karachi") "K-Electric" else if (uiState.selectedLocation.city == "Islamabad") "IESCO" else "LESCO",
                                onClick = { onFilterUtility("ELECTRICITY") }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                // AI Predictive Recommendations Section
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = BaariPakistaniGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AI PREDICTIVE OUTAGE WARNINGS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BaariPakistaniGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (recommendations.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Text(
                                    text = "Prediction unavailable — zero historical grid anomalies logged for ${uiState.selectedLocation.mohallaBlock}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            recommendations.forEach { rec ->
                                RecommendationCard(
                                    recommendation = rec,
                                    onFeedbackClick = {
                                        activeFeedbackTarget = Pair(rec.id, "${rec.utilityType} AI Forecast")
                                    },
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Official Confirmed Alerts Section
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = null,
                                    tint = BaariPakistaniGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "OFFICIAL UTILITY FEED (${officialOutages.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BaariPakistaniGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (officialOutages.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Text(
                                    text = "Official confirmation currently unavailable from utility company for ${uiState.selectedLocation.mohallaBlock}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            officialOutages.forEach { outage ->
                                AlertCard(
                                    outage = outage,
                                    onAlertClick = { onAlertSelected(outage) },
                                    onQuickFeedbackClick = {
                                        activeFeedbackTarget = Pair(outage.id, "${outage.utilityProvider} Alert #${outage.id}")
                                    },
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Crowdsourced Resident Reports Section
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "NEIGHBORHOOD CROWDSOURCED SIGNALS (${reports.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (reports.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Text(
                                    text = "No crowdsourced resident reports in ${uiState.selectedLocation.mohallaBlock} yet. Tap 'Report Electricity Issue' below to log one!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            reports.forEach { report ->
                                ReportItemCard(
                                    report = report,
                                    onUpvoteClick = { onUpvoteReport(report.id) },
                                    onResolveClick = { onResolveReport(report.id) },
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Active Feedback Dialog
            activeFeedbackTarget?.let { (id, title) ->
                FeedbackDialog(
                    targetTitle = title,
                    targetId = id,
                    targetType = "ALERT_OR_RECOMMENDATION",
                    onDismiss = { activeFeedbackTarget = null },
                    onSubmitFeedback = { isHelpful, rating, comments ->
                        onSubmitFeedback(id, "ALERT", isHelpful, rating, comments)
                        activeFeedbackTarget = null
                    }
                )
            }
        }
    }

    // 1. Settings & Location Dialog
    if (showSettingsDialog) {
        val locations = listOf(
            MohallaLocation(mohallaBlock = "Sector G-9", city = "Islamabad", latitude = 33.6844, longitude = 73.0479, customLocalityLabel = "Street 4, Sector G-9 (IESCO Feeder 09)"),
            MohallaLocation(mohallaBlock = "Model Town", city = "Lahore", latitude = 31.4880, longitude = 74.3211, customLocalityLabel = "Block C, Model Town (LESCO Feeder 21)"),
            MohallaLocation(mohallaBlock = "Clifton", city = "Karachi", latitude = 24.8016, longitude = 67.0681, customLocalityLabel = "Block 5, Clifton (KE Feeder 04)"),
            MohallaLocation(mohallaBlock = "Hayatabad", city = "Peshawar", latitude = 33.9980, longitude = 71.4390, customLocalityLabel = "Phase 3, Hayatabad (PESCO Feeder 12)")
        )
        var selectedIndex by remember { mutableStateOf(0) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = BaariPakistaniGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sector & Location Settings", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Select Default Mohalla Sector",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    locations.forEachIndexed { index, loc ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedIndex = index }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedIndex == index,
                                onClick = { selectedIndex = index }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(loc.fullAddress, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(loc.locationSourceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onDetectGpsLocation() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Detect Current GPS Location")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSelectLocation(locations[selectedIndex])
                        showSettingsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BaariPakistaniGreen)
                ) {
                    Text("Apply Location")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showSettingsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 2. Notification Preferences Dialog
    if (showNotificationsDialog) {
        var pushAlerts by remember { mutableStateOf(true) }
        var dailyPings by remember { mutableStateOf(true) }
        var discoScheduleAlerts by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = BaariPakistaniGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Notification Preferences", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Imminent Outage Push Alerts", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("Receive 'Light Goes Alert' 40 min before predicted cut", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = pushAlerts, onCheckedChange = { pushAlerts = it })
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mohalla Street Pings Digest", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("Notifications when neighbors log power issues", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = dailyPings, onCheckedChange = { dailyPings = it })
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Official Schedule Discrepancies", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("Alerts when DISCO schedule contradicts ground reality", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = discoScheduleAlerts, onCheckedChange = { discoScheduleAlerts = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showNotificationsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BaariPakistaniGreen)
                ) {
                    Text("Save Preferences")
                }
            }
        )
    }

    // 3. Emergency Utility Helplines Dialog
    if (showEmergencyHelplineDialog) {
        AlertDialog(
            onDismissRequest = { showEmergencyHelplineDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Emergency Utility Helplines", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    val helplines = listOf(
                        Triple("IESCO Electricity (Islamabad/Rwp)", "118 / 051-9252937", "118"),
                        Triple("K-Electric (Karachi)", "118 / 021-99000", "118"),
                        Triple("LESCO Electricity (Lahore)", "118 / 042-99204820", "118"),
                        Triple("SNGPL Sui Gas Helpline", "1199", "1199"),
                        Triple("CDA Water Supply Desk", "051-9202211", "0519202211"),
                        Triple("Police / Rescue Helpline", "15 / 1122", "15")
                    )

                    helplines.forEach { (name, number, dialCode) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text(number, style = MaterialTheme.typography.labelSmall, color = BaariPakistaniGreen, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialCode"))
                                        context.startActivity(intent)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showEmergencyHelplineDialog = false }) {
                    Text("Close Desk")
                }
            }
        )
    }

    // 4. Contact Support Dialog
    if (showContactSupportDialog) {
        var supportName by remember { mutableStateOf("") }
        var supportMsg by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showContactSupportDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ContactSupport, contentDescription = null, tint = BaariPakistaniGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Contact Baari Support", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Need help or want to report feeder discrepancies? Send a direct signal to the Baari technical desk.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = supportName,
                        onValueChange = { supportName = it },
                        label = { Text("Your Name / Resident ID") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = supportMsg,
                        onValueChange = { supportMsg = it },
                        label = { Text("Message / Ground Reality Report") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showContactSupportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BaariPakistaniGreen)
                ) {
                    Text("Send Message")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showContactSupportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 5. System Architecture Info Dialog
    if (showArchitectureInfoDialog) {
        AlertDialog(
            onDismissRequest = { showArchitectureInfoDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = BaariGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Baari Architecture v2.0", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BaariPakistaniGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"Sarkari schedule jhoota hai. Aap ki gali sach jaanti hai.\"",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("EVIDENCE COLLECTION ENGINE:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, color = BaariPakistaniGreen)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("1. Resident Pings: One-tap street pings ('Bijli gayi' / 'Aa gayi' / Low Voltage)\n2. Official Schedule: DISCO promised feeder schedule\n3. Weather Multiplier: Temperature heat spikes & demand overload", style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("AI VERIFICATION:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, color = BaariPakistaniGreen)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Gemini AI correlates all 3 evidence sources in real-time, detecting schedule conflicts and predicting load shedding before it happens.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showArchitectureInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BaariPakistaniGreen)
                ) {
                    Text("Understood")
                }
            }
        )
    }
}


@Composable
fun EvaluatedHeroBanner(
    evaluatedState: EvaluatedOutageState,
    onViewEvidenceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = Color(evaluatedState.status.colorHex)
    val formattedLastChecked = remember(evaluatedState.lastVerifiedTimestamp) {
        val date = java.util.Date(evaluatedState.lastVerifiedTimestamp)
        java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(date)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("evaluated_hero_banner")
            .clickable { onViewEvidenceClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, statusColor.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = evaluatedState.status.badgeText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Last checked: $formattedLastChecked",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = evaluatedState.summaryTitle,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Text(
                text = evaluatedState.status.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.padding(top = 2.dp)
            )

            // AI Reasoning Insight Block
            if (evaluatedState.reasoningBullets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GEMINI AI REASONING",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        evaluatedState.reasoningBullets.take(2).forEach { bullet ->
                            Text(
                                text = "• $bullet",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${evaluatedState.activeReportCount} Resident Report(s) | Feed: ${evaluatedState.officialFeedStatus}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Why?",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "View Evidence",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
