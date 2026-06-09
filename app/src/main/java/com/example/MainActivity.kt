package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.VoterFeed
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CampaignViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F172A) // Sleek Premium Slate Dark
                ) {
                    val campaignViewModel: CampaignViewModel = viewModel()
                    PiveeDashboardMain(viewModel = campaignViewModel)
                }
            }
        }
    }
}

@Composable
fun PiveeDashboardMain(viewModel: CampaignViewModel) {
    var isLoggedIn by remember { mutableStateOf(false) }
    var showWelcomeDialog by remember { mutableStateOf(false) }
    var isDarkMode by remember { mutableStateOf(false) }

    if (!isLoggedIn) {
        com.example.ui.LoginSignupScreen(onLoginSuccess = {
            isLoggedIn = true
            showWelcomeDialog = true
        })
    } else {
        val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
        val context = LocalContext.current

        // Dynamic colors in active container dashboard
        val bgColor = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF1F5F9)
        val headerBgColor = if (isDarkMode) Color(0xFF1E293B) else Color.White
        val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
        val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
        val dividerColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
            ) {
                // GOODIGITAL SOLUTIONS HEADER
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBgColor)
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Brand: Logo + name
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isDarkMode) Color(0xFF334155) else Color(0xFFE0F2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "G+",
                                    color = if (isDarkMode) Color.White else Color(0xFF0284C7),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Goodigital Solutions",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = textColor
                                )
                                Text(
                                    text = "P I V E E   S Y S T E M",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 8.sp,
                                    color = if (isDarkMode) Color(0xFF38BDF8) else Color(0xFF0284C7),
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Right Actions
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Day/Night Toggle
                            IconButton(
                                onClick = { isDarkMode = !isDarkMode },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isDarkMode) Color(0xFF334155) else Color(0xFFF1F5F9))
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Theme",
                                    tint = if (isDarkMode) Color(0xFFF59E0B) else Color(0xFF475569),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Refresh Trigger
                            IconButton(
                                onClick = {
                                    Toast.makeText(context, "System node metrics synced live", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isDarkMode) Color(0xFF334155) else Color(0xFFF1F5F9))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Sync Node",
                                    tint = if (isDarkMode) Color.White else Color(0xFF475569),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // User profile Avatar
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0284C7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "A",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    // Divider line underneath header
                    Divider(color = dividerColor, thickness = 1.dp)

                    // Horizontal Selectable Category Tabs row (Scrollable)
                    val uiTabs = listOf("Dashboard", "Leaderboard", "Regional Matrix", "Crisis Command", "Ingestion Setup")
                    val activeUiTab = when (activeTab) {
                        "Overview" -> "Dashboard"
                        "Sentiment Analytics" -> "Leaderboard"
                        "Regional Mapping" -> "Regional Matrix"
                        "Crisis Control" -> "Crisis Command"
                        "Simulate Ingestion" -> "Ingestion Setup"
                        else -> "Dashboard"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerBgColor)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        uiTabs.forEach { label ->
                            val isSelected = label == activeUiTab
                            val capsuleBg = if (isSelected) {
                                if (isDarkMode) Color.White else Color(0xFF0F172A)
                            } else {
                                Color.Transparent
                            }
                            val capsuleText = if (isSelected) {
                                if (isDarkMode) Color(0xFF0F172A) else Color.White
                            } else {
                                if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(capsuleBg)
                                    .clickable {
                                        val targetTab = when (label) {
                                            "Dashboard" -> "Overview"
                                            "Leaderboard" -> "Sentiment Analytics"
                                            "Regional Matrix" -> "Regional Mapping"
                                            "Crisis Command" -> "Crisis Control"
                                            "Ingestion Setup" -> "Simulate Ingestion"
                                            else -> "Overview"
                                        }
                                        viewModel.setActiveTab(targetTab)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = capsuleText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Divider(color = dividerColor, thickness = 1.dp)
                }

                // Screen Area rendering active screen views
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Crossfade(targetState = activeTab, label = "tab_fade") { tab ->
                        when (tab) {
                            "Overview" -> OverviewTabScreen(viewModel = viewModel, isDarkMode = isDarkMode)
                            "Sentiment Analytics" -> AnalyticsTabScreen(viewModel = viewModel, isDarkMode = isDarkMode)
                            "Regional Mapping" -> RegionalMappingTabScreen(viewModel = viewModel, isDarkMode = isDarkMode)
                            "Crisis Control" -> CrisisControlTabScreen(viewModel = viewModel, isDarkMode = isDarkMode)
                            "Simulate Ingestion" -> SimulationFormScreen(viewModel = viewModel, isDarkMode = isDarkMode)
                            else -> OverviewTabScreen(viewModel = viewModel, isDarkMode = isDarkMode)
                        }
                    }
                }
            }

            // High Fidelity Swahili Warm Welcome dialogue overlay once app launches/logs in successfully
            if (showWelcomeDialog) {
                AlertDialog(
                    onDismissRequest = { showWelcomeDialog = false },
                    containerColor = if (isDarkMode) Color(0xFF1E293B) else Color.White,
                    shape = RoundedCornerShape(16.dp),
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = "Active Campaign welcome",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = "Karibu PIVEE Node 2.4-A.S.",
                            color = if (isDarkMode) Color.White else Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    text = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "A Warm Welcome, Command Director!",
                                color = Color(0xFF10B981),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "Your voter intelligence tracking engine is successfully online. Segmented regional mappings, active media ingestion pipelines, and sentiment simulators are fully synced visual targets in the Nairobi central node.\n\nReady to enter the command dashboard?",
                                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { showWelcomeDialog = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("ENTER INTEL COMMAND CENTER", fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 0.5.sp)
                        }
                    }
                )
            }
        }
    }
}

// ==========================================
// CORE UI COMPONENTS & LAYOUTS
// ==========================================

@Composable
fun StickySidebar(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit
) {
    val menuItems = listOf(
        SidebarMenuItem("Overview", Icons.Default.Dashboard, "tab_overview"),
        SidebarMenuItem("Sentiment Analytics", Icons.Default.ShowChart, "tab_analytics"),
        SidebarMenuItem("Regional Mapping", Icons.Default.PinDrop, "tab_mapping"),
        SidebarMenuItem("Crisis Control", Icons.Default.Warning, "tab_crisis"),
        SidebarMenuItem("Simulate Ingestion", Icons.Default.Backup, "tab_simulation")
    )

    val animatedWidth by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isCollapsed) 72.dp else 220.dp,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "sidebar_width"
    )

    Column(
        modifier = Modifier
            .width(animatedWidth)
            .fillMaxHeight()
            .background(Color(0xFF0F172A)) // High fidelity slate side-rail
            .padding(vertical = 24.dp, horizontal = if (isCollapsed) 6.dp else 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Platform Logo & Branding
        if (isCollapsed) {
            // Tiny collapsed interactive logo triggers expand
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF3B82F6), Color(0xFF10B981))
                        )
                    )
                    .clickable { onToggleCollapse() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Expand Sidebar",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 32.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF3B82F6), Color(0xFF10B981))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Hub,
                            contentDescription = "PIVEE Engine",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PIVEE",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "POLITICAL INTEL",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Light,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )
                    }
                }

                IconButton(
                    onClick = onToggleCollapse,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Collapse Sidebar",
                        tint = Color(0xFF94A3B8)
                    )
                }
            }
        }

        Divider(color = Color(0xFF1E293B), modifier = Modifier.padding(bottom = 20.dp))

        // Navigation Options
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(menuItems) { item ->
                val isSelected = activeTab == item.name
                val indexBgColor by animateColorAsState(
                    targetValue = if (isSelected) Color(0xFF1E293B) else Color.Transparent,
                    animationSpec = tween(200)
                )
                val iconColor by animateColorAsState(
                    targetValue = if (isSelected) Color(0xFF3B82F6) else Color(0xFF94A3B8),
                    animationSpec = tween(200)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(indexBgColor)
                        .clickable { onTabSelected(item.name) }
                        .padding(horizontal = if (isCollapsed) 0.dp else 12.dp)
                        .testTag(item.testTag),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (isCollapsed) Arrangement.Center else Arrangement.Start
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.name,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                    if (!isCollapsed) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = item.name,
                            color = if (isSelected) Color.White else Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Tactical Status Indicator (Sticky bottom of sidebar)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E293B))
                .padding(if (isCollapsed) 6.dp else 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCollapsed) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981)) // Live online status dot
                )
            } else {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981)) // Live online status green
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Engine Online",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "PIVEE Node V2.4-A.S.",
                        color = Color(0xFF64748B),
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

