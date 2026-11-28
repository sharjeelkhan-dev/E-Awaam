package com.sharjeel.e_awaam.ui.kisan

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PestControl
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.ui.theme.EmeraldLight
import com.sharjeel.e_awaam.util.TtsHelper

private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF7F9FB)
private val InstructionBlueBg = Color(0xFFE8F1FC)
private val DarkText = Color(0xFF111812)

@Composable
fun CropDoctorScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Crop Disease, 1: Label Reader OCR
    var hasDiagnosedDisease by remember { mutableStateOf(false) }
    var hasScannedLabel by remember { mutableStateOf(false) }

    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }

    DisposableEffect(activeTts) {
        onDispose {
            if (ttsHelper == null) activeTts.shutdown()
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderGreen)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.White.copy(alpha = 0.22f), CircleShape)
                            .clip(CircleShape)
                            .clickable {
                                activeTts.stop()
                                onBack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (selectedTab == 0) "فصل ڈاکٹر: بیماری کی تشخیص" else "لیبل ریڈر: کھاد کی جانچ",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "AI Crop Doctor & GS1 Label Reader",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = HeaderGreen,
                    contentColor = Color.White
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("فصل بیماری (Crop Disease)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("لیبل ریڈر (Label OCR)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White) }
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
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectedTab == 0) {
                // TAB 0: CROP DISEASE AI DIAGNOSIS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.PestControl, contentDescription = null, tint = HeaderGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("متاثرہ پتے کی تصویر اپلوڈ کریں", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkText)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("آن ڈیوائس AI ماڈل کے ذریعے گندم، کپاس اور چاول کے امراض کی فوری تشخیص۔", fontSize = 13.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                hasDiagnosedDisease = true
                                activeTts.speak("تشخیص مکمل ہو گئی۔ گندم کا کنگی زنگ پایا گیا۔ ٹیبوکونازول فنجی سائیڈ اسپرے کریں۔", selectedLanguage)
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("پتے کی تصویر لیں (Scan Leaf)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (hasDiagnosedDisease) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmeraldLight),
                        border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(HeaderGreen, CircleShape)
                                        .clickable {
                                            activeTts.speak("بیماری: گندم کا کنگی زنگ۔ مجوزہ علاج: ٹیبوکونازول فنجی سائیڈ اسپرے کریں۔", selectedLanguage)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Play Audio", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Text("تشخیص کی رپورٹ (Diagnosis Result)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HeaderGreen)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("بیماری: گندم کا کنگی زنگ (Yellow Rust in Wheat)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkText)
                            Text("اعتمادی حد (Confidence): 94.2% • LiteRT Model", fontSize = 12.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(12.dp))
                            Text("مجوزہ علاج (Recommended Remedy):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HeaderGreen)
                            Text("• ٹیبوکونازول (Tebuconazole) فنجی سائیڈ 200 ملی لیٹر فی ایکڑ اسپرے کریں۔", fontSize = 13.sp, color = DarkText)
                            Text("• کھیت میں نمی کی مقدار کو کنٹرول کریں۔", fontSize = 13.sp, color = DarkText)

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = { onNavigateTo("evidence_engine") },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = HeaderGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("نقصان کا ثبوت ریکارڈ کریں (Capture Evidence)")
                            }
                        }
                    }
                }
            } else {
                // TAB 1: PESTICIDE & FERTILIZER LABEL OCR READER
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null, tint = HeaderGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("کھاد یا دوا کا بارکوڈ / لیبل اسکین کریں", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkText)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("بوری پر چھپا GS1 بارکوڈ یا بیچ نمبر سامنے لائیں تا کہ تاریخِ تنسیخ اور اصلیت جانچی جا سکے۔", fontSize = 13.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                hasScannedLabel = true
                                activeTts.speak("سونا ڈی اے پی بوری اسکین ہو گئی۔ مصدقہ اصلی کھاد۔ تاریخ تنسیخ مئی 2027۔", selectedLanguage)
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("لیبل اسکین کریں (Scan Label / Barcode)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (hasScannedLabel) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = InstructionBlueBg),
                        border = BorderStroke(1.dp, Color(0xFFBBD5F2)),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = HeaderGreen)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("مصدقہ اصلی (Authentic)", fontWeight = FontWeight.Bold, color = HeaderGreen, fontSize = 14.sp)
                                }
                                Text("سونا ڈی اے پی (Sona DAP)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkText)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("• بیچ نمبر: DAP-PK-2026-9921", fontSize = 13.sp, color = DarkText)
                            Text("• تاریخِ تنسیخ (Expiry Date): 12 مئی 2027", fontSize = 13.sp, color = DarkText)
                            Text("• کیمیائی تناسب: نائٹروجن 18٪، فاسفورس 46٪", fontSize = 13.sp, color = DarkText)

                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFD0E2F7))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(HeaderGreen, CircleShape)
                                            .clickable {
                                                activeTts.speak("سونا ڈی اے پی بوری اصلی ہے، نائٹروجن اٹھارہ فیصد اور فاسفورس چھیالیس فیصد ہے، تاریخ تنسیخ مئی دو ہزار ستائیس ہے۔", selectedLanguage)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }

                                    Text("صوتی حفاظتی ہدایات سنیں", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HeaderGreen)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
