package com.example.data.model

enum class CurrencyOption(val code: String, val symbol: String, val rateFromEur: Double) {
    EUR("EUR", "€", 1.000),
    GBP("GBP", "£", 0.854),
    USD("USD", "$", 1.086),
    SAR("SAR", "﷼", 4.072);

    fun convertFromEur(eurAmount: Double): Double = eurAmount * rateFromEur

    fun formatMillions(eurMillions: Double): String {
        val converted = convertFromEur(eurMillions)
        return "$symbol${String.format("%.2f", converted)}M"
    }

    fun formatAmount(eurAmount: Double): String {
        val converted = convertFromEur(eurAmount)
        return when {
            converted >= 1_000_000 -> "$symbol${String.format("%.2f", converted / 1_000_000.0)}M"
            converted >= 1_000 -> "$symbol${String.format("%,.0f", converted)}"
            else -> "$symbol${String.format("%.2f", converted)}"
        }
    }
}

data class NotebookCell(
    val id: String,
    val title: String,
    val language: String, // "Python 3.12" or "R 4.4"
    val code: String,
    val output: String,
    val executionTimeMs: Long,
    val isSuccess: Boolean,
    val graphType: GraphType? = null,
    val chartBars: List<Pair<String, Float>> = emptyList()
)

enum class GraphType {
    HISTOGRAM,
    RADAR,
    HEATMAP,
    CORRELATION
}

data class FeatureEngineeringFormula(
    val name: String,
    val category: String,
    val formulaLatex: String,
    val explanation: String,
    val pythonSnippet: String,
    val sampleValue: String
)

data class EdgeComputeNode(
    val nodeId: String,
    val name: String,
    val location: String,
    val status: String,
    val latencyMs: Int,
    val cpuUtilization: Float,
    val thermalCelsius: Int,
    val gpuInferenceTops: Float,
    val uplinkType: String,
    val packetsProcessedPerSec: Long
)

data class FanSegmentInsight(
    val segmentName: String,
    val fanCount: Int,
    val averageLtvUsd: Double,
    val propensityToBuyTicket: Float,
    val propensityToBuyMerch: Float,
    val preferredChannel: String,
    val topGeoLocation: String,
    val clusterX: Float, // 0..1 for scatter plot
    val clusterY: Float  // 0..1 for scatter plot
)

data class NdviGridPoint(
    val id: Int,
    val zone: String,
    val row: Int,
    val col: Int,
    val ndvi: Float,
    val moisture: Float,
    val compactionKpa: Float,
    val isIrrigating: Boolean = false
)

data class GnssSprintPoint(
    val playerName: String,
    val xNorm: Float, // 0..1 pitch length
    val yNorm: Float, // 0..1 pitch width
    val speedKmh: Float,
    val decelMs2: Float,
    val isHighIntensitySprint: Boolean
)

data class ColdChainShipment(
    val shipmentId: String,
    val cargoName: String,
    val origin: String,
    val destination: String,
    val currentTempC: Float,
    val targetRangeC: String,
    val progressPercent: Float,
    val etaUtc: String,
    val status: String
)

data class TacticalSandboxParams(
    val ppda: Float = 7.4f,               // 4.5 (extreme press) .. 14.0 (low block)
    val defensiveLineMeters: Float = 44f, // 25m .. 58m
    val possessionTilt: Float = 62f       // 35% .. 78%
) {
    val winProbability: Float
        get() {
            val pressBonus = ((12f - ppda) * 0.028f).coerceIn(-0.10f, 0.16f)
            val tiltBonus = ((possessionTilt - 50f) * 0.008f).coerceIn(-0.12f, 0.18f)
            val lineRisk = if (defensiveLineMeters > 52f) -0.04f else 0.03f
            return (0.46f + pressBonus + tiltBonus + lineRisk).coerceIn(0.18f, 0.82f)
        }

    val lossProbability: Float
        get() {
            val highLineExposure = ((defensiveLineMeters - 38f) * 0.006f).coerceIn(0f, 0.12f)
            return ((1f - winProbability) * 0.44f + highLineExposure * 0.35f).coerceIn(0.08f, 0.65f)
        }

    val drawProbability: Float
        get() = (1f - winProbability - lossProbability).coerceAtLeast(0.05f)

    val expectedGoalsFor: Float
        get() = (1.15f + (possessionTilt - 45f) * 0.032f + (10f - ppda) * 0.09f).coerceIn(0.6f, 3.6f)

    val expectedGoalsAgainst: Float
        get() = (0.72f + (defensiveLineMeters - 36f) * 0.025f - (possessionTilt - 50f) * 0.01f).coerceIn(0.35f, 2.4f)
}

enum class AgentStatus {
    IDLE,
    RUNNING,
    COMPLETED
}

data class SportsAgent(
    val id: String,
    val name: String,
    val role: String,
    val domain: String,
    val primaryTool: String,
    val status: AgentStatus = AgentStatus.IDLE,
    val lastSummary: String = "Standing by for mission dispatch.",
    val confidencePercent: Int = 96,
    val lastLatencyMs: Long = 0L
)

data class AgentExecutionLog(
    val id: String,
    val timestampUtc: String,
    val agentName: String,
    val phase: String, // "THOUGHT", "TOOL_CALL", "OBSERVATION"
    val message: String
)

data class SmvSponsorDetection(
    val brand: String,
    val placement: String,
    val confidence: Float,
    val boxX: Float,
    val boxY: Float,
    val boxW: Float,
    val boxH: Float,
    val rateEurPerSec: Double
)

data class DualWanState(
    val isFailoverActive: Boolean = false,
    val starlinkMbps: Int = 348,
    val fiberGbps: Float = 9.84f,
    val starlinkLatencyMs: Int = 18,
    val fiberLatencyMs: Int = 3,
    val lastSwitchReason: String = "Primary 10Gbps Optical Fiber healthy • Starlink LEO Hot-Standby"
)

data class SecurityAccessLog(
    val timestampUtc: String,
    val actor: String,
    val resource: String,
    val authMethod: String,
    val result: String
)

data class SkillDocument(
    val id: String,
    val title: String,
    val assetPath: String,
    val content: String
)

