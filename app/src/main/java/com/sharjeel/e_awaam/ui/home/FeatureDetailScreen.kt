package com.sharjeel.e_awaam.ui.home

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
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.runtime.remember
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
import com.sharjeel.e_awaam.util.TtsHelper

private val HeaderBlue = Color(0xFF1361BA)
private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF7F9FB)
private val InstructionBlueBg = Color(0xFFE8F1FC)
private val DarkText = Color(0xFF111812)

data class FeatureContent(
    val title: String,
    val subtitle: String,
    val bannerSpeech: String,
    val bodyHeading: String,
    val details: List<String>,
    val actionText: String,
    val isKisan: Boolean
)

private fun contentForFeature(key: String, lang: LanguageTag): FeatureContent = when (key) {
    "scheme_compare" -> FeatureContent(
        title = "اسکیم موازنہ",
        subtitle = "Scheme Compare & Analysis",
        bannerSpeech = "مختلف سرکاری اسکیموں کا آپس میں موازنہ کریں اور اپنی اہلیت جانچیں۔",
        bodyHeading = "اسکیموں کا تقابلی جائزہ:",
        details = listOf(
            "• گندم سبسڈی بمقابلہ کھاد واؤچر: گندم میں فی ایکڑ نقد امداد ہے جبکہ کھاد میں ڈسکاؤنٹ۔",
            "• اہلیت کا معیار: چھوٹے کسان (5 ایکڑ سے کم) دونوں کے اہل ہیں۔",
            "• درخواست کا طریقہ: آف لائن QR واؤچر یا قریبی ڈیلر کے ذریعے تصدیق۔"
        ),
        actionText = "اہلیت کی جانچ کریں",
        isKisan = true
    )

    "deadlines" -> FeatureContent(
        title = "آخری تاریخیں اور کیلنڈر",
        subtitle = "Deadlines & Bill Reminders",
        bannerSpeech = "تمام اہم سرکاری درخواستوں اور بجلی کے بلوں کی آخری تاریخیں یہاں ملاحظہ کریں۔",
        bodyHeading = "قریب ترین آخری تاریخیں:",
        details = listOf(
            "• گندم سبسڈی رجسٹریشن: ۳۰ نومبر ۲۰۲۶",
            "• بجلی بل جمع کرانے کی آخری تاریخ: ماہ کی ۱۵ تاریخ",
            "• کھاد کوٹا واؤچر کی مدت: اگلے ماہ کی پہلی تاریخ تک"
        ),
        actionText = "یاد دہانی سیٹ کریں",
        isKisan = false
    )

    "complaint_draft" -> FeatureContent(
        title = "شکایت مسودہ",
        subtitle = "Offline Complaint Draft",
        bannerSpeech = "اپنی شکایت کا آف لائن مسودہ تیار کریں جو انٹرنیٹ ملتے ہی خود بخود ارسال ہو جائے گا۔",
        bodyHeading = "مسودے کی تفصیلات:",
        details = listOf(
            "• محکمہ کا انتخاب: محکمہ زراعت / سوئی گیس / واپڈا",
            "• تحریری یا صوتی تفصیل: خودکار طور پر محفوظ",
            "• ٹریکنگ نمبر: سرور سے موصول ہونے پر جاری کیا جائے گا"
        ),
        actionText = "آف لائن شکایت درج کریں",
        isKisan = false
    )

    "receipt_hash" -> FeatureContent(
        title = "رسید ہیش اور مرکل روٹ",
        subtitle = "Receipt Hash & Merkle Anchor",
        bannerSpeech = "آپ کی ہر شکایت اور واؤچر کا ڈیجیٹل ہیش بلاک چین ٹیسٹ نیٹ پر محفوظ ہے۔",
        bodyHeading = "سیکورٹی پروف:",
        details = listOf(
            "• SHA-256 کرپٹوگرافک ہیش: ہر معاملے کا منفرد ڈیجیٹل دستخط",
            "• مرکل روٹ اینکرنگ: ماضی کے ریکارڈ میں کوئی ردوبدل ناممکن",
            "• آف لائن تصدیق: انٹرنیٹ کے بغیر بھی رسید جانچی جا سکتی ہے"
        ),
        actionText = "ثبوت انجن کھولیں",
        isKisan = false
    )

    "appeal_guide" -> FeatureContent(
        title = "اپیل رہنما",
        subtitle = "Appeal & Escalation Guide",
        bannerSpeech = "اگر شکایت مسترد ہو جائے یا مسئلہ حل نہ ہو تو اپیل کرنے کا طریقہ یہاں موجود ہے۔",
        bodyHeading = "اپیل کے مراحل:",
        details = listOf(
            "• مرحلہ ۱: متعلقہ محکمہ کے ضیائی افسر سے رابطہ",
            "• مرحلہ ۲: وفاقی یا صوبائی محتسب کو درخواست",
            "• تمام تر دستاویزات اور ثبوت والٹ سے منسلک کریں"
        ),
        actionText = "خدمات رہنما دیکھیں",
        isKisan = false
    )

    "citizen_help" -> FeatureContent(
        title = "شہری مدد و رہنمائی",
        subtitle = "Citizen Help & Support",
        bannerSpeech = "شہری خدمات کے متعلق کسی بھی سوال یا رہنمائی کے لیے ہیلپ لائن نمبرز۔",
        bodyHeading = "اہم ہیلپ لائنز:",
        details = listOf(
            "• پاکستان سٹیزن پورٹل: 0800-00123",
            "• وفاقی محتسب: 1056",
            "• ای عوام صوتی معاون: ہر اسکرین پر موجود مائیک بٹن دبائیں"
        ),
        actionText = "صوتی معاون سے پوچھیں",
        isKisan = false
    )

    "crop_calendar" -> FeatureContent(
        title = "فصل کیلنڈر",
        subtitle = "Seasonal Crop Calendar",
        bannerSpeech = "گندم، کپاس اور چاول کی کاشت، آبپاشی اور کٹائی کا بہترین وقت۔",
        bodyHeading = "موسمی جدول:",
        details =listOf(
            "• نومبر تا دسمبر: گندم کی بجائی اور پہلا پانی",
            "• جنوری تا فروری: یوریا کھاد کا دوسرا چھڑکاؤ",
            "• اپریل تا مئی: گندم کی کٹائی اور گودام ذخیرہ"
        ),
        actionText = "موسم کا مشورہ دیکھیں",
        isKisan = true
    )

    "fertilizer_guide" -> FeatureContent(
        title = "کھاد رہنما",
        subtitle = "Fertilizer & Nutrient Guide",
        bannerSpeech = "زمین کی زرخیزی اور فصل کے حساب سے بہترین کھاد کا انتخاب۔",
        bodyHeading = "ماہرین کی تجاویز:",
        details = listOf(
            "• ڈی اے پی (DAP): بوائی کے وقت زمین میں ڈالیں",
            "• یوریا: پہلے اور تیسرے پانی کے ساتھ",
            "• پوٹاش: پھول نکلنے کے دوران"
        ),
        actionText = "کھاد کی جانچ کریں",
        isKisan = true
    )

    "seed_verify" -> FeatureContent(
        title = "بیج اور کھاد تصدیق",
        subtitle = "Certified Seed Verification",
        bannerSpeech = "سرکاری منظور شدہ بیجوں اور کھادوں کی لسٹ اور تصدیق۔",
        bodyHeading = "تصدیق شدہ برانڈز:",
        details = listOf(
            "• پنجاب سیڈ کارپوریشن سرٹیفائیڈ بیج",
            "• رجسٹرڈ ڈیلرز کا بارکوڈ اسکین کریں",
            "• جعلی بیج کی فوری شکایت درج کریں"
        ),
        actionText = "لیبل اسکین کریں",
        isKisan = true
    )

    "subsidy_voucher" -> FeatureContent(
        title = "سبسڈی واؤچر والٹ",
        subtitle = "Subsidy Voucher Wallet",
        bannerSpeech = "آپ کے تمام جاری کردہ اور تصدیق شدہ سبسڈی واؤچرز کا ریکارڈ۔",
        bodyHeading = "واؤچر کی تفصیلات:",
        details = listOf(
            "• کل واؤچرز: ۳ فعال",
            "• استعمال شدہ: ۲ واؤچر",
            "• باقی رقم: ۱۰,۰۰۰ روپے"
        ),
        actionText = "واؤچر جنریٹ کریں",
        isKisan = true
    )

    "pest_alert" -> FeatureContent(
        title = "کیڑا اور بیماری الرٹ",
        subtitle = "Pest Alert & Warning",
        bannerSpeech = "آپ کے علاقے میں فصلوں پر حملہ آور کیڑوں کی بروقت پیشگوئی۔",
        bodyHeading = "موجودہ الرٹ:",
        details = listOf(
            "• گندم کا تیلا اور کنگی زنگ: ملتان اور بہاولپور زون میں الرٹ",
            "• تدارک: فوری زرعی ماہر یا فصل ڈاکٹر سے رجوع کریں"
        ),
        actionText = "فصل ڈاکٹر کھولیں",
        isKisan = true
    )

    "irrigation_tip" -> FeatureContent(
        title = "آبپاشی مشورہ",
        subtitle = "Irrigation & Water Tip",
        bannerSpeech = "فصل کی ضرورت اور موسمی بارشوں کو مدنظر رکھتے ہوئے پانی کا درست استعمال۔",
        bodyHeading = "آبپاشی رہنما اصول:",
        details = listOf(
            "• گندم کو کل ۴ سے ۵ پانی درکار ہیں",
            "• بارش سے پہلے آبپاشی ملتوی کریں",
            "• قطعی آبپاشی (Drip Irrigation) سے پانی کی بچت کریں"
        ),
        actionText = "موسم کا مشورہ دیکھیں",
        isKisan = true
    )

    "harvest_guide" -> FeatureContent(
        title = "کٹائی اور ذخیرہ رہنما",
        subtitle = "Harvest & Storage Guide",
        bannerSpeech = "فصل کی کٹائی کے بعد نقصان سے بچاؤ اور محفوظ ذخیرہ اندوزی کے طریقے.",
        bodyHeading = "اہم تدابیر:",
        details = listOf(
            "• دانے میں نمی کی مقدار 12 فیصد سے کم ہونی چاہیے",
            "• گودام میں کیڑے مار ادویات کا اسپرے کریں",
            "• سرکاری گوداموں میں گندم فروخت کرنے کے رہنما اصول"
        ),
        actionText = "رہنما ملاحظہ کریں",
        isKisan = true
    )

    "mandi_calc" -> FeatureContent(
        title = "منڈی حساب کتاب",
        subtitle = "Mandi Calculator",
        bannerSpeech = "منڈی کے نرخوں کے مطابق اپنی فصل کی کل مالیت کا حساب لگائیں۔",
        bodyHeading = "حساب کا طریقہ:",
        details = listOf(
            "• من وزن (40 کلو) کے حساب سے قیمت کا تخمینہ",
            "• ٹرانسپورٹ اور مزدوروں کے اخراجات کی کٹوتی",
            "• خالص منافع کا حساب"
        ),
        actionText = "منڈی ریٹ دیکھیں",
        isKisan = true
    )

    "soil_tip" -> FeatureContent(
        title = "مٹی اور زمین کی زرخیزی",
        subtitle = "Soil Health & Testing",
        bannerSpeech = "زمین کی زرخیزی بڑھانے اور مٹی کے تجزیے کے لیے رہنمائی۔",
        bodyHeading = "مٹی کی جانچ کے فوائد:",
        details = listOf(
            "• زمین میں نامیاتی مادہ (Organic Matter) کی مقدار معلوم کریں",
            "• فصل کے مطابق صحیح کھاد کا انتخاب",
            "• قلعی زمین کی اصلاح کے طریقے"
        ),
        actionText = "فصل ڈاکٹر سے رجوع کریں",
        isKisan = true
    )

    "kisan_help" -> FeatureContent(
        title = "کسان مدد ہیلپ لائن",
        subtitle = "Kisan Helpline & Support",
        bannerSpeech = "کسانوں کے مسائل اور زرعی اسکیموں کے لیے خصوصی ہیلپ لائن۔",
        bodyHeading = "رابطہ نمبرز:",
        details = listOf(
            "• محکمہ زراعت ہیلپ لائن: 0800-15000",
            "• کسان کارڈ سپورٹ: 042-111-000-000",
            "• ای عوام صوتی معاون: مائیک کا بٹن دبائیں"
        ),
        actionText = "صوتی معاون کھولیں",
        isKisan = true
    )

    "private_space" -> FeatureContent(
        title = "ذاتی اور خفیہ جگہ (Private Space)",
        subtitle = "Private & Secure Space",
        bannerSpeech = "مشترکہ فون پر اپنی ذاتی معلومات اور والٹ کو مکمل خفیہ رکھیں۔",
        bodyHeading = "پرائیویسی پروٹیکشن:",
        details = listOf(
            "• الگ پن یا بائیو میٹرک لاک",
            "• نوٹیفیکیشنز میں حساس معلومات ظاہر نہیں ہوں گی",
            "• ایک کلک میں فوری چھپانے کی سہولت"
        ),
        actionText = "والٹ کھولیں",
        isKisan = false
    )

    "voucher_lock" -> FeatureContent(
        title = "واؤچر لاک اور حفاظتی تالا",
        subtitle = "Voucher Lock & Security",
        bannerSpeech = "اپنے سبسڈی واؤچرز کو کسی بھی غیر مجاز استعمال سے محفوظ رکھیں۔",
        bodyHeading = "سیکورٹی فیچرز:",
        details = listOf(
            "• واؤچر صرف بائیو میٹرک تصدیق پر کھلے گا",
            "• ایک بار استعمال کے بعد واؤچر خودکار طور پر بلاک ہو جاتا ہے",
            "• جعلی استعمال کی کوشش پر فوری الرٹ"
        ),
        actionText = "والٹ دیکھیں",
        isKisan = false
    )

    "expiry_alert" -> FeatureContent(
        title = "ختم تاریخ الرٹ (Expiry Alert)",
        subtitle = "Document Expiry Reminder",
        bannerSpeech = "شناختی کارڈ، ڈرائیونگ لائسنس اور واؤچرز کی آخری تاریخ سے پہلے الرٹ حاصل کریں۔",
        bodyHeading = "خودکار یاد دہانی:",
        details = listOf(
            "• شناختی کارڈ کی مدت ختم ہونے سے 30 دن پہلے اطلاع",
            "• سبسڈی واؤچر کی معیاد ختم ہونے کا الرٹ",
            "• تجدید کے لیے ضروری دستاویزات کی رہنمائی"
        ),
        actionText = "رہنما کھولیں",
        isKisan = false
    )

    "batch_check" -> FeatureContent(
        title = "بیچ اور بارکوڈ جانچ",
        subtitle = "Batch & Lot Check",
        bannerSpeech = "کھاد اور ادویات کے بیچ نمبر سے ان کے معیار کی جانچ کریں۔",
        bodyHeading = "معیار کی تصدیق:",
        details = listOf(
            "• مینوفیکچرنگ اور ایکسپائری تاریخ کی تصدیق",
            "• سرکاری منظور شدہ بیچ لسٹ سے موازنہ",
            "• شک کی صورت میں ثبوت کیٹ سے تصویر لیں"
        ),
        actionText = "لیبل اسکین کریں",
        isKisan = true
    )

    "qr_verify" -> FeatureContent(
        title = "کیو آر (QR) فوری تصدیق",
        subtitle = "Instant QR Verification",
        bannerSpeech = "ڈیلر کی دکان پر کیو آر کوڈ اسکین کر کے اصلیت کی فوری تصدیق کریں۔",
        bodyHeading = "آف لائن تصدیق:",
        details = listOf(
            "• انٹرنیٹ کے بغیر ڈیجیٹل دستخط کی جانچ",
            "• ڈبل ریڈیمپشن (Double Redemption) سے بچاؤ",
            "• تصدیق شدہ رسید کا حصول"
        ),
        actionText = "ثبوت انجن کھولیں",
        isKisan = false
    )

    "fake_sms_alert" -> FeatureContent(
        title = "جعلی پیغام الرٹ (Fake SMS)",
        subtitle = "Fake SMS & Phishing Alert",
        bannerSpeech = "جعلی احساس یا بی ایس پی (BISP) میسجز سے ہوشیار رہیں اور رپورٹ کریں۔",
        bodyHeading = "احتدادی تدابیر:",
        details = listOf(
            "• سرکاری نمبر ہمیشہ 8171 یا آفیشل گیٹ وے سے آتے ہیں",
            "• کسی کو اپنا پن کوڈ یا او ٹی پی (OTP) نہ بتائیں",
            "• اسکیم شیلڈ میں میسج کاپی کر کے چیک کریں"
        ),
        actionText = "اسکیم شیلڈ کھولیں",
        isKisan = false
    )

    "safety_guide" -> FeatureContent(
        title = "حفاظتی رہنما اصول",
        subtitle = "Digital Safety Guide",
        bannerSpeech = "ڈیجیٹل فراڈ اور سائبر کرائم سے بچنے کے لیے آسان ہدایات۔",
        bodyHeading = "اہم اصول:",
        details = listOf(
            "• اپنے فون کا پاس ورڈ کسی کو نہ دیں",
            "• نامعلوم لنکس پر کلک نہ کریں",
            "• شک کی صورت میں سائبر کرائم ہیلپ لائن 1991 پر رابطہ کریں"
        ),
        actionText = "مدد حاصل کریں",
        isKisan = false
    )

    "reminders" -> FeatureContent(
        title = "یاد دہانی اور الرٹس",
        subtitle = "Reminders & Notifications",
        bannerSpeech = "زرعی کاموں، پانی کی باری اور بلوں کی ادائیگی کے لیے صوتی یاد دہانیاں۔",
        bodyHeading = "فعال یاد دہانیاں:",
        details = listOf(
            "• اگلے پانی کی باری: کل صبح",
            "• بجلی بل کی آخری تاریخ: ۳ دن باقی",
            "• فصل اسپرے کا وقت: پرسوں"
        ),
        actionText = "رہنما ملاحظہ کریں",
        isKisan = false
    )

    "assisted_mode" -> FeatureContent(
        title = "مددگار موڈ (Assisted Mode)",
        subtitle = "Proxy / Helper Mode",
        bannerSpeech = "خاندان کے کسی پڑھے لکھے فرد کو محدود وقت کے لیے ایپ استعمال کرنے کی اجازت دیں۔",
        bodyHeading = "معاون موڈ کے اصول:",
        details = listOf(
            "• معاون صرف مخصوص خدمات تک رسائی حاصل کر سکتا ہے",
            "• شناختی والٹ اور پرائیویٹ ڈیٹا لاک رہے گا",
            "• یہ اجازت کسی بھی وقت ختم کی جا سکتی ہے"
        ),
        actionText = "ترتیبات کھولیں",
        isKisan = false
    )

    "status_tracker" -> FeatureContent(
        title = "درخواست ٹریکر (Status Tracker)",
        subtitle = "Submission Truth Tracker",
        bannerSpeech = "آپ کی تمام بھیجی گئی درخواستوں اور شکایات کا لائیو اسٹیٹس دیکھیں۔",
        bodyHeading = "اسٹیٹس لیڈر (Status Ladder):",
        details = listOf(
            "• ۱۔ فون پر محفوظ • ۲۔ انٹرنیٹ کا انتظار • ۳۔ ارسال جاری",
            "• ۴۔ ای عوام کو موصول • ۵۔ محکمے کی تصدیق",
            "• مکمل شفافیت اور حقیقی اسٹیٹس"
        ),
        actionText = "شکایات اسکرین کھولیں",
        isKisan = false
    )

    "sync_queue" -> FeatureContent(
        title = "ہم آہنگی قطار (Sync Queue)",
        subtitle = "Offline Sync & Idempotency",
        bannerSpeech = "آف لائن کیے گئے تمام کام انٹرنیٹ ملتے ہی محفوظ طریقے سے مطابقت پذیر ہو جاتے ہیں۔",
        bodyHeading = "قطار کی حالت:",
        details = listOf(
            "• زیر التواء اشیاء: کوئی نہیں (سب مطابقت پذیر)",
            "• خودکار ری ٹرائی اور ایکسپوننشل بیک آف",
            "• زیرو ڈیٹا لاس کی ضمانت"
        ),
        actionText = "اسٹیٹس چیک کریں",
        isKisan = false
    )

    "consent_control" -> FeatureContent(
        title = "اجازت اور پرائیویسی کنٹرول",
        subtitle = "Consent & Privacy Control",
        bannerSpeech = "آپ کے ڈیٹا اور پرائیویسی پر مکمل کنٹرول، جب چاہیں اجازت تبدیل کریں۔",
        bodyHeading = "پرائیویسی سیٹنگز:",
        details = listOf(
            "• آف لائن وائس ریکگنیشن ترجیح",
            "• آپ کی معلومات صرف آپ کے فون میں رہتی ہیں",
            "• آپٹ ان اینالیٹکس کنٹرول"
        ),
        actionText = "پرائیویسی سینٹر کھولیں",
        isKisan = false
    )

    "data_export" -> FeatureContent(
        title = "ڈیٹا برآمد (Data Export)",
        subtitle = "Export Personal Data",
        bannerSpeech = "اپنا تمام محفوظ شدہ ڈیٹا اور رسیدیں ایک کلک میں ایکسپورٹ کریں۔",
        bodyHeading = "برآمدی اختیارات:",
        details = listOf(
            "• محفوظ JSON یا PDF فارمیٹ میں بیک اپ",
            "• والٹ اور ثبوت پیکس کی ایکسپورٹ",
            "• فون بدلنے پر ڈیٹا بحال کرنے کی سہولت"
        ),
        actionText = "ڈیٹا ایکسپورٹ کریں",
        isKisan = false
    )

    "data_delete" -> FeatureContent(
        title = "ڈیٹا حذف (Data Delete)",
        subtitle = "Erase Personal Data",
        bannerSpeech = "اپنا تمام لوکل ڈیٹا اور کیش فوری طور پر فون سے مٹا دیں۔",
        bodyHeading = "محفوظ صفائی:",
        details = listOf(
            "• تمام کچی کیش اور پروفائل صاف ہو جائے گی",
            "• ہارڈ ویئر کی اسٹور چابیاں ری سیٹ کر دی جائیں گی",
            "• عمل ناقابل واپسی ہے"
        ),
        actionText = "ڈیٹا صاف کریں",
        isKisan = false
    )

    "app_info" -> FeatureContent(
        title = "ایپ معلومات (App Info)",
        subtitle = "About E-Awam Platform",
        bannerSpeech = "ای عوام — ایک صوتی، آف لائن ٹولریٹ جو کسانوں اور شہریوں کے لیے بنا ہے۔",
        bodyHeading = "سسٹم کی تفصیلات:",
        details = listOf(
            "• ورژن: 2.0 (FYP-1 / FYP-2 Production Build)",
            "• آرکیٹیکچر: Clean Architecture + MVI + Room DB",
            "• نیشنل ڈیجیٹل کمیشن اور ای پاکستان وژن کے مطابق تیار کردہ"
        ),
        actionText = "ہوم اسکرین پر جائیں",
        isKisan = false
    )

    else -> FeatureContent(
        title = "خدمات اور معلومات",
        subtitle = "E-Awam Service Hub",
        bannerSpeech = "ای عوام ڈیجیٹل پلیٹ فارم پر خوش آمدید۔",
        bodyHeading = "تفصیلات:",
        details = listOf(
            "• صوتی رہنمائی اور آف لائن سپورٹ",
            "• تمام خدمات ایک ہی جگہ پر دستیاب ہیں"
        ),
        actionText = "واپس جائیں",
        isKisan = false
    )
}

