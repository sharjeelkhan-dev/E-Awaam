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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import com.sharjeel.e_awaam.domain.engine.ScamShieldEngine
import com.sharjeel.e_awaam.domain.engine.VoiceAiEngine
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.domain.model.ScamCheckResult
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.launch

private val HeaderBlue = Color(0xFF1361BA)
private val ScreenBg = Color(0xFFF7F9FB)
private val InstructionBlueBg = Color(0xFFE8F1FC)
private val DarkText = Color(0xFF111812)

@Composable
fun ScamShieldScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val engine = remember { ScamShieldEngine() }
    val scrollState = rememberScrollState()

    var senderNumber by remember { mutableStateOf("") }
    var smsText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ScamCheckResult?>(null) }
    var activeAudioId by remember { mutableStateOf<String?>(null) }

    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }

    DisposableEffect(activeTts) {
        onDispose {
            if (ttsHelper == null) activeTts.shutdown()
        }
    }

    fun toggleSpeak(text: String, id: String) {
        if (activeAudioId == id) {
            activeTts.stop()
            activeAudioId = null
            return
        }
        activeAudioId = id
        activeTts.stop()
        activeTts.speak(text, selectedLanguage, id)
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
                        text = "اسکیم شیلڈ - جعلی میسج چیکر",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Scam & Fraud Shield",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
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
            // Instruction Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        toggleSpeak("مشکوک میسج یا نمبر یہاں درج کریں تا کہ فراڈ کی جانچ ہو سکے۔", "SCAM_INSTRUCTION")
                    },
                colors = CardDefaults.cardColors(containerColor = InstructionBlueBg),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(HeaderBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Audio Instruction",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = "موصولہ میسج یا نمبر کی فوری آن ڈیوائس سیکورٹی جانچ کریں۔",
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkText,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    )
                }
            }

            // Input Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "میسج یا نمبر کی جانچ کریں",
                        fontWeight = FontWeight.Bold,
                        color = HeaderBlue,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = senderNumber,
                        onValueChange = { senderNumber = it },
                        label = { Text("بھیجنے والے کا نمبر یا آئی ڈی (Sender Number)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = smsText,
                        onValueChange = { smsText = it },
                        label = { Text("میسج کا متن (SMS Message Text)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (smsText.isNotBlank() || senderNumber.isNotBlank()) {
                                val res = engine.analyzeMessage(senderNumber.ifEmpty { "Unknown" }, smsText)
                                result = res
                                coroutineScope.launch {
                                    val aiAssessment = VoiceAiEngine.getInstance(context)
                                        .analyzeScamMessageWithAi(senderNumber, smsText, selectedLanguage)
                                    val reasonText = aiAssessment.ifBlank { res.reasonUrdu }
                                    val updatedResult = res.copy(reasonUrdu = reasonText)
                                    result = updatedResult
                                    val speech = if (updatedResult.isLikelyScam) {
                                        "خبردار! یہ میسج جعلی اور فراڈ لگتا ہے۔ $reasonText"
                                    } else {
                                        "مسیج محفوظ اور مصدقہ معلوم ہوتا ہے۔ $reasonText"
                                    }
                                    toggleSpeak(speech, "SCAM_RESULT")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("فراڈ کی جانچ کریں (Analyze Message)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Risk Result Card
            result?.let { res ->
                val cardColor = if (res.isLikelyScam) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                val iconColor = if (res.isLikelyScam) Color(0xFFD32F2F) else Color(0xFF2E7D32)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(1.dp, iconColor.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = iconColor.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "رسک سکور: ${res.riskScorePercent}%",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = iconColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (res.isLikelyScam) "خبردار! شدید ممکنہ فراڈ" else "مصدقہ اور محفوظ",
                                    fontWeight = FontWeight.Bold,
                                    color = iconColor,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = if (res.isLikelyScam) Icons.Default.Warning else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = iconColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = res.reasonUrdu, fontSize = 14.sp, color = DarkText, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "تجویز کردہ اقدام: ${res.recommendedActionUrdu}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = iconColor,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
