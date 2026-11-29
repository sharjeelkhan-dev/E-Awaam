package com.sharjeel.e_awaam.ui.home

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SmsFailed
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.domain.engine.AppControlCommand
import com.sharjeel.e_awaam.domain.engine.EawamVoiceBrain
import com.sharjeel.e_awaam.domain.engine.VoiceActionType
import com.sharjeel.e_awaam.domain.engine.VoiceBrainResult
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.SpeechHelper
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.launch

private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF5F8F5)
private val BannerBg = Color(0xFFE5EFE4)

private val CitizenTitleBlue = Color(0xFF1A65B8)
private val CitizenCardBg = Color(0xFFE3F0FC)
private val CitizenCardBorder = Color(0xFFB8D6F5)

private val KisanTitleGreen = Color(0xFF1E5E24)
private val KisanCardBg = Color(0xFFE6EFE5)
private val KisanCardBorder = Color(0xFFBDD3BB)

private val VaultTitleAmber = Color(0xFF9A5B13)
private val VaultCardBg = Color(0xFFFCF2E3)
private val VaultCardBorder = Color(0xFFF0D4AE)

private val ToolsTitleTeal = Color(0xFF1D635C)
private val ToolsCardBg = Color(0xFFE4F2F0)
private val ToolsCardBorder = Color(0xFFB5D9D4)

private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF636B64)
private val ScrimColor = Color(0x88000000)

private enum class HomeFeatureItem(
    val route: String,
    val englishSubtitle: String,
    val icon: ImageVector
) {
    // 1. CITIZEN
    F01_SERVICE_GUIDES("f01_service_guides", "Service Guides", Icons.AutoMirrored.Outlined.FormatListBulleted),
    F02_DYNAMIC_FORMS("f02_dynamic_forms", "Dynamic Forms", Icons.Outlined.Description),
    F03_ELIGIBILITY_CHECK("f03_eligibility_check", "Eligibility Check", Icons.AutoMirrored.Outlined.FactCheck),
    F04_ENTITLEMENTS("f04_entitlements", "Entitlements", Icons.Outlined.StarOutline),
    F05_OFFLINE_COMPLAINTS("f05_offline_complaints", "Offline Complaint", Icons.AutoMirrored.Outlined.Chat),
    F06_EVIDENCE_KIT("f06_evidence_kit", "Evidence Kit", Icons.Outlined.Shield),
    F07_LEDGER_VERIFY("f07_ledger_verify", "Ledger Verify", Icons.Outlined.VerifiedUser),
    F08_DOC_CHECKLIST("f08_doc_checklist", "Doc Checklist", Icons.Outlined.Checklist),
    F09_VOICE_FORM_FILL("f09_voice_form_fill", "Voice Form Fill", Icons.Outlined.RecordVoiceOver),
    F10_GUIDE_AUDIO("f10_guide_audio", "Guide Audio", Icons.AutoMirrored.Filled.VolumeUp),
    F11_SCHEME_COMPARE("f11_scheme_compare", "Scheme Compare", Icons.AutoMirrored.Outlined.CompareArrows),
    F12_DEADLINES("f12_deadlines", "Deadlines", Icons.Outlined.EventAvailable),
    F13_COMPLAINT_DRAFT("f13_complaint_draft", "Complaint Draft", Icons.Outlined.EditNote),
    F14_RECEIPT_HASH("f14_receipt_hash", "Receipt Hash", Icons.Outlined.Tag),
    F15_APPEAL_GUIDE("f15_appeal_guide", "Appeal Guide", Icons.Outlined.Gavel),
    F16_CITIZEN_HELP("f16_citizen_help", "Citizen Help", Icons.AutoMirrored.Outlined.HelpOutline),

    // 2. KISAN
    F17_INPUT_CHECK("f17_input_check", "Input Check", Icons.Outlined.Science),
    F18_AGRI_SUBSIDIES("f18_agri_subsidies", "Agri Subsidies", Icons.Outlined.AccountBalanceWallet),
    F19_CROP_DOCTOR("f19_crop_doctor", "Crop Doctor", Icons.Outlined.Eco),
    F20_CROP_DAMAGE("f20_crop_damage", "Crop Damage", Icons.Outlined.Cloud),
    F21_MANDI_RATES("f21_mandi_rates", "Mandi Rates", Icons.Outlined.Storefront),
    F22_WEATHER_ADVISORY("f22_weather_advisory", "Weather Advisory", Icons.Outlined.WbSunny),
    F23_CROP_CALENDAR("f23_crop_calendar", "Crop Calendar", Icons.Outlined.CalendarMonth),
    F24_FERTILIZER_GUIDE("f24_fertilizer_guide", "Fertilizer Guide", Icons.Outlined.Spa),
    F25_SEED_VERIFY("f25_seed_verify", "Seed Verify", Icons.Outlined.Verified),
    F26_SUBSIDY_VOUCHER("f26_subsidy_voucher", "Subsidy Voucher", Icons.AutoMirrored.Outlined.ReceiptLong),
    F27_PEST_ALERT("f27_pest_alert", "Pest Alert", Icons.Outlined.BugReport),
    F28_IRRIGATION_TIP("f28_irrigation_tip", "Irrigation Tip", Icons.Outlined.WaterDrop),
    F29_HARVEST_GUIDE("f29_harvest_guide", "Harvest Guide", Icons.Outlined.Grass),
    F30_MANDI_CALC("f30_mandi_calc", "Mandi Calc", Icons.Outlined.Calculate),
    F31_SOIL_TIP("f31_soil_tip", "Soil Tip", Icons.Outlined.Inventory2),
    F32_KISAN_HELP("f32_kisan_help", "Kisan Help", Icons.AutoMirrored.Outlined.HelpOutline),

    // 3. VAULT & SAFETY
    F33_BIOMETRIC_VAULT("f33_biometric_vault", "Biometric Vault", Icons.Outlined.Lock),
    F34_SCAM_SHIELD("f34_scam_shield", "Scam Shield", Icons.Outlined.GppMaybe),
    F35_LABEL_READER("f35_label_reader", "Label Reader", Icons.Outlined.QrCodeScanner),
    F36_PRIVATE_SPACE("f36_private_space", "Private Space", Icons.Outlined.VisibilityOff),
    F37_CNIC_CARD("f37_cnic_card", "CNIC Card", Icons.Outlined.Badge),
    F38_VOUCHER_LOCK("f38_voucher_lock", "Voucher Lock", Icons.Outlined.Security),
    F39_EXPIRY_ALERT("f39_expiry_alert", "Expiry Alert", Icons.Outlined.NotificationsActive),
    F40_BATCH_CHECK("f40_batch_check", "Batch Check", Icons.AutoMirrored.Outlined.FactCheck),
    F41_QR_VERIFY("f41_qr_verify", "QR Verify", Icons.Outlined.QrCode),
    F42_FAKE_SMS_ALERT("f42_fake_sms_alert", "Fake SMS Alert", Icons.Outlined.SmsFailed),
    F43_SAFETY_GUIDE("f43_safety_guide", "Safety Guide", Icons.Outlined.Policy),

    // 4. TOOLS & HELP
    F44_REMINDERS("f44_reminders", "Reminders", Icons.Outlined.Alarm),
    F45_ASSISTED_MODE("f45_assisted_mode", "Assisted Mode", Icons.Outlined.Group),
    F46_SUBMISSION_TRACKER("f46_submission_tracker", "Status Tracker", Icons.Outlined.Sync),
    F47_SETTINGS_PRIVACY("f47_settings_privacy", "Settings & Privacy", Icons.Outlined.Settings),
    F48_LANGUAGE_PACKS("f48_language_packs", "Language Packs", Icons.Outlined.Language),
    F49_VOICE_HELP("f49_voice_help", "Voice Help", Icons.Outlined.RecordVoiceOver),
    F50_SYNC_QUEUE("f50_sync_queue", "Sync Queue", Icons.Outlined.Sync),
    F51_CONSENT_CONTROL("f51_consent_control", "Consent Control", Icons.Outlined.VerifiedUser),
    F52_DATA_EXPORT("f52_data_export", "Data Export", Icons.Outlined.Download),
    F53_DATA_DELETE("f53_data_delete", "Data Delete", Icons.Outlined.DeleteForever),
    F54_APP_INFO("f54_app_info", "App Info", Icons.Outlined.Info)
}

