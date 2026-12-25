package com.mathpro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mathpro.app.model.MathSkill

object MathProColors {
    val Primary = Color(0xFF5B4CFF)
    val PrimaryLight = Color(0xFFECEAFF)
    val Secondary = Color(0xFFFFB703)
    val SecondaryLight = Color(0xFFFFF5D6)
    val Success = Color(0xFF14B881)
    val SuccessLight = Color(0xFFE1FBF2)
    val Coral = Color(0xFFFF5A7E)
    val CoralLight = Color(0xFFFFE8EE)
    val Sky = Color(0xFF1E96FF)
    val SkyLight = Color(0xFFE3F2FF)
    val Orange = Color(0xFFFF7A2F)
    val OrangeLight = Color(0xFFFFEFE5)
    val Purple = Color(0xFF8B5CF6)
    val PurpleLight = Color(0xFFF2ECFF)
    val Background = Color(0xFFF6F8FF)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFF0F3FC)
    val TextPrimary = Color(0xFF1B1F3B)
    val TextSecondary = Color(0xFF5C6384)
    val Border = Color(0xFFE2E6F5)

    fun forSkill(skill: MathSkill): Color = when (skill) {
        MathSkill.ADDITION -> Success
        MathSkill.SUBTRACTION -> Coral
        MathSkill.MULTIPLICATION -> Purple
        MathSkill.DIVISION -> Sky
        MathSkill.MIXED -> Orange
    }

    fun lightForSkill(skill: MathSkill): Color = when (skill) {
        MathSkill.ADDITION -> SuccessLight
        MathSkill.SUBTRACTION -> CoralLight
        MathSkill.MULTIPLICATION -> PurpleLight
        MathSkill.DIVISION -> SkyLight
        MathSkill.MIXED -> OrangeLight
    }
}

private val MathProColorScheme = lightColorScheme(
    primary = MathProColors.Primary,
    onPrimary = Color.White,
    primaryContainer = MathProColors.PrimaryLight,
    onPrimaryContainer = MathProColors.Primary,
    secondary = MathProColors.Secondary,
    onSecondary = MathProColors.TextPrimary,
    secondaryContainer = MathProColors.SecondaryLight,
    onSecondaryContainer = MathProColors.TextPrimary,
    tertiary = MathProColors.Success,
    onTertiary = Color.White,
    background = MathProColors.Background,
    onBackground = MathProColors.TextPrimary,
    surface = MathProColors.Surface,
    onSurface = MathProColors.TextPrimary,
    surfaceVariant = MathProColors.SurfaceMuted,
    onSurfaceVariant = MathProColors.TextSecondary,
    error = MathProColors.Coral,
    onError = Color.White,
    outline = MathProColors.Border
)

private val MathProTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        color = MathProColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = MathProColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        color = MathProColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = MathProColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = MathProColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = MathProColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = MathProColors.TextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun MathProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MathProColorScheme,
        typography = MathProTypography,
        content = content
    )
}
