package com.sharjeel.e_awaam.ui.onboarding

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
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
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF6F8F6)
private val BannerSageBg = Color(0xFFE7F0E6)
private val BannerSageBorder = Color(0xFFD6E4D5)
private val CardBg = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFDCE7DC)
private val ActiveCardBg = Color(0xFFEBF4FD)
private val BadgeBlue = Color(0xFF1361BA)
private val StatusNoticeBg = Color(0xFFFEF9E7)
private val StatusNoticeBorder = Color(0xFFF6E7B2)
private val StatusNoticeText = Color(0xFF744210)
private val DarkText = Color(0xFF111812)

private const val LOGIN_TITLE = "واپس آئیں"
private const val LOGIN_SUBTITLE = "Login"
private const val LOGIN_BANNER_TEXT = "اپنی انگلی لگائیں۔"
private const val HELP_BUTTON_TEXT = "مدد"
private const val BIOMETRIC_BUTTON_TEXT = "انگلی لگائیں"

private const val ID_LOGIN_PROMPT = "LOGIN_PROMPT"
private const val ID_LOGIN_BIO = "LOGIN_BIO"
private const val ID_LOGIN_PHONE = "LOGIN_PHONE"
private const val ID_LOGIN_HELP = "LOGIN_HELP"

private data class LoginOptionUi(
    val id: String,
    val label: String,
    val speechText: String,
    val icon: ImageVector
)

private fun buildLoginOptions(): List<LoginOptionUi> = listOf(
    LoginOptionUi(
        id = ID_LOGIN_BIO,
        label = "انگلی یا چہرے سے کھولیں",
        speechText = "انگلی یا چہرے سے کھولیں۔ اس بٹن کو دبا کر بائیو میٹرک تصدیق کریں۔",
        icon = Icons.Outlined.Lock
    ),
    LoginOptionUi(
        id = ID_LOGIN_PHONE,
        label = "موبائل نمبر اور کوڈ",
        speechText = "موبائل نمبر اور کوڈ سے لاگ ان کریں۔ اس پر دبا کر فون نمبر والے صفحے پر جائیں۔",
        icon = Icons.Outlined.Phone
    )
)

private fun findFragmentActivity(context: android.content.Context): FragmentActivity? {
    var current: android.content.Context? = context
    while (current != null) {
        if (current is FragmentActivity) return current
        current = (current as? android.content.ContextWrapper)?.baseContext
    }
    return null
}

