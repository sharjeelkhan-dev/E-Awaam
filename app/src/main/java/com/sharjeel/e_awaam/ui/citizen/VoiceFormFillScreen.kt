package com.sharjeel.e_awaam.ui.citizen

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.SpeechHelper
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val VoiceFormHeaderBlue = Color(0xFF1361BA)
private val VoiceFormBg = Color(0xFFF5F8F5)
private val ActiveMicRed = Color(0xFFE53935)
private val VoiceScrimColor = Color(0x88000000)

private enum class VoiceFormField {
    NAME,
    CNIC,
    DISTRICT,
    DETAILS
}

private val spokenDigitMap: Map<String, Char> = mapOf(
    "صفر" to '0', "زیرو" to '0',
    "ایک" to '1', "اک" to '1', "ون" to '1',
    "دو" to '2', "ٹو" to '2',
    "تین" to '3', "تھری" to '3',
    "چار" to '4', "فور" to '4',
    "پانچ" to '5', "فائیو" to '5', "فائو" to '5',
    "چھ" to '6', "چھے" to '6', "سکس" to '6',
    "سات" to '7', "سیون" to '7',
    "آٹھ" to '8', "اٹھ" to '8', "ایٹ" to '8',
    "نو" to '9', "نائن" to '9',
    "zero" to '0', "oh" to '0',
    "one" to '1',
    "two" to '2',
    "three" to '3',
    "four" to '4',
    "five" to '5',
    "six" to '6',
    "seven" to '7',
    "eight" to '8',
    "nine" to '9'
)

private fun normalizeCnicSpoken(input: String): String {
    val digits = StringBuilder(13)

    val normalizedChars = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                else -> append(ch)
            }
        }
    }

    val tokenBuffer = StringBuilder()
    fun flushToken() {
        if (tokenBuffer.isEmpty()) return
        val token = tokenBuffer.toString().lowercase().trim('-', ' ', '،', '.')
        spokenDigitMap[token]?.let { mapped ->
            if (digits.length < 13) digits.append(mapped)
        }
        tokenBuffer.clear()
    }

    for (ch in normalizedChars) {
        when {
            ch.isDigit() -> {
                flushToken()
                if (digits.length < 13) digits.append(ch)
            }
            ch.isLetter() -> tokenBuffer.append(ch)
            else -> flushToken()
        }
    }
    flushToken()

    return buildString {
        digits.forEachIndexed { index, c ->
            if (index == 5 || index == 12) append('-')
            append(c)
        }
    }
}

private fun voiceFormLocale(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU,
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> "ur-PK"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-PK"
}

private fun spokenPromptForField(field: VoiceFormField): String = when (field) {
    VoiceFormField.NAME -> "اب اپنا نام بولیں"
    VoiceFormField.CNIC -> "اب اپنا شناختی کارڈ نمبر بولیں"
    VoiceFormField.DISTRICT -> "اب اپنے ضلع کا نام بولیں"
    VoiceFormField.DETAILS -> "اب اپنی تفصیل بولیں"
}

private fun visualPromptForField(field: VoiceFormField): String = when (field) {
    VoiceFormField.NAME -> "اب اپنا نام بولیں"
    VoiceFormField.CNIC -> "اب اپنا شناختی کارڈ نمبر بولیں"
    VoiceFormField.DISTRICT -> "اب اپنے ضلع کا نام بولیں"
    VoiceFormField.DETAILS -> "اب اپنی تفصیل بولیں"
}