@Composable
fun FeatureDetailScreen(
    featureKey: String,
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val content = remember(featureKey, selectedLanguage) { contentForFeature(featureKey, selectedLanguage) }
    val scrollState = rememberScrollState()

    val activeTts = ttsHelper ?: remember(context) { TtsHelper(context) }

    DisposableEffect(activeTts) {
        onDispose {
            if (ttsHelper == null) activeTts.shutdown()
        }
    }

    val headerColor = if (content.isKisan) HeaderGreen else HeaderBlue

    Scaffold(
        containerColor = ScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor)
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
                        text = content.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = content.subtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = {
                            activeTts.speak(content.bannerSpeech, selectedLanguage)
                            when (featureKey) {
                                "scheme_compare", "entitlements" -> onNavigateTo("entitlement_finder")
                                "deadlines", "weather", "weather_advisory" -> onNavigateTo("weather_advisory")
                                "complaint_draft", "offline_complaints" -> onNavigateTo("offline_complaints")
                                "receipt_hash", "evidence_engine", "qr_verify" -> onNavigateTo("evidence_engine")
                                "crop_doctor", "input_check", "label_reader", "batch_check" -> onNavigateTo("crop_doctor")
                                "subsidy", "agri_subsidies", "subsidy_voucher" -> onNavigateTo("agri_subsidies")
                                "vault", "biometric_vault" -> onNavigateTo("biometric_vault")
                                "scam_shield", "fake_sms_alert" -> onNavigateTo("scam_shield")
                                "settings_privacy", "consent_control", "data_export" -> onNavigateTo("settings_privacy")
                                else -> onBack()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = headerColor),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = content.actionText,
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Audio Banner Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { activeTts.speak(content.bannerSpeech, selectedLanguage) },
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
                            .background(headerColor, CircleShape),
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
                        text = content.bannerSpeech,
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

            // Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = content.bodyHeading,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = headerColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = headerColor)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    content.details.forEach { detail ->
                        Text(
                            text = detail,
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            color = DarkText,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
