package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entities.*
import com.example.data.model.*
import com.example.data.repository.SportsIntelligenceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class NavSection(val title: String, val shortLabel: String) {
    COMMAND_OVERVIEW("Command Overview", "Command"),
    AI_LAB("AI & ML Lab", "AI Lab"),
    SATELLITE_OPS("Satellite & EO", "Satellite"),
    BUSINESS_LINE("Business & FX", "Business"),
    MARKETING_DESK("Marketing & SMV", "Marketing"),
    COMMUNITY_FEED("Comms & PR", "Comms"),
    IT_INFRASTRUCTURE("IT & Edge Mesh", "IT Mesh")
}

data class AiCopilotState(
    val isOpen: Boolean = false,
    val query: String = "",
    val isGenerating: Boolean = false,
    val response: String = "",
    val activeAgentBadge: String = "Multi-Agent Orchestrator"
)

class SportsOSViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SportsIntelligenceRepository

    // Navigation & Global Telemetry Header State
    private val _currentSection = MutableStateFlow(NavSection.COMMAND_OVERVIEW)
    val currentSection: StateFlow<NavSection> = _currentSection.asStateFlow()

    private val _selectedCurrency = MutableStateFlow(CurrencyOption.EUR)
    val selectedCurrency: StateFlow<CurrencyOption> = _selectedCurrency.asStateFlow()

    private val _isMatchdayLive = MutableStateFlow(true)
    val isMatchdayLive: StateFlow<Boolean> = _isMatchdayLive.asStateFlow()

    private val _utcClock = MutableStateFlow(formatUtcTime())
    val utcClock: StateFlow<String> = _utcClock.asStateFlow()

    private val _toastBanner = MutableStateFlow<String?>(null)
    val toastBanner: StateFlow<String?> = _toastBanner.asStateFlow()

    private val _isQuickSearchOpen = MutableStateFlow(false)
    val isQuickSearchOpen: StateFlow<Boolean> = _isQuickSearchOpen.asStateFlow()

    // Room Data Streams
    val athletes: StateFlow<List<AthleteEntity>>
    val simulations: StateFlow<List<SimulationEntity>>
    val venues: StateFlow<List<SatelliteVenueEntity>>
    val contracts: StateFlow<List<ContractEntity>>
    val campaigns: StateFlow<List<MarketingCampaignEntity>>
    val communityPosts: StateFlow<List<CommunityPostEntity>>

    // AI Lab Interactive State
    private val _selectedAthlete = MutableStateFlow<AthleteEntity?>(null)
    val selectedAthlete: StateFlow<AthleteEntity?> = _selectedAthlete.asStateFlow()

    private val _notebookCells = MutableStateFlow<List<NotebookCell>>(emptyList())
    val notebookCells: StateFlow<List<NotebookCell>> = _notebookCells.asStateFlow()

    private val _isExecutingNotebook = MutableStateFlow<String?>(null)
    val isExecutingNotebook: StateFlow<String?> = _isExecutingNotebook.asStateFlow()

    private val _tacticalParams = MutableStateFlow(TacticalSandboxParams())
    val tacticalParams: StateFlow<TacticalSandboxParams> = _tacticalParams.asStateFlow()

    // Satellite & EO Interactive State (20 clickable quadrants)
    private val _ndviGrid = MutableStateFlow<List<NdviGridPoint>>(emptyList())
    val ndviGrid: StateFlow<List<NdviGridPoint>> = _ndviGrid.asStateFlow()

    private val _selectedNdviId = MutableStateFlow(13) // Q13 South Goal Box stressed quadrant
    val selectedNdviId: StateFlow<Int> = _selectedNdviId.asStateFlow()

    // Marketing Live Event & SMV Ticker State
    private val _liveSmvSeconds = MutableStateFlow(940)
    val liveSmvSeconds: StateFlow<Int> = _liveSmvSeconds.asStateFlow()

    private val _liveGoalDropsCount = MutableStateFlow(1)
    val liveGoalDropsCount: StateFlow<Int> = _liveGoalDropsCount.asStateFlow()

    private val _liveImpressions = MutableStateFlow(1_840_000L)
    val liveImpressions: StateFlow<Long> = _liveImpressions.asStateFlow()

    // Community & PR Crisis State
    private val _sentimentIndex = MutableStateFlow(78)
    val sentimentIndex: StateFlow<Int> = _sentimentIndex.asStateFlow()

    private val _pressDraftText = MutableStateFlow<String?>(null)
    val pressDraftText: StateFlow<String?> = _pressDraftText.asStateFlow()

    // IT Dual-WAN Failover State
    private val _dualWanState = MutableStateFlow(DualWanState())
    val dualWanState: StateFlow<DualWanState> = _dualWanState.asStateFlow()

    // Autonomous Multi-Agent Orchestrator State
    private val _agents = MutableStateFlow<List<SportsAgent>>(emptyList())
    val agents: StateFlow<List<SportsAgent>> = _agents.asStateFlow()

    private val _agentLogs = MutableStateFlow<List<AgentExecutionLog>>(emptyList())
    val agentLogs: StateFlow<List<AgentExecutionLog>> = _agentLogs.asStateFlow()

    private val _isOrchestratingAll = MutableStateFlow(false)
    val isOrchestratingAll: StateFlow<Boolean> = _isOrchestratingAll.asStateFlow()

    // AI Sports Copilot Drawer State
    private val _copilotState = MutableStateFlow(AiCopilotState())
    val copilotState: StateFlow<AiCopilotState> = _copilotState.asStateFlow()

    // Reference Datasets
    val featureFormulas: List<FeatureEngineeringFormula>
    val edgeNodes: List<EdgeComputeNode>
    val fanSegments: List<FanSegmentInsight>
    val gnssSprintPoints: List<GnssSprintPoint>
    val coldChainShipments: List<ColdChainShipment>
    val smvDetections: List<SmvSponsorDetection>
    val securityLogs: List<SecurityAccessLog>
    val skillDocuments: List<SkillDocument>
    val skillMdSpec: String

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SportsIntelligenceRepository(database.sportsDao())

        athletes = repository.allAthletes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        simulations = repository.allSimulations.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        venues = repository.allVenues.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        contracts = repository.allContracts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        campaigns = repository.allCampaigns.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        communityPosts = repository.allCommunityPosts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        featureFormulas = repository.getFeatureFormulas()
        edgeNodes = repository.getEdgeComputeNodes()
        fanSegments = repository.getFanSegments()
        gnssSprintPoints = repository.getGnssSprintHeatmap()
        coldChainShipments = repository.getColdChainShipments()
        smvDetections = repository.getSmvSponsorDetections()
        securityLogs = repository.getSecurityAccessLogs()

        skillDocuments = loadBundledSkills(application)
        skillMdSpec = skillDocuments.firstOrNull()?.content ?: repository.getSkillMdDocument()

        _notebookCells.value = repository.getInitialNotebookCells()
        _ndviGrid.value = repository.getInitialNdviGrid()
        _agents.value = repository.getInitialAgents()
        _agentLogs.value = listOf(
            AgentExecutionLog("init_1", formatUtcTime(), "Orchestrator", "OBSERVATION", "Loaded ${skillDocuments.size} SKILL.md specs (Master + 6 Agents) under AMNTEK / PC Variety & Mobile Games.")
        )

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        // Live UTC telemetry clock + broadcast SMV tick
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _utcClock.value = formatUtcTime()
                _liveSmvSeconds.value = _liveSmvSeconds.value + 1
            }
        }
    }

    private fun formatUtcTime(): String {
        val fmt = SimpleDateFormat("HH:mm:ss 'UTC'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date())
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastBanner.value = message
            delay(3200)
            if (_toastBanner.value == message) {
                _toastBanner.value = null
            }
        }
    }

    fun selectSection(section: NavSection) {
        _currentSection.value = section
    }

    fun cycleCurrency(option: CurrencyOption) {
        _selectedCurrency.value = option
        showToast("Global ledger switched to ${option.code} (${option.symbol})")
    }

    fun toggleMatchdayStatus() {
        _isMatchdayLive.value = !_isMatchdayLive.value
    }

    fun setQuickSearchOpen(open: Boolean) {
        _isQuickSearchOpen.value = open
    }

    // --- AI Lab Actions ---
    fun selectAthlete(athlete: AthleteEntity?) {
        _selectedAthlete.value = athlete
    }

    fun runNotebookCell(cellId: String) {
        viewModelScope.launch {
            _isExecutingNotebook.value = cellId
            delay(450)
            val latency = (118..168).random().toLong()
            _notebookCells.value = _notebookCells.value.map { cell ->
                if (cell.id == cellId) {
                    cell.copy(
                        executionTimeMs = latency,
                        output = "[${formatUtcTime()} · ${cell.language} · ${latency}ms]\n" +
                            cell.output.substringAfter("]\n")
                    )
                } else cell
            }
            _isExecutingNotebook.value = null
            showToast("Kernel executed cell ($latency ms)")
        }
    }

    fun updateTacticalParams(ppda: Float? = null, lineHeight: Float? = null, tilt: Float? = null) {
        val cur = _tacticalParams.value
        _tacticalParams.value = cur.copy(
            ppda = ppda ?: cur.ppda,
            defensiveLineMeters = lineHeight ?: cur.defensiveLineMeters,
            possessionTilt = tilt ?: cur.possessionTilt
        )
    }

    fun saveCurrentTacticalSimulation() {
        val p = _tacticalParams.value
        viewModelScope.launch {
            val sim = SimulationEntity(
                title = "Monte Carlo Sweep (PPDA ${String.format("%.1f", p.ppda)})",
                formation = "4-3-3 Line ${p.defensiveLineMeters.toInt()}m",
                opponentFormation = "5-3-2 Compact Mid-Block",
                monteCarloRuns = 10000,
                winProbability = p.winProbability,
                drawProbability = p.drawProbability,
                lossProbability = p.lossProbability,
                expectedGoalsFor = p.expectedGoalsFor,
                expectedGoalsAgainst = p.expectedGoalsAgainst,
                pressingIntensityPpda = p.ppda,
                tacticalSummary = "10,000 runs: ${(p.winProbability * 100).toInt()}% Win Prob, xG ${String.format("%.2f", p.expectedGoalsFor)} vs ${String.format("%.2f", p.expectedGoalsAgainst)}, Tilt ${p.possessionTilt.toInt()}%."
            )
            repository.insertSimulation(sim)
            showToast("Saved 10,000-iteration Monte Carlo run to lakehouse")
        }
    }

    fun triggerCryoRecovery(athlete: AthleteEntity) {
        viewModelScope.launch {
            val updated = athlete.copy(
                acwr = (athlete.acwr * 0.82f).coerceAtLeast(0.95f),
                recoveryHrv = (athlete.recoveryHrv + 16).coerceAtMost(98),
                injuryRiskPercent = (athlete.injuryRiskPercent - 28).coerceAtLeast(8),
                riskCategory = if (athlete.injuryRiskPercent - 28 <= 25) "OPTIMAL" else "ELEVATED",
                recommendedRestHours = (athlete.recommendedRestHours - 14).coerceAtLeast(6)
            )
            repository.updateAthlete(updated)
            _selectedAthlete.value = updated
            showToast("Cryotherapy Protocol logged for ${athlete.name} — Risk ↓ ${updated.injuryRiskPercent}%")
        }
    }

    // --- Satellite & NDVI Actions ---
    fun selectNdviQuadrant(id: Int) {
        _selectedNdviId.value = id
    }

    fun toggleQuadrantIrrigation(quadrantId: Int) {
        _ndviGrid.value = _ndviGrid.value.map { pt ->
            if (pt.id == quadrantId) {
                val turningOn = !pt.isIrrigating
                val boostedMoisture = if (turningOn) (pt.moisture + 6.8f).coerceAtMost(33.5f) else pt.moisture
                val boostedNdvi = if (turningOn) (pt.ndvi + 0.06f).coerceAtMost(0.89f) else pt.ndvi
                pt.copy(
                    isIrrigating = turningOn,
                    moisture = boostedMoisture,
                    ndvi = boostedNdvi
                )
            } else pt
        }
        val target = _ndviGrid.value.firstOrNull { it.id == quadrantId }
        if (target != null) {
            showToast(
                if (target.isIrrigating)
                    "Precision Irrigation ACTIVE on ${target.zone} → Moisture ${String.format("%.1f", target.moisture)}%"
                else
                    "Precision Irrigation paused on ${target.zone}"
            )
        }
    }

    // --- Business & Escrow Actions ---
    fun verifyOracleAndReleaseEscrow(contract: ContractEntity) {
        viewModelScope.launch {
            val nextStatus = if (contract.smartContractStatus.contains("Released")) {
                "Escrow Locked (Re-Auditing)"
            } else {
                "Oracle Verified & Released"
            }
            repository.updateContract(contract.copy(smartContractStatus = nextStatus))
            showToast("Blockchain Oracle updated ${contract.athleteName}: $nextStatus")
        }
    }

    // --- Marketing Event Trigger Actions ---
    fun simulateMatchdayEvent(eventTitle: String, impressionsBoost: Long, roasBoost: Float) {
        viewModelScope.launch {
            _liveGoalDropsCount.value = _liveGoalDropsCount.value + 1
            _liveImpressions.value = _liveImpressions.value + impressionsBoost
            val firstCamp = campaigns.value.firstOrNull()
            if (firstCamp != null) {
                repository.updateCampaign(
                    firstCamp.copy(
                        spentUsd = firstCamp.spentUsd + 12500.0,
                        roas = (firstCamp.roas + roasBoost).coerceAtMost(9.8f),
                        conversionRatePercent = (firstCamp.conversionRatePercent + 1.1f).coerceAtMost(24.0f),
                        status = "FLASH LIVE"
                    )
                )
            }
            showToast("Fired '$eventTitle' → +${impressionsBoost / 1000}k impressions · ROAS boosted!")
        }
    }

    // --- Community & PR Crisis Actions ---
    fun createCommunityPost(author: String, role: String, language: String, content: String, tag: String) {
        viewModelScope.launch {
            val post = CommunityPostEntity(
                authorName = author.ifBlank { "Lead Sports Scientist" },
                authorRole = "${role.ifBlank { "Performance Ops" }} · E2EE Verified",
                originalLanguage = language,
                originalContent = content,
                translatedContent = "[AI Sports Bridge · $language → EN] $content",
                sentimentScore = 0.84f,
                likesCount = 1,
                tag = tag
            )
            repository.insertCommunityPost(post)
            showToast("Encrypted dossier published to Sports Science Network")
        }
    }

    fun generateOfficialPressMitigation(topic: String) {
        viewModelScope.launch {
            _pressDraftText.value = "Drafting official press mitigation via Multilingual PR Guardian..."
            val draft = repository.askGemini("Draft a concise official club press mitigation statement regarding: $topic. Keep tone transparent, data-backed, and calm.")
            _pressDraftText.value = draft
            _sentimentIndex.value = (_sentimentIndex.value + 4).coerceAtMost(96)
        }
    }

    fun clearPressDraft() {
        _pressDraftText.value = null
    }

    // --- IT Dual-WAN Failover ---
    fun testAutomaticFailover() {
        val cur = _dualWanState.value
        val nextFailover = !cur.isFailoverActive
        _dualWanState.value = cur.copy(
            isFailoverActive = nextFailover,
            starlinkMbps = if (nextFailover) 412 else 348,
            fiberGbps = if (nextFailover) 0.0f else 9.84f,
            lastSwitchReason = if (nextFailover)
                "FAILOVER ACTIVE: Fiber cut simulated · Traffic routed to Starlink LEO in 14ms (0 dropped frames)"
            else
                "RESTORED: 10Gbps Optical Fiber primary active · Starlink LEO Hot-Standby"
        )
        showToast(if (nextFailover) "Dual-WAN Failover to Starlink LEO succeeded in 14ms" else "Restored primary 10Gbps Optical Fiber uplink")
    }

    // --- Autonomous Multi-Agent Orchestrator ---
    fun dispatchSingleAgent(agentId: String) {
        viewModelScope.launch {
            val agent = _agents.value.firstOrNull { it.id == agentId } ?: return@launch
            updateAgentStatus(agentId, AgentStatus.RUNNING)
            appendAgentLog(agent.name, "THOUGHT", "Scanning real-time telemetry buffers for ${agent.domain}...")
            delay(380)

            val observation = when (agentId) {
                "agent_biometrics" -> {
                    appendAgentLog(agent.name, "TOOL_CALL", "audit_acwr_spikes() → trigger_cryotherapy_protocol()")
                    val risky = athletes.value.maxByOrNull { it.injuryRiskPercent }
                    if (risky != null && risky.injuryRiskPercent > 30) {
                        triggerCryoRecovery(risky)
                        "Mitigated ACWR spike on ${risky.name}; injury risk reduced to ${(risky.injuryRiskPercent - 28).coerceAtLeast(8)}%."
                    } else {
                        "All 5 tracked athletes inside optimal ACWR envelope (0.80–1.30)."
                    }
                }
                "agent_tactics" -> {
                    appendAgentLog(agent.name, "TOOL_CALL", "run_monte_carlo_sweep(ppda=7.0, line=45m, tilt=66%)")
                    updateTacticalParams(ppda = 7.0f, lineHeight = 45f, tilt = 66f)
                    saveCurrentTacticalSimulation()
                    "Optimized pressing triggers: Win Prob ${(_tacticalParams.value.winProbability * 100).toInt()}%, xG ${String.format("%.2f", _tacticalParams.value.expectedGoalsFor)}."
                }
                "agent_agronomy" -> {
                    appendAgentLog(agent.name, "TOOL_CALL", "scan_sentinel2_quadrants() → trigger_subsurface_irrigation(Q13)")
                    val stressed = _ndviGrid.value.minByOrNull { it.ndvi }
                    if (stressed != null && !stressed.isIrrigating) {
                        toggleQuadrantIrrigation(stressed.id)
                        "Engaged sub-surface irrigation on ${stressed.zone}; moisture boosted +6.8%."
                    } else {
                        "All 20 Sentinel-2 quadrants within healthy chlorophyll vigor (≥0.78 NDVI)."
                    }
                }
                "agent_fintech" -> {
                    appendAgentLog(agent.name, "TOOL_CALL", "verify_oracle_release_escrow() & fx_forward_check()")
                    val locked = contracts.value.firstOrNull { it.smartContractStatus.contains("Locked") }
                    if (locked != null) {
                        verifyOracleAndReleaseEscrow(locked)
                        "Verified milestone oracle for ${locked.athleteName}; EUR/GBP forward locked at 0.854."
                    } else {
                        "All active smart-contract escrows verified and FX-hedged."
                    }
                }
                "agent_marketing" -> {
                    appendAgentLog(agent.name, "TOOL_CALL", "detect_cv_sponsor_logos() → fire_goal_flash_campaign(88')")
                    simulateMatchdayEvent("Agentic Goal Flash (88')", 240_000L, 0.45f)
                    "4K CV confirmed 3 active sponsor bounding boxes; fired flash campaign (+240k impressions)."
                }
                else -> {
                    appendAgentLog(agent.name, "TOOL_CALL", "scan_sentiment_radar() → translate_briefing(7 langs)")
                    _sentimentIndex.value = (_sentimentIndex.value + 2).coerceAtMost(95)
                    "Sentiment radar steady at +${_sentimentIndex.value}; 7-language tactical bridge synchronized."
                }
            }

            delay(260)
            val latency = (128..284).random().toLong()
            updateAgentStatus(agentId, AgentStatus.COMPLETED, observation, latency)
            appendAgentLog(agent.name, "OBSERVATION", "$observation (${latency}ms)")
        }
    }

    fun orchestrateAllAgents() {
        if (_isOrchestratingAll.value) return
        viewModelScope.launch {
            _isOrchestratingAll.value = true
            appendAgentLog("Orchestrator", "THOUGHT", "Initiating autonomous 6-agent cross-domain Mission Control sweep...")
            for (agent in _agents.value) {
                dispatchSingleAgent(agent.id)
                delay(720)
            }
            appendAgentLog("Orchestrator", "OBSERVATION", "All 6 agents synchronized across Biometrics, Tactics, Satellite, Business, SMV & PR.")
            _isOrchestratingAll.value = false
            showToast("Autonomous 6-Agent Mission Sweep completed!")
        }
    }

    private fun updateAgentStatus(id: String, status: AgentStatus, summary: String? = null, latency: Long? = null) {
        _agents.value = _agents.value.map { a ->
            if (a.id == id) a.copy(
                status = status,
                lastSummary = summary ?: a.lastSummary,
                lastLatencyMs = latency ?: a.lastLatencyMs
            ) else a
        }
    }

    private fun appendAgentLog(agentName: String, phase: String, message: String) {
        val log = AgentExecutionLog(
            id = "${System.currentTimeMillis()}_${(100..999).random()}",
            timestampUtc = formatUtcTime(),
            agentName = agentName,
            phase = phase,
            message = message
        )
        _agentLogs.value = (listOf(log) + _agentLogs.value).take(24)
    }

    // --- AI Sports Copilot Drawer ---
    fun openCopilotWithPrompt(presetPrompt: String = "", agentBadge: String = "Multi-Agent Orchestrator") {
        _copilotState.value = _copilotState.value.copy(
            isOpen = true,
            query = presetPrompt,
            activeAgentBadge = agentBadge,
            response = if (presetPrompt.isNotEmpty()) "" else _copilotState.value.response
        )
        if (presetPrompt.isNotEmpty()) {
            executeCopilotQuery(presetPrompt)
        }
    }

    fun closeCopilot() {
        _copilotState.value = _copilotState.value.copy(isOpen = false)
    }

    fun updateCopilotQuery(newQuery: String) {
        _copilotState.value = _copilotState.value.copy(query = newQuery)
    }

    private fun loadBundledSkills(application: Application): List<SkillDocument> {
        val definitions = listOf(
            Triple("master", "Master SKILL.md", "SKILL.md"),
            Triple("agent_biometrics", "Biometrics", "skills/biometrics-sentinel/SKILL.md"),
            Triple("agent_tactics", "Tactics", "skills/tactical-strategist/SKILL.md"),
            Triple("agent_agronomy", "Agronomy", "skills/satellite-agronomist/SKILL.md"),
            Triple("agent_fintech", "Transfer Oracle", "skills/transfer-oracle/SKILL.md"),
            Triple("agent_marketing", "SMV & Ads", "skills/broadcast-smv-bot/SKILL.md"),
            Triple("agent_comms", "PR Guardian", "skills/pr-crisis-guardian/SKILL.md")
        )
        return definitions.map { (id, title, path) ->
            val content = try {
                application.assets.open(path).bufferedReader().use { it.readText() }
            } catch (_: Exception) {
                repository.getSkillMdDocument()
            }
            SkillDocument(id = id, title = title, assetPath = path, content = content)
        }
    }

    fun executeCopilotQuery(prompt: String = _copilotState.value.query) {
        if (prompt.isBlank()) return
        val lower = prompt.lowercase()
        val (routedAgent, skillId) = when {
            lower.contains("acwr") || lower.contains("injury") || lower.contains("cryo") ->
                "Biometrics Injury Sentinel" to "agent_biometrics"
            lower.contains("ndvi") || lower.contains("irrigation") || lower.contains("turf") ->
                "Sentinel-2 Turf Agronomist" to "agent_agronomy"
            lower.contains("amortization") || lower.contains("transfer") || lower.contains("fx") ->
                "Transfer & Escrow Oracle" to "agent_fintech"
            lower.contains("tactic") || lower.contains("ppda") || lower.contains("voronoi") ->
                "Monte Carlo Strategist" to "agent_tactics"
            lower.contains("smv") || lower.contains("ad") || lower.contains("goal") ->
                "Broadcast SMV & Ad Bot" to "agent_marketing"
            lower.contains("press") || lower.contains("crisis") || lower.contains("translate") ->
                "Multilingual PR Guardian" to "agent_comms"
            else -> "Multi-Agent Orchestrator" to "master"
        }

        val activeSkill = skillDocuments.firstOrNull { it.id == skillId }?.content ?: skillMdSpec

        viewModelScope.launch {
            _copilotState.value = _copilotState.value.copy(
                isGenerating = true,
                response = "",
                activeAgentBadge = routedAgent
            )
            appendAgentLog(routedAgent, "TOOL_CALL", "Loaded $skillId SKILL.md · Query: ${prompt.take(48)}")
            val result = repository.askGemini(prompt, activeSkill)
            _copilotState.value = _copilotState.value.copy(
                isGenerating = false,
                response = result
            )
            appendAgentLog(routedAgent, "OBSERVATION", "Delivered SKILL.md-grounded Copilot telemetry synthesis.")
        }
    }
}
