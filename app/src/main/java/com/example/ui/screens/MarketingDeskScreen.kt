package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FanSegmentInsight
import com.example.data.model.SmvSponsorDetection
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SectionPanelCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.SportsOSViewModel

@Composable
fun MarketingDeskScreen(
    viewModel: SportsOSViewModel,
    modifier: Modifier = Modifier
) {
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val currency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
    val liveSmvSeconds by viewModel.liveSmvSeconds.collectAsStateWithLifecycle()
    val liveImpressions by viewModel.liveImpressions.collectAsStateWithLifecycle()
    val liveGoalDrops by viewModel.liveGoalDropsCount.collectAsStateWithLifecycle()

    val fanSegments = viewModel.fanSegments
    val detections = viewModel.smvDetections

    val smvRatePerSecEur = detections.sumOf { it.rateEurPerSec }
    val liveSmvValueEur = liveSmvSeconds * smvRatePerSecEur
    val avgRoas = if (campaigns.isNotEmpty()) campaigns.map { it.roas }.average() else 4.8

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
                        text = "MARKETING & SMV INTELLIGENCE",
                        fontFamily = InterFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "AI Fan Clusters · Event Ad Desk · 4K CV SMV",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = CyanAccent
                    )
                }

                Button(
                    onClick = { viewModel.openCopilotWithPrompt("Check broadcast SMV & Goal Flash ROAS", "Broadcast SMV & Ad Bot") },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ad Bot", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // KPI Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    title = "Live Broadcast SMV",
                    value = currency.formatAmount(liveSmvValueEur),
                    subtitle = "+${currency.formatAmount(smvRatePerSecEur)}/sec · 4K CV",
                    icon = Icons.Default.Visibility,
                    accentColor = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    title = "Programmatic ROAS",
                    value = "${String.format("%.2f", avgRoas)}x",
                    subtitle = "${liveImpressions / 1000}k Impr · $liveGoalDrops Drops",
                    icon = Icons.Default.AttachMoney,
                    accentColor = PitchEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 1. Sponsorship Media Value (SMV) 4K Broadcast CV Bounding Box Overlay
        item {
            SectionPanelCard(borderColor = CyanAccent.copy(alpha = 0.4f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("4K BROADCAST COMPUTER VISION (SMV)", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                    Text("LIVE · ${liveSmvSeconds}s", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AlertRose)
                }

                Spacer(modifier = Modifier.height(8.dp))

                SmvBroadcastVisionCanvas(detections = detections)

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    detections.forEach { d ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${d.brand} (${d.placement})", fontFamily = InterFontFamily, fontSize = 11.sp, color = TextPrimary)
                            Text(
                                text = "${(d.confidence * 100).toInt()}% · ${currency.formatAmount(d.rateEurPerSec)}/s",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PitchEmerald
                            )
                        }
                    }
                }
            }
        }

        // 2. Event-Driven Programmatic Ad Desk
        item {
            SectionPanelCard(borderColor = BrightGold.copy(alpha = 0.45f)) {
                Text("EVENT-DRIVEN PROGRAMMATIC AD DESK", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrightGold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Trigger live matchday events to immediately launch geo-targeted flash-merch campaigns across OTT & social ad networks.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.simulateMatchdayEvent("Goal Scored (88')", 320_000L, 0.48f) },
                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = NexusBackground),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f).testTag("simulate_goal_scored_button")
                    ) {
                        Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Simulate Goal (88')", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.simulateMatchdayEvent("Clean Sheet Bonus", 180_000L, 0.25f) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyanAccent),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f).testTag("simulate_clean_sheet_button")
                    ) {
                        Text("Clean Sheet Drop", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = CyanAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. AI Fan Segmentation Cluster Visualization
        item {
            SectionPanelCard(borderColor = NeonPurple.copy(alpha = 0.4f)) {
                Text("AI FAN SEGMENTATION (LTV × PROPENSITY CLUSTERS)", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeonPurple)
                Spacer(modifier = Modifier.height(8.dp))

                FanClusterScatterCanvas(segments = fanSegments)

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    fanSegments.forEach { seg ->
                        Surface(
                            color = DarkGrayBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NexusBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(seg.segmentName, fontFamily = InterFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("${seg.fanCount / 1000}k fans · ${seg.preferredChannel}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("LTV ${currency.formatAmount(seg.averageLtvUsd)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrightGold)
                                    Text("Merch ${(seg.propensityToBuyMerch * 100).toInt()}% · Tix ${(seg.propensityToBuyTicket * 100).toInt()}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = CyanAccent)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Campaigns List
        items(campaigns, key = { it.id }) { camp ->
            SectionPanelCard(modifier = Modifier.testTag("campaign_card_${camp.id}")) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(camp.campaignName, fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("${camp.channel} · ${camp.targetSegment}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                    }
                    Text(camp.status, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Spend: ${currency.formatAmount(camp.spentUsd)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextPrimary)
                    Text("ROAS: ${String.format("%.2f", camp.roas)}x", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                    Text("Conv: ${String.format("%.1f", camp.conversionRatePercent)}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrightGold)
                }
            }
        }
    }
}

@Composable
private fun SmvBroadcastVisionCanvas(detections: List<SmvSponsorDetection>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0A1D19))
            .border(1.dp, NexusBorder, RoundedCornerShape(8.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Simulated stadium pitch perspective horizon
            drawRect(color = Color(0xFF0F2B1D), topLeft = Offset(0f, h * 0.34f), size = Size(w, h * 0.66f))
            drawLine(color = Color(0x55FFFFFF), start = Offset(0f, h * 0.34f), end = Offset(w, h * 0.34f), strokeWidth = 2f)
            drawLine(color = Color(0x33FFFFFF), start = Offset(w * 0.5f, h * 0.34f), end = Offset(w * 0.5f, h), strokeWidth = 2f)

            // Draw CV bounding boxes for detected sponsor logos
            detections.forEachIndexed { idx, det ->
                val color = when (idx) {
                    0 -> CyanAccent
                    1 -> PitchEmerald
                    else -> BrightGold
                }
                val left = det.boxX * w
                val top = det.boxY * h
                val bw = det.boxW * w
                val bh = det.boxH * h

                drawRect(color = color.copy(alpha = 0.16f), topLeft = Offset(left, top), size = Size(bw, bh))
                drawRect(color = color, topLeft = Offset(left, top), size = Size(bw, bh), style = Stroke(width = 2.2f))
            }
        }

        // Overlay Labels
        Text(
            text = "CAM-01 · 4K 60FPS · YOLOv11-SMV",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = CyanAccent,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .background(NexusBackground.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
        Text(
            text = "3 LOGOS LOCKED",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = PitchEmerald,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .background(NexusBackground.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun FanClusterScatterCanvas(segments: List<FanSegmentInsight>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(DarkGrayBackground)
            .border(1.dp, NexusBorder, RoundedCornerShape(8.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val pad = 18f

            // Axes
            drawLine(color = NexusBorderBright, start = Offset(pad, h - pad), end = Offset(w - pad, h - pad), strokeWidth = 1.5f)
            drawLine(color = NexusBorderBright, start = Offset(pad, pad), end = Offset(pad, h - pad), strokeWidth = 1.5f)

            val colors = listOf(BrightGold, CyanAccent, PitchEmerald, NeonPurple)
            segments.forEachIndexed { idx, seg ->
                val cx = pad + seg.clusterX * (w - pad * 2)
                val cy = (h - pad) - seg.clusterY * (h - pad * 2)
                val col = colors[idx % colors.size]
                val radius = when (idx) {
                    0 -> 14f
                    1 -> 22f
                    2 -> 18f
                    else -> 26f
                }
                drawCircle(color = col.copy(alpha = 0.22f), radius = radius, center = Offset(cx, cy))
                drawCircle(color = col, radius = 5f, center = Offset(cx, cy))
            }
        }
        Text(
            text = "Y: LTV · X: Purchase Propensity",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            color = TextTertiary,
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
        )
    }
}
