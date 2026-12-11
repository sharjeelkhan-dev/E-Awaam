package com.sharjeel.e_awaam.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.SpeechHelper
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

private val HeaderBlue = Color(0xFF1361BA)
private val SoftBlueTint = Color(0xFFEAF2FC)
private val ScreenBg = Color(0xFFFFFFFF)
private val InstructionBlueBg = Color(0xFFEAF2FC)
private val InstructionBlueBorder = Color(0xFFD6E5F8)
private val CardBg = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFE3ECE3)
private val NoticeYellowBg = Color(0xFFFEF9E7)
private val NoticeYellowBorder = Color(0xFFF6E7B2)
private val NoticeYellowText = Color(0xFF744210)
private val ErrorRed = Color(0xFFB91C1C)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF64748B)

private const val SIGNUP_TITLE = "نیا اکاؤنٹ"
private const val SIGNUP_SUBTITLE = "Sign up"
private const val BANNER_TEXT = "موبائل نمبر لکھیں یا بولیں۔ کوڈ ایس ایم ایس میں آئے گا۔"
private const val PHONE_LABEL = "موبائل نمبر"
private const val PHONE_PLACEHOLDER = "03XX XXXXXXX"
private const val NOTICE_TEXT = "اکاؤنٹ ضروری نہیں۔ فون بدلنے پر ڈیٹا واپس لانے کے لیے ہے۔"
private const val SKIP_BUTTON_TEXT = "بغیر اکاؤنٹ شروع کریں"
private const val SEND_CODE_TEXT = "کوڈ بھیجیں"

private const val ID_BANNER = "SU_PROMPT"
private const val ID_ERROR = "SIGNUP_ERR"
private const val ID_NOTICE = "SU_NOTICE"

private fun languageLocaleTag(language: LanguageTag): String = when (language) {
    LanguageTag.URDU -> "ur-PK"
    LanguageTag.PUNJABI -> "pa-IN"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-AF"
    LanguageTag.SARAIKI -> "ur-PK"
}

private fun extractPhoneDigitsFromSpokenText(rawText: String): String {
    val digitMap = mapOf(
        "صفر" to "0", "زیرو" to "0", "zero" to "0",
        "ایک" to "1", "یک" to "1", "one" to "1",
        "دو" to "2", "two" to "2",
        "تین" to "3", "three" to "3",
        "چار" to "4", "four" to "4",
        "پانچ" to "5", "five" to "5",
        "چھ" to "6", "چھے" to "6", "six" to "6",
        "سات" to "7", "seven" to "7",
        "آٹھ" to "8", "eight" to "8",
        "نو" to "9", "nine" to "9"
    )

    val out = StringBuilder()
    val wordBuf = StringBuilder()

    fun flushWord() {
        if (wordBuf.isNotEmpty()) {
            val key = wordBuf.toString().lowercase(Locale.ROOT)
            digitMap[key]?.let { out.append(it) }
            wordBuf.clear()
        }
    }

    for (ch in rawText) {
        when {
            ch.isDigit() -> {
                flushWord()
                out.append(ch)
            }
            ch.isLetter() -> {
                wordBuf.append(ch)
            }
            else -> {
                flushWord()
            }
        }
    }
    flushWord()
    return out.toString().take(11)
}

