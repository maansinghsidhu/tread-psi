package com.northfield.treadpsi.domain.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.treadpsi.domain.engine.TirePressureEngine
import com.northfield.treadpsi.domain.model.DrivetrainMatrixResult
import com.northfield.treadpsi.domain.model.SurfaceCondition
import com.northfield.treadpsi.domain.model.TirePressureInput
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * Renders a printable Top-Tube Gear Ratio & Surface-Condition PSI Cheat-Sheet PDF
 * formatted for stem/top-tube sticker trimming or workshop clipboard.
 */
object TopTubePdfBuilder {

    private const val PAGE_WIDTH = 595 // A4 points
    private const val PAGE_HEIGHT = 842

    fun createTopTubeCheatSheetPdf(
        context: Context,
        bikeName: String,
        input: TirePressureInput,
        matrix: DrivetrainMatrixResult,
        cadenceRpm: Int,
        useBar: Boolean,
    ): File {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = bikeName.replace(Regex("[^A-Za-z0-9_-]"), "_").take(24).ifEmpty { "bike" }
        val outFile = File(outDir, "TreadPsi_${safeName}_TopTube.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        drawCheatSheet(canvas, bikeName, input, matrix, cadenceRpm, useBar)

        document.finishPage(page)
        FileOutputStream(outFile).use { stream ->
            document.writeTo(stream)
        }
        document.close()
        return outFile
    }

    private fun drawCheatSheet(
        canvas: Canvas,
        bikeName: String,
        input: TirePressureInput,
        matrix: DrivetrainMatrixResult,
        cadenceRpm: Int,
        useBar: Boolean,
    ) {
        val titlePaint = Paint().apply {
            color = Color.rgb(10, 110, 101)
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(15, 23, 22)
            textSize = 13f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 39)
            textSize = 11f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        val borderPaint = Paint().apply {
            color = Color.rgb(13, 148, 136)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }

        var y = 48f
        canvas.drawText("TREADPSI TOP-TUBE TELEMETRY SHEET", 40f, y, titlePaint)
        y += 22f
        canvas.drawText(
            "BIKE: $bikeName | WHEEL: ${input.wheelSize.label} | TIRE: ${input.nominalTireWidthMm.toInt()}mm",
            40f,
            y,
            bodyPaint,
        )
        y += 16f
        canvas.drawText(
            "RIM INTERNAL: ${input.rimInternalWidthMm.toInt()}mm | HOOKLESS: ${if (input.hooklessRim) "YES (72.5 PSI MAX)" else "NO"}",
            40f,
            y,
            bodyPaint,
        )

        y += 28f
        canvas.drawText("SURFACE PRESSURE PRESETS (F / R)", 40f, y, sectionPaint)
        y += 12f
        canvas.drawRect(40f, y, 555f, y + 128f, borderPaint)
        var rowY = y + 20f
        SurfaceCondition.entries.forEach { surf ->
            val res = TirePressureEngine.calculate(input.copy(surface = surf))
            val text = if (useBar) {
                String.format(Locale.US, "%-16s  F: %.2f BAR   R: %.2f BAR", surf.name, res.frontBar, res.rearBar)
            } else {
                String.format(Locale.US, "%-16s  F: %.1f PSI   R: %.1f PSI", surf.name, res.frontPsi, res.rearPsi)
            }
            canvas.drawText(text, 54f, rowY, bodyPaint)
            rowY += 18f
        }

        y += 156f
        canvas.drawText("DRIVETRAIN MATRIX @ $cadenceRpm RPM", 40f, y, sectionPaint)
        y += 18f
        canvas.drawText("RING / COG    RATIO    GEAR IN    GAIN    KM/H    MPH    NOTE", 40f, y, bodyPaint)
        y += 14f
        val maxRows = matrix.cells.take(28)
        for (cell in maxRows) {
            val flag = if (cell.isCrossChained) "CROSS" else "OK"
            val line = String.format(
                Locale.US,
                "%2dT / %2dT     %4.2f     %5.1f\"     %4.2f    %4.1f    %4.1f   %s",
                cell.chainringTeeth,
                cell.cogTeeth,
                cell.ratio,
                cell.gearInches,
                cell.gainRatio,
                cell.speedKmh,
                cell.speedMph,
                flag,
            )
            canvas.drawText(line, 40f, y, bodyPaint)
            y += 15f
            if (y > PAGE_HEIGHT - 40f) break
        }
    }
}
