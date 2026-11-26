package com.sharjeel.e_awaam.domain.engine

import com.sharjeel.e_awaam.domain.model.ScamCheckResult

class ScamShieldEngine {

    companion object {
        val OFFICIAL_WHITESPACE_NUMBERS = setOf("8171", "8070", "9999", "8172", "GOVT-PK")
    }

    fun analyzeMessage(sender: String, messageText: String): ScamCheckResult {
        val senderClean = sender.trim().uppercase()
        val textClean = messageText.lowercase()

        val isOfficialSender = OFFICIAL_WHITESPACE_NUMBERS.any { senderClean.contains(it) }

        var riskScore = 0
        val reasons = mutableListOf<String>()

        if (!isOfficialSender) {
            riskScore += 40
            reasons.add("یہ میسج کسی غیر سرکاری یا پرائیویٹ نمبر سے بھیجا گیا ہے۔ (BISP صرف 8171 سے میسج بھیجتا ہے)")
        }

        if (textClean.contains("pin") || textClean.contains("otp") || textClean.contains("پاس ورڈ") || textClean.contains("کوڈ")) {
            riskScore += 40
            reasons.add("اس میسج میں پاس ورڈ یا پن (OTP) مانگا گیا ہے۔ حکومت کبھی پن یا پاس ورڈ نہیں مانگتی۔")
        }

        if (textClean.contains("بینک") || textClean.contains("اکاؤنٹ") || textClean.contains("کال کریں") || textClean.contains("روپے لیں")) {
            riskScore += 20
            reasons.add("رقم کی فوری ادائیگی یا نامعلوم نمبر پر کال کا مطالبہ کیا گیا ہے۔")
        }

        val isScam = riskScore >= 50
        val summary = if (isScam) {
            "خبردار! یہ میسج ایک شدید ممکنہ فراڈ/اسکیم ہے۔ اپنی ذاتی معلومات یا پاس ورڈ شیئر نہ کریں۔"
        } else {
            "یہ میسج سرکاری نمبر ($senderClean) سے معلوم ہوتا ہے۔ معلومات محفوظ ہیں۔"
        }

        val action = if (isScam) {
            "اس نمبر کو بلاک کریں اور سائبر کرائم ہیلپ لائن 1991 پر رپورٹ کریں۔"
        } else {
            "کسی کارروائی کی ضرورت نہیں۔"
        }

        return ScamCheckResult(
            isLikelyScam = isScam,
            riskScorePercent = riskScore.coerceAtMost(100),
            sender = sender,
            reasonUrdu = if (reasons.isEmpty()) "کوئی مشکوک عنصر نہیں ملا۔" else reasons.joinToString("\n• "),
            recommendedActionUrdu = action
        )
    }
}
