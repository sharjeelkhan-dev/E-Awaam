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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper
import java.util.Locale

private val HeaderBlue = Color(0xFF1361BA)
private val ScreenBg = Color(0xFFF5F8F5)
private val CardBg = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFD7E6D5)
private val GreenCheckBg = Color(0xFF1E6F36)
private val PendingCircleBg = Color(0xFFA7B2A8)
private val DocAvailableBg = Color(0xFFE3F2E6)
private val DocAvailableText = Color(0xFF1E6F36)
private val DocMissingBg = Color(0xFFFFF3CD)
private val DocMissingText = Color(0xFF9C6500)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF636B64)
private val ScrimColor = Color(0x88000000)

private data class GuideStepItem(
    val number: Int,
    val text: String,
    val isDone: Boolean
)

private data class GuideDocItem(
    val label: String,
    val isAvailable: Boolean,
    val spokenMessage: String
)

private fun toUrduDigits(value: Int): String {
    val urduDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return value.toString().map { ch ->
        if (ch in '0'..'9') urduDigits[ch - '0'] else ch
    }.joinToString("")
}

private fun rehnumaSpeechLocale(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU,
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> "ur-PK"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-PK"
}

private fun rehnumaListenPrompt(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "سن رہا ہوں... اگلا قدم، یاد دلائیں یا کاغذ کا نام بولیں۔"
    LanguageTag.PUNJABI -> "سن رہیا واں... اگلا قدم، یاد دلائیں یا کاغذ دا ناں بولو۔"
    LanguageTag.SARAIKI -> "سنڑدا پیا ہاں... اگلا قدم، یاد ڈلائیں یا کاغذ دا ناں بولو۔"
    LanguageTag.SINDHI -> "ٻڌي رهيو آهيان... اڳيون قدم، ياد ڏياريو يا ڪاغذ جو نالو ڳالهايو."
    LanguageTag.PASHTO -> "اورم... بل ګام، یادونه یا د سند نوم ووایاست."
}

private fun rehnumaRetryPrompt(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "بات سمجھ نہیں آئی، دوبارہ بولیں۔"
    LanguageTag.PUNJABI -> "گل سمجھ نہیں آئی، مڑ بولو۔"
    LanguageTag.SARAIKI -> "گالھ سمجھ کائنی آئی، ول بولو۔"
    LanguageTag.SINDHI -> "ڳالهه سمجهه ۾ نه آئي، ٻيهر ڳالهايو."
    LanguageTag.PASHTO -> "خبره پوه نه شوم، بیا ووایاست."
}

private fun stepSpeechText(stepNumber: Int, stepText: String): String = when (stepNumber) {
    1 -> "پہلا قدم: $stepText"
    2 -> "دوسرا قدم: $stepText"
    3 -> "تیسرا قدم: $stepText"
    else -> "چوتھا قدم: $stepText"
}