private enum class HomeSection {
    CITIZEN,
    KISAN,
    VAULT_SAFETY,
    TOOLS_HELP
}

private fun speechRecognitionLocale(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU,
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> "ur-PK"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-PK"
}

private fun greetingFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.SINDHI -> "اسلام عليڪم"
    else -> "السلام علیکم"
}

private fun eAwaamTitleFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "ای عوام · E-AWAM"
    LanguageTag.PUNJABI -> "ای عوام · پنجابی"
    LanguageTag.SARAIKI -> "ای عوام · سرائیکی"
    LanguageTag.SINDHI -> "اي عوام · سنڌي"
    LanguageTag.PASHTO -> "ای عوام · پښتو"
}

private fun bannerTextFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "آپ کے سامنے چار حصے ہیں: شہری، کسان، حفاظت اور مدد۔ بولیں یا کسی بٹن کو دبائیں۔"
    LanguageTag.PUNJABI -> "تہاڈے سامنے چار حصے نیں: شہری، کسان، حفاظت تے مدد۔ بولو یا کسے بٹن نوں دباؤ۔"
    LanguageTag.SARAIKI -> "تہاڈے سامنے چار حصے ہن: شہری، کسان، حفاظت تے مدد۔ بولو یا کسی بٹن کوں دباؤ۔"
    LanguageTag.SINDHI -> "توهان جي سامهون چار حصا آهن: شهري، ڪسان، حفاظت ۽ مدد. ڳالهايو يا ڪنهن بٽڻ کي دٻايو."
    LanguageTag.PASHTO -> "ستاسو مخکې څلور برخې دي: ښاریز، بزګر، حفاظت او مرسته. ووایاست یا تڼی کیکاږئ."
}

private fun sectionTitleFor(section: HomeSection, lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> when (section) {
        HomeSection.CITIZEN -> "شہری خدمات"
        HomeSection.KISAN -> "کسان خدمات"
        HomeSection.VAULT_SAFETY -> "حفاظت اور والٹ"
        HomeSection.TOOLS_HELP -> "مدد اور ترتیبات"
    }
    LanguageTag.PUNJABI -> when (section) {
        HomeSection.CITIZEN -> "شہری سہولتاں"
        HomeSection.KISAN -> "کسان سہولتاں"
        HomeSection.VAULT_SAFETY -> "حفاظت تے والٹ"
        HomeSection.TOOLS_HELP -> "مدد تے ترتیباں"
    }
    LanguageTag.SARAIKI -> when (section) {
        HomeSection.CITIZEN -> "شہری سہولتاں"
        HomeSection.KISAN -> "کسان سہولتاں"
        HomeSection.VAULT_SAFETY -> "حفاظت تے والٹ"
        HomeSection.TOOLS_HELP -> "مدد تے ترتیباں"
    }
    LanguageTag.SINDHI -> when (section) {
        HomeSection.CITIZEN -> "شهري سهولتون"
        HomeSection.KISAN -> "ڪسان سهولتون"
        HomeSection.VAULT_SAFETY -> "حفاظت ۽ والٽ"
        HomeSection.TOOLS_HELP -> "مدد ۽ سيٽنگون"
    }
    LanguageTag.PASHTO -> when (section) {
        HomeSection.CITIZEN -> "د ښاریزو خدمتونه"
        HomeSection.KISAN -> "د بزګرانو خدمتونه"
        HomeSection.VAULT_SAFETY -> "حفاظت او والټ"
        HomeSection.TOOLS_HELP -> "مرسته او ترتیبات"
    }
}

