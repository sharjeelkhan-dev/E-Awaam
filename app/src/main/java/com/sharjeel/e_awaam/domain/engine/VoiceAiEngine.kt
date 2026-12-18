package com.sharjeel.e_awaam.domain.engine

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.TextPart
import com.google.firebase.analytics.FirebaseAnalytics
import com.sharjeel.e_awaam.di.FirebaseModule
import com.sharjeel.e_awaam.domain.model.LanguageTag
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

data class AiVoiceCommand(
    val routeId: String? = null,
    val action: String = "NAVIGATE",
    val extractedText: String = "",
    val aiReply: String = ""
)

@Singleton
class VoiceAiEngine @Inject constructor(
    private val generativeModel: GenerativeModel?,
    private val analytics: FirebaseAnalytics?,
    @param:ApplicationContext private val appContext: Context
) : AutoCloseable {

    private val localBrain: EawamVoiceBrain by lazy {
        EawamVoiceBrain(generativeModel, appContext)
    }

    private fun logAiEvent(
        eventName: String,
        lang: LanguageTag? = null,
        extra: Map<String, String> = emptyMap()
    ) {
        try {
            val client = analytics ?: return
            val bundle = Bundle().apply {
                if (lang != null) putString("language", lang.name)
                extra.forEach { (k, v) -> putString(k, v) }
            }
            client.logEvent(eventName, bundle)
        } catch (t: Throwable) {
            Log.d(TAG, "Analytics logEvent skipped: ${t.message}")
        }
    }

    suspend fun transcribeAudioWithGemini(
        pcm16Samples: ShortArray,
        sampleRate: Int = 16000,
        languageTag: String = "ur-PK"
    ): String {
        if (pcm16Samples.isEmpty() || sampleRate <= 0) {
            Log.w(TAG, "transcribeAudioWithGemini: invalid audio buffer (samples=${pcm16Samples.size}, sr=$sampleRate)")
            return ""
        }

        val wavBytes = encodePcm16AsWav(pcm16Samples, sampleRate)
        val expectedLang = when {
            languageTag.startsWith("pa", ignoreCase = true) -> "Punjabi (Shahmukhi/Urdu script)"
            languageTag.startsWith("sd", ignoreCase = true) -> "Sindhi (Arabic script)"
            languageTag.startsWith("ps", ignoreCase = true) -> "Pashto (Arabic script)"
            languageTag.startsWith("sar", ignoreCase = true) -> "Saraiki (Shahmukhi/Urdu script)"
            languageTag.startsWith("en", ignoreCase = true) -> "English"
            else -> "Urdu (or English/Urdu if spoken in English)"
        }

        val prompt = """
            Transcribe the spoken words in this audio accurately in $expectedLang script.
            Return ONLY the transcribed text without extra commentary, markdown, quotes, or labels.
            If there is only silence or background noise with no words, return an empty response.
        """.trimIndent()

        val content = Content(
            role = "user",
            parts = listOf(
                InlineDataPart(wavBytes, "audio/wav"),
                TextPart(prompt)
            )
        )

        return try {
            val rawResult = FirebaseModule.generateContentWithFallback(
                context = appContext,
                primaryModel = generativeModel,
                content = content
            )
            val cleaned = cleanModelOutput(rawResult)
            if (cleaned.isNotEmpty()) {
                logAiEvent("ai_audio_transcribed", extra = mapOf("lang_tag" to languageTag))
            } else {
                Log.w(
                    TAG,
                    "Gemini returned empty transcription (samples=${pcm16Samples.size}, sr=$sampleRate, lang=$languageTag)"
                )
            }
            cleaned
        } catch (t: Throwable) {
            Log.e(TAG, "Gemini audio transcription failed (lang=$languageTag, samples=${pcm16Samples.size})", t)
            ""
        }
    }

    private fun cleanModelOutput(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```")) {
            text = text.removePrefix("```").trimStart()
            val newlineIdx = text.indexOf('\n')
            if (newlineIdx >= 0) {
                val firstLine = text.substring(0, newlineIdx).trim()
                if (firstLine.matches(Regex("[a-zA-Z0-9_-]+"))) {
                    text = text.substring(newlineIdx + 1)
                }
            }
        }
        if (text.endsWith("```")) {
            text = text.removeSuffix("```")
        }
        return text
            .trim()
            .removeSurrounding("\"")
            .removeSurrounding("'")
            .trim()
    }

    private fun encodePcm16AsWav(samples: ShortArray, sampleRate: Int): ByteArray {
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * (bitsPerSample / 8)
        val blockAlign = channels * (bitsPerSample / 8)
        val dataSize = samples.size * 2
        val totalSize = 44 + dataSize

        val out = ByteArrayOutputStream(totalSize)
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }

        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }

        out.write("RIFF".toByteArray(Charsets.US_ASCII))
        writeIntLE(36 + dataSize)
        out.write("WAVE".toByteArray(Charsets.US_ASCII))
        out.write("fmt ".toByteArray(Charsets.US_ASCII))
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(channels)
        writeIntLE(sampleRate)
        writeIntLE(byteRate)
        writeShortLE(blockAlign)
        writeShortLE(bitsPerSample)
        out.write("data".toByteArray(Charsets.US_ASCII))
        writeIntLE(dataSize)

        for (s in samples) {
            val v = s.toInt()
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }
        return out.toByteArray()
    }

    suspend fun generateContent(prompt: String, isOnline: Boolean = true): String {
        if (prompt.isBlank() || !isOnline) return ""
        return try {
            val text = FirebaseModule.generateTextWithFallback(
                context = appContext,
                primaryModel = generativeModel,
                prompt = prompt
            )
            val cleaned = cleanModelOutput(text)
            if (cleaned.isNotEmpty()) {
                logAiEvent("ai_text_generated")
            } else {
                Log.w(TAG, "Firebase AI Logic generateContent returned empty text")
            }
            cleaned
        } catch (t: Throwable) {
            Log.e(TAG, "Firebase AI Logic generateContent exception", t)
            ""
        }
    }

    suspend fun resolveDynamicRoute(
        spokenText: String,
        allowedRoutes: List<Pair<String, String>>,
        isOnline: Boolean = true
    ): String? {
        val cleanQuery = spokenText.trim()
        if (cleanQuery.isBlank() || !isOnline || allowedRoutes.isEmpty()) return null

        val validIds = allowedRoutes.map { it.first }.toSet()
        val routesCatalog = allowedRoutes.joinToString("\n") { (id, desc) ->
            "- $id: $desc"
        }

        val prompt = """
            Map the user's voice command to ONLY ONE route id from the list below.
            If none clearly match, return NONE.
            Return ONLY the exact route id or NONE. No markdown, no explanation.

            Routes:
            $routesCatalog

            User command: "$cleanQuery"
        """.trimIndent()

        val rawReply = generateContent(prompt = prompt, isOnline = true)
        val candidate = rawReply
            .lines()
            .firstOrNull()
            ?.trim()
            ?.removeSurrounding("\"")
            ?.removeSurrounding("'")
            ?.trim()
            .orEmpty()

        return if (candidate in validIds) candidate else null
    }

    suspend fun parseDynamicVoiceCommand(
        spokenText: String,
        allowedRoutes: List<Pair<String, String>>,
        currentRoute: String? = null,
        isOnline: Boolean = true
    ): AiVoiceCommand {
        val cleanQuery = spokenText.trim()
        if (cleanQuery.isBlank() || !isOnline || allowedRoutes.isEmpty()) {
            return AiVoiceCommand(action = "UNKNOWN", extractedText = cleanQuery)
        }

        val validIds = allowedRoutes.map { it.first }.toSet()
        val routesCatalog = allowedRoutes.joinToString("\n") { (id, desc) ->
            "- $id: $desc"
        }

        val prompt = """
            You are an AI voice assistant for an Android public & agriculture app ("E-Awam") used by everyday and non-literate users speaking naturally in Urdu, Punjabi, Saraiki, Sindhi, Pashto, or mixed speech.
            Interpret what the user wants dynamically from their natural phrasing—never rely on rigid scripts.
            Current screen: ${currentRoute ?: "unknown"}

            Available screens:
            $routesCatalog

            Return ONLY a single-line JSON object with keys:
            - "routeId": exact id from Available screens above, or null if not navigating to a specific screen
            - "action": one of "NAVIGATE", "NAVIGATE_AND_PREFILL", "BACK", "UNKNOWN"
            - "extractedText": relevant topic, complaint text, crop/subsidy detail, or question mentioned (or "")
            - "aiReply": short helpful response in the user's language (or "")

            No markdown or extra commentary.
            User said: "$cleanQuery"
        """.trimIndent()

        val raw = generateContent(prompt = prompt, isOnline = true)
        val cleaned = cleanModelOutput(raw)
        val jsonLine = cleaned
            .lines()
            .firstOrNull { it.trim().startsWith("{") }
            ?.trim()
            ?: cleaned.trim()

        return try {
            val obj = JSONObject(jsonLine)
            val rawRoute = obj.optString("routeId", "").trim()
            val safeRoute = if (rawRoute in validIds) rawRoute else null
            val rawAction = obj.optString("action", "NAVIGATE").trim().uppercase()
            val safeAction = when (rawAction) {
                "NAVIGATE", "NAVIGATE_AND_PREFILL", "BACK", "UNKNOWN" -> rawAction
                else -> if (safeRoute != null) "NAVIGATE" else "UNKNOWN"
            }
            val extracted = obj.optString("extractedText", "").trim().ifBlank { cleanQuery }
            val replyText = obj.optString("aiReply", "").trim()

            logAiEvent("ai_dynamic_command_parsed", extra = mapOf("action" to safeAction))
            AiVoiceCommand(
                routeId = safeRoute,
                action = safeAction,
                extractedText = extracted,
                aiReply = replyText
            )
        } catch (_: Throwable) {
            val token = cleaned.lines().firstOrNull()?.trim().orEmpty()
            if (token in validIds) {
                AiVoiceCommand(
                    routeId = token,
                    action = "NAVIGATE",
                    extractedText = cleanQuery
                )
            } else {
                AiVoiceCommand(
                    action = "UNKNOWN",
                    extractedText = cleanQuery,
                    aiReply = cleaned
                )
            }
        }
    }

    suspend fun processQuery(
        rawQuery: String,
        currentLanguage: LanguageTag,
        isOnline: Boolean = true
    ): VoiceBrainResult {
        logAiEvent(
            "voice_query_processed",
            lang = currentLanguage,
            extra = mapOf("online" to isOnline.toString())
        )
        val localResult = localBrain.processQuery(
            rawQuery = rawQuery,
            currentLanguage = currentLanguage,
            isOnline = isOnline
        )
        if (!isOnline || rawQuery.isBlank()) return localResult

        val langName = getLanguageName(currentLanguage)
        val dynamicPrompt = """
            Answer the user's voice request concisely and practically in $langName for Pakistan citizen & farmer services ("E-Awam").
            User request: "${rawQuery.trim()}"
        """.trimIndent()
        val aiText = generateContent(prompt = dynamicPrompt, isOnline = true)
        return if (aiText.isNotBlank()) {
            localResult.copy(
                spokenAnswer = aiText,
                displayDetails = aiText
            )
        } else {
            localResult
        }
    }

    suspend fun analyzeScamMessageWithAi(
        senderNumber: String,
        smsText: String,
        lang: LanguageTag,
        isOnline: Boolean = true
    ): String {
        val languageName = getLanguageName(lang)
        val prompt =
            "Analyze this SMS message for scam/fraud risk in Pakistan. Sender: '$senderNumber', Content: '$smsText'. Provide a concise 2-sentence security assessment and recommended action in $languageName."
        logAiEvent("ai_scam_check_requested", lang = lang)
        return generateContent(prompt, isOnline = isOnline)
    }

    suspend fun draftOfficialComplaintWithAi(
        department: String,
        details: String,
        lang: LanguageTag,
        isOnline: Boolean = true
    ): String {
        val languageName = getLanguageName(lang)
        val prompt =
            "Format a formal official complaint application for Pakistan government department '$department' based on user details: '$details'. Write concisely in $languageName."
        logAiEvent("ai_complaint_draft_requested", lang = lang)
        return generateContent(prompt, isOnline = isOnline)
    }

    suspend fun getAgriAdviceWithAi(
        cropOrTopic: String,
        question: String,
        lang: LanguageTag,
        isOnline: Boolean = true
    ): String {
        val languageName = getLanguageName(lang)
        val prompt =
            "You are an expert agriculture consultant for Pakistan farmers. Provide concise, practical advice for topic '$cropOrTopic' and query '$question' in $languageName."
        logAiEvent("ai_agri_advice_requested", lang = lang)
        return generateContent(prompt, isOnline = isOnline)
    }

    private fun getLanguageName(lang: LanguageTag): String = when (lang) {
        LanguageTag.URDU -> "Urdu"
        LanguageTag.PUNJABI -> "Punjabi"
        LanguageTag.SARAIKI -> "Saraiki"
        LanguageTag.SINDHI -> "Sindhi"
        LanguageTag.PASHTO -> "Pashto"
    }

    override fun close() {
    }

    companion object {
        private const val TAG = "VoiceAiEngine"

        @Volatile
        private var cachedInstance: VoiceAiEngine? = null

        fun warmUpAsync(context: Context) {
            FirebaseModule.ensureFirebaseInitialized(context.applicationContext)
        }

        fun getInstance(context: Context): VoiceAiEngine {
            cachedInstance?.let { return it }
            return synchronized(this) {
                cachedInstance ?: run {
                    val ctx = context.applicationContext
                    FirebaseModule.ensureFirebaseInitialized(ctx)
                    val model = FirebaseModule.createGenerativeModel(ctx)
                    val analyticsClient = FirebaseModule.provideFirebaseAnalytics(ctx)
                    VoiceAiEngine(
                        generativeModel = model,
                        analytics = analyticsClient,
                        appContext = ctx
                    ).also { cachedInstance = it }
                }
            }
        }
    }
}