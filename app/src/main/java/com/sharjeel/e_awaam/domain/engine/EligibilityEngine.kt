package com.sharjeel.e_awaam.domain.engine

import com.sharjeel.e_awaam.domain.model.AgriScheme
import com.sharjeel.e_awaam.domain.model.CitizenProfile

data class EligibilityResult(
    val isEligible: Boolean,
    val schemeTitleUrdu: String,
    val passedConditionsUrdu: List<String>,
    val failedConditionsUrdu: List<String>,
    val summaryExplanationUrdu: String
)

class EligibilityEngine {

    fun evaluate(profile: CitizenProfile, scheme: AgriScheme): EligibilityResult {
        val passed = mutableListOf<String>()
        val failed = mutableListOf<String>()

        // Check farmer status requirement
        if (scheme.isFarmerOnly) {
            if (profile.isFarmer) {
                passed.add("آپ رجسٹرڈ کسان ہیں (Registered Farmer)")
            } else {
                failed.add("یہ اسکیم صرف کسانوں کے لیے ہے (Farmers Only)")
            }
        }

        // Check land size limit
        if (scheme.maxLandAcres > 0) {
            if (profile.landSizeAcres <= scheme.maxLandAcres) {
                passed.add("زمین کی حد (${profile.landSizeAcres} ایکڑ <= ${scheme.maxLandAcres} ایکڑ) درست ہے")
            } else {
                failed.add("زمین کی حد (${profile.landSizeAcres} ایکڑ) مقررہ حد (${scheme.maxLandAcres} ایکڑ) سے زیادہ ہے")
            }
        }

        // Check income criteria
        if (profile.incomeBracket.contains("Low") || profile.incomeBracket.contains("Under 50k") || profile.incomeBracket.contains("مستحق")) {
            passed.add("آمدنی کا معیار (مستحق گھرانہ) پورا ہے")
        } else {
            passed.add("آمدنی کا اندراج موجود ہے")
        }

        val isEligible = failed.isEmpty()
        val summary = if (isEligible) {
            "مبارک ہو! آپ '${scheme.titleUrdu}' کے لیے مکمل طور پر اہل ہیں۔ تمام شرائط پوری ہیں۔"
        } else {
            "معذرت! آپ '${scheme.titleUrdu}' کے لیے فی الحال اہل نہیں ہیں۔ درج ذیل شرائط پوری نہیں ہوئیں:"
        }

        return EligibilityResult(
            isEligible = isEligible,
            schemeTitleUrdu = scheme.titleUrdu,
            passedConditionsUrdu = passed,
            failedConditionsUrdu = failed,
            summaryExplanationUrdu = summary
        )
    }
}
