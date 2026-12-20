package com.wearweather.ui

import androidx.compose.runtime.Composable
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val WearColors = Colors(
    primary = androidx.compose.ui.graphics.Color(0xFF8AB4F8),
    primaryVariant = androidx.compose.ui.graphics.Color(0xFF4285F4),
    secondary = androidx.compose.ui.graphics.Color(0xFF81C995),
    background = androidx.compose.ui.graphics.Color(0xFF000000),
    surface = androidx.compose.ui.graphics.Color(0xFF1E1E1E),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF202124),
    onSurface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFBDC1C6),
)

private val WearTypography = Typography(
    title1 = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    body1 = TextStyle(fontSize = 14.sp),
    caption1 = TextStyle(fontSize = 12.sp),
    caption2 = TextStyle(fontSize = 11.sp),
    caption3 = TextStyle(fontSize = 10.sp),
)

@Composable
fun WearWeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(colors = WearColors, typography = WearTypography, content = content)
}
