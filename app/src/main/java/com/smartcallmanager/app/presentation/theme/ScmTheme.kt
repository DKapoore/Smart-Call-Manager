package com.smartcallmanager.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartcallmanager.app.R

// Exact Stitch semantic colors
val SuccessColor = Color(0xFF047857)
val OnSuccessColor = Color(0xFFFFFFFF)
val SuccessContainerColor = Color(0xFFD1FAE5)
val OnSuccessContainerColor = Color(0xFF064E3B)

val WarningColor = Color(0xFFB45309)
val OnWarningColor = Color(0xFFFFFFFF)
val WarningContainerColor = Color(0xFFFEF3C7)
val OnWarningContainerColor = Color(0xFF78350F)

val UnsupportedColor = Color(0xFF475569)
val OnUnsupportedColor = Color(0xFFFFFFFF)
val UnsupportedContainerColor = Color(0xFFE2E8F0)
val OnUnsupportedContainerColor = Color(0xFF1E293B)

// Exact Stitch Light palette
val LightPrimary = Color(0xFF004BD3)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFF1D63FF)
val LightOnPrimaryContainer = Color(0xFFF6F5FF)
val LightSecondary = Color(0xFF515F7A)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFCFDDFD)
val LightOnSecondaryContainer = Color(0xFF53617C)
val LightTertiary = Color(0xFF9F3300)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFC94300)
val LightOnTertiaryContainer = Color(0xFFFFF4F1)
val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF93000A)
val LightSurface = Color(0xFFF8F9FF)
val LightOnSurface = Color(0xFF0B1C30)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFEFF4FF)
val LightSurfaceContainer = Color(0xFFE5EEFF)
val LightSurfaceContainerHigh = Color(0xFFDCE9FF)
val LightSurfaceContainerHighest = Color(0xFFD3E4FE)
val LightSurfaceVariant = Color(0xFFDFE1F5)
val LightOnSurfaceVariant = Color(0xFF434656)
val LightOutline = Color(0xFF737687)
val LightOutlineVariant = Color(0xFFC3C5D8)

// Exact Stitch Dark palette
val DarkPrimary = Color(0xFFB5C4FF)
val DarkOnPrimary = Color(0xFF00297B)
val DarkPrimaryContainer = Color(0xFF1D63FF)
val DarkOnPrimaryContainer = Color(0xFFF6F5FF)
val DarkSecondary = Color(0xFFB8C7E6)
val DarkOnSecondary = Color(0xFF223149)
val DarkSecondaryContainer = Color(0xFF3B4963)
val DarkOnSecondaryContainer = Color(0xFFAAB9D8)
val DarkTertiary = Color(0xFFFFB59B)
val DarkOnTertiary = Color(0xFF5C1A00)
val DarkTertiaryContainer = Color(0xFFC94300)
val DarkOnTertiaryContainer = Color(0xFFFFF4F1)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkSurface = Color(0xFF031427)
val DarkOnSurface = Color(0xFFD3E4FE)
val DarkSurfaceContainerLowest = Color(0xFF000F21)
val DarkSurfaceContainerLow = Color(0xFF0B1C30)
val DarkSurfaceContainer = Color(0xFF102034)
val DarkSurfaceContainerHigh = Color(0xFF1B2B3F)
val DarkSurfaceContainerHighest = Color(0xFF26364A)
val DarkSurfaceVariant = Color(0xFF434656)
val DarkOnSurfaceVariant = Color(0xFFC3C5D8)
val DarkOutline = Color(0xFF8D90A2)
val DarkOutlineVariant = Color(0xFF434656)

@Immutable
data class ScmExtendedColors(
    val success: Color = SuccessColor,
    val onSuccess: Color = OnSuccessColor,
    val successContainer: Color = SuccessContainerColor,
    val onSuccessContainer: Color = OnSuccessContainerColor,
    val warning: Color = WarningColor,
    val onWarning: Color = OnWarningColor,
    val warningContainer: Color = WarningContainerColor,
    val onWarningContainer: Color = OnWarningContainerColor,
    val unsupported: Color = UnsupportedColor,
    val onUnsupported: Color = OnUnsupportedColor,
    val unsupportedContainer: Color = UnsupportedContainerColor,
    val onUnsupportedContainer: Color = OnUnsupportedContainerColor,
    val cardSurface: Color = LightSurfaceContainerLowest,
    val subtleSurface: Color = LightSurfaceContainerLow,
    val darkHeroCard: Color = DarkSurfaceContainerLow,
    val darkHeroOnSurface: Color = DarkOnSurface,
    val darkHeroOnVariant: Color = DarkOnSurfaceVariant,
    val darkHeroOutline: Color = DarkOutlineVariant
)

val LocalScmColors = staticCompositionLocalOf { ScmExtendedColors() }

private val ScmLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightSurface,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

private val ScmDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val RedHatTextFamily = FontFamily(
    Font(GoogleFont("Red Hat Text"), fontProvider, FontWeight.Medium),
    Font(GoogleFont("Red Hat Text"), fontProvider, FontWeight.SemiBold),
    Font(GoogleFont("Red Hat Text"), fontProvider, FontWeight.Bold)
)

val InstrumentSansFamily = FontFamily(
    Font(GoogleFont("Instrument Sans"), fontProvider, FontWeight.Normal),
    Font(GoogleFont("Instrument Sans"), fontProvider, FontWeight.Medium),
    Font(GoogleFont("Instrument Sans"), fontProvider, FontWeight.SemiBold),
    Font(GoogleFont("Instrument Sans"), fontProvider, FontWeight.Bold)
)

val SplineSansMonoFamily = FontFamily(
    Font(GoogleFont("Spline Sans Mono"), fontProvider, FontWeight.Normal),
    Font(GoogleFont("Spline Sans Mono"), fontProvider, FontWeight.Medium),
    Font(GoogleFont("Spline Sans Mono"), fontProvider, FontWeight.SemiBold)
)

val ScmTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = RedHatTextFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = RedHatTextFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = RedHatTextFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.1).sp
    ),
    titleLarge = TextStyle(
        fontFamily = RedHatTextFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = RedHatTextFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

val MonoMdStyle = TextStyle(
    fontFamily = SplineSansMonoFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontFeatureSettings = "tnum"
)

val MonoSmStyle = TextStyle(
    fontFamily = SplineSansMonoFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    fontFeatureSettings = "tnum"
)

val ScmShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SmartCallManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ScmDarkColorScheme else ScmLightColorScheme
    val extended = if (darkTheme) {
        ScmExtendedColors(
            cardSurface = DarkSurfaceContainer,
            subtleSurface = DarkSurfaceContainerHigh,
            darkHeroCard = DarkSurfaceContainer
        )
    } else {
        ScmExtendedColors(
            cardSurface = LightSurfaceContainerLowest,
            subtleSurface = LightSurfaceContainerLow,
            darkHeroCard = DarkSurfaceContainerLow
        )
    }

    CompositionLocalProvider(LocalScmColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ScmTypography,
            shapes = ScmShapes,
            content = content
        )
    }
}
