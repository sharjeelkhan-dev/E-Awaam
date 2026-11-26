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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper

private val HeaderBlue = Color(0xFF1361BA)
private val ScreenBg = Color(0xFFF7F9FB)
private val CardBorder = Color(0xFFD7E6D5)
private val GreenCheckBg = Color(0xFF1E6F36)
private val YellowClockBg = Color(0xFFEAB308)
private val InstructionBlueBg = Color(0xFFE8F1FC)
private val DarkGreenYesBg = Color(0xFF164E22)
private val RedNoBg = Color(0xFFFCE8E6)
private val RedNoBorder = Color(0xFFF1B0A8)
private val RedNoText = Color(0xFFC5221F)
private val NoticeYellowBg = Color(0xFFFEF9E7)
private val NoticeYellowText = Color(0xFF744210)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF64748B)

private data class ComplaintStrings(
    val title: String,
    val subtitle: String,
    val step1Date: String,
    val step1Text: String,
    val step2Tracking: String,
    val step2Text: String,
    val step3Date: String,
    val step3Text: String,
    val question: String,
    val yesText: String,
    val noText: String,
    val noticeText: String,
    val resubmitButton: String,
    val noReplySpeech: String,
    val yesReplySpeech: String,
    val openEvidenceSpeech: String
)

private fun complaintStringsFor(lang: LanguageTag): ComplaintStrings = when (lang) {
    LanguageTag.URDU -> ComplaintStrings(
        title = "میری شکایت",
        subtitle = "Complaint · closure check",
        step1Date = "5 نومبر",
        step1Text = "درج کی گئی",
        step2Tracking = "EA-2026-0123",
        step2Text = "رسید نمبر محفوظ",
        step3Date = "12 نومبر",
        step3Text = "محکمے نے بند کی",
        question = "محکمے کے مطابق شکایت بند ہو گئی۔ کیا آپ کا مسئلہ حل ہو گیا؟",
        yesText = "ہاں",
        noText = "نہیں",
        noticeText = "آپ کا جواب رسید کے ساتھ محفوظ ہوگا۔ یہ حالت آپ کی بتائی ہوئی ہے، تصدیق شدہ نہیں۔",
        resubmitButton = "ثبوت کے ساتھ دوبارہ بھیجیں",
        noReplySpeech = "مسئلہ حل نہیں ہوا۔ ثبوت کے ساتھ دوبارہ بھیجیں۔",
        yesReplySpeech = "شکایت کا مسئلہ حل ہو گیا ہے۔ شکریہ۔",
        openEvidenceSpeech = "ثبوت کیمرہ کھولا جا رہا ہے۔"
    )

    LanguageTag.PUNJABI -> ComplaintStrings(
        title = "میری شکایت",
        subtitle = "Complaint · closure check",
        step1Date = "5 نومبر",
        step1Text = "درج کی گئی",
        step2Tracking = "EA-2026-0123",
        step2Text = "رسید نمبر محفوظ",
        step3Date = "12 نومبر",
        step3Text = "محکمے نے بند کی",
        question = "محکمے دے مطابق شکایت بند ہو گئی۔ کیا تہاڈا مسئلہ حل ہو گیا؟",
        yesText = "ہاں",
        noText = "نہیں",
        noticeText = "تہاڈا جواب رسید دے نال سانبھیا جائے گا۔ یہ حالت تہاڈی دسی ہوئی اے، تصدیق شدہ نہیں۔",
        resubmitButton = "ثبوت دے نال مڑ بھیجو",
        noReplySpeech = "مسئلہ حل نہیں ہویا۔ ثبوت دے نال مڑ بھیجو۔",
        yesReplySpeech = "شکایت دا مسئلہ حل ہو گیا اے۔ شکریہ۔",
        openEvidenceSpeech = "ثبوت کیمرہ کھولیا جا رہیا اے۔"
    )

    LanguageTag.SARAIKI -> ComplaintStrings(
        title = "میݙی شکایت",
        subtitle = "Complaint · closure check",
        step1Date = "5 نومبر",
        step1Text = "درج تھی گئی",
        step2Tracking = "EA-2026-0123",
        step2Text = "رسید نمبر محفوظ",
        step3Date = "12 نومبر",
        step3Text = "محکمے بند کیتی",
        question = "محکمے دے مطابق شکایت بند تھی گئی۔ کیا تہاڈا مسئلہ حل تھی گیا؟",
        yesText = "ہاں",
        noText = "نہیں",
        noticeText = "تہاڈا جواب رسید دے نال محفوظ تھیسی۔ یہ حالت تہاڈی ڈسائی ہوئی ہے، تصدیق شدہ کائنی۔",
        resubmitButton = "ثبوت دے نال ول بھیجو",
        noReplySpeech = "مسئلہ حل کائنی تھیا۔ ثبوت دے نال ول بھیجو۔",
        yesReplySpeech = "شکایت دا مسئلہ حل تھی گیا ہے۔ شکریہ۔",
        openEvidenceSpeech = "ثبوت کیمرہ کھولا ویندا پئے۔"
    )

    LanguageTag.SINDHI -> ComplaintStrings(
        title = "منهنجي شڪايت",
        subtitle = "Complaint · closure check",
        step1Date = "5 نومبر",
        step1Text = "درج ڪئي وئي",
        step2Tracking = "EA-2026-0123",
        step2Text = "رسيد نمبر محفوظ",
        step3Date = "12 نومبر",
        step3Text = "محڪمي بند ڪئي",
        question = "محڪمي مطابق شڪايت بند ٿي وئي. ڇا توهان جو مسئلو حل ٿي ويو؟",
        yesText = "ها",
        noText = "نه",
        noticeText = "توهان جو جواب رسيد سان گڏ محفوظ ٿيندو. اهي حالتون توهان جي ٻڌايل آهن، تصديق ٿيل ناهن.",
        resubmitButton = "ثبوت سان ٻيهر موڪليو",
        noReplySpeech = "مسئلو حل نه ٿيو. ثبوت سان ٻيهر موڪليو.",
        yesReplySpeech = "شڪايت جو مسئلو حل ٿي ويو آهي. مهرباني.",
        openEvidenceSpeech = "ثبوت ڪئميرا کوليو پيو وڃي."
    )

    LanguageTag.PASHTO -> ComplaintStrings(
        title = "زما شکایت",
        subtitle = "Complaint · closure check",
        step1Date = "5 نومبر",
        step1Text = "ثبت شو",
        step2Tracking = "EA-2026-0123",
        step2Text = "د رسید شمیره خوندي شوه",
        step3Date = "12 نومبر",
        step3Text = "ادارې وتړله",
        question = "د ادارې له مخې شکایت بند شو. ایا ستاسو ستونزه حل شوې؟",
        yesText = "هو",
        noText = "نه",
        noticeText = "ستاسو ځواب به له رسید سره خوندي شي. دا ستاسو لخوا راپور شوی حالت دی، تایید شوی نه دی.",
        resubmitButton = "له ثبوت سره بیا واستوئ",
        noReplySpeech = "ستونزه حل نه شوه. له ثبوت سره بیا واستوئ.",
        yesReplySpeech = "د شکایت ستونزه حل شوې ده. مننه.",
        openEvidenceSpeech = "د ثبوت کیمره پرانیستل کیږي."
    )
}

