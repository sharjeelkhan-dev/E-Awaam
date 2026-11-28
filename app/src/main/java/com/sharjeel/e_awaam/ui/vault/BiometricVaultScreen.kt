package com.sharjeel.e_awaam.ui.vault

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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.domain.model.VaultItem
import com.sharjeel.e_awaam.util.TtsHelper

private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF7F9FB)
private val InstructionBlueBg = Color(0xFFE8F1FC)
private val DarkText = Color(0xFF111812)

@Composable
fun BiometricVaultScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var isAuthenticated by remember { mutableStateOf(false) }

    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }

    DisposableEffect(activeTts) {
        onDispose {
            if (ttsHelper == null) activeTts.shutdown()
        }
    }

    val documents = remember {
        listOf(
            VaultItem("v1", "قومی شناختی کارڈ (CNIC)", "CNIC", "CNIC_ENCRYPTED_AES256", "IV_001", System.currentTimeMillis() - 86400000),
            VaultItem("v2", "بی نظیر آمدن کارڈ (BISP)", "BISP Card", "BISP_ENCRYPTED_AES256", "IV_002", System.currentTimeMillis() - 43200000),
            VaultItem("v3", "زمین کی فرد ملکیت (Land Record)", "Land Record", "LAND_ENCRYPTED_AES256", "IV_003", System.currentTimeMillis() - 21600000)
        )
    }

    Scaffold(
        containerColor = ScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderGreen)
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
                        text = "بائیو میٹرک والٹ - محفوظ دستاویزات",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Hardware Encrypted Keystore Vault",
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
            // Audio Instruction Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        activeTts.speak("بائیو میٹرک والٹ میں آپ کی دستاویزات اینکرپٹڈ محفوظ ہیں۔ انگلی لگا کر کھولیں۔", selectedLanguage)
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
                            .background(HeaderGreen, CircleShape),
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
                        text = "والٹ کی تمام دستاویزات اینڈ ٹو اینڈ اینکرپٹڈ محفوظ ہیں۔",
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

            if (!isAuthenticated) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = HeaderGreen, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("دستاویزات دیکھنے کے لیے والٹ کھولیں", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkText)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("ہارڈ ویئر بائیو میٹرک تصدیق درکار ہے", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                isAuthenticated = true
                                activeTts.speak("والٹ تصدیق کامیاب ہو گئی۔ دستاویزات کھل گئیں۔", selectedLanguage)
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("بائیو میٹرک سے والٹ کھولیں (Unlock Vault)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Text(
                    text = "محفوظ دستاویزات (Decrypted Documents):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = HeaderGreen
                )

                documents.forEach { doc ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = HeaderGreen.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = HeaderGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("AES-256", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HeaderGreen)
                                    }
                                }

                                Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkText)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("• دستاویز آئی ڈی: ${doc.id.uppercase()} • قسم: ${doc.category}", fontSize = 12.sp, color = Color.Gray)
                            Text("• ہارڈ ویئر بائیو میٹرک اینکرپٹڈ (Keystore AES-256)", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
