package com.sharjeel.e_awaam

import android.app.Application
import com.sharjeel.e_awaam.domain.engine.VoiceAiEngine
import com.sharjeel.e_awaam.domain.model.CitizenProfile
import com.sharjeel.e_awaam.domain.repository.CitizenRepository
import com.sharjeel.e_awaam.domain.repository.KisanRepository
import com.sharjeel.e_awaam.domain.repository.SchemeRepository
import com.sharjeel.e_awaam.domain.repository.ServiceRegistryRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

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

    override fun onCreate() {
        super.onCreate()

        // Pre-warm offline LiteRT Whisper AI model in background
        VoiceAiEngine.warmUpAsync(this)

        // Seed initial offline demo data
        CoroutineScope(Dispatchers.IO).launch {
            schemeRepository.seedInitialSchemes()
            kisanRepository.seedInitialKisanData()
            serviceRegistryRepository.seedInitialServices()

            // Seed sample user profile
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
        }
    }
}
