package com.sharjeel.e_awaam.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val DarkGreenBg = Color(0xFF1E5E24)
private val AccentGold = Color(0xFFF6C445)
private val SoftWhite = Color.White

private const val SPLASH_TITLE = "ای عوام"
private const val SPLASH_TAGLINE = "آپ کی آواز، آپ کا حق"
private const val SPLASH_SUB_HINT = "آواز اور بھروسے کے ساتھ ہر شہری اور کسان کے لیے"

@Composable
fun SplashScreen(
    onSplashFinished: (isReturningUser: Boolean) -> Unit,
    isReturningUser: Boolean = false,
    splashDurationMs: Long = 1600L
) {
    val isPreview = LocalInspectionMode.current

    val logoScale = remember { Animatable(if (isPreview) 1f else 0.86f) }
    val contentAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val textOffsetY = remember { Animatable(if (isPreview) 0f else 18f) }

    val pulseTransition = rememberInfiniteTransition(label = "audience_pulse")
    val haloScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_scale"
    )
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    LaunchedEffect(isPreview, isReturningUser, splashDurationMs) {
        if (isPreview) return@LaunchedEffect

        launch {
            logoScale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
        launch {
            contentAlpha.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        launch {
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }

        delay(splashDurationMs.milliseconds)
        onSplashFinished(isReturningUser)
    }

    Scaffold(
        containerColor = DarkGreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Gentle voice-wave halo + Shield & Mic emblem for low-literacy & rural users
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .semantics {
                        contentDescription = "E-Awam voice and citizen protection emblem"
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(106.dp)
                        .scale(if (isPreview) 1f else haloScale)
                        .alpha(if (isPreview) 0.14f else haloAlpha)
                        .clip(CircleShape)
                        .background(SoftWhite)
                )

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(logoScale.value)
                        .clip(CircleShape)
                        .background(SoftWhite),
                    contentAlignment = Alignment.Center
                ) {
                    EAwamShieldMicLogo(
                        modifier = Modifier.size(62.dp),
                        shieldColor = DarkGreenBg,
                        accentColor = AccentGold
                    )
                }
            }
            Column(
                modifier = Modifier
                    .alpha(contentAlpha.value)
                    .padding(top = textOffsetY.value.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = SPLASH_TITLE,
                    color = SoftWhite,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = SPLASH_TAGLINE,
                    color = SoftWhite.copy(alpha = 0.95f),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = SPLASH_SUB_HINT,
                        color = SoftWhite.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            LinearProgressIndicator(
                modifier = Modifier
                    .size(width = 128.dp, height = 6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = SoftWhite,
                trackColor = SoftWhite.copy(alpha = 0.28f)
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun EAwamShieldMicLogo(
    modifier: Modifier = Modifier,
    shieldColor: Color,
    accentColor: Color
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Protective shield outline representing trust, vault, and rights
        val shieldPath = Path().apply {
            moveTo(w * 0.50f, h * 0.06f)
            cubicTo(w * 0.72f, h * 0.12f, w * 0.86f, h * 0.16f, w * 0.86f, h * 0.22f)
            lineTo(w * 0.86f, h * 0.48f)
            cubicTo(w * 0.86f, h * 0.71f, w * 0.69f, h * 0.86f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.31f, h * 0.86f, w * 0.14f, h * 0.71f, w * 0.14f, h * 0.48f)
            lineTo(w * 0.14f, h * 0.22f)
            cubicTo(w * 0.14f, h * 0.16f, w * 0.28f, h * 0.12f, w * 0.50f, h * 0.06f)
            close()
        }

        drawPath(
            path = shieldPath,
            color = shieldColor,
            style = Stroke(width = w * 0.065f, join = StrokeJoin.Round)
        )

        // Voice microphone capsule inside shield representing spoken access
        val micWidth = w * 0.19f
        val micHeight = h * 0.28f
        val micLeft = w * 0.50f - micWidth / 2f
        val micTop = h * 0.27f

        drawRoundRect(
            color = shieldColor,
            topLeft = Offset(micLeft, micTop),
            size = Size(micWidth, micHeight),
            cornerRadius = CornerRadius(micWidth / 2f, micWidth / 2f),
            style = Stroke(width = w * 0.055f)
        )

        // Microphone cradle & stand
        val cradlePath = Path().apply {
            moveTo(w * 0.34f, h * 0.51f)
            cubicTo(w * 0.34f, h * 0.65f, w * 0.66f, h * 0.65f, w * 0.66f, h * 0.51f)
        }
        drawPath(
            path = cradlePath,
            color = shieldColor,
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
        )

        drawLine(
            color = shieldColor,
            start = Offset(w * 0.50f, h * 0.62f),
            end = Offset(w * 0.50f, h * 0.72f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )

        // Subtle gold acoustic arcs on the right side for visual clarity at a glance
        drawArc(
            color = accentColor,
            startAngle = -35f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(w * 0.54f, h * 0.30f),
            size = Size(w * 0.22f, h * 0.28f),
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Splash Screen Preview")
@Composable
private fun SplashScreenPreview() {
    SplashScreen(onSplashFinished = {})
}