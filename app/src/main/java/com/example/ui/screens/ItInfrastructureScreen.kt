package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SectionPanelCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.SportsOSViewModel

@Composable
fun ItInfrastructureScreen(
    viewModel: SportsOSViewModel,
    modifier: Modifier = Modifier
) {
    val dualWan by viewModel.dualWanState.collectAsStateWithLifecycle()
    val edgeNodes = viewModel.edgeNodes
    val securityLogs = viewModel.securityLogs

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
                        text = "ADVANCED IT & EDGE MESH",
                        fontFamily = InterFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "Edge <8ms · Dual-WAN Starlink · Kafka/Iceberg · AES-256",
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
                    Text(
                        text = "99.99% UP",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PitchEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // AMNTEK & PC Variety and Mobile Games Verified Attribution Card
        item {
            SectionPanelCard(
                borderColor = CyanAccent.copy(alpha = 0.45f),
                modifier = Modifier.testTag("amntek_developer_info_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Business, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                        Text("AMNTEK ENTERPRISE EDITION", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Text("VERIFIED", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("COMPANY", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
                        Text("AMNTEK", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("DEVELOPER", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
                        Text("PC Variety and Mobile Games", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                    }
                }
            }
        }

        // KPI Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    title = "Kafka / Iceberg",
                    value = "1.42M ev/s",
                    subtitle = "24/24 Partitions Healthy",
                    icon = Icons.Default.Storage,
                    accentColor = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    title = "Active WAN Link",
                    value = if (dualWan.isFailoverActive) "${dualWan.starlinkMbps} Mbps" else "${dualWan.fiberGbps} Gbps",
                    subtitle = if (dualWan.isFailoverActive) "Starlink LEO Failover" else "10G Optical Fiber",
                    icon = Icons.Default.Satellite,
                    accentColor = if (dualWan.isFailoverActive) BrightGold else PitchEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 1. Hybrid Satellite-Cloud Dual-WAN Uplink + Automatic Failover Simulator
        item {
            SectionPanelCard(borderColor = if (dualWan.isFailoverActive) BrightGold.copy(alpha = 0.65f) else CyanAccent.copy(alpha = 0.4f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("HYBRID SATELLITE-CLOUD DUAL-WAN UPLINK", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (dualWan.isFailoverActive) BrightGold else CyanAccent)
                    Text(if (dualWan.isFailoverActive) "LEO ACTIVE" else "FIBER PRIMARY", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (dualWan.isFailoverActive) BrightGold else PitchEmerald)
                }

                Spacer(modifier = Modifier.height(10.dp))

                WanBarRow(
                    label = "10Gbps Optical Fiber",
                    throughput = if (dualWan.isFailoverActive) "0.00 Gbps (CUT)" else "${dualWan.fiberGbps} Gbps · ${dualWan.fiberLatencyMs}ms",
                    fraction = if (dualWan.isFailoverActive) 0.02f else 0.96f,
                    color = if (dualWan.isFailoverActive) AlertRose else PitchEmerald
                )
                Spacer(modifier = Modifier.height(8.dp))
                WanBarRow(
                    label = "Starlink LEO Satellite",
                    throughput = "${dualWan.starlinkMbps} Mbps · ${dualWan.starlinkLatencyMs}ms",
                    fraction = if (dualWan.isFailoverActive) 0.92f else 0.68f,
                    color = if (dualWan.isFailoverActive) BrightGold else CyanAccent
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(dualWan.lastSwitchReason, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { viewModel.testAutomaticFailover() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (dualWan.isFailoverActive) PitchEmerald else BrightGold,
                        contentColor = NexusBackground
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("test_automatic_failover_button")
                ) {
                    Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (dualWan.isFailoverActive) "Restore 10Gbps Optical Fiber" else "Test Automatic Failover (Fiber → Starlink)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. Stadium Edge Computing Mesh Topology
        item {
            Text("STADIUM EDGE COMPUTING MESH (<8MS INFERENCE)", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
        }

        items(edgeNodes) { node ->
            SectionPanelCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(node.name, fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("${node.nodeId} · ${node.location}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(PitchEmerald))
                        Text("${node.latencyMs}ms", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    EdgeStat("GPU TOPS", "${node.gpuInferenceTops.toInt()} TOPS", CyanAccent)
                    EdgeStat("CPU LOAD", "${node.cpuUtilization}%", BrightGold)
                    EdgeStat("THERMAL", "${node.thermalCelsius}°C", if (node.thermalCelsius > 55) BrightGold else PitchEmerald)
                    EdgeStat("PACKETS/S", "${node.packetsProcessedPerSec / 1000}k", TextPrimary)
                }
            }
        }

        // 3. Big Data Lakehouse (Apache Kafka & Apache Iceberg)
        item {
            SectionPanelCard {
                Text("BIG DATA LAKEHOUSE (KAFKA + APACHE ICEBERG)", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = DarkGrayBackground,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NexusBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        LakehouseRow("Kafka Topic: gnss.rtk.raw", "480,000 ev/s · 0 lag", PitchEmerald)
                        LakehouseRow("Kafka Topic: cv.skeletal.4k", "640,000 ev/s · 0 lag", CyanAccent)
                        LakehouseRow("Iceberg Snapshots (Parquet)", "24/24 Partitions · 18ms query", ElectricBlue)
                        LakehouseRow("Total Lakehouse Ingestion", "1.42M events/sec", BrightGold)
                    }
                }
            }
        }

        // 4. Zero-Trust Cybersecurity (AES-256 Enclave & Biometric Access Logs)
        item {
            SectionPanelCard(borderColor = PitchEmerald.copy(alpha = 0.45f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ZERO-TRUST CYBERSECURITY (AES-256 ENCLAVE)", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                    Text("0 BREACHES", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                }
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    securityLogs.forEach { log ->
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${log.actor} → ${log.resource}", fontFamily = InterFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Text("${log.timestampUtc} · ${log.authMethod}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextSecondary)
                                }
                                Text(
                                    text = log.result,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (log.result == "BLOCKED") AlertRose else PitchEmerald
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WanBarRow(label: String, throughput: String, fraction: Float, color: androidx.compose.ui.graphics.Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontFamily = InterFontFamily, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(throughput, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = color, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction },
            color = color,
            trackColor = NexusBorder,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun EdgeStat(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun LakehouseRow(left: String, right: String, color: androidx.compose.ui.graphics.Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(left, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
        Text(right, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
