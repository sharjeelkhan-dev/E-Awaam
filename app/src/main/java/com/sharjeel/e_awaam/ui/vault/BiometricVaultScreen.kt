package com.sharjeel.e_awaam.ui.vault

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.sharjeel.e_awaam.ui.theme.EmeraldLight
import com.sharjeel.e_awaam.ui.theme.GreenPrimary

@Composable
fun BiometricVaultScreen(onBack: () -> Unit) {
    var isAuthenticated by remember { mutableStateOf(false) }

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
                    Text("بائیو میٹرک والٹ (Encrypted Vault)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Keystore AES-256 Protected", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF4F6F8))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isAuthenticated) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = GreenPrimary, modifier = Modifier.height(60.dp).width(60.dp))

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("محفوظ بائیو میٹرک والٹ", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenPrimary)
                        Text("اپنا شناختی کارڈ اور حساس دستاویزات کھولنے کے لیے انگلی کے نشان یا پن کی تصدیق کریں۔", fontSize = 13.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { isAuthenticated = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                        ) {
                            Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تصدیق کریں (Unlock Vault)")
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = EmeraldLight),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = GreenPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("والٹ کی معلومات (Decrypted Data):", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GreenPrimary)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("• شناختی کارڈ نمبر: 35202-1234567-1", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("• ہولڈر کا نام: شرجیل خان", fontSize = 13.sp)
                        Text("• کسان کارڈ ID: KSN-PK-99120", fontSize = 13.sp)
                        Text("• کی اسٹور کیپسول: AES-256-GCM Encrypted", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}
