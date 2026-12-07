package com.skray9403.mcphub.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HubDarkColors = darkColorScheme(
    primary = Color(0xFF5CD6B4),
    onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF005140),
    onPrimaryContainer = Color(0xFF8FF3D5),
    secondary = Color(0xFF9AC8FF),
    onSecondary = Color(0xFF00315B),
    error = Color(0xFFFF8A80),
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1318),
    onBackground = Color(0xFFE3E9EF),
    surface = Color(0xFF0E1318),
    onSurface = Color(0xFFE3E9EF),
    surfaceContainerLow = Color(0xFF151C23),
    surfaceContainer = Color(0xFF1B242D),
    surfaceContainerHigh = Color(0xFF232E3A),
    outlineVariant = Color(0xFF33414F),
)

private val HubLightColors = lightColorScheme(
    primary = Color(0xFF006B56),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF8FF3D5),
    onPrimaryContainer = Color(0xFF002018),
    background = Color(0xFFF5F8FA),
    onBackground = Color(0xFF151C23),
    surface = Color(0xFFF5F8FA),
    onSurface = Color(0xFF151C23),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEAF0F5),
    surfaceContainerHigh = Color(0xFFDFE7EE),
)

private val HubShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val HubTypography = Typography(
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
)

@Composable
fun McpHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) HubDarkColors else HubLightColors,
        motionScheme = MotionScheme.expressive(),
        shapes = HubShapes,
        typography = HubTypography,
        content = content,
    )
}
