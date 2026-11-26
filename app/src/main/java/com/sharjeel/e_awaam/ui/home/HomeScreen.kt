package com.sharjeel.e_awaam.ui.home

import android.Manifest
import android.content.pm.PackageManager
import com.sharjeel.e_awaam.util.SpeechHelper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF5F8F5)
private val BannerBg = Color(0xFFE5EFE4)
private val ListeningCardBorder = Color(0xFF8BBDF2)
private val CitizenTitleBlue = Color(0xFF1A65B8)
private val CitizenCardBg = Color(0xFFE3F0FC)
private val CitizenCardBorder = Color(0xFFB8D6F5)
private val KisanTitleGreen = Color(0xFF1E5E24)
private val KisanCardBg = Color(0xFFE6EFE5)
private val KisanCardBorder = Color(0xFFBDD3BB)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF636B64)
private val ScrimColor = Color(0x88000000)

private enum class SubCategoryVoice {
    GUIDES,
    ENTITLEMENTS,
    COMPLAINT,
    EVIDENCE,
    INPUT_CHECK,
    SUBSIDY,
    CROP_DOCTOR,
    DAMAGE
}

private data class VoiceRouteMatch(
    val subCategory: SubCategoryVoice,
    val route: String
)

private fun matchVoiceCommand(spokenText: String): VoiceRouteMatch? {
    val clean = spokenText
        .lowercase(Locale.ROOT)
        .replace("؟", " ")
        .replace("۔", " ")
        .replace(".", " ")
        .replace(",", " ")
        .replace("،", " ")
        .trim()

    if (clean.isBlank()) return null

    if (
        clean.contains("subsidy") ||
        clean.contains("sabside") ||
        clean.contains("سبسڈی") ||
        clean.contains("سبسڊي") ||
        clean.contains("سبسډي") ||
        clean.contains("سہولت") ||
        clean.contains("سہولتاں") ||
        clean.contains("امداد") ||
        clean.contains("کارڈ")
    ) {
        return VoiceRouteMatch(SubCategoryVoice.SUBSIDY, "agri_subsidies")
    }

    if (
        clean.contains("fertilizer") ||
        clean.contains("khad") ||
        clean.contains("input") ||
        clean.contains("کھاد") ||
        clean.contains("ڀاڻ") ||
        clean.contains("سرې") ||
        clean.contains("جانچ")
    ) {
        return VoiceRouteMatch(SubCategoryVoice.INPUT_CHECK, "crop_doctor")
    }

    if (
        clean.contains("crop") ||
        clean.contains("doctor") ||
        clean.contains("fasal") ||
        clean.contains("فصل") ||
        clean.contains("ڈاکٹر") ||
        clean.contains("ڊاڪٽر") ||
        clean.contains("ډاکټر")
    ) {
        return VoiceRouteMatch(SubCategoryVoice.CROP_DOCTOR, "crop_doctor")
    }

    if (
        clean.contains("damage") ||
        clean.contains("nuqsan") ||
        clean.contains("نقصان") ||
        clean.contains("زیان")
    ) {
        return VoiceRouteMatch(SubCategoryVoice.DAMAGE, "evidence_engine")
    }

    if (
        clean.contains("evidence") ||
        clean.contains("saboot") ||
        clean.contains("ثبوت")
    ) {
        return VoiceRouteMatch(SubCategoryVoice.EVIDENCE, "evidence_engine")
    }

    if (
        clean.contains("complaint") ||
        clean.contains("shikayat") ||
        clean.contains("شکایت") ||
        clean.contains("شڪايت")
    ) {
        return VoiceRouteMatch(SubCategoryVoice.COMPLAINT, "offline_complaints")
    }

    if (
        clean.contains("entitlement") ||
        clean.contains("haq") ||
        clean.contains("حقوق") ||
        clean.contains("حق") ||
        clean.contains("حقونه")
    ) {
        return VoiceRouteMatch(SubCategoryVoice.ENTITLEMENTS, "entitlement_finder")
    }

    if (
        clean.contains("guide") ||
        clean.contains("rahnuma") ||
        clean.contains("رہنما") ||
        clean.contains("رهنما") ||
        clean.contains("لارښود") ||
        clean.contains("رہنمائی")
    ) {
        return VoiceRouteMatch(SubCategoryVoice.GUIDES, "service_registry")
    }

    return null
}

private fun speechRecognitionLocale(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU,
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> "ur-PK"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-PK"
}

