package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalVnStrings
import com.example.data.PublicProfile
import com.example.ui.theme.VnAmber
import com.example.ui.theme.VnBlue
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGold
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite
import com.example.util.rememberDataUrlImageBitmap

private val SilverLight = Color(0xFFF1F5F9)
private val SilverMid = Color(0xFFCBD5E1)
private val SilverDark = Color(0xFF64748B)
private val RoseLight = Color(0xFFFB7185)

fun rolePriority(level: String): Int = when (level) {
    "vn_owner" -> 0
    "vn_admin" -> 1
    "vn_team" -> 2
    "professional" -> 3
    "identity" -> 4
    else -> 5
}

fun sortProfilesByRole(profiles: List<PublicProfile>): List<PublicProfile> =
    profiles.sortedWith(
        compareBy<PublicProfile> { rolePriority(it.verificationLevel) }
            .thenByDescending { it.avatarDataUrl.isNotBlank() || it.bannerDataUrl.isNotBlank() }
            .thenByDescending { it.cvSummary.isNotBlank() }
            .thenBy { it.fullName.lowercase() }
    )

@Composable
fun VnLogoMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.vn_icon_foreground),
        contentDescription = "VN Digital Logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
    )
}

@Composable
fun VnAvatar(
    name: String,
    size: Dp = 42.dp,
    accentRing: Boolean = false,
    avatarDataUrl: String = "",
    verificationLevel: String = "none",
    modifier: Modifier = Modifier
) {
    val imageBitmap = rememberDataUrlImageBitmap(avatarDataUrl)
    val initials = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "VN" }

    val isOwner = verificationLevel == "vn_owner"
    val isAdmin = verificationLevel == "vn_admin"
    val isWorker = verificationLevel == "vn_team"

    val borderBrush: Brush = when {
        isOwner -> Brush.linearGradient(listOf(VnAmber, VnRed, VnGold))
        isAdmin -> Brush.linearGradient(listOf(SilverLight, SilverDark, SilverMid))
        isWorker -> Brush.linearGradient(listOf(VnRed, RoseLight))
        accentRing -> Brush.linearGradient(listOf(VnRed, VnRed))
        else -> Brush.linearGradient(listOf(VnBorder, VnBorder))
    }

    val ringWidth = when {
        isOwner -> 2.5.dp
        isAdmin -> 2.dp
        isWorker || accentRing -> 1.6.dp
        else -> 1.dp
    }

    val glowModifier = when {
        isOwner -> Modifier.shadow(elevation = 10.dp, shape = CircleShape, ambientColor = VnRed, spotColor = VnAmber)
        isAdmin -> Modifier.shadow(elevation = 6.dp, shape = CircleShape, ambientColor = SilverLight, spotColor = SilverMid)
        else -> Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .then(glowModifier)
            .clip(CircleShape)
            .background(VnSurfaceElevated)
            .border(width = ringWidth, brush = borderBrush, shape = CircleShape)
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = (size.value * 0.34f).sp,
                    fontWeight = FontWeight.Bold
                ),
                color = VnWhite
            )
        }
    }
}

@Composable
fun VerificationBadge(
    level: String,
    showLabel: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = LocalVnStrings.current
    val isOwner = level == "vn_owner"
    val isAdmin = level == "vn_admin"
    val isWorker = level == "vn_team"

    val icon: ImageVector
    val label: String
    val primaryTint: Color
    when (level) {
        "vn_owner" -> {
            icon = Icons.Filled.WorkspacePremium
            label = strings.roleOwner
            primaryTint = VnAmber
        }
        "vn_admin" -> {
            icon = Icons.Filled.Shield
            label = strings.roleAdmin
            primaryTint = SilverLight
        }
        "vn_team" -> {
            icon = Icons.Filled.Badge
            label = strings.roleWorker
            primaryTint = VnRed
        }
        "professional" -> {
            icon = Icons.Filled.Verified
            label = strings.roleUser
            primaryTint = VnGold
        }
        "identity" -> {
            icon = Icons.Filled.Verified
            label = strings.roleUser
            primaryTint = VnBlue
        }
        else -> {
            icon = Icons.Filled.Person
            label = strings.roleUser
            primaryTint = VnGray
        }
    }

    if (!showLabel && level == "none") return

    if (isOwner || isAdmin) {
        val transition = rememberInfiniteTransition(label = "badge_shimmer_$level")
        val shift by transition.animateFloat(
            initialValue = -60f,
            targetValue = 220f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isOwner) 1900 else 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_shift"
        )
        val pulse by transition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aura_pulse"
        )

        val bgBrush = if (isOwner) {
            Brush.linearGradient(
                colors = listOf(VnRed.copy(alpha = 0.9f), VnAmber.copy(alpha = 0.9f), VnRed.copy(alpha = 0.95f)),
                start = Offset(shift - 80f, 0f),
                end = Offset(shift + 120f, 60f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(SilverDark, SilverLight, SilverMid, SilverDark),
                start = Offset(shift - 80f, 0f),
                end = Offset(shift + 120f, 60f)
            )
        }

        val borderColor = if (isOwner) VnAmber.copy(alpha = pulse) else SilverLight.copy(alpha = pulse)
        val contentColor = if (isOwner) VnWhite else Color(0xFF0F172A)

        if (showLabel) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = modifier
                    .shadow(
                        elevation = if (isOwner) 10.dp else 6.dp,
                        shape = RoundedCornerShape(50.dp),
                        ambientColor = if (isOwner) VnRed else SilverLight,
                        spotColor = if (isOwner) VnAmber else SilverMid
                    )
                    .clip(RoundedCornerShape(50.dp))
                    .background(bgBrush)
                    .border(1.dp, borderColor, RoundedCornerShape(50.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = contentColor
                )
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(20.dp)
                    .shadow(elevation = if (isOwner) 8.dp else 5.dp, shape = CircleShape, spotColor = borderColor)
                    .clip(CircleShape)
                    .background(bgBrush)
                    .border(0.8.dp, borderColor, CircleShape)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        return
    }

    if (showLabel) {
        val bgAlpha = if (isWorker) 0.18f else 0.14f
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = modifier
                .clip(RoundedCornerShape(50.dp))
                .background(primaryTint.copy(alpha = bgAlpha))
                .border(0.8.dp, primaryTint.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
                .padding(horizontal = 9.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = primaryTint,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = primaryTint
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = primaryTint,
            modifier = modifier.size(16.dp)
        )
    }
}

@Composable
fun resolveVnDrawable(imageKey: String): Int = when (imageKey) {
    "cover" -> R.drawable.img_vn_social_cover
    "branding" -> R.drawable.img_portfolio_branding
    "campaign" -> R.drawable.img_portfolio_campaign
    "digital" -> R.drawable.img_portfolio_digital
    else -> R.drawable.img_vn_social_cover
}

@Composable
fun AvailabilityPill(status: String) {
    val (color, label) = when (status) {
        "available" -> VnEmerald to "Available"
        "open_to_offers" -> VnBlue to "Open"
        else -> MaterialTheme.colorScheme.onSurfaceVariant to "Booked"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}
