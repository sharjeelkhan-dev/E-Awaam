package com.sharjeel.e_awaam

import com.sharjeel.e_awaam.domain.engine.EawamVoiceBrain
import com.sharjeel.e_awaam.domain.engine.RecognizedIntent
import com.sharjeel.e_awaam.domain.engine.VoiceActionType
import com.sharjeel.e_awaam.domain.engine.VoiceIntentParser
import com.sharjeel.e_awaam.domain.model.LanguageTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceAndCropEngineTest {

    @Test
    fun `voice brain normalizes arabic whisper characters to urdu routes`() {
        val brain = EawamVoiceBrain(null)
        // Simulate Whisper outputting Arabic ك/ي/ة variants instead of Urdu ک/ی/ہ
        val resCrop = brain.processLocalQuery("فصل كا ڈاكٹر کھولیں", LanguageTag.URDU)
        assertEquals("crop_doctor", resCrop.targetRoute)

        val resSubsidy = brain.processLocalQuery("كسان سبسڈي چيك كریں", LanguageTag.URDU)
        assertEquals("agri_subsidies", resSubsidy.targetRoute)

        val resFert = brain.processLocalQuery("كھاد گائيڈ كھولیں", LanguageTag.URDU)
        assertEquals("fertilizer_guide", resFert.targetRoute)
    }

    @Test
    fun `voice brain supports language switching and app controls`() {
        val brain = EawamVoiceBrain(null)
        val langSwitch = brain.processLocalQuery("پنجابی زبان", LanguageTag.URDU)
        assertEquals(VoiceActionType.CHANGE_LANGUAGE, langSwitch.actionType)
        assertEquals(LanguageTag.PUNJABI, langSwitch.newLanguage)

        val back = brain.processLocalQuery("واپس جاؤ", LanguageTag.URDU)
        assertEquals(VoiceActionType.APP_CONTROL, back.actionType)
    }

    @Test
    fun `voice intent parser normalizes arabic variants`() {
        val parser = VoiceIntentParser()
        val parsed = parser.parseIntent("سبسڈي چيك كرو")
        assertEquals(RecognizedIntent.CHECK_SUBSIDY, parsed.intent)
        assertTrue(parsed.confidence > 0.8f)
    }

    @Test
    fun `voice brain parses structured firebase route and answer cleanly`() {
        val brain = EawamVoiceBrain(null)
        val parsedRoute = brain.parseStructuredAiReply(
            """
            ROUTE: crop_doctor
            ANSWER: آپ کی گندم کے پتے پیلے ہو رہے ہیں، فصل ڈاکٹر اسکرین کھولی جا رہی ہے۔
            """.trimIndent()
        )
        assertEquals("crop_doctor", parsedRoute.route)
        assertTrue(parsedRoute.answer.contains("فصل ڈاکٹر"))

        val parsedNone = brain.parseStructuredAiReply(
            """
            ROUTE: NONE
            ANSWER: گندم کی بوائی کا بہترین وقت نومبر کا مہینہ ہے۔
            """.trimIndent()
        )
        assertEquals(null, parsedNone.route)
        assertTrue(parsedNone.answer.contains("نومبر"))
    }
}
