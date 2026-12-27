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
                    onOpenGarage = { viewModel.setSheetVisible(SheetKind.GARAGE, true) },
                    onToggleUnit = { viewModel.onSyncProEvent(SyncProEvent.ToggleBarUnits) },
                    onOpenAiScanner = { viewModel.setSheetVisible(SheetKind.AI_SCANNER, true) },
                    onOpenSettings = { viewModel.setSheetVisible(SheetKind.SETTINGS, true) },
                )
            },
            bottomBar = {
                TreadPsiBottomBar(
                    selectedTab = state.selectedTab,
                    onSelectTab = viewModel::selectTab,
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            TreadPsiWorkbenchContent(
                state = state,
                viewModel = viewModel,
                modifier = Modifier.padding(innerPadding),
            )
        }

        TreadPsiSheetsHost(
            state = state,
            viewModel = viewModel,
            onLaunchPhotoPicker = onLaunchPhotoPicker,
            onLaunchBackupImportPicker = onLaunchBackupImportPicker,
        )
    }
}

@Composable
private fun TreadPsiBottomBar(
    selectedTab: WorkbenchTab,
    onSelectTab: (WorkbenchTab) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == WorkbenchTab.PRESSURE,
            onClick = { onSelectTab(WorkbenchTab.PRESSURE) },
            icon = { Icon(imageVector = Icons.Outlined.Speed, contentDescription = null) },
            label = { Text(stringResource(R.string.tab_pressure)) },
            modifier = Modifier.testTag("tab_pressure"),
        )
        NavigationBarItem(
            selected = selectedTab == WorkbenchTab.DRIVETRAIN,
            onClick = { onSelectTab(WorkbenchTab.DRIVETRAIN) },
            icon = { Icon(imageVector = Icons.Outlined.SettingsInputComponent, contentDescription = null) },
            label = { Text(stringResource(R.string.tab_drivetrain)) },
            modifier = Modifier.testTag("tab_drivetrain"),
        )
        NavigationBarItem(
            selected = selectedTab == WorkbenchTab.WAX,
            onClick = { onSelectTab(WorkbenchTab.WAX) },
            icon = { Icon(imageVector = Icons.Outlined.WaterDrop, contentDescription = null) },
            label = { Text(stringResource(R.string.tab_wax)) },
            modifier = Modifier.testTag("tab_wax"),
        )
    }
}

