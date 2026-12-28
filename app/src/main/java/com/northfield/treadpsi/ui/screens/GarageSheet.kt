package com.northfield.treadpsi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.treadpsi.R
import com.northfield.treadpsi.data.local.BikeProfileEntity
import com.northfield.treadpsi.domain.model.BikeDiscipline
import com.northfield.treadpsi.ui.TreadPsiUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarageSheet(
    state: TreadPsiUiState,
    onDismiss: () -> Unit,
    onSelectBike: (String) -> Unit,
    onAddBike: (String, BikeDiscipline) -> Unit,
    onDeleteBike: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingDeleteBikeId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingDeleteBike = state.bikes.firstOrNull { it.id == pendingDeleteBikeId }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.garage_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(
                    if (state.entitlement.isPro) R.string.garage_subtitle_pro else R.string.garage_subtitle_free,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            state.bikes.forEach { bike ->
                GarageBikeRow(
                    bike = bike,
                    isSelected = bike.id == state.activeBike?.id,
                    canDelete = state.bikes.size > 1,
                    onSelect = { onSelectBike(bike.id) },
                    onRequestDelete = { pendingDeleteBikeId = bike.id },
                )
            }

            HorizontalDivider()
            AddBikeForm(onAddBike = onAddBike)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    pendingDeleteBike?.let { target ->
        DeleteBikeConfirmDialog(
            targetName = target.name,
            onDismiss = { pendingDeleteBikeId = null },
            onConfirm = {
                onDeleteBike(target.id)
                pendingDeleteBikeId = null
            },
        )
    }
}

@Composable
private fun GarageBikeRow(
    bike: BikeProfileEntity,
    isSelected: Boolean,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
            )
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("bike_row_${bike.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.padding(5.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = bike.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${bike.discipline} · ${bike.nominalTireWidthMm.toInt()} mm · ${bike.wheelSize}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (canDelete) {
            IconButton(onClick = onRequestDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.garage_delete_bike_cd),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddBikeForm(onAddBike: (String, BikeDiscipline) -> Unit) {
    var newBikeName by rememberSaveable { mutableStateOf("") }
    var newDisciplineName by rememberSaveable { mutableStateOf(BikeDiscipline.GRAVEL.name) }
    val newDiscipline = runCatching { BikeDiscipline.valueOf(newDisciplineName) }
        .getOrDefault(BikeDiscipline.GRAVEL)

    OutlinedTextField(
        value = newBikeName,
        onValueChange = { newBikeName = it },
        label = { Text(stringResource(R.string.garage_bike_name_label)) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_bike_name"),
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BikeDiscipline.entries.forEach { discipline ->
            FilterChip(
                selected = newDiscipline == discipline,
                onClick = { newDisciplineName = discipline.name },
                label = { Text(disciplineLabel(discipline)) },
            )
        }
    }

    Button(
        onClick = {
            onAddBike(newBikeName, newDiscipline)
            newBikeName = ""
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("btn_add_bike"),
    ) {
        Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
        Spacer(modifier = Modifier.padding(4.dp))
        Text(stringResource(R.string.garage_add_bike))
    }
}

@Composable
private fun DeleteBikeConfirmDialog(
    targetName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(text = stringResource(R.string.garage_delete_confirm_title))
        },
        text = {
            Text(text = stringResource(R.string.garage_delete_confirm_body_fmt, targetName))
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
