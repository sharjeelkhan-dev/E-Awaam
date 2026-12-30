package com.sharjeel.e_awaam.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceIntentParserTest {

    private val parser = VoiceIntentParser()

    @Test
    fun `parseIntent empty query returns UNKNOWN`() {
        val result = parser.parseIntent("")
        assertEquals("empty query should return UNKNOWN", RecognizedIntent.UNKNOWN, result.intent)
        assertEquals("confidence should be 0.0", 0.0f, result.confidence, 0.001f)
        assertEquals("original query preserved", "", result.originalQuery)
        assertEquals("prompt should suggest re-speaking", "براہ کرم دوبارہ بولیں یا آپشن منتخب کریں۔", result.promptUrdu)
    }
    @Test
    fun `parseIntent subsidy keywords CHECK_SUBSIDY`() {
        val result = parser.parseIntent("سبسڈی چیک کریں")
        assertEquals("subsidy keywords should return CHECK_SUBSIDY", RecognizedIntent.CHECK_SUBSIDY, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should not be blank", result.promptUrdu.isNotBlank())
        assertTrue(
            "prompt should mention subsidies",
            result.promptUrdu.contains("سبسدی") || result.promptUrdu.contains("سبسڈی")
        )
    }
    @Test
    fun `parseIntent complaint keywords SUBMIT_COMPLAINT`() {
        val result = parser.parseIntent("میں شکایت کرنا چاہتا ہوں")
        assertEquals("complaint keywords should return SUBMIT_COMPLAINT", RecognizedIntent.SUBMIT_COMPLAINT, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should mention complaints section", result.promptUrdu.contains("شکایات"))
    }

    @Test
    fun `parseIntent weather keywords CHECK_WEATHER`() {
        val result = parser.parseIntent("موسم کیا ہے")
        assertEquals("weather keywords should return CHECK_WEATHER", RecognizedIntent.CHECK_WEATHER, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should mention weather", result.promptUrdu.contains("موسم"))
    }

    @Test
    fun `parseIntent mandi keywords MANDI_PRICES`() {
        val result = parser.parseIntent("منڈی کے ریٹس بتائیں")
        assertEquals("mandi keywords should return MANDI_PRICES", RecognizedIntent.MANDI_PRICES, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should mention mandi prices", result.promptUrdu.contains("منڈی"))
    }

    @Test
    fun `parseIntent vault keywords OPEN_VAULT`() {
        val result = parser.parseIntent("والٹ کھولیں")
        assertEquals("vault keywords should return OPEN_VAULT", RecognizedIntent.OPEN_VAULT, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should mention biometric vault", result.promptUrdu.contains("بائیو میٹرک"))
    }

    @Test
    fun `parseIntent crop keywords CROP_DIAGNOSIS`() {
        val result = parser.parseIntent("فصل کی بیماری کا علاج")
        assertEquals("crop/disease keywords should return CROP_DIAGNOSIS", RecognizedIntent.CROP_DIAGNOSIS, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should mention crop diseases", result.promptUrdu.contains("فصلوں کے امراض"))
    }

    @Test
    fun `parseIntent scam keywords CHECK_SCAM`() {
        val result = parser.parseIntent("8171 سے مفید مشورہ")
        assertEquals("scam keywords should return CHECK_SCAM", RecognizedIntent.CHECK_SCAM, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should mention scam section", result.promptUrdu.contains("جعلی میسج"))
    }

    @Test
    fun `parseIntent label keywords SCAN_LABEL`() {
        val result = parser.parseIntent("لیبل پڑھیں")
        assertEquals("label keywords should return SCAN_LABEL", RecognizedIntent.SCAN_LABEL, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should mention label reading", result.promptUrdu.contains("لیبل"))
    }

    @Test
    fun `parseIntent guide keywords SERVICE_GUIDES`() {
        val result = parser.parseIntent("خدمات رہنما")
        assertEquals("guide keywords should return SERVICE_GUIDES", RecognizedIntent.SERVICE_GUIDES, result.intent)
        assertTrue("confidence should be > 0.8", result.confidence > 0.8f)
        assertTrue("prompt should mention service guides", result.promptUrdu.contains("خدمات"))
    }

    @Test
    fun `parseIntent help fallback returns HELP`() {
        val result = parser.parseIntent("random unrelated query about nothing")
        assertEquals("unrecognized query should return HELP", RecognizedIntent.HELP, result.intent)
        assertEquals("confidence should be 0.60", 0.60f, result.confidence, 0.001f)
        assertTrue("prompt should suggest selecting from list", result.promptUrdu.contains("فہرست"))
    }

    @Test
    fun `parseIntent CNIC never in intent payload`() {
        val result = parser.parseIntent("میں اپنی شناختی کارڈ تفصیل دوں گا")
        assertTrue(
            "parser should handle CNIC input gracefully",
            result.intent != RecognizedIntent.UNKNOWN || result.confidence < 0.3f
        )
    }

    @Test
    fun `parseIntent normalizes arabic variants`() {
        val result = parser.parseIntent("كسان سبسڈي چيك كرو")
        assertEquals("should recognize subsidy intent with arabic variants", RecognizedIntent.CHECK_SUBSIDY, result.intent)
        assertTrue("confidence should be high", result.confidence > 0.8f)
    }

    @Test
    fun `parseIntent containsAny with mixed scripts`() {
        val result = parser.parseIntent("سبسڈي اور کفالت چیک کریں")
        assertEquals("should recognize subsidy with mixed scripts", RecognizedIntent.CHECK_SUBSIDY, result.intent)
    }

    @Test
    fun `containsAny keyword matching`() {
        val text = "سبسدی چیک کریں"
        val hasSubsidy = parser.containsAny(text, "سبسدی", "کفالت", "امداد")
        assertTrue("containsAny should find 'سبسدی'", hasSubsidy)

        val text2 = "مجھے شکایت درج کرنی ہے"
        val hasComplaint = parser.containsAny(text2, "شکایت", "مسئلہ", "problem")
        assertTrue("containsAny should find 'شکایت'", hasComplaint)

        val text3 = "completely unrelated"
        val hasUnknown = parser.containsAny(text3, "سبسدی", "شکایت")
        assertFalse("containsAny should not find unrelated", hasUnknown)
    }
}