package com.sharjeel.e_awaam.ui.citizen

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.domain.engine.EligibilityEngine
import com.sharjeel.e_awaam.domain.model.AgriScheme
import com.sharjeel.e_awaam.domain.model.CitizenProfile
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.domain.model.SchemeCategory
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

private val CitizenBlue = Color(0xFF1A65B8)
private val ScreenBg = Color(0xFFF5F8F5)
private val CardBorderGreenish = Color(0xFFD7E6D5)
private val ChipBorderBlue = Color(0xFF9EC2E6)
private val LightGreenBadgeBg = Color(0xFFE1F1E3)
private val LightGreenBadgeText = Color(0xFF1E6F36)
private val FooterAmberBg = Color(0xFFFEF0C7)
private val FooterAmberText = Color(0xFF3A3528)
private val PlayAmberBg = Color(0xFFF4B400)
private val DividerLineColor = Color(0xFFE6ECE5)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF636B64)
private val ScrimColor = Color(0x88000000)

private data class EntitlementUiStrings(
    val screenTitle: String,
    val screenSubtitle: String,
    val memberQuestion: String,
    val motherLabel: String,
    val selfLabel: String,
    val sonLabel: String,
    val reasonsLabel: String,
    val familyMemberPrefix: String,
    val eligibleBadge: String,
    val possiblyEligibleBadge: String,
    val openGuideButton: String,
    val openingGuideSpeech: String,
    val footerDisclaimer: String
)

private fun entitlementStringsFor(lang: LanguageTag): EntitlementUiStrings = when (lang) {
    LanguageTag.URDU -> EntitlementUiStrings(
        screenTitle = "میرے حقوق",
        screenSubtitle = "Entitlements · voice & eligibility check",
        memberQuestion = "کس کے لیے دیکھنا ہے؟",
        motherLabel = "والدہ",
        selfLabel = "میں",
        sonLabel = "بیٹا",
        reasonsLabel = "وجوہات:",
        familyMemberPrefix = "خاندان کا فرد",
        eligibleBadge = "اہل",
        possiblyEligibleBadge = "ممکنہ طور پر اہل",
        openGuideButton = "رہنما کھولیں",
        openingGuideSpeech = "رہنما کھول رہا ہوں",
        footerDisclaimer = "یہ رہنمائی ہے۔ حتمی فیصلہ سرکاری ادارہ کرے گا۔"
    )

    LanguageTag.PUNJABI -> EntitlementUiStrings(
        screenTitle = "میرے حق",
        screenSubtitle = "Entitlements · voice & eligibility check",
        memberQuestion = "کس لئی ویکھنا اے؟",
        motherLabel = "ماں",
        selfLabel = "میں",
        sonLabel = "پتر",
        reasonsLabel = "وجہاں:",
        familyMemberPrefix = "ٹبر دا بندہ",
        eligibleBadge = "اہل",
        possiblyEligibleBadge = "شاید اہل",
        openGuideButton = "رہنما کھولو",
        openingGuideSpeech = "رہنما کھول رہیا واں",
        footerDisclaimer = "ایہہ رہنمائی اے۔ آخری فیصلہ سرکاری ادارہ کرے گا۔"
    )

    LanguageTag.SARAIKI -> EntitlementUiStrings(
        screenTitle = "میرے حقوق",
        screenSubtitle = "Entitlements · voice & eligibility check",
        memberQuestion = "کین٘دے کیتے ڈیکھنڑاں ہے؟",
        motherLabel = "والدہ",
        selfLabel = "میں",
        sonLabel = "بیٹا",
        reasonsLabel = "وجہاں:",
        familyMemberPrefix = "گھر دا فرد",
        eligibleBadge = "اہل",
        possiblyEligibleBadge = "ممکنہ طور تے اہل",
        openGuideButton = "رہنما کھولو",
        openingGuideSpeech = "رہنما کھلدا پیا ہے",
        footerDisclaimer = "ایہہ رہنمائی ہے۔ حتمی فیصلہ سرکاری ادارہ کریسی۔"
    )

    LanguageTag.SINDHI -> EntitlementUiStrings(
        screenTitle = "منهنجا حق",
        screenSubtitle = "Entitlements · voice & eligibility check",
        memberQuestion = "ڪنهن لاءِ ڏسڻو آهي؟",
        motherLabel = "والدہ",
        selfLabel = "آئون",
        sonLabel = "پٽ",
        reasonsLabel = "سبب:",
        familyMemberPrefix = "خاندان جو فرد",
        eligibleBadge = "اهل",
        possiblyEligibleBadge = "ممڪن طور اهل",
        openGuideButton = "رہنما کوليو",
        openingGuideSpeech = "رہنما کولي رهيو آهيان",
        footerDisclaimer = "هي رهنمائي آهي. حتمي فيصلو سرڪاري ادارو ڪندو."
    )

    LanguageTag.PASHTO -> EntitlementUiStrings(
        screenTitle = "زما حقونه",
        screenSubtitle = "Entitlements · voice & eligibility check",
        memberQuestion = "د چا لپاره یې ګورئ؟",
        motherLabel = "مور",
        selfLabel = "زه",
        sonLabel = "زوی",
        reasonsLabel = "لاملونه:",
        familyMemberPrefix = "د کورنۍ غړی",
        eligibleBadge = "مستحق",
        possiblyEligibleBadge = "احتمالاً مستحق",
        openGuideButton = "رہنما پرانیزئ",
        openingGuideSpeech = "رہنما پرانیزم",
        footerDisclaimer = "دا لارښوونه ده. وروستۍ پرېکړه به دولتي اداره کوي."
    )
}