@Composable
fun LoginWapsiScreen(
    onBiometricLoginSuccess: () -> Unit = {},
    onBiometricLogin: (() -> Unit)? = null,
    onPhoneLoginRequested: () -> Unit,
    onHelpRequested: (() -> Unit)? = null,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null,
    autoPlayPromptOnStart: Boolean = true
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()
    val options = remember { buildLoginOptions() }

    var activeAudioId by remember { mutableStateOf<String?>(null) }
    var statusMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isAuthenticating by remember { mutableStateOf(false) }

    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    fun stopSpeech() {
        activeAudioId = null
        if (!isPreview) {
            activeTts?.stop()
        }
    }

    fun speakNow(text: String, id: String) {
        activeAudioId = id
        if (!isPreview) {
            activeTts?.stop()
            activeTts?.speak(text, selectedLanguage, id)
        }
    }

    fun toggleSpeak(text: String, id: String) {
        if (activeAudioId == id) {
            stopSpeech()
            return
        }
        speakNow(text, id)
    }

    fun completeBiometricSuccess() {
        isAuthenticating = false
        statusMessage = null
        stopSpeech()
        onBiometricLoginSuccess()
        onBiometricLogin?.invoke()
    }

    fun triggerBiometricAuthentication() {
        if (isAuthenticating) return

        if (isPreview) {
            completeBiometricSuccess()
            return
        }

        val activity = findFragmentActivity(context)
        if (activity == null) {
            val msg = "بائیو میٹرک دستیاب نہیں، موبائل نمبر اور کوڈ استعمال کریں۔"
            statusMessage = msg
            speakNow(msg, ID_LOGIN_BIO)
            return
        }

        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        val biometricManager = BiometricManager.from(context)
        val canAuthenticate = biometricManager.canAuthenticate(authenticators)

        if (canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
            val msg = when (canAuthenticate) {
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                    "فون میں انگلی یا چہرہ محفوظ نہیں ہے۔ موبائل نمبر سے آگے بڑھیں۔"
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                    "اس فون پر انگلی یا چہرے کی سہولت موجود نہیں ہے۔ موبائل نمبر استعمال کریں۔"
                else ->
                    "بائیو میٹرک شروع نہیں ہو سکا، موبائل نمبر اور کوڈ استعمال کریں۔"
            }
            statusMessage = msg
            speakNow(msg, ID_LOGIN_BIO)
            return
        }

        speakNow("انگلی یا چہرے سے تصدیق شروع ہو رہی ہے۔", ID_LOGIN_BIO)
        statusMessage = null
        isAuthenticating = true

        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    isAuthenticating = false
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                    ) {
                        val msg = "تصدیق مکمل نہیں ہو سکی، دوبارہ کوشش کریں یا موبائل نمبر استعمال کریں۔"
                        statusMessage = msg
                        speakNow(msg, ID_LOGIN_BIO)
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    completeBiometricSuccess()
                }

                override fun onAuthenticationFailed() {
                    val msg = "انگلی یا چہرہ نہیں ملا، دوبارہ کوشش کریں۔"
                    statusMessage = msg
                    speakNow(msg, ID_LOGIN_BIO)
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("واپس آئیں")
            .setSubtitle("انگلی یا چہرے سے تصدیق کریں")
            .setNegativeButtonText("موبائل نمبر استعمال کریں")
            .setAllowedAuthenticators(authenticators)
            .build()

        try {
            biometricPrompt.authenticate(promptInfo)
        } catch (_: Exception) {
            isAuthenticating = false
            val msg = "بائیو میٹرک شروع نہیں ہو سکا، موبائل نمبر استعمال کریں۔"
            statusMessage = msg
            speakNow(msg, ID_LOGIN_BIO)
        }
    }

    fun triggerHelp() {
        val helpText = "انگلی یا چہرے سے کھولنے کے لیے بٹن دبائیں، یا موبائل نمبر اور کوڈ سے لاگ ان کریں۔"
        statusMessage = helpText
        onHelpRequested?.invoke()
        speakNow(helpText, ID_LOGIN_HELP)
    }

    LaunchedEffect(autoPlayPromptOnStart, isPreview) {
        if (!isPreview && autoPlayPromptOnStart) {
            delay(0.25.seconds)
            speakNow("واپس آئیں۔ $LOGIN_BANNER_TEXT", ID_LOGIN_PROMPT)
        }
    }

    LaunchedEffect(activeAudioId, isPreview) {
        val currentId = activeAudioId ?: return@LaunchedEffect
        if (isPreview) return@LaunchedEffect
        delay(3.seconds)
        if (activeAudioId == currentId) {
            activeAudioId = null
        }
    }

    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (!isPreview) {
                activeTts?.stop()
                if (ttsHelper == null) {
                    activeTts?.shutdown()
                }
            }
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderGreen)
                    .statusBarsPadding()
                    .clickable { toggleSpeak("$LOGIN_TITLE۔ $LOGIN_BANNER_TEXT", ID_LOGIN_PROMPT) }
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = LOGIN_TITLE,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = LOGIN_SUBTITLE,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 11.sp
                )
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
                        onClick = { triggerHelp() },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        border = BorderStroke(1.2.dp, HeaderGreen),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = HELP_BUTTON_TEXT,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = HeaderGreen
                        )
                    }

                    Button(
                        onClick = { triggerBiometricAuthentication() },
                        enabled = !isAuthenticating,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = BIOMETRIC_BUTTON_TEXT,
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
            val isBannerSpeaking = activeAudioId == ID_LOGIN_PROMPT
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .semantics { role = Role.Button }
                    .clickable { toggleSpeak(LOGIN_BANNER_TEXT, ID_LOGIN_PROMPT) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isBannerSpeaking) Color(0xFFD9EAD8) else BannerSageBg
                ),
                border = BorderStroke(
                    width = if (isBannerSpeaking) 1.5.dp else 1.dp,
                    color = if (isBannerSpeaking) HeaderGreen else BannerSageBorder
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
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(HeaderGreen)
                            .semantics { role = Role.Button }
                            .clickable { toggleSpeak(LOGIN_BANNER_TEXT, ID_LOGIN_PROMPT) },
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
                        text = LOGIN_BANNER_TEXT,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            options.forEach { option ->
                val isOptionSpeaking = activeAudioId == option.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .semantics { role = Role.Button }
                        .clickable {
                            when (option.id) {
                                ID_LOGIN_BIO -> triggerBiometricAuthentication()
                                ID_LOGIN_PHONE -> {
                                    speakNow("موبائل نمبر اور کوڈ کا صفحہ کھل رہا ہے۔", ID_LOGIN_PHONE)
                                    statusMessage = null
                                    onPhoneLoginRequested()
                                }
                            }
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOptionSpeaking) ActiveCardBg else CardBg
                    ),
                    border = BorderStroke(
                        width = if (isOptionSpeaking) 1.5.dp else 1.dp,
                        color = if (isOptionSpeaking) BadgeBlue else CardBorder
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
                                .background(BadgeBlue)
                                .semantics { role = Role.Button }
                                .clickable { toggleSpeak(option.speechText, option.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isOptionSpeaking) Icons.Default.Stop else option.icon,
                                contentDescription = if (isOptionSpeaking) "Stop audio" else "Listen option",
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

            val currentStatus = statusMessage
            if (currentStatus != null) {
                val isStatusSpeaking = activeAudioId == ID_LOGIN_BIO || activeAudioId == ID_LOGIN_HELP
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .semantics { role = Role.Button }
                        .clickable { toggleSpeak(currentStatus, ID_LOGIN_HELP) },
                    colors = CardDefaults.cardColors(containerColor = StatusNoticeBg),
                    border = BorderStroke(
                        width = if (isStatusSpeaking) 1.5.dp else 1.dp,
                        color = if (isStatusSpeaking) StatusNoticeText else StatusNoticeBorder
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = currentStatus,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = StatusNoticeText,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Login Wapsi Preview")
@Composable
private fun LoginWapsiScreenPreview() {
    LoginWapsiScreen(
        onBiometricLoginSuccess = {},
        onPhoneLoginRequested = {},
        onHelpRequested = {}
    )
}