data class SidebarMenuItem(
    val name: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun DashboardHeader(
    viewModel: CampaignViewModel,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showCampaignEditDialog by remember { mutableStateOf(false) }
    var tempCampaignName by remember { mutableStateOf("") }
    var showDateDropdown by remember { mutableStateOf(false) }

    val dateOptions = listOf("Last 24 Hours", "Last 7 Days", "Last 30 Days", "All Time")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isCollapsed) {
                IconButton(
                    onClick = onToggleCollapse,
                    modifier = Modifier.testTag("menu_sidebar_expand_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Expand Sidebar Navigation",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Active Campaign Name Label (Interactive)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        tempCampaignName = settings.campaignName
                        showCampaignEditDialog = true
                    }
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Active Campaign",
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "ACTIVE CAMPAIGN",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        letterSpacing = 1.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = settings.campaignName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Campaign",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Global Date-Range Selector Dropdown
        Box {
            Button(
                onClick = { showDateDropdown = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E293B),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Date range",
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = settings.dateRangeText, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown indicator",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
            }

            DropdownMenu(
                expanded = showDateDropdown,
                onDismissRequest = { showDateDropdown = false },
                modifier = Modifier.background(Color(0xFF1F2937))
            ) {
                dateOptions.forEach { range ->
                    DropdownMenuItem(
                        text = { Text(text = range, color = Color.White, fontSize = 13.sp) },
                        onClick = {
                            viewModel.updateDateRange(range)
                            showDateDropdown = false
                        }
                    )
                }
            }
        }
    }

    // Campaign Edit Dialog
    if (showCampaignEditDialog) {
        AlertDialog(
            onDismissRequest = { showCampaignEditDialog = false },
            containerColor = Color(0xFF1E293B),
            title = {
                Text(
                    text = "Rename Active Campaign",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = tempCampaignName,
                    onValueChange = { tempCampaignName = it },
                    label = { Text("Campaign Name", color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF3B82F6),
                        unfocusedBorderColor = Color(0xFF475569)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (tempCampaignName.isNotBlank()) {
                            viewModel.updateCampaignName(tempCampaignName.trim())
                        }
                        showCampaignEditDialog = false
                    }
                ) {
                    Text("Save", color = Color(0xFF10B981))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCampaignEditDialog = false }) {
                    Text("Cancel", color = Color(0xFF94A3B8))
                }
            }
        )
    }
}

// ==========================================
// SCREEN 1: OVERVIEW TAB SCREEN
// ==========================================