private fun entitlementSpeechLocale(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU,
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> "ur-PK"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-PK"
}

private fun listenPromptForEntitlement(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "سن رہا ہوں... والدہ، میں یا بیٹا بولیں، یا اسکیم کا نام بتائیں۔"
    LanguageTag.PUNJABI -> "سن رہیا واں... ماں، میں یا پتر بولو، یا سکیم دا ناں دسو۔"
    LanguageTag.SARAIKI -> "سنڑدا پیا ہاں... والدہ، میں یا بیٹا بولو، یا سکیم دا ناں ڈسو۔"
    LanguageTag.SINDHI -> "ٻڌي رهيو آهيان... والدہ، میں يا بيٽا ڳالهايو، يا اسڪيم جو نالو ٻڌايو."
    LanguageTag.PASHTO -> "اورم... مور، زه یا زوی ووایاست، یا د سکیم نوم ووایاست."
}

private fun retryPromptForEntitlement(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "بات سمجھ نہیں آئی، دوبارہ بولیں۔"
    LanguageTag.PUNJABI -> "گل سمجھ نہیں آئی، مڑ بولو۔"
    LanguageTag.SARAIKI -> "گالھ سمجھ کائنی آئی، ول بولو۔"
    LanguageTag.SINDHI -> "ڳالهه سمجهه ۾ نه آئي، ٻيهر ڳالهايو."
    LanguageTag.PASHTO -> "خبره پوه نه شوم، بیا ووایاست."
}

private fun memberIntroPromptForEntitlement(member: String, lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "$member کے لیے حقوق دکھائے جا رہے ہیں۔"
    LanguageTag.PUNJABI -> "$member لئی حق دسے جا رہے نیں۔"
    LanguageTag.SARAIKI -> "$member کیتے حقوق ڈکھائے ویندے پئے ہن۔"
    LanguageTag.SINDHI -> "$member لاءِ حق ڏيکاريا وڃي رهيا آهن."
    LanguageTag.PASHTO -> "د $member لپاره حقونه ښودل کېږي."
}

private fun schemeTitleForLang(scheme: AgriScheme, lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> scheme.titleUrdu
    LanguageTag.PUNJABI -> when (scheme.id) {
        "s1" -> "بھلائی سکیم (مثال)"
        "s2" -> "صحت سکیم (مثال)"
        "s3" -> "پڑھائی وظیفہ (مثال)"
        else -> scheme.titleUrdu
    }
    LanguageTag.SARAIKI -> when (scheme.id) {
        "s1" -> "بھلائی سکیم (مثال)"
        "s2" -> "صحت سکیم (مثال)"
        "s3" -> "تعلیمی وظیفہ (مثال)"
        else -> scheme.titleUrdu
    }
    LanguageTag.SINDHI -> when (scheme.id) {
        "s1" -> "فلاحي اسڪيم (مثال)"
        "s2" -> "صحت اسڪيم (مثال)"
        "s3" -> "تعليمي وظيفو (مثال)"
        else -> scheme.titleUrdu
    }
    LanguageTag.PASHTO -> when (scheme.id) {
        "s1" -> "فلاحي سکیم (مثال)"
        "s2" -> "روغتیا سکیم (مثال)"
        "s3" -> "تعلیمي وظیفه (مثال)"
        else -> scheme.titleUrdu
    }
}

