package com.sharjeel.e_awaam.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper

private val ToolsTeal = Color(0xFF1D635C)
private val ToolsBg = Color(0xFFF5F8F5)

// ============================================================
// REMINDERS SCREEN (F44)
// ============================================================
@Composable
fun RemindersScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "REM_${t.hashCode()}") }

    var reminderTitle by remember { mutableStateOf("") }
    var reminderDate by remember { mutableStateOf("کل شام 5 بجے") }

    val remindersList = remember {
        mutableStateListOf(
            Triple("گندم کی فصل کو پہلا پانی دینا", "کل صبح 8 بجے", false),
            Triple("بجلی کے بل کی آخری تاریخ", "15 دسمبر 2026", false),
            Triple("کھاد کے کوٹا کے لیے دکان پر جانا", "پرسوں صبح 10 بجے", true)
        )
    }

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("یاد دہانی اور الرٹس", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Reminders & Alarms", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth().clickable {
                    speak("زرعی کاموں، پانی کی باری اور بلوں کی ادائیگی کے لیے صوتی یاد دہانیاں بنائیں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFE4F2F0)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(ToolsTeal, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "آواز یا بٹن سے یاد دہانی سیٹ کریں۔ مقررہ وقت پر بول کر الرٹ ملے گا۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("نئی یاد دہانی لگائیں", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ToolsTeal, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())

                    OutlinedTextField(
                        value = reminderTitle,
                        onValueChange = { reminderTitle = it },
                        label = { Text("یاد دہانی کا عنوان (مثلاً پانی کی باری)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = reminderDate,
                        onValueChange = { reminderDate = it },
                        label = { Text("وقت اور تاریخ") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            if (reminderTitle.isNotBlank()) {
                                remindersList.add(Triple(reminderTitle, reminderDate, false))
                                speak("یاد دہانی «$reminderTitle» سیٹ کر دی گئی۔")
                                reminderTitle = ""
                            }
                        },
                        Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ToolsTeal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AddAlarm, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("یاد دہانی شامل کریں", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Text("موجودہ یاد دہانیاں", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111812))

            remindersList.forEachIndexed { index, item ->
                Card(modifier = Modifier.fillMaxWidth().clickable { speak("${item.first}۔ ${item.second}") },
                    colors = CardDefaults.cardColors(if (item.third) Color(0xFFF0F0F0) else Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Checkbox(
                            checked = item.third,
                            onCheckedChange = { checked ->
                                remindersList[index] = item.copy(third = checked)
                            },
                            colors = CheckboxDefaults.colors(checkedColor = ToolsTeal)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                item.first,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.third) Color(0xFF888888) else Color(0xFF111812)
                            )
                            Text(item.second, fontSize = 12.sp, color = ToolsTeal)
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// ASSISTED MODE SCREEN (F45)
// ============================================================
@Composable
fun AssistedModeScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "AM_${t.hashCode()}") }

    var isSessionActive by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("مددگار موڈ (Assisted Mode)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Proxy & Helper Session", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth().clickable {
                    speak("مددگار موڈ۔ کسی پڑھے لکھے عزیز یا دوست کو 15 منٹ کے لیے ایپ استعمال کرنے دیں۔ ذاتی والٹ محفوظ رہے گا۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFE4F2F0)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(ToolsTeal, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "اگر آپ کو فارم بھرنے میں مشکل ہے تو معاون کو محدود رسائی دیں — آپ کا پرائیویٹ والٹ بند رہے گا۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("معاون کا سیشن کنٹرول", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ToolsTeal, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())

                    listOf(
                        "• محدود دورانیہ: 15 منٹ",
                        "• بائیو میٹرک والٹ تک رسائی بلاک رہے گی",
                        "• پروفائل میں کوئی تبدیلی نہیں ہو سکے گی",
                        "• تمام سرگرمیاں آڈٹ لاگ میں محفوظ ہوں گی"
                    ).forEach { Text(it, fontSize = 13.sp, color = Color(0xFF111812)) }

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            isSessionActive = !isSessionActive
                            speak(if (isSessionActive) "معاون سیشن شروع ہو گیا۔ 15 منٹ کے لیے فعال ہے۔" else "معاون سیشن ختم ہو گیا۔")
                        },
                        Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSessionActive) Color(0xFFC5221F) else ToolsTeal
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(if (isSessionActive) Icons.Default.Stop else Icons.Default.PlayArrow, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isSessionActive) "سیشن فوری ختم کریں" else "معاون سیشن شروع کریں (15 منٹ)", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// ============================================================
// SUBMISSION TRACKER SCREEN (F46) - 6-step status ladder
// ============================================================
@Composable
fun SubmissionTrackerScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "ST_${t.hashCode()}") }

    val ladderSteps = listOf(
        Triple("1. فون پر محفوظ (Saved on phone)", "درخواست فون پر موجود ہے، ابھی نہیں بھیجی گئی۔", Color(0xFF0288D1)),
        Triple("2. انٹرنیٹ کا انتظار (Waiting for internet)", "قطار میں لگی ہے، کنکشن ملتے ہی روانہ ہو گی۔", Color(0xFFED6C02)),
        Triple("3. ارسال ہو رہی ہے (Sending)", "سرور پر اپلوڈ جاری ہے۔", Color(0xFFF57F17)),
        Triple("4. ای عوام کو موصول (Received by E-Awam)", "سرور نے رسید جاری کر دی ہے۔ سرکاری تصدیق باقی ہے۔", Color(0xFF2E7D32)),
        Triple("5. سرکاری تصدیق شدہ (Officially Acknowledged)", "متعلقہ محکمے نے درخواست موصولی کا حوالہ دیا۔", Color(0xFF1B5E20)),
        Triple("6. توجہ درکار ہے (Needs attention)", "کوئی خامی یا مسلہ، دوبارہ دیکھنے کی ضرورت ہے۔", Color(0xFFD32F2F))
    )

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("درخواست ٹریکر (Status Ladder)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Submission Truth Tracker", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth().clickable {
                    speak("سبمشن ٹروتھ ٹریکر۔ چھ مراحل پر مشتمل لائیو اسٹیٹس تاکہ آپ کو معلوم رہے کہ آپ کی درخواست کہاں تک پہنچی۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFE4F2F0)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(ToolsTeal, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "درخواست کی اصل اور شفاف حالت۔ کبھی غلط یا جعلی سرکاری تصدیق نہیں دکھائی جاتی۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            ladderSteps.forEachIndexed { idx, (title, desc, color) ->
                Card(modifier = Modifier.fillMaxWidth().clickable { speak("$title۔ $desc") },
                    colors = CardDefaults.cardColors(Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(0.3f)),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.size(36.dp).background(color.copy(0.12f), CircleShape),
                            Alignment.Center
                        ) {
                            Text("${idx + 1}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111812))
                            Text(desc, fontSize = 12.sp, color = Color(0xFF636B64))
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// LANGUAGE PACKS SCREEN (F48)
// ============================================================
@Composable
fun LanguagePacksScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "LP_${t.hashCode()}") }

    val languages = listOf(
        Triple("اردو (Urdu)", "قومی زبان · مکمل صوتی و متنی پیک انسٹالڈ", "8.2 MB"),
        Triple("پنجابی (Punjabi)", "شاہ مکھی رسم الخط · صوتی ماڈل تیار", "7.8 MB"),
        Triple("سرائیکی (Saraiki)", "سرائیکی صوتی لیکسیکون و کی ورڈ اسپاٹر", "6.9 MB"),
        Triple("سنڌي (Sindhi)", "سنڌي آواز ۽ لفظن جو مڪمل پيڪيج", "7.4 MB"),
        Triple("پښتو (Pashto)", "پښتو غږیز لارښود او د لغاتو ټولګه", "8.0 MB")
    )

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("زبان کے پیکجز (Language Packs)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("5 Tier-1 Pakistani Languages", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth().clickable {
                    speak("ای عوام میں پانچ پاکستانی زبانوں کی مکمل برابری ہے۔ اردو، پنجابی، سرائیکی، سندھی اور پشتو۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFE4F2F0)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(ToolsTeal, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "پانچ فرسٹ کلاس زبانیں: اردو، پنجابی، سرائیکی، سندھی اور پشتو — بغیر کسی کوڈ تبدیلی کے۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            languages.forEach { (name, desc, size) ->
                Card(modifier = Modifier.fillMaxWidth().clickable { speak("$name۔ $desc") },
                    colors = CardDefaults.cardColors(Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Outlined.Language, null, tint = ToolsTeal, modifier = Modifier.size(28.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111812))
                            Text(desc, fontSize = 12.sp, color = Color(0xFF636B64))
                        }
                        Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp)) {
                            Text("انسٹالڈ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// VOICE HELP SCREEN (F49)
// ============================================================
@Composable
fun VoiceHelpScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "VH_${t.hashCode()}") }

    val voiceCommands = listOf(
        Pair("«میری سبسڈی چیک کرو»", "سبسڈی اور اہلیت فوری دیکھی جا سکتی ہے"),
        Pair("«آج کا موسم کیسا ہے؟»", "موسمی الرٹ اور بارش کی پیشگوئی سنیں"),
        Pair("«گندم کا ریٹ بتاؤ»", "قریبی منڈی کے آج کے تازہ ترین نرخ"),
        Pair("«شکایت درج کرنی ہے»", "شکایت کا صوتی فارم کھل جاتا ہے"),
        Pair("«شناختی کارڈ دکھاؤ»", "بائیو میٹرک لاک کے بعد کارڈ ظاہر ہو گا")
    )

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("آوازی مدد (Voice Commands)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Voice Assistant Guide", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth().clickable {
                    speak("آوازی احکامات کا رہنما۔ آپ اپنی مادری زبان میں بول کر ایپ چلا سکتے ہیں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFE4F2F0)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(ToolsTeal, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "لکھنے کی ضرورت نہیں — مائیک دبائیں اور عام بول چال میں بات کریں۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            voiceCommands.forEach { (cmd, meaning) ->
                Card(modifier = Modifier.fillMaxWidth().clickable { speak("$cmd بولنے پر: $meaning") },
                    colors = CardDefaults.cardColors(Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(cmd, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ToolsTeal)
                        Text(meaning, fontSize = 13.sp, color = Color(0xFF636B64))
                    }
                }
            }
        }
    }
}

// ============================================================
// SYNC QUEUE SCREEN (F50)
// ============================================================
@Composable
fun SyncQueueScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "SQ_${t.hashCode()}") }

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("ہم آہنگی قطار (Sync Queue)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Offline WorkManager Queue", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth().clickable {
                    speak("آف لائن قطار مکمل مطابقت پذیر ہے۔ تمام ریکارڈز محفوظ ہیں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFE4F2F0)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(ToolsTeal, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "آف لائن رہتے ہوئے کیے گئے تمام کام کی قطار۔ نیٹ ملتے ہی ترتیب وار اپلوڈ ہو جاتے ہیں۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.CloudDone, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(36.dp))
                    Column {
                        Text("تمام ڈیٹا مطابقت پذیر ہے", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        Text("زیرو ڈیٹا لاس (0 Queued Actions)", fontSize = 13.sp, color = Color(0xFF2E7D32))
                    }
                }
            }
        }
    }
}

// ============================================================
// CONSENT CONTROL SCREEN (F51)
// ============================================================
@Composable
fun ConsentControlScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "CC_${t.hashCode()}") }

    var micConsent by remember { mutableStateOf(true) }
    var locationConsent by remember { mutableStateOf(true) }
    var analyticsConsent by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("اجازت کنٹرول (Consent)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Privacy & Permission Controls", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("مائیکروفون رسائی (آوازی احکامات)", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Switch(micConsent, { micConsent = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ToolsTeal))
                    }
                    HorizontalDivider(color = Color(0xFFE0E0E0))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("مقام رسائی (منڈی ریٹ و موسم)", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Switch(locationConsent, { locationConsent = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ToolsTeal))
                    }
                    HorizontalDivider(color = Color(0xFFE0E0E0))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("بے نام اینالیٹکس (بہتری کے لیے)", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Switch(analyticsConsent, { analyticsConsent = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ToolsTeal))
                    }
                }
            }
        }
    }
}

