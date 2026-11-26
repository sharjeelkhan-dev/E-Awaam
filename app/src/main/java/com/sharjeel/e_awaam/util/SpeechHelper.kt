package com.sharjeel.e_awaam.util

import android.content.Context
import android.content.Intent
import android.os.Bundle

class SpeechHelper(
    private val context: Context,
    private val languageTag: String,
    private val onReady: () -> Unit = {},
    private val onBeginningOfSpeech: () -> Unit = {},
    private val onEndOfSpeech: () -> Unit = {},
    private val onError: (Int) -> Unit = {},
    private val onResults: (String) -> Unit = {},
    private val onPartialResults: (String) -> Unit = {}
) {
    private var speechRecognizerObj: Any? = null

    init {
        if (!isAvailable(context)) {
            speechRecognizerObj = null
        } else {
            try {
                val srClass = Class.forName("android.speech.SpeechRecognizer")
                val createMethod = srClass.getMethod("createSpeechRecognizer", Context::class.java)
                val recognizer = createMethod.invoke(null, context)
                speechRecognizerObj = recognizer

                if (recognizer != null) {
                    val setListenerMethod = srClass.getMethod(
                        "setRecognitionListener",
                        Class.forName("android.speech.RecognitionListener")
                    )

                    val listenerProxy = java.lang.reflect.Proxy.newProxyInstance(
                        context.classLoader,
                        arrayOf(Class.forName("android.speech.RecognitionListener"))
                    ) { _, method, args ->
                        when (method.name) {
                            "onReadyForSpeech" -> onReady()
                            "onBeginningOfSpeech" -> onBeginningOfSpeech()
                            "onRmsChanged" -> {}
                            "onBufferReceived" -> {}
                            "onEndOfSpeech" -> onEndOfSpeech()
                            "onError" -> onError((args?.getOrNull(0) as? Int) ?: 0)
                            "onResults" -> {
                                val bundle = args?.getOrNull(0) as? Bundle
                                val matches = bundle?.let {
                                    it.getStringArrayList("results_recognition")
                                        ?: try {
                                            val field = Class.forName("android.speech.SpeechRecognizer").getField("RESULTS_RECOGNITION")
                                            it.getStringArrayList(field.get(null) as? String)
                                        } catch (_: Throwable) {
                                            null
                                        }
                                }
                                val best = matches?.firstOrNull().orEmpty()
                                onResults(best)
                            }
                            "onPartialResults" -> {
                                val bundle = args?.getOrNull(0) as? Bundle
                                val matches = bundle?.let {
                                    it.getStringArrayList("results_recognition")
                                        ?: try {
                                            val field = Class.forName("android.speech.SpeechRecognizer").getField("RESULTS_RECOGNITION")
                                            it.getStringArrayList(field.get(null) as? String)
                                        } catch (_: Throwable) {
                                            null
                                        }
                                }
                                val partial = matches?.firstOrNull().orEmpty()
                                onPartialResults(partial)
                            }
                            "onEvent" -> {}
                            else -> method.invoke(recognizer, *(args ?: emptyArray()))
                        }
                        null
                    }
                    setListenerMethod.invoke(recognizer, listenerProxy)
                }
            } catch (_: Throwable) {
                speechRecognizerObj = null
            }
        }
    }

    fun startListening() {
        val recognizer = speechRecognizerObj ?: return
        try {
            val intent = Intent("android.speech.action.RECOGNIZE_SPEECH").apply {
                putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form")
                putExtra("android.speech.extra.LANGUAGE", languageTag)
                putExtra("android.speech.extra.PARTIAL_RESULTS", true)
                putExtra("android.speech.extra.MAX_RESULTS", 3)
            }
            val srClass = recognizer.javaClass
            val startMethod = srClass.getMethod("startListening", Intent::class.java)
            startMethod.invoke(recognizer, intent)
        } catch (_: Throwable) {}
    }

    fun stop() {
        val recognizer = speechRecognizerObj ?: return
        try {
            val srClass = recognizer.javaClass
            srClass.getMethod("stopListening").invoke(recognizer)
            srClass.getMethod("cancel").invoke(recognizer)
        } catch (_: Throwable) {}
    }

    fun release() {
        val recognizer = speechRecognizerObj ?: return
        try {
            val srClass = recognizer.javaClass
            srClass.getMethod("cancel").invoke(recognizer)
            srClass.getMethod("destroy").invoke(recognizer)
            speechRecognizerObj = null
        } catch (_: Throwable) {}
    }

    companion object {
        fun isAvailable(context: Context): Boolean {
            return try {
                val srClass = Class.forName("android.speech.SpeechRecognizer")
                val method = srClass.getMethod("isRecognitionAvailable", Context::class.java)
                (method.invoke(null, context) as? Boolean) == true
            } catch (_: Throwable) {
                false
            }
        }
    }
}
