package com.northfield.treadpsi.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.treadpsi.R
import com.northfield.treadpsi.TreadPsiApp
import com.northfield.treadpsi.data.ai.SidewallAiAnalyzer
import com.northfield.treadpsi.data.billing.EntitlementController
import com.northfield.treadpsi.data.billing.EntitlementState
import com.northfield.treadpsi.data.local.BikeProfileEntity
import com.northfield.treadpsi.data.local.ChainWearLogEntity
import com.northfield.treadpsi.data.local.DrivetrainGearEntity
import com.northfield.treadpsi.data.prefs.UserPreferences
import com.northfield.treadpsi.data.prefs.UserPreferencesStore
import com.northfield.treadpsi.data.repository.GarageDataSource
import com.northfield.treadpsi.data.sync.CloudSyncController
import com.northfield.treadpsi.data.sync.CloudSyncState
import com.northfield.treadpsi.domain.engine.DrivetrainEngine
import com.northfield.treadpsi.domain.engine.TirePressureEngine
import com.northfield.treadpsi.domain.engine.WaxLogEntrySnapshot
import com.northfield.treadpsi.domain.engine.WaxTrackerEngine
import com.northfield.treadpsi.domain.export.CsvSanitizer
import com.northfield.treadpsi.domain.export.TopTubePdfBuilder
import com.northfield.treadpsi.domain.model.BikeDiscipline
import com.northfield.treadpsi.domain.model.CasingSetup
import com.northfield.treadpsi.domain.model.ChainSlot
import com.northfield.treadpsi.domain.model.DrivetrainMatrixResult
import com.northfield.treadpsi.domain.model.DrivetrainSpec
import com.northfield.treadpsi.domain.model.SidewallScanResult
import com.northfield.treadpsi.domain.model.SurfaceCondition
import com.northfield.treadpsi.domain.model.TirePressureInput
import com.northfield.treadpsi.domain.model.TirePressureResult
import com.northfield.treadpsi.domain.model.WaxEventType
import com.northfield.treadpsi.domain.model.WaxSummary
import com.northfield.treadpsi.domain.model.WearCondition
import com.northfield.treadpsi.domain.model.WearLogBackupRecord
import com.northfield.treadpsi.domain.model.WheelSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class WorkbenchTab {
    PRESSURE,
    DRIVETRAIN,
    WAX,
}

sealed interface UiEffect {
    data class ShowMessage(val text: String) : UiEffect
    data class ShareCsv(val csvContent: String, val fileName: String) : UiEffect
    data class ShareJsonBackup(val jsonContent: String, val fileName: String) : UiEffect
    data class SharePdfFile(val file: File) : UiEffect
}

data class TreadPsiUiState(
    val isLoading: Boolean = true,
    val selectedTab: WorkbenchTab = WorkbenchTab.PRESSURE,
    val bikes: List<BikeProfileEntity> = emptyList(),
    val activeBike: BikeProfileEntity? = null,
    val pressureInput: TirePressureInput = TirePressureInput(),
    val pressureResult: TirePressureResult = TirePressureEngine.calculate(TirePressureInput()),
    val drivetrainSpec: DrivetrainSpec = DrivetrainSpec(),
    val drivetrainMatrix: DrivetrainMatrixResult = DrivetrainEngine.calculateMatrix(
        DrivetrainSpec(),
        WheelSize.W700C,
        28.0,
    ),
    val waxSummary: WaxSummary = WaxTrackerEngine.summarize(ChainSlot.CHAIN_A, 300.0, emptyList()),
    val activeBikeLogs: List<ChainWearLogEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val selectedRideCondition: WearCondition = WearCondition.DRY,
    val showGarageSheet: Boolean = false,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showAiScannerSheet: Boolean = false,
    val showCustomRideDialog: Boolean = false,
    val aiScanInProgress: Boolean = false,
    val latestAiScan: SidewallScanResult? = null,
)

