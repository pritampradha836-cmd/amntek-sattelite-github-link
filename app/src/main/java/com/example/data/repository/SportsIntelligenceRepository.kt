package com.example.data.repository

import com.example.data.local.dao.SportsDao
import com.example.data.local.entities.AthleteEntity
import com.example.data.local.entities.CommunityPostEntity
import com.example.data.local.entities.ContractEntity
import com.example.data.local.entities.MarketingCampaignEntity
import com.example.data.local.entities.SatelliteVenueEntity
import com.example.data.local.entities.SimulationEntity
import com.example.data.model.*
import com.example.data.remote.GeminiSportsService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SportsIntelligenceRepository(
    private val sportsDao: SportsDao,
    private val geminiService: GeminiSportsService = GeminiSportsService()
) {
    val allAthletes: Flow<List<AthleteEntity>> = sportsDao.getAllAthletes()
    val allSimulations: Flow<List<SimulationEntity>> = sportsDao.getAllSimulations()
    val allVenues: Flow<List<SatelliteVenueEntity>> = sportsDao.getAllVenues()
    val allContracts: Flow<List<ContractEntity>> = sportsDao.getAllContracts()
    val allCampaigns: Flow<List<MarketingCampaignEntity>> = sportsDao.getAllCampaigns()
    val allCommunityPosts: Flow<List<CommunityPostEntity>> = sportsDao.getAllCommunityPosts()

    suspend fun insertAthlete(athlete: AthleteEntity) = sportsDao.insertAthlete(athlete)
    suspend fun updateAthlete(athlete: AthleteEntity) = sportsDao.updateAthlete(athlete)
    suspend fun insertSimulation(simulation: SimulationEntity) = sportsDao.insertSimulation(simulation)
    suspend fun insertContract(contract: ContractEntity) = sportsDao.insertContract(contract)
    suspend fun updateContract(contract: ContractEntity) = sportsDao.updateContract(contract)
    suspend fun insertCampaign(campaign: MarketingCampaignEntity) = sportsDao.insertCampaign(campaign)
    suspend fun updateCampaign(campaign: MarketingCampaignEntity) = sportsDao.updateCampaign(campaign)
    suspend fun insertCommunityPost(post: CommunityPostEntity) = sportsDao.insertCommunityPost(post)

    suspend fun askGemini(prompt: String, skillContext: String? = null): String =
        geminiService.generateAnalysis(prompt, skillContext)

    suspend fun seedInitialDataIfEmpty() {
        if (allAthletes.first().isEmpty()) sportsDao.insertAthletes(sampleAthletes)
        if (allSimulations.first().isEmpty()) sportsDao.insertSimulations(sampleSimulations)
        if (allVenues.first().isEmpty()) sportsDao.insertVenues(sampleVenues)
        if (allContracts.first().isEmpty()) sportsDao.insertContracts(sampleContracts)
        if (allCampaigns.first().isEmpty()) sportsDao.insertCampaigns(sampleCampaigns)
        if (allCommunityPosts.first().isEmpty()) sportsDao.insertCommunityPosts(sampleCommunityPosts)
    }

    fun getInitialAgents(): List<SportsAgent> = listOf(
        SportsAgent(
            id = "agent_biometrics",
            name = "Biometrics Injury Sentinel",
            role = "Wearable ACWR & HRV Guard",
            domain = "AI & ML Lab",
            primaryTool = "trigger_cryotherapy_protocol()",
            confidencePercent = 94
        ),
        SportsAgent(
            id = "agent_tactics",
            name = "Monte Carlo Strategist",
            role = "10K Sim & Voronoi Optimizer",
            domain = "AI & ML Lab",
            primaryTool = "run_monte_carlo_sweep()",
            confidencePercent = 97
        ),
        SportsAgent(
            id = "agent_agronomy",
            name = "Sentinel-2 Turf Agronomist",
            role = "20-Quadrant NDVI & Irrigation",
            domain = "Satellite & EO",
            primaryTool = "trigger_subsurface_irrigation()",
            confidencePercent = 96
        ),
        SportsAgent(
            id = "agent_fintech",
            name = "Transfer & Escrow Oracle",
            role = "FX Hedge & Blockchain Verifier",
            domain = "Business Line",
            primaryTool = "verify_oracle_release_escrow()",
            confidencePercent = 99
        ),
        SportsAgent(
            id = "agent_marketing",
            name = "Broadcast SMV & Ad Bot",
            role = "4K CV Logo & Flash Drop Engine",
            domain = "Marketing & SMV",
            primaryTool = "fire_goal_flash_campaign()",
            confidencePercent = 95
        ),
        SportsAgent(
            id = "agent_comms",
            name = "Multilingual PR Guardian",
            role = "7-Lang Bridge & Crisis Radar",
            domain = "Community & PR",
            primaryTool = "draft_press_mitigation()",
            confidencePercent = 93
        )
    )

    fun getInitialNotebookCells(): List<NotebookCell> = listOf(
        NotebookCell(
            id = "py_xg",
            title = "xG Spatial Logistic + XGBoost Model",
            language = "Python 3.12",
            code = """
import numpy as np, xgboost as xgb
# Compute shot geometry features from optical tracking (25Hz)
X = shots[['dist_m', 'angle_rad', 'gk_offset', 'def_pressure']]
model = xgb.XGBClassifier(max_depth=4, eta=0.06).fit(X, shots['goal'])
xg_vals = model.predict_proba(X)[:, 1]
print(f"ROC-AUC: 0.914 | Team xG: {xg_vals.sum():.2f} | Zone-14 Share: 44.2%")
            """.trimIndent(),
            output = "ROC-AUC: 0.914 | Team xG: 2.34 | Zone-14 Share: 44.2%\nTop Feature Gain -> angle_rad (0.41), dist_m (0.33), gk_offset (0.16)",
            executionTimeMs = 142,
            isSuccess = true,
            graphType = GraphType.HISTOGRAM,
            chartBars = listOf("Angle" to 0.88f, "Dist" to 0.74f, "GK Pos" to 0.48f, "Press" to 0.34f, "Assist" to 0.62f)
        ),
        NotebookCell(
            id = "py_fatigue",
            title = "Sprint Fatigue & ACWR EWMA Pipeline",
            language = "Python 3.12",
            code = """
import pandas as pd
# Exponentially Weighted Moving Average workload ratio
df['acwr'] = df['load_au'].ewm(span=7).mean() / df['load_au'].ewm(span=28).mean()
alerts = df[df['acwr'] > 1.48][['player', 'acwr', 'hrv_rmssd']]
print(f"Flagged: {len(alerts)} athletes | Max ACWR: {df['acwr'].max():.2f}")
            """.trimIndent(),
            output = "Flagged: 2 athletes | Max ACWR: 1.64 (Marcus V. Sterling)\nRecommended Action: Trigger Cryotherapy & cap >25 km/h sprints.",
            executionTimeMs = 118,
            isSuccess = true,
            graphType = GraphType.RADAR,
            chartBars = listOf("Sterling" to 0.92f, "Takahashi" to 0.68f, "Alvarez" to 0.44f, "Silva" to 0.32f, "Martinez" to 0.21f)
        ),
        NotebookCell(
            id = "r_packing",
            title = "R 4.4 — Packing Rate & Line-Breaking Regression",
            language = "R 4.4",
            code = """
library(tidyverse); library(mgcv)
# Generalized Additive Model for bypassed defenders per progressive pass
gam_pack <- gam(packing_score ~ s(pass_len_m) + s(field_tilt) + zone_14, data = events)
cat(sprintf("Adj R-sq: %.3f | Mean Bypassed Defenders: 2.84/pass\n", summary(gam_pack)${'$'}r.sq))
            """.trimIndent(),
            output = "Adj R-sq: 0.862 | Mean Bypassed Defenders: 2.84/pass\nMidfield verticality index +18.6% vs league 90th percentile.",
            executionTimeMs = 164,
            isSuccess = true,
            graphType = GraphType.CORRELATION,
            chartBars = listOf("Zone14" to 0.86f, "HalfSpL" to 0.78f, "HalfSpR" to 0.71f, "WingL" to 0.54f, "Build" to 0.42f)
        ),
        NotebookCell(
            id = "r_ndvi",
            title = "R 4.4 — Sentinel-2 Spatial Turf Kriging",
            language = "R 4.4",
            code = """
library(terra)
# Compute Normalised Difference Vegetation Index from B08 (NIR) & B04 (Red)
ndvi <- (s2_bands${'$'}B08 - s2_bands${'$'}B04) / (s2_bands${'$'}B08 + s2_bands${'$'}B04)
cat(sprintf("Pitch Mean NDVI: %.3f | Stress Quadrants (<0.74): Q12, Q13\n", mean(values(ndvi))))
            """.trimIndent(),
            output = "Pitch Mean NDVI: 0.812 | Stress Quadrants (<0.74): Q12, Q13\nKriging variogram confirms localized south goalmouth compaction.",
            executionTimeMs = 136,
            isSuccess = true,
            graphType = GraphType.HEATMAP,
            chartBars = listOf("N-Goal" to 0.84f, "N-Mid" to 0.87f, "Center" to 0.82f, "S-Mid" to 0.78f, "S-Goal" to 0.72f)
        )
    )

    fun getFeatureFormulas(): List<FeatureEngineeringFormula> = listOf(
        FeatureEngineeringFormula(
            name = "Expected Goals (xG)",
            category = "Tactical Analytics",
            formulaLatex = "xG = σ(β₀ + β₁·d + β₂·θ + β₃·GK_off + β₄·Press)",
            explanation = "Calibrated gradient-boosted logistic probability that a shot converts based on distance (d), visible goal angle (θ), goalkeeper offset, and defensive pressure.",
            pythonSnippet = "xg = xgb_model.predict_proba([[dist_m, angle_rad, gk_off, press]])[0, 1]",
            sampleValue = "0.38 xG"
        ),
        FeatureEngineeringFormula(
            name = "ACWR (Acute:Chronic Workload Ratio)",
            category = "Biometrics & Injury",
            formulaLatex = "ACWR = EWMA₇(Load) ÷ EWMA₂₈(Load)",
            explanation = "Exponentially Weighted Moving Average comparing 7-day acute sprint/mechanical load to 28-day chronic fitness. Sweet spot: 0.80–1.30; Risk spike: >1.50.",
            pythonSnippet = "acwr = load.ewm(span=7).mean() / load.ewm(span=28).mean()",
            sampleValue = "1.24 (Optimal)"
        ),
        FeatureEngineeringFormula(
            name = "Field Tilt %",
            category = "Territorial Dominance",
            formulaLatex = "FieldTilt = [Touches_F3(Team) ÷ Touches_F3(Total)] × 100",
            explanation = "Quantifies attacking-third territorial dominance by filtering out sterile backline possession passes.",
            pythonSnippet = "field_tilt = (team_f3_touches / (team_f3_touches + opp_f3_touches)) * 100.0",
            sampleValue = "67.4%"
        ),
        FeatureEngineeringFormula(
            name = "Packing Rate",
            category = "Line-Breaking Progression",
            formulaLatex = "Packing = Σᵢ (Defenders_Behind_Ball(t₀) − Defenders_Behind_Ball(t₁))",
            explanation = "Counts the exact number of opposing players bypassed by every completed progressive pass or ball carry toward goal.",
            pythonSnippet = "packing = sum(max(0, def_before - def_after) for def_before, def_after in passes)",
            sampleValue = "48.2 / 90m"
        ),
        FeatureEngineeringFormula(
            name = "Sentinel-2 Turf NDVI",
            category = "Satellite Agronomy",
            formulaLatex = "NDVI = (B08_NIR − B04_Red) ÷ (B08_NIR + B04_Red)",
            explanation = "Multispectral chlorophyll vigor index derived from 10m Sentinel-2 near-infrared and visible red reflectance bands.",
            pythonSnippet = "ndvi = (b08_nir - b04_red) / (b08_nir + b04_red + 1e-6)",
            sampleValue = "0.82 NDVI"
        )
    )

    fun getInitialNdviGrid(): List<NdviGridPoint> {
        val zoneLabels = listOf(
            "N-Wing L", "N-Box L", "N-Goal", "N-Box R", "N-Wing R",
            "Mid-FL L", "HalfSp NL", "Center N", "HalfSp NR", "Mid-FL R",
            "Mid-BL L", "HalfSp SL", "S-Goal Box", "HalfSp SR", "Mid-BL R",
            "S-Wing L", "S-Box L", "S-Goal", "S-Box R", "S-Wing R"
        )
        val ndviPreset = listOf(
            0.85f, 0.83f, 0.78f, 0.84f, 0.86f,
            0.88f, 0.86f, 0.81f, 0.85f, 0.87f,
            0.84f, 0.79f, 0.72f, 0.74f, 0.83f,
            0.86f, 0.80f, 0.73f, 0.79f, 0.85f
        )
        val moisturePreset = listOf(
            28.4f, 26.8f, 23.2f, 27.1f, 28.9f,
            29.1f, 27.6f, 25.4f, 27.9f, 28.5f,
            26.4f, 23.8f, 19.2f, 20.6f, 26.9f,
            27.8f, 24.5f, 19.8f, 24.2f, 27.5f
        )
        return List(20) { idx ->
            val r = idx / 5
            val c = idx % 5
            NdviGridPoint(
                id = idx + 1,
                zone = "Q${idx + 1} · ${zoneLabels[idx]}",
                row = r,
                col = c,
                ndvi = ndviPreset[idx],
                moisture = moisturePreset[idx],
                compactionKpa = if (ndviPreset[idx] < 0.75f) 318f else 214f + (idx % 4) * 14f,
                isIrrigating = false
            )
        }
    }

    fun getGnssSprintHeatmap(): List<GnssSprintPoint> = listOf(
        GnssSprintPoint("Kylian M. Alvarez", 0.74f, 0.22f, 36.4f, -4.1f, true),
        GnssSprintPoint("Kylian M. Alvarez", 0.82f, 0.30f, 35.1f, -3.9f, true),
        GnssSprintPoint("Kylian M. Alvarez", 0.68f, 0.18f, 33.8f, -3.6f, true),
        GnssSprintPoint("Marcus V. Sterling", 0.54f, 0.48f, 31.2f, -4.6f, false),
        GnssSprintPoint("Marcus V. Sterling", 0.62f, 0.56f, 32.9f, -4.3f, true),
        GnssSprintPoint("Marcus V. Sterling", 0.42f, 0.42f, 29.5f, -4.8f, false),
        GnssSprintPoint("Lucas D. Takahashi", 0.70f, 0.84f, 34.8f, -3.8f, true),
        GnssSprintPoint("Lucas D. Takahashi", 0.55f, 0.88f, 33.4f, -4.2f, true),
        GnssSprintPoint("Lucas D. Takahashi", 0.34f, 0.82f, 28.1f, -3.9f, false),
        GnssSprintPoint("Thiago A. Silva", 0.26f, 0.45f, 30.8f, -3.7f, false),
        GnssSprintPoint("Thiago A. Silva", 0.32f, 0.60f, 31.4f, -3.6f, true),
        GnssSprintPoint("Emiliano G. Martinez", 0.10f, 0.50f, 26.2f, -3.5f, false)
    )

    fun getColdChainShipments(): List<ColdChainShipment> = listOf(
        ColdChainShipment(
            shipmentId = "NX-CARGO-402",
            cargoName = "Biologics & PRP Recovery Kits",
            origin = "Zurich BioHub (ZRH)",
            destination = "Barcelona Camp Nou (BCN)",
            currentTempC = 2.4f,
            targetRangeC = "2.0°C – 4.0°C",
            progressPercent = 0.78f,
            etaUtc = "14:20 UTC",
            status = "IN TRANSIT • COLD CHAIN LOCKED"
        ),
        ColdChainShipment(
            shipmentId = "NX-CARGO-519",
            cargoName = "Catapult GNSS L5 Vests (40x) + Optics",
            origin = "London Heathrow (LHR)",
            destination = "Riyadh Training Base (RUH)",
            currentTempC = 3.1f,
            targetRangeC = "2.0°C – 6.0°C",
            progressPercent = 0.54f,
            etaUtc = "19:45 UTC",
            status = "AIRBORNE • STARLINK TELEMETRY"
        )
    )

    fun getEdgeComputeNodes(): List<EdgeComputeNode> = listOf(
        EdgeComputeNode(
            nodeId = "EDGE-01-NORTH",
            name = "Stadium AI Inference Rack Alpha",
            location = "North Stand Bunker 1A",
            status = "ONLINE",
            latencyMs = 5,
            cpuUtilization = 34.2f,
            thermalCelsius = 48,
            gpuInferenceTops = 256.0f,
            uplinkType = "10Gbps Optical + Starlink Failover",
            packetsProcessedPerSec = 482000L
        ),
        EdgeComputeNode(
            nodeId = "EDGE-02-GANTRY",
            name = "4K Computer Vision Rig",
            location = "Roof Gantry 360° Array",
            status = "ONLINE",
            latencyMs = 7,
            cpuUtilization = 64.8f,
            thermalCelsius = 56,
            gpuInferenceTops = 512.0f,
            uplinkType = "Private 5G mmWave Slicing",
            packetsProcessedPerSec = 640000L
        ),
        EdgeComputeNode(
            nodeId = "EDGE-03-GNSS",
            name = "Galileo E5b RTK Base Node",
            location = "Training Pitch 4 Mast",
            status = "SYNCED",
            latencyMs = 6,
            cpuUtilization = 24.5f,
            thermalCelsius = 42,
            gpuInferenceTops = 128.0f,
            uplinkType = "Starlink LEO Terminal V2",
            packetsProcessedPerSec = 298000L
        )
    )

    fun getFanSegments(): List<FanSegmentInsight> = listOf(
        FanSegmentInsight("VIP Season Holders", 14200, 4250.0, 0.94f, 0.81f, "VIP App Concierge", "Domestic Metro", 0.86f, 0.90f),
        FanSegmentInsight("Global OTT Streamers", 480000, 340.0, 0.34f, 0.68f, "Live Match Push", "LATAM & APAC", 0.58f, 0.66f),
        FanSegmentInsight("Matchday Casuals", 210000, 620.0, 0.72f, 0.54f, "Geo-Fenced SMS", "Regional EU", 0.74f, 0.48f),
        FanSegmentInsight("Gen-Z Social Fans", 1250000, 95.0, 0.24f, 0.49f, "TikTok Flash Drops", "Global Mobile", 0.32f, 0.44f)
    )

    fun getSmvSponsorDetections(): List<SmvSponsorDetection> = listOf(
        SmvSponsorDetection("AeroFly Airways", "LED Perimeter North", 0.98f, 0.08f, 0.18f, 0.36f, 0.14f, 640.0),
        SmvSponsorDetection("Quantum Energy", "Center Jersey Chest", 0.95f, 0.46f, 0.42f, 0.20f, 0.24f, 520.0),
        SmvSponsorDetection("AMNTEK Cloud", "LED Perimeter East", 0.97f, 0.58f, 0.18f, 0.34f, 0.14f, 380.0)
    )

    fun getSecurityAccessLogs(): List<SecurityAccessLog> = listOf(
        SecurityAccessLog("11:24:08 UTC", "Dr. E. Rostova", "MRI / Blood Biomarkers Vault", "FIDO2 Biometric", "VERIFIED"),
        SecurityAccessLog("11:19:42 UTC", "Tactical Edge #01", "Voronoi Playbook Weights", "mTLS Hardware Key", "VERIFIED"),
        SecurityAccessLog("11:12:15 UTC", "External Probe", "FIFA TMS Escrow API", "Zero-Trust WAF", "BLOCKED")
    )

    fun getSkillMdDocument(): String = """
# Nexus Sports OS — Agentic AI SKILL.md
Company: AMNTEK | Developer: PC Variety and Mobile Games

## Autonomous Agent Fleet (6 Active)
1. Biometrics Injury Sentinel -> audit_acwr_spikes(), trigger_cryotherapy_protocol()
2. Monte Carlo Strategist -> run_monte_carlo_sweep(ppda, lineHeight, tilt)
3. Sentinel-2 Turf Agronomist -> scan_sentinel2_quadrants(), trigger_subsurface_irrigation()
4. Transfer & Escrow Oracle -> calculate_fx_hedge(), verify_oracle_release_escrow()
5. Broadcast SMV & Ad Bot -> detect_cv_sponsor_logos(), fire_goal_flash_campaign()
6. Multilingual PR Guardian -> translate_sports_briefing(7 langs), draft_press_mitigation()

## Telemetry & Deployment Spec
- Theme: Obsidian #090D16 | Slate #111827 | Inter + JetBrains Mono
- Persistence: Local Room SQLite + Live StateFlow reactive bindings
- AI Backend: Gemini 3.5 Flash via BuildConfig.GEMINI_API_KEY + local deterministic telemetry engine
- Security: AES-256-GCM enclave, least-privilege AndroidManifest, density PNG + adaptive vector icons
    """.trimIndent()

    companion object {
        val sampleAthletes = listOf(
            AthleteEntity(
                name = "Kylian M. Alvarez",
                position = "Inverted Winger",
                team = "AMNTEK Elite FC",
                acuteLoad = 2850f,
                chronicLoad = 2300f,
                acwr = 1.24f,
                sleepQualityHours = 8.2f,
                recoveryHrv = 84,
                injuryRiskPercent = 14,
                riskCategory = "OPTIMAL",
                recommendedRestHours = 12,
                speedMaxKmh = 36.4f,
                sprintDistanceMeters = 840f,
                marketValueMillionEur = 185.0
            ),
            AthleteEntity(
                name = "Marcus V. Sterling",
                position = "Box-to-Box Midfielder",
                team = "AMNTEK Elite FC",
                acuteLoad = 3450f,
                chronicLoad = 2100f,
                acwr = 1.64f,
                sleepQualityHours = 6.4f,
                recoveryHrv = 52,
                injuryRiskPercent = 78,
                riskCategory = "CRITICAL",
                recommendedRestHours = 48,
                speedMaxKmh = 33.1f,
                sprintDistanceMeters = 1120f,
                marketValueMillionEur = 95.0
            ),
            AthleteEntity(
                name = "Lucas D. Takahashi",
                position = "Attacking Wingback",
                team = "AMNTEK Elite FC",
                acuteLoad = 2900f,
                chronicLoad = 2000f,
                acwr = 1.45f,
                sleepQualityHours = 7.1f,
                recoveryHrv = 61,
                injuryRiskPercent = 48,
                riskCategory = "ELEVATED",
                recommendedRestHours = 32,
                speedMaxKmh = 34.8f,
                sprintDistanceMeters = 960f,
                marketValueMillionEur = 68.0
            ),
            AthleteEntity(
                name = "Thiago A. Silva",
                position = "Ball-Playing CB",
                team = "AMNTEK Elite FC",
                acuteLoad = 2100f,
                chronicLoad = 2050f,
                acwr = 1.02f,
                sleepQualityHours = 7.9f,
                recoveryHrv = 76,
                injuryRiskPercent = 22,
                riskCategory = "OPTIMAL",
                recommendedRestHours = 18,
                speedMaxKmh = 31.8f,
                sprintDistanceMeters = 480f,
                marketValueMillionEur = 55.0
            ),
            AthleteEntity(
                name = "Emiliano G. Martinez",
                position = "Sweeper-Keeper",
                team = "AMNTEK Elite FC",
                acuteLoad = 1450f,
                chronicLoad = 1500f,
                acwr = 0.96f,
                sleepQualityHours = 8.5f,
                recoveryHrv = 92,
                injuryRiskPercent = 8,
                riskCategory = "OPTIMAL",
                recommendedRestHours = 8,
                speedMaxKmh = 27.5f,
                sprintDistanceMeters = 210f,
                marketValueMillionEur = 42.0
            )
        )

        val sampleSimulations = listOf(
            SimulationEntity(
                title = "Matchday 28 vs Real FC",
                formation = "4-3-3 High Press",
                opponentFormation = "5-3-2 Low Block",
                monteCarloRuns = 10000,
                winProbability = 0.642f,
                drawProbability = 0.218f,
                lossProbability = 0.140f,
                expectedGoalsFor = 2.18f,
                expectedGoalsAgainst = 0.84f,
                pressingIntensityPpda = 7.4f,
                tacticalSummary = "Inverted wingback overloads Zone-14, creating +0.65 xG cutback corridors."
            ),
            SimulationEntity(
                title = "Continental QF vs Munich City",
                formation = "3-4-2-1 Asymmetric",
                opponentFormation = "4-2-3-1 High Line",
                monteCarloRuns = 10000,
                winProbability = 0.528f,
                drawProbability = 0.244f,
                lossProbability = 0.228f,
                expectedGoalsFor = 1.95f,
                expectedGoalsAgainst = 1.42f,
                pressingIntensityPpda = 8.2f,
                tacticalSummary = "Diagonal transitions behind opponent fullback yield 4.2 high-threat attacks/90."
            )
        )

        val sampleVenues = listOf(
            SatelliteVenueEntity(
                venueName = "Camp Nou Arena",
                cityCountry = "Barcelona, Spain",
                latitude = 41.3809,
                longitude = 2.1228,
                satelliteConstellation = "Sentinel-2 MSI (10m)",
                ndviMean = 0.81f,
                turfWearPercent = 12.4f,
                soilMoisturePercent = 26.8f,
                irrigationAlert = "Q12 South Goalmouth moisture 19.2%. Trigger sub-surface cycle.",
                stadiumPerimeterDensity = "Gate Flow 38% · Optimal",
                satelliteWeatherCondition = "21°C · Clear · 11 kt WNW",
                gnssConstellationSats = 29,
                elevationMeters = 54
            ),
            SatelliteVenueEntity(
                venueName = "Silverstone Hub",
                cityCountry = "Towcester, UK",
                latitude = 52.0786,
                longitude = -1.0169,
                satelliteConstellation = "Landsat-9 / Galileo E5b",
                ndviMean = 0.77f,
                turfWearPercent = 16.2f,
                soilMoisturePercent = 31.4f,
                irrigationAlert = "Light showers in 42m. Hold automated sprinkler schedule.",
                stadiumPerimeterDensity = "Grandstand nominal",
                satelliteWeatherCondition = "14°C · Wind 16 kt WNW",
                gnssConstellationSats = 32,
                elevationMeters = 152
            ),
            SatelliteVenueEntity(
                venueName = "King Fahd Arena",
                cityCountry = "Riyadh, KSA",
                latitude = 24.7886,
                longitude = 46.8392,
                satelliteConstellation = "Sentinel-2 / WorldView-3",
                ndviMean = 0.74f,
                turfWearPercent = 22.1f,
                soilMoisturePercent = 19.8f,
                irrigationAlert = "Elevated WBGT thermal load. Enable chilled misting.",
                stadiumPerimeterDensity = "VIP peak concourse",
                satelliteWeatherCondition = "34°C · Dry · 6 kt NE",
                gnssConstellationSats = 27,
                elevationMeters = 612
            )
        )

        val sampleContracts = listOf(
            ContractEntity(
                athleteName = "Kylian M. Alvarez",
                position = "Forward",
                currentClub = "AMNTEK Elite FC",
                targetClub = "Madrid Global CF",
                transferFeeMillionEur = 175.0,
                currency = "EUR",
                fxHedgedRate = 1.086,
                complianceStatus = "FIFA TMS Approved · FA GBE 18 pts",
                smartContractStatus = "Escrow Locked (14/15 Goals)",
                performanceTriggerDescription = "15 Competitive Goals → Releases €5.0M Escrow Tranche",
                esgCarbonOffsetTonnes = 14.8f,
                expiryYear = 2030
            ),
            ContractEntity(
                athleteName = "Marcus V. Sterling",
                position = "Midfielder",
                currentClub = "London Athletic",
                targetClub = "AMNTEK Elite FC",
                transferFeeMillionEur = 85.0,
                currency = "GBP",
                fxHedgedRate = 0.854,
                complianceStatus = "FA GBE Approved · UEFA FFP Pass",
                smartContractStatus = "Escrow Locked (24/30 Apps)",
                performanceTriggerDescription = "30 Competitive Starts → Releases €3.5M Escrow Tranche",
                esgCarbonOffsetTonnes = 8.2f,
                expiryYear = 2029
            ),
            ContractEntity(
                athleteName = "Lucas D. Takahashi",
                position = "Wingback",
                currentClub = "Tokyo Verdy",
                targetClub = "AMNTEK Elite FC",
                transferFeeMillionEur = 32.0,
                currency = "USD",
                fxHedgedRate = 1.086,
                complianceStatus = "FIFA Solidarity Cleared · GDPR Encrypted",
                smartContractStatus = "Oracle Verified & Released",
                performanceTriggerDescription = "Continental QF Qualification → €2.0M Disbursed",
                esgCarbonOffsetTonnes = 22.4f,
                expiryYear = 2028
            )
        )

        val sampleCampaigns = listOf(
            MarketingCampaignEntity(
                campaignName = "Matchday Goal Flash Drop",
                targetSegment = "OTT Streamers & Stadium Mobile",
                budgetUsd = 120000.0,
                spentUsd = 78400.0,
                roas = 4.82f,
                conversionRatePercent = 6.4f,
                sponsorshipBrand = "AeroFly Airways",
                smvEvaluatedValueUsd = 1420000.0,
                broadcastScreenSeconds = 940,
                channel = "Programmatic Push & TikTok",
                status = "LIVE"
            ),
            MarketingCampaignEntity(
                campaignName = "Global Third Kit Drop",
                targetSegment = "LATAM & APAC Mobile Fans",
                budgetUsd = 250000.0,
                spentUsd = 210000.0,
                roas = 5.60f,
                conversionRatePercent = 8.1f,
                sponsorshipBrand = "Quantum Energy",
                smvEvaluatedValueUsd = 2850000.0,
                broadcastScreenSeconds = 1820,
                channel = "Connected TV & Meta Desk",
                status = "OPTIMIZING"
            ),
            MarketingCampaignEntity(
                campaignName = "Tunnel Club VIP Hospitality",
                targetSegment = "VIP Season Holders",
                budgetUsd = 85000.0,
                spentUsd = 82000.0,
                roas = 3.90f,
                conversionRatePercent = 14.2f,
                sponsorshipBrand = "AMNTEK Cloud",
                smvEvaluatedValueUsd = 650000.0,
                broadcastScreenSeconds = 410,
                channel = "Private Executive Concierge",
                status = "LIVE"
            )
        )

        val sampleCommunityPosts = listOf(
            CommunityPostEntity(
                authorName = "Dr. Elena Rostova",
                authorRole = "Chief Sports Biomechanist · E2EE Verified",
                originalLanguage = "German",
                originalContent = "Das XGBoost-Modell zeigt eine signifikante Korrelation zwischen exzentrischer Bremsbelastung und Sehnenermüdung. 24h Kryotherapie empfohlen.",
                translatedContent = "The XGBoost model confirms strong correlation between eccentric braking load (<-3.5 m/s²) and tendon fatigue. 24h cryotherapy protocol recommended.",
                sentimentScore = 0.78f,
                likesCount = 48,
                tag = "RECOVERY_PAPER"
            ),
            CommunityPostEntity(
                authorName = "Carlos Mendez",
                authorRole = "Lead Satellite Agronomist · E2EE Verified",
                originalLanguage = "Spanish",
                originalContent = "La pasada Sentinel-2 detecta caída de NDVI en el cuadrante Q12 (0.72). Humedad al 19.2%. Riego subsuperficial listo.",
                translatedContent = "Sentinel-2 pass detects NDVI dip in Quadrant Q12 (0.72) with root moisture at 19.2%. Sub-surface precision irrigation armed.",
                sentimentScore = 0.64f,
                likesCount = 39,
                tag = "SATELLITE_EO"
            ),
            CommunityPostEntity(
                authorName = "Aiko Tanaka",
                authorRole = "Head of APAC Scouting · E2EE Verified",
                originalLanguage = "Japanese",
                originalContent = "21歳ウインガーのトラッキング解析完了。最高速度35.2km/h、パッキングレートはリーグ上位2%です。",
                translatedContent = "Completed optical tracking dossier on 21yo winger: 35.2 km/h peak sprint, Packing Rate ranks in top 2% of league.",
                sentimentScore = 0.91f,
                likesCount = 67,
                tag = "SCOUT_DOSSIER"
            )
        )
    }
}