private fun isSystemPromptText(text: String, field: VoiceFormField): Boolean {
    val compact = text.replace(Regex("[\\p{P}\\s]+"), "").lowercase()
    if (compact.isEmpty()) return true

    val fieldSpecificPrompts = when (field) {
        VoiceFormField.NAME -> listOf("اباپنانامبولیں", "اباپناپورانامبولیں", "اپنانامبولیں")
        VoiceFormField.CNIC -> listOf("اباپناشناختیکارڈنمبر بولیں".replace(" ", ""), "شناختیکارڈنمبربولیں")
        VoiceFormField.DISTRICT -> listOf("اباپنےضلعکانامبولیں", "اپنےضلعکانامبولیں", "ضلعکانامبولیں")
        VoiceFormField.DETAILS -> listOf("اباپنیتفصیلبولیں", "اپنیتفصیلبولیں", "تفصیلبولیں")
    }

    if (fieldSpecificPrompts.any { compact == it || compact.contains(it) }) {
        return true
    }

    val tokens = text.trim().lowercase().split(Regex("[\\p{P}\\s]+")).filter { it.isNotBlank() }
    val boilerplateTokens = setOf("اب", "اپنا", "اپنے", "کا", "نام", "نمبر", "بولیں")
    return tokens.isNotEmpty() && tokens.all { it in boilerplateTokens }
}