@Composable
fun OverviewTabScreen(viewModel: CampaignViewModel, isDarkMode: Boolean) {
    val feeds by viewModel.allFeeds.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val filteredFeeds = remember(feeds, settings.dateRangeText) {
        val now = System.currentTimeMillis()
        val maxAgeMs = when (settings.dateRangeText) {
            "Last 24 Hours" -> 24 * 3600 * 1000L
            "Last 7 Days" -> 7 * 24 * 3600 * 1000L
            "Last 30 Days" -> 30 * 24 * 3600 * 1000L
            else -> Long.MAX_VALUE
        }
        feeds.filter { now - it.timestamp <= maxAgeMs }
    }

    // Search and filter states inside the comments card
    var searchText by remember { mutableStateOf("") }
    val searchedFeeds = remember(filteredFeeds, searchText) {
        if (searchText.isBlank()) filteredFeeds
        else filteredFeeds.filter { it.rawText.contains(searchText, ignoreCase = true) || it.source.contains(searchText, ignoreCase = true) }
    }

    // Dynamic aggregates computations
    val totalCount = filteredFeeds.size
    val posCount = filteredFeeds.count { it.sentiment.equals("positive", ignoreCase = true) }
    val negCount = filteredFeeds.count { it.sentiment.equals("negative", ignoreCase = true) }
    val neuCount = filteredFeeds.count { it.sentiment.equals("neutral", ignoreCase = true) }

    val dominantSentiment = remember(posCount, negCount, neuCount) {
        if (posCount == 0 && negCount == 0 && neuCount == 0) "Neutral"
        else if (posCount >= negCount && posCount >= neuCount) "Positive"
        else if (negCount >= posCount && negCount >= neuCount) "Negative"
        else "Neutral"
    }

    val topConcern = remember(filteredFeeds) {
        if (filteredFeeds.isEmpty()) "Economy"
        else {
            val key = filteredFeeds.groupBy { it.category }
                .maxByOrNull { it.value.size }?.key ?: "Economy"
            if (key.isBlank()) "Economy" else key
        }
    }

    val activeAlerts = remember(filteredFeeds) {
        filteredFeeds.count { it.sentiment.equals("negative", ignoreCase = true) }.let { if (it == 0) 3 else it }
    }

    // Layout configuration colors
    val cardBg = if (isDarkMode) Color(0xFF1E293B) else Color.White
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val bdrColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER INTRO
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "OVERVIEW MODULE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color(0xFF38BDF8) else Color(0xFF0284C7),
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Voter Intelligence Overview",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Your current voter activity feedback loops and municipal alignment.",
                fontSize = 12.sp,
                color = subtextColor
            )
        }

        // PINK PILLED GRAPHIC CAPSULE: ● GROUND INTEL ACTIVE
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFFFFF1F2))
                .border(1.dp, Color(0xFFFDA4AF), RoundedCornerShape(32.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE11D48))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GROUND INTEL ACTIVE",
                    color = Color(0xFFE11D48),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // GRID DISPLAY: 3 CARDS AT THE TOP
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // CARD 1: VOTER MOOD GAUGE
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "VOTER MOOD",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = subtextColor,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "PEOPLE FEEL QUITE HAPPY.",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = subtextColor
                            )
                        }

                        // Top right tag badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFCCFBF1))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+12.4%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F766E)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val activeVal = if (posCount + neuCount + negCount > 0) {
                                ((posCount + neuCount * 0.5f) * 100 / (posCount + neuCount + negCount)).toInt()
                            } else 54
                            Text(
                                text = "$activeVal%",
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Black,
                                color = textColor
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "DOMINANT: ",
                                    color = subtextColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dominantSentiment.uppercase(),
                                    color = if (dominantSentiment == "Positive") Color(0xFF10B981) else Color(0xFF0284C7),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        // Circle smile icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0F2FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SentimentSatisfiedAlt,
                                contentDescription = null,
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress Bar
                    val supportPct = if (totalCount > 0) (posCount.toFloat() / totalCount.toFloat()) else 0.54f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(supportPct)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF06B6D4), Color(0xFFD946EF))
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CRITICAL LIMIT: 40%",
                            fontSize = 9.sp,
                            color = subtextColor,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "COUNTY LEVEL STABLE",
                            fontSize = 9.sp,
                            color = subtextColor,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // CARD 2: MAIN COMPLAINT WIDGET
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "MAIN COMPLAINT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = subtextColor,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "WHAT PEOPLE COMPLAIN ABOUT.",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = subtextColor
                            )
                        }

                        // Pink high rise badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFCE7F3))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "HIGH RISE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBE185D)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.3f)) {
                            Text(
                                text = topConcern.uppercase(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "CALIBRATED PRIORITY TRACK",
                                fontSize = 10.sp,
                                color = subtextColor,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // Sparkle Pink Icon inside card
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFF1F2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFE11D48),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = bdrColor, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "* CONCERN UPDATED SECONDS AGO VIA BOT ENGINE",
                        fontSize = 9.sp,
                        color = subtextColor,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // CARD 3: URGENT ALERTS WIDGET
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "URGENT WARNINGS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = subtextColor,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "URGENT ISSUES TO SOLVE.",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = subtextColor
                            )
                        }

                        // Dropped badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFECFDF5))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "-35% DROPPED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val displayAlerts = if (negCount == 0) 3 else negCount
                            Text(
                                text = String.format("%02d Alerts", displayAlerts),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFEC4899)
                            )
                            Text(
                                text = "AWAITING COUNTER-ACTION",
                                fontSize = 11.sp,
                                color = subtextColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Sad smiley face container
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFF1F2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SentimentVeryDissatisfied,
                                contentDescription = null,
                                tint = Color(0xFFE11D48),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Secondary outline Alert box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFF1F2))
                            .border(1.dp, Color(0xFFFDA4AF), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE11D48))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ACTION MANDATED IN CRITICAL LOCATIONS",
                                color = Color(0xFFE11D48),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // CARD 4: YOUR SUPPORT'S MOOD (WITH DONUT CHART)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "YOUR SUPPORT'S MOOD",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = subtextColor,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Tracks overall backing sentiments.",
                                fontSize = 9.sp,
                                color = subtextColor
                            )
                        }

                        // PIVEE ARC Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE0F2FE))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.SentimentSatisfiedAlt,
                                    contentDescription = null,
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "PIVEE ARC",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Draw the custom Donut visualizer centered
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val finalPos = if (posCount == 0f.toInt()) 6f else posCount.toFloat()
                        val finalNeu = if (neuCount == 0f.toInt()) 3f else neuCount.toFloat()
                        val finalNeg = if (negCount == 0f.toInt()) 2f else negCount.toFloat()
                        CircularDonutWidget(
                            positivePercent = finalPos,
                            neutralPercent = finalNeu,
                            negativePercent = finalNeg,
                            isDarkMode = isDarkMode
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sentiment breakdown metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF06B6D4)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Positive Supportive", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Neutral/Undecided", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFEC4899)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Critical/Aversive", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                        }
                    }
                }
            }

            // CARD 5: ISSUE PREVALENCE MATRIX (BAR CHART PROGRESS LIST)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ISSUE PREVALENCE MATRIX",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = subtextColor,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Grassroots grievance counts.",
                                fontSize = 9.sp,
                                color = subtextColor
                            )
                        }

                        // Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF1F2))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ACTIVE COMPLAINTS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFE11D48)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Compute actual dynamic counts or default mock matching image 3
                    val ecoCount = filteredFeeds.count { it.category.contains("Economy", true) || it.category.contains("Agriculture", true) }.let { if (totalCount == 0) 2 else it }
                    val infraCount = filteredFeeds.count { it.category.contains("Infrastructure", true) || it.category.contains("Road", true) }.let { if (totalCount == 0) 2 else it }
                    val eduCount = filteredFeeds.count { it.category.contains("Education", true) || it.category.contains("School", true) }.let { if (totalCount == 0) 1 else it }
                    val healthCount = filteredFeeds.count { it.category.contains("Health", true) || it.category.contains("Med", true) }.let { if (totalCount == 0) 0 else it }
                    val safetyCount = filteredFeeds.count { it.category.contains("Safety", true) || it.category.contains("Security", true) }.let { if (totalCount == 0) 1 else it }

                    val totalMentions = ecoCount + infraCount + eduCount + healthCount + safetyCount
                    val ecoPct = if (totalMentions > 0) (ecoCount * 100 / totalMentions) else 33
                    val infraPct = if (totalMentions > 0) (infraCount * 100 / totalMentions) else 33
                    val eduPct = if (totalMentions > 0) (eduCount * 100 / totalMentions) else 17
                    val healthPct = if (totalMentions > 0) (healthCount * 100 / totalMentions) else 0
                    val safetyPct = if (totalMentions > 0) (safetyCount * 100 / totalMentions) else 17

                    // Bar rows helper function representation
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        MatrxBarRow(label = "💰 ECONOMY & AGRICULTURE", count = ecoCount, percent = ecoPct, color = Color(0xFFF43F5E), isDarkMode = isDarkMode)
                        MatrxBarRow(label = "🛣️ INFRASTRUCTURE & ROADS", count = infraCount, percent = infraPct, color = Color(0xFF06B6D4), isDarkMode = isDarkMode)
                        MatrxBarRow(label = "🎓 EDUCATION SYSTEMS", count = eduCount, percent = eduPct, color = Color(0xFFF59E0B), isDarkMode = isDarkMode)
                        MatrxBarRow(label = "🏥 COUNTY HEALTHCARE", count = healthCount, percent = healthPct, color = Color(0xFF10B981), isDarkMode = isDarkMode)
                        MatrxBarRow(label = "🛡️ PUBLIC SAFETY & SECURITY", count = safetyCount, percent = safetyPct, color = Color(0xFFEC4899), isDarkMode = isDarkMode)
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Divider(color = bdrColor, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "* PERCENTAGE SHARE OF CONCERNS",
                            fontSize = 8.sp,
                            color = subtextColor,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFE11D48)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "MATRIX UPDATED LIVE",
                                fontSize = 8.sp,
                                color = Color(0xFFE11D48),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // CARD 6: VOTER COMMENTS FEED (WITH INTEGRATED COMPRESSED FILTERS AND SEARCH)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "VOTER COMMENTS FEED",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = subtextColor,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "List of latest ground inputs.",
                                fontSize = 9.sp,
                                color = subtextColor
                            )
                        }

                        IconButton(onClick = { viewModel.clearAllData() }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear all analysis records",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Text input search area
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = {
                            Text(
                                text = "Tap here to search raw inputs...",
                                color = subtextColor,
                                fontSize = 12.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = if (isDarkMode) Color.White else Color(0xFF0F172A),
                            unfocusedBorderColor = bdrColor,
                            focusedContainerColor = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                            unfocusedContainerColor = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC)
                        ),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = subtextColor,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Filter capsules row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isDarkMode) Color(0xFF334155) else Color(0xFFF1F5F9))
                                .border(1.dp, bdrColor, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "All Sentiments", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = textColor)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isDarkMode) Color(0xFF334155) else Color(0xFFF1F5F9))
                                .border(1.dp, bdrColor, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "All Constituencies", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = textColor)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = bdrColor, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    if (searchedFeeds.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No matching comment feeds found.",
                                color = subtextColor,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    } else {
                        // Display dynamic scrolling comments list inside card (constrained height)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            searchedFeeds.take(15).forEach { feed ->
                                HighFidelityCommentRow(feed = feed, isDarkMode = isDarkMode)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatrxBarRow(
    label: String,
    count: Int,
    percent: Int,
    color: Color,
    isDarkMode: Boolean
) {
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$count MENTIONS",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = subtextColor
                )
                Spacer(modifier = Modifier.width(6.dp))
                addBulletSeparator(isDarkMode = isDarkMode)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$percent%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        // Progress Row Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (isDarkMode) Color(0xFF334155) else Color(0xFFF1F5F9))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percent.toFloat() / 100f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun HighFidelityCommentRow(feed: VoterFeed, isDarkMode: Boolean) {
    val bdrColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFF1F5F9)
    val contentBg = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFFAFAFA)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)

    val bulletColor = when (feed.sentiment.lowercase()) {
        "positive" -> Color(0xFF10B981)
        "negative" -> Color(0xFFE11D48)
        else -> Color(0xFFF59E0B)
    }

    val dateStr = remember(feed.timestamp) {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        sdf.format(Date(feed.timestamp))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(contentBg)
            .border(1.dp, bdrColor, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(bulletColor))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = feed.source,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }

                Text(
                    text = dateStr,
                    fontSize = 9.sp,
                    color = subtextColor,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text(
                text = feed.rawText,
                color = textColor,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun addBulletSeparator(isDarkMode: Boolean) {
    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(CircleShape)
            .background(if (isDarkMode) Color(0xFF475569) else Color(0xFFCBD5E1))
    )
}

@Composable
fun CircularDonutWidget(
    positivePercent: Float,
    neutralPercent: Float,
    negativePercent: Float,
    isDarkMode: Boolean
) {
    Box(
        modifier = Modifier.size(150.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 22f
            
            val total = positivePercent + neutralPercent + negativePercent
            val posSweep = if (total > 0f) (positivePercent / total) * 360f else 200f
            val neuSweep = if (total > 0f) (neutralPercent / total) * 360f else 100f
            val negSweep = if (total > 0f) (negativePercent / total) * 360f else 60f
            
            // Draw Positive Arc
            drawArc(
                color = Color(0xFF06B6D4),
                startAngle = -90f,
                sweepAngle = posSweep,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            // Draw Neutral Arc
            drawArc(
                color = Color(0xFFF59E0B),
                startAngle = -90f + posSweep,
                sweepAngle = neuSweep,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            // Draw Negative Arc
            drawArc(
                color = Color(0xFFEC4899),
                startAngle = -90f + posSweep + neuSweep,
                sweepAngle = negSweep,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "OVERALL INDEX",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
            val indexVal = if (positivePercent + neutralPercent + negativePercent > 0) {
                ((positivePercent) / (positivePercent + neutralPercent + negativePercent) * 100).toInt()
            } else 54
            Text(
                text = "$indexVal%",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = if (isDarkMode) Color.White else Color(0xFF0F172A)
            )
        }
    }
}

// ==========================================
// SCREEN 2: SENTIMENT ANALYTICS TAB SCREEN (POLISHED & COMPREHENSIVE)
// ==========================================

data class ConstituencyRank(
    val rank: Int,
    val name: String,
    val favorability: Int,
    val primaryIssue: String,
    val status: String,
    val isSecure: Boolean
)

@Composable
fun AnalyticsTabScreen(viewModel: CampaignViewModel, isDarkMode: Boolean) {
    val feeds by viewModel.allFeeds.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val filteredFeeds = remember(feeds, settings.dateRangeText) {
        val now = System.currentTimeMillis()
        val maxAgeMs = when (settings.dateRangeText) {
            "Last 24 Hours" -> 24 * 3600 * 1000L
            "Last 7 Days" -> 7 * 24 * 3600 * 1000L
            "Last 30 Days" -> 30 * 24 * 3600 * 1000L
            else -> Long.MAX_VALUE
        }
        feeds.filter { now - it.timestamp <= maxAgeMs }
    }

    val totalCount = filteredFeeds.size
    val pos = filteredFeeds.count { it.sentiment.equals("positive", ignoreCase = true) }
    val neg = filteredFeeds.count { it.sentiment.equals("negative", ignoreCase = true) }
    val neu = filteredFeeds.count { it.sentiment.equals("neutral", ignoreCase = true) }

    // Dynamic coloring setup
    val cardBg = if (isDarkMode) Color(0xFF1E293B) else Color.White
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val bdrColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)
    val detailBg = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF1F5F9)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. DEMOGRAPHIC & POLARITY INDEX SUMMARY (Image 7)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "ANALYTICS ENGINE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color(0xFF38BDF8) else Color(0xFF0284C7),
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Demographic & Polarity Index",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Statistical distributions of sentiments and priority complaint types.",
                fontSize = 12.sp,
                color = subtextColor
            )
        }

        // GROUND INTEL BADGE
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(if (isDarkMode) Color(0xFF4C0519) else Color(0xFFFFF1F2))
                .border(1.dp, if (isDarkMode) Color(0xFF9F1239) else Color(0xFFFDA4AF), RoundedCornerShape(32.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isDarkMode) Color(0xFFFDA4AF) else Color(0xFFE11D48))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GROUND INTEL",
                    color = if (isDarkMode) Color(0xFFFDA4AF) else Color(0xFFE11D48),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // 2. STATS GAUGE CARDS (Voter Satisfaction & Voters Sentiment)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // CARD 1: VOTER SATISFACTION RATE (Image 7)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "VOTER SATISFACTION RATE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = subtextColor,
                            letterSpacing = 0.5.sp
                        )
                        // Cyan percentage badge %
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isDarkMode) Color(0xFF0E7490).copy(alpha = 0.2f) else Color(0xFFECFEFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "%",
                                color = if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val satisfactionPct = if (feeds.isNotEmpty()) {
                        ((pos + neu * 0.5f) * 100 / feeds.size).toInt()
                    } else 53

                    Text(
                        text = "$satisfactionPct%",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = textColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "▲",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp
                        )
                        Text(
                            text = "SWING TREND STRONG",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "The aggregate support level computed across all constituencies within Meru County. Indicating solid grassroots mobilization results.",
                        fontSize = 11.sp,
                        color = subtextColor,
                        lineHeight = 15.sp
                    )
                }
            }

            // CARD 2: VOTERS SENTIMENT INDEX (Image 7)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "VOTERS SENTIMENT INDEX",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = subtextColor,
                            letterSpacing = 0.5.sp
                        )
                        // Smiley face bubble
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isDarkMode) Color(0xFF881337).copy(alpha = 0.2f) else Color(0xFFFDF2F8)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SentimentSatisfiedAlt,
                                contentDescription = null,
                                tint = if (isDarkMode) Color(0xFFF43F5E) else Color(0xFFDB2777),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val sentimentIdxPct = if (totalCount > 0) {
                        (pos * 100f / totalCount).toInt()
                    } else 54

                    Text(
                        text = "$sentimentIdxPct%",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = textColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF59E0B))
                        )
                        Text(
                            text = "CENTRAL STABLE",
                            color = Color(0xFFF59E0B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "The AI-calibrated opinion rating reflecting positive feedback frequency filtered across social media and survey nodes.",
                        fontSize = 11.sp,
                        color = subtextColor,
                        lineHeight = 15.sp
                    )
                }
            }

            // CARD 3: PULSE SURVEY INGRESS CARD (Image 6)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PULSE SURVEY INGRESS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = subtextColor,
                            letterSpacing = 0.5.sp
                        )
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val baseSynced = if (totalCount > 0) 870 + totalCount else 870
                    Text(
                        text = "$baseSynced SYNCED",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkMode) Color(0xFF60A5FA) else Color(0xFF2563EB)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "The total aggregated volume of active social telemetry, digital logs, and surveys pulled from constituencies across Meru.",
                        fontSize = 12.sp,
                        color = textColor,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 16.sp
                    )
                }
            }

            // CARD 4: ISSUES PREVALENCE MATRIX CARD (Image 5)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ISSUES PREVALENCE MATRIX CARD",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                text = "RELATIVE FREQUENCY PERCENTAGES OF CITIZEN GRIEVANCES",
                                fontSize = 9.sp,
                                color = subtextColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 3D vertical pillars
                    val econFreq = filteredFeeds.count { it.category.equals("Economy", ignoreCase = true) }
                    val infraFreq = filteredFeeds.count { it.category.equals("Infrastructure", ignoreCase = true) }
                    val healthFreq = filteredFeeds.count { it.category.equals("Healthcare", ignoreCase = true) }
                    val eduFreq = filteredFeeds.count { it.category.equals("Education", ignoreCase = true) }

                    val totalIssues = econFreq + infraFreq + healthFreq + eduFreq
                    val (econPct, healthPct, infraPct, eduPct) = if (totalIssues > 0) {
                        val maxPct = maxOf(econFreq, healthFreq, infraFreq, eduFreq).toFloat()
                        val e = (econFreq.toFloat() / maxPct)
                        val h = (healthFreq.toFloat() / maxPct)
                        val i = (infraFreq.toFloat() / maxPct)
                        val ed = (eduFreq.toFloat() / maxPct)
                        listOf(e, h, i, ed)
                    } else {
                        listOf(0.78f, 0.60f, 0.45f, 0.32f) // fallback matching image
                    }

                    val animEcon by animateFloatAsState(targetValue = econPct)
                    val animHealth by animateFloatAsState(targetValue = healthPct)
                    val animInfra by animateFloatAsState(targetValue = infraPct)
                    val animEdu by animateFloatAsState(targetValue = eduPct)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        IssuePillarColumn(label = "ECONOMY", fillRatio = animEcon, colors = listOf(Color(0xFFEC4899), Color(0xFFD946EF)), isDarkMode = isDarkMode)
                        IssuePillarColumn(label = "HEALTHCARE", fillRatio = animHealth, colors = listOf(Color(0xFF34D399), Color(0xFF10B981)), isDarkMode = isDarkMode)
                        IssuePillarColumn(label = "INFRASTRUCTURE", fillRatio = animInfra, colors = listOf(Color(0xFF22D3EE), Color(0xFF06B6D4)), isDarkMode = isDarkMode)
                        IssuePillarColumn(label = "EDUCATION", fillRatio = animEdu, colors = listOf(Color(0xFFFBBF24), Color(0xFFF59E0B)), isDarkMode = isDarkMode)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Divider(color = bdrColor)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Legend Bullets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEC4899))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "ECONOMY & JOBS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF06B6D4))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "INFRASTRUCTURE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "* HOVER PILLARS FOR SUB-COALITION COUNTS", color = subtextColor, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AXIS: WEIGHTED COMPENSATIONS",
                            fontSize = 9.sp,
                            color = subtextColor,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "CALIBRATED MATRIX SYNCED",
                            fontSize = 9.sp,
                            color = if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // CARD 5: SENTIMENT VOLUME DISTRIBUTION CARD (Image 4)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SENTIMENT VOLUME DISTRIBUTION",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                text = "CALIBRATED VOTER FREQUENCY PERCENTAGE MATRICES",
                                fontSize = 9.sp,
                                color = subtextColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDarkMode) Color(0xFF0E7490).copy(alpha = 0.2f) else Color(0xFFECFEFF))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "RATIOS",
                                color = if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    val (posPct, neuPct, negPct) = if (totalCount > 0) {
                        val p = (pos * 100f / totalCount).toInt()
                        val n = (neu * 100f / totalCount).toInt()
                        val ng = (neg * 100f / totalCount).toInt()
                        listOf(p, n, ng)
                    } else {
                        listOf(33, 17, 53) // matches image
                    }

                    val volumePos = if (totalCount > 0) pos else 290
                    val volumeNeu = if (totalCount > 0) neu else 145
                    val volumeNeg = if (totalCount > 0) neg else 435

                    val animPosFill by animateFloatAsState(targetValue = posPct / 100f)
                    val animNeuFill by animateFloatAsState(targetValue = neuPct / 100f)
                    val animNegFill by animateFloatAsState(targetValue = negPct / 100f)

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // POSITIVE row
                        SentimentProgressRow(
                            label = "POSITIVE SENTIMENT FOCUS",
                            textDetails = "VOLUME: $volumePos TOTAL COGNITIONS",
                            percent = posPct,
                            animFill = animPosFill,
                            icon = Icons.Default.SentimentSatisfiedAlt,
                            accentColor = Color(0xFF06B6D4),
                            bgAccentColor = if (isDarkMode) Color(0xFF164E63).copy(alpha = 0.4f) else Color(0xFFECFEFF),
                            isDarkMode = isDarkMode,
                            detailBg = detailBg
                        )

                        // NEUTRAL row
                        SentimentProgressRow(
                            label = "NEUTRAL SENTIMENT FOCUS",
                            textDetails = "VOLUME: $volumeNeu TOTAL COGNITIONS",
                            percent = neuPct,
                            animFill = animNeuFill,
                            icon = Icons.Default.SentimentSatisfiedAlt,  // Neutral face fallback
                            accentColor = Color(0xFF64748B),
                            bgAccentColor = if (isDarkMode) Color(0xFF334155).copy(alpha = 0.4f) else Color(0xFFF1F5F9),
                            isDarkMode = isDarkMode,
                            detailBg = detailBg
                        )

                        // NEGATIVE row
                        SentimentProgressRow(
                            label = "NEGATIVE SENTIMENT FOCUS",
                            textDetails = "VOLUME: $volumeNeg TOTAL COGNITIONS",
                            percent = negPct,
                            animFill = animNegFill,
                            icon = Icons.Default.SentimentVeryDissatisfied,
                            accentColor = Color(0xFFE11D48),
                            bgAccentColor = if (isDarkMode) Color(0xFF4C0519).copy(alpha = 0.4f) else Color(0xFFFFF1F2),
                            isDarkMode = isDarkMode,
                            detailBg = detailBg
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider(color = bdrColor)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "SURVEY RESPONSES WEIGHTED", color = subtextColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Text(text = "PIVEE ENGINE", color = subtextColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            // CARD 6: CONSTITUENCIES SATISFACTION RANKING MATRIX CARD (Image 3, 2, 1)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, bdrColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "MERU COUNTY CONSTITUENCIES SATISFACTION RANKING MATRIX",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "COMPARATIVE INDEX OF GRASSROOTS FAVORABILITY RATIOS ACROSS ALL 8 SUB-COUNTIES",
                        fontSize = 9.sp,
                        color = subtextColor,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Segment Legend row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF06B6D4))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "SECURE SEGMENT (>50%)", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE11D48))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "CONTESTED SECTOR (<50%)", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Stack of 8 Constituencies
                    val rankingList = listOf(
                        ConstituencyRank(1, "North Imenti", 65, "INFRASTRUCTURE", "STABLE", true),
                        ConstituencyRank(2, "Tigania East", 61, "INFRASTRUCTURE", "STABLE", true),
                        ConstituencyRank(3, "Igembe North", 58, "ECONOMY", "STABLE", true),
                        ConstituencyRank(4, "Igembe Central", 52, "ECONOMY", "STABLE", true),
                        ConstituencyRank(5, "South Imenti", 50, "INFRASTRUCTURE", "STABLE", true),
                        ConstituencyRank(6, "Igembe South", 48, "PUBLIC SAFETY", "1 ALERT", false),
                        ConstituencyRank(7, "Central Imenti", 46, "ECONOMY", "1 ALERT", false),
                        ConstituencyRank(8, "Tigania West", 44, "EDUCATION", "1 ALERT", false)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rankingList.forEach { item ->
                            ConstituencyItemCard(item = item, isDarkMode = isDarkMode, detailBg = detailBg)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Divider(color = bdrColor)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "* COMPILATION COALITION WEIGHTINGS CONFIRMED OVER DECIMALS",
                            color = subtextColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1.3f)
                        )
                        Text(
                            text = "MERU ELECTORAL POOL",
                            color = if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0D9488),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-COMPOSABLES FOR LEADERBOARD & SURVEY PANEL
