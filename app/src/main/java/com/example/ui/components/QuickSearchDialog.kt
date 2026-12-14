package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.NavSection

data class CommandPaletteEntry(
    val title: String,
    val category: String,
    val subtitle: String,
    val targetSection: NavSection,
    val copilotPrompt: String? = null
)

@Composable
fun QuickSearchDialog(
    onDismiss: () -> Unit,
    onSelectSection: (NavSection) -> Unit,
    onRunCopilot: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val entries = remember {
        listOf(
            CommandPaletteEntry("Command Overview & Agentic AI", "HUB", "6-Agent Orchestrator & SKILL.md", NavSection.COMMAND_OVERVIEW),
            CommandPaletteEntry("AI & Machine Learning Lab", "HUB", "Python/R Notebooks, ACWR, Monte Carlo Voronoi", NavSection.AI_LAB),
            CommandPaletteEntry("Satellite & Geospatial Ops", "HUB", "20-Quadrant Sentinel-2 NDVI, Doppler, GNSS", NavSection.SATELLITE_OPS),
            CommandPaletteEntry("International Business Line", "HUB", "Transfer Ledger, FX Hedge, Smart-Contract Escrow", NavSection.BUSINESS_LINE),
            CommandPaletteEntry("Marketing & SMV Intelligence", "HUB", "AI Fan LTV Clusters, Goal Trigger, 4K CV SMV", NavSection.MARKETING_DESK),
            CommandPaletteEntry("Comms, Community & PR Radar", "HUB", "7-Lang Bridge, E2EE Dossiers, Press Draft", NavSection.COMMUNITY_FEED),
            CommandPaletteEntry("Advanced IT & Edge Mesh", "HUB", "Stadium Edge <8ms, Starlink Failover, Kafka", NavSection.IT_INFRASTRUCTURE),
            CommandPaletteEntry("Audit ACWR injury spikes", "AI AGENT", "Dispatch Biometrics Injury Sentinel", NavSection.AI_LAB, "Audit ACWR injury spikes"),
            CommandPaletteEntry("Run NDVI irrigation check", "AI AGENT", "Dispatch Sentinel-2 Turf Agronomist", NavSection.SATELLITE_OPS, "Run NDVI irrigation check"),
            CommandPaletteEntry("Simulate €15M transfer amortization", "AI AGENT", "Dispatch Transfer & Escrow Oracle", NavSection.BUSINESS_LINE, "Simulate €15M transfer amortization")
        )
    }

    val filtered = remember(query) {
        if (query.isBlank()) entries
        else entries.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = CyanAccent)
                Text("Quick Command Palette (⌘K)", fontFamily = InterFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Jump to hub, metric, or AI agent...", fontSize = 12.sp, color = TextTertiary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("quick_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = NexusBorderBright,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                LazyColumn(
                    modifier = Modifier.heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered) { item ->
                        Surface(
                            color = DarkGrayBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NexusBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSection(item.targetSection)
                                    if (item.copilotPrompt != null) {
                                        onRunCopilot(item.copilotPrompt)
                                    }
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, fontFamily = InterFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Text(item.subtitle, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                                }
                                Text(
                                    text = item.category,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.category == "AI AGENT") NeonPurple else CyanAccent
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}
