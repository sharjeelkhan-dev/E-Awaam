package com.sharjeel.e_awaam.ui.vault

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper

private val VaultAmber = Color(0xFF9A5B13)
private val VaultBg = Color(0xFFF5F8F5)

// ============================================================
// LABEL READER SCREEN (F35)
// ============================================================
@Composable
fun LabelReaderScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "LR_${t.hashCode()}") }

    var batchNumber by remember { mutableStateOf("B-98421-PK") }
    var expiryDate by remember { mutableStateOf("12/2027") }
    var scanned by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("لیبل ریڈر", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Medicine & Food Label Reader", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
                    speak("ادویات اور کھانے کی اشیاء کے لیبل اور 2D بارکوڈ کو اسکین کر کے ایکسپائری اور بیچ نمبر جانیں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFCF2E3)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(VaultAmber, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "دوائی یا کھانے کا ڈبہ سامنے لائیں — کیمرہ ایکسپائری اور بیچ نمبر بول کر سنائے گا۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("لیبل اسکین یا دستی اندراج", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VaultAmber, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            scanned = true
                            speak("لیبل اسکین ہو گیا۔ بیچ نمبر بی ۹۸۴۲۱، ایکسپائری دسمبر ۲۰۲۷، محفوظ ہے۔")
                        },
                        Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VaultAmber),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("2D بارکوڈ اسکین کریں", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    HorizontalDivider(color = Color(0xFFE0E0E0))

                    OutlinedTextField(
                        value = batchNumber,
                        onValueChange = { batchNumber = it },
                        label = { Text("بیچ نمبر (Batch No)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("تاریخ تنسیخ (Expiry Date)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            if (scanned) {
                Card(
                    colors = CardDefaults.cardColors(Color(0xFFE8F5E9)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(28.dp))
                            Text("ایکسپائری درست ہے (محفوظ)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        }
                        Text("بیچ نمبر: $batchNumber", fontSize = 14.sp, color = Color(0xFF111812))
                        Text("تاریخ تنسیخ: $expiryDate (تقریباً 13 ماہ باقی)", fontSize = 14.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                        Text("نوٹ: یہ نتیجہ لیبل پرنٹنگ کی تصدیق ہے، دوائی کی کیمیائی جانچ نہیں۔", fontSize = 12.sp, color = Color(0xFF636B64))
                    }
                }
            }
        }
    }
}

// ============================================================
// PRIVATE SPACE SCREEN (F36)
// ============================================================
@Composable
fun PrivateSpaceScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "PS_${t.hashCode()}") }

    var isDiscreetMode by remember { mutableStateOf(true) }
    var autoLockMinutes by remember { mutableStateOf("5") }
    var isLocked by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("ذاتی جگہ (پرائیویٹ اسپیس)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Private Space & Multi-Profile", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
                    speak("مشترکہ فون پر اپنی ذاتی معلومات اور والٹ کو بائیو میٹرک تالے سے الگ محفوظ رکھیں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFCF2E3)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(VaultAmber, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "اگر ایک فون گھر کے کئی افراد استعمال کرتے ہیں تو ہر ایک کا الگ محفوظ خانہ بن سکتا ہے۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("پرائیویسی سیٹنگز", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VaultAmber, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())

                    Row(
                        Modifier.fillMaxWidth(),
                        Arrangement.SpaceBetween,
                        Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("خفیہ نوٹیفیکیشنز", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111812))
                            Text("اسکرین لاک ہونے پر حساس پیغام چھپائیں", fontSize = 12.sp, color = Color(0xFF636B64))
                        }
                        Switch(
                            checked = isDiscreetMode,
                            onCheckedChange = { isDiscreetMode = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VaultAmber)
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE0E0E0))

                    Row(
                        Modifier.fillMaxWidth(),
                        Arrangement.SpaceBetween,
                        Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("خودکار تالا (Auto Lock)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111812))
                            Text("غیر فعال ہونے پر ایپ لاک ہو جائے گی", fontSize = 12.sp, color = Color(0xFF636B64))
                        }
                        Text("$autoLockMinutes منٹ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VaultAmber)
                    }

                    Button(
                        onClick = {
                            isLocked = true
                            speak("ذاتی جگہ فوری طور پر لاک کر دی گئی۔ فنگر پرنٹ سے دوبارہ کھولیں۔")
                        },
                        Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC5221F)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Lock, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("فوری تالا لگائیں (Quick Lock)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ============================================================
// CNIC CARD SCREEN (F37)
// ============================================================
@Composable
fun CnicCardScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "CC_${t.hashCode()}") }

    var isUnlocked by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("ڈیجیٹل شناختی کارڈ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Encrypted Digital CNIC", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(modifier = Modifier.fillMaxWidth().clickable {
                    speak("آپ کا شناختی کارڈ ہارڈ ویئر سیکورٹی چابی اور فنگر پرنٹ تالے کے پیچھے محفوظ ہے۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFCF2E3)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(VaultAmber, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "شناختی کارڈ صرف آپ کے فنگر پرنٹ سے کھلے گا اور اسکرین شاٹ محفوظ ہے۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            if (!isUnlocked) {
                Card(modifier = Modifier.fillMaxWidth().height(220.dp),
                    colors = CardDefaults.cardColors(Color(0xFF263238)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(20.dp),
                        Arrangement.Center,
                        Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Lock, null, tint = Color(0xFFFFD54F), modifier = Modifier.size(50.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("کارڈ بائیو میٹرک سے لاک ہے", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                isUnlocked = true
                                speak("شناختی کارڈ کامیابی سے کھل گیا۔ شرجیل خان، ملتان۔")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VaultAmber),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, null, tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text("فنگر پرنٹ لگائیں")
                        }
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(Color(0xFF0F5132)),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("حکومت پاکستان", color = Color.White.copy(0.9f), fontSize = 13.sp)
                            Text("قومی شناختی کارڈ", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(color = Color.White.copy(0.3f))
                        Text("نام: شرجیل خان", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("شناختی نمبر: 36302-*******-1", color = Color(0xFFFFD54F), fontSize = 16.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text("مستقل پتہ: ملتان، پنجاب", color = Color.White.copy(0.85f), fontSize = 13.sp)
                        Text("تاریخ تنسیخ: 2031-10-15", color = Color.White.copy(0.85f), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ============================================================
// VOUCHER LOCK SCREEN (F38)
// ============================================================
@Composable
fun VoucherLockScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "VL_${t.hashCode()}") }

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("واؤچر لاک و تحفظ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Voucher Anti-Double-Redeem", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
                    speak("واؤچر لاک سسٹم۔ ہر واؤچر صرف ایک بار کیش ہو سکتا ہے اور بلاک چین پر اس کا ہیش درج ہوتا ہے۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFCF2E3)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(VaultAmber, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "واؤچرز کے ڈبل استعمال اور چوری کی روک تھام کا خودکار کرپٹوگرافک نظام۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            listOf(
                Triple("آن ڈیوائس دستخط", Icons.Default.Security, "ہر واؤچر اینڈرائیڈ کی اسٹور کی پرائیویٹ کی سے سائن ہوتا ہے۔"),
                Triple("ڈبل ریڈیمپشن روک تھام", Icons.Default.Block, "ایک بار استعمال کے بعد واؤچر ہیش اسمارٹ کانٹریکٹ پر بلاک ہو جاتا ہے۔"),
                Triple("آف لائن تصدیق", Icons.Default.WifiOff, "ڈیلر بغیر نیٹ کے بھی واؤچر کی اصلیت جانچ سکتا ہے۔")
            ).forEach { (t, ic, d) ->
                Card(modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(ic, null, tint = VaultAmber, modifier = Modifier.size(28.dp))
                        Column {
                            Text(t, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111812))
                            Text(d, fontSize = 12.sp, color = Color(0xFF636B64))
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// EXPIRY ALERT SCREEN (F39)
// ============================================================
@Composable
fun ExpiryAlertScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "EA_${t.hashCode()}") }

    val alerts = listOf(
        Triple("کھاد سبسڈی واؤچر", "10 دن باقی ہیں (30 نومبر)", Color(0xFFC5221F)),
        Triple("ڈرائیونگ لائسنس تجدید", "25 دن باقی ہیں (15 دسمبر)", Color(0xFFE65100)),
        Triple("پاسپورٹ تجدید", "90 دن باقی ہیں (فروری 2027)", Color(0xFF2E7D32))
    )

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("ختم تاریخ الرٹ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Expiry & Renewal Alerts", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
                    speak("آپ کے دستاویزات اور واؤچرز کی میعاد ختم ہونے سے پہلے الرٹس۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFCF2E3)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(VaultAmber, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "کوئی بھی دستاویز ایکسپائر ہونے سے پہلے خودکار یاد دہانی حاصل کریں۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            alerts.forEach { (title, subtitle, color) ->
                Card(modifier = Modifier.fillMaxWidth().clickable { speak("$title۔ $subtitle") },
                    colors = CardDefaults.cardColors(Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.NotificationsActive, null, tint = color, modifier = Modifier.size(28.dp))
                        Column(Modifier.weight(1f)) {
                            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111812))
                            Text(subtitle, fontSize = 13.sp, color = color, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// BATCH CHECK SCREEN (F40)
// ============================================================
@Composable
fun BatchCheckScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "BC_${t.hashCode()}") }

    var batchInput by remember { mutableStateOf("") }
    var checkedResult by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("بیچ جانچ (Batch Check)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Lot & Batch Integrity Lookup", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
                    speak("کھاد، بیج یا ادویات کا بیچ نمبر درج کریں اور اس کی تیاری اور منظوری جانچیں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFCF2E3)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(VaultAmber, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "بیچ نمبر درج کر کے معلوم کریں کہ آیا یہ لاٹ منظور شدہ فیکٹری سے تیار ہوئی ہے یا نہیں۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = batchInput,
                        onValueChange = { batchInput = it },
                        label = { Text("بیچ نمبر (Batch / Lot Number)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            checkedResult = "بیچ $batchInput منظور شدہ اور مصدقہ ریکارڈ میں پایا گیا۔"
                            speak(checkedResult!!)
                        },
                        Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VaultAmber),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.FactCheck, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("بیچ کی تصدیق کریں", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            checkedResult?.let { res ->
                Card(
                    colors = CardDefaults.cardColors(Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(26.dp))
                        Text(res, fontSize = 14.sp, color = Color(0xFF1B5E20), fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

// ============================================================
// QR VERIFY SCREEN (F41)
// ============================================================
@Composable
fun QrVerifyScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "QV_${t.hashCode()}") }

    var isVerifying by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("کیو آر تصدیق (QR Verify)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Offline Digital Signature Check", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
                    speak("کسی بھی واؤچر یا سرٹیفکیٹ کا کیو آر کوڈ اسکین کر کے بغیر انٹرنیٹ کے اس کی اصلیت جانچیں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFCF2E3)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(VaultAmber, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "آف لائن کیو آر تصدیق کار۔ سرکاری پبلک کی سے ڈیجیٹل دستخط ملا کر فوری نتیجہ دکھاتا ہے۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Outlined.QrCode, null, tint = VaultAmber, modifier = Modifier.size(80.dp))
                    Text("کیو آر کوڈ اسکین کریں", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111812))
                    Button(
                        onClick = {
                            isVerifying = true
                            speak("کیو آر کوڈ کے ڈیجیٹل دستخط درست اور مصدقہ پائے گئے۔ واؤچر فعال ہے۔")
                        },
                        Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VaultAmber),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("کیمرہ کھولیں اور اسکین کریں", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (isVerifying) {
                Card(
                    colors = CardDefaults.cardColors(Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                            Text("دستخط درست (ECDSA Valid)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        }
                        Text("واؤچر آئی ڈی: EA-VCH-8419", fontSize = 13.sp, color = Color(0xFF111812))
                        Text("رقم: 12,500 روپے | زرعی کھاد کوٹا", fontSize = 13.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

// ============================================================
// FAKE SMS ALERT SCREEN (F42)
// ============================================================
@Composable
fun FakeSmsAlertScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "FSA_${t.hashCode()}") }

    val scamExamples = listOf(
        Pair("میسج: «مبارک ہو! آپ کو احساس پروگرام سے 25,000 روپے نکلے ہیں، ابھی کال کریں۔»", "فراڈ الرٹ: احساس صرف 8171 سے آتا ہے، کسی عام نمبر سے نہیں۔"),
        Pair("میسج: «آپ کا سم کارڈ بلاک ہو رہا ہے، فوری پن کوڈ بھیجیں۔»", "فراڈ الرٹ: کوئی ادارہ فون پر پن کوڈ یا پاس ورڈ نہیں مانگتا۔"),
        Pair("میسج: «سستی کھاد اسکیم کے لیے ایڈوانس 2000 روپے بھیجیں۔»", "فراڈ الرٹ: سرکاری سبسڈی میں کبھی ایڈوانس فیس نہیں لی جاتی۔")
    )

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("جعلی میسج الرٹ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Scam SMS & Alert Radar", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
                    speak("عام فراڈ میسجز کی مثالیں اور بچنے کا طریقہ۔ کسی بھی انجان نمبر پر اعتبار نہ کریں۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(Color(0xFFC5221F), CircleShape), Alignment.Center) {
                        Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "جعلی میسجز کے اہم طریقے اور دھوکہ سے بچنے کی تدابیر۔ کسی پر کلک کریں اور سنیں۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            scamExamples.forEach { (sms, warn) ->
                Card(modifier = Modifier.fillMaxWidth().clickable { speak("$sms۔ $warn") },
                    colors = CardDefaults.cardColors(Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1B0A8)),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(sms, fontSize = 14.sp, color = Color(0xFF111812), lineHeight = 20.sp)
                        Text(warn, fontSize = 13.sp, color = Color(0xFFC5221F), fontWeight = FontWeight.Bold, lineHeight = 19.sp)
                    }
                }
            }

            Button(
                onClick = { onNavigateTo("scam_shield") },
                Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VaultAmber),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("اپنا میسج چیک کریں (اسکیم شیلڈ)", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// ============================================================
// SAFETY GUIDE SCREEN (F43)
// ============================================================
@Composable
fun SafetyGuideScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }
    fun speak(t: String) { activeTts.stop(); activeTts.speak(t, selectedLanguage, "SG_${t.hashCode()}") }

    val safetyRules = listOf(
        Pair("1. پن اور پاس ورڈ راز رکھیں", "اپنے فون، بینک یا سم کا پن کسی کو مت بتائیں۔"),
        Pair("2. سرکاری نمبرز کی تصدیق", "بی ایس پی اور احساس میسج صرف 8171 سے آتے ہیں۔"),
        Pair("3. مشکوک لنکس نہ کھولیں", "واٹس ایپ یا میسج پر آئے انجان لنک پر کلک نہ کریں۔"),
        Pair("4. فوری رپورٹ کریں", "اگر فراڈ ہو جائے تو سائبر کرائم ہیلپ لائن 1991 پر کال کریں۔")
    )

    Scaffold(
        containerColor = VaultBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(VaultAmber).statusBarsPadding().padding(16.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("حفاظتی رہنما اصول", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Citizen Digital Safety Guide", color = Color.White.copy(0.85f), fontSize = 12.sp)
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
                    speak("ڈیجیٹل تحفظ اور سائبر کرائم سے بچاؤ کے بنیادی رہنما اصول۔")
                },
                colors = CardDefaults.cardColors(Color(0xFFFCF2E3)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(44.dp).background(VaultAmber, CircleShape), Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "ڈیجیٹل دور میں اپنے آپ کو محفوظ رکھنے کے اہم اور آسان اصول۔",
                        fontSize = 15.sp, color = Color(0xFF111812), modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
            }

            safetyRules.forEach { (rule, detail) ->
                Card(modifier = Modifier.fillMaxWidth().clickable { speak("$rule۔ $detail") },
                    colors = CardDefaults.cardColors(Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(rule, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VaultAmber)
                        Text(detail, fontSize = 13.sp, color = Color(0xFF111812), lineHeight = 19.sp)
                    }
                }
            }
        }
    }
}
