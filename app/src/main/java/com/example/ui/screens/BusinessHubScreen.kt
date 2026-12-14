package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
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
import com.example.data.model.CurrencyOption
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SectionPanelCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.SportsOSViewModel

@Composable
fun BusinessHubScreen(
    viewModel: SportsOSViewModel,
    modifier: Modifier = Modifier
) {
    val contracts by viewModel.contracts.collectAsStateWithLifecycle()
    val currency by viewModel.selectedCurrency.collectAsStateWithLifecycle()

    // Interactive FX Forward Hedging Calculator state
    var hedgeInstallmentEurM by remember { mutableFloatStateOf(15f) }
    var targetHedgePair by remember { mutableStateOf(CurrencyOption.GBP) }

    // Interactive ESG Flight Carbon Footprint Calculator state
    var charterFlightHours by remember { mutableFloatStateOf(42f) }
    val estimatedTonnesCo2 = charterFlightHours * 9.2f
    val offsetCostEur = estimatedTonnesCo2 * 28.0

    val totalValuationEurM = contracts.sumOf { it.transferFeeMillionEur }
    val annualAmortizationEurM = contracts.sumOf {
        val remYears = (it.expiryYear - 2026).coerceAtLeast(1)
        it.transferFeeMillionEur / remYears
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
                        text = "INTERNATIONAL BUSINESS LINE",
                        fontFamily = InterFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "Transfer Ledger · FX Hedge · Smart-Contract Escrow",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = CyanAccent
                    )
                }

                Button(
                    onClick = { viewModel.openCopilotWithPrompt("Simulate €15M transfer amortization", "Transfer & Escrow Oracle") },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NexusBackground),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.CurrencyExchange, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Oracle", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // KPI Row (dynamically respects global currency switcher)
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    title = "Squad Valuation",
                    value = currency.formatMillions(totalValuationEurM),
                    subtitle = "Amort: ${currency.formatMillions(annualAmortizationEurM)}/yr",
                    icon = Icons.Default.AccountBalance,
                    accentColor = BrightGold,
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    title = "Wage / Turnover",
                    value = "54.2%",
                    subtitle = "UEFA FFP Cap ≤ 70%",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    accentColor = PitchEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 1. Live FX Rate Ticker & Interactive Forward-Contract Hedging Calculator
        item {
            SectionPanelCard(borderColor = BrightGold.copy(alpha = 0.4f)) {
                Text("FINTECH MULTI-CURRENCY FX HEDGING CALCULATOR", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrightGold)
                Spacer(modifier = Modifier.height(8.dp))

                // Live FX ticker row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(CurrencyOption.GBP, CurrencyOption.USD, CurrencyOption.SAR).forEach { pair ->
                        val active = targetHedgePair == pair
                        Surface(
                            color = if (active) BrightGold.copy(alpha = 0.16f) else DarkGrayBackground,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (active) BrightGold else NexusBorder),
                            modifier = Modifier.weight(1f).clickable { targetHedgePair = pair }
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("EUR/${pair.code}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextSecondary)
                                Text(String.format("%.3f", pair.rateFromEur), fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) BrightGold else TextPrimary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Transfer Installment Amount", fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
                    Text(currency.formatMillions(hedgeInstallmentEurM.toDouble()), fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                }
                Slider(
                    value = hedgeInstallmentEurM,
                    onValueChange = { hedgeInstallmentEurM = it },
                    valueRange = 5f..80f,
                    colors = SliderDefaults.colors(thumbColor = BrightGold, activeTrackColor = BrightGold, inactiveTrackColor = NexusBorder)
                )

                val hedgedNotional = hedgeInstallmentEurM * targetHedgePair.rateFromEur
                val protectedSavingsEur = hedgeInstallmentEurM * 1_000_000.0 * 0.028 // 2.8% FX volatility protection

                Surface(
                    color = DarkGrayBackground,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("LOCKED FORWARD NOTIONAL", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
                            Text("${targetHedgePair.symbol}${String.format("%.2f", hedgedNotional)}M", fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("PROTECTED SAVINGS (2.8% VAR)", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
                            Text(currency.formatAmount(protectedSavingsEur), fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                        }
                    }
                }
            }
        }

        // 2. Global Transfer Hub & Smart-Contract Milestone Escrow Ledger
        item {
            Text(
                text = "TRANSFER AMORTIZATION & SMART-CONTRACT ESCROW",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        }

        items(contracts, key = { it.id }) { contract ->
            val remYears = (contract.expiryYear - 2026).coerceAtLeast(1)
            val annualAmort = contract.transferFeeMillionEur / remYears
            val isReleased = contract.smartContractStatus.contains("Released")
            val progressVal = when {
                isReleased -> 1.0f
                contract.smartContractStatus.contains("14/15") -> 0.93f
                else -> 0.80f
            }

            SectionPanelCard(
                borderColor = if (isReleased) PitchEmerald.copy(alpha = 0.5f) else NexusBorder,
                modifier = Modifier.testTag("contract_card_${contract.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(contract.athleteName, fontFamily = InterFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("${contract.position} · ${contract.currentClub} ➔ ${contract.targetClub}", fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(currency.formatMillions(contract.transferFeeMillionEur), fontFamily = JetBrainsMonoFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BrightGold)
                        Text("${remYears}y left · ${currency.formatMillions(annualAmort)}/yr", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = CyanAccent)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = contract.performanceTriggerDescription,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progressVal },
                    color = if (isReleased) PitchEmerald else CyanAccent,
                    trackColor = NexusBorder,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = contract.smartContractStatus,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isReleased) PitchEmerald else BrightGold,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { viewModel.verifyOracleAndReleaseEscrow(contract) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isReleased) NexusSurfaceVariant else CyanAccent,
                            contentColor = if (isReleased) TextPrimary else NexusBackground
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("escrow_verify_${contract.id}")
                    ) {
                        Icon(imageVector = if (isReleased) Icons.Default.Verified else Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isReleased) "Verified" else "Verify Oracle & Release",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 3. Regulatory Compliance & ESG Flight Carbon Footprint Calculator
        item {
            SectionPanelCard(borderColor = PitchEmerald.copy(alpha = 0.4f)) {
                Text("REGULATORY COMPLIANCE & ESG CARBON OFFSET", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ComplianceChip("FIFA TMS", "PASS", PitchEmerald, Modifier.weight(1f))
                    ComplianceChip("FA GBE", "18 PTS", PitchEmerald, Modifier.weight(1f))
                    ComplianceChip("UEFA FFP", "54.2%", CyanAccent, Modifier.weight(1f))
                    ComplianceChip("GDPR/CCPA", "LOCKED", PitchEmerald, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = NexusBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Season Charter Flight Hours", fontFamily = InterFontFamily, fontSize = 11.sp, color = TextSecondary)
                    Text("${charterFlightHours.toInt()} hrs", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                }
                Slider(
                    value = charterFlightHours,
                    onValueChange = { charterFlightHours = it },
                    valueRange = 10f..120f,
                    colors = SliderDefaults.colors(thumbColor = PitchEmerald, activeTrackColor = PitchEmerald, inactiveTrackColor = NexusBorder)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("ESTIMATED CARBON FOOTPRINT", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
                        Text("${String.format("%.1f", estimatedTonnesCo2)} tCO₂e", fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrightGold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("GOLD-STANDARD OFFSET COST", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextTertiary)
                        Text(currency.formatAmount(offsetCostEur), fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                    }
                }
            }
        }
    }
}

@Composable
private fun ComplianceChip(label: String, status: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        color = DarkGrayBackground,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp, color = TextSecondary, maxLines = 1)
            Text(status, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        }
    }
}
