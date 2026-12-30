package com.nexora.teacher.ui.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexora.teacher.ui.Lang

/** Semantic palette shared by dark and light themes. */
data class NexoraPalette(
    val bg: Color,
    val bgSecondary: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val error: Color,
    val errorSoft: Color,
    val neutralSoft: Color,
    val scrim: Color
)

val NexoraDarkPalette = NexoraPalette(
    bg = Color(0xFF080A0D),
    bgSecondary = Color(0xFF101318),
    surface = Color(0xFF171C23),
    surfaceElevated = Color(0xFF202731),
    accent = Color(0xFF19D3F3),
    onAccent = Color(0xFF061013),
    accentSoft = Color(0x1F19D3F3),
    textPrimary = Color(0xFFF4F7FA),
    textSecondary = Color(0xFF929BA7),
    border = Color(0xFF29313B),
    success = Color(0xFF22C55E),
    successSoft = Color(0x1F22C55E),
    warning = Color(0xFFF59E0B),
    warningSoft = Color(0x1FF59E0B),
    error = Color(0xFFEF4444),
    errorSoft = Color(0x1FEF4444),
    neutralSoft = Color(0x20929BA7),
    scrim = Color(0xB3080A0D)
)

/** Light theme is its own composition: clean paper surfaces, deeper teal accent for contrast. */
val NexoraLightPalette = NexoraPalette(
    bg = Color(0xFFF2F5F8),
    bgSecondary = Color(0xFFE7ECF2),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF8FAFC),
    accent = Color(0xFF087E99),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0x18087E99),
    textPrimary = Color(0xFF111820),
    textSecondary = Color(0xFF5B6675),
    border = Color(0xFFD9E1EA),
    success = Color(0xFF16803C),
    successSoft = Color(0x1616803C),
    warning = Color(0xFFB45309),
    warningSoft = Color(0x1AB45309),
    error = Color(0xFFC62828),
    errorSoft = Color(0x18C62828),
    neutralSoft = Color(0x145B6675),
    scrim = Color(0x99111820)
)

val LocalNexoraPalette = staticCompositionLocalOf { NexoraDarkPalette }

data class NexoraTypography(
    val display: TextStyle,
    val screenTitle: TextStyle,
    val sectionTitle: TextStyle,
    val cardTitle: TextStyle,
    val body: TextStyle,
    val supporting: TextStyle,
    val caption: TextStyle,
    val numericDisplay: TextStyle,
    val numericMedium: TextStyle
)

/** Bengali glyphs need extra vertical room for matras and the headline bar. */
@Composable
fun nexoraTypography(): NexoraTypography {
    val boost: TextUnit = if (Lang.bengali) 4.sp else 0.sp
    fun style(size: TextUnit, weight: FontWeight, line: TextUnit, tabular: Boolean = false) =
        defaultStyle(size, weight, (line.value + boost.value).sp, tabular)
    return NexoraTypography(
        display = style(28.sp, FontWeight.SemiBold, 34.sp),
        screenTitle = style(22.sp, FontWeight.SemiBold, 28.sp),
        sectionTitle = style(15.sp, FontWeight.SemiBold, 21.sp),
        cardTitle = style(16.sp, FontWeight.Medium, 22.sp),
        body = style(14.sp, FontWeight.Normal, 20.sp),
        supporting = style(13.sp, FontWeight.Normal, 19.sp),
        caption = style(12.sp, FontWeight.Medium, 17.sp),
        numericDisplay = style(30.sp, FontWeight.SemiBold, 36.sp, tabular = true),
        numericMedium = style(18.sp, FontWeight.SemiBold, 24.sp, tabular = true)
    )
}

private val DefaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

private fun defaultStyle(
    size: TextUnit, weight: FontWeight, line: TextUnit, tabular: Boolean = false
) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontSize = size,
    fontWeight = weight,
    lineHeight = line,
    lineHeightStyle = DefaultLineHeightStyle,
    fontFeatureSettings = if (tabular) "tnum" else null
)

val DefaultNexoraTypography = NexoraTypography(
    display = defaultStyle(28.sp, FontWeight.SemiBold, 34.sp),
    screenTitle = defaultStyle(22.sp, FontWeight.SemiBold, 28.sp),
    sectionTitle = defaultStyle(15.sp, FontWeight.SemiBold, 21.sp),
    cardTitle = defaultStyle(16.sp, FontWeight.Medium, 22.sp),
    body = defaultStyle(14.sp, FontWeight.Normal, 20.sp),
    supporting = defaultStyle(13.sp, FontWeight.Normal, 19.sp),
    caption = defaultStyle(12.sp, FontWeight.Medium, 17.sp),
    numericDisplay = defaultStyle(30.sp, FontWeight.SemiBold, 36.sp, tabular = true),
    numericMedium = defaultStyle(18.sp, FontWeight.SemiBold, 24.sp, tabular = true)
)

val LocalNexoraTypography = staticCompositionLocalOf { DefaultNexoraTypography }

/** 4dp-based spacing, fixed radii and consistent component metrics. */
object Ds {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp

    val screen = 20.dp
    val radiusSm = 8.dp
    val radiusMd = 12.dp
    val radiusLg = 16.dp

    val iconSm = 16.dp
    val icon = 20.dp
    val iconLg = 24.dp
    val touch = 48.dp
    val button = 48.dp
    val field = 56.dp

    val border = 1.dp
}