private fun speechErrorMessageUrdu(errorCode: Int): String = when (errorCode) {
    SpeechRecognizer.ERROR_AUDIO -> "مائیک آڈیو میں مسئلہ ہے، دوبارہ کوشش کریں"
    SpeechRecognizer.ERROR_CLIENT -> "سپیچ سروس مصروف ہے، دوبارہ دبائیں"
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "مائیک کی اجازت درکار ہے"
    SpeechRecognizer.ERROR_NETWORK,
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "انٹرنیٹ یا وائس پیک کا مسئلہ ہے، دوبارہ بولیں"
    SpeechRecognizer.ERROR_NO_MATCH,
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "آواز سنائی نہیں دی، واضح بولیں"
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "وائس ریکگنیشن پہلے سے مصروف ہے"
    SpeechRecognizer.ERROR_SERVER -> "وائس سرور کا مسئلہ ہے، دوبارہ بولیں"
    else -> "بات سمجھ نہیں آئی، دوبارہ بولیں"
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun VoiceFormFillScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val coroutineScope = rememberCoroutineScope()
    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    var nameValue by remember { mutableStateOf("") }
    var cnicValue by remember { mutableStateOf("") }
    var districtValue by remember { mutableStateOf("") }
    var complaintText by remember { mutableStateOf("") }

    val nameHistory = remember { mutableStateListOf<String>() }
    val cnicHistory = remember { mutableStateListOf<String>() }
    val districtHistory = remember { mutableStateListOf<String>() }
    val detailsHistory = remember { mutableStateListOf<String>() }

    var activeSheetField by remember { mutableStateOf<VoiceFormField?>(null) }
    var isListening by remember { mutableStateOf(false) }
    var isPromptPlaying by remember { mutableStateOf(false) }
    var heardSpokenText by remember { mutableStateOf<String?>(null) }
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }
    var pendingField by remember { mutableStateOf<VoiceFormField?>(null) }
    var saved by remember { mutableStateOf(false) }
    var startJob by remember { mutableStateOf<Job?>(null) }
    var currentRecognizer by remember { mutableStateOf<SpeechHelper?>(null) }

    fun releaseActiveRecognizer() {
        val existing = currentRecognizer
        currentRecognizer = null
        if (existing != null && !isPreview) {
            runCatching { existing.stop() }
            runCatching { existing.release() }
        }
    }

    fun recordHistory(targetList: MutableList<String>, value: String) {
        if (value.isBlank()) return
        targetList.remove(value)
        targetList.add(0, value)
        if (targetList.size > 5) {
            targetList.removeAt(targetList.lastIndex)
        }
    }

    fun speak(text: String) {
        if (text.isBlank() || isPreview) return
        activeTts?.stop()
        activeTts?.speak(text, selectedLanguage, "VFF_${text.hashCode()}")
    }

    fun fieldLabelUrdu(field: VoiceFormField): String = when (field) {
        VoiceFormField.NAME -> "نام"
        VoiceFormField.CNIC -> "شناختی کارڈ"
        VoiceFormField.DISTRICT -> "ضلع"
        VoiceFormField.DETAILS -> "تفصیل"
    }

    fun applyUserSpokenValue(field: VoiceFormField, rawValue: String) {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty() || isSystemPromptText(trimmed, field)) return
        val cleaned = if (field == VoiceFormField.CNIC) {
            normalizeCnicSpoken(trimmed).ifBlank { trimmed }
        } else {
            trimmed
        }
        saved = false
        when (field) {
            VoiceFormField.NAME -> {
                nameValue = cleaned
                recordHistory(nameHistory, cleaned)
            }
            VoiceFormField.CNIC -> {
                cnicValue = cleaned
                recordHistory(cnicHistory, cleaned)
            }
            VoiceFormField.DISTRICT -> {
                districtValue = cleaned
                recordHistory(districtHistory, cleaned)
            }
            VoiceFormField.DETAILS -> {
                complaintText = cleaned
                recordHistory(detailsHistory, cleaned)
            }
        }
    }

    fun shouldShowSuggestionsFor(field: VoiceFormField): Boolean {
        val hasName = nameValue.isNotBlank()
        val hasCnic = cnicValue.isNotBlank()
        val hasDistrict = districtValue.isNotBlank()
        return when (field) {
            VoiceFormField.NAME -> hasCnic && nameHistory.isNotEmpty()
            VoiceFormField.CNIC -> hasName && cnicHistory.isNotEmpty()
            VoiceFormField.DISTRICT -> hasCnic && districtHistory.isNotEmpty()
            VoiceFormField.DETAILS -> hasDistrict && detailsHistory.isNotEmpty()
        }
    }

    fun suggestionsFor(field: VoiceFormField): List<String> {
        if (!shouldShowSuggestionsFor(field)) return emptyList()
        return when (field) {
            VoiceFormField.NAME -> nameHistory.filter { it != nameValue }
            VoiceFormField.CNIC -> cnicHistory.filter { it != cnicValue }
            VoiceFormField.DISTRICT -> districtHistory.filter { it != districtValue }
            VoiceFormField.DETAILS -> detailsHistory.filter { it != complaintText }
        }
    }

    val currentActiveField by rememberUpdatedState(activeSheetField)
    val currentLanguageState by rememberUpdatedState(selectedLanguage)
    val currentPromptPlaying by rememberUpdatedState(isPromptPlaying)

    fun closeVoiceSheet(stopRecognizer: Boolean = true) {
        startJob?.cancel()
        startJob = null
        isListening = false
        isPromptPlaying = false
        activeSheetField = null
        heardSpokenText = null
        voiceStatusMessage = null
        if (!isPreview) {
            activeTts?.stop()
            if (stopRecognizer) {
                releaseActiveRecognizer()
            }
        }
    }

    fun applySelectedOrManualText(field: VoiceFormField, spoken: String) {
        val cleaned = spoken.trim()
        isListening = false
        if (cleaned.isNotEmpty() && !isSystemPromptText(cleaned, field)) {
            releaseActiveRecognizer()
            applyUserSpokenValue(field, cleaned)
            val confirmMsg = "${fieldLabelUrdu(field)} درج ہو گیا ہے۔"
            activeSheetField = null
            heardSpokenText = null
            voiceStatusMessage = null
            speak(confirmMsg)
        } else {
            heardSpokenText = null
            voiceStatusMessage = visualPromptForField(field)
        }
    }

    DisposableEffect(activeTts, ttsHelper, isPreview) {
        onDispose {
            startJob?.cancel()
            startJob = null
            isListening = false
            isPromptPlaying = false
            activeSheetField = null
            heardSpokenText = null
            voiceStatusMessage = null
            if (!isPreview) {
                releaseActiveRecognizer()
                if (ttsHelper == null) {
                    activeTts?.shutdown()
                }
            }
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        val target = currentActiveField
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (target != null) {
                applySelectedOrManualText(target, spoken)
            }
        } else if (target != null) {
            heardSpokenText = null
            voiceStatusMessage = visualPromptForField(target)
        }
    }

    fun startVoiceForField(field: VoiceFormField) {
        if (isPreview) return
        startJob?.cancel()
        releaseActiveRecognizer()
        activeSheetField = field
        isListening = false
        isPromptPlaying = true
        heardSpokenText = null
        voiceStatusMessage = visualPromptForField(field)
        speak(spokenPromptForField(field))

        val locale = voiceFormLocale(currentLanguageState)

        startJob = coroutineScope.launch {
            delay(1200.milliseconds)
            isPromptPlaying = false
            if (activeSheetField != field) return@launch
            isListening = true

            if (SpeechHelper.isAvailable(context)) {
                try {
                    val freshHelper = SpeechHelper(
                        context = context,
                        languageTag = locale,
                        onReady = {
                            if (currentActiveField == field) {
                                isListening = true
                                voiceStatusMessage = visualPromptForField(field)
                            }
                        },
                        onBeginningOfSpeech = {
                            if (currentActiveField == field) {
                                isListening = true
                            }
                        },
                        onEndOfSpeech = {
                            isListening = false
                        },
                        onError = { errorCode ->
                            isListening = false
                            if (currentActiveField == field && !currentPromptPlaying) {
                                heardSpokenText = null
                                voiceStatusMessage = "${speechErrorMessageUrdu(errorCode)} · ${visualPromptForField(field)}"
                            }
                        },
                        onResults = { spokenText ->
                            isListening = false
                            if (currentActiveField != field || currentPromptPlaying) return@SpeechHelper
                            val candidate = spokenText.trim().ifBlank { heardSpokenText.orEmpty().trim() }
                            if (candidate.isNotEmpty() && !isSystemPromptText(candidate, field)) {
                                releaseActiveRecognizer()
                                applyUserSpokenValue(field, candidate)
                                val confirmMsg = "${fieldLabelUrdu(field)} درج ہو گیا ہے۔"
                                activeSheetField = null
                                heardSpokenText = null
                                voiceStatusMessage = null
                                speak(confirmMsg)
                            } else {
                                heardSpokenText = null
                                voiceStatusMessage = visualPromptForField(field)
                            }
                        },
                        onPartialResults = { partial ->
                            if (currentActiveField != field || currentPromptPlaying) return@SpeechHelper
                            val trimmed = partial.trim()
                            if (trimmed.isNotEmpty() && !isSystemPromptText(trimmed, field)) {
                                heardSpokenText = if (field == VoiceFormField.CNIC) {
                                    normalizeCnicSpoken(trimmed).ifBlank { trimmed }
                                } else {
                                    trimmed
                                }
                            }
                        }
                    )
                    currentRecognizer = freshHelper
                    freshHelper.startListening()
                } catch (_: Exception) {
                    releaseActiveRecognizer()
                    try {
                        systemSpeechLauncher.launch(SpeechHelper.createSystemSpeechIntent(context, locale))
                    } catch (_: Exception) {
                        isListening = false
                        voiceStatusMessage = "مائیک شروع نہیں ہو سکا · ${visualPromptForField(field)}"
                    }
                }
            } else {
                try {
                    systemSpeechLauncher.launch(SpeechHelper.createSystemSpeechIntent(context, locale))
                } catch (_: Exception) {
                    isListening = false
                    voiceStatusMessage = "مائیک شروع نہیں ہو سکا · ${visualPromptForField(field)}"
                }
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val field = pendingField
        pendingField = null
        if (granted && field != null) {
            startVoiceForField(field)
        } else if (field != null) {
            activeSheetField = field
            isListening = false
            voiceStatusMessage = "مائیک کی اجازت درکار ہے · ${visualPromptForField(field)}"
        }
    }

    fun onFieldMicClick(field: VoiceFormField) {
        if (isPreview) return
        if (activeSheetField == field && (isListening || isPromptPlaying)) {
            closeVoiceSheet(stopRecognizer = true)
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startVoiceForField(field)
        } else {
            pendingField = field
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val titleText = when (selectedLanguage) {
        LanguageTag.SINDHI -> "آوازي فارم"
        LanguageTag.PASHTO -> "غږیز فورم"
        else -> "آوازی فارم"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = VoiceFormBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VoiceFormHeaderBlue)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = titleText,
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Text(
                                text = "Voice Form Fill",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Start
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable {
                                    closeVoiceSheet(stopRecognizer = true)
                                    onBack()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Back",
                                tint = Color.White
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
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            speak("آواز سے فارم بھریں۔ ہر خانے کے مائیک سے بول کر معلومات درج کریں")
                        },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F1FC)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(VoiceFormHeaderBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "آواز سے فارم بھریں۔ ہر خانے کے مائیک سے بول کر معلومات درج کریں۔",
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = Color(0xFF111812),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            OutlinedTextField(
                                value = nameValue,
                                onValueChange = {
                                    saved = false
                                    nameValue = it
                                },
                                label = {
                                    Text(
                                        text = "نام",
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth(),
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                },
                                trailingIcon = {
                                    val fieldActive = activeSheetField == VoiceFormField.NAME && (isListening || isPromptPlaying)
                                    IconButton(onClick = { onFieldMicClick(VoiceFormField.NAME) }) {
                                        Icon(
                                            imageVector = if (fieldActive) Icons.Default.Mic else Icons.Outlined.Mic,
                                            contentDescription = "Speak Name",
                                            tint = if (fieldActive) ActiveMicRed else VoiceFormHeaderBlue
                                        )
                                    }
                                },
                                textStyle = TextStyle(
                                    textDirection = TextDirection.Rtl,
                                    textAlign = TextAlign.Start
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = cnicValue,
                                onValueChange = {
                                    saved = false
                                    cnicValue = it
                                },
                                label = {
                                    Text(
                                        text = "شناختی کارڈ",
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth(),
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                },
                                trailingIcon = {
                                    val fieldActive = activeSheetField == VoiceFormField.CNIC && (isListening || isPromptPlaying)
                                    IconButton(onClick = { onFieldMicClick(VoiceFormField.CNIC) }) {
                                        Icon(
                                            imageVector = if (fieldActive) Icons.Default.Mic else Icons.Outlined.Mic,
                                            contentDescription = "Speak CNIC",
                                            tint = if (fieldActive) ActiveMicRed else VoiceFormHeaderBlue
                                        )
                                    }
                                },
                                textStyle = TextStyle(
                                    textDirection = TextDirection.Rtl,
                                    textAlign = TextAlign.Start
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = districtValue,
                                onValueChange = {
                                    saved = false
                                    districtValue = it
                                },
                                label = {
                                    Text(
                                        text = "ضلع",
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth(),
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                },
                                trailingIcon = {
                                    val fieldActive = activeSheetField == VoiceFormField.DISTRICT && (isListening || isPromptPlaying)
                                    IconButton(onClick = { onFieldMicClick(VoiceFormField.DISTRICT) }) {
                                        Icon(
                                            imageVector = if (fieldActive) Icons.Default.Mic else Icons.Outlined.Mic,
                                            contentDescription = "Speak District",
                                            tint = if (fieldActive) ActiveMicRed else VoiceFormHeaderBlue
                                        )
                                    }
                                },
                                textStyle = TextStyle(
                                    textDirection = TextDirection.Rtl,
                                    textAlign = TextAlign.Start
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = complaintText,
                                onValueChange = {
                                    saved = false
                                    complaintText = it
                                },
                                label = {
                                    Text(
                                        text = "تفصیل",
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth(),
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                },
                                trailingIcon = {
                                    val fieldActive = activeSheetField == VoiceFormField.DETAILS && (isListening || isPromptPlaying)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .padding(top = 6.dp),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        IconButton(onClick = { onFieldMicClick(VoiceFormField.DETAILS) }) {
                                            Icon(
                                                imageVector = if (fieldActive) Icons.Default.Mic else Icons.Outlined.Mic,
                                                contentDescription = "Speak Details",
                                                tint = if (fieldActive) ActiveMicRed else VoiceFormHeaderBlue
                                            )
                                        }
                                    }
                                },
                                textStyle = TextStyle(
                                    textDirection = TextDirection.Rtl,
                                    textAlign = TextAlign.Start
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp),
                                shape = RoundedCornerShape(12.dp),
                                maxLines = 4
                            )
                        }

                        Button(
                            onClick = {
                                closeVoiceSheet(stopRecognizer = true)
                                if (nameValue.isNotBlank()) recordHistory(nameHistory, nameValue.trim())
                                if (cnicValue.isNotBlank()) recordHistory(cnicHistory, cnicValue.trim())
                                if (districtValue.isNotBlank()) recordHistory(districtHistory, districtValue.trim())
                                if (complaintText.isNotBlank()) recordHistory(detailsHistory, complaintText.trim())
                                saved = true
                                speak("فارم کامیابی سے محفوظ ہو گیا! انٹرنیٹ ملتے ہی ارسال ہو گا۔")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VoiceFormHeaderBlue),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "محفوظ کریں",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                    }
                }

                if (saved) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "فارم کامیابی سے محفوظ ہو گیا! انٹرنیٹ ملتے ہی ارسال ہو گا۔",
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = Color(0xFF1B5E20),
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f),
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                    }
                }
            }
        }

        val currentTarget = activeSheetField
        if (currentTarget != null) {
            VoiceFormListeningBottomOverlay(
                fieldLabel = fieldLabelUrdu(currentTarget),
                selectedLanguage = selectedLanguage,
                isListening = isListening,
                heardSpokenText = heardSpokenText,
                statusText = voiceStatusMessage ?: visualPromptForField(currentTarget),
                suggestions = suggestionsFor(currentTarget),
                onClose = { closeVoiceSheet(stopRecognizer = true) },
                onRetry = { startVoiceForField(currentTarget) },
                onSelectSuggestion = { suggestion -> applySelectedOrManualText(currentTarget, suggestion) }
            )
        }
    }
}

@Composable
private fun VoiceFormListeningBottomOverlay(
    fieldLabel: String,
    selectedLanguage: LanguageTag,
    isListening: Boolean,
    heardSpokenText: String?,
    statusText: String,
    suggestions: List<String>,
    onClose: () -> Unit,
    onRetry: () -> Unit,
    onSelectSuggestion: (String) -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "voiceFormMicPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening) 1.12f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voiceFormMicScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoiceScrimColor)
            .clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .clickable(enabled = false, onClick = {}),
            color = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD0D7D1))
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF111812)
                        )
                    }

                    Text(
                        text = "$fieldLabel · ${selectedLanguage.nativeName}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF636B64),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(if (isListening) ActiveMicRed else VoiceFormHeaderBlue)
                        .clickable { onRetry() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Mic else Icons.Outlined.Mic,
                        contentDescription = "Mic Voice",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = statusText,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111812),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )

                if (!heardSpokenText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "“$heardSpokenText”",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = VoiceFormHeaderBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }

                if (suggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        suggestions.forEach { suggestion ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onSelectSuggestion(suggestion) },
                                color = Color(0xFFE8F1FC),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, VoiceFormHeaderBlue.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = suggestion,
                                    fontSize = 13.sp,
                                    color = VoiceFormHeaderBlue,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Voice Form Fill Screen")
@Composable
private fun VoiceFormFillScreenPreview() {
    VoiceFormFillScreen(
        onBack = {},
        onNavigateTo = {},
        selectedLanguage = LanguageTag.URDU
    )
}