class TreadPsiViewModel @JvmOverloads constructor(
    application: Application,
    private val dependencies: Dependencies? = null,
) : AndroidViewModel(application) {

    data class Dependencies(
        val garage: GarageDataSource,
        val prefs: UserPreferencesStore,
        val entitlements: EntitlementController,
        val aiScanner: SidewallAiAnalyzer,
        val cloudSync: CloudSyncController,
    )

    private val appContext: Context = application.applicationContext
    private val resolvedDeps: Dependencies by lazy {
        dependencies ?: run {
            val container = (application as TreadPsiApp).container
            Dependencies(
                garage = container.garageRepository,
                prefs = container.preferencesRepository,
                entitlements = container.entitlementRepository,
                aiScanner = container.sidewallAiScanner,
                cloudSync = container.cloudSyncRepository,
            )
        }
    }

    private val selectedTabState = MutableStateFlow(WorkbenchTab.PRESSURE)
    private val rideConditionState = MutableStateFlow(WearCondition.DRY)
    private val sheetState = MutableStateFlow(SheetVisibility())
    private val aiState = MutableStateFlow(AiScannerState())
    private val draftBikeOverlay = MutableStateFlow<BikeProfileEntity?>(null)
    private var persistDraftJob: Job? = null

    private val _effects = MutableSharedFlow<UiEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<UiEffect> = _effects.asSharedFlow()

    val uiState: StateFlow<TreadPsiUiState> = combine(
        resolvedDeps.garage.observeBikes(),
        resolvedDeps.garage.observeAllDrivetrains(),
        resolvedDeps.garage.observeAllWearLogs(),
        resolvedDeps.prefs.preferencesFlow,
        resolvedDeps.entitlements.entitlementState,
        resolvedDeps.cloudSync.syncState,
        selectedTabState,
        rideConditionState,
        sheetState,
        aiState,
        draftBikeOverlay,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val bikes = values[0] as List<BikeProfileEntity>

        @Suppress("UNCHECKED_CAST")
        val drivetrains = values[1] as List<DrivetrainGearEntity>

        @Suppress("UNCHECKED_CAST")
        val logs = values[2] as List<ChainWearLogEntity>
        val prefs = values[3] as UserPreferences
        val entitlement = values[4] as EntitlementState
        val cloudSync = values[5] as CloudSyncState
        val tab = values[6] as WorkbenchTab
        val rideCondition = values[7] as WearCondition
        val sheets = values[8] as SheetVisibility
        val ai = values[9] as AiScannerState
        val draftBike = values[10] as BikeProfileEntity?

        val selectedBase = bikes.firstOrNull { it.id == prefs.activeBikeId } ?: bikes.firstOrNull()
        val activeBike = if (draftBike != null && selectedBase != null && draftBike.id == selectedBase.id) {
            draftBike
        } else {
            selectedBase
        }

        val input = activeBike?.toPressureInput() ?: TirePressureInput()
        val pressureResult = TirePressureEngine.calculate(input)

        val gearEntity = activeBike?.let { bike -> drivetrains.firstOrNull { it.bikeId == bike.id } }
        val drivetrainSpec = gearEntity?.toSpec() ?: DrivetrainSpec()
        val matrix = DrivetrainEngine.calculateMatrix(
            spec = drivetrainSpec,
            wheelSize = input.wheelSize,
            measuredTireWidthMm = pressureResult.measuredTireWidthMm,
        )

        val bikeLogs = if (activeBike == null) {
            emptyList()
        } else {
            logs.filter { it.bikeId == activeBike.id }
        }
        val waxSummary = WaxTrackerEngine.summarize(
            activeChainSlot = activeBike?.let { enumOrDefault(it.activeChainSlot, ChainSlot.CHAIN_A) }
                ?: ChainSlot.CHAIN_A,
            serviceIntervalKm = activeBike?.waxIntervalKm ?: 300.0,
            logsChronologicalAsc = bikeLogs.map {
                WaxLogEntrySnapshot(
                    chainSlot = enumOrDefault(it.chainSlot, ChainSlot.CHAIN_A),
                    eventType = enumOrDefault(it.eventType, WaxEventType.RIDE),
                    rawKm = it.rawKm,
                    effectiveKm = it.effectiveKm,
                    chainElongationPct = it.chainElongationPct,
                    timestampEpochMs = it.timestampEpochMs,
                )
            },
        )

        TreadPsiUiState(
            isLoading = bikes.isEmpty(),
            selectedTab = tab,
            bikes = bikes,
            activeBike = activeBike,
            pressureInput = input,
            pressureResult = pressureResult,
            drivetrainSpec = drivetrainSpec,
            drivetrainMatrix = matrix,
            waxSummary = waxSummary,
            activeBikeLogs = bikeLogs.sortedByDescending { it.timestampEpochMs },
            preferences = prefs,
            entitlement = entitlement,
            cloudSync = cloudSync,
            selectedRideCondition = rideCondition,
            showGarageSheet = sheets.garage,
            showPaywallSheet = sheets.paywall,
            showSettingsSheet = sheets.settings,
            showAiScannerSheet = sheets.aiScanner,
            showCustomRideDialog = sheets.customRideDialog,
            aiScanInProgress = ai.inProgress,
            latestAiScan = ai.latestResult,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TreadPsiUiState(),
    )

    init {
        viewModelScope.launch {
            val defaultId = resolvedDeps.garage.ensureSeeded()
            val prefs = resolvedDeps.prefs.getPreferencesOnce()
            if (prefs.activeBikeId.isNullOrBlank()) {
                resolvedDeps.prefs.setActiveBikeId(defaultId)
            }
            resolvedDeps.entitlements.setDebugProPreview(prefs.debugProPreview)
            resolvedDeps.entitlements.connectAndRefresh()
            resolvedDeps.cloudSync.refreshAuthState()
        }
    }

    fun onAppResume() {
        resolvedDeps.entitlements.refreshPurchases()
        resolvedDeps.cloudSync.refreshAuthState()
    }

    fun selectTab(tab: WorkbenchTab) {
        selectedTabState.value = tab
    }

    fun openQuickRideShortcut() {
        selectedTabState.value = WorkbenchTab.WAX
        sheetState.update { it.copy(customRideDialog = true) }
    }

    fun toggleBarUnits() {
        val next = !uiState.value.preferences.useBarUnits
        viewModelScope.launch {
            resolvedDeps.prefs.setUseBarUnits(next)
        }
    }

    fun setUseBarUnits(useBar: Boolean) {
        viewModelScope.launch { resolvedDeps.prefs.setUseBarUnits(useBar) }
    }

    fun setUseImperialWeightDistance(useImperial: Boolean) {
        viewModelScope.launch { resolvedDeps.prefs.setUseImperialWeightDistance(useImperial) }
    }

    fun setUseDynamicColor(useDynamic: Boolean) {
        viewModelScope.launch { resolvedDeps.prefs.setUseDynamicColor(useDynamic) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            resolvedDeps.prefs.setDebugProPreview(enabled)
            resolvedDeps.entitlements.setDebugProPreview(enabled)
        }
    }

    fun setGarageSheetVisible(visible: Boolean) {
        sheetState.update { it.copy(garage = visible) }
    }

    fun setPaywallSheetVisible(visible: Boolean) {
        sheetState.update { it.copy(paywall = visible) }
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        sheetState.update { it.copy(settings = visible) }
    }

    fun setAiScannerSheetVisible(visible: Boolean) {
        sheetState.update { it.copy(aiScanner = visible) }
    }

    fun setCustomRideDialogVisible(visible: Boolean) {
        sheetState.update { it.copy(customRideDialog = visible) }
    }

    fun selectBike(bikeId: String) {
        draftBikeOverlay.value = null
        viewModelScope.launch {
            resolvedDeps.prefs.setActiveBikeId(bikeId)
            sheetState.update { it.copy(garage = false) }
        }
    }

    fun addBike(name: String, discipline: BikeDiscipline) {
        val current = uiState.value
        if (!current.entitlement.isPro && current.bikes.isNotEmpty()) {
            sheetState.update { it.copy(garage = false, paywall = true) }
            return
        }
        val cleanName = name.trim().take(50).ifEmpty { "Bike #${current.bikes.size + 1}" }
        val newBike = when (discipline) {
            BikeDiscipline.GRAVEL -> BikeProfileEntity(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                discipline = discipline.name,
                riderWeightKg = current.activeBike?.riderWeightKg ?: 74.0,
                bikeGearWeightKg = 9.8,
                wheelSize = WheelSize.W700C.name,
                nominalTireWidthMm = 40.0,
                rimInternalWidthMm = 24.0,
                hooklessRim = true,
                casingSetup = CasingSetup.TUBELESS.name,
                surfaceCondition = SurfaceCondition.FINE_GRAVEL.name,
                waxIntervalKm = 250.0,
                activeChainSlot = ChainSlot.CHAIN_A.name,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            BikeDiscipline.MTB -> BikeProfileEntity(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                discipline = discipline.name,
                riderWeightKg = current.activeBike?.riderWeightKg ?: 74.0,
                bikeGearWeightKg = 12.8,
                wheelSize = WheelSize.W29.name,
                nominalTireWidthMm = 60.0,
                rimInternalWidthMm = 30.0,
                hooklessRim = true,
                casingSetup = CasingSetup.TUBELESS.name,
                surfaceCondition = SurfaceCondition.CHUNKY_GRAVEL.name,
                waxIntervalKm = 200.0,
                activeChainSlot = ChainSlot.CHAIN_A.name,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            BikeDiscipline.COMMUTER -> BikeProfileEntity(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                discipline = discipline.name,
                riderWeightKg = current.activeBike?.riderWeightKg ?: 74.0,
                bikeGearWeightKg = 13.5,
                wheelSize = WheelSize.W650B.name,
                nominalTireWidthMm = 42.0,
                rimInternalWidthMm = 21.0,
                hooklessRim = false,
                casingSetup = CasingSetup.BUTYL_TUBE.name,
                surfaceCondition = SurfaceCondition.WORN_ASPHALT.name,
                waxIntervalKm = 300.0,
                activeChainSlot = ChainSlot.CHAIN_A.name,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            BikeDiscipline.ROAD -> BikeProfileEntity(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                discipline = discipline.name,
                riderWeightKg = current.activeBike?.riderWeightKg ?: 74.0,
                bikeGearWeightKg = 8.0,
                wheelSize = WheelSize.W700C.name,
                nominalTireWidthMm = 28.0,
                rimInternalWidthMm = 21.0,
                hooklessRim = false,
                casingSetup = CasingSetup.TUBELESS.name,
                surfaceCondition = SurfaceCondition.WORN_ASPHALT.name,
                waxIntervalKm = 300.0,
                activeChainSlot = ChainSlot.CHAIN_A.name,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        }
        viewModelScope.launch {
            resolvedDeps.garage.upsertBike(newBike)
            resolvedDeps.prefs.setActiveBikeId(newBike.id)
            sheetState.update { it.copy(garage = false) }
        }
    }

    fun deleteBike(bikeId: String) {
        val current = uiState.value
        if (current.bikes.size <= 1) return
        viewModelScope.launch {
            resolvedDeps.garage.deleteBike(bikeId)
            val fallback = current.bikes.firstOrNull { it.id != bikeId }
            if (fallback != null && current.activeBike?.id == bikeId) {
                resolvedDeps.prefs.setActiveBikeId(fallback.id)
            }
        }
    }

    fun updateDiscipline(discipline: BikeDiscipline) {
        mutateActiveBike { it.copy(discipline = discipline.name) }
    }

    fun updateWheelSize(wheelSize: WheelSize) {
        mutateActiveBike { it.copy(wheelSize = wheelSize.name) }
    }

    fun updateCasingSetup(casing: CasingSetup) {
        mutateActiveBike { it.copy(casingSetup = casing.name) }
    }

    fun updateSurfaceCondition(surface: SurfaceCondition) {
        if (surface.isProPreset && !uiState.value.entitlement.isPro) {
            sheetState.update { it.copy(paywall = true) }
            return
        }
        mutateActiveBike { it.copy(surfaceCondition = surface.name) }
    }

    fun updateHooklessRim(hookless: Boolean) {
        mutateActiveBike { it.copy(hooklessRim = hookless) }
    }

    fun updateRiderWeightKg(kg: Double) {
        mutateActiveBikeDebounced { it.copy(riderWeightKg = kg.coerceIn(30.0, 180.0)) }
    }

    fun updateBikeWeightKg(kg: Double) {
        mutateActiveBikeDebounced { it.copy(bikeGearWeightKg = kg.coerceIn(5.0, 45.0)) }
    }

    fun updateNominalTireWidthMm(mm: Double) {
        mutateActiveBikeDebounced { it.copy(nominalTireWidthMm = mm.coerceIn(20.0, 75.0)) }
    }

    fun updateRimInternalWidthMm(mm: Double) {
        mutateActiveBikeDebounced { it.copy(rimInternalWidthMm = mm.coerceIn(13.0, 40.0)) }
    }

    fun updateWaxIntervalKm(km: Double) {
        mutateActiveBikeDebounced { it.copy(waxIntervalKm = km.coerceIn(50.0, 1200.0)) }
    }

    fun selectDrivetrainPreset(preset: DrivetrainSpec) {
        val bike = uiState.value.activeBike ?: return
        viewModelScope.launch {
            resolvedDeps.garage.upsertDrivetrain(
                DrivetrainGearEntity(
                    bikeId = bike.id,
                    presetName = preset.presetName,
                    chainringsCsv = preset.chainrings.joinToString(","),
                    cassetteCogsCsv = preset.cassetteCogs.joinToString(","),
                    crankLengthMm = uiState.value.drivetrainSpec.crankLengthMm,
                    defaultCadenceRpm = uiState.value.drivetrainSpec.cadenceRpm,
                ),
            )
        }
    }

    fun updateCustomDrivetrain(chainringsCsv: String, cassetteCsv: String) {
        val bike = uiState.value.activeBike ?: return
        val rings = DrivetrainEngine.parseTeethCsv(chainringsCsv).sortedDescending().ifEmpty { listOf(50, 34) }
        val cogs = DrivetrainEngine.parseTeethCsv(cassetteCsv).sorted().ifEmpty {
            listOf(11, 12, 13, 14, 15, 17, 19, 21, 24, 28, 32, 34)
        }
        val currentSpec = uiState.value.drivetrainSpec
        viewModelScope.launch {
            resolvedDeps.garage.upsertDrivetrain(
                DrivetrainGearEntity(
                    bikeId = bike.id,
                    presetName = "Custom (${rings.joinToString("/")})",
                    chainringsCsv = rings.joinToString(","),
                    cassetteCogsCsv = cogs.joinToString(","),
                    crankLengthMm = currentSpec.crankLengthMm,
                    defaultCadenceRpm = currentSpec.cadenceRpm,
                ),
            )
        }
    }

    fun updateCadenceRpm(rpm: Int) {
        val bike = uiState.value.activeBike ?: return
        val currentSpec = uiState.value.drivetrainSpec
        viewModelScope.launch {
            resolvedDeps.garage.upsertDrivetrain(
                DrivetrainGearEntity(
                    bikeId = bike.id,
                    presetName = currentSpec.presetName,
                    chainringsCsv = currentSpec.chainrings.joinToString(","),
                    cassetteCogsCsv = currentSpec.cassetteCogs.joinToString(","),
                    crankLengthMm = currentSpec.crankLengthMm,
                    defaultCadenceRpm = rpm.coerceIn(40, 140),
                ),
            )
        }
    }

    fun updateCrankLengthMm(crankMm: Double) {
        val bike = uiState.value.activeBike ?: return
        val currentSpec = uiState.value.drivetrainSpec
        viewModelScope.launch {
            resolvedDeps.garage.upsertDrivetrain(
                DrivetrainGearEntity(
                    bikeId = bike.id,
                    presetName = currentSpec.presetName,
                    chainringsCsv = currentSpec.chainrings.joinToString(","),
                    cassetteCogsCsv = currentSpec.cassetteCogs.joinToString(","),
                    crankLengthMm = crankMm.coerceIn(145.0, 185.0),
                    defaultCadenceRpm = currentSpec.cadenceRpm,
                ),
            )
        }
    }

    fun selectRideCondition(condition: WearCondition) {
        rideConditionState.value = condition
    }

    fun logQuickRideKm(distanceKm: Double, note: String = "") {
        val bike = uiState.value.activeBike ?: return
        val slot = enumOrDefault(bike.activeChainSlot, ChainSlot.CHAIN_A)
        val condition = rideConditionState.value
        viewModelScope.launch {
            resolvedDeps.garage.logRide(
                bikeId = bike.id,
                chainSlot = slot,
                rawKm = distanceKm,
                condition = condition,
                note = note.ifBlank { "${condition.name} ride" },
            )
            _effects.emit(
                UiEffect.ShowMessage(
                    appContext.getString(R.string.msg_ride_logged_fmt, distanceKm),
                ),
            )
        }
    }

    fun markChainRewaxed() {
        val bike = uiState.value.activeBike ?: return
        val slot = enumOrDefault(bike.activeChainSlot, ChainSlot.CHAIN_A)
        viewModelScope.launch {
            resolvedDeps.garage.markRewax(bikeId = bike.id, chainSlot = slot, note = "Hot-melt paraffin dip")
            _effects.emit(UiEffect.ShowMessage(appContext.getString(R.string.msg_rewax_logged)))
        }
    }

    fun logChainWearPct(elongationPct: Double, note: String) {
        val bike = uiState.value.activeBike ?: return
        val slot = enumOrDefault(bike.activeChainSlot, ChainSlot.CHAIN_A)
        viewModelScope.launch {
            resolvedDeps.garage.logWearCheck(
                bikeId = bike.id,
                chainSlot = slot,
                elongationPct = elongationPct,
                note = note,
            )
            _effects.emit(
                UiEffect.ShowMessage(
                    appContext.getString(R.string.msg_wear_logged_fmt, elongationPct),
                ),
            )
        }
    }

    fun rotateActiveChainSlot() {
        if (!uiState.value.entitlement.isPro) {
            sheetState.update { it.copy(paywall = true) }
            return
        }
        val currentBike = uiState.value.activeBike ?: return
        val currentSlot = enumOrDefault(currentBike.activeChainSlot, ChainSlot.CHAIN_A)
        val nextSlot = if (currentSlot == ChainSlot.CHAIN_A) ChainSlot.CHAIN_B else ChainSlot.CHAIN_A
        mutateActiveBike { it.copy(activeChainSlot = nextSlot.name) }
    }

    fun deleteWearLog(logId: String) {
        viewModelScope.launch {
            resolvedDeps.garage.deleteWearLog(logId)
        }
    }

    fun exportMaintenanceCsv() {
        val state = uiState.value
        val bikeNames = state.bikes.associate { it.id to it.name }
        val logs = state.activeBikeLogs.map {
            WearLogBackupRecord(
                id = it.id,
                bikeId = it.bikeId,
                chainSlot = it.chainSlot,
                eventType = it.eventType,
                rawKm = it.rawKm,
                effectiveKm = it.effectiveKm,
                condition = it.condition,
                chainElongationPct = it.chainElongationPct,
                note = it.note,
                timestampEpochMs = it.timestampEpochMs,
            )
        }
        val csv = CsvSanitizer.buildMaintenanceCsv(bikeNames, logs)
        viewModelScope.launch {
            _effects.emit(UiEffect.ShareCsv(csv, "treadpsi_wax_log.csv"))
            _effects.emit(UiEffect.ShowMessage(appContext.getString(R.string.msg_csv_exported)))
        }
    }

    fun exportTopTubePdf() {
        val state = uiState.value
        if (!state.entitlement.isPro) {
            sheetState.update { it.copy(paywall = true) }
            return
        }
        val bike = state.activeBike ?: return
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                TopTubePdfBuilder.createTopTubeCheatSheetPdf(
                    context = appContext,
                    bikeName = bike.name,
                    input = state.pressureInput,
                    matrix = state.drivetrainMatrix,
                    cadenceRpm = state.drivetrainSpec.cadenceRpm,
                    useBar = state.preferences.useBarUnits,
                )
            }
            _effects.emit(UiEffect.SharePdfFile(file))
            _effects.emit(UiEffect.ShowMessage(appContext.getString(R.string.msg_pdf_exported)))
        }
    }

    fun exportGarageJsonBackup() {
        viewModelScope.launch {
            val payload = resolvedDeps.garage.buildBackupPayload()
            val encoded = CsvSanitizer.encodeBackupJson(payload)
            _effects.emit(UiEffect.ShareJsonBackup(encoded, "treadpsi_garage_backup.json"))
            _effects.emit(UiEffect.ShowMessage(appContext.getString(R.string.msg_backup_exported)))
        }
    }

    fun importGarageJsonBackup(uri: Uri) {
        viewModelScope.launch {
            val rawBytes = withContext(Dispatchers.IO) {
                appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }
            if (rawBytes == null) {
                _effects.emit(UiEffect.ShowMessage("Unable to open backup file"))
                return@launch
            }
            CsvSanitizer.parseBoundedBackupJson(rawBytes)
                .onSuccess { payload ->
                    val count = resolvedDeps.garage.restoreBackupPayload(payload)
                    payload.bikes.firstOrNull()?.id?.let { resolvedDeps.prefs.setActiveBikeId(it) }
                    _effects.emit(
                        UiEffect.ShowMessage(
                            appContext.getString(R.string.msg_backup_restored_fmt, count),
                        ),
                    )
                }
                .onFailure { err ->
                    _effects.emit(UiEffect.ShowMessage(err.message ?: "Invalid backup JSON"))
                }
        }
    }

    fun analyzePhotoWithAi(uri: Uri) {
        if (!uiState.value.entitlement.isPro) {
            sheetState.update { it.copy(aiScanner = false, paywall = true) }
            return
        }
        aiState.update { it.copy(inProgress = true) }
        viewModelScope.launch {
            resolvedDeps.aiScanner.analyzeImageUri(uri)
                .onSuccess { result ->
                    aiState.update { it.copy(inProgress = false, latestResult = result) }
                    resolvedDeps.prefs.setLastAiScanSummary(result.tireLabel)
                }
                .onFailure { err ->
                    aiState.update { it.copy(inProgress = false) }
                    _effects.emit(UiEffect.ShowMessage(err.message ?: "AI scan failed"))
                }
        }
    }

    fun analyzePresetWithAi(sampleIndex: Int) {
        aiState.update { it.copy(inProgress = true) }
        viewModelScope.launch {
            val result = resolvedDeps.aiScanner.analyzePresetSample(sampleIndex)
            aiState.update { it.copy(inProgress = false, latestResult = result) }
        }
    }

    fun applyAiScanToActiveBike() {
        val scan = aiState.value.latestResult ?: return
        val bike = uiState.value.activeBike ?: return
        val discipline = enumOrDefault(scan.recommendedDiscipline, BikeDiscipline.ROAD)
        viewModelScope.launch {
            resolvedDeps.garage.upsertBike(
                bike.copy(
                    discipline = discipline.name,
                    nominalTireWidthMm = scan.nominalTireWidthMm,
                    rimInternalWidthMm = scan.rimInternalWidthMm,
                    hooklessRim = scan.hooklessCompatible,
                ),
            )
            val gear = DrivetrainGearEntity(
                bikeId = bike.id,
                presetName = scan.tireLabel.take(36),
                chainringsCsv = scan.chainrings.joinToString(","),
                cassetteCogsCsv = scan.cassetteCogs.joinToString(","),
                crankLengthMm = uiState.value.drivetrainSpec.crankLengthMm,
                defaultCadenceRpm = uiState.value.drivetrainSpec.cadenceRpm,
            )
            resolvedDeps.garage.upsertDrivetrain(gear)
            sheetState.update { it.copy(aiScanner = false) }
            _effects.emit(UiEffect.ShowMessage(appContext.getString(R.string.msg_ai_applied)))
        }
    }

    fun launchProPurchase(activity: Activity, productId: String) {
        resolvedDeps.entitlements.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        resolvedDeps.entitlements.restorePurchases()
    }

    fun clearBillingStatus() {
        resolvedDeps.entitlements.clearStatusMessage()
    }

    fun signInWithGoogle(activity: Activity) {
        if (!uiState.value.entitlement.isPro) {
            sheetState.update { it.copy(settings = false, paywall = true) }
            return
        }
        viewModelScope.launch {
            resolvedDeps.cloudSync.signInWithGoogle(activity)
                .onSuccess { email ->
                    _effects.emit(UiEffect.ShowMessage("Signed in: $email"))
                }
                .onFailure { err ->
                    _effects.emit(UiEffect.ShowMessage(err.message ?: "Google Sign-In failed"))
                }
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            resolvedDeps.cloudSync.signOut()
        }
    }

    fun syncGarageNow() {
        if (!uiState.value.entitlement.isPro) {
            sheetState.update { it.copy(settings = false, paywall = true) }
            return
        }
        viewModelScope.launch {
            val bikes = uiState.value.bikes
            val logs = uiState.value.activeBikeLogs
            val backup = resolvedDeps.garage.buildBackupPayload()
            val drivetrains = backup.bikes.map {
                DrivetrainGearEntity(
                    bikeId = it.id,
                    presetName = it.drivetrainPreset,
                    chainringsCsv = it.chainringsCsv,
                    cassetteCogsCsv = it.cassetteCogsCsv,
                    crankLengthMm = it.crankLengthMm,
                    defaultCadenceRpm = it.defaultCadenceRpm,
                )
            }
            resolvedDeps.cloudSync.syncGarageToCloud(
                bikes = bikes,
                drivetrains = drivetrains,
                logs = logs,
                prefs = uiState.value.preferences,
            ).onSuccess { ts ->
                resolvedDeps.prefs.setLastSyncedEpochMs(ts)
                _effects.emit(UiEffect.ShowMessage("Garage synced to cloud"))
            }.onFailure { err ->
                _effects.emit(UiEffect.ShowMessage(err.message ?: "Cloud sync unavailable"))
            }
        }
    }

    private fun mutateActiveBike(transform: (BikeProfileEntity) -> BikeProfileEntity) {
        val current = uiState.value.activeBike ?: return
        val updated = transform(current).copy(updatedAtEpochMs = System.currentTimeMillis())
        draftBikeOverlay.value = null
        persistDraftJob?.cancel()
        viewModelScope.launch {
            resolvedDeps.garage.upsertBike(updated)
        }
    }

    private fun mutateActiveBikeDebounced(transform: (BikeProfileEntity) -> BikeProfileEntity) {
        val current = uiState.value.activeBike ?: return
        val updated = transform(current).copy(updatedAtEpochMs = System.currentTimeMillis())
        draftBikeOverlay.value = updated
        persistDraftJob?.cancel()
        persistDraftJob = viewModelScope.launch {
            delay(80L)
            resolvedDeps.garage.upsertBike(updated)
            draftBikeOverlay.value = null
        }
    }

    private data class SheetVisibility(
        val garage: Boolean = false,
        val paywall: Boolean = false,
        val settings: Boolean = false,
        val aiScanner: Boolean = false,
        val customRideDialog: Boolean = false,
    )

    private data class AiScannerState(
        val inProgress: Boolean = false,
        val latestResult: SidewallScanResult? = null,
    )

    private fun BikeProfileEntity.toPressureInput(): TirePressureInput {
        return TirePressureInput(
            discipline = enumOrDefault(discipline, BikeDiscipline.ROAD),
            riderWeightKg = riderWeightKg,
            bikeAndGearWeightKg = bikeGearWeightKg,
            wheelSize = enumOrDefault(wheelSize, WheelSize.W700C),
            nominalTireWidthMm = nominalTireWidthMm,
            rimInternalWidthMm = rimInternalWidthMm,
            hooklessRim = hooklessRim,
            casingSetup = enumOrDefault(casingSetup, CasingSetup.TUBELESS),
            surface = enumOrDefault(surfaceCondition, SurfaceCondition.WORN_ASPHALT),
        )
    }

    private fun DrivetrainGearEntity.toSpec(): DrivetrainSpec {
        return DrivetrainSpec(
            presetName = presetName,
            chainrings = DrivetrainEngine.parseTeethCsv(chainringsCsv).sortedDescending().ifEmpty { listOf(50, 34) },
            cassetteCogs = DrivetrainEngine.parseTeethCsv(cassetteCogsCsv).sorted().ifEmpty {
                listOf(11, 12, 13, 14, 15, 17, 19, 21, 24, 27, 30, 34)
            },
            crankLengthMm = crankLengthMm,
            cadenceRpm = defaultCadenceRpm,
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T {
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
