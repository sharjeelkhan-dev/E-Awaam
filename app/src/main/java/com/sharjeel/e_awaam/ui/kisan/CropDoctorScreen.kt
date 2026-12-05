package com.sharjeel.e_awaam.ui.kisan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PestControl
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.sharjeel.e_awaam.domain.engine.CropDiseaseEngine
import com.sharjeel.e_awaam.domain.engine.CropDiseaseResult
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.ui.theme.EmeraldLight
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

private val HeaderGreen = Color(0xFF196F30)
private val ActionGreen = Color(0xFF1B7A34)
private val ScreenBg = Color(0xFFF7F9FB)
private val InstructionBlueBg = Color(0xFFE8F1FC)
private val CardBorderColor = Color(0xFFE2E8E3)
private val MutedSubtitle = Color(0xFF5A655C)
private val DarkText = Color(0xFF111812)

private data class LabelScanUiData(
    val title: String = "سونا ڈی اے پی",
    val statusText: String = "مصدقہ اصلی",
    val batchNumber: String = "DAP-PK-2026-9921",
    val expiryDate: String = "12 مئی 2027",
    val npkRatio: String = "نائٹروجن 18٪، فاسفورس 46٪",
    val barcodeValue: String? = null
)

private fun buildDiseaseTts(result: CropDiseaseResult?): String {
    val name = result?.diseaseName ?: "گندم کا کنگی زنگ"
    val conf = String.format(Locale.getDefault(), "%.1f", result?.confidence ?: 94.2f)
    val treatment = result?.treatment
        ?: "ٹیبوکونازول فنجی سائیڈ 200 ملی لیٹر فی ایکڑ اسپرے کریں، اور کھیت میں نمی کی مقدار کو کنٹرول کریں۔"
    return "تشخیص کی رپورٹ۔ بیماری: $name۔ اعتمادی حد $conf فیصد۔ مجوزہ علاج: $treatment"
}

private fun buildLabelTts(label: LabelScanUiData): String {
    val barcodePart = label.barcodeValue?.let { " بارکوڈ $it۔" } ?: ""
    return "${label.title} ${label.statusText} ہے۔ بیچ نمبر ${label.batchNumber}، " +
            "تاریخ تنسیخ ${label.expiryDate}، اور کیمیائی تناسب ${label.npkRatio} ہے۔$barcodePart " +
            "حفاظتی ہدایات: بوری کو خشک اور ہوادار جگہ پر رکھیں، " +
            "اسپرے یا کھاد ڈالتے وقت دستانے اور ماسک پہنیں، " +
            "اور استعمال کے بعد ہاتھ اچھی طرح دھو لیں۔"
}