private fun featureTitleFor(item: HomeFeatureItem, lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> when (item) {
        HomeFeatureItem.F01_SERVICE_GUIDES -> "خدمات رہنما"
        HomeFeatureItem.F02_DYNAMIC_FORMS -> "ڈائنامک فارم"
        HomeFeatureItem.F03_ELIGIBILITY_CHECK -> "اہلیت جانچ"
        HomeFeatureItem.F04_ENTITLEMENTS -> "حقوق و اسکیمیں"
        HomeFeatureItem.F05_OFFLINE_COMPLAINTS -> "آف لائن شکایت"
        HomeFeatureItem.F06_EVIDENCE_KIT -> "ثبوت کٹ"
        HomeFeatureItem.F07_LEDGER_VERIFY -> "ریکارڈ تصدیق"
        HomeFeatureItem.F08_DOC_CHECKLIST -> "دستاویز فہرست"
        HomeFeatureItem.F09_VOICE_FORM_FILL -> "آوازی فارم"
        HomeFeatureItem.F10_GUIDE_AUDIO -> "رہنما آڈیو"
        HomeFeatureItem.F11_SCHEME_COMPARE -> "اسکیم موازنہ"
        HomeFeatureItem.F12_DEADLINES -> "آخری تاریخیں"
        HomeFeatureItem.F13_COMPLAINT_DRAFT -> "شکایت مسودہ"
        HomeFeatureItem.F14_RECEIPT_HASH -> "رسید کوڈ"
        HomeFeatureItem.F15_APPEAL_GUIDE -> "اپیل رہنما"
        HomeFeatureItem.F16_CITIZEN_HELP -> "شہری مدد"

        HomeFeatureItem.F17_INPUT_CHECK -> "کھاد و بیج جانچ"
        HomeFeatureItem.F18_AGRI_SUBSIDIES -> "زرعی سبسڈی"
        HomeFeatureItem.F19_CROP_DOCTOR -> "فصل ڈاکٹر"
        HomeFeatureItem.F20_CROP_DAMAGE -> "نقصان کا ثبوت"
        HomeFeatureItem.F21_MANDI_RATES -> "منڈی نرخ"
        HomeFeatureItem.F22_WEATHER_ADVISORY -> "موسم رہنما"
        HomeFeatureItem.F23_CROP_CALENDAR -> "فصل کیلنڈر"
        HomeFeatureItem.F24_FERTILIZER_GUIDE -> "کھاد رہنما"
        HomeFeatureItem.F25_SEED_VERIFY -> "بیج تصدیق"
        HomeFeatureItem.F26_SUBSIDY_VOUCHER -> "سبسڈی واؤچر"
        HomeFeatureItem.F27_PEST_ALERT -> "کیڑا الرٹ"
        HomeFeatureItem.F28_IRRIGATION_TIP -> "آبپاشی مشورہ"
        HomeFeatureItem.F29_HARVEST_GUIDE -> "کٹائی رہنما"
        HomeFeatureItem.F30_MANDI_CALC -> "منڈی حساب"
        HomeFeatureItem.F31_SOIL_TIP -> "مٹی مشورہ"
        HomeFeatureItem.F32_KISAN_HELP -> "کسان مدد"

        HomeFeatureItem.F33_BIOMETRIC_VAULT -> "محفوظ والٹ"
        HomeFeatureItem.F34_SCAM_SHIELD -> "دھوکہ بچاؤ"
        HomeFeatureItem.F35_LABEL_READER -> "لیبل ریڈر"
        HomeFeatureItem.F36_PRIVATE_SPACE -> "ذاتی جگہ"
        HomeFeatureItem.F37_CNIC_CARD -> "شناختی کارڈ"
        HomeFeatureItem.F38_VOUCHER_LOCK -> "واؤچر لاک"
        HomeFeatureItem.F39_EXPIRY_ALERT -> "ختم تاریخ الرٹ"
        HomeFeatureItem.F40_BATCH_CHECK -> "بیچ جانچ"
        HomeFeatureItem.F41_QR_VERIFY -> "کیو آر تصدیق"
        HomeFeatureItem.F42_FAKE_SMS_ALERT -> "جعلی پیغام الرٹ"
        HomeFeatureItem.F43_SAFETY_GUIDE -> "حفاظتی رہنما"

        HomeFeatureItem.F44_REMINDERS -> "یاد دہانی"
        HomeFeatureItem.F45_ASSISTED_MODE -> "مددگار موڈ"
        HomeFeatureItem.F46_SUBMISSION_TRACKER -> "درخواست ٹریکر"
        HomeFeatureItem.F47_SETTINGS_PRIVACY -> "ترتیبات و رازداری"
        HomeFeatureItem.F48_LANGUAGE_PACKS -> "زبان پیک"
        HomeFeatureItem.F49_VOICE_HELP -> "آوازی مدد"
        HomeFeatureItem.F50_SYNC_QUEUE -> "ہم آہنگی قطار"
        HomeFeatureItem.F51_CONSENT_CONTROL -> "اجازت کنٹرول"
        HomeFeatureItem.F52_DATA_EXPORT -> "ڈیٹا برآمد"
        HomeFeatureItem.F53_DATA_DELETE -> "ڈیٹا حذف"
        HomeFeatureItem.F54_APP_INFO -> "ایپ معلومات"
    }
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> when (item) {
        HomeFeatureItem.F01_SERVICE_GUIDES -> "خدمات رہنما"
        HomeFeatureItem.F02_DYNAMIC_FORMS -> "ڈائنامک فارم"
        HomeFeatureItem.F03_ELIGIBILITY_CHECK -> "اہلیت جانچ"
        HomeFeatureItem.F04_ENTITLEMENTS -> "حقوق تے اسکیماں"
        HomeFeatureItem.F05_OFFLINE_COMPLAINTS -> "آف لائن شکایت"
        HomeFeatureItem.F06_EVIDENCE_KIT -> "ثبوت کٹ"
        HomeFeatureItem.F07_LEDGER_VERIFY -> "ریکارڈ تصدیق"
        HomeFeatureItem.F08_DOC_CHECKLIST -> "کاغذات فہرست"
        HomeFeatureItem.F09_VOICE_FORM_FILL -> "آوازی فارم"
        HomeFeatureItem.F10_GUIDE_AUDIO -> "رہنما آڈیو"
        HomeFeatureItem.F11_SCHEME_COMPARE -> "اسکیم موازنہ"
        HomeFeatureItem.F12_DEADLINES -> "آخری تاریخاں"
        HomeFeatureItem.F13_COMPLAINT_DRAFT -> "شکایت مسودہ"
        HomeFeatureItem.F14_RECEIPT_HASH -> "رسید کوڈ"
        HomeFeatureItem.F15_APPEAL_GUIDE -> "اپیل رہنما"
        HomeFeatureItem.F16_CITIZEN_HELP -> "شہری مدد"

        HomeFeatureItem.F17_INPUT_CHECK -> "کھاد دی جانچ"
        HomeFeatureItem.F18_AGRI_SUBSIDIES -> "زرعی سبسڈی"
        HomeFeatureItem.F19_CROP_DOCTOR -> "فصل ڈاکٹر"
        HomeFeatureItem.F20_CROP_DAMAGE -> "نقصان دا ثبوت"
        HomeFeatureItem.F21_MANDI_RATES -> "منڈی نرخ"
        HomeFeatureItem.F22_WEATHER_ADVISORY -> "موسم رہنما"
        HomeFeatureItem.F23_CROP_CALENDAR -> "فصل کیلنڈر"
        HomeFeatureItem.F24_FERTILIZER_GUIDE -> "کھاد رہنما"
        HomeFeatureItem.F25_SEED_VERIFY -> "بیج تصدیق"
        HomeFeatureItem.F26_SUBSIDY_VOUCHER -> "سبسڈی واؤچر"
        HomeFeatureItem.F27_PEST_ALERT -> "کیڑا الرٹ"
        HomeFeatureItem.F28_IRRIGATION_TIP -> "پانی مشورہ"
        HomeFeatureItem.F29_HARVEST_GUIDE -> "کٹائی رہنما"
        HomeFeatureItem.F30_MANDI_CALC -> "منڈی حساب"
        HomeFeatureItem.F31_SOIL_TIP -> "مٹی مشورہ"
        HomeFeatureItem.F32_KISAN_HELP -> "کسان مدد"

        HomeFeatureItem.F33_BIOMETRIC_VAULT -> "محفوظ والٹ"
        HomeFeatureItem.F34_SCAM_SHIELD -> "دھوکہ بچاؤ"
        HomeFeatureItem.F35_LABEL_READER -> "لیبل ریڈر"
        HomeFeatureItem.F36_PRIVATE_SPACE -> "ذاتی تھاں"
        HomeFeatureItem.F37_CNIC_CARD -> "شناختی کارڈ"
        HomeFeatureItem.F38_VOUCHER_LOCK -> "واؤچر لاک"
        HomeFeatureItem.F39_EXPIRY_ALERT -> "ختم تاریخ الرٹ"
        HomeFeatureItem.F40_BATCH_CHECK -> "بیچ جانچ"
        HomeFeatureItem.F41_QR_VERIFY -> "کیو آر تصدیق"
        HomeFeatureItem.F42_FAKE_SMS_ALERT -> "جعلی پیغام الرٹ"
        HomeFeatureItem.F43_SAFETY_GUIDE -> "حفاظتی رہنما"

        HomeFeatureItem.F44_REMINDERS -> "یاد دہانی"
        HomeFeatureItem.F45_ASSISTED_MODE -> "مددگار موڈ"
        HomeFeatureItem.F46_SUBMISSION_TRACKER -> "درخواست ٹریکر"
        HomeFeatureItem.F47_SETTINGS_PRIVACY -> "ترتیباں تے رازداری"
        HomeFeatureItem.F48_LANGUAGE_PACKS -> "زبان پیک"
        HomeFeatureItem.F49_VOICE_HELP -> "آوازی مدد"
        HomeFeatureItem.F50_SYNC_QUEUE -> "ہم آہنگی قطار"
        HomeFeatureItem.F51_CONSENT_CONTROL -> "اجازت کنٹرول"
        HomeFeatureItem.F52_DATA_EXPORT -> "ڈیٹا برآمد"
        HomeFeatureItem.F53_DATA_DELETE -> "ڈیٹا حذف"
        HomeFeatureItem.F54_APP_INFO -> "ایپ معلومات"
    }
    LanguageTag.SINDHI -> when (item) {
        HomeFeatureItem.F01_SERVICE_GUIDES -> "خدمتون رهنما"
        HomeFeatureItem.F02_DYNAMIC_FORMS -> "ڊائنامڪ فارم"
        HomeFeatureItem.F03_ELIGIBILITY_CHECK -> "اهليت جانچ"
        HomeFeatureItem.F04_ENTITLEMENTS -> "حق ۽ اسڪيمون"
        HomeFeatureItem.F05_OFFLINE_COMPLAINTS -> "آف لائن شڪايت"
        HomeFeatureItem.F06_EVIDENCE_KIT -> "ثبوت ڪٽ"
        HomeFeatureItem.F07_LEDGER_VERIFY -> "رڪارڊ تصديق"
        HomeFeatureItem.F08_DOC_CHECKLIST -> "دستاويز فهرست"
        HomeFeatureItem.F09_VOICE_FORM_FILL -> "آوازي فارم"
        HomeFeatureItem.F10_GUIDE_AUDIO -> "رهنما آڊيو"
        HomeFeatureItem.F11_SCHEME_COMPARE -> "اسڪيم مقابلو"
        HomeFeatureItem.F12_DEADLINES -> "آخري تاريخون"
        HomeFeatureItem.F13_COMPLAINT_DRAFT -> "شڪايت مسودو"
        HomeFeatureItem.F14_RECEIPT_HASH -> "رسيد ڪوڊ"
        HomeFeatureItem.F15_APPEAL_GUIDE -> "اپيل رهنما"
        HomeFeatureItem.F16_CITIZEN_HELP -> "شهري مدد"

        HomeFeatureItem.F17_INPUT_CHECK -> "ڀاڻ جي جانچ"
        HomeFeatureItem.F18_AGRI_SUBSIDIES -> "زرعي سبسڊي"
        HomeFeatureItem.F19_CROP_DOCTOR -> "فصل ڊاڪٽر"
        HomeFeatureItem.F20_CROP_DAMAGE -> "نقصان جو ثبوت"
        HomeFeatureItem.F21_MANDI_RATES -> "منڊي اگهه"
        HomeFeatureItem.F22_WEATHER_ADVISORY -> "موسم رهنما"
        HomeFeatureItem.F23_CROP_CALENDAR -> "فصل ڪئلينڊر"
        HomeFeatureItem.F24_FERTILIZER_GUIDE -> "ڀاڻ رهنما"
        HomeFeatureItem.F25_SEED_VERIFY -> "ٻج تصديق"
        HomeFeatureItem.F26_SUBSIDY_VOUCHER -> "سبسڊي واؤچر"
        HomeFeatureItem.F27_PEST_ALERT -> "جيت الرٽ"
        HomeFeatureItem.F28_IRRIGATION_TIP -> "آبپاشي صلاح"
        HomeFeatureItem.F29_HARVEST_GUIDE -> "لاباري رهنما"
        HomeFeatureItem.F30_MANDI_CALC -> "منڊي حساب"
        HomeFeatureItem.F31_SOIL_TIP -> "مٽي صلاح"
        HomeFeatureItem.F32_KISAN_HELP -> "ڪسان مدد"

        HomeFeatureItem.F33_BIOMETRIC_VAULT -> "محفوظ والٽ"
        HomeFeatureItem.F34_SCAM_SHIELD -> "دوکي کان بچاءُ"
        HomeFeatureItem.F35_LABEL_READER -> "ليبل ريڊر"
        HomeFeatureItem.F36_PRIVATE_SPACE -> "ذاتي جاءِ"
        HomeFeatureItem.F37_CNIC_CARD -> "سڃاڻپ ڪارڊ"
        HomeFeatureItem.F38_VOUCHER_LOCK -> "واؤچر لاڪ"
        HomeFeatureItem.F39_EXPIRY_ALERT -> "ختم تاريخ الرٽ"
        HomeFeatureItem.F40_BATCH_CHECK -> "بيچ جانچ"
        HomeFeatureItem.F41_QR_VERIFY -> "ڪيو آر تصديق"
        HomeFeatureItem.F42_FAKE_SMS_ALERT -> "ڪوڙو پيغام الرٽ"
        HomeFeatureItem.F43_SAFETY_GUIDE -> "حفاظتي رهنما"

        HomeFeatureItem.F44_REMINDERS -> "ياد ڏياريندڙ"
        HomeFeatureItem.F45_ASSISTED_MODE -> "مددگار موڊ"
        HomeFeatureItem.F46_SUBMISSION_TRACKER -> "درخواست ٽريڪر"
        HomeFeatureItem.F47_SETTINGS_PRIVACY -> "سيٽنگون ۽ رازداري"
        HomeFeatureItem.F48_LANGUAGE_PACKS -> "ٻولي پيڪ"
        HomeFeatureItem.F49_VOICE_HELP -> "آوازي مدد"
        HomeFeatureItem.F50_SYNC_QUEUE -> "هم آهنگي قطار"
        HomeFeatureItem.F51_CONSENT_CONTROL -> "اجازت ڪنٽرول"
        HomeFeatureItem.F52_DATA_EXPORT -> "ڊيٽا برآمد"
        HomeFeatureItem.F53_DATA_DELETE -> "ڊيٽا ختم"
        HomeFeatureItem.F54_APP_INFO -> "ايپ معلومات"
    }
    LanguageTag.PASHTO -> when (item) {
        HomeFeatureItem.F01_SERVICE_GUIDES -> "خدمتون لارښود"
        HomeFeatureItem.F02_DYNAMIC_FORMS -> "ډینامیک فورم"
        HomeFeatureItem.F03_ELIGIBILITY_CHECK -> "وړتیا کتنه"
        HomeFeatureItem.F04_ENTITLEMENTS -> "حقونه او سکیمونه"
        HomeFeatureItem.F05_OFFLINE_COMPLAINTS -> "آف لاین شکایت"
        HomeFeatureItem.F06_EVIDENCE_KIT -> "ثبوت کټ"
        HomeFeatureItem.F07_LEDGER_VERIFY -> "ریکارډ تصدیق"
        HomeFeatureItem.F08_DOC_CHECKLIST -> "د اسنادو لړ"
        HomeFeatureItem.F09_VOICE_FORM_FILL -> "غږیز فورم"
        HomeFeatureItem.F10_GUIDE_AUDIO -> "لارښود آډیو"
        HomeFeatureItem.F11_SCHEME_COMPARE -> "سکیم پرتله"
        HomeFeatureItem.F12_DEADLINES -> "وروستۍ نېټې"
        HomeFeatureItem.F13_COMPLAINT_DRAFT -> "شکایت مسوده"
        HomeFeatureItem.F14_RECEIPT_HASH -> "رسید کوډ"
        HomeFeatureItem.F15_APPEAL_GUIDE -> "اپیل لارښود"
        HomeFeatureItem.F16_CITIZEN_HELP -> "ښاریز مرسته"

        HomeFeatureItem.F17_INPUT_CHECK -> "د سرې کتنه"
        HomeFeatureItem.F18_AGRI_SUBSIDIES -> "کرنیزه سبسډي"
        HomeFeatureItem.F19_CROP_DOCTOR -> "د فصل ډاکټر"
        HomeFeatureItem.F20_CROP_DAMAGE -> "د زیان ثبوت"
        HomeFeatureItem.F21_MANDI_RATES -> "د منډۍ نرخونه"
        HomeFeatureItem.F22_WEATHER_ADVISORY -> "د هوا لارښود"
        HomeFeatureItem.F23_CROP_CALENDAR -> "د فصل کلیزه"
        HomeFeatureItem.F24_FERTILIZER_GUIDE -> "د سرې لارښود"
        HomeFeatureItem.F25_SEED_VERIFY -> "د تخم تصدیق"
        HomeFeatureItem.F26_SUBSIDY_VOUCHER -> "سبسډي واؤچر"
        HomeFeatureItem.F27_PEST_ALERT -> "آفت خبرتیا"
        HomeFeatureItem.F28_IRRIGATION_TIP -> "خړوبولو لارښود"
        HomeFeatureItem.F29_HARVEST_GUIDE -> "د حاصل لارښود"
        HomeFeatureItem.F30_MANDI_CALC -> "د منډۍ حساب"
        HomeFeatureItem.F31_SOIL_TIP -> "د خاورې لارښود"
        HomeFeatureItem.F32_KISAN_HELP -> "د بزګر مرسته"

        HomeFeatureItem.F33_BIOMETRIC_VAULT -> "خوندي والټ"
        HomeFeatureItem.F34_SCAM_SHIELD -> "د دوکې مخنیوی"
        HomeFeatureItem.F35_LABEL_READER -> "لیبل لوستونکی"
        HomeFeatureItem.F36_PRIVATE_SPACE -> "شخصي برخه"
        HomeFeatureItem.F37_CNIC_CARD -> "تذکره کارډ"
        HomeFeatureItem.F38_VOUCHER_LOCK -> "واؤچر لاک"
        HomeFeatureItem.F39_EXPIRY_ALERT -> "ختم نېټه خبرتیا"
        HomeFeatureItem.F40_BATCH_CHECK -> "بچ کتنه"
        HomeFeatureItem.F41_QR_VERIFY -> "QR تصدیق"
        HomeFeatureItem.F42_FAKE_SMS_ALERT -> "جعلي پیغام خبرتیا"
        HomeFeatureItem.F43_SAFETY_GUIDE -> "خوندیتوب لارښود"

        HomeFeatureItem.F44_REMINDERS -> "یادونه"
        HomeFeatureItem.F45_ASSISTED_MODE -> "مرستندویه حالت"
        HomeFeatureItem.F46_SUBMISSION_TRACKER -> "د غوښتنلیک تعقیب"
        HomeFeatureItem.F47_SETTINGS_PRIVACY -> "ترتیبات او محرمیت"
        HomeFeatureItem.F48_LANGUAGE_PACKS -> "ژبې کڅوړې"
        HomeFeatureItem.F49_VOICE_HELP -> "غږیزه مرسته"
        HomeFeatureItem.F50_SYNC_QUEUE -> "همغږۍ لیکه"
        HomeFeatureItem.F51_CONSENT_CONTROL -> "اجازې کنټرول"
        HomeFeatureItem.F52_DATA_EXPORT -> "ډاټا صادرول"
        HomeFeatureItem.F53_DATA_DELETE -> "ډاټا ړنګول"
        HomeFeatureItem.F54_APP_INFO -> "ایپ معلومات"
    }
}

