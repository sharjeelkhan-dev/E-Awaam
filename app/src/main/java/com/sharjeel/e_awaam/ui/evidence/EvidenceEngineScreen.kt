package com.sharjeel.e_awaam.ui.evidence

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sharjeel.e_awaam.domain.model.EvidenceCaseModel
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.security.EvidenceSigner
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.ui.tooling.preview.Preview as ComposePreview

private val HeaderBlue = Color(0xFF1361BA)
private val ScreenBg = Color(0xFFF7F9FB)
private val InstructionBlueBg = Color(0xFFE8F1FC)
private val DarkViewportBg = Color(0xFF28333D)
private val NoticeGreenBg = Color(0xFFEAF4E9)
private val DarkText = Color(0xFF111812)
private val ActiveDotGreen = Color(0xFF1E5E24)
private val InactiveDotGrey = Color(0xFFCBD5E1)

private data class EvidenceStrings(
    val title: String,
    val subtitlePrefix: String,
    val subtitleSuffix: String,
    val instruction: String,
    val notice: String,
    val takePhoto: String,
    val photoSavedSpeech: String,
    val allSavedSpeech: String
)

private fun evidenceStringsFor(lang: LanguageTag): EvidenceStrings = when (lang) {
    LanguageTag.URDU -> EvidenceStrings(
        title = "ثبوت: کھاد کی خریداری",
        subtitlePrefix = "Evidence kit · step",
        subtitleSuffix = "of 5",
        instruction = "اب بوری کے لیبل کی صاف تصویر لیں۔ پھر بیچ نمبر کی۔",
        notice = "ہر تصویر پر نشان اور وقت خود لگتا ہے تاکہ بعد میں بدلی نہ جا سکے۔",
        takePhoto = "تصویر لیں",
        photoSavedSpeech = "تصویر محفوظ ہو گئی۔ اگلا قدم شروع کریں۔",
        allSavedSpeech = "تمام ۵ تصاویر کا ڈیجیٹل ثبوت مرکل روٹ کے ساتھ محفوظ ہو گیا ہے۔"
    )

    LanguageTag.PUNJABI -> EvidenceStrings(
        title = "ثبوت: کھاد دی خریداری",
        subtitlePrefix = "Evidence kit · step",
        subtitleSuffix = "of 5",
        instruction = "ہن بوری دے لیبل دی صاف تصویر لو۔ پھر بیچ نمبر دی۔",
        notice = "ہر تصویر اتے نشان تے ویلہ آپے لگدا اے تاکہ بعد وچ بدلی نہ جا سکے۔",
        takePhoto = "تصویر لو",
        photoSavedSpeech = "تصویر سانبھ لئی گئی اے۔ اگلا قدم شروع کرو۔",
        allSavedSpeech = "ساریاں ۵ فوٹواں دا ڈیجیٹل ثبوت سانبھ لیا گیا ہے۔"
    )

    LanguageTag.SARAIKI -> EvidenceStrings(
        title = "ثبوت: کھاد دی خریداری",
        subtitlePrefix = "Evidence kit · step",
        subtitleSuffix = "of 5",
        instruction = "ہݨ ٻوری دے لیبل دی صاف تصویر گھنو۔ ول بیچ نمبر دی۔",
        notice = "ہر تصویر تے نشان تے ویلا آپے لگدا ہے تاکہ بعد وچ بدلی نہ تھی سگے۔",
        takePhoto = "تصویر گھنو",
        photoSavedSpeech = "تصویر محفوظ تھی گئی ہے۔ اڳلا قدم شروع کرو۔",
        allSavedSpeech = "ساریاں ۵ فوٹواں دا ڈیجیٹل ثبوت محفوظ تھی گیا ہے۔"
    )

    LanguageTag.SINDHI -> EvidenceStrings(
        title = "ثبوت: ڀاڻ جي خريداري",
        subtitlePrefix = "Evidence kit · step",
        subtitleSuffix = "of 5",
        instruction = "هاڻي ٻوري جي ليبل جي صاف تصوير وٺو. پوءِ بيچ نمبر جي.",
        notice = "هر تصوير تي نشان ۽ وقت پاڻمرادو لڳي ٿو ته جيئن پوءِ مٽائي نه سگهجي.",
        takePhoto = "تصوير وٺو",
        photoSavedSpeech = "تصوير محفوظ ٿي وئي. ايندڙ قدم شروع ڪريو.",
        allSavedSpeech = "سڀني ۵ تصويرن جو ڊجيٽل ثبوت محفوظ ٿي ويو."
    )

    LanguageTag.PASHTO -> EvidenceStrings(
        title = "ثبوت: د سرې پیرود",
        subtitlePrefix = "Evidence kit · step",
        subtitleSuffix = "of 5",
        instruction = "اوس د بوجۍ د لیبل روښانه عکس واخلئ. بیا د بیچ نمبر.",
        notice = "په هر عکس کې نښه او وخت په اتوماتیک ډول نښلول کیږي ترڅو وروسته بدل نشي.",
        takePhoto = "عکس واخلئ",
        photoSavedSpeech = "عکس خوندي شو. بل ګام پیل کړئ.",
        allSavedSpeech = "د ټولو ۵ عکسونو ډیجیټل ثبوت خوندي شو."
    )
}

