package com.sharjeel.e_awaam

import android.app.Application
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.sharjeel.e_awaam.di.FirebaseModule
import com.sharjeel.e_awaam.domain.model.CitizenProfile
import com.sharjeel.e_awaam.domain.repository.CitizenRepository
import com.sharjeel.e_awaam.domain.repository.KisanRepository
import com.sharjeel.e_awaam.domain.repository.SchemeRepository
import com.sharjeel.e_awaam.domain.repository.ServiceRegistryRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.core.content.edit

@HiltAndroidApp
class EAwaamApplication : Application() {

    @Inject
    lateinit var schemeRepository: SchemeRepository

    @Inject
    lateinit var kisanRepository: KisanRepository

    @Inject
    lateinit var citizenRepository: CitizenRepository

    @Inject
    lateinit var serviceRegistryRepository: ServiceRegistryRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        initFirebaseAndAppCheck()

        applicationScope.launch {
            runCatching { schemeRepository.seedInitialSchemes() }
                .onFailure { Log.w("EAwaamApp", "Failed seeding schemes", it) }

            runCatching { kisanRepository.seedInitialKisanData() }
                .onFailure { Log.w("EAwaamApp", "Failed seeding kisan data", it) }

            runCatching { serviceRegistryRepository.seedInitialServices() }
                .onFailure { Log.w("EAwaamApp", "Failed seeding services", it) }

            runCatching {
                citizenRepository.saveProfile(
                    CitizenProfile(
                        cnicHash = "hash_3520212345671",
                        name = "شرجیل خان (Sharjeel Khan)",
                        district = "ملتان (Multan)",
                        isFarmer = true,
                        landSizeAcres = 8.5,
                        incomeBracket = "مستحق (Low Income)",
                        familyMembersCount = 5
                    )
                )
            }.onFailure { Log.w("EAwaamApp", "Failed saving profile", it) }
        }
    }

    private fun initFirebaseAndAppCheck() {
        try {
            if (!FirebaseModule.ensureFirebaseInitialized(this)) {
                Log.w(
                    "EAwaamApp",
                    "Firebase initialization fallback active."
                )
            }
            val app = FirebaseApp.getInstance()
            val providerFactory = if (BuildConfig.DEBUG) {
                val debugPrefs = getSharedPreferences("com.google.firebase.appcheck.debug.internal.DebugAppCheckProvider", MODE_PRIVATE)
                val staticDebugToken = "b1b2c3d4-e5f6-4790-a1b2-c3d4e5f67890"
                if (debugPrefs.getString("com.google.firebase.appcheck.debug.internal.DebugAppCheckProvider.DEBUG_TOKEN", null) != staticDebugToken) {
                    debugPrefs.edit {
                        putString(
                            "com.google.firebase.appcheck.debug.internal.DebugAppCheckProvider.DEBUG_TOKEN",
                            staticDebugToken
                        )
                    }
                }
                Log.i("EAwaamApp", "========================================================")
                Log.i("EAwaamApp", "App Check Static Debug Token: $staticDebugToken")
                Log.i("EAwaamApp", "========================================================")
                DebugAppCheckProviderFactory.getInstance()
            } else {
                PlayIntegrityAppCheckProviderFactory.getInstance()
            }
            Firebase.appCheck.installAppCheckProviderFactory(providerFactory)
            Log.i(
                "EAwaamApp",
                "Firebase initialized for project=${app.options.projectId} (debug=${BuildConfig.DEBUG})"
            )
        } catch (t: Throwable) {
            Log.w("EAwaamApp", "Firebase AppCheck init exception", t)
        }
    }
}