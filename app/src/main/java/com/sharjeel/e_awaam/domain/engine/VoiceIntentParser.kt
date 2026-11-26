package com.sharjeel.e_awaam.domain.engine

enum class RecognizedIntent {
    CHECK_SUBSIDY,
    SUBMIT_COMPLAINT,
    CHECK_WEATHER,
    MANDI_PRICES,
    OPEN_VAULT,
    SCAN_LABEL,
    CHECK_SCAM,
    CROP_DIAGNOSIS,
    SERVICE_GUIDES,
    HELP,
    UNKNOWN
}

data class IntentParseResult(
    val intent: RecognizedIntent,
    val confidence: Float,
    val originalQuery: String,
    val promptUrdu: String
)

class VoiceIntentParser {

    fun parseIntent(spokenText: String): IntentParseResult {
        val query = spokenText.lowercase().trim()

        if (query.isEmpty()) {
            return IntentParseResult(
                intent = RecognizedIntent.UNKNOWN,
                confidence = 0.0f,
                originalQuery = spokenText,
                promptUrdu = "براہ کرم دوبارہ بولیں یا آپشن منتخب کریں۔"
            )
        }

        return when {
            containsAny(query, "subsidy", "سبسڈی", "امداد", "کھاد", "بیج", "bisp", "احساس", "کفالت") -> {
                IntentParseResult(
                    intent = RecognizedIntent.CHECK_SUBSIDY,
                    confidence = 0.95f,
                    originalQuery = spokenText,
                    promptUrdu = "سبسڈی اور امداد کی معلومات دکھائی جا رہی ہیں۔"
                )
            }
            containsAny(query, "complaint", "شکایت", "ریکارڈ", "اوور بلنگ", "مسئلہ", "shikayat", "problem") -> {
                IntentParseResult(
                    intent = RecognizedIntent.SUBMIT_COMPLAINT,
                    confidence = 0.92f,
                    originalQuery = spokenText,
                    promptUrdu = "شکایات اور مسائل کا سیکشن کھولا جا رہا ہے۔"
                )
            }
            containsAny(query, "weather", "موسم", "بارش", "درجہ حرارت", "mosam", "rain") -> {
                IntentParseResult(
                    intent = RecognizedIntent.CHECK_WEATHER,
                    confidence = 0.96f,
                    originalQuery = spokenText,
                    promptUrdu = "موسم کی تازہ ترین پیشگوئی دکھائی جا رہی ہے۔"
                )
            }
            containsAny(query, "mandi", "قیمت", "ریٹ", "منڈی", "گندم", "کپاس", "rate", "price") -> {
                IntentParseResult(
                    intent = RecognizedIntent.MANDI_PRICES,
                    confidence = 0.94f,
                    originalQuery = spokenText,
                    promptUrdu = "غلہ منڈی کی تازہ ترین قیمتیں کھولی جا رہی ہیں۔"
                )
            }
            containsAny(query, "vault", "شناختی کارڈ", "والٹ", "دستاویز", "cnic", "document") -> {
                IntentParseResult(
                    intent = RecognizedIntent.OPEN_VAULT,
                    confidence = 0.90f,
                    originalQuery = spokenText,
                    promptUrdu = "بائیو میٹرک والٹ کھولا جا رہا ہے۔ تصدیق کریں۔"
                )
            }
            containsAny(query, "crop", "ڈاکٹر", "بیماری", "پتا", "فصل", "کیڑا", "disease") -> {
                IntentParseResult(
                    intent = RecognizedIntent.CROP_DIAGNOSIS,
                    confidence = 0.91f,
                    originalQuery = spokenText,
                    promptUrdu = "فصلوں کے امراض اور حل کی تشخیص کا صفحہ کھولا جا رہا ہے۔"
                )
            }
            containsAny(query, "scam", "جعلی", "فراڈ", "میسج", "8171", "fraud") -> {
                IntentParseResult(
                    intent = RecognizedIntent.CHECK_SCAM,
                    confidence = 0.89f,
                    originalQuery = spokenText,
                    promptUrdu = "جعلی میسج اور فراڈ کی جانچ کا سیکشن کھولا جا رہا ہے۔"
                )
            }
            containsAny(query, "label", "دوائی", "لیبل", "تاريخ", "medicine", "expiry") -> {
                IntentParseResult(
                    intent = RecognizedIntent.SCAN_LABEL,
                    confidence = 0.88f,
                    originalQuery = spokenText,
                    promptUrdu = "ادویات اور مصنوعات کے لیبل اسکیننگ کا عمل شروع ہو رہا ہے۔"
                )
            }
            else -> {
                IntentParseResult(
                    intent = RecognizedIntent.HELP,
                    confidence = 0.60f,
                    originalQuery = spokenText,
                    promptUrdu = "آپ کی آواز کی تصدیق کی جا رہی ہے۔ فہرست سے خدمات کا انتخاب کریں۔"
                )
            }
        }
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean {
        return keywords.any { text.contains(it) }
    }
}
