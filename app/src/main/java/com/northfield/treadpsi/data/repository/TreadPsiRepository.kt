package com.northfield.treadpsi.data.repository

import android.content.Context
import com.northfield.treadpsi.data.local.BikeProfileEntity
import com.northfield.treadpsi.data.local.ChainWearLogEntity
import com.northfield.treadpsi.data.local.DrivetrainGearEntity
import com.northfield.treadpsi.data.local.TreadPsiDao
import com.northfield.treadpsi.domain.engine.DrivetrainEngine
import com.northfield.treadpsi.domain.engine.WaxTrackerEngine
import com.northfield.treadpsi.domain.model.BikeBackupRecord
import com.northfield.treadpsi.domain.model.BikeDiscipline
import com.northfield.treadpsi.domain.model.CasingSetup
import com.northfield.treadpsi.domain.model.ChainSlot
import com.northfield.treadpsi.domain.model.GarageBackupPayload
import com.northfield.treadpsi.domain.model.SurfaceCondition
import com.northfield.treadpsi.domain.model.WaxEventType
import com.northfield.treadpsi.domain.model.WearCondition
import com.northfield.treadpsi.domain.model.WearLogBackupRecord
import com.northfield.treadpsi.domain.model.WheelSize
import com.northfield.treadpsi.widget.TreadPsiGlanceWidget
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface GarageDataSource {
    fun observeBikes(): Flow<List<BikeProfileEntity>>
    fun observeAllDrivetrains(): Flow<List<DrivetrainGearEntity>>
    fun observeAllWearLogs(): Flow<List<ChainWearLogEntity>>
    suspend fun ensureSeeded(): String
    suspend fun upsertBike(bike: BikeProfileEntity, drivetrain: DrivetrainGearEntity? = null)
    suspend fun deleteBike(bikeId: String)
    suspend fun upsertDrivetrain(drivetrain: DrivetrainGearEntity)
    suspend fun logRide(bikeId: String, chainSlot: ChainSlot, rawKm: Double, condition: WearCondition, note: String)
    suspend fun markRewax(bikeId: String, chainSlot: ChainSlot, note: String)
    suspend fun logWearCheck(bikeId: String, chainSlot: ChainSlot, elongationPct: Double, note: String)
    suspend fun deleteWearLog(logId: String)
    suspend fun buildBackupPayload(): GarageBackupPayload
    suspend fun restoreBackupPayload(payload: GarageBackupPayload): Int
}

