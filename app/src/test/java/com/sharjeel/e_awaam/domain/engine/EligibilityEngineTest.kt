package com.sharjeel.e_awaam.domain.engine

import com.sharjeel.e_awaam.domain.model.AgriScheme
import com.sharjeel.e_awaam.domain.model.CitizenProfile
import com.sharjeel.e_awaam.domain.model.SchemeCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EligibilityEngineTest {

    private val engine = EligibilityEngine()

    private fun sampleScheme(
        isFarmerOnly: Boolean = true,
        maxLandAcres: Double = 12.5
    ) = AgriScheme(
        id = "sch_gandum_subsidy",
        titleUrdu = "گندم بیج اور کھاد سبسدی",
        titleEnglish = "Wheat Seed & Fertilizer Subsidy",
        descriptionUrdu = "Seed & fertilizer subsidy for small farmers",
        category = SchemeCategory.AGRICULTURE,
        subsidyAmountPkr = 5000.0,
        isFarmerOnly = isFarmerOnly,
        maxLandAcres = maxLandAcres,
        requiredDocuments = listOf("CNIC", "Land Record"),
        validTill = "2026-12-31",
        rulesJson = "{}"
    )
    @Test
    fun `eligible farmer within land limit and low income`() {
        val profile = CitizenProfile(
            cnicHash = "hash1",
            name = "Farmer Ali",
            district = "Multan",
            isFarmer = true,
            landSizeAcres = 5.0,
            incomeBracket = "Low",
            familyMembersCount = 4
        )
        val result = engine.evaluate(profile, sampleScheme())
        assertTrue("isEligible should be true when farmer, within land limit, and low income", result.isEligible)
        assertTrue("passed should contain farmer status", result.passedConditionsUrdu.any { it.contains("رجسٹرڈ کسان") })
        assertTrue("failed should be empty", result.failedConditionsUrdu.isEmpty())
    }
    @Test
    fun `farmer-only scheme rejects non-farmer`() {
        val profile = CitizenProfile(
            cnicHash = "hash2",
            name = "City User",
            district = "Karachi",
            isFarmer = false,
            landSizeAcres = 2.0,
            incomeBracket = "Middle",
            familyMembersCount = 3
        )
        val result = engine.evaluate(profile, sampleScheme())
        assertFalse("isEligible should be false for non-farmer on farmer-only scheme", result.isEligible)
        assertTrue("failed should not be empty for non-farmer", result.failedConditionsUrdu.isNotEmpty())
    }
    @Test
    fun `land size exceeds limit fails`() {
        val profile = CitizenProfile(
            cnicHash = "hash3",
            name = "Big Farmer",
            district = "Sheikhupura",
            isFarmer = true,
            landSizeAcres = 20.0,
            incomeBracket = "Middle",
            familyMembersCount = 3
        )
        val result = engine.evaluate(profile, sampleScheme())
        assertFalse("isEligible should be false when land exceeds limit", result.isEligible)
        assertTrue("failed should contain land limit message", result.failedConditionsUrdu.any { it.contains("مقررہ حد") })
    }
    @Test
    fun `income bracket Low passes`() {
        val profile = CitizenProfile(
            cnicHash = "hash4",
            name = "Test User",
            district = "Lahore",
            isFarmer = true,
            landSizeAcres = 3.0,
            incomeBracket = "Low",
            familyMembersCount = 2
        )
        val result = engine.evaluate(profile, sampleScheme())
        assertTrue("isEligible should consider Low income as passing", result.isEligible)
        assertTrue("passed should mention income criteria", result.passedConditionsUrdu.any { it.contains("آمدنی کا معیار") })
    }
    @Test
    fun `income bracket Middle passes fallthrough`() {
        val profile = CitizenProfile(
            cnicHash = "hash5",
            name = "Test User",
            district = "Lahore",
            isFarmer = true,
            landSizeAcres = 3.0,
            incomeBracket = "Middle",
            familyMembersCount = 2
        )
        val result = engine.evaluate(profile, sampleScheme())
        assertTrue("isEligible should be true when no failed conditions", result.isEligible)
        assertTrue("failed should be empty", result.failedConditionsUrdu.isEmpty())
    }
    @Test
    fun `high income bracket evaluates consistently`() {
        val profile = CitizenProfile(
            cnicHash = "hash6",
            name = "Rich Farmer",
            district = "Lahore",
            isFarmer = true,
            landSizeAcres = 3.0,
            incomeBracket = "High",
            familyMembersCount = 2
        )
        val result = engine.evaluate(profile, sampleScheme())
        assertTrue(
            "result should be either eligible or have explicit failed conditions",
            result.isEligible || result.failedConditionsUrdu.isNotEmpty()
        )
    }
    @Test
    fun `minimal profile evaluates without crashing`() {
        val profile = CitizenProfile(
            cnicHash = "",
            name = "",
            district = "",
            isFarmer = false,
            landSizeAcres = 0.0,
            incomeBracket = "High",
            familyMembersCount = 0
        )
        val result = engine.evaluate(profile, sampleScheme())
        assertFalse("minimal non-farmer profile should not be eligible for farmer-only scheme", result.isEligible)
        assertTrue("failed should not be empty", result.failedConditionsUrdu.isNotEmpty())
    }
    @Test
    fun `EligibilityResult data class construction`() {
        val result = EligibilityResult(
            isEligible = true,
            schemeTitleUrdu = "Test Scheme",
            passedConditionsUrdu = emptyList(),
            failedConditionsUrdu = emptyList(),
            summaryExplanationUrdu = "Test summary"
        )
        assertEquals(true, result.isEligible)
        assertEquals("Test Scheme", result.schemeTitleUrdu)
        assertEquals(emptyList<String>(), result.passedConditionsUrdu)
        assertEquals(emptyList<String>(), result.failedConditionsUrdu)
        assertEquals("Test summary", result.summaryExplanationUrdu)
    }
}