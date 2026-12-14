package com.sharjeel.e_awaam.ui.citizen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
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
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

private val DFHeaderBlue = Color(0xFF1361BA)
private val DFScreenBg = Color(0xFFF5F8F5)
private val DFSoftBlue = Color(0xFFE8F1FC)
private val DFActiveMicRed = Color(0xFFE53935)

private enum class DynamicVoiceTarget {
    NAME,
    CNIC,
    DISTRICT
}

private enum class FormCategory(
    val urduTitle: String,
    val englishTitle: String,
    val icon: ImageVector
) {
    SUBSIDY("سبسڈی فارم", "Subsidy", Icons.Outlined.AccountBalanceWallet),
    COMPLAINT("شکایت فارم", "Complaint", Icons.AutoMirrored.Outlined.Chat),
    HEALTH("صحت فارم", "Health", Icons.Outlined.FavoriteBorder),
    EDUCATION("تعلیم فارم", "Education", Icons.Outlined.School)
}

private fun speechLocaleFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU,
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> "ur-PK"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-PK"
}

private fun promptTextForTarget(target: DynamicVoiceTarget): String = when (target) {
    DynamicVoiceTarget.NAME -> "اب اپنا نام بولیں"
    DynamicVoiceTarget.CNIC -> "اب اپنا شناختی کارڈ نمبر بولیں"
    DynamicVoiceTarget.DISTRICT -> "اب اپنے ضلع کا نام بولیں"
}

private fun buildExtendedRecognizerIntent(locale: String): Intent =
    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 6000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
    }

private fun mergeSpokenChunks(existing: String, incoming: String): String {
    val cleanExisting = existing.trim()
    val cleanIncoming = incoming.trim()
    if (cleanIncoming.isEmpty()) return cleanExisting
    if (cleanExisting.isEmpty()) return cleanIncoming
    if (cleanIncoming.contains(cleanExisting)) return cleanIncoming
    if (cleanExisting.contains(cleanIncoming)) return cleanExisting
    return "$cleanExisting $cleanIncoming"
}

private fun isDynamicPromptEcho(text: String): Boolean {
    val compact = text.replace(Regex("[\\p{P}\\s]+"), "").lowercase(Locale.ROOT)
    if (compact.isEmpty()) return true
    val promptPhrases = listOf(
        "اباپنانامشناختیکارڈنمبرضلعاورفارمکیقسمبولیں",
        "اباپنانامشناختیکارڈنمبراورضلعنبولیں",
        "اباپنانامشناختیکارڈنمبراورضلع بولیں".replace(" ", ""),
        "اباپنانامبولیں",
        "اباپناشناختیکارڈنمبربولیں",
        "اباپنےضلعکانامبولیں"
    )
    return promptPhrases.any { compact == it || compact.contains(it) }
}

private fun normalizeDigits(input: String): String {
    val digitMap = mapOf(
        '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
        '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9',
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9'
    )
    val wordToDigit = mapOf(
        "صفر" to "0", "زیرو" to "0", "zero" to "0",
        "ایک" to "1", "اک" to "1", "ون" to "1", "one" to "1",
        "دو" to "2", "ٹُو" to "2", "two" to "2",
        "تین" to "3", "تھری" to "3", "three" to "3",
        "چار" to "4", "فور" to "4", "four" to "4",
        "پانچ" to "5", "فائیو" to "5", "five" to "5",
        "چھ" to "6", "سکس" to "6", "six" to "6",
        "سات" to "7", "سیون" to "7", "seven" to "7",
        "آٹھ" to "8", "اٹھ" to "8", "ایٹ" to "8", "eight" to "8",
        "نو" to "9", "نائن" to "9", "nine" to "9"
    )

    val charConverted = buildString(input.length) {
        for (ch in input) {
            append(digitMap[ch] ?: ch)
        }
    }

    return charConverted
        .split(Regex("(\\s+|[،,۔.\\-؟])"))
        .filter { it.isNotBlank() }
        .joinToString(" ") { token ->
            wordToDigit[token.lowercase(Locale.ROOT)] ?: token
        }
}