@Composable
fun OfflineComplaintsScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null,
    autoSpeakOnEnter: Boolean = false
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = remember(selectedLanguage) { complaintStringsFor(selectedLanguage) }
    val scrollState = rememberScrollState()

    var userChoice by remember { mutableStateOf<Boolean?>(null) }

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

    fun buildFullScreenSpeech(): String {
        val timelineText = "${strings.step1Date} ${strings.step1Text}۔ " +
                "${strings.step2Text} ${strings.step2Tracking}۔ " +
                "${strings.step3Date} ${strings.step3Text}"
        return "${strings.title}۔ ${strings.question}۔ $timelineText۔ ${strings.noticeText}۔ ${strings.resubmitButton}"
    }

    fun speakFullScreenContent() {
        if (isPreview) return
        activeTts?.stop()
        activeTts?.speak(buildFullScreenSpeech(), selectedLanguage, "COMPLAINT_FULL_SCREEN")
    }

    LaunchedEffect(selectedLanguage, autoSpeakOnEnter, isPreview) {
        if (!isPreview && autoSpeakOnEnter) {
            speakFullScreenContent()
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderBlue)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable {
                            if (!isPreview) activeTts?.stop()
                            onBack()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = strings.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.subtitle,
                        color = Color.White.copy(alpha = 0.85f),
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
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            if (!isPreview) {
                                activeTts?.stop()
                                activeTts?.speak(strings.openEvidenceSpeech, selectedLanguage)
                            }
                            onNavigateTo("evidence_engine")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = strings.resubmitButton,
                                fontSize = 18.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Audio Question Prompt Card placed on top like other screens
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { speakFullScreenContent() },
                colors = CardDefaults.cardColors(containerColor = InstructionBlueBg),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(HeaderBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Audio Instruction",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = strings.question,
                        fontSize = 17.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Timeline Status Ladder Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { speakFullScreenContent() },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    // Row 1: Registered
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.step1Date,
                            fontSize = 14.sp,
                            color = MutedText,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = strings.step1Text,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(GreenCheckBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                    // Row 2: Receipt Stored
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.step2Tracking,
                            fontSize = 14.sp,
                            color = MutedText,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = strings.step2Text,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(GreenCheckBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                    // Row 3: Department Marked Closed
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.step3Date,
                            fontSize = 14.sp,
                            color = MutedText,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = strings.step3Text,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(YellowClockBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Side-by-Side Response Buttons (No on left, Yes on right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // NO button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            userChoice = false
                            if (!isPreview) {
                                activeTts?.stop()
                                activeTts?.speak(strings.noReplySpeech, selectedLanguage)
                            }
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (userChoice == false) Color(0xFFF9D6D2) else RedNoBg
                    ),
                    border = BorderStroke(1.5.dp, RedNoBorder),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = RedNoText,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.noText,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = RedNoText
                        )
                    }
                }

                // YES button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            userChoice = true
                            if (!isPreview) {
                                activeTts?.stop()
                                activeTts?.speak(strings.yesReplySpeech, selectedLanguage)
                            }
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (userChoice == true) GreenCheckBg else DarkGreenYesBg
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.yesText,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Disclosure / Notice Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { speakFullScreenContent() },
                colors = CardDefaults.cardColors(containerColor = NoticeYellowBg),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = strings.noticeText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = NoticeYellowText,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Offline Complaints Preview")
@Composable
private fun OfflineComplaintsScreenPreview() {
    OfflineComplaintsScreen(onBack = {})
}