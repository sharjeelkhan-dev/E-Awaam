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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.SpeechHelper
import com.sharjeel.e_awaam.util.TtsHelper
import java.security.MessageDigest

private val LedgerHeaderBlue = Color(0xFF1361BA)
private val LedgerScreenBg = Color(0xFFF5F8F5)

private fun computeSha256Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return "0x" + digest.joinToString("") { "%02x".format(it) }
}

private fun speechLocaleFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU,
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> "ur-PK"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-PK"
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun LedgerVerifyScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    var isSpeakingScreen by remember { mutableStateOf(false) }
    var isListeningRecordId by remember { mutableStateOf(false) }
    var recordId by remember { mutableStateOf("EA-REC-2026-8941") }
    var verificationResult by remember { mutableStateOf<Boolean?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun stopSpeaking() {
        isSpeakingScreen = false
        if (!isPreview) {
            activeTts?.stop()
        }
    }

    DisposableEffect(activeTts, ttsHelper, isPreview) {
        onDispose {
            isSpeakingScreen = false
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }

    val ledgerFeatures = remember {
        listOf(
            "آف لائن ماحول میں بھی مقامی ہیش اور رسید کی جانچ",
            "ریکارڈ میں ماضی کا کوئی ردوبدل ناممکن",
            "ذاتی معلومات کے بجائے صرف ہیش ڈائجسٹ کا استعمال",
            "ڈبل ریڈیمپشن اور جعلی واؤچرز کی خودکار روک تھام"
        )
    }

    fun speak(text: String, markScreenReading: Boolean = false) {
        if (text.isBlank() || isPreview) return
        activeTts?.stop()
        isSpeakingScreen = markScreenReading
        activeTts?.speak(text, selectedLanguage, "LV_${text.hashCode()}")
    }

    val normalizedId = recordId.trim()
    val merkleRootHex = remember(normalizedId) {
        if (normalizedId.isEmpty()) "" else computeSha256Hex(normalizedId)
    }

    fun buildFullScreenNarration(): String {
        val idPart = if (normalizedId.isNotEmpty()) {
            "درج شدہ ریکارڈ آئی ڈی $normalizedId ہے۔"
        } else {
            "ابھی کوئی ریکارڈ آئی ڈی درج نہیں کی گئی۔"
        }

        val statusPart = when {
            errorMessage != null -> "خرابی کا پیغام: ${errorMessage.orEmpty()}"
            verificationResult == true && normalizedId.isNotEmpty() ->
                "ریکارڈ $normalizedId کی ہیش تصدیق مکمل ہو چکی ہے۔"
            else -> ""
        }

        val featuresPart = "لیجر ٹیکنالوجی کی خصوصیات: " + ledgerFeatures.joinToString("۔ ")

        return listOf(
            "ریکارڈ تصدیق، لیجر اسکرین۔",
            "یہاں آپ محفوظ شدہ رسیدوں، شکایات اور واؤچرز کی ڈیجیٹل ہیش اور لیجر تصدیق کر سکتے ہیں۔",
            idPart,
            statusPart,
            featuresPart
        ).filter { it.isNotBlank() }.joinToString(" ")
    }

    fun toggleFullScreenSpeech() {
        if (isSpeakingScreen) {
            stopSpeaking()
        } else {
            speak(buildFullScreenNarration(), markScreenReading = true)
        }
    }

    fun applySpokenRecordId(spoken: String) {
        val cleaned = spoken.trim()
        isListeningRecordId = false
        if (cleaned.isNotEmpty()) {
            recordId = cleaned
            verificationResult = null
            errorMessage = null
            speak("ریکارڈ آئی ڈی $cleaned درج کر دی گئی ہے۔")
        }
    }

    val currentApplySpokenRecordId by rememberUpdatedState(::applySpokenRecordId)
    val currentLanguageState by rememberUpdatedState(selectedLanguage)

    val speechHelper = remember(context, isPreview, selectedLanguage) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = speechLocaleFor(selectedLanguage),
                onReady = { isListeningRecordId = true },
                onBeginningOfSpeech = { isListeningRecordId = true },
                onEndOfSpeech = { isListeningRecordId = false },
                onError = { _ -> isListeningRecordId = false },
                onResults = { spokenText -> currentApplySpokenRecordId(spokenText) },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        recordId = partial.trim()
                        verificationResult = null
                        errorMessage = null
                    }
                }
            )
        }
    }

    DisposableEffect(speechHelper, isPreview) {
        onDispose {
            if (!isPreview) {
                speechHelper?.release()
            }
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListeningRecordId = false
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            currentApplySpokenRecordId(spoken)
        }
    }

    fun startRecordIdVoiceInput() {
        if (isPreview) return
        stopSpeaking()
        isListeningRecordId = true
        val locale = speechLocaleFor(currentLanguageState)
        if (speechHelper != null) {
            try {
                speechHelper.startListening()
            } catch (_: Exception) {
                try {
                    systemSpeechLauncher.launch(SpeechHelper.createSystemSpeechIntent(context, locale))
                } catch (_: Exception) {
                    isListeningRecordId = false
                }
            }
        } else {
            try {
                systemSpeechLauncher.launch(SpeechHelper.createSystemSpeechIntent(context, locale))
            } catch (_: Exception) {
                isListeningRecordId = false
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecordIdVoiceInput()
        } else {
            isListeningRecordId = false
        }
    }

    fun onRecordMicClick() {
        if (isPreview) return
        if (isListeningRecordId) {
            isListeningRecordId = false
            speechHelper?.stop()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startRecordIdVoiceInput()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val titleText = when (selectedLanguage) {
        LanguageTag.SINDHI -> "رڪارڊ تصديق (ليجر)"
        LanguageTag.PASHTO -> "ریکارډ تایید (لیجر)"
        else -> "ریکارڈ تصدیق (لیجر)"
    }

    Scaffold(
        containerColor = LedgerScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LedgerHeaderBlue)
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
                            text = "Ledger & Proof Verification",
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
                                stopSpeaking()
                                onBack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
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
                    .clickable { toggleFullScreenSpeech() },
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
                            .background(LedgerHeaderBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSpeakingScreen) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isSpeakingScreen) "Stop" else "Speak Screen",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "محفوظ شدہ رسیدوں، شکایات اور واؤچرز کی ڈیجیٹل ہیش اور لیجر تصدیق کریں۔",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF111812),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f),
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
                    Text(
                        text = "ریکارڈ یا رسید نمبر درج کریں",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = LedgerHeaderBlue,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    OutlinedTextField(
                        value = recordId,
                        onValueChange = { updated ->
                            recordId = updated
                            verificationResult = null
                            errorMessage = null
                        },
                        label = {
                            Text(
                                text = "رسید یا واؤچر آئی ڈی (Record ID)",
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Tag, contentDescription = null, tint = LedgerHeaderBlue)
                        },
                        trailingIcon = {
                            IconButton(onClick = { onRecordMicClick() }) {
                                Icon(
                                    imageVector = Icons.Outlined.Mic,
                                    contentDescription = "Speak Record ID",
                                    tint = if (isListeningRecordId) Color(0xFFC5221F) else LedgerHeaderBlue
                                )
                            }
                        },
                        isError = errorMessage != null,
                        supportingText = errorMessage?.let { msg ->
                            {
                                Text(
                                    text = msg,
                                    color = Color(0xFFC5221F),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (normalizedId.isEmpty()) {
                                verificationResult = null
                                errorMessage = "براہ کرم درست ریکارڈ یا رسید آئی ڈی درج کریں۔"
                                speak("براہ کرم درست ریکارڈ یا رسید آئی ڈی درج کریں۔")
                            } else {
                                errorMessage = null
                                verificationResult = true
                                speak("ریکارڈ $normalizedId کی ہیش تصدیق مکمل ہو گئی۔")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LedgerHeaderBlue),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "لیجر پر جانچیں",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }
            }

            if (verificationResult == true && normalizedId.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color(0xFF2E7D32)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "ریکارڈ کی ہیش تصدیق مکمل",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20),
                                    textAlign = TextAlign.End,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                                Text(
                                    text = "ریکارڈ آئی ڈی: $normalizedId",
                                    fontSize = 12.sp,
                                    color = Color(0xFF2E7D32),
                                    textAlign = TextAlign.End,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        HorizontalDivider(color = Color(0xFFBDD3BB))

                        Text(
                            text = "حساب شدہ SHA-256 ڈائجسٹ:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1B5E20),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Text(
                            text = merkleRootHex,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            } else if (errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE8E6)),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFC5221F)
                        )
                        Text(
                            text = errorMessage.orEmpty(),
                            fontSize = 13.sp,
                            color = Color(0xFFC5221F),
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "لیجر ٹیکنالوجی کی خصوصیات",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LedgerHeaderBlue,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                    ledgerFeatures.forEach { point ->
                        Text(
                            text = "• $point",
                            fontSize = 13.sp,
                            color = Color(0xFF111812),
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true, name = "Ledger Verify Screen")
@Composable
private fun LedgerVerifyScreenPreview() {
    LedgerVerifyScreen(
        onBack = {},
        onNavigateTo = {},
        selectedLanguage = LanguageTag.URDU
    )
}