private fun offlineFooterFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "آف لائن بھی چلتی ہے"
    LanguageTag.PUNJABI -> "آف لائن وی چلدی اے"
    LanguageTag.SARAIKI -> "آف لائن وی چلدی اے"
    LanguageTag.SINDHI -> "آف لائن به هلي ٿي"
    LanguageTag.PASHTO -> "په آف لاین کې هم کار کوي"
}

private fun micPromptFor(lang: LanguageTag): String = bannerTextFor(lang)

private fun micListenPromptFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "سن رہا ہوں... کسی بھی سہولت کا نام یا کمانڈ بولیں"
    LanguageTag.PUNJABI -> "سن رہیا واں... کسے وی سہولت دا ناں یا کمانڈ بولو"
    LanguageTag.SARAIKI -> "سنڑدا پیا ہاں... کسی وی سہولت دا ناں یا کمانڈ بولو"
    LanguageTag.SINDHI -> "ٻڌي رهيو آهيان... ڪنهن به سهولت جو نالو يا حڪم ڳالهايو"
    LanguageTag.PASHTO -> "اورم... د هرې اسانتیا نوم یا امر ووایاست"
}

private fun notUnderstoodPromptFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "بات سمجھ نہیں آئی، دوبارہ بولیں یا نیچے بٹن دبائیں"
    LanguageTag.PUNJABI -> "گل سمجھ نہیں آئی، مڑ بولو یا ہیٹھاں بٹن دباؤ"
    LanguageTag.SARAIKI -> "گالھ سمجھ کائنی آئی، ول بولو یا تلے بٹن دباؤ"
    LanguageTag.SINDHI -> "ڳالهه سمجهه ۾ نه آئي، ٻيهر ڳالهايو يا هيٺ بٽڻ دٻايو"
    LanguageTag.PASHTO -> "خبره پوه نه شوم، بیا ووایاست یا لاندې تڼی کیکاږئ"
}

