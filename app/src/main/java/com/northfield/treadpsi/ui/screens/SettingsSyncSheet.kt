package com.northfield.treadpsi.ui.screens

import android.app.Activity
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.treadpsi.BuildConfig
import com.northfield.treadpsi.R
import com.northfield.treadpsi.ui.TreadPsiUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSyncSheet(
    state: TreadPsiUiState,
    onDismiss: () -> Unit,
    onUseBarChange: (Boolean) -> Unit,
    onUseImperialChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activity = LocalContext.current as? Activity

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
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = stringResource(R.string.settings_units_section),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            SwitchSettingRow(
                label = stringResource(R.string.settings_use_bar),
                checked = state.preferences.useBarUnits,
                testTag = "switch_use_bar",
                onCheckedChange = onUseBarChange,
            )
            SwitchSettingRow(
                label = stringResource(R.string.settings_use_imperial),
                checked = state.preferences.useImperialWeightDistance,
                testTag = "switch_use_imperial",
                onCheckedChange = onUseImperialChange,
            )
            SwitchSettingRow(
                label = stringResource(R.string.settings_dynamic_color),
                checked = state.preferences.useDynamicColor,
                testTag = "switch_dynamic_color",
                onCheckedChange = onDynamicColorChange,
            )

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_pro_section),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Button(
                onClick = onOpenPaywall,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_open_paywall"),
            ) {
                Text(stringResource(R.string.settings_manage_pro))
            }

            if (BuildConfig.DEBUG) {
                SwitchSettingRow(
                    label = stringResource(R.string.paywall_debug_preview),
                    checked = state.entitlement.debugPreviewEnabled,
                    testTag = "switch_settings_debug_pro",
                    onCheckedChange = onToggleDebugProPreview,
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_sync_section),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = state.cloudSync.signedInEmail
                    ?: state.cloudSync.lastSyncMessage
                    ?: stringResource(R.string.settings_sync_offline_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.cloudSync.isSignedIn) {
                    OutlinedButton(onClick = onGoogleSignOut) {
                        Text(stringResource(R.string.settings_sign_out))
                    }
                    Button(
                        onClick = onSyncNow,
                        enabled = !state.cloudSync.isSyncing,
                        modifier = Modifier.testTag("btn_cloud_sync_now"),
                    ) {
                        Text(stringResource(R.string.settings_sync_now))
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            if (activity != null) {
                                onGoogleSignIn(activity)
                            }
                        },
                        modifier = Modifier.testTag("btn_google_sign_in"),
                    ) {
                        Text(stringResource(R.string.settings_sign_in_google))
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_backup_section),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportJsonBackup,
                    modifier = Modifier.testTag("btn_export_json_backup"),
                ) {
                    Text(stringResource(R.string.settings_export_json))
                }
                OutlinedButton(
                    onClick = onImportJsonBackup,
                    modifier = Modifier.testTag("btn_import_json_backup"),
                ) {
                    Text(stringResource(R.string.settings_import_json))
                }
            }

            Text(
                text = stringResource(R.string.settings_privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SwitchSettingRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