private fun schemeDescriptionForLang(scheme: AgriScheme, lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> scheme.descriptionUrdu
    LanguageTag.PUNJABI -> when (scheme.id) {
        "s1" -> "ٹبر دے بزرگاں تے لوڑینداں لئی مالی مدد۔"
        "s2" -> "صحت کارڈ نال مفت ہسپتال علاج۔"
        "s3" -> "طالب علماں لئی سہ ماہی تعلیمی وظیفہ۔"
        else -> scheme.descriptionUrdu
    }
    LanguageTag.SARAIKI -> when (scheme.id) {
        "s1" -> "گھر دے بزرگاں تے لوڑینداں کیتے مالی مدد۔"
        "s2" -> "صحت کارڈ نال مفت ہسپتال علاج۔"
        "s3" -> "طالب علماں کیتے سہ ماہی تعلیمی وظیفہ۔"
        else -> scheme.descriptionUrdu
    }
    LanguageTag.SINDHI -> when (scheme.id) {
        "s1" -> "خاندان جي بزرگن ۽ مستحق ماڻهن لاءِ مالي مدد."
        "s2" -> "صحت ڪارڊ ذريعي مفت اسپتال علاج."
        "s3" -> "شاگردن لاءِ ٽه ماهي تعليمي وظيفو."
        else -> scheme.descriptionUrdu
    }
    LanguageTag.PASHTO -> when (scheme.id) {
        "s1" -> "د کورنۍ د مشرانو او مستحقو کسانو لپاره مالي مرسته."
        "s2" -> "د صحت کارت له لارې د روغتون وړیا درملنه."
        "s3" -> "د زده کوونکو لپاره درې میاشتنۍ تعلیمي وظیفه."
        else -> scheme.descriptionUrdu
    }
}

