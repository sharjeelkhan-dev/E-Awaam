package com.sharjeel.e_awaam.ui.kisan

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.SpeechHelper
import com.sharjeel.e_awaam.util.TtsHelper
import java.util.Locale

private val KisanGreen = Color(0xFF1E5E24)
private val KisanLightBg = Color(0xFFF5F8F5)
private val BannerBg = Color(0xFFE6EFE5)
private val CardBg = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFE2E8E3)
private val SoftChipBg = Color(0xFFF0F6EF)
private val StepperBtnBg = Color(0xFFF3F5F4)
private val RadioInactiveBorder = Color(0xFFC7CFD8)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF636B64)
private val NeutralIconGray = Color(0xFF9AA2AC)
private val SuccessGreen = Color(0xFF2E7D32)
private val SuccessBg = Color(0xFFE8F5E9)
private val DeductionRed = Color(0xFFD32F2F)
private val DeductionBg = Color(0xFFFDECEC)
private val DeductionBorder = Color(0xFFE57373)
private val VoiceBlue = Color(0xFF1565C0)
private val VoiceBlueHalo = Color(0xFFE8F1FB)
private val VoiceCloseBg = Color(0xFFF1F3F6)
private val VoiceOutlineBorder = Color(0xFFD0D7DE)

private const val SCREEN_TITLE = "زرعی سبسڈی"
private const val SCREEN_SUBTITLE = "Agri Subsidies & Voucher"
private const val AGENT_WELCOME_GUIDE =
    " پہلے اپنی سبسڈی چنیں، پھر ڈیلر کو واؤچر دکھائیں، اور آخر میں بتائیں کہ پورے پیسے ملے یا کم۔"

private data class SubsidySchemeItem(
    val id: String,
    val title: String,
    val amount: Long,
    val summary: String,
    val badge: String,
    val voucherCode: String,
    val icon: ImageVector
)

private fun formatPkr(amount: Long): String = String.format(Locale.US, "%,d", amount)

private fun formatRs(amount: Long): String = "Rs ${formatPkr(amount)}"

private val urduOnesAndTens = mapOf(
    1L to "ایک",
    2L to "دو",
    3L to "تین",
    4L to "چار",
    5L to "پانچ",
    6L to "چھ",
    7L to "سات",
    8L to "آٹھ",
    9L to "نو",
    10L to "دس",
    11L to "گیارہ",
    12L to "بارہ",
    13L to "تیرہ",
    14L to "چودہ",
    15L to "پندرہ",
    16L to "سولہ",
    17L to "سترہ",
    18L to "اٹھارہ",
    19L to "انیس",
    20L to "بیس",
    21L to "اکیس",
    22L to "بائیس",
    23L to "تئیس",
    24L to "چوبیس",
    25L to "پچیس",
    26L to "چھبیس",
    27L to "ستائیس",
    28L to "اٹھائیس",
    29L to "انتیس",
    30L to "تیس",
    35L to "پینتیس",
    40L to "چالیس",
    45L to "پینتالیس",
    50L to "پچاس",
    55L to "پچپن",
    60L to "ساٹھ",
    65L to "پینسٹھ",
    70L to "ستر",
    75L to "پچھتر",
    80L to "اسی",
    85L to "پچاسی",
    90L to "نوے",
    95L to "پچانوے"
)

private fun urduSubHundred(value: Long): String {
    if (value == 0L) return ""
    urduOnesAndTens[value]?.let { return it }
    val tens = (value / 10L) * 10L
    val ones = value % 10L
    val tensWord = urduOnesAndTens[tens] ?: tens.toString()
    val onesWord = urduOnesAndTens[ones] ?: ones.toString()
    return if (ones == 0L) tensWord else "$tensWord $onesWord"
}

