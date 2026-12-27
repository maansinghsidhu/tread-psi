package com.northfield.treadpsi

import com.northfield.treadpsi.domain.engine.TirePressureEngine
import com.northfield.treadpsi.domain.model.BikeDiscipline
import com.northfield.treadpsi.domain.model.CasingSetup
import com.northfield.treadpsi.domain.model.EtrtoSafetyStatus
import com.northfield.treadpsi.domain.model.SurfaceCondition
import com.northfield.treadpsi.domain.model.TirePressureInput
import com.northfield.treadpsi.domain.model.WheelSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TirePressureEngineTest {

    @Test
    fun roadBaselineProducesSensibleFrontRearSplit() {
        val result = TirePressureEngine.calculate(
            TirePressureInput(
                discipline = BikeDiscipline.ROAD,
                riderWeightKg = 74.0,
                bikeAndGearWeightKg = 8.5,
                wheelSize = WheelSize.W700C,
                nominalTireWidthMm = 28.0,
                rimInternalWidthMm = 21.0,
                hooklessRim = false,
                casingSetup = CasingSetup.TUBELESS,
                surface = SurfaceCondition.WORN_ASPHALT,
            ),
        )
        assertTrue("Front PSI (${result.frontPsi}) should be less than rear PSI (${result.rearPsi})", result.frontPsi < result.rearPsi)
        assertTrue("Road 28mm PSI should be in 50..90 range, was ${result.rearPsi}", result.rearPsi in 50.0..90.0)
        assertEquals(44, result.frontWeightPct)
        assertEquals(56, result.rearWeightPct)
    }

    @Test
    fun smallWheelDiameterIncreasesRecommendedPressure() {
        val base = TirePressureInput(
            discipline = BikeDiscipline.COMMUTER,
            riderWeightKg = 75.0,
            bikeAndGearWeightKg = 12.0,
            nominalTireWidthMm = 40.0,
            rimInternalWidthMm = 21.0,
            wheelSize = WheelSize.W700C,
        )
        val res700 = TirePressureEngine.calculate(base)
        val res650b = TirePressureEngine.calculate(base.copy(wheelSize = WheelSize.W650B))
        val res20In = TirePressureEngine.calculate(base.copy(wheelSize = WheelSize.W20))

        assertTrue(res650b.rearPsi > res700.rearPsi)
        assertTrue(res20In.rearPsi > res650b.rearPsi)
    }

    @Test
    fun widerRimExpandsMeasuredWidthAndReducesPressure() {
        val narrowRim = TirePressureEngine.calculate(
            TirePressureInput(nominalTireWidthMm = 32.0, rimInternalWidthMm = 17.0),
        )
        val wideRim = TirePressureEngine.calculate(
            TirePressureInput(nominalTireWidthMm = 32.0, rimInternalWidthMm = 25.0),
        )
        assertTrue(wideRim.measuredTireWidthMm > narrowRim.measuredTireWidthMm)
        assertTrue(wideRim.rearPsi < narrowRim.rearPsi)
    }

    @Test
    fun hooklessRimClampsToEtrtoCeilingAndFlagsNarrowTire() {
        val clamped = TirePressureEngine.calculate(
            TirePressureInput(
                riderWeightKg = 115.0,
                bikeAndGearWeightKg = 11.0,
                nominalTireWidthMm = 28.0,
                rimInternalWidthMm = 23.0,
                hooklessRim = true,
                casingSetup = CasingSetup.BUTYL_TUBE,
                surface = SurfaceCondition.SMOOTH_TARMAC,
            ),
        )
        assertTrue(clamped.rearPsi <= TirePressureEngine.HOOKLESS_ETRTO_MAX_PSI)
        assertEquals(EtrtoSafetyStatus.CLAMPED_BY_HOOKLESS, clamped.etrtoStatus)

        val incompatible = TirePressureEngine.calculate(
            TirePressureInput(
                nominalTireWidthMm = 25.0,
                hooklessRim = true,
            ),
        )
        assertEquals(EtrtoSafetyStatus.INCOMPATIBLE_NARROW_TIRE, incompatible.etrtoStatus)
    }
}
