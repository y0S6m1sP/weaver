package com.rocky.weaver.core.data.util.libraryhealth

import java.time.Clock
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset

// SBA Croston  ŷ = (1 - α/2) * ẑ / v̂.
data class CrostonForecast(
    val forecastNextMonth: Double,
    val smoothedDemand: Double,
    val smoothedIntervalMonths: Double,
    val observedEventCount: Int,
    val historyMonths: Int
) {
    companion object {
        fun from(publishedDates: List<Instant>, clock: Clock, alpha: Double = 0.1): CrostonForecast {
            if (publishedDates.isEmpty()) {
                return CrostonForecast(
                    forecastNextMonth = 0.0,
                    smoothedDemand = 0.0,
                    smoothedIntervalMonths = 0.0,
                    observedEventCount = 0,
                    historyMonths = 0
                )
            }

            val startMonth = YearMonth.from(publishedDates.min().atOffset(ZoneOffset.UTC))
            val endMonth = maxOf(
                YearMonth.from(publishedDates.max().atOffset(ZoneOffset.UTC)),
                YearMonth.now(clock)
            )
            val monthlyCounts = mutableListOf<Int>()
            var current = startMonth
            while (!current.isAfter(endMonth)) {
                val count = publishedDates.count { YearMonth.from(it.atOffset(ZoneOffset.UTC)) == current }
                monthlyCounts += count
                current = current.plusMonths(1)
            }

            // nonZeroEvents: list of (yₜ, qₜ) pairs, only months when CVE count > 0.
            // yₜ = actual demand (CVE count) in that month.
            // qₜ = inter-arrival interval: number of periods elapsed since the previous non-zero month.
            val nonZeroEvents = mutableListOf<Pair<Int, Int>>()
            var gap = 0
            monthlyCounts.forEach { count ->
                gap += 1
                if (count > 0) {
                    nonZeroEvents += count to gap
                    gap = 0
                }
            }

            println("[V3 Croston] history=${monthlyCounts.size}mo, nonZeroEvents=${nonZeroEvents.size}")
            println("[V3 Croston] events(yₜ,qₜ): $nonZeroEvents")

            if (nonZeroEvents.isEmpty()) {
                return CrostonForecast(
                    forecastNextMonth = 0.0,
                    smoothedDemand = 0.0,
                    smoothedIntervalMonths = 0.0,
                    observedEventCount = 0,
                    historyMonths = monthlyCounts.size
                )
            }

            // ẑ: smoothed demand size, initialized to the first observed yₜ.
            var smoothedDemand = nonZeroEvents.first().first.toDouble()
            // v̂: smoothed inter-arrival interval, initialized to the first observed qₜ.
            var smoothedInterval = nonZeroEvents.first().second.toDouble()

            // ẑₜ₊₁ = α·yₜ + (1-α)·ẑₜ
            // v̂ₜ₊₁ = α·qₜ + (1-α)·v̂ₜ
            nonZeroEvents.drop(1).forEach { (demand, interArrival) ->
                smoothedDemand = alpha * demand + (1 - alpha) * smoothedDemand
                smoothedInterval = alpha * interArrival + (1 - alpha) * smoothedInterval
            }

            // ŷ = (1 - α/2) * ẑ / v̂
            val forecast = if (smoothedInterval == 0.0) 0.0
                           else (1.0 - alpha / 2.0) * smoothedDemand / smoothedInterval

            println("[V3 Croston] final ẑ=${"%.4f".format(smoothedDemand)}, v̂=${"%.4f".format(smoothedInterval)}")
            println("[V3 Croston] forecast=(1-α/2)×ẑ/v̂ = ${"%.4f".format(forecast)}")

            return CrostonForecast(
                forecastNextMonth = forecast,
                smoothedDemand = smoothedDemand,
                smoothedIntervalMonths = smoothedInterval,
                observedEventCount = nonZeroEvents.size,
                historyMonths = monthlyCounts.size
            )
        }
    }
}
