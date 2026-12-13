package com.sharjeel.e_awaam.ui.kisan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.ui.theme.EmeraldLight
import com.sharjeel.e_awaam.ui.theme.GreenPrimary
import com.sharjeel.e_awaam.util.TtsHelper

@Composable
fun WeatherAdvisoryScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GreenPrimary)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("موسم اور زرعی مشورے • Weather & Advice", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("موسم اور فصلی کیلنڈر (${selectedLanguage.nativeName})", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF4F6F8))
                .padding(16.dp)
        ) {
            // Weather Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EmeraldLight),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("آج کا موسم (Weather Today)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GreenPrimary)
                            Text("31°C", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                            Text("صاف، شام کو ہلکی ہوا اور بارش کا امکان", fontSize = 13.sp)
                        }
                        Icon(imageVector = Icons.Default.Cloud, contentDescription = null, tint = GreenPrimary, modifier = Modifier.height(60.dp).width(60.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("زرعی مشورہ: آج پانی نہ دیں، شام کو بارش کا امکان ہے۔ ماہرینِ زراعت سے مشورہ کریں۔", fontSize = 13.sp, color = Color.DarkGray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3-Day Forecast Strip
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("آئندہ دنوں کی پیشگوئی (3-Day Forecast):", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GreenPrimary)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("کل (Tomorrow)", fontSize = 12.sp, color = Color.Gray)
                            Text("31°C", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("پرسوں (Day After)", fontSize = 12.sp, color = Color.Gray)
                            Text("28°C", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("تیسرا دن", fontSize = 12.sp, color = Color.Gray)
                            Text("30°C", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("آڈیو زرعی مشورہ (Audio Advisory)", fontWeight = FontWeight.Bold, color = GreenPrimary, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("آف لائن محفوظ • آخری اپڈیٹ: آج صبح 8 بجے", fontSize = 11.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            ttsHelper?.speak("آج شام کو بارش کا امکان ہے، آج چھڑکاؤ نہ کریں۔", selectedLanguage)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("صوتی پیغام سنیں (Play Audio Advice)")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { onNavigateTo("crop_doctor") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Eco, contentDescription = null, tint = GreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("فصل ڈاکٹر سے مشورہ کریں (Crop Doctor)")
                    }
                }
            }
        }
    }
}
