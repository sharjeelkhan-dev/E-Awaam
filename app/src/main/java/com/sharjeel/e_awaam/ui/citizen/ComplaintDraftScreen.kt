package com.sharjeel.e_awaam.ui.citizen

import android.Manifest
import android.app.Activity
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import com.sharjeel.e_awaam.domain.engine.VoiceAiEngine
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

private val ComplaintBlue = Color(0xFF1361BA)
private val ComplaintBg = Color(0xFFF5F8F5)
private val ComplaintSoftBlue = Color(0xFFE8F1FC)
private val ComplaintActiveRed = Color(0xFFC5221F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintDraftScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isPreview = LocalInspectionMode.current
    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    val departments = listOf("محکمہ زراعت", "واپڈا (بجلی)", "سوئی گیس", "پانی و نکاسی", "محکمہ تعلیم", "صحت")
    val agentPrompt = "محکمہ منتخب کریں اور اپنی شکایت واضح آواز میں بولیں، میں خود بخود لکھ دوں گا۔"

    var department by remember { mutableStateOf("") }
    var complaintText by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    var trackingNo by remember { mutableStateOf("") }

    var showVoiceSheet by remember { mutableStateOf(false) }
    var isAgentSpeaking by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var speechCycle by remember { mutableIntStateOf(0) }
    var liveVoiceText by remember { mutableStateOf("") }
    var voiceBaselineText by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun speak(t: String) {
        if (isPreview || t.isBlank()) return
        activeTts?.stop()
        activeTts?.speak(t, selectedLanguage, "CD_${t.hashCode()}")
    }

    fun isAgentPromptEcho(text: String): Boolean {
        val compact = text.replace(Regex("[\\p{P}\\s]+"), "").lowercase(Locale.ROOT)
        if (compact.isEmpty()) return true
        val promptTokens = listOf(
            "محکمہمنتخب",
            "اپنیشکایت",
            "واضحآواز",
            "میںخودبخود",
            "خودبخودلکھ",
            "لکھدوںگا"
        )
        return promptTokens.any { compact.contains(it) }
    }

    fun detectDepartment(spoken: String): String? = when {
        spoken.contains("زراعت") || spoken.contains("کھاد") || spoken.contains("گندم") -> "محکمہ زراعت"
        spoken.contains("واپڈا") || spoken.contains("بجلی") -> "واپڈا (بجلی)"
        spoken.contains("سوئی") || spoken.contains("گیس") -> "سوئی گیس"
        spoken.contains("پانی") || spoken.contains("نکاسی") || spoken.contains("سیوریج") -> "پانی و نکاسی"
        spoken.contains("تعلیم") || spoken.contains("اسکول") || spoken.contains("وظیفہ") -> "محکمہ تعلیم"
        spoken.contains("صحت") || spoken.contains("ہسپتال") || spoken.contains("ڈاکٹر") -> "صحت"
        else -> null
    }

    fun combineWithBaseline(base: String, spoken: String): String {
        val cleanSpoken = spoken.trim()
        if (cleanSpoken.isEmpty() || isAgentPromptEcho(cleanSpoken)) return base
        val cleanBase = base.trim()
        if (cleanBase.isEmpty()) return cleanSpoken
        if (cleanSpoken.startsWith(cleanBase)) return cleanSpoken
        if (cleanBase.endsWith(cleanSpoken)) return cleanBase
        return "$cleanBase $cleanSpoken"
    }

    val currentLanguage by rememberUpdatedState(selectedLanguage)
    val currentSpeak by rememberUpdatedState(::speak)

    fun applyUserSpokenText(spoken: String, isFinal: Boolean) {
        if (isAgentSpeaking || isAgentPromptEcho(spoken)) return
        val matchedDept = detectDepartment(spoken)
        if (matchedDept != null && department.isEmpty()) {
            department = matchedDept
        }
        liveVoiceText = spoken.trim()
        complaintText = combineWithBaseline(voiceBaselineText, spoken)
        if (isFinal) {
            voiceBaselineText = complaintText.trim()
        }
    }

    val localeStr = when (selectedLanguage) {
        LanguageTag.URDU, LanguageTag.PUNJABI, LanguageTag.SARAIKI -> "ur-PK"
        LanguageTag.SINDHI -> "sd-PK"
        LanguageTag.PASHTO -> "ps-PK"
    }

    val speechHelper = remember(context, isPreview, selectedLanguage) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = localeStr,
                onReady = {
                    if (showVoiceSheet && !isAgentSpeaking) {
                        isListening = true
                    }
                },
                onBeginningOfSpeech = {
                    if (showVoiceSheet && !isAgentSpeaking) {
                        isListening = true
                    }
                },
                onEndOfSpeech = {
                    isListening = false
                },
                onError = { _ ->
                    isListening = false
                    if (showVoiceSheet && liveVoiceText.isBlank()) {
                        currentSpeak("آواز واضح نہیں آئی، دوبارہ بولیں۔")
                    }
                },
                onResults = { spoken ->
                    isListening = false
                    if (spoken.isNotBlank()) {
                        applyUserSpokenText(spoken, isFinal = true)
                    }
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        applyUserSpokenText(partial, isFinal = false)
                    }
                }
            )
        }
    }

    fun stopAllVoiceActivity() {
        isListening = false
        isAgentSpeaking = false
        speechHelper?.stop()
        if (!isPreview) {
            activeTts?.stop()
        }
    }

    fun closeVoiceSheet() {
        stopAllVoiceActivity()
        showVoiceSheet = false
        liveVoiceText = ""
        voiceBaselineText = ""
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (spoken.isNotBlank()) {
                applyUserSpokenText(spoken, isFinal = true)
            }
        }
        isListening = false
    }

    fun beginUserRecording() {
        if (isPreview || !showVoiceSheet) return
        if (isAgentSpeaking) {
            isAgentSpeaking = false
            activeTts?.stop()
        }
        voiceBaselineText = complaintText.trim()
        liveVoiceText = ""
        isListening = true

        if (speechHelper != null) {
            try {
                speechHelper.startListening()
            } catch (_: Exception) {
                try {
                    systemSpeechLauncher.launch(SpeechHelper.createSystemSpeechIntent(context, localeStr))
                } catch (_: Exception) {
                    isListening = false
                    currentSpeak("مائیکروفون شروع نہیں ہو سکا۔")
                }
            }
        } else {
            try {
                systemSpeechLauncher.launch(SpeechHelper.createSystemSpeechIntent(context, localeStr))
            } catch (_: Exception) {
                isListening = false
                currentSpeak("مائیکروفون دستیاب نہیں ہے۔")
            }
        }
    }

    LaunchedEffect(showVoiceSheet, isAgentSpeaking, speechCycle) {
        if (showVoiceSheet && isAgentSpeaking && !isPreview) {
            delay(4600L.milliseconds)
            if (showVoiceSheet && isAgentSpeaking) {
                isAgentSpeaking = false
                beginUserRecording()
            }
        }
    }

    fun startAgentThenRecord() {
        if (isPreview) return
        stopAllVoiceActivity()
        showVoiceSheet = true
        liveVoiceText = ""
        voiceBaselineText = complaintText.trim()

        if (activeTts == null) {
            beginUserRecording()
            return
        }

        isAgentSpeaking = true
        speechCycle += 1
        activeTts.speak(agentPrompt, currentLanguage, "CD_GUIDE_${System.currentTimeMillis()}")
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startAgentThenRecord()
        } else {
            showVoiceSheet = false
            currentSpeak("شکایت بولنے کے لیے مائیکروفون کی اجازت درکار ہے۔")
        }
    }

    fun onMicButtonClick() {
        if (isPreview) return
        if (showVoiceSheet && (isListening || isAgentSpeaking)) {
            stopAllVoiceActivity()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startAgentThenRecord()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(speechHelper, activeTts, isPreview) {
        onDispose {
            stopAllVoiceActivity()
            speechHelper?.release()
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }

    Scaffold(
        containerColor = ComplaintBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ComplaintBlue)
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
                        text = "شکایت مسودہ",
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
                        text = "Offline Complaint Draft",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        speak("آف لائن شکایت مسودہ۔انٹرنیٹ ملتے ہی خودکار ارسال ہو گا اور ٹریکنگ نمبر ملے گا۔")
                    },
                colors = CardDefaults.cardColors(containerColor = ComplaintSoftBlue),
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
                            .background(ComplaintBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Listen",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "آف لائن شکایت مسودہ۔ انٹرنیٹ ملتے ہی خودکار ارسال ہو گا اور ٹریکنگ نمبر ملے گا۔",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF111812),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
            }

            if (!saved) {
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
                                text = "محکمہ منتخب کریں",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ComplaintBlue,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth(),
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )

                            departments.chunked(2).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    row.forEach { dept ->
                                        FilterChip(
                                            selected = department == dept,
                                            onClick = {
                                                department = dept
                                                speak(dept)
                                            },
                                            label = {
                                                Text(
                                                    text = dept,
                                                    fontSize = 13.sp,
                                                    textAlign = TextAlign.Start,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                                )
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ComplaintBlue,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }

                            OutlinedTextField(
                                value = complaintText,
                                onValueChange = { complaintText = it },
                                label = {
                                    Text(
                                        text = "شکایت کی تفصیل لکھیں یا بولیں",
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth(),
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                },
                                textStyle = TextStyle(
                                    textDirection = TextDirection.Rtl,
                                    textAlign = TextAlign.Start,
                                    lineHeight = 22.sp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp),
                                maxLines = 6,
                                shape = RoundedCornerShape(12.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val micTint = if (showVoiceSheet && isListening) ComplaintActiveRed else ComplaintBlue
                                OutlinedButton(
                                    onClick = { onMicButtonClick() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, micTint),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showVoiceSheet && isListening) Icons.Default.Mic else Icons.Outlined.Mic,
                                        contentDescription = "Speak Complaint",
                                        tint = micTint
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "بولیں",
                                        color = micTint,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (complaintText.isNotBlank()) {
                                            val deptName = department.ifEmpty { "متعلقہ محکمہ" }
                                            scope.launch {
                                                val formatted = VoiceAiEngine.getInstance(context)
                                                    .draftOfficialComplaintWithAi(
                                                        deptName,
                                                        complaintText,
                                                        selectedLanguage
                                                    )
                                                if (formatted.isNotBlank()) {
                                                    complaintText = formatted
                                                    speak("Firebase AI کی مدد سے شکایت کی باقاعدہ ڈرافٹنگ مکمل ہو گئی۔")
                                                } else {
                                                    complaintText = buildString {
                                                        appendLine("بخدمت جناب افسرِ اعلیٰ، $deptName")
                                                        appendLine("عنوان: شہری شکایت برائے فوری کارروائی")
                                                        appendLine()
                                                        appendLine("جنابِ عالی!")
                                                        appendLine("گزارش ہے کہ مندرجہ ذیل مسئلے پر فوری توجہ اور حل درکار ہے:")
                                                        appendLine(complaintText.trim())
                                                        appendLine()
                                                        append("براہِ کرم اس شکایت پر جلد از جلد قانونی کارروائی فرمائیں۔ شکریہ۔")
                                                    }
                                                    speak("آف لائن اسمارٹ ٹیمپلیٹ کے ذریعے باقاعدہ درخواست تیار کر دی گئی ہے۔")
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ComplaintBlue),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text(
                                        text = "AI ڈرافٹ",
                                        color = ComplaintBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1
                                    )
                                }

                                Button(
                                    onClick = {
                                        closeVoiceSheet()
                                        if (department.isNotEmpty() && complaintText.isNotBlank()) {
                                            saved = true
                                            trackingNo = "EA-${System.currentTimeMillis() % 100000}"
                                            speak("شکایت آف لائن محفوظ ہو گئی۔ ٹریکنگ نمبر $trackingNo ہے۔")
                                        } else {
                                            speak("محکمہ اور شکایت کی تفصیل ضرور بھریں۔")
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.8f)
                                        .height(52.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ComplaintBlue),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(6.dp))
                                    Text("محفوظ کریں", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "شکایت محفوظ ہو گئی!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "ٹریکنگ نمبر: $trackingNo",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                        Text(
                            text = "انٹرنیٹ ملتے ہی خودکار ارسال ہو گا۔ یہ نمبر محفوظ کر لیں۔",
                            fontSize = 14.sp,
                            color = Color(0xFF2E7D32),
                            textAlign = TextAlign.Center,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    saved = false
                                    complaintText = ""
                                    department = ""
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ComplaintBlue)
                            ) {
                                Text("نئی شکایت", color = ComplaintBlue, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { onNavigateTo("offline_complaints") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ComplaintBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("شکایت ٹریک کریں", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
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
                            text = when {
                                isAgentSpeaking -> "پہلے ہدایت\nسنیں..."
                                isListening -> "اب آپ کی\nآواز ریکارڈ ہو رہی ہے"
                                else -> "خودکار\nاندراج"
                            },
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
                            .background(ComplaintSoftBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isListening -> ComplaintActiveRed
                                        isAgentSpeaking -> Color(0xFF2E7D32)
                                        else -> ComplaintBlue
                                    }
                                )
                                .clickable {
                                    if (isAgentSpeaking) {
                                        beginUserRecording()
                                    } else if (isListening) {
                                        stopAllVoiceActivity()
                                    } else {
                                        beginUserRecording()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    isListening -> Icons.Default.Stop
                                    isAgentSpeaking -> Icons.AutoMirrored.Filled.VolumeUp
                                    else -> Icons.Outlined.Mic
                                },
                                contentDescription = "Voice Status",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isAgentSpeaking) {
                            agentPrompt
                        } else {
                            "اب اپنی آواز میں شکایت بولیں — فارم خود بخود بھر جائے گا"
                        },
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = ComplaintBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    if (liveVoiceText.isNotBlank()) {
                        Text(
                            text = "آپ کی آواز سے درج: $liveVoiceText",
                            fontSize = 14.sp,
                            color = Color(0xFF1B5E20),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { closeVoiceSheet() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(
                                text = "بند کریں",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1F2937),
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = { startAgentThenRecord() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ComplaintBlue),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(
                                text = "دوبارہ بولیں",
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

@Preview(showBackground = true, showSystemUi = true, device = Devices.PIXEL_7, name = "Complaint Draft Screen Preview")
@Composable
internal fun ComplaintDraftScreenPreview() {
    ComplaintDraftScreen(onBack = {}, selectedLanguage = LanguageTag.URDU, ttsHelper = null)
}
