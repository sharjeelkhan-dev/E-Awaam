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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper

private val SchemeCompBlue = Color(0xFF1361BA)
private val SchemeCompSoftBlue = Color(0xFFE8F1FC)
private val SchemeCompBg = Color(0xFFF5F8F5)

@Composable
fun SchemeCompareScreen(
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
        activeTts?.speak(t, selectedLanguage, "SC_${t.hashCode()}")
    }

    data class Scheme(
        val id: String,
        val name: String,
        val eng: String,
        val amount: String,
        val category: String,
        val eligibility: String,
        val deadline: String,
        val documents: String,
        val isRecommended: Boolean
    )

    val schemes = remember {
        listOf(
            Scheme(
                id = "s1",
                name = "احساس کفالت پروگرام",
                eng = "BISP/Ehsaas",
                amount = "14,000 / سہ ماہی",
                category = "فلاح",
                eligibility = "آمدنی 25,000 سے کم",
                deadline = "جاری",
                documents = "CNIC",
                isRecommended = true
            ),
            Scheme(
                id = "s2",
                name = "صحت کارڈ پلس",
                eng = "Sehat Card+",
                amount = "10 لاکھ / سال",
                category = "صحت",
                eligibility = "رجسٹرڈ خاندان",
                deadline = "جاری",
                documents = "CNIC + کارڈ",
                isRecommended = false
            ),
            Scheme(
                id = "s3",
                name = "وظیفہ حسن کارکردگی",
                eng = "Merit Scholarship",
                amount = "5,000 / ماہ",
                category = "تعلیم",
                eligibility = "80% یا اس سے زائد نمبر",
                deadline = "دسمبر 2026",
                documents = "B-Form + گریڈ کارڈ",
                isRecommended = false
            ),
            Scheme(
                id = "s4",
                name = "کسان کارڈ سبسڈی",
                eng = "Kisan Card",
                amount = "12,500 واؤچر",
                category = "زراعت",
                eligibility = "12.5 ایکڑ تک زمین",
                deadline = "جاری",
                documents = "CNIC + زمین کاغذ",
                isRecommended = false
            )
        )
    }

    var selectedSchemes by remember { mutableStateOf(setOf("s1", "s2")) }

    fun toggleScheme(scheme: Scheme) {
        val isSelected = scheme.id in selectedSchemes
        selectedSchemes = when {
            isSelected -> {
                speak("${scheme.name} منتخب فہرست سے ہٹا دی گئی۔")
                selectedSchemes - scheme.id
            }
            selectedSchemes.size < 2 -> {
                val updated = selectedSchemes + scheme.id
                speak("${scheme.name} منتخب کر لی گئی۔")
                updated
            }
            else -> {
                speak("صرف دو اسکیموں کا موازنہ ہو سکتا ہے۔ نئی اسکیم منتخب کرنے کے لیے پہلے ایک اسکیم ہٹائیں۔")
                selectedSchemes
            }
        }
    }

    fun buildComparisonSpeech(first: Scheme, second: Scheme): String {
        val firstSummary =
            "پہلی اسکیم ${first.name} ہے۔ رقم ${first.amount} ہے، زمرہ ${first.category} ہے، " +
                    "اہلیت ${first.eligibility} ہے، آخری تاریخ ${first.deadline} ہے، اور مطلوبہ کاغذات ${first.documents} ہیں۔"
        val secondSummary =
            "دوسری اسکیم ${second.name} ہے۔ رقم ${second.amount} ہے، زمرہ ${second.category} ہے، " +
                    "اہلیت ${second.eligibility} ہے، آخری تاریخ ${second.deadline} ہے، اور مطلوبہ کاغذات ${second.documents} ہیں۔"
        return "تقابلی جائزہ۔ $firstSummary $secondSummary"
    }

    Scaffold(
        containerColor = SchemeCompBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CitizenTopBar(
                urduTitle = "اسکیم موازنہ",
                englishSubtitle = "Scheme Compare · Side by Side",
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
            val bannerText = "موازنہ کرنے کے لیے دو اسکیمیں منتخب کریں۔ ہر اسکیم کی تفصیل آواز میں سنی جا سکتی ہے۔"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { speak(bannerText) },
                colors = CardDefaults.cardColors(containerColor = SchemeCompSoftBlue),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = bannerText,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = Color(0xFF111812),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SchemeCompBlue)
                                .clickable { speak(bannerText) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Listen Guide",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "اسکیمیں منتخب کریں (${selectedSchemes.size}/2)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111812),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )
            }
            schemes.forEach { scheme ->
                val isSelected = scheme.id in selectedSchemes
                val schemeSpokenText =
                    "${scheme.name}۔ رقم: ${scheme.amount}۔ زمرہ: ${scheme.category}۔ " +
                            "اہلیت: ${scheme.eligibility}۔ آخری تاریخ: ${scheme.deadline}۔ کاغذات: ${scheme.documents}"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { toggleScheme(scheme) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFE3F0FC) else Color.White
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) SchemeCompBlue else Color(0xFFE1E8E2)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { toggleScheme(scheme) },
                                colors = CheckboxDefaults.colors(checkedColor = SchemeCompBlue)
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = scheme.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111812),
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                    if (scheme.isRecommended) {
                                        Surface(
                                            color = Color(0xFFE8F5E9),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "تجویز شدہ",
                                                fontSize = 10.sp,
                                                color = Color(0xFF2E7D32),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = TextStyle(textDirection = TextDirection.Rtl)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = scheme.amount,
                                        fontSize = 12.sp,
                                        color = Color(0xFF636B64),
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.ContentOrLtr)
                                    )
                                    Text(
                                        text = "·",
                                        fontSize = 12.sp,
                                        color = Color(0xFF636B64)
                                    )
                                    Text(
                                        text = scheme.category,
                                        fontSize = 12.sp,
                                        color = Color(0xFF636B64),
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SchemeCompSoftBlue)
                                    .clickable { speak(schemeSpokenText) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Listen ${scheme.name}",
                                    tint = SchemeCompBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
            if (selectedSchemes.size == 2) {
                val selected = schemes.filter { it.id in selectedSchemes }
                val first = selected[0]
                val second = selected[1]
                val fullComparisonSpeech = remember(first, second) {
                    buildComparisonSpeech(first, second)
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تقابلی جائزہ",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111812),
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE1E8E2)),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تفصیل",
                                    modifier = Modifier.weight(0.9f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF636B64),
                                    textAlign = TextAlign.Start,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                                Text(
                                    text = first.name,
                                    modifier = Modifier.weight(1.45f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SchemeCompBlue,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                                Text(
                                    text = second.name,
                                    modifier = Modifier.weight(1.45f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SchemeCompBlue,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                            HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 1.dp)
                            val rows = listOf(
                                Triple("رقم", first.amount, second.amount),
                                Triple("زمرہ", first.category, second.category),
                                Triple("اہلیت", first.eligibility, second.eligibility),
                                Triple("آخری تاریخ", first.deadline, second.deadline),
                                Triple("کاغذات", first.documents, second.documents)
                            )
                            rows.forEachIndexed { index, (label, v1, v2) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            speak(
                                                "$label: ${first.name} میں $v1، اور ${second.name} میں $v2۔"
                                            )
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        modifier = Modifier.weight(0.9f),
                                        fontSize = 12.sp,
                                        color = Color(0xFF636B64),
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                    Text(
                                        text = v1,
                                        modifier = Modifier.weight(1.45f),
                                        fontSize = 12.sp,
                                        color = Color(0xFF111812),
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        style = TextStyle(textDirection = TextDirection.ContentOrLtr)
                                    )
                                    Text(
                                        text = v2,
                                        modifier = Modifier.weight(1.45f),
                                        fontSize = 12.sp,
                                        color = Color(0xFF111812),
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        style = TextStyle(textDirection = TextDirection.ContentOrLtr)
                                    )
                                }
                                if (index < rows.lastIndex) {
                                    HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = { speak(fullComparisonSpeech) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SchemeCompBlue),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "موازنہ سنیں",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, device = Devices.PIXEL_7, name = "Scheme Compare Screen Preview")
@Composable
internal fun SchemeCompareScreenPreview() {
    SchemeCompareScreen(onBack = {}, selectedLanguage = LanguageTag.URDU, ttsHelper = null)
}