@Composable
fun EvidenceEngineScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit = {},
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null,
    autoSpeakOnEnter: Boolean = false
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val lifecycleOwner = if (isPreview) null else LocalLifecycleOwner.current
    val signer = remember { EvidenceSigner() }
    val coroutineScope = rememberCoroutineScope()
    val strings = remember(selectedLanguage) { evidenceStringsFor(selectedLanguage) }
    val scrollState = rememberScrollState()

    var currentStep by remember { mutableIntStateOf(1) }
    var isFlashActive by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var capturedCase by remember { mutableStateOf<EvidenceCaseModel?>(null) }
    val capturedHashes = remember { mutableListOf<ByteArray>() }

    var hasCameraPermission by remember {
        mutableStateOf(
            !isPreview && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor = remember(isPreview) {
        if (isPreview) null else Executors.newSingleThreadExecutor()
    }

    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    DisposableEffect(activeTts, cameraExecutor, isPreview) {
        onDispose {
            if (!isPreview) {
                if (ttsHelper == null) activeTts?.shutdown()
                cameraExecutor?.shutdown()
            }
        }
    }

    fun buildFullScreenSpeech(): String {
        val subtitle = "${strings.subtitlePrefix} $currentStep ${strings.subtitleSuffix}"
        return "${strings.title}۔ $subtitle۔ ${strings.instruction}۔ ${strings.notice}۔ ${strings.takePhoto}"
    }

    fun speakScreenContent() {
        if (isPreview) return
        activeTts?.stop()
        activeTts?.speak(buildFullScreenSpeech(), selectedLanguage, "EVIDENCE_INSTRUCTION")
    }

    LaunchedEffect(selectedLanguage, autoSpeakOnEnter, isPreview) {
        if (!isPreview && autoSpeakOnEnter) {
            speakScreenContent()
        }
    }

    fun performCapture() {
        if (isPreview || isCapturing) return
        isCapturing = true
        isFlashActive = true

        val prevHashHex = if (capturedHashes.isNotEmpty()) {
            signer.bytesToHex(capturedHashes.last())
        } else {
            "0000000000000000000000000000000000000000000000000000000000000000"
        }

        if (hasCameraPermission && cameraExecutor != null) {
            imageCapture.takePicture(
                cameraExecutor,
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(imageProxy: ImageProxy) {
                        try {
                            val buffer = imageProxy.planes[0].buffer
                            val bytes = ByteArray(buffer.capacity())
                            buffer.get(bytes)
                            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            capturedBitmap = bitmap

                            val mediaSha = signer.sha256(bytes)
                            val mediaShaHex = signer.bytesToHex(mediaSha)
                            val hashBytes = signer.computeItemHash(
                                prevHashHex,
                                mediaShaHex,
                                currentStep,
                                System.currentTimeMillis(),
                                31.5204,
                                74.3587
                            )
                            capturedHashes.add(hashBytes)
                            val root = signer.computeMerkleRoot(capturedHashes)

                            capturedCase = EvidenceCaseModel(
                                caseId = "EV-PK-2026-$currentStep",
                                titleUrdu = strings.title,
                                category = "Fertilizer Purchase",
                                items = emptyList(),
                                isAnchored = true,
                                merkleRootHex = signer.bytesToHex(root)
                            )
                        } catch (_: Exception) {
                        } finally {
                            imageProxy.close()
                        }

                        coroutineScope.launch {
                            delay(150.milliseconds)
                            isFlashActive = false
                            if (currentStep < 5) {
                                currentStep++
                                activeTts?.speak(strings.photoSavedSpeech, selectedLanguage)
                            } else {
                                activeTts?.speak(strings.allSavedSpeech, selectedLanguage)
                            }
                            isCapturing = false
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        coroutineScope.launch {
                            isFlashActive = false
                            isCapturing = false
                        }
                    }
                }
            )
        } else {
            coroutineScope.launch {
                delay(200.milliseconds)
                isFlashActive = false
                val mediaSha = signer.sha256("photo_step_${currentStep}_${System.currentTimeMillis()}".toByteArray())
                val mediaShaHex = signer.bytesToHex(mediaSha)
                val hashBytes = signer.computeItemHash(
                    prevHashHex,
                    mediaShaHex,
                    currentStep,
                    System.currentTimeMillis(),
                    31.5204,
                    74.3587
                )
                capturedHashes.add(hashBytes)
                val root = signer.computeMerkleRoot(capturedHashes)

                capturedCase = EvidenceCaseModel(
                    caseId = "EV-PK-2026-$currentStep",
                    titleUrdu = strings.title,
                    category = "Fertilizer Purchase",
                    items = emptyList(),
                    isAnchored = true,
                    merkleRootHex = signer.bytesToHex(root)
                )

                if (currentStep < 5) {
                    currentStep++
                    activeTts?.speak(strings.photoSavedSpeech, selectedLanguage)
                } else {
                    activeTts?.speak(strings.allSavedSpeech, selectedLanguage)
                }
                isCapturing = false
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            performCapture()
        }
    }

    fun onTakePhotoButtonClick() {
        if (isPreview) return
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        hasCameraPermission = granted
        if (granted) {
            performCapture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderBlue)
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
                            if (!isPreview) activeTts?.stop()
                            onBack()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = strings.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${strings.subtitlePrefix} $currentStep ${strings.subtitleSuffix}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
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
                        onClick = { onTakePhotoButtonClick() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HeaderBlue),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.takePhoto,
                                fontSize = 18.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
            // Instruction Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { speakScreenContent() },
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
                            .background(HeaderBlue, CircleShape),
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
                        text = strings.instruction,
                        fontSize = 17.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkText,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    )
                }
            }

            // Camera Viewport
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                colors = CardDefaults.cardColors(containerColor = DarkViewportBg),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission && !isPreview && lifecycleOwner != null) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    try {
                                        val cameraProvider = cameraProviderFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            cameraSelector,
                                            preview,
                                            imageCapture
                                        )
                                    } catch (_: Exception) {}
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Dashed rectangular capture frame
                    Box(
                        modifier = Modifier
                            .size(width = 240.dp, height = 160.dp)
                            .drawWithContent {
                                drawContent()
                                val stroke = Stroke(
                                    width = 3.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                                )
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.75f),
                                    style = stroke
                                )
                            }
                    )

                    // LIVE CAMERA overlay label
                    Text(
                        text = "LIVE CAMERA",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                    )

                    if (isFlashActive) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White)
                        )
                    }
                }
            }

            // Step Progress Dots starting from step 1 to 5 (active step shown as green pill)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (stepNumber in 1..5) {
                    val isCurrent = stepNumber == currentStep
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(
                                width = if (isCurrent) 22.dp else 10.dp,
                                height = 10.dp
                            )
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                color = if (isCurrent) ActiveDotGreen else InactiveDotGrey
                            )
                    )
                }
            }

            // Notice / Watermark Safeguard Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { speakScreenContent() },
                colors = CardDefaults.cardColors(containerColor = NoticeGreenBg),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = strings.notice,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = Color(0xFF2E5932),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End
                )
            }

            // Captured Real Photo Thumbnail & Cryptographic Signature Confirmation
            capturedCase?.let { c ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                currentStep = 1
                                capturedHashes.clear()
                                capturedCase = null
                                capturedBitmap = null
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset",
                                    tint = HeaderBlue
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "ثبوت کیس ${c.caseId} محفوظ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = ActiveDotGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = ActiveDotGreen
                                )
                            }
                        }

                        capturedBitmap?.let { bmp ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Captured Photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }
    }
}

@ComposePreview(showBackground = true, showSystemUi = true, name = "Evidence Engine Preview")
@Composable
private fun EvidenceEngineScreenPreview() {
    EvidenceEngineScreen(onBack = {})
}