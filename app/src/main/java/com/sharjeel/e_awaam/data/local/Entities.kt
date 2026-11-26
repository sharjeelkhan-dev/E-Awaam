package com.sharjeel.e_awaam.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sharjeel.e_awaam.domain.model.ComplaintCategory
import com.sharjeel.e_awaam.domain.model.QueueStatus
import com.sharjeel.e_awaam.domain.model.ReminderKind
import com.sharjeel.e_awaam.domain.model.SchemeCategory
import com.sharjeel.e_awaam.domain.model.SubmissionTruthStatus

@Entity(
    tableName = "citizen_profile",
    indices = [Index(value = ["cnicHash"], unique = true)]
)
data class CitizenProfileEntity(
    @PrimaryKey val cnicHash: String,
    val name: String,
    val district: String,
    val isFarmer: Boolean,
    val landSizeAcres: Double,
    val incomeBracket: String,
    val familyMembersCount: Int
)

@Entity(
    tableName = "agri_schemes",
    indices = [Index(value = ["validTill"])]
)
data class AgriSchemeEntity(
    @PrimaryKey val id: String,
    val titleUrdu: String,
    val titleEnglish: String,
    val descriptionUrdu: String,
    val category: SchemeCategory,
    val subsidyAmountPkr: Double,
    val isFarmerOnly: Boolean,
    val maxLandAcres: Double,
    val requiredDocumentsJson: String,
    val validTill: String,
    val rulesJson: String
)

@Entity(
    tableName = "scheme_applications",
    indices = [Index(value = ["profileCnicHash"]), Index(value = ["schemeId"])]
)
data class SchemeApplicationEntity(
    @PrimaryKey val applicationId: String,
    val profileCnicHash: String,
    val schemeId: String,
    val status: SubmissionTruthStatus,
    val createdAtMs: Long
)

@Entity(
    tableName = "sync_queue",
    indices = [
        Index(value = ["status", "nextAttemptAt"]),
        Index(value = ["idempotencyKey"], unique = true)
    ]
)
data class SyncQueueEntity(
    @PrimaryKey val queueId: String,
    val endpoint: String,
    val payloadJson: String,
    val idempotencyKey: String,
    val status: QueueStatus,
    val retryCount: Int,
    val nextAttemptAt: Long
)

@Entity(
    tableName = "complaints",
    indices = [Index(value = ["status"])]
)
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val category: ComplaintCategory,
    val description: String,
    val voiceNotePath: String?,
    val photoPath: String?,
    val trackingNo: String?,
    val status: SubmissionTruthStatus,
    val createdAtMs: Long
)

@Entity(
    tableName = "weather_cache",
    indices = [Index(value = ["location"], unique = true)]
)
data class WeatherCacheEntity(
    @PrimaryKey val location: String,
    val tempC: Int,
    val conditionUrdu: String,
    val conditionEnglish: String,
    val humidityPercent: Int,
    val rainForecastPercent: Int,
    val advisoryUrdu: String,
    val iconResId: String,
    val updatedAtMs: Long
)

@Entity(
    tableName = "mandi_prices",
    indices = [Index(value = ["cropNameUrdu", "marketName", "date"], unique = true)]
)
data class MandiPriceEntity(
    @PrimaryKey val id: String,
    val cropNameUrdu: String,
    val cropNameEnglish: String,
    val marketName: String,
    val pricePer40Kg: Double,
    val previousPricePer40Kg: Double,
    val date: String
)

@Entity(tableName = "advisory_audio")
data class AdvisoryAudioEntity(
    @PrimaryKey val advisoryId: String,
    val titleUrdu: String,
    val audioPath: String,
    val durationSeconds: Int,
    val createdAtMs: Long
)

@Entity(tableName = "vault_items")
data class VaultItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val encryptedBlobHex: String,
    val ivHex: String,
    val createdAtMs: Long
)

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["dueAtMs"])]
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val titleUrdu: String,
    val kind: ReminderKind,
    val dueAtMs: Long,
    val isCompleted: Boolean
)

@Entity(tableName = "guide_progress")
data class GuideProgressEntity(
    @PrimaryKey val guideId: String,
    val completedStepsCount: Int,
    val totalStepsCount: Int,
    val updatedAtMs: Long
)

@Entity(
    tableName = "ledger_receipts",
    indices = [Index(value = ["leafHash"], unique = true)]
)
data class LedgerReceiptEntity(
    @PrimaryKey val receiptId: String,
    val leafHash: String,
    val merkleRoot: String,
    val status: String,
    val createdAtMs: Long
)

@Entity(
    tableName = "evidence_cases",
    indices = [Index(value = ["category"])]
)
data class EvidenceCaseEntity(
    @PrimaryKey val caseId: String,
    val titleUrdu: String,
    val category: String,
    val isAnchored: Boolean,
    val merkleRootHex: String?
)

@Entity(
    tableName = "evidence_items",
    indices = [Index(value = ["caseId"]), Index(value = ["caseId", "seq"], unique = true)]
)
data class EvidenceItemEntity(
    @PrimaryKey val itemId: String,
    val caseId: String,
    val seq: Int,
    val mediaSha256Hex: String,
    val lat: Double?,
    val lon: Double?,
    val deviceTimeMs: Long,
    val prevHashHex: String,
    val signatureHex: String
)

@Entity(
    tableName = "service_definitions",
    indices = [Index(value = ["category"])]
)
data class ServiceDefinitionEntity(
    @PrimaryKey val serviceId: String,
    val titleUrdu: String,
    val category: String,
    val fieldsJson: String,
    val version: Int
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey val memberId: String,
    val ownerCnicHash: String,
    val name: String,
    val relationship: String,
    val age: Int,
    val cnicNumber: String
)
