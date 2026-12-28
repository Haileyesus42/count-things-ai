package com.countai.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Semantic tokens from the Qotari AI design system board. */
@Immutable
data class CountColors(
    val primary: Color,
    val onPrimary: Color,
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val text: Color,
    val textSecondary: Color,
    val divider: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val focus: Color,
    val markCheck: Color,
    val isDark: Boolean,
)

val LightTokens = CountColors(
    primary = Color(0xFFFFB020),
    onPrimary = Color(0xFF16181C),
    background = Color(0xFFF4F1EA),
    surface = Color(0xFFFFFFFF),
    surfaceRaised = Color(0xFFFFF4DA),
    text = Color(0xFF16181C),
    textSecondary = Color(0xFF5A6069),
    divider = Color(0xFFE2E0D9),
    success = Color(0xFF1E7A4C),
    warning = Color(0xFF8A5A00),
    error = Color(0xFFB42318),
    focus = Color(0xFF3B6FE0),
    markCheck = Color(0xFF16181C),
    isDark = false,
)

val DarkTokens = CountColors(
    primary = Color(0xFFFFB020),
    onPrimary = Color(0xFF16181C),
    background = Color(0xFF0C0D0F),
    surface = Color(0xFF16181C),
    surfaceRaised = Color(0xFF24272C),
    text = Color(0xFFF4F4F1),
    textSecondary = Color(0xFFA6ABB3),
    divider = Color(0xFF3A3E45),
    success = Color(0xFF6EE7A0),
    warning = Color(0xFFFFC857),
    error = Color(0xFFFF8A65),
    focus = Color(0xFF3B6FE0),
    markCheck = Color(0xFFFFFFFF),
    isDark = true,
)

object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object Radius {
    val small = 10.dp
    val medium = 14.dp
    val large = 24.dp
}

/** Condensed type for counts: the number is the product. */
val NumFont = androidx.compose.ui.text.font.FontFamily(
    androidx.compose.ui.text.font.Font(com.countai.app.R.font.barlow_condensed_bold, androidx.compose.ui.text.font.FontWeight.Bold),
    androidx.compose.ui.text.font.Font(com.countai.app.R.font.barlow_condensed_extrabold, androidx.compose.ui.text.font.FontWeight.ExtraBold),
)

/** Night ground for the camera and photo screens, and the glass behind buttons laid over a photo. */
val Night = Color(0xFF0C0D0F)
val Glass = Color(0xC716181C)
val GlassLine = Color(0xFF34373E)

/** Minimum touch target from the design brief. */
val TouchTarget = 48.dp

val LocalCount = staticCompositionLocalOf { LightTokens }

object CountTheme {
    val c: CountColors
        @Composable get() = LocalCount.current
}

@Composable
fun CountAITheme(dark: Boolean, content: @Composable () -> Unit) {
    val t = if (dark) DarkTokens else LightTokens
    val scheme = if (dark) {
        darkColorScheme(
            primary = t.primary, onPrimary = t.onPrimary, background = t.background,
            surface = t.surface, onBackground = t.text, onSurface = t.text, error = t.error,
        )
    } else {
        lightColorScheme(
            primary = t.primary, onPrimary = t.onPrimary, background = t.background,
            surface = t.surface, onBackground = t.text, onSurface = t.text, error = t.error,
        )
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalCount provides t) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