@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onSendCode: (phone: String) -> Unit,
    onSkipWithoutAccount: () -> Unit,
    onVoicePhoneClick: (() -> Unit)? = null,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()

    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isListeningUiOpen by remember { mutableStateOf(false) }
    var isRecognizerActive by remember { mutableStateOf(false) }
    var heardSpokenSample by remember { mutableStateOf("") }
    var activeAudioId by remember { mutableStateOf<String?>(null) }

    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    fun stopSpeech() {
        activeAudioId = null
        if (!isPreview) {
            activeTts?.stop()
        }
    }

    fun toggleSpeak(text: String, id: String) {
        if (activeAudioId == id) {
            stopSpeech()
            return
        }
        activeAudioId = id
        if (!isPreview) {
            activeTts?.stop()
            activeTts?.speak(text, selectedLanguage, id)
        }
    }

    var handleRecognizedSpokenText: (String, Boolean) -> Unit = { _, _ -> }

    val speechHelper = remember(context, isPreview) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = languageLocaleTag(selectedLanguage),
                onReady = { isRecognizerActive = true },
                onBeginningOfSpeech = { isRecognizerActive = true },
                onEndOfSpeech = { isRecognizerActive = false },
                onError = { _ ->
                    isRecognizerActive = false
                    if (heardSpokenSample.isBlank()) {
                        heardSpokenSample = "آواز سنائی نہیں دی، دوبارہ بولیں"
                    }
                },
                onResults = { bestMatch ->
                    isRecognizerActive = false
                    handleRecognizedSpokenText(bestMatch, true)
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        handleRecognizedSpokenText(partial, false)
                    }
                }
            )
        }
    }

    fun stopListeningSession(closeSheet: Boolean = false) {
        isRecognizerActive = false
        if (!isPreview) {
            speechHelper?.stop()
        }
        if (closeSheet) {
            isListeningUiOpen = false
        }
    }

    handleRecognizedSpokenText = { spokenText, isFinal ->
        heardSpokenSample = spokenText
        val extractedDigits = extractPhoneDigitsFromSpokenText(spokenText)
        if (extractedDigits.isNotEmpty()) {
            phoneNumber = extractedDigits
            errorMessage = null
            if (isFinal && extractedDigits.length >= 10) {
                stopListeningSession(closeSheet = true)
            }
        } else if (isFinal) {
            val msg = "نمبر واضح سنائی نہیں دیا، دوبارہ بولیں۔"
            errorMessage = msg
            toggleSpeak(msg, ID_ERROR)
        }
    }

    fun startInAppVoiceRecognition() {
        if (isPreview) {
            heardSpokenSample = "صفر تین سو بارہ..."
            isRecognizerActive = true
            isListeningUiOpen = true
            return
        }

        stopSpeech()
        heardSpokenSample = ""
        isListeningUiOpen = true
        onVoicePhoneClick?.invoke()

        if (speechHelper == null) {
            isRecognizerActive = false
            val msg = "اس فون پر آواز پہچاننے کی سہولت دستیاب نہیں ہے۔"
            errorMessage = msg
            heardSpokenSample = msg
            return
        }

        try {
            stopListeningSession(closeSheet = false)
            isRecognizerActive = true
            speechHelper.startListening()
        } catch (_: Exception) {
            isRecognizerActive = false
            heardSpokenSample = "مائیک شروع نہیں ہو سکا، دوبارہ کوشش کریں۔"
        }
    }

    DisposableEffect(speechHelper, isPreview) {
        onDispose {
            stopListeningSession(closeSheet = true)
            if (!isPreview) {
                speechHelper?.release()
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startInAppVoiceRecognition()
        } else {
            isListeningUiOpen = false
            val msg = "مائیک کی اجازت درکار ہے۔"
            errorMessage = msg
            toggleSpeak(msg, ID_ERROR)
        }
    }

    fun openVoiceListeningUi() {
        if (isPreview) {
            heardSpokenSample = "صفر تین سو بارہ..."
            isRecognizerActive = true
            isListeningUiOpen = true
            return
        }
        val hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasMicPermission) {
            startInAppVoiceRecognition()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(activeAudioId, isPreview) {
        val currentId = activeAudioId ?: return@LaunchedEffect
        if (isPreview) return@LaunchedEffect
        delay(2.8.seconds)
        if (activeAudioId == currentId) {
            activeAudioId = null
        }
    }

    DisposableEffect(activeTts, isPreview) {
        onDispose {
            stopListeningSession(closeSheet = true)
            if (!isPreview) {
                activeTts?.stop()
                if (ttsHelper == null) {
                    activeTts?.shutdown()
                }
            }
        }
    }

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
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .semantics { role = Role.Button }
                            .clickable {
                                stopListeningSession(closeSheet = true)
                                stopSpeech()
                                onBack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = SIGNUP_TITLE,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = SIGNUP_SUBTITLE,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp
                            )
                        }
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
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                stopListeningSession(closeSheet = true)
                                stopSpeech()
                                onSkipWithoutAccount()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            border = BorderStroke(1.2.dp, HeaderBlue),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = SKIP_BUTTON_TEXT,
                                fontSize = 13.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = HeaderBlue,
                                textAlign = TextAlign.Center
                            )
                        }

                        Button(
                            onClick = {
                                val cleaned = phoneNumber.filter { it.isDigit() }
                                if (cleaned.length >= 10) {
                                    stopListeningSession(closeSheet = true)
                                    errorMessage = null
                                    stopSpeech()
                                    onSendCode(cleaned)
                                } else {
                                    val msg = if (cleaned.isEmpty()) {
                                        "موبائل نمبر لکھیں۔"
                                    } else {
                                        "درست موبائل نمبر لکھیں۔"
                                    }
                                    errorMessage = msg
                                    toggleSpeak(msg, ID_ERROR)
                                }
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = SEND_CODE_TEXT,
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
                val isBannerSpeaking = activeAudioId == ID_BANNER
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .semantics { role = Role.Button }
                        .clickable { toggleSpeak(BANNER_TEXT, ID_BANNER) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBannerSpeaking) Color(0xFFD6E7FB) else InstructionBlueBg
                    ),
                    border = BorderStroke(
                        width = if (isBannerSpeaking) 1.5.dp else 1.dp,
                        color = if (isBannerSpeaking) HeaderBlue else InstructionBlueBorder
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(HeaderBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isBannerSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isBannerSpeaking) "Stop audio" else "Audio Instruction",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = BANNER_TEXT,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.Medium,
                            color = DarkText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (errorMessage != null) ErrorRed else CardBorder
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = PHONE_LABEL,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MutedText,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { input ->
                                    phoneNumber = input.filter { it.isDigit() }.take(11)
                                    if (errorMessage != null) errorMessage = null
                                },
                                placeholder = {
                                    Text(
                                        text = PHONE_PLACEHOLDER,
                                        fontSize = 16.sp,
                                        color = Color(0xFF94A3B8),
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Start
                                    )
                                },
                                trailingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(SoftBlueTint)
                                            .semantics { role = Role.Button }
                                            .clickable { openVoiceListeningUi() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mic,
                                            contentDescription = "Speak phone number",
                                            tint = HeaderBlue,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                isError = errorMessage != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HeaderBlue,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = errorMessage.orEmpty(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ErrorRed,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }

                val isNoticeSpeaking = activeAudioId == ID_NOTICE
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .semantics { role = Role.Button }
                        .clickable { toggleSpeak(NOTICE_TEXT, ID_NOTICE) },
                    colors = CardDefaults.cardColors(containerColor = NoticeYellowBg),
                    border = BorderStroke(
                        width = if (isNoticeSpeaking) 1.5.dp else 1.dp,
                        color = if (isNoticeSpeaking) NoticeYellowText else NoticeYellowBorder
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = NoticeYellowText,
                            modifier = Modifier.size(18.dp)
                        )

                        Text(
                            text = NOTICE_TEXT,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = NoticeYellowText,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        if (isListeningUiOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(enabled = false, onClick = {}),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF1F5F9))
                                    .semantics { role = Role.Button }
                                    .clickable { stopListeningSession(closeSheet = true) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close voice input",
                                    tint = DarkText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = if (isRecognizerActive) "سن رہا ہے..." else "آواز سے نمبر بتائیں",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(SoftBlueTint)
                                .semantics { role = Role.Button }
                                .clickable {
                                    if (isRecognizerActive) {
                                        stopListeningSession(closeSheet = false)
                                    } else {
                                        startInAppVoiceRecognition()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(HeaderBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isRecognizerActive) Icons.Default.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isRecognizerActive) "Stop listening" else "Speak now",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = phoneNumber.ifBlank { "بولیں: 03001234567" },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = HeaderBlue,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = heardSpokenSample.ifBlank { "ایک ایک ہندسہ صاف بولیں" },
                            fontSize = 13.sp,
                            color = MutedText,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { stopListeningSession(closeSheet = true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                            ) {
                                Text(
                                    text = "بند کریں",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )
                            }

                            Button(
                                onClick = { startInAppVoiceRecognition() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue)
                            ) {
                                Text(
                                    text = "دوبارہ بولیں",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Sign Up Screen Preview")
@Composable
private fun SignUpScreenPreview() {
    SignUpScreen(
        onBack = {},
        onSendCode = {},
        onSkipWithoutAccount = {}
    )
}
