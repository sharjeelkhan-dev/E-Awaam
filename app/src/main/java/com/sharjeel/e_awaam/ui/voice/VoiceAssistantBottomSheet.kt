package com.sharjeel.e_awaam.ui.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.engine.IntentParseResult
import com.sharjeel.e_awaam.domain.engine.RecognizedIntent
import com.sharjeel.e_awaam.domain.engine.VoiceIntentParser
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.ui.theme.EmeraldLight
import com.sharjeel.e_awaam.ui.theme.GreenPrimary
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private fun assistantTitleFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "صوتی معاون (Voice Assistant)"
    LanguageTag.PUNJABI -> "صوتی معاون (Voice Assistant)"
    LanguageTag.SARAIKI -> "صوتی معاون (Voice Assistant)"
    LanguageTag.SINDHI -> "صوتي معاون (Voice Assistant)"
    LanguageTag.PASHTO -> "صوتي مرستندوی (Voice Assistant)"
}

private fun assistantSubTitleFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "اپنی زبان میں بولیں (اردو، پنجابی، سندھی، پشتو)"
    LanguageTag.PUNJABI -> "اپنی زبان وچ بولو (پنجابی، اردو، سندھی، پشتو)"
    LanguageTag.SARAIKI -> "اپنی زبان وچ بولو (سرائیکی، اردو، پنجابی)"
    LanguageTag.SINDHI -> "پنهنجي ٻوليءَ ۾ ڳالهايو (سنڌي، اردو، پنجابي، پښتو)"
    LanguageTag.PASHTO -> "په خپله ژبه ووایاست (پښتو، اردو، پنجابي، سنڌي)"
}

private fun micStatusFor(isListening: Boolean, lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> if (isListening) "سن رہا ہے... (Listening...)" else "مائیک پر ٹیپ کریں اور بولیں"
    LanguageTag.PUNJABI -> if (isListening) "سن رہیا اے... (Listening...)" else "مائیک تے کلک کرو تے بولو"
    LanguageTag.SARAIKI -> if (isListening) "سن رہیا اے... (Listening...)" else "مائیک تے کلک کرو تے بولو"
    LanguageTag.SINDHI -> if (isListening) "ٻڌي رهيو آهي... (Listening...)" else "مائيڪ تي ڪلڪ ڪريو ۽ ڳالهايو"
    LanguageTag.PASHTO -> if (isListening) "اوري... (Listening...)" else "په مایک کلک کړئ او ووایاست"
}

private fun transcriptLabelFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "بولا گیا جملہ (Transcript)"
    LanguageTag.PUNJABI -> "بولیا گیا جملہ (Transcript)"
    LanguageTag.SARAIKI -> "بولیا گیا جملہ (Transcript)"
    LanguageTag.SINDHI -> "ڳالهايل جملو (Transcript)"
    LanguageTag.PASHTO -> "ویل شوې جمله (Transcript)"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceAssistantBottomSheet(
    onDismiss: () -> Unit,
    onNavigateTo: (String) -> Unit,
    selectedLanguage: LanguageTag = LanguageTag.URDU
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val parser = remember { VoiceIntentParser() }

    var spokenQuery by remember { mutableStateOf("") }
    var parseResult by remember { mutableStateOf<IntentParseResult?>(null) }
    var isListening by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        isListening = true
        delay(2500.milliseconds)
        if (spokenQuery.isEmpty()) {
            spokenQuery = "کھاد کی سبسڈی چیک کریں"
            parseResult = parser.parseIntent(spokenQuery)
            delay(500.milliseconds)
            onDismiss()
            onNavigateTo("entitlement_finder")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = assistantTitleFor(selectedLanguage),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary
            )
            Text(
                text = assistantSubTitleFor(selectedLanguage),
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Microphone Listening Circle
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(
                        if (isListening) Color(0xFFE53935).copy(alpha = 0.15f) else EmeraldLight,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        isListening = !isListening
                        if (!isListening && spokenQuery.isEmpty()) {
                            spokenQuery = "میری گندم سبسڈی چیک کریں"
                            parseResult = parser.parseIntent(spokenQuery)
                        }
                    },
                    modifier = Modifier.size(70.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Mic",
                        tint = if (isListening) Color(0xFFE53935) else GreenPrimary,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = micStatusFor(isListening, selectedLanguage),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (isListening) Color(0xFFE53935) else GreenPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Spoken Query Text Input or Sample Quick Options
            OutlinedTextField(
                value = spokenQuery,
                onValueChange = {
                    spokenQuery = it
                    parseResult = parser.parseIntent(it)
                },
                label = { Text(transcriptLabelFor(selectedLanguage)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sample Quick Voice Triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        spokenQuery = "سبسڈی چیک کریں"
                        parseResult = parser.parseIntent(spokenQuery)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLight, contentColor = GreenPrimary),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("سبسڈی", fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        spokenQuery = "موسم کا حال"
                        parseResult = parser.parseIntent(spokenQuery)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLight, contentColor = GreenPrimary),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("موسم", fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        spokenQuery = "شکایت درج کریں"
                        parseResult = parser.parseIntent(spokenQuery)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLight, contentColor = GreenPrimary),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("شکایت", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Parsed Result Card
            parseResult?.let { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = EmeraldLight),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "TTS Read Aloud",
                                tint = GreenPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = result.promptUrdu,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GreenPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "مقصود (Intent): ${result.intent.name} • اعتمادی حد: ${(result.confidence * 100).toInt()}%",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                onDismiss()
                                when (result.intent) {
                                    RecognizedIntent.CHECK_SUBSIDY -> onNavigateTo("entitlement_finder")
                                    RecognizedIntent.SUBMIT_COMPLAINT -> onNavigateTo("offline_complaints")
                                    RecognizedIntent.CHECK_WEATHER -> onNavigateTo("weather_advisory")
                                    RecognizedIntent.MANDI_PRICES -> onNavigateTo("mandi_prices")
                                    RecognizedIntent.OPEN_VAULT -> onNavigateTo("biometric_vault")
                                    RecognizedIntent.CROP_DIAGNOSIS -> onNavigateTo("crop_doctor")
                                    RecognizedIntent.CHECK_SCAM -> onNavigateTo("scam_shield")
                                    else -> onNavigateTo("service_registry")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                        ) {
                            Text("صفحے پر جائیں (Open Screen)")
                        }
                    }
                }
            }
        }
    }
}
