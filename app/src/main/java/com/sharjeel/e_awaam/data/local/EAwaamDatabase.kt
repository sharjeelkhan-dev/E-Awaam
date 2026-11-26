package com.sharjeel.e_awaam.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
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

@Database(
    entities = [
        CitizenProfileEntity::class,
        AgriSchemeEntity::class,
        SchemeApplicationEntity::class,
        SyncQueueEntity::class,
        ComplaintEntity::class,
        WeatherCacheEntity::class,
        MandiPriceEntity::class,
        AdvisoryAudioEntity::class,
        VaultItemEntity::class,
        ReminderEntity::class,
        GuideProgressEntity::class,
        LedgerReceiptEntity::class,
        EvidenceCaseEntity::class,
        EvidenceItemEntity::class,
        ServiceDefinitionEntity::class,
        FamilyMemberEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class EAwaamDatabase : RoomDatabase() {
    abstract fun citizenProfileDao(): CitizenProfileDao
    abstract fun agriSchemeDao(): AgriSchemeDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun complaintDao(): ComplaintDao
    abstract fun weatherDao(): WeatherDao
    abstract fun mandiPriceDao(): MandiPriceDao
    abstract fun vaultDao(): VaultDao
    abstract fun reminderDao(): ReminderDao
    abstract fun evidenceDao(): EvidenceDao
    abstract fun serviceRegistryDao(): ServiceRegistryDao
    abstract fun familyMemberDao(): FamilyMemberDao
}
