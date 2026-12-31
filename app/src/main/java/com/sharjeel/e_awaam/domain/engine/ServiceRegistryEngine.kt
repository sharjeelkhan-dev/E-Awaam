package com.sharjeel.e_awaam.domain.engine

import com.sharjeel.e_awaam.domain.model.ServiceDefinition
import com.sharjeel.e_awaam.domain.model.ServiceField
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ServiceRegistryEngine {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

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
        val trimmed = jsonString.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("{")) return null

        val decoded = try {
            json.decodeFromString<ServiceDefinition>(trimmed)
        } catch (_: SerializationException) {
            parseViaJsonElement(trimmed)
        } catch (_: Exception) {
            null
        } ?: return null

        return if (decoded.serviceId.isBlank() || decoded.titleUrdu.isBlank()) {
            null
        } else {
            decoded
        }
    }

    private fun parseViaJsonElement(rawJson: String): ServiceDefinition? {
        return try {
            val root = json.parseToJsonElement(rawJson).jsonObject
            val serviceId = root.stringOrNull("serviceId") ?: return null
            val titleUrdu = root.stringOrNull("titleUrdu") ?: return null
            val category = root.stringOrNull("category") ?: "General"
            val version = root["version"]?.jsonPrimitive?.intOrNull ?: 1
            val fields = (root["fields"] as? JsonArray)?.mapNotNull { element ->
                val obj = element as? JsonObject ?: return@mapNotNull null
                val fieldId = obj.stringOrNull("fieldId") ?: return@mapNotNull null
                val labelUrdu = obj.stringOrNull("labelUrdu") ?: return@mapNotNull null
                val fieldType = obj.stringOrNull("fieldType") ?: "text"
                val required = obj["required"]?.jsonPrimitive?.booleanOrNull ?: false
                val options = (obj["options"] as? JsonArray)
                    ?.mapNotNull { (it as? JsonPrimitive)?.content }
                    ?: emptyList()

                ServiceField(
                    fieldId = fieldId,
                    labelUrdu = labelUrdu,
                    fieldType = fieldType,
                    required = required,
                    options = options
                )
            } ?: emptyList()

            ServiceDefinition(
                serviceId = serviceId,
                titleUrdu = titleUrdu,
                category = category,
                fields = fields,
                version = version
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun JsonObject.stringOrNull(key: String): String? {
        val prim = this[key] as? JsonPrimitive ?: return null
        if (prim.isString) return prim.content
        return null
    }
}