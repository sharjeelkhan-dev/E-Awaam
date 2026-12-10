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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonOutline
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.SpeechHelper
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val HeaderBlue = Color(0xFF1361BA)
private val SoftBlueTint = Color(0xFFEAF2FC)
private val ScreenBg = Color(0xFFF6F8F6)
private val InstructionBlueBg = Color(0xFFEAF2FC)
private val InstructionBlueBorder = Color(0xFFD6E5F8)
private val CardBg = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFDCE7DC)
private val SelectedRoleBg = Color(0xFFEBF4FD)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF64748B)

private const val PROFILE_TITLE = "اپنے بارے میں"
private const val PROFILE_SUBTITLE = "Profile setup"
private const val PROFILE_BANNER_TEXT = "اپنا نام اور ضلع بتائیں۔ آپ شہری ہیں یا کسان؟"
private const val NAME_LABEL = "نام"
private const val NAME_PLACEHOLDER = "نام"
private const val DISTRICT_LABEL = "ضلع"
private const val DISTRICT_PLACEHOLDER = "ضلع"
private const val NEXT_BUTTON_TEXT = "آگے"

private const val ID_PS_PROMPT = "PS_PROMPT"
private const val ID_PS_VOICE_GUIDE = "PS_VOICE_GUIDE"
private const val ID_PS_VOICE_ERR = "PS_VOICE_ERR"
private const val ID_ROLE_CITIZEN = "ROLE_CITIZEN"
private const val ID_ROLE_KISAN = "ROLE_KISAN"
private const val ID_ROLE_BOTH = "ROLE_BOTH"

private enum class ProfileVoiceTarget {
    NAME,
    DISTRICT
}

private data class ProfileRoleOption(
    val code: String,
    val id: String,
    val label: String,
    val speechText: String,
    val icon: ImageVector
)

private fun buildRoleOptions(): List<ProfileRoleOption> = listOf(
    ProfileRoleOption(
        code = "CITIZEN",
        id = ID_ROLE_CITIZEN,
        label = "شہری",
        speechText = "شہری",
        icon = Icons.Outlined.PersonOutline
    ),
    ProfileRoleOption(
        code = "KISAN",
        id = ID_ROLE_KISAN,
        label = "کسان",
        speechText = "کسان",
        icon = Icons.Outlined.Eco
    ),
    ProfileRoleOption(
        code = "BOTH",
        id = ID_ROLE_BOTH,
        label = "دونوں",
        speechText = "شہری اور کسان دونوں",
        icon = Icons.Outlined.Group
    )
)

private fun profileLanguageLocaleTag(language: LanguageTag): String = when (language) {
    LanguageTag.URDU -> "ur-PK"
    LanguageTag.PUNJABI -> "pa-IN"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-AF"
    LanguageTag.SARAIKI -> "ur-PK"
}

private fun voiceGuideTextForTarget(target: ProfileVoiceTarget): String = when (target) {
    ProfileVoiceTarget.NAME -> "اپنا نام بولیں۔"
    ProfileVoiceTarget.DISTRICT -> "اپنا ضلع بولیں۔"
}

private fun cleanSpokenProfileField(rawText: String, target: ProfileVoiceTarget): String {
    var cleaned = rawText.trim()
    val prefixesToStrip = when (target) {
        ProfileVoiceTarget.NAME -> listOf(
            "میرا نام ",
            "نام ",
            "my name is ",
            "name is "
        )
        ProfileVoiceTarget.DISTRICT -> listOf(
            "میرا ضلع ",
            "ضلع ",
            "my district is ",
            "district "
        )
    }

    for (prefix in prefixesToStrip) {
        if (cleaned.startsWith(prefix, ignoreCase = true)) {
            cleaned = cleaned.substring(prefix.length).trim()
            break
        }
    }

    cleaned = cleaned.removeSuffix("ہے").removeSuffix("۔").trim()
    return cleaned
}

private fun detectRoleFromSpeech(rawText: String): String? {
    val normalized = rawText.lowercase(Locale.ROOT)
    return when {
        "دونوں" in rawText || "both" in normalized -> "BOTH"
        "کسان" in rawText || "kisan" in normalized || "farmer" in normalized -> "KISAN"
        "شہری" in rawText || "citizen" in normalized -> "CITIZEN"
        else -> null
    }
}

