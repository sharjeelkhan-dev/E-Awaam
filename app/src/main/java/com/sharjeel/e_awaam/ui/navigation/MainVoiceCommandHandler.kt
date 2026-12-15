package com.sharjeel.e_awaam.ui.navigation

import androidx.navigation.NavHostController
import com.sharjeel.e_awaam.domain.engine.VoiceAiEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun handleDynamicVoiceResult(
    scope: CoroutineScope,
    voiceAiEngine: VoiceAiEngine,
    navController: NavHostController,
    spokenText: String,
    isOnline: Boolean,
    onMessage: (String) -> Unit
) {
    val cleanText = spokenText.trim()
    if (cleanText.isBlank()) {
        onMessage("Kuch sunai nahi diya, dobara bolein.")
        return
    }

    scope.launch {
        val targetRoute = voiceAiEngine.resolveDynamicRoute(
            spokenText = cleanText,
            allowedRoutes = AppVoiceTargets.routesWithDescriptions,
            isOnline = isOnline
        )

        if (targetRoute != null) {
            navController.navigate(targetRoute) {
                launchSingleTop = true
            }
        } else {
            onMessage("Is command ke mutabiq koi screen nahi mili: \"$cleanText\"")
        }
    }
}