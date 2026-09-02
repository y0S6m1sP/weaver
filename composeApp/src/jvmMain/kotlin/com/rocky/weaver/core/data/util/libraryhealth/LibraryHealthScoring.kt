package com.rocky.weaver.core.data.util.libraryhealth

import com.rocky.weaver.core.model.RiskLevel
import kotlin.math.roundToInt

data class ScoreCard(
    val score: Int,
    val riskLevel: RiskLevel
)

object LibraryHealthScoring {
    private const val WEIGHT_OVERALL_V1 = 0.25
    private const val WEIGHT_OVERALL_V2 = 0.15
    private const val WEIGHT_OVERALL_V3 = 0.10
    private const val WEIGHT_OVERALL_V4 = 0.50

    private val vector1TtfBands = listOf(
        15.0 to 100,
        30.0 to 80,
        90.0 to 60,
        180.0 to 40,
        365.0 to 20
    )
    private val vector2ActivityBands = listOf(
        3L to 100,
        6L to 80,
        12L to 60,
        18L to 40,
        24L to 20
    )
    fun scoreVector1(averageTtfDays: Double?): Int {
        val score = if (averageTtfDays == null) 50 else clamp(lookupBand(averageTtfDays, vector1TtfBands))
        println("[V1 Score] avgTTF=${averageTtfDays ?: "null"}d → $score")
        return score
    }

    fun scoreVector2(monthsSinceUpdate: Long?): Int {
        val score = if (monthsSinceUpdate == null) 50 else clamp(lookupBand(monthsSinceUpdate, vector2ActivityBands))
        println("[V2 Score] monthsSinceUpdate=${monthsSinceUpdate ?: "null"} → $score")
        return score
    }

    fun scoreVector3(forecastNextMonth: Double): Int {
        val score = clamp(when {
            forecastNextMonth <= 0.0  -> 100
            forecastNextMonth <= 0.25 -> 80
            forecastNextMonth <= 0.5  -> 60
            forecastNextMonth <= 1.0  -> 40
            forecastNextMonth <= 2.0  -> 20
            else                      -> 0
        })
        println("[V3 Score] forecast=$forecastNextMonth → $score")
        return score
    }

    fun scoreVector4(worstRisk: Double?): Int {
        val score = when {
            worstRisk == null -> 100
            worstRisk <= 0.0  -> 100
            worstRisk <= 0.2  -> 80
            worstRisk <= 0.4  -> 60
            worstRisk <= 0.6  -> 40
            worstRisk <= 0.8  -> 20
            else              -> 0
        }
        println("[V4 Score] worstRisk=${worstRisk ?: "null"} → $score")
        return score
    }

    fun scoreOverall(vector1: Int, vector2: Int, vector3: Int, vector4: Int): ScoreCard {
        val score = clamp(
            (vector1 * WEIGHT_OVERALL_V1 + vector2 * WEIGHT_OVERALL_V2 +
             vector3 * WEIGHT_OVERALL_V3 + vector4 * WEIGHT_OVERALL_V4).roundToInt()
        )
        val riskLevel = when {
            score >= 80 -> RiskLevel.LOW
            score >= 60 -> RiskLevel.MEDIUM
            score >= 40 -> RiskLevel.HIGH
            else -> RiskLevel.CRITICAL
        }
        return ScoreCard(score, riskLevel)
    }

    fun explainVector1(averageTtfDays: Double?): List<String> = buildList {
        if (averageTtfDays == null) {
            add("Avg TTF: No data → default 50 pts")
        } else {
            val score = lookupBand(averageTtfDays, vector1TtfBands)
            val band = when {
                averageTtfDays <= 15.0  -> "≤ 15 days"
                averageTtfDays <= 30.0  -> "≤ 30 days"
                averageTtfDays <= 90.0  -> "≤ 90 days"
                averageTtfDays <= 180.0 -> "≤ 180 days"
                averageTtfDays <= 365.0 -> "≤ 365 days"
                else                    -> "> 365 days"
            }
            add("Avg TTF: ${"%.1f".format(averageTtfDays)} days")
            add("${"%.1f".format(averageTtfDays)} → band '$band' → $score pts")
        }
        add(""); add("Band table:")
        add("  ≤ 15 days → 100"); add("  ≤ 30 days → 80")
        add("  ≤ 90 days → 60"); add("  ≤ 180 days → 40")
        add("  ≤ 365 days → 20"); add("  > 365 days → 0")
        add("  No data → 50")
    }

