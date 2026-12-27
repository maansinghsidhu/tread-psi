package com.northfield.treadpsi

import com.northfield.treadpsi.domain.engine.WaxLogEntrySnapshot
import com.northfield.treadpsi.domain.engine.WaxTrackerEngine
import com.northfield.treadpsi.domain.export.CsvSanitizer
import com.northfield.treadpsi.domain.model.BikeBackupRecord
import com.northfield.treadpsi.domain.model.ChainSlot
import com.northfield.treadpsi.domain.model.GarageBackupPayload
import com.northfield.treadpsi.domain.model.WaxEventType
import com.northfield.treadpsi.domain.model.WaxServiceStatus
import com.northfield.treadpsi.domain.model.WearCondition
import com.northfield.treadpsi.domain.model.WearLogBackupRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WaxTrackerEngineAndCsvTest {

    @Test
    fun wetConditionAppliesMultiplierAndDualChainIsolationWorks() {
        val effWet = WaxTrackerEngine.computeEffectiveKm(100.0, WearCondition.WET_RAIN)
        assertEquals(165.0, effWet, 0.01)

        val logs = listOf(
            WaxLogEntrySnapshot(ChainSlot.CHAIN_A, WaxEventType.RIDE, 150.0, 150.0, null, 1L),
            WaxLogEntrySnapshot(ChainSlot.CHAIN_B, WaxEventType.RIDE, 100.0, 210.0, null, 2L),
            WaxLogEntrySnapshot(ChainSlot.CHAIN_A, WaxEventType.REWAX, 0.0, 0.0, null, 3L),
            WaxLogEntrySnapshot(ChainSlot.CHAIN_A, WaxEventType.RIDE, 80.0, 80.0, null, 4L),
        )

        val summaryA = WaxTrackerEngine.summarize(ChainSlot.CHAIN_A, 300.0, logs)
        assertEquals(80.0, summaryA.effectiveKmSinceWax, 0.01)
        assertEquals(220.0, summaryA.remainingKm, 0.01)
        assertEquals(WaxServiceStatus.FRESH, summaryA.status)

        val summaryB = WaxTrackerEngine.summarize(ChainSlot.CHAIN_B, 200.0, logs)
        assertEquals(210.0, summaryB.effectiveKmSinceWax, 0.01)
        assertEquals(WaxServiceStatus.OVERDUE, summaryB.status)
    }

    @Test
    fun csvSanitizerNeutralizesFormulaInjection() {
        assertEquals("\"'=CMD('calc')\"", CsvSanitizer.sanitizeCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", CsvSanitizer.sanitizeCell("+1+1"))
        assertEquals("\"'-10\"", CsvSanitizer.sanitizeCell("-10"))
        assertEquals("\"'@SUM(A1)\"", CsvSanitizer.sanitizeCell("@SUM(A1)"))
        assertEquals("\"' =1+2\"", CsvSanitizer.sanitizeCell(" =1+2"))
        assertEquals("\"Normal \"\"quoted\"\" note\"", CsvSanitizer.sanitizeCell("Normal \"quoted\" note"))
    }

    @Test
    fun backupCodecRejectsOversizedPayloadAndRoundTripsValid() {
        val huge = ByteArray(CsvSanitizer.MAX_IMPORT_BYTES + 1) { 'a'.code.toByte() }
        assertTrue(CsvSanitizer.parseBoundedBackupJson(huge).isFailure)
        assertTrue(CsvSanitizer.parseBoundedBackupJson(ByteArray(0)).isFailure)

        val valid = GarageBackupPayload(
            exportedAtEpochMs = 12345L,
            bikes = listOf(
                BikeBackupRecord(
                    id = "b1",
                    name = "Gravel Rig",
                    discipline = "GRAVEL",
                    riderWeightKg = 72.0,
                    bikeGearWeightKg = 9.5,
                    wheelSize = "W700C",
                    nominalTireWidthMm = 40.0,
                    rimInternalWidthMm = 24.0,
                    hooklessRim = true,
                    casingSetup = "TUBELESS",
                    surfaceCondition = "FINE_GRAVEL",
                    waxIntervalKm = 250.0,
                    activeChainSlot = "CHAIN_A",
                    drivetrainPreset = "42T",
                    chainringsCsv = "42",
                    cassetteCogsCsv = "10,12,14,18,24,32,42,52",
                    crankLengthMm = 172.5,
                    defaultCadenceRpm = 88,
                ),
            ),
            wearLogs = listOf(
                WearLogBackupRecord(
                    id = "l1",
                    bikeId = "b1",
                    chainSlot = "CHAIN_A",
                    eventType = "RIDE",
                    rawKm = 45.0,
                    effectiveKm = 45.0,
                    condition = "DRY",
                    chainElongationPct = null,
                    note = "Morning gravel",
                    timestampEpochMs = 12345L,
                ),
            ),
        )
        val encoded = CsvSanitizer.encodeBackupJson(valid)
        val parsed = CsvSanitizer.parseBoundedBackupJson(encoded.toByteArray()).getOrThrow()
        assertEquals(1, parsed.bikes.size)
        assertEquals("Gravel Rig", parsed.bikes.first().name)
        assertEquals(1, parsed.wearLogs.size)
    }
}
