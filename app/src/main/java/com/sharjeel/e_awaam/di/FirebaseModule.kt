package com.sharjeel.e_awaam.di

import android.content.Context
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
import javax.inject.Singleton

/**
 * Hilt Module responsible for providing Firebase ecosystem services
 * (Analytics & AI Generative Models) across the application.
 * Uses Firebase AI Logic SDK with Gemini model 'gemini-4-hydrogen'.
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    private const val TAG = "FirebaseModule"

    const val PRIMARY_GEMINI_MODEL = "gemini-4-hydrogen"

    private val FALLBACK_GEMINI_MODELS = listOf(
        PRIMARY_GEMINI_MODEL,
        "gemini-3.5-flash",
        "gemini-3.6-flash"
    ).distinct()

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
        return try {
            val appCtx = context.applicationContext ?: context
            ensureFirebaseInitialized(appCtx)
            if (FirebaseApp.getApps(appCtx).isEmpty()) {
                Log.w(TAG, "FirebaseApp is empty; cannot create GenerativeModel($modelName)")
                null
            } else {
                Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(modelName)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "createGenerativeModel failed for model=$modelName", t)
            null
        }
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

        val candidates = buildList {
            if (primaryModel != null) {
                add(PRIMARY_GEMINI_MODEL to primaryModel)
            }
            for (name in FALLBACK_GEMINI_MODELS) {
                if (primaryModel == null || name != PRIMARY_GEMINI_MODEL) {
                    add(name to createGenerativeModel(context, name))
                }
            }
        }

        for ((modelName, model) in candidates) {
            if (model == null) continue
            try {
                val response = model.generateContent(content)
                val text = response.text?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    Log.d(TAG, "generateContent succeeded with model=$modelName")
                    return text
                }
            } catch (e: ServerException) {
                Log.w(TAG, "Firebase App Check token invalid/enforced for model=$modelName: ${e.message}. Falling back to local Voice Brain.")
                return ""
            } catch (t: Throwable) {
                Log.w(TAG, "generateContent failed for model=$modelName: ${t.message}")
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

        val candidates = buildList {
            if (primaryModel != null) {
                add(PRIMARY_GEMINI_MODEL to primaryModel)
            }
            for (name in FALLBACK_GEMINI_MODELS) {
                if (primaryModel == null || name != PRIMARY_GEMINI_MODEL) {
                    add(name to createGenerativeModel(context, name))
                }
            }
        }

        for ((modelName, model) in candidates) {
            if (model == null) continue
            try {
                val response = model.generateContent(prompt)
                val text = response.text?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    return text
                }
            } catch (e: ServerException) {
                Log.w(TAG, "Firebase App Check token invalid/enforced for model=$modelName: ${e.message}. Falling back to local Voice Brain.")
                return ""
            } catch (t: Throwable) {
                Log.w(TAG, "generateTextWithFallback failed for model=$modelName: ${t.message}")
            }
        }
        return ""
    }

    suspend fun generateTextWithFallback(
        primaryModel: GenerativeModel?,
        prompt: String
    ): String {
        if (prompt.isBlank() || primaryModel == null) return ""
        return try {
            primaryModel.generateContent(prompt).text?.trim().orEmpty()
        } catch (e: ServerException) {
            Log.w(TAG, "Firebase App Check token invalid for primaryModel: ${e.message}. Falling back to local Voice Brain.")
            ""
        } catch (t: Throwable) {
            Log.w(TAG, "generateTextWithFallback(primaryModel) failed: ${t.message}")
            ""
        }
    }

    // =================================================================
    // 1. FIREBASE ANALYTICS PROVIDER
    // =================================================================

    @Provides
    @Singleton
    @JvmStatic
    fun provideFirebaseAnalytics(@ApplicationContext context: Context): FirebaseAnalytics? {
        return try {
            ensureFirebaseInitialized(context)
            if (FirebaseApp.getApps(context).isNotEmpty()) {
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

    // =================================================================
    // 2. FIREBASE AI / GENERATIVE MODEL PROVIDER
    // =================================================================

    @Provides
    @Singleton
    @JvmStatic
    fun provideGenerativeModel(@ApplicationContext context: Context): GenerativeModel? {
        return createGenerativeModel(context, PRIMARY_GEMINI_MODEL)
    }
}
