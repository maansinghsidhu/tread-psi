package com.northfield.treadpsi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.treadpsi.R
import com.northfield.treadpsi.domain.engine.TirePressureEngine
import com.northfield.treadpsi.domain.model.BikeDiscipline
import com.northfield.treadpsi.domain.model.CasingSetup
import com.northfield.treadpsi.domain.model.EtrtoSafetyStatus
import com.northfield.treadpsi.domain.model.SurfaceCondition
import com.northfield.treadpsi.domain.model.TirePressureInput
import com.northfield.treadpsi.domain.model.WheelSize
import com.northfield.treadpsi.ui.TreadPsiUiState
import com.northfield.treadpsi.ui.components.DualWheelContactPatchCanvas
import kotlin.math.roundToInt

@Composable
fun PressureWorkbenchScreen(
    state: TreadPsiUiState,
    onSelectDiscipline: (BikeDiscipline) -> Unit,
    onRiderWeightChange: (Double) -> Unit,
    onBikeWeightChange: (Double) -> Unit,
    onSelectWheelSize: (WheelSize) -> Unit,
    onTireWidthChange: (Double) -> Unit,
    onRimWidthChange: (Double) -> Unit,
    onHooklessChange: (Boolean) -> Unit,
    onSelectCasing: (CasingSetup) -> Unit,
    onSelectSurface: (SurfaceCondition) -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = state.pressureInput
    val result = state.pressureResult
    val imperial = state.preferences.useImperialWeightDistance
    val useBar = state.preferences.useBarUnits

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            DualWheelContactPatchCanvas(
                result = result,
                hooklessRim = input.hooklessRim,
                useBar = useBar,
            )
        }

        if (input.hooklessRim || result.etrtoStatus != EtrtoSafetyStatus.SAFE) {
            item {
                EtrtoStatusBanner(
                    status = result.etrtoStatus,
                    idealUnclampedRearPsi = result.idealUnclampedRearPsi,
                )
            }
        }

        item {
            DisciplineLoadCard(
                input = input,
                imperial = imperial,
                onSelectDiscipline = onSelectDiscipline,
                onRiderWeightChange = onRiderWeightChange,
                onBikeWeightChange = onBikeWeightChange,
            )
        }

        item {
            WheelGeometryCard(
                input = input,
                onSelectWheelSize = onSelectWheelSize,
                onTireWidthChange = onTireWidthChange,
                onRimWidthChange = onRimWidthChange,
                onHooklessChange = onHooklessChange,
            )
        }

        item {
            CasingSurfaceCard(
                input = input,
                isPro = state.entitlement.isPro,
                onSelectCasing = onSelectCasing,
                onSelectSurface = onSelectSurface,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DisciplineLoadCard(
    input: TirePressureInput,
    imperial: Boolean,
    onSelectDiscipline: (BikeDiscipline) -> Unit,
    onRiderWeightChange: (Double) -> Unit,
    onBikeWeightChange: (Double) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    InstrumentCard(title = stringResource(R.string.pressure_discipline_section)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BikeDiscipline.entries.forEach { discipline ->
                FilterChip(
                    selected = input.discipline == discipline,
                    onClick = { onSelectDiscipline(discipline) },
                    label = { Text(disciplineLabel(discipline)) },
                    modifier = Modifier.testTag("chip_discipline_${discipline.name}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val riderLabel = if (imperial) {
            stringResource(
                R.string.pressure_rider_weight_lb_fmt,
                input.riderWeightKg / TirePressureEngine.KG_PER_LB,
            )
        } else {
            stringResource(R.string.pressure_rider_weight_kg_fmt, input.riderWeightKg)
        }
        DetentSliderRow(
            label = riderLabel,
            value = input.riderWeightKg.toFloat(),
            valueRange = 40f..145f,
            testTag = "slider_rider_weight",
            onValueChange = { kg -> onRiderWeightChange(kg.toDouble()) },
            onDetentTick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) },
        )

        val bikeLabel = if (imperial) {
            stringResource(
                R.string.pressure_bike_weight_lb_fmt,
                input.bikeAndGearWeightKg / TirePressureEngine.KG_PER_LB,
            )
        } else {
            stringResource(R.string.pressure_bike_weight_kg_fmt, input.bikeAndGearWeightKg)
        }
        DetentSliderRow(
            label = bikeLabel,
            value = input.bikeAndGearWeightKg.toFloat(),
            valueRange = 6f..30f,
            testTag = "slider_bike_weight",
            onValueChange = { kg -> onBikeWeightChange((kg * 2f).roundToInt() / 2.0) },
            onDetentTick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WheelGeometryCard(
    input: TirePressureInput,
    onSelectWheelSize: (WheelSize) -> Unit,
    onTireWidthChange: (Double) -> Unit,
    onRimWidthChange: (Double) -> Unit,
    onHooklessChange: (Boolean) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    InstrumentCard(title = stringResource(R.string.pressure_wheel_tire_section)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WheelSize.entries.forEach { size ->
                FilterChip(
                    selected = input.wheelSize == size,
                    onClick = { onSelectWheelSize(size) },
                    label = { Text(size.label) },
                    modifier = Modifier.testTag("chip_wheel_${size.name}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        DetentSliderRow(
            label = stringResource(R.string.pressure_tire_width_fmt, input.nominalTireWidthMm),
            value = input.nominalTireWidthMm.toFloat(),
            valueRange = 23f..68f,
            testTag = "slider_tire_width",
            onValueChange = { mm -> onTireWidthChange(mm.roundToInt().toDouble()) },
            onDetentTick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) },
        )

        DetentSliderRow(
            label = stringResource(R.string.pressure_rim_width_fmt, input.rimInternalWidthMm),
            value = input.rimInternalWidthMm.toFloat(),
            valueRange = 15f..35f,
            testTag = "slider_rim_width",
            onValueChange = { mm -> onRimWidthChange(mm.roundToInt().toDouble()) },
            onDetentTick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = stringResource(R.string.pressure_hookless_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.pressure_hookless_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = input.hooklessRim,
                onCheckedChange = onHooklessChange,
                modifier = Modifier.testTag("switch_hookless_rim"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CasingSurfaceCard(
    input: TirePressureInput,
    isPro: Boolean,
    onSelectCasing: (CasingSetup) -> Unit,
    onSelectSurface: (SurfaceCondition) -> Unit,
) {
    InstrumentCard(title = stringResource(R.string.pressure_casing_surface_section)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CasingSetup.entries.forEach { casing ->
                FilterChip(
                    selected = input.casingSetup == casing,
                    onClick = { onSelectCasing(casing) },
                    label = { Text(casingLabel(casing)) },
                    modifier = Modifier.testTag("chip_casing_${casing.name}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SurfaceCondition.entries.forEach { surface ->
                val locked = surface.isProPreset && !isPro
                FilterChip(
                    selected = input.surface == surface,
                    onClick = { onSelectSurface(surface) },
                    leadingIcon = if (locked) {
                        { Icon(imageVector = Icons.Outlined.Lock, contentDescription = null) }
                    } else {
                        null
                    },
                    label = { Text(surfaceLabel(surface)) },
                    modifier = Modifier.testTag("chip_surface_${surface.name}"),
                )
            }
        }

        if (!isPro) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.pro_surface_locked_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EtrtoStatusBanner(
    status: EtrtoSafetyStatus,
    idealUnclampedRearPsi: Double,
) {
    val isWarning = status == EtrtoSafetyStatus.CLAMPED_BY_HOOKLESS ||
        status == EtrtoSafetyStatus.INCOMPATIBLE_NARROW_TIRE
    val bgColor = when (status) {
        EtrtoSafetyStatus.SAFE -> MaterialTheme.colorScheme.primaryContainer
        EtrtoSafetyStatus.NEAR_HOOKLESS_CEILING -> MaterialTheme.colorScheme.secondaryContainer
        EtrtoSafetyStatus.CLAMPED_BY_HOOKLESS,
        EtrtoSafetyStatus.INCOMPATIBLE_NARROW_TIRE,
        -> MaterialTheme.colorScheme.errorContainer
    }
    val fgColor = when (status) {
        EtrtoSafetyStatus.SAFE -> MaterialTheme.colorScheme.onPrimaryContainer
        EtrtoSafetyStatus.NEAR_HOOKLESS_CEILING -> MaterialTheme.colorScheme.onSecondaryContainer
        EtrtoSafetyStatus.CLAMPED_BY_HOOKLESS,
        EtrtoSafetyStatus.INCOMPATIBLE_NARROW_TIRE,
        -> MaterialTheme.colorScheme.onErrorContainer
    }
    val message = when (status) {
        EtrtoSafetyStatus.SAFE -> stringResource(R.string.etrto_safe)
        EtrtoSafetyStatus.NEAR_HOOKLESS_CEILING -> stringResource(R.string.etrto_near_ceiling)
        EtrtoSafetyStatus.CLAMPED_BY_HOOKLESS ->
            stringResource(R.string.etrto_clamped_fmt, idealUnclampedRearPsi)
        EtrtoSafetyStatus.INCOMPATIBLE_NARROW_TIRE -> stringResource(R.string.etrto_narrow_tire)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("banner_etrto_alert"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = if (isWarning) Icons.Outlined.WarningAmber else Icons.Outlined.Shield,
            contentDescription = null,
            tint = fgColor,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = fgColor,
        )
    }
}

@Composable
fun InstrumentCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .padding(16.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun DetentSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    testTag: String,
    onValueChange: (Float) -> Unit,
    onDetentTick: () -> Unit,
) {
    var lastStep by remember { mutableIntStateOf(value.roundToInt()) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = { next ->
                val step = next.roundToInt()
                if (step != lastStep) {
                    lastStep = step
                    onDetentTick()
                }
                onValueChange(next)
            },
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}

@Composable
fun disciplineLabel(discipline: BikeDiscipline): String {
    return when (discipline) {
        BikeDiscipline.ROAD -> stringResource(R.string.discipline_road)
        BikeDiscipline.GRAVEL -> stringResource(R.string.discipline_gravel)
        BikeDiscipline.MTB -> stringResource(R.string.discipline_mtb)
        BikeDiscipline.COMMUTER -> stringResource(R.string.discipline_commuter)
    }
}

@Composable
private fun casingLabel(casing: CasingSetup): String {
    return when (casing) {
        CasingSetup.TUBELESS -> stringResource(R.string.casing_tubeless)
        CasingSetup.LATEX_TPU_TUBE -> stringResource(R.string.casing_latex_tpu)
        CasingSetup.BUTYL_TUBE -> stringResource(R.string.casing_butyl)
        CasingSetup.REINFORCED_EBIKE -> stringResource(R.string.casing_reinforced)
    }
}

@Composable
private fun surfaceLabel(surface: SurfaceCondition): String {
    return when (surface) {
        SurfaceCondition.SMOOTH_TARMAC -> stringResource(R.string.surface_smooth_tarmac)
        SurfaceCondition.WORN_ASPHALT -> stringResource(R.string.surface_worn_asphalt)
        SurfaceCondition.WET_TARMAC -> stringResource(R.string.surface_wet_tarmac)
        SurfaceCondition.FINE_GRAVEL -> stringResource(R.string.surface_fine_gravel)
        SurfaceCondition.CHUNKY_GRAVEL -> stringResource(R.string.surface_chunky_gravel)
        SurfaceCondition.MUD_TRAIL -> stringResource(R.string.surface_mud_trail)
    }
}
