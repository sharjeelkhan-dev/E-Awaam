package com.sharjeel.e_awaam.di

import android.content.Context
import com.sharjeel.e_awaam.data.local.dao.AgriSchemeDao
import com.sharjeel.e_awaam.data.local.dao.CitizenProfileDao
import com.sharjeel.e_awaam.data.local.dao.ComplaintDao
import com.sharjeel.e_awaam.data.local.dao.EvidenceDao
import com.sharjeel.e_awaam.data.local.dao.MandiPriceDao
import com.sharjeel.e_awaam.data.local.dao.ReminderDao
import com.sharjeel.e_awaam.data.local.dao.ServiceRegistryDao
import com.sharjeel.e_awaam.data.local.dao.SyncQueueDao
import com.sharjeel.e_awaam.data.local.dao.VaultDao
import com.sharjeel.e_awaam.data.local.dao.WeatherDao
import com.sharjeel.e_awaam.data.preferences.UserPreferencesRepository
import com.sharjeel.e_awaam.data.repository.CitizenRepositoryImpl
import com.sharjeel.e_awaam.data.repository.ComplaintRepositoryImpl
import com.sharjeel.e_awaam.data.repository.EvidenceRepositoryImpl
import com.sharjeel.e_awaam.data.repository.KisanRepositoryImpl
import com.sharjeel.e_awaam.data.repository.SchemeRepositoryImpl
import com.sharjeel.e_awaam.data.repository.ServiceRegistryRepositoryImpl
import com.sharjeel.e_awaam.data.repository.VaultRepositoryImpl
import com.sharjeel.e_awaam.domain.engine.EligibilityEngine
import com.sharjeel.e_awaam.domain.engine.ScamShieldEngine
import com.sharjeel.e_awaam.domain.engine.ServiceRegistryEngine
import com.sharjeel.e_awaam.domain.engine.VoiceIntentParser
import com.sharjeel.e_awaam.domain.repository.CitizenRepository
import com.sharjeel.e_awaam.domain.repository.ComplaintRepository
import com.sharjeel.e_awaam.domain.repository.EvidenceRepository
import com.sharjeel.e_awaam.domain.repository.KisanRepository
import com.sharjeel.e_awaam.domain.repository.SchemeRepository
import com.sharjeel.e_awaam.domain.repository.ServiceRegistryRepository
import com.sharjeel.e_awaam.domain.repository.VaultRepository
import com.sharjeel.e_awaam.security.EvidenceSigner
import com.sharjeel.e_awaam.security.KeystoreManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(@ApplicationContext context: Context): UserPreferencesRepository {
        return UserPreferencesRepository(context)
    }

    @Provides
    @Singleton
    fun provideKeystoreManager(): KeystoreManager = KeystoreManager()

    @Provides
    @Singleton
    fun provideEvidenceSigner(): EvidenceSigner = EvidenceSigner()

    @Provides
    @Singleton
    fun provideEligibilityEngine(): EligibilityEngine = EligibilityEngine()

    @Provides
    @Singleton
    fun provideVoiceIntentParser(): VoiceIntentParser = VoiceIntentParser()

    @Provides
    @Singleton
    fun provideServiceRegistryEngine(): ServiceRegistryEngine = ServiceRegistryEngine()

    @Provides
    @Singleton
    fun provideScamShieldEngine(): ScamShieldEngine = ScamShieldEngine()

    @Provides
    @Singleton
    fun provideSchemeRepository(agriSchemeDao: AgriSchemeDao): SchemeRepository {
        return SchemeRepositoryImpl(agriSchemeDao)
    }

    @Provides
    @Singleton
    fun provideCitizenRepository(citizenProfileDao: CitizenProfileDao): CitizenRepository {
        return CitizenRepositoryImpl(citizenProfileDao)
    }

    @Provides
    @Singleton
    fun provideComplaintRepository(complaintDao: ComplaintDao, syncQueueDao: SyncQueueDao): ComplaintRepository {
        return ComplaintRepositoryImpl(complaintDao, syncQueueDao)
    }

    @Provides
    @Singleton
    fun provideKisanRepository(
        mandiPriceDao: MandiPriceDao,
        weatherDao: WeatherDao,
        reminderDao: ReminderDao
    ): KisanRepository {
        return KisanRepositoryImpl(mandiPriceDao, weatherDao, reminderDao)
    }

    @Provides
    @Singleton
    fun provideVaultRepository(vaultDao: VaultDao, keystoreManager: KeystoreManager): VaultRepository {
        return VaultRepositoryImpl(vaultDao, keystoreManager)
    }

    @Provides
    @Singleton
    fun provideEvidenceRepository(evidenceDao: EvidenceDao, evidenceSigner: EvidenceSigner): EvidenceRepository {
        return EvidenceRepositoryImpl(evidenceDao, evidenceSigner)
    }

    @Provides
    @Singleton
    fun provideServiceRegistryRepository(
        serviceRegistryDao: ServiceRegistryDao,
        serviceRegistryEngine: ServiceRegistryEngine
    ): ServiceRegistryRepository {
        return ServiceRegistryRepositoryImpl(serviceRegistryDao, serviceRegistryEngine)
    }
}
