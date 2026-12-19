package com.sharjeel.e_awaam.di

import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ServerException
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    private const val TAG = "FirebaseModule"
    private const val MODEL_TIMEOUT_MS = 4_500L
    private const val OVERLOAD_COOLDOWN_MS = 60_000L

    // Fast/stable model first; overloaded model moved to last fallback
    const val PRIMARY_GEMINI_MODEL = "gemini-3.6-flash"

    private val CANDIDATE_MODELS = listOf(
        PRIMARY_GEMINI_MODEL,
        "gemini-3.5-flash",
        "gemini-4-hydrogen"
    ).distinct()

    private val modelCache = ConcurrentHashMap<String, GenerativeModel>()
    private val cooldownUntilMs = ConcurrentHashMap<String, Long>()

    fun isFirebaseConfigured(context: Context): Boolean = ensureFirebaseInitialized(context)

    fun ensureFirebaseInitialized(context: Context): Boolean {
        return try {
            val appCtx = context.applicationContext ?: context
            if (FirebaseApp.getApps(appCtx).isEmpty()) {
                FirebaseApp.initializeApp(appCtx)
            }
            FirebaseApp.getApps(appCtx).isNotEmpty()
        } catch (t: Throwable) {
            Log.e(TAG, "ensureFirebaseInitialized failed", t)
            false
        }
    }

    fun createGenerativeModel(
        context: Context,
        modelName: String = PRIMARY_GEMINI_MODEL
    ): GenerativeModel? {
        modelCache[modelName]?.let { return it }

        return try {
            val appCtx = context.applicationContext ?: context
            if (!ensureFirebaseInitialized(appCtx)) {
                Log.w(TAG, "FirebaseApp is empty; cannot create GenerativeModel($modelName)")
                return null
            }
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel(modelName)
            modelCache[modelName] = model
            model
        } catch (t: Throwable) {
            Log.e(TAG, "createGenerativeModel failed for model=$modelName", t)
            null
        }
    }

    private fun isInCooldown(modelName: String, nowMs: Long): Boolean {
        val until = cooldownUntilMs[modelName] ?: return false
        if (nowMs >= until) {
            cooldownUntilMs.remove(modelName)
            return false
        }
        return true
    }

    private fun markOverloaded(modelName: String) {
        val until = SystemClock.elapsedRealtime() + OVERLOAD_COOLDOWN_MS
        cooldownUntilMs[modelName] = until
        Log.w(TAG, "Cooldown set for model=$modelName for ${OVERLOAD_COOLDOWN_MS / 1000}s")
    }

    private fun buildCandidateModels(
        context: Context,
        primaryModel: GenerativeModel?
    ): List<Pair<String, GenerativeModel>> {
        val now = SystemClock.elapsedRealtime()
        val result = mutableListOf<Pair<String, GenerativeModel>>()
        val seenNames = mutableSetOf<String>()

        if (primaryModel != null && !isInCooldown(PRIMARY_GEMINI_MODEL, now)) {
            modelCache.putIfAbsent(PRIMARY_GEMINI_MODEL, primaryModel)
            result.add(PRIMARY_GEMINI_MODEL to primaryModel)
            seenNames.add(PRIMARY_GEMINI_MODEL)
        }

        for (name in CANDIDATE_MODELS) {
            if (name in seenNames || isInCooldown(name, now)) continue
            val model = createGenerativeModel(context, name) ?: continue
            result.add(name to model)
            seenNames.add(name)
        }
        return result
    }

    suspend fun generateContentWithFallback(
        context: Context,
        primaryModel: GenerativeModel?,
        content: Content
    ): String {
        if (!ensureFirebaseInitialized(context)) {
            Log.w(TAG, "generateContentWithFallback: Firebase not initialized")
            return ""
        }

        for ((modelName, model) in buildCandidateModels(context, primaryModel)) {
            val startMs = SystemClock.elapsedRealtime()
            try {
                val text = withTimeoutOrNull(MODEL_TIMEOUT_MS.milliseconds) {
                    model.generateContent(content).text?.trim().orEmpty()
                }
                val elapsed = SystemClock.elapsedRealtime() - startMs
                if (!text.isNullOrEmpty()) {
                    Log.d(TAG, "generateContent succeeded with model=$modelName in ${elapsed}ms")
                    return text
                }
                Log.w(TAG, "Timeout or empty response on model=$modelName (${elapsed}ms)")
            } catch (e: ServerException) {
                val elapsed = SystemClock.elapsedRealtime() - startMs
                Log.w(TAG, "ServerException on model=$modelName (${elapsed}ms): ${e.message}")
                markOverloaded(modelName)
            } catch (t: Throwable) {
                val elapsed = SystemClock.elapsedRealtime() - startMs
                Log.w(TAG, "generateContent failed on model=$modelName (${elapsed}ms): ${t.message}")
            }
        }
        return ""
    }

    suspend fun generateTextWithFallback(
        context: Context,
        primaryModel: GenerativeModel?,
        prompt: String
    ): String {
        if (prompt.isBlank()) return ""
        if (!ensureFirebaseInitialized(context)) {
            Log.w(TAG, "generateTextWithFallback: Firebase not initialized")
            return ""
        }

        for ((modelName, model) in buildCandidateModels(context, primaryModel)) {
            val startMs = SystemClock.elapsedRealtime()
            try {
                val text = withTimeoutOrNull(MODEL_TIMEOUT_MS.milliseconds) {
                    model.generateContent(prompt).text?.trim().orEmpty()
                }
                val elapsed = SystemClock.elapsedRealtime() - startMs
                if (!text.isNullOrEmpty()) {
                    Log.d(TAG, "generateText succeeded with model=$modelName in ${elapsed}ms")
                    return text
                }
                Log.w(TAG, "Timeout or empty response on model=$modelName (${elapsed}ms)")
            } catch (e: ServerException) {
                val elapsed = SystemClock.elapsedRealtime() - startMs
                Log.w(TAG, "ServerException on model=$modelName (${elapsed}ms): ${e.message}")
                markOverloaded(modelName)
            } catch (t: Throwable) {
                val elapsed = SystemClock.elapsedRealtime() - startMs
                Log.w(TAG, "generateText failed on model=$modelName (${elapsed}ms): ${t.message}")
            }
        }
        return ""
    }

    suspend fun generateTextWithFallback(
        primaryModel: GenerativeModel?,
        prompt: String
    ): String {
        if (prompt.isBlank() || primaryModel == null) return ""
        val startMs = SystemClock.elapsedRealtime()
        return try {
            val text = withTimeoutOrNull(MODEL_TIMEOUT_MS.milliseconds) {
                primaryModel.generateContent(prompt).text?.trim().orEmpty()
            }.orEmpty()
            val elapsed = SystemClock.elapsedRealtime() - startMs
            if (text.isNotEmpty()) {
                Log.d(TAG, "generateText(primaryModel) succeeded in ${elapsed}ms")
            } else {
                Log.w(TAG, "generateText(primaryModel) timed out/empty in ${elapsed}ms")
            }
            text
        } catch (e: ServerException) {
            Log.w(TAG, "ServerException on primaryModel: ${e.message}")
            ""
        } catch (t: Throwable) {
            Log.w(TAG, "generateTextWithFallback(primaryModel) failed: ${t.message}")
            ""
        }
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideFirebaseAnalytics(@ApplicationContext context: Context): FirebaseAnalytics? {
        return try {
            if (ensureFirebaseInitialized(context)) {
                FirebaseAnalytics.getInstance(context).apply {
                    setAnalyticsCollectionEnabled(true)
                }
            } else {
                null
            }
        } catch (t: Throwable) {
            Log.e(TAG, "provideFirebaseAnalytics failed", t)
            null
        }
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideGenerativeModel(@ApplicationContext context: Context): GenerativeModel? {
        return createGenerativeModel(context, PRIMARY_GEMINI_MODEL)
    }
}

