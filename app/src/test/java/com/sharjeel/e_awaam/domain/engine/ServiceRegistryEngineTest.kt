package com.sharjeel.e_awaam.domain.engine

import com.sharjeel.e_awaam.domain.model.ServiceDefinition
import com.sharjeel.e_awaam.domain.model.ServiceField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceRegistryEngineTest {

    private fun parseOrFail(engine: ServiceRegistryEngine, json: String, label: String): ServiceDefinition {
        val parsed = engine.parseServiceJson(json) ?: throw AssertionError(
            "$label: parseServiceJson returned null. Verify @Serializable on ServiceDefinition/ServiceField " +
                    "and clean/rebuild after kotlinx-serialization changes."
        )
        return parsed
    }

    @Test
    fun `getSampleBundledServices returns three services`() {
        val engine = ServiceRegistryEngine()
        val services = engine.getSampleBundledServices()

        assertEquals("should return 3 bundled services", 3, services.size)
    }

    @Test
    fun `bisp service has correct fields`() {
        val services = ServiceRegistryEngine().getSampleBundledServices()
        val bisp = requireNotNull(services.find { it.serviceId == "srv_bisp_kafaalat" }) {
            "BISP service should exist"
        }

        assertEquals("service ID should match", "srv_bisp_kafaalat", bisp.serviceId)
        assertEquals("title Urdu should match", "بینظیر کفالت پروگرام اندراج", bisp.titleUrdu)
        assertEquals("category should be Welfare", "Welfare", bisp.category)
        assertEquals("BISP has 4 fields", 4, bisp.fields.size)

        val cnicField = requireNotNull(bisp.fields.find { it.fieldId == "applicant_cnic" }) {
            "CNIC field should exist"
        }
        assertTrue("CNIC field should be required", cnicField.required)
        assertTrue("CNIC field label should contain Urdu", cnicField.labelUrdu.contains("شناختی"))
    }

    @Test
    fun `kisan card service has correct fields`() {
        val services = ServiceRegistryEngine().getSampleBundledServices()
        val kisan = requireNotNull(services.find { it.serviceId == "srv_kisan_card" }) {
            "Kisan card service should exist"
        }

        assertEquals("service ID should match", "srv_kisan_card", kisan.serviceId)
        assertEquals("kisan card has 4 fields", 4, kisan.fields.size)

        val landField = requireNotNull(kisan.fields.find { it.fieldId == "land_acres" }) {
            "Land acres field should exist"
        }
        assertTrue("Land acres should be required", landField.required)
    }

    @Test
    fun `solar tubewell service has correct fields`() {
        val services = ServiceRegistryEngine().getSampleBundledServices()
        val solar = requireNotNull(services.find { it.serviceId == "srv_solar_tubewell" }) {
            "Solar tubewell service should exist"
        }

        assertEquals("service ID should match", "srv_solar_tubewell", solar.serviceId)
        assertEquals("solar tubewell has 3 fields", 3, solar.fields.size)

        val hpField = requireNotNull(solar.fields.find { it.fieldId == "tubewell_horsepower" }) {
            "Horsepower field should exist"
        }
        assertTrue("Horsepower should be required", hpField.required)
    }

    @Test
    fun `parseServiceJson valid JSON`() {
        val engine = ServiceRegistryEngine()
        val json = """
            {
                "serviceId": "srv_test",
                "titleUrdu": "ٹیسٹ سروس",
                "category": "Agriculture",
                "version": 1,
                "fields": [
                    {"fieldId": "cnic", "labelUrdu": "CNIC", "fieldType": "text", "required": true}
                ]
            }
        """.trimIndent()
        val result = parseOrFail(engine, json, "parseServiceJson valid JSON")
        assertNotNull("should parse valid JSON", result)
        assertEquals("serviceId should match", "srv_test", result.serviceId)
        assertEquals("titleUrdu should match", "ٹیسٹ سروس", result.titleUrdu)
        assertEquals("category should be Agriculture", "Agriculture", result.category)
    }
    @Test
    fun `parseServiceJson malformed JSON returns null`() {
        val engine = ServiceRegistryEngine()

        assertNull("empty JSON should return null", engine.parseServiceJson(""))
        assertNull("invalid JSON should return null", engine.parseServiceJson("{invalid json}"))
        assertNull("JSON missing fields should return null", engine.parseServiceJson("""{"serviceId": "x"}"""))
    }
    @Test
    fun `parseServiceJson ignores unknown keys`() {
        val engine = ServiceRegistryEngine()
        val json = """
            {
                "serviceId": "srv_test",
                "titleUrdu": "Test",
                "category": "Agriculture",
                "version": 1,
                "fields": [],
                "extraUnknownKey": "should be ignored"
            }
        """.trimIndent()
        val result = parseOrFail(engine, json, "parseServiceJson ignores unknown keys")
        assertEquals("serviceId should match", "srv_test", result.serviceId)
    }
    @Test
    fun `service definition has required fields`() {
        val service = ServiceDefinition(
            serviceId = "srv_required",
            titleUrdu = "Required Service",
            category = "Welfare",
            fields = listOf(
                ServiceField("cnic", "CNIC", "number", required = true),
                ServiceField("income", "Income", "number", required = true),
                ServiceField("optional", "Optional", "text", required = false)
            ),
            version = 1
        )
        assertEquals("serviceId should match", "srv_required", service.serviceId)
        assertTrue("at least one required field should exist", service.fields.any { it.required })
        assertTrue("optional field should not be required", service.fields.none { it.fieldId == "optional" && it.required })
    }
}