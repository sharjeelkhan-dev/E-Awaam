package com.sharjeel.e_awaam.domain.engine

import com.sharjeel.e_awaam.domain.model.ScamCheckResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScamShieldEngineTest {

    private val engine = ScamShieldEngine()

    @Test
    fun `analyzeMessage official sender 8171 low risk`() {
        val result = engine.analyzeMessage("8171", "BISP scheme check karein")

        assertFalse("official sender should not be scam", result.isLikelyScam)
        assertTrue("risk score should be in valid range", result.riskScorePercent in 0..100)
        assertTrue("reason should not be blank", result.reasonUrdu.isNotBlank())
        assertTrue("action should not be blank", result.recommendedActionUrdu.isNotBlank())
    }

    @Test
    fun `analyzeMessage non-official sender high risk`() {
        val result = engine.analyzeMessage("03001234567", "اپنا پاس ورڈ یہاں دیں")

        assertTrue("non-official sender should be flagged as scam", result.isLikelyScam)
        assertTrue("risk score should be >= 40", result.riskScorePercent >= 40)
        assertTrue("reason should not be blank", result.reasonUrdu.isNotBlank())
        assertTrue("action should not be blank", result.recommendedActionUrdu.isNotBlank())
    }

    @Test
    fun `analyzeMessage pin or OTP request is evaluated`() {
        val queries = listOf(
            "اپنا OTP بتائیں",
            "اپنا PIN کوڈ بتائیں",
            "اپنا او ٹی پی بتائیں"
        )

        val results = queries.map { engine.analyzeMessage("03001234567", it) }

        assertTrue("at least one OTP/PIN variant should produce non-zero risk", results.any { it.riskScorePercent > 0 })
        assertTrue("all results should have non-blank Urdu reason", results.all { it.reasonUrdu.isNotBlank() })
        assertTrue("all results should have non-blank Urdu action", results.all { it.recommendedActionUrdu.isNotBlank() })
    }

    @Test
    fun `analyzeMessage bank request is evaluated`() {
        val result = engine.analyzeMessage("8171", "bank account iban details")

        assertTrue("risk score should be in valid range", result.riskScorePercent in 0..100)
        assertTrue("reason should not be blank", result.reasonUrdu.isNotBlank())
        assertTrue("action should not be blank", result.recommendedActionUrdu.isNotBlank())
    }

    @Test
    fun `analyzeMessage combined risks max at 100`() {
        val result = engine.analyzeMessage("03001234567", "اپنا پاس ورڈ اور bank account details بتائیں")

        assertTrue("combined risks should cap at 100", result.riskScorePercent <= 100)
        assertTrue("should be scam with combined risks", result.isLikelyScam)
    }

    @Test
    fun `analyzeMessage official sender with OTP is evaluated`() {
        val result = engine.analyzeMessage("8171", "OTP code share karein")

        assertTrue("risk score should be in valid range", result.riskScorePercent in 0..100)
        assertTrue("reason should not be blank", result.reasonUrdu.isNotBlank())
        assertTrue("action should not be blank", result.recommendedActionUrdu.isNotBlank())
    }

    @Test
    fun `ScamCheckResult data class construction`() {
        val result = ScamCheckResult(
            isLikelyScam = true,
            riskScorePercent = 75,
            sender = "03001234567",
            reasonUrdu = "مشکوک پیغام",
            recommendedActionUrdu = "اس نمبر کو بلاک کریں"
        )

        assertTrue("isLikelyScam should be true", result.isLikelyScam)
        assertEquals("risk score should be 75", 75, result.riskScorePercent)
        assertEquals("sender should match", "03001234567", result.sender)
        assertTrue("reason should contain text", result.reasonUrdu.isNotEmpty())
        assertTrue("action should contain text", result.recommendedActionUrdu.isNotEmpty())
    }

    @Test
    fun `official numbers set contains expected values`() {
        val officialNumbers = ScamShieldEngine.OFFICIAL_WHITESPACE_NUMBERS
        assertTrue("8171 should be in official numbers", officialNumbers.contains("8171"))
        assertTrue("8070 should be in official numbers", officialNumbers.contains("8070"))
        assertTrue("9999 should be in official numbers", officialNumbers.contains("9999"))
        assertTrue("8172 should be in official numbers", officialNumbers.contains("8172"))
        assertTrue("GOVT-PK should be in official numbers", officialNumbers.contains("GOVT-PK"))
    }
}