class TreadPsiRepository(
    private val context: Context,
    private val dao: TreadPsiDao,
) : GarageDataSource {

    override fun observeBikes(): Flow<List<BikeProfileEntity>> = dao.observeBikes()

    override fun observeAllDrivetrains(): Flow<List<DrivetrainGearEntity>> = dao.observeAllDrivetrains()

    override fun observeAllWearLogs(): Flow<List<ChainWearLogEntity>> = dao.observeAllWearLogs()

    override suspend fun ensureSeeded(): String {
        val existing = dao.getBikesOnce()
        if (existing.isNotEmpty()) {
            return existing.first().id
        }
        val now = System.currentTimeMillis()
        val defaultBike = BikeProfileEntity(
            id = DEFAULT_BIKE_ID,
            name = "Tarmac SL8 · Road",
            discipline = BikeDiscipline.ROAD.name,
            riderWeightKg = 74.0,
            bikeGearWeightKg = 8.2,
            wheelSize = WheelSize.W700C.name,
            nominalTireWidthMm = 28.0,
            rimInternalWidthMm = 21.0,
            hooklessRim = false,
            casingSetup = CasingSetup.TUBELESS.name,
            surfaceCondition = SurfaceCondition.WORN_ASPHALT.name,
            waxIntervalKm = 300.0,
            activeChainSlot = ChainSlot.CHAIN_A.name,
            updatedAtEpochMs = now,
            isSample = false,
        )
        val defaultGear = DrivetrainGearEntity(
            bikeId = DEFAULT_BIKE_ID,
            presetName = DrivetrainEngine.presets.first().presetName,
            chainringsCsv = "50,34",
            cassetteCogsCsv = "11,12,13,14,15,17,19,21,24,27,30,34",
            crankLengthMm = 172.5,
            defaultCadenceRpm = 90,
        )
        val initialLogs = listOf(
            ChainWearLogEntity(
                id = "seed-rewax-1",
                bikeId = DEFAULT_BIKE_ID,
                chainSlot = ChainSlot.CHAIN_A.name,
                eventType = WaxEventType.REWAX.name,
                rawKm = 0.0,
                effectiveKm = 0.0,
                condition = WearCondition.DRY.name,
                chainElongationPct = 0.15,
                note = "Hot-melt paraffin bath",
                timestampEpochMs = now - 86_400_000L * 4,
            ),
            ChainWearLogEntity(
                id = "seed-ride-1",
                bikeId = DEFAULT_BIKE_ID,
                chainSlot = ChainSlot.CHAIN_A.name,
                eventType = WaxEventType.RIDE.name,
                rawKm = 120.0,
                effectiveKm = 120.0,
                condition = WearCondition.DRY.name,
                chainElongationPct = null,
                note = "Weekend threshold loop",
                timestampEpochMs = now - 86_400_000L * 2,
            ),
        )
        dao.upsertBikes(listOf(defaultBike))
        dao.upsertDrivetrains(listOf(defaultGear))
        dao.upsertWearLogs(initialLogs)
        refreshWidgetSafely()
        return DEFAULT_BIKE_ID
    }

    override suspend fun upsertBike(bike: BikeProfileEntity, drivetrain: DrivetrainGearEntity?) {
        dao.upsertBikes(listOf(bike.copy(updatedAtEpochMs = System.currentTimeMillis())))
        if (drivetrain != null) {
            dao.upsertDrivetrains(listOf(drivetrain))
        } else if (dao.getDrivetrainForBike(bike.id) == null) {
            val preset = when (runCatching { BikeDiscipline.valueOf(bike.discipline) }.getOrDefault(BikeDiscipline.ROAD)) {
                BikeDiscipline.GRAVEL -> DrivetrainEngine.presets[1]
                BikeDiscipline.MTB -> DrivetrainEngine.presets[3]
                else -> DrivetrainEngine.presets[0]
            }
            dao.upsertDrivetrains(
                listOf(
                    DrivetrainGearEntity(
                        bikeId = bike.id,
                        presetName = preset.presetName,
                        chainringsCsv = preset.chainrings.joinToString(","),
                        cassetteCogsCsv = preset.cassetteCogs.joinToString(","),
                        crankLengthMm = preset.crankLengthMm,
                        defaultCadenceRpm = preset.cadenceRpm,
                    ),
                ),
            )
        }
        refreshWidgetSafely()
    }

    override suspend fun deleteBike(bikeId: String) {
        dao.deleteBikeById(bikeId)
        refreshWidgetSafely()
    }

    override suspend fun upsertDrivetrain(drivetrain: DrivetrainGearEntity) {
        dao.upsertDrivetrains(listOf(drivetrain))
    }

    override suspend fun logRide(
        bikeId: String,
        chainSlot: ChainSlot,
        rawKm: Double,
        condition: WearCondition,
        note: String,
    ) {
        val effective = WaxTrackerEngine.computeEffectiveKm(rawKm, condition)
        dao.upsertWearLogs(
            listOf(
                ChainWearLogEntity(
                    id = UUID.randomUUID().toString(),
                    bikeId = bikeId,
                    chainSlot = chainSlot.name,
                    eventType = WaxEventType.RIDE.name,
                    rawKm = rawKm.coerceIn(0.1, 2000.0),
                    effectiveKm = effective,
                    condition = condition.name,
                    chainElongationPct = null,
                    note = note.trim().take(120),
                    timestampEpochMs = System.currentTimeMillis(),
                ),
            ),
        )
        refreshWidgetSafely()
    }

    override suspend fun markRewax(bikeId: String, chainSlot: ChainSlot, note: String) {
        dao.upsertWearLogs(
            listOf(
                ChainWearLogEntity(
                    id = UUID.randomUUID().toString(),
                    bikeId = bikeId,
                    chainSlot = chainSlot.name,
                    eventType = WaxEventType.REWAX.name,
                    rawKm = 0.0,
                    effectiveKm = 0.0,
                    condition = WearCondition.DRY.name,
                    chainElongationPct = null,
                    note = note.trim().take(120).ifEmpty { "Hot-melt re-wax" },
                    timestampEpochMs = System.currentTimeMillis(),
                ),
            ),
        )
        refreshWidgetSafely()
    }

    override suspend fun logWearCheck(
        bikeId: String,
        chainSlot: ChainSlot,
        elongationPct: Double,
        note: String,
    ) {
        dao.upsertWearLogs(
            listOf(
                ChainWearLogEntity(
                    id = UUID.randomUUID().toString(),
                    bikeId = bikeId,
                    chainSlot = chainSlot.name,
                    eventType = WaxEventType.WEAR_CHECK.name,
                    rawKm = 0.0,
                    effectiveKm = 0.0,
                    condition = WearCondition.DRY.name,
                    chainElongationPct = elongationPct.coerceIn(0.0, 2.5),
                    note = note.trim().take(120).ifEmpty { "Gauge check" },
                    timestampEpochMs = System.currentTimeMillis(),
                ),
            ),
        )
    }

    override suspend fun deleteWearLog(logId: String) {
        dao.deleteWearLogById(logId)
        refreshWidgetSafely()
    }

    override suspend fun buildBackupPayload(): GarageBackupPayload {
        val bikes = dao.getBikesOnce()
        val gears = dao.getAllDrivetrainsOnce().associateBy { it.bikeId }
        val logs = dao.getAllWearLogsOnce()
        return GarageBackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = System.currentTimeMillis(),
            bikes = bikes.map { bike ->
                val gear = gears[bike.id]
                BikeBackupRecord(
                    id = bike.id,
                    name = bike.name,
                    discipline = bike.discipline,
                    riderWeightKg = bike.riderWeightKg,
                    bikeGearWeightKg = bike.bikeGearWeightKg,
                    wheelSize = bike.wheelSize,
                    nominalTireWidthMm = bike.nominalTireWidthMm,
                    rimInternalWidthMm = bike.rimInternalWidthMm,
                    hooklessRim = bike.hooklessRim,
                    casingSetup = bike.casingSetup,
                    surfaceCondition = bike.surfaceCondition,
                    waxIntervalKm = bike.waxIntervalKm,
                    activeChainSlot = bike.activeChainSlot,
                    drivetrainPreset = gear?.presetName ?: "Custom",
                    chainringsCsv = gear?.chainringsCsv ?: "50,34",
                    cassetteCogsCsv = gear?.cassetteCogsCsv ?: "11,12,13,14,15,17,19,21,24,27,30,34",
                    crankLengthMm = gear?.crankLengthMm ?: 172.5,
                    defaultCadenceRpm = gear?.defaultCadenceRpm ?: 90,
                )
            },
            wearLogs = logs.map { log ->
                WearLogBackupRecord(
                    id = log.id,
                    bikeId = log.bikeId,
                    chainSlot = log.chainSlot,
                    eventType = log.eventType,
                    rawKm = log.rawKm,
                    effectiveKm = log.effectiveKm,
                    condition = log.condition,
                    chainElongationPct = log.chainElongationPct,
                    note = log.note,
                    timestampEpochMs = log.timestampEpochMs,
                )
            },
        )
    }

    override suspend fun restoreBackupPayload(payload: GarageBackupPayload): Int {
        val now = System.currentTimeMillis()
        val bikeEntities = payload.bikes.map { b ->
            BikeProfileEntity(
                id = b.id,
                name = b.name,
                discipline = b.discipline,
                riderWeightKg = b.riderWeightKg,
                bikeGearWeightKg = b.bikeGearWeightKg,
                wheelSize = b.wheelSize,
                nominalTireWidthMm = b.nominalTireWidthMm,
                rimInternalWidthMm = b.rimInternalWidthMm,
                hooklessRim = b.hooklessRim,
                casingSetup = b.casingSetup,
                surfaceCondition = b.surfaceCondition,
                waxIntervalKm = b.waxIntervalKm,
                activeChainSlot = b.activeChainSlot,
                updatedAtEpochMs = now,
            )
        }
        val gearEntities = payload.bikes.map { b ->
            DrivetrainGearEntity(
                bikeId = b.id,
                presetName = b.drivetrainPreset,
                chainringsCsv = b.chainringsCsv,
                cassetteCogsCsv = b.cassetteCogsCsv,
                crankLengthMm = b.crankLengthMm,
                defaultCadenceRpm = b.defaultCadenceRpm,
            )
        }
        val validBikeIds = bikeEntities.map { it.id }.toSet()
        val logEntities = payload.wearLogs
            .filter { it.bikeId in validBikeIds }
            .map { l ->
                ChainWearLogEntity(
                    id = l.id,
                    bikeId = l.bikeId,
                    chainSlot = l.chainSlot,
                    eventType = l.eventType,
                    rawKm = l.rawKm,
                    effectiveKm = l.effectiveKm,
                    condition = l.condition,
                    chainElongationPct = l.chainElongationPct,
                    note = l.note,
                    timestampEpochMs = l.timestampEpochMs,
                )
            }
        dao.upsertBikes(bikeEntities)
        dao.upsertDrivetrains(gearEntities)
        dao.upsertWearLogs(logEntities)
        refreshWidgetSafely()
        return bikeEntities.size
    }

    private suspend fun refreshWidgetSafely() {
        runCatching {
            TreadPsiGlanceWidget.refreshAll(context)
        }
    }

    companion object {
        const val DEFAULT_BIKE_ID = "bike-tarmac-default"
    }
}