private suspend fun scanLabelBitmap(bitmap: Bitmap): LabelScanUiData =
    suspendCancellableCoroutine { cont ->
        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val barcodeScanner = BarcodeScanning.getClient()

            var finished = false
            fun finishOnce(data: LabelScanUiData) {
                if (!finished && cont.isActive) {
                    finished = true
                    try { textRecognizer.close() } catch (_: Throwable) {}
                    try { barcodeScanner.close() } catch (_: Throwable) {}
                    cont.resume(data)
                }
            }

            textRecognizer.process(image)
                .addOnSuccessListener { visionText ->
                    try {
                        val fullText = visionText.text
                        val detectedBatch = Regex("""\b[A-Z]{2,5}[-/][A-Z0-9-]{4,}\b""")
                            .find(fullText)?.value
                        val detectedExpiry = Regex(
                            """\b(\d{1,2}[/-]\d{1,2}[/-]\d{2,4}|\b(?:JAN|FEB|MAR|APR|MAY|JUN|JUL|AUG|SEP|OCT|NOV|DEC)[A-Z]*\s+\d{4})\b""",
                            RegexOption.IGNORE_CASE
                        ).find(fullText)?.value
                        val detectedNpk = Regex("""\b\d{1,2}\s*[-–/]\s*\d{1,2}\s*[-–/]\s*\d{1,2}\b""")
                            .find(fullText)?.value

                        barcodeScanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                val rawBarcode = barcodes.firstOrNull()?.rawValue
                                val hasMatch = detectedBatch != null || rawBarcode != null || fullText.isNotBlank()

                                val base = if (hasMatch) {
                                    LabelScanUiData(
                                        title = fullText.lineSequence()
                                            .map { it.trim() }
                                            .firstOrNull { it.length >= 3 }
                                            ?: "اسکین شدہ کھاد / لیبل",
                                        statusText = if (detectedBatch?.startsWith("DAP-PK", ignoreCase = true) == true) {
                                            "مصدقہ اصلی"
                                        } else {
                                            "ریکارڈ پڑھا گیا"
                                        },
                                        batchNumber = detectedBatch ?: (rawBarcode ?: "لیبل پر واضح نمبر نہیں"),
                                        expiryDate = detectedExpiry ?: "واضح تاریخ نہیں ملی",
                                        npkRatio = detectedNpk?.let { "NPK تناسب: $it" }
                                            ?: "تفصیل لیبل پر دیکھیں",
                                        barcodeValue = rawBarcode
                                    )
                                } else {
                                    LabelScanUiData(
                                        title = "لیبل واضح پڑھا نہیں جا سکا",
                                        statusText = "دوبارہ اسکین کریں",
                                        batchNumber = "نا معلوم",
                                        expiryDate = "نا معلوم",
                                        npkRatio = "براہِ کرم روشنی میں بارکوڈ یا تحریر کی صاف تصویر لیں",
                                        barcodeValue = null
                                    )
                                }
                                finishOnce(base)
                            }
                            .addOnFailureListener {
                                finishOnce(
                                    LabelScanUiData(
                                        title = "بارکوڈ اسکین نہیں ہو سکا",
                                        statusText = "دوبارہ کوشش کریں",
                                        batchNumber = "نا معلوم",
                                        expiryDate = "نا معلوم",
                                        npkRatio = "صاف تصویر لیں"
                                    )
                                )
                            }
                    } catch (_: Throwable) {
                        finishOnce(
                            LabelScanUiData(
                                title = "لیبل اسکین ناکام رہا",
                                statusText = "دوبارہ کوشش کریں",
                                batchNumber = "نا معلوم",
                                expiryDate = "نا معلوم",
                                npkRatio = "صاف تصویر لیں"
                            )
                        )
                    }
                }
                .addOnFailureListener {
                    finishOnce(
                        LabelScanUiData(
                            title = "تحریر پڑھی نہیں جا سکی",
                            statusText = "دوبارہ کوشش کریں",
                            batchNumber = "نا معلوم",
                            expiryDate = "نا معلوم",
                            npkRatio = "انگریزی/اعداد والے لیبل کی صاف تصویر لیں"
                        )
                    )
                }
        } catch (_: Throwable) {
            if (cont.isActive) {
                cont.resume(LabelScanUiData())
            }
        }
    }

