package com.sharjeel.e_awaam.domain.engine

import android.content.Context
import android.util.Log
import com.google.firebase.ai.GenerativeModel
import com.sharjeel.e_awaam.di.FirebaseModule
import com.sharjeel.e_awaam.domain.model.LanguageTag
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

enum class VoiceActionType {
    NAVIGATE,           // User commanded to open/run a specific feature
    ANSWER_QUESTION,    // User asked a question; answer with TTS + display card
    CHANGE_LANGUAGE,    // User asked to switch application language
    APP_CONTROL,        // System action: go back, go home, scroll, repeat
    SYSTEM_HELP,        // User asked for general assistance / app overview
    NOT_UNDERSTOOD      // Query not matched
}

enum class AppControlCommand {
    NONE,
    GO_BACK,
    GO_HOME,
    CLOSE_OVERLAY,
    REPEAT_LAST,
    SCROLL_DOWN,
    SCROLL_UP
}

enum class VoiceResolutionSource {
    SYSTEM_COMMAND,
    LANGUAGE_SWITCH,
    ONLINE_AI,
    OFFLINE_CATALOG
}

enum class AiFallbackReason {
    NONE,
    OFFLINE,
    NULL_OR_EMPTY_RESPONSE,
    EXCEPTION,
    AI_EXPLICIT_NONE
}

data class VoiceBrainResult(
    val query: String,
    val actionType: VoiceActionType,
    val spokenAnswer: String,
    val displayTitle: String,
    val displayDetails: String,
    val targetRoute: String? = null,
    val actionButtonText: String? = null,
    val autoNavigate: Boolean = true,
    val newLanguage: LanguageTag? = null,
    val controlCommand: AppControlCommand = AppControlCommand.NONE,
    val source: VoiceResolutionSource = VoiceResolutionSource.OFFLINE_CATALOG,
    val fallbackReason: AiFallbackReason = AiFallbackReason.NONE
)

internal data class VoiceFeatureEntry(
    val routeId: String,
    val title: String,
    val description: String,
    val keywords: List<String>,
    val actionButtonText: String = "صفحہ کھولیں ➔",
    val isSystemHelp: Boolean = false
)

