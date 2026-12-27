package com.northfield.treadpsi.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.treadpsi.R
import com.northfield.treadpsi.domain.engine.TirePressureEngine
import com.northfield.treadpsi.domain.model.EtrtoSafetyStatus
import com.northfield.treadpsi.domain.model.TirePressureResult
import com.northfield.treadpsi.ui.theme.BrandAmber
import com.northfield.treadpsi.ui.theme.BrandTeal
import com.northfield.treadpsi.ui.theme.GaugeDangerRed
import com.northfield.treadpsi.ui.theme.MonoMetricStyle
import java.util.Locale

/**
 * Signature bespoke Compose Canvas control rendering live Front & Rear tire pressure arcs,
 * contact-patch casing deformation silhouettes, and ETRTO hookless 72.5 PSI ceiling thresholds.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DualWheelContactPatchCanvas(
    result: TirePressureResult,
    hooklessRim: Boolean,
    useBar: Boolean,
    modifier: Modifier = Modifier,
) {
    val maxGaugePsi = if (hooklessRim) 85f else 120f
    val animatedFrontFrac by animateFloatAsState(
        targetValue = (result.frontPsi.toFloat() / maxGaugePsi).coerceIn(0.08f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "frontGauge",
    )
    val animatedRearFrac by animateFloatAsState(
        targetValue = (result.rearPsi.toFloat() / maxGaugePsi).coerceIn(0.08f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "rearGauge",
    )
    val animatedDeflection by animateFloatAsState(
        targetValue = ((result.estimatedDeformationPct.toFloat() - 10f) / 16f).coerceIn(0.15f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "deflection",
    )

    val frontText = formatPressure(result.frontPsi, result.frontBar, useBar)
    val rearText = formatPressure(result.rearPsi, result.rearBar, useBar)
    val unitLabel = stringResource(if (useBar) R.string.unit_bar else R.string.unit_psi)
    val canvasCd = stringResource(
        R.string.pressure_canvas_cd_fmt,
        "$frontText $unitLabel",
        "$rearText $unitLabel",
        result.measuredTireWidthMm,
    )

    val surfaceTrack = MaterialTheme.colorScheme.surfaceContainerHigh
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val alertColor = when (result.etrtoStatus) {
        EtrtoSafetyStatus.SAFE -> BrandTeal
        EtrtoSafetyStatus.NEAR_HOOKLESS_CEILING -> BrandAmber
        EtrtoSafetyStatus.CLAMPED_BY_HOOKLESS,
        EtrtoSafetyStatus.INCOMPATIBLE_NARROW_TIRE,
        -> GaugeDangerRed
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        PressureHeaderRow(
            frontText = frontText,
            rearText = rearText,
            unitLabel = unitLabel,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .testTag("canvas_contact_patch")
                .semantics { contentDescription = canvasCd },
        ) {
            val halfW = size.width / 2f
            val wheelRadius = minOf(halfW * 0.42f, size.height * 0.36f)
            val frontCenter = Offset(halfW * 0.5f, size.height * 0.48f)
            val rearCenter = Offset(halfW * 1.5f, size.height * 0.48f)
            val hooklessFraction = (TirePressureEngine.HOOKLESS_ETRTO_MAX_PSI.toFloat() / maxGaugePsi)
                .coerceIn(0.4f, 0.96f)

            drawWheelTelemetry(
                center = frontCenter,
                radius = wheelRadius,
                pressureFraction = animatedFrontFrac,
                deflection = animatedDeflection,
                hooklessRim = hooklessRim,
                hooklessLimitFraction = hooklessFraction,
                trackColor = surfaceTrack,
                activeColor = primaryColor,
                warningColor = alertColor,
                rimColor = onSurfaceColor.copy(alpha = 0.25f),
            )

            drawWheelTelemetry(
                center = rearCenter,
                radius = wheelRadius,
                pressureFraction = animatedRearFrac,
                deflection = animatedDeflection,
                hooklessRim = hooklessRim,
                hooklessLimitFraction = hooklessFraction,
                trackColor = surfaceTrack,
                activeColor = secondaryColor,
                warningColor = alertColor,
                rimColor = onSurfaceColor.copy(alpha = 0.25f),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TelemetryBadge(
                text = stringResource(
                    R.string.pressure_weight_split_fmt,
                    result.frontWeightPct,
                    result.rearWeightPct,
                ),
            )
            TelemetryBadge(
                text = stringResource(
                    R.string.pressure_measured_width_fmt,
                    result.measuredTireWidthMm,
                    result.widthExpansionMm,
                ),
            )
            TelemetryBadge(
                text = stringResource(
                    R.string.pressure_deformation_fmt,
                    result.estimatedDeformationPct,
                ),
            )
        }
    }
}

@Composable
private fun PressureHeaderRow(
    frontText: String,
    rearText: String,
    unitLabel: String,
    primaryColor: Color,
    secondaryColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.pressure_front_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "$frontText $unitLabel",
                style = MonoMetricStyle.copy(
                    fontSize = MaterialTheme.typography.displaySmall.fontSize,
                ),
                color = primaryColor,
                modifier = Modifier.testTag("text_front_psi"),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = stringResource(R.string.pressure_rear_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "$rearText $unitLabel",
                style = MonoMetricStyle.copy(
                    fontSize = MaterialTheme.typography.displaySmall.fontSize,
                ),
                color = secondaryColor,
                modifier = Modifier.testTag("text_rear_psi"),
            )
        }
    }
}

@Composable
private fun TelemetryBadge(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

private fun DrawScope.drawWheelTelemetry(
    center: Offset,
    radius: Float,
    pressureFraction: Float,
    deflection: Float,
    hooklessRim: Boolean,
    hooklessLimitFraction: Float,
    trackColor: Color,
    activeColor: Color,
    warningColor: Color,
    rimColor: Color,
) {
    val startAngle = 140f
    val totalSweep = 260f
    val strokePx = 11.dp.toPx()
    val arcTopLeft = Offset(center.x - radius, center.y - radius)
    val arcSize = Size(radius * 2f, radius * 2f)

    // Outer gauge track
    drawArc(
        color = trackColor,
        startAngle = startAngle,
        sweepAngle = totalSweep,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )

    // Hookless ceiling danger zone arc above 72.5 PSI
    if (hooklessRim) {
        val dangerStart = startAngle + totalSweep * hooklessLimitFraction
        val dangerSweep = totalSweep * (1f - hooklessLimitFraction)
        drawArc(
            color = BrandAmber.copy(alpha = 0.55f),
            startAngle = dangerStart,
            sweepAngle = dangerSweep,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }

    // Active recommended PSI arc
    drawArc(
        color = if (hooklessRim && pressureFraction >= hooklessLimitFraction - 0.04f) {
            warningColor
        } else {
            activeColor
        },
        startAngle = startAngle,
        sweepAngle = totalSweep * pressureFraction,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )

    // Inner tire casing cross-section & contact patch deformation silhouette
    val tireWidth = radius * 0.56f
    val patchY = center.y + radius * 0.62f
    val flattenAmount = (4f + deflection * 10f).dp.toPx()
    val casingTop = center.y - radius * 0.34f
    val patchHalfWidth = tireWidth * (0.55f + deflection * 0.35f)

    val casingPath = Path().apply {
        moveTo(center.x - patchHalfWidth, patchY)
        cubicTo(
            center.x - tireWidth * 0.85f,
            patchY - flattenAmount,
            center.x - tireWidth * 0.72f,
            casingTop,
            center.x,
            casingTop,
        )
        cubicTo(
            center.x + tireWidth * 0.72f,
            casingTop,
            center.x + tireWidth * 0.85f,
            patchY - flattenAmount,
            center.x + patchHalfWidth,
            patchY,
        )
        close()
    }
    drawPath(
        path = casingPath,
        color = activeColor.copy(alpha = 0.14f),
    )
    drawPath(
        path = casingPath,
        color = activeColor,
        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
    )

    // Contact patch road bar
    drawRoundRect(
        color = warningColor,
        topLeft = Offset(center.x - patchHalfWidth, patchY + 3.dp.toPx()),
        size = Size(patchHalfWidth * 2f, 4.dp.toPx()),
        cornerRadius = CornerRadius(4f, 4f),
    )

    // Rim channel U-line
    drawLine(
        color = rimColor,
        start = Offset(center.x - tireWidth * 0.45f, center.y - radius * 0.02f),
        end = Offset(center.x + tireWidth * 0.45f, center.y - radius * 0.02f),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

fun formatPressure(psi: Double, bar: Double, useBar: Boolean): String {
    return if (useBar) {
        String.format(Locale.US, "%.2f", bar)
    } else {
        String.format(Locale.US, "%.1f", psi)
    }
}
