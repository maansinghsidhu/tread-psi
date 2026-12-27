package com.northfield.treadpsi.data.sync

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.treadpsi.BuildConfig
import com.northfield.treadpsi.data.local.BikeProfileEntity
import com.northfield.treadpsi.data.local.ChainWearLogEntity
import com.northfield.treadpsi.data.local.DrivetrainGearEntity
import com.northfield.treadpsi.data.prefs.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncMessage: String? = null,
) {
    val isSignedIn: Boolean get() = !signedInUid.isNullOrBlank()
}

interface CloudSyncController {
    val syncState: StateFlow<CloudSyncState>
    fun refreshAuthState()
    suspend fun signInWithGoogle(activity: Activity): Result<String>
    suspend fun signOut()
    suspend fun syncGarageToCloud(
        bikes: List<BikeProfileEntity>,
        drivetrains: List<DrivetrainGearEntity>,
        logs: List<ChainWearLogEntity>,
        prefs: UserPreferences,
    ): Result<Long>
}

/**
 * Optional Identity Platform tenant-scoped Google Sign-In & Named Firestore sync.
 * Offline-first: all core app functionality operates without sign-in or network.
 */
class CloudSyncRepository(
    context: Context,
) : CloudSyncController {

    private val appContext = context.applicationContext
    private val _syncState = MutableStateFlow(CloudSyncState(isFirebaseConfigured = isFirebaseReady()))
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    override fun refreshAuthState() {
        val ready = isFirebaseReady()
        if (!ready) {
            _syncState.update { it.copy(isFirebaseConfigured = false, signedInEmail = null, signedInUid = null) }
            return
        }
        val auth = tenantAuth()
        val user = auth?.currentUser
        _syncState.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInUid = user?.uid,
                signedInEmail = user?.email ?: user?.displayName,
            )
        }
    }

    override suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.IO) {
        if (!isFirebaseReady()) {
            return@withContext Result.failure(IllegalStateException("Firebase config unavailable in this build."))
        }
        val clientId = resolveWebClientId()
            ?: return@withContext Result.failure(IllegalStateException("Missing default_web_client_id resource."))
        val auth = tenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("FirebaseAuth unavailable."))

        return@withContext runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            val googleIdToken = when (credential) {
                is GoogleIdTokenCredential -> credential.idToken
                is CustomCredential -> {
                    if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        GoogleIdTokenCredential.createFrom(credential.data).idToken
                    } else {
                        error("Unsupported credential type: ${credential.type}")
                    }
                }
                else -> error("Unsupported credential class")
            }

            val firebaseCred = GoogleAuthProvider.getCredential(googleIdToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: error("Sign-in returned null user")
            val email = user.email ?: user.displayName ?: user.uid
            _syncState.update {
                it.copy(
                    isFirebaseConfigured = true,
                    signedInUid = user.uid,
                    signedInEmail = email,
                    lastSyncMessage = "Signed in as $email",
                )
            }
            email
        }
    }

    override suspend fun signOut() {
        withContext(Dispatchers.IO) {
            runCatching { tenantAuth()?.signOut() }
        }
        _syncState.update {
            it.copy(
                signedInUid = null,
                signedInEmail = null,
                lastSyncMessage = "Signed out from cloud sync.",
            )
        }
    }

    override suspend fun syncGarageToCloud(
        bikes: List<BikeProfileEntity>,
        drivetrains: List<DrivetrainGearEntity>,
        logs: List<ChainWearLogEntity>,
        prefs: UserPreferences,
    ): Result<Long> = withContext(Dispatchers.IO) {
        if (!isFirebaseReady()) {
            return@withContext Result.failure(IllegalStateException("Cloud sync unavailable in offline/CI preview build."))
        }
        val uid = tenantAuth()?.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in with Google first to sync garage."))

        _syncState.update { it.copy(isSyncing = true) }
        return@withContext runCatching {
            val db = namedFirestore() ?: error("Firestore database unavailable")
            val now = System.currentTimeMillis()
            val userRoot = db.collection("users").document(uid)

            bikes.forEach { bike ->
                userRoot.collection("records").document("bike_profiles")
                    .collection("items").document(bike.id)
                    .set(
                        mapOf(
                            "id" to bike.id,
                            "name" to bike.name,
                            "discipline" to bike.discipline,
                            "riderWeightKg" to bike.riderWeightKg,
                            "bikeGearWeightKg" to bike.bikeGearWeightKg,
                            "wheelSize" to bike.wheelSize,
                            "nominalTireWidthMm" to bike.nominalTireWidthMm,
                            "rimInternalWidthMm" to bike.rimInternalWidthMm,
                            "hooklessRim" to bike.hooklessRim,
                            "casingSetup" to bike.casingSetup,
                            "surfaceCondition" to bike.surfaceCondition,
                            "waxIntervalKm" to bike.waxIntervalKm,
                            "activeChainSlot" to bike.activeChainSlot,
                            "updatedAtEpochMs" to bike.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            drivetrains.forEach { gear ->
                userRoot.collection("records").document("drivetrain_gears")
                    .collection("items").document(gear.bikeId)
                    .set(
                        mapOf(
                            "bikeId" to gear.bikeId,
                            "presetName" to gear.presetName,
                            "chainringsCsv" to gear.chainringsCsv,
                            "cassetteCogsCsv" to gear.cassetteCogsCsv,
                            "crankLengthMm" to gear.crankLengthMm,
                            "defaultCadenceRpm" to gear.defaultCadenceRpm,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            logs.takeLast(200).forEach { log ->
                userRoot.collection("records").document("chain_wax_logs")
                    .collection("items").document(log.id)
                    .set(
                        mapOf(
                            "id" to log.id,
                            "bikeId" to log.bikeId,
                            "chainSlot" to log.chainSlot,
                            "eventType" to log.eventType,
                            "rawKm" to log.rawKm,
                            "effectiveKm" to log.effectiveKm,
                            "condition" to log.condition,
                            "chainElongationPct" to log.chainElongationPct,
                            "note" to log.note,
                            "timestampEpochMs" to log.timestampEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            userRoot.collection("preferences").document("app")
                .set(
                    mapOf(
                        "useBarUnits" to prefs.useBarUnits,
                        "useImperialWeightDistance" to prefs.useImperialWeightDistance,
                        "updatedAtEpochMs" to now,
                    ),
                    SetOptions.merge(),
                ).await()

            _syncState.update {
                it.copy(isSyncing = false, lastSyncMessage = "Synced ${bikes.size} bikes & ${logs.size} logs.")
            }
            now
        }.onFailure { err ->
            _syncState.update {
                it.copy(isSyncing = false, lastSyncMessage = err.message ?: "Cloud sync failed")
            }
        }
    }

    private fun isFirebaseReady(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun namedFirestore(): FirebaseFirestore? = runCatching {
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
    }.getOrNull()

    // default_web_client_id is generated conditionally when google-services.json exists.
    @SuppressLint("DiscouragedApi")
    private fun resolveWebClientId(): String? {
        val resId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (resId == 0) return null
        return appContext.getString(resId).takeIf { it.isNotBlank() }
    }
}
