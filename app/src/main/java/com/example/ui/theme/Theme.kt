package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.LocalVnStrings
import com.example.data.VnStrings

private val VnDarkColorScheme = darkColorScheme(
    primary = VnRed,
    onPrimary = VnWhite,
    primaryContainer = VnRedSoft,
    onPrimaryContainer = VnWhite,
    secondary = VnWhite,
    onSecondary = VnBlack,
    secondaryContainer = VnSurfaceElevated,
    onSecondaryContainer = VnWhite,
    tertiary = VnEmerald,
    onTertiary = VnBlack,
    background = VnBlack,
    onBackground = VnWhite,
    surface = VnSurface,
    onSurface = VnWhite,
    surfaceVariant = VnSurfaceElevated,
    onSurfaceVariant = VnGray,
    surfaceContainerLowest = VnBlack,
    surfaceContainerLow = VnSurface,
    surfaceContainer = VnSurfaceElevated,
    surfaceContainerHigh = VnSurfaceHighest,
    surfaceContainerHighest = VnSurfaceHighest,
    outline = VnBorder,
    outlineVariant = VnBorderSubtle,
    error = VnRed,
    onError = VnWhite
)

private val VnShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VNDigitalTheme(
    language: String = "en",
    content: @Composable () -> Unit
) {
    val isArabic = language == "ar"
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = if (isArabic) VnStrings.Arabic else VnStrings.English

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalVnStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = VnDarkColorScheme,
            typography = buildVnTypography(isArabic),
            shapes = VnShapes,
            content = content
        )
    }
}
