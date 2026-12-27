package com.northfield.treadpsi

import android.app.Application
import com.northfield.treadpsi.data.ai.TireSidewallAiScanner
import com.northfield.treadpsi.data.billing.EntitlementRepository
import com.northfield.treadpsi.data.local.TreadPsiDatabase
import com.northfield.treadpsi.data.prefs.UserPreferencesRepository
import com.northfield.treadpsi.data.repository.TreadPsiRepository
import com.northfield.treadpsi.data.sync.CloudSyncRepository

class AppContainer(application: Application) {
    val database: TreadPsiDatabase by lazy { TreadPsiDatabase.build(application) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(application) }
    val garageRepository: TreadPsiRepository by lazy {
        TreadPsiRepository(application, database.treadPsiDao())
    }
    val entitlementRepository: EntitlementRepository by lazy {
        EntitlementRepository(application)
    }
    val sidewallAiScanner: TireSidewallAiScanner by lazy {
        TireSidewallAiScanner(application)
    }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(application)
    }
}

class TreadPsiApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
