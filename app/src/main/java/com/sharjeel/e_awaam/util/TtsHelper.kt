package com.sharjeel.e_awaam.util

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.sharjeel.e_awaam.domain.model.LanguageTag
import java.util.Locale

class TtsHelper(
    context: Context,
    private val onInitResult: (Boolean) -> Unit = {}
) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var triedSystemFallback = false
    private var pendingSpeak: Triple<String, LanguageTag, String>? = null

    init {
        val initListener = TextToSpeech.OnInitListener { status -> onInit(status) }
        tts = try {
            TextToSpeech(appContext, initListener, "com.google.android.tts")
        } catch (_: Throwable) {
            triedSystemFallback = true
            try {
                TextToSpeech(appContext, initListener)
            } catch (_: Throwable) {
                null
            }
        }
    }

    private fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            if (!triedSystemFallback) {
                triedSystemFallback = true
                try {
                    val previous = tts
                    tts = null
                    previous?.shutdown()
                    tts = TextToSpeech(appContext) { fallbackStatus ->
                        handleInitComplete(fallbackStatus == TextToSpeech.SUCCESS)
                    }
                    return
                } catch (_: Exception) {
                    handleInitComplete(false)
                    return
                }
            }
            handleInitComplete(false)
            return
        }
        handleInitComplete(true)
    }

    private fun handleInitComplete(success: Boolean) {
        isInitialized = success
        if (isInitialized) {
            try {
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                tts?.setAudioAttributes(audioAttributes)
                tts?.setSpeechRate(0.92f)
            } catch (_: Exception) {}

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) {}

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {}

                override fun onError(utteranceId: String?, errorCode: Int) {}
            })

            pendingSpeak?.let { (text, lang, id) ->
                pendingSpeak = null
                speak(text, lang, id)
            }
        } else {
            pendingSpeak = null
        }
        onInitResult(isInitialized)
    }

    fun speak(
        text: String,
        lang: LanguageTag = LanguageTag.URDU,
        utteranceId: String = "EAWAAM_TTS"
    ) {
        if (text.isBlank()) return

        if (!isInitialized) {
            pendingSpeak = Triple(text, lang, utteranceId)
            return
        }

        val engine = tts ?: return

        when (lang) {
            LanguageTag.PUNJABI -> {
                val paIn = localeOf("pa", "IN")
                val pa = localeOf("pa")
                if (isLocaleSupported(engine, paIn) || isLocaleSupported(engine, pa)) {
                    val paLocale = if (isLocaleSupported(engine, paIn)) paIn else pa
                    engine.language = paLocale
                    applyAgentVoiceProfile(engine, LanguageTag.PUNJABI)
                    val gurmukhiText = toGurmukhiOrNativePunjabi(text)
                    speakChunks(engine, gurmukhiText, utteranceId)
                } else {
                    setUrduOrDefaultLocale(engine)
                    applyAgentVoiceProfile(engine, LanguageTag.PUNJABI)
                    speakChunks(engine, normalizeForPhoneticTts(text), utteranceId)
                }
            }

            LanguageTag.SARAIKI -> {
                setUrduOrDefaultLocale(engine)
                applyAgentVoiceProfile(engine, LanguageTag.SARAIKI)
                val normalizedText = normalizeForPhoneticTts(text)
                speakChunks(engine, normalizedText, utteranceId)
            }

            LanguageTag.URDU -> {
                setUrduOrDefaultLocale(engine)
                applyAgentVoiceProfile(engine, LanguageTag.URDU)
                speakChunks(engine, text, utteranceId)
            }

            LanguageTag.SINDHI -> {
                val sdLocale = localeOf("sd", "PK")
                if (isLocaleSupported(engine, sdLocale)) {
                    engine.language = sdLocale
                    applyAgentVoiceProfile(engine, LanguageTag.SINDHI)
                    speakChunks(engine, sdLocaleText(text), utteranceId)
                } else {
                    setUrduOrDefaultLocale(engine)
                    applyAgentVoiceProfile(engine, LanguageTag.SINDHI)
                    val normalizedText = normalizeForPhoneticTts(text)
                    speakChunks(engine, normalizedText, utteranceId)
                }
            }

            LanguageTag.PASHTO -> {
                val psLocale = localeOf("ps", "PK")
                if (isLocaleSupported(engine, psLocale)) {
                    engine.language = psLocale
                    applyAgentVoiceProfile(engine, LanguageTag.PASHTO)
                    speakChunks(engine, psLocaleText(text), utteranceId)
                } else {
                    setUrduOrDefaultLocale(engine)
                    applyAgentVoiceProfile(engine, LanguageTag.PASHTO)
                    val normalizedText = normalizeForPhoneticTts(text)
                    speakChunks(engine, normalizedText, utteranceId)
                }
            }
        }
    }

    private fun toGurmukhiOrNativePunjabi(text: String): String {
        val trimmed = text.trim()
        return when {
            trimmed.contains("پنجابی چن لئی") || trimmed.contains("تسی پنجابی چن لئی") ->
                "ਤੁਸੀਂ ਪੰਜਾਬੀ ਚੁਣ ਲਈ ਹੈ। ਹੁਣ ਤੁਸੀਂ ਬੋਲ ਕੇ ਗੱਲ ਕਰ ਸਕਦੇ ਹੋ। ਈ ਅਵਾਮ ਵਿੱਚ ਜੀ ਆਇਆਂ ਨੂੰ!"
            trimmed.contains("تہاڈے سامنے") || trimmed.contains("تہاڈے ساوݨے") ->
                "ਤੁਹਾਡੇ ਸਾਹਮਣੇ ਦੋ ਹਿੱਸੇ ਹਨ: ਸ਼ਹਿਰੀ ਅਤੇ ਕਿਸਾਨ। ਬੋਲ ਕੇ ਦੱਸੋ ਤੁਹਾਨੂੰ ਕੀ ਚਾਹੀਦਾ ਹੈ।"
            trimmed == "شہری سہولتاں" -> "ਸ਼ਹਿਰੀ ਸਹੂਲਤਾਂ"
            trimmed == "کسان سہولتاں" -> "ਕਿਸਾਨ ਸਹੂਲਤਾਂ"
            trimmed == "رہنما کھول رہیا واں" || trimmed == "رہنما کھول رہا ہوں" ->
                "ਰਹਿਨੁਮਾ ਖੋਲ੍ਹ ਰਿਹਾ ਹਾਂ"
            else -> shahmukhiToGurmukhi(trimmed)
        }
    }

    private fun shahmukhiToGurmukhi(input: String): String {
        val cleaned = normalizeForPhoneticTts(input)
            .replace("۔", "। ")
            .replace("،", ", ")
            .replace("؟", "? ")

        val wordDictionary = mapOf(
            "میرے" to "ਮੇਰੇ",
            "میرا" to "ਮੇਰਾ",
            "میری" to "ਮੇਰੀ",
            "حق" to "ਹੱਕ",
            "حقوق" to "ਹਕੂਕ",
            "کس" to "ਕਿਸ",
            "لئی" to "ਲਈ",
            "لیے" to "ਲਈ",
            "ویکھنا" to "ਵੇਖਣਾ",
            "دیکھنا" to "ਦੇਖਣਾ",
            "اے" to "ਏ",
            "ہے" to "ਹੈ",
            "ہیں" to "ਹਨ",
            "نیں" to "ਨੇ",
            "ماں" to "ਮਾਂ",
            "والدہ" to "ਵਾਲਦਾ",
            "میں" to "ਮੈਂ",
            "پتر" to "ਪੁੱਤਰ",
            "بیٹا" to "ਬੇਟਾ",
            "وجہاں" to "ਵਜ੍ਹਾ",
            "وجوہات" to "ਵਜੂਹਾਤ",
            "ٹبر" to "ਟੱਬਰ",
            "خاندان" to "ਖਾਨਦਾਨ",
            "دا" to "ਦਾ",
            "دی" to "ਦੀ",
            "دے" to "ਦੇ",
            "کا" to "ਦਾ",
            "کی" to "ਦੀ",
            "کے" to "ਦੇ",
            "بندہ" to "ਬੰਦਾ",
            "فرد" to "ਫਰਦ",
            "اہل" to "ਅਹਿਲ",
            "شاید" to "ਸ਼ਾਇਦ",
            "ممکنہ" to "ਮੁਮਕਿਨਾ",
            "طور" to "ਤੌਰ",
            "تے" to "ਤੇ",
            "پر" to "ਪਰ",
            "رہنما" to "ਰਹਿਨੁਮਾ",
            "کھولو" to "ਖੋਲ੍ਹੋ",
            "کھول" to "ਖੋਲ੍ਹ",
            "رہیا" to "ਰਿਹਾ",
            "رہا" to "ਰਿਹਾ",
            "واں" to "ਵਾਂ",
            "ہوں" to "ਹਾਂ",
            "ایہہ" to "ਇਹ",
            "یہ" to "ਇਹ",
            "رہنمائی" to "ਰਹਿਨੁਮਾਈ",
            "آخری" to "ਆਖਰੀ",
            "حتمی" to "ਹਤਮੀ",
            "فیصلہ" to "ਫੈਸਲਾ",
            "سرکاری" to "ਸਰਕਾਰੀ",
            "ادارہ" to "ਅਦਾਰਾ",
            "کرے" to "ਕਰੇ",
            "گا" to "ਗਾ",
            "بھلائی" to "ਭਲਾਈ",
            "فلاحی" to "ਫਲਾਹੀ",
            "سکیم" to "ਸਕੀਮ",
            "اسکیم" to "ਸਕੀਮ",
            "مثال" to "ਮਿਸਾਲ",
            "صحت" to "ਸਿਹਤ",
            "پڑھائی" to "ਪੜ੍ਹਾਈ",
            "تعلیمی" to "ਤਾਲੀਮੀ",
            "وظیفہ" to "ਵਜ਼ੀਫਾ",
            "بزرگاں" to "ਬਜ਼ੁਰਗਾਂ",
            "بزرگوں" to "ਬਜ਼ੁਰਗਾਂ",
            "لوڑینداں" to "ਲੋੜਵੰਦਾਂ",
            "مستحق" to "ਮੁਸਤਹਿਕ",
            "مالی" to "ਮਾਲੀ",
            "مدد" to "ਮਦਦ",
            "معاونت" to "ਮੁਆਵਨਤ",
            "کارڈ" to "ਕਾਰਡ",
            "نال" to "ਨਾਲ",
            "ساتھ" to "ਨਾਲ",
            "مفت" to "ਮੁਫ਼ਤ",
            "ہسپتال" to "ਹਸਪਤਾਲ",
            "علاج" to "ਇਲਾਜ",
            "طالب" to "ਤਾਲਿਬ",
            "علماں" to "ਇਲਮਾਂ",
            "طلباء" to "ਤੁਲਬਾ",
            "سہ" to "ਸਿਹ",
            "ماہی" to "ਮਾਹੀ",
            "سن" to "ਸੁਣ",
            "بولو" to "ਬੋਲੋ",
            "دسو" to "ਦੱਸੋ",
            "ناں" to "ਨਾਂ",
            "نام" to "ਨਾਮ",
            "گل" to "ਗੱਲ",
            "بات" to "ਗੱਲ",
            "سمجھ" to "ਸਮਝ",
            "نہیں" to "ਨਹੀਂ",
            "آئی" to "ਆਈ",
            "مڑ" to "ਮੁੜ",
            "دوبارہ" to "ਦੁਬਾਰਾ",
            "دسے" to "ਦੱਸੇ",
            "جا" to "ਜਾ",
            "رہے" to "ਰਹੇ",
            "آمدن" to "ਆਮਦਨ",
            "گھر" to "ਘਰ",
            "زمین" to "ਜ਼ਮੀਨ",
            "کسان" to "ਕਿਸਾਨ",
            "شہری" to "ਸ਼ਹਿਰੀ",
            "سہولت" to "ਸਹੂਲਤ",
            "سہولتاں" to "ਸਹੂਲਤਾਂ",
            "شکایت" to "ਸ਼ਿਕਾਇਤ",
            "ثبوت" to "ਸਬੂਤ",
            "سبسڈی" to "ਸਬਸਿਡੀ",
            "فصل" to "ਫ਼ਸਲ",
            "کھاد" to "ਖਾਦ",
            "اور" to "ਅਤੇ",
            "یا" to "ਜਾਂ",
            "ہاں" to "ਹਾਂ",
            "نہ" to "ਨਾ"
        )

        val tokens = cleaned.split(Regex("(?<=\\s)|(?=\\s)|(?<=[,।?!:()])|(?=[,।?!:()])"))
        val out = StringBuilder()

        for (token in tokens) {
            if (token.isBlank()) {
                out.append(token)
                continue
            }
            val dictHit = wordDictionary[token]
            if (dictHit != null) {
                out.append(dictHit)
            } else if (token.any { it in '\u0600'..'\u06FF' }) {
                out.append(transliterateShahmukhiWord(token))
            } else {
                out.append(token)
            }
        }
        return out.toString()
    }

    private fun transliterateShahmukhiWord(word: String): String {
        val w = word
            .replace("بھ", "ਭ")
            .replace("پھ", "ਫ")
            .replace("تھ", "ਥ")
            .replace("ٹھ", "ਠ")
            .replace("جھ", "ਝ")
            .replace("چھ", "ਛ")
            .replace("دھ", "ਧ")
            .replace("ڈھ", "ਢ")
            .replace("کھ", "ਖ")
            .replace("گھ", "ਘ")
            .replace("ڑھ", "ੜ੍ਹ")
            .replace("نھ", "ਨ੍ਹ")
            .replace("مھ", "ਮ੍ਹ")
            .replace("ਲھ", "ਲ੍ਹ")

        val sb = StringBuilder()
        var i = 0
        while (i < w.length) {
            val ch = w[i]
            val isStart = (i == 0)
            val isEnd = (i == w.length - 1)
            val next = if (i + 1 < w.length) w[i + 1] else null

            if (ch in '\u0A00'..'\u0A7F') {
                sb.append(ch)
                i++
                continue
            }

            when (ch) {
                'آ' -> sb.append("ਆ")
                'ا' -> {
                    when {
                        isStart && next == 'و' -> {
                            sb.append("ਓ")
                            i++
                        }
                        isStart && (next == 'ی' || next == 'ے') -> {
                            sb.append("ਏ")
                            i++
                        }
                        isStart -> sb.append("ਅ")
                        else -> sb.append("ਾ")
                    }
                }
                'ب' -> sb.append("ਬ")
                'پ' -> sb.append("ਪ")
                'ت', 'ط' -> sb.append("ਤ")
                'ٹ' -> sb.append("ਟ")
                'ث', 'س', 'ص' -> sb.append("ਸ")
                'ج' -> sb.append("ਜ")
                'چ' -> sb.append("ਚ")
                'ح', 'ہ', 'ھ' -> {
                    if (isEnd && !isStart) sb.append("ਾ") else sb.append("ਹ")
                }
                'خ' -> sb.append("ਖ਼")
                'د' -> sb.append("ਦ")
                'ڈ' -> sb.append("ਡ")
                'ذ', 'ز', 'ض', 'ظ' -> sb.append("ਜ਼")
                'ر' -> sb.append("ਰ")
                'ڑ' -> sb.append("ੜ")
                'ژ' -> sb.append("ਜ਼")
                'ش' -> sb.append("ਸ਼")
                'ع' -> if (isStart) sb.append("ਅ") else sb.append("ਾ")
                'غ' -> sb.append("ਗ਼")
                'ف' -> sb.append("ਫ਼")
                'ق', 'ک' -> sb.append("ਕ")
                'گ' -> sb.append("ਗ")
                'ل' -> sb.append("ਲ")
                'م' -> sb.append("ਮ")
                'ن' -> sb.append("ਨ")
                'ں' -> sb.append("ਂ")
                'و' -> {
                    if (isStart) sb.append("ਵ") else sb.append("ੋ")
                }
                'ی' -> {
                    if (isStart) sb.append("ਯ") else sb.append("ੀ")
                }
                'ے' -> sb.append("ੇ")
                'ئ', 'ؤ', 'ء' -> sb.append("ਇ")
                'ّ' -> {}
                'َ', 'ِ', 'ُ', 'ٰ' -> {}
                else -> sb.append(ch)
            }
            i++
        }
        return sb.toString()
    }

    private fun sdLocaleText(text: String): String {
        return text
    }

    private fun psLocaleText(text: String): String {
        return text
    }

    private fun applyAgentVoiceProfile(engine: TextToSpeech, lang: LanguageTag) {
        try {
            when (lang) {
                LanguageTag.URDU -> {
                    engine.setPitch(1.0f)
                    engine.setSpeechRate(0.92f)
                    engine.voices?.find { voice ->
                        !voice.isNetworkConnectionRequired &&
                                voice.locale.language.equals("ur", ignoreCase = true)
                    }?.let { matchedVoice ->
                        engine.voice = matchedVoice
                    }
                }
                LanguageTag.PUNJABI -> {
                    engine.setPitch(1.08f)
                    engine.setSpeechRate(0.96f)
                    val matchedPunjabiVoice = engine.voices?.find { voice ->
                        !voice.isNetworkConnectionRequired &&
                                voice.locale.language.equals("pa", ignoreCase = true)
                    }
                    if (matchedPunjabiVoice != null) {
                        engine.voice = matchedPunjabiVoice
                    } else if (engine.voice?.locale?.language.equals("ur", ignoreCase = true)) {
                        engine.defaultVoice?.let { engine.voice = it }
                    }
                }
                LanguageTag.SARAIKI -> {
                    engine.setPitch(1.04f)
                    engine.setSpeechRate(0.92f)
                }
                LanguageTag.SINDHI -> {
                    engine.setPitch(0.94f)
                    engine.setSpeechRate(0.88f)
                }
                LanguageTag.PASHTO -> {
                    engine.setPitch(0.92f)
                    engine.setSpeechRate(0.94f)
                }
            }
        } catch (_: Exception) {}
    }

    private fun normalizeForPhoneticTts(text: String): String {
        return text
            .replace("ݙ", "ڈ")
            .replace("ݪ", "ل")
            .replace("ݨ", "ن")
            .replace("ݔ", "ی")
            .replace("ڳ", "گ")
            .replace("ٻ", "ب")
            .replace("ڄ", "ج")
            .replace("ڪ", "ک")
            .replace("ڌ", "د")
            .replace("ٽ", "ٹ")
            .replace("ڦ", "ف")
            .replace("ڀ", "بھ")
            .replace("ٿ", "تھ")
            .replace("ٺ", "ٹھ")
            .replace("ڇ", "چھ")
            .replace("ڍ", "ڈھ")
            .replace("ڏ", "د")
            .replace("ښ", "خ")
            .replace("ږ", "گ")
            .replace("ډ", "ڈ")
            .replace("ۍ", "ی")
            .replace("ې", "ے")
            .replace("څ", "س")
            .replace("ځ", "ز")
            .replace("اُردو", "اردو")
    }

    private fun localeOf(language: String, region: String? = null): Locale {
        return Locale.Builder()
            .setLanguage(language)
            .apply {
                if (!region.isNullOrBlank()) {
                    setRegion(region)
                }
            }
            .build()
    }

    private fun isLocaleSupported(engine: TextToSpeech, locale: Locale): Boolean {
        val status = engine.isLanguageAvailable(locale)
        return status == TextToSpeech.LANG_AVAILABLE ||
                status == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                status == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
    }

    private fun trySetFirstSupported(engine: TextToSpeech, locales: List<Locale>): Boolean {
        for (loc in locales) {
            if (isLocaleSupported(engine, loc)) {
                engine.language = loc
                return true
            }
        }
        return false
    }

    private fun setUrduOrDefaultLocale(engine: TextToSpeech) {
        val urduCandidates = listOf(
            localeOf("ur", "PK"),
            localeOf("ur", "IN"),
            localeOf("ur"),
            localeOf("hi", "IN")
        )
        if (!trySetFirstSupported(engine, urduCandidates)) {
            engine.language = Locale.getDefault()
        }
    }

    private fun splitIntoSpeakableChunks(text: String, maxChunkSize: Int = 180): List<String> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return emptyList()

        val rawParts = cleaned.split("۔", "।", ".", "!", "؟", "?", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val expandedParts = if (rawParts.isEmpty()) {
            cleaned.chunked(maxChunkSize)
        } else {
            rawParts.flatMap { part ->
                if (part.length <= maxChunkSize) listOf(part) else part.chunked(maxChunkSize)
            }
        }

        val result = mutableListOf<String>()
        val builder = StringBuilder()
        for (part in expandedParts) {
            if (builder.isEmpty()) {
                builder.append(part)
            } else if (builder.length + part.length + 2 <= maxChunkSize) {
                builder.append("। ").append(part)
            } else {
                result.add(builder.toString())
                builder.clear()
                builder.append(part)
            }
        }
        if (builder.isNotEmpty()) {
            result.add(builder.toString())
        }
        return result
    }

    private fun speakChunks(engine: TextToSpeech, text: String, utteranceId: String) {
        try {
            val chunks = splitIntoSpeakableChunks(text)
            chunks.forEachIndexed { index, chunk ->
                val queueMode = if (index == 0) {
                    TextToSpeech.QUEUE_FLUSH
                } else {
                    TextToSpeech.QUEUE_ADD
                }
                engine.speak(chunk, queueMode, null, "${utteranceId}_$index")
            }
        } catch (_: Exception) {}
    }

    fun stop() {
        pendingSpeak = null
        try {
            tts?.stop()
        } catch (_: Exception) {}
    }

    fun shutdown() {
        pendingSpeak = null
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isInitialized = false
        } catch (_: Exception) {}
    }
}