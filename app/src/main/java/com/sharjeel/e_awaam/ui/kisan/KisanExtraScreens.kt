package com.sharjeel.e_awaam.ui.kisan

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.SpeechHelper
import com.sharjeel.e_awaam.util.TtsHelper
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import androidx.camera.core.Preview as CameraXPreview

private val KisanGreen = Color(0xFF1E5E24)
private val KisanLightBg = Color(0xFFF5F8F5)
private val BannerBg = Color(0xFFE6EFE5)
private val CardBg = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFBDD3BB)
private val SoftChipBg = Color(0xFFF0F6EF)
private val DarkText = Color(0xFF111812)
private val MutedText = Color(0xFF636B64)
private val SuccessGreen = Color(0xFF2E7D32)
private val SuccessBg = Color(0xFFE8F5E9)
private val AlertRed = Color(0xFFC5221F)
private val AlertBg = Color(0xFFFCE8E6)

private const val INPUT_CHECK_WELCOME_GUIDE =
    "کھاد یا بیج کا بیچ نمبر یا بارکوڈ اسکین کر کے اصلیت جانچیں۔ جعلی مصنوعات سے بچیں۔"

private data class InputCheckItem(
    val name: String,
    val brand: String,
    val batchRange: String,
    val verified: Boolean,
    val category: String
)

private enum class InputVoiceField(val promptUrdu: String) {
    BATCH("بولیں: بیچ یا لاٹ نمبر"),
    MANUFACTURER("بولیں: کمپنی کا نام"),
    DAMAGE_AREA("بولیں: متاثرہ رقبہ ایکڑ میں")
}

@Composable
private fun rememberSafeTts(ttsHelper: TtsHelper?): TtsHelper? {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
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
    return activeTts
}

private fun speakSafe(
    tts: TtsHelper?,
    isPreview: Boolean,
    text: String,
    language: LanguageTag,
    prefix: String
) {
    if (isPreview || text.isBlank() || tts == null) return
    tts.stop()
    tts.speak(text, language, "${prefix}_${text.hashCode()}")
}

@Composable
private fun KisanTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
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
                text = title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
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
                .clickable { onBack() },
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

@Composable
private fun KisanGuideBanner(
    message: String,
    onSpeak: () -> Unit,
    containerColor: Color = BannerBg,
    iconBgColor: Color = KisanGreen
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .semantics { role = Role.Button }
            .clickable { onSpeak() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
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
                    text = message,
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
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VolumeUp,
                    contentDescription = "سنیں",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun kisanFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = KisanGreen,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor = KisanGreen,
    unfocusedLabelColor = MutedText,
    focusedTextColor = DarkText,
    unfocusedTextColor = DarkText,
    cursorColor = KisanGreen,
    focusedContainerColor = CardBg,
    unfocusedContainerColor = CardBg
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KisanVoiceListeningSheet(
    visible: Boolean,
    promptText: String,
    spokenPreview: String,
    onStopListening: () -> Unit,
    onRetryListening: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SoftChipBg)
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
                        text = "سن رہا ہے...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(SoftChipBg),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(KisanGreen)
                            .clickable { onStopListening() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "روکیں",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Text(
                    text = promptText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = KisanGreen,
                    textAlign = TextAlign.Center,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )

                Text(
                    text = spokenPreview.ifBlank { "ابھی کچھ سنائی نہیں دیا..." },
                    fontSize = 14.sp,
                    color = if (spokenPreview.isBlank()) MutedText else DarkText,
                    textAlign = TextAlign.Center,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Text(
                            text = "بند کریں",
                            color = DarkText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onRetryListening,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "دوبارہ بولیں",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QrFallbackDialog(
    visible: Boolean,
    samples: List<InputCheckItem>,
    onConfirmCode: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    var customCode by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SoftChipBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = KisanGreen,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = "QR واؤچر کوڈ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "کیمرہ دستیاب نہ ہونے کی صورت میں واؤچر یا بیچ کوڈ منتخب کریں یا لکھیں:",
                        fontSize = 13.sp,
                        color = MutedText,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    OutlinedTextField(
                        value = customCode,
                        onValueChange = { customCode = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("QR بیچ / واؤچر کوڈ") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = kisanFieldColors()
                    )

                    samples.forEach { sample ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onConfirmCode(sample.batchRange, sample.brand)
                                },
                            color = SoftChipBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${sample.name} (${sample.batchRange})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkText
                                )
                                Text(
                                    text = "منتخب",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KisanGreen
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val code = customCode.trim().ifEmpty { "FFC-2026-A001" }
                    onConfirmCode(code, "Fauji Fertilizer")
                },
                colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("تصدیق کریں", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بند کریں", color = MutedText)
            }
        }
    )
}

@SuppressLint("UnsafeOptInUsageError")
@Composable
private fun LiveCameraQrVoucherScannerDialog(
    visible: Boolean,
    onQrDetected: (String) -> Unit,
    onFallbackManual: () -> Unit,
    onDismiss: () -> Unit,
    onStopAudio: () -> Unit = {}
) {
    if (!visible) return
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current

    var hasScanned by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var cameraControl by remember { mutableStateOf<androidx.camera.core.CameraControl?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val onQrDetectedUpdated by rememberUpdatedState(onQrDetected)
    val onStopAudioUpdated by rememberUpdatedState(onStopAudio)
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        BarcodeScanning.getClient(options)
    }

    LaunchedEffect(true, isPreview) {
        if (visible && !isPreview) {
            onStopAudioUpdated()
        }
    }

    DisposableEffect(barcodeScanner, analyzerExecutor) {
        onDispose {
            barcodeScanner.close()
            analyzerExecutor.shutdown()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(20f)
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* consume screen taps so underlying brand list does not trigger */ }
                )
        ) {
            if (!isPreview) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = CameraXPreview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()

                                analysis.setAnalyzer(analyzerExecutor) { imageProxy: ImageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (mediaImage != null && !hasScanned) {
                                        val image = InputImage.fromMediaImage(
                                            mediaImage,
                                            imageProxy.imageInfo.rotationDegrees
                                        )
                                        barcodeScanner.process(image)
                                            .addOnSuccessListener { barcodes ->
                                                val rawValue = barcodes
                                                    .firstOrNull { !it.rawValue.isNullOrBlank() }
                                                    ?.rawValue
                                                    ?.trim()
                                                if (!rawValue.isNullOrBlank() && !hasScanned) {
                                                    hasScanned = true
                                                    onQrDetectedUpdated(rawValue)
                                                }
                                            }
                                            .addOnCompleteListener {
                                                imageProxy.close()
                                            }
                                    } else {
                                        imageProxy.close()
                                    }
                                }

                                cameraProvider.unbindAll()
                                val camera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    analysis
                                )
                                cameraControl = camera.cameraControl
                            } catch (e: Exception) {
                                cameraError = e.localizedMessage ?: "کیمرہ شروع نہیں ہو سکا۔"
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    }
                )
            }

            // Top Header (Edge-to-Edge)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "واؤچر QR اسکینر",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                    Text(
                        text = "کھاد یا بیج کے واؤچر کا QR کوڈ فریم میں لائیں",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "بند کریں",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Center Scan Target Frame
            Box(
                modifier = Modifier
                    .size(236.dp)
                    .align(Alignment.Center)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White.copy(alpha = 0.04f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.8f))
                ) {}

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .align(Alignment.Center),
                    thickness = 2.5.dp,
                    color = Color(0xFF4ADE80)
                )
            }

            // Bottom Action Bar (Edge-to-Edge + Clear Visibility)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = cameraError
                        ?: if (hasScanned) "QR کوڈ مل گیا، تصدیق ہو رہی ہے..." else "کیمرہ خودکار طور پر QR واؤچر پڑھ رہا ہے",
                    color = if (cameraError != null) Color(0xFFFF8A80) else Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val nextState = !torchEnabled
                            torchEnabled = nextState
                            cameraControl?.enableTorch(nextState)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = if (torchEnabled) "ٹارچ بند" else "ٹارچ آن",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onFallbackManual()
                        },
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "کوڈ منتخب کریں",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "بند کریں",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveCropDamageCameraDialog(
    visible: Boolean,
    onPhotoCaptured: (Bitmap, String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    val captureExecutor = remember { Executors.newSingleThreadExecutor() }
    val onPhotoCapturedUpdated by rememberUpdatedState(onPhotoCaptured)

    DisposableEffect(captureExecutor) {
        onDispose {
            captureExecutor.shutdown()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!isPreview) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                val previewView = PreviewView(ctx).apply {
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                }
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    try {
                                        val cameraProvider = cameraProviderFuture.get()
                                        val preview = CameraXPreview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        val capture = ImageCapture.Builder()
                                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                            .build()
                                        imageCapture = capture

                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_BACK_CAMERA,
                                            preview,
                                            capture
                                        )
                                    } catch (e: Exception) {
                                        cameraError = e.localizedMessage ?: "کیمرہ شروع نہیں ہو سکا۔"
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.65f))
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "متاثرہ فصل کی ریئل ٹائم تصویر لیں",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { onDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "بند کریں",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.72f))
                            .navigationBarsPadding()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = cameraError ?: "فصل کے نقصان کا واضح منظر کیمرے میں رکھیں",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            style = TextStyle(textDirection = TextDirection.Rtl)
                        )

                        Button(
                            onClick = {
                                val capture = imageCapture ?: return@Button
                                if (isCapturing) return@Button
                                isCapturing = true
                                val outFile = File(
                                    context.cacheDir,
                                    "crop_damage_${System.currentTimeMillis()}.jpg"
                                )
                                val outputOptions = ImageCapture.OutputFileOptions.Builder(outFile).build()
                                capture.takePicture(
                                    outputOptions,
                                    captureExecutor,
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                            val bmp = BitmapFactory.decodeFile(outFile.absolutePath)
                                            ContextCompat.getMainExecutor(context).execute {
                                                isCapturing = false
                                                if (bmp != null) {
                                                    onPhotoCapturedUpdated(bmp, outFile.absolutePath)
                                                } else {
                                                    cameraError = "تصویر محفوظ نہیں ہو سکی۔"
                                                }
                                            }
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            ContextCompat.getMainExecutor(context).execute {
                                                isCapturing = false
                                                cameraError = exception.localizedMessage ?: "تصویر لینے میں مسئلہ آیا۔"
                                            }
                                        }
                                    }
                                )
                            },
                            enabled = !isCapturing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.PhotoCamera, null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCapturing) "تصویر لی جا رہی ہے..." else "تصویر کھینچیں",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// INPUT CHECK SCREEN (F17) - Fertilizer & Seed Quality Check
