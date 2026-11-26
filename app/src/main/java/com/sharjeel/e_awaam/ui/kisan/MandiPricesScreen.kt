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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.MandiPrice
import com.sharjeel.e_awaam.ui.theme.GreenPrimary

@Composable
fun MandiPricesScreen(onBack: () -> Unit) {
    val prices = remember {
        listOf(
            MandiPrice("mp_1", "گندم (Wheat)", "Wheat", "ملتان منڈی", 4250.0, 4200.0, "AI پیشگوئی: قیمت میں مزید 2% اضافے کا امکان", "2026-03-01"),
            MandiPrice("mp_2", "کپاس (Cotton)", "Cotton", "بہاولپور منڈی", 8900.0, 9100.0, "AI پیشگوئی: اگلے ہفتے قیمتیں مستحکم رہیں گی", "2026-03-01"),
            MandiPrice("mp_3", "چاول سپر باسپاتی (Rice)", "Rice Super Basmati", "گوجرانوالہ منڈی", 9800.0, 9750.0, "AI پیشگوئی: طلب میں اضافے سے قیمت بڑھے گی", "2026-03-01"),
            MandiPrice("mp_4", "مکئی (Maize)", "Maize", "ساہیوال منڈی", 2350.0, 2300.0, "AI پیشگوئی: معمولی کمی متوقع", "2026-03-01")
        )
    }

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
                    Text("غلہ منڈی ریٹ اور فصلی رجحانات", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Mandi Commodity Prices & Trends", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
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
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(prices) { item ->
                    val isPriceUp = item.pricePer40Kg >= item.previousPricePer40Kg
                    val priceDiff = item.pricePer40Kg - item.previousPricePer40Kg

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.cropNameUrdu, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("PKR ${item.pricePer40Kg.toInt()} / 40کلو", fontWeight = FontWeight.Bold, color = GreenPrimary, fontSize = 15.sp)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("منڈی: ${item.marketName}", fontSize = 12.sp, color = Color.Gray)

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isPriceUp) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                        contentDescription = null,
                                        tint = if (isPriceUp) GreenPrimary else Color(0xFFD32F2F),
                                        modifier = Modifier.height(18.dp).width(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${if (isPriceUp) "+" else ""}${priceDiff.toInt()} روپے",
                                        color = if (isPriceUp) GreenPrimary else Color(0xFFD32F2F),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
