package com.sharjeel.e_awaam.domain.engine

import com.sharjeel.e_awaam.domain.model.LanguageTag
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import android.util.Log
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EawamVoiceBrainTest {

    private lateinit var brain: EawamVoiceBrain

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.w(any(), any<String>()) } returns 0
        brain = EawamVoiceBrain(generativeModel = null, appContext = null)
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `processLocalQuery blank query returns NOT_UNDERSTOOD`() {
        val result = brain.processLocalQuery("", LanguageTag.URDU)

        assertEquals(VoiceActionType.NOT_UNDERSTOOD, result.actionType)
        assertTrue(result.spokenAnswer.contains("مائیک"))
        assertEquals(VoiceResolutionSource.OFFLINE_CATALOG, result.source)
    }

    @Test
    fun `processLocalQuery system control go back`() {
        val result = brain.processLocalQuery("واپس جاؤ", LanguageTag.URDU)

        assertEquals(VoiceActionType.APP_CONTROL, result.actionType)
        assertEquals(AppControlCommand.GO_BACK, result.controlCommand)
        assertFalse(result.autoNavigate)
    }

    @Test
    fun `processLocalQuery system control go home`() {
        val result = brain.processLocalQuery("ہوم جائیں", LanguageTag.URDU)

        assertEquals(VoiceActionType.APP_CONTROL, result.actionType)
        assertEquals(AppControlCommand.GO_HOME, result.controlCommand)
        assertTrue(result.autoNavigate)
        assertEquals("home", result.targetRoute)
    }

    @Test
    fun `processLocalQuery language switching urdu`() {
        val result = brain.processLocalQuery("اردو زبان", LanguageTag.URDU)

        assertEquals(VoiceActionType.CHANGE_LANGUAGE, result.actionType)
        assertEquals(LanguageTag.URDU, result.newLanguage)
        assertFalse(result.autoNavigate)
    }

    @Test
    fun `processLocalQuery language switching punjabi`() {
        val result = brain.processLocalQuery("پنجابی وچ بدل", LanguageTag.URDU)

        assertEquals(VoiceActionType.CHANGE_LANGUAGE, result.actionType)
        assertEquals(LanguageTag.PUNJABI, result.newLanguage)
    }

    @Test
    fun `processLocalQuery crop doctor route`() {
        val result = brain.processLocalQuery("فصل کا ڈاکٹر کھولیں", LanguageTag.URDU, "crop_doctor")

        assertEquals(VoiceActionType.NAVIGATE, result.actionType)
        assertEquals("crop_doctor", result.targetRoute)
    }

    @Test
    fun `processLocalQuery subsidy route`() {
        val result = brain.processLocalQuery("سبسڈی چیک کریں", LanguageTag.URDU)

        assertEquals(VoiceActionType.NAVIGATE, result.actionType)
        assertEquals("agri_subsidies", result.targetRoute)
        assertTrue(result.spokenAnswer.contains("سبسڈی"))
    }

    @Test
    fun `processLocalQuery mandi prices route`() {
        val result = brain.processLocalQuery("منڈی کے ریٹس بتائیں", LanguageTag.URDU)

        assertEquals(VoiceActionType.NAVIGATE, result.actionType)
        assertEquals("mandi_prices", result.targetRoute)
        assertTrue(result.spokenAnswer.contains("منڈی"))
    }

    @Test
    fun `processLocalQuery scam shield route`() {
        val result = brain.processLocalQuery("8171 جعلی میسج چیک کریں", LanguageTag.URDU)

        assertEquals(VoiceActionType.NAVIGATE, result.actionType)
        assertEquals("scam_shield", result.targetRoute)
        assertTrue(result.spokenAnswer.contains("اسکیم"))
    }

    @Test
    fun `processQuery offline returns local result`() = runTest {
        val result = brain.processQuery("گندم کا ریٹ", LanguageTag.URDU, isOnline = false)

        assertEquals(VoiceActionType.NAVIGATE, result.actionType)
        assertEquals("mandi_prices", result.targetRoute)
        assertEquals(AiFallbackReason.OFFLINE, result.fallbackReason)
    }

    @Test
    fun `processQuery online with null generativeModel falls back to local result`() = runTest {
        val result = brain.processQuery("گندم کا ریٹ", LanguageTag.URDU, isOnline = true)

        assertNotNull(result)
        assertEquals(VoiceActionType.NAVIGATE, result.actionType)
        assertEquals("mandi_prices", result.targetRoute)
    }

    @Test
    fun `parseStructuredAiReply ROUTE and ANSWER fallback format`() {
        val parsed = brain.parseStructuredAiReply(
            """
            ROUTE: crop_doctor
            ANSWER: پتے کے پیلے دھبے
            """.trimIndent()
        )

        assertEquals("crop_doctor", parsed.route)
        assertEquals("پتے کے پیلے دھبے", parsed.answer)
        assertFalse(parsed.explicitNone)
    }

    @Test
    fun `parseStructuredAiReply ROUTE NONE sets explicitNone`() {
        val parsed = brain.parseStructuredAiReply(
            """
            ROUTE: NONE
            ANSWER: کچھ نہیں
            """.trimIndent()
        )

        assertNull(parsed.route)
        assertTrue(parsed.explicitNone)
    }

    @Test
    fun `parseStructuredAiReply malformed JSON`() {
        val parsed = brain.parseStructuredAiReply("this is not json at all")

        assertNull(parsed.route)
        assertTrue(parsed.answer.isNotEmpty())
    }

    @Test
    fun `processLocalQuery matchSystemControl go home`() {
        val result = brain.processLocalQuery("ہوم اسکرین ", LanguageTag.URDU)

        assertEquals(VoiceActionType.APP_CONTROL, result.actionType)
        assertEquals("home", result.targetRoute)
    }

    @Test
    fun `processLocalQuery matchSystemControl close overlay`() {
        val result = brain.processLocalQuery("بند کرو", LanguageTag.URDU)

        assertEquals(VoiceActionType.APP_CONTROL, result.actionType)
        assertEquals(AppControlCommand.CLOSE_OVERLAY, result.controlCommand)
    }

    @Test
    fun `processLocalQuery matchLanguageSwitch urdu`() {
        val result = brain.processLocalQuery("اردو زبان آئیے", LanguageTag.URDU)

        assertEquals(VoiceActionType.CHANGE_LANGUAGE, result.actionType)
        assertEquals(LanguageTag.URDU, result.newLanguage)
    }

    @Test
    fun `processLocalQuery matchLanguageSwitch pashto`() {
        val result = brain.processLocalQuery("پشتو ژبه", LanguageTag.URDU)

        assertEquals(VoiceActionType.CHANGE_LANGUAGE, result.actionType)
        assertEquals(LanguageTag.PASHTO, result.newLanguage)
    }

    @Test
    fun `FEATURE_SPECS contains expected entries`() {
        val specNames = EawamVoiceBrain.FEATURE_SPECS.map { it.routeId }

        assertTrue(specNames.contains("crop_doctor"))
        assertTrue(specNames.contains("agri_subsidies"))
        assertTrue(specNames.contains("mandi_prices"))
        assertTrue(specNames.contains("home"))
    }

    @Test
    fun `VoiceBrainResult data class construction`() {
        val result = VoiceBrainResult(
            query = "گندم کا ریٹ",
            actionType = VoiceActionType.NAVIGATE,
            spokenAnswer = "منڈی کے ریٹس ۴۰۰۰ روپے ہیں",
            displayTitle = "منڈی",
            displayDetails = "آج کے ریٹس",
            targetRoute = "mandi_prices",
            actionButtonText = "صفحہ کھولیں",
            autoNavigate = true,
            newLanguage = LanguageTag.URDU,
            controlCommand = AppControlCommand.NONE,
            source = VoiceResolutionSource.OFFLINE_CATALOG,
            fallbackReason = AiFallbackReason.NONE
        )

        assertEquals("گندم کا ریٹ", result.query)
        assertEquals(VoiceActionType.NAVIGATE, result.actionType)
        assertEquals("mandi_prices", result.targetRoute)
        assertTrue(result.autoNavigate)
        assertEquals(VoiceResolutionSource.OFFLINE_CATALOG, result.source)
        assertEquals(AiFallbackReason.NONE, result.fallbackReason)
    }
}