@Composable
fun EntitlementFinderScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    autoSpeakOnEnter: Boolean = false
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val engine = remember { EligibilityEngine() }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val strings = remember(selectedLanguage) { entitlementStringsFor(selectedLanguage) }

    var isSpeakingAll by remember { mutableStateOf(false) }
    var playbackResetJob by remember { mutableStateOf<Job?>(null) }
    var isListening by remember { mutableStateOf(false) }
    var showVoiceOverlay by remember { mutableStateOf(false) }
    var heardSpokenText by remember { mutableStateOf<String?>(null) }
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }
    var isNavigating by remember { mutableStateOf(false) }

    val ttsHelper = remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context = context)
    }

    val profiles = remember(strings) {
        mapOf(
            strings.motherLabel to CitizenProfile(
                cnicHash = "mom_123",
                name = "${strings.motherLabel} (Mother)",
                district = "ملتان (Multan)",
                isFarmer = false,
                landSizeAcres = 0.0,
                incomeBracket = "مستحق (Low Income)",
                familyMembersCount = 5
            ),
            strings.selfLabel to CitizenProfile(
                cnicHash = "self_123",
                name = "شرجیل خان (Self)",
                district = "ملتان (Multan)",
                isFarmer = true,
                landSizeAcres = 8.5,
                incomeBracket = "متوسط (Medium Income)",
                familyMembersCount = 5
            ),
            strings.sonLabel to CitizenProfile(
                cnicHash = "son_123",
                name = "${strings.sonLabel} (Son)",
                district = "ملتان (Multan)",
                isFarmer = false,
                landSizeAcres = 0.0,
                incomeBracket = "طالب علم (Student)",
                familyMembersCount = 5
            )
        )
    }

    var selectedMemberKey by remember { mutableStateOf("MOTHER") }

    fun memberKeyForLabel(label: String): String = when (label) {
        strings.selfLabel, "میں", "آئون", "زه" -> "SELF"
        strings.sonLabel, "بیٹا", "پتر", "پٽ", "زوی" -> "SON"
        else -> "MOTHER"
    }

    fun labelForMemberKey(key: String): String = when (key) {
        "SELF" -> strings.selfLabel
        "SON" -> strings.sonLabel
        else -> strings.motherLabel
    }

    val selectedMember = labelForMemberKey(selectedMemberKey)
    val currentProfile = profiles[selectedMember] ?: profiles.values.first()

    val schemes = remember {
        listOf(
            AgriScheme(
                id = "s1",
                titleUrdu = "فلاحی سکیم (مثال)",
                titleEnglish = "Welfare Scheme",
                descriptionUrdu = "خاندان کے بزرگوں اور مستحق افراد کے لیے مالی معاونت۔",
                category = SchemeCategory.WELFARE,
                subsidyAmountPkr = 12500.0,
                isFarmerOnly = false,
                maxLandAcres = 0.0,
                requiredDocuments = listOf("CNIC"),
                validTill = "2026-12-31",
                rulesJson = "{}"
            ),
            AgriScheme(
                id = "s2",
                titleUrdu = "صحت سکیم (مثال)",
                titleEnglish = "Health Scheme",
                descriptionUrdu = "صحت کارڈ کے ذریعے مفت ہسپتال علاج۔",
                category = SchemeCategory.HEALTH,
                subsidyAmountPkr = 1000000.0,
                isFarmerOnly = false,
                maxLandAcres = 0.0,
                requiredDocuments = listOf("CNIC"),
                validTill = "2026-12-31",
                rulesJson = "{}"
            ),
            AgriScheme(
                id = "s3",
                titleUrdu = "تعلیمی وظیفہ (مثال)",
                titleEnglish = "Education Stipend",
                descriptionUrdu = "طلباء کے لیے سہ ماہی تعلیمی وظیفہ۔",
                category = SchemeCategory.EDUCATION,
                subsidyAmountPkr = 5000.0,
                isFarmerOnly = false,
                maxLandAcres = 0.0,
                requiredDocuments = listOf("B-Form"),
                validTill = "2026-12-31",
                rulesJson = "{}"
            )
        )
    }

    fun pauseSpeech() {
        playbackResetJob?.cancel()
        playbackResetJob = null
        isSpeakingAll = false
        if (isPreview) return
        ttsHelper?.stop()
    }

    fun speakText(
        text: String,
        utteranceId: String = "ENTITLEMENT_SPEECH",
        trackFullPlayback: Boolean = false
    ) {
        if (isPreview || text.isBlank()) return
        playbackResetJob?.cancel()
        playbackResetJob = null
        ttsHelper?.stop()
        isSpeakingAll = trackFullPlayback
        ttsHelper?.speak(
            text = text,
            lang = selectedLanguage,
            utteranceId = utteranceId
        )
        if (trackFullPlayback) {
            val estimatedMs = (text.length * 95L).coerceIn(5000L, 60000L)
            playbackResetJob = coroutineScope.launch {
                delay(estimatedMs.milliseconds)
                isSpeakingAll = false
            }
        }
    }

    fun buildFullScreenSpeech(member: String): String {
        val profile = profiles[member] ?: currentProfile
        val memberList = profiles.keys.joinToString("، ")
        val schemeBlocks = schemes.joinToString("۔ ") { scheme ->
            val eval = engine.evaluate(profile, scheme)
            val status = if (eval.isEligible) strings.eligibleBadge else strings.possiblyEligibleBadge
            val title = schemeTitleForLang(scheme, selectedLanguage)
            val desc = schemeDescriptionForLang(scheme, selectedLanguage)
            val passedPart = if (eval.passedConditionsUrdu.isNotEmpty()) {
                "${eval.passedConditionsUrdu.joinToString("، ")}۔ "
            } else {
                ""
            }
            val failedPart = if (eval.failedConditionsUrdu.isNotEmpty()) {
                "${eval.failedConditionsUrdu.joinToString("، ")}۔ "
            } else {
                ""
            }
            "$title۔ $status۔ $desc۔ ${strings.familyMemberPrefix}: $member۔ $passedPart$failedPart${eval.summaryExplanationUrdu}"
        }

        return "${strings.screenTitle}۔ ${strings.memberQuestion} $member۔ $memberList۔ $schemeBlocks۔ ${strings.openGuideButton}۔ ${strings.footerDisclaimer}"
    }

    fun togglePlayPauseAll() {
        if (isPreview) return
        if (isSpeakingAll) {
            pauseSpeech()
        } else {
            speakText(
                text = buildFullScreenSpeech(selectedMember),
                utteranceId = "ENTITLEMENT_PLAY_FULL_SCREEN",
                trackFullPlayback = true
            )
        }
    }

    fun closeVoiceOverlay() {
        isListening = false
        showVoiceOverlay = false
        heardSpokenText = null
        voiceStatusMessage = null
    }

    fun selectMemberAndSpeak(member: String) {
        if (!profiles.containsKey(member)) return
        selectedMemberKey = memberKeyForLabel(member)
        val speech = "${memberIntroPromptForEntitlement(member, selectedLanguage)} ${buildFullScreenSpeech(member)}"
        voiceStatusMessage = speech
        speakText(
            text = speech,
            utteranceId = "ENTITLEMENT_PLAY_FULL_SCREEN",
            trackFullPlayback = true
        )
    }

    fun speakSchemeDetail(scheme: AgriScheme) {
        val eval = engine.evaluate(currentProfile, scheme)
        val status = if (eval.isEligible) strings.eligibleBadge else strings.possiblyEligibleBadge
        val title = schemeTitleForLang(scheme, selectedLanguage)
        val desc = schemeDescriptionForLang(scheme, selectedLanguage)
        val passedText = if (eval.passedConditionsUrdu.isNotEmpty()) {
            "${eval.passedConditionsUrdu.joinToString("، ")}۔ "
        } else {
            ""
        }
        val failedText = if (eval.failedConditionsUrdu.isNotEmpty()) {
            "${eval.failedConditionsUrdu.joinToString("، ")}۔ "
        } else {
            ""
        }
        val detailSpeech = "$selectedMember۔ $title۔ $status۔ $desc۔ $passedText$failedText${eval.summaryExplanationUrdu}"
        voiceStatusMessage = detailSpeech
        speakText(
            text = detailSpeech,
            utteranceId = "ENTITLEMENT_SCHEME_${scheme.id}_${selectedLanguage.name}",
            trackFullPlayback = false
        )
    }

    fun handleSpokenCommand(spokenText: String) {
        val clean = spokenText
            .lowercase(Locale.ROOT)
            .replace("؟", " ")
            .replace("۔", " ")
            .replace(".", " ")
            .replace(",", " ")
            .replace("،", " ")
            .trim()

        if (clean.isBlank()) {
            val retry = retryPromptForEntitlement(selectedLanguage)
            voiceStatusMessage = retry
            speakText(retry, "ENTITLEMENT_RETRY_EMPTY")
            return
        }

        if (
            clean.contains("روکو") ||
            clean.contains("بند") ||
            clean.contains("pause") ||
            clean.contains("stop")
        ) {
            pauseSpeech()
            closeVoiceOverlay()
            return
        }

        if (
            clean.contains("چلاؤ") ||
            clean.contains("پلے") ||
            clean.contains("play") ||
            clean.contains("سارا") ||
            clean.contains("پورا") ||
            clean.contains("سب") ||
            clean.contains("read") ||
            clean.contains("all")
        ) {
            val fullText = buildFullScreenSpeech(selectedMember)
            voiceStatusMessage = fullText
            closeVoiceOverlay()
            speakText(
                text = fullText,
                utteranceId = "ENTITLEMENT_PLAY_FULL_SCREEN",
                trackFullPlayback = true
            )
            return
        }

        if (clean.contains("رہنما") || clean.contains("رهنما") || clean.contains("guide") || clean.contains("open")) {
            if (!isNavigating) {
                isNavigating = true
                pauseSpeech()
                val phrase = strings.openingGuideSpeech
                voiceStatusMessage = phrase
                speakText(phrase, "ENTITLEMENT_NAV_GUIDE")
                coroutineScope.launch {
                    delay(1800.milliseconds)
                    closeVoiceOverlay()
                    onNavigateTo("service_registry")
                    isNavigating = false
                }
            }
            return
        }

        if (clean.contains("والدہ") || clean.contains("ماں") || clean.contains("مور") || clean.contains("mother")) {
            selectMemberAndSpeak(strings.motherLabel)
            coroutineScope.launch {
                delay(1100.milliseconds)
                closeVoiceOverlay()
            }
            return
        }

        if (clean.contains("بیٹا") || clean.contains("بیٹے") || clean.contains("پتر") || clean.contains("پٽ") || clean.contains("زوی") || clean.contains("son") || clean.contains("beta")) {
            selectMemberAndSpeak(strings.sonLabel)
            coroutineScope.launch {
                delay(1100.milliseconds)
                closeVoiceOverlay()
            }
            return
        }

        if (clean.contains("میں") || clean.contains("میرا") || clean.contains("آئون") || clean.contains("زه") || clean.contains("self") || clean.contains("main")) {
            selectMemberAndSpeak(strings.selfLabel)
            coroutineScope.launch {
                delay(1100.milliseconds)
                closeVoiceOverlay()
            }
            return
        }

        if (clean.contains("فلاح") || clean.contains("بھلائی") || clean.contains("welfare") || clean.contains("مالی")) {
            speakSchemeDetail(schemes[0])
            return
        }

        if (clean.contains("صحت") || clean.contains("health") || clean.contains("علاج")) {
            speakSchemeDetail(schemes[1])
            return
        }

        if (clean.contains("تعلیم") || clean.contains("پڑھائی") || clean.contains("وظیفہ") || clean.contains("education") || clean.contains("stipend")) {
            speakSchemeDetail(schemes[2])
            return
        }

        val retry = retryPromptForEntitlement(selectedLanguage)
        voiceStatusMessage = retry
        speakText(retry, "ENTITLEMENT_RETRY_NO_MATCH")
    }

    var handleSpokenCommandCallback: (String) -> Unit = {}

    val speechHelper = remember(context, isPreview) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = entitlementSpeechLocale(selectedLanguage),
                onReady = {
                    isListening = true
                    showVoiceOverlay = true
                    heardSpokenText = null
                    voiceStatusMessage = listenPromptForEntitlement(selectedLanguage)
                },
                onBeginningOfSpeech = {
                    isListening = true
                    showVoiceOverlay = true
                },
                onEndOfSpeech = {
                    isListening = false
                },
                onError = { _ ->
                    isListening = false
                    val retry = retryPromptForEntitlement(selectedLanguage)
                    voiceStatusMessage = retry
                    speakText(retry, "ENTITLEMENT_MIC_ERR")
                },
                onResults = { topText ->
                    isListening = false
                    heardSpokenText = topText
                    handleSpokenCommandCallback(topText)
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        heardSpokenText = partial
                    }
                }
            )
        }
    }

    handleSpokenCommandCallback = { topText ->
        handleSpokenCommand(topText)
    }

    DisposableEffect(speechHelper, isPreview) {
        onDispose {
            if (!isPreview) {
                speechHelper?.release()
            }
        }
    }

    fun startNativeVoiceInput() {
        if (isPreview || isNavigating) return
        pauseSpeech()

        if (speechHelper == null) {
            val retry = retryPromptForEntitlement(selectedLanguage)
            showVoiceOverlay = true
            isListening = false
            voiceStatusMessage = retry
            speakText(retry, "ENTITLEMENT_MIC_UNAVAIL")
            return
        }

        try {
            showVoiceOverlay = true
            isListening = true
            heardSpokenText = null
            voiceStatusMessage = listenPromptForEntitlement(selectedLanguage)
            speechHelper.startListening()
        } catch (_: Exception) {
            isListening = false
            val retry = retryPromptForEntitlement(selectedLanguage)
            voiceStatusMessage = retry
            speakText(retry, "ENTITLEMENT_MIC_START_ERR")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startNativeVoiceInput()
        } else {
            val retry = retryPromptForEntitlement(selectedLanguage)
            showVoiceOverlay = true
            isListening = false
            voiceStatusMessage = retry
            speakText(retry, "ENTITLEMENT_MIC_PERM_DENIED")
        }
    }

    fun onMicButtonClick() {
        if (isPreview || isNavigating) return
        if (showVoiceOverlay) {
            closeVoiceOverlay()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startNativeVoiceInput()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(ttsHelper, isNavigating) {
        onDispose {
            playbackResetJob?.cancel()
            playbackResetJob = null
            isSpeakingAll = false
            if (!isNavigating) {
                ttsHelper?.shutdown()
            } else {
                ttsHelper?.stop()
            }
        }
    }

    LaunchedEffect(autoSpeakOnEnter, isPreview, selectedLanguage) {
        if (!isPreview && autoSpeakOnEnter) {
            speakText(
                text = buildFullScreenSpeech(selectedMember),
                utteranceId = "ENTITLEMENT_PLAY_FULL_SCREEN",
                trackFullPlayback = true
            )
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = ScreenBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CitizenBlue)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = strings.screenTitle,
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.screenSubtitle,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = {
                                pauseSpeech()
                                onBack()
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.20f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    }
                },
                bottomBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ScreenBg)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isListening) Color(0xFF0F4C8A) else CitizenBlue)
                                .clickable { onMicButtonClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Mic,
                                contentDescription = "Voice Command",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(PlayAmberBg)
                                .clickable { togglePlayPauseAll() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSpeakingAll) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isSpeakingAll) "Pause Audio" else "Play All Text",
                                tint = Color(0xFF141815),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Button(
                            onClick = {
                                pauseSpeech()
                                onNavigateTo("service_registry")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CitizenBlue),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = strings.openGuideButton,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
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
                    Text(
                        text = strings.memberQuestion,
                        fontSize = 15.sp,
                        color = MutedText,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        profiles.keys.forEach { member ->
                            val isSelected = selectedMember == member
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { selectMemberAndSpeak(member) },
                                shape = RoundedCornerShape(22.dp),
                                color = if (isSelected) CitizenBlue else Color.White,
                                border = if (isSelected) null else BorderStroke(1.dp, ChipBorderBlue)
                            ) {
                                Text(
                                    text = member,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                                    color = if (isSelected) Color.White else DarkText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    schemes.forEach { scheme ->
                        val eval = remember(currentProfile, scheme) { engine.evaluate(currentProfile, scheme) }

                        val badgeText = if (eval.isEligible) strings.eligibleBadge else strings.possiblyEligibleBadge
                        val badgeBg = LightGreenBadgeBg
                        val badgeColor = LightGreenBadgeText

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { speakSchemeDetail(scheme) },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(18.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            border = BorderStroke(1.dp, CardBorderGreenish)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = schemeTitleForLang(scheme, selectedLanguage),
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = badgeBg
                                    ) {
                                        Text(
                                            text = badgeText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            color = badgeColor,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = strings.reasonsLabel,
                                    fontSize = 14.sp,
                                    color = MutedText,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Start
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                ReasonRow(
                                    text = "${strings.familyMemberPrefix}: $selectedMember",
                                    isPassed = true
                                )
                                eval.passedConditionsUrdu.forEach { cond ->
                                    ReasonRow(text = cond, isPassed = true)
                                }
                                eval.failedConditionsUrdu.forEachIndexed { index, cond ->
                                    ReasonRow(
                                        text = cond,
                                        isPassed = false,
                                        showDivider = (index == eval.failedConditionsUrdu.size - 1)
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = FooterAmberBg),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = strings.footerDisclaimer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            fontSize = 15.sp,
                            color = FooterAmberText,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }

            if (showVoiceOverlay) {
                EntitlementVoiceBottomOverlay(
                    selectedLanguage = selectedLanguage,
                    isListening = isListening,
                    heardSpokenText = heardSpokenText,
                    statusText = voiceStatusMessage ?: listenPromptForEntitlement(selectedLanguage),
                    onClose = { closeVoiceOverlay() },
                    onRetry = { startNativeVoiceInput() }
                )
            }
        }
    }
}

@Composable
private fun EntitlementVoiceBottomOverlay(
    selectedLanguage: LanguageTag,
    isListening: Boolean,
    heardSpokenText: String?,
    statusText: String,
    onClose: () -> Unit,
    onRetry: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "entitlementMicPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening) 1.14f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "entitlementMicScale"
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
                        .background(if (isListening) CitizenBlue else PlayAmberBg)
                        .clickable(onClick = onRetry),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = "Listening Mic",
                        tint = if (isListening) Color.White else Color(0xFF141815),
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = statusText,
                    fontSize = 17.sp,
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
                        color = CitizenBlue,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun ReasonRow(
    text: String,
    isPassed: Boolean,
    showDivider: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                fontSize = 16.sp,
                color = DarkText,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Start
            )

            if (isPassed) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Passed",
                    tint = LightGreenBadgeText,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Failed",
                    tint = Color(0xFFB45309),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(DividerLineColor)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Entitlement Finder Preview")
@Composable
private fun EntitlementFinderScreenPreview() {
    EntitlementFinderScreen(onBack = {})
}