package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Multi-stage cinematic VN Digital startup sequence:
 * 1. Obsidian studio canvas with architectural grid & radial red bloom
 * 2. Expanding aperture ring + crisp spring-scaled VN monogram
 * 3. Diagonal crimson light beam sweep with specular highlight flare
 * 4. Wordmark lift + crimson divider expansion + slogan fade-in
 * 5. Progress timeline bar + tap-to-skip accessibility support
 */
@Composable
fun CinematicSplashScreen(
    reducedMotion: Boolean,
    onFinished: () -> Unit
) {
    val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.78f) }
    val ringScale = remember { Animatable(if (reducedMotion) 1f else 0.55f) }
    val ringAlpha = remember { Animatable(if (reducedMotion) 0.35f else 0f) }
    val beamProgress = remember { Animatable(-0.35f) }
    val wordmarkAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val wordmarkOffsetY = remember { Animatable(if (reducedMotion) 0f else 28f) }
    val dividerScale = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val sloganAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val timelineProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    var dismissed by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!dismissed) {
            dismissed = true
            onFinished()
        }
    }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            delay(550L)
            finishOnce()
        } else {
            launch {
                timelineProgress.animateTo(1f, tween(2150, easing = LinearEasing))
            }
            delay(90L)
            launch {
                logoAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
            }
            launch {
                ringAlpha.animateTo(0.85f, tween(420, easing = FastOutSlowInEasing))
                ringAlpha.animateTo(0.22f, tween(800, easing = FastOutSlowInEasing))
            }
            launch {
                ringScale.animateTo(1.18f, tween(1150, easing = FastOutSlowInEasing))
            }
            logoScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)
            )
            beamProgress.animateTo(1.35f, tween(680, easing = FastOutSlowInEasing))
            launch {
                wordmarkAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            }
            launch {
                wordmarkOffsetY.animateTo(0f, tween(460, easing = FastOutSlowInEasing))
            }
            delay(180L)
            launch {
                dividerScale.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
            }
            sloganAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            delay(380L)
            finishOnce()
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { finishOnce() }
            .testTag("cinematic_splash_root")
    ) {
        // Atmospheric architectural studio grid + radial crimson bloom
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridStep = 64.dp.toPx()
            val gridColor = VnBorder.copy(alpha = 0.22f)
            var x = 0f
            while (x <= size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.7f)
                x += gridStep
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7f)
                y += gridStep
            }

            // Primary crimson bloom behind monogram
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VnRed.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height * 0.43f),
                    radius = size.minDimension * 0.62f
                )
            )
            // Subtle bottom vignette
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to VnBlack.copy(alpha = 0.55f),
                    0.4f to Color.Transparent,
                    0.85f to VnBlack.copy(alpha = 0.85f),
                    1.0f to VnBlack
                )
            )
        }

        // Top subtle Skip affordance (48dp touch target)
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .align(Alignment.TopCenter)
        ) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = VnSurface.copy(alpha = 0.7f),
                modifier = Modifier
                    .height(48.dp)
                    .clickable { finishOnce() }
                    .testTag("splash_skip_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 18.dp)
                ) {
                    Text(
                        text = "SKIP",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.8.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = VnGray
                    )
                }
            }
        }

        // Center Brand Choreography
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(196.dp)
            ) {
                // Expanding kinetic aperture ring
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(ringScale.value)
                        .alpha(ringAlpha.value)
                ) {
                    drawCircle(
                        color = VnRed.copy(alpha = 0.6f),
                        radius = size.minDimension * 0.48f,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = VnWhite.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.42f,
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 16f), 0f),
                            cap = StrokeCap.Round
                        )
                    )
                }

                // Monogram emblem + crimson laser beam sweep
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(144.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                        .clip(RoundedCornerShape(28.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.vn_icon_foreground),
                        contentDescription = "VN Digital Brand Emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!reducedMotion) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width * beamProgress.value
                            val band = size.width * 0.28f
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        VnRed.copy(alpha = 0.68f),
                                        VnWhite.copy(alpha = 0.55f),
                                        VnRed.copy(alpha = 0.4f),
                                        Color.Transparent
                                    ),
                                    start = Offset(cx - band, 0f),
                                    end = Offset(cx + band, size.height)
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .offset { IntOffset(0, wordmarkOffsetY.value.roundToInt()) }
                    .alpha(wordmarkAlpha.value)
            ) {
                Text(
                    text = "VN",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 34.sp,
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = VnWhite
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "DIGITAL",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 34.sp,
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = VnRed
                )
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .width((84.dp * dividerScale.value).coerceAtLeast(2.dp))
                    .height(2.dp)
                    .alpha(dividerScale.value)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, VnRed, Color.Transparent)
                        )
                    )
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "CREATE. CONNECT. INSPIRE.",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 3.4.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = VnGray,
                modifier = Modifier.alpha(sloganAlpha.value)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "GLOBAL CREATIVE NETWORK",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.4.sp
                ),
                color = VnGray.copy(alpha = 0.6f),
                modifier = Modifier.alpha(sloganAlpha.value)
            )
        }

        // Bottom timeline progress hairline
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 40.dp, vertical = 28.dp)
        ) {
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
