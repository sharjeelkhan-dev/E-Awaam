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
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag

private val HeaderBlue = Color(0xFF1361BA)
private val ScreenBg = Color(0xFFF7F9FB)
private val BannerBlueBg = Color(0xFFE8F1FC)
private val LanguageCardBg = Color(0xFFFFFFFF)
private val LanguageCardBorder = Color(0xFFBFD7F2)
private val FooterSageBg = Color(0xFFEAF4E9)
private val DarkText = Color(0xFF111812)
private val FooterText = Color(0xFF647D66)

private const val HEADER_TITLE_TEXT = "اپنی زبان چنیں"
private const val HEADER_SUBTITLE_TEXT = "Choose language · first launch"
private const val DEFAULT_PROMPT_TEXT = "زبان کے بٹن کو دبائیں۔ آپ کو اسی زبان میں آواز سنائی دے گی۔"
private const val FOOTER_NOTICE_TEXT = "کچھ ڈاؤن لوڈ کرنے یا لکھنے کی ضرورت نہیں۔ ایپ فوراً چلتی ہے۔"

private data class LanguageOptionUi(
    val id: String,
    val label: String,
    val tag: LanguageTag,
    val spokenSentence: String
)

private fun buildLanguageOptions(): List<LanguageOptionUi> = listOf(
    LanguageOptionUi(
        id = "urdu",
        label = LanguageTag.URDU.nativeName,
        tag = LanguageTag.URDU,
        spokenSentence = "آپ نے اردو منتخب کی ہے۔ اب آپ بول کر بات کر سکتے ہیں۔ ای عوام میں خوش آمدید!"
    ),
    LanguageOptionUi(
        id = "punjabi",
        label = LanguageTag.PUNJABI.nativeName,
        tag = LanguageTag.PUNJABI,
        spokenSentence = "تسی پنجابی چن لئی اے۔ ہن تسی بول کے گل کر سکدے او۔ ای عوام وچ جی آیاں نوں!"
    ),
    LanguageOptionUi(
        id = "sindhi",
        label = LanguageTag.SINDHI.nativeName,
        tag = LanguageTag.SINDHI,
        spokenSentence = "توهان سنڌي چونڊي آهي. هاڻي توهان ڳالهائي سگهو ٿا. اي عوام ۾ خوش آمدید!"
    ),
    LanguageOptionUi(
        id = "pashto",
        label = LanguageTag.PASHTO.nativeName,
        tag = LanguageTag.PASHTO,
        spokenSentence = "تاسو پښتو غوره کړه. اوس تاسو په غږ خبرې کولی شئ. ای عوام ته ښه راغلاست!"
    ),
    LanguageOptionUi(
        id = "saraiki",
        label = LanguageTag.SARAIKI.nativeName,
        tag = LanguageTag.SARAIKI,
        spokenSentence = "تساں سرائیکی چݨی اے۔ ہݨ تساں ڳالھ کر سڳدے وے۔ ای عوام وچ خوش آمدید!"
    )
)

@Composable
fun LanguageSelectionScreen(
    onLanguageSelected: (LanguageTag) -> Unit,
    onPlayPromptAudio: () -> Unit = {},
    onPreviewLanguageAudio: (LanguageTag, String) -> Unit = { _, _ -> }
) {
    val scrollState = rememberScrollState()
    val options = remember { buildLanguageOptions() }
    var selectedOption by remember { mutableStateOf<LanguageOptionUi?>(null) }

    fun handleOptionSelected(option: LanguageOptionUi) {
        selectedOption = option
        onPreviewLanguageAudio(option.tag, option.spokenSentence)
        onLanguageSelected(option.tag)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = ScreenBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HeaderBlue)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = HEADER_TITLE_TEXT,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = HEADER_SUBTITLE_TEXT,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Instruction Banner Card (Audio icon at end / left in RTL)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            val active = selectedOption
                            if (active != null) {
                                onPreviewLanguageAudio(active.tag, active.spokenSentence)
                            } else {
                                onPlayPromptAudio()
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = BannerBlueBg),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = DEFAULT_PROMPT_TEXT,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = DarkText,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(HeaderBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Audio Instruction",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Language Cards List (Audio icon at end on tapped/selected language)
                options.forEach { option ->
                    val isSelected = selectedOption?.id == option.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { handleOptionSelected(option) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFE1EFFD) else LanguageCardBg
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.2.dp,
                            color = if (isSelected) HeaderBlue else LanguageCardBorder
                        ),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.label,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            onPreviewLanguageAudio(option.tag, option.spokenSentence)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "Selected Language Audio",
                                        tint = HeaderBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Footer Notice Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = FooterSageBg),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = FOOTER_NOTICE_TEXT,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = FooterText,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Language Selection Preview")
@Composable
private fun LanguageSelectionScreenPreview() {
    LanguageSelectionScreen(onLanguageSelected = {})
}