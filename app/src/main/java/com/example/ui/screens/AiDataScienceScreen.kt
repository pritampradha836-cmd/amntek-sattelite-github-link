package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.local.entities.AthleteEntity
import com.example.data.local.entities.SimulationEntity
import com.example.data.model.FeatureEngineeringFormula
import com.example.data.model.NotebookCell
import com.example.data.model.TacticalSandboxParams
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.SportsOSViewModel

@Composable
fun AiDataScienceScreen(
    viewModel: SportsOSViewModel,
    modifier: Modifier = Modifier
) {
    val athletes by viewModel.athletes.collectAsStateWithLifecycle()
    val simulations by viewModel.simulations.collectAsStateWithLifecycle()
    val notebookCells by viewModel.notebookCells.collectAsStateWithLifecycle()
    val executingCellId by viewModel.isExecutingNotebook.collectAsStateWithLifecycle()
    val tacticalParams by viewModel.tacticalParams.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NexusBackground)
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI & MACHINE LEARNING LAB",
                    fontFamily = InterFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Text(
                    text = "Notebooks · ACWR Biometrics · 10K Voronoi Sandbox",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = CyanAccent
                )
            }

            Button(
                onClick = { viewModel.openCopilotWithPrompt("Audit ACWR injury spikes", "Biometrics Injury Sentinel") },
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("ai_sports_copilot_button")
            ) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("AI Audit", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiStatCard(
                title = "XGBoost Model",
                value = "0.914 AUC",
                subtitle = "142ms Kernel Avg",
                icon = Icons.Default.Analytics,
                accentColor = CyanAccent,
                modifier = Modifier.weight(1f)
            )
            KpiStatCard(
                title = "Injury Alerts",
                value = "${athletes.count { it.injuryRiskPercent > 40 }} Flagged",
                subtitle = "ACWR > 1.45 Watch",
                icon = Icons.Default.Warning,
                accentColor = AlertRose,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        ScrollableTabRow(
            selectedTabIndex = activeSubTab,
            containerColor = NexusBackground,
            contentColor = CyanAccent,
            edgePadding = 0.dp,
            divider = { HorizontalDivider(color = NexusBorder) }
        ) {
            val tabs = listOf("Notebooks", "Injury Engine", "Tactical Sandbox", "Feature Library")
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = activeSubTab == idx,
                    onClick = { activeSubTab = idx },
                    modifier = Modifier.testTag("ai_lab_tab_$idx"),
                    text = {
                        Text(
                            text = label,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (activeSubTab == idx) FontWeight.Bold else FontWeight.Medium,
                            color = if (activeSubTab == idx) CyanAccent else TextSecondary
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (activeSubTab) {
            0 -> NotebooksSplitTab(
                cells = notebookCells,
                executingCellId = executingCellId,
                onRunCell = { viewModel.runNotebookCell(it) }
            )
            1 -> PredictiveInjuryTab(
                athletes = athletes,
                onTriggerCryo = { viewModel.triggerCryoRecovery(it) }
            )
            2 -> TacticalSandboxTab(
                params = tacticalParams,
                simulations = simulations,
                onUpdateParams = { ppda, line, tilt -> viewModel.updateTacticalParams(ppda, line, tilt) },
                onSaveRun = { viewModel.saveCurrentTacticalSimulation() }
            )
            3 -> FeatureLibraryTab(
                formulas = viewModel.featureFormulas,
                onCopied = { name -> viewModel.showToast("Copied Python snippet for $name") }
            )
        }
    }
}

@Composable
private fun NotebooksSplitTab(
    cells: List<NotebookCell>,
    executingCellId: String?,
    onRunCell: (String) -> Unit
) {
    var selectedLang by remember { mutableStateOf("Python 3.12") }
    val filtered = remember(cells, selectedLang) {
        cells.filter { it.language == selectedLang }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 92.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Python 3.12", "R 4.4").forEach { lang ->
                    val active = selectedLang == lang
                    Surface(
                        color = if (active) CyanAccent.copy(alpha = 0.16f) else NexusSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (active) CyanAccent else NexusBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedLang = lang }
                            .testTag("notebook_lang_${lang.take(1).lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = null,
                                tint = if (active) CyanAccent else TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = lang,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) CyanAccent else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { cell ->
            NotebookCellCard(
                cell = cell,
                isExecuting = executingCellId == cell.id,
                onRunClicked = { onRunCell(cell.id) }
            )
        }
    }
}

@Composable
private fun PredictiveInjuryTab(
    athletes: List<AthleteEntity>,
    onTriggerCryo: (AthleteEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 92.dp)
    ) {
        item {
            Text(
                text = "SQUAD READINESS · WEARABLE ACWR & HRV RMSSD",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        }

        items(athletes, key = { it.id }) { athlete ->
            SectionPanelCard(
                borderColor = if (athlete.injuryRiskPercent > 40) AlertRose.copy(alpha = 0.55f) else NexusBorder,
                modifier = Modifier.testTag("athlete_card_${athlete.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = athlete.name,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${athlete.position} · Rest ${athlete.recommendedRestHours}h",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                    RiskBadge(riskCategory = athlete.riskCategory, percent = athlete.injuryRiskPercent)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MonoMetricCell("ACWR", String.format("%.2f", athlete.acwr), if (athlete.acwr > 1.45f) AlertRose else PitchEmerald)
                    MonoMetricCell("HRV RMSSD", "${athlete.recoveryHrv} ms", if (athlete.recoveryHrv < 60) BrightGold else CyanAccent)
                    MonoMetricCell("SOFT-TISSUE", "${athlete.injuryRiskPercent}%", if (athlete.injuryRiskPercent > 40) AlertRose else TextPrimary)
                    MonoMetricCell("PEAK SPD", "${athlete.speedMaxKmh} km/h", ElectricBlue)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onTriggerCryo(athlete) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (athlete.injuryRiskPercent > 35) CyanAccent else NexusSurfaceVariant,
                        contentColor = if (athlete.injuryRiskPercent > 35) NexusBackground else TextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 42.dp)
                        .testTag("cryo_button_${athlete.id}")
                ) {
                    Icon(imageVector = Icons.Default.AcUnit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Trigger Cryotherapy Protocol (-110°C)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticalSandboxTab(
    params: TacticalSandboxParams,
    simulations: List<SimulationEntity>,
    onUpdateParams: (ppda: Float?, line: Float?, tilt: Float?) -> Unit,
    onSaveRun: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 92.dp)
    ) {
        item {
            VoronoiTacticalPitchCanvas(params = params)
        }

        item {
            SectionPanelCard(borderColor = CyanAccent.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MONTE CARLO SIMULATOR (10,000 RUNS)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanAccent
                    )
                    Text(
                        text = "xG DIFF ${String.format("%+.2f", params.expectedGoalsFor - params.expectedGoalsAgainst)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PitchEmerald
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Win / Draw / Loss probability bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                ) {
                    Box(modifier = Modifier.weight(params.winProbability).fillMaxHeight().background(PitchEmerald))
                    Box(modifier = Modifier.weight(params.drawProbability).fillMaxHeight().background(BrightGold))
                    Box(modifier = Modifier.weight(params.lossProbability).fillMaxHeight().background(AlertRose))
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("WIN ${(params.winProbability * 100).toInt()}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = PitchEmerald, fontWeight = FontWeight.Bold)
                    Text("DRAW ${(params.drawProbability * 100).toInt()}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = BrightGold)
                    Text("LOSS ${(params.lossProbability * 100).toInt()}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = AlertRose)
                    Text("xG ${String.format("%.2f", params.expectedGoalsFor)}-${String.format("%.2f", params.expectedGoalsAgainst)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = CyanAccent, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = NexusBorder)
                Spacer(modifier = Modifier.height(10.dp))

                // Pressing Intensity (PPDA) Slider
                SliderControlRow(
                    label = "Pressing Intensity (PPDA)",
                    valueDisplay = String.format("%.1f", params.ppda),
                    value = params.ppda,
                    range = 4.5f..14.0f,
                    accent = CyanAccent,
                    onChange = { onUpdateParams(it, null, null) }
                )

                // Defensive Line Height Slider
                SliderControlRow(
                    label = "Defensive Line Height",
                    valueDisplay = "${params.defensiveLineMeters.toInt()} m",
                    value = params.defensiveLineMeters,
                    range = 25f..58f,
                    accent = BrightGold,
                    onChange = { onUpdateParams(null, it, null) }
                )

                // Possession Tilt Slider
                SliderControlRow(
                    label = "Possession Field Tilt",
                    valueDisplay = "${params.possessionTilt.toInt()}%",
                    value = params.possessionTilt,
                    range = 35f..78f,
                    accent = PitchEmerald,
                    onChange = { onUpdateParams(null, null, it) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onSaveRun,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("save_monte_carlo_button")
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Commit 10,000-Run Simulation to Lakehouse", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text(
                text = "SAVED TACTICAL SIMULATIONS",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        }

        items(simulations, key = { it.id }) { sim ->
            SectionPanelCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(sim.title, fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("xG ${sim.expectedGoalsFor}-${sim.expectedGoalsAgainst}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = CyanAccent, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(sim.tacticalSummary, fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun SliderControlRow(
    label: String,
    valueDisplay: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: androidx.compose.ui.graphics.Color,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
            Text(valueDisplay, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = NexusBorder
            )
        )
    }
}

@Composable
private fun FeatureLibraryTab(
    formulas: List<FeatureEngineeringFormula>,
    onCopied: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(formulas, searchQuery) {
        if (searchQuery.isBlank()) formulas
        else formulas.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.explanation.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 92.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search xG, ACWR, Field Tilt %, Packing Rate...", fontSize = 12.sp, color = TextTertiary) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = NexusBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = NexusSurface,
                    unfocusedContainerColor = NexusSurface
                ),
                modifier = Modifier.fillMaxWidth().testTag("feature_library_search")
            )
        }

        items(filtered) { feat ->
            SectionPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(feat.name, fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(feat.sampleValue, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    color = DarkGrayBackground,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feat.formulaLatex,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = BrightGold,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(feat.explanation, fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary, lineHeight = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = DarkGrayBackground,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NexusBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = feat.pythonSnippet,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(feat.pythonSnippet))
                                onCopied(feat.name)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy Python Snippet", tint = CyanAccent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonoMetricCell(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
