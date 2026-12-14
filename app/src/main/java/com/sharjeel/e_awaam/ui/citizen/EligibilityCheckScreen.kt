package com.sharjeel.e_awaam.ui.citizen

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.SpeechHelper
import com.sharjeel.e_awaam.util.TtsHelper

private val EligHeaderBlue = Color(0xFF1361BA)
private val EligScreenBg = Color(0xFFF5F8F5)

private enum class EligibilityVoiceField {
    LAND_SIZE,
    INCOME,
    FAMILY_MEMBERS
}

private data class EligibilityResultItem(
    val scheme: String,
    val eligible: Boolean,
    val reason: String,
    val route: String
)

private fun normalizeArabicIndicDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '\u0660'..'\u0669' -> sb.append(('0'.code + (ch.code - '\u0660'.code)).toChar())
            in '\u06F0'..'\u06F9' -> sb.append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
            '\u066B', '\u066C' -> sb.append('.')
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

private fun filterDigits(input: String): String =
    normalizeArabicIndicDigits(input).filter { it.isDigit() }

private fun filterDecimal(input: String): String {
    val normalized = normalizeArabicIndicDigits(input)
    var dotSeen = false
    val out = StringBuilder()
    for (ch in normalized) {
        when {
            ch.isDigit() -> out.append(ch)
            ch == '.' && !dotSeen -> {
                dotSeen = true
                out.append(ch)
            }
        }
    }
    return out.toString()
}

private fun speechLocaleForEligibility(lang: LanguageTag): String = when (lang) {
    LanguageTag.URDU,
    LanguageTag.PUNJABI,
    LanguageTag.SARAIKI -> "ur-PK"
    LanguageTag.SINDHI -> "sd-PK"
    LanguageTag.PASHTO -> "ps-PK"
}

