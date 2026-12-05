package org.bakasu.bakasu.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class BakaStatusColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val susfsAccent: Color,
    val susfsContainer: Color,
    val cardBorder: Color
)

private val DarkStatusColors = BakaStatusColors(
    success = Color(0xFF34D399),
    successContainer = Color(0xFF064E3B).copy(alpha = 0.45f),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF78350F).copy(alpha = 0.45f),
    danger = Color(0xFFF87171),
    dangerContainer = Color(0xFF7F1D1D).copy(alpha = 0.45f),
    susfsAccent = Color(0xFF38BDF8),
    susfsContainer = Color(0xFF0C4A6E).copy(alpha = 0.45f),
    cardBorder = Color(0xFF27272A)
)

private val LightStatusColors = BakaStatusColors(
    success = Color(0xFF059669),
    successContainer = Color(0xFFD1FAE5),
    warning = Color(0xFFD97706),
    warningContainer = Color(0xFFFEF3C7),
    danger = Color(0xFFDC2626),
    dangerContainer = Color(0xFFFEE2E2),
    susfsAccent = Color(0xFF0284C7),
    susfsContainer = Color(0xFFE0F2FE),
    cardBorder = Color(0xFFE4E4E7)
)

val LocalBakaColors = staticCompositionLocalOf { DarkStatusColors }

private val BakaDarkScheme = darkColorScheme(
    primary = Color(0xFF6366F1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF38BDF8),
    background = Color(0xFF09090B),
    surface = Color(0xFF111114),
    surfaceVariant = Color(0xFF18181B),
    onBackground = Color(0xFFFAFAFA),
    onSurface = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFFA1A1AA)
)

private val BakaLightScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0284C7),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF64748B)
)

val BakaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun BakaSUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> BakaDarkScheme
        else -> BakaLightScheme
    }

    val statusColors = if (darkTheme) DarkStatusColors else LightStatusColors

    CompositionLocalProvider(LocalBakaColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = BakaShapes,
            content = content
        )
    }
}
