package com.sharjeel.e_awaam

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import com.sharjeel.e_awaam.data.preferences.UserPreferencesRepository
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.ui.citizen.EntitlementFinderScreen
import com.sharjeel.e_awaam.ui.citizen.OfflineComplaintsScreen
import com.sharjeel.e_awaam.ui.citizen.RehnumaScreen
import com.sharjeel.e_awaam.ui.citizen.ScamShieldScreen
import com.sharjeel.e_awaam.ui.evidence.EvidenceEngineScreen
import com.sharjeel.e_awaam.ui.home.HomeScreen
import com.sharjeel.e_awaam.ui.kisan.AgriSubsidiesScreen
import com.sharjeel.e_awaam.ui.kisan.CropDoctorScreen
import com.sharjeel.e_awaam.ui.kisan.MandiPricesScreen
import com.sharjeel.e_awaam.ui.kisan.WeatherAdvisoryScreen
import com.sharjeel.e_awaam.ui.onboarding.AudioWalkthroughScreen
import com.sharjeel.e_awaam.ui.onboarding.ConsentPrivacyScreen
import com.sharjeel.e_awaam.ui.onboarding.LanguageSelectionScreen
import com.sharjeel.e_awaam.ui.onboarding.LoginWapsiScreen
import com.sharjeel.e_awaam.ui.onboarding.OtpVerificationScreen
import com.sharjeel.e_awaam.ui.onboarding.PermissionsScreen
import com.sharjeel.e_awaam.ui.onboarding.ProfileSetupScreen
import com.sharjeel.e_awaam.ui.onboarding.SignUpScreen
import com.sharjeel.e_awaam.ui.onboarding.SplashScreen
import com.sharjeel.e_awaam.ui.settings.SettingsPrivacyScreen
import com.sharjeel.e_awaam.ui.theme.EAwaamTheme
import com.sharjeel.e_awaam.ui.vault.BiometricVaultScreen
import com.sharjeel.e_awaam.ui.voice.VoiceAssistantBottomSheet
import com.sharjeel.e_awaam.ui.voice.VoiceConfirmScreen
import com.sharjeel.e_awaam.util.TtsHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Secure vault screens from screenshot capture
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        enableEdgeToEdge()
        setContent {
            EAwaamTheme {
                val context = LocalContext.current
                val prefsRepo = remember { UserPreferencesRepository(context) }
                val selectedLanguage by prefsRepo.selectedLanguage.collectAsState(initial = LanguageTag.URDU)
                val isLoggedIn by prefsRepo.isLoggedIn.collectAsState(initial = false)
                val coroutineScope = rememberCoroutineScope()

                var currentRoute by remember { mutableStateOf("splash") }
                var navOrigin by remember { mutableStateOf("onboarding") } // "onboarding" or "login"
                var showVoiceSheet by remember { mutableStateOf(false) }

                val tts = remember(context) {
                    TtsHelper(context)
                }

                DisposableEffect(tts) {
                    onDispose {
                        tts.shutdown()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentRoute) {
                            // 1. Splash Screen
                            "splash" -> SplashScreen(
                                isReturningUser = isLoggedIn,
                                onSplashFinished = { returning ->
                                    if (returning) {
                                        navOrigin = "login"
                                        currentRoute = "login_wapsi"
                                    } else {
                                        navOrigin = "onboarding"
                                        currentRoute = "language_select"
                                    }
                                }
                            )

                            // 2. Zaban chunna (Language Selection)
                            "language_select" -> LanguageSelectionScreen(
                                onLanguageSelected = { lang ->
                                    coroutineScope.launch {
                                        prefsRepo.setLanguage(lang)
                                        currentRoute = "audio_walkthrough"
                                    }
                                },
                                onPlayPromptAudio = {
                                    tts.speak(
                                        text = "زبان کے بٹن کو دبائیں۔ آپ کو اسی زبان میں آواز سنائی دے گی۔",
                                        lang = LanguageTag.URDU,
                                        utteranceId = "MAIN_LANG_PROMPT"
                                    )
                                },
                                onPreviewLanguageAudio = { lang, sentence ->
                                    tts.speak(
                                        text = sentence,
                                        lang = lang,
                                        utteranceId = "MAIN_LANG_PREVIEW_${lang.name}"
                                    )
                                }
                            )

                            // 3. Audio walkthrough
                            "audio_walkthrough" -> AudioWalkthroughScreen(
                                onNext = { currentRoute = "consent_privacy" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // 4. Consent aur privacy
                            "consent_privacy" -> ConsentPrivacyScreen(
                                onNext = { currentRoute = "permissions" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // 5. Permissions
                            "permissions" -> PermissionsScreen(
                                onGrantPermissions = { currentRoute = "sign_up" },
                                onSkipLater = { currentRoute = "sign_up" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // 6. Sign up
                            "sign_up" -> SignUpScreen(
                                onBack = {
                                    if (navOrigin == "login") {
                                        currentRoute = "login_wapsi"
                                    } else {
                                        currentRoute = "permissions"
                                    }
                                },
                                onSendCode = { phone -> currentRoute = "otp_verify" },
                                onSkipWithoutAccount = { currentRoute = "profile_setup" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // 7. Code verify (OTP)
                            "otp_verify" -> OtpVerificationScreen(
                                onBack = { currentRoute = "sign_up" },
                                onVerifySuccess = { currentRoute = "profile_setup" },
                                onResendCode = { tts.speak("کوڈ دوبارہ بھیج دیا گیا ہے۔", selectedLanguage) },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // 8. Login (wapsi)
                            "login_wapsi" -> LoginWapsiScreen(
                                onBiometricLoginSuccess = {
                                    currentRoute = "profile_setup"
                                },
                                onBiometricLogin = {
                                    currentRoute = "profile_setup"
                                },
                                onPhoneLoginRequested = {
                                    navOrigin = "login"
                                    currentRoute = "sign_up"
                                },
                                onHelpRequested = {
                                    navOrigin = "login"
                                    currentRoute = "sign_up"
                                },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // 9. Profile setup
                            "profile_setup" -> ProfileSetupScreen(
                                onBack = { currentRoute = "login_wapsi" },
                                onCompleteProfile = { name, district, role ->
                                    coroutineScope.launch {
                                        prefsRepo.setLoggedIn(true)
                                        currentRoute = "home"
                                    }
                                },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // 10. Home Dashboard
                            "home" -> HomeScreen(
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts,
                                onNavigateTo = { currentRoute = it }
                            )

                            "voice_confirm" -> VoiceConfirmScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts,
                                onConfirmedYes = { currentRoute = "agri_subsidies" }
                            )

                            "entitlement_finder" -> EntitlementFinderScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage
                            )

                            "service_registry" -> RehnumaScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage
                            )

                            "offline_complaints" -> OfflineComplaintsScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "agri_subsidies" -> AgriSubsidiesScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "weather_advisory" -> WeatherAdvisoryScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "mandi_prices" -> MandiPricesScreen(onBack = { currentRoute = "home" })
                            "crop_doctor" -> CropDoctorScreen(onBack = { currentRoute = "home" })
                            "biometric_vault" -> BiometricVaultScreen(onBack = { currentRoute = "home" })
                            "scam_shield" -> ScamShieldScreen(onBack = { currentRoute = "home" })
                            "evidence_engine" -> EvidenceEngineScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage
                            )
                            "settings_privacy" -> SettingsPrivacyScreen(onBack = { currentRoute = "home" })
                            else -> HomeScreen(
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts,
                                onNavigateTo = { currentRoute = it }
                            )
                        }

                        if (showVoiceSheet) {
                            VoiceAssistantBottomSheet(
                                onDismiss = { showVoiceSheet = false },
                                onNavigateTo = { route ->
                                    showVoiceSheet = false
                                    if (route.isNotBlank()) {
                                        currentRoute = route
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