@Composable
fun RehnumaScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    autoSpeakOnEnter: Boolean = false
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()

    var currentStep by remember { mutableIntStateOf(3) }
    var reminderSetCount by remember { mutableIntStateOf(0) }
    var isListening by remember { mutableStateOf(false) }
    var showVoiceOverlay by remember { mutableStateOf(false) }
    var heardSpokenText by remember { mutableStateOf<String?>(null) }
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }

    val steps = remember {
        listOf(
            GuideStepItem(1, "شناختی کارڈ کی کاپی تیار کریں", isDone = true),
            GuideStepItem(2, "فارم حاصل کریں", isDone = true),
            GuideStepItem(3, "متعلقہ دفتر جائیں", isDone = false),
            GuideStepItem(4, "رسید سنبھال کر رکھیں", isDone = false)
        )
    }

    val docs = remember {
        listOf(
            GuideDocItem(
                label = "شناختی کارڈ",
                isAvailable = true,
                spokenMessage = "شناختی کارڈ موجود ہے۔"
            ),
            GuideDocItem(
                label = "تصویر",
                isAvailable = true,
                spokenMessage = "تصویر موجود ہے۔"
            ),
            GuideDocItem(
                label = "پتے کا ثبوت",
                isAvailable = false,
                spokenMessage = "پتے کا ثبوت درکار ہے لیکن موجود نہیں ہے۔"
            )
        )
    }

    val ttsHelper = remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context = context)
    }

    fun speakText(text: String, utteranceId: String = "REHNUMA_SPEECH") {
        if (isPreview || text.isBlank()) return
        ttsHelper?.stop()
        ttsHelper?.speak(
            text = text,
            lang = selectedLanguage,
            utteranceId = utteranceId
        )
    }

    fun closeVoiceOverlay() {
        isListening = false
        showVoiceOverlay = false
        heardSpokenText = null
        voiceStatusMessage = null
    }

    fun triggerReminder() {
        reminderSetCount += 1
        val activeStep = steps.firstOrNull { it.number == currentStep } ?: steps[2]
        val msg = "آپ کو ${activeStep.text} کی یاد دہانی سیٹ کر دی گئی ہے۔"
        voiceStatusMessage = msg
        speakText(msg, "REHNUMA_REMINDER")
    }

    fun advanceAndSpeakStep(targetStep: Int? = null) {
        val next = targetStep ?: if (currentStep < steps.size) currentStep + 1 else 1
        currentStep = next.coerceIn(1, steps.size)
        val step = steps[currentStep - 1]
        val speech = stepSpeechText(step.number, step.text)
        voiceStatusMessage = speech
        speakText(speech, "REHNUMA_STEP_${step.number}")
    }

    fun buildFullGuideSpeech(): String {
        val stepsSummary = steps.joinToString("۔ ") { stepSpeechText(it.number, it.text) }
        val docsSummary = docs.joinToString("۔ ") { it.spokenMessage }
        return "رہنما۔ کاغذات کی رہنمائی۔ $stepsSummary۔ درکار کاغذات: $docsSummary"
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
            val retry = rehnumaRetryPrompt(selectedLanguage)
            voiceStatusMessage = retry
            speakText(retry, "REHNUMA_RETRY_EMPTY")
            return
        }

        if (clean.contains("یاد") || clean.contains("remind") || clean.contains("الارم")) {
            triggerReminder()
            return
        }

        if (clean.contains("پہلا") || clean.contains("ایک") || clean.contains("1") || clean.contains("one")) {
            advanceAndSpeakStep(1)
            return
        }

        if (clean.contains("دوسرا") || clean.contains("دو") || clean.contains("2") || clean.contains("two")) {
            advanceAndSpeakStep(2)
            return
        }

        if (clean.contains("تیسرا") || clean.contains("تین") || clean.contains("3") || clean.contains("three")) {
            advanceAndSpeakStep(3)
            return
        }

        if (clean.contains("چوتھا") || clean.contains("چار") || clean.contains("4") || clean.contains("four")) {
            advanceAndSpeakStep(4)
            return
        }

        if (clean.contains("اگلا") || clean.contains("قدم") || clean.contains("next") || clean.contains("step")) {
            advanceAndSpeakStep()
            return
        }

        if (clean.contains("شناختی") || clean.contains("کارڈ") || clean.contains("cnic") || clean.contains("id")) {
            val doc = docs[0]
            voiceStatusMessage = doc.spokenMessage
            speakText(doc.spokenMessage, "REHNUMA_DOC_CNIC")
            return
        }

        if (clean.contains("تصویر") || clean.contains("photo") || clean.contains("picture")) {
            val doc = docs[1]
            voiceStatusMessage = doc.spokenMessage
            speakText(doc.spokenMessage, "REHNUMA_DOC_PHOTO")
            return
        }

        if (clean.contains("پتہ") || clean.contains("پتے") || clean.contains("ثبوت") || clean.contains("address")) {
            val doc = docs[2]
            voiceStatusMessage = doc.spokenMessage
            speakText(doc.spokenMessage, "REHNUMA_DOC_ADDRESS")
            return
        }

        if (clean.contains("سب") || clean.contains("سارا") || clean.contains("پورا") || clean.contains("all")) {
            val full = buildFullGuideSpeech()
            voiceStatusMessage = full
            closeVoiceOverlay()
            speakText(full, "REHNUMA_FULL_GUIDE")
            return
        }

        val retry = rehnumaRetryPrompt(selectedLanguage)
        voiceStatusMessage = retry
        speakText(retry, "REHNUMA_RETRY_NO_MATCH")
    }

    var handleSpokenCommandCallback: (String) -> Unit = {}

    val speechHelper = remember(context, isPreview) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = rehnumaSpeechLocale(selectedLanguage),
                onReady = {
                    isListening = true
                    showVoiceOverlay = true
                    heardSpokenText = null
                    voiceStatusMessage = rehnumaListenPrompt(selectedLanguage)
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
                    val retry = rehnumaRetryPrompt(selectedLanguage)
                    voiceStatusMessage = retry
                    speakText(retry, "REHNUMA_MIC_ERR")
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
        if (isPreview) return
        ttsHelper?.stop()

        if (speechHelper == null) {
            val retry = rehnumaRetryPrompt(selectedLanguage)
            showVoiceOverlay = true
            isListening = false
            voiceStatusMessage = retry
            speakText(retry, "REHNUMA_MIC_UNAVAIL")
            return
        }

        try {
            showVoiceOverlay = true
            isListening = true
            heardSpokenText = null
            voiceStatusMessage = rehnumaListenPrompt(selectedLanguage)
            speechHelper.startListening()
        } catch (_: Exception) {
            isListening = false
            val retry = rehnumaRetryPrompt(selectedLanguage)
            voiceStatusMessage = retry
            speakText(retry, "REHNUMA_MIC_START_ERR")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startNativeVoiceInput()
        } else {
            val retry = rehnumaRetryPrompt(selectedLanguage)
            showVoiceOverlay = true
            isListening = false
            voiceStatusMessage = retry
            speakText(retry, "REHNUMA_MIC_PERM_DENIED")
        }
    }

    fun onMicButtonClick() {
        if (isPreview) return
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

    DisposableEffect(ttsHelper) {
        onDispose {
            ttsHelper?.shutdown()
        }
    }

    LaunchedEffect(autoSpeakOnEnter, isPreview) {
        if (!isPreview && autoSpeakOnEnter) {
            val current = steps[currentStep - 1]
            speakText(stepSpeechText(current.number, current.text), "REHNUMA_AUTO_ENTER")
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
                            .background(HeaderBlue)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "رہنما",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Service guide · example",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }

                        IconButton(
                            onClick = {
                                if (!isPreview) ttsHelper?.stop()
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
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ScreenBg,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isListening) Color(0xFF0C4382) else HeaderBlue)
                                    .clickable { onMicButtonClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Mic,
                                    contentDescription = "Voice Command",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            OutlinedButton(
                                onClick = { triggerReminder() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                                border = BorderStroke(1.5.dp, HeaderBlue)
                            ) {
                                Text(
                                    text = if (reminderSetCount > 0) "یاد دلائیں ($reminderSetCount)" else "یاد دلائیں",
                                    fontSize = 15.sp,
                                    color = HeaderBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = { advanceAndSpeakStep() },
                                modifier = Modifier
                                    .weight(1.45f)
                                    .height(54.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "اگلا قدم سنیں",
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "کاغذات کی رہنمائی (مثال)",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${toUrduDigits(currentStep)} میں سے ${toUrduDigits(steps.size)}",
                            fontSize = 14.sp,
                            color = MutedText,
                            fontWeight = FontWeight.Medium
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            LinearProgressIndicator(
                                progress = { currentStep / steps.size.toFloat() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = HeaderBlue,
                                trackColor = Color(0xFFDCE5DC),
                                gapSize = 0.dp,
                                drawStopIndicator = {}
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, CardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            steps.forEach { step ->
                                StepItem(
                                    number = step.number,
                                    text = step.text,
                                    isDone = step.isDone,
                                    isCurrent = currentStep == step.number,
                                    onClick = {
                                        currentStep = step.number
                                        speakText(
                                            stepSpeechText(step.number, step.text),
                                            "REHNUMA_TAP_STEP_${step.number}"
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "درکار کاغذات",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        docs.forEach { doc ->
                            DocBadge(
                                text = doc.label,
                                isAvailable = doc.isAvailable,
                                onClick = {
                                    speakText(doc.spokenMessage, "REHNUMA_DOC_${doc.label}")
                                }
                            )
                        }
                    }
                }
            }

            if (showVoiceOverlay) {
                RehnumaVoiceBottomOverlay(
                    selectedLanguage = selectedLanguage,
                    isListening = isListening,
                    heardSpokenText = heardSpokenText,
                    statusText = voiceStatusMessage ?: rehnumaListenPrompt(selectedLanguage),
                    onClose = { closeVoiceOverlay() },
                    onRetry = { startNativeVoiceInput() }
                )
            }
        }
    }
}

@Composable
private fun StepItem(
    number: Int,
    text: String,
    isDone: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val textColor = when {
        isCurrent || isDone -> DarkText
        else -> Color(0xFF9AA39B)
    }
    val circleColor = when {
        isDone -> GreenCheckBg
        isCurrent -> HeaderBlue
        else -> PendingCircleBg
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(color = circleColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = "$number",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = text,
            fontSize = 17.sp,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Start
        )

        if (isCurrent) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.VolumeUp,
                contentDescription = "Current Step Audio",
                tint = HeaderBlue,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun DocBadge(
    text: String,
    isAvailable: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isAvailable) DocAvailableBg else DocMissingBg
    val contentColor = if (isAvailable) DocAvailableText else DocMissingText

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isAvailable) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun RehnumaVoiceBottomOverlay(
    selectedLanguage: LanguageTag,
    isListening: Boolean,
    heardSpokenText: String?,
    statusText: String,
    onClose: () -> Unit,
    onRetry: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "rehnumaMicPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening) 1.14f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rehnumaMicScale"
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
                        .background(HeaderBlue)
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
                        color = HeaderBlue,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Rehnuma Screen Preview")
@Composable
private fun RehnumaScreenPreview() {
    RehnumaScreen(onBack = {})
}