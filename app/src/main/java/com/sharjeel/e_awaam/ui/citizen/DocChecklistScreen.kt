package com.sharjeel.e_awaam.ui.citizen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import kotlin.math.roundToInt

private val DocCheckBlue = Color(0xFF1361BA)
private val DocCheckBg = Color(0xFFF5F8F5)

private data class DocTemplate(
    val id: String,
    val nameUrdu: String,
    val nameEng: String,
    val defaultAvailable: Boolean,
    val mandatory: Boolean
)

private fun docsForService(service: String): List<DocTemplate> = when (service) {
    "کسان کارڈ" -> listOf(
        DocTemplate("k1", "شناختی کارڈ (CNIC)", "National ID Card",
            defaultAvailable = true,
            mandatory = true
        ),
        DocTemplate("k2", "فعال موبائل سم (اپنے نام پر)", "Registered Mobile SIM",
            defaultAvailable = true,
            mandatory = true
        ),
        DocTemplate("k3", "فرد ملکیت / زمین کا ریکارڈ", "Land Ownership Record",
            defaultAvailable = false,
            mandatory = true
        ),
        DocTemplate("k4", "بینک اکاؤنٹ / ایبون", "Bank Account / IBAN",
            defaultAvailable = false,
            mandatory = false
        ),
        DocTemplate("k5", "پاسپورٹ سائز تصویر", "Passport Photo",
            defaultAvailable = false,
            mandatory = false
        )
    )
    "پاسپورٹ" -> listOf(
        DocTemplate("p1", "اصل شناختی کارڈ (CNIC)", "Original CNIC",
            defaultAvailable = true,
            mandatory = true
        ),
        DocTemplate("p2", "ب فارم / برتھ سرٹیفکیٹ", "B-Form / Birth Certificate",
            defaultAvailable = false,
            mandatory = true
        ),
        DocTemplate("p3", "پرانا پاسپورٹ (تجدید کے لیے)", "Old Passport (If Renewal)",
            defaultAvailable = false,
            mandatory = false
        ),
        DocTemplate("p4", "فیس چالان رسید", "Passport Fee Receipt",
            defaultAvailable = false,
            mandatory = true
        ),
        DocTemplate("p5", "پتے کا ثبوت", "Proof of Address",
            defaultAvailable = false,
            mandatory = false
        )
    )
    "صحت کارڈ" -> listOf(
        DocTemplate("h1", "شناختی کارڈ (CNIC)", "National ID Card",
            defaultAvailable = true,
            mandatory = true
        ),
        DocTemplate("h2", "خاندانی رجسٹریشن سرٹیفکیٹ (FRC)", "Family Registration (FRC)",
            defaultAvailable = false,
            mandatory = true
        ),
        DocTemplate("h3", "ب فارم (بچوں کے لیے)", "B-Form (For Children)",
            defaultAvailable = true,
            mandatory = false
        ),
        DocTemplate("h4", "طبی رپورٹس / نسخہ", "Medical Records / Prescription", false,
            mandatory = false
        )
    )
    else -> listOf(
        DocTemplate("d1", "شناختی کارڈ (CNIC)", "National ID Card",
            defaultAvailable = true,
            mandatory = true
        ),
        DocTemplate("d2", "پاسپورٹ سائز تصویر", "Passport Photo",
            defaultAvailable = true,
            mandatory = true
        ),
        DocTemplate("d3", "پتے کا ثبوت", "Proof of Address", false, mandatory = true),
        DocTemplate("d4", "بینک اکاؤنٹ", "Bank Account Details",
            defaultAvailable = false,
            mandatory = false
        ),
        DocTemplate("d5", "شناختی کارڈ کاپی", "CNIC Copy (Attested)",
            defaultAvailable = false,
            mandatory = true
        ),
        DocTemplate("d6", "فارم بی (B-Form)", "B-Form / Bay-Form",
            defaultAvailable = true,
            mandatory = false
        ),
        DocTemplate("d7", "آمدنی سرٹیفکیٹ", "Income Certificate",
            defaultAvailable = false,
            mandatory = false
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DocChecklistScreen(
    onBack: () -> Unit,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    DisposableEffect(activeTts, ttsHelper, isPreview) {
        onDispose {
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }

    fun speak(text: String) {
        if (text.isBlank() || isPreview) return
        activeTts?.stop()
        activeTts?.speak(text, selectedLanguage, "DCL_${text.hashCode()}")
    }

    val services = remember { listOf("احساس پروگرام", "کسان کارڈ", "پاسپورٹ", "صحت کارڈ") }
    var selectedService by remember { mutableStateOf("احساس پروگرام") }

    val currentDocs = remember(selectedService) { docsForService(selectedService) }
    val checkedStates = remember(selectedService) {
        mutableStateMapOf<String, Boolean>().apply {
            currentDocs.forEach { put(it.id, it.defaultAvailable) }
        }
    }

    val available = currentDocs.count { checkedStates[it.id] == true }
    val mandatory = currentDocs.count { it.mandatory }
    val mandatoryDone = currentDocs.count { it.mandatory && checkedStates[it.id] == true }
    val progressFraction = if (currentDocs.isNotEmpty()) {
        (available.toFloat() / currentDocs.size).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progressPercent = (progressFraction * 100f).roundToInt()

    val titleText = when (selectedLanguage) {
        LanguageTag.SINDHI -> "دستاويز فهرست"
        LanguageTag.PASHTO -> "د اسنادو لړ"
        else -> "دستاویز فہرست"
    }

    Scaffold(
        containerColor = DocCheckBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DocCheckBlue)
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
                            text = "$selectedService · $available/${currentDocs.size} تیار ($progressPercent%)",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable {
                                if (!isPreview) {
                                    activeTts?.stop()
                                }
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
                    .clickable {
                        speak("$selectedService کے لیے $mandatoryDone از $mandatory لازمی کاغذات موجود ہیں۔")
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F1FC)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(DocCheckBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "$mandatoryDone از $mandatory لازمی کاغذات مکمل۔ کسی بھی کاغذ پر ٹک کر کے حالت بدلیں۔",
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = Color(0xFF111812),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "خدمت منتخب کریں",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DocCheckBlue,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            services.forEach { svc ->
                                val isSelected = selectedService == svc
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedService = svc
                                        speak(svc)
                                    },
                                    label = {
                                        Text(
                                            text = svc,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            style = TextStyle(textDirection = TextDirection.Rtl)
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DocCheckBlue,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color(0xFFF3F6F9),
                                        labelColor = Color(0xFF1F2922)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFFE8F1FC),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "$available / ${currentDocs.size}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DocCheckBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "مجموعی پیش رفت",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111812),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = DocCheckBlue,
                        strokeCap = StrokeCap.Round,
                        drawStopIndicator = {},
                        trackColor = Color(0xFFDCE7F7)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val allMandatoryReady = mandatoryDone == mandatory && mandatory > 0
                        Text(
                            text = if (allMandatoryReady) {
                                "تمام لازمی کاغذات مکمل ہیں!"
                            } else {
                                "لازمی کاغذات: $mandatoryDone از $mandatory مکمل"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (allMandatoryReady) Color(0xFF2E7D32) else Color(0xFF5C655E),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (allMandatoryReady) Color(0xFF2E7D32) else DocCheckBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = "کاغذات کی فہرست",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111812),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(textDirection = TextDirection.Rtl)
            )

            currentDocs.forEach { doc ->
                val isChecked = checkedStates[doc.id] == true
                val cardBg = if (isChecked) Color(0xFFEAF6EC) else Color.White
                val borderColor = when {
                    isChecked -> Color(0xFFB7D8BC)
                    doc.mandatory -> Color(0xFFF2B8B0)
                    else -> Color(0xFFE2E6E3)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val nextState = !isChecked
                            checkedStates[doc.id] = nextState
                            speak("${doc.nameUrdu}۔ ${if (nextState) "موجود" else "غیر موجود"}")
                        },
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, borderColor),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { nextState ->
                                checkedStates[doc.id] = nextState
                                speak("${doc.nameUrdu}۔ ${if (nextState) "موجود" else "غیر موجود"}")
                            },
                            colors = CheckboxDefaults.colors(checkedColor = Color(0xFF2E7D32))
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (doc.mandatory) {
                                    Surface(
                                        color = Color(0xFFFFE3E0),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "لازمی",
                                            fontSize = 10.sp,
                                            color = Color(0xFFC5221F),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = TextStyle(textDirection = TextDirection.Rtl)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = doc.nameUrdu,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF111812),
                                    textAlign = TextAlign.End,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                            Text(
                                text = doc.nameEng,
                                fontSize = 12.sp,
                                color = Color(0xFF636B64),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Icon(
                            imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isChecked) Color(0xFF2E7D32) else Color(0xFF9EA6A0),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val presentNames = currentDocs
                        .filter { checkedStates[it.id] == true }
                        .joinToString("، ") { it.nameUrdu }
                    val missingMandatory = currentDocs
                        .filter { it.mandatory && checkedStates[it.id] != true }
                        .joinToString("، ") { it.nameUrdu }
                    speak(
                        "موجود کاغذات: ${presentNames.ifEmpty { "کوئی نہیں" }}۔ لازمی لیکن غیر موجود: ${missingMandatory.ifEmpty { "سب موجود" }}"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DocCheckBlue),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "فہرست سنیں (Hear Checklist)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            OutlinedButton(
                onClick = {
                    currentDocs.forEach { checkedStates[it.id] = false }
                    speak("فہرست ری سیٹ کر دی گئی ہے")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = DocCheckBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "فہرست ری سیٹ کریں",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DocCheckBlue,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Doc Checklist Screen")
@Composable
private fun DocChecklistScreenPreview() {
    DocChecklistScreen(
        onBack = {},
        selectedLanguage = LanguageTag.URDU
    )
}