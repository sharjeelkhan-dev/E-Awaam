package com.sharjeel.e_awaam.ui.onboarding

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.model.LanguageTag
import com.sharjeel.e_awaam.util.TtsHelper
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val HeaderGreen = Color(0xFF1E5E24)
private val ScreenBg = Color(0xFFF6F8F6)
private val BannerSageBg = Color(0xFFE7F0E6)
private val BannerSageBorder = Color(0xFFD6E4D5)
private val CardBg = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFDCE7DC)
private val ActiveCardBg = Color(0xFFEBF4FD)
private val BadgeBlue = Color(0xFF1361BA)
private val NoticeYellowBg = Color(0xFFFEF9E7)
private val NoticeYellowBorder = Color(0xFFF5E2A1)
private val NoticeYellowText = Color(0xFF744210)
private val DarkText = Color(0xFF111812)

private const val PERMISSIONS_TITLE = "ضروری اجازتیں"
private const val PERMISSIONS_SUBTITLE = "Permissions"
private const val BANNER_TEXT = "مائیک، کیمرہ اور لوکیشن صرف ضرورت پر استعمال ہوتے ہیں۔"
private const val NOTICE_TEXT = "اجازت نہ دیں تو بھی ایپ بڑے بٹنوں سے چلتی ہے۔"
private const val SKIP_BUTTON_TEXT = "بعد میں"
private const val GRANT_BUTTON_TEXT = "اجازت دیں"

private const val ID_BANNER = "PERM_1"
private const val ID_MIC = "PERM_MIC"
private const val ID_CAM = "PERM_CAM"
private const val ID_LOC = "PERM_LOC"
private const val ID_NOTICE = "PERM_NOTICE"

private data class PermissionItemUi(
    val id: String,
    val label: String,
    val speechText: String,
    val icon: ImageVector
)

private fun buildPermissionItems(): List<PermissionItemUi> = listOf(
    PermissionItemUi(
        id = ID_MIC,
        label = "مائیک: بول کر کام کے لیے",
        speechText = "مائیک: بول کر کام کے لیے۔",
        icon = Icons.Outlined.Mic
    ),
    PermissionItemUi(
        id = ID_CAM,
        label = "کیمرہ: ثبوت اور لیبل کے لیے",
        speechText = "کیمرہ: ثبوت اور لیبل کے لیے۔",
        icon = Icons.Outlined.CameraAlt
    ),
    PermissionItemUi(
        id = ID_LOC,
        label = "لوکیشن: ثبوت پر جگہ لکھنے کے لیے",
        speechText = "لوکیشن: ثبوت پر جگہ لکھنے کے لیے۔",
        icon = Icons.Outlined.LocationOn
    )
)

@Composable
fun PermissionsScreen(
    onGrantPermissions: (Map<String, Boolean>) -> Unit,
    onSkipLater: () -> Unit,
    selectedLanguage: LanguageTag = LanguageTag.URDU,
    ttsHelper: TtsHelper? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scrollState = rememberScrollState()
    val items = remember { buildPermissionItems() }
    var activeAudioId by remember { mutableStateOf<String?>(null) }

    val activeTts = ttsHelper ?: remember(context, isPreview) {
        if (isPreview) null else TtsHelper(context)
    }

    fun stopSpeech() {
        activeAudioId = null
        if (!isPreview) {
            activeTts?.stop()
        }
    }

    fun toggleSpeak(text: String, id: String) {
        if (activeAudioId == id) {
            stopSpeech()
            return
        }
        activeAudioId = id
        if (!isPreview) {
            activeTts?.stop()
            activeTts?.speak(text, selectedLanguage, id)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        onGrantPermissions(results)
    }

    LaunchedEffect(activeAudioId, isPreview) {
        val currentId = activeAudioId ?: return@LaunchedEffect
        if (isPreview) return@LaunchedEffect
        delay(2800L.milliseconds)
        if (activeAudioId == currentId) {
            activeAudioId = null
        }
    }

    DisposableEffect(activeTts, isPreview) {
        onDispose {
            if (!isPreview) {
                activeTts?.stop()
                if (ttsHelper == null) {
                    activeTts?.shutdown()
                }
            }
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderGreen)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = PERMISSIONS_TITLE,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = PERMISSIONS_SUBTITLE,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 11.sp
                )
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ScreenBg,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            stopSpeech()
                            onSkipLater()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        border = BorderStroke(1.2.dp, HeaderGreen),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = SKIP_BUTTON_TEXT,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = HeaderGreen
                        )
                    }

                    Button(
                        onClick = {
                            stopSpeech()
                            if (isPreview) {
                                onGrantPermissions(emptyMap())
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.RECORD_AUDIO,
                                        Manifest.permission.CAMERA,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = GRANT_BUTTON_TEXT,
                            fontSize = 16.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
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
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val isBannerSpeaking = activeAudioId == ID_BANNER
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .semantics { role = Role.Button }
                    .clickable { toggleSpeak(BANNER_TEXT, ID_BANNER) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isBannerSpeaking) Color(0xFFD9EAD8) else BannerSageBg
                ),
                border = BorderStroke(
                    width = if (isBannerSpeaking) 1.5.dp else 1.dp,
                    color = if (isBannerSpeaking) HeaderGreen else BannerSageBorder
                ),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(HeaderGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isBannerSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isBannerSpeaking) "Stop audio" else "Audio Instruction",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = BANNER_TEXT,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            items.forEach { item ->
                val isSelected = activeAudioId == item.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .semantics { role = Role.Button }
                        .clickable { toggleSpeak(item.speechText, item.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) ActiveCardBg else CardBg
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) BadgeBlue else CardBorder
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BadgeBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.Stop else item.icon,
                                contentDescription = if (isSelected) "Stop" else null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = item.label,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            val isNoticeSpeaking = activeAudioId == ID_NOTICE
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .semantics { role = Role.Button }
                    .clickable { toggleSpeak(NOTICE_TEXT, ID_NOTICE) },
                colors = CardDefaults.cardColors(containerColor = NoticeYellowBg),
                border = BorderStroke(
                    width = if (isNoticeSpeaking) 1.5.dp else 1.dp,
                    color = if (isNoticeSpeaking) NoticeYellowText else NoticeYellowBorder
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = NoticeYellowText,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = NOTICE_TEXT,
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        color = NoticeYellowText,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Permissions Screen Preview")
@Composable
private fun PermissionsScreenPreview() {
    PermissionsScreen(
        onGrantPermissions = {},
        onSkipLater = {}
    )
}