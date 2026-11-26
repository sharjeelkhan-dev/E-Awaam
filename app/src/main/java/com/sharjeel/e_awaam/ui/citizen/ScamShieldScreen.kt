package com.sharjeel.e_awaam.ui.citizen

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.sharjeel.e_awaam.domain.engine.ScamShieldEngine
import com.sharjeel.e_awaam.domain.model.ScamCheckResult
import com.sharjeel.e_awaam.ui.theme.EmeraldLight
import com.sharjeel.e_awaam.ui.theme.GreenPrimary

@Composable
fun ScamShieldScreen(onBack: () -> Unit) {
    val engine = remember { ScamShieldEngine() }

    var senderNumber by remember { mutableStateOf("") }
    var smsText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ScamCheckResult?>(null) }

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
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("اسکیم شیلڈ - جعلی میسج چیکر", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Scam & Fraud Shield", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("موسولہ میسج یا نمبر کی جانچ کریں", fontWeight = FontWeight.Bold, color = GreenPrimary, fontSize = 16.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = senderNumber,
                        onValueChange = { senderNumber = it },
                        label = { Text("بھیجنے والے کا نمبر یا نام (Sender Number/ID)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = smsText,
                        onValueChange = { smsText = it },
                        label = { Text("میسج کا متن (SMS Message Text)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (smsText.isNotEmpty() || senderNumber.isNotEmpty()) {
                                result = engine.analyzeMessage(senderNumber.ifEmpty { "Unknown" }, smsText)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Security, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("فراڈ کی جانچ کریں (Analyze Message)")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            result?.let { res ->
                val cardColor = if (res.isLikelyScam) Color(0xFFFFEBEE) else EmeraldLight
                val iconColor = if (res.isLikelyScam) Color(0xFFD32F2F) else GreenPrimary

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (res.isLikelyScam) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = iconColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (res.isLikelyScam) "خبردار! شدید ممکنہ فراڈ (HIGH RISK)" else "مصدقہ اور محفوظ (SAFE)",
                                fontWeight = FontWeight.Bold,
                                color = iconColor,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "رسک سکور: ${res.riskScorePercent}%", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = res.reasonUrdu, fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "تجویز کردہ اقدام: ${res.recommendedActionUrdu}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = iconColor)
                    }
                }
            }
        }
    }
}
