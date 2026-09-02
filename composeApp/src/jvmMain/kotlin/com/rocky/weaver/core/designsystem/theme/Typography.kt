package com.rocky.weaver.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rocky.weaver.resources.*
import org.jetbrains.compose.resources.Font

@Composable
fun interFontFamily() = FontFamily(
    Font(Res.font.inter_regular, FontWeight.Normal),
    Font(Res.font.inter_medium, FontWeight.Medium),
    Font(Res.font.inter_semibold, FontWeight.SemiBold)
)

@Composable
fun jetbrainsMonoFontFamily() = FontFamily(
    Font(Res.font.jetbrains_mono_regular, FontWeight.Normal)
)

@Immutable
data class LinearTypography(
    val displayLarge: TextStyle,
    val display: TextStyle,
    val heading1: TextStyle,
    val heading2: TextStyle,
    val heading3: TextStyle,
    val bodyLarge: TextStyle,
    val bodyEmphasis: TextStyle,
    val body: TextStyle,
    val bodyMedium: TextStyle,
    val small: TextStyle,
    val smallMedium: TextStyle,
    val caption: TextStyle,
    val label: TextStyle,
    val monoBody: TextStyle,
    val monoCaption: TextStyle
)

@Composable
fun getLinearTypography(): LinearTypography {
    val inter = interFontFamily()
    val mono = jetbrainsMonoFontFamily()
    val fontFeatureSettings = "cv01, ss03"

    return LinearTypography(
        displayLarge = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Medium,
            fontSize = 64.sp,
            lineHeight = 64.sp,
            letterSpacing = (-1.408).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        display = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Medium,
            fontSize = 48.sp,
            lineHeight = 48.sp,
            letterSpacing = (-1.056).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        heading1 = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 32.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.704).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        heading2 = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.288).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        heading3 = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.24).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        bodyLarge = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.165).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        bodyEmphasis = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            lineHeight = 28.sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        body = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        bodyMedium = TextStyle( // Signature 510 weight uses Medium as fallback
            fontFamily = inter,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        small = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.165).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        smallMedium = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.165).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        caption = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            letterSpacing = (-0.13).sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        label = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontFeatureSettings = fontFeatureSettings
        ),
        monoBody = TextStyle(
            fontFamily = mono,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        monoCaption = TextStyle(
            fontFamily = mono,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
    )
}

val LocalLinearTypography = staticCompositionLocalOf<LinearTypography> {
    error("No LinearTypography provided")
}
