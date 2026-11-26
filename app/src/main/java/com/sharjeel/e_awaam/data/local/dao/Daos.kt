package com.sharjeel.e_awaam.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sharjeel.e_awaam.data.local.AgriSchemeEntity
import com.sharjeel.e_awaam.data.local.CitizenProfileEntity
import com.sharjeel.e_awaam.data.local.ComplaintEntity
import com.sharjeel.e_awaam.data.local.EvidenceCaseEntity
import com.sharjeel.e_awaam.data.local.EvidenceItemEntity
import com.sharjeel.e_awaam.data.local.FamilyMemberEntity
import com.sharjeel.e_awaam.data.local.MandiPriceEntity
import com.sharjeel.e_awaam.data.local.ReminderEntity
import com.sharjeel.e_awaam.data.local.ServiceDefinitionEntity
import com.sharjeel.e_awaam.data.local.SyncQueueEntity
import com.sharjeel.e_awaam.data.local.VaultItemEntity
import com.sharjeel.e_awaam.data.local.WeatherCacheEntity
import com.sharjeel.e_awaam.domain.model.QueueStatus
import com.sharjeel.e_awaam.domain.model.SubmissionTruthStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface CitizenProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: CitizenProfileEntity): Unit

    @Query("SELECT * FROM citizen_profile LIMIT 1")
    fun getProfile(): Flow<CitizenProfileEntity?>

    @Query("SELECT * FROM citizen_profile LIMIT 1")
    suspend fun getProfileSync(): CitizenProfileEntity?
}

@Dao
interface AgriSchemeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchemes(schemes: List<AgriSchemeEntity>): Unit

    @Query("SELECT * FROM agri_schemes")
    fun getAllSchemes(): Flow<List<AgriSchemeEntity>>

    @Query("SELECT * FROM agri_schemes WHERE id = :schemeId")
    suspend fun getSchemeById(schemeId: String): AgriSchemeEntity?
}

@Dao
interface SyncQueueDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: SyncQueueEntity): Long

    @Query("SELECT * FROM sync_queue WHERE status IN ('PENDING', 'FAILED') AND nextAttemptAt <= :now ORDER BY nextAttemptAt LIMIT :limit")
    suspend fun getDueEntries(now: Long, limit: Int): List<SyncQueueEntity>

    @Query("UPDATE sync_queue SET status = :status, retryCount = :retries, nextAttemptAt = :nextAttemptAt WHERE queueId = :queueId")
    suspend fun updateStatus(queueId: String, status: QueueStatus, retries: Int, nextAttemptAt: Long): Unit

    @Query("SELECT * FROM sync_queue ORDER BY nextAttemptAt DESC")
    fun getAllQueueEntries(): Flow<List<SyncQueueEntity>>
}

@Dao
interface ComplaintDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity): Unit

    @Query("SELECT * FROM complaints ORDER BY createdAtMs DESC")
    fun getAllComplaints(): Flow<List<ComplaintEntity>>

    @Query("UPDATE complaints SET status = :status, trackingNo = :trackingNo WHERE id = :id")
    suspend fun updateComplaintStatus(id: String, status: SubmissionTruthStatus, trackingNo: String?): Unit
}

@Dao
interface WeatherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: WeatherCacheEntity): Unit

    @Query("SELECT * FROM weather_cache WHERE location = :location LIMIT 1")
    fun getWeather(location: String): Flow<WeatherCacheEntity?>
}

@Dao
interface MandiPriceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrices(prices: List<MandiPriceEntity>): Unit

    @Query("SELECT * FROM mandi_prices ORDER BY date DESC")
    fun getAllPrices(): Flow<List<MandiPriceEntity>>
}

@Dao
interface VaultDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: VaultItemEntity): Unit

    @Query("SELECT * FROM vault_items ORDER BY createdAtMs DESC")
    fun getAllVaultItems(): Flow<List<VaultItemEntity>>

    @Query("DELETE FROM vault_items WHERE id = :id")
    suspend fun deleteItem(id: String): Unit
}

@Dao
interface ReminderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Unit

    @Query("SELECT * FROM reminders ORDER BY dueAtMs ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Query("UPDATE reminders SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun setCompleted(id: String, isCompleted: Boolean): Unit
}

@Dao
interface EvidenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(caseEntity: EvidenceCaseEntity): Unit

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(itemEntity: EvidenceItemEntity): Unit

    @Query("SELECT * FROM evidence_cases ORDER BY caseId DESC")
    fun getAllCases(): Flow<List<EvidenceCaseEntity>>

    @Query("SELECT * FROM evidence_items WHERE caseId = :caseId ORDER BY seq ASC")
    suspend fun getItemsForCase(caseId: String): List<EvidenceItemEntity>
}

@Dao
interface ServiceRegistryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceDefinitionEntity>): Unit

    @Query("SELECT * FROM service_definitions")
    fun getAllServices(): Flow<List<ServiceDefinitionEntity>>

    @Query("SELECT * FROM service_definitions WHERE serviceId = :id")
    suspend fun getServiceById(id: String): ServiceDefinitionEntity?
}

@Dao
interface FamilyMemberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity): Unit

    @Query("SELECT * FROM family_members")
    fun getAllMembers(): Flow<List<FamilyMemberEntity>>
}
