package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GnssSprintPoint
import com.example.data.model.NdviGridPoint
import com.example.data.model.NotebookCell
import com.example.data.model.TacticalSandboxParams
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.testTag("kpi_card_${title.lowercase().replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = NexusSurface),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, NexusBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = NexusBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NexusSurface),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun RiskBadge(riskCategory: String, percent: Int) {
    val (color, bgColor) = when (riskCategory.uppercase()) {
        "OPTIMAL" -> PitchEmerald to PitchEmerald.copy(alpha = 0.14f)
        "LOW" -> CyanAccent to CyanAccent.copy(alpha = 0.14f)
        "ELEVATED" -> BrightGold to BrightGold.copy(alpha = 0.14f)
        else -> AlertRose to AlertRose.copy(alpha = 0.16f)
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$riskCategory $percent%",
            color = color,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TurfNdviCanvas(
    points: List<NdviGridPoint>,
    selectedId: Int,
    onPointSelected: (NdviGridPoint) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A1D14))
            .border(1.dp, NexusBorder, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val pad = 10f
            val innerW = w - pad * 2
            val innerH = h - pad * 2
            val cols = 5
            val rows = 4
            val cellW = innerW / cols
            val cellH = innerH / rows

            points.forEach { pt ->
                val cellColor = when {
                    pt.isIrrigating -> CyanAccent.copy(alpha = 0.52f)
                    pt.ndvi >= 0.84f -> PitchEmerald.copy(alpha = 0.50f)
                    pt.ndvi >= 0.78f -> Color(0xFF34D399).copy(alpha = 0.36f)
                    pt.ndvi >= 0.74f -> BrightGold.copy(alpha = 0.44f)
                    else -> AlertRose.copy(alpha = 0.52f)
                }

                val left = pad + pt.col * cellW + 2f
                val top = pad + pt.row * cellH + 2f
                drawRoundRect(
                    color = cellColor,
                    topLeft = Offset(left, top),
                    size = Size(cellW - 4f, cellH - 4f),
                    cornerRadius = CornerRadius(5f, 5f)
                )

                if (pt.id == selectedId) {
                    drawRoundRect(
                        color = TextPrimary,
                        topLeft = Offset(left, top),
                        size = Size(cellW - 4f, cellH - 4f),
                        cornerRadius = CornerRadius(5f, 5f),
                        style = Stroke(width = 3f)
                    )
                }
            }

            // Pitch tactical line markings
            val lineCol = Color(0x66FFFFFF)
            drawRect(color = lineCol, topLeft = Offset(pad, pad), size = Size(innerW, innerH), style = Stroke(width = 1.6f))
            drawLine(color = lineCol, start = Offset(w / 2f, pad), end = Offset(w / 2f, h - pad), strokeWidth = 1.6f)
            drawCircle(color = lineCol, center = Offset(w / 2f, h / 2f), radius = innerH * 0.22f, style = Stroke(width = 1.6f))
        }

        // 4 rows x 5 cols clickable quadrant overlay (20 quadrants)
        Column(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            for (r in 0 until 4) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0 until 5) {
                        val pt = points.firstOrNull { it.row == r && it.col == c }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(enabled = pt != null) { pt?.let(onPointSelected) }
                                .testTag("ndvi_quadrant_${pt?.id ?: 0}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (pt != null) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Q${pt.id}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = String.format("%.2f", pt.ndvi),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        color = if (pt.isIrrigating) TextPrimary else Color(0xFFE2E8F0)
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

@Composable
fun VoronoiTacticalPitchCanvas(
    params: TacticalSandboxParams,
    modifier: Modifier = Modifier
) {
    val lineShift = ((params.defensiveLineMeters - 25f) / 33f).coerceIn(0f, 1f)
    val tiltShift = ((params.possessionTilt - 35f) / 43f).coerceIn(0f, 1f)
    val pressFactor = ((14f - params.ppda) / 9.5f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF071E17))
            .border(1.dp, NexusBorder, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val pad = 12f
            val innerW = w - pad * 2
            val innerH = h - pad * 2

            // Voronoi spatial control zones dynamically driven by sliders
            val midSplitX = pad + innerW * (0.42f + tiltShift * 0.28f)
            val highLineX = pad + innerW * (0.18f + lineShift * 0.24f)

            // Home Voronoi Polygon (Cyan spatial dominance)
            val homeZone = Path().apply {
                moveTo(pad, pad)
                lineTo(midSplitX + pressFactor * 26f, pad)
                lineTo(midSplitX - 18f + pressFactor * 22f, h * 0.36f)
                lineTo(midSplitX + 24f + tiltShift * 18f, h * 0.65f)
                lineTo(midSplitX - 8f, h - pad)
                lineTo(pad, h - pad)
                close()
            }
            drawPath(path = homeZone, color = CyanAccent.copy(alpha = 0.16f + pressFactor * 0.12f))
            drawPath(path = homeZone, color = CyanAccent.copy(alpha = 0.65f), style = Stroke(width = 1.6f))

            // Opponent Voronoi Polygon (Crimson)
            val oppZone = Path().apply {
                moveTo(midSplitX + pressFactor * 26f, pad)
                lineTo(w - pad, pad)
                lineTo(w - pad, h - pad)
                lineTo(midSplitX - 8f, h - pad)
                lineTo(midSplitX + 24f + tiltShift * 18f, h * 0.65f)
                lineTo(midSplitX - 18f + pressFactor * 22f, h * 0.36f)
                close()
            }
            drawPath(path = oppZone, color = AlertRose.copy(alpha = 0.13f))

            // Pitch lines
            val lineCol = Color(0x55FFFFFF)
            drawRect(color = lineCol, topLeft = Offset(pad, pad), size = Size(innerW, innerH), style = Stroke(width = 1.5f))
            drawLine(color = lineCol, start = Offset(w / 2f, pad), end = Offset(w / 2f, h - pad), strokeWidth = 1.5f)
            drawCircle(color = lineCol, center = Offset(w / 2f, h / 2f), radius = innerH * 0.22f, style = Stroke(width = 1.5f))

            // Defensive Line Height indicator
            drawLine(
                color = BrightGold.copy(alpha = 0.85f),
                start = Offset(highLineX, pad),
                end = Offset(highLineX, h - pad),
                strokeWidth = 2f
            )

            // Home player nodes (shifted dynamically by line height & tilt)
            val homePlayers = listOf(
                Offset(pad + innerW * 0.06f, h * 0.50f),
                Offset(highLineX, h * 0.18f),
                Offset(highLineX - 8f, h * 0.40f),
                Offset(highLineX - 8f, h * 0.60f),
                Offset(highLineX, h * 0.82f),
                Offset(highLineX + innerW * 0.18f, h * 0.50f),
                Offset(midSplitX - 16f, h * 0.30f),
                Offset(midSplitX - 12f, h * 0.70f),
                Offset((midSplitX + innerW * 0.14f).coerceAtMost(w - pad - 18f), h * 0.18f),
                Offset((midSplitX + innerW * 0.18f).coerceAtMost(w - pad - 14f), h * 0.50f),
                Offset((midSplitX + innerW * 0.14f).coerceAtMost(w - pad - 18f), h * 0.82f)
            )

            // Voronoi internal facet lines between midfielders
            for (i in 5 until homePlayers.size - 1) {
                drawLine(
                    color = CyanAccent.copy(alpha = 0.32f),
                    start = homePlayers[i],
                    end = homePlayers[i + 1],
                    strokeWidth = 1.2f
                )
            }

            homePlayers.forEach { pt ->
                drawCircle(color = CyanAccent, center = pt, radius = 6.5f)
                drawCircle(color = NexusBackground, center = pt, radius = 2.5f)
            }

            // Opponent block nodes
            val oppX = (midSplitX + innerW * 0.22f).coerceAtMost(w - pad - 24f)
            val oppPlayers = listOf(
                Offset(w - pad - 12f, h * 0.50f),
                Offset(oppX, h * 0.24f),
                Offset(oppX, h * 0.50f),
                Offset(oppX, h * 0.76f),
                Offset(oppX - 24f, h * 0.38f),
                Offset(oppX - 24f, h * 0.62f)
            )
            oppPlayers.forEach { pt ->
                drawCircle(color = AlertRose, center = pt, radius = 6f)
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(NexusBackground.copy(alpha = 0.84f))
                .border(1.dp, NexusBorder, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "VORONOI CONTROL",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = CyanAccent
            )
            Text(
                text = "LINE ${params.defensiveLineMeters.toInt()}m",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = BrightGold
            )
        }
    }
}

@Composable
fun GnssHeatmapCanvas(
    points: List<GnssSprintPoint>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A1624))
            .border(1.dp, NexusBorder, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val pad = 12f
            val innerW = w - pad * 2
            val innerH = h - pad * 2

            val lineCol = Color(0x4494A3B8)
            drawRect(color = lineCol, topLeft = Offset(pad, pad), size = Size(innerW, innerH), style = Stroke(width = 1.4f))
            drawLine(color = lineCol, start = Offset(w / 2f, pad), end = Offset(w / 2f, h - pad), strokeWidth = 1.4f)
            drawCircle(color = lineCol, center = Offset(w / 2f, h / 2f), radius = innerH * 0.22f, style = Stroke(width = 1.4f))

            points.forEach { pt ->
                val cx = pad + pt.xNorm * innerW
                val cy = pad + pt.yNorm * innerH
                val col = if (pt.isHighIntensitySprint) CyanAccent else AlertRose
                drawCircle(color = col.copy(alpha = 0.18f), center = Offset(cx, cy), radius = 26f)
                drawCircle(color = col.copy(alpha = 0.42f), center = Offset(cx, cy), radius = 14f)
                drawCircle(color = col, center = Offset(cx, cy), radius = 5f)
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(NexusBackground.copy(alpha = 0.85f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "● >25 km/h Sprint", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = CyanAccent)
            Text(text = "● <-3.5 m/s² Decel", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = AlertRose)
        }
    }
}

@Composable
fun DopplerWindCompassDial(
    windKnots: Int,
    directionDegrees: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(104.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f - 6f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(color = NexusSurfaceVariant, radius = r, center = center)
            drawCircle(color = CyanAccent.copy(alpha = 0.45f), radius = r, center = center, style = Stroke(width = 2f))
            drawCircle(color = NexusBorder, radius = r * 0.6f, center = center, style = Stroke(width = 1f))

            // Cardinal tick marks
            for (deg in listOf(0, 90, 180, 270)) {
                val rad = Math.toRadians(deg.toDouble())
                val start = Offset(center.x + (r - 8f) * sin(rad).toFloat(), center.y - (r - 8f) * cos(rad).toFloat())
                val end = Offset(center.x + r * sin(rad).toFloat(), center.y - r * cos(rad).toFloat())
                drawLine(color = TextSecondary, start = start, end = end, strokeWidth = 2f)
            }

            // Wind Vector Arrow
            val rad = Math.toRadians(directionDegrees.toDouble())
            val tip = Offset(center.x + (r * 0.78f) * sin(rad).toFloat(), center.y - (r * 0.78f) * cos(rad).toFloat())
            drawLine(color = CyanAccent, start = center, end = tip, strokeWidth = 4f)
            drawCircle(color = CyanAccent, radius = 5f, center = tip)
            drawCircle(color = BrightGold, radius = 4f, center = center)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${windKnots}kt",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "WNW",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = CyanAccent
            )
        }
    }
}