@Singleton
class EawamVoiceBrain @Inject constructor(
    private val generativeModel: GenerativeModel?,
    @param:ApplicationContext private val appContext: Context? = null
) {

    fun processLocalQuery(
        rawQuery: String,
        currentLanguage: LanguageTag,
        currentRoute: String = "home"
    ): VoiceBrainResult {
        val query = rawQuery.trim()
        val clean = normalizeText(query)

        if (clean.isBlank()) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.NOT_UNDERSTOOD,
                spokenAnswer = "براہ کرم مائیک کا بٹن دبا کر اپنا سوال یا سروس کا نام بولیں۔",
                displayTitle = "آواز موصول نہیں ہوئی",
                displayDetails = "براہ کرم مائیک کا بٹن دبا کر اپنا سوال یا سروس کا نام بولیں، جیسے 'گندم کا ریٹ' یا 'خدمات رہنما'۔",
                autoNavigate = false,
                source = VoiceResolutionSource.OFFLINE_CATALOG
            )
        }

        // 1. Immediate UI & navigation control commands
        matchSystemControl(rawQuery, clean)?.let { return it }

        // 2. Dynamic language switching
        matchLanguageSwitch(rawQuery, clean)?.let { return it }

        // 3. Offline-first priority for crop_doctor when already in field diagnosis
        val matchedFeature = if (currentRoute == "crop_doctor" && containsAny(clean, "علاج", "پتا", "بیماری", "اسپرے", "diagnosis")) {
            FEATURE_BY_ROUTE["crop_doctor"]
        } else {
            // Specific (longest) phrases match before broad keywords
            FEATURE_SPECS
                .flatMap { spec -> spec.keywords.map { kw -> spec to normalizeText(kw) } }
                .filter { (_, normKw) -> normKw.isNotEmpty() && clean.contains(normKw) }
                .maxByOrNull { (_, normKw) -> normKw.length }
                ?.first
        }

        if (matchedFeature != null) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = if (matchedFeature.isSystemHelp) VoiceActionType.SYSTEM_HELP else VoiceActionType.NAVIGATE,
                spokenAnswer = "${matchedFeature.title} کھولا جا رہا ہے۔",
                displayTitle = matchedFeature.title,
                displayDetails = "• ${matchedFeature.description}",
                targetRoute = matchedFeature.routeId,
                actionButtonText = matchedFeature.actionButtonText,
                autoNavigate = true,
                source = VoiceResolutionSource.OFFLINE_CATALOG
            )
        }

        return VoiceBrainResult(
            query = rawQuery,
            actionType = VoiceActionType.NOT_UNDERSTOOD,
            spokenAnswer = "بات مکمل طور پر واضح نہیں ہوئی۔ براہ کرم دوبارہ بولیں، مثلاً 'منڈی ریٹ'، 'فصل ڈاکٹر' یا 'خدمات رہنما'۔",
            displayTitle = "کمانڈ واضح نہیں ہوئی",
            displayDetails = "سنا گیا متن: \"$rawQuery\"\nکوئی غلط صفحہ نہیں کھولا گیا، براہ کرم دوبارہ بولیں۔",
            targetRoute = null,
            autoNavigate = false,
            source = VoiceResolutionSource.OFFLINE_CATALOG
        )
    }

    suspend fun processQuery(
        rawQuery: String,
        currentLanguage: LanguageTag,
        isOnline: Boolean,
        currentRoute: String = "home",
        recentTurns: List<String> = emptyList()
    ): VoiceBrainResult {
        val localResult = processLocalQuery(rawQuery, currentLanguage, currentRoute)

        if (localResult.actionType == VoiceActionType.APP_CONTROL ||
            localResult.actionType == VoiceActionType.CHANGE_LANGUAGE
        ) {
            return localResult
        }

        if (!isOnline || rawQuery.isBlank()) {
            return localResult.copy(fallbackReason = AiFallbackReason.OFFLINE)
        }

        val aiAttempt = askFirebaseAi(
            query = rawQuery.trim(),
            language = currentLanguage,
            currentRoute = currentRoute,
            recentTurns = recentTurns
        )

        if (aiAttempt.rawText.isNullOrBlank()) {
            Log.w("EawamVoiceBrain", "AI fallback -> ${aiAttempt.reason} for query='$rawQuery'")
            return localResult.copy(fallbackReason = aiAttempt.reason)
        }

        val parsed = parseStructuredAiReply(aiAttempt.rawText)
        if (parsed.answer.isBlank()) {
            return localResult.copy(fallbackReason = AiFallbackReason.NULL_OR_EMPTY_RESPONSE)
        }

        // Respect explicit AI NONE: do not let local keywords overwrite it
        val resolvedRoute = if (parsed.explicitNone) null else parsed.route
        val shouldNavigate = resolvedRoute != null
        val matchedEntry = FEATURE_BY_ROUTE[resolvedRoute]

        val result = VoiceBrainResult(
            query = rawQuery,
            actionType = if (shouldNavigate) VoiceActionType.NAVIGATE else VoiceActionType.ANSWER_QUESTION,
            spokenAnswer = parsed.answer,
            displayTitle = if (shouldNavigate) {
                matchedEntry?.title ?: "ای-عوام AI"
            } else {
                "ای-عوام AI معاون"
            },
            displayDetails = parsed.answer,
            targetRoute = resolvedRoute,
            actionButtonText = if (shouldNavigate) "صفحہ کھولیں ➔" else null,
            autoNavigate = shouldNavigate,
            source = VoiceResolutionSource.ONLINE_AI,
            fallbackReason = if (parsed.explicitNone) AiFallbackReason.AI_EXPLICIT_NONE else AiFallbackReason.NONE
        )

        Log.d(
            "EawamVoiceBrain",
            "trace query='$rawQuery' from=$currentRoute src=${result.source} " +
                    "reason=${result.fallbackReason} route=${result.targetRoute}"
        )
        return result
    }

    private data class AiAttempt(val rawText: String?, val reason: AiFallbackReason)

    private suspend fun askFirebaseAi(
        query: String,
        language: LanguageTag,
        currentRoute: String,
        recentTurns: List<String>
    ): AiAttempt {
        val languageName = when (language) {
            LanguageTag.URDU -> "Urdu"
            LanguageTag.PUNJABI -> "Punjabi"
            LanguageTag.SARAIKI -> "Saraiki"
            LanguageTag.SINDHI -> "Sindhi"
            LanguageTag.PASHTO -> "Pashto"
        }

        val catalogText = FEATURE_SPECS.joinToString("\n") { spec ->
            "- ${spec.routeId}:${spec.description}"
        }
        val historyText = recentTurns.takeLast(4).joinToString(" | ").ifBlank { "none" }

        val prompt = """
            You are E-Awam AI voice assistant for citizens and farmers in Pakistan.
            Analyze the user's spoken voice command dynamically across all 54 available app features.
            Current route: $currentRoute
            Recent turns: $historyText
            Language tag: $languageName (fallback: ur-PK)

            STRICT NAVIGATION RULE:
            - ONLY set route to an exact route id from the list below if navigation is clearly needed.
            - If no screen fits or it is general conversation, set route to "NONE".

            Available screens (54 features):
            $catalogText

            Return ONLY valid JSON (no markdown, no asterisks):
            {"route":"<exact route id or NONE>","answer":"<1 to 2 short spoken-friendly sentences in $languageName>"}

            User query: "$query"
        """.trimIndent()

        return try {
            val ctx = appContext
            val raw = if (ctx != null) {
                FirebaseModule.generateTextWithFallback(
                    context = ctx,
                    primaryModel = generativeModel,
                    prompt = prompt
                )
            } else {
                FirebaseModule.generateTextWithFallback(
                    primaryModel = generativeModel,
                    prompt = prompt
                )
            }
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) {
                AiAttempt(null, AiFallbackReason.NULL_OR_EMPTY_RESPONSE)
            } else {
                AiAttempt(trimmed, AiFallbackReason.NONE)
            }
        } catch (t: Throwable) {
            Log.w("EawamVoiceBrain", "Firebase AI generateContent failed: ${t.message}")
            AiAttempt(null, AiFallbackReason.EXCEPTION)
        }
    }

    internal data class ParsedAiReply(
        val route: String?,
        val answer: String,
        val explicitNone: Boolean = false
    )

    internal fun parseStructuredAiReply(rawReply: String): ParsedAiReply {
        val cleaned = rawReply
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val jsonStart = cleaned.indexOf('{')
        val jsonEnd = cleaned.lastIndexOf('}')
        if (jsonStart in 0..<jsonEnd) {
            runCatching {
                val obj = JSONObject(cleaned.substring(jsonStart, jsonEnd + 1))
                val rawRoute = normalizeRouteCandidate(obj.optString("route", ""))
                val answer = obj.optString("answer", "")
                    .replace("*", "")
                    .replace("#", "")
                    .trim()
                val isNone = rawRoute.isEmpty() || rawRoute == "none" || rawRoute == "null"
                val validRoute = rawRoute.takeIf { !isNone && it in SUPPORTED_ROUTES }
                return ParsedAiReply(validRoute, answer, explicitNone = isNone)
            }
        }

        val lines = cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }
        var detectedRoute: String? = null
        var explicitNone = false
        val answerParts = mutableListOf<String>()

        for (line in lines) {
            when {
                line.startsWith("ROUTE:", ignoreCase = true) -> {
                    val candidate = normalizeRouteCandidate(line.substringAfter(":"))
                    if (candidate == "none" || candidate == "null") {
                        explicitNone = true
                    } else if (candidate in SUPPORTED_ROUTES) {
                        detectedRoute = candidate
                    }
                }
                line.startsWith("ANSWER:", ignoreCase = true) -> {
                    val body = line.substringAfter(":").trim()
                    if (body.isNotEmpty()) answerParts.add(body)
                }
                else -> answerParts.add(line)
            }
        }

        val finalAnswer = answerParts.joinToString(" ")
            .replace("*", "")
            .replace("#", "")
            .trim()
        return ParsedAiReply(detectedRoute, finalAnswer, explicitNone = explicitNone)
    }

    private fun normalizeRouteCandidate(raw: String): String =
        raw.trim().trim('`', '"', '\'', ' ', '.', ',').lowercase(Locale.ROOT)

    private fun matchSystemControl(rawQuery: String, clean: String): VoiceBrainResult? =
        when {
            containsAny(clean, "واپس", "پیچھے", "بیک", "go back", "back") ->
                VoiceBrainResult(rawQuery, VoiceActionType.APP_CONTROL, "واپس جا رہے ہیں۔", "واپس", "پچھلے صفحے پر واپس جا رہے ہیں۔", controlCommand = AppControlCommand.GO_BACK, autoNavigate = false, source = VoiceResolutionSource.SYSTEM_COMMAND)
            containsAny(clean, "ہوم", "مین مینو", "گھر", "مرکزی", "home", "go home") ->
                VoiceBrainResult(rawQuery, VoiceActionType.APP_CONTROL, "ہوم اسکرین پر جا رہے ہیں۔", "ہوم اسکرین", "مرکزی صفحے پر واپس جا رہے ہیں۔", targetRoute = "home", autoNavigate = true, controlCommand = AppControlCommand.GO_HOME, source = VoiceResolutionSource.SYSTEM_COMMAND)
            containsAny(clean, "بند کرو", "اوورلے بند", "خاموش", "close", "dismiss", "stop") ->
                VoiceBrainResult(rawQuery, VoiceActionType.APP_CONTROL, "بند کر دیا گیا ہے۔", "بند کریں", "صوتی ونڈو بند کی جا رہی ہے۔", controlCommand = AppControlCommand.CLOSE_OVERLAY, autoNavigate = false, source = VoiceResolutionSource.SYSTEM_COMMAND)
            containsAny(clean, "دوبارہ سنو", "پھر سناؤ", "دوبارہ پڑھو", "repeat", "say again") ->
                VoiceBrainResult(rawQuery, VoiceActionType.APP_CONTROL, "جواب دوبارہ سنایا جا رہا ہے۔", "دوبارہ سنیں", "پچھلا صوتی جواب دوبارہ سنایا جا رہا ہے۔", controlCommand = AppControlCommand.REPEAT_LAST, autoNavigate = false, source = VoiceResolutionSource.SYSTEM_COMMAND)
            else -> null
        }

    private fun matchLanguageSwitch(rawQuery: String, clean: String): VoiceBrainResult? =
        when {
            containsAny(clean, "اردو", "urdu") ->
                VoiceBrainResult(rawQuery, VoiceActionType.CHANGE_LANGUAGE, "زبان اردو میں تبدیل کر دی گئی ہے۔", "زبان تبدیل: اردو", "ایپ اب اردو زبان میں معلومات اور صوتی رہنمائی فراہم کرے گی۔", newLanguage = LanguageTag.URDU, autoNavigate = false, source = VoiceResolutionSource.LANGUAGE_SWITCH)
            containsAny(clean, "پنجابی", "punjabi") ->
                VoiceBrainResult(rawQuery, VoiceActionType.CHANGE_LANGUAGE, "زبان پنجابی وچ بدل دتی گئی اے۔", "زبان تبدیل: پنجابی", "ایپ ہن پنجابی زبان وچ صوتی رہنمائی دیوے گی۔", newLanguage = LanguageTag.PUNJABI, autoNavigate = false, source = VoiceResolutionSource.LANGUAGE_SWITCH)
            containsAny(clean, "پشتو", "pashto") ->
                VoiceBrainResult(rawQuery, VoiceActionType.CHANGE_LANGUAGE, "ژبه پښتو ته بدله شوه.", "ژبه بدله: پښتو", "ایپ اوس په پښتو ژبه کې غږیز لارښود وړاندې کوي.", newLanguage = LanguageTag.PASHTO, autoNavigate = false, source = VoiceResolutionSource.LANGUAGE_SWITCH)
            containsAny(clean, "سندھی", "sindhi") ->
                VoiceBrainResult(rawQuery, VoiceActionType.CHANGE_LANGUAGE, "ٻولي سنڌي ۾ تبديل ڪئي وئي آهي.", "ٻولي تبديل: سنڌي", "ايپ هاڻي سنڌي ٻوليءَ ۾ معلومات ۽ صوتي رهنمائي ڏيندي.", newLanguage = LanguageTag.SINDHI, autoNavigate = false, source = VoiceResolutionSource.LANGUAGE_SWITCH)
            containsAny(clean, "سرائیکی", "saraiki") ->
                VoiceBrainResult(rawQuery, VoiceActionType.CHANGE_LANGUAGE, "زبان سرائیکی وچ تبدیل کر ڈتی گئی اے۔", "زبان تبدیل: سرائیکی", "ایپ ہن سرائیکی زبان وچ معلومات تے صوتی رہنمائی ڈیسی.", newLanguage = LanguageTag.SARAIKI, autoNavigate = false, source = VoiceResolutionSource.LANGUAGE_SWITCH)
            else -> null
        }

    private fun normalizeText(text: String): String =
        text.lowercase(Locale.ROOT)
            .replace("\u064A", "\u06CC").replace("\u0649", "\u06CC")
            .replace("\u0643", "\u06A9").replace("\u0647", "\u06C1").replace("\u0629", "\u06C1")
            .replace("\u0623", "\u0627").replace("\u0625", "\u0627").replace("\u0622", "\u0627")
            .replace(Regex("[\u064B-\u065F\u0670]"), "")
            .replace(Regex("[؟۔.,،\\-]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { kw -> normalizeText(kw).let { it.isNotEmpty() && text.contains(it) } }

    companion object {
        internal val FEATURE_SPECS: List<VoiceFeatureEntry> = listOf(
            VoiceFeatureEntry("crop_damage", "فصل نقصان رپورٹ", "Crop damage reporting for rain, flood, storm, or hail", listOf("فصل نقصان", "نقصان رپورٹ", "سیلاب", "crop damage", "flood")),
            VoiceFeatureEntry("seed_verify", "بیج تصدیق", "Certified and approved seed verification", listOf("بیج تصدیق", "بیج چیک", "بیج", "seed verify", "seed check")),
            VoiceFeatureEntry("fertilizer_guide", "کھاد رہنما", "Fertilizer dosage per acre, urea, DAP, potash, and timing", listOf("کھاد رہنما", "کھاد گائیڈ", "کھاد کی مقدار", "کھاد", "یوریا", "ڈی اے پی", "fertilizer", "urea", "dap")),
            VoiceFeatureEntry("crop_calendar", "فصل کیلنڈر", "Seasonal calendar for sowing, irrigation, and harvesting", listOf("فصل کیلنڈر", "بجائی", "کیلنڈر", "crop calendar", "calendar")),
            VoiceFeatureEntry("pest_alert", "کیڑا الرٹ", "Pest and insect attack alerts and prevention", listOf("کیڑا الرٹ", "کیڑے", "سونڈی", "ٹڈی", "pest alert", "pest")),
            VoiceFeatureEntry("irrigation_tip", "آبپاشی مشورہ", "Irrigation timing, water turn tips, and water saving", listOf("آبپاشی", "پانی کی باری", "سینچائی", "irrigation")),
            VoiceFeatureEntry("harvest_guide", "کٹائی اور ذخیرہ رہنما", "Harvesting timing, grain moisture, and safe grain storage", listOf("کٹائی", "ذخیرہ", "گودام", "harvest", "storage")),
            VoiceFeatureEntry("mandi_calc", "منڈی حساب کیلکولیٹر", "Calculate crop weight, mandi rates, expenses, and profit", listOf("منڈی حساب", "منافع حساب", "حساب کتاب", "mandi calc", "calculator")),
            VoiceFeatureEntry("soil_tip", "مٹی مشورہ", "Soil testing, fertility, and soil health advice", listOf("مٹی مشورہ", "مٹی ٹیسٹ", "مٹی", "زمین", "soil")),
            VoiceFeatureEntry("kisan_help", "کسان مدد و ہیلپ لائن", "Agriculture helpline numbers and farmer support", listOf("کسان مدد", "کسان ہیلپ", "ہیلپ لائن", "kisan help", "helpline")),
            VoiceFeatureEntry("label_reader", "لیبل ریڈر", "Read product labels, batch codes, and expiry dates", listOf("لیبل ریڈر", "ایکسپائری", "لیبل", "label reader", "expiry")),
            VoiceFeatureEntry("receipt_hash", "رسید ہیش کوڈ", "Digital cryptographic hash proof for receipts", listOf("رسید ہیش", "ہیش کوڈ", "رسید", "receipt hash", "receipt")),
            VoiceFeatureEntry("appeal_guide", "اپیل رہنما", "How to appeal rejected applications or decisions", listOf("اپیل رہنما", "اپیل", "appeal guide", "appeal")),
            VoiceFeatureEntry("submission_tracker", "درخواست ٹریکر", "Track status of submitted applications", listOf("اسٹیٹس ٹریکر", "درخواست ٹریکر", "اسٹیٹس", "ٹریک", "tracker", "status")),
            VoiceFeatureEntry("voice_help", "صوتی مدد و رہنمائی", "Voice assistant guide and usage help", listOf("صوتی مدد", "کیسے چلاؤں", "رہنمائی", "مدد", "voice help", "help"), actionButtonText = "صوتی مدد دیکھیں ➔", isSystemHelp = true),
            VoiceFeatureEntry("weather_advisory", "زرعی موسمی ایڈوائزری", "Weather forecast, rain probability, temperature, and advisory", listOf("موسم رہنما", "موسم", "بارش", "درجہ حرارت", "آندھی", "weather", "rain", "mausam")),
            VoiceFeatureEntry("mandi_prices", "غلہ منڈی یومیہ ریٹس", "Daily crop and commodity market rates", listOf("منڈی", "گندم", "کپاس", "چاول", "دھان", "مکئی", "سرشوں", "نرخ", "ریٹ", "قیمت", "mandi", "rate", "price")),
            VoiceFeatureEntry("crop_doctor", "فصل کا ڈاکٹر", "Crop leaf disease diagnosis and treatment", listOf("فصل ڈاکٹر", "ڈاکٹر", "بیماری", "پتا", "پتے", "کھاد جانچ", "doctor", "crop", "disease")),
            VoiceFeatureEntry("agri_subsidies", "زرعی سبسڈی و QR واؤچر", "Kisan card, agricultural subsidies, and QR vouchers", listOf("سبسڈی", "کسان کارڈ", "واؤچر", "ٹیوب ویل", "subsidy", "voucher", "kisan card")),
            VoiceFeatureEntry("offline_complaints", "آف لائن شکایات و ٹریکر", "File and track citizen complaints offline", listOf("شکایت", "مسئلہ", "بجلی", "پٹواری", "رشوت", "اوور بلنگ", "complaint", "shikayat")),
            VoiceFeatureEntry("evidence_engine", "ثبوت انجن", "Record GPS-watermarked photo, video, or audio evidence", listOf("ثبوت", "تصویر", "کیمرہ", "evidence", "proof", "saboot")),
            VoiceFeatureEntry("entitlement_finder", "حقوق و سرکاری اسکیمیں", "Eligibility finder for BISP, Benazir Kafaalat, and schemes", listOf("بینظیر", "10500", "کفالت", "احساس", "حقوق", "اسکیم", "bisp", "ehsaas")),
            VoiceFeatureEntry("service_registry", "خدمات رہنما", "Service guides, forms, and required documents checklist", listOf("خدمات رہنما", "خدمت رہنما", "سروس گائیڈ", "service registry")),
            VoiceFeatureEntry("biometric_vault", "بائیو میٹرک والٹ", "Biometric encrypted vault for CNIC and documents", listOf("والٹ", "کاغذات", "دستاویز", "شناختی کارڈ", "vault", "cnic")),
            VoiceFeatureEntry("scam_shield", "اسکیم شیلڈ", "Fraud and scam SMS, fake lottery, and 8171 checker", listOf("اسکیم", "فراڈ", "دھوکہ", "جعلی", "8171", "شیلڈ", "scam", "fake")),
            VoiceFeatureEntry("settings_privacy", "ترتیبات و پرائیویسی", "App settings, privacy controls, and data preferences", listOf("ترتیبات", "سیٹنگز", "رازداری", "پرائیویسی", "settings", "privacy")),
            VoiceFeatureEntry("home", "ہوم اسکرین", "Main home screen of E-Awam", listOf("ہوم اسکرین", "مرکزی صفحہ", "home screen")),
            VoiceFeatureEntry("feature_28", "شناختی کارڈ والٹ", "Dedicated CNIC card view and details", listOf("شناختی کارڈ والٹ", "میرا کارڈ", "cnic card")),
            VoiceFeatureEntry("feature_29", "یاد دہانی اور الرٹس", "Voice reminders and alerts for bills, water, and renewals", listOf("یاد دہانی", "الارم", "reminder", "alarm")),
            VoiceFeatureEntry("feature_30", "آخری تاریخیں", "Important deadlines for applications and bills", listOf("آخری تاریخ", "ڈیڈ لائن", "deadline")),
            VoiceFeatureEntry("feature_31", "زبان پیک", "Download and manage Urdu, Punjabi, Sindhi, Pashto, Saraiki language packs", listOf("زبان پیک", "زبانیں", "language pack")),
            VoiceFeatureEntry("feature_32", "اسسٹڈ موڈ", "Assisted mode for trusted family/helper guidance", listOf("اسسٹڈ موڈ", "مددگار موڈ", "assisted mode")),
            VoiceFeatureEntry("feature_33", "پرائیویٹ اسپیس", "Private space profile on shared devices", listOf("پرائیویٹ اسپیس", "نجی جگہ", "private space")),
            VoiceFeatureEntry("feature_34", "سبسڈی واؤچر والیٹ", "Wallet of active and redeemed subsidy vouchers", listOf("سبسڈی واؤچر", "واؤچر والیٹ", "subsidy voucher")),
            VoiceFeatureEntry("feature_35", "بجلی بل شکایت", "Electricity overbilling and outage complaint workflow", listOf("بجلی بل", "اوور بلنگ شکایت", "electricity bill")),
            VoiceFeatureEntry("feature_36", "پٹواری و زمین ریکارڈ", "Land record and patwari service guidance", listOf("پٹواری", "زمین ریکارڈ", "فرد", "land record")),
            VoiceFeatureEntry("feature_37", "نادرا و ب فارم گائیڈ", "NADRA CNIC, B-Form, and family registration guide", listOf("ب فارم", "نادرا", "b form", "nadra")),
            VoiceFeatureEntry("feature_38", "ڈومیسائل سرٹیفکیٹ گائیڈ", "Domicile application process and requirements", listOf("ڈومیسائل", "domicile")),
            VoiceFeatureEntry("feature_39", "برتھ سرٹیفکیٹ گائیڈ", "Birth certificate registration steps and documents", listOf("برتھ سرٹیفکیٹ", "پیدائش سرٹیفکیٹ", "birth certificate")),
            VoiceFeatureEntry("feature_40", "صحت کارڈ معلومات", "Health card coverage and hospital eligibility", listOf("صحت کارڈ", "health card")),
            VoiceFeatureEntry("feature_41", "تعلیمی وظائف", "Student scholarships and educational stipends", listOf("تعلیمی وظائف", "وظیفہ", "scholarship")),
            VoiceFeatureEntry("feature_42", "ٹریکٹر و زرعی مشینری", "Tractor and farm machinery schemes and guidance", listOf("ٹریکٹر", "مشینری", "tractor")),
            VoiceFeatureEntry("feature_43", "سولر ٹیوب ویل اسکیم", "Solar tubewell scheme and irrigation power", listOf("سولر ٹیوب ویل", "سولر", "solar tubewell")),
            VoiceFeatureEntry("feature_44", "اسپرے مشورہ", "Crop spraying timing, wind conditions, and safety", listOf("اسپرے مشورہ", "اسپرے", "spray")),
            VoiceFeatureEntry("feature_45", "بیچ و کھاد اصلیت چیک", "Verify batch numbers of fertilizer and seed bags", listOf("بیچ جانچ", "بیچ نمبر", "batch check")),
            VoiceFeatureEntry("feature_46", "محتسب و اینٹی کرپشن", "Ombudsman and anti-corruption complaint channels", listOf("محتسب", "اینٹی کرپشن", "ombudsman")),
            VoiceFeatureEntry("feature_47", "ایمرجنسی ہیلپ لائنز", "Emergency helplines for police, rescue, and citizen aid", listOf("ایمرجنسی", "ریسکیو", "emergency")),
            VoiceFeatureEntry("feature_48", "آف لائن ڈیٹا سنک", "Sync offline recorded complaints and evidence when online", listOf("آف لائن سنک", "ڈیٹا سنک", "offline sync")),
            VoiceFeatureEntry("feature_49", "QR کوڈ اسکینر", "Scan official QR vouchers, receipts, and verifications", listOf("کیو آر اسکین", "qr سکین", "qr scanner")),
            VoiceFeatureEntry("feature_50", "صوتی جواب کی آواز (TTS)", "Text-to-speech voice speed and voice settings", listOf("آواز سیٹنگ", "بولنے کی رفتار", "tts settings")),
            VoiceFeatureEntry("feature_51", "بیک اپ اور ری اسٹور", "Backup and restore encrypted local app data", listOf("بیک اپ", "ری اسٹور", "backup")),
            VoiceFeatureEntry("feature_52", "قانونی و صارف حقوق", "Consumer rights and legal aid guidance", listOf("قانونی مدد", "صارف حقوق", "legal aid")),
            VoiceFeatureEntry("feature_53", "تازہ سرکاری اعلانات", "Official government notices, schemes, and circulars", listOf("سرکاری اعلانات", "اعلانات", "notices")),
            VoiceFeatureEntry("feature_54", "ایپ کے بارے میں", "About E-Awam, version info, and support", listOf("ایپ کے بارے میں", "ورژن", "about app"))
        )

        private val FEATURE_BY_ROUTE: Map<String, VoiceFeatureEntry> =
            FEATURE_SPECS.associateBy { it.routeId }

        private val SUPPORTED_ROUTES: Set<String> = FEATURE_BY_ROUTE.keys
    }
}