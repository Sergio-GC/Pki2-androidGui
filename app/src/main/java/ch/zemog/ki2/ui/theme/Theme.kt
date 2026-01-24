package ch.zemog.ki2.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = AppBarColor,
    onPrimary = Color.White,

    secondary = AppBlueColor,
    onSecondary = Color.White,

    tertiary = AppAddColor,
    onTertiary = Color.White,

    background = DarkBackground,
    onBackground = LightGrayText,

    surface = DarkSurface,
    onSurface = LightGrayText,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MediumGrayText,

    error = AppRemColor,
    onError = Color.White,

    outline = Color(0xFF5A5A5A),
    outlineVariant = Color(0xFF404040)
)

private val LightColorScheme = lightColorScheme(
    primary = AppBarColor,
    onPrimary = Color.White,

    secondary = AppBlueColor,
    onSecondary = Color.White,

    tertiary = AppAddColor,
    onTertiary = Color.White,

    background = LightBackground,
    onBackground = DarkGrayText,

    surface = LightSurface,
    onSurface = DarkGrayText,

    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF666666),

    error = AppRemColor,
    onError = Color.White,

    outline = Color(0xFFCCCCCC),
    outlineVariant = Color(0xFFE0E0E0)
)

@Composable
fun Ki2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disable dynamic color to use our custom dark theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}