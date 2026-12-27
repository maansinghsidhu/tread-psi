package com.northfield.treadpsi.domain.model

import kotlinx.serialization.Serializable

enum class BikeDiscipline(val frontWeightFraction: Double, val rearWeightFraction: Double) {
    ROAD(frontWeightFraction = 0.44, rearWeightFraction = 0.56),
    GRAVEL(frontWeightFraction = 0.43, rearWeightFraction = 0.57),
    MTB(frontWeightFraction = 0.41, rearWeightFraction = 0.59),
    COMMUTER(frontWeightFraction = 0.38, rearWeightFraction = 0.62),
}

enum class WheelSize(val isoMm: Int, val label: String) {
    W700C(622, "700c (622)"),
    W650B(584, "650b (584)"),
    W29(622, "29\" (622)"),
    W275(584, "27.5\" (584)"),
    W26(559, "26\" (559)"),
    W20(406, "20\" (406)"),
}

enum class CasingSetup(val pressureFactor: Double) {
    TUBELESS(0.94),
    LATEX_TPU_TUBE(0.97),
    BUTYL_TUBE(1.03),
    REINFORCED_EBIKE(1.08),
}

enum class SurfaceCondition(val pressureFactor: Double, val isProPreset: Boolean) {
    SMOOTH_TARMAC(1.04, false),
    WORN_ASPHALT(1.00, false),
    WET_TARMAC(0.91, true),
    FINE_GRAVEL(0.90, false),
    CHUNKY_GRAVEL(0.82, false),
    MUD_TRAIL(0.76, true),
}

enum class EtrtoSafetyStatus {
    SAFE,
    NEAR_HOOKLESS_CEILING,
    CLAMPED_BY_HOOKLESS,
    INCOMPATIBLE_NARROW_TIRE,
}

data class TirePressureInput(
    val discipline: BikeDiscipline = BikeDiscipline.ROAD,
    val riderWeightKg: Double = 74.0,
    val bikeAndGearWeightKg: Double = 9.0,
    val wheelSize: WheelSize = WheelSize.W700C,
    val nominalTireWidthMm: Double = 28.0,
    val rimInternalWidthMm: Double = 21.0,
    val hooklessRim: Boolean = false,
    val casingSetup: CasingSetup = CasingSetup.TUBELESS,
    val surface: SurfaceCondition = SurfaceCondition.WORN_ASPHALT,
)

data class TirePressureResult(
    val frontPsi: Double,
    val rearPsi: Double,
    val frontBar: Double,
    val rearBar: Double,
    val idealUnclampedFrontPsi: Double,
    val idealUnclampedRearPsi: Double,
    val measuredTireWidthMm: Double,
    val widthExpansionMm: Double,
    val frontWeightPct: Int,
    val rearWeightPct: Int,
    val estimatedDeformationPct: Double,
    val minSafePsi: Double,
    val hooklessMaxPsi: Double,
    val etrtoStatus: EtrtoSafetyStatus,
)

enum class ChainSlot {
    CHAIN_A,
    CHAIN_B,
}

enum class WearCondition(val wearMultiplier: Double) {
    DRY(1.0),
    DUSTY_GRAVEL(1.25),
    WET_RAIN(1.65),
    MUD(2.10),
}

enum class WaxEventType {
    RIDE,
    REWAX,
    CHAIN_SWAP,
    WEAR_CHECK,
}

enum class WaxServiceStatus {
    FRESH,
    DUE_SOON,
    OVERDUE,
}

data class WaxSummary(
    val activeChainSlot: ChainSlot,
    val rawKmSinceWax: Double,
    val effectiveKmSinceWax: Double,
    val serviceIntervalKm: Double,
    val remainingKm: Double,
    val progressFraction: Float,
    val status: WaxServiceStatus,
    val totalBikeKm: Double,
    val latestChainElongationPct: Double?,
)

data class DrivetrainSpec(
    val presetName: String = "50/34T · 11-34T",
    val chainrings: List<Int> = listOf(50, 34),
    val cassetteCogs: List<Int> = listOf(11, 12, 13, 14, 15, 17, 19, 21, 24, 27, 30, 34),
    val crankLengthMm: Double = 172.5,
    val cadenceRpm: Int = 90,
)

data class GearCell(
    val chainringIndex: Int,
    val chainringTeeth: Int,
    val cogIndex: Int,
    val cogTeeth: Int,
    val ratio: Double,
    val gearInches: Double,
    val gainRatio: Double,
    val rolloutMeters: Double,
    val speedKmh: Double,
    val speedMph: Double,
    val isCrossChained: Boolean,
)

data class DrivetrainMatrixResult(
    val cells: List<GearCell>,
    val minRatio: Double,
    val maxRatio: Double,
    val minSpeedKmh: Double,
    val maxSpeedKmh: Double,
    val crossChainedCount: Int,
)

@Serializable
data class SidewallScanResult(
    val tireLabel: String = "700x28c Tubeless",
    val nominalTireWidthMm: Double = 28.0,
    val rimInternalWidthMm: Double = 21.0,
    val hooklessCompatible: Boolean = false,
    val casingTpi: Int = 120,
    val recommendedDiscipline: String = "ROAD",
    val chainrings: List<Int> = listOf(50, 34),
    val cassetteCogs: List<Int> = listOf(11, 12, 13, 14, 15, 17, 19, 21, 24, 28, 32, 34),
    val confidenceNote: String = "",
    val isLiveCloudAi: Boolean = false,
)

@Serializable
data class BikeBackupRecord(
    val id: String,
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
    val drivetrainPreset: String,
    val chainringsCsv: String,
    val cassetteCogsCsv: String,
    val crankLengthMm: Double,
    val defaultCadenceRpm: Int,
)

@Serializable
data class WearLogBackupRecord(
    val id: String,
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

@Serializable
data class GarageBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val bikes: List<BikeBackupRecord>,
    val wearLogs: List<WearLogBackupRecord>,
)
