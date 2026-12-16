package com.sharjeel.e_awaam.ui.citizen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper

private val HeaderBlue = Color(0xFF1361BA)
private val ScreenBgSG = Color(0xFFF5F8F5)
private val CardBgSG = Color(0xFFFFFFFF)
private val CardBorderSG = Color(0xFFD7E6D5)
private val DarkTextSG = Color(0xFF111812)
private val MutedTextSG = Color(0xFF636B64)
private val SoftBlueSG = Color(0xFFE8F1FC)
private val BadgeBlueSG = Color(0xFFE3F0FC)
private val BadgeGreenSG = Color(0xFFE6EFE5)
private val BadgeGreenTextSG = Color(0xFF1E5E24)

private data class ServiceGuide(
    val id: String,
    val titleUrdu: String,
    val subtitleEnglish: String,
    val icon: ImageVector,
    val stepsCount: Int,
    val docsRequired: Int,
    val sampleSteps: List<String>,
    val sampleDocs: List<String>
)

@Composable
fun ServiceGuidesScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (ttsHelper == null && !isPreview) {
                activeTts?.shutdown()
            }
        }
    }

    val guides = remember {
        listOf(
            ServiceGuide(
                id = "sg1",
                titleUrdu = "پاسپورٹ درخواست",
                subtitleEnglish = "Passport Application",
                icon = Icons.Outlined.Badge,
                stepsCount = 5,
                docsRequired = 4,
                sampleSteps = listOf(
                    "پہلا مرحلہ: قریبی پاسپورٹ دفتر یا آن لائن پورٹل سے ٹوکن لیں۔",
                    "دوسرا مرحلہ: اصل شناختی کارڈ اور پرانا پاسپورٹ، اگر ہو تو، پیش کریں۔",
                    "تیسرا مرحلہ: مقررہ فیس جمع کروائیں اور بائیومیٹرک تصدیق مکمل کریں۔",
                    "چوتھا مرحلہ: درخواست کا فارم اور رسید سنبھال کر رکھیں۔",
                    "پانچواں مرحلہ: مقررہ تاریخ یا ٹریکنگ کے ذریعے پاسپورٹ وصول کریں۔"
                ),
                sampleDocs = listOf("اصل CNIC", "فیس چالان رسید", "پرانا پاسپورٹ (اگر ہو)", "درخواست فارم")
            ),
            ServiceGuide(
                id = "sg2",
                titleUrdu = "شناختی کارڈ تجدید",
                subtitleEnglish = "CNIC Renewal",
                icon = Icons.Outlined.CreditCard,
                stepsCount = 4,
                docsRequired = 3,
                sampleSteps = listOf(
                    "پہلا مرحلہ: نادرا مرکز یا پاک آئی ڈی پر تجدید کی درخواست دیں۔",
                    "دوسرا مرحلہ: تصویر، دستخط اور فنگر پرنٹس کی تصدیق کروائیں۔",
                    "تیسرا مرحلہ: مطلوبہ کیٹیگری کے مطابق فیس ادا کریں۔",
                    "چوتھا مرحلہ: ٹریکنگ آئی ڈی کے ذریعے نیا شناختی کارڈ حاصل کریں۔"
                ),
                sampleDocs = listOf("پرانا CNIC یا فیملی ٹری", "فیس رسید", "تصدیقی فارم")
            ),
            ServiceGuide(
                id = "sg3",
                titleUrdu = "بجلی کنکشن",
                subtitleEnglish = "Electricity Connection",
                icon = Icons.Outlined.ElectricBolt,
                stepsCount = 6,
                docsRequired = 5,
                sampleSteps = listOf(
                    "پہلا مرحلہ: متعلقہ تقسیم کار کمپنی کے دفتر میں نئے کنکشن کے لیے درخواست دیں۔",
                    "دوسرا مرحلہ: پراپرٹی دستاویزات اور شناختی کارڈ کی کاپی جمع کرائیں۔",
                    "تیسرا مرحلہ: فیلڈ اسٹاف کے سائٹ سروے اور لوڈ کی جانچ کا انتظار کریں۔",
                    "چوتھا مرحلہ: جاری کردہ ڈیمانڈ نوٹس کی فیس بینک میں جمع کروائیں۔",
                    "پانچواں مرحلہ: ادائیگی کی رسید دفتر میں جمع کروا کر ریکارڈ اپڈیٹ کروائیں۔",
                    "چھٹا مرحلہ: میٹر انسٹالیشن کے بعد کنکشن فعال ہونے کی تصدیق کریں۔"
                ),
                sampleDocs = listOf("CNIC کاپی", "پراپرٹی ثبوت / کرایہ نامہ", "ہمسائے کا بل / این او سی", "ڈیمانڈ نوٹس", "درخواست فارم")
            ),
            ServiceGuide(
                id = "sg4",
                titleUrdu = "زمین کی رجسٹریشن",
                subtitleEnglish = "Land Registration",
                icon = Icons.Outlined.Apartment,
                stepsCount = 7,
                docsRequired = 6,
                sampleSteps = listOf(
                    "پہلا مرحلہ: اراضی ریکارڈ سینٹر میں فرد اور انتقال کا عمل شروع کریں۔",
                    "دوسرا مرحلہ: فریقین کے شناختی کارڈ اور ریکارڈ کی ابتدائی جانچ کروائیں۔",
                    "تیسرا مرحلہ: گواہوں کی موجودگی میں بیان اور تصدیق مکمل کریں۔",
                    "چوتھا مرحلہ: سرکاری ٹیکس اور رجسٹریشن فیس ادا کریں۔",
                    "پانچواں مرحلہ: بائیومیٹرک اور تصویر کے ذریعے تصدیقی عمل مکمل کریں۔",
                    "چھٹا مرحلہ: سرکاری رسید اور ٹوکن نمبر محفوظ رکھیں۔",
                    "ساتواں مرحلہ: انتقال کی منظوری کے بعد نئی فرد یا دستاویز حاصل کریں۔"
                ),
                sampleDocs = listOf("فریقین کا CNIC", "فرد ملکیت", "گواہان کی معلومات", "ٹیکس / اسٹامپ رسید", "نقشہ / خسرہ تفصیل", "درخواست فارم")
            ),
            ServiceGuide(
                id = "sg5",
                titleUrdu = "پیدائش سرٹیفکیٹ",
                subtitleEnglish = "Birth Certificate",
                icon = Icons.Outlined.ChildCare,
                stepsCount = 3,
                docsRequired = 2,
                sampleSteps = listOf(
                    "پہلا مرحلہ: یونین کونسل یا متعلقہ دفتر میں پیدائش کا اندراج کروائیں۔",
                    "دوسرا مرحلہ: والدین کے شناختی کارڈ اور ہسپتال یا تصدیقی ریکارڈ فراہم کریں۔",
                    "تیسرا مرحلہ: مقررہ فیس جمع کروا کر کمپیوٹرائزڈ برتھ سرٹیفکیٹ لیں۔"
                ),
                sampleDocs = listOf("والدین کا CNIC", "پیدائش / ہسپتال تصدیق")
            ),
            ServiceGuide(
                id = "sg6",
                titleUrdu = "نکاح سرٹیفکیٹ",
                subtitleEnglish = "Marriage Certificate",
                icon = Icons.Outlined.FamilyRestroom,
                stepsCount = 4,
                docsRequired = 4,
                sampleSteps = listOf(
                    "پہلا مرحلہ: رجسٹرڈ نکاح نامہ کی کاپی کے ساتھ یونین کونسل سے رجوع کریں۔",
                    "دوسرا مرحلہ: زوجین اور گواہوں کے شناختی کارڈ کی تفصیلات فراہم کریں۔",
                    "تیسرا مرحلہ: مقررہ سرکاری فیس جمع کروائیں۔",
                    "چوتھا مرحلہ: تصدیق کے بعد کمپیوٹرائزڈ نکاح سرٹیفکیٹ وصول کریں۔"
                ),
                sampleDocs = listOf("نکاح نامہ کاپی", "زوجین کے CNIC", "گواہان کے CNIC", "فیس رسید")
            ),
            ServiceGuide(
                id = "sg7",
                titleUrdu = "ڈرائیونگ لائسنس",
                subtitleEnglish = "Driving License",
                icon = Icons.Outlined.DirectionsCar,
                stepsCount = 5,
                docsRequired = 3,
                sampleSteps = listOf(
                    "پہلا مرحلہ: لرنر پرمٹ کے لیے درخواست دیں اور بنیادی ٹیسٹ مکمل کریں۔",
                    "دوسرا مرحلہ: میڈیکل سرٹیفکیٹ اور لرنر پرمٹ تیار رکھیں۔",
                    "تیسرا مرحلہ: مقررہ مدت کے بعد باقاعدہ لائسنس کے لیے اپلائی کریں۔",
                    "چوتھا مرحلہ: تحریری اور پریکٹیکل ڈرائیونگ ٹیسٹ پاس کریں۔",
                    "پانچواں مرحلہ: فیس جمع کروا کر ڈرائیونگ لائسنس حاصل کریں۔"
                ),
                sampleDocs = listOf("CNIC کاپی", "میڈیکل سرٹیفکیٹ", "لرنر پرمٹ / فیس رسید")
            ),
            ServiceGuide(
                id = "sg8",
                titleUrdu = "سماجی تحفظ رجسٹریشن",
                subtitleEnglish = "Social Protection Reg.",
                icon = Icons.Outlined.HealthAndSafety,
                stepsCount = 4,
                docsRequired = 3,
                sampleSteps = listOf(
                    "پہلا مرحلہ: متعلقہ رجسٹریشن سینٹر یا ڈیسک پر تشریف لے جائیں۔",
                    "دوسرا مرحلہ: اپنا شناختی کارڈ اور فعال موبائل نمبر فراہم کریں۔",
                    "تیسرا مرحلہ: خاندانی کفالت اور سروے کی معلومات درست درج کروائیں۔",
                    "چوتھا مرحلہ: تصدیقی پیغام یا رسید کے ذریعے اہلیت کی جانچ کریں۔"
                ),
                sampleDocs = listOf("CNIC", "فعال موبائل نمبر", "خاندانی کفالت / سروے تفصیل")
            )
        )
    }

    var selectedGuide by remember { mutableStateOf<ServiceGuide?>(null) }

    fun speak(text: String) {
        if (isPreview) return
        activeTts?.stop()
        activeTts?.speak(text, selectedLanguage, "SG_${text.hashCode()}")
    }

    fun speakFullGuide(guide: ServiceGuide) {
        val stepsSpoken = guide.sampleSteps.joinToString(" ")
        val docsSpoken = "مطلوبہ دستاویزات: ${guide.sampleDocs.joinToString("، ")}۔"
        speak("${guide.titleUrdu}۔ کل ${guide.stepsCount} مراحل ہیں۔ $stepsSpoken $docsSpoken")
    }

    Scaffold(
        containerColor = ScreenBgSG,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HeaderBlue)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable {
                                if (!isPreview) activeTts?.stop()
                                onBack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "خدمات رہنما",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Service Guides",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBgSG)
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            speak("یہاں سرکاری خدمات کے قدم بہ قدم رہنما ملیں گے۔ جس خدمت کی ضرورت ہو اسے منتخب کریں۔")
                        },
                    colors = CardDefaults.cardColors(containerColor = SoftBlueSG),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(HeaderBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "سرکاری خدمات کے قدم بہ قدم رہنما۔ کسی بھی خدمت کو دبائیں۔",
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = DarkTextSG,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            selectedGuide?.let { activeGuide ->
                item(key = "selected_${activeGuide.id}") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardBgSG),
                        border = BorderStroke(1.dp, HeaderBlue.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read all steps",
                                    tint = HeaderBlue,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable { speakFullGuide(activeGuide) }
                                )

                                Text(
                                    text = activeGuide.titleUrdu,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HeaderBlue,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            activeGuide.sampleSteps.forEach { step ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { speak(step) },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = step,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = DarkTextSG,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = HeaderBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Text(
                                text = "مطلوبہ دستاویزات: ${activeGuide.sampleDocs.joinToString("، ")}",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MutedTextSG,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        speak("مطلوبہ دستاویزات: ${activeGuide.sampleDocs.joinToString("، ")}")
                                    }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { speakFullGuide(activeGuide) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BadgeGreenTextSG),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "مکمل رہنما سنیں",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Button(
                                    onClick = { onNavigateTo("f02_dynamic_forms") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "فارم بھریں",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "دستیاب خدمات",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTextSG,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(guides, key = { it.id }) { guide ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedGuide = guide
                            speakFullGuide(guide)
                        },
                    colors = CardDefaults.cardColors(containerColor = CardBgSG),
                    border = BorderStroke(1.dp, CardBorderSG),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(BadgeBlueSG, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = guide.icon,
                                contentDescription = null,
                                tint = HeaderBlue,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = guide.titleUrdu,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkTextSG,
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = guide.subtitleEnglish,
                                fontSize = 12.sp,
                                color = MutedTextSG
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = BadgeBlueSG,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${guide.stepsCount} مراحل",
                                        fontSize = 11.sp,
                                        color = HeaderBlue,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = BadgeGreenSG,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${guide.docsRequired} کاغذات",
                                        fontSize = 11.sp,
                                        color = BadgeGreenTextSG,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = HeaderBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            item {
                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Service Guides Edge-to-Edge Preview")
@Composable
private fun ServiceGuidesScreenPreview() {
    ServiceGuidesScreen(onBack = {})
}