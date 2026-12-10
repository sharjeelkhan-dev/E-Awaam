package com.sharjeel.e_awaam.ui.settings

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
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.sharjeel.e_awaam.ui.theme.GreenPrimary

import androidx.compose.foundation.clickable

@Composable
fun SettingsPrivacyScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    onLanguageSelected: (LanguageTag) -> Unit = {}
) {
    var dataSaver by remember { mutableStateOf(true) }
    var assistedMode by remember { mutableStateOf(false) }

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
                    Text("ترتیبات اور پرائیویسی (Settings)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Language Packs & Privacy Centre · ${selectedLanguage.nativeName}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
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
            // Language Pack Selection Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = GreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("زبان کا انتخاب (Language Pack)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GreenPrimary)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LanguageTag.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLanguageSelected(lang) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${lang.nativeName} (${lang.displayName})", fontWeight = FontWeight.Medium)
                            RadioButton(
                                selected = (selectedLanguage == lang),
                                onClick = { onLanguageSelected(lang) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Data Saver & Assisted Mode Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = GreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("پرائیویسی و ڈیٹا سیور", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GreenPrimary)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ڈیٹا سیور موڈ (Data-Saver)", fontWeight = FontWeight.Bold)
                            Text("تصاویر اور مطابقت پذیری پے لوڈ کا حجم 40% کم کریں", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = dataSaver,
                            onCheckedChange = { dataSaver = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مددگار موڈ (Assisted Proxy Mode)", fontWeight = FontWeight.Bold)
                            Text("کسی دوسرے شخص کے استعمال کے لیے والٹ تک رسائی بلاک رکھیں", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = assistedMode,
                            onCheckedChange = { assistedMode = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary)
                        )
                    }
                }
            }
        }
    }
}