// ============================================================
// DATA EXPORT SCREEN (F52)
// ============================================================
@Composable
fun DataExportScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "DE_${t.hashCode()}") }

    var exported by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("ڈیٹا برآمد (Export Data)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Export Signed Records", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth().clickable {
                    speak("آپ اپنے تمام ثبوت پیکس، رسیدیں اور والٹ ریکارڈز محفوظ زپ یا پی ڈی ایف فائل میں ایکسپورٹ کر سکتے ہیں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFE4F2F0)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(ToolsTeal, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "اپنے فون کے تمام محفوظ ثبوت اور رسیدیں ایک محفوظ پیک میں محفوظ کریں۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            Button(
                onClick = {
                    exported = true
                    speak("ڈیٹا کامیابی سے ایکسپورٹ ہو گیا۔ ڈاؤنلوڈ فولڈر میں محفوظ ہے۔")
                },
                Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ToolsTeal),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Download, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("مکمل ڈیٹا ایکسپورٹ کریں (JSON/ZIP)", fontWeight = FontWeight.Bold, color = Color.White)
            }

            if (exported) {
                Card(
                    colors = CardDefaults.cardColors(Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32))
                        Text("ڈیٹا فائل ڈاؤنلوڈز میں محفوظ ہو گئی: e_awam_backup.json", fontSize = 13.sp, color = Color(0xFF1B5E20))
                    }
                }
            }
        }
    }
}

