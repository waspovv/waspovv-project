package io.nekohasekai.sfa.compose.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WspCyberColorScheme =
    darkColorScheme(
        primary = SingBoxPrimary,
        onPrimary = Color(0xFF04130D),
        primaryContainer = Color(0xFF0A2E22),
        onPrimaryContainer = SingBoxPrimary,
        secondary = WspCyanAccent,
        onSecondary = Color(0xFF041017),
        tertiary = LogBlue,
        background = WspBgDark,
        onBackground = Color(0xFFF0F4F8),
        surface = WspBgDark,
        onSurface = Color(0xFFF0F4F8),
        surfaceVariant = WspCardDark,
        onSurfaceVariant = Color(0xFF94A3B8),
        surfaceContainer = WspCardDark,
        surfaceContainerLow = Color(0xFF0D111A),
        surfaceContainerHigh = Color(0xFF161D2C),
        outline = WspCardBorder,
        outlineVariant = Color(0xFF182030),
    )

@Immutable
data class StatusColors(
    val good: Color,
    val medium: Color,
    val bad: Color,
    val info: Color,
)

private val WspStatusColors =
    StatusColors(
        good = Color(0xFF00FFA3),
        medium = Color(0xFFFFB800),
        bad = Color(0xFFFF4D6D),
        info = Color(0xFF00D4FF),
    )

val LocalStatusColors = staticCompositionLocalOf { WspStatusColors }
@Composable
fun Theme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(LocalStatusColors provides WspStatusColors) {
        MaterialTheme(
            colorScheme = WspCyberColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content,
        )
    }
}