private fun urduUnderHundredThousand(value: Long): String {
    if (value == 0L) return "صفر"
    val parts = mutableListOf<String>()

    val thousands = value / 1000L
    if (thousands > 0L) {
        val thousandWords = when (thousands) {
            1L -> "ایک ہزار"
            2L -> "دو ہزار"
            3L -> "تین ہزار"
            4L -> "چار ہزار"
            5L -> "پانچ ہزار"
            6L -> "چھ ہزار"
            7L -> "سات ہزار"
            8L -> "آٹھ ہزار"
            9L -> "نو ہزار"
            else -> "${urduSubHundred(thousands)} ہزار"
        }
        parts += thousandWords
    }

    val remainderAfterThousand = value % 1000L
    val hundreds = remainderAfterThousand / 100L
    if (hundreds > 0L) {
        val hundredWords = when (hundreds) {
            1L -> "ایک سو"
            2L -> "دو سو"
            3L -> "تین سو"
            4L -> "چار سو"
            5L -> "پانچ سو"
            6L -> "چھ سو"
            7L -> "سات سو"
            8L -> "آٹھ سو"
            9L -> "نو سو"
            else -> "$hundreds سو"
        }
        parts += hundredWords
    }

    val tensAndOnes = remainderAfterThousand % 100L
    if (tensAndOnes > 0L) {
        parts += urduSubHundred(tensAndOnes)
    }

    return parts.joinToString(" ")
}

private fun spokenAmountText(amount: Long, language: LanguageTag): String {
    val safeAmount = amount.coerceAtLeast(0L)
    if (safeAmount == 0L) {
        return if (language == LanguageTag.URDU) "صفر روپے" else "0 روپے"
    }
    if (language != LanguageTag.URDU) {
        return "${formatPkr(safeAmount)} روپے"
    }
    if (safeAmount >= 100_000L) {
        val lakhs = safeAmount / 100_000L
        val rem = safeAmount % 100_000L
        val lakhPrefix = if (lakhs == 1L) "ایک لاکھ" else "${urduUnderHundredThousand(lakhs)} لاکھ"
        return if (rem == 0L) "$lakhPrefix روپے" else "$lakhPrefix ${urduUnderHundredThousand(rem)} روپے"
    }
    return "${urduUnderHundredThousand(safeAmount)} روپے"
}

private fun extractSpokenAmount(spoken: String): Long? {
    val normalized = spoken.trim()
    if (normalized.isEmpty()) return null

    val digitMapped = buildString {
        for (ch in normalized) {
            when (ch) {
                in '۰'..'۹' -> append('0' + (ch - '۰'))
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                else -> append(ch)
            }
        }
    }

    val numberMatches = Regex("""\d[\d,]*""").findAll(digitMapped)
        .mapNotNull { it.value.replace(",", "").toLongOrNull() }
        .toList()

    var total = 0L
    var current = 0L
    var matchedAnyWord = false

    val tokens = digitMapped
        .replace("روپے", " ")
        .replace("روپیہ", " ")
        .replace("کم", " ")
        .replace("ملے", " ")
        .split(Regex("""\s+"""))
        .filter { it.isNotBlank() }

    if (digitMapped.contains("ساڑھے")) {
        matchedAnyWord = true
        current += 500L
    }

    for (token in tokens) {
        val numToken = token.toLongOrNull()
        if (numToken != null) {
            matchedAnyWord = true
            total += numToken
            continue
        }

        val wordVal = when (token) {
            "ایک", "اک", "one" -> 1L
            "دو", "two" -> 2L
            "تین", "three" -> 3L
            "چار", "four" -> 4L
            "پانچ", "five" -> 5L
            "چھ", "six" -> 6L
            "سات", "seven" -> 7L
            "آٹھ", "eight" -> 8L
            "نو", "nine" -> 9L
            "دس", "ten" -> 10L
            "گیارہ" -> 11L
            "بارہ" -> 12L
            "تیرہ" -> 13L
            "چودہ" -> 14L
            "پندرہ" -> 15L
            "سولہ" -> 16L
            "سترہ" -> 17L
            "اٹھارہ" -> 18L
            "انیس" -> 19L
            "بیس", "twenty" -> 20L
            "تیس", "thirty" -> 30L
            "چالیس", "forty" -> 40L
            "پچاس", "fifty" -> 50L
            "ساٹھ", "sixty" -> 60L
            "ستر", "seventy" -> 70L
            "اسی", "eighty" -> 80L
            "نوے", "ninety" -> 90L
            else -> null
        }

        if (wordVal != null) {
            matchedAnyWord = true
            current += wordVal
            continue
        }

        when (token) {
            "سو", "hundred" -> {
                matchedAnyWord = true
                val base = if (current == 0L) 1L else current
                total += base * 100L
                current = 0L
            }
            "ہزار", "thousand" -> {
                matchedAnyWord = true
                val base = if (current == 0L) 1L else current
                total += base * 1000L
                current = 0L
            }
        }
    }

    total += current
    if (matchedAnyWord && total > 0L) return total
    return numberMatches.maxOrNull()
}

