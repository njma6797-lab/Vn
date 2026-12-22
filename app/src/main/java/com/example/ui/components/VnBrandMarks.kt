package com.example.ui.components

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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalVnStrings
import com.example.ui.theme.VnBlue
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGold
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite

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
    modifier: Modifier = Modifier
) {
    val initials = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "VN" }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(VnSurfaceElevated)
            .border(
                width = if (accentRing) 1.5.dp else 1.dp,
                color = if (accentRing) VnRed else VnBorder,
                shape = CircleShape
            )
    ) {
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

@Composable
fun VerificationBadge(
    level: String,
    showLabel: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = LocalVnStrings.current
    val config: Triple<Color, String, androidx.compose.ui.graphics.vector.ImageVector> = when (level) {
        "vn_owner" -> Triple(VnRed, strings.verifiedOwner, Icons.Filled.WorkspacePremium)
        "vn_team" -> Triple(VnRed, strings.verifiedTeam, Icons.Filled.Shield)
        "professional" -> Triple(VnGold, strings.verifiedProfessional, Icons.Filled.Verified)
        "identity" -> Triple(VnBlue, strings.verifiedIdentity, Icons.Filled.Verified)
        else -> return
    }
    val (tint, label, icon) = config

    if (showLabel) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = modifier
                .clip(RoundedCornerShape(50.dp))
                .background(tint.copy(alpha = 0.16f))
                .border(0.8.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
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
