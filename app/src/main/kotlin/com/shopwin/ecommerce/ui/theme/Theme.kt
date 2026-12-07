package com.shopwin.ecommerce.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ShopwinRed = Color(0xFFFF4747)
val ShopwinRedDark = Color(0xFFD92B2B)
val ShopwinOrange = Color(0xFFFF6A00)
val ShopwinGold = Color(0xFFFFB800)
val ShopwinGoldBg = Color(0xFFFFF8E1)
val ShopwinGreen = Color(0xFF00A86B)
val ShopwinGreenBg = Color(0xFFE6F7F0)
val ShopwinCanvas = Color(0xFFF4F5F7)
val ShopwinSurface = Color(0xFFFFFFFF)
val ShopwinInk = Color(0xFF181A20)
val ShopwinMuted = Color(0xFF6B7280)
val ShopwinBorder = Color(0xFFE5E7EB)
val ShopwinPurple = Color(0xFF6D28D9)

private val ShopwinColorScheme = lightColorScheme(
    primary = ShopwinRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5E5),
    onPrimaryContainer = ShopwinRedDark,
    secondary = ShopwinOrange,
    onSecondary = Color.White,
    tertiary = ShopwinGold,
    background = ShopwinCanvas,
    onBackground = ShopwinInk,
    surface = ShopwinSurface,
    onSurface = ShopwinInk,
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = ShopwinMuted,
    outline = ShopwinBorder
)

private val ShopwinTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        letterSpacing = (-0.4).sp,
        color = ShopwinInk
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = ShopwinInk
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = ShopwinInk
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp
    )
)

@Composable
fun ShopwinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShopwinColorScheme,
        typography = ShopwinTypography,
        content = content
    )
}