private fun greetingFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "السلام علیکم"
    LanguageTag.PUNJABI -> "السلام علیکم"
    LanguageTag.SARAIKI -> "السلام علیکم"
    LanguageTag.SINDHI -> "اسلام عليڪم"
    LanguageTag.PASHTO -> "السلام علیکم"
}

private fun eAwaamTitleFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "ای عوام (E-AWAM)"
    LanguageTag.PUNJABI -> "ای عوام (پنجابی)"
    LanguageTag.SARAIKI -> "ای عوام"
    LanguageTag.SINDHI -> "اي عوام"
    LanguageTag.PASHTO -> "ای عوام"
}

private fun bannerTextFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "آپ کے سامنے دو حصے ہیں: شہری اور کسان۔ کسی بٹن کو دبائیں۔"
    LanguageTag.PUNJABI -> "تہاڈے سامنے دو حصے نیں: شہری تے کسان۔ کسے بٹن نوں دباؤ۔"
    LanguageTag.SARAIKI -> "تہاڈے سامنے ڈو حصے ہن: شہری تے کسان۔ کسی بٹن کوں دباؤ۔"
    LanguageTag.SINDHI -> "توهان جي سامهون ٻه حصا آهن: شهري ۽ ڪسان. ڪنهن بٽڻ کي دٻايو."
    LanguageTag.PASHTO -> "ستاسو مخکې دوه برخې دي: ښاریز او بزګر. ووایاست چې څه غواړئ یا کوم تڼی کیکاږئ."
}

private fun citizenTitleFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "شہری"
    LanguageTag.PUNJABI -> "شہری"
    LanguageTag.SARAIKI -> "شہری"
    LanguageTag.SINDHI -> "شهري"
    LanguageTag.PASHTO -> "ښاریز"
}

private fun kisanTitleFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "کسان"
    LanguageTag.PUNJABI -> "کسان"
    LanguageTag.SARAIKI -> "کسان"
    LanguageTag.SINDHI -> "ڪسان"
    LanguageTag.PASHTO -> "بزګر"
}

private fun subCategoryTextFor(item: SubCategoryVoice, lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> when (item) {
        SubCategoryVoice.GUIDES -> "رہنما"
        SubCategoryVoice.ENTITLEMENTS -> "حقوق"
        SubCategoryVoice.COMPLAINT -> "شکایت"
        SubCategoryVoice.EVIDENCE -> "ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "کھاد کی جانچ"
        SubCategoryVoice.SUBSIDY -> "سبسڈی"
        SubCategoryVoice.CROP_DOCTOR -> "فصل ڈاکٹر"
        SubCategoryVoice.DAMAGE -> "نقصان کا ثبوت"
    }

    LanguageTag.PUNJABI -> when (item) {
        SubCategoryVoice.GUIDES -> "رہنما"
        SubCategoryVoice.ENTITLEMENTS -> "حقوق"
        SubCategoryVoice.COMPLAINT -> "شکایت"
        SubCategoryVoice.EVIDENCE -> "ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "کھاد دی جانچ"
        SubCategoryVoice.SUBSIDY -> "سبسڈی"
        SubCategoryVoice.CROP_DOCTOR -> "فصل ڈاکٹر"
        SubCategoryVoice.DAMAGE -> "نقصان دا ثبوت"
    }

    LanguageTag.SARAIKI -> when (item) {
        SubCategoryVoice.GUIDES -> "رہنما"
        SubCategoryVoice.ENTITLEMENTS -> "حقوق"
        SubCategoryVoice.COMPLAINT -> "شکایت"
        SubCategoryVoice.EVIDENCE -> "ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "کھاد دی جانچ"
        SubCategoryVoice.SUBSIDY -> "سبسڈی"
        SubCategoryVoice.CROP_DOCTOR -> "فصل ڈاکٹر"
        SubCategoryVoice.DAMAGE -> "نقصان دا ثبوت"
    }

    LanguageTag.SINDHI -> when (item) {
        SubCategoryVoice.GUIDES -> "رهنما"
        SubCategoryVoice.ENTITLEMENTS -> "حق"
        SubCategoryVoice.COMPLAINT -> "شڪايت"
        SubCategoryVoice.EVIDENCE -> "ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "ڀاڻ جي جانچ"
        SubCategoryVoice.SUBSIDY -> "سبسڊي"
        SubCategoryVoice.CROP_DOCTOR -> "فصل ڊاڪٽر"
        SubCategoryVoice.DAMAGE -> "نقصان جو ثبوت"
    }

    LanguageTag.PASHTO -> when (item) {
        SubCategoryVoice.GUIDES -> "لارښود"
        SubCategoryVoice.ENTITLEMENTS -> "حقونه"
        SubCategoryVoice.COMPLAINT -> "شکایت"
        SubCategoryVoice.EVIDENCE -> "ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "د سرې کتنه"
        SubCategoryVoice.SUBSIDY -> "سبسډي"
        SubCategoryVoice.CROP_DOCTOR -> "د فصل ډاکټر"
        SubCategoryVoice.DAMAGE -> "د زیان ثبوت"
    }
}

