package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CurrencyOption
import com.example.ui.components.AiCopilotSheet
import com.example.ui.components.QuickSearchDialog
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.NavSection
import com.example.ui.viewmodel.SportsOSViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SportsOSViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

private data class HubNavItem(
    val section: NavSection,
    val icon: ImageVector,
    val label: String
)

@Composable
fun MainAppScreen(viewModel: SportsOSViewModel) {
    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    val copilotState by viewModel.copilotState.collectAsStateWithLifecycle()
    val selectedCurrency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
    val isMatchdayLive by viewModel.isMatchdayLive.collectAsStateWithLifecycle()
    val utcClock by viewModel.utcClock.collectAsStateWithLifecycle()
    val toastBanner by viewModel.toastBanner.collectAsStateWithLifecycle()
    val isQuickSearchOpen by viewModel.isQuickSearchOpen.collectAsStateWithLifecycle()

    var isRailExpanded by remember { mutableStateOf(false) }

    val navItems = remember {
        listOf(
            HubNavItem(NavSection.COMMAND_OVERVIEW, Icons.Default.Dashboard, "Command"),
            HubNavItem(NavSection.AI_LAB, Icons.Default.Psychology, "AI Lab"),
            HubNavItem(NavSection.SATELLITE_OPS, Icons.Default.SatelliteAlt, "Satellite"),
            HubNavItem(NavSection.BUSINESS_LINE, Icons.Default.AccountBalance, "Business"),
            HubNavItem(NavSection.MARKETING_DESK, Icons.Default.Campaign, "Marketing"),
            HubNavItem(NavSection.COMMUNITY_FEED, Icons.Default.Forum, "Comms"),
            HubNavItem(NavSection.IT_INFRASTRUCTURE, Icons.Default.Dns, "IT Mesh")
        )
    }

    BackHandler(enabled = currentSection != NavSection.COMMAND_OVERVIEW) {
        viewModel.selectSection(NavSection.COMMAND_OVERVIEW)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBackground)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = NexusBackground,
            topBar = {
                GlobalTelemetryHeader(
                    utcClock = utcClock,
                    isMatchdayLive = isMatchdayLive,
                    selectedCurrency = selectedCurrency,
                    onToggleMatchday = { viewModel.toggleMatchdayStatus() },
                    onSelectCurrency = { viewModel.cycleCurrency(it) },
                    onOpenSearch = { viewModel.setQuickSearchOpen(true) },
                    onToggleRail = { isRailExpanded = !isRailExpanded },
                    showRailToggle = true
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    Surface(
                        color = NexusSurface,
                        border = BorderStroke(1.dp, NexusBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(navItems) { item ->
                                val selected = currentSection == item.section
                                Column(
                                    modifier = Modifier
                                        .widthIn(min = 60.dp)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) CyanAccent.copy(alpha = 0.16f) else NexusSurface)
                                        .clickable { viewModel.selectSection(item.section) }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                        .testTag("nav_item_${item.label.lowercase().replace(" ", "_")}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = if (selected) CyanAccent else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.label,
                                        fontFamily = InterFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) CyanAccent else TextTertiary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.openCopilotWithPrompt() },
                    containerColor = CyanAccent,
                    contentColor = NexusBackground,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("floating_ai_action_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Open Nexus AI Sports Copilot",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Collapsible Left Navigation Rail (always visible on wide screens, toggleable on phones)
                if (isWideScreen || isRailExpanded) {
                    CollapsibleNavigationRail(
                        items = navItems,
                        currentSection = currentSection,
                        expanded = isRailExpanded,
                        onSelect = {
                            viewModel.selectSection(it)
                            if (!isWideScreen) isRailExpanded = false
                        }
                    )
                }

                // Active Workspace Canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (currentSection) {
                        NavSection.COMMAND_OVERVIEW -> CommandOverviewScreen(viewModel = viewModel)
                        NavSection.AI_LAB -> AiDataScienceScreen(viewModel = viewModel)
                        NavSection.SATELLITE_OPS -> SatelliteOpsScreen(viewModel = viewModel)
                        NavSection.BUSINESS_LINE -> BusinessHubScreen(viewModel = viewModel)
                        NavSection.MARKETING_DESK -> MarketingDeskScreen(viewModel = viewModel)
                        NavSection.COMMUNITY_FEED -> CommunityNetworkScreen(viewModel = viewModel)
                        NavSection.IT_INFRASTRUCTURE -> ItInfrastructureScreen(viewModel = viewModel)
                    }

                    // Live Intervention / Telemetry Toast Banner
                    androidx.compose.animation.AnimatedVisibility(
                        visible = toastBanner != null,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            color = NexusSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyanAccent),
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(PitchEmerald))
                                Text(
                                    text = toastBanner.orEmpty(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (copilotState.isOpen) {
        AiCopilotSheet(
            state = copilotState,
            onClose = { viewModel.closeCopilot() },
            onQueryChange = { viewModel.updateCopilotQuery(it) },
            onSubmitQuery = { viewModel.executeCopilotQuery(it) },
            onOrchestrateAll = { viewModel.orchestrateAllAgents() }
        )
    }

    if (isQuickSearchOpen) {
        QuickSearchDialog(
            onDismiss = { viewModel.setQuickSearchOpen(false) },
            onSelectSection = { viewModel.selectSection(it) },
            onRunCopilot = { prompt -> viewModel.openCopilotWithPrompt(prompt) }
        )
    }
}

@Composable
private fun GlobalTelemetryHeader(
    utcClock: String,
    isMatchdayLive: Boolean,
    selectedCurrency: CurrencyOption,
    onToggleMatchday: () -> Unit,
    onSelectCurrency: (CurrencyOption) -> Unit,
    onOpenSearch: () -> Unit,
    onToggleRail: () -> Unit,
    showRailToggle: Boolean
) {
    var currencyMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = NexusSurface,
        border = BorderStroke(1.dp, NexusBorder),
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            // Top Row: Brand + Quick Search (Cmd+K) + Currency Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (showRailToggle) {
                        IconButton(
                            onClick = onToggleRail,
                            modifier = Modifier.size(36.dp).testTag("toggle_nav_rail_button")
                        ) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = "Toggle Navigation Rail", tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyanAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.SportsScore, contentDescription = null, tint = NexusBackground, modifier = Modifier.size(16.dp))
                    }
                    Column {
                        Text(
                            text = "NEXUS SPORTS OS",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "AMNTEK · PC Variety & Mobile Games",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = CyanAccent
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Quick Search (Cmd+K)
                    Surface(
                        color = DarkGrayBackground,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NexusBorderBright),
                        modifier = Modifier
                            .clickable { onOpenSearch() }
                            .testTag("quick_search_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Quick Search", tint = TextSecondary, modifier = Modifier.size(13.dp))
                            Text("⌘K", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Currency Switcher (EUR / GBP / USD / SAR)
                    Box {
                        Surface(
                            color = DarkGrayBackground,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .clickable { currencyMenuExpanded = true }
                                .testTag("currency_switcher_button")
                        ) {
                            Text(
                                text = "${selectedCurrency.symbol} ${selectedCurrency.code}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = currencyMenuExpanded,
                            onDismissRequest = { currencyMenuExpanded = false },
                            containerColor = NexusSurfaceElevated
                        ) {
                            CurrencyOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${option.symbol} ${option.code} (×${String.format("%.3f", option.rateFromEur)})",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            color = if (option == selectedCurrency) CyanAccent else TextPrimary
                                        )
                                    },
                                    onClick = {
                                        onSelectCurrency(option)
                                        currencyMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom Global Telemetry Ticker Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isMatchdayLive) PitchEmerald.copy(alpha = 0.14f) else BrightGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, if (isMatchdayLive) PitchEmerald.copy(alpha = 0.45f) else BrightGold.copy(alpha = 0.45f)),
                    modifier = Modifier.clickable { onToggleMatchday() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(if (isMatchdayLive) PitchEmerald else BrightGold))
                        Text(
                            text = if (isMatchdayLive) "MATCHDAY LIVE" else "TRAINING OPS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isMatchdayLive) PitchEmerald else BrightGold
                        )
                    }
                }

                Text(
                    text = "41.3809°N 2.1228°E",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = TextSecondary
                )

                Text(
                    text = utcClock,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                )

                Text(
                    text = "99.99% UP",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = PitchEmerald
                )
            }
        }
    }
}

@Composable
private fun CollapsibleNavigationRail(
    items: List<HubNavItem>,
    currentSection: NavSection,
    expanded: Boolean,
    onSelect: (NavSection) -> Unit
) {
    Surface(
        color = NexusSurface,
        border = BorderStroke(1.dp, NexusBorder),
        modifier = Modifier
            .fillMaxHeight()
            .width(if (expanded) 168.dp else 68.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { item ->
                val selected = currentSection == item.section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CyanAccent.copy(alpha = 0.16f) else NexusSurface)
                        .clickable { onSelect(item.section) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) CyanAccent else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    if (expanded) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = item.section.title,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) CyanAccent else TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