private fun askAgainPromptFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "مائیک دبا کر نیا سوال یا کمانڈ بولیں"
    LanguageTag.PUNJABI -> "مائیک دبا کے نواں سوال یا کمانڈ بولو"
    LanguageTag.SARAIKI -> "مائیک دبا تے نواں سوال یا کمانڈ بولو"
    LanguageTag.SINDHI -> "مائيڪ دٻائي نئون سوال يا حڪم ڳالهايو"
    LanguageTag.PASHTO -> "مائیک کیکاږئ او نوی سوال یا امر ووایاست"
}

private fun openPageButtonTextFor(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU -> "صفحہ دیکھیں"
    LanguageTag.PUNJABI -> "صفحہ ویکھو"
    LanguageTag.SARAIKI -> "صفحہ ڈیکھو"
    LanguageTag.SINDHI -> "صفحو ڏسو"
    LanguageTag.PASHTO -> "پاڼه وګورئ"
}

private fun samplePromptsFor(lang: LanguageTag): List<Pair<String, String>> = when (lang) {
    LanguageTag.PUNJABI -> listOf(
        "فصل ڈاکٹر کھولیں" to "فصل ڈاکٹر کھولو",
        "منڈی نرخ ویکھو" to "منڈی نرخ ویکھو",
        "گندم دا ریٹ" to "گندم دا ریٹ کی اے",
        "کھاد رہنما" to "کھاد رہنما کھولو",
        "بینظیر 10500" to "بینظیر دے پیسے کدوں آون گے",
        "محفوظ والٹ" to "محفوظ والٹ کھولو",
        "شکایت کرو" to "آف لائن شکایت کھولو",
        "واپس جاؤ" to "واپس جاؤ"
    )
    LanguageTag.SARAIKI -> listOf(
        "فصل ڈاکٹر ڈیکھو" to "فصل ڈاکٹر کھولو",
        "منڈی نرخ ڈیکھو" to "منڈی نرخ ڈیکھو",
        "گندم دا ریٹ" to "گندم دا ریٹ کیا ہے",
        "کھاد رہنما" to "کھاد رہنما کھولو",
        "بینظیر 10500" to "بینظیر دے پیسے کڈھاں آسن",
        "محفوظ والٹ" to "محفوظ والٹ کھولو",
        "شکایت درج" to "آف لائن شکایت کھولو",
        "واپس جاؤ" to "واپس جاؤ"
    )
    LanguageTag.SINDHI -> listOf(
        "فصل ڊاڪٽر کوليو" to "فصل ڊاڪٽر کوليو",
        "منڊي اگهه ڏسو" to "منڊي اگهه ڏسو",
        "ڪڻڪ جو اگهه" to "ڪڻڪ جو اگهه ڇا آهي",
        "ڀاڻ رهنما" to "ڀاڻ رهنما کوليو",
        "بينظير 10500" to "بينظير جا پئسا ڪڏهن ايندا",
        "محفوظ والٽ" to "محفوظ والٽ کوليو",
        "شڪايت کوليو" to "آف لائن شڪايت کوليو",
        "واپس وڃو" to "واپس وڃو"
    )
    LanguageTag.PASHTO -> listOf(
        "د فصل ډاکټر پرانیزئ" to "د فصل ډاکټر پرانیزئ",
        "د منډۍ نرخونه" to "د منډۍ نرخونه وګورئ",
        "د غنمو نرخ" to "د غنمو نرخ څومره دی",
        "د سرې لارښود" to "د سرې لارښود پرانیزئ",
        "بې نظیر 10500" to "د بې نظیر پیسې کله راځي",
        "خوندي والټ" to "خوندي والټ پرانیزئ",
        "شکایت پرانیزئ" to "آف لاین شکایت پرانیزئ",
        "بیرته لاړ شئ" to "بیرته لاړ شئ"
    )
    LanguageTag.URDU -> listOf(
        "فصل ڈاکٹر کھولیں" to "فصل کا ڈاکٹر کھولیں",
        "منڈی بھاؤ کھولیں" to "منڈی کے بھاؤ دکھاؤ",
        "گندم کا ریٹ" to "گندم کا ریٹ کیا ہے",
        "کھاد گائیڈ کھولیں" to "کھاد گائیڈ کھولیں",
        "بینظیر 10500" to "بینظیر کے پیسے کب آئیں گے",
        "والٹ کھولیں" to "محفوظ والٹ کھولیں",
        "شکایت درج" to "آف لائن شکایت کھولیں",
        "واپس جاؤ" to "واپس جاؤ"
    )
}

