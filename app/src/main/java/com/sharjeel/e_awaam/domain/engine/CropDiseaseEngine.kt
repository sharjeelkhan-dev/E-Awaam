package com.sharjeel.e_awaam.domain.engine

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.core.graphics.scale
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import java.util.Locale
import kotlin.math.abs
import kotlin.math.exp
import androidx.core.graphics.get

data class CropDiseaseResult(
    val diseaseName: String,
    val confidence: Float,
    val treatment: String,
    val details: String
)

/**
 * Offline Crop Disease classifier powered by `plant_disease_model.tflite` (38 PlantVillage classes).
 */
class CropDiseaseEngine(context: Context) : AutoCloseable {

    private val appContext = context.applicationContext
    private val lock = Any()

    private var interpreter: Interpreter? = null
    private var isInitialized = false
    private var initErrorMessage: String? = null

    init {
        try {
            val mappedByteBuffer = loadAssetModel(MODEL_ASSET_NAME)
            interpreter = Interpreter(
                mappedByteBuffer,
                Interpreter.Options().apply { setNumThreads(4) }
            )
            isInitialized = true
            Log.i(TAG, "TFLite Interpreter loaded $MODEL_ASSET_NAME cleanly")
        } catch (t: Throwable) {
            isInitialized = false
            initErrorMessage = t.message ?: "Model load failed"
            Log.e(TAG, "Failed to load $MODEL_ASSET_NAME", t)
        }
    }

    private fun loadAssetModel(assetName: String): ByteBuffer {
        return try {
            appContext.assets.openFd(assetName).use { afd ->
                FileInputStream(afd.fileDescriptor).use { inputStream ->
                    val channel: FileChannel = inputStream.channel
                    channel.map(
                        FileChannel.MapMode.READ_ONLY,
                        afd.startOffset,
                        afd.declaredLength
                    )
                }
            }
        } catch (_: Throwable) {
            appContext.assets.open(assetName).use { inputStream ->
                val bytes = inputStream.readBytes()
                ByteBuffer.allocateDirect(bytes.size).apply {
                    order(ByteOrder.nativeOrder())
                    put(bytes)
                    rewind()
                }
            }
        }
    }

    fun diagnose(bitmap: Bitmap): CropDiseaseResult = synchronized(lock) {
        if (!isInitialized) {
            return@synchronized fallbackDiagnose(
                bitmap,
                reason = initErrorMessage ?: "Model not initialized"
            )
        }

        // Using TFLite Interpreter engine

        val activeInterpreter = interpreter
        if (activeInterpreter != null) {
            try {
                val inputTensor = activeInterpreter.getInputTensor(0)
                val inputShape = inputTensor.shape()
                val inputSize = if (inputShape.size >= 3 && inputShape[1] > 0) {
                    inputShape[1]
                } else {
                    MODEL_INPUT_SIZE
                }
                val inputBuffer = preprocessInterpreterInput(
                    bitmap = bitmap,
                    size = inputSize,
                    dataType = inputTensor.dataType(),
                    inputTensor = inputTensor
                )
                val outputTensor = activeInterpreter.getOutputTensor(0)
                val numClasses = (outputTensor.shape().lastOrNull() ?: NUM_CLASSES).coerceAtLeast(1)

                val rawScores: FloatArray = when (outputTensor.dataType()) {
                    DataType.FLOAT32 -> {
                        val out = Array(1) { FloatArray(numClasses) }
                        activeInterpreter.run(inputBuffer, out)
                        out[0]
                    }
                    DataType.UINT8 -> {
                        val out = Array(1) { ByteArray(numClasses) }
                        activeInterpreter.run(inputBuffer, out)
                        val qParams = outputTensor.quantizationParams()
                        FloatArray(numClasses) { i ->
                            ((out[0][i].toInt() and 0xFF) - qParams.zeroPoint) * qParams.scale
                        }
                    }
                    DataType.INT8 -> {
                        val out = Array(1) { ByteArray(numClasses) }
                        activeInterpreter.run(inputBuffer, out)
                        val qParams = outputTensor.quantizationParams()
                        FloatArray(numClasses) { i ->
                            (out[0][i].toInt() - qParams.zeroPoint) * qParams.scale
                        }
                    }
                    else -> {
                        return@synchronized fallbackDiagnose(
                            bitmap,
                            reason = "Unsupported output tensor type: ${outputTensor.dataType()}"
                        )
                    }
                }
                val result = buildResultFromScores(rawScores, "LiteRT Interpreter AI")
                Log.i(TAG, "Diagnosed ${bitmap.width}x${bitmap.height}: ${result.details}")
                return@synchronized result
            } catch (t: Throwable) {
                Log.e(TAG, "Interpreter inference failed", t)
                return@synchronized fallbackDiagnose(
                    bitmap,
                    reason = t.message ?: "Interpreter inference failed"
                )
            }
        }

        return@synchronized fallbackDiagnose(
            bitmap,
            reason = initErrorMessage ?: "No active inference engine"
        )
    }