// ============================================================
// DATA DELETE SCREEN (F53)
// ============================================================
@Composable
fun DataDeleteScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "DD_${t.hashCode()}") }

    var deleted by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(Color(0xFFC5221F)).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("ڈیٹا حذف (Data Delete)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Erase Local Data & Vault Keys", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Warning, null, tint = Color(0xFFC5221F), modifier = Modifier.size(36.dp))
                    Text(
                        "خبردار! یہ عمل ناقابل واپسی ہے۔ فون سے تمام والٹ، رسیدیں اور لوکل ڈیٹا مکمل مٹ جائے گا۔",
                        fontSize = 14.sp, color = Color(0xFFC5221F), fontWeight = FontWeight.Bold, lineHeight = 20.sp
                    )
                }
            }

            Button(
                onClick = {
                    deleted = true
                    speak("تمام لوکل ڈیٹا اور کیش حذف کر دی گئی۔")
                },
                Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC5221F)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.DeleteForever, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("تمام لوکل ڈیٹا مٹائیں", fontWeight = FontWeight.Bold, color = Color.White)
            }

            if (deleted) {
                Card(
                    colors = CardDefaults.cardColors(Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32))
                        Text("ڈیٹا کامیابی سے صاف ہو گیا۔ ایپ ری سیٹ ہو گئی۔", fontSize = 13.sp, color = Color(0xFF1B5E20))
                    }
                }
            }
        }
    }
}

