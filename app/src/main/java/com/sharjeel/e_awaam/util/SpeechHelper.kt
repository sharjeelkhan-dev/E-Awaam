package com.sharjeel.e_awaam.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.content.ContextCompat
import com.sharjeel.e_awaam.di.FirebaseModule
import com.sharjeel.e_awaam.domain.engine.VoiceAiEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.max
import kotlin.math.sqrt

class SpeechHelper(
    context: Context,
    private val languageTag: String,
    private val preferOffline: Boolean = false,
    private val allowedRoutes: List<Pair<String, String>> = emptyList(),
    private val onRouteResolved: (String) -> Unit = {},
    private val onRouteNotFound: (String) -> Unit = {},
    private val onReady: () -> Unit = {},
    private val onBeginningOfSpeech: () -> Unit = {},
    private val onEndOfSpeech: () -> Unit = {},
    private val onError: (Int) -> Unit = {},
    private val onResults: (String) -> Unit = {},
    private val onPartialResults: (String) -> Unit = {}
) {
    private val appContext = context.applicationContext ?: context
    private val mainHandler = Handler(Looper.getMainLooper())
    private val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var speechRecognizer: SpeechRecognizer? = null
    private var isListeningActive = false
    @Volatile private var isReleased = false

    private val sessionCounter = AtomicLong(0L)
    @Volatile private var activeSessionId = 0L

    private var retriedWithUrduFallback = false
    private var retriedNativeAfterGemini = false
    private var currentPreferOffline = preferOffline

    private var onlineAiJob: Job? = null
    private val stopOnlineCaptureRequested = AtomicBoolean(false)
    private val cancelOnlineCaptureRequested = AtomicBoolean(false)

    init {
        mainHandler.post {
            if (!isReleased && speechRecognizer == null) {
                initRecognizerOnMain()
            }
        }
    }

    private inline fun safeInvoke(callbackName: String, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            Log.e(TAG, "Uncaught exception in $callbackName callback", t)
        }
    }

    private fun postOnMain(sessionId: Long = activeSessionId, callbackName: String = "callback", block: () -> Unit) {
        mainHandler.post {
            if (!isReleased && sessionId == activeSessionId) {
                safeInvoke(callbackName, block)
            }
        }
    }

    private fun dispatchErrorOnMain(sessionId: Long, errorCode: Int) {
        mainHandler.post {
            if (!isReleased && sessionId == activeSessionId) {
                activeSessionId = sessionCounter.incrementAndGet()
                safeInvoke("onError") { onError(errorCode) }
            }
        }
    }

    private fun dispatchResultsOnMain(sessionId: Long, transcript: String) {
        val cleanTranscript = transcript.trim()

        mainHandler.post {
            if (!isReleased && sessionId == activeSessionId) {
                activeSessionId = sessionCounter.incrementAndGet()
                safeInvoke("onResults") { onResults(cleanTranscript) }
            }
        }

        if (!isReleased && cleanTranscript.isNotBlank() && allowedRoutes.isNotEmpty()) {
            val onlineNow = isNetworkAvailable(appContext)
            workerScope.launch {
                try {
                    val resolvedRoute = VoiceAiEngine.getInstance(appContext).resolveDynamicRoute(
                        spokenText = cleanTranscript,
                        allowedRoutes = allowedRoutes,
                        isOnline = onlineNow
                    )
                    if (!isReleased) {
                        mainHandler.post {
                            if (!isReleased) {
                                if (!resolvedRoute.isNullOrBlank()) {
                                    safeInvoke("onRouteResolved") { onRouteResolved(resolvedRoute) }
                                } else {
                                    safeInvoke("onRouteNotFound") { onRouteNotFound(cleanTranscript) }
                                }
                            }
                        }
                    }
                } catch (t: Throwable) {
                    Log.e(TAG, "Dynamic route resolution failed", t)
                    if (!isReleased) {
                        mainHandler.post {
                            if (!isReleased) {
                                safeInvoke("onRouteNotFound") { onRouteNotFound(cleanTranscript) }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun destroyCurrentRecognizerOnMain() {
        val current = speechRecognizer
        speechRecognizer = null
        isListeningActive = false
        if (current != null) {
            try {
                current.setRecognitionListener(null)
            } catch (_: Throwable) {}
            try {
                current.stopListening()
            } catch (_: Throwable) {}
            try {
                current.cancel()
            } catch (_: Throwable) {}
            try {
                current.destroy()
            } catch (_: Throwable) {}
        }
    }

    private fun initRecognizerOnMain() {
        if (isReleased) return
        destroyCurrentRecognizerOnMain()
        try {
            if (SpeechRecognizer.isRecognitionAvailable(appContext)) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext)?.apply {
                    setRecognitionListener(createListener(activeSessionId))
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to init SpeechRecognizer", e)
            speechRecognizer = null
        }
    }

    private fun createListener(sessionId: Long): RecognitionListener {
        return object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                if (isReleased || sessionId != activeSessionId) return
                isListeningActive = true
                postOnMain(sessionId, "onReady") { onReady() }
            }

            override fun onBeginningOfSpeech() {
                if (isReleased || sessionId != activeSessionId) return
                postOnMain(sessionId, "onBeginningOfSpeech") { onBeginningOfSpeech() }
            }

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                if (isReleased || sessionId != activeSessionId) return
                isListeningActive = false
                postOnMain(sessionId, "onEndOfSpeech") { onEndOfSpeech() }
            }

            override fun onError(errorCode: Int) {
                if (isReleased || sessionId != activeSessionId) return
                isListeningActive = false
                Log.w(TAG, "SpeechRecognizer onError: $errorCode (session=$sessionId)")

                if ((errorCode == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                            errorCode == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE) &&
                    !retriedWithUrduFallback &&
                    languageTag != "ur-PK"
                ) {
                    retriedWithUrduFallback = true
                    mainHandler.postDelayed({
                        if (!isReleased && sessionId == activeSessionId) {
                            initRecognizerOnMain()
                            try {
                                speechRecognizer?.startListening(buildRecognizerIntent("ur-PK"))
                            } catch (e: Throwable) {
                                Log.e(TAG, "Urdu fallback startListening failed", e)
                                destroyCurrentRecognizerOnMain()
                                dispatchErrorOnMain(sessionId, SpeechRecognizer.ERROR_CLIENT)
                            }
                        }
                    }, 200L)
                    return
                }

                destroyCurrentRecognizerOnMain()
                dispatchErrorOnMain(sessionId, errorCode)
            }

            override fun onResults(results: Bundle?) {
                if (isReleased || sessionId != activeSessionId) return
                isListeningActive = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull { !it.isNullOrBlank() }.orEmpty()
                Log.d(TAG, "onResults matches=$matches -> best='$best'")
                destroyCurrentRecognizerOnMain()
                dispatchResultsOnMain(sessionId, best)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                if (isReleased || sessionId != activeSessionId) return
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partial = matches?.firstOrNull { !it.isNullOrBlank() }.orEmpty()
                if (partial.isNotBlank()) {
                    postOnMain(sessionId, "onPartialResults") { onPartialResults(partial) }
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    private fun buildRecognizerIntent(overrideLang: String? = null): Intent {
        val primaryLang = (overrideLang ?: languageTag).ifBlank { "ur-PK" }
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, primaryLang)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, primaryLang)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, currentPreferOffline)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            putExtra(
                "android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES",
                arrayOf("ur-PK", "en-PK", "en-US", "pa-PK", "sd-PK", "ps-PK")
            )
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 6000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
        }
    }

    private fun hasRecordAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun startListening(preferOfflineOverride: Boolean? = null) {
        mainHandler.post {
            if (isReleased) return@post

            val newSessionId = sessionCounter.incrementAndGet()
            activeSessionId = newSessionId
            retriedWithUrduFallback = false
            retriedNativeAfterGemini = false

            cancelOnlineJob()
            destroyCurrentRecognizerOnMain()

            if (!hasRecordAudioPermission()) {
                dispatchErrorOnMain(newSessionId, SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)
                return@post
            }

            val networkAvailable = isNetworkAvailable(appContext)
            val forceOffline = preferOfflineOverride ?: (!networkAvailable || preferOffline)
            currentPreferOffline = forceOffline

            val useOnlineGeminiAi = !forceOffline &&
                    networkAvailable &&
                    FirebaseModule.isFirebaseConfigured(appContext)

            if (useOnlineGeminiAi) {
                Log.i(TAG, "Starting ONLINE Gemini AI voice capture (model=${FirebaseModule.PRIMARY_GEMINI_MODEL})")
                startOnlineGeminiCapture(newSessionId)
            } else {
                Log.i(TAG, "Starting OFFLINE/Native SpeechRecognizer (preferOffline=$forceOffline)")
                startNativeRecognizerOnMain(newSessionId)
            }
        }
    }

    private fun startNativeRecognizerOnMain(sessionId: Long) {
        if (isReleased || sessionId != activeSessionId) return
        try {
            initRecognizerOnMain()
            val recognizer = speechRecognizer
            if (recognizer == null) {
                Log.w(TAG, "SpeechRecognizer unavailable on device")
                dispatchErrorOnMain(sessionId, SpeechRecognizer.ERROR_CLIENT)
                return
            }
            recognizer.startListening(buildRecognizerIntent())
        } catch (e: Throwable) {
            Log.e(TAG, "startNativeRecognizer error", e)
            destroyCurrentRecognizerOnMain()
            dispatchErrorOnMain(sessionId, SpeechRecognizer.ERROR_CLIENT)
        }
    }

    private fun fallbackToNativeAfterGemini(sessionId: Long) {
        mainHandler.post {
            if (isReleased || sessionId != activeSessionId || cancelOnlineCaptureRequested.get()) {
                return@post
            }
            if (!retriedNativeAfterGemini && SpeechRecognizer.isRecognitionAvailable(appContext)) {
                retriedNativeAfterGemini = true
                currentPreferOffline = false
                Log.i(TAG, "Falling back to native SpeechRecognizer after Gemini transcription issue")
                startNativeRecognizerOnMain(sessionId)
            } else {
                dispatchErrorOnMain(sessionId, SpeechRecognizer.ERROR_NO_MATCH)
            }
        }
    }

    private fun cancelOnlineJob() {
        cancelOnlineCaptureRequested.set(true)
        stopOnlineCaptureRequested.set(true)
        onlineAiJob?.cancel()
        onlineAiJob = null
    }

    @SuppressLint("MissingPermission")
    private fun startOnlineGeminiCapture(sessionId: Long) {
        cancelOnlineCaptureRequested.set(false)
        stopOnlineCaptureRequested.set(false)
        isListeningActive = true

        onlineAiJob = workerScope.launch {
            val sampleRate = ONLINE_SAMPLE_RATE
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufSize = if (minBuf > 0) (minBuf * 2).coerceAtLeast(sampleRate) else sampleRate
            var audioRecord: AudioRecord? = null

            try {
                if (!isActive || isReleased || sessionId != activeSessionId) return@launch

                audioRecord = AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufSize
                )
                if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                    runCatching { audioRecord.release() }
                    audioRecord = AudioRecord(
                        MediaRecorder.AudioSource.MIC,
                        sampleRate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufSize
                    )
                }
                if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                    Log.w(TAG, "AudioRecord init failed; falling back to native SpeechRecognizer")
                    runCatching { audioRecord.release() }
                    audioRecord = null
                    isListeningActive = false
                    fallbackToNativeAfterGemini(sessionId)
                    return@launch
                }

                audioRecord.startRecording()
                postOnMain(sessionId, "onReady") { onReady() }

                val maxSamples = sampleRate * 10
                val recorded = ShortArray(maxSamples)
                val chunk = ShortArray(1024)

                var totalSamples = 0
                var speechStarted = false
                var speechBeganNotified = false
                var speechStartSample = 0
                var silenceAfterSpeech = 0
                var consecutiveActiveChunks = 0
                var calibrationSumSq = 0.0
                var calibrationSamples = 0

                val calibrationWindowSamples = (sampleRate * 0.19f).toInt()
                val startWaitLimitSamples = sampleRate * 5
                val minSpeechDurationAfterStart = (sampleRate * 0.45f).toInt()
                val endSilenceLimitSamples = (sampleRate * 1.35f).toInt()

                while (isActive &&
                    !isReleased &&
                    sessionId == activeSessionId &&
                    !cancelOnlineCaptureRequested.get() &&
                    !stopOnlineCaptureRequested.get() &&
                    totalSamples < maxSamples
                ) {
                    val read = audioRecord.read(chunk, 0, chunk.size)
                    if (read <= 0) continue

                    val copyLen = read.coerceAtMost(maxSamples - totalSamples)
                    var sumSq = 0.0
                    for (i in 0 until copyLen) {
                        val s = chunk[i]
                        recorded[totalSamples + i] = s
                        val f = s / 32768.0f
                        sumSq += (f * f).toDouble()
                    }
                    val prevSamples = totalSamples
                    totalSamples += copyLen
                    val rms = sqrt(sumSq / copyLen.coerceAtLeast(1)).toFloat()

                    if (totalSamples <= calibrationWindowSamples) {
                        calibrationSumSq += sumSq
                        calibrationSamples += copyLen
                        continue
                    }

                    val noiseFloorRms = sqrt(calibrationSumSq / calibrationSamples.coerceAtLeast(1)).toFloat()
                    val threshold = max(0.010f, noiseFloorRms * 2.2f).coerceAtMost(0.055f)

                    if (rms >= threshold) {
                        consecutiveActiveChunks++
                        silenceAfterSpeech = 0
                        if (!speechStarted && (consecutiveActiveChunks >= 2 || rms >= threshold * 1.65f)) {
                            speechStarted = true
                            speechStartSample = prevSamples.coerceAtLeast(0)
                            if (!speechBeganNotified) {
                                speechBeganNotified = true
                                postOnMain(sessionId, "onBeginningOfSpeech") { onBeginningOfSpeech() }
                            }
                        }
                    } else {
                        consecutiveActiveChunks = 0
                        if (speechStarted) {
                            silenceAfterSpeech += copyLen
                            if ((totalSamples - speechStartSample) >= minSpeechDurationAfterStart &&
                                silenceAfterSpeech >= endSilenceLimitSamples
                            ) {
                                break
                            }
                        } else if (totalSamples >= startWaitLimitSamples) {
                            break
                        }
                    }
                }

                runCatching { audioRecord.stop() }
                runCatching { audioRecord.release() }
                audioRecord = null
                isListeningActive = false

                if (isReleased || sessionId != activeSessionId || cancelOnlineCaptureRequested.get() || !isActive) {
                    return@launch
                }

                postOnMain(sessionId, "onEndOfSpeech") { onEndOfSpeech() }

                if (!speechStarted || totalSamples < sampleRate / 4) {
                    fallbackToNativeAfterGemini(sessionId)
                    return@launch
                }

                val slice = recorded.copyOf(totalSamples)
                val transcript = VoiceAiEngine.getInstance(appContext)
                    .transcribeAudioWithGemini(slice, sampleRate, languageTag)
                    .trim()

                if (isReleased || sessionId != activeSessionId || cancelOnlineCaptureRequested.get()) {
                    return@launch
                }

                if (transcript.isNotBlank()) {
                    Log.i(TAG, "Online Gemini AI transcribed: '$transcript'")
                    dispatchResultsOnMain(sessionId, transcript)
                } else {
                    Log.w(TAG, "Online Gemini AI returned empty transcription")
                    fallbackToNativeAfterGemini(sessionId)
                }
            } catch (_: CancellationException) {
                isListeningActive = false
            } catch (t: Throwable) {
                Log.e(TAG, "Online Gemini capture/STT failed", t)
                isListeningActive = false
                if (!isReleased && sessionId == activeSessionId && !cancelOnlineCaptureRequested.get()) {
                    fallbackToNativeAfterGemini(sessionId)
                }
            } finally {
                runCatching { audioRecord?.stop() }
                runCatching { audioRecord?.release() }
            }
        }
    }

    fun stop() {
        mainHandler.post {
            if (isReleased) return@post
            isListeningActive = false
            stopOnlineCaptureRequested.set(true)
            try {
                speechRecognizer?.stopListening()
            } catch (_: Throwable) {}
        }
    }

    fun cancel() {
        mainHandler.post {
            if (isReleased) return@post
            activeSessionId = sessionCounter.incrementAndGet()
            isListeningActive = false
            cancelOnlineJob()
            destroyCurrentRecognizerOnMain()
        }
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        activeSessionId = sessionCounter.incrementAndGet()
        isListeningActive = false
        cancelOnlineJob()
        mainHandler.post {
            destroyCurrentRecognizerOnMain()
        }
        workerScope.cancel()
    }

    companion object {
        private const val TAG = "SpeechHelper"
        private const val ONLINE_SAMPLE_RATE = 16000

        private fun isNetworkAvailable(context: Context): Boolean {
            return try {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                    ?: return false
                val network = cm.activeNetwork ?: return false
                val caps = cm.getNetworkCapabilities(network) ?: return false
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            } catch (_: Throwable) {
                false
            }
        }

        fun isAvailable(context: Context): Boolean {
            return try {
                val appCtx = context.applicationContext ?: context
                FirebaseModule.isFirebaseConfigured(appCtx) ||
                        SpeechRecognizer.isRecognitionAvailable(appCtx) ||
                        createSystemSpeechIntent(appCtx, "ur-PK").resolveActivity(appCtx.packageManager) != null
            } catch (_: Throwable) {
                false
            }
        }

        fun createSystemSpeechIntent(
            context: Context,
            languageTag: String,
            preferOffline: Boolean = false
        ): Intent {
            return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag.ifBlank { "ur-PK" })
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag.ifBlank { "ur-PK" })
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, preferOffline)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "ای عوام صوتی معاون - بولیں...")
            }
        }
    }
}