package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.SportsOSViewModel

@Composable
fun SatelliteOpsScreen(
    viewModel: SportsOSViewModel,
    modifier: Modifier = Modifier
) {
    val venues by viewModel.venues.collectAsStateWithLifecycle()
    val ndviGrid by viewModel.ndviGrid.collectAsStateWithLifecycle()
    val selectedNdviId by viewModel.selectedNdviId.collectAsStateWithLifecycle()

    var selectedPlayerFilter by remember { mutableStateOf("All Squad") }
    val allGnssPoints = viewModel.gnssSprintPoints
    val filteredGnss = remember(selectedPlayerFilter) {
        if (selectedPlayerFilter == "All Squad") allGnssPoints
        else allGnssPoints.filter { it.playerName.contains(selectedPlayerFilter, ignoreCase = true) }
    }

    val selectedQuadrant = ndviGrid.firstOrNull { it.id == selectedNdviId } ?: ndviGrid.firstOrNull()
    val meanNdvi = if (ndviGrid.isNotEmpty()) ndviGrid.map { it.ndvi }.average() else 0.81

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NexusBackground)
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 92.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SATELLITE & GEOSPATIAL OPS",
                        fontFamily = InterFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "Sentinel-2 NDVI · Doppler WBGT · Galileo E5b GNSS",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = CyanAccent
                    )
                }

                Surface(
                    color = PitchEmerald.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(PitchEmerald))
                        Text("SENTINEL-2 PASS", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                    }
                }
            }
        }

        // KPI Strip
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    title = "Pitch NDVI Mean",
                    value = String.format("%.3f", meanNdvi),
                    subtitle = "${ndviGrid.count { it.isIrrigating }} Active Sprinklers",
                    icon = Icons.Default.Grass,
                    accentColor = PitchEmerald,
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    title = "GNSS RTK Lock",
                    value = "7.4 cm",
                    subtitle = "31 Sats · E5b + L5",
                    icon = Icons.Default.SatelliteAlt,
                    accentColor = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 1. Sentinel-2 20-Quadrant NDVI Pitch Grid + Inspector
        item {
            SectionPanelCard(borderColor = PitchEmerald.copy(alpha = 0.4f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("SENTINEL-2 MULTISPECTRAL TURF (20 QUADRANTS)", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                    Text("0.72–0.89 NDVI", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextTertiary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap any quadrant (Q1–Q20) to inspect chlorophyll vigor, root moisture %, and toggle sub-surface precision irrigation.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                TurfNdviCanvas(
                    points = ndviGrid,
                    selectedId = selectedNdviId,
                    onPointSelected = { viewModel.selectNdviQuadrant(it.id) }
                )

                if (selectedQuadrant != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = DarkGrayBackground,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (selectedQuadrant.isIrrigating) CyanAccent else NexusBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedQuadrant.zone,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (selectedQuadrant.isIrrigating) "IRRIGATING" else if (selectedQuadrant.ndvi < 0.75f) "STRESS ALERT" else "OPTIMAL",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        selectedQuadrant.isIrrigating -> CyanAccent
                                        selectedQuadrant.ndvi < 0.75f -> AlertRose
                                        else -> PitchEmerald
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                QuadStat("NDVI VIGOR", String.format("%.3f", selectedQuadrant.ndvi), if (selectedQuadrant.ndvi < 0.75f) AlertRose else PitchEmerald)
                                QuadStat("MOISTURE", "${String.format("%.1f", selectedQuadrant.moisture)}%", CyanAccent)
                                QuadStat("COMPACTION", "${selectedQuadrant.compactionKpa.toInt()} kPa", BrightGold)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sub-Surface Precision Irrigation", fontFamily = InterFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Text("Boosts root moisture +6.8% & vigor", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                                }
                                Switch(
                                    checked = selectedQuadrant.isIrrigating,
                                    onCheckedChange = { viewModel.toggleQuadrantIrrigation(selectedQuadrant.id) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = NexusBackground, checkedTrackColor = CyanAccent),
                                    modifier = Modifier.testTag("irrigation_toggle_switch")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Hyper-Local Doppler Weather Radar & WBGT Heat-Stress Gauge
        item {
            SectionPanelCard(borderColor = BrightGold.copy(alpha = 0.35f)) {
                Text("HYPER-LOCAL DOPPLER WEATHER & WBGT HEAT-STRESS", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrightGold)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DopplerWindCompassDial(windKnots = 12, directionDegrees = 295f)

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("WBGT Index", fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
                            Text("18.6 °C", fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Heat-Stress Category", fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
                            Text("CAT 1 · GREEN", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Gust / Dew Point", fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
                            Text("17 kt / 11.2°C", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = TextPrimary)
                        }
                        LinearProgressIndicator(
                            progress = { 0.36f },
                            color = PitchEmerald,
                            trackColor = NexusBorder,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        )
                        Text(
                            text = venues.firstOrNull()?.satelliteWeatherCondition ?: "21°C · Clear · 11 kt WNW",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = CyanAccent
                        )
                    }
                }
            }
        }

        // 3. Sub-10cm GNSS Precision Tracking (Galileo E5b + GPS L5)
        item {
            SectionPanelCard {
                Text("SUB-10CM GNSS TRACKING (GALILEO E5b + GPS L5)", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                Spacer(modifier = Modifier.height(8.dp))

                val playerChips = listOf("All Squad", "Alvarez", "Sterling", "Takahashi", "Silva")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(playerChips) { chip ->
                        val selected = selectedPlayerFilter == chip
                        FilterChip(
                            selected = selected,
                            onClick = { selectedPlayerFilter = chip },
                            label = {
                                Text(
                                    text = chip,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanAccent.copy(alpha = 0.2f),
                                selectedLabelColor = CyanAccent,
                                containerColor = DarkGrayBackground,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = NexusBorder,
                                selectedBorderColor = CyanAccent
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                GnssHeatmapCanvas(points = filteredGnss)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val maxSpd = filteredGnss.maxOfOrNull { it.speedKmh } ?: 0f
                    val minDecel = filteredGnss.minOfOrNull { it.decelMs2 } ?: 0f
                    QuadStat("PEAK SPRINT", "${String.format("%.1f", maxSpd)} km/h", CyanAccent)
                    QuadStat("MAX DECEL", "${String.format("%.1f", minDecel)} m/s²", AlertRose)
                    QuadStat("EVENTS", "${filteredGnss.size} bursts", PitchEmerald)
                }
            }
        }

        // 4. Global Equipment Transit & Cold-Chain Telemetry
        item {
            SectionPanelCard {
                Text("GLOBAL EQUIPMENT TRANSIT & COLD-CHAIN TELEMETRY", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ElectricBlue)
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    viewModel.coldChainShipments.forEach { ship ->
                        Surface(
                            color = DarkGrayBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NexusBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${ship.shipmentId} · ${ship.cargoName}", fontFamily = InterFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                    Text("${ship.currentTempC}°C", fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text("${ship.origin} ➔ ${ship.destination}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { ship.progressPercent },
                                    color = CyanAccent,
                                    trackColor = NexusBorder,
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Target: ${ship.targetRangeC}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = PitchEmerald)
                                    Text("ETA ${ship.etaUtc} (${(ship.progressPercent * 100).toInt()}%)", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = BrightGold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuadStat(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