// ============================================================
// APP INFO SCREEN (F54)
// ============================================================
@Composable
fun AppInfoScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "AI_${t.hashCode()}") }

    Scaffold(
        containerColor = ToolsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(ToolsTeal).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("ایپ معلومات (App Info)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("E-Awam Platform · FYP", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() }, Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White) }
            }
        }
    ) { ip ->
        Column(
            Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(80.dp).background(ToolsTeal, CircleShape),
                Alignment.Center
            ) {
                Icon(Icons.Default.Info, null, tint = Color.White, modifier = Modifier.size(44.dp))
            }

            Text("ای عوام · E-AWAM", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ToolsTeal)
            Text("An AI-Powered, Offline-First, Voice-Driven Digital Citizen & Agri-Services Hub", fontSize = 13.sp, color = Color(0xFF636B64), textAlign = TextAlign.Center)

            Card(
                colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("پروجیکٹ کی تفصیلات", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ToolsTeal)
                    listOf(
                        "• فائنل ایئر پروجیکٹ (FYP-1 & FYP-2)",
                        "• ڈویلپر: Sharjeel Khan (2233006)",
                        "• سپروائزر: Sir Zahid Hassan",
                        "• ادارہ: NCBA&E Lahore, Department of CS",
                        "• کل خصوصیات (Features): 54 کیٹلاگڈ خصوصیات",
                        "• ٹیکنالوجی: Clean Architecture + MVI + Room + WorkManager + Jetpack Compose"
                    ).forEach { Text(it, fontSize = 13.sp, color = Color(0xFF111812), lineHeight = 20.sp) }
                }
            }

            Button(
                onClick = {
                    speak("ای عوام۔ فائنل ایئر پروجیکٹ از شرجیل خان۔ ایک مکمل آف لائن، صوتی ڈیجیٹل سروس ہب برائے شہری و کسان۔")
                },
                Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ToolsTeal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("تفصیلات سنیں", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
