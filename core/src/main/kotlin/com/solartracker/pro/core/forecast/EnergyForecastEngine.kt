package com.solartracker.pro.core.forecast

import com.solartracker.pro.core.quality.DataKind
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DayProductionForecast(
    val date: LocalDate,
    /** Whole-day expectation [kWh] = produced so far (measured or estimated) + remaining (forecast). */
    val expectedKwh: Double,
    val producedKwh: Double?,
    val producedKind: DataKind,
    val remainingKwh: Double,
    val shadingLossKwh: Double,
    val minKwh: Double,
    val maxKwh: Double,
    val confidence: Double,
    /** Where [minKwh]/[maxKwh] come from: the ensemble model (80 % range of its scenarios) or null = confidence band. */
    val rangeModel: String? = null,
    val rangeMembers: Int? = null,
) {
    /**
     * The same day with the remaining production's range taken from the ensemble ([remaining]: kWh from the forecast
     * start to the end of the day, quantiles over the members). The measured part stays as it is.
     */
    fun withEnsembleRange(remaining: PvQuantiles?, model: String?): DayProductionForecast {
        val q = remaining ?: return this
        val produced = producedKwh ?: 0.0
        return copy(minKwh = produced + q.p10, maxKwh = produced + q.p90, rangeModel = model, rangeMembers = q.members)
    }
}

data class ShortTermForecast(val horizon: ShortHorizon, val point: PvForecastPoint) {
    /** Decimals justified by the uncertainty (no false precision). */
    val decimals: Int get() = if (point.maxKw - point.minKw > 1.0) 1 else 2
}

/**
 * Central forecast: PV (incl. shading and calibration) + load + battery + grid over time.
 */
class EnergyForecastEngine(
    private val pv: PredictivePvEngine,
    private val load: LoadModel,
    private val battery: BatteryPredictor?,
    private val zone: ZoneId,
    private val step: Duration = Duration.ofMinutes(15),
) {
    fun day(date: LocalDate, now: Instant, producedSoFarKwh: Double?, nowcastRatio: Double? = null): DayProductionForecast {
        val start = date.atStartOfDay(zone).toInstant()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant()
        val from = now.coerceIn(start, end)
        val produced = producedSoFarKwh?.takeIf { from > start && it.isFinite() && it >= 0 }
        // Keep the morning estimate separate from the forecast even without a daily meter.
        val past = if (produced == null) pv.slices(start, from, step, now) else emptyList()
        val future = pv.slices(from, end, step, now, nowcastRatio)
        val slices = past + future
        val points = slices.map { it.second }
        val remaining = future.sumOf { (h, p) -> p.expectedKw * h }
        val expected = (produced ?: past.sumOf { (h, p) -> p.expectedKw * h }) + remaining
        return DayProductionForecast(
            date = date,
            expectedKwh = expected,
            producedKwh = produced,
            producedKind = if (produced != null) DataKind.MEASURED else DataKind.UNAVAILABLE,
            remainingKwh = remaining,
            shadingLossKwh = slices.sumOf { (h, p) -> p.shadingLossKw * h },
            minKwh = (produced ?: 0.0) + slices.sumOf { (h, p) -> p.minKw * h },
            maxKwh = (produced ?: 0.0) + slices.sumOf { (h, p) -> p.maxKw * h },
            confidence = weightedConfidence(points),
        )
    }

    fun shortTerm(now: Instant, nowcastRatio: Double?): List<ShortTermForecast> =
        ShortHorizon.entries.map { ShortTermForecast(it, pv.at(now.plus(Duration.ofMinutes(it.minutes)), now, nowcastRatio)) }

    fun battery(now: Instant, socPercent: Double, kind: DataKind, nowcastRatio: Double?, horizon: Duration = Duration.ofHours(24)): BatteryPrediction? =
        battery?.predict(now, socPercent, kind, { pv.at(it, now, nowcastRatio) }, { load.at(it) }, horizon, step)

    /** Hourly rows without a battery model (PV, shading, load, grid balance). */
    fun timeline(now: Instant, hours: Int, nowcastRatio: Double?): List<EnergyForecastRow> =
        (0..hours).map { i ->
            val t = now.plus(Duration.ofHours(i.toLong()))
            val p = pv.at(t, now, nowcastRatio)
            val l = load.at(t)
            EnergyForecastRow(t, p.expectedKw, p.shadingLossKw, l.kw, 0.0, l.kw - p.expectedKw, null)
        }

    private fun weightedConfidence(points: List<PvForecastPoint>): Double {
        val w = points.sumOf { it.expectedKw }
        return if (w <= 0) points.map { it.confidence }.average().takeIf { !it.isNaN() } ?: 0.0
        else points.sumOf { it.confidence * it.expectedKw } / w
    }
}
