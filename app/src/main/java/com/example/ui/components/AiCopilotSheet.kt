package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiCopilotState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCopilotSheet(
    state: AiCopilotState,
    onClose: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onOrchestrateAll: () -> Unit
) {
    val presets = listOf(
        "Audit ACWR injury spikes",
        "Run NDVI irrigation check",
        "Simulate €15M transfer amortization",
        "Optimize 4-3-3 PPDA & Voronoi tilt",
        "Check broadcast SMV & Goal Flash ROAS"
    )

    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = NexusSurface,
        scrimColor = Color.Black.copy(alpha = 0.72f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(NexusBorderBright)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyanAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(
                            text = "Nexus AI Sports Copilot",
                            fontFamily = InterFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "AMNTEK · PC Variety & Mobile Games · Gemini 3.5 Flash",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = CyanAccent
                        )
                    }
                }

                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Copilot", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Routed Agent Badge + Orchestrate Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = NeonPurple.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.SmartToy, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(13.dp))
                        Text(
                            text = "AGENT: ${state.activeAgentBadge}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = NeonPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TextButton(
                    onClick = {
                        onOrchestrateAll()
                        onClose()
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "⚡ Dispatch 6-Agent Sweep",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = PitchEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Context-aware Quick Action Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(presets) { preset ->
                    Surface(
                        color = NexusSurfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, NexusBorderBright),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onQueryChange(preset)
                                onSubmitQuery(preset)
                            }
                            .testTag("copilot_chip_${preset.take(12).lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = preset,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Ask any agent about ACWR, NDVI, FX, xG, or PR...", fontSize = 12.sp, color = TextTertiary) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_copilot_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = NexusBorderBright,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = DarkGrayBackground,
                        unfocusedContainerColor = DarkGrayBackground
                    )
                )

                Button(
                    onClick = { onSubmitQuery(state.query) },
                    enabled = !state.isGenerating && state.query.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("ai_copilot_submit")
                ) {
                    if (state.isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NexusBackground, strokeWidth = 2.dp)
                    } else {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send Query", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Output Terminal
            Surface(
                color = DarkGrayBackground,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, NexusBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 270.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (state.isGenerating) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = CyanAccent, strokeWidth = 2.dp)
                            Text(
                                text = "Routing to ${state.activeAgentBadge} & Gemini 3.5 Flash...",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = CyanAccent
                            )
                        }
                    } else if (state.response.isNotBlank()) {
                        Text(
                            text = state.response,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TextPrimary,
                            lineHeight = 18.sp
                        )
                    } else {
                        Text(
                            text = "READY · Select a quick-action chip or enter a command. Queries automatically route to the matching autonomous agent (Biometrics, Tactics, Agronomy, Transfer Oracle, Broadcast SMV, or PR Guardian).",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}