@Composable
private fun HeadingWithAudio(
    title: String,
    speechText: String,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = DarkText,
    fontSize: Int = 17
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .semantics { role = Role.Button }
            .clickable { onSpeak(speechText) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Bold,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(textDirection = TextDirection.Rtl)
        )
        Icon(
            imageVector = Icons.Filled.VolumeUp,
            contentDescription = "سنیں",
            tint = KisanGreen,
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomVoiceAmountSheet(
    isListening: Boolean,
    spokenPreview: String,
    statusText: String,
    onToggleListen: () -> Unit,
    onRetryListen: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = CardBg,
            contentColor = DarkText,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .size(width = 40.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(VoiceOutlineBorder)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(VoiceCloseBg)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "بند کریں",
                            tint = DarkText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = statusText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        textAlign = TextAlign.End,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(VoiceBlueHalo)
                        .clickable { onToggleListen() },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(VoiceBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isListening) "روکیں" else "مائیک",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "بولیں: رقم بتائیں (مثلاً 500 کم)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VoiceBlue,
                        textAlign = TextAlign.Center,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                    Text(
                        text = spokenPreview.ifBlank { "سن رہا ہے..." },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = MutedText,
                        textAlign = TextAlign.Center,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, VoiceOutlineBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = CardBg)
                    ) {
                        Text(
                            text = "بند کریں",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }

                    Button(
                        onClick = onRetryListen,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VoiceBlue)
                    ) {
                        Text(
                            text = "دوبارہ بولیں",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentAndDeductionSection(
    schemeTitle: String,
    expectedAmount: String,
    receivedAmount: String,
    onReceivedAmountChange: (String) -> Unit,
    isLessMoneyMode: Boolean,
    onLessMoneyModeChange: (Boolean) -> Unit,
    onSpeak: (String) -> Unit,
    onStartVoiceAmountInput: () -> Unit,
    amountWords: (Long) -> String,
    onNavigateTo: (String) -> Unit,
    isPreview: Boolean,
    activeTts: TtsHelper?
) {
    val exp = expectedAmount.toLongOrNull() ?: 0L
    val rec = receivedAmount.toLongOrNull() ?: 0L
    val diff = exp - rec

    val isShortSelected = isLessMoneyMode || diff > 0L
    val isFullSelected = !isShortSelected

    val detailedResultAndEvidenceSpeech = when {
        diff > 0L ->
            "رقم میں کمی پائی گئی۔ $schemeTitle میں مقررہ رقم ${amountWords(exp)} تھی، آپ کو ${amountWords(rec)} ملے، اور ${amountWords(diff)} کم ملے ہیں۔ نیچے دیے گئے کٹوتی کا ثبوت بنائیں بٹن کو دبانے سے آپ کٹوتی کا ثبوت اور رسید یا تصویر ریکارڈ کرنے کے مرحلے پر چلے جائیں گے تاکہ آپ کی کم ملی رقم کا ریکارڈ محفوظ ہو سکے۔"
        diff == 0L ->
            "پورے ${amountWords(exp)} مل گئے ہیں۔ کوئی کٹوتی نہیں ہوئی۔"
        else ->
            "${amountWords(-diff)} زیادہ درج ہیں۔"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Question: کیا آپ کو پورے پیسے ملے؟
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HeadingWithAudio(
                title = "کیا آپ کو پورے پیسے ملے؟",
                speechText = "کیا آپ کو پورے پیسے ملے؟ ہاں یا نہیں منتخب کریں۔",
                onSpeak = onSpeak,
                titleColor = DarkText,
                fontSize = 18
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // نہیں، کم ملے
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .semantics { role = Role.Button }
                        .clickable {
                            onLessMoneyModeChange(true)
                            if (diff <= 0L) {
                                val defaultCut = 500L.coerceAtMost(exp)
                                onReceivedAmountChange((exp - defaultCut).coerceAtLeast(0L).toString())
                            }
                            onSpeak("نہیں، کم ملے۔ کتنے پیسے کم ملے؟")
                        },
                    color = if (isShortSelected) DeductionBg else CardBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isShortSelected) 1.5.dp else 1.dp,
                        color = if (isShortSelected) DeductionBorder else CardBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isShortSelected) NeutralIconGray else NeutralIconGray.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PriorityHigh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "نہیں، کم ملے",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isShortSelected) DeductionRed else DarkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }

                // ہاں، پورے ملے
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .semantics { role = Role.Button }
                        .clickable {
                            onLessMoneyModeChange(false)
                            onReceivedAmountChange(exp.toString())
                            onSpeak("ہاں، پورے ${amountWords(exp)} مل گئے۔")
                        },
                    color = if (isFullSelected) SuccessBg else CardBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isFullSelected) 1.5.dp else 1.dp,
                        color = if (isFullSelected) SuccessGreen else CardBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isFullSelected) SuccessGreen else NeutralIconGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "ہاں، پورے ملے",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFullSelected) SuccessGreen else DarkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }
            }
        }

        // کتنے پیسے کم ملے؟ + بول کر بتائیں + Radio List + Stepper + Summary Card
        if (isShortSelected) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "کتنے پیسے کم ملے؟",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    OutlinedButton(
                        onClick = onStartVoiceAmountInput,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, KisanGreen),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = CardBg),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "بول کر بتائیں",
                            tint = KisanGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "بول کر بتائیں",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = KisanGreen,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }

                // Preset Radio Options Card
                val presets = listOf(500L, 1000L, 1500L, 2000L)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        presets.forEachIndexed { index, cut ->
                            val targetRec = (exp - cut).coerceAtLeast(0L)
                            val isRowSelected = diff == cut
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isRowSelected) DeductionBg.copy(alpha = 0.65f) else Color.Transparent)
                                    .clickable {
                                        onLessMoneyModeChange(true)
                                        onReceivedAmountChange(targetRec.toString())
                                        onSpeak("${amountWords(cut)} کم، ملے ${amountWords(targetRec)}")
                                    }
                                    .padding(horizontal = 14.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "ملے ${formatRs(targetRec)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MutedText,
                                    style = TextStyle(textDirection = TextDirection.Ltr)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "کم ${formatRs(cut)}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRowSelected) DarkText else DarkText.copy(alpha = 0.9f),
                                        style = TextStyle(textDirection = TextDirection.Ltr)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (isRowSelected) 2.dp else 1.5.dp,
                                                color = if (isRowSelected) DeductionRed else RadioInactiveBorder,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isRowSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(11.dp)
                                                    .clip(CircleShape)
                                                    .background(DeductionRed)
                                            )
                                        }
                                    }
                                }
                            }

                            if (index < presets.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.8.dp,
                                    color = CardBorder.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }

                // Stepper Bar: [- ]   آپ کو ملے  Rs 4,500   [ +]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(StepperBtnBg)
                                .clickable {
                                    val next = (rec - 500L).coerceAtLeast(0L)
                                    onLessMoneyModeChange(true)
                                    onReceivedAmountChange(next.toString())
                                    onSpeak("آپ کو ملے ${amountWords(next)}")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "کم کریں",
                                tint = DarkText,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "آپ کو ملے",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MutedText,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Text(
                                text = formatRs(rec),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SuccessBg)
                                .clickable {
                                    val next = (rec + 500L).coerceAtMost(exp)
                                    onReceivedAmountChange(next.toString())
                                    if (next >= exp) onLessMoneyModeChange(false)
                                    onSpeak("آپ کو ملے ${amountWords(next)}")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "بڑھائیں",
                                tint = SuccessGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Red Summary Box: رقم میں کمی پائی گئی
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSpeak(detailedResultAndEvidenceSpeech) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (diff > 0L) DeductionBg else SuccessBg
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (diff > 0L) DeductionBorder.copy(alpha = 0.65f) else SuccessGreen.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (diff > 0L) "رقم میں کمی پائی گئی" else "رقم مکمل ہے",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (diff > 0L) DeductionRed else SuccessGreen,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onSpeak(detailedResultAndEvidenceSpeech) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VolumeUp,
                                    contentDescription = "سنیں",
                                    tint = if (diff > 0L) DeductionRed else SuccessGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مقررہ رقم",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MutedText,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Text(
                                text = formatRs(exp),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "آپ کو ملے",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MutedText,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Text(
                                text = formatRs(rec),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        }

                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = if (diff > 0L) DeductionBorder.copy(alpha = 0.5f) else SuccessGreen.copy(alpha = 0.25f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "کم ملی رقم",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Text(
                                text = formatRs(diff.coerceAtLeast(0L)),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (diff > 0L) DeductionRed else SuccessGreen,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        }
                    }
                }

                if (diff > 0L) {
                    Button(
                        onClick = {
                            onSpeak(detailedResultAndEvidenceSpeech)
                            if (!isPreview) {
                                onNavigateTo("evidence_engine")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeductionRed)
                    ) {
                        Text(
                            text = "کٹوتی کا ثبوت بنائیں",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AgriSubsidiesScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null,
    initialShowVoucher: Boolean = false,
    initialReceivedAmount: String = "4500",
    initialIsLessMoneyMode: Boolean = true
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()

    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }

    fun speak(text: String) {
        if (isPreview || text.isBlank()) return
        activeTts?.stop()
        activeTts?.speak(text, selectedLanguage, "AS_${text.hashCode()}")
    }

    fun amountWords(amount: Long): String = spokenAmountText(amount, selectedLanguage)

    val schemes = remember {
        listOf(
            SubsidySchemeItem(
                id = "wheat_dap",
                title = "کھاد سبسڈی",
                amount = 5000L,
                summary = "بیج اور کھاد کی خریداری پر سرکاری مدد",
                badge = "فعال",
                voucherCode = "WHEAT-PK-2026-9812",
                icon = Icons.Default.Agriculture
            ),
            SubsidySchemeItem(
                id = "kisan_card",
                title = "کسان کارڈ کھاد سبسڈی",
                amount = 10500L,
                summary = "کسان کارڈ کے ذریعے کھاد اور بیج کی سہولت",
                badge = "فعال",
                voucherCode = "KISAN-PK-2026-4410",
                icon = Icons.Default.CreditCard
            ),
            SubsidySchemeItem(
                id = "solar_pump",
                title = "سولر ٹیوب ویل سبسڈی",
                amount = 25000L,
                summary = "شمسی توانائی اور پانی پمپ کے لیے قسط",
                badge = "جاری ہے",
                voucherCode = "SOLAR-PK-2026-7731",
                icon = Icons.Default.WbSunny
            )
        )
    }

    var selectedSchemeId by remember { mutableStateOf(schemes.first().id) }
    val selectedScheme = schemes.firstOrNull { it.id == selectedSchemeId } ?: schemes.first()

    var showVoucher by remember { mutableStateOf(initialShowVoucher) }
    var expectedAmount by remember { mutableStateOf("5000") }
    var receivedAmount by remember { mutableStateOf(initialReceivedAmount) }
    var isLessMoneyMode by remember { mutableStateOf(initialIsLessMoneyMode) }

    var showVoiceSheet by remember { mutableStateOf(false) }
    var isVoiceListening by remember { mutableStateOf(false) }
    var spokenTextState by remember { mutableStateOf("") }
    var voiceStatusText by remember { mutableStateOf("سن رہا ہے...") }

    val exp = expectedAmount.toLongOrNull() ?: 0L
    val rec = receivedAmount.toLongOrNull() ?: 0L

    fun guideAgent(message: String) {
        speak(message)
    }

    fun applyDetectedSpokenValue(rawSpoken: String) {
        val detected = extractSpokenAmount(rawSpoken) ?: return
        isLessMoneyMode = true
        val lowerOrRaw = rawSpoken.lowercase(Locale.ROOT)
        val isDeductionPhrase = lowerOrRaw.contains("کم") ||
                lowerOrRaw.contains("کٹا") ||
                lowerOrRaw.contains("کٹے") ||
                lowerOrRaw.contains("less") ||
                lowerOrRaw.contains("cut")

        val newReceived = if (isDeductionPhrase && detected <= exp) {
            (exp - detected).coerceAtLeast(0L)
        } else {
            detected
        }
        receivedAmount = newReceived.toString()
        val cutNow = (exp - newReceived).coerceAtLeast(0L)
        if (cutNow > 0L) {
            guideAgent(
                "آپ نے فرمایا $rawSpoken۔ ${amountWords(cutNow)} کم ملے، ${amountWords(newReceived)} ملے۔"
            )
        } else {
            isLessMoneyMode = false
            guideAgent(
                "آپ نے فرمایا $rawSpoken۔ پورے ${amountWords(newReceived)} مل گئے ہیں۔"
            )
        }
    }

    val currentApplySpoken by rememberUpdatedState(::applyDetectedSpokenValue)

    val recognizerLocaleTag = remember(selectedLanguage) {
        if (selectedLanguage == LanguageTag.URDU) "ur-PK" else "en-US"
    }

    val speechHelper = remember(context, isPreview, recognizerLocaleTag) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = recognizerLocaleTag,
                onReady = {
                    isVoiceListening = true
                    voiceStatusText = "سن رہا ہے..."
                },
                onBeginningOfSpeech = {
                    isVoiceListening = true
                    voiceStatusText = "سن رہا ہے..."
                },
                onEndOfSpeech = {
                    isVoiceListening = false
                    voiceStatusText = "سن رہا ہے..."
                },
                onError = { _ ->
                    isVoiceListening = false
                    voiceStatusText = "روک دیا گیا"
                },
                onResults = { best ->
                    isVoiceListening = false
                    spokenTextState = best
                    if (extractSpokenAmount(best) != null) {
                        currentApplySpoken(best)
                        showVoiceSheet = false
                    } else {
                        voiceStatusText = "دوبارہ بولیں"
                    }
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        spokenTextState = partial
                    }
                }
            )
        }
    }

    DisposableEffect(speechHelper) {
        onDispose {
            speechHelper?.release()
        }
    }

    fun launchBottomSheetRecognizer() {
        if (isPreview) return
        activeTts?.stop()
        spokenTextState = ""
        voiceStatusText = "سن رہا ہے..."
        isVoiceListening = true
        showVoiceSheet = true
        speechHelper?.startListening()
    }

    fun stopBottomSheetRecognizer() {
        if (isPreview) return
        speechHelper?.stop()
        isVoiceListening = false
        voiceStatusText = "روک دیا گیا"
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchBottomSheetRecognizer()
        } else {
            guideAgent("مائیک کی اجازت نہیں ملی۔ نیچے دیے گئے بٹنوں میں سے کم رقم دبائیں۔")
        }
    }

    fun startVoiceAmountInput() {
        if (isPreview) return
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            launchBottomSheetRecognizer()
        } else if (context is Activity) {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            guideAgent("مائیک کی اجازت نہیں ملی۔ نیچے دیے گئے بٹنوں میں سے کم رقم دبائیں۔")
        }
    }

    LaunchedEffect(isPreview) {
        if (!isPreview) {
            speak(AGENT_WELCOME_GUIDE)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(KisanGreen)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = SCREEN_TITLE,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$SCREEN_SUBTITLE · ${selectedLanguage.nativeName}",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(textDirection = TextDirection.Ltr)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .semantics { role = Role.Button }
                            .clickable {
                                if (!isPreview) {
                                    speechHelper?.release()
                                    activeTts?.stop()
                                }
                                onBack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "واپس",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .semantics { role = Role.Button }
                        .clickable { speak(AGENT_WELCOME_GUIDE) },
                    colors = CardDefaults.cardColors(containerColor = BannerBg),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = AGENT_WELCOME_GUIDE,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkText,
                                textAlign = TextAlign.Start,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(KisanGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "سنیں",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "اپنی سبسڈی منتخب کریں",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = KisanGreen,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )

                schemes.forEach { scheme ->
                    val isSelected = scheme.id == selectedSchemeId
                    val schemeGuideSpeech =
                        "آپ نے ${scheme.title} چنی، جس کی رقم ${amountWords(scheme.amount)} ہے۔ اب واؤچر بٹن دبا کر ڈیلر کو دکھائیں یا نیچے بتائیں کہ پورے پیسے ملے یا کم۔"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                val previousCut = (exp - rec).coerceAtLeast(0L)
                                selectedSchemeId = scheme.id
                                expectedAmount = scheme.amount.toString()
                                receivedAmount = if (isLessMoneyMode && previousCut > 0L) {
                                    (scheme.amount - previousCut).coerceAtLeast(0L).toString()
                                } else {
                                    scheme.amount.toString()
                                }
                                guideAgent(schemeGuideSpeech)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFF2F9F1) else CardBg
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) KisanGreen else CardBorder
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) KisanGreen else SoftChipBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = scheme.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else KisanGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HeadingWithAudio(
                                        title = scheme.title,
                                        speechText = schemeGuideSpeech,
                                        onSpeak = ::guideAgent,
                                        titleColor = DarkText,
                                        fontSize = 16,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = SuccessBg,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = scheme.badge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${formatPkr(scheme.amount)} روپے",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KisanGreen
                                )
                                Text(
                                    text = scheme.summary,
                                    fontSize = 13.sp,
                                    color = MutedText,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(SoftChipBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode2,
                                        contentDescription = null,
                                        tint = KisanGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    HeadingWithAudio(
                                        title = "ڈیلر کو دکھانے والا واؤچر",
                                        speechText = "ڈیلر کو دکھانے والا واؤچر۔ ${selectedScheme.title} کی رقم ${amountWords(selectedScheme.amount)} ہے۔ واؤچر دکھانے کے لیے بٹن دبائیں۔",
                                        onSpeak = ::guideAgent,
                                        titleColor = DarkText,
                                        fontSize = 16
                                    )
                                    Text(
                                        text = selectedScheme.title,
                                        fontSize = 12.sp,
                                        color = MutedText
                                    )
                                }
                            }
                            Surface(
                                color = SoftChipBg,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "بغیر انٹرنیٹ",
                                    color = KisanGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "کھاد یا بیج لیتے وقت ڈیلر کو یہ واؤچر دکھائیں۔",
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = MutedText,
                            textAlign = TextAlign.Start
                        )

                        Button(
                            onClick = {
                                val nextState = !showVoucher
                                showVoucher = nextState
                                if (nextState) {
                                    guideAgent(
                                        "${selectedScheme.title} کا واؤچر کھل گیا ہے۔ رقم ${amountWords(selectedScheme.amount)}۔ ڈیلر کو دکھائیں، پھر نیچے بتائیں کہ پورے پیسے ملے یا کم۔"
                                    )
                                } else {
                                    guideAgent("واؤچر بند کر دیا گیا ہے۔ اب نیچے بتائیں کہ پورے پیسے ملے یا کم۔")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = Icons.Default.QrCode2, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (showVoucher) "واؤچر بند کریں" else "آف لائن واؤچر دکھائیں",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }

                        if (showVoucher) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = SuccessBg,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode2,
                                        contentDescription = "QR Code",
                                        tint = KisanGreen,
                                        modifier = Modifier.size(92.dp)
                                    )
                                    Text(
                                        text = "${formatPkr(selectedScheme.amount)} روپے",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = KisanGreen
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "تصدیق شدہ سرکاری واؤچر",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen
                                        )
                                    }
                                    Text(
                                        text = "کوڈ: ${selectedScheme.voucherCode}",
                                        fontSize = 12.sp,
                                        color = MutedText
                                    )
                                }
                            }
                        }
                    }
                }

                PaymentAndDeductionSection(
                    schemeTitle = selectedScheme.title,
                    expectedAmount = expectedAmount,
                    receivedAmount = receivedAmount,
                    onReceivedAmountChange = { receivedAmount = it },
                    isLessMoneyMode = isLessMoneyMode,
                    onLessMoneyModeChange = { isLessMoneyMode = it },
                    onSpeak = ::guideAgent,
                    onStartVoiceAmountInput = ::startVoiceAmountInput,
                    amountWords = ::amountWords,
                    onNavigateTo = onNavigateTo,
                    isPreview = isPreview,
                    activeTts = activeTts
                )
            }
        }

        if (showVoiceSheet) {
            BottomVoiceAmountSheet(
                isListening = isVoiceListening,
                spokenPreview = spokenTextState,
                statusText = voiceStatusText,
                onToggleListen = {
                    if (isVoiceListening) {
                        stopBottomSheetRecognizer()
                    } else {
                        launchBottomSheetRecognizer()
                    }
                },
                onRetryListen = { launchBottomSheetRecognizer() },
                onDismiss = {
                    speechHelper?.stop()
                    isVoiceListening = false
                    showVoiceSheet = false
                }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Agri Subsidies Top Screen")
@Composable
private fun AgriSubsidiesScreenPreview() {
    AgriSubsidiesScreen(onBack = {})
}

@Preview(showBackground = true, name = "Agri Subsidies Payment Section")
@Composable
private fun AgriSubsidiesBottomSectionPreview() {
    var received by remember { mutableStateOf("4500") }
    var lessMode by remember { mutableStateOf(true) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .background(KisanLightBg)
                .padding(16.dp)
        ) {
            PaymentAndDeductionSection(
                schemeTitle = "کھاد سبسڈی",
                expectedAmount = "5000",
                receivedAmount = received,
                onReceivedAmountChange = { received = it },
                isLessMoneyMode = lessMode,
                onLessMoneyModeChange = { lessMode = it },
                onSpeak = {},
                onStartVoiceAmountInput = {},
                amountWords = { amt -> spokenAmountText(amt, LanguageTag.URDU) },
                onNavigateTo = {},
                isPreview = true,
                activeTts = null
            )
        }
    }
}