@Composable
private fun TreadPsiWorkbenchContent(
    state: TreadPsiUiState,
    viewModel: TreadPsiViewModel,
    modifier: Modifier = Modifier,
) {
    if (state.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    when (state.selectedTab) {
        WorkbenchTab.PRESSURE -> PressureWorkbenchScreen(
            state = state,
            onSelectDiscipline = { viewModel.onBikeEvent(BikeTuningEvent.Discipline(it)) },
            onRiderWeightChange = { viewModel.onBikeEvent(BikeTuningEvent.RiderWeight(it)) },
            onBikeWeightChange = { viewModel.onBikeEvent(BikeTuningEvent.BikeWeight(it)) },
            onSelectWheelSize = { viewModel.onBikeEvent(BikeTuningEvent.Wheel(it)) },
            onTireWidthChange = { viewModel.onBikeEvent(BikeTuningEvent.TireWidth(it)) },
            onRimWidthChange = { viewModel.onBikeEvent(BikeTuningEvent.RimWidth(it)) },
            onHooklessChange = { viewModel.onBikeEvent(BikeTuningEvent.Hookless(it)) },
            onSelectCasing = { viewModel.onBikeEvent(BikeTuningEvent.Casing(it)) },
            onSelectSurface = { viewModel.onBikeEvent(BikeTuningEvent.Surface(it)) },
            modifier = modifier,
        )
        WorkbenchTab.DRIVETRAIN -> DrivetrainMatrixScreen(
            state = state,
            onSelectPreset = { viewModel.onDrivetrainEvent(DrivetrainEvent.SelectPreset(it)) },
            onCadenceChange = { viewModel.onDrivetrainEvent(DrivetrainEvent.Cadence(it)) },
            onCrankLengthChange = { viewModel.onDrivetrainEvent(DrivetrainEvent.CrankLength(it)) },
            onUpdateCustomGears = { r, c -> viewModel.onDrivetrainEvent(DrivetrainEvent.UpdateCustom(r, c)) },
            onExportTopTubePdf = { viewModel.onDrivetrainEvent(DrivetrainEvent.ExportTopTubePdf) },
            modifier = modifier,
        )
        WorkbenchTab.WAX -> WaxLogScreen(
            state = state,
            onSelectCondition = { viewModel.onWaxEvent(WaxEvent.SelectCondition(it)) },
            onQuickRideKm = { km, note -> viewModel.onWaxEvent(WaxEvent.LogRide(km, note)) },
            onOpenCustomRideDialog = { viewModel.setSheetVisible(SheetKind.CUSTOM_RIDE_DIALOG, it) },
            onMarkRewaxed = { viewModel.onWaxEvent(WaxEvent.MarkRewaxed) },
            onLogWearPct = { pct, note -> viewModel.onWaxEvent(WaxEvent.LogWearCheck(pct, note)) },
            onRotateChain = { viewModel.onBikeEvent(BikeTuningEvent.RotateChain) },
            onUpdateWaxIntervalKm = { viewModel.onBikeEvent(BikeTuningEvent.WaxInterval(it)) },
            onDeleteLog = { viewModel.onWaxEvent(WaxEvent.DeleteLog(it)) },
            onExportCsv = { viewModel.onWaxEvent(WaxEvent.ExportCsv) },
            modifier = modifier,
        )
    }
}

@Composable
private fun TreadPsiSheetsHost(
    state: TreadPsiUiState,
    viewModel: TreadPsiViewModel,
    onLaunchPhotoPicker: () -> Unit,
    onLaunchBackupImportPicker: () -> Unit,
) {
    if (state.showGarageSheet) {
        GarageSheet(
            state = state,
            onDismiss = { viewModel.setSheetVisible(SheetKind.GARAGE, false) },
            onSelectBike = { viewModel.onBikeEvent(BikeTuningEvent.SelectBike(it)) },
            onAddBike = { name, disc -> viewModel.onBikeEvent(BikeTuningEvent.AddBike(name, disc)) },
            onDeleteBike = { viewModel.onBikeEvent(BikeTuningEvent.DeleteBike(it)) },
        )
    }
    if (state.showPaywallSheet) {
        ProPaywallSheet(
            entitlement = state.entitlement,
            onDismiss = { viewModel.setSheetVisible(SheetKind.PAYWALL, false) },
            onPurchase = { act, id -> viewModel.onSyncProEvent(SyncProEvent.Purchase(act, id)) },
            onRestorePurchases = { viewModel.onSyncProEvent(SyncProEvent.RestorePurchases) },
            onToggleDebugProPreview = { viewModel.onSyncProEvent(SyncProEvent.SetDebugProPreview(it)) },
        )
    }
    if (state.showSettingsSheet) {
        SettingsSyncSheet(
            state = state,
            onDismiss = { viewModel.setSheetVisible(SheetKind.SETTINGS, false) },
            onUseBarChange = { viewModel.onSyncProEvent(SyncProEvent.SetUseBar(it)) },
            onUseImperialChange = { viewModel.onSyncProEvent(SyncProEvent.SetUseImperial(it)) },
            onDynamicColorChange = { viewModel.onSyncProEvent(SyncProEvent.SetDynamicColor(it)) },
            onOpenPaywall = {
                viewModel.setSheetVisible(SheetKind.SETTINGS, false)
                viewModel.setSheetVisible(SheetKind.PAYWALL, true)
            },
            onToggleDebugProPreview = { viewModel.onSyncProEvent(SyncProEvent.SetDebugProPreview(it)) },
            onGoogleSignIn = { viewModel.onSyncProEvent(SyncProEvent.SignIn(it)) },
            onGoogleSignOut = { viewModel.onSyncProEvent(SyncProEvent.SignOut) },
            onSyncNow = { viewModel.onSyncProEvent(SyncProEvent.SyncNow) },
            onExportJsonBackup = { viewModel.onSyncProEvent(SyncProEvent.ExportJsonBackup) },
            onImportJsonBackup = onLaunchBackupImportPicker,
        )
    }
    if (state.showAiScannerSheet) {
        AiScannerSheet(
            state = state,
            onDismiss = { viewModel.setSheetVisible(SheetKind.AI_SCANNER, false) },
            onPickPhoto = onLaunchPhotoPicker,
            onAnalyzePreset = { viewModel.onSyncProEvent(SyncProEvent.AnalyzePreset(it)) },
            onApplyScan = { viewModel.onSyncProEvent(SyncProEvent.ApplyAiScan) },
        )
    }
}
