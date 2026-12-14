package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AgentStatus
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SectionPanelCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.NavSection
import com.example.ui.viewmodel.SportsOSViewModel

@Composable
fun CommandOverviewScreen(
    viewModel: SportsOSViewModel,
    modifier: Modifier = Modifier
) {
    val athletes by viewModel.athletes.collectAsStateWithLifecycle()
    val contracts by viewModel.contracts.collectAsStateWithLifecycle()
    val ndviGrid by viewModel.ndviGrid.collectAsStateWithLifecycle()
    val currency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val agentLogs by viewModel.agentLogs.collectAsStateWithLifecycle()
    val isOrchestrating by viewModel.isOrchestratingAll.collectAsStateWithLifecycle()
    val dualWan by viewModel.dualWanState.collectAsStateWithLifecycle()

    var showSkillMdDialog by remember { mutableStateOf(false) }

    val highRiskCount = athletes.count { it.injuryRiskPercent > 40 }
    val avgNdvi = if (ndviGrid.isNotEmpty()) ndviGrid.map { it.ndvi }.average() else 0.81
    val totalValuationEurM = contracts.sumOf { it.transferFeeMillionEur }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NexusBackground)
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 92.dp)
    ) {
        // Executive Command Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "COMMAND OVERVIEW",
                        fontFamily = InterFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "AMNTEK · PC Variety & Mobile Games · 6-Hub Telemetry",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = CyanAccent
                    )
                }

                OutlinedButton(
                    onClick = { showSkillMdDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("view_skill_md_button")
                ) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SKILL.md", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = NeonPurple, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Cross-Domain KPI Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatCard(
                        title = "Squad Readiness",
                        value = "${athletes.size - highRiskCount}/${athletes.size} OPT",
                        subtitle = "$highRiskCount ACWR Flagged",
                        icon = Icons.Default.MonitorHeart,
                        accentColor = if (highRiskCount > 0) AlertRose else PitchEmerald,
                        modifier = Modifier.weight(1f).clickable { viewModel.selectSection(NavSection.AI_LAB) }
                    )
                    KpiStatCard(
                        title = "Sentinel-2 NDVI",
                        value = String.format("%.3f", avgNdvi),
                        subtitle = "${ndviGrid.count { it.isIrrigating }} Quads Irrigating",
                        icon = Icons.Default.SatelliteAlt,
                        accentColor = PitchEmerald,
                        modifier = Modifier.weight(1f).clickable { viewModel.selectSection(NavSection.SATELLITE_OPS) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatCard(
                        title = "Transfer Book",
                        value = currency.formatMillions(totalValuationEurM),
                        subtitle = "FX Hedged · ${currency.code}",
                        icon = Icons.Default.AccountBalance,
                        accentColor = BrightGold,
                        modifier = Modifier.weight(1f).clickable { viewModel.selectSection(NavSection.BUSINESS_LINE) }
                    )
                    KpiStatCard(
                        title = "Edge & WAN",
                        value = if (dualWan.isFailoverActive) "18ms LEO" else "5ms FIB",
                        subtitle = "99.99% · 1.42M ev/s",
                        icon = Icons.Default.Dns,
                        accentColor = CyanAccent,
                        modifier = Modifier.weight(1f).clickable { viewModel.selectSection(NavSection.IT_INFRASTRUCTURE) }
                    )
                }
            }
        }

        // Autonomous Multi-Agent Orchestrator Panel
        item {
            SectionPanelCard(borderColor = NeonPurple.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.SmartToy, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                        Column {
                            Text(
                                text = "AUTONOMOUS AGENTIC AI ORCHESTRATOR",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "6 Specialized Agents · Live Tool Execution",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.orchestrateAllAgents() },
                        enabled = !isOrchestrating,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("orchestrate_all_agents_button")
                    ) {
                        if (isOrchestrating) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = NexusBackground, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Running", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(imageVector = Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Run All 6", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    agents.forEach { agent ->
                        Surface(
                            color = DarkGrayBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                when (agent.status) {
                                    AgentStatus.RUNNING -> CyanAccent
                                    AgentStatus.COMPLETED -> PitchEmerald.copy(alpha = 0.5f)
                                    AgentStatus.IDLE -> NexusBorder
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when (agent.status) {
                                                        AgentStatus.RUNNING -> CyanAccent
                                                        AgentStatus.COMPLETED -> PitchEmerald
                                                        AgentStatus.IDLE -> TextTertiary
                                                    }
                                                )
                                        )
                                        Text(
                                            text = agent.name,
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${agent.confidencePercent}%",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            color = CyanAccent
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${agent.primaryTool} · ${agent.domain}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = NeonPurple
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = agent.lastSummary,
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        lineHeight = 15.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                OutlinedButton(
                                    onClick = { viewModel.dispatchSingleAgent(agent.id) },
                                    enabled = agent.status != AgentStatus.RUNNING,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .testTag("dispatch_${agent.id}")
                                ) {
                                    Text(
                                        text = if (agent.status == AgentStatus.RUNNING) "..." else "Run",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = CyanAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Real-Time Agent Execution Trace Console
        item {
            SectionPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LIVE AGENT EXECUTION TRACE (THOUGHT → TOOL → OBS)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanAccent
                    )
                    Text(
                        text = "${agentLogs.size} events",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = TextTertiary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = DarkGrayBackground,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NexusBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        agentLogs.take(8).forEach { log ->
                            val phaseColor = when (log.phase) {
                                "THOUGHT" -> BrightGold
                                "TOOL_CALL" -> CyanAccent
                                else -> PitchEmerald
                            }
                            Column {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(log.timestampUtc, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
                                    Text("[${log.phase}]", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = phaseColor)
                                    Text(log.agentName, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextSecondary)
                                }
                                Text(log.message, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextPrimary, lineHeight = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSkillMdDialog) {
        val clipboard = LocalClipboardManager.current
        var selectedSkillId by remember { mutableStateOf(viewModel.skillDocuments.firstOrNull()?.id ?: "master") }
        val activeSkillDoc = viewModel.skillDocuments.firstOrNull { it.id == selectedSkillId }
            ?: viewModel.skillDocuments.firstOrNull()

        AlertDialog(
            onDismissRequest = { showSkillMdDialog = false },
            containerColor = NexusSurface,
            title = {
                Column {
                    Text(
                        text = "SKILL.md · Agentic Registry (${viewModel.skillDocuments.size} Specs)",
                        fontFamily = InterFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = activeSkillDoc?.assetPath ?: "SKILL.md",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = NeonPurple
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(viewModel.skillDocuments, key = { it.id }) { doc ->
                            val active = doc.id == selectedSkillId
                            Surface(
                                color = if (active) NeonPurple.copy(alpha = 0.2f) else DarkGrayBackground,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, if (active) NeonPurple else NexusBorder),
                                modifier = Modifier
                                    .clickable { selectedSkillId = doc.id }
                                    .testTag("skill_tab_${doc.id}")
                            ) {
                                Text(
                                    text = doc.title,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    color = if (active) NeonPurple else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        color = DarkGrayBackground,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, NexusBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        Text(
                            text = activeSkillDoc?.content ?: viewModel.skillMdSpec,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = TextPrimary,
                            lineHeight = 15.sp,
                            modifier = Modifier
                                .padding(10.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val contentToCopy = activeSkillDoc?.content ?: viewModel.skillMdSpec
                        clipboard.setText(AnnotatedString(contentToCopy))
                        viewModel.showToast("Copied ${activeSkillDoc?.assetPath ?: "SKILL.md"} to clipboard")
                    }
                ) {
                    Text("Copy", color = PitchEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSkillMdDialog = false }) {
                    Text("Close", color = CyanAccent)
                }
            }
        )
    }
}
