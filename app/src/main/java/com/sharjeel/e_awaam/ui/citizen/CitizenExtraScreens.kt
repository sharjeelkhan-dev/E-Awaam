package com.sharjeel.e_awaam.ui.citizen

import android.content.Intent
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
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper
import java.security.MessageDigest

private val CitizenBlue = Color(0xFF1361BA)
private val CitizenBg = Color(0xFFF5F8F5)
private val CitizenSoftBlue = Color(0xFFE8F1FC)

@Composable
fun CitizenTopBar(
    urduTitle: String,
    englishSubtitle: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CitizenBlue)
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
                .clickable { onBack() },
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
                text = urduTitle,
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
                text = englishSubtitle,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 12.sp,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CitizenAudioBanner(
    urduText: String,
    onSpeakClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSpeakClick() },
        colors = CardDefaults.cardColors(containerColor = CitizenSoftBlue),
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
                    .background(CitizenBlue, CircleShape),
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
                text = urduText,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = Color(0xFF111812),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
        }
    }
}

// ============================================================
// DEADLINES SCREEN (F12)
// ============================================================

@Composable
fun DeadlinesScreen(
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
    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }
    fun speak(t: String) {
        if (isPreview) return
        activeTts?.stop()
        activeTts?.speak(t, selectedLanguage, "DL_${t.hashCode()}")
    }

    data class Deadline(
        val title: String,
        val eng: String,
        val date: String,
        val daysLeft: Int,
        val category: String,
        val isUrgent: Boolean
    )

    val deadlines = remember {
        listOf(
            Deadline("گندم سبسڈی رجسٹریشن", "Wheat Subsidy Registration", "30 نومبر 2026", 3, "زراعت", true),
            Deadline("بجلی بل ادائیگی", "Electricity Bill Payment", "15 دسمبر 2026", 18, "یوٹیلیٹی", false),
            Deadline("کھاد واؤچر درخواست", "Fertilizer Voucher Apply", "1 جنوری 2027", 35, "زراعت", false),
            Deadline("پاسپورٹ تجدید", "Passport Renewal", "28 فروری 2027", 93, "دستاویز", false),
            Deadline("شناختی کارڈ تجدید", "CNIC Renewal", "15 مارچ 2027", 108, "دستاویز", false),
            Deadline("تعلیمی وظیفہ درخواست", "Education Stipend Application", "31 دسمبر 2026", 34, "تعلیم", false),
        )
    }

    var activeReminders by remember { mutableStateOf(setOf<String>()) }
    var lastReminderMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = CitizenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CitizenTopBar(
                urduTitle = "آخری تاریخیں",
                englishSubtitle = "Deadlines & Bill Reminders",
                onBack = {
                    if (!isPreview) activeTts?.stop()
                    onBack()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CitizenAudioBanner(
                urduText = "تمام آنے والی آخری تاریخیں یہاں ہیں۔ سننے کے لیے ہر ہیڈنگ کے ساتھ آڈیو بٹن دبائیں۔",
                onSpeakClick = {
                    speak("تمام آنے والی آخری تاریخیں یہاں ہیں۔ سننے کے لیے ہر ہیڈنگ کے ساتھ آڈیو بٹن دبائیں۔")
                }
            )

            if (activeReminders.isNotEmpty() && lastReminderMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color(0xFF2E7D32))
                            Text(
                                text = lastReminderMessage.orEmpty(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1B5E20),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                        Text(
                            text = "فعال الارم (${activeReminders.size}): ${activeReminders.joinToString("، ")}",
                            fontSize = 12.sp,
                            color = Color(0xFF2E7D32),
                            textAlign = TextAlign.End,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }
            }

            deadlines.forEach { d ->
                val urgentColor = if (d.isUrgent) Color(0xFFFCE8E6) else Color.White
                val urgentBorder = if (d.isUrgent) Color(0xFFF1B0A8) else Color(0xFFE1E8E2)
                val daysColor = when {
                    d.daysLeft <= 7 -> Color(0xFFC5221F)
                    d.daysLeft <= 30 -> Color(0xFFE65100)
                    else -> Color(0xFF2E7D32)
                }
                val isReminderActive = d.title in activeReminders
                val spokenSummary = "${d.title}۔ ${d.daysLeft} دن باقی ہیں۔ آخری تاریخ ${d.date} ہے۔"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { speak(spokenSummary) },
                    colors = CardDefaults.cardColors(containerColor = urgentColor),
                    border = BorderStroke(1.dp, urgentBorder),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (isReminderActive) {
                                    activeReminders = activeReminders - d.title
                                    lastReminderMessage = "«${d.title}» کا الارم بند کر دیا گیا۔"
                                    speak("${d.title} کا الارم بند کر دیا گیا۔")
                                } else {
                                    activeReminders = activeReminders + d.title
                                    lastReminderMessage = "«${d.title}» کا الارم سیٹ ہو گیا!"
                                    speak("${d.title} کا الارم سیٹ ہو گیا۔")
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = if (isReminderActive) Color(0xFFE8F5E9) else Color(
                                        0xFFF3F6F9
                                    ),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = if (isReminderActive) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                contentDescription = "Toggle Reminder Alarm",
                                tint = if (isReminderActive) Color(0xFF2E7D32) else CitizenBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(CitizenSoftBlue)
                                        .clickable { speak(spokenSummary) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Listen alert",
                                        tint = CitizenBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }

                                if (d.isUrgent) {
                                    Surface(color = Color(0xFFFFD8D6), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "فوری!",
                                            fontSize = 11.sp,
                                            color = Color(0xFFC5221F),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            style = TextStyle(textDirection = TextDirection.Rtl)
                                        )
                                    }
                                }

                                Text(
                                    text = d.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111812),
                                    textAlign = TextAlign.End,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }

                            Text(
                                text = d.date,
                                fontSize = 13.sp,
                                color = Color(0xFF636B64),
                                textAlign = TextAlign.End,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )

                            Surface(
                                color = Color(0xFFF0F3F6),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = d.category,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF4B5563),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(
                                    daysColor.copy(alpha = 0.12f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${d.daysLeft}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = daysColor
                                )
                                Text(
                                    text = "دن",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = daysColor
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


// ============================================================
// RECEIPT HASH SCREEN (F14)
// ============================================================

@Composable
fun ReceiptHashScreen(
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
    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }
    fun speak(t: String) {
        if (isPreview) return
        activeTts?.stop()
        activeTts?.speak(t, selectedLanguage, "RH_${t.hashCode()}")
    }

    var inputText by remember { mutableStateOf("") }
    var hashResult by remember { mutableStateOf<String?>(null) }

    fun generateHash(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(32)
    }

    Scaffold(
        containerColor = CitizenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CitizenTopBar(
                urduTitle = "رسید ہیش کوڈ",
                englishSubtitle = "Receipt Hash & Merkle Anchor",
                onBack = {
                    if (!isPreview) activeTts?.stop()
                    onBack()
                }
            )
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
            CitizenAudioBanner(
                urduText = "رسید کا نمبر درج کریں اور SHA-256 ڈیجیٹل ہیش حاصل کریں۔ یہ ہیش چھیڑخانی ثابت کرتا ہے۔",
                onSpeakClick = {
                    speak("رسید کا نمبر درج کریں اور SHA-256 ڈیجیٹل ہیش حاصل کریں۔ یہ ہیش چھیڑخانی ثابت کرتا ہے۔")
                }
            )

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
                            text = "رسید یا ٹریکنگ نمبر درج کریں",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CitizenBlue,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            label = {
                                Text(
                                    text = "رسید نمبر یا کوئی بھی متن",
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            },
                            leadingIcon = { Icon(Icons.Outlined.Tag, contentDescription = null, tint = CitizenBlue) },
                            textStyle = TextStyle(textDirection = TextDirection.Ltr, textAlign = TextAlign.Start),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    hashResult = generateHash(inputText)
                                    speak("SHA-256 ہیش بن گئی۔ یہ کوڈ یاد رکھیں۔")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CitizenBlue),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ہیش کوڈ بنائیں (Generate Hash)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            hashResult?.let { hash ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2A1D)),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(20.dp))
                            Text(
                                text = "SHA-256 ہیش کوڈ",
                                fontSize = 14.sp,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                        Text(
                            text = hash,
                            fontSize = 14.sp,
                            color = Color(0xFF90EE90),
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                        HorizontalDivider(color = Color(0xFF2E4A32))
                        Text(
                            text = "آن ڈیوائس SHA-256 کرپٹوگرافک ہیش",
                            fontSize = 12.sp,
                            color = Color(0xFF7CB87E),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { speak("ہیش کوڈ $hash") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFF4CAF50))
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("سنیں", color = Color(0xFF4CAF50), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { onNavigateTo("evidence_engine") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("ثبوت انجن", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            val whyShaPoints = listOf(
                "• ہر رسید کا منفرد ڈیجیٹل دستخط",
                "• کوئی بھی تبدیلی فوراً پکڑی جا سکتی ہے",
                "• آن ڈیوائس — انٹرنیٹ کے بغیر کام کرتا ہے"
            )
            val whyShaAudioText = "ایس ایچ اے ٹو ففٹی سکس کیوں؟ " +
                    whyShaPoints.joinToString("۔ ") { it.removePrefix("•").trim() } + "۔"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { speak(whyShaAudioText) },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9E7)),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SHA-256 کیوں؟",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF744210),
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(CitizenSoftBlue)
                                    .clickable { speak(whyShaAudioText) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Listen",
                                    tint = CitizenBlue,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                        }
                        whyShaPoints.forEach { point ->
                            Text(
                                text = point,
                                fontSize = 13.sp,
                                color = Color(0xFF744210),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================
// APPEAL GUIDE SCREEN (F15)
// ============================================================

@Composable
fun AppealGuideScreen(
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
    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }
    fun speak(t: String) {
        if (isPreview || t.isBlank()) return
        activeTts?.stop()
        activeTts?.speak(t, selectedLanguage, "AG_${t.hashCode()}")
    }

    data class AppealStep(val num: Int, val title: String, val detail: String, val timeframe: String)
    data class HelplineItem(val displayText: String, val spokenText: String)

    val steps = remember {
        listOf(
            AppealStep(
                num = 1,
                title = "محکمے کے شکایتی افسر سے رابطہ",
                detail = "متعلقہ محکمے کے فوکل پرسن یا شکایتی افسر سے تحریری شکایت کریں۔",
                timeframe = "7-14 دن"
            ),
            AppealStep(
                num = 2,
                title = "صوبائی محتسب",
                detail = "اگر محکمہ جواب نہ دے تو صوبائی محتسب کو درخواست دیں۔ یہ سروس مفت ہے۔",
                timeframe = "21-30 دن"
            ),
            AppealStep(
                num = 3,
                title = "وفاقی محتسب",
                detail = "وفاقی اداروں کے مسائل کے لیے 1056 پر کال کریں یا آن لائن درخواست دیں۔",
                timeframe = "30-60 دن"
            ),
            AppealStep(
                num = 4,
                title = "سائبر ٹریبونل / عدالت",
                detail = "آخری مرحلے کے طور پر متعلقہ ٹریبونل یا عدالت سے رجوع کریں۔",
                timeframe = "60+ دن"
            )
        )
    }

    val helplines = remember {
        listOf(
            HelplineItem(
                displayText = "• وفاقی محتسب: 1056",
                spokenText = "وفاقی محتسب ہیلپ لائن نمبر 1056۔"
            ),
            HelplineItem(
                displayText = "• پاکستان سٹیزن پورٹل: 0800-00123",
                spokenText = "پاکستان سٹیزن پورٹل ہیلپ لائن نمبر 0800-00123۔"
            ),
            HelplineItem(
                displayText = "• سائبر کرائم: 1991",
                spokenText = "سائبر کرائم ہیلپ لائن نمبر 1991۔"
            )
        )
    }
    val allHelplinesAudioText = "اہم ہیلپ لائنز۔ " +
            helplines.joinToString("۔ ") { it.spokenText }

    var currentStep by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = CitizenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CitizenTopBar(
                urduTitle = "اپیل رہنما",
                englishSubtitle = "Appeal & Escalation Guide",
                onBack = {
                    if (!isPreview) activeTts?.stop()
                    onBack()
                }
            )
        },
        bottomBar = {
            Surface(modifier = Modifier.fillMaxWidth(), color = Color.White, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            speak("اپیل کے چار مراحل ہیں۔ پہلا مرحلہ: محکمے سے رابطہ۔ دوسرا: صوبائی محتسب۔ تیسرا: وفاقی محتسب۔ چوتھا: عدالت۔")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("سنیں", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Button(
                        onClick = { onNavigateTo("offline_complaints") },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CitizenBlue),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("شکایت درج کریں", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CitizenAudioBanner(
                urduText = "مسترد درخواست یا شکایت؟ اپیل کا قدم بہ قدم رہنما۔ کسی بھی مرحلے کو دبائیں۔",
                onSpeakClick = {
                    speak("مسترد درخواست یا شکایت؟ اپیل کا قدم بہ قدم رہنما۔ کسی بھی مرحلے کو دبائیں۔")
                }
            )

            steps.forEachIndexed { idx, step ->
                val isActive = currentStep == idx
                val stepAudioText = "مرحلہ ${step.num}۔ ${step.title}۔ ${step.detail}۔ متوقع وقت: ${step.timeframe}"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            currentStep = idx
                            speak(stepAudioText)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) Color(0xFFE3F0FC) else Color.White
                    ),
                    border = BorderStroke(
                        width = if (isActive) 2.dp else 1.dp,
                        color = if (isActive) CitizenBlue else Color(0xFFE1E8E2)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(CitizenSoftBlue)
                                .clickable {
                                    currentStep = idx
                                    speak(stepAudioText)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen Step ${step.num}",
                                tint = CitizenBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = step.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) CitizenBlue else Color(0xFF111812),
                                textAlign = TextAlign.End,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Text(
                                text = step.detail,
                                fontSize = 13.sp,
                                color = Color(0xFF636B64),
                                lineHeight = 20.sp,
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Surface(
                                color = Color(0xFFF0F3F6),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = step.timeframe,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF4B5563),
                                        style = TextStyle(textDirection = TextDirection.Ltr)
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.Timer,
                                        contentDescription = null,
                                        tint = Color(0xFF4B5563),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    if (isActive) CitizenBlue else Color(0xFFE5E7EB),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${step.num}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) Color.White else Color(0xFF4B5563)
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { speak(allHelplinesAudioText) },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9E7)),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "اہم ہیلپ لائنز",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF744210),
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(CitizenSoftBlue)
                                    .clickable { speak(allHelplinesAudioText) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Listen All Helplines",
                                    tint = CitizenBlue,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        helplines.forEach { item ->
                            Text(
                                text = item.displayText,
                                fontSize = 13.sp,
                                color = Color(0xFF744210),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================
// CITIZEN HELP SCREEN (F16)
// ============================================================

@Composable
fun CitizenHelpScreen(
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

    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }

    fun speak(t: String) {
        if (isPreview || t.isBlank()) return
        activeTts?.stop()
        activeTts?.speak(t, selectedLanguage, "CH_${t.hashCode()}")
    }
    fun dialNumber(phone: String) {
        if (isPreview || phone.isBlank()) return
        activeTts?.stop()
        val intent = Intent(Intent.ACTION_DIAL, "tel:$phone".toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    data class HelpLine(
        val name: String,
        val number: String,
        val desc: String,
        val color: Color
    )

    val helplines = remember {
        listOf(
            HelpLine("پاکستان سٹیزن پورٹل", "0800-00123", "شکایات اور معلومات کے لیے مفت کال", Color(0xFF1361BA)),
            HelpLine("وفاقی محتسب", "1056", "وفاقی سطح کی شکایات", Color(0xFF7B1FA2)),
            HelpLine("سائبر کرائم ہیلپ لائن", "1991", "آن لائن فراڈ اور سائبر جرائم", Color(0xFFC5221F)),
            HelpLine("احساس ہیلپ لائن", "0800-26477", "احساس / BISP مسائل", Color(0xFF0288D1)),
            HelpLine("قومی صحت ہیلپ لائن", "1166", "صحت مسائل اور معلومات", Color(0xFF2E7D32)),
            HelpLine("محکمہ زراعت", "0800-15000", "زرعی مسائل اور سبسڈی", Color(0xFF388E3C))
        )
    }

    val allHelplinesAudioText = remember(helplines) {
        "ہیلپ لائن نمبرز۔ " + helplines.joinToString("۔ ") { "${it.name}، نمبر ${it.number}، ${it.desc}" } + "۔"
    }

    Scaffold(
        containerColor = CitizenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CitizenTopBar(
                urduTitle = "شہری مدد",
                englishSubtitle = "Citizen Help & Support",
                onBack = {
                    if (!isPreview) activeTts?.stop()
                    onBack()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CitizenAudioBanner(
                urduText = "کسی بھی مسئلے کے لیے ہیلپ لائن نمبر دبائیں۔ مفت کال سروسز دستیاب ہیں۔",
                onSpeakClick = {
                    speak("کسی بھی مسئلے کے لیے ہیلپ لائن نمبر دبائیں۔ مفت کال سروسز دستیاب ہیں۔")
                }
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { speak(allHelplinesAudioText) }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ہیلپ لائن نمبرز",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111812),
                        textAlign = TextAlign.Start,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
            }

            helplines.forEach { h ->
                val spokenLine = "${h.name}۔ نمبر ${h.number}۔ ${h.desc}"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { speak(spokenLine) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE1E8E2)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(h.color)
                                .clickable { dialNumber(h.number) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Call ${h.name}",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Surface(
                            color = h.color.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable { dialNumber(h.number) }
                        ) {
                            Text(
                                text = h.number,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = h.color,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center,
                                style = TextStyle(textDirection = TextDirection.Ltr),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = h.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111812),
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(CitizenSoftBlue)
                                            .clickable { speak(spokenLine) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Listen ${h.name}",
                                            tint = CitizenBlue,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = h.desc,
                                fontSize = 12.sp,
                                color = Color(0xFF636B64),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                    }
                }
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        speak("ای عوام کا صوتی معاون ہر اسکرین پر مائیک بٹن دبا کر استعمال کیا جا سکتا ہے۔")
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF2E7D32), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "ای عوام صوتی معاون",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20),
                            textAlign = TextAlign.End,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Text(
                            text = "ہر اسکرین پر مائیک بٹن دبائیں اور سوال پوچھیں",
                            fontSize = 12.sp,
                            color = Color(0xFF388E3C),
                            textAlign = TextAlign.End,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, device = Devices.PIXEL_7, name = "Deadlines Screen Preview")
@Composable
internal fun DeadlinesScreenPreview() {
    DeadlinesScreen(onBack = {}, selectedLanguage = LanguageTag.URDU, ttsHelper = null)
}
@Preview(showBackground = true, showSystemUi = true, device = Devices.PIXEL_7, name = "Receipt Hash Screen Preview")
@Composable
internal fun ReceiptHashScreenPreview() {
    ReceiptHashScreen(onBack = {}, selectedLanguage = LanguageTag.URDU, ttsHelper = null)
}
@Preview(showBackground = true, showSystemUi = true, device = Devices.PIXEL_7, name = "Appeal Guide Screen Preview")
@Composable
internal fun AppealGuideScreenPreview() {
    AppealGuideScreen(onBack = {}, selectedLanguage = LanguageTag.URDU, ttsHelper = null)
}
@Preview(showBackground = true, showSystemUi = true, device = Devices.PIXEL_7, name = "Citizen Help Screen Preview")
@Composable
internal fun CitizenHelpScreenPreview() {
    CitizenHelpScreen(onBack = {}, selectedLanguage = LanguageTag.URDU, ttsHelper = null)
}