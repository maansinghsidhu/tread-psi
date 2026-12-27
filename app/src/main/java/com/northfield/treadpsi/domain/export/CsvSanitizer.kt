package com.northfield.treadpsi.domain.export

import com.northfield.treadpsi.domain.model.BikeBackupRecord
import com.northfield.treadpsi.domain.model.GarageBackupPayload
import com.northfield.treadpsi.domain.model.WearLogBackupRecord
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Neutralizes spreadsheet formula injection in CSV exports and bounds imported backup JSON payloads.
 */
object CsvSanitizer {

    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_BIKES = 100
    const val MAX_IMPORT_LOGS = 500

    private val dangerousPrefixes = charArrayOf('=', '+', '-', '@', '\t', '\r')
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun sanitizeCell(raw: String): String {
        val trimmedLeading = raw.trimStart()
        val firstChar: Char? = trimmedLeading.firstOrNull()
        val neutralized = if (firstChar != null && firstChar in dangerousPrefixes) {
            "'$raw"
        } else {
            raw
        }
        val escapedQuotes = neutralized.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun buildMaintenanceCsv(
        bikeNamesById: Map<String, String>,
        logs: List<WearLogBackupRecord>,
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val header = listOf(
            "Timestamp",
            "Bike",
            "ChainSlot",
            "EventType",
            "RawKm",
            "EffectiveKm",
            "Condition",
            "WearPct",
            "Note",
        ).joinToString(",") { sanitizeCell(it) }

        val rows = logs.sortedByDescending { it.timestampEpochMs }.map { log ->
            val ts = dateFormat.format(Date(log.timestampEpochMs))
            val bikeName = bikeNamesById[log.bikeId] ?: log.bikeId
            val wear = log.chainElongationPct?.let { String.format(Locale.US, "%.2f", it) } ?: ""
            listOf(
                ts,
                bikeName,
                log.chainSlot,
                log.eventType,
                String.format(Locale.US, "%.1f", log.rawKm),
                String.format(Locale.US, "%.1f", log.effectiveKm),
                log.condition,
                wear,
                log.note,
            ).joinToString(",") { sanitizeCell(it) }
        }

        return (listOf(header) + rows).joinToString(separator = "\n")
    }

    fun encodeBackupJson(payload: GarageBackupPayload): String {
        return json.encodeToString(GarageBackupPayload.serializer(), payload)
    }

    fun parseBoundedBackupJson(rawBytes: ByteArray): Result<GarageBackupPayload> {
        if (rawBytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty backup file"))
        }
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 2 MB safety limit"))
        }
        return runCatching {
            val decoded = json.decodeFromString(
                GarageBackupPayload.serializer(),
                rawBytes.decodeToString(),
            )
            require(decoded.bikes.size <= MAX_IMPORT_BIKES) {
                "Too many bikes in backup (max $MAX_IMPORT_BIKES)"
            }
            require(decoded.wearLogs.size <= MAX_IMPORT_LOGS) {
                "Too many logs in backup (max $MAX_IMPORT_LOGS)"
            }
            decoded.copy(
                bikes = decoded.bikes.map { sanitizeBikeRecord(it) },
                wearLogs = decoded.wearLogs.map { sanitizeLogRecord(it) },
            )
        }
    }

    private fun sanitizeBikeRecord(record: BikeBackupRecord): BikeBackupRecord {
        return record.copy(
            name = record.name.trim().take(60).ifEmpty { "Bike" },
            riderWeightKg = record.riderWeightKg.coerceIn(30.0, 180.0),
            bikeGearWeightKg = record.bikeGearWeightKg.coerceIn(5.0, 45.0),
            nominalTireWidthMm = record.nominalTireWidthMm.coerceIn(20.0, 75.0),
            rimInternalWidthMm = record.rimInternalWidthMm.coerceIn(13.0, 40.0),
            waxIntervalKm = record.waxIntervalKm.coerceIn(50.0, 1200.0),
            crankLengthMm = record.crankLengthMm.coerceIn(145.0, 185.0),
            defaultCadenceRpm = record.defaultCadenceRpm.coerceIn(40, 140),
        )
    }

    private fun sanitizeLogRecord(record: WearLogBackupRecord): WearLogBackupRecord {
        return record.copy(
            rawKm = record.rawKm.coerceIn(0.0, 2000.0),
            effectiveKm = record.effectiveKm.coerceIn(0.0, 4500.0),
            chainElongationPct = record.chainElongationPct?.coerceIn(0.0, 3.0),
            note = record.note.trim().take(160),
        )
    }
}