@Composable
fun ProfileSetupScreen(
    onBack: () -> Unit,
    onCompleteProfile: (name: String, district: String, role: String) -> Unit,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null,
    initialListeningUiOpen: Boolean = false
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()
    val roleOptions = remember { buildRoleOptions() }

    var userName by rememberSaveable { mutableStateOf("") }
    var district by rememberSaveable { mutableStateOf("") }
    var selectedRole by rememberSaveable { mutableStateOf("CITIZEN") }
    var activeAudioId by remember { mutableStateOf<String?>(null) }

    var activeVoiceTarget by remember { mutableStateOf(ProfileVoiceTarget.NAME) }
    var isListeningUiOpen by remember { mutableStateOf(initialListeningUiOpen) }
    var isRecognizerActive by remember { mutableStateOf(isPreview && initialListeningUiOpen) }
    var heardSpokenSample by remember {
        mutableStateOf(if (isPreview && initialListeningUiOpen) "احمد علی" else "")
    }
    var listeningSessionToken by remember { mutableIntStateOf(0) }

    val speechHolder = remember { object { var helper: SpeechHelper? = null } }

    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    fun destroySpeechHelper() {
        val current = speechHolder.helper
        speechHolder.helper = null
        isRecognizerActive = false
        if (!isPreview && current != null) {
            try {
                current.stop()
            } catch (_: Exception) {
            }
            try {
                current.release()
            } catch (_: Exception) {
            }
        }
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

    fun stopListeningSession(closeSheet: Boolean = false) {
        listeningSessionToken += 1
        destroySpeechHelper()
        if (closeSheet) {
            isListeningUiOpen = false
        }
    }

    fun applySpokenValueToTarget(spokenText: String, target: ProfileVoiceTarget, isFinal: Boolean) {
        val cleanedUserSpeech = cleanSpokenProfileField(spokenText, target)
        if (cleanedUserSpeech.isNotBlank()) {
            heardSpokenSample = cleanedUserSpeech
            detectRoleFromSpeech(cleanedUserSpeech)?.let { detectedRole ->
                selectedRole = detectedRole
            }
            when (target) {
                ProfileVoiceTarget.NAME -> userName = cleanedUserSpeech
                ProfileVoiceTarget.DISTRICT -> district = cleanedUserSpeech
            }
            if (isFinal) {
                stopListeningSession(closeSheet = true)
            }
        } else if (isFinal) {
            val msg = "آواز واضح سنائی نہیں دی، دوبارہ بولیں۔"
            heardSpokenSample = msg
            toggleSpeak(msg, ID_PS_VOICE_ERR)
        }
    }

    val applySpokenValueState by rememberUpdatedState(newValue = ::applySpokenValueToTarget)

    LaunchedEffect(listeningSessionToken, isListeningUiOpen) {
        if (!isListeningUiOpen || listeningSessionToken == 0) return@LaunchedEffect
        val currentToken = listeningSessionToken
        val sessionTarget = activeVoiceTarget

        if (isPreview) {
            heardSpokenSample = if (sessionTarget == ProfileVoiceTarget.NAME) "احمد علی" else "لاہور"
            isRecognizerActive = true
            return@LaunchedEffect
        }

        destroySpeechHelper()

        val guideLine = voiceGuideTextForTarget(sessionTarget)
        activeAudioId = ID_PS_VOICE_GUIDE
        activeTts?.stop()
        activeTts?.speak(guideLine, selectedLanguage, ID_PS_VOICE_GUIDE)

        val guideWaitMs = (guideLine.length * 95L + 350L).coerceIn(1400L, 2600L)
        delay(guideWaitMs.milliseconds)

        if (!isListeningUiOpen || listeningSessionToken != currentToken) return@LaunchedEffect

        if (activeAudioId == ID_PS_VOICE_GUIDE) {
            activeAudioId = null
        }

        if (!SpeechHelper.isAvailable(context)) {
            isRecognizerActive = false
            heardSpokenSample = "اس فون پر آواز پہچاننے کی سہولت دستیاب نہیں ہے۔"
            return@LaunchedEffect
        }

        val helper = SpeechHelper(
            context = context,
            languageTag = profileLanguageLocaleTag(selectedLanguage),
            onReady = {
                if (listeningSessionToken == currentToken) {
                    isRecognizerActive = true
                }
            },
            onBeginningOfSpeech = {
                if (listeningSessionToken == currentToken) {
                    isRecognizerActive = true
                }
            },
            onEndOfSpeech = {
                if (listeningSessionToken == currentToken) {
                    isRecognizerActive = false
                }
            },
            onError = { _ ->
                if (listeningSessionToken == currentToken) {
                    isRecognizerActive = false
                    if (heardSpokenSample.isBlank()) {
                        heardSpokenSample = "آواز سنائی نہیں دی، دوبارہ بولیں"
                    }
                }
            },
            onResults = { bestMatch ->
                if (listeningSessionToken == currentToken) {
                    isRecognizerActive = false
                    applySpokenValueState(bestMatch, sessionTarget, true)
                }
            },
            onPartialResults = { partial ->
                if (listeningSessionToken == currentToken && partial.isNotBlank()) {
                    applySpokenValueState(partial, sessionTarget, false)
                }
            }
        )

        speechHolder.helper = helper
        try {
            isRecognizerActive = true
            helper.startListening()
        } catch (_: Exception) {
            destroySpeechHelper()
            heardSpokenSample = "مائیک شروع نہیں ہو سکا، دوبارہ کوشش کریں۔"
        }
    }

    fun startGuidedProfileVoiceRecognition(target: ProfileVoiceTarget = activeVoiceTarget) {
        activeVoiceTarget = target
        heardSpokenSample = ""
        isListeningUiOpen = true
        listeningSessionToken += 1
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startGuidedProfileVoiceRecognition(activeVoiceTarget)
        } else {
            isListeningUiOpen = false
            toggleSpeak("مائیک کی اجازت درکار ہے۔", ID_PS_VOICE_ERR)
        }
    }

    fun openVoiceListeningFor(target: ProfileVoiceTarget) {
        activeVoiceTarget = target
        if (isPreview) {
            startGuidedProfileVoiceRecognition(target)
            return
        }
        val hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasMicPermission) {
            startGuidedProfileVoiceRecognition(target)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(activeAudioId, isPreview) {
        val currentId = activeAudioId ?: return@LaunchedEffect
        if (currentId == ID_PS_VOICE_GUIDE || isPreview) return@LaunchedEffect
        delay(2.5.seconds)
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
                            text = PROFILE_TITLE,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = PROFILE_SUBTITLE,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 11.sp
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
                    Box(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Button(
                            onClick = {
                                stopListeningSession(closeSheet = true)
                                stopSpeech()
                                onCompleteProfile(
                                    userName.trim().ifEmpty { "شہری" },
                                    district.trim().ifEmpty { "لاہور" },
                                    selectedRole
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = NEXT_BUTTON_TEXT,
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
                val isBannerSpeaking = activeAudioId == ID_PS_PROMPT
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .semantics { role = Role.Button }
                        .clickable { toggleSpeak(PROFILE_BANNER_TEXT, ID_PS_PROMPT) },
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
                            text = PROFILE_BANNER_TEXT,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.Medium,
                            color = DarkText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Name Field with Voice Input
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = NAME_LABEL,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MutedText,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    OutlinedTextField(
                        value = userName,
                        onValueChange = { userName = it },
                        placeholder = {
                            Text(
                                text = NAME_PLACEHOLDER,
                                fontSize = 15.sp,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .padding(start = 6.dp)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SoftBlueTint)
                                    .semantics { role = Role.Button }
                                    .clickable { openVoiceListeningFor(ProfileVoiceTarget.NAME) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Speak name",
                                    tint = HeaderBlue,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        },
                        textStyle = TextStyle(
                            fontSize = 15.sp,
                            color = DarkText,
                            textAlign = TextAlign.End
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HeaderBlue,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = CardBg,
                            unfocusedContainerColor = CardBg
                        )
                    )
                }

                // District Field with Voice Input
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = DISTRICT_LABEL,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MutedText,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        placeholder = {
                            Text(
                                text = DISTRICT_PLACEHOLDER,
                                fontSize = 15.sp,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .padding(start = 6.dp)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SoftBlueTint)
                                    .semantics { role = Role.Button }
                                    .clickable { openVoiceListeningFor(ProfileVoiceTarget.DISTRICT) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Speak district",
                                    tint = HeaderBlue,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        },
                        textStyle = TextStyle(
                            fontSize = 15.sp,
                            color = DarkText,
                            textAlign = TextAlign.End
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HeaderBlue,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = CardBg,
                            unfocusedContainerColor = CardBg
                        )
                    )
                }

                // Role Selection Cards
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    roleOptions.forEach { option ->
                        val isSelected = selectedRole == option.code
                        val isSpeaking = activeAudioId == option.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .semantics { role = Role.Button }
                                .clickable {
                                    selectedRole = option.code
                                    toggleSpeak(option.speechText, option.id)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) SelectedRoleBg else CardBg
                            ),
                            border = BorderStroke(
                                width = if (isSelected || isSpeaking) 1.5.dp else 1.dp,
                                color = if (isSelected || isSpeaking) HeaderBlue else CardBorder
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
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(HeaderBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Default.Stop else option.icon,
                                        contentDescription = if (isSpeaking) "Stop audio" else null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = option.label,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Edge-to-edge bottom voice listening sheet
        if (isListeningUiOpen) {
            val isNameTarget = activeVoiceTarget == ProfileVoiceTarget.NAME
            val currentFieldValue = if (isNameTarget) userName else district
            val promptTitle = when {
                isRecognizerActive -> "سن رہا ہے..."
                isNameTarget -> "آواز سے اپنا نام بتائیں"
                else -> "آواز سے اپنا ضلع بتائیں"
            }
            val examplePrompt = if (isNameTarget) "بولیں: احمد علی" else "بولیں: لاہور یا ملتان"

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
                                text = promptTitle,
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
                                        startGuidedProfileVoiceRecognition(activeVoiceTarget)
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
                            text = currentFieldValue.ifBlank { examplePrompt },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = HeaderBlue,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = heardSpokenSample.ifBlank { "صاف آواز میں بولیں" },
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
                                onClick = { startGuidedProfileVoiceRecognition(activeVoiceTarget) },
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

@Preview(showBackground = true, showSystemUi = true, name = "Profile Setup Preview")
@Composable
private fun ProfileSetupScreenPreview() {
    ProfileSetupScreen(
        onBack = {},
        onCompleteProfile = { _, _, _ -> }
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "Profile Voice Sheet Preview")
@Composable
private fun ProfileVoiceSheetPreview() {
    ProfileSetupScreen(
        onBack = {},
        onCompleteProfile = { _, _, _ -> },
        initialListeningUiOpen = true
    )
}