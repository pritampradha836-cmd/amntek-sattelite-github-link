package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
fun CommunityNetworkScreen(
    viewModel: SportsOSViewModel,
    modifier: Modifier = Modifier
) {
    val posts by viewModel.communityPosts.collectAsStateWithLifecycle()
    val sentimentIndex by viewModel.sentimentIndex.collectAsStateWithLifecycle()
    val pressDraft by viewModel.pressDraftText.collectAsStateWithLifecycle()

    var showNewPostDialog by remember { mutableStateOf(false) }
    var selectedLang by remember { mutableStateOf("English") }

    val languages = listOf("English", "Spanish", "French", "German", "Arabic", "Portuguese", "Japanese")
    val briefingTranslations = remember {
        mapOf(
            "English" to "Tactical & Medical Directive: Maintain 7.2 PPDA high-press trigger on opponent left half-space. Cap Sterling (>25 km/h sprints) at 400m following cryotherapy recovery.",
            "Spanish" to "Directiva Táctica y Médica: Mantener presión alta (PPDA 7.2) en el carril interior izquierdo. Limitar sprints (>25 km/h) de Sterling a 400m tras crioterapia.",
            "French" to "Directive Tactique & Médicale : Maintenir le contre-pressing (PPDA 7.2) dans le demi-espace gauche. Plafonner les sprints (>25 km/h) de Sterling à 400m après cryothérapie.",
            "German" to "Taktische & Medizinische Anweisung: Gegenpressing (PPDA 7.2) im linken Halbraum halten. Sprints (>25 km/h) für Sterling nach Kryotherapie auf 400m begrenzen.",
            "Arabic" to "التوجيه التكتيكي والطبي: الحفاظ على الضغط العالي (PPDA 7.2) في نصف المساحة اليسرى. تحديد سرعات ستيرلنغ (>25 كم/س) بـ 400 متر بعد العلاج بالتبريد.",
            "Portuguese" to "Diretriz Tática e Médica: Manter pressão alta (PPDA 7.2) no meio-espaço esquerdo. Limitar sprints (>25 km/h) de Sterling a 400m após crioterapia.",
            "Japanese" to "戦術・メディカル指示：左ハーフスペースでPPDA 7.2のハイプレスを維持。クライオセラピー回復後のスターリングの高強度スプリント（>25km/h）を400mに制限。"
        )
    }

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
                        text = "COMMS, COMMUNITY & PR RADAR",
                        fontFamily = InterFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "7-Lang AI Bridge · E2EE Scouting · Crisis Radar",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = CyanAccent
                    )
                }

                Button(
                    onClick = { showNewPostDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("create_community_post_button")
                ) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New E2EE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // KPI Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    title = "AI Bridge",
                    value = "7 Langs",
                    subtitle = "Sports Term Lock",
                    icon = Icons.Default.Translate,
                    accentColor = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    title = "Sentiment Index",
                    value = "+$sentimentIndex / 100",
                    subtitle = "Brand Safety: GREEN",
                    icon = Icons.Default.Shield,
                    accentColor = PitchEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 1. Multilingual AI Translation Bridge (7 Languages)
        item {
            SectionPanelCard(borderColor = CyanAccent.copy(alpha = 0.4f)) {
                Text("MULTILINGUAL AI TRANSLATION BRIDGE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(languages) { lang ->
                        val active = selectedLang == lang
                        Surface(
                            color = if (active) CyanAccent.copy(alpha = 0.18f) else DarkGrayBackground,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (active) CyanAccent else NexusBorder),
                            modifier = Modifier
                                .clickable { selectedLang = lang }
                                .testTag("lang_chip_${lang.lowercase()}")
                        ) {
                            Text(
                                text = lang,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) CyanAccent else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = DarkGrayBackground,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NexusBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "LIVE BRIEFING ($selectedLang · TERMINOLOGY PRESERVED)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = PitchEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = briefingTranslations[selectedLang].orEmpty(),
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = TextPrimary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // 2. PR Crisis Management & Sentiment Radar
        item {
            SectionPanelCard(borderColor = PitchEmerald.copy(alpha = 0.4f)) {
                Text("PR CRISIS MANAGEMENT & SENTIMENT RADAR", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SentimentArcGauge(score = sentimentIndex)

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Trending Narratives:", fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NarrativeChip("#HighPress", PitchEmerald)
                            NarrativeChip("#ACWRWatch", BrightGold)
                        }
                        Button(
                            onClick = { viewModel.generateOfficialPressMitigation("Star midfielder workload rotation and matchday tactical readiness") },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("generate_press_mitigation_button")
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Generate Press Mitigation Draft", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Verified Sports Science & Scouting Network (E2EE)
        item {
            Text(
                text = "VERIFIED SPORTS SCIENCE & SCOUTING NETWORK (E2EE)",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        }

        items(posts, key = { it.id }) { post ->
            SectionPanelCard(modifier = Modifier.testTag("post_card_${post.id}")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).background(CyanAccent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(post.authorName.take(1), fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                        }
                        Column {
                            Text(post.authorName, fontFamily = InterFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(post.authorRole, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextSecondary)
                        }
                    }
                    Text(post.tag, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = NeonPurple)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(post.originalContent, fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary, lineHeight = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = DarkGrayBackground,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NexusBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = post.translatedContent,
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = TextPrimary,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }

    if (showNewPostDialog) {
        NewCommunityPostDialog(
            onDismiss = { showNewPostDialog = false },
            onConfirm = { author, role, lang, content, tag ->
                viewModel.createCommunityPost(author, role, lang, content, tag)
                showNewPostDialog = false
            }
        )
    }

    if (pressDraft != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearPressDraft() },
            containerColor = NexusSurface,
            title = {
                Text("Official Press Mitigation Draft", fontFamily = InterFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            text = {
                Surface(
                    color = DarkGrayBackground,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Text(
                        text = pressDraft.orEmpty(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextPrimary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearPressDraft()
                    viewModel.showToast("Press mitigation communiqué queued for Communications Director")
                }) {
                    Text("Approve & Queue", color = PitchEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearPressDraft() }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SentimentArcGauge(score: Int) {
    // Score in -100..+100 mapped to 0..180 sweep
    val normalized = ((score + 100f) / 200f).coerceIn(0f, 1f)
    Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val arcSize = Size(size.width, size.height)
            drawArc(
                color = NexusBorder,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset.Zero,
                size = arcSize,
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )
            drawArc(
                color = if (score >= 40) PitchEmerald else if (score >= 0) BrightGold else AlertRose,
                startAngle = 150f,
                sweepAngle = 240f * normalized,
                useCenter = false,
                topLeft = Offset.Zero,
                size = arcSize,
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (score >= 0) "+$score" else "$score",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PitchEmerald
            )
            Text("-100..+100", fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp, color = TextTertiary)
        }
    }
}

@Composable
private fun NarrativeChip(tag: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = tag,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun NewCommunityPostDialog(
    onDismiss: () -> Unit,
    onConfirm: (author: String, role: String, lang: String, content: String, tag: String) -> Unit
) {
    var author by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("English") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusSurface,
        title = { Text("Publish E2EE Sports Dossier", fontFamily = InterFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Author / Scout ID") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, unfocusedBorderColor = NexusBorder, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    label = { Text("Source Language") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, unfocusedBorderColor = NexusBorder, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Dossier / Recovery Finding") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, unfocusedBorderColor = NexusBorder, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(author, "Performance Analyst", language, content, "SCOUT_DOSSIER") },
                enabled = content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground)
            ) {
                Text("Encrypt & Publish", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