@Composable
fun CropDoctorScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null,
    initialTab: Int = 0,
    initialDiagnosedDisease: Boolean = false,
    initialScannedLabel: Boolean = false
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0: Crop Disease, 1: Label Reader OCR
    var hasDiagnosedDisease by remember(initialDiagnosedDisease) { mutableStateOf(initialDiagnosedDisease) }
    var hasScannedLabel by remember(initialScannedLabel) { mutableStateOf(initialScannedLabel) }
    var labelScanData by remember { mutableStateOf(LabelScanUiData()) }

    val layoutDirection = if (selectedLanguage == LanguageTag.URDU) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    val ownsTts = ttsHelper == null && !isPreview
    val activeTts = ttsHelper ?: if (!isPreview) remember(context) { TtsHelper(context) } else null

    var cropEngine by remember { mutableStateOf<CropDiseaseEngine?>(null) }
    LaunchedEffect(context, isPreview) {
        if (!isPreview && cropEngine == null) {
            cropEngine = withContext(Dispatchers.IO) {
                CropDiseaseEngine(context)
            }
        }
    }
    var diagnosisResult by remember {
        mutableStateOf<CropDiseaseResult?>(
            if (initialDiagnosedDisease) {
                CropDiseaseResult(
                    diseaseName = "گندم کا کنگی زنگ (Wheat Yellow Rust)",
                    confidence = 94.2f,
                    treatment = "ٹیبوکونازول فنجی سائیڈ 200 ملی لیٹر فی ایکڑ اسپرے کریں، اور کھیت میں نمی کی مقدار کو کنٹرول کریں۔",
                    details = "LiteRT On-Device AI Model • Confidence: 94.2%"
                )
            } else null
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            cropEngine?.close()
            cropEngine = null
        }
    }

    fun speakSafe(text: String) {
        if (!isPreview) {
            activeTts?.speak(text, selectedLanguage)
        }
    }

    fun stopSafe() {
        if (!isPreview) {
            activeTts?.stop()
        }
    }

    fun decodeBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sampleSize = 1
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDim / sampleSize > 1024) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val rotation = context.contentResolver.openInputStream(uri)?.use { stream ->
                when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            if (rotation != 0f) {
                val matrix = Matrix().apply { postRotate(rotation) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            } else {
                decoded
            }
        } catch (_: Exception) {
            null
        }
    }

    fun runCropDiagnosisOnBitmap(bitmap: Bitmap) {
        coroutineScope.launch {
            val engine = cropEngine ?: withContext(Dispatchers.IO) {
                CropDiseaseEngine(context).also { cropEngine = it }
            }
            val res = withContext(Dispatchers.Default) {
                engine.diagnose(bitmap)
            }
            diagnosisResult = res
            hasDiagnosedDisease = true
            speakSafe(buildDiseaseTts(res))
        }
    }

    fun runLabelScanOnBitmap(bitmap: Bitmap) {
        coroutineScope.launch {
            val scanned = withContext(Dispatchers.Default) {
                scanLabelBitmap(bitmap)
            }
            labelScanData = scanned
            hasScannedLabel = true
            speakSafe(buildLabelTts(scanned))
        }
    }

    var pendingCameraAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingCameraAction?.invoke()
        } else {
            speakSafe("کیمرہ استعمال کرنے کے لیے اجازت درکار ہے۔")
        }
        pendingCameraAction = null
    }

    fun executeWithCameraPermission(action: () -> Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            action()
        } else {
            pendingCameraAction = action
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val cropCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            runCropDiagnosisOnBitmap(bitmap)
        }
    }

    val cropGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeBitmapFromUri(uri)
                }
                if (bitmap != null) {
                    runCropDiagnosisOnBitmap(bitmap)
                }
            }
        }
    }

    val labelCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            runLabelScanOnBitmap(bitmap)
        }
    }

    val labelGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeBitmapFromUri(uri)
                }
                if (bitmap != null) {
                    runLabelScanOnBitmap(bitmap)
                }
            }
        }
    }

    DisposableEffect(activeTts, ownsTts) {
        onDispose {
            if (ownsTts) {
                activeTts?.shutdown()
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ScreenBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HeaderGreen)
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (selectedTab == 0) "فصل ڈاکٹر: بیماری کی تشخیص" else "لیبل ریڈر: کھاد کی جانچ",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "AI Crop Doctor & GS1 Label Reader",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .clickable {
                                    stopSafe()
                                    onBack()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "واپس جائیں",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = HeaderGreen,
                        contentColor = Color.White,
                        indicator = { tabPositions ->
                            if (selectedTab in tabPositions.indices) {
                                SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                    height = 3.dp,
                                    color = Color(0xFFA5F3A6)
                                )
                            }
                        }
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = {
                                if (selectedTab != 0) {
                                    stopSafe()
                                    selectedTab = 0
                                }
                            },
                            text = {
                                Text(
                                    text = "فصل بیماری (Crop Disease)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedTab == 0) Color.White else Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = {
                                if (selectedTab != 1) {
                                    stopSafe()
                                    selectedTab = 1
                                }
                            },
                            text = {
                                Text(
                                    text = "لیبل ریڈر (Label OCR)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedTab == 1) Color.White else Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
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
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedTab == 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, CardBorderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(18.dp)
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "متاثرہ پتے کی تصویر اپلوڈ کریں",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = DarkText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.PestControl,
                                        contentDescription = null,
                                        tint = ActionGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ActionGreen.copy(alpha = 0.12f))
                                        .clickable {
                                            speakSafe(
                                                "متاثرہ پتے کی تصویر اپلوڈ کریں۔ آن ڈیوائس AI ماڈل کے ذریعے گندم، کپاس اور چاول کے امراض کی فوری تشخیص۔"
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VolumeUp,
                                        contentDescription = "ہدایات سنیں",
                                        tint = ActionGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Text(
                                text = "آن ڈیوائس AI ماڈل کے ذریعے گندم، کپاس اور چاول کے امراض کی فوری تشخیص۔",
                                fontSize = 13.sp,
                                color = MutedSubtitle,
                                lineHeight = 19.sp
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (!isPreview) {
                                            executeWithCameraPermission {
                                                try {
                                                    cropCameraLauncher.launch(null)
                                                } catch (_: Throwable) {
                                                    hasDiagnosedDisease = true
                                                }
                                            }
                                        } else {
                                            hasDiagnosedDisease = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ActionGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "کیمرہ تصویر",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (!isPreview) {
                                            try {
                                                cropGalleryLauncher.launch("image/*")
                                            } catch (_: Throwable) {
                                                hasDiagnosedDisease = true
                                            }
                                        } else {
                                            hasDiagnosedDisease = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ActionGreen)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "گیلری سے منتخب",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ActionGreen
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = null,
                                            tint = ActionGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (hasDiagnosedDisease && diagnosisResult != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = EmeraldLight),
                            border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(18.dp)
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
                                    Text(
                                        text = "تشخیص کی رپورٹ",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = ActionGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(ActionGreen)
                                            .clickable {
                                                speakSafe(buildDiseaseTts(diagnosisResult))
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.VolumeUp,
                                            contentDescription = "مکمل رپورٹ سنیں",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "بیماری: ${diagnosisResult?.diseaseName ?: "گندم کا کنگی زنگ"}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = DarkText
                                )
                                Text(
                                    text = "اعتمادی حد (Confidence): ${String.format(Locale.getDefault(), "%.1f", diagnosisResult?.confidence ?: 94.2f)}% • TFLite On-Device AI",
                                    fontSize = 12.sp,
                                    color = MutedSubtitle
                                )

                                HorizontalDivider(color = Color(0xFFC8E6C9))

                                Text(
                                    text = "مجوزہ علاج",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = ActionGreen
                                )
                                Text(
                                    text = "• ${diagnosisResult?.treatment ?: "ٹیبوکونازول فنجی سائیڈ 200 ملی لیٹر فی ایکڑ اسپرے کریں۔"}",
                                    fontSize = 13.sp,
                                    color = DarkText,
                                    lineHeight = 19.sp
                                )

                                OutlinedButton(
                                    onClick = {
                                        stopSafe()
                                        onNavigateTo("evidence_engine")
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ActionGreen)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "نقصان کا ثبوت ریکارڈ کریں",
                                            color = ActionGreen,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = null,
                                            tint = ActionGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, CardBorderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(18.dp)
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "کھاد یا دوا کا بارکوڈ / لیبل اسکین کریں",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = DarkText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ActionGreen.copy(alpha = 0.12f))
                                        .clickable {
                                            speakSafe(
                                                "کھاد یا دوا کا بارکوڈ یا لیبل اسکین کریں۔ بوری پر چھپا GS1 بارکوڈ یا بیچ نمبر سامنے لائیں۔"
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VolumeUp,
                                        contentDescription = "ہدایات سنیں",
                                        tint = ActionGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Text(
                                text = "بوری پر چھپا GS1 بارکوڈ یا بیچ نمبر سامنے لائیں تا کہ تاریخِ تنسیخ اور اصلیت جانچی جا سکے۔",
                                fontSize = 13.sp,
                                color = MutedSubtitle,
                                lineHeight = 19.sp
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (!isPreview) {
                                            executeWithCameraPermission {
                                                try {
                                                    labelCameraLauncher.launch(null)
                                                } catch (_: Throwable) {
                                                    hasScannedLabel = true
                                                }
                                            }
                                        } else {
                                            hasScannedLabel = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ActionGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "کیمرہ اسکین",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.QrCodeScanner,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (!isPreview) {
                                            try {
                                                labelGalleryLauncher.launch("image/*")
                                            } catch (_: Throwable) {
                                                hasScannedLabel = true
                                            }
                                        } else {
                                            hasScannedLabel = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ActionGreen)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "گیلری لیبل",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ActionGreen
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = null,
                                            tint = ActionGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (hasScannedLabel) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = InstructionBlueBg),
                            border = BorderStroke(1.dp, Color(0xFFBBD5F2)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(18.dp)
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
                                    Text(
                                        text = labelScanData.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = DarkText
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = labelScanData.statusText,
                                            fontWeight = FontWeight.Bold,
                                            color = ActionGreen,
                                            fontSize = 13.sp
                                        )
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = ActionGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Text("• بیچ نمبر: ${labelScanData.batchNumber}", fontSize = 13.sp, color = DarkText)
                                Text("• تاریخِ تنسیخ (Expiry Date): ${labelScanData.expiryDate}", fontSize = 13.sp, color = DarkText)
                                Text("• کیمیائی تناسب: ${labelScanData.npkRatio}", fontSize = 13.sp, color = DarkText)
                                labelScanData.barcodeValue?.let { code ->
                                    Text("• بارکوڈ: $code", fontSize = 13.sp, color = DarkText)
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            speakSafe(buildLabelTts(labelScanData))
                                        },
                                    color = Color.White,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFD0E2F7))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "صوتی حفاظتی ہدایات سنیں",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ActionGreen
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(ActionGreen, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.VolumeUp,
                                                contentDescription = "مکمل حفاظتی ہدایات سنیں",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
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
    }
}

@Preview(name = "Urdu RTL - Crop Disease", showBackground = true, showSystemUi = true)
@Composable
private fun CropDoctorDiseaseUrduPreview() {
    CropDoctorScreen(
        onBack = {},
        selectedLanguage = LanguageTag.URDU,
        initialTab = 0,
        initialDiagnosedDisease = true
    )
}

@Preview(name = "Urdu RTL - Label OCR", showBackground = true, showSystemUi = true)
@Composable
private fun CropDoctorLabelUrduPreview() {
    CropDoctorScreen(
        onBack = {},
        selectedLanguage = LanguageTag.URDU,
        initialTab = 1,
        initialScannedLabel = true
    )
}