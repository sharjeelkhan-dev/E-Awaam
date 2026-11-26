package com.sharjeel.e_awaam.di

import android.content.Context
import androidx.room.Room
import com.sharjeel.e_awaam.data.local.EAwaamDatabase
import com.sharjeel.e_awaam.data.local.dao.AgriSchemeDao
import com.sharjeel.e_awaam.data.local.dao.CitizenProfileDao
import com.sharjeel.e_awaam.data.local.dao.ComplaintDao
import com.sharjeel.e_awaam.data.local.dao.EvidenceDao
import com.sharjeel.e_awaam.data.local.dao.FamilyMemberDao
import com.sharjeel.e_awaam.data.local.dao.MandiPriceDao
import com.sharjeel.e_awaam.data.local.dao.ReminderDao
import com.sharjeel.e_awaam.data.local.dao.ServiceRegistryDao
import com.sharjeel.e_awaam.data.local.dao.SyncQueueDao
import com.sharjeel.e_awaam.data.local.dao.VaultDao
import com.sharjeel.e_awaam.data.local.dao.WeatherDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EAwaamDatabase {
        return Room.databaseBuilder(
            context,
            EAwaamDatabase::class.java,
            "eawaam_db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideCitizenProfileDao(db: EAwaamDatabase): CitizenProfileDao = db.citizenProfileDao()

    @Provides
    fun provideAgriSchemeDao(db: EAwaamDatabase): AgriSchemeDao = db.agriSchemeDao()

    @Provides
    fun provideSyncQueueDao(db: EAwaamDatabase): SyncQueueDao = db.syncQueueDao()

    @Provides
    fun provideComplaintDao(db: EAwaamDatabase): ComplaintDao = db.complaintDao()

    @Provides
    fun provideWeatherDao(db: EAwaamDatabase): WeatherDao = db.weatherDao()

    @Provides
    fun provideMandiPriceDao(db: EAwaamDatabase): MandiPriceDao = db.mandiPriceDao()

    @Provides
    fun provideVaultDao(db: EAwaamDatabase): VaultDao = db.vaultDao()

    @Provides
    fun provideReminderDao(db: EAwaamDatabase): ReminderDao = db.reminderDao()

    @Provides
    fun provideEvidenceDao(db: EAwaamDatabase): EvidenceDao = db.evidenceDao()

    @Provides
    fun provideServiceRegistryDao(db: EAwaamDatabase): ServiceRegistryDao = db.serviceRegistryDao()

    @Provides
    fun provideFamilyMemberDao(db: EAwaamDatabase): FamilyMemberDao = db.familyMemberDao()
}
