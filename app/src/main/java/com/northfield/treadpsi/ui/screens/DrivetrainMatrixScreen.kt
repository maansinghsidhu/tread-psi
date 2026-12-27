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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.treadpsi.R
import com.northfield.treadpsi.domain.engine.DrivetrainEngine
import com.northfield.treadpsi.domain.model.DrivetrainSpec
import com.northfield.treadpsi.domain.model.GearCell
import com.northfield.treadpsi.ui.TreadPsiUiState
import com.northfield.treadpsi.ui.theme.MonoMetricStyle
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrivetrainMatrixScreen(
    state: TreadPsiUiState,
    onSelectPreset: (DrivetrainSpec) -> Unit,
    onCadenceChange: (Int) -> Unit,
    onCrankLengthChange: (Double) -> Unit,
    onUpdateCustomGears: (String, String) -> Unit,
    onExportTopTubePdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val spec = state.drivetrainSpec
    val matrix = state.drivetrainMatrix
    val imperial = state.preferences.useImperialWeightDistance
    var showEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("drivetrain_matrix_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            InstrumentCard(title = stringResource(R.string.drivetrain_title)) {
                Text(
                    text = stringResource(
                        R.string.drivetrain_range_summary_fmt,
                        matrix.minRatio,
                        matrix.maxRatio,
                        matrix.minSpeedKmh,
                        matrix.maxSpeedKmh,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("btn_custom_gears"),
                    ) {
                        Icon(imageVector = Icons.Outlined.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text(text = stringResource(R.string.drivetrain_edit_custom))
                    }
                    Button(
                        onClick = onExportTopTubePdf,
                        modifier = Modifier.testTag("btn_export_top_tube_pdf"),
                    ) {
                        Icon(imageVector = Icons.Outlined.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text(
                            text = stringResource(
                                if (state.entitlement.isPro) {
                                    R.string.drivetrain_export_pdf_ready
                                } else {
                                    R.string.drivetrain_export_pdf
                                },
                            ),
                        )
                    }
                }
            }
        }

        item {
            InstrumentCard(title = stringResource(R.string.drivetrain_preset_section)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DrivetrainEngine.presets.forEachIndexed { idx, preset ->
                        FilterChip(
                            selected = spec.chainrings == preset.chainrings &&
                                spec.cassetteCogs == preset.cassetteCogs,
                            onClick = { onSelectPreset(preset) },
                            label = { Text(preset.presetName) },
                            modifier = Modifier.testTag("chip_preset_$idx"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.drivetrain_cadence_fmt, spec.cadenceRpm),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("text_cadence_value"),
                )
                Slider(
                    value = spec.cadenceRpm.toFloat(),
                    onValueChange = { next ->
                        val rpm = next.roundToInt()
                        if (rpm != spec.cadenceRpm) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCadenceChange(rpm)
                        }
                    },
                    valueRange = 50f..125f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("slider_cadence"),
                )

                Text(
                    text = stringResource(R.string.drivetrain_crank_fmt, spec.crankLengthMm),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(165.0, 170.0, 172.5, 175.0).forEach { crank ->
                        FilterChip(
                            selected = spec.crankLengthMm == crank,
                            onClick = { onCrankLengthChange(crank) },
                            label = { Text(String.format(Locale.US, "%.1f", crank)) },
                        )
                    }
                }
            }
        }

        item {
            MatrixTableHeader()
        }

        items(
            items = matrix.cells,
            key = { "${it.chainringIndex}-${it.cogIndex}" },
        ) { cell ->
            GearMatrixRow(cell = cell, imperial = imperial)
        }
    }

    if (showEditDialog) {
        CustomDrivetrainDialog(
            initialRings = spec.chainrings.joinToString(","),
            initialCogs = spec.cassetteCogs.joinToString(","),
            onDismiss = { showEditDialog = false },
            onSave = { rings, cogs ->
                onUpdateCustomGears(rings, cogs)
                showEditDialog = false
            },
        )
    }
}

@Composable
private fun MatrixTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.drivetrain_col_gear),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(1.2f),
        )
        Text(
            text = stringResource(R.string.drivetrain_col_ratio),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(0.9f),
        )
        Text(
            text = stringResource(R.string.drivetrain_col_inches),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(0.9f),
        )
        Text(
            text = stringResource(R.string.drivetrain_col_gain),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(0.8f),
        )
        Text(
            text = stringResource(R.string.drivetrain_col_speed),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(1.2f),
        )
    }
}

@Composable
private fun GearMatrixRow(cell: GearCell, imperial: Boolean) {
    val speedStr = if (imperial) {
        String.format(Locale.US, "%.1f mph", cell.speedMph)
    } else {
        String.format(Locale.US, "%.1f km/h", cell.speedKmh)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (cell.isCrossChained) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
            )
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${cell.chainringTeeth}/${cell.cogTeeth}T",
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1.2f),
            )
            Text(
                text = String.format(Locale.US, "%.2f", cell.ratio),
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.9f),
            )
            Text(
                text = String.format(Locale.US, "%.1f\"", cell.gearInches),
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(0.9f),
            )
            Text(
                text = String.format(Locale.US, "%.2f", cell.gainRatio),
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.8f),
            )
            Text(
                text = speedStr,
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1.2f),
            )
        }
        if (cell.isCrossChained) {
            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.drivetrain_cross_chain_badge),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun CustomDrivetrainDialog(
    initialRings: String,
    initialCogs: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var ringsText by remember { mutableStateOf(initialRings) }
    var cogsText by remember { mutableStateOf(initialCogs) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.drivetrain_dialog_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = ringsText,
                    onValueChange = { ringsText = it },
                    label = { Text(stringResource(R.string.drivetrain_chainrings_label)) },
                    singleLine = true,
                    modifier = Modifier.testTag("input_chainrings"),
                )
                OutlinedTextField(
                    value = cogsText,
                    onValueChange = { cogsText = it },
                    label = { Text(stringResource(R.string.drivetrain_cassette_label)) },
                    singleLine = true,
                    modifier = Modifier.testTag("input_cassette_cogs"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(ringsText, cogsText) },
                modifier = Modifier.testTag("btn_save_custom_gears"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
