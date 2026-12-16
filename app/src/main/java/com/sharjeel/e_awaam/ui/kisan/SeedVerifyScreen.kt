package com.sharjeel.e_awaam.ui.kisan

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

private val SeedHeaderGreen = Color(0xFF1E5E24)
private val SeedScreenBg = Color(0xFFF5F8F5)

@Composable
fun SeedVerifyScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }
    DisposableEffect(activeTts) { onDispose { if (ttsHelper == null) activeTts.shutdown() } }

    var seedLotNumber by remember { mutableStateOf("PSC-WHEAT-2026-789") }
    var cropVariety by remember { mutableStateOf("اکبر 2019 (Akbar 2019)") }
    var verifiedStatus by remember { mutableStateOf<Boolean?>(null) }

    fun speak(text: String) {
        activeTts.stop()
        activeTts.speak(text, selectedLanguage, "SV_${text.hashCode()}")
    }

    Scaffold(
        containerColor = SeedScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SeedHeaderGreen)
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("بیج تصدیق", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Seed Certification & Verification", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.2f))
                        .clickable { activeTts.stop(); onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, "Back", tint = Color.White)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Audio Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        speak("سرکاری منظور شدہ اور سرٹیفائیڈ بیجوں کی تصدیق کریں۔ جعلی بیج سے پیداوار گرنے سے بچیں۔")
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE6EFE5)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).background(SeedHeaderGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "پنجاب سیڈ کارپوریشن اور قومی اداروں سے منظور شدہ بیج کی تصدیق کریں۔",
                        fontSize = 15.sp,
                        color = Color(0xFF111812),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Input Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        "بیج کی لاٹ تفصیل درج کریں",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = SeedHeaderGreen,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = seedLotNumber,
                        onValueChange = { seedLotNumber = it },
                        label = { Text("بیج لاٹ نمبر (Lot Number)") },
                        leadingIcon = { Icon(Icons.Outlined.Tag, null, tint = SeedHeaderGreen) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = cropVariety,
                        onValueChange = { cropVariety = it },
                        label = { Text("بیج کی قسم / ورائٹی (Seed Variety)") },
                        leadingIcon = { Icon(Icons.Outlined.Eco, null, tint = SeedHeaderGreen) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { speak("کیو آر کوڈ یا بارکوڈ اسکین کریں") },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SeedHeaderGreen)
                        ) {
                            Icon(Icons.Outlined.QrCodeScanner, null, tint = SeedHeaderGreen)
                            Spacer(Modifier.width(6.dp))
                            Text("اسکین کریں", color = SeedHeaderGreen)
                        }

                        Button(
                            onClick = {
                                verifiedStatus = true
                                speak("بیج تصدیق شدہ اور اصل ہے۔ پنجاب سیڈ کارپوریشن سرٹیفائیڈ۔")
                            },
                            modifier = Modifier.weight(1.5f).height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SeedHeaderGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Verified, null, tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text("بیج کی جانچ کریں", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Results Card
            if (verifiedStatus == true) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(32.dp))
                            Column {
                                Text("بیج مصدقہ اور منظور شدہ ہے!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                                Text("Punjab Seed Corporation Certified", fontSize = 12.sp, color = Color(0xFF2E7D32))
                            }
                        }

                        HorizontalDivider(color = Color(0xFFBDD3BB))

                        Text("ورائٹی: اکبر 2019 (گندم)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111812))
                        Text("اگاؤ کی شرح (Germination): 85% سے زائد", fontSize = 13.sp, color = Color(0xFF2E7D32))
                        Text("خلوص (Purity): 98%", fontSize = 13.sp, color = Color(0xFF2E7D32))
                        Text("میعاد: ربیع سیزن 2026-2027", fontSize = 13.sp, color = Color(0xFF636B64))
                    }
                }
            }

            // Recommended Varieties
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("منظور شدہ گندم ورائٹیز", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SeedHeaderGreen)
                    listOf(
                        "• اکبر 2019: زنگ کے خلاف مزاحمت، پیداوار 55-60 من",
                        "• اناج 2017: خشک سالی برداشت کرنے کی صلاحیت",
                        "• دلکش 2020: گرم علاقوں کے لیے موزوں",
                        "• فخر بھکر: ریتلے علاقوں کے لیے منظور شدہ"
                    ).forEach { v ->
                        Text(v, fontSize = 13.sp, color = Color(0xFF111812), lineHeight = 20.sp)
                    }
                }
            }
        }
    }
}
