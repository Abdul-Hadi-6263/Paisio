package com.paisatrack.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.paisatrack.app.R
import com.paisatrack.app.domain.model.AppThemeMode

// Refined Paisio design palette (Cream and flat Banking Blue)
val PrimaryBlue = Color(0xFF1D5BF0)
val PrimaryBlueDeep = Color(0xFF1E40AF)
val BlueContainer = Color(0xFFDBEAFE)
val BlueOnContainer = Color(0xFF1E3A8A)

val CremeBackground = Color(0xFFFAF6EE)
val CremeSurface = Color(0xFFFFFDF9)
val CremeSurfaceVariant = Color(0xFFF2ECE0)
val CremeOutline = Color(0xFFE4DCCA)
val InkText = Color(0xFF0F172A)
val MutedInk = Color(0xFF475569)

// Semantic status colors
val BrandGreen = Color(0xFF16A34A)
val BrandRed = Color(0xFFDC2626)
val BrandAmber = Color(0xFFF59E0B)
val PakistanGreen = Color(0xFF01411C)
val BrandBlue = PrimaryBlue

// Dark mode navy surface
val DarkNavyBackground = Color(0xFF0B1220)
val DarkNavySurface = Color(0xFF111C30)
val DarkNavyVariant = Color(0xFF182640)
val DarkNavyOutline = Color(0xFF263858)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BlueOnContainer,
    secondary = PrimaryBlueDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = BlueOnContainer,
    background = CremeBackground,
    onBackground = InkText,
    surface = CremeSurface,
    onSurface = InkText,
    surfaceVariant = CremeSurfaceVariant,
    onSurfaceVariant = MutedInk,
    error = BrandRed,
    outline = CremeOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B1220),
    primaryContainer = PrimaryBlueDeep,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = PrimaryBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = Color(0xFFDBEAFE),
    background = DarkNavyBackground,
    onBackground = CremeBackground,
    surface = DarkNavySurface,
    onSurface = CremeBackground,
    surfaceVariant = DarkNavyVariant,
    onSurfaceVariant = Color(0xFF94A6BF),
    error = Color(0xFFF87171),
    outline = DarkNavyOutline
)

// Bundled offline variable fonts: Manrope for UI text, Sora for big money numbers
@OptIn(ExperimentalTextApi::class)
val ManropeFontFamily = FontFamily(
    Font(
        resId = R.font.manrope,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.manrope,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.manrope,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.manrope,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.manrope,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    )
)

@OptIn(ExperimentalTextApi::class)
val SoraFontFamily = FontFamily(
    Font(
        resId = R.font.sora,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.sora,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.sora,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    )
)

private val PaisaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = SoraFontFamily,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = SoraFontFamily,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    titleLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontFamily = ManropeFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontFamily = ManropeFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = ManropeFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    )
)

@Composable
fun PaisaTrackTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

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
        typography = PaisaTypography,
        content = content
    )
}