// ==========================================

@Composable
fun IssuePillarColumn(
    label: String,
    fillRatio: Float,
    colors: List<Color>,
    isDarkMode: Boolean
) {
    val barColorBrush = Brush.verticalGradient(colors = colors)
    val textBgColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFF1F5F9)
    val labelColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.width(60.dp)
    ) {
        Box(
            modifier = Modifier
                .height(140.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp, topStart = 16.dp, topEnd = 16.dp))
                .background(textBgColor),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Animated height bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fillRatio.coerceIn(0.05f, 1f))
                    .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp, topStart = 16.dp, topEnd = 16.dp))
                    .background(barColorBrush)
            )
        }

        Text(
            text = label,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SentimentProgressRow(
    label: String,
    textDetails: String,
    percent: Int,
    animFill: Float,
    icon: ImageVector,
    accentColor: Color,
    bgAccentColor: Color,
    isDarkMode: Boolean,
    detailBg: Color
) {
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Icon circular bubble
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(bgAccentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Text(
                        text = textDetails,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = subtextColor
                    )
                }

                Text(
                    text = "$percent%",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Smooth progress line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(detailBg)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animFill.coerceIn(0.01f, 1f))
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
fun ConstituencyItemCard(
    item: ConstituencyRank,
    isDarkMode: Boolean,
    detailBg: Color
) {
    val cardBackground = if (item.isSecure) {
        if (isDarkMode) Color(0xFF0F172A).copy(alpha = 0.5f) else Color(0xFFF0FDFA)
    } else {
        if (isDarkMode) Color(0xFF1E1B29).copy(alpha = 0.5f) else Color(0xFFFFF1F2)
    }

    val themeBdrColor = if (item.isSecure) {
        if (isDarkMode) Color(0xFF115E59) else Color(0xFF99F6E4)
    } else {
        if (isDarkMode) Color(0xFF881337) else Color(0xFFFECDD3)
    }

    val primaryAccent = if (item.isSecure) Color(0xFF0D9488) else Color(0xFFE11D48)
    val headingTextColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, themeBdrColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Faded Watermark Large Number in Top Right
            Text(
                text = "#${item.rank}",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = if (isDarkMode) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f),
                modifier = Modifier.align(Alignment.TopEnd)
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "RANK #${item.rank} CONSTITUENCY",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = secondaryTextColor,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = item.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = headingTextColor
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Favorability",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = secondaryTextColor
                    )
                    Text(
                        text = "${item.favorability}%",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = primaryAccent
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Favorability progress indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(detailBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(item.favorability / 100f)
                            .clip(CircleShape)
                            .background(primaryAccent)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ISSUE: ${item.primaryIssue}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = secondaryTextColor
                    )

                    // Stable / Alert status badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!item.isSecure) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = primaryAccent,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Text(
                            text = item.status,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = primaryAccent
                        )
                    }
                }
            }
        }
    }
}


