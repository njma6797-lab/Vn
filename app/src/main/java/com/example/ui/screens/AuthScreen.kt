package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.LocalVnStrings
import com.example.data.VnDirectoryData
import com.example.data.firebase.onGoogleSignInClicked
import com.example.ui.components.VnLogoMark
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite

private data class AccountPreviewOption(
    val key: String,
    val labelEn: String,
    val labelAr: String,
    val icon: ImageVector
)

private val accountModes = listOf(
    AccountPreviewOption("professional", "Professional", "محترف مبدع", Icons.Outlined.Person),
    AccountPreviewOption("business", "Brand / Agency", "شركة / علامة", Icons.Outlined.Business),
    AccountPreviewOption("vn_applicant", "Team Applicant", "متقدم للفريق", Icons.Outlined.Groups),
    AccountPreviewOption("vn_team", "Verified Member", "عضو موثق", Icons.Outlined.Verified)
)

@Composable
fun AuthScreen(
    isFirebaseConfigured: Boolean,
    language: String,
    onLanguageChange: (String) -> Unit,
    onAuthSuccess: () -> Unit,
    onEnterLocalMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalVnStrings.current
    val isArabic = language == "ar"
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedMode by remember { mutableStateOf("professional") }
    var showCloudDiagnostics by remember { mutableStateOf(false) }
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { contentVisible = true }

    // Subtle ambient Ken Burns drift + radial crimson glow pulse
    val infiniteTransition = rememberInfiniteTransition(label = "auth_ambient")
    val heroScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
    ) {
        // Animated editorial hero background
        Image(
            painter = painterResource(id = R.drawable.img_vn_social_cover),
            contentDescription = "VN Digital Global Creative Network",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    scaleX = heroScale
                    scaleY = heroScale
                }
        )

        // Cinematic dark gradient veil + subtle breathing crimson rim light
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to VnBlack.copy(alpha = 0.38f),
                        0.28f to VnBlack.copy(alpha = 0.72f),
                        0.50f to VnBlack,
                        1.0f to VnBlack
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VnRed.copy(alpha = glowAlpha), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.26f),
                    radius = size.minDimension * 0.65f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Top Brand & Controls Bar
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VnLogoMark(size = 34.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "VN",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    letterSpacing = 1.6.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VnWhite
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "DIGITAL",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    letterSpacing = 1.8.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VnRed
                            )
                        }
                        // Live Cloud Status Indicator
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.clickable { showCloudDiagnostics = true }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isFirebaseConfigured) VnEmerald else VnRed)
                            )
                            Text(
                                text = if (isFirebaseConfigured) {
                                    if (isArabic) "السحابة متصلة" else "Cloud Live"
                                } else {
                                    if (isArabic) "الوضع المحلي" else "Local Mode"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = VnGray
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = VnSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, VnBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onLanguageChange(if (isArabic) "en" else "ar") }
                        .testTag("auth_language_toggle")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = "Switch language",
                            tint = VnRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isArabic) "English" else "العربية",
                            style = MaterialTheme.typography.labelLarge,
                            color = VnWhite
                        )
                    }
                }
            }

            Spacer(Modifier.height(104.dp))

            // Staggered Animated Headline & Auth Card
            AnimatedVisibility(
                visible = contentVisible,
                enter = fadeIn(tween(500)) + slideInVertically(tween(550)) { it / 6 }
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = VnRed.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, VnRed.copy(alpha = 0.45f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = VnRed,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = strings.slogan,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VnWhite
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.headlineLarge,
                        color = VnWhite
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.authSubtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = VnGray
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Interactive Creative Disciplines Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(VnDirectoryData.categories.entries.toList()) { (catName, roles) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VnSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, VnBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(VnRed)
                            )
                            Text(
                                text = catName,
                                style = MaterialTheme.typography.labelMedium,
                                color = VnWhite
                            )
                            Text(
                                text = "${roles.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = VnGray
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Glassmorphic Sign-In Card (#151518 surface)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = VnSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, VnBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isArabic) "اختر مسارك الإبداعي" else "Select Your Workspace",
                            style = MaterialTheme.typography.titleMedium,
                            color = VnWhite
                        )
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = VnSurfaceElevated,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { showCloudDiagnostics = true }
                                .testTag("auth_diagnostics_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "Firebase configuration status",
                                    tint = VnGray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Account Type Mode Selector
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(accountModes) { option ->
                            val selected = selectedMode == option.key
                            val bg by animateColorAsState(
                                targetValue = if (selected) VnRed.copy(alpha = 0.18f) else VnSurfaceElevated,
                                label = "mode_bg"
                            )
                            val border by animateColorAsState(
                                targetValue = if (selected) VnRed else VnBorder,
                                label = "mode_border"
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, border),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { selectedMode = option.key }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = null,
                                        tint = if (selected) VnRed else VnGray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isArabic) option.labelAr else option.labelEn,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) VnWhite else VnGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Safe Firebase Status Banner
                    if (!isFirebaseConfigured) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF211312),
                            border = BorderStroke(1.dp, VnRed.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudOff,
                                    contentDescription = "Offline configuration notice",
                                    tint = VnRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.firebaseNotConfiguredBanner,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VnWhite
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VnEmerald.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, VnEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = "Cloud Firestore ready",
                                    tint = VnEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.firebaseConnectedLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VnWhite
                                )
                            }
                        }
                    }

                    errorMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF2A1210),
                            border = BorderStroke(1.dp, VnRed.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = VnWhite,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (isFirebaseConfigured) {
                        Button(
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isLoading = false }
                                )
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VnRed,
                                contentColor = VnWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = VnWhite,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.signInWithGoogle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onEnterLocalMode,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VnRed,
                                contentColor = VnWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("local_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.continueLocalMode,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showCloudDiagnostics = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, VnBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = if (isArabic) "تفعيل السحابة وGoogle Sign-In" else "How to Enable Google Sign-In",
                                color = VnGray,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Footer: Official Web Portal Link
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(VnDirectoryData.OFFICIAL_DOMAIN))
                        runCatching { context.startActivity(intent) }
                    }
                    .testTag("auth_official_website_link")
            ) {
                Text(
                    text = VnDirectoryData.OFFICIAL_DOMAIN,
                    style = MaterialTheme.typography.labelMedium,
                    color = VnGray
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Filled.OpenInNew,
                    contentDescription = "Open VN Digital website",
                    tint = VnRed,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }

    if (showCloudDiagnostics) {
        AlertDialog(
            containerColor = VnSurface,
            onDismissRequest = { showCloudDiagnostics = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isFirebaseConfigured) Icons.Filled.CheckCircle else Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = if (isFirebaseConfigured) VnEmerald else VnRed
                    )
                    Text(
                        text = if (isArabic) "حالة الربط السحابي" else "Cloud Connection Status",
                        color = VnWhite
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isFirebaseConfigured) {
                            "Firebase Auth (Credential Manager) and Cloud Firestore are active and verified in this build."
                        } else {
                            "google-services.json is absent in this build. The app runs safely in Local Mode without crashes. To enable Google Sign-In and live Firestore sync, add your Firebase app/google-services.json and rebuild."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = VnGray
                    )
                    Text(
                        text = "Owner verification: ${VnDirectoryData.OWNER_EMAIL}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VnWhite
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showCloudDiagnostics = false }) {
                    Text("Close", color = VnRed)
                }
            }
        )
    }
}
