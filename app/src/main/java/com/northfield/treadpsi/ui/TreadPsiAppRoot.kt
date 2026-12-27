package com.northfield.treadpsi.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.northfield.treadpsi.R
import com.northfield.treadpsi.ui.components.TopInstrumentBar
import com.northfield.treadpsi.ui.screens.AiScannerSheet
import com.northfield.treadpsi.ui.screens.DrivetrainMatrixScreen
import com.northfield.treadpsi.ui.screens.GarageSheet
import com.northfield.treadpsi.ui.screens.PressureWorkbenchScreen
import com.northfield.treadpsi.ui.screens.ProPaywallSheet
import com.northfield.treadpsi.ui.screens.SettingsSyncSheet
import com.northfield.treadpsi.ui.screens.WaxLogScreen
import com.northfield.treadpsi.ui.theme.TreadPsiTheme

@Composable
fun TreadPsiAppRoot(
    state: TreadPsiUiState,
    snackbarHostState: SnackbarHostState,
    viewModel: TreadPsiViewModel,
    onLaunchPhotoPicker: () -> Unit,
    onLaunchBackupImportPicker: () -> Unit,
) {
    TreadPsiTheme(useDynamicColor = state.preferences.useDynamicColor) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            topBar = {
                TopInstrumentBar(
                    bikeName = state.activeBike?.name ?: stringResource(R.string.app_name),
                    useBarUnits = state.preferences.useBarUnits,
                    isPro = state.entitlement.isPro,
                    onOpenGarage = { viewModel.setGarageSheetVisible(true) },
                    onToggleUnit = viewModel::toggleBarUnits,
                    onOpenAiScanner = { viewModel.setAiScannerSheetVisible(true) },
                    onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = state.selectedTab == WorkbenchTab.PRESSURE,
                        onClick = { viewModel.selectTab(WorkbenchTab.PRESSURE) },
                        icon = { Icon(imageVector = Icons.Outlined.Speed, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_pressure)) },
                        modifier = Modifier.testTag("tab_pressure"),
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == WorkbenchTab.DRIVETRAIN,
                        onClick = { viewModel.selectTab(WorkbenchTab.DRIVETRAIN) },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.SettingsInputComponent,
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(R.string.tab_drivetrain)) },
                        modifier = Modifier.testTag("tab_drivetrain"),
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == WorkbenchTab.WAX,
                        onClick = { viewModel.selectTab(WorkbenchTab.WAX) },
                        icon = { Icon(imageVector = Icons.Outlined.WaterDrop, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_wax)) },
                        modifier = Modifier.testTag("tab_wax"),
                    )
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else {
                when (state.selectedTab) {
                    WorkbenchTab.PRESSURE -> PressureWorkbenchScreen(
                        state = state,
                        onSelectDiscipline = viewModel::updateDiscipline,
                        onRiderWeightChange = viewModel::updateRiderWeightKg,
                        onBikeWeightChange = viewModel::updateBikeWeightKg,
                        onSelectWheelSize = viewModel::updateWheelSize,
                        onTireWidthChange = viewModel::updateNominalTireWidthMm,
                        onRimWidthChange = viewModel::updateRimInternalWidthMm,
                        onHooklessChange = viewModel::updateHooklessRim,
                        onSelectCasing = viewModel::updateCasingSetup,
                        onSelectSurface = viewModel::updateSurfaceCondition,
                        modifier = Modifier.padding(innerPadding),
                    )
                    WorkbenchTab.DRIVETRAIN -> DrivetrainMatrixScreen(
                        state = state,
                        onSelectPreset = viewModel::selectDrivetrainPreset,
                        onCadenceChange = viewModel::updateCadenceRpm,
                        onCrankLengthChange = viewModel::updateCrankLengthMm,
                        onUpdateCustomGears = viewModel::updateCustomDrivetrain,
                        onExportTopTubePdf = viewModel::exportTopTubePdf,
                        modifier = Modifier.padding(innerPadding),
                    )
                    WorkbenchTab.WAX -> WaxLogScreen(
                        state = state,
                        onSelectCondition = viewModel::selectRideCondition,
                        onQuickRideKm = viewModel::logQuickRideKm,
                        onOpenCustomRideDialog = viewModel::setCustomRideDialogVisible,
                        onMarkRewaxed = viewModel::markChainRewaxed,
                        onLogWearPct = viewModel::logChainWearPct,
                        onRotateChain = viewModel::rotateActiveChainSlot,
                        onUpdateWaxIntervalKm = viewModel::updateWaxIntervalKm,
                        onDeleteLog = viewModel::deleteWearLog,
                        onExportCsv = viewModel::exportMaintenanceCsv,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }

        if (state.showGarageSheet) {
            GarageSheet(
                state = state,
                onDismiss = { viewModel.setGarageSheetVisible(false) },
                onSelectBike = viewModel::selectBike,
                onAddBike = viewModel::addBike,
                onDeleteBike = viewModel::deleteBike,
            )
        }

        if (state.showPaywallSheet) {
            ProPaywallSheet(
                entitlement = state.entitlement,
                onDismiss = { viewModel.setPaywallSheetVisible(false) },
                onPurchase = viewModel::launchProPurchase,
                onRestorePurchases = viewModel::restorePurchases,
                onToggleDebugProPreview = viewModel::setDebugProPreview,
            )
        }

        if (state.showSettingsSheet) {
            SettingsSyncSheet(
                state = state,
                onDismiss = { viewModel.setSettingsSheetVisible(false) },
                onUseBarChange = viewModel::setUseBarUnits,
                onUseImperialChange = viewModel::setUseImperialWeightDistance,
                onDynamicColorChange = viewModel::setUseDynamicColor,
                onOpenPaywall = {
                    viewModel.setSettingsSheetVisible(false)
                    viewModel.setPaywallSheetVisible(true)
                },
                onToggleDebugProPreview = viewModel::setDebugProPreview,
                onGoogleSignIn = viewModel::signInWithGoogle,
                onGoogleSignOut = viewModel::signOutGoogle,
                onSyncNow = viewModel::syncGarageNow,
                onExportJsonBackup = viewModel::exportGarageJsonBackup,
                onImportJsonBackup = onLaunchBackupImportPicker,
            )
        }

        if (state.showAiScannerSheet) {
            AiScannerSheet(
                state = state,
                onDismiss = { viewModel.setAiScannerSheetVisible(false) },
                onPickPhoto = onLaunchPhotoPicker,
                onAnalyzePreset = viewModel::analyzePresetWithAi,
                onApplyScan = viewModel::applyAiScanToActiveBike,
            )
        }
    }
}