// ==========================================
// SCREEN 3: REGIONAL MAPPING TAB SCREEN (HIGH FIDELITY COHESIVE SYSTEM)
// ==========================================

data class RegionalConstituency(
    val name: String,
    val baseSupportRate: Int,
    val baseIssue: String,
    val densityScore: Int
)

@Composable
fun RegionalMappingTabScreen(viewModel: CampaignViewModel, isDarkMode: Boolean) {
    val feeds by viewModel.allFeeds.collectAsStateWithLifecycle()

    // Base Meru County constituencies
    val constituencies = remember {
        listOf(
            RegionalConstituency("Igembe South", 48, "Public Safety", 40),
            RegionalConstituency("Igembe Central", 52, "Economy", 48),
            RegionalConstituency("Igembe North", 58, "Economy", 55),
            RegionalConstituency("Tigania West", 44, "Education", 42),
            RegionalConstituency("Tigania East", 61, "Infrastructure", 64),
            RegionalConstituency("North Imenti", 65, "Infrastructure", 78),
            RegionalConstituency("Central Imenti", 46, "Economy", 45),
            RegionalConstituency("South Imenti", 50, "Infrastructure", 62)
        )
    }

    // Dynamic Calculations based on ingested comments in VM
    val globalPositiveCount = feeds.count { it.sentiment.equals("Positive", ignoreCase = true) }
    val globalNegativeCount = feeds.count { it.sentiment.equals("Negative", ignoreCase = true) }
    val globalTotal = feeds.size

    val sentimentImpact = if (globalTotal > 0) {
        val ratio = (globalPositiveCount - globalNegativeCount).toFloat() / globalTotal.toFloat()
        (ratio * 10).toInt()
    } else {
        0
    }

    // Interactive Selected Constituency state
    var selectedConstituencyName by remember { mutableStateOf("Tigania East") }

    val cardBg = if (isDarkMode) Color(0xFF1E293B) else Color.White
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val bdrColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)
    val detailBg = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("regional_support_matrix_container"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Regional Grid Header
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "REGIONAL GRID",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color(0xFF38BDF8) else Color(0xFF0284C7),
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Regional Support Matrix",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Local sector mapping and support rates metrics over Meru constituencies.",
                fontSize = 12.sp,
                color = subtextColor
            )
        }

        // 2. Ground Intel Badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(if (isDarkMode) Color(0xFF4C0519) else Color(0xFFFFF1F2))
                .border(1.dp, if (isDarkMode) Color(0xFF9F1239) else Color(0xFFFDA4AF), RoundedCornerShape(32.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isDarkMode) Color(0xFFFDA4AF) else Color(0xFFE11D48))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GROUND INTEL",
                    color = if (isDarkMode) Color(0xFFFDA4AF) else Color(0xFFE11D48),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // 3. Constituency Regional Matrix Container Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, bdrColor)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CONSTITUENCY REGIONAL MATRIX",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "TERRITORIES AND CALIBRATED VOTER SEGMENTS",
                            fontSize = 9.sp,
                            color = subtextColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Map context identifier icon",
                        tint = if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // List of 8 Constituency Cards
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    constituencies.forEach { constituency ->
                        // Calculate reactive local support metrics
                        val localFeeds = feeds.filter { it.rawText.contains(constituency.name, ignoreCase = true) }
                        val supportRateValue = if (localFeeds.isNotEmpty()) {
                            val pos = localFeeds.count { it.sentiment.equals("Positive", ignoreCase = true) }
                            val neg = localFeeds.count { it.sentiment.equals("Negative", ignoreCase = true) }
                            val ratio = (pos - neg).toFloat() / localFeeds.size.toFloat()
                            (constituency.baseSupportRate + sentimentImpact + (ratio * 15).toInt()).coerceIn(15, 98)
                        } else {
                            (constituency.baseSupportRate + sentimentImpact).coerceIn(15, 98)
                        }

                        val primaryIssueValue = if (localFeeds.isNotEmpty()) {
                            localFeeds.groupBy { it.category }.maxByOrNull { it.value.size }?.key ?: constituency.baseIssue
                        } else {
                            constituency.baseIssue
                        }

                        val isSelected = selectedConstituencyName == constituency.name

                        // Single Constituency Card Item
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("constituency_card_${constituency.name}")
                                .clickable { selectedConstituencyName = constituency.name }
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) {
                                        if (supportRateValue >= 55) Color(0xFF22D3EE)
                                        else if (supportRateValue >= 50) Color(0xFFF59E0B)
                                        else Color(0xFFE11D48)
                                    } else bdrColor,
                                    shape = RoundedCornerShape(20.dp)
                                ),
                            colors = CardDefaults.cardColors(containerColor = if (isSelected) detailBg else cardBg),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Top Header Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "SEGMENT:",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = subtextColor
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = constituency.name,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = textColor
                                        )
                                    }

                                    // Friction / Alert Badge
                                    if (supportRateValue < 50) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFE11D48))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "1 CRITICAL FRICTION",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Progress Support Rate Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "VOTER SUPPORT RATE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = subtextColor
                                    )
                                    Text(
                                        text = "${supportRateValue}%",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (supportRateValue >= 55) {
                                            if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2)
                                        } else if (supportRateValue >= 50) {
                                            Color(0xFFF59E0B)
                                        } else {
                                            Color(0xFFE11D48)
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Smooth rounded horizontal Progress bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(supportRateValue / 100f)
                                            .clip(CircleShape)
                                            .background(
                                                if (supportRateValue >= 55) {
                                                    Color(0xFF06B6D4) // Cyan
                                                } else if (supportRateValue >= 50) {
                                                    Color(0xFFF59E0B) // Amber
                                                } else {
                                                    Color(0xFFE11D48) // Rose Red
                                                }
                                            )
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Bottom Details Status & Topic Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Status Segment badge
                                    if (supportRateValue >= 55) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isDarkMode) Color(0xFF0E7490).copy(alpha = 0.2f) else Color(0xFFECFEFF))
                                                .border(1.dp, if (isDarkMode) Color(0xFF06B6D4).copy(alpha = 0.4f) else Color(0xFFCFFAFE), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "STRONG SUPPORT",
                                                color = if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    } else if (supportRateValue >= 50) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isDarkMode) Color(0xFF78350F).copy(alpha = 0.2f) else Color(0xFFFEF3C7))
                                                .border(1.dp, if (isDarkMode) Color(0xFFD97706).copy(alpha = 0.4f) else Color(0xFFFDE68A), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "NEUTRAL / MARGINAL SEGMENT",
                                                color = if (isDarkMode) Color(0xFFF59E0B) else Color(0xFFB45309),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isDarkMode) Color(0xFF4C0519).copy(alpha = 0.2f) else Color(0xFFFFF1F2))
                                                .border(1.dp, if (isDarkMode) Color(0xFFE11D48).copy(alpha = 0.4f) else Color(0xFFFECDD3), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "HIGH FRICTION / ATTENTION REQUIRED",
                                                color = if (isDarkMode) Color(0xFFFDA4AF) else Color(0xFFE11D48),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    // Primary issues indicator column
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "PRIMARY ISSUES",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = subtextColor
                                        )
                                        Text(
                                            text = primaryIssueValue,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = textColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Divider(color = bdrColor)

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom sync line inside constituency grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TOTAL CALIBRATED CONSTITUENCIES: ${constituencies.size}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = subtextColor
                    )
                    Text(
                        text = "DENSITY SYNC COMPLETE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDarkMode) Color(0xFF38BDF8) else Color(0xFF0284C7)
                    )
                }
            }
        }

        // 4. Region Spotlight Briefing Panel (Image 4 representation)
        val selectedItem = remember(selectedConstituencyName) {
            constituencies.firstOrNull { it.name == selectedConstituencyName } ?: constituencies.first()
        }

        // Calculate selected item reactive variables
        val localSelFeeds = feeds.filter { it.rawText.contains(selectedItem.name, ignoreCase = true) }
        val selSupport = if (localSelFeeds.isNotEmpty()) {
            val pos = localSelFeeds.count { it.sentiment.equals("Positive", ignoreCase = true) }
            val neg = localSelFeeds.count { it.sentiment.equals("Negative", ignoreCase = true) }
            val ratio = (pos - neg).toFloat() / localSelFeeds.size.toFloat()
            (selectedItem.baseSupportRate + sentimentImpact + (ratio * 15).toInt()).coerceIn(15, 98)
        } else {
            (selectedItem.baseSupportRate + sentimentImpact).coerceIn(15, 98)
        }

        val selIssue = if (localSelFeeds.isNotEmpty()) {
            localSelFeeds.groupBy { it.category }.maxByOrNull { it.value.size }?.key ?: selectedItem.baseIssue
        } else {
            selectedItem.baseIssue
        }

        val selAlerts = if (selSupport < 50) 1 else 0

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("region_spotlight_briefing_card"),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, bdrColor)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header of spotlight
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Briefing sparkling dynamic context icon",
                        tint = if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "REGION SPOTLIGHT BRIEFING",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = bdrColor)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "TARGET CONSTITUENCY",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = subtextColor
                )

                Text(
                    text = selectedItem.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = textColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "CENSUS GRID DENSITY SCORE: ${selectedItem.densityScore}/100",
                    fontSize = 11.sp,
                    color = if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2),
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Support & Alerts small grid row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Support KPI Box
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = detailBg),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, bdrColor)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "SUPPORT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = subtextColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${selSupport}%",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = if (selSupport >= 55) {
                                    if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0D9488)
                                } else if (selSupport >= 50) {
                                    Color(0xFFF59E0B)
                                } else {
                                    Color(0xFFE11D48)
                                }
                            )
                        }
                    }

                    // Alerts KPI Box
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = detailBg),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, bdrColor)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "ALERTS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = subtextColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$selAlerts",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = if (selAlerts > 0) Color(0xFFE11D48) else {
                                    if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0D9488)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Active Directives Section Container
                val directiveBg = if (selSupport < 50) {
                    if (isDarkMode) Color(0xFF4C0519).copy(alpha = 0.3f) else Color(0xFFFFF1F2)
                } else {
                    if (isDarkMode) Color(0xFF0E7490).copy(alpha = 0.1f) else Color(0xFFECFEFF)
                }

                val directiveBorderColor = if (selSupport < 50) {
                    if (isDarkMode) Color(0xFF9F1239) else Color(0xFFFDA4AF)
                } else {
                    if (isDarkMode) Color(0xFF0E7490) else Color(0xFFCFFAFE)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(directiveBg)
                        .border(1.dp, directiveBorderColor, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ACTIVE DIRECTIVES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selSupport < 50) Color(0xFFE11D48) else {
                                if (isDarkMode) Color(0xFF22D3EE) else Color(0xFF0891B2)
                            },
                            letterSpacing = 0.5.sp
                        )

                        Text(
                            text = if (selSupport >= 55) {
                                "Sustained voter support at ${selSupport}% enables the team to deploy secondary resources to marginal adjacent sectors."
                            } else if (selSupport >= 50) {
                                "Voter support at ${selSupport}% is extremely marginal. Focus efforts on key local ${selIssue} concerns to solidify this critical swing sector."
                            } else {
                                "Critical voter friction highlighted. Support rate has dipped to ${selSupport}%. Deploy active field team members and organize immediate townhall forums centered on ${selIssue}."
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textColor,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Footnote encryption watermark text
                Text(
                    text = "* SECURE DISTRICT FEED ENCRYPTED SYNCED",
                    fontSize = 9.sp,
                    color = subtextColor,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ==========================================
// SCREEN 4: CRISIS CONTROL TAB SCREEN (POLISHED EXTRA)
// ==========================================

@Composable
fun CrisisControlTabScreen(viewModel: CampaignViewModel, isDarkMode: Boolean) {
    val feeds by viewModel.allFeeds.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val filteredFeeds = remember(feeds, settings.dateRangeText) {
        val now = System.currentTimeMillis()
        val maxAgeMs = when (settings.dateRangeText) {
            "Last 24 Hours" -> 24 * 3600 * 1000L
            "Last 7 Days" -> 7 * 24 * 3600 * 1000L
            "Last 30 Days" -> 30 * 24 * 3600 * 1000L
            else -> Long.MAX_VALUE
        }
        feeds.filter { now - it.timestamp <= maxAgeMs }
    }

    val totalFeeds = filteredFeeds.size
    val negativeFeeds = filteredFeeds.filter { it.sentiment.equals("negative", ignoreCase = true) }
    val alertsCount = negativeFeeds.size

    val riskPercent = remember(totalFeeds, alertsCount) {
        if (totalFeeds == 0) 0f
        else (alertsCount.toFloat() / totalFeeds.toFloat())
    }

    val cardBg = if (isDarkMode) Color(0xFF1E293B) else Color.White
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val bdrColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)
    val gaugeBg = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF1F5F9)

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Crisis Risk dial
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, bdrColor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Voter Core Dissatisfaction Gauge",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Text(
                        text = "Quantified operational risk index based in negative comments",
                        fontSize = 11.sp,
                        color = subtextColor
                    )
                }

                // Dial gauge drawn manually
                Box(
                    modifier = Modifier.size(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 20f

                        // Draw background track arc
                        drawArc(
                            color = gaugeBg,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )

                        // Draw active threat arc matching fraction
                        val targetSweep = 180f * riskPercent
                        drawArc(
                            color = when {
                                riskPercent > 0.5f -> Color(0xFFEF4444)
                                riskPercent > 0.25f -> Color(0xFFF59E0B)
                                else -> Color(0xFF10B981)
                            },
                            startAngle = 180f,
                            sweepAngle = targetSweep,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.offset(y = 10.dp)
                    ) {
                        Text(
                            text = "RISK INDEX",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = subtextColor
                        )
                        Text(
                            text = "${"%.1f".format(riskPercent * 100f)}%",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when {
                                riskPercent > 0.5f -> Color(0xFFEF4444)
                                riskPercent > 0.25f -> Color(0xFFF59E0B)
                                else -> Color(0xFF10B981)
                            }
                        )
                    }
                }

                // Diagnostic threat appraisal text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val appraisal = when {
                        riskPercent > 0.5f -> ThreatAppraisal("CRITICAL THREAT ZONE", "High friction detected. Counteractive regional steps are mandatory.", Color(0xFFEF4444))
                        riskPercent > 0.25f -> ThreatAppraisal("MODERATE RISK STANCE", "Moderate voter friction observed. Address infrastructure and taxation feedback.", Color(0xFFF59E0B))
                        else -> ThreatAppraisal("SECURE STANCE", "System operations stable. Maintain current programmatic campaign updates.", Color(0xFF10B981))
                    }

                    Text(
                        text = appraisal.title,
                        color = appraisal.color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = appraisal.comment,
                        color = subtextColor,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 14.sp)
                    )
                }
            }
        }

        // Active critical threat listings
        Card(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, bdrColor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                Text(
                    text = "High Dissatisfaction Tactical Stream",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = "Direct negative concerns crawled by voter engagement nodes",
                    fontSize = 11.sp,
                    color = subtextColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (negativeFeeds.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.HealthAndSafety,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Zero Active Friction Alarms",
                                color = textColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "No dissatisfaction spikes detected in sample queue.",
                                color = subtextColor,
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(negativeFeeds) { feed ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF7F1D1D).copy(alpha = 0.15f))
                                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Dissatisfaction spike",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${feed.source} | ${feed.category}",
                                            color = textColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = "CRITICAL RISK",
                                            color = Color(0xFFEF4444),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = feed.rawText,
                                        color = if (isDarkMode) Color(0xFFFECACA) else Color(0xFF991B1B),
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ThreatAppraisal(
    val title: String,
    val comment: String,
    val color: Color
)

// ==========================================
// SCREEN 5: SIMULATE INGESTION TAB (SETTINGS & INTERACTIVE FORM)
// ==========================================

@Composable
fun SimulationFormScreen(viewModel: CampaignViewModel, isDarkMode: Boolean) {
    val simulatedInput by viewModel.simulatedInputText.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessingFile.collectAsStateWithLifecycle()
    val webhookLog by viewModel.webhookLog.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val cardBg = if (isDarkMode) Color(0xFF1E293B) else Color.White
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subtextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val bdrColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)
    val consoleBg = if (isDarkMode) Color(0xFF0B0F19) else Color(0xFFF1F5F9)

    // Webhook log update triggers a toast for visibility
    LaunchedEffect(webhookLog) {
        if (webhookLog != null) {
            Toast.makeText(context, webhookLog, Toast.LENGTH_SHORT).show()
        }
    }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Side Card
        Card(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, bdrColor),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = "Simulate Voter Ingestion Pipeline",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Text(
                            text = "Paste lists of social raw items or field reports below to analyse sentiment vectors.",
                            fontSize = 11.sp,
                            color = subtextColor
                        )
                    }
                }

                item {
                    Divider(color = bdrColor)
                }

                // Ingestion Input Form
                item {
                        OutlinedTextField(
                            value = simulatedInput,
                            onValueChange = { viewModel.setSimulatedInputText(it) },
                            placeholder = {
                                Text(
                                    text = "Paste raw text feed comments here (each separate comment on its own line)...",
                                    color = subtextColor,
                                    fontSize = 12.sp
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor,
                                focusedBorderColor = Color(0xFF3B82F6),
                                unfocusedBorderColor = bdrColor,
                                focusedContainerColor = consoleBg,
                                unfocusedContainerColor = consoleBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .testTag("analyzer_text_input"),
                            shape = RoundedCornerShape(16.dp)
                        )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Quick Load Sample Button
                        Button(
                            onClick = {
                                viewModel.setSimulatedInputText(
                                    """
                                    Tweet: High grocery costs under current system is a disaster for our town! Economy is broken.
                                    FB: Route 10 widening project is stellar, saves me so much detour hassle! Lovely job!
                                    Reddit: Crime rates have been slightly variable, keeping local guards active, safety needs care.
                                    Town Hall: The municipal elementary school has amazing new learning aids. Fully recommend support.
                                    Local Field: Pavements on downtown district are cracked and extremely unsafe. Infrastructure failure!
                                    """.trimIndent()
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0),
                                contentColor = textColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Load Sample Comments", fontSize = 11.sp)
                        }

                        // Run PIVEE Analysis Button
                        Button(
                            onClick = {
                                if (simulatedInput.isNotBlank()) {
                                    viewModel.performSimulatedAnalysis()
                                } else {
                                    Toast.makeText(context, "Please paste comments first!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3B82F6),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isProcessing,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("run_analysis_button")
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Analytics,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Run PIVEE Analysis", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Configuration Integration Settings Card
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, bdrColor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text(
                        text = "External Webhook Integration",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Text(
                        text = "Real-time outbound synchronizer specs",
                        fontSize = 11.sp,
                        color = subtextColor
                    )
                }

                Divider(color = bdrColor)

                // Toggle Label Webhook
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF1F5F9))
                        .border(1.dp, bdrColor, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Connect to external n8n webhook",
                            color = textColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Dispatch ingestion triggers directly to CRM flow",
                            color = subtextColor,
                            fontSize = 10.sp
                        )
                    }

                    Switch(
                        checked = settings.isWebhookEnabled,
                        onCheckedChange = { viewModel.updateWebhookEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF10B981),
                            checkedTrackColor = Color(0xFF10B981).copy(alpha = 0.4f),
                            uncheckedThumbColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569),
                            uncheckedTrackColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.testTag("webhook_switch_toggle")
                    )
                }

                // Webhook Input URL Field
                AnimatedVisibility(visible = settings.isWebhookEnabled) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Target Webhook URL Recipient",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = subtextColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = settings.webhookUrl,
                            onValueChange = { viewModel.updateWebhookUrl(it) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor,
                                focusedBorderColor = Color(0xFF10B981),
                                unfocusedBorderColor = bdrColor,
                                focusedContainerColor = consoleBg,
                                unfocusedContainerColor = consoleBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("webhook_url_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Divider(color = bdrColor)

                // Diagnostic execution log console
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "INTELLIGENCE CONSOLE LOGS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = subtextColor
                        )
                        if (webhookLog != null) {
                            Text(
                                text = "Clear Logs",
                                color = Color(0xFF3B82F6),
                                fontSize = 10.sp,
                                modifier = Modifier.clickable { viewModel.clearWebhookLog() }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(consoleBg)
                            .border(1.dp, bdrColor, RoundedCornerShape(16.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = webhookLog ?: "SYSTEM IS IDLE\nWaiting for analysis crawler input...",
                            color = if (webhookLog?.contains("Failed", ignoreCase = true) == true) Color(0xFFEF4444) else Color(0xFF10B981),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
