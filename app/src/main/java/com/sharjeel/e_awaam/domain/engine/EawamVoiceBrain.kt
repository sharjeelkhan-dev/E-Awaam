package com.sharjeel.e_awaam.domain.engine

import android.content.Context
import android.util.Log
import com.google.firebase.ai.GenerativeModel
import com.sharjeel.e_awaam.di.FirebaseModule
import com.sharjeel.e_awaam.domain.model.LanguageTag
import dagger.hilt.android.qualifiers.ApplicationContext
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
    val controlCommand: AppControlCommand = AppControlCommand.NONE
)

private data class VoiceFeatureEntry(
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

    fun processLocalQuery(rawQuery: String, currentLanguage: LanguageTag): VoiceBrainResult {
        val query = rawQuery.trim()
        val clean = normalizeText(query)

        if (clean.isBlank()) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.NOT_UNDERSTOOD,
                spokenAnswer = "براہ کرم مائیک کا بٹن دبا کر اپنا سوال یا سروس کا نام بولیں۔",
                displayTitle = "آواز موصول نہیں ہوئی",
                displayDetails = "براہ کرم مائیک کا بٹن دبا کر اپنا سوال یا سروس کا نام بولیں، جیسے 'گندم کا ریٹ' یا 'خدمات رہنما'۔",
                autoNavigate = false
            )
        }

        // ========================================================
        // 1. APP & NAVIGATION CONTROL COMMANDS
        // ========================================================
        if (containsAny(clean, "واپس", "پیچھے", "بیک", "go back", "back")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.APP_CONTROL,
                spokenAnswer = "واپس جا رہے ہیں۔",
                displayTitle = "واپس",
                displayDetails = "پچھلے صفحے پر واپس جا رہے ہیں۔",
                controlCommand = AppControlCommand.GO_BACK,
                autoNavigate = false
            )
        }

        if (containsAny(clean, "ہوم", "مین مینو", "گھر", "مرکزی", "home", "go home")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.APP_CONTROL,
                spokenAnswer = "ہوم اسکرین پر جا رہے ہیں۔",
                displayTitle = "ہوم اسکرین",
                displayDetails = "مرکزی صفحے پر واپس جا رہے ہیں۔",
                targetRoute = "home",
                autoNavigate = true,
                controlCommand = AppControlCommand.GO_HOME
            )
        }

        if (containsAny(clean, "بند کرو", "اوورلے بند", "خاموش", "close", "dismiss", "stop")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.APP_CONTROL,
                spokenAnswer = "بند کر دیا گیا ہے۔",
                displayTitle = "بند کریں",
                displayDetails = "صوتی ونڈو بند کی جا رہی ہے۔",
                controlCommand = AppControlCommand.CLOSE_OVERLAY,
                autoNavigate = false
            )
        }

        if (containsAny(clean, "دوبارہ سنو", "پھر سناؤ", "دوبارہ پڑھو", "repeat", "say again")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.APP_CONTROL,
                spokenAnswer = "جواب دوبارہ سنایا جا رہا ہے۔",
                displayTitle = "دوبارہ سنیں",
                displayDetails = "پچھلا صوتی جواب دوبارہ سنایا جا رہا ہے۔",
                controlCommand = AppControlCommand.REPEAT_LAST,
                autoNavigate = false
            )
        }

        // ========================================================
        // 2. DYNAMIC LANGUAGE SWITCHING
        // ========================================================
        if (containsAny(clean, "اردو", "urdu")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.CHANGE_LANGUAGE,
                spokenAnswer = "زبان اردو میں تبدیل کر دی گئی ہے۔",
                displayTitle = "زبان تبدیل: اردو",
                displayDetails = "ایپ اب اردو زبان میں معلومات اور صوتی رہنمائی فراہم کرے گی۔",
                newLanguage = LanguageTag.URDU,
                autoNavigate = false
            )
        }
        if (containsAny(clean, "پنجابی", "punjabi")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.CHANGE_LANGUAGE,
                spokenAnswer = "زبان پنجابی وچ بدل دتی گئی اے۔",
                displayTitle = "زبان تبدیل: پنجابی",
                displayDetails = "ایپ ہن پنجابی زبان وچ صوتی رہنمائی دیوے گی۔",
                newLanguage = LanguageTag.PUNJABI,
                autoNavigate = false
            )
        }
        if (containsAny(clean, "پشتو", "pashto")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.CHANGE_LANGUAGE,
                spokenAnswer = "ژبه پښتو ته بدله شوه.",
                displayTitle = "ژبه بدله: پښتو",
                displayDetails = "ایپ اوس په پښتو ژبه کې غږیز لارښود وړاندې کوي.",
                newLanguage = LanguageTag.PASHTO,
                autoNavigate = false
            )
        }
        if (containsAny(clean, "سندھی", "sindhi")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.CHANGE_LANGUAGE,
                spokenAnswer = "ٻولي سنڌي ۾ تبديل ڪئي وئي آهي.",
                displayTitle = "ٻولي تبديل: سنڌي",
                displayDetails = "ايپ هاڻي سنڌي ٻوليءَ ۾ معلومات ۽ صوتي رهنمائي ڏيندي.",
                newLanguage = LanguageTag.SINDHI,
                autoNavigate = false
            )
        }
        if (containsAny(clean, "سرائیکی", "saraiki")) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = VoiceActionType.CHANGE_LANGUAGE,
                spokenAnswer = "زبان سرائیکی وچ تبدیل کر ڈتی گئی اے۔",
                displayTitle = "زبان تبدیل: سرائیکی",
                displayDetails = "ایپ ہن سرائیکی زبان وچ معلومات تے صوتی رہنمائی ڈیسی۔",
                newLanguage = LanguageTag.SARAIKI,
                autoNavigate = false
            )
        }

        // ========================================================
        // 3. ALL 54 FEATURES OFFLINE SPEECH MATCHER
        // ========================================================
        val matchedFeature = FEATURE_SPECS.firstOrNull { entry ->
            entry.keywords.any { kw ->
                val normKw = normalizeText(kw)
                normKw.isNotEmpty() && clean.contains(normKw)
            }
        }

        if (matchedFeature != null) {
            return VoiceBrainResult(
                query = rawQuery,
                actionType = if (matchedFeature.isSystemHelp) {
                    VoiceActionType.SYSTEM_HELP
                } else {
                    VoiceActionType.NAVIGATE
                },
                spokenAnswer = "${matchedFeature.title} کھولا جا رہا ہے۔",
                displayTitle = matchedFeature.title,
                displayDetails = "• ${matchedFeature.description}",
                targetRoute = matchedFeature.routeId,
                actionButtonText = matchedFeature.actionButtonText,
                autoNavigate = true
            )
        }

        // Unmatched query: Do NOT navigate to a wrong screen!
        return VoiceBrainResult(
            query = rawQuery,
            actionType = VoiceActionType.NOT_UNDERSTOOD,
            spokenAnswer = "بات مکمل طور پر واضح نہیں ہوئی۔ براہ کرم دوبارہ بولیں، مثلاً 'منڈی ریٹ'، 'فصل ڈاکٹر' یا 'خدمات رہنما'۔",
            displayTitle = "کمانڈ واضح نہیں ہوئی",
            displayDetails = "سنا گیا متن: \"$rawQuery\"\nکوئی غلط صفحہ نہیں کھولا گیا، براہ کرم دوبارہ بولیں۔",
            targetRoute = null,
            autoNavigate = false
        )
    }

    /**
     * Primary entry point:
     * - System controls and language changes execute locally immediately.
     * - When online, queries Gemini AI dynamically across all 54 features.
     * - When offline, uses local keyword/intent matching across all 54 features.
     */
    suspend fun processQuery(
        rawQuery: String,
        currentLanguage: LanguageTag,
        isOnline: Boolean
    ): VoiceBrainResult {
        val localResult = processLocalQuery(rawQuery, currentLanguage)

        if (localResult.actionType == VoiceActionType.APP_CONTROL ||
            localResult.actionType == VoiceActionType.CHANGE_LANGUAGE
        ) {
            return localResult
        }

        if (isOnline && rawQuery.isNotBlank()) {
            val aiResponse = askFirebaseAi(rawQuery.trim(), currentLanguage)
            if (aiResponse != null) {
                val parsed = parseStructuredAiReply(aiResponse)
                if (parsed.answer.isNotBlank()) {
                    val resolvedRoute = parsed.route ?: localResult.targetRoute
                    val shouldNavigate = !resolvedRoute.isNullOrBlank()
                    val matchedEntry = FEATURE_BY_ROUTE[resolvedRoute]

                    return VoiceBrainResult(
                        query = rawQuery,
                        actionType = if (shouldNavigate) VoiceActionType.NAVIGATE else VoiceActionType.ANSWER_QUESTION,
                        spokenAnswer = parsed.answer,
                        displayTitle = if (shouldNavigate) {
                            matchedEntry?.title ?: localResult.displayTitle.ifBlank { "ای-عوام AI" }
                        } else {
                            "ای-عوام AI معاون"
                        },
                        displayDetails = parsed.answer,
                        targetRoute = resolvedRoute,
                        actionButtonText = if (shouldNavigate) "صفحہ کھولیں ➔" else null,
                        autoNavigate = shouldNavigate
                    )
                }
            }
        }

        return localResult
    }

    private suspend fun askFirebaseAi(query: String, language: LanguageTag): String? {
        val languageName = when (language) {
            LanguageTag.URDU -> "Urdu"
            LanguageTag.PUNJABI -> "Punjabi"
            LanguageTag.SARAIKI -> "Saraiki"
            LanguageTag.SINDHI -> "Sindhi"
            LanguageTag.PASHTO -> "Pashto"
        }

        val catalogText = FEATURE_SPECS.joinToString("\n") { spec ->
            "- ${spec.routeId}: ${spec.description}"
        }

        val prompt = """
            You are E-Awam AI voice assistant for citizens and farmers in Pakistan.
            Analyze the user's spoken voice command carefully across all 54 available app features.

            STRICT NAVIGATION RULE:
            - ONLY set ROUTE to an exact route id from the list below if the user requests or clearly needs that feature/screen.
            - If no screen fits or it is general conversation, set ROUTE: NONE.

            Available screens (54 features):
            $catalogText

            Respond strictly in this two-line format (no markdown, no asterisks):
            ROUTE: <exact route id from list above or NONE>
            ANSWER: <1 to 2 short spoken-friendly sentences in $languageName responding clearly and politely>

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
            raw.trim().takeIf { it.isNotEmpty() }
        } catch (t: Throwable) {
            Log.w("EawamVoiceBrain", "Firebase AI generateContent failed: ${t.message}")
            null
        }
    }

    internal data class ParsedAiReply(val route: String?, val answer: String)

    internal fun parseStructuredAiReply(rawReply: String): ParsedAiReply {
        val lines = rawReply.lines().map { it.trim() }.filter { it.isNotEmpty() }
        var detectedRoute: String? = null
        val answerParts = mutableListOf<String>()

        for (line in lines) {
            when {
                line.startsWith("ROUTE:", ignoreCase = true) -> {
                    val candidate = line.substringAfter(":").trim().lowercase(Locale.ROOT)
                    if (candidate != "none" && candidate in SUPPORTED_ROUTES) {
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
        return ParsedAiReply(detectedRoute, finalAnswer)
    }

    private fun normalizeText(text: String): String {
        return text
            .lowercase(Locale.ROOT)
            .replace("\u064A", "\u06CC")
            .replace("\u0649", "\u06CC")
            .replace("\u0643", "\u06A9")
            .replace("\u0647", "\u06C1")
            .replace("\u0629", "\u06C1")
            .replace("\u0623", "\u0627")
            .replace("\u0625", "\u0627")
            .replace("\u0622", "\u0627")
            .replace(Regex("[\u064B-\u065F\u0670]"), "")
            .replace("؟", " ")
            .replace("۔", " ")
            .replace(".", " ")
            .replace(",", " ")
            .replace("،", " ")
            .replace("-", " ")
            .trim()
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean {
        return keywords.any { keyword ->
            val target = normalizeText(keyword)
            target.isNotEmpty() && text.contains(target)
        }
    }

    companion object {
        private val FEATURE_SPECS: List<VoiceFeatureEntry> = listOf(
            // 1 - 27: Core & Existing Routes (specific multi-word phrases placed first)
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

            // 28 - 54: Remaining 27 Features (apne NavHost ke exact route strings se match karein)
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