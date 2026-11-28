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
import com.sharjeel.e_awaam.ui.citizen.*
import com.sharjeel.e_awaam.ui.evidence.EvidenceEngineScreen
import com.sharjeel.e_awaam.ui.home.FeatureDetailScreen
import com.sharjeel.e_awaam.ui.home.HomeScreen
import com.sharjeel.e_awaam.ui.kisan.*
import com.sharjeel.e_awaam.ui.onboarding.AudioWalkthroughScreen
import com.sharjeel.e_awaam.ui.onboarding.ConsentPrivacyScreen
import com.sharjeel.e_awaam.ui.onboarding.LanguageSelectionScreen
import com.sharjeel.e_awaam.ui.onboarding.LoginWapsiScreen
import com.sharjeel.e_awaam.ui.onboarding.OtpVerificationScreen
import com.sharjeel.e_awaam.ui.onboarding.PermissionsScreen
import com.sharjeel.e_awaam.ui.onboarding.ProfileSetupScreen
import com.sharjeel.e_awaam.ui.onboarding.SignUpScreen
import com.sharjeel.e_awaam.ui.onboarding.SplashScreen
import com.sharjeel.e_awaam.ui.settings.*
import com.sharjeel.e_awaam.ui.theme.EAwaamTheme
import com.sharjeel.e_awaam.ui.vault.*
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
                            // Onboarding flows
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

                            "audio_walkthrough" -> AudioWalkthroughScreen(
                                onNext = { currentRoute = "consent_privacy" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "consent_privacy" -> ConsentPrivacyScreen(
                                onNext = { currentRoute = "permissions" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "permissions" -> PermissionsScreen(
                                onGrantPermissions = { currentRoute = "sign_up" },
                                onSkipLater = { currentRoute = "sign_up" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "sign_up" -> SignUpScreen(
                                onBack = {
                                    if (navOrigin == "login") {
                                        currentRoute = "login_wapsi"
                                    } else {
                                        currentRoute = "permissions"
                                    }
                                },
                                onSendCode = { currentRoute = "otp_verify" },
                                onSkipWithoutAccount = { currentRoute = "profile_setup" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "otp_verify" -> OtpVerificationScreen(
                                onBack = { currentRoute = "sign_up" },
                                onVerifySuccess = { currentRoute = "login_wapsi" },
                                onResendCode = { tts.speak("کوڈ دوبارہ بھیج دیا گیا ہے۔", selectedLanguage) },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "login_wapsi" -> LoginWapsiScreen(
                                onBiometricLoginSuccess = {
                                    coroutineScope.launch {
                                        prefsRepo.setLoggedIn(true)
                                        currentRoute = "profile_setup"
                                    }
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

                            "profile_setup" -> ProfileSetupScreen(
                                onBack = { currentRoute = "login_wapsi" },
                                onCompleteProfile = { _, _, _ ->
                                    coroutineScope.launch {
                                        prefsRepo.setLoggedIn(true)
                                        currentRoute = "home"
                                    }
                                },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // Main Dashboard
                            "home" -> HomeScreen(
                                selectedLanguage = selectedLanguage,
                                onLanguageChange = { lang ->
                                    coroutineScope.launch {
                                        prefsRepo.setLanguage(lang)
                                    }
                                },
                                ttsHelper = tts,
                                onNavigateTo = { currentRoute = it }
                            )

                            "voice_confirm" -> VoiceConfirmScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts,
                                onConfirmedYes = { currentRoute = "f18_agri_subsidies" }
                            )

                            // ==========================================
                            // 1. CITIZEN PILLAR (F01 - F16)
                            // ==========================================
                            "f01_service_guides", "service_guides" -> ServiceGuidesScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f02_dynamic_forms", "dynamic_forms" -> DynamicFormsScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f03_eligibility_check", "eligibility_check" -> EligibilityCheckScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f04_entitlements", "entitlement_finder" -> EntitlementFinderScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage
                            )

                            "f05_offline_complaints", "offline_complaints" -> OfflineComplaintsScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f06_evidence_kit", "evidence_engine" -> EvidenceEngineScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage
                            )

                            "f07_ledger_verify", "ledger_verify" -> LedgerVerifyScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f08_doc_checklist", "doc_checklist" -> DocChecklistScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f09_voice_form_fill", "voice_form_fill" -> VoiceFormFillScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f10_guide_audio", "guide_audio" -> GuideAudioScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f11_scheme_compare", "scheme_compare" -> SchemeCompareScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f12_deadlines", "deadlines" -> DeadlinesScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f13_complaint_draft", "complaint_draft" -> ComplaintDraftScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f14_receipt_hash", "receipt_hash" -> ReceiptHashScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f15_appeal_guide", "appeal_guide" -> AppealGuideScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f16_citizen_help", "citizen_help" -> CitizenHelpScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // ==========================================
                            // 2. KISAN PILLAR (F17 - F32)
                            // ==========================================
                            "f17_input_check", "input_check" -> InputCheckScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f18_agri_subsidies", "agri_subsidies" -> AgriSubsidiesScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f19_crop_doctor", "crop_doctor" -> CropDoctorScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f20_crop_damage", "crop_damage" -> CropDamageScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f21_mandi_rates", "mandi_prices" -> MandiPricesScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f22_weather_advisory", "weather_advisory" -> WeatherAdvisoryScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f23_crop_calendar", "crop_calendar" -> CropCalendarScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f24_fertilizer_guide", "fertilizer_guide" -> FertilizerGuideScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f25_seed_verify", "seed_verify" -> SeedVerifyScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f26_subsidy_voucher", "subsidy_voucher" -> SubsidyVoucherScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f27_pest_alert", "pest_alert" -> PestAlertScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f28_irrigation_tip", "irrigation_tip" -> IrrigationTipScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f29_harvest_guide", "harvest_guide" -> HarvestGuideScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f30_mandi_calc", "mandi_calc" -> MandiCalcScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f31_soil_tip", "soil_tip" -> SoilTipScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f32_kisan_help", "kisan_help" -> KisanHelpScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // ==========================================
                            // 3. VAULT & SAFETY (F33 - F43)
                            // ==========================================
                            "f33_biometric_vault", "biometric_vault" -> BiometricVaultScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f34_scam_shield", "scam_shield" -> ScamShieldScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f35_label_reader", "label_reader" -> LabelReaderScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f36_private_space", "private_space" -> PrivateSpaceScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f37_cnic_card", "cnic_card" -> CnicCardScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f38_voucher_lock", "voucher_lock" -> VoucherLockScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f39_expiry_alert", "expiry_alert" -> ExpiryAlertScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f40_batch_check", "batch_check" -> BatchCheckScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f41_qr_verify", "qr_verify" -> QrVerifyScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f42_fake_sms_alert", "fake_sms_alert" -> FakeSmsAlertScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f43_safety_guide", "safety_guide" -> SafetyGuideScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // ==========================================
                            // 4. TOOLS & HELP (F44 - F54)
                            // ==========================================
                            "f44_reminders", "reminders" -> RemindersScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f45_assisted_mode", "assisted_mode" -> AssistedModeScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f46_submission_tracker", "status_tracker", "submission_tracker" -> SubmissionTrackerScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f47_settings_privacy", "settings_privacy" -> SettingsPrivacyScreen(
                                onBack = { currentRoute = "home" },
                                selectedLanguage = selectedLanguage
                            )

                            "f48_language_packs", "language_packs" -> LanguagePacksScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f49_voice_help", "voice_help" -> VoiceHelpScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f50_sync_queue", "sync_queue" -> SyncQueueScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f51_consent_control", "consent_control" -> ConsentControlScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f52_data_export", "data_export" -> DataExportScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f53_data_delete", "data_delete" -> DataDeleteScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            "f54_app_info", "app_info" -> AppInfoScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage,
                                ttsHelper = tts
                            )

                            // Fallback for registry or custom guides
                            "service_registry" -> RehnumaScreen(
                                onBack = { currentRoute = "home" },
                                onNavigateTo = { currentRoute = it },
                                selectedLanguage = selectedLanguage
                            )

                            else -> {
                                FeatureDetailScreen(
                                    featureKey = currentRoute,
                                    onBack = { currentRoute = "home" },
                                    onNavigateTo = { currentRoute = it },
                                    selectedLanguage = selectedLanguage,
                                    ttsHelper = tts
                                )
                            }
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