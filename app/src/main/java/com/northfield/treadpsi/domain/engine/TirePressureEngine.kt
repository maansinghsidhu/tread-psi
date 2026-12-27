package com.northfield.treadpsi.domain.engine

import com.northfield.treadpsi.domain.model.EtrtoSafetyStatus
import com.northfield.treadpsi.domain.model.TirePressureInput
import com.northfield.treadpsi.domain.model.TirePressureResult
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure-Kotlin tire pressure physics model accounting for system weight split,
 * rim-internal-width casing expansion, wheel-diameter contact patch geometry,
 * casing stiffness, surface roughness, and ETRTO hookless pressure ceilings.
 */
object TirePressureEngine {

    const val PSI_PER_BAR = 14.5037738
    const val HOOKLESS_ETRTO_MAX_PSI = 72.5
    const val HOOKLESS_NEAR_CEILING_PSI = 67.5
    const val HOOKLESS_MIN_TIRE_WIDTH_MM = 28.0
    const val KG_PER_LB = 0.45359237

    private const val WIDTH_CALIBRATION_CONSTANT = 540.0
    private const val WIDTH_EXPONENT = 1.72
    private const val RIM_EXPANSION_SLOPE = 0.38

    fun calculate(input: TirePressureInput): TirePressureResult {
        val riderKg = input.riderWeightKg.coerceIn(30.0, 180.0)
        val bikeKg = input.bikeAndGearWeightKg.coerceIn(5.0, 45.0)
        val totalSystemKg = riderKg + bikeKg

        val nominalWidth = input.nominalTireWidthMm.coerceIn(20.0, 75.0)
        val rimInternal = input.rimInternalWidthMm.coerceIn(13.0, 40.0)

        // Baseline ETRTO measuring rim scales proportionally with tire width.
        val baselineRimMm = (nominalWidth * 0.56).coerceIn(15.0, 30.0)
        val widthExpansion = (rimInternal - baselineRimMm) * RIM_EXPANSION_SLOPE
        val measuredWidth = (nominalWidth + widthExpansion).coerceIn(18.0, 82.0)

        val frontLoadKg = totalSystemKg * input.discipline.frontWeightFraction
        val rearLoadKg = totalSystemKg * input.discipline.rearWeightFraction

        // Smaller wheel diameters (e.g. 20" / 650b) shorten contact patch length, needing higher PSI.
        val wheelDiameterFactor = (622.0 / input.wheelSize.isoMm.toDouble()).pow(0.42)
        val combinedMultiplier =
            input.casingSetup.pressureFactor * input.surface.pressureFactor * wheelDiameterFactor

        val rawIdealFront = computeWheelPsi(frontLoadKg, measuredWidth) * combinedMultiplier
        val rawIdealRear = computeWheelPsi(rearLoadKg, measuredWidth) * combinedMultiplier

        // Pinch-flat & sidewall-stability floor scaled to tire volume.
        val minSafePsi = (950.0 / measuredWidth.pow(1.05)).coerceIn(11.0, 45.0)

        val flooredFront = rawIdealFront.coerceAtLeast(minSafePsi)
        val flooredRear = rawIdealRear.coerceAtLeast(minSafePsi)

        val clampedFront = if (input.hooklessRim) {
            flooredFront.coerceAtMost(HOOKLESS_ETRTO_MAX_PSI)
        } else {
            flooredFront.coerceAtMost(130.0)
        }
        val clampedRear = if (input.hooklessRim) {
            flooredRear.coerceAtMost(HOOKLESS_ETRTO_MAX_PSI)
        } else {
            flooredRear.coerceAtMost(130.0)
        }

        val etrtoStatus = resolveEtrtoStatus(
            hookless = input.hooklessRim,
            nominalWidthMm = nominalWidth,
            unclampedMax = maxOf(flooredFront, flooredRear),
            clampedMax = maxOf(clampedFront, clampedRear),
        )

        val avgRatio = (
            (flooredRear / clampedRear.coerceAtLeast(1.0)) +
                (flooredFront / clampedFront.coerceAtLeast(1.0))
            ) / 2.0
        val deformationPct = (15.0 * avgRatio).coerceIn(10.0, 26.0)

        val frontPsiRounded = roundOneDecimal(clampedFront)
        val rearPsiRounded = roundOneDecimal(clampedRear)

        return TirePressureResult(
            frontPsi = frontPsiRounded,
            rearPsi = rearPsiRounded,
            frontBar = roundTwoDecimals(frontPsiRounded / PSI_PER_BAR),
            rearBar = roundTwoDecimals(rearPsiRounded / PSI_PER_BAR),
            idealUnclampedFrontPsi = roundOneDecimal(flooredFront),
            idealUnclampedRearPsi = roundOneDecimal(flooredRear),
            measuredTireWidthMm = roundOneDecimal(measuredWidth),
            widthExpansionMm = roundOneDecimal(widthExpansion),
            frontWeightPct = (input.discipline.frontWeightFraction * 100.0).roundToInt(),
            rearWeightPct = (input.discipline.rearWeightFraction * 100.0).roundToInt(),
            estimatedDeformationPct = roundOneDecimal(deformationPct),
            minSafePsi = roundOneDecimal(minSafePsi),
            hooklessMaxPsi = HOOKLESS_ETRTO_MAX_PSI,
            etrtoStatus = etrtoStatus,
        )
    }

    private fun computeWheelPsi(wheelLoadKg: Double, measuredWidthMm: Double): Double {
        return (wheelLoadKg * WIDTH_CALIBRATION_CONSTANT) / measuredWidthMm.pow(WIDTH_EXPONENT)
    }

    private fun resolveEtrtoStatus(
        hookless: Boolean,
        nominalWidthMm: Double,
        unclampedMax: Double,
        clampedMax: Double,
    ): EtrtoSafetyStatus {
        if (!hookless) return EtrtoSafetyStatus.SAFE
        if (nominalWidthMm < HOOKLESS_MIN_TIRE_WIDTH_MM) {
            return EtrtoSafetyStatus.INCOMPATIBLE_NARROW_TIRE
        }
        if (unclampedMax > HOOKLESS_ETRTO_MAX_PSI + 0.1) {
            return EtrtoSafetyStatus.CLAMPED_BY_HOOKLESS
        }
        if (clampedMax >= HOOKLESS_NEAR_CEILING_PSI) {
            return EtrtoSafetyStatus.NEAR_HOOKLESS_CEILING
        }
        return EtrtoSafetyStatus.SAFE
    }

    private fun roundOneDecimal(value: Double): Double = (value * 10.0).roundToInt() / 10.0

    private fun roundTwoDecimals(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