private fun offlineFooterFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "آف لائن بھی چلتی ہے"
    LanguageTag.PUNJABI -> "آف لائن وی چلدی اے"
    LanguageTag.SARAIKI -> "آف لائن وی چلدی اے"
    LanguageTag.SINDHI -> "آف لائن به هلي ٿي"
    LanguageTag.PASHTO -> "په آف لاین کې هم کار کوي"
}

private fun micPromptFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "آپ کے سامنے دو حصے ہیں: شہری اور کسان۔ بول کر بتائیں آپ کو کیا چاہیے یا کسی بٹن کو دبائیں۔"
    LanguageTag.PUNJABI -> "تہاڈے سامنے دو حصے نیں: شہری تے کسان۔ بول کے دسو تہانوں کی چاہیدا اے یا کسے بٹن نوں دباؤ۔"
    LanguageTag.SARAIKI -> "تہاڈے سامنے ڈو حصے ہن: شہری تے کسان۔ کسی بٹن کوں دباؤ۔"
    LanguageTag.SINDHI -> "توهان جي سامهون ٻه حصا آهن: شهري ۽ ڪسان. ڳالهائي ٻڌايو توهان کي ڇا گهرجي يا ڪنهن بٽڻ کي دٻايو."
    LanguageTag.PASHTO -> "ستاسو مخکې دوه برخې دي: ښاریز او بزګر. ووایاست چې څه غواړئ یا کوم تڼی کیکاږئ."
}

private fun micListenPromptFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "سن رہا ہوں... بولیں"
    LanguageTag.PUNJABI -> "سن رہیا واں... بولو"
    LanguageTag.SARAIKI -> "سنڑدا پیا ہاں... بولو"
    LanguageTag.SINDHI -> "ٻڌي رهيو آهيان... ڳالهايو"
    LanguageTag.PASHTO -> "اورم... ووایاست"
}

private fun notUnderstoodPromptFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "بات سمجھ نہیں آئی، دوبارہ بولیں"
    LanguageTag.PUNJABI -> "گل سمجھ نہیں آئی، مڑ بولو"
    LanguageTag.SARAIKI -> "گالھ سمجھ کائنی آئی، ول بولو"
    LanguageTag.SINDHI -> "ڳالهه سمجهه ۾ نه آئي، ٻيهر ڳالهايو"
    LanguageTag.PASHTO -> "خبره پوه نه شوم، بیا ووایاست"
}

private fun citizenHeadingAudioFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "شہری خدمات"
    LanguageTag.PUNJABI -> "شہری سہولتاں"
    LanguageTag.SARAIKI -> "شہری سہولتاں"
    LanguageTag.SINDHI -> "شهري سهولتون"
    LanguageTag.PASHTO -> "د ښاریزو خدمتونه"
}

private fun kisanHeadingAudioFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "کسان خدمات"
    LanguageTag.PUNJABI -> "کسان سہولتاں"
    LanguageTag.SARAIKI -> "کسان سہولتاں"
    LanguageTag.SINDHI -> "ڪسان سهولتون"
    LanguageTag.PASHTO -> "د بزګرانو خدمتونه"
}