    fun explainVector2(
        monthsSinceUpdate: Long?,
        lastUpdateTimestamp: String?
    ): List<String> = buildList {
        val score = if (monthsSinceUpdate == null) 50 else lookupBand(monthsSinceUpdate, vector2ActivityBands)
        val band = when {
            monthsSinceUpdate == null -> "No data"
            monthsSinceUpdate <= 3L  -> "≤ 3 months"
            monthsSinceUpdate <= 6L  -> "≤ 6 months"
            monthsSinceUpdate <= 12L -> "≤ 12 months"
            monthsSinceUpdate <= 18L -> "≤ 18 months"
            monthsSinceUpdate <= 24L -> "≤ 24 months"
            else                     -> "> 24 months"
        }
        if (monthsSinceUpdate != null) {
            add("Last update: ${lastUpdateTimestamp?.take(10)} ($monthsSinceUpdate months ago)")
            add("$monthsSinceUpdate months → band '$band' → $score pts")
        } else {
            add("Last update: N/A → default $score pts")
        }
        add(""); add("Band table:")
        add("  ≤ 3mo → 100  ≤ 6mo → 80  ≤ 12mo → 60")
        add("  ≤ 18mo → 40  ≤ 24mo → 20  > 24mo → 0")
        add("  No data → 50")
    }

    fun explainVector3(
        forecastNextMonth: Double,
        knownVulnerabilities: Int,
        smoothedDemand: Double = 0.0,
        smoothedIntervalMonths: Double = 0.0,
        observedEventCount: Int = 0,
        historyMonths: Int = 0
    ): List<String> = buildList {
        val score = scoreVector3(forecastNextMonth)
        val band = when {
            forecastNextMonth <= 0.0  -> "≤ 0.0"
            forecastNextMonth <= 0.25 -> "≤ 0.25"
            forecastNextMonth <= 0.5  -> "≤ 0.5"
            forecastNextMonth <= 1.0  -> "≤ 1.0"
            forecastNextMonth <= 2.0  -> "≤ 2.0"
            else                      -> "> 2.0"
        }
        add("Known CVEs: $knownVulnerabilities")
        if (historyMonths > 0) add("History: ${historyMonths} months  |  Non-zero months: $observedEventCount")
        add("")
        add("Croston SBA  (α = 0.1):")
        add("  yₜ = CVE count in non-zero month")
        add("  qₜ = months since previous non-zero month")
        add("")
        if (observedEventCount == 0) {
            add("No CVE events observed → forecast = 0.0")
        } else {
            add("  ẑ (smoothed demand)   = ${"%.4f".format(smoothedDemand)}")
            add("  v̂ (smoothed interval) = ${"%.4f".format(smoothedIntervalMonths)} months")
            add("")
            add("SBA forecast (bias-corrected):")
            add("  ŷ = (1 - α/2) × ẑ / v̂")
            add("    = 0.95 × ${"%.4f".format(smoothedDemand)} / ${"%.4f".format(smoothedIntervalMonths)}")
            add("    = ${"%.4f".format(forecastNextMonth)} CVEs/month")
        }
        add("")
        add("${"%.4f".format(forecastNextMonth)} → band '$band' → $score pts"); add("")
        add("Band table:")
        add("  ≤ 0.0 → 100  ≤ 0.25 → 80  ≤ 0.5 → 60")
        add("  ≤ 1.0 → 40   ≤ 2.0 → 20   > 2.0 → 0")
    }

    fun explainVector4(
        worstRisk: Double?,
        worstCvssScore: Double?,
        highestReachabilityLevel: Int?,
        worstVulnId: String? = null
    ): List<String> = buildList {
        val score = scoreVector4(worstRisk)
        if (worstRisk == null || worstRisk <= 0.0) {
            add("No known CVEs with CVSS data → score = 100")
        } else {
            val levelLabel = when (highestReachabilityLevel) {
                3 -> "L3 (CodeQL confirmed, weight=1.0)"
                2 -> "L2 (call graph match, weight=0.6)"
                else -> "L1 (no reachability check, weight=0.2)"
            }
            val weight = when (highestReachabilityLevel) { 3 -> 1.0; 2 -> 0.6; else -> 0.2 }
            val cvss = worstCvssScore ?: 0.0
            if (worstVulnId != null) add("Worst CVE: $worstVulnId")
            add("CVSS: ${"%.1f".format(cvss)}")
            add("Reachability: $levelLabel")
            add("")
            add("effectiveRisk = (${"%,.1f".format(cvss)} / 10) × $weight")
            add("             = ${"%.4f".format(worstRisk)}")
            add("")
            val band = when {
                worstRisk <= 0.2 -> "≤ 0.2"; worstRisk <= 0.4 -> "≤ 0.4"
                worstRisk <= 0.6 -> "≤ 0.6"; worstRisk <= 0.8 -> "≤ 0.8"
                else -> "> 0.8"
            }
            add("${"%.4f".format(worstRisk)} → band '$band' → $score pts")
        }
        add(""); add("Band table:")
        add("  No CVE  → 100"); add("  ≤ 0.2   → 80")
        add("  ≤ 0.4   → 60"); add("  ≤ 0.6   → 40")
        add("  ≤ 0.8   → 20"); add("  > 0.8   → 0")
    }

    private fun clamp(score: Int): Int = score.coerceIn(0, 100)

    private fun <T : Comparable<T>> lookupBand(value: T, bands: List<Pair<T, Int>>): Int =
        bands.firstOrNull { value <= it.first }?.second ?: 0
}
