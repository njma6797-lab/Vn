package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CinematicSplashScreen(
    reducedMotion: Boolean,
    onFinished: () -> Unit
) {
    val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.88f) }
    val beamProgress = remember { Animatable(-0.2f) }
    val wordmarkAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val sloganAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            delay(650L)
            onFinished()
        } else {
            delay(120L)
            launch { logoAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
            logoScale.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
            beamProgress.animateTo(1.25f, tween(620, easing = FastOutSlowInEasing))
            wordmarkAlpha.animateTo(1f, tween(380))
            sloganAlpha.animateTo(1f, tween(420))
            delay(360L)
            onFinished()
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        // Subtle radial red studio glow behind the mark
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VnRed.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height * 0.44f),
                    radius = size.minDimension * 0.58f
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(148.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vn_icon_foreground),
                    contentDescription = "VN Digital Brand Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                if (!reducedMotion) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val x = size.width * beamProgress.value
                        val bandWidth = size.width * 0.24f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    VnRed.copy(alpha = 0.55f),
                                    Color.Transparent
                                ),
                                start = Offset(x - bandWidth, 0f),
                                end = Offset(x + bandWidth, size.height)
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "VN DIGITAL",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 30.sp,
                    letterSpacing = 6.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = VnWhite,
                modifier = Modifier.alpha(wordmarkAlpha.value)
            )

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 2.dp)
                    .alpha(sloganAlpha.value)
                    .background(VnRed)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "CREATE. CONNECT. INSPIRE.",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 3.2.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = VnGray,
                modifier = Modifier.alpha(sloganAlpha.value)
            )
        }
    }
}
