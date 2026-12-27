package com.northfield.treadpsi.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.treadPsiDataStore: DataStore<Preferences> by preferencesDataStore(name = "treadpsi_prefs")

data class UserPreferences(
    val activeBikeId: String? = null,
    val useBarUnits: Boolean = false,
    val useImperialWeightDistance: Boolean = false,
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val lastAiScanSummary: String = "",
)

interface UserPreferencesStore {
    val preferencesFlow: Flow<UserPreferences>
    suspend fun getPreferencesOnce(): UserPreferences
    suspend fun setActiveBikeId(bikeId: String)
    suspend fun setUseBarUnits(useBar: Boolean)
    suspend fun setUseImperialWeightDistance(useImperial: Boolean)
    suspend fun setUseDynamicColor(useDynamic: Boolean)
    suspend fun setDebugProPreview(enabled: Boolean)
    suspend fun setLastSyncedEpochMs(epochMs: Long)
    suspend fun setLastAiScanSummary(summary: String)
}

class UserPreferencesRepository(context: Context) : UserPreferencesStore {

    private val dataStore = context.applicationContext.treadPsiDataStore

    override val preferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            activeBikeId = prefs[KEY_ACTIVE_BIKE_ID],
            useBarUnits = prefs[KEY_USE_BAR] ?: false,
            useImperialWeightDistance = prefs[KEY_USE_IMPERIAL] ?: false,
            useDynamicColor = prefs[KEY_USE_DYNAMIC_COLOR] ?: false,
            debugProPreview = prefs[KEY_DEBUG_PRO_PREVIEW] ?: false,
            lastSyncedEpochMs = prefs[KEY_LAST_SYNCED_MS] ?: 0L,
            lastAiScanSummary = prefs[KEY_LAST_AI_SCAN] ?: "",
        )
    }

    override suspend fun getPreferencesOnce(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    override suspend fun setActiveBikeId(bikeId: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_ACTIVE_BIKE_ID] = bikeId }
        }
    }

    override suspend fun setUseBarUnits(useBar: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_USE_BAR] = useBar }
        }
    }

    override suspend fun setUseImperialWeightDistance(useImperial: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_USE_IMPERIAL] = useImperial }
        }
    }

    override suspend fun setUseDynamicColor(useDynamic: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_USE_DYNAMIC_COLOR] = useDynamic }
        }
    }

    override suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    override suspend fun setLastSyncedEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_LAST_SYNCED_MS] = epochMs }
        }
    }

    override suspend fun setLastAiScanSummary(summary: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_LAST_AI_SCAN] = summary }
        }
    }

    private companion object {
        val KEY_ACTIVE_BIKE_ID = stringPreferencesKey("active_bike_id")
        val KEY_USE_BAR = booleanPreferencesKey("use_bar_units")
        val KEY_USE_IMPERIAL = booleanPreferencesKey("use_imperial_weight_distance")
        val KEY_USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val KEY_DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val KEY_LAST_SYNCED_MS = longPreferencesKey("last_synced_epoch_ms")
        val KEY_LAST_AI_SCAN = stringPreferencesKey("last_ai_scan_summary")
    }
}
