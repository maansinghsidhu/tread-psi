package com.northfield.treadpsi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.treadpsi.R
import com.northfield.treadpsi.ui.TreadPsiUiState
import com.northfield.treadpsi.ui.theme.MonoMetricStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiScannerSheet(
    state: TreadPsiUiState,
    onDismiss: () -> Unit,
    onPickPhoto: () -> Unit,
    onAnalyzePreset: (Int) -> Unit,
    onApplyScan: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                text = stringResource(R.string.ai_scanner_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.ai_scanner_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (!state.entitlement.isPro) {
                Text(
                    text = stringResource(R.string.ai_pro_gate_banner),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(12.dp),
                )
            }

            Button(
                onClick = onPickPhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_pick_sidewall_photo"),
            ) {
                Icon(imageVector = Icons.Outlined.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text(stringResource(R.string.ai_pick_photo))
            }

            Text(
                text = stringResource(R.string.ai_offline_samples),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onAnalyzePreset(0) },
                    modifier = Modifier.testTag("btn_sample_road"),
                ) {
                    Text(stringResource(R.string.ai_sample_road))
                }
                OutlinedButton(
                    onClick = { onAnalyzePreset(1) },
                    modifier = Modifier.testTag("btn_sample_gravel"),
                ) {
                    Text(stringResource(R.string.ai_sample_gravel))
                }
                OutlinedButton(
                    onClick = { onAnalyzePreset(2) },
                    modifier = Modifier.testTag("btn_sample_mtb"),
                ) {
                    Text(stringResource(R.string.ai_sample_mtb))
                }
            }

            if (state.aiScanInProgress) {
                CircularProgressIndicator()
                Text(
                    text = stringResource(R.string.ai_scanning_progress),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            state.latestAiScan?.let { scan ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = scan.tireLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val tireSummary = "${scan.nominalTireWidthMm.toInt()} mm · " +
                        "${scan.rimInternalWidthMm.toInt()} mm · ${scan.casingTpi} TPI · " +
                        "Hookless=${scan.hooklessCompatible}"
                    Text(
                        text = tireSummary,
                        style = MonoMetricStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val gearSummary = "Rings: ${scan.chainrings.joinToString("/")}T · " +
                        "Cassette: ${scan.cassetteCogs.first()}-${scan.cassetteCogs.last()}T"
                    Text(
                        text = gearSummary,
                        style = MonoMetricStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (scan.confidenceNote.isNotBlank()) {
                        Text(
                            text = scan.confidenceNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onApplyScan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_apply_ai_scan"),
                    ) {
                        Text(stringResource(R.string.ai_apply_to_bike))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
