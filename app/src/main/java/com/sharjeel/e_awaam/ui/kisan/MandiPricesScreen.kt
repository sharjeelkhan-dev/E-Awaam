package com.sharjeel.e_awaam.ui.kisan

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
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
import com.sharjeel.e_awaam.domain.model.MandiPrice
import com.sharjeel.e_awaam.util.TtsHelper

private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF7F9FB)
private val InstructionBlueBg = Color(0xFFE6EFE5)
private val CardBorder = Color(0xFFBDD3BB)
private val DarkText = Color(0xFF111812)

@Composable
fun MandiPricesScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    var activeAudioId by remember { mutableStateOf<String?>(null) }

    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }

    DisposableEffect(activeTts) {
        onDispose {
            if (ttsHelper == null) activeTts.shutdown()
        }
    }

    val prices = remember {
        listOf(
            MandiPrice("mp_1", "گندم (Wheat)", "Wheat", "ملتان منڈی", 4250.0, 4200.0, "AI پیشگوئی: قیمت میں مزید 2% اضافے کا امکان", "2026-11-22"),
            MandiPrice("mp_2", "کپاس (Cotton)", "Cotton", "بہاولپور منڈی", 8900.0, 9100.0, "AI پیشگوئی: اگلے ہفتے قیمتیں مستحکم رہیں گی", "2026-11-22"),
            MandiPrice("mp_3", "چاول سپر باسپاتی (Rice)", "Rice Super Basmati", "گوجرانوالہ منڈی", 9800.0, 9750.0, "AI پیشگوئی: طلب میں اضافے سے قیمت بڑھے گی", "2026-11-22"),
            MandiPrice("mp_4", "مکئی (Maize)", "Maize", "ساہیوال منڈی", 2350.0, 2300.0, "AI پیشگوئی: معمولی کمی متوقع", "2026-11-22"),
            MandiPrice("mp_5", "سرشوں (Mustard)", "Mustard", "سرگودھا منڈی", 7400.0, 7250.0, "AI پیشگوئی: مستحکم طلب", "2026-11-22")
        )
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
                        text = "غلہ منڈی ریٹ اور فصلی رجحانات",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Mandi Commodity Prices & Trends",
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
                .background(ScreenBg)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Audio Instruction Banner Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        toggleSpeak("آج غلہ منڈی میں گندم ۴۲۵۰ روپے اور کپاس ۸۹۰۰ روپے فی ۴۰ کلو چل رہی ہے۔", "MANDI_BANNER")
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
                        text = "آج کے منڈی ریٹ اور AI فصلی قیمتوں کی پیشگوئی سنیں۔",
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

            // Commodity List
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(prices) { item ->
                    val isPriceUp = item.pricePer40Kg >= item.previousPricePer40Kg
                    val priceDiff = item.pricePer40Kg - item.previousPricePer40Kg
                    val cardAudioText = "${item.cropNameUrdu}، قیمت ${item.pricePer40Kg.toInt()} روپے فی چالیس کلو، منڈی ${item.marketName}۔ ${item.forecastTrendUrdu}"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                toggleSpeak(cardAudioText, "MANDI_CROP_${item.id}")
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                                    Text(
                                        text = "PKR ${item.pricePer40Kg.toInt()} / 40کلو",
                                        fontWeight = FontWeight.Bold,
                                        color = HeaderGreen,
                                        fontSize = 15.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }

                                Text(
                                    text = item.cropNameUrdu,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = DarkText
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isPriceUp) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                        contentDescription = null,
                                        tint = if (isPriceUp) HeaderGreen else Color(0xFFD32F2F),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${if (isPriceUp) "+" else ""}${priceDiff.toInt()} روپے",
                                        color = if (isPriceUp) HeaderGreen else Color(0xFFD32F2F),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = "منڈی: ${item.marketName}",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = InstructionBlueBg,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = item.forecastTrendUrdu,
                                    modifier = Modifier.padding(10.dp),
                                    fontSize = 12.sp,
                                    color = HeaderGreen,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
