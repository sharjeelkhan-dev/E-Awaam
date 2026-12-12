package com.sharjeel.e_awaam.ui.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.engine.RecognizedIntent
import com.sharjeel.e_awaam.domain.engine.VoiceIntentParser
import com.sharjeel.e_awaam.ui.theme.GreenPrimary
import com.sharjeel.e_awaam.util.SpeechHelper
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun VoiceListeningScreen(
    onBack: () -> Unit,
    onNavigateByIntent: (RecognizedIntent, String) -> Unit
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val parser = remember { VoiceIntentParser() }

    var isListening by remember { mutableStateOf(true) }
    var spokenInput by remember { mutableStateOf("") }
    var recognizedText by remember { mutableStateOf("مائیک آن ہے، بولنا شروع کریں... (Listening)") }

    val speechHelper = remember(context, isPreview) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = "ur-PK",
                onReady = {
                    isListening = true
                    recognizedText = "مائیک تیار ہے، بولیں..."
                },
                onBeginningOfSpeech = {
                    isListening = true
                },
                onEndOfSpeech = {
                    isListening = false
                },
                onError = { _ ->
                    isListening = false
                    if (spokenInput.isBlank()) {
                        recognizedText = "آواز موصول نہیں ہوئی۔ نیچے دیے گئے آف لائن احکامات استعمال کریں:"
                    }
                },
                onResults = { resultText ->
                    isListening = false
                    val text = resultText.ifBlank { spokenInput }
                    if (text.isNotBlank()) {
                        spokenInput = text
                        recognizedText = "آواز سنائی دی: \"$text\""
                        val parsed = parser.parseIntent(text)
                        onNavigateByIntent(parsed.intent, text)
                    }
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        spokenInput = partial
                        recognizedText = partial
                    }
                }
            )
        }
    }

    DisposableEffect(speechHelper, isPreview) {
        onDispose {
            if (!isPreview) {
                speechHelper?.release()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!isPreview && speechHelper != null) {
            speechHelper.startListening()
        } else {
            delay(3000.milliseconds)
            if (spokenInput.isEmpty()) {
                recognizedText = "آواز سنائی دی: \"کھاد کی سبسڈی چیک کریں\""
                isListening = false
                delay(600.milliseconds)
                val parsed = parser.parseIntent("کھاد کی سبسڈی چیک کریں")
                onNavigateByIntent(parsed.intent, "کھاد کی سبسڈی چیک کریں")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6F8))
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GreenPrimary)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "خودکار صوتی معاون (Auto Voice Assistant)",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Zero-Tap Instant Listening",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Spoken Audio Prompt Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سنا جا رہا ہے... جو پوچھنا ہے بولیں (مثلاً: سبسڈی، موسم، شکایت)",
                        modifier = Modifier.weight(1f),
                        fontSize = 15.sp,
                        color = Color(0xFF1B5E20),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Big Pulsating Active Microphone Button
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .background(
                        if (isListening) Color(0xFFE53935).copy(alpha = 0.2f) else Color(0xFF2E7D32).copy(alpha = 0.2f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        if (isListening) {
                            speechHelper?.stop()
                            isListening = false
                        } else {
                            isListening = true
                            speechHelper?.startListening()
                        }
                    },
                    modifier = Modifier.size(100.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Mic",
                        tint = if (isListening) Color(0xFFE53935) else GreenPrimary,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isListening) "🔴 مائیک خودکار طور پر سن رہا ہے..." else recognizedText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isListening) Color(0xFFE53935) else GreenPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = spokenInput,
                onValueChange = {
                    spokenInput = it
                    recognizedText = it
                    val parsed = parser.parseIntent(it)
                    if (it.length > 3) {
                        onNavigateByIntent(parsed.intent, it)
                    }
                },
                label = { Text("یہاں لکھیں یا بولیں (Voice Input)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "فوری صوتی احکامات (Quick Voice Commands):",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val quickCommands = listOf(
                Pair("کھاد کی سبسڈی چیک کریں", RecognizedIntent.CHECK_SUBSIDY),
                Pair("آج کا موسم کیسا ہے؟", RecognizedIntent.CHECK_WEATHER),
                Pair("شکایت درج کریں", RecognizedIntent.SUBMIT_COMPLAINT),
                Pair("منڈی کے ریٹ دکھائیں", RecognizedIntent.MANDI_PRICES),
                Pair("فصل ڈاکٹر (بیماری)", RecognizedIntent.CROP_DIAGNOSIS),
                Pair("جعلی میسج یا اسکیم چیک کریں", RecognizedIntent.CHECK_SCAM)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickCommands.forEach { (cmd, _) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                spokenInput = cmd
                                val parsed = parser.parseIntent(cmd)
                                onNavigateByIntent(parsed.intent, cmd)
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = GreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(text = "🗣️ \"$cmd\"", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