private fun subCategoryAudioFor(item: SubCategoryVoice, lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> when (item) {
        SubCategoryVoice.GUIDES -> "شہری حصہ: رہنما"
        SubCategoryVoice.ENTITLEMENTS -> "شہری حصہ: حقوق"
        SubCategoryVoice.COMPLAINT -> "شہری حصہ: شکایت"
        SubCategoryVoice.EVIDENCE -> "شہری حصہ: ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "کسان حصہ: کھاد کی جانچ"
        SubCategoryVoice.SUBSIDY -> "کسان حصہ: سبسڈی"
        SubCategoryVoice.CROP_DOCTOR -> "کسان حصہ: فصل ڈاکٹر"
        SubCategoryVoice.DAMAGE -> "کسان حصہ: نقصان کا ثبوت"
    }

    LanguageTag.PUNJABI -> when (item) {
        SubCategoryVoice.GUIDES -> "شہری حصہ: رہنما"
        SubCategoryVoice.ENTITLEMENTS -> "شہری حصہ: حقوق"
        SubCategoryVoice.COMPLAINT -> "شہری حصہ: شکایت"
        SubCategoryVoice.EVIDENCE -> "شہری حصہ: ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "کسان حصہ: کھاد دی جانچ"
        SubCategoryVoice.SUBSIDY -> "کسان حصہ: سبسڈی"
        SubCategoryVoice.CROP_DOCTOR -> "کسان حصہ: فصل ڈاکٹر"
        SubCategoryVoice.DAMAGE -> "کسان حصہ: نقصان دا ثبوت"
    }

    LanguageTag.SARAIKI -> when (item) {
        SubCategoryVoice.GUIDES -> "شہری حصہ: رہنما"
        SubCategoryVoice.ENTITLEMENTS -> "شہری حصہ: حقوق"
        SubCategoryVoice.COMPLAINT -> "شہری حصہ: شکایت"
        SubCategoryVoice.EVIDENCE -> "شہری حصہ: ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "کسان حصہ: کھاد دی جانچ"
        SubCategoryVoice.SUBSIDY -> "کسان حصہ: سبسڈی"
        SubCategoryVoice.CROP_DOCTOR -> "کسان حصہ: فصل ڈاکٹر"
        SubCategoryVoice.DAMAGE -> "کسان حصہ: نقصان دا ثبوت"
    }

    LanguageTag.SINDHI -> when (item) {
        SubCategoryVoice.GUIDES -> "شهري حصو: رهنما"
        SubCategoryVoice.ENTITLEMENTS -> "شهري حصو: حق"
        SubCategoryVoice.COMPLAINT -> "شهري حصو: شڪايت"
        SubCategoryVoice.EVIDENCE -> "شهري حصو: ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "ڪسان حصو: ڀاڻ جي جانچ"
        SubCategoryVoice.SUBSIDY -> "ڪسان حصو: سبسڊي"
        SubCategoryVoice.CROP_DOCTOR -> "ڪسان حصو: فصل ڊاڪٽر"
        SubCategoryVoice.DAMAGE -> "ڪسان حصو: نقصان جو ثبوت"
    }

    LanguageTag.PASHTO -> when (item) {
        SubCategoryVoice.GUIDES -> "ښاریز برخه: لارښود"
        SubCategoryVoice.ENTITLEMENTS -> "ښاریز برخه: حقونه"
        SubCategoryVoice.COMPLAINT -> "ښاریز برخه: شکایت"
        SubCategoryVoice.EVIDENCE -> "ښاریز برخه: ثبوت"
        SubCategoryVoice.INPUT_CHECK -> "بزګر برخه: د سرې کتنه"
        SubCategoryVoice.SUBSIDY -> "بزګر برخه: سبسډي"
        SubCategoryVoice.CROP_DOCTOR -> "بزګر برخه: د فصل ډاکټر"
        SubCategoryVoice.DAMAGE -> "بزګر برخه: د زیان ثبوت"
    }
}

