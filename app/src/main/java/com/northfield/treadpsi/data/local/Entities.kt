package com.northfield.treadpsi.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "bike_profiles")
data class BikeProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val discipline: String,
    val riderWeightKg: Double,
    val bikeGearWeightKg: Double,
    val wheelSize: String,
    val nominalTireWidthMm: Double,
    val rimInternalWidthMm: Double,
    val hooklessRim: Boolean,
    val casingSetup: String,
    val surfaceCondition: String,
    val waxIntervalKm: Double,
    val activeChainSlot: String,
    val updatedAtEpochMs: Long,
    val isSample: Boolean = false,
)

@Entity(
    tableName = "drivetrain_gears",
    foreignKeys = [
        ForeignKey(
            entity = BikeProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["bikeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["bikeId"])],
)
data class DrivetrainGearEntity(
    @PrimaryKey val bikeId: String,
    val presetName: String,
    val chainringsCsv: String,
    val cassetteCogsCsv: String,
    val crankLengthMm: Double,
    val defaultCadenceRpm: Int,
)

@Entity(
    tableName = "chain_wear_logs",
    foreignKeys = [
        ForeignKey(
            entity = BikeProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["bikeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["bikeId"])],
)
data class ChainWearLogEntity(
    @PrimaryKey val id: String,
    val bikeId: String,
    val chainSlot: String,
    val eventType: String,
    val rawKm: Double,
    val effectiveKm: Double,
    val condition: String,
    val chainElongationPct: Double?,
    val note: String,
    val timestampEpochMs: Long,
)
