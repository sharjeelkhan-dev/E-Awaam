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
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
private val StepCardBg = Color(0xFFFFFFFF)
private val StepCardBorder = Color(0xFFDCE7DC)
private val ActiveCardBg = Color(0xFFEBF4FD)
private val BadgeBlue = Color(0xFF1361BA)
private val MicGreen = Color(0xFF157A38)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF475549)

private const val WALKTHROUGH_TITLE = "ایپ کیسے چلتی ہے"
private const val WALKTHROUGH_SUBTITLE = "Audio walkthrough"
private const val PRIMARY_BUTTON_TEXT = "شروع کریں"
private const val BANNER_TEXT = "ہر صفحہ خود بولتا ہے، اور آپ بول کر یا بٹن دبا کر کام کر سکتے ہیں۔"
private const val MIC_ID = "WT_MIC"
private const val BANNER_ID = "WT_BANNER"
private const val MIC_TITLE = "بولیں: مائیک دبا کر بات کریں"
private const val MIC_HINT = "اپنی زبان میں سوال یا حکم بولیں"
private const val MIC_SPEECH = "مائیک تیار ہے۔ آپ اپنی زبان میں بول کر یا بڑا بٹن دبا کر مدد لے سکتے ہیں۔"

private data class WalkthroughStepItem(
    val id: String,
    val title: String,
    val hint: String,
    val speechText: String,
    val badgeColor: Color,
    val icon: ImageVector
)

private fun buildWalkthroughSteps(): List<WalkthroughStepItem> = listOf(
    WalkthroughStepItem(
        id = "WT_LISTEN",
        title = "سنیں: ہر بات آواز میں سنیں",
        hint = "لکھا ہوا پڑھنے کی ضرورت نہیں",
        speechText = "سنیں: ہر صفحہ آپ کو آواز میں بتاتا ہے، پڑھنے کی ضرورت نہیں۔",
        badgeColor = BadgeBlue,
        icon = Icons.Default.VolumeUp
    ),
    WalkthroughStepItem(
        id = "WT_TAP",
        title = "دبائیں: بڑے بٹن سے کام لیں",
        hint = "ایک بار دبائیں اور آگے بڑھیں",
        speechText = "دبائیں: واضح اور بڑے بٹن دبا کر آسانی سے کام کریں۔",
        badgeColor = BadgeBlue,
        icon = Icons.Outlined.Star
    ),
    WalkthroughStepItem(
        id = "WT_EVIDENCE",
        title = "محفوظ رکھیں: اپنا ثبوت سنبھالیں",
        hint = "شکایت، پرچی یا تفصیل کا ریکارڈ",
        speechText = "محفوظ رکھیں: اپنی بات اور ثبوت کو فون میں محفوظ رکھیں۔",
        badgeColor = BadgeBlue,
        icon = Icons.Outlined.Shield
    )
)

@Composable
fun AudioWalkthroughScreen(
    onNext: () -> Unit,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null,
    autoPlayBannerOnStart: Boolean = false
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()
    val steps = remember { buildWalkthroughSteps() }
    var activeItemId by remember { mutableStateOf<String?>(null) }

    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    fun stopSpeech() {
        activeItemId = null
        if (!isPreview) {
            activeTts?.stop()
        }
    }

    fun toggleSpeak(text: String, id: String) {
        if (activeItemId == id) {
            stopSpeech()
            return
        }
        activeItemId = id
        if (!isPreview) {
            activeTts?.stop()
            activeTts?.speak(text, selectedLanguage, id)
        }
    }

    LaunchedEffect(activeItemId, isPreview) {
        val currentId = activeItemId ?: return@LaunchedEffect
        if (isPreview) return@LaunchedEffect
        val speechLen = when (currentId) {
            BANNER_ID -> BANNER_TEXT.length
            MIC_ID -> MIC_SPEECH.length
            else -> steps.firstOrNull { it.id == currentId }?.speechText?.length ?: 24
        }
        val estimatedMs = (speechLen * 85L).coerceIn(1800L, 6500L)
        delay(estimatedMs.milliseconds)
        if (activeItemId == currentId) {
            activeItemId = null
        }
    }

    LaunchedEffect(autoPlayBannerOnStart, isPreview) {
        if (!isPreview && autoPlayBannerOnStart) {
            delay(250L.milliseconds)
            activeItemId = BANNER_ID
            activeTts?.speak(BANNER_TEXT, selectedLanguage, BANNER_ID)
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
                        text = WALKTHROUGH_TITLE,
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = WALKTHROUGH_SUBTITLE,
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
                                onNext()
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
                val isBannerActive = activeItemId == BANNER_ID
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .semantics { role = Role.Button }
                        .clickable { toggleSpeak(BANNER_TEXT, BANNER_ID) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBannerActive) Color(0xFFD9EAD8) else BannerSageBg
                    ),
                    border = BorderStroke(
                        width = if (isBannerActive) 1.5.dp else 1.dp,
                        color = if (isBannerActive) HeaderGreen else BannerSageBorder
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                imageVector = if (isBannerActive) Icons.Default.Stop else Icons.Default.VolumeUp,
                                contentDescription = if (isBannerActive) "Stop audio" else "Play audio",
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
                                fontWeight = FontWeight.Medium,
                                color = DarkText,
                                textAlign = TextAlign.Start
                            )
                            if (isBannerActive) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "آواز چل رہی ہے — روکنے کے لیے دبائیں",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HeaderGreen,
                                    textAlign = TextAlign.Start
                                )
                            }
                        }
                    }
                }

                // Direct Voice / Mic Action Card
                val isMicActive = activeItemId == MIC_ID
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .semantics { role = Role.Button }
                        .clickable { toggleSpeak(MIC_SPEECH, MIC_ID) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMicActive) Color(0xFFE3F5EA) else Color.White
                    ),
                    border = BorderStroke(
                        width = if (isMicActive) 1.5.dp else 1.dp,
                        color = if (isMicActive) MicGreen else StepCardBorder
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isMicActive) HeaderGreen else MicGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isMicActive) Icons.Default.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isMicActive) "Stop voice prompt" else "Voice mic prompt",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = MIC_TITLE,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText,
                                textAlign = TextAlign.Start
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isMicActive) "مائیک گائیڈ چل رہی ہے — روکنے کے لیے دبائیں" else MIC_HINT,
                                fontSize = 13.sp,
                                fontWeight = if (isMicActive) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isMicActive) MicGreen else MutedText,
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }

                steps.forEach { step ->
                    val isSelected = activeItemId == step.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .semantics { role = Role.Button }
                            .clickable { toggleSpeak(step.speechText, step.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) ActiveCardBg else StepCardBg
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) step.badgeColor else StepCardBorder
                        ),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(step.badgeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.Stop else step.icon,
                                    contentDescription = if (isSelected) "Stop" else null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText,
                                    textAlign = TextAlign.Start
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isSelected) "آواز چل رہی ہے — روکنے کے لیے دبائیں" else step.hint,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) step.badgeColor else MutedText,
                                    textAlign = TextAlign.Start
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Audio Walkthrough Preview")
@Composable
private fun AudioWalkthroughScreenPreview() {
    AudioWalkthroughScreen(onNext = {})
}