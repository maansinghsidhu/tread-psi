package com.northfield.treadpsi.domain.engine

import com.northfield.treadpsi.domain.model.DrivetrainMatrixResult
import com.northfield.treadpsi.domain.model.DrivetrainSpec
import com.northfield.treadpsi.domain.model.GearCell
import com.northfield.treadpsi.domain.model.WheelSize
import kotlin.math.PI
import kotlin.math.roundToInt

/**
 * Computes gear ratios, gear inches, Sheldon Brown gain ratios, rollout meters,
 * cadence-speed tables, and cross-chaining advisories for 1x/2x/3x drivetrains.
 */
object DrivetrainEngine {

    private const val KMH_TO_MPH = 0.621371

    val presets: List<DrivetrainSpec> = listOf(
        DrivetrainSpec(
            presetName = "50/34T · 11-34T (12s Road)",
            chainrings = listOf(50, 34),
            cassetteCogs = listOf(11, 12, 13, 14, 15, 17, 19, 21, 24, 27, 30, 34),
        ),
        DrivetrainSpec(
            presetName = "42T 1x · 10-52T (Gravel)",
            chainrings = listOf(42),
            cassetteCogs = listOf(10, 12, 14, 16, 18, 21, 24, 28, 32, 36, 42, 52),
        ),
        DrivetrainSpec(
            presetName = "48/31T · 11-36T (Sub-Compact)",
            chainrings = listOf(48, 31),
            cassetteCogs = listOf(11, 12, 13, 15, 17, 19, 21, 24, 28, 32, 36),
        ),
        DrivetrainSpec(
            presetName = "32T 1x · 10-50T (MTB)",
            chainrings = listOf(32),
            cassetteCogs = listOf(10, 12, 14, 16, 18, 21, 24, 28, 32, 36, 42, 50),
        ),
    )

    fun calculateMatrix(
        spec: DrivetrainSpec,
        wheelSize: WheelSize,
        measuredTireWidthMm: Double,
    ): DrivetrainMatrixResult {
        val validRings = spec.chainrings
            .map { it.coerceIn(20, 68) }
            .distinct()
            .sortedDescending()
            .ifEmpty { listOf(42) }
        val validCogs = spec.cassetteCogs
            .map { it.coerceIn(9, 56) }
            .distinct()
            .sorted()
            .ifEmpty { listOf(11, 13, 15, 18, 21, 24, 28, 32) }

        val crankMm = spec.crankLengthMm.coerceIn(145.0, 185.0)
        val cadence = spec.cadenceRpm.coerceIn(40, 140)

        val outerRadiusMm = wheelSize.isoMm / 2.0 + measuredTireWidthMm.coerceIn(18.0, 82.0) * 0.96
        val wheelDiameterInches = (outerRadiusMm * 2.0) / 25.4
        val circumferenceMeters = (2.0 * PI * outerRadiusMm) / 1000.0

        val cells = ArrayList<GearCell>(validRings.size * validCogs.size)
        validRings.forEachIndexed { ringIndex, ringTeeth ->
            validCogs.forEachIndexed { cogIndex, cogTeeth ->
                val ratio = ringTeeth.toDouble() / cogTeeth.toDouble()
                val gearInches = ratio * wheelDiameterInches
                val gainRatio = ratio * (outerRadiusMm / crankMm)
                val rolloutMeters = ratio * circumferenceMeters
                val speedKmh = rolloutMeters * cadence * 60.0 / 1000.0
                val speedMph = speedKmh * KMH_TO_MPH
                val crossChained = isCrossChained(
                    ringIndex = ringIndex,
                    ringCount = validRings.size,
                    cogIndex = cogIndex,
                    cogCount = validCogs.size,
                )

                cells.add(
                    GearCell(
                        chainringIndex = ringIndex,
                        chainringTeeth = ringTeeth,
                        cogIndex = cogIndex,
                        cogTeeth = cogTeeth,
                        ratio = roundTwo(ratio),
                        gearInches = roundOne(gearInches),
                        gainRatio = roundTwo(gainRatio),
                        rolloutMeters = roundTwo(rolloutMeters),
                        speedKmh = roundOne(speedKmh),
                        speedMph = roundOne(speedMph),
                        isCrossChained = crossChained,
                    ),
                )
            }
        }

        return DrivetrainMatrixResult(
            cells = cells,
            minRatio = cells.minOfOrNull { it.ratio } ?: 0.0,
            maxRatio = cells.maxOfOrNull { it.ratio } ?: 0.0,
            minSpeedKmh = cells.minOfOrNull { it.speedKmh } ?: 0.0,
            maxSpeedKmh = cells.maxOfOrNull { it.speedKmh } ?: 0.0,
            crossChainedCount = cells.count { it.isCrossChained },
        )
    }

    fun parseTeethCsv(csv: String): List<Int> {
        return csv.split(",", " ", "-", "/")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 9..68 }
            .distinct()
    }

    private fun isCrossChained(
        ringIndex: Int,
        ringCount: Int,
        cogIndex: Int,
        cogCount: Int,
    ): Boolean {
        if (ringCount <= 1 || cogCount < 5) return false
        val extremeSpan = if (cogCount >= 9) 2 else 1
        return when (ringIndex) {
            0 -> cogIndex >= cogCount - extremeSpan // Big ring + biggest cogs
            ringCount - 1 -> cogIndex < extremeSpan // Small ring + smallest cogs
            else -> false
        }
    }

    private fun roundOne(v: Double): Double = (v * 10.0).roundToInt() / 10.0

    private fun roundTwo(v: Double): Double = (v * 100.0).roundToInt() / 100.0
}