    private fun buildResultFromScores(rawScores: FloatArray, engineLabel: String): CropDiseaseResult {
        if (rawScores.isEmpty()) return fallbackResult("Empty model output scores")
        val probabilities = normalizeToProbabilities(rawScores)
        var bestIdx = 0
        for (i in 1 until probabilities.size) {
            if (probabilities[i] > probabilities[bestIdx]) {
                bestIdx = i
            }
        }
        val confidencePercent = (probabilities[bestIdx] * 100f).coerceIn(0f, 100f)
        val entry = DISEASE_CLASSES.getOrElse(bestIdx) { DISEASE_CLASSES.last() }

        return if (confidencePercent < MIN_CONFIDENCE_PERCENT) {
            CropDiseaseResult(
                diseaseName = "تصویر واضح نہیں — ممکنہ حالت: ${entry.urduName}",
                confidence = confidencePercent,
                treatment = "براہِ کرم روشنی میں متاثرہ پتے کی قریب سے صاف تصویر لیں، یا قریبی محکمہ زراعت کے ماہر سے مشورہ کریں۔",
                details = "$engineLabel • Class #$bestIdx • Low Confidence: ${
                    String.format(Locale.getDefault(), "%.1f", confidencePercent)
                }%"
            )
        } else {
            CropDiseaseResult(
                diseaseName = entry.urduName,
                confidence = confidencePercent,
                treatment = entry.urduTreatment,
                details = "$engineLabel • Class #$bestIdx • Confidence: ${
                    String.format(Locale.getDefault(), "%.1f", confidencePercent)
                }%"
            )
        }
    }



    private fun preprocessInterpreterInput(
        bitmap: Bitmap,
        size: Int,
        dataType: DataType,
        inputTensor: org.tensorflow.lite.Tensor
    ): ByteBuffer {
        val scaled = bitmap.scale(size, size).copy(Bitmap.Config.ARGB_8888, false)
        val pixels = IntArray(size * size)
        scaled.getPixels(pixels, 0, size, 0, 0, size, size)
        if (scaled !== bitmap) scaled.recycle()

        return when (dataType) {
            DataType.UINT8 -> {
                ByteBuffer.allocateDirect(size * size * 3).apply {
                    order(ByteOrder.nativeOrder())
                    for (pixelValue in pixels) {
                        put(((pixelValue shr 16) and 0xFF).toByte())
                        put(((pixelValue shr 8) and 0xFF).toByte())
                        put((pixelValue and 0xFF).toByte())
                    }
                    rewind()
                }
            }
            DataType.INT8 -> {
                val qParams = inputTensor.quantizationParams()
                val scale = if (qParams.scale == 0f) 1f / 255f else qParams.scale
                val zeroPoint = qParams.zeroPoint
                ByteBuffer.allocateDirect(size * size * 3).apply {
                    order(ByteOrder.nativeOrder())
                    for (pixelValue in pixels) {
                        val rNorm = ((pixelValue shr 16) and 0xFF) / 255f
                        val gNorm = ((pixelValue shr 8) and 0xFF) / 255f
                        val bNorm = (pixelValue and 0xFF) / 255f
                        put(((rNorm / scale) + zeroPoint).toInt().coerceIn(-128, 127).toByte())
                        put(((gNorm / scale) + zeroPoint).toInt().coerceIn(-128, 127).toByte())
                        put(((bNorm / scale) + zeroPoint).toInt().coerceIn(-128, 127).toByte())
                    }
                    rewind()
                }
            }
            else -> {
                ByteBuffer.allocateDirect(4 * size * size * 3).apply {
                    order(ByteOrder.nativeOrder())
                    for (pixelValue in pixels) {
                        putFloat(((pixelValue shr 16) and 0xFF) / 255.0f)
                        putFloat(((pixelValue shr 8) and 0xFF) / 255.0f)
                        putFloat((pixelValue and 0xFF) / 255.0f)
                    }
                    rewind()
                }
            }
        }
    }

    private fun fallbackDiagnose(bitmap: Bitmap, reason: String): CropDiseaseResult {
        return try {
            val width = bitmap.width.coerceAtLeast(1)
            val height = bitmap.height.coerceAtLeast(1)
            val sampleStep = (width * height / 500).coerceAtLeast(1)
            var totalR = 0L
            var totalG = 0L
            var totalB = 0L
            var count = 0

            var y = 0
            while (y < height) {
                var x = 0
                while (x < width) {
                    val pixel = bitmap[x, y]
                    totalR += (pixel shr 16) and 0xFF
                    totalG += (pixel shr 8) and 0xFF
                    totalB += pixel and 0xFF
                    count++
                    x += sampleStep
                }
                y += sampleStep
            }

            val avgR = if (count > 0) totalR.toFloat() / count else 120f
            val avgG = if (count > 0) totalG.toFloat() / count else 140f
            val avgB = if (count > 0) totalB.toFloat() / count else 60f

            val idx = when {
                avgG > avgR * 1.15f && avgG > avgB * 1.35f -> 37
                avgR > avgG * 0.9f -> 29
                avgB > 140f -> 35
                else -> 30
            }.coerceIn(0, DISEASE_CLASSES.lastIndex)

            val entry = DISEASE_CLASSES[idx]
            CropDiseaseResult(
                diseaseName = entry.urduName,
                confidence = 55.0f,
                treatment = "${entry.urduTreatment} (عارضی آف لائن تجزیہ: $reason)",
                details = "Offline Fallback Advisory • $reason"
            )
        } catch (t: Throwable) {
            fallbackResult(t.message ?: reason)
        }
    }

    private fun fallbackResult(reason: String): CropDiseaseResult {
        val entry = DISEASE_CLASSES.last()
        return CropDiseaseResult(
            diseaseName = "تصویر واضح نہیں",
            confidence = 0f,
            treatment = entry.urduTreatment,
            details = "Unable to analyze image • $reason"
        )
    }

    private fun normalizeToProbabilities(scores: FloatArray): FloatArray {
        if (scores.isEmpty()) return floatArrayOf(0f)
        val alreadyProbabilities = scores.all { it in 0f..1f } && abs(scores.sum() - 1f) < 0.05f
        if (alreadyProbabilities) return scores

        val maxVal = scores.maxOrNull() ?: 0f
        val exps = FloatArray(scores.size) { i -> exp((scores[i] - maxVal).toDouble()).toFloat() }
        val sumExp = exps.sum().takeIf { it > 0f } ?: 1f
        return FloatArray(exps.size) { i -> exps[i] / sumExp }
    }

    override fun close() {
        synchronized(lock) {
            try {
                interpreter?.close()
            } catch (_: Throwable) {
            } finally {
                interpreter = null
                isInitialized = false
            }
        }
    }

    private data class DiseaseClassInfo(
        val urduName: String,
        val urduTreatment: String
    )

    companion object {
        private const val TAG = "CropDiseaseEngine"
        private const val MODEL_ASSET_NAME = "plant_disease_model.tflite"
        private const val MODEL_INPUT_SIZE = 224
        private const val NUM_CLASSES = 38
        private const val MIN_CONFIDENCE_PERCENT = 30.0f

        private val DISEASE_CLASSES = listOf(
            DiseaseClassInfo(
                "سیب کا اسکیب مرض (Apple Scab)",
                "متاثرہ پتے ہٹا دیں، پودوں کے درمیان ہوا کا گزر رکھیں، اور کاپر یا کیپٹان فنجی سائیڈ کا اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "سیب کا کالا سڑن (Apple Black Rot)",
                "خشک اور سڑی ہوئی شاخیں کاٹ کر تلف کریں اور منظور شدہ فنجی سائیڈ اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "سیب کا کنگی زنگ (Cedar Apple Rust)",
                "موسمِ بہار میں بچاؤ کا فنجی سائیڈ اسپرے کریں اور متاثرہ پتے ضائع کر دیں۔"
            ),
            DiseaseClassInfo(
                "صحت مند سیب کا پتہ (Healthy Apple)",
                "پودا صحت مند ہے۔ متوازن آبپاشی اور کھاد کا معمول جاری رکھیں۔"
            ),
            DiseaseClassInfo(
                "صحت مند بلوبیری کا پتہ (Healthy Blueberry)",
                "پودا صحت مند ہے۔ مٹی کی نمی اور صفائی برقرار رکھیں۔"
            ),
            DiseaseClassInfo(
                "چیری کا سفوفی پھپھوندی (Cherry Powdery Mildew)",
                "سلفر یا مناسب فنجی سائیڈ اسپرے کریں اور زیادہ نائٹروجن کھاد سے پرہیز کریں۔"
            ),
            DiseaseClassInfo(
                "صحت مند چیری کا پتہ (Healthy Cherry)",
                "پودے کی حالت بہتر ہے۔ باقاعدہ نگرانی جاری رکھیں۔"
            ),
            DiseaseClassInfo(
                "مکئی کا بھورا دھبہ (Corn Gray Leaf Spot)",
                "فصل کی باقیات تلف کریں، فصلوں کا ہیر پھیر کریں، اور ایزوکسی اسٹروبن فنجی سائیڈ استعمال کریں۔"
            ),
            DiseaseClassInfo(
                "مکئی کا کنگی زنگ (Corn Common Rust)",
                "تیز پھیلاؤ کی صورت میں ٹیبوکونازول یا مینکوزیب فنجی سائیڈ اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "مکئی کا پتے جھلساؤ (Corn Northern Leaf Blight)",
                "قوتِ مدافعت والی اقسام لگائیں اور ابتدائی مرحلے پر منظور شدہ فنجی سائیڈ اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "صحت مند مکئی کا پتہ (Healthy Corn / Maize)",
                "مکئی کی فصل صحت مند ہے۔ وقت پر پانی اور یوریا/پوٹاش کا استعمال جاری رکھیں۔"
            ),
            DiseaseClassInfo(
                "انگور کا کالا سڑن (Grape Black Rot)",
                "متاثرہ گچھے اور پتے صاف کریں اور بارش سے پہلے فنجی سائیڈ اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "انگور کا سیاہ دھبہ مرض (Grape Esca)",
                "بیمار شاخوں کو کاٹ کر جلا دیں اور کٹے ہوئے حصوں پر حفاظتی پیسٹ لگائیں۔"
            ),
            DiseaseClassInfo(
                "انگور کے پتے کا جھلساؤ (Grape Leaf Blight)",
                "کاپر پر مبنی فنجی سائیڈ اسپرے کریں اور بیلوں کی چھنٹائی کریں تا کہ نمی کم رہے۔"
            ),
            DiseaseClassInfo(
                "صحت مند انگور کا پتہ (Healthy Grape)",
                "انگور کی بیل صحت مند ہے۔ پانی اور غذائیت کا توازن برقرار رکھیں۔"
            ),
            DiseaseClassInfo(
                "مالٹے / ترشاوہ کا سبز مرض (Citrus Greening)",
                "سفید مکھی اور سِلا کیڑے کا فوری تدارک کریں اور زیادہ متاثرہ شاخیں الگ کریں۔"
            ),
            DiseaseClassInfo(
                "آڑو کا بیکٹیریل دھبہ (Peach Bacterial Spot)",
                "کاپر اسپرے کریں، جڑی بوٹیاں صاف رکھیں، اور متاثرہ پتوں کو کھیت سے نکال دیں۔"
            ),
            DiseaseClassInfo(
                "صحت مند آڑو کا پتہ (Healthy Peach)",
                "پودا صحت مند ہے۔ باقاعدہ آبپاشی جاری رکھیں۔"
            ),
            DiseaseClassInfo(
                "شملہ مرچ کا بیکٹیریل دھبہ (Pepper Bacterial Spot)",
                "اوپر سے پانی دینے سے گریز کریں اور کاپر ہائیڈرو آکسائیڈ اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "صحت مند شملہ مرچ کا پتہ (Healthy Pepper)",
                "پودا صحت مند ہے۔ کھاد اور پانی کا خیال رکھیں۔"
            ),
            DiseaseClassInfo(
                "آلو کا اگیتا جھلساؤ (Potato Early Blight)",
                "مینکوزیب یا کلوروتھیلونل فنجی سائیڈ 7 تا 10 دن کے وقفے سے اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "آلو کا پچھیتا جھلساؤ (Potato Late Blight)",
                "نمی کنٹرول کریں اور میٹالیکسل + مینکوزیب فنجی سائیڈ کا فوری اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "صحت مند آلو کا پتہ (Healthy Potato)",
                "آلو کی فصل صحت مند ہے۔ مٹی چڑھانے اور پانی دینے کا معمول برقرار رکھیں۔"
            ),
            DiseaseClassInfo(
                "صحت مند رسبری کا پتہ (Healthy Raspberry)",
                "پودا بالکل صحت مند ہے۔"
            ),
            DiseaseClassInfo(
                "صحت مند سویابین کا پتہ (Healthy Soybean)",
                "فصل صحت مند ہے۔ کیڑوں کی نگرانی جاری رکھیں۔"
            ),
            DiseaseClassInfo(
                "کدو کا سفوفی پھپھوندی (Squash Powdery Mildew)",
                "سلفر یا نیم کے تیل کا اسپرے کریں اور متاثرہ پتے ہٹا دیں۔"
            ),
            DiseaseClassInfo(
                "اسٹرابیری کے پتے کا جھلسنا (Strawberry Leaf Scorch)",
                "پرانے متاثرہ پتے صاف کریں اور ڈرپ ایریگیشن سے جڑوں کو پانی دیں۔"
            ),
            DiseaseClassInfo(
                "صحت مند اسٹرابیری کا پتہ (Healthy Strawberry)",
                "پودا صحت مند ہے۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کا بیکٹیریل دھبہ (Tomato Bacterial Spot)",
                "پتوں پر پانی نہ ڈالیں، متاثرہ پتے ہٹائیں، اور کاپر بیکٹیریسائیڈ اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کا اگیتا جھلساؤ (Tomato Early Blight)",
                "نیچے والے متاثرہ پتے کاٹ دیں اور مینکوزیب یا ایزوکسی اسٹروبن اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کا پچھیتا جھلساؤ (Tomato Late Blight)",
                "نمی اور گھنے پتوں کو کم کریں اور فوری طور پر سسٹیمک فنجی سائیڈ اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کے پتے کی پھپھوندی (Tomato Leaf Mold)",
                "پودوں کے درمیان ہوا کا گزر بڑھائیں اور شام کو آبپاشی سے گریز کریں۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کا سیپٹوریا دھبہ (Tomato Septoria Leaf Spot)",
                "متاثرہ نچلے پتے تلف کریں اور کلوروتھیلونل یا کاپر فنجی سائیڈ اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کی جوئیں / مائٹس (Tomato Spider Mites)",
                "پتوں کی نچلی سطح پر ایبامیکٹن یا نیم کے تیل کا اسپرے کریں۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کا ٹارگٹ اسپاٹ (Tomato Target Spot)",
                "متاثرہ پتے نکال کر منظور شدہ فنجی سائیڈ اسپرے کریں اور صفائی رکھیں۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کا پتہ مروڑ وائرس (Tomato Yellow Leaf Curl Virus)",
                "سفید مکھی کے خاتمے کے لیے امیڈاکلوپرڈ اسپرے کریں اور زیادہ متاثرہ پودے الگ کر دیں۔"
            ),
            DiseaseClassInfo(
                "ٹماٹر کا موزیک وائرس (Tomato Mosaic Virus)",
                "متاثرہ پودے کھیت سے ہٹائیں اور اوزار صابن یا بلیچ سے صاف کریں۔"
            ),
            DiseaseClassInfo(
                "صحت مند پتہ (Healthy Plant)",
                "فصل کی حالت بہترین ہے۔ باقاعدگی سے پانی اور متوازن کھاد کی نگرانی جاری رکھیں۔"
            )
        )
    }
}