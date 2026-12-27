package com.northfield.treadpsi.domain.engine

import com.northfield.treadpsi.domain.model.ChainSlot
import com.northfield.treadpsi.domain.model.WaxEventType
import com.northfield.treadpsi.domain.model.WaxServiceStatus
import com.northfield.treadpsi.domain.model.WaxSummary
import com.northfield.treadpsi.domain.model.WearCondition
import kotlin.math.roundToInt

data class WaxLogEntrySnapshot(
    val chainSlot: ChainSlot,
    val eventType: WaxEventType,
    val rawKm: Double,
    val effectiveKm: Double,
    val chainElongationPct: Double?,
    val timestampEpochMs: Long,
)

/**
 * Tracks hot-melt wax / drip-lube service intervals with environmental wear multipliers
 * and optional dual-chain rotation support.
 */
object WaxTrackerEngine {

    const val KM_PER_MILE = 1.609344

    fun computeEffectiveKm(rawKm: Double, condition: WearCondition): Double {
        val clamped = rawKm.coerceIn(0.0, 2000.0)
        return ((clamped * condition.wearMultiplier) * 10.0).roundToInt() / 10.0
    }

    fun summarize(
        activeChainSlot: ChainSlot,
        serviceIntervalKm: Double,
        logsChronologicalAsc: List<WaxLogEntrySnapshot>,
    ): WaxSummary {
        val interval = serviceIntervalKm.coerceIn(50.0, 1200.0)
        var rawSinceWax = 0.0
        var effectiveSinceWax = 0.0
        var totalBikeKm = 0.0
        var latestWearPct: Double? = null

        for (entry in logsChronologicalAsc) {
            if (entry.eventType == WaxEventType.WEAR_CHECK && entry.chainElongationPct != null) {
                latestWearPct = entry.chainElongationPct
            }
            if (entry.eventType == WaxEventType.RIDE) {
                totalBikeKm += entry.rawKm.coerceAtLeast(0.0)
            }
            if (entry.chainSlot != activeChainSlot) continue

            when (entry.eventType) {
                WaxEventType.RIDE -> {
                    rawSinceWax += entry.rawKm.coerceAtLeast(0.0)
                    effectiveSinceWax += entry.effectiveKm.coerceAtLeast(0.0)
                }
                WaxEventType.REWAX -> {
                    rawSinceWax = 0.0
                    effectiveSinceWax = 0.0
                }
                WaxEventType.CHAIN_SWAP,
                WaxEventType.WEAR_CHECK,
                -> Unit
            }
        }

        val remaining = (interval - effectiveSinceWax).coerceAtLeast(0.0)
        val fraction = (effectiveSinceWax / interval).toFloat().coerceIn(0f, 1.5f)
        val status = when {
            effectiveSinceWax >= interval -> WaxServiceStatus.OVERDUE
            effectiveSinceWax >= interval * 0.80 -> WaxServiceStatus.DUE_SOON
            else -> WaxServiceStatus.FRESH
        }

        return WaxSummary(
            activeChainSlot = activeChainSlot,
            rawKmSinceWax = roundOne(rawSinceWax),
            effectiveKmSinceWax = roundOne(effectiveSinceWax),
            serviceIntervalKm = roundOne(interval),
            remainingKm = roundOne(remaining),
            progressFraction = fraction,
            status = status,
            totalBikeKm = roundOne(totalBikeKm),
            latestChainElongationPct = latestWearPct,
        )
    }

    private fun roundOne(v: Double): Double = (v * 10.0).roundToInt() / 10.0
}
