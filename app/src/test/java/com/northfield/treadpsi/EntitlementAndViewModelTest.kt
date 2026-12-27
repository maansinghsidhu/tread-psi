package com.northfield.treadpsi

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.northfield.treadpsi.data.ai.SidewallAiAnalyzer
import com.northfield.treadpsi.data.billing.AppTier
import com.northfield.treadpsi.data.billing.EntitlementRepository
import com.northfield.treadpsi.data.local.BikeProfileEntity
import com.northfield.treadpsi.data.local.ChainWearLogEntity
import com.northfield.treadpsi.data.local.DrivetrainGearEntity
import com.northfield.treadpsi.data.prefs.UserPreferences
import com.northfield.treadpsi.data.prefs.UserPreferencesStore
import com.northfield.treadpsi.data.repository.GarageDataSource
import com.northfield.treadpsi.data.sync.CloudSyncController
import com.northfield.treadpsi.data.sync.CloudSyncState
import com.northfield.treadpsi.domain.engine.WaxTrackerEngine
import com.northfield.treadpsi.domain.model.BikeDiscipline
import com.northfield.treadpsi.domain.model.CasingSetup
import com.northfield.treadpsi.domain.model.ChainSlot
import com.northfield.treadpsi.domain.model.GarageBackupPayload
import com.northfield.treadpsi.domain.model.SidewallScanResult
import com.northfield.treadpsi.domain.model.SurfaceCondition
import com.northfield.treadpsi.domain.model.WaxEventType
import com.northfield.treadpsi.domain.model.WearCondition
import com.northfield.treadpsi.domain.model.WheelSize
import com.northfield.treadpsi.ui.BikeTuningEvent
import com.northfield.treadpsi.ui.SheetKind
import com.northfield.treadpsi.ui.SyncProEvent
import com.northfield.treadpsi.ui.TreadPsiViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class EntitlementAndViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var app: Application

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        app = ApplicationProvider.getApplicationContext()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun entitlementRepoTracksSubsInAppPendingAndReleasePreviewGuard() = runTest(testDispatcher) {
        val releaseRepo = EntitlementRepository(
            context = app,
            allowDebugPreview = false,
            enablePlayBillingClient = false,
        )
        releaseRepo.setDebugProPreview(true)
        assertFalse("Release must ignore debug preview", releaseRepo.entitlementState.value.isPro)

        releaseRepo.applySimulatedPurchasesForTest(
            subsOwned = emptySet(),
            inAppOwned = emptySet(),
            pendingIds = setOf(EntitlementRepository.PRODUCT_YEARLY),
        )
        assertFalse("Pending purchase must not unlock Pro", releaseRepo.entitlementState.value.isPro)

        releaseRepo.applySimulatedPurchasesForTest(
            subsOwned = setOf(EntitlementRepository.PRODUCT_YEARLY),
            inAppOwned = emptySet(),
        )
        assertEquals(AppTier.PRO, releaseRepo.entitlementState.value.tier)
    }

    @Test
    fun viewModelEnforcesFreeBikeLimitAndUnlocksWithProPreview() = runTest(testDispatcher) {
        val fakeGarage = FakeGarageDataSource()
        val fakePrefs = FakeUserPrefsStore()
        val entitlements = EntitlementRepository(
            context = app,
            allowDebugPreview = true,
            enablePlayBillingClient = false,
        )
        val viewModel = TreadPsiViewModel(
            application = app,
            dependencies = TreadPsiViewModel.Dependencies(
                garage = fakeGarage,
                prefs = fakePrefs,
                entitlements = entitlements,
                aiScanner = FakeAiAnalyzer(),
                cloudSync = FakeCloudSync(),
            ),
        )

        viewModel.uiState.test {
            advanceUntilIdle()
            val initial = expectMostRecentItem()
            assertFalse(initial.isLoading)
            assertEquals(1, initial.bikes.size)

            // Free tier adding 2nd bike triggers paywall instead of adding
            viewModel.onBikeEvent(BikeTuningEvent.AddBike("Gravel Rig", BikeDiscipline.GRAVEL))
            advanceUntilIdle()
            val afterFreeAdd = expectMostRecentItem()
            assertEquals(1, afterFreeAdd.bikes.size)
            assertTrue(afterFreeAdd.showPaywallSheet)

            // Enable debug Pro preview -> adding 2nd bike succeeds
            viewModel.onSyncProEvent(SyncProEvent.SetDebugProPreview(true))
            viewModel.setSheetVisible(SheetKind.PAYWALL, false)
            advanceUntilIdle()
            viewModel.onBikeEvent(BikeTuningEvent.AddBike("Gravel Rig", BikeDiscipline.GRAVEL))
            advanceUntilIdle()
            val afterProAdd = expectMostRecentItem()
            assertEquals(2, afterProAdd.bikes.size)
            assertEquals("Gravel Rig", afterProAdd.activeBike?.name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private class FakeGarageDataSource : GarageDataSource {
        private val bikes = MutableStateFlow<List<BikeProfileEntity>>(emptyList())
        private val gears = MutableStateFlow<List<DrivetrainGearEntity>>(emptyList())
        private val logs = MutableStateFlow<List<ChainWearLogEntity>>(emptyList())

        override fun observeBikes(): Flow<List<BikeProfileEntity>> = bikes.asStateFlow()
        override fun observeAllDrivetrains(): Flow<List<DrivetrainGearEntity>> = gears.asStateFlow()
        override fun observeAllWearLogs(): Flow<List<ChainWearLogEntity>> = logs.asStateFlow()

        override suspend fun ensureSeeded(): String {
            if (bikes.value.isEmpty()) {
                val b = BikeProfileEntity(
                    id = "seed-bike",
                    name = "Tarmac SL8",
                    discipline = BikeDiscipline.ROAD.name,
                    riderWeightKg = 74.0,
                    bikeGearWeightKg = 8.0,
                    wheelSize = WheelSize.W700C.name,
                    nominalTireWidthMm = 28.0,
                    rimInternalWidthMm = 21.0,
                    hooklessRim = false,
                    casingSetup = CasingSetup.TUBELESS.name,
                    surfaceCondition = SurfaceCondition.WORN_ASPHALT.name,
                    waxIntervalKm = 300.0,
                    activeChainSlot = ChainSlot.CHAIN_A.name,
                    updatedAtEpochMs = 1L,
                )
                bikes.value = listOf(b)
                gears.value = listOf(
                    DrivetrainGearEntity("seed-bike", "50/34", "50,34", "11,12,14,17,21,28,34", 172.5, 90),
                )
            }
            return bikes.value.first().id
        }

        override suspend fun upsertBike(bike: BikeProfileEntity, drivetrain: DrivetrainGearEntity?) {
            bikes.update { list -> list.filterNot { it.id == bike.id } + bike }
            if (drivetrain != null) {
                gears.update { list -> list.filterNot { it.bikeId == drivetrain.bikeId } + drivetrain }
            }
        }

        override suspend fun deleteBike(bikeId: String) {
            bikes.update { list -> list.filterNot { it.id == bikeId } }
        }

        override suspend fun upsertDrivetrain(drivetrain: DrivetrainGearEntity) {
            gears.update { list -> list.filterNot { it.bikeId == drivetrain.bikeId } + drivetrain }
        }

        override suspend fun logRide(
            bikeId: String,
            chainSlot: ChainSlot,
            rawKm: Double,
            condition: WearCondition,
            note: String,
        ) {
            val eff = WaxTrackerEngine.computeEffectiveKm(rawKm, condition)
            logs.update {
                it + ChainWearLogEntity(
                    id = "log-${it.size + 1}",
                    bikeId = bikeId,
                    chainSlot = chainSlot.name,
                    eventType = WaxEventType.RIDE.name,
                    rawKm = rawKm,
                    effectiveKm = eff,
                    condition = condition.name,
                    chainElongationPct = null,
                    note = note,
                    timestampEpochMs = it.size + 10L,
                )
            }
        }

        override suspend fun markRewax(bikeId: String, chainSlot: ChainSlot, note: String) {
            logs.update {
                it + ChainWearLogEntity(
                    id = "rewax-${it.size + 1}",
                    bikeId = bikeId,
                    chainSlot = chainSlot.name,
                    eventType = WaxEventType.REWAX.name,
                    rawKm = 0.0,
                    effectiveKm = 0.0,
                    condition = WearCondition.DRY.name,
                    chainElongationPct = null,
                    note = note,
                    timestampEpochMs = it.size + 10L,
                )
            }
        }

        override suspend fun logWearCheck(
            bikeId: String,
            chainSlot: ChainSlot,
            elongationPct: Double,
            note: String,
        ) = Unit

        override suspend fun deleteWearLog(logId: String) {
            logs.update { list -> list.filterNot { it.id == logId } }
        }

        override suspend fun buildBackupPayload(): GarageBackupPayload {
            return GarageBackupPayload(exportedAtEpochMs = 1L, bikes = emptyList(), wearLogs = emptyList())
        }

        override suspend fun restoreBackupPayload(payload: GarageBackupPayload): Int = 0
    }

    private class FakeUserPrefsStore : UserPreferencesStore {
        private val state = MutableStateFlow(UserPreferences())
        override val preferencesFlow: Flow<UserPreferences> = state.asStateFlow()
        override suspend fun getPreferencesOnce(): UserPreferences = state.value
        override suspend fun setActiveBikeId(bikeId: String) {
            state.update { it.copy(activeBikeId = bikeId) }
        }
        override suspend fun setUseBarUnits(useBar: Boolean) {
            state.update { it.copy(useBarUnits = useBar) }
        }
        override suspend fun setUseImperialWeightDistance(useImperial: Boolean) {
            state.update { it.copy(useImperialWeightDistance = useImperial) }
        }
        override suspend fun setUseDynamicColor(useDynamic: Boolean) {
            state.update { it.copy(useDynamicColor = useDynamic) }
        }
        override suspend fun setDebugProPreview(enabled: Boolean) {
            state.update { it.copy(debugProPreview = enabled) }
        }
        override suspend fun setLastSyncedEpochMs(epochMs: Long) {
            state.update { it.copy(lastSyncedEpochMs = epochMs) }
        }
        override suspend fun setLastAiScanSummary(summary: String) {
            state.update { it.copy(lastAiScanSummary = summary) }
        }
    }

    private class FakeAiAnalyzer : SidewallAiAnalyzer {
        override suspend fun analyzeImageUri(uri: Uri): Result<SidewallScanResult> =
            Result.success(SidewallScanResult())
        override suspend fun analyzePresetSample(sampleIndex: Int): SidewallScanResult =
            SidewallScanResult()
    }

    private class FakeCloudSync : CloudSyncController {
        override val syncState = MutableStateFlow(CloudSyncState())
        override fun refreshAuthState() = Unit
        override suspend fun signInWithGoogle(activity: android.app.Activity): Result<String> =
            Result.failure(IllegalStateException("Offline"))
        override suspend fun signOut() = Unit
        override suspend fun syncGarageToCloud(
            bikes: List<BikeProfileEntity>,
            drivetrains: List<DrivetrainGearEntity>,
            logs: List<ChainWearLogEntity>,
            prefs: UserPreferences,
        ): Result<Long> = Result.failure(IllegalStateException("Offline"))
    }
}
