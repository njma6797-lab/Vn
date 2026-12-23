package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VnAmber
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnWhite
import com.example.util.VnIntroAudio
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Netflix-style cinematic intro:
 * - Letter V slides in from the left, letter N slides in from the right
 * - Crimson collision flash, expanding shockwave, and radial light rays
 * - Synthesized cinematic audio sting ("ta-dum") via AudioTrack (zero permissions)
 * - Auto-advances with NO Skip button
 * - Official site name & domain immediately visible at the bottom
 */
@Composable
fun CinematicSplashScreen(
    reducedMotion: Boolean,
    onFinished: () -> Unit
) {
    val letterOffset = remember { Animatable(if (reducedMotion) 0f else 420f) }
    val letterAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val flashScale = remember { Animatable(0f) }
    val flashAlpha = remember { Animatable(0f) }
    val shockwaveScale = remember { Animatable(0.35f) }
    val shockwaveAlpha = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val dividerScale = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val sloganAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val timelineProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    var dismissed by remember { mutableStateOf(false) }

    DisposableEffect(reducedMotion) {
        val stopAudio = if (reducedMotion) ({}) else VnIntroAudio.playCinematicSting()
        onDispose { stopAudio() }
    }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            delay(650L)
            if (!dismissed) {
                dismissed = true
                onFinished()
            }
        } else {
            launch { timelineProgress.animateTo(1f, tween(2450, easing = LinearEasing)) }
            launch { letterAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
            letterOffset.animateTo(0f, tween(680, easing = FastOutSlowInEasing))

            // Impact flash & shockwave when V and N collide
            launch {
                flashAlpha.animateTo(0.95f, tween(90))
                flashAlpha.animateTo(0f, tween(480, easing = FastOutSlowInEasing))
            }
            launch {
                flashScale.animateTo(2.8f, tween(540, easing = FastOutSlowInEasing))
            }
            launch {
                shockwaveAlpha.animateTo(0.85f, tween(80))
                shockwaveAlpha.animateTo(0f, tween(950, easing = FastOutSlowInEasing))
            }
            launch {
                shockwaveScale.animateTo(3.6f, tween(1020, easing = FastOutSlowInEasing))
            }

            launch { wordmarkAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
            delay(160L)
            launch { dividerScale.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
            sloganAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
            delay(900L)
            if (!dismissed) {
                dismissed = true
                onFinished()
            }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
            .testTag("cinematic_splash_root")
    ) {
        // Atmospheric radial rays + shockwave
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val maxR = size.maxDimension * 0.9f
            if (!reducedMotion) {
                for (i in 0 until 12) {
                    val angle = (i * 30f + timelineProgress.value * 18f) * (Math.PI / 180.0)
                    val end = Offset(
                        x = center.x + (cos(angle) * maxR).toFloat(),
                        y = center.y + (sin(angle) * maxR).toFloat()
                    )
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                (if (i % 2 == 0) VnRed else VnAmber).copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            start = center,
                            end = end
                        ),
                        start = center,
                        end = end,
                        strokeWidth = if (i % 2 == 0) 20f else 9f
                    )
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VnRed.copy(alpha = 0.30f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.65f
                )
            )
            if (shockwaveAlpha.value > 0.01f) {
                drawCircle(
                    color = VnRed.copy(alpha = shockwaveAlpha.value),
                    radius = 52.dp.toPx() * shockwaveScale.value,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }

        // Center V (from left) + N (from right) collision stage
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(width = 240.dp, height = 140.dp)) {
                if (flashAlpha.value > 0.01f) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .scale(flashScale.value)
                            .alpha(flashAlpha.value)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(VnWhite, VnRed, Color.Transparent))
                            )
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "V",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 112.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 112.sp
                        ),
                        color = VnRed,
                        modifier = Modifier
                            .offset { IntOffset(-letterOffset.value.roundToInt(), 0) }
                            .alpha(letterAlpha.value)
                    )
                    Text(
                        text = "N",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 112.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 112.sp
                        ),
                        color = VnWhite,
                        modifier = Modifier
                            .offset { IntOffset(letterOffset.value.roundToInt(), 0) }
                            .alpha(letterAlpha.value)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(wordmarkAlpha.value)
            ) {
                Text(
                    text = "VN",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 30.sp,
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = VnWhite
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "DIGITAL",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 30.sp,
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = VnRed
                )
            }

            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width((84.dp * dividerScale.value).coerceAtLeast(2.dp))
                    .height(2.dp)
                    .alpha(dividerScale.value)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, VnRed, Color.Transparent)))
            )
            Spacer(Modifier.height(12.dp))

            Text(
                text = "CREATE. CONNECT. INSPIRE.",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 3.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = VnGray,
                modifier = Modifier.alpha(sloganAlpha.value)
            )
        }

        // Official site name & domain immediately visible at the bottom — NO Skip button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 36.dp, vertical = 26.dp)
        ) {
            Text(
                text = "VN DIGITAL",
                style = MaterialTheme.typography.labelLarge.copy(
                    letterSpacing = 2.4.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = VnWhite
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "vndigital.duckdns.org",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = VnRed
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(VnBorder.copy(alpha = 0.55f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(timelineProgress.value.coerceIn(0f, 1f))
                        .height(2.dp)
                        .background(VnRed)
                )
            }
        }
    }
}
