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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Loop
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.treadpsi.R
import com.northfield.treadpsi.data.local.ChainWearLogEntity
import com.northfield.treadpsi.domain.engine.WaxTrackerEngine
import com.northfield.treadpsi.domain.model.ChainSlot
import com.northfield.treadpsi.domain.model.WaxServiceStatus
import com.northfield.treadpsi.domain.model.WaxSummary
import com.northfield.treadpsi.domain.model.WearCondition
import com.northfield.treadpsi.ui.TreadPsiUiState
import com.northfield.treadpsi.ui.theme.MonoMetricStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WaxLogScreen(
    state: TreadPsiUiState,
    onSelectCondition: (WearCondition) -> Unit,
    onQuickRideKm: (Double, String) -> Unit,
    onOpenCustomRideDialog: (Boolean) -> Unit,
    onMarkRewaxed: () -> Unit,
    onLogWearPct: (Double, String) -> Unit,
    onRotateChain: () -> Unit,
    onUpdateWaxIntervalKm: (Double) -> Unit,
    onDeleteLog: (String) -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val imperial = state.preferences.useImperialWeightDistance
    var showWearDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            WaxOdometerCard(
                summary = state.waxSummary,
                imperial = imperial,
                onRotateChain = onRotateChain,
                onUpdateWaxIntervalKm = onUpdateWaxIntervalKm,
            )
        }

        item {
            QuickRideLogCard(
                selectedCondition = state.selectedRideCondition,
                imperial = imperial,
                onSelectCondition = onSelectCondition,
                onQuickRideKm = onQuickRideKm,
                onOpenCustomRide = { onOpenCustomRideDialog(true) },
                onMarkRewaxed = onMarkRewaxed,
                onOpenWearCheck = { showWearDialog = true },
                onExportCsv = onExportCsv,
            )
        }

        item {
            Text(
                text = stringResource(R.string.wax_history_section),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (state.activeBikeLogs.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.wax_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(16.dp),
                )
            }
        } else {
            items(state.activeBikeLogs, key = { it.id }) { entry ->
                WearLogRow(entry = entry, onDelete = { onDeleteLog(entry.id) })
            }
        }
    }

    if (state.showCustomRideDialog) {
        CustomRideDialog(
            imperial = imperial,
            onDismiss = { onOpenCustomRideDialog(false) },
            onSave = { distKm, note ->
                onQuickRideKm(distKm, note)
                onOpenCustomRideDialog(false)
            },
        )
    }

    if (showWearDialog) {
        WearCheckDialog(
            onDismiss = { showWearDialog = false },
            onSave = { pct, note ->
                onLogWearPct(pct, note)
                showWearDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WaxOdometerCard(
    summary: WaxSummary,
    imperial: Boolean,
    onRotateChain: () -> Unit,
    onUpdateWaxIntervalKm: (Double) -> Unit,
) {
    val remainingDisplay = if (imperial) {
        stringResource(R.string.wax_remaining_mi_fmt, summary.remainingKm / WaxTrackerEngine.KM_PER_MILE)
    } else {
        stringResource(R.string.wax_remaining_km_fmt, summary.remainingKm)
    }

    val statusLabel = when (summary.status) {
        WaxServiceStatus.FRESH -> stringResource(R.string.wax_fresh_label)
        WaxServiceStatus.DUE_SOON -> stringResource(R.string.wax_due_soon_label)
        WaxServiceStatus.OVERDUE -> stringResource(R.string.wax_overdue_label)
    }

    val progressColor = when (summary.status) {
        WaxServiceStatus.FRESH -> MaterialTheme.colorScheme.primary
        WaxServiceStatus.DUE_SOON -> MaterialTheme.colorScheme.secondary
        WaxServiceStatus.OVERDUE -> MaterialTheme.colorScheme.error
    }

    InstrumentCard(title = stringResource(R.string.wax_title)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (summary.activeChainSlot == ChainSlot.CHAIN_A) {
                    stringResource(R.string.wax_chain_slot_a)
                } else {
                    stringResource(R.string.wax_chain_slot_b)
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            TextButton(
                onClick = onRotateChain,
                modifier = Modifier.testTag("btn_swap_chain"),
            ) {
                Icon(imageVector = Icons.Outlined.Loop, contentDescription = null)
                Spacer(modifier = Modifier.padding(3.dp))
                Text(text = stringResource(R.string.wax_swap_chain_pro))
            }
        }

        Text(
            text = remainingDisplay,
            style = MonoMetricStyle.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize),
            color = progressColor,
            modifier = Modifier.testTag("text_wax_remaining"),
        )
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { summary.progressFraction.coerceIn(0f, 1f) },
            color = progressColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp)),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = statusLabel,
            style = MaterialTheme.typography.bodySmall,
            color = progressColor,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(
                R.string.wax_effective_vs_interval_fmt,
                summary.effectiveKmSinceWax,
                summary.serviceIntervalKm,
                summary.rawKmSinceWax,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.wax_total_bike_km_fmt, summary.totalBikeKm),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.wax_interval_fmt, summary.serviceIntervalKm),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(200.0, 250.0, 300.0, 400.0).forEach { interval ->
                FilterChip(
                    selected = summary.serviceIntervalKm == interval,
                    onClick = { onUpdateWaxIntervalKm(interval) },
                    label = { Text("${interval.toInt()} km") },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickRideLogCard(
    selectedCondition: WearCondition,
    imperial: Boolean,
    onSelectCondition: (WearCondition) -> Unit,
    onQuickRideKm: (Double, String) -> Unit,
    onOpenCustomRide: () -> Unit,
    onMarkRewaxed: () -> Unit,
    onOpenWearCheck: () -> Unit,
    onExportCsv: () -> Unit,
) {
    InstrumentCard(title = stringResource(R.string.wax_quick_ride_section)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WearCondition.entries.forEach { condition ->
                FilterChip(
                    selected = selectedCondition == condition,
                    onClick = { onSelectCondition(condition) },
                    label = { Text(wearConditionLabel(condition)) },
                    modifier = Modifier.testTag("chip_condition_${condition.name}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(15.0, 30.0, 50.0, 100.0).forEach { km ->
                val chipLabel = if (imperial) {
                    String.format(Locale.US, "+%.0f mi", km / WaxTrackerEngine.KM_PER_MILE)
                } else {
                    "+${km.toInt()} km"
                }
                OutlinedButton(
                    onClick = { onQuickRideKm(km, "") },
                    modifier = Modifier.testTag("btn_quick_ride_${km.toInt()}"),
                ) {
                    Text(chipLabel)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onOpenCustomRide,
                modifier = Modifier.testTag("btn_custom_ride"),
            ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.padding(3.dp))
                Text(stringResource(R.string.wax_btn_custom_ride))
            }
            Button(
                onClick = onMarkRewaxed,
                modifier = Modifier.testTag("btn_mark_rewaxed"),
            ) {
                Icon(imageVector = Icons.Outlined.WaterDrop, contentDescription = null)
                Spacer(modifier = Modifier.padding(3.dp))
                Text(stringResource(R.string.wax_btn_mark_rewaxed))
            }
            OutlinedButton(
                onClick = onOpenWearCheck,
                modifier = Modifier.testTag("btn_log_wear_check"),
            ) {
                Text(stringResource(R.string.wax_btn_wear_check))
            }
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier.testTag("btn_export_csv"),
            ) {
                Icon(imageVector = Icons.Outlined.Download, contentDescription = null)
                Spacer(modifier = Modifier.padding(3.dp))
                Text(stringResource(R.string.wax_btn_export_csv))
            }
        }
    }
}

@Composable
private fun WearLogRow(
    entry: ChainWearLogEntity,
    onDelete: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    val subtitle = buildString {
        append(dateFormat.format(Date(entry.timestampEpochMs)))
        append(" · ")
        append(entry.chainSlot)
        if (entry.rawKm > 0.0) {
            append(String.format(Locale.US, " · %.1f km (%.1f eff)", entry.rawKm, entry.effectiveKm))
        }
        if (entry.chainElongationPct != null) {
            append(String.format(Locale.US, " · %.2f%%", entry.chainElongationPct))
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.note.ifBlank { entry.eventType },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.action_delete),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CustomRideDialog(
    imperial: Boolean,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit,
) {
    var distanceText by remember { mutableStateOf("45") }
    var noteText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.wax_custom_ride_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = {
                        val unit = if (imperial) "mi" else "km"
                        Text("${stringResource(R.string.wax_distance_input_label)} ($unit)")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_custom_ride_km"),
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(stringResource(R.string.wax_note_input_label)) },
                    singleLine = true,
                    modifier = Modifier.testTag("input_custom_ride_note"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = distanceText.toDoubleOrNull()?.coerceIn(0.5, 2000.0) ?: 25.0
                    val km = if (imperial) parsed * WaxTrackerEngine.KM_PER_MILE else parsed
                    onSave(km, noteText)
                },
                modifier = Modifier.testTag("btn_confirm_custom_ride"),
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

@Composable
private fun WearCheckDialog(
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit,
) {
    var pctText by remember { mutableStateOf("0.25") }
    var noteText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.wax_wear_check_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = pctText,
                    onValueChange = { pctText = it },
                    label = { Text(stringResource(R.string.wax_wear_pct_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_wear_pct"),
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(stringResource(R.string.wax_note_input_label)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pct = pctText.toDoubleOrNull()?.coerceIn(0.0, 2.5) ?: 0.25
                    onSave(pct, noteText)
                },
                modifier = Modifier.testTag("btn_confirm_wear_check"),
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

@Composable
private fun wearConditionLabel(condition: WearCondition): String {
    return when (condition) {
        WearCondition.DRY -> stringResource(R.string.wax_condition_dry)
        WearCondition.DUSTY_GRAVEL -> stringResource(R.string.wax_condition_dusty)
        WearCondition.WET_RAIN -> stringResource(R.string.wax_condition_wet)
        WearCondition.MUD -> stringResource(R.string.wax_condition_mud)
    }
}
