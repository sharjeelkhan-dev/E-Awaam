package com.sharjeel.e_awaam.ui.citizen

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import kotlinx.coroutines.delay

private val GuidAudioBlue = Color(0xFF1361BA)
private val GuidAudioBg = Color(0xFFF5F8F5)

private data class AudioGuide(
    val id: String,
    val titleUrdu: String,
    val subtitleEng: String,
    val duration: String,
    val durationMillis: Long,
    val content: String
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun GuideAudioScreen(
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

    var playingId by remember { mutableStateOf<String?>(null) }

    fun stopAudio() {
        playingId = null
        if (!isPreview) {
            activeTts?.stop()
        }
    }

    DisposableEffect(activeTts, ttsHelper, isPreview) {
        onDispose {
            playingId = null
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }

    val bannerId = "GA_BANNER"
    val bannerText = "یہاں آپ مختلف سرکاری خدمات کے آڈیو رہنما سن سکتے ہیں۔ کسی بھی گائیڈ کو دبائیں۔"

    val guides = remember {
        listOf(
            AudioGuide(
                id = "ag1",
                titleUrdu = "احساس پروگرام رجسٹریشن",
                subtitleEng = "Ehsaas Registration Guide",
                duration = "0:08",
                durationMillis = 8_000L,
                content = "احساس پروگرام میں رجسٹریشن کے لیے قریبی مرکز جائیں۔ شناختی کارڈ ساتھ لے جائیں۔ 8171 پر SMS کریں۔"
            ),
            AudioGuide(
                id = "ag2",
                titleUrdu = "کسان کارڈ کے فوائد",
                subtitleEng = "Kisan Card Benefits",
                duration = "0:07",
                durationMillis = 7_000L,
                content = "کسان کارڈ سے کھاد، بیج اور زرعی آلات پر سبسڈی ملتی ہے۔ کارڈ قریبی زرعی دفتر سے بنوائیں۔"
            ),
            AudioGuide(
                id = "ag3",
                titleUrdu = "صحت کارڈ کا استعمال",
                subtitleEng = "Health Card Usage",
                duration = "0:07",
                durationMillis = 7_000L,
                content = "صحت کارڈ سے سرکاری ہسپتالوں میں مفت علاج ملتا ہے۔ داخلے پر کارڈ اور شناختی کارڈ دکھائیں۔"
            ),
            AudioGuide(
                id = "ag4",
                titleUrdu = "شکایت درج کرنے کا طریقہ",
                subtitleEng = "How to File Complaint",
                duration = "0:06",
                durationMillis = 6_000L,
                content = "شکایت درج کرنے کے لیے اس ایپ کا شکایت سیکشن استعمال کریں یا 0800-00123 پر کال کریں۔"
            ),
            AudioGuide(
                id = "ag5",
                titleUrdu = "زمین کی رجسٹریشن",
                subtitleEng = "Land Registration Process",
                duration = "0:08",
                durationMillis = 8_000L,
                content = "زمین رجسٹریشن کے لیے پٹواری سے ملیں، تمام کاغذات تیار رکھیں اور مقامی تحصیل میں جمع کریں۔"
            )
        )
    }

    LaunchedEffect(playingId, isPreview) {
        val currentId = playingId ?: return@LaunchedEffect
        if (isPreview) return@LaunchedEffect

        val timeoutMs = when (currentId) {
            bannerId -> 7_000L
            else -> guides.find { it.id == currentId }?.durationMillis ?: 7_000L
        }
        delay(timeoutMs)
        if (playingId == currentId) {
            playingId = null
        }
    }

    fun toggleSpeak(text: String, id: String) {
        if (playingId == id) {
            stopAudio()
        } else {
            playingId = id
            if (!isPreview) {
                activeTts?.stop()
                activeTts?.speak(text, selectedLanguage, id)
            }
        }
    }

    val titleText = when (selectedLanguage) {
        LanguageTag.SINDHI -> "رھنما آڊيو"
        LanguageTag.PASHTO -> "لارښود آډیو"
        else -> "رہنما آڈیو"
    }

    Scaffold(
        containerColor = GuidAudioBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GuidAudioBlue)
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
                            text = "Guide Audio · tap to play",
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
                                stopAudio()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { toggleSpeak(bannerText, bannerId) },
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
                            .background(GuidAudioBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playingId == bannerId) {
                                Icons.Default.Pause
                            } else {
                                Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = "Speak",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "کسی بھی آڈیو گائیڈ کو دبا کر سنیں۔ پڑھنا نہیں جانتے؟ کوئی بات نہیں!",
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
                text = "آڈیو رہنما",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111812),
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(textDirection = TextDirection.Rtl)
            )

            guides.forEach { guide ->
                val isPlaying = playingId == guide.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { toggleSpeak(guide.content, guide.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPlaying) Color(0xFFE3F0FC) else Color.White
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isPlaying) GuidAudioBlue.copy(alpha = 0.5f) else Color(0xFFE0E0E0)
                    ),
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
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isPlaying) GuidAudioBlue else Color(0xFFE3F0FC)
                                )
                                .clickable { toggleSpeak(guide.content, guide.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = if (isPlaying) Color.White else GuidAudioBlue,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = guide.titleUrdu,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111812),
                                textAlign = TextAlign.End,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Text(
                                text = guide.subtitleEng,
                                fontSize = 12.sp,
                                color = Color(0xFF636B64),
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isPlaying) {
                                    Text(
                                        text = "▶ چل رہا ہے...",
                                        fontSize = 12.sp,
                                        color = GuidAudioBlue,
                                        fontWeight = FontWeight.SemiBold,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = guide.duration,
                                    fontSize = 12.sp,
                                    color = Color(0xFF636B64)
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = Color(0xFF636B64),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Guide Audio Screen")
@Composable
private fun GuideAudioScreenPreview() {
    GuideAudioScreen(
        onBack = {},
        onNavigateTo = {},
        selectedLanguage = LanguageTag.URDU
    )
}