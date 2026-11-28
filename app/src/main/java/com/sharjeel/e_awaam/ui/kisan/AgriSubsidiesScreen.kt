package com.sharjeel.e_awaam.ui.kisan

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.ui.theme.EmeraldLight
import com.sharjeel.e_awaam.ui.theme.GreenPrimary
import com.sharjeel.e_awaam.util.TtsHelper

@Composable
fun AgriSubsidiesScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    var showVoucher by remember { mutableStateOf(false) }
    var expectedAmount by remember { mutableStateOf("10000") }
    var receivedAmount by remember { mutableStateOf("8500") }

    val exp = expectedAmount.toDoubleOrNull() ?: 0.0
    val rec = receivedAmount.toDoubleOrNull() ?: 0.0
    val diff = exp - rec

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
                    Text("زرعی سبسڈی واؤچر • Subsidies & Payment Kit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("کسان سبسڈی واؤچر (${selectedLanguage.nativeName})", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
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
            // QR Voucher Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Agriculture, contentDescription = null, tint = GreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("گندم بیج و DAP کھاد واؤچر", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("موبائل پر آف لائن تصدیق شدہ QR واؤچر۔ ڈیلر پر بغیر انٹرنیٹ کے ڈسکاؤنٹ حاصل کریں۔", fontSize = 13.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            showVoucher = !showVoucher
                            ttsHelper?.speak("کیو آر واؤچر ظاہر کر دیا گیا ہے۔", selectedLanguage)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.QrCode, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (showVoucher) "واؤچر چھپائیں" else "آف لائن QR واؤچر دکھائیں (Show QR Voucher)")
                    }
                }
            }

            if (showVoucher) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = EmeraldLight),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = "QR Code",
                            tint = GreenPrimary,
                            modifier = Modifier.height(100.dp).fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("واؤچر کوڈ: WHEAT-PK-2026-9812", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("رقم: 5,000 روپے • ڈیجیٹل دستخط: مصدقہ (ECDSA Signed)", fontSize = 12.sp, color = GreenPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payment Record Kit
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Receipt, contentDescription = null, tint = GreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ادائیگی اور کٹوتی کا ریکارڈ (Payment Record Kit)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GreenPrimary)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = expectedAmount,
                        onValueChange = { expectedAmount = it },
                        label = { Text("متوقع رقم (Expected Amount - PKR)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = receivedAmount,
                        onValueChange = { receivedAmount = it },
                        label = { Text("وصول شدہ رقم (Received Amount - PKR)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmeraldLight)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("متوقع: Rs. ${exp.toInt()} • موصولہ: Rs. ${rec.toInt()}", fontWeight = FontWeight.Bold)
                            Text("فرق (Difference): Rs. ${diff.toInt()} روپے کٹوتی", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("نوٹ: یہ صارف کا بیان کردہ غیر تصدیق شدہ دعویٰ ہے۔ رپورٹ میں یہی لکھا جائے گا۔", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { onNavigateTo("evidence_engine") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = GreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("کٹوتی کا ثبوت بنائیں (Capture Evidence)")
                    }
                }
            }
        }
    }
}