@Composable
fun HomeScreen(
    onNavigateTo: (String) -> Unit,
    onPlayBannerAudio: () -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    autoSpeakOnEnter: Boolean = false,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val coroutineScope = rememberCoroutineScope()
    val voicePrompt = remember(selectedLanguage) { micPromptFor(selectedLanguage) }
    var isNavigating by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var showVoiceSheetOverlay by remember { mutableStateOf(false) }
    var heardSpokenText by remember { mutableStateOf<String?>(null) }
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }

    val ownsTts = ttsHelper == null && !isPreview
    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context = context)
    }

    fun speakText(text: String, utteranceId: String) {
        if (isPreview) return
        activeTts?.stop()
        activeTts?.speak(
            text = text,
            lang = selectedLanguage,
            utteranceId = utteranceId
        )
    }

    fun closeVoiceOverlay() {
        isListening = false
        showVoiceSheetOverlay = false
        heardSpokenText = null
        voiceStatusMessage = null
    }

    fun speakAndNavigate(item: SubCategoryVoice, route: String) {
        if (isNavigating) return
        val phrase = subCategoryAudioFor(item, selectedLanguage)
        if (isPreview) {
            onNavigateTo(route)
            return
        }
        isNavigating = true
        isListening = false
        voiceStatusMessage = phrase
        speakText(phrase, "HOME_SUB_${item.name}_${selectedLanguage.name}")
        // Generous delay ensuring full speech completion without cutting off
        val waitMs = (phrase.length * 150L + 800L).coerceIn(2800L, 5000L)
        coroutineScope.launch {
            delay(waitMs.milliseconds)
            closeVoiceOverlay()
            onNavigateTo(route)
            isNavigating = false
        }
    }

    var handleSpokenCommandCallback: (String) -> Unit = {}

    val speechHelper = remember(context, isPreview) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = speechRecognitionLocale(selectedLanguage),
                onReady = {
                    isListening = true
                    showVoiceSheetOverlay = true
                    heardSpokenText = null
                    voiceStatusMessage = micListenPromptFor(selectedLanguage)
                },
                onBeginningOfSpeech = {
                    isListening = true
                    showVoiceSheetOverlay = true
                },
                onEndOfSpeech = {
                    isListening = false
                },
                onError = { _ ->
                    isListening = false
                    val retryMsg = notUnderstoodPromptFor(selectedLanguage)
                    voiceStatusMessage = retryMsg
                    speakText(retryMsg, "HOME_MIC_RETRY_${selectedLanguage.name}")
                },
                onResults = { spokenText ->
                    isListening = false
                    if (spokenText.isEmpty()) {
                        val retryMsg = notUnderstoodPromptFor(selectedLanguage)
                        voiceStatusMessage = retryMsg
                        speakText(retryMsg, "HOME_MIC_EMPTY_${selectedLanguage.name}")
                        return@SpeechHelper
                    }
                    heardSpokenText = spokenText
                    handleSpokenCommandCallback(spokenText)
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        heardSpokenText = partial
                    }
                }
            )
        }
    }

    handleSpokenCommandCallback = { spokenText ->
        val matched = matchVoiceCommand(spokenText)
        if (matched != null) {
            speakAndNavigate(matched.subCategory, matched.route)
        } else {
            val retryMsg = notUnderstoodPromptFor(selectedLanguage)
            voiceStatusMessage = retryMsg
            speakText(retryMsg, "HOME_MIC_NO_MATCH_${selectedLanguage.name}")
        }
    }

    DisposableEffect(speechHelper, isPreview) {
        onDispose {
            if (!isPreview) {
                speechHelper?.release()
            }
        }
    }

    fun startNativeSpeechInput() {
        if (isPreview || isNavigating) return
        activeTts?.stop()

        if (speechHelper == null) {
            val msg = notUnderstoodPromptFor(selectedLanguage)
            showVoiceSheetOverlay = true
            isListening = false
            voiceStatusMessage = msg
            speakText(msg, "HOME_MIC_UNAVAIL_${selectedLanguage.name}")
            return
        }

        try {
            showVoiceSheetOverlay = true
            isListening = true
            heardSpokenText = null
            voiceStatusMessage = micListenPromptFor(selectedLanguage)
            speechHelper.startListening()
        } catch (_: Exception) {
            isListening = false
            val retryMsg = notUnderstoodPromptFor(selectedLanguage)
            voiceStatusMessage = retryMsg
            speakText(retryMsg, "HOME_MIC_ERR_${selectedLanguage.name}")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startNativeSpeechInput()
        } else {
            val retryMsg = notUnderstoodPromptFor(selectedLanguage)
            showVoiceSheetOverlay = true
            isListening = false
            voiceStatusMessage = retryMsg
            speakText(retryMsg, "HOME_MIC_PERM_DENIED_${selectedLanguage.name}")
        }
    }

    fun handleMicClick() {
        if (isPreview || isNavigating) return
        if (showVoiceSheetOverlay) {
            closeVoiceOverlay()
            return
        }
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasAudioPermission) {
            startNativeSpeechInput()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(activeTts, ownsTts, isNavigating) {
        onDispose {
            if (ownsTts) {
                if (!isNavigating) {
                    activeTts?.shutdown()
                }
            } else if (!isNavigating) {
                activeTts?.stop()
            }
        }
    }

    LaunchedEffect(autoSpeakOnEnter, isPreview) {
        if (!isPreview && autoSpeakOnEnter) {
            activeTts?.speak(
                text = voicePrompt,
                lang = selectedLanguage,
                utteranceId = "HOME_AUTO_${selectedLanguage.name}"
            )
        }
    }

    HomeScreenContent(
        selectedLanguage = selectedLanguage,
        isListening = isListening,
        showVoiceSheetOverlay = showVoiceSheetOverlay,
        heardSpokenText = heardSpokenText,
        voiceStatusMessage = voiceStatusMessage,
        onCloseVoiceOverlay = { closeVoiceOverlay() },
        onRetryVoiceInput = { startNativeSpeechInput() },
        onMicClick = { handleMicClick() },
        onBannerClick = {
            speakText(voicePrompt, "HOME_BANNER_${selectedLanguage.name}")
            onPlayBannerAudio()
        },
        onCitizenHeadingAudioClick = {
            speakText(
                citizenHeadingAudioFor(selectedLanguage),
                "HOME_HEADING_CITIZEN_${selectedLanguage.name}"
            )
        },
        onKisanHeadingAudioClick = {
            speakText(
                kisanHeadingAudioFor(selectedLanguage),
                "HOME_HEADING_KISAN_${selectedLanguage.name}"
            )
        },
        onSubCategoryClick = { item, route ->
            speakAndNavigate(item, route)
        }
    )
}

