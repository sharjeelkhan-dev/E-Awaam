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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper

private val ConsentHeaderGreen = Color(0xFF1E5E24)
private val ConsentScreenBg = Color(0xFFF6F8F6)
private val ConsentBannerBg = Color(0xFFDDE7DC)
private val ConsentCardBg = Color(0xFFFFFFFF)
private val ConsentCardBorder = Color(0xFFE1E8E2)
private val ConsentSoftBlue = Color(0xFFE8F1FC)
private val ConsentBlue = Color(0xFF1361BA)
private val ConsentAmberBg = Color(0xFFFCF3E3)
private val ConsentAmberBorder = Color(0xFFF3DFBA)
private val ConsentAmberText = Color(0xFF8C5A14)
private val ConsentDarkText = Color(0xFF111812)
private val ConsentMutedText = Color(0xFF5D665E)

private const val BANNER_MAIN_TEXT = "آپ کی معلومات آپ کے فون میں محفوظ رہتی ہیں۔ ہر سہولت آپ کی مرضی سے چلتی ہے۔"
private const val BANNER_TAP_HINT = "سننے کے لیے یہاں دبائیں"
private const val FOOTER_NOTE_TEXT = "جب چاہیں ترتیبات میں جا کر یہ فیصلے بدل سکتے ہیں۔"

@Composable
fun ConsentPrivacyScreen(
    onNext: () -> Unit,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()

    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }

    fun speak(text: String, id: String) {
        if (isPreview || text.isBlank()) return
        activeTts?.stop()
        activeTts?.speak(text, selectedLanguage, id)
    }

    var offlineVoiceOnly by remember { mutableStateOf(true) }
    var onlineHelp by remember { mutableStateOf(false) }
    var usageStats by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = ConsentScreenBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ConsentHeaderGreen)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "آپ کی اجازت",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "Consent and privacy",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp
                        )
                    }
                }
            },
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ConsentScreenBg)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = {
                            if (!isPreview) activeTts?.stop()
                            onNext()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ConsentHeaderGreen),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "ٹھیک ہے",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Info Banner Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { speak("$BANNER_MAIN_TEXT $BANNER_TAP_HINT", "CP_BANNER") },
                    colors = CardDefaults.cardColors(containerColor = ConsentBannerBg),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = BANNER_MAIN_TEXT,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Medium,
                                color = ConsentDarkText,
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = BANNER_TAP_HINT,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = ConsentHeaderGreen,
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ConsentHeaderGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "Listen Privacy Info",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // 1. Offline Voice Recognition Toggle
                ConsentOptionCard(
                    title = "آواز صرف آف لائن پہچانیں",
                    subtitle = "بغیر انٹرنیٹ فون میں ہی آواز سمجھنے کی کوشش",
                    speechText = "آواز صرف آف لائن پہچانیں۔ بغیر انٹرنیٹ فون میں ہی آواز سمجھنے کی کوشش۔",
                    checked = offlineVoiceOnly,
                    onCheckedChange = { offlineVoiceOnly = it },
                    onSpeakClick = { speak(it, "CP_OFFLINE_VOICE") }
                )

                // 2. Online Help Toggle
                ConsentOptionCard(
                    title = "آن لائن مدد (انٹرنیٹ سے)",
                    subtitle = "مشکل سوالات کے جواب کے لیے انٹرنیٹ مدد",
                    speechText = "آن لائن مدد انٹرنیٹ سے۔ مشکل سوالات کے جواب کے لیے انٹرنیٹ مدد۔",
                    checked = onlineHelp,
                    onCheckedChange = { onlineHelp = it },
                    onSpeakClick = { speak(it, "CP_ONLINE_HELP") }
                )

                // 3. Usage Stats Toggle
                ConsentOptionCard(
                    title = "استعمال کے اعداد و شمار",
                    subtitle = "ایپ کو بہتر بنانے کے لیے غیر ذاتی معلومات",
                    speechText = "استعمال کے اعداد و شمار۔ ایپ کو بہتر بنانے کے لیے غیر ذاتی معلومات۔",
                    checked = usageStats,
                    onCheckedChange = { usageStats = it },
                    onSpeakClick = { speak(it, "CP_USAGE_STATS") }
                )

                // Footer Notice Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ConsentAmberBg),
                    border = BorderStroke(1.dp, ConsentAmberBorder),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = FOOTER_NOTE_TEXT,
                            modifier = Modifier.weight(1f),
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = ConsentAmberText,
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = ConsentAmberText,
                            modifier = Modifier.size(18.dp)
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
    onCheckedChange: (Boolean) -> Unit,
    onSpeakClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ConsentCardBg),
        border = BorderStroke(1.dp, ConsentCardBorder),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ConsentDarkText,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f, fill = false),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ConsentSoftBlue)
                            .clickable { onSpeakClick(speechText) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = "Listen $title",
                            tint = ConsentBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = ConsentMutedText,
                    textAlign = TextAlign.Start,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ConsentHeaderGreen,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFB0B8B1),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Consent & Privacy Preview")
@Composable
private fun ConsentPrivacyScreenPreview() {
    ConsentPrivacyScreen(onNext = {})
}