@Composable
fun EligibilityCheckScreen(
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

    DisposableEffect(activeTts, ttsHelper, isPreview) {
        onDispose {
            if (!isPreview && ttsHelper == null) {
                activeTts?.shutdown()
            }
        }
    }

    var isFarmer by remember { mutableStateOf(false) }
    var landSize by remember { mutableStateOf("") }
    var income by remember { mutableStateOf("") }
    var familyMembers by remember { mutableStateOf("") }
    var showResults by remember { mutableStateOf(false) }
    var activeVoiceField by remember { mutableStateOf<EligibilityVoiceField?>(null) }

    fun speak(text: String) {
        if (text.isBlank() || isPreview) return
        activeTts?.stop()
        activeTts?.speak(text, selectedLanguage, "EC_${text.hashCode()}")
    }

    fun applySpokenValue(field: EligibilityVoiceField?, spoken: String) {
        activeVoiceField = null
        if (field == null) return
        when (field) {
            EligibilityVoiceField.LAND_SIZE -> {
                val parsed = filterDecimal(spoken)
                if (parsed.isNotEmpty()) {
                    landSize = parsed
                    showResults = false
                    speak("زمین کا رقبہ $parsed ایکڑ درج کر دیا گیا ہے۔")
                }
            }
            EligibilityVoiceField.INCOME -> {
                val parsed = filterDigits(spoken)
                if (parsed.isNotEmpty()) {
                    income = parsed
                    showResults = false
                    speak("ماہانہ آمدنی $parsed روپے درج کر دی گئی ہے۔")
                }
            }
            EligibilityVoiceField.FAMILY_MEMBERS -> {
                val parsed = filterDigits(spoken)
                if (parsed.isNotEmpty()) {
                    familyMembers = parsed
                    showResults = false
                    speak("خاندان کے افراد $parsed درج کر دیے گئے ہیں۔")
                }
            }
        }
    }

    val currentApplySpoken by rememberUpdatedState(::applySpokenValue)
    val currentActiveField by rememberUpdatedState(activeVoiceField)
    val currentLanguageState by rememberUpdatedState(selectedLanguage)

    val speechHelper = remember(context, isPreview, selectedLanguage) {
        if (isPreview || !SpeechHelper.isAvailable(context)) {
            null
        } else {
            SpeechHelper(
                context = context,
                languageTag = speechLocaleForEligibility(selectedLanguage),
                onReady = {},
                onBeginningOfSpeech = {},
                onEndOfSpeech = { activeVoiceField = null },
                onError = { _ -> activeVoiceField = null },
                onResults = { spokenText -> currentApplySpoken(currentActiveField, spokenText) },
                onPartialResults = { partial ->
                    val field = currentActiveField ?: return@SpeechHelper
                    if (partial.isNotBlank()) {
                        when (field) {
                            EligibilityVoiceField.LAND_SIZE -> {
                                val p = filterDecimal(partial)
                                if (p.isNotEmpty()) {
                                    landSize = p
                                    showResults = false
                                }
                            }
                            EligibilityVoiceField.INCOME -> {
                                val p = filterDigits(partial)
                                if (p.isNotEmpty()) {
                                    income = p
                                    showResults = false
                                }
                            }
                            EligibilityVoiceField.FAMILY_MEMBERS -> {
                                val p = filterDigits(partial)
                                if (p.isNotEmpty()) {
                                    familyMembers = p
                                    showResults = false
                                }
                            }
                        }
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
        val field = currentActiveField
        activeVoiceField = null
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            currentApplySpoken(field, spoken)
        }
    }

    fun startFieldVoiceInput(field: EligibilityVoiceField) {
        if (isPreview) return
        activeTts?.stop()
        activeVoiceField = field
        val locale = speechLocaleForEligibility(currentLanguageState)
        if (speechHelper != null) {
            try {
                speechHelper.startListening()
            } catch (_: Exception) {
                try {
                    systemSpeechLauncher.launch(SpeechHelper.createSystemSpeechIntent(context, locale))
                } catch (_: Exception) {
                    activeVoiceField = null
                }
            }
        } else {
            try {
                systemSpeechLauncher.launch(SpeechHelper.createSystemSpeechIntent(context, locale))
            } catch (_: Exception) {
                activeVoiceField = null
            }
        }
    }

    var pendingVoiceField by remember { mutableStateOf<EligibilityVoiceField?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val field = pendingVoiceField
        pendingVoiceField = null
        if (granted && field != null) {
            startFieldVoiceInput(field)
        } else {
            activeVoiceField = null
        }
    }

    fun onFieldMicClick(field: EligibilityVoiceField) {
        if (isPreview) return
        if (activeVoiceField == field) {
            activeVoiceField = null
            speechHelper?.stop()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startFieldVoiceInput(field)
        } else {
            pendingVoiceField = field
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val titleText = when (selectedLanguage) {
        LanguageTag.SINDHI -> "اهليت جانچ"
        LanguageTag.PASHTO -> "وړتیا کتنه"
        else -> "اہلیت جانچ"
    }

    val headerSubtitleText = when (selectedLanguage) {
        LanguageTag.URDU -> "اہلیت جانچ · آف لائن تیار"
        LanguageTag.PUNJABI -> "اہلیت جانچ · آف لائن تیار"
        LanguageTag.SARAIKI -> "اہلیت جانچ · آف لائن تیار"
        LanguageTag.SINDHI -> "اهليت جانچ · آف لائن تيار"
        LanguageTag.PASHTO -> "وړتیا کتنه · آف لاین چمتو"
    }

    val bannerSpeakText = when (selectedLanguage) {
        LanguageTag.SINDHI -> "پنهنجي معلومات ڀريو ۽ ڄاڻو ته توهان ڪهڙين سرڪاري اسڪيمن جا اهل آهيو."
        LanguageTag.PASHTO -> "خپل معلومات ډک کړئ او مالوم کړئ چې تاسو د کومو دولتي سکیمونو وړ یاست."
        else -> "اپنی معلومات بھریں اور جانیں کہ آپ کون سی سرکاری اسکیموں کے اہل ہیں۔"
    }

    val eligibleBadge = when (selectedLanguage) {
        LanguageTag.SINDHI -> "اهل"
        LanguageTag.PASHTO -> "وړ"
        else -> "اہل"
    }

    val notEligibleBadge = when (selectedLanguage) {
        LanguageTag.SINDHI -> "نااهل"
        LanguageTag.PASHTO -> "ناوړ"
        else -> "غیر اہل"
    }

    val openSectionText = when (selectedLanguage) {
        LanguageTag.SINDHI -> "لاڳاپيل سيڪشن کوليو ➔"
        LanguageTag.PASHTO -> "اړونده برخه پرانیزئ ➔"
        else -> "متعلقہ سیکشن کھولیں ➔"
    }

    val results = remember(showResults, isFarmer, landSize, income, familyMembers, selectedLanguage) {
        if (!showResults) {
            emptyList()
        } else {
            val monthlyIncome = income.toIntOrNull()
            val acres = landSize.toDoubleOrNull()
            val membersCount = familyMembers.toIntOrNull() ?: 0

            val bispEligible = monthlyIncome == null || monthlyIncome < 50000
            val kisanEligible = isFarmer && (acres != null && acres > 0.0 && acres <= 12.5)
            val sehatEligible = true
            val eduEligible = membersCount > 0

            listOf(
                EligibilityResultItem(
                    scheme = "بینظیر / احساس کفالت",
                    eligible = bispEligible,
                    reason = if (bispEligible) "ماہانہ آمدنی 50,000 روپے سے کم ہے" else "ماہانہ آمدنی حد سے زیادہ ہے",
                    route = "f04_entitlements"
                ),
                EligibilityResultItem(
                    scheme = "کسان کارڈ",
                    eligible = kisanEligible,
                    reason = when {
                        !isFarmer -> "کسان آپشن منتخب نہیں ہے"
                        acres == null || acres <= 0.0 -> "براہ کرم زمین کا درست رقبہ درج کریں"
                        acres <= 12.5 -> "چھوٹے کسان (12.5 ایکڑ تک) اہل ہیں"
                        else -> "رقبہ 12.5 ایکڑ سے زیادہ ہے"
                    },
                    route = "f18_agri_subsidies"
                ),
                EligibilityResultItem(
                    scheme = "صحت کارڈ",
                    eligible = sehatEligible,
                    reason = "رجسٹرڈ خاندان طبی سہولیات کے اہل ہیں",
                    route = "f01_service_guides"
                ),
                EligibilityResultItem(
                    scheme = "تعلیمی وظیفہ",
                    eligible = eduEligible,
                    reason = if (eduEligible) "خاندان کے افراد درج ہیں ($membersCount)" else "خاندان کے افراد کی تعداد درج کریں",
                    route = "f02_dynamic_forms"
                )
            )
        }
    }

    Scaffold(
        containerColor = EligScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EligHeaderBlue)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = titleText,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Text(
                            text = headerSubtitleText,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable {
                                if (!isPreview) {
                                    activeVoiceField = null
                                    speechHelper?.stop()
                                    activeTts?.stop()
                                }
                                onBack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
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
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { speak(bannerSpeakText) },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F1FC)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(EligHeaderBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = bannerSpeakText,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF111812),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "اپنی معلومات درج کریں",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = EligHeaderBlue,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Switch(
                                checked = isFarmer,
                                onCheckedChange = { checked ->
                                    isFarmer = checked
                                    if (!checked) {
                                        landSize = ""
                                    }
                                    showResults = false
                                    speak(if (checked) "جی ہاں، میں کسان ہوں" else "نہیں، میں کسان نہیں ہوں")
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EligHeaderBlue,
                                    checkedBorderColor = EligHeaderBlue,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color(0xFFE0E4E1),
                                    uncheckedBorderColor = Color(0xFF9AA29C)
                                )
                            )
                            Text(
                                text = "کیا آپ کسان ہیں؟",
                                fontSize = 16.sp,
                                color = Color(0xFF111812),
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Start,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                        }
                    }

                    if (isFarmer) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            OutlinedTextField(
                                value = landSize,
                                onValueChange = {
                                    landSize = filterDecimal(it)
                                    showResults = false
                                },
                                label = {
                                    Text(
                                        text = "زمین کا رقبہ (ایکڑ میں)",
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Grass, contentDescription = null, tint = EligHeaderBlue)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { onFieldMicClick(EligibilityVoiceField.LAND_SIZE) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Mic,
                                            contentDescription = "Speak Land Size",
                                            tint = if (activeVoiceField == EligibilityVoiceField.LAND_SIZE) {
                                                Color(0xFFC5221F)
                                            } else {
                                                EligHeaderBlue
                                            }
                                        )
                                    }
                                },
                                textStyle = TextStyle(
                                    textDirection = TextDirection.Rtl,
                                    textAlign = TextAlign.End
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        OutlinedTextField(
                            value = income,
                            onValueChange = {
                                income = filterDigits(it)
                                showResults = false
                            },
                            label = {
                                Text(
                                    text = "ماہانہ آمدنی (روپے میں)",
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = EligHeaderBlue)
                            },
                            trailingIcon = {
                                IconButton(onClick = { onFieldMicClick(EligibilityVoiceField.INCOME) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Mic,
                                        contentDescription = "Speak Monthly Income",
                                        tint = if (activeVoiceField == EligibilityVoiceField.INCOME) {
                                            Color(0xFFC5221F)
                                        } else {
                                            EligHeaderBlue
                                        }
                                    )
                                }
                            },
                            textStyle = TextStyle(
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.End
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        OutlinedTextField(
                            value = familyMembers,
                            onValueChange = {
                                familyMembers = filterDigits(it)
                                showResults = false
                            },
                            label = {
                                Text(
                                    text = "خاندان کے افراد کی تعداد",
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.Group, contentDescription = null, tint = EligHeaderBlue)
                            },
                            trailingIcon = {
                                IconButton(onClick = { onFieldMicClick(EligibilityVoiceField.FAMILY_MEMBERS) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Mic,
                                        contentDescription = "Speak Family Members",
                                        tint = if (activeVoiceField == EligibilityVoiceField.FAMILY_MEMBERS) {
                                            Color(0xFFC5221F)
                                        } else {
                                            EligHeaderBlue
                                        }
                                    )
                                }
                            },
                            textStyle = TextStyle(
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.End
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    Button(
                        onClick = {
                            showResults = true
                            speak("آپ کی اہلیت جانچی جا رہی ہے۔")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EligHeaderBlue),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "اہلیت جانچیں",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Start,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                    }
                }
            }

            if (showResults && results.isNotEmpty()) {
                Text(
                    text = "نتائج",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111812),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )
                results.forEach { result ->
                    val bg = if (result.eligible) Color(0xFFE8F5E9) else Color(0xFFFCE8E6)
                    val iconColor = if (result.eligible) Color(0xFF2E7D32) else Color(0xFFC5221F)
                    val icon = if (result.eligible) Icons.Default.CheckCircle else Icons.Default.Cancel
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                speak(
                                    "${result.scheme}۔ ${if (result.eligible) eligibleBadge else notEligibleBadge}۔ ${result.reason}"
                                )
                            },
                        colors = CardDefaults.cardColors(containerColor = bg),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(28.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = result.scheme,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111812),
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                    Text(
                                        text = result.reason,
                                        fontSize = 13.sp,
                                        color = Color(0xFF4A524B),
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                }
                                Surface(
                                    color = iconColor.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (result.eligible) eligibleBadge else notEligibleBadge,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = iconColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
                                    )
                                }
                            }
                            if (result.eligible) {
                                OutlinedButton(
                                    onClick = {
                                        if (!isPreview) {
                                            activeVoiceField = null
                                            speechHelper?.stop()
                                            activeTts?.stop()
                                        }
                                        onNavigateTo(result.route)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = openSectionText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = iconColor,
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(textDirection = TextDirection.Rtl)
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

@Preview(showBackground = true, showSystemUi = true, name = "Eligibility Check Screen")
@Composable
private fun EligibilityCheckScreenPreview() {
    EligibilityCheckScreen(
        onBack = {},
        onNavigateTo = {},
        selectedLanguage = LanguageTag.URDU
    )
}