@Composable
private fun HomeScreenContent(
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    isListening: Boolean = false,
    showVoiceSheetOverlay: Boolean = false,
    heardSpokenText: String? = null,
    voiceStatusMessage: String? = null,
    onCloseVoiceOverlay: () -> Unit = {},
    onRetryVoiceInput: () -> Unit = {},
    onMicClick: () -> Unit,
    onBannerClick: () -> Unit,
    onCitizenHeadingAudioClick: () -> Unit,
    onKisanHeadingAudioClick: () -> Unit,
    onSubCategoryClick: (SubCategoryVoice, String) -> Unit
) {
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = ScreenBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HeaderGreen)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = eAwaamTitleFor(selectedLanguage),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${greetingFor(selectedLanguage)} · E-Awam",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ScreenBg)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                color = if (isListening) CitizenTitleBlue else HeaderGreen,
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = "Mic Input",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = offlineFooterFor(selectedLanguage),
                            fontSize = 14.sp,
                            color = Color(0xFF38543B),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = HeaderGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onBannerClick),
                    colors = CardDefaults.cardColors(containerColor = BannerBg),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = bannerTextFor(selectedLanguage),
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = DarkText,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(HeaderGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Play Instructions",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(CitizenCardBg)
                            .clickable(onClick = onCitizenHeadingAudioClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Citizen Audio",
                            tint = CitizenTitleBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CITIZEN",
                        fontSize = 11.sp,
                        color = MutedText,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = citizenTitleFor(selectedLanguage),
                        fontSize = 19.sp,
                        color = CitizenTitleBlue,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryGridCard(
                            titleUrdu = subCategoryTextFor(SubCategoryVoice.GUIDES, selectedLanguage),
                            titleEnglish = "Guides",
                            icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
                            containerColor = CitizenCardBg,
                            borderColor = CitizenCardBorder,
                            iconTint = CitizenTitleBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubCategoryClick(SubCategoryVoice.GUIDES, "service_registry") }
                        )
                        CategoryGridCard(
                            titleUrdu = subCategoryTextFor(SubCategoryVoice.ENTITLEMENTS, selectedLanguage),
                            titleEnglish = "Entitlements",
                            icon = Icons.Outlined.StarOutline,
                            containerColor = CitizenCardBg,
                            borderColor = CitizenCardBorder,
                            iconTint = CitizenTitleBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubCategoryClick(SubCategoryVoice.ENTITLEMENTS, "entitlement_finder") }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryGridCard(
                            titleUrdu = subCategoryTextFor(SubCategoryVoice.COMPLAINT, selectedLanguage),
                            titleEnglish = "Complaint",
                            icon = Icons.AutoMirrored.Outlined.Chat,
                            containerColor = CitizenCardBg,
                            borderColor = CitizenCardBorder,
                            iconTint = CitizenTitleBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubCategoryClick(SubCategoryVoice.COMPLAINT, "offline_complaints") }
                        )
                        CategoryGridCard(
                            titleUrdu = subCategoryTextFor(SubCategoryVoice.EVIDENCE, selectedLanguage),
                            titleEnglish = "Evidence",
                            icon = Icons.Outlined.Shield,
                            containerColor = CitizenCardBg,
                            borderColor = CitizenCardBorder,
                            iconTint = CitizenTitleBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubCategoryClick(SubCategoryVoice.EVIDENCE, "evidence_engine") }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(KisanCardBg)
                            .clickable(onClick = onKisanHeadingAudioClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Kisan Audio",
                            tint = KisanTitleGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "KISAN",
                        fontSize = 11.sp,
                        color = MutedText,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = kisanTitleFor(selectedLanguage),
                        fontSize = 19.sp,
                        color = KisanTitleGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryGridCard(
                            titleUrdu = subCategoryTextFor(SubCategoryVoice.INPUT_CHECK, selectedLanguage),
                            titleEnglish = "Input check",
                            icon = Icons.Outlined.Eco,
                            containerColor = KisanCardBg,
                            borderColor = KisanCardBorder,
                            iconTint = KisanTitleGreen,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubCategoryClick(SubCategoryVoice.INPUT_CHECK, "crop_doctor") }
                        )
                        CategoryGridCard(
                            titleUrdu = subCategoryTextFor(SubCategoryVoice.SUBSIDY, selectedLanguage),
                            titleEnglish = "Subsidy",
                            icon = Icons.Outlined.AccountBalanceWallet,
                            containerColor = KisanCardBg,
                            borderColor = KisanCardBorder,
                            iconTint = KisanTitleGreen,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubCategoryClick(SubCategoryVoice.SUBSIDY, "agri_subsidies") }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryGridCard(
                            titleUrdu = subCategoryTextFor(SubCategoryVoice.CROP_DOCTOR, selectedLanguage),
                            titleEnglish = "Crop Doctor",
                            icon = Icons.Outlined.Eco,
                            containerColor = KisanCardBg,
                            borderColor = KisanCardBorder,
                            iconTint = KisanTitleGreen,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubCategoryClick(SubCategoryVoice.CROP_DOCTOR, "crop_doctor") }
                        )
                        CategoryGridCard(
                            titleUrdu = subCategoryTextFor(SubCategoryVoice.DAMAGE, selectedLanguage),
                            titleEnglish = "Damage",
                            icon = Icons.Outlined.Cloud,
                            containerColor = KisanCardBg,
                            borderColor = KisanCardBorder,
                            iconTint = KisanTitleGreen,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubCategoryClick(SubCategoryVoice.DAMAGE, "evidence_engine") }
                        )
                    }
                }
            }
        }

        if (showVoiceSheetOverlay) {
            VoiceListeningBottomOverlay(
                selectedLanguage = selectedLanguage,
                isListening = isListening,
                heardSpokenText = heardSpokenText,
                statusText = voiceStatusMessage ?: micListenPromptFor(selectedLanguage),
                onClose = onCloseVoiceOverlay,
                onRetry = onRetryVoiceInput
            )
        }
    }
}

