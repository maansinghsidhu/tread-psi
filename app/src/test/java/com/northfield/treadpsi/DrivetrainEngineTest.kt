package com.northfield.treadpsi

import com.northfield.treadpsi.domain.engine.DrivetrainEngine
import com.northfield.treadpsi.domain.model.DrivetrainSpec
import com.northfield.treadpsi.domain.model.WheelSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrivetrainEngineTest {

    @Test
    fun matrixComputesExpectedRatiosAndCrossChainingOn2x() {
        val spec = DrivetrainSpec(
            presetName = "50/34",
            chainrings = listOf(50, 34),
            cassetteCogs = listOf(11, 12, 14, 17, 21, 24, 28, 32, 34),
            crankLengthMm = 172.5,
            cadenceRpm = 90,
        )
        val matrix = DrivetrainEngine.calculateMatrix(
            spec = spec,
            wheelSize = WheelSize.W700C,
            measuredTireWidthMm = 28.0,
        )

        assertEquals(18, matrix.cells.size)
        val topGear = matrix.cells.first()
        assertEquals(50, topGear.chainringTeeth)
        assertEquals(11, topGear.cogTeeth)
        assertEquals(4.55, topGear.ratio, 0.02)
        assertFalse(topGear.isCrossChained)
        assertTrue(topGear.speedKmh > 45.0)

        // 50/34 big-big should be flagged as cross-chained
        val bigBig = matrix.cells.first { it.chainringTeeth == 50 && it.cogTeeth == 34 }
        assertTrue(bigBig.isCrossChained)

        // 34/11 small-small should be flagged as cross-chained
        val smallSmall = matrix.cells.first { it.chainringTeeth == 34 && it.cogTeeth == 11 }
        assertTrue(smallSmall.isCrossChained)
    }

    @Test
    fun oneByDrivetrainHasZeroCrossChainedGears() {
        val oneBy = DrivetrainEngine.presets[1]
        val matrix = DrivetrainEngine.calculateMatrix(oneBy, WheelSize.W700C, 40.0)
        assertEquals(0, matrix.crossChainedCount)
    }

    @Test
    fun parseTeethCsvFiltersInvalidAndDuplicates() {
        val parsed = DrivetrainEngine.parseTeethCsv("50, 34, 50, abc, 999, 2")
        assertEquals(listOf(50, 34), parsed)
    }
}