private fun formatCnic(rawDigits: String): String {
    val digits = normalizeDigits(rawDigits).filter { it.isDigit() }.take(13)
    return buildString {
        digits.forEachIndexed { index, ch ->
            append(ch)
            if (index == 4 || index == 11) {
                append('-')
            }
        }
    }
}

private fun extractCnicDigits(normalizedText: String, currentCnic: String): String? {
    val digitRuns = Regex("\\d+")
        .findAll(normalizedText)
        .map { it.value }
        .toList()

    if (digitRuns.isEmpty()) return null

    val joinedRuns = digitRuns.joinToString("")
    if (joinedRuns.length >= 13) {
        return joinedRuns.take(13)
    }

    val existingDigits = normalizeDigits(currentCnic).filter { it.isDigit() }
    val combined = if (existingDigits.length < 13) {
        (existingDigits + joinedRuns).take(13)
    } else {
        joinedRuns.take(13)
    }

    return if (combined.isNotEmpty() && combined != existingDigits) combined else null
}

private fun extractDistrict(cleaned: String, boundaryWords: Set<String>): String? {
    val districtMarkers = listOf("ضلع", "district", "شہر", "city")
    val tokens = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }

    for (marker in districtMarkers) {
        val markerLower = marker.lowercase(Locale.ROOT)
        val idx = tokens.indexOfFirst { it.lowercase(Locale.ROOT) == markerLower }
        if (idx != -1 && idx + 1 < tokens.size) {
            val afterTokens = tokens.subList(idx + 1, tokens.size)
                .takeWhile { token ->
                    val tLower = token.lowercase(Locale.ROOT)
                    !token.any { it.isDigit() } && tLower !in boundaryWords
                }
            if (afterTokens.isNotEmpty()) {
                return afterTokens.joinToString(" ").trim()
            }
        }
        if (idx > 0) {
            val prevToken = tokens[idx - 1]
            val prevLower = prevToken.lowercase(Locale.ROOT)
            if (!prevToken.any { it.isDigit() } && prevLower !in boundaryWords) {
                return prevToken.trim()
            }
        }
    }
    return null
}