@Composable
private fun VoiceListeningBottomOverlay(
    selectedLanguage: LanguageTag,
    isListening: Boolean,
    heardSpokenText: String?,
    statusText: String,
    onClose: () -> Unit,
    onRetry: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening) 1.14f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimColor)
            .clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false, onClick = {}),
            color = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD0D7D1))
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedLanguage.nativeName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MutedText
                    )
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = DarkText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(if (isListening) HeaderGreen else CitizenTitleBlue)
                        .clickable(onClick = onRetry),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = "Listening Mic",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = statusText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    textAlign = TextAlign.Center
                )

                if (!heardSpokenText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "“$heardSpokenText”",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = CitizenTitleBlue,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    titleUrdu: String,
    titleEnglish: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp)

    Card(
        modifier = modifier
            .height(98.dp)
            .clip(cardShape)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = cardShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = titleEnglish,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = titleUrdu,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = titleEnglish,
                fontSize = 11.sp,
                color = MutedText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Home Screen Preview")
@Composable
private fun HomeScreenPreview() {
    HomeScreenContent(
        onMicClick = {},
        onBannerClick = {},
        onCitizenHeadingAudioClick = {},
        onKisanHeadingAudioClick = {},
        onSubCategoryClick = { _, _ -> }
    )
}