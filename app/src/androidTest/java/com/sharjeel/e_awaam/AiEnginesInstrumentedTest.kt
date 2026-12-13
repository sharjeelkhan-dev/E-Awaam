package com.sharjeel.e_awaam

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sharjeel.e_awaam.di.FirebaseModule
import com.sharjeel.e_awaam.domain.engine.CropDiseaseEngine
import com.sharjeel.e_awaam.domain.engine.EawamVoiceBrain
import com.sharjeel.e_awaam.domain.engine.VoiceActionType
import com.sharjeel.e_awaam.domain.engine.VoiceAiEngine
import com.sharjeel.e_awaam.domain.model.LanguageTag
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AiEnginesInstrumentedTest {

    @Test
    fun testCropDiseaseEngineLoadsAndDiagnoses() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val engine = CropDiseaseEngine(context)
        try {
            val bmp = Bitmap.createBitmap(224, 224, Bitmap.Config.ARGB_8888)
            for (y in 0 until 224) {
                for (x in 0 until 224) {
                    val r = if ((x + y) % 15 < 4) 170 else 45
                    val g = if ((x + y) % 15 < 4) 110 else 150
                    bmp.setPixel(x, y, Color.rgb(r, g, 35))
                }
            }
            val result = engine.diagnose(bmp)
            Log.i("AiEnginesTest", "Crop result: $result")
            assertTrue("Expected LiteRT inference details, got: ${result.details}", result.details.contains("LiteRT"))
            assertFalse(result.diseaseName.isBlank())
        } finally {
            engine.close()
        }
    }

    @Test
    fun testVoiceAiEngineAndBrainSafeWhenFirebaseMissing() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val engine = VoiceAiEngine.getInstance(context)
            val brain = EawamVoiceBrain(FirebaseModule.provideGenerativeModel(context))

            val localRes = brain.processQuery("فصل ڈاکٹر کھولو", LanguageTag.URDU, isOnline = false)
            assertEquals(VoiceActionType.NAVIGATE, localRes.actionType)
            assertEquals("crop_doctor", localRes.targetRoute)

            val engineRes = engine.processQuery("کسان سبسڈی چیک کریں", LanguageTag.URDU, isOnline = false)
            assertEquals("agri_subsidies", engineRes.targetRoute)
            assertTrue("Expected Firebase google-services.json configured", FirebaseModule.isFirebaseConfigured(context))
        }
    }

    @Test
    fun testLiveFirebaseAiLogicEndpoint() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            assertTrue("Firebase should be initialized with app/google-services.json", FirebaseModule.ensureFirebaseInitialized(context))
            val engine = VoiceAiEngine.getInstance(context)
            val reply = engine.generateContent("Reply with just the single word: OK", isOnline = true)
            Log.i("AiEnginesTest", "LIVE FIREBASE REPLY (${FirebaseModule.PRIMARY_GEMINI_MODEL}) -> '$reply'")
        }
    }
}