private fun cleanSingleFieldSpoken(target: DynamicVoiceTarget, spokenText: String, currentCnic: String): String {
    val trimmed = spokenText.trim()
    return when (target) {
        DynamicVoiceTarget.CNIC -> {
            val normalized = normalizeDigits(trimmed)
            val digits = extractCnicDigits(normalized, currentCnic)
                ?: normalized.filter { it.isDigit() }.take(13)
            if (digits.isNotEmpty()) formatCnic(digits) else trimmed
        }
        DynamicVoiceTarget.DISTRICT -> {
            val normalized = normalizeDigits(trimmed)
            val cleaned = normalized
                .replace("؟", " ")
                .replace("۔", " ")
                .replace(",", " ")
                .replace("،", " ")
                .replace("-", " ")
                .trim()
            val boundaryWords = setOf(
                "ہے", "ہیں", "میرا", "نام", "ضلع", "district", "شہر", "city",
                "کا", "کی", "کے", "اور", "بولیں", "اب", "اپنا", "اپنے"
            )
            extractDistrict(cleaned, boundaryWords)
                ?: cleaned.split(Regex("\\s+"))
                    .filter { token ->
                        val tLower = token.lowercase(Locale.ROOT)
                        token.isNotBlank() && !token.any { it.isDigit() } && tLower !in boundaryWords
                    }
                    .joinToString(" ")
                    .trim()
        }
        DynamicVoiceTarget.NAME -> {
            val normalized = normalizeDigits(trimmed)
            val cleaned = normalized
                .replace("؟", " ")
                .replace("۔", " ")
                .replace(",", " ")
                .replace("،", " ")
                .replace("-", " ")
                .trim()
            val prefixes = listOf("میرا نام", "نام ہے", "نام", "name is", "name")
            var extracted = cleaned
            for (prefix in prefixes) {
                val idx = cleaned.lowercase(Locale.ROOT).indexOf(prefix)
                if (idx != -1) {
                    val after = cleaned.substring(idx + prefix.length).trim()
                    if (after.isNotBlank()) {
                        extracted = after
                        break
                    }
                }
            }
            val stopWords = setOf("ہے", "ہیں", "کا", "کی", "کے", "اور", "بولیں", "اب", "اپنا", "اپنے")
            extracted.split(Regex("\\s+"))
                .takeWhile { token ->
                    val tLower = token.lowercase(Locale.ROOT)
                    token.isNotBlank() && !token.any { it.isDigit() } && tLower !in stopWords
                }
                .joinToString(" ")
                .trim()
                .ifBlank { trimmed }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicFormsScreen(
    onBack: () -> Unit,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val coroutineScope = rememberCoroutineScope()
    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    DisposableEffect(activeTts) {
        onDispose {
            if (ttsHelper == null && !isPreview) {
                activeTts?.shutdown()
            }
        }
    }

    var selectedCategory by remember { mutableStateOf(FormCategory.SUBSIDY) }
    var nameValue by remember { mutableStateOf("") }
    var cnicValue by remember { mutableStateOf("") }
    var districtValue by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    var showVoiceSheet by remember { mutableStateOf(false) }
    var activeVoiceTarget by remember { mutableStateOf(DynamicVoiceTarget.NAME) }
    var pendingVoiceTarget by remember { mutableStateOf(DynamicVoiceTarget.NAME) }
    var isListening by remember { mutableStateOf(false) }
    var isPromptPlaying by remember { mutableStateOf(false) }
    var liveSpokenText by remember { mutableStateOf("") }
    var startJob by remember { mutableStateOf<Job?>(null) }
    var activeRecognizer by remember { mutableStateOf<SpeechHelper?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun releaseActiveRecognizer() {
        val existingHelper = activeRecognizer
        activeRecognizer = null
        if (existingHelper != null && !isPreview) {
            runCatching { existingHelper.stop() }
            runCatching { existingHelper.release() }
        }
    }

    fun speak(text: String) {
        if (text.isBlank() || isPreview) return
        activeTts?.stop()
        activeTts?.speak(text, selectedLanguage, "DF_${text.hashCode()}")
    }

    fun applySpokenFormData(spokenText: String, target: DynamicVoiceTarget) {
        val trimmed = spokenText.trim()
        if (trimmed.isEmpty() || isDynamicPromptEcho(trimmed)) return
        showSuccess = false
        when (target) {
            DynamicVoiceTarget.NAME -> {
                val cleaned = cleanSingleFieldSpoken(DynamicVoiceTarget.NAME, trimmed, cnicValue)
                if (cleaned.isNotBlank()) nameValue = cleaned
            }
            DynamicVoiceTarget.CNIC -> {
                val cleaned = cleanSingleFieldSpoken(DynamicVoiceTarget.CNIC, trimmed, cnicValue)
                if (cleaned.isNotBlank()) cnicValue = cleaned
            }
            DynamicVoiceTarget.DISTRICT -> {
                val cleaned = cleanSingleFieldSpoken(DynamicVoiceTarget.DISTRICT, trimmed, cnicValue)
                if (cleaned.isNotBlank()) districtValue = cleaned
            }
        }
    }

    val currentApplySpoken by rememberUpdatedState(::applySpokenFormData)
    val currentSpeak by rememberUpdatedState(::speak)
    val currentPromptPlaying by rememberUpdatedState(isPromptPlaying)
    val currentLanguageState by rememberUpdatedState(selectedLanguage)
    val currentTargetState by rememberUpdatedState(activeVoiceTarget)

    fun closeVoiceSheet() {
        startJob?.cancel()
        startJob = null
        isListening = false
        isPromptPlaying = false
        showVoiceSheet = false
        liveSpokenText = ""
        if (!isPreview) {
            activeTts?.stop()
            releaseActiveRecognizer()
        }
    }

    DisposableEffect(activeTts, isPreview) {
        onDispose {
            startJob?.cancel()
            startJob = null
            isListening = false
            isPromptPlaying = false
            if (!isPreview) {
                releaseActiveRecognizer()
                if (ttsHelper == null) {
                    activeTts?.shutdown()
                }
            }
        }
    }

    fun startListeningForTarget(target: DynamicVoiceTarget) {
        if (isPreview) return
        startJob?.cancel()
        releaseActiveRecognizer()
        activeVoiceTarget = target
        showVoiceSheet = true
        liveSpokenText = ""
        isListening = false
        isPromptPlaying = true

        val promptText = promptTextForTarget(target)
        speak(promptText)

        if (!SpeechHelper.isAvailable(context)) {
            isPromptPlaying = false
            speak("اس ڈیوائس پر اسپیچ ریکگنائزر دستیاب نہیں ہے۔")
            return
        }

        val locale = speechLocaleFor(currentLanguageState)
        startJob = coroutineScope.launch {
            delay(1200.milliseconds)
            isPromptPlaying = false
            if (!showVoiceSheet || activeVoiceTarget != target) return@launch
            isListening = true

            try {
                val freshHelper = SpeechHelper(
                    context = context,
                    languageTag = locale,
                    onReady = {
                        if (showVoiceSheet && currentTargetState == target) {
                            isListening = true
                        }
                    },
                    onBeginningOfSpeech = {
                        if (showVoiceSheet && currentTargetState == target) {
                            isListening = true
                        }
                    },
                    onEndOfSpeech = {
                        // Keep open across pauses
                    },
                    onError = { _ ->
                        isListening = false
                        if (!currentPromptPlaying && liveSpokenText.isNotBlank() && !isDynamicPromptEcho(liveSpokenText)) {
                            currentApplySpoken(liveSpokenText, target)
                            closeVoiceSheet()
                            currentSpeak("فارم کی معلومات بھر دی گئی ہیں۔")
                        } else if (!currentPromptPlaying) {
                            currentSpeak("آواز واضح نہیں آئی، دوبارہ کوشش کریں۔")
                        }
                    },
                    onResults = { spokenText ->
                        if (currentPromptPlaying) return@SpeechHelper
                        val candidate = spokenText.trim()
                        if (candidate.isNotEmpty() && !isDynamicPromptEcho(candidate)) {
                            liveSpokenText = mergeSpokenChunks(liveSpokenText, candidate)
                        }
                        if (liveSpokenText.isNotBlank() && !isDynamicPromptEcho(liveSpokenText)) {
                            isListening = false
                            currentApplySpoken(liveSpokenText, target)
                            closeVoiceSheet()
                            currentSpeak("فارم کی معلومات بھر دی گئی ہیں۔")
                        }
                    },
                    onPartialResults = { partial ->
                        if (currentPromptPlaying) return@SpeechHelper
                        val trimmed = partial.trim()
                        if (trimmed.isNotEmpty() && !isDynamicPromptEcho(trimmed)) {
                            liveSpokenText = mergeSpokenChunks(liveSpokenText, trimmed)
                        }
                    }
                )
                activeRecognizer = freshHelper
                freshHelper.startListening()
            } catch (_: Exception) {
                releaseActiveRecognizer()
                isListening = false
                speak("مائیکروفون شروع نہیں ہو سکا۔")
            }
        }
    }

    fun stopListeningInSheet() {
        isListening = false
        if (liveSpokenText.isNotBlank() && !isDynamicPromptEcho(liveSpokenText)) {
            applySpokenFormData(liveSpokenText, activeVoiceTarget)
            closeVoiceSheet()
            speak("فارم کی معلومات بھر دی گئی ہیں۔")
        } else {
            closeVoiceSheet()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingVoiceTarget
        if (granted) {
            startListeningForTarget(target)
        } else {
            showVoiceSheet = false
            speak("آواز سے فارم بھرنے کے لیے مائیکروفون کی اجازت درکار ہے۔")
        }
    }

    fun onVoiceTargetClicked(target: DynamicVoiceTarget) {
        if (isPreview) return
        if (showVoiceSheet && activeVoiceTarget == target && (isListening || isPromptPlaying)) {
            closeVoiceSheet()
            return
        }
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            startListeningForTarget(target)
        } else {
            pendingVoiceTarget = target
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Scaffold(
        containerColor = DFScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DFHeaderBlue)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable {
                            closeVoiceSheet()
                            onBack()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "ڈائنامک فارم",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Dynamic Forms · voice enabled",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        speak("فارم کا زمرہ منتخب کریں اور ہر خانے کے مائیک دبا کر اپنی معلومات بولیں۔")
                    },
                colors = CardDefaults.cardColors(containerColor = DFSoftBlue),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(DFHeaderBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "فارم کی قسم منتخب کریں اور ہر خانے کے مائیک سے اپنی معلومات بولیں۔",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF111812),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
            }

            Text(
                text = "فارم کی قسم منتخب کریں",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111812),
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(textDirection = TextDirection.Rtl)
            )

            FormCategory.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { category ->
                        val isSelected = selectedCategory == category
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedCategory = category
                                    showSuccess = false
                                    speak(category.urduTitle)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) DFSoftBlue else Color.White
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) DFHeaderBlue else Color(0xFFE1E8E2)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = category.englishTitle,
                                    tint = DFHeaderBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = category.urduTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111812),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                                Text(
                                    text = category.englishTitle,
                                    fontSize = 11.sp,
                                    color = Color(0xFF636B64),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = selectedCategory.urduTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DFHeaderBlue,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )

                        val nameMicActive = showVoiceSheet && activeVoiceTarget == DynamicVoiceTarget.NAME && (isListening || isPromptPlaying)
                        OutlinedTextField(
                            value = nameValue,
                            onValueChange = {
                                nameValue = it
                                showSuccess = false
                            },
                            label = {
                                Text(
                                    text = "نام (Full Name)",
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            },
                            leadingIcon = { Icon(Icons.Outlined.Person, null, tint = DFHeaderBlue) },
                            trailingIcon = {
                                IconButton(onClick = { onVoiceTargetClicked(DynamicVoiceTarget.NAME) }) {
                                    Icon(
                                        imageVector = if (nameMicActive) Icons.Default.Mic else Icons.Outlined.Mic,
                                        contentDescription = "Speak Name",
                                        tint = if (nameMicActive) DFActiveMicRed else DFHeaderBlue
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
                        val cnicMicActive = showVoiceSheet && activeVoiceTarget == DynamicVoiceTarget.CNIC && (isListening || isPromptPlaying)
                        OutlinedTextField(
                            value = cnicValue,
                            onValueChange = {
                                cnicValue = formatCnic(it)
                                showSuccess = false
                            },
                            label = {
                                Text(
                                    text = "شناختی کارڈ نمبر (CNIC)",
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            },
                            leadingIcon = { Icon(Icons.Outlined.Badge, null, tint = DFHeaderBlue) },
                            trailingIcon = {
                                IconButton(onClick = { onVoiceTargetClicked(DynamicVoiceTarget.CNIC) }) {
                                    Icon(
                                        imageVector = if (cnicMicActive) Icons.Default.Mic else Icons.Outlined.Mic,
                                        contentDescription = "Speak CNIC",
                                        tint = if (cnicMicActive) DFActiveMicRed else DFHeaderBlue
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(
                                textDirection = TextDirection.Ltr,
                                textAlign = TextAlign.Start
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                        val districtMicActive = showVoiceSheet && activeVoiceTarget == DynamicVoiceTarget.DISTRICT && (isListening || isPromptPlaying)
                        OutlinedTextField(
                            value = districtValue,
                            onValueChange = {
                                districtValue = it
                                showSuccess = false
                            },
                            label = {
                                Text(
                                    text = "ضلع (District)",
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            },
                            leadingIcon = { Icon(Icons.Outlined.LocationOn, null, tint = DFHeaderBlue) },
                            trailingIcon = {
                                IconButton(onClick = { onVoiceTargetClicked(DynamicVoiceTarget.DISTRICT) }) {
                                    Icon(
                                        imageVector = if (districtMicActive) Icons.Default.Mic else Icons.Outlined.Mic,
                                        contentDescription = "Speak District",
                                        tint = if (districtMicActive) DFActiveMicRed else DFHeaderBlue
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
                        if (showSuccess) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32))
                                    Text(
                                        text = "فارم آف لائن محفوظ ہو گیا! انٹرنیٹ ملتے ہی ارسال ہو جائے گا۔",
                                        fontSize = 14.sp,
                                        color = Color(0xFF1B5E20),
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f),
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                if (nameValue.isNotBlank() && cnicValue.isNotBlank()) {
                                    showSuccess = true
                                    speak("فارم آف لائن محفوظ ہو گیا۔ انٹرنیٹ ملتے ہی ارسال ہو جائے گا۔")
                                } else {
                                    speak("براہ کرم نام اور شناختی کارڈ نمبر ضرور بھریں۔")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DFHeaderBlue),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Save, null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "آف لائن محفوظ کریں (Save Offline)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9E7)),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Info, null, tint = Color(0xFF744210))
                    Text(
                        text = "یہ فارم آف لائن بھرا جا سکتا ہے۔ انٹرنیٹ کنیکشن کے بغیر بھی ڈیٹا محفوظ رہتا ہے۔",
                        fontSize = 13.sp,
                        color = Color(0xFF744210),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        if (showVoiceSheet) {
            ModalBottomSheet(
                onDismissRequest = { closeVoiceSheet() },
                sheetState = sheetState,
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF0F3F6))
                                .clickable { closeVoiceSheet() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF1F2937),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = if (isListening) "سن رہا\nہے..." else "آواز سے\nفارم بھریں",
                            fontSize = 20.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.End,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(DFSoftBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(if (isListening) DFActiveMicRed else DFHeaderBlue)
                                .clickable {
                                    if (isListening) {
                                        stopListeningInSheet()
                                    } else {
                                        startListeningForTarget(activeVoiceTarget)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.Stop else Icons.Outlined.Mic,
                                contentDescription = if (isListening) "Stop" else "Mic",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        text = promptTextForTarget(activeVoiceTarget),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DFHeaderBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                    if (liveSpokenText.isNotBlank()) {
                        Text(
                            text = liveSpokenText,
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { closeVoiceSheet() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text(
                                text = "بند کریں",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1F2937),
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (liveSpokenText.isNotBlank() && !isDynamicPromptEcho(liveSpokenText)) {
                                    applySpokenFormData(liveSpokenText, activeVoiceTarget)
                                }
                                startListeningForTarget(activeVoiceTarget)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DFHeaderBlue),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text(
                                text = "دوبارہ بولیں",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DFHeaderBlue,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = { stopListeningInSheet() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DFHeaderBlue),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text(
                                text = "درج کریں",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_7,
    name = "Dynamic Forms Screen Preview"
)
@Composable
internal fun DynamicFormsScreenPreview() {
    DynamicFormsScreen(
        onBack = {},
        selectedLanguage = LanguageTag.URDU,
        ttsHelper = null
    )
}