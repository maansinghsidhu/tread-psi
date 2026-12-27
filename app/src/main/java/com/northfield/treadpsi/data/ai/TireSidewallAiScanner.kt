package com.northfield.treadpsi.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.treadpsi.domain.model.SidewallScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

interface SidewallAiAnalyzer {
    suspend fun analyzeImageUri(uri: Uri): Result<SidewallScanResult>
    suspend fun analyzePresetSample(sampleIndex: Int): SidewallScanResult
}

/**
 * Parses tire sidewall ETRTO markings and cassette/chainring specs via Firebase AI Logic
 * (gemini-2.5-flash) with deterministic offline/CI preview fallback when google-services.json
 * or connectivity is unavailable.
 */
class TireSidewallAiScanner(
    private val context: Context,
) : SidewallAiAnalyzer {

    private val appContext = context.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    override suspend fun analyzeImageUri(uri: Uri): Result<SidewallScanResult> = withContext(Dispatchers.IO) {
        val bitmap = decodeDownsampledBitmap(uri)
            ?: return@withContext Result.failure(IllegalArgumentException("Unable to decode selected image"))

        if (!isFirebaseReady()) {
            return@withContext Result.success(
                offlineFallbackResult(
                    note = "Offline/CI preview mode: decoded ${bitmap.width}x${bitmap.height} image locally.",
                ),
            )
        }

        return@withContext runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = MODEL_NAME,
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    temperature = 0.2f
                },
            )
            val prompt = """
                Analyze this bicycle tire sidewall or drivetrain photo. Return strict JSON matching:
                {
                  "tireLabel": "string",
                  "nominalTireWidthMm": number (20..75),
                  "rimInternalWidthMm": number (15..35),
                  "hooklessCompatible": boolean,
                  "casingTpi": integer,
                  "recommendedDiscipline": "ROAD" | "GRAVEL" | "MTB" | "COMMUTER",
                  "chainrings": [int],
                  "cassetteCogs": [int],
                  "confidenceNote": "concise note"
                }
            """.trimIndent()

            val response = model.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                },
            )
            val rawJson = cleanJsonFence(response.text.orEmpty())
            val parsed = json.decodeFromString(SidewallScanResult.serializer(), rawJson)
            sanitizeResult(parsed.copy(isLiveCloudAi = true))
        }.recover { err ->
            offlineFallbackResult(
                note = "Offline fallback (${err.javaClass.simpleName}): verify ETRTO specs manually.",
            )
        }
    }

    override suspend fun analyzePresetSample(sampleIndex: Int): SidewallScanResult {
        return when (sampleIndex) {
            1 -> SidewallScanResult(
                tireLabel = "700x40c Gravel Tubeless (40-622 · 120 TPI)",
                nominalTireWidthMm = 40.0,
                rimInternalWidthMm = 24.0,
                hooklessCompatible = true,
                casingTpi = 120,
                recommendedDiscipline = "GRAVEL",
                chainrings = listOf(42),
                cassetteCogs = listOf(10, 12, 14, 16, 18, 21, 24, 28, 32, 36, 42, 52),
                confidenceNote = "Sample ETRTO 40-622 hookless gravel preset (max 72.5 PSI / 5.0 Bar).",
                isLiveCloudAi = false,
            )
            2 -> SidewallScanResult(
                tireLabel = "29x2.35\" Trail Casing (60-622 · 60 TPI)",
                nominalTireWidthMm = 60.0,
                rimInternalWidthMm = 30.0,
                hooklessCompatible = true,
                casingTpi = 60,
                recommendedDiscipline = "MTB",
                chainrings = listOf(32),
                cassetteCogs = listOf(10, 12, 14, 16, 18, 21, 24, 28, 32, 36, 42, 50),
                confidenceNote = "Sample ETRTO 60-622 trail casing & 10-50T Eagle preset.",
                isLiveCloudAi = false,
            )
            else -> offlineFallbackResult(
                note = "Sample ETRTO 28-622 road tubeless & 50/34T 11-34T preset.",
            )
        }
    }

    private fun offlineFallbackResult(note: String): SidewallScanResult {
        return SidewallScanResult(
            tireLabel = "700x28c Road Tubeless (28-622 · 120 TPI)",
            nominalTireWidthMm = 28.0,
            rimInternalWidthMm = 21.0,
            hooklessCompatible = true,
            casingTpi = 120,
            recommendedDiscipline = "ROAD",
            chainrings = listOf(50, 34),
            cassetteCogs = listOf(11, 12, 13, 14, 15, 17, 19, 21, 24, 27, 30, 34),
            confidenceNote = note,
            isLiveCloudAi = false,
        )
    }

    private fun sanitizeResult(raw: SidewallScanResult): SidewallScanResult {
        return raw.copy(
            tireLabel = raw.tireLabel.trim().take(64).ifEmpty { "Scanned Tire" },
            nominalTireWidthMm = raw.nominalTireWidthMm.coerceIn(20.0, 75.0),
            rimInternalWidthMm = raw.rimInternalWidthMm.coerceIn(13.0, 40.0),
            casingTpi = raw.casingTpi.coerceIn(20, 320),
            chainrings = raw.chainrings.filter { it in 20..68 }.distinct().sortedDescending().ifEmpty { listOf(50, 34) },
            cassetteCogs = raw.cassetteCogs.filter { it in 9..56 }.distinct().sorted().ifEmpty {
                listOf(11, 12, 13, 14, 15, 17, 19, 21, 24, 27, 30, 34)
            },
            confidenceNote = raw.confidenceNote.trim().take(180),
        )
    }

    private fun cleanJsonFence(text: String): String {
        val trimmed = text.trim()
        if (!trimmed.startsWith("```")) return trimmed
        return trimmed
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun decodeDownsampledBitmap(uri: Uri): Bitmap? {
        val bytes = appContext.contentResolver.openInputStream(uri)?.use { stream ->
            stream.readBytes()
        } ?: return null
        if (bytes.isEmpty() || bytes.size > MAX_IMAGE_BYTES) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        var sampleSize = 1
        while (maxDim / sampleSize > 1024) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
    }

    private fun isFirebaseReady(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    companion object {
        const val MODEL_NAME = "gemini-2.5-flash"
        private const val MAX_IMAGE_BYTES = 8 * 1024 * 1024
    }
}
