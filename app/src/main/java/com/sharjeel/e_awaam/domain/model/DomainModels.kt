package com.sharjeel.e_awaam.domain.model

import java.util.Locale

/**
 * Languages supported by Google Speech Recognition and Android TextToSpeech in Pakistan
 */
enum class LanguageTag(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val locale: Locale
) {
    URDU("ur", "Urdu", "اردو", Locale("ur", "PK")),
    PUNJABI("pa", "Punjabi", "پنجابی", Locale("pa", "PK")),
    SARAIKI("sk", "Saraiki", "سرائیکی", Locale("ur", "PK")),
    SINDHI("sd", "Sindhi", "سنڌي", Locale("sd", "PK")),
    PASHTO("ps", "Pashto", "پښتو", Locale("ps", "PK"))
}

data class CitizenProfile(
    val cnicHash: String,
    val name: String,
    val district: String,
    val isFarmer: Boolean,
    val landSizeAcres: Double,
    val incomeBracket: String,
    val familyMembersCount: Int
)

enum class SchemeCategory {
    WELFARE,
    AGRICULTURE,
    HEALTH,
    EDUCATION,
    UTILITY
}

data class AgriScheme(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String,
    val descriptionUrdu: String,
    val category: SchemeCategory,
    val subsidyAmountPkr: Double,
    val isFarmerOnly: Boolean,
    val maxLandAcres: Double,
    val requiredDocuments: List<String>,
    val validTill: String,
    val rulesJson: String
)

enum class QueueStatus {
    PENDING,
    IN_FLIGHT,
    SUCCESS,
    FAILED,
    DEAD_LETTER
}

data class PendingAction(
    val queueId: String,
    val endpoint: String,
    val payloadJson: String,
    val idempotencyKey: String,
    val status: QueueStatus,
    val retryCount: Int,
    val nextAttemptAt: Long
)

enum class SubmissionTruthStatus(val code: Int, val labelUrdu: String, val labelEnglish: String) {
    SAVED_LOCAL(1, "فون پر محفوظ (Local Save)", "Saved on phone"),
    WAITING_NET(2, "انٹرنیٹ کا انتظار (Queued)", "Waiting for internet"),
    SENDING(3, "ارسال ہو رہا ہے (Sending)", "Sending"),
    RECEIVED_SERVER(4, "ای عوام کو موصول (Received by E-Awam)", "Received by E-Awam"),
    OFFICIALLY_ACK(5, "سرداری تصدیق شدہ (Officially Acknowledged)", "Officially Acknowledged"),
    REJECTED(6, "رد کر دیا گیا (Rejected)", "Needs attention")
}

enum class ComplaintCategory(val labelUrdu: String, val labelEnglish: String) {
    SUBSIDY_DELAY("سبسڈی میں تاخیر", "Subsidy Delay"),
    UTILITY_OVERBILLING("بجلی/گیس اوور بلنگ", "Utility Overbilling"),
    FAKE_INPUTS("جعلی کھاد/بیج", "Fake Fertilizer/Seed"),
    CIVIC_ISSUE("عوامی شکایت", "Civic Complaint")
}

data class Complaint(
    val id: String,
    val category: ComplaintCategory,
    val description: String,
    val voiceNotePath: String?,
    val photoPath: String?,
    val trackingNo: String?,
    val status: SubmissionTruthStatus,
    val createdAtMs: Long
)

data class MandiPrice(
    val id: String,
    val cropNameUrdu: String,
    val cropNameEnglish: String,
    val marketName: String,
    val pricePer40Kg: Double,
    val previousPricePer40Kg: Double,
    val forecastTrendUrdu: String,
    val date: String
)

data class WeatherInfo(
    val location: String,
    val tempC: Int,
    val conditionUrdu: String,
    val conditionEnglish: String,
    val humidityPercent: Int,
    val rainForecastPercent: Int,
    val AdvisoryUrdu: String,
    val iconResId: String
)

data class VaultItem(
    val id: String,
    val title: String,
    val category: String, // CNIC, Voucher, Document
    val encryptedBlobHex: String,
    val ivHex: String,
    val createdAtMs: Long
)

enum class ReminderKind {
    CROP_TASK,
    UTILITY_BILL,
    DOCUMENT_RENEWAL
}

data class Reminder(
    val id: String,
    val titleUrdu: String,
    val kind: ReminderKind,
    val dueAtMs: Long,
    val isCompleted: Boolean
)

data class ServiceField(
    val fieldId: String,
    val labelUrdu: String,
    val fieldType: String, // text, number, choice, date, photo, voice_note
    val required: Boolean,
    val options: List<String> = emptyList()
)

data class ServiceDefinition(
    val serviceId: String,
    val titleUrdu: String,
    val category: String,
    val fields: List<ServiceField>,
    val version: Int
)

data class EvidenceItemModel(
    val itemId: String,
    val caseId: String,
    val seq: Int,
    val mediaSha256Hex: String,
    val lat: Double?,
    val lon: Double?,
    val deviceTimeMs: Long,
    val prevHashHex: String,
    val signatureHex: String
)

data class EvidenceCaseModel(
    val caseId: String,
    val titleUrdu: String,
    val category: String,
    val items: List<EvidenceItemModel>,
    val isAnchored: Boolean,
    val merkleRootHex: String?
)

data class ScamCheckResult(
    val isLikelyScam: Boolean,
    val riskScorePercent: Int,
    val sender: String,
    val reasonUrdu: String,
    val recommendedActionUrdu: String
)

data class DiseasePrediction(
    val conditionUrdu: String,
    val conditionEnglish: String,
    val confidencePercent: Int,
    val recommendedRemedyUrdu: String
)