// ============================================================
@Composable
fun InputCheckScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)

    var batchNumber by remember { mutableStateOf("") }
    var manufacturer by remember { mutableStateOf("") }
    var checkResult by remember { mutableStateOf<String?>(null) }
    var isAuthentic by remember { mutableStateOf(false) }
    var activeVoiceField by remember { mutableStateOf<InputVoiceField?>(null) }
    var isMicListening by remember { mutableStateOf(false) }
    var spokenPreview by remember { mutableStateOf("") }
    var showLiveCameraScanner by remember { mutableStateOf(false) }
    var showFallbackQrDialog by remember { mutableStateOf(false) }

    fun speak(text: String) = speakSafe(activeTts, isPreview, text, selectedLanguage, "IC")

    val verifiedInputs = remember {
        listOf(
            InputCheckItem("DAP کھاد", "Fauji Fertilizer", "FFC-2026-A001-A999", true, "کھاد"),
            InputCheckItem("یوریا کھاد", "Engro Fertilizers", "EFL-2026-B001-B999", true, "کھاد"),
            InputCheckItem("گندم بیج", "Punjab Seed Corp", "PSC-WH-26-C001", true, "بیج"),
            InputCheckItem("کپاس بیج", "CCRI Certified", "CCRI-26-D001", true, "بیج"),
            InputCheckItem("جعلی برانڈ کھاد", "Unknown", "FAKE-XXX", false, "کھاد"),
        )
    }

    val verifiedBrandsSpeech = remember(verifiedInputs) {
        val summary = verifiedInputs.joinToString("۔ ") { item ->
            "${item.name}، کمپنی ${item.brand}، ${if (item.verified) "اصل اور تصدیق شدہ" else "جعلی"}"
        }
        "تصدیق شدہ برانڈز: $summary"
    }

    fun evaluateBatch(rawBatch: String, rawBrand: String) {
        val trimmedBatch = rawBatch.trim()
        val trimmedBrand = rawBrand.trim()
        if (trimmedBatch.isEmpty()) {
            isAuthentic = false
            val msg = "براہ کرم بیچ نمبر درج کریں یا مائیک سے بولیں۔"
            checkResult = msg
            speak(msg)
            return
        }

        val matchedItem = verifiedInputs.firstOrNull { item ->
            item.batchRange.equals(trimmedBatch, ignoreCase = true) ||
                    trimmedBatch.contains(item.batchRange.take(8), ignoreCase = true)
        }

        isAuthentic = when {
            trimmedBatch.contains("FAKE", ignoreCase = true) -> false
            matchedItem != null -> matchedItem.verified
            else -> true
        }

        val brandPart = if (trimmedBrand.isNotBlank()) " کمپنی: $trimmedBrand۔" else ""
        checkResult = if (isAuthentic) {
            "تصدیق شدہ اور اصل مصنوع ہے$brandPart"
        } else {
            "خبردار! یہ جعلی یا غیر تصدیق شدہ مصنوع ہے$brandPart"
        }
        speak(checkResult!!)
    }

    fun handleScannedVoucherCode(scannedCode: String) {
        showLiveCameraScanner = false
        val cleaned = scannedCode.trim()
        batchNumber = cleaned
        val matched = verifiedInputs.firstOrNull { item ->
            item.batchRange.equals(cleaned, ignoreCase = true) ||
                    cleaned.contains(item.batchRange.take(8), ignoreCase = true)
        }
        val brandToUse = manufacturer.ifBlank { matched?.brand ?: "Fauji Fertilizer" }
        if (manufacturer.isBlank()) {
            manufacturer = brandToUse
        }
        evaluateBatch(cleaned, brandToUse)
    }

    fun applySpokenText(spoken: String, target: InputVoiceField) {
        val cleaned = spoken.trim()
        if (cleaned.isEmpty()) return
        when (target) {
            InputVoiceField.BATCH -> {
                batchNumber = cleaned
                speak("بیچ نمبر درج ہو گیا: $cleaned")
            }
            InputVoiceField.MANUFACTURER -> {
                manufacturer = cleaned
                speak("کمپنی کا نام درج ہو گیا: $cleaned")
            }
            InputVoiceField.DAMAGE_AREA -> Unit
        }
    }

    val currentApplySpoken by rememberUpdatedState(::applySpokenText)
    val currentVoiceField by rememberUpdatedState(activeVoiceField)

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
                onReady = { isMicListening = true },
                onBeginningOfSpeech = { isMicListening = true },
                onEndOfSpeech = { isMicListening = false },
                onError = { _ ->
                    isMicListening = false
                },
                onResults = { best ->
                    isMicListening = false
                    spokenPreview = best
                    val field = currentVoiceField ?: InputVoiceField.BATCH
                    activeVoiceField = null
                    currentApplySpoken(best, field)
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        spokenPreview = partial
                        when (currentVoiceField) {
                            InputVoiceField.BATCH -> batchNumber = partial
                            InputVoiceField.MANUFACTURER -> manufacturer = partial
                            else -> Unit
                        }
                    }
                }
            )
        }
    }

    DisposableEffect(speechHelper) {
        onDispose { speechHelper?.release() }
    }

    fun startVoiceSession(target: InputVoiceField) {
        if (isPreview) return
        activeTts?.stop()
        spokenPreview = ""
        activeVoiceField = target
        isMicListening = true
        speechHelper?.startListening()
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceSession(activeVoiceField ?: InputVoiceField.BATCH)
        } else {
            activeVoiceField = null
            isMicListening = false
            speak("مائیک کی اجازت نہیں ملی۔ آپ براہِ راست ٹائپ کر سکتے ہیں۔")
        }
    }

    fun requestMic(target: InputVoiceField) {
        if (isPreview) return
        activeVoiceField = target
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            startVoiceSession(target)
        } else if (context is Activity) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            activeVoiceField = null
            speak("مائیک کی اجازت نہیں ملی۔ آپ براہِ راست ٹائپ کر سکتے ہیں۔")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showLiveCameraScanner = true
        } else {
            speak("کیمرہ کی اجازت نہیں ملی۔ آپ کوڈ منتخب کر سکتے ہیں۔")
            showFallbackQrDialog = true
        }
    }

    fun openCameraQrVoucherScanner() {
        if (isPreview) return
        activeTts?.stop()
        val hasCameraPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (hasCameraPerm) {
            speak("کیمرہ کھل رہا ہے، واؤچر کا QR کوڈ اسکین کریں")
            showLiveCameraScanner = true
        } else if (context is Activity) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            showFallbackQrDialog = true
        }
    }

    LaunchedEffect(isPreview) {
        if (!isPreview) {
            speak(INPUT_CHECK_WELCOME_GUIDE)
        }
    }

    LiveCameraQrVoucherScannerDialog(
        visible = showLiveCameraScanner,
        onQrDetected = { scannedValue -> handleScannedVoucherCode(scannedValue) },
        onFallbackManual = { showFallbackQrDialog = true },
        onDismiss = { showLiveCameraScanner = false }
    )

    QrFallbackDialog(
        visible = showFallbackQrDialog,
        samples = verifiedInputs,
        onConfirmCode = { scannedCode, scannedBrand ->
            showFallbackQrDialog = false
            batchNumber = scannedCode
            if (manufacturer.isBlank()) {
                manufacturer = scannedBrand
            }
            evaluateBatch(scannedCode, manufacturer.ifBlank { scannedBrand })
        },
        onDismiss = { showFallbackQrDialog = false }
    )

    KisanVoiceListeningSheet(
        visible = activeVoiceField != null,
        promptText = activeVoiceField?.promptUrdu ?: "بولیں",
        spokenPreview = spokenPreview,
        onStopListening = {
            speechHelper?.stop()
            isMicListening = false
            activeVoiceField = null
        },
        onRetryListening = {
            startVoiceSession(activeVoiceField ?: InputVoiceField.BATCH)
        },
        onDismiss = {
            speechHelper?.stop()
            isMicListening = false
            activeVoiceField = null
        }
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "کھاد و بیج جانچ",
                    subtitle = "Input Quality Check · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) {
                            speechHelper?.release()
                            activeTts?.stop()
                        }
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = INPUT_CHECK_WELCOME_GUIDE,
                    onSpeak = { speak(INPUT_CHECK_WELCOME_GUIDE) }
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "بیچ نمبر درج کریں",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = KisanGreen,
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            IconButton(
                                onClick = { speak("بیچ نمبر درج کریں، کمپنی کا نام لکھیں، یا کیمرہ سے QR واؤچر اسکین کریں۔") },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VolumeUp,
                                    contentDescription = "آڈیو سنیں",
                                    tint = KisanGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = batchNumber,
                            onValueChange = { batchNumber = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("بیچ / لاٹ نمبر") },
                            leadingIcon = { Icon(Icons.Outlined.Tag, null, tint = KisanGreen) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "بیچ نمبر بولیں",
                                    tint = KisanGreen,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable { requestMic(InputVoiceField.BATCH) }
                                )
                            },
                            colors = kisanFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = manufacturer,
                            onValueChange = { manufacturer = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("کمپنی کا نام") },
                            leadingIcon = { Icon(Icons.Outlined.Business, null, tint = KisanGreen) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "کمپنی کا نام بولیں",
                                    tint = KisanGreen,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable { requestMic(InputVoiceField.MANUFACTURER) }
                                )
                            },
                            colors = kisanFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { openCameraQrVoucherScanner() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, KisanGreen)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = null,
                                    tint = KisanGreen
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "کیمرہ",
                                    color = KisanGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = { evaluateBatch(batchNumber, manufacturer) },
                                modifier = Modifier
                                    .weight(2f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "جانچیں",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                checkResult?.let { r ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isAuthentic) SuccessBg else AlertBg),
                        border = BorderStroke(1.dp, if (isAuthentic) SuccessGreen else AlertRed),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { speak(r) }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isAuthentic) Icons.Default.Verified else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isAuthentic) SuccessGreen else AlertRed,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = r,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAuthentic) SuccessGreen else AlertRed,
                                modifier = Modifier.weight(1f),
                                style = TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "نتیجہ سنیں",
                                tint = if (isAuthentic) SuccessGreen else AlertRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تصدیق شدہ برانڈز",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        style = TextStyle(textDirection = TextDirection.Rtl)
                    )

                    IconButton(
                        onClick = { speak(verifiedBrandsSpeech) },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = "تصدیق شدہ برانڈز سنیں",
                            tint = KisanGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                verifiedInputs.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                batchNumber = item.batchRange
                                manufacturer = item.brand
                                speak("${item.name}۔ ${item.brand}۔ ${if (item.verified) "تصدیق شدہ" else "جعلی"}")
                            },
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, if (item.verified) CardBorder else AlertRed.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )
                                    Surface(
                                        color = if (item.verified) SuccessBg else AlertBg,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (item.verified) "اصل" else "جعلی",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.verified) SuccessGreen else AlertRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${item.brand} · ${item.category}",
                                    fontSize = 12.sp,
                                    color = MutedText
                                )
                            }

                            Icon(
                                imageVector = if (item.verified) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = if (item.verified) "تصدیق شدہ" else "جعلی",
                                tint = if (item.verified) SuccessGreen else AlertRed,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// CROP DAMAGE SCREEN (F20)
// ============================================================
@Composable
fun CropDamageScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "CDmg")

    var cropType by remember { mutableStateOf("") }
    var damageType by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var isMicListening by remember { mutableStateOf(false) }
    var spokenPreview by remember { mutableStateOf("") }
    var showLiveDamageCamera by remember { mutableStateOf(false) }
    var capturedPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var capturedPhotoPath by remember { mutableStateOf<String?>(null) }

    val crops = listOf("گندم", "کپاس", "چاول", "گنا", "مکئی")
    val damages = listOf("آندھی", "بارش", "ٹڈی دل", "بیماری", "خشک سالی", "آگ")
    val damageGuideText = "فصل کے نقصان کا آف لائن ثبوت تیار کریں۔ تصویر، آواز اور تفصیل شامل کریں۔"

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
                onReady = { isMicListening = true },
                onBeginningOfSpeech = { isMicListening = true },
                onEndOfSpeech = { isMicListening = false },
                onError = { _ -> isMicListening = false },
                onResults = { best ->
                    isMicListening = false
                    spokenPreview = best
                    if (best.isNotBlank()) {
                        area = best.trim()
                        speak("رقبہ درج ہو گیا: ${best.trim()}")
                    }
                },
                onPartialResults = { partial ->
                    if (partial.isNotBlank()) {
                        spokenPreview = partial
                        area = partial
                    }
                }
            )
        }
    }

    DisposableEffect(speechHelper) {
        onDispose { speechHelper?.release() }
    }

    fun startAreaVoice() {
        if (isPreview) return
        activeTts?.stop()
        spokenPreview = ""
        isMicListening = true
        speechHelper?.startListening()
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startAreaVoice()
        } else {
            isMicListening = false
            speak("مائیک کی اجازت نہیں ملی۔")
        }
    }

    fun requestAreaMic() {
        if (isPreview) return
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startAreaVoice()
        } else if (context is Activity) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val damageCameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showLiveDamageCamera = true
        } else {
            speak("کیمرہ کی اجازت نہیں ملی۔")
        }
    }

    fun openDamageCamera() {
        if (isPreview) return
        activeTts?.stop()
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            speak("کیمرہ کھل رہا ہے۔ نقصان کی تصویر لیں۔")
            showLiveDamageCamera = true
        } else if (context is Activity) {
            damageCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LiveCropDamageCameraDialog(
        visible = showLiveDamageCamera,
        onPhotoCaptured = { bmp, path ->
            capturedPhotoBitmap = bmp
            capturedPhotoPath = path
            showLiveDamageCamera = false
            speak("نقصان کی تصویر محفوظ ہو گئی۔")
        },
        onDismiss = { showLiveDamageCamera = false }
    )

    KisanVoiceListeningSheet(
        visible = isMicListening,
        promptText = InputVoiceField.DAMAGE_AREA.promptUrdu,
        spokenPreview = spokenPreview,
        onStopListening = {
            speechHelper?.stop()
            isMicListening = false
        },
        onRetryListening = { startAreaVoice() },
        onDismiss = {
            speechHelper?.stop()
            isMicListening = false
        }
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "نقصان کا ثبوت",
                    subtitle = "Crop Damage Report · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) {
                            speechHelper?.release()
                            activeTts?.stop()
                        }
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = damageGuideText,
                    onSpeak = { speak(damageGuideText) }
                )

                if (!submitted) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "فصل کا نقصان رپورٹ کریں",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = KisanGreen,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("فصل کی قسم", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MutedText)
                            crops.chunked(3).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    row.forEach { c ->
                                        FilterChip(
                                            selected = cropType == c,
                                            onClick = { cropType = c; speak(c) },
                                            label = { Text(c, fontSize = 13.sp) },
                                            modifier = Modifier.weight(1f),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = KisanGreen,
                                                selectedLabelColor = Color.White,
                                                containerColor = CardBg,
                                                labelColor = DarkText
                                            )
                                        )
                                    }
                                    repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                                }
                            }

                            Text("نقصان کی وجہ", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MutedText)
                            damages.chunked(3).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    row.forEach { d ->
                                        FilterChip(
                                            selected = damageType == d,
                                            onClick = { damageType = d; speak(d) },
                                            label = { Text(d, fontSize = 13.sp) },
                                            modifier = Modifier.weight(1f),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AlertRed,
                                                selectedLabelColor = Color.White,
                                                containerColor = CardBg,
                                                labelColor = DarkText
                                            )
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = area,
                                onValueChange = { area = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("متاثرہ رقبہ (ایکڑ میں)") },
                                leadingIcon = { Icon(Icons.Outlined.Grass, null, tint = KisanGreen) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "رقبہ بولیں",
                                        tint = KisanGreen,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .clickable { requestAreaMic() }
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = kisanFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            OutlinedButton(
                                onClick = { openDamageCamera() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, KisanGreen)
                            ) {
                                Icon(Icons.Outlined.PhotoCamera, null, tint = KisanGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (capturedPhotoBitmap != null) "نقصان کی تصویر دوبارہ لیں" else "نقصان کی تصویر لیں",
                                    color = KisanGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            capturedPhotoBitmap?.let { bmp ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SoftChipBg),
                                    border = BorderStroke(1.dp, KisanGreen),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "نقصان کی تصویر",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(170.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Text(
                                            text = "تصویر شامل ہے${capturedPhotoPath?.let { " · محفوظ" } ?: ""}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = KisanGreen
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (cropType.isNotEmpty() && damageType.isNotEmpty() && area.isNotBlank()) {
                                        submitted = true
                                        speak("فصل نقصان رپورٹ آف لائن محفوظ ہو گئی۔ انٹرنیٹ ملتے ہی ارسال ہو گی۔")
                                    } else {
                                        speak("فصل، نقصان کی وجہ اور رقبہ ضرور بھریں۔")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Send, null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("رپورٹ ارسال کریں", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SuccessBg),
                        border = BorderStroke(1.dp, SuccessGreen),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(56.dp))
                            Text("رپورٹ محفوظ ہو گئی!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                            Text(
                                text = "فصل: $cropType · نقصان: $damageType · رقبہ: $area ایکڑ",
                                fontSize = 14.sp,
                                color = DarkText,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "انٹرنیٹ ملتے ہی زرعی محکمے کو ارسال ہو گی اور نقصان پرچی جاری ہو گی۔",
                                fontSize = 13.sp,
                                color = MutedText,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    submitted = false
                                    cropType = ""
                                    damageType = ""
                                    area = ""
                                    capturedPhotoBitmap = null
                                    capturedPhotoPath = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("نئی رپورٹ", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// CROP CALENDAR SCREEN (F23)
// ============================================================
@Composable
fun CropCalendarScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "CC")

    var selectedCrop by remember { mutableStateOf("گندم") }
    val calendarBannerText = "فصل منتخب کریں اور پورے موسم کا کیلنڈر سنیں یا دیکھیں۔"

    data class CalendarItem(
        val month: String,
        val activity: String,
        val detail: String,
        val importance: String
    )

    val calendarData = remember {
        mapOf(
            "گندم" to listOf(
                CalendarItem("اکتوبر-نومبر", "بجائی کا وقت", "بہترین درجہ حرارت 20-25°C۔ کھیت تیار کریں۔", "انتہائی اہم"),
                CalendarItem("نومبر-دسمبر", "پہلا پانی", "بجائی کے 21 دن بعد پہلا پانی دیں۔", "اہم"),
                CalendarItem("جنوری", "DAP/یوریا کھاد", "کونپلوں کے نکلنے پر یوریا ڈالیں۔", "اہم"),
                CalendarItem("فروری-مارچ", "بیماری نگرانی", "زنگ اور تیلے کی نگرانی کریں۔", "ضروری"),
                CalendarItem("اپریل-مئی", "کٹائی", "دانوں میں نمی 12% سے کم ہو تو کاٹیں۔", "انتہائی اہم"),
            ),
            "کپاس" to listOf(
                CalendarItem("مئی-جون", "بجائی", "30-35°C درجہ حرارت بہترین۔ ڈرپ ایریگیشن بہتر۔", "انتہائی اہم"),
                CalendarItem("جولائی", "ٹنڈ کا وقت", "پہلی چنائی کے لیے تیار ہو جاتی ہے۔", "اہم"),
                CalendarItem("ستمبر-اکتوبر", "چنائی", "ٹنڈ کھلتے ہی چنائی شروع کریں۔", "انتہائی اہم"),
            ),
            "چاول" to listOf(
                CalendarItem("مئی-جون", "نرسری", "پانی میں ڈوبی زمین میں نرسری لگائیں۔", "اہم"),
                CalendarItem("جولائی", "لائی", "نرسری سے پودے لا کر کھیت میں لگائیں۔", "اہم"),
                CalendarItem("ستمبر-اکتوبر", "فصل پکنا", "پانی بند کر دیں اور کٹائی تیار کریں۔", "اہم"),
            )
        )
    }

    val crops = listOf("گندم", "کپاس", "چاول")

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "فصل کیلنڈر",
                    subtitle = "Seasonal Crop Calendar · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = calendarBannerText,
                    onSpeak = { speak(calendarBannerText) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    crops.forEach { crop ->
                        FilterChip(
                            selected = selectedCrop == crop,
                            onClick = { selectedCrop = crop; speak(crop) },
                            label = { Text(crop, fontSize = 14.sp) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KisanGreen,
                                selectedLabelColor = Color.White,
                                containerColor = CardBg,
                                labelColor = DarkText
                            )
                        )
                    }
                }

                calendarData[selectedCrop]?.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { speak("${item.month}۔ ${item.activity}۔ ${item.detail}") },
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(KisanGreen.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, null, tint = KisanGreen, modifier = Modifier.size(26.dp))
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(item.activity, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                                    Surface(
                                        color = when (item.importance) {
                                            "انتہائی اہم" -> Color(0xFFFFE0E0)
                                            "اہم" -> Color(0xFFFFF3CD)
                                            else -> SuccessBg
                                        },
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = item.importance,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (item.importance) {
                                                "انتہائی اہم" -> AlertRed
                                                "اہم" -> Color(0xFFE65100)
                                                else -> SuccessGreen
                                            },
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(item.month, fontSize = 13.sp, color = KisanGreen, fontWeight = FontWeight.SemiBold)
                                Text(item.detail, fontSize = 13.sp, color = MutedText, lineHeight = 20.sp)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val items = calendarData[selectedCrop].orEmpty()
                        val full = items.joinToString("۔ ") { "${it.month}: ${it.activity}" }
                        speak("$selectedCrop کا کیلنڈر: $full")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("پورا کیلنڈر سنیں", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ============================================================
// FERTILIZER GUIDE SCREEN (F24)
// ============================================================
@Composable
fun FertilizerGuideScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "FG")

    val fertBannerText = "فصل کے مطابق صحیح کھاد، صحیح وقت پر استعمال کریں۔ ماہر کسان کا راز!"

    data class FertInfo(
        val name: String,
        val eng: String,
        val timing: String,
        val dose: String,
        val benefit: String
    )

    val fertilizers = remember {
        listOf(
            FertInfo("DAP (ڈی اے پی)", "DAP", "بجائی کے وقت", "1 بوری فی ایکڑ", "جڑوں کی نشوونما اور پھل بنانے میں مددگار"),
            FertInfo("یوریا (Urea)", "Urea", "پہلے اور تیسرے پانی کے ساتھ", "1-1.5 بوری فی ایکڑ", "نائٹروجن فراہم کرتا ہے، پودا ہرا رہتا ہے"),
            FertInfo("پوٹاش (MOP)", "Muriate of Potash", "پھول نکلنے پر", "0.5 بوری فی ایکڑ", "دانوں کا وزن اور معیار بڑھاتا ہے"),
            FertInfo("زنک سلفیٹ", "Zinc Sulphate", "بجائی سے 2 ہفتے پہلے", "5-10 کلو فی ایکڑ", "زمین میں زنک کی کمی دور کرتا ہے"),
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "کھاد رہنما",
                    subtitle = "Fertilizer & Nutrient Guide · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = fertBannerText,
                    onSpeak = { speak(fertBannerText) }
                )

                Text(
                    text = "اہم کھادیں اور تجاویز",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                fertilizers.forEach { f ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                speak("${f.name}۔ وقت: ${f.timing}۔ مقدار: ${f.dose}۔ فائدہ: ${f.benefit}")
                            },
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(KisanGreen.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Spa, null, tint = KisanGreen, modifier = Modifier.size(22.dp))
                                }
                                Column {
                                    Text(f.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                                    Text(f.eng, fontSize = 12.sp, color = MutedText)
                                }
                            }
                            HorizontalDivider(color = Color(0xFFE0E0E0))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("وقت", fontSize = 12.sp, color = MutedText)
                                    Text(f.timing, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = DarkText)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("مقدار", fontSize = 12.sp, color = MutedText)
                                    Text(f.dose, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = DarkText)
                                }
                            }
                            Text(f.benefit, fontSize = 13.sp, color = KisanGreen, lineHeight = 19.sp)
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// SUBSIDY VOUCHER SCREEN (F26)
// ============================================================
@Composable
fun SubsidyVoucherScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "SV")

    val voucherBannerText = "آپ کے تمام سبسڈی واؤچر یہاں محفوظ ہیں۔ استعمال کریں اور بچائیں۔"

    data class Voucher(
        val id: String,
        val title: String,
        val amount: String,
        val expiry: String,
        val status: String,
        val usedPercent: Float
    )

    val vouchers = remember {
        listOf(
            Voucher("V001", "DAP کھاد واؤچر", "12,500 روپے", "31 دسمبر 2026", "فعال", 0f),
            Voucher("V002", "گندم بیج واؤچر", "5,000 روپے", "30 نومبر 2026", "فعال", 0.6f),
            Voucher("V003", "پانی پمپ سبسڈی", "25,000 روپے", "15 اکتوبر 2026", "استعمال شدہ", 1f),
        )
    }

    val activeCount = vouchers.count { it.status == "فعال" }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "سبسڈی واؤچر",
                    subtitle = "Subsidy Voucher Wallet · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = voucherBannerText,
                    onSpeak = { speak(voucherBannerText) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Triple("کل واؤچر", "${vouchers.size}", KisanGreen),
                        Triple("فعال", "$activeCount", Color(0xFF0288D1)),
                        Triple("استعمال شدہ", "${vouchers.count { it.status == "استعمال شدہ" }}", MutedText)
                    ).forEach { (label, value, color) ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardBg),
                            border = BorderStroke(1.dp, CardBorder),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
                                Text(label, fontSize = 11.sp, color = MutedText, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                vouchers.forEach { v ->
                    val isActive = v.status == "فعال"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { speak("${v.title}۔ ${v.amount}۔ میعاد ${v.expiry}۔ ${v.status}") },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) CardBg else Color(0xFFF5F5F5)
                        ),
                        border = BorderStroke(1.dp, if (isActive) CardBorder else Color(0xFFE0E0E0)),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(v.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                                Surface(
                                    color = if (isActive) SuccessBg else Color(0xFFF0F0F0),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = v.status,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) SuccessGreen else MutedText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("میعاد: ${v.expiry}", fontSize = 12.sp, color = MutedText)
                                Text(v.amount, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = KisanGreen)
                            }
                            if (v.usedPercent > 0f) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("باقی: ${((1f - v.usedPercent) * 100).toInt()}%", fontSize = 12.sp, color = MutedText)
                                        Text("استعمال شدہ: ${(v.usedPercent * 100).toInt()}%", fontSize = 12.sp, color = MutedText)
                                    }
                                    LinearProgressIndicator(
                                        progress = { v.usedPercent },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = if (isActive) KisanGreen else Color(0xFF9E9E9E),
                                        trackColor = Color(0xFFE0E0E0)
                                    )
                                }
                            }
                            if (isActive) {
                                Button(
                                    onClick = { speak("واؤچر ${v.id} استعمال ہو رہا ہے۔ ڈیلر کو QR کوڈ دکھائیں۔") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Outlined.QrCode, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("QR واؤچر دکھائیں", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// PEST ALERT SCREEN (F27)
// ============================================================
@Composable
fun PestAlertScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "PA")

    data class Alert(
        val name: String,
        val crop: String,
        val zone: String,
        val severity: String,
        val remedy: String
    )

    val alerts = remember {
        listOf(
            Alert("گندم کا تیلا (Aphid)", "گندم", "ملتان، بہاولپور", "شدید", "Imidacloprid 200 ml فی ایکڑ چھڑکاؤ"),
            Alert("کنگی زنگ (Yellow Rust)", "گندم", "جھنگ، چنیوٹ", "معتدل", "Propiconazole 150 ml فی ایکڑ"),
            Alert("ٹڈی دل (Locust)", "تمام فصلیں", "صوبہ بھر میں الرٹ", "انتہائی شدید", "فوری زرعی محکمے کو اطلاع دیں"),
            Alert("سفید مکھی (Whitefly)", "کپاس", "ڈیرہ غازی خان", "معتدل", "Acetamiprid 100 ml فی ایکڑ"),
        )
    }

    val pestBannerText = "علاقے میں ${alerts.size} فعال کیڑے الرٹ ہیں۔ فوری توجہ دیں۔ کسی الرٹ کو دبائیں۔"

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "کیڑا الرٹ",
                    subtitle = "Pest Alert & Warning System · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = pestBannerText,
                    onSpeak = { speak(pestBannerText) },
                    containerColor = Color(0xFFFFE0E0),
                    iconBgColor = AlertRed
                )

                Text(
                    text = "فعال الرٹ",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                alerts.forEach { alert ->
                    val severityColor = when (alert.severity) {
                        "انتہائی شدید" -> AlertRed
                        "شدید" -> Color(0xFFE65100)
                        else -> Color(0xFFB26A00)
                    }
                    val bgColor = when (alert.severity) {
                        "انتہائی شدید" -> AlertBg
                        "شدید" -> Color(0xFFFFF3E0)
                        else -> Color(0xFFFFFBE6)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                speak("${alert.name}۔ فصل: ${alert.crop}۔ علاقہ: ${alert.zone}۔ تدارک: ${alert.remedy}")
                            },
                        colors = CardDefaults.cardColors(containerColor = bgColor),
                        border = BorderStroke(1.dp, severityColor.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(alert.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                                Surface(color = severityColor, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = alert.severity,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("علاقہ: ${alert.zone}", fontSize = 13.sp, color = MutedText)
                                Text("فصل: ${alert.crop}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = DarkText)
                            }
                            HorizontalDivider(color = severityColor.copy(alpha = 0.2f))
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.MedicalServices, null, tint = KisanGreen, modifier = Modifier.size(16.dp))
                                Text("تدارک: ${alert.remedy}", fontSize = 13.sp, color = DarkText, lineHeight = 19.sp)
                            }
                        }
                    }
                }

                Button(
                    onClick = { if (!isPreview) onNavigateTo("crop_doctor") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KisanGreen),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Outlined.LocalHospital, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("فصل ڈاکٹر سے مشورہ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ============================================================
// IRRIGATION TIP SCREEN (F28)
// ============================================================
@Composable
fun IrrigationTipScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "IT")

    var selectedCrop by remember { mutableStateOf("گندم") }
    val irrigationBannerText = "فصل کے مطابق آبپاشی کا صحیح وقت اور مقدار جانیں۔ پانی بچائیں، فصل بچائیں۔"

    data class IrrigationData(
        val crop: String,
        val totalWaters: Int,
        val interval: String,
        val stages: List<String>
    )

    val irrigationData = remember {
        mapOf(
            "گندم" to IrrigationData("گندم", 4, "21-25 دن", listOf(
                "پہلا پانی: بجائی کے 21 دن بعد (تلوار مرحلہ)",
                "دوسرا پانی: پہلے کے 25 دن بعد (کانگ مرحلہ)",
                "تیسرا پانی: بالیوں کے نکلتے وقت",
                "چوتھا پانی: دانے بھرتے وقت"
            )),
            "کپاس" to IrrigationData("کپاس", 6, "12-15 دن", listOf(
                "پہلا پانی: بجائی کے فوراً بعد",
                "بڑھوتری میں: 12-15 دن کے وقفے سے",
                "پھول اور ٹنڈ: 10-12 دن کے وقفے سے",
                "چنائی کے وقت: پانی کم کریں"
            )),
            "چاول" to IrrigationData("چاول", 0, "مسلسل", listOf(
                "لائی کے بعد: 5-7 سینٹی میٹر پانی رکھیں",
                "بڑھوتری: مسلسل پانی (کھال بھرا رہے)",
                "پھول آنے پر: پانی ضرور موجود ہو",
                "پکنے پر: 10 دن پہلے پانی بند کریں"
            )),
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "آبپاشی مشورہ",
                    subtitle = "Irrigation & Water Advisory · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = irrigationBannerText,
                    onSpeak = { speak(irrigationBannerText) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("گندم", "کپاس", "چاول").forEach { crop ->
                        FilterChip(
                            selected = selectedCrop == crop,
                            onClick = { selectedCrop = crop; speak(crop) },
                            label = { Text(crop, fontSize = 14.sp) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KisanGreen,
                                selectedLabelColor = Color.White,
                                containerColor = CardBg,
                                labelColor = DarkText
                            )
                        )
                    }
                }

                irrigationData[selectedCrop]?.let { data ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${data.totalWaters}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0288D1))
                                    Text("کل پانی", fontSize = 12.sp, color = MutedText)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(data.interval, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = KisanGreen)
                                    Text("وقفہ", fontSize = 12.sp, color = MutedText)
                                }
                            }
                            HorizontalDivider(color = Color(0xFFE0E0E0))
                            Text("آبپاشی کا طریقہ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkText)
                            data.stages.forEachIndexed { i, stage ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(KisanGreen, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${i + 1}", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Text(stage, fontSize = 13.sp, color = DarkText, lineHeight = 20.sp, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// HARVEST GUIDE SCREEN (F29)
// ============================================================
@Composable
fun HarvestGuideScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "HG")

    val harvestBannerText = "کٹائی کا بہترین وقت اور ذخیرے کے صحیح طریقے۔ نقصان سے بچیں، منافع بڑھائیں۔"

    val sections = remember {
        listOf(
            Triple(
                "کٹائی کا بہترین وقت",
                Icons.Outlined.WbSunny,
                listOf(
                    "دانوں میں نمی 12% سے کم ہونی چاہیے",
                    "صبح کا وقت بہترین ہے — کم نمی",
                    "بارش سے پہلے کٹائی ضرور کریں"
                )
            ),
            Triple(
                "ذخیرہ اندوزی",
                Icons.Outlined.Inventory2,
                listOf(
                    "صاف اور خشک گودام استعمال کریں",
                    "کیڑے مار ادویات کا اسپرے کریں",
                    "تھیلوں کو زمین سے اوپر رکھیں"
                )
            ),
            Triple(
                "فروخت کا بہترین وقت",
                Icons.Outlined.Storefront,
                listOf(
                    "کٹائی کے فوراً بعد فروخت مت کریں",
                    "منڈی کے نرخ دیکھتے رہیں",
                    "سرکاری گوداموں میں بیچنا زیادہ فائدہ مند"
                )
            )
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "کٹائی رہنما",
                    subtitle = "Harvest & Storage Guide · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = harvestBannerText,
                    onSpeak = { speak(harvestBannerText) }
                )

                sections.forEach { (title, icon, tips) ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { speak("$title: ${tips.joinToString("۔ ")}") }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(icon, null, tint = KisanGreen, modifier = Modifier.size(24.dp))
                                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                            }
                            tips.forEach { tip ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("•", fontSize = 16.sp, color = KisanGreen, fontWeight = FontWeight.Bold)
                                    Text(tip, fontSize = 13.sp, color = DarkText, lineHeight = 20.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// MANDI CALC SCREEN (F30)
// ============================================================
@Composable
fun MandiCalcScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "MC")

    var pricePerMan by remember { mutableStateOf("4250") }
    var totalMans by remember { mutableStateOf("100") }
    var labourCost by remember { mutableStateOf("5000") }
    var transportCost by remember { mutableStateOf("3000") }

    val price = pricePerMan.toDoubleOrNull() ?: 0.0
    val mans = totalMans.toDoubleOrNull() ?: 0.0
    val labour = labourCost.toDoubleOrNull() ?: 0.0
    val transport = transportCost.toDoubleOrNull() ?: 0.0
    val grossAmount = price * mans
    val netProfit = grossAmount - labour - transport
    val mandiBannerText = "منڈی ریٹ اور اخراجات بھریں اور خالص منافع فوری جانیں۔"

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "منڈی حساب",
                    subtitle = "Mandi Price Calculator · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = mandiBannerText,
                    onSpeak = { speak(mandiBannerText) }
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "فصل کی تفصیل",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = KisanGreen,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = pricePerMan,
                            onValueChange = { pricePerMan = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("فی من قیمت (روپے میں)") },
                            leadingIcon = { Icon(Icons.Outlined.Payments, null, tint = KisanGreen) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = kisanFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = totalMans,
                            onValueChange = { totalMans = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("کل من (40 کلو = 1 من)") },
                            leadingIcon = { Icon(Icons.Outlined.Scale, null, tint = KisanGreen) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = kisanFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = labourCost,
                            onValueChange = { labourCost = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("مزدوری اخراجات (روپے)") },
                            leadingIcon = { Icon(Icons.Outlined.People, null, tint = KisanGreen) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = kisanFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = transportCost,
                            onValueChange = { transportCost = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("ٹرانسپورٹ اخراجات (روپے)") },
                            leadingIcon = { Icon(Icons.Outlined.LocalShipping, null, tint = KisanGreen) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = kisanFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2A1D)),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("منافع کا حساب", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF90EE90))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("کل آمدن:", color = Color(0xFF7CB87E), fontSize = 14.sp)
                            Text(
                                text = "Rs ${String.format(Locale.US, "%,.0f", grossAmount)}",
                                color = Color(0xFF90EE90),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("مزدوری + ٹرانسپورٹ:", color = Color(0xFF7CB87E), fontSize = 14.sp)
                            Text(
                                text = "Rs ${String.format(Locale.US, "%,.0f", labour + transport)}",
                                color = Color(0xFFFF7070),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        }
                        HorizontalDivider(color = Color(0xFF2E4A32))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("خالص منافع:", color = Color(0xFFFFD700), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Rs ${String.format(Locale.US, "%,.0f", netProfit)}",
                                color = if (netProfit >= 0) Color(0xFFFFD700) else Color(0xFFFF4444),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                speak("کل آمدن ${grossAmount.toInt()} روپے۔ خالص منافع ${netProfit.toInt()} روپے۔")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF4CAF50))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نتیجہ سنیں", color = Color(0xFF4CAF50))
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// SOIL TIP SCREEN (F31)
// ============================================================
@Composable
fun SoilTipScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "ST")

    val soilBannerText = "مٹی کی جانچ سے صحیح کھاد کا انتخاب کریں اور پیداوار دوگنی کریں۔"

    val sections = remember {
        listOf(
            Triple(
                "مٹی ٹیسٹ کیوں؟",
                Icons.Outlined.Science,
                listOf(
                    "زمین کی کمزوریاں جانیں",
                    "صحیح کھاد صحیح مقدار میں",
                    "فضول اخراجات بچائیں",
                    "پیداوار میں 20-30% اضافہ"
                )
            ),
            Triple(
                "مٹی کی اقسام",
                Icons.Outlined.Layers,
                listOf(
                    "زرخیز (Loam): گندم، کپاس کے لیے بہترین",
                    "ریتیلی (Sandy): پانی جلدی نکلتا ہے، زیادہ آبپاشی",
                    "چکنی (Clay): پانی روکتی ہے، نکاس ضروری",
                    "قلعی (Saline): جپسم سے اصلاح ممکن"
                )
            ),
            Triple(
                "مٹی ٹیسٹ کیسے کروائیں",
                Icons.Outlined.Assignment,
                listOf(
                    "زرعی دفتر یا نزدیکی یونیورسٹی سے رابطہ",
                    "فی ایکڑ ٹیسٹ کی فیس: 500-1000 روپے",
                    "14 دن میں رپورٹ ملتی ہے",
                    "رپورٹ کے مطابق کھاد کا نسخہ"
                )
            )
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "مٹی مشورہ",
                    subtitle = "Soil Health & Testing Guide · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                KisanGuideBanner(
                    message = soilBannerText,
                    onSpeak = { speak(soilBannerText) }
                )

                sections.forEach { (title, icon, points) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { speak("$title: ${points.joinToString("۔ ")}") },
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(icon, null, tint = KisanGreen, modifier = Modifier.size(24.dp))
                                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                            }
                            HorizontalDivider(color = Color(0xFFE0E0E0))
                            points.forEach { point ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("•", fontSize = 16.sp, color = KisanGreen, fontWeight = FontWeight.Bold)
                                    Text(point, fontSize = 13.sp, color = DarkText, lineHeight = 20.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// KISAN HELP SCREEN (F32)
// ============================================================
@Composable
fun KisanHelpScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val isPreview = LocalInspectionMode.current
    val activeTts = rememberSafeTts(ttsHelper)
    fun speak(t: String) = speakSafe(activeTts, isPreview, t, selectedLanguage, "KH")

    val helpBannerText = "کسانوں کے لیے خصوصی ہیلپ لائن نمبرز۔ مفت رابطے اور ماہرانہ مشورہ۔"

    data class HelpLine(val name: String, val number: String, val desc: String)

    val helplines = remember {
        listOf(
            HelpLine("محکمہ زراعت ہیلپ لائن", "0800-15000", "مفت زرعی مشورہ"),
            HelpLine("کسان کارڈ سپورٹ", "042-111-000-000", "کارڈ مسائل"),
            HelpLine("فصل بیمہ ہیلپ لائن", "111-868-868", "فصل نقصان دعوے"),
            HelpLine("منڈی کمیٹی", "متعلقہ ضلع", "منڈی نرخ و مسائل"),
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = KisanLightBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                KisanTopBar(
                    title = "کسان مدد",
                    subtitle = "Kisan Helpline & Support · ${selectedLanguage.nativeName}",
                    onBack = {
                        if (!isPreview) activeTts?.stop()
                        onBack()
                    }
                )
            }
        ) { ip ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ip)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KisanGuideBanner(
                    message = helpBannerText,
                    onSpeak = { speak(helpBannerText) }
                )

                helplines.forEach { h ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { speak("${h.name}۔ نمبر ${h.number}۔ ${h.desc}") },
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(KisanGreen.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Phone, null, tint = KisanGreen, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(h.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkText)
                                Text(h.desc, fontSize = 12.sp, color = MutedText)
                            }
                            Surface(color = KisanGreen, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = h.number,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    style = TextStyle(textDirection = TextDirection.Ltr),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { speak("ای عوام صوتی معاون ہر وقت آپ کے ساتھ ہے۔ مائیک کا بٹن دبائیں۔") },
                    colors = CardDefaults.cardColors(containerColor = SuccessBg),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.Mic, null, tint = SuccessGreen, modifier = Modifier.size(32.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ای عوام صوتی کسان معاون", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                            Text("ہر اسکرین پر مائیک بٹن دبائیں اور سوال پوچھیں", fontSize = 12.sp, color = SuccessGreen)
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// PREVIEWS
// ============================================================
@Preview(showBackground = true, showSystemUi = true, name = "F17 - Input Check")
@Composable
private fun InputCheckScreenPreview() {
    InputCheckScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F20 - Crop Damage")
@Composable
private fun CropDamageScreenPreview() {
    CropDamageScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F23 - Crop Calendar")
@Composable
private fun CropCalendarScreenPreview() {
    CropCalendarScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F24 - Fertilizer Guide")
@Composable
private fun FertilizerGuideScreenPreview() {
    FertilizerGuideScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F26 - Subsidy Voucher")
@Composable
private fun SubsidyVoucherScreenPreview() {
    SubsidyVoucherScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F27 - Pest Alert")
@Composable
private fun PestAlertScreenPreview() {
    PestAlertScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F28 - Irrigation Tip")
@Composable
private fun IrrigationTipScreenPreview() {
    IrrigationTipScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F29 - Harvest Guide")
@Composable
private fun HarvestGuideScreenPreview() {
    HarvestGuideScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F30 - Mandi Calc")
@Composable
private fun MandiCalcScreenPreview() {
    MandiCalcScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F31 - Soil Tip")
@Composable
private fun SoilTipScreenPreview() {
    SoilTipScreen(onBack = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "F32 - Kisan Help")
@Composable
private fun KisanHelpScreenPreview() {
    KisanHelpScreen(onBack = {})
}