@Composable
fun HomeScreen(
    onNavigateTo: (String) -> Unit,
    onNavigateBack: () -> Unit = {},
    onPlayBannerAudio: () -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    onLanguageChange: (LanguageTag) -> Unit = {},
    autoSpeakOnEnter: Boolean = false,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val voicePrompt = remember(selectedLanguage) { micPromptFor(selectedLanguage) }

    var isNavigating by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var showVoiceSheetOverlay by remember { mutableStateOf(false) }
    var heardSpokenText by remember { mutableStateOf<String?>(null) }
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }
    var activeVoiceResult by remember { mutableStateOf<VoiceBrainResult?>(null) }
    var lastSpokenAnswer by remember { mutableStateOf<String?>(null) }

    val ownsTts = ttsHelper == null && !isPreview
    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context = context)
    }

    val currentLanguageState by rememberUpdatedState(selectedLanguage)
    val currentOnNavigateTo by rememberUpdatedState(onNavigateTo)
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnLanguageChange by rememberUpdatedState(onLanguageChange)

    fun speakText(text: String, utteranceId: String, recordHistory: Boolean = true) {
        if (text.isBlank()) return
        if (recordHistory) {
            lastSpokenAnswer = text
        }
        if (isPreview) return
        activeTts?.stop()
        activeTts?.speak(
            text = text,
            lang = currentLanguageState,
            utteranceId = utteranceId
        )
    }

    fun closeVoiceOverlay() {
        isListening = false
        showVoiceSheetOverlay = false
        heardSpokenText = null
        voiceStatusMessage = null
        activeVoiceResult = null
    }

    fun navigateImmediately(route: String) {
        if (route.isBlank()) return
        isNavigating = true
        closeVoiceOverlay()
        currentOnNavigateTo(route)
        isNavigating = false
    }

    fun executeAppControl(command: AppControlCommand, spokenFallback: String) {
        val lang = currentLanguageState
        when (command) {
            AppControlCommand.GO_BACK -> {
                closeVoiceOverlay()
                currentOnNavigateBack()
            }
            AppControlCommand.CLOSE_OVERLAY -> {
                closeVoiceOverlay()
            }
            AppControlCommand.REPEAT_LAST -> {
                val toRepeat = lastSpokenAnswer ?: spokenFallback
                voiceStatusMessage = toRepeat
                speakText(toRepeat, "HOME_REPEAT_${lang.name}", recordHistory = false)
            }
            AppControlCommand.SCROLL_DOWN -> {
                closeVoiceOverlay()
                coroutineScope.launch {
                    val target = (scrollState.value + 650).coerceAtMost(scrollState.maxValue)
                    scrollState.animateScrollTo(target)
                }
            }
            AppControlCommand.SCROLL_UP -> {
                closeVoiceOverlay()
                coroutineScope.launch {
                    val target = (scrollState.value - 650).coerceAtLeast(0)
                    scrollState.animateScrollTo(target)
                }
            }
            AppControlCommand.GO_HOME -> {
                closeVoiceOverlay()
                coroutineScope.launch {
                    scrollState.animateScrollTo(0)
                }
            }
            AppControlCommand.NONE -> Unit
        }
    }

    fun processVoiceQuery(rawText: String) {
        if (rawText.isBlank()) return
        val lang = currentLanguageState
        isListening = false
        heardSpokenText = rawText
        val result = EawamVoiceBrain.processQuery(rawText, lang)
        activeVoiceResult = result
        voiceStatusMessage = result.spokenAnswer

        when (result.actionType) {
            VoiceActionType.APP_CONTROL -> {
                val cmd = result.controlCommand
                speakText(
                    result.spokenAnswer,
                    "HOME_CTRL_${cmd.name}_${lang.name}",
                    recordHistory = cmd != AppControlCommand.REPEAT_LAST
                )
                executeAppControl(cmd, result.spokenAnswer)
                return
            }
            VoiceActionType.CHANGE_LANGUAGE -> {
                val targetLang = result.newLanguage ?: lang
                if (isPreview) {
                    currentOnLanguageChange(targetLang)
                } else {
                    activeTts?.stop()
                    activeTts?.speak(
                        text = result.spokenAnswer,
                        lang = targetLang,
                        utteranceId = "HOME_LANG_${rawText.hashCode()}_${targetLang.name}"
                    )
                    lastSpokenAnswer = result.spokenAnswer
                    currentOnLanguageChange(targetLang)
                }
                return
            }
            else -> {
                speakText(
                    result.spokenAnswer,
                    "HOME_VOICE_BRAIN_${rawText.hashCode()}_${lang.name}"
                )
            }
        }

        if (result.targetRoute != null && result.targetRoute.isNotBlank()) {
            navigateImmediately(result.targetRoute)
        }
    }

    fun speakAndNavigate(item: HomeFeatureItem) {
        if (isNavigating) return
        val lang = currentLanguageState
        val phrase = featureTitleFor(item, lang)
        if (isPreview) {
            currentOnNavigateTo(item.route)
            return
        }
        isListening = false
        speakText(phrase, "HOME_ITEM_${item.name}_${lang.name}")
        navigateImmediately(item.route)
    }

    val currentProcessVoiceQuery by rememberUpdatedState(::processVoiceQuery)
    val currentSpeakText by rememberUpdatedState(::speakText)

    val speechHelper = remember(context, isPreview, selectedLanguage) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = speechRecognitionLocale(selectedLanguage),
                onReady = {
                    isListening = true
                    showVoiceSheetOverlay = true
                    voiceStatusMessage = micListenPromptFor(selectedLanguage)
                },
                onBeginningOfSpeech = {
                    isListening = true
                    showVoiceSheetOverlay = true
                },
                onEndOfSpeech = {
                    isListening = false
                },
                onError = { _ ->
                    val lang = currentLanguageState
                    isListening = false
                    val fallbackText = heardSpokenText.orEmpty()
                    if (fallbackText.isNotBlank()) {
                        currentProcessVoiceQuery(fallbackText)
                    } else {
                        val retryMsg = notUnderstoodPromptFor(lang)
                        voiceStatusMessage = retryMsg
                        currentSpeakText(retryMsg, "HOME_MIC_RETRY_${lang.name}", false)
                    }
                },
                onResults = { spokenText ->
                    val lang = currentLanguageState
                    isListening = false
                    val finalText = spokenText.ifBlank { heardSpokenText.orEmpty() }
                    if (finalText.isBlank()) {
                        val retryMsg = notUnderstoodPromptFor(lang)
                        voiceStatusMessage = retryMsg
                        currentSpeakText(retryMsg, "HOME_MIC_EMPTY_${lang.name}", false)
                        return@SpeechHelper
                    }
                    currentProcessVoiceQuery(finalText)
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        heardSpokenText = partial
                    }
                }
            )
        }
    }

    DisposableEffect(speechHelper, isPreview) {
        onDispose {
            if (!isPreview) {
                speechHelper?.release()
            }
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val lang = currentLanguageState
        isListening = false
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenMatches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = spokenMatches?.firstOrNull().orEmpty()
            if (spokenText.isNotBlank()) {
                heardSpokenText = spokenText
                currentProcessVoiceQuery(spokenText)
            } else {
                val retryMsg = notUnderstoodPromptFor(lang)
                voiceStatusMessage = retryMsg
                currentSpeakText(retryMsg, "HOME_MIC_EMPTY_${lang.name}", false)
            }
        } else if (heardSpokenText.isNullOrBlank()) {
            val retryMsg = notUnderstoodPromptFor(lang)
            voiceStatusMessage = retryMsg
            currentSpeakText(retryMsg, "HOME_MIC_CANCEL_${lang.name}", false)
        }
    }

    fun startNativeSpeechInput() {
        if (isPreview || isNavigating) return
        val lang = currentLanguageState
        activeTts?.stop()
        activeVoiceResult = null
        showVoiceSheetOverlay = true
        isListening = true
        heardSpokenText = null
        voiceStatusMessage = micListenPromptFor(lang)

        if (speechHelper != null) {
            try {
                speechHelper.startListening()
            } catch (_: Exception) {
                try {
                    val systemIntent = SpeechHelper.createSystemSpeechIntent(context, speechRecognitionLocale(lang))
                    systemSpeechLauncher.launch(systemIntent)
                } catch (_: Exception) {
                    isListening = false
                    val retryMsg = notUnderstoodPromptFor(lang)
                    voiceStatusMessage = retryMsg
                    speakText(retryMsg, "HOME_MIC_ERR_${lang.name}", recordHistory = false)
                }
            }
        } else {
            try {
                val systemIntent = SpeechHelper.createSystemSpeechIntent(context, speechRecognitionLocale(lang))
                systemSpeechLauncher.launch(systemIntent)
            } catch (_: Exception) {
                isListening = false
                val retryMsg = notUnderstoodPromptFor(lang)
                voiceStatusMessage = retryMsg
                speakText(retryMsg, "HOME_MIC_UNAVAIL_${lang.name}", recordHistory = false)
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val lang = currentLanguageState
        if (granted) {
            startNativeSpeechInput()
        } else {
            val retryMsg = notUnderstoodPromptFor(lang)
            showVoiceSheetOverlay = true
            isListening = false
            voiceStatusMessage = retryMsg
            speakText(retryMsg, "HOME_MIC_PERM_DENIED_${lang.name}", recordHistory = false)
        }
    }

    fun handleMicClick() {
        if (isPreview || isNavigating) return
        if (showVoiceSheetOverlay && isListening) {
            closeVoiceOverlay()
            return
        }
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasAudioPermission) {
            startNativeSpeechInput()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(activeTts, ownsTts, isNavigating) {
        onDispose {
            if (ownsTts) {
                if (!isNavigating) {
                    activeTts?.shutdown()
                }
            } else if (!isNavigating) {
                activeTts?.stop()
            }
        }
    }

    LaunchedEffect(autoSpeakOnEnter, isPreview) {
        if (!isPreview && autoSpeakOnEnter) {
            activeTts?.speak(
                text = voicePrompt,
                lang = selectedLanguage,
                utteranceId = "HOME_AUTO_${selectedLanguage.name}"
            )
        }
    }

    HomeScreenContent(
        scrollState = scrollState,
        selectedLanguage = selectedLanguage,
        isListening = isListening,
        showVoiceSheetOverlay = showVoiceSheetOverlay,
        heardSpokenText = heardSpokenText,
        voiceStatusMessage = voiceStatusMessage,
        activeVoiceResult = activeVoiceResult,
        onCloseVoiceOverlay = { closeVoiceOverlay() },
        onRetryVoiceInput = { startNativeSpeechInput() },
        onProcessVoiceQuery = { processVoiceQuery(it) },
        onReplayVoiceResult = {
            activeVoiceResult?.let { res ->
                speakText(
                    res.spokenAnswer,
                    "HOME_VOICE_REPLAY_${res.query.hashCode()}_${currentLanguageState.name}",
                    recordHistory = false
                )
            }
        },
        onNavigateToRoute = { route ->
            navigateImmediately(route)
        },
        onMicClick = { handleMicClick() },
        onBannerClick = {
            speakText(voicePrompt, "HOME_BANNER_${currentLanguageState.name}")
            onPlayBannerAudio()
        },
        onSectionAudioClick = { section ->
            speakText(
                sectionTitleFor(section, currentLanguageState),
                "HOME_SEC_${section.name}_${currentLanguageState.name}"
            )
        },
        onFeatureClick = { item ->
            speakAndNavigate(item)
        }
    )
}

@Composable
private fun HomeScreenContent(
    scrollState: androidx.compose.foundation.ScrollState = rememberScrollState(),
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    isListening: Boolean = false,
    showVoiceSheetOverlay: Boolean = false,
    heardSpokenText: String? = null,
    voiceStatusMessage: String? = null,
    activeVoiceResult: VoiceBrainResult? = null,
    onCloseVoiceOverlay: () -> Unit = {},
    onRetryVoiceInput: () -> Unit = {},
    onProcessVoiceQuery: (String) -> Unit = {},
    onReplayVoiceResult: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {},
    onMicClick: () -> Unit,
    onBannerClick: () -> Unit,
    onSectionAudioClick: (HomeSection) -> Unit,
    onFeatureClick: (HomeFeatureItem) -> Unit
) {
    val citizenItems = listOf(
        HomeFeatureItem.F01_SERVICE_GUIDES,
        HomeFeatureItem.F02_DYNAMIC_FORMS,
        HomeFeatureItem.F03_ELIGIBILITY_CHECK,
        HomeFeatureItem.F04_ENTITLEMENTS,
        HomeFeatureItem.F05_OFFLINE_COMPLAINTS,
        HomeFeatureItem.F06_EVIDENCE_KIT,
        HomeFeatureItem.F07_LEDGER_VERIFY,
        HomeFeatureItem.F08_DOC_CHECKLIST,
        HomeFeatureItem.F09_VOICE_FORM_FILL,
        HomeFeatureItem.F10_GUIDE_AUDIO,
        HomeFeatureItem.F11_SCHEME_COMPARE,
        HomeFeatureItem.F12_DEADLINES,
        HomeFeatureItem.F13_COMPLAINT_DRAFT,
        HomeFeatureItem.F14_RECEIPT_HASH,
        HomeFeatureItem.F15_APPEAL_GUIDE,
        HomeFeatureItem.F16_CITIZEN_HELP
    )

    val kisanItems = listOf(
        HomeFeatureItem.F17_INPUT_CHECK,
        HomeFeatureItem.F18_AGRI_SUBSIDIES,
        HomeFeatureItem.F19_CROP_DOCTOR,
        HomeFeatureItem.F20_CROP_DAMAGE,
        HomeFeatureItem.F21_MANDI_RATES,
        HomeFeatureItem.F22_WEATHER_ADVISORY,
        HomeFeatureItem.F23_CROP_CALENDAR,
        HomeFeatureItem.F24_FERTILIZER_GUIDE,
        HomeFeatureItem.F25_SEED_VERIFY,
        HomeFeatureItem.F26_SUBSIDY_VOUCHER,
        HomeFeatureItem.F27_PEST_ALERT,
        HomeFeatureItem.F28_IRRIGATION_TIP,
        HomeFeatureItem.F29_HARVEST_GUIDE,
        HomeFeatureItem.F30_MANDI_CALC,
        HomeFeatureItem.F31_SOIL_TIP,
        HomeFeatureItem.F32_KISAN_HELP
    )

    val vaultSafetyItems = listOf(
        HomeFeatureItem.F33_BIOMETRIC_VAULT,
        HomeFeatureItem.F34_SCAM_SHIELD,
        HomeFeatureItem.F35_LABEL_READER,
        HomeFeatureItem.F36_PRIVATE_SPACE,
        HomeFeatureItem.F37_CNIC_CARD,
        HomeFeatureItem.F38_VOUCHER_LOCK,
        HomeFeatureItem.F39_EXPIRY_ALERT,
        HomeFeatureItem.F40_BATCH_CHECK,
        HomeFeatureItem.F41_QR_VERIFY,
        HomeFeatureItem.F42_FAKE_SMS_ALERT,
        HomeFeatureItem.F43_SAFETY_GUIDE
    )

    val toolsHelpItems = listOf(
        HomeFeatureItem.F44_REMINDERS,
        HomeFeatureItem.F45_ASSISTED_MODE,
        HomeFeatureItem.F46_SUBMISSION_TRACKER,
        HomeFeatureItem.F47_SETTINGS_PRIVACY,
        HomeFeatureItem.F48_LANGUAGE_PACKS,
        HomeFeatureItem.F49_VOICE_HELP,
        HomeFeatureItem.F50_SYNC_QUEUE,
        HomeFeatureItem.F51_CONSENT_CONTROL,
        HomeFeatureItem.F52_DATA_EXPORT,
        HomeFeatureItem.F53_DATA_DELETE,
        HomeFeatureItem.F54_APP_INFO
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = ScreenBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HeaderGreen)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = eAwaamTitleFor(selectedLanguage),
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${greetingFor(selectedLanguage)} · E-Awam",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ScreenBg)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                color = if (isListening) CitizenTitleBlue else HeaderGreen,
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = "Mic Input",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = offlineFooterFor(selectedLanguage),
                            fontSize = 14.sp,
                            color = Color(0xFF38543B),
                            fontWeight = FontWeight.Medium,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = HeaderGreen,
                            modifier = Modifier.size(18.dp)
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
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onBannerClick),
                    colors = CardDefaults.cardColors(containerColor = BannerBg),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = bannerTextFor(selectedLanguage),
                                modifier = Modifier.weight(1f),
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = DarkText,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(HeaderGreen)
                                    .clickable(onClick = onBannerClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Play Instructions",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
                FeatureSectionBlock(
                    section = HomeSection.CITIZEN,
                    englishTag = "CITIZEN",
                    titleColor = CitizenTitleBlue,
                    cardBg = CitizenCardBg,
                    cardBorder = CitizenCardBorder,
                    items = citizenItems,
                    selectedLanguage = selectedLanguage,
                    onAudioClick = { onSectionAudioClick(HomeSection.CITIZEN) },
                    onFeatureClick = onFeatureClick
                )
                FeatureSectionBlock(
                    section = HomeSection.KISAN,
                    englishTag = "KISAN",
                    titleColor = KisanTitleGreen,
                    cardBg = KisanCardBg,
                    cardBorder = KisanCardBorder,
                    items = kisanItems,
                    selectedLanguage = selectedLanguage,
                    onAudioClick = { onSectionAudioClick(HomeSection.KISAN) },
                    onFeatureClick = onFeatureClick
                )
                FeatureSectionBlock(
                    section = HomeSection.VAULT_SAFETY,
                    englishTag = "VAULT & SAFETY",
                    titleColor = VaultTitleAmber,
                    cardBg = VaultCardBg,
                    cardBorder = VaultCardBorder,
                    items = vaultSafetyItems,
                    selectedLanguage = selectedLanguage,
                    onAudioClick = { onSectionAudioClick(HomeSection.VAULT_SAFETY) },
                    onFeatureClick = onFeatureClick
                )
                FeatureSectionBlock(
                    section = HomeSection.TOOLS_HELP,
                    englishTag = "TOOLS & HELP",
                    titleColor = ToolsTitleTeal,
                    cardBg = ToolsCardBg,
                    cardBorder = ToolsCardBorder,
                    items = toolsHelpItems,
                    selectedLanguage = selectedLanguage,
                    onAudioClick = { onSectionAudioClick(HomeSection.TOOLS_HELP) },
                    onFeatureClick = onFeatureClick
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        if (showVoiceSheetOverlay) {
            VoiceListeningBottomOverlay(
                selectedLanguage = selectedLanguage,
                isListening = isListening,
                heardSpokenText = heardSpokenText,
                statusText = voiceStatusMessage ?: micListenPromptFor(selectedLanguage),
                activeVoiceResult = activeVoiceResult,
                onClose = onCloseVoiceOverlay,
                onRetry = onRetryVoiceInput,
                onProcessQuery = onProcessVoiceQuery,
                onReplayResult = onReplayVoiceResult,
                onNavigateToRoute = onNavigateToRoute
            )
        }
    }
}

@Composable
private fun FeatureSectionBlock(
    section: HomeSection,
    englishTag: String,
    titleColor: Color,
    cardBg: Color,
    cardBorder: Color,
    items: List<HomeFeatureItem>,
    selectedLanguage: LanguageTag,
    onAudioClick: () -> Unit,
    onFeatureClick: (HomeFeatureItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(cardBg)
                    .clickable(onClick = onAudioClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "$englishTag Audio",
                    tint = titleColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = englishTag,
                fontSize = 11.sp,
                color = MutedText,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = sectionTitleFor(section, selectedLanguage),
                fontSize = 19.sp,
                color = titleColor,
                fontWeight = FontWeight.Bold,
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
        }
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    CategoryGridCard(
                        titleUrdu = featureTitleFor(item, selectedLanguage),
                        titleEnglish = item.englishSubtitle,
                        icon = item.icon,
                        containerColor = cardBg,
                        borderColor = cardBorder,
                        iconTint = titleColor,
                        modifier = Modifier.weight(1f),
                        onClick = { onFeatureClick(item) }
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun VoiceListeningBottomOverlay(
    selectedLanguage: LanguageTag,
    isListening: Boolean,
    heardSpokenText: String?,
    statusText: String,
    activeVoiceResult: VoiceBrainResult?,
    onClose: () -> Unit,
    onRetry: () -> Unit,
    onProcessQuery: (String) -> Unit,
    onReplayResult: () -> Unit,
    onNavigateToRoute: (String) -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening) 1.12f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micScale"
    )

    val friendlySamplePrompts = remember(selectedLanguage) { samplePromptsFor(selectedLanguage) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimColor)
            .clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .clickable(enabled = false, onClick = {}),
            color = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD0D7D1))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = DarkText
                        )
                    }
                    Text(
                        text = selectedLanguage.nativeName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            if (isListening) Color(0xFFE53935) else HeaderGreen
                        )
                        .clickable {
                            if (activeVoiceResult != null && !isListening) {
                                onReplayResult()
                            } else {
                                onRetry()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (activeVoiceResult != null && !isListening) {
                            Icons.AutoMirrored.Filled.VolumeUp
                        } else {
                            Icons.Outlined.Mic
                        },
                        contentDescription = "Mic Voice",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (activeVoiceResult != null) {
                    if (!heardSpokenText.isNullOrBlank()) {
                        Text(
                            text = "“$heardSpokenText”",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = CitizenTitleBlue,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Text(
                        text = activeVoiceResult.spokenAnswer,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    if (activeVoiceResult.targetRoute != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { onNavigateToRoute(activeVoiceResult.targetRoute) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CitizenTitleBlue),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = activeVoiceResult.actionButtonText ?: openPageButtonTextFor(selectedLanguage),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = askAgainPromptFor(selectedLanguage),
                        fontSize = 13.sp,
                        color = HeaderGreen,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onRetry() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                } else {
                    Text(
                        text = if (isListening) micListenPromptFor(selectedLanguage) else statusText,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    if (!heardSpokenText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "“$heardSpokenText”",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = CitizenTitleBlue,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        friendlySamplePrompts.forEach { (label, query) ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onProcessQuery(query) },
                                color = Color(0xFFF3F7F3),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, Color(0xFFD3E2D3))
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    color = Color(0xFF1B5E20),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    titleUrdu: String,
    titleEnglish: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp)

    Card(
        modifier = modifier
            .height(98.dp)
            .clip(cardShape)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = cardShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = titleEnglish,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = titleUrdu,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = titleEnglish,
                fontSize = 11.sp,
                color = MutedText,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Home Screen Multi-Lang Voice Fixed")
@Composable
private fun HomeScreenPreview() {
    HomeScreenContent(
        onMicClick = {},
        onBannerClick = {},
        onSectionAudioClick = {},
        onFeatureClick = {}
    )
}