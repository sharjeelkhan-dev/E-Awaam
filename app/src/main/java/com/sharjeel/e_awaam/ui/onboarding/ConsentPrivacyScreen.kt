package com.sharjeel.e_awaam.ui.onboarding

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
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF6F8F6)
private val BannerSageBg = Color(0xFFE7F0E6)
private val BannerSageBorder = Color(0xFFD6E4D5)
private val CardBg = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFDCE7DC)
private val ActiveAudioBg = Color(0xFFEBF4FD)
private val BadgeBlue = Color(0xFF1361BA)
private val NoticeYellowBg = Color(0xFFFEF9E7)
private val NoticeYellowBorder = Color(0xFFF5E2A1)
private val NoticeYellowText = Color(0xFF744210)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF475549)
private val SwitchOffTrack = Color(0xFFABB7BE)

private const val CONSENT_TITLE = "آپ کی اجازت"
private const val CONSENT_SUBTITLE = "Consent and privacy"
private const val PRIMARY_BUTTON_TEXT = "ٹھیک ہے"
private const val BANNER_TEXT = "آپ کی معلومات آپ کے فون میں محفوظ رہتی ہیں۔ ہر سہولت آپ کی مرضی سے چلتی ہے۔"
private const val NOTICE_TEXT = "جب چاہیں ترتیبات میں جا کر یہ فیصلے بدل سکتے ہیں۔"

private const val ID_BANNER = "CP_BANNER"
private const val ID_CLOUD_AI = "CP_CLOUD_AI"
private const val ID_OFFLINE_VOICE = "CP_OFFLINE_VOICE"
private const val ID_ANALYTICS = "CP_ANALYTICS"
private const val ID_NOTICE = "CP_NOTICE"

data class ConsentPreferences(
    val cloudAiEnabled: Boolean = false,
    val offlineVoiceOnly: Boolean = true,
    val analyticsEnabled: Boolean = false
)

@Composable
fun ConsentPrivacyScreen(
    onNext: (ConsentPreferences) -> Unit,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null,
    initialPreferences: ConsentPreferences = ConsentPreferences()
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()

    var cloudAiEnabled by rememberSaveable { mutableStateOf(initialPreferences.cloudAiEnabled) }
    var offlineVoiceOnly by rememberSaveable { mutableStateOf(initialPreferences.offlineVoiceOnly) }
    var analyticsEnabled by rememberSaveable { mutableStateOf(initialPreferences.analyticsEnabled) }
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

    LaunchedEffect(activeAudioId, isPreview) {
        val currentId = activeAudioId ?: return@LaunchedEffect
        if (isPreview) return@LaunchedEffect
        val estimatedMs = 3400L
        delay(estimatedMs.milliseconds)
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

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = CONSENT_TITLE,
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = CONSENT_SUBTITLE,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp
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
                                stopSpeech()
                                onNext(
                                    ConsentPreferences(
                                        cloudAiEnabled = cloudAiEnabled,
                                        offlineVoiceOnly = offlineVoiceOnly,
                                        analyticsEnabled = analyticsEnabled
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = PRIMARY_BUTTON_TEXT,
                                fontSize = 18.sp,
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isBannerSpeaking = activeAudioId == ID_BANNER
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .semantics { role = Role.Button }
                        .clickable { toggleSpeak(BANNER_TEXT, ID_BANNER) },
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
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(HeaderGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isBannerSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                contentDescription = if (isBannerSpeaking) "Stop audio" else "Play audio",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = BANNER_TEXT,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText,
                                textAlign = TextAlign.Start
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isBannerSpeaking) "آواز چل رہی ہے — روکنے کے لیے دبائیں" else "سننے کے لیے یہاں دبائیں",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = HeaderGreen,
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }

                ConsentOptionCard(
                    title = "آواز صرف آف لائن پہچانیں",
                    subtitle = "بغیر انٹرنیٹ فون میں ہی آواز سمجھنے کی کوشش",
                    speechText = "آواز صرف آف لائن پہچانیں۔ اس سے آپ کی آواز بغیر انٹرنیٹ فون میں ہی سنبھالی جاتی ہے۔",
                    checked = offlineVoiceOnly,
                    isSpeaking = activeAudioId == ID_OFFLINE_VOICE,
                    onSpeakClick = {
                        toggleSpeak(
                            "آواز صرف آف لائن پہچانیں۔ اس سے آپ کی آواز بغیر انٹرنیٹ فون میں ہی سنبھالی جاتی ہے۔",
                            ID_OFFLINE_VOICE
                        )
                    },
                    onCheckedChange = { checked ->
                        offlineVoiceOnly = checked
                        if (checked) {
                            cloudAiEnabled = false
                        }
                    }
                )

                ConsentOptionCard(
                    title = "اے آئی سوال جواب (انٹرنیٹ سے)",
                    subtitle = "مشکل سوالات کے جواب کے لیے انٹرنیٹ مدد",
                    speechText = "اے آئی سوال جواب انٹرنیٹ سے۔ مشکل سوال پر انٹرنیٹ کے ذریعے اضافی جواب مل سکتا ہے۔",
                    checked = cloudAiEnabled,
                    isSpeaking = activeAudioId == ID_CLOUD_AI,
                    onSpeakClick = {
                        toggleSpeak(
                            "اے آئی سوال جواب انٹرنیٹ سے۔ مشکل سوال پر انٹرنیٹ کے ذریعے اضافی جواب مل سکتا ہے۔",
                            ID_CLOUD_AI
                        )
                    },
                    onCheckedChange = { checked ->
                        cloudAiEnabled = checked
                        if (checked) {
                            offlineVoiceOnly = false
                        }
                    }
                )

                ConsentOptionCard(
                    title = "استعمال کے اعداد و شمار",
                    subtitle = "ایپ کو بہتر بنانے کے لیے غیر ذاتی معلومات",
                    speechText = "استعمال کے اعداد و شمار۔ صرف ایپ کی خرابی اور کارکردگی بہتر بنانے کے لیے۔",
                    checked = analyticsEnabled,
                    isSpeaking = activeAudioId == ID_ANALYTICS,
                    onSpeakClick = {
                        toggleSpeak(
                            "استعمال کے اعداد و شمار۔ صرف ایپ کی خرابی اور کارکردگی بہتر بنانے کے لیے۔",
                            ID_ANALYTICS
                        )
                    },
                    onCheckedChange = { analyticsEnabled = it }
                )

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
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = NoticeYellowText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = NOTICE_TEXT,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            color = NoticeYellowText,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsentOptionCard(
    title: String,
    subtitle: String,
    speechText: String,
    checked: Boolean,
    isSpeaking: Boolean,
    onSpeakClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSpeaking) ActiveAudioBg else CardBg
        ),
        border = BorderStroke(
            width = if (isSpeaking) 1.5.dp else 1.dp,
            color = if (isSpeaking) BadgeBlue else CardBorder
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isSpeaking) BadgeBlue else Color(0xFFEAF2FC))
                    .semantics { role = Role.Button }
                    .clickable(onClick = onSpeakClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                    contentDescription = "Listen to option",
                    tint = if (isSpeaking) Color.White else BadgeBlue,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCheckedChange(!checked) }
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isSpeaking) "آواز چل رہی ہے — روکنے کے لیے دبائیں" else subtitle,
                    fontSize = 13.sp,
                    color = if (isSpeaking) BadgeBlue else MutedText,
                    fontWeight = if (isSpeaking) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = TextAlign.Start
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Keep switch layout direction LTR so off thumb sits left and on thumb sits right cleanly
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = HeaderGreen,
                        checkedBorderColor = HeaderGreen,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = SwitchOffTrack,
                        uncheckedBorderColor = SwitchOffTrack
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Consent & Privacy Preview")
@Composable
private fun ConsentPrivacyScreenPreview() {
    ConsentPrivacyScreen(onNext = {})
}