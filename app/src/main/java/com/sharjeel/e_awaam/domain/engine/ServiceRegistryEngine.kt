package com.sharjeel.e_awaam.domain.engine

import com.sharjeel.e_awaam.domain.model.ServiceDefinition
import com.sharjeel.e_awaam.domain.model.ServiceField
import kotlinx.serialization.json.Json

class ServiceRegistryEngine {

    private val json = Json { ignoreUnknownKeys = true }

    fun getSampleBundledServices(): List<ServiceDefinition> {
        return listOf(
            ServiceDefinition(
                serviceId = "srv_bisp_kafaalat",
                titleUrdu = "بینظیر کفالت پروگرام اندراج",
                category = "Welfare",
                fields = listOf(
                    ServiceField("applicant_cnic", "درخواست دہندہ کا شناختی کارڈ نمبر", "number", required = true),
                    ServiceField("family_income", "ماہانہ آمدنی (روپے)", "number", required = true),
                    ServiceField("marital_status", "ازدواجی حیثیت", "choice", required = true, options = listOf("بیوہ", "مطلوبہ", "شادی شدہ")),
                    ServiceField("cnic_photo", "شناختی کارڈ کی تصویر", "photo", required = false)
                ),
                version = 1
            ),
            ServiceDefinition(
                serviceId = "srv_kisan_card",
                titleUrdu = "کسان کارڈ اور بیج سبسڈی درخواست",
                category = "Agriculture",
                fields = listOf(
                    ServiceField("farmer_cnic", "کسان کا شناختی کارڈ نمبر", "number", required = true),
                    ServiceField("land_acres", "زمین کا رقبہ (ایکڑ)", "number", required = true),
                    ServiceField("crop_type", "فصل کی قسم", "choice", required = true, options = listOf("گندم", "کپاس", "چاول", "مکئی")),
                    ServiceField("land_ownership_doc", "فرڈ/ملکیت کی تصویر", "photo", required = true)
                ),
                version = 1
            ),
            ServiceDefinition(
                serviceId = "srv_solar_tubewell",
                titleUrdu = "سولر ٹیوب ویل سبسڈی سکیم",
                category = "Agriculture",
                fields = listOf(
                    ServiceField("cnic", "شناختی کارڈ نمبر", "number", required = true),
                    ServiceField("tubewell_horsepower", "ٹیوب ویل ہارس پاور", "choice", required = true, options = listOf("7.5 HP", "10 HP", "15 HP")),
                    ServiceField("electricity_bill", "حالیہ بجلی کے بل کی تصویر", "photo", required = true)
                ),
                version = 1
            )
        )
    }

    fun parseServiceJson(jsonString: String): ServiceDefinition? {
        return try {
            json.decodeFromString<ServiceDefinition>(jsonString)
        } catch (e: Exception) {
            null
        }
    }
}