@Composable
fun NotebookCellCard(
    cell: NotebookCell,
    isExecuting: Boolean,
    onRunClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionPanelCard(modifier = modifier, borderColor = NexusBorder) {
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
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(16.dp)
                )
                Column {
                    Text(
                        text = cell.title,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${cell.language} · ${cell.executionTimeMs}ms",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            Button(
                onClick = onRunClicked,
                enabled = !isExecuting,
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .testTag("run_cell_${cell.id}")
            ) {
                if (isExecuting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = NexusBackground,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Run Cell", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Run Cell", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Code block
        Surface(
            color = DarkGrayBackground,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, NexusBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = cell.code,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = Color(0xFF7DD3FC),
                lineHeight = 16.sp,
                modifier = Modifier.padding(10.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Console Output
        Surface(
            color = Color(0xFF0A141E),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = cell.output,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = PitchEmerald,
                lineHeight = 15.sp,
                modifier = Modifier.padding(10.dp)
            )
        }

        // Inline Data Visualization Bars
        if (cell.chartBars.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "INLINE MODEL TELEMETRY DISTRIBUTION",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = TextTertiary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                cell.chartBars.forEach { (label, fraction) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${(fraction * 100).toInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = CyanAccent
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height((fraction.coerceIn(0.15f, 1f) * 42f).dp)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (fraction > 0.8f) PitchEmerald else CyanAccent)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = label,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
