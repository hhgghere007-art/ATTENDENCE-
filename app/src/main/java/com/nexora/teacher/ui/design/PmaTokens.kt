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

/*
 * Prime Math Academy — "Premium Academic Editorial" tokens.
 *
 * Brand palette:
 *   Deep Navy #101B2D · Midnight #0B1220 · Warm Ivory #F7F5F0 · Clean White #FFFFFF
 *   Academic Teal #178C88 · Muted Gold #B9975B · Slate #64748B · Dark Text #172033
 *
 * Text and filled controls use darker/lighter tones of the brand colours where the
 * brand value alone does not reach WCAG AA (4.5:1 for body text). Those tones are
 * documented next to each value. Every screen reads colours through these roles only.
 */

/** Semantic palette shared by the light and dark themes. */
data class PmaPalette(
    val bg: Color,
    val bgSecondary: Color,
    val surface: Color,
    val surfaceElevated: Color,
    /** Action colour: filled buttons, selected states, links. */
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    /** Academic Teal #178C88 — decorative brand marks and chart fills only. */
    val brand: Color,
    /** Muted Gold — sparing academic highlights (dividers, logo dot, key figure rule). */
    val gold: Color,
    val goldSoft: Color,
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

/** Midnight base with layered surfaces; restrained teal (#34B8B2 is 7.7:1 on Midnight). */
val PmaDarkPalette = PmaPalette(
    bg = Color(0xFF0B1220),
    bgSecondary = Color(0xFF0F1828),
    surface = Color(0xFF141E31),
    surfaceElevated = Color(0xFF1B2740),
    accent = Color(0xFF34B8B2),
    onAccent = Color(0xFF0B1220),
    accentSoft = Color(0x1F34B8B2),
    brand = Color(0xFF178C88),
    gold = Color(0xFFD4B679),
    goldSoft = Color(0x1FD4B679),
    textPrimary = Color(0xFFF5F3EE),
    textSecondary = Color(0xFF9BA8BC),
    border = Color(0xFF26344D),
    success = Color(0xFF4ADE9B),
    successSoft = Color(0x1F4ADE9B),
    warning = Color(0xFFEAB308),
    warningSoft = Color(0x1FEAB308),
    error = Color(0xFFF87171),
    errorSoft = Color(0x1FF87171),
    neutralSoft = Color(0x1F9BA8BC),
    scrim = Color(0xB30B1220)
)

/** Warm Ivory base, white content surfaces, Dark Text #172033. Filled teal #0F6F6B (5.99:1 with white). */
val PmaLightPalette = PmaPalette(
    bg = Color(0xFFF7F5F0),
    bgSecondary = Color(0xFFEFECE4),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFFFF),
    accent = Color(0xFF0F6F6B),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0x1A0F6F6B),
    brand = Color(0xFF178C88),
    gold = Color(0xFFB9975B),
    goldSoft = Color(0x1FB9975B),
    textPrimary = Color(0xFF172033),
    textSecondary = Color(0xFF5B6778),
    border = Color(0xFFE2DDD2),
    success = Color(0xFF1E7A5F),
    successSoft = Color(0x1A1E7A5F),
    warning = Color(0xFF8A5A08),
    warningSoft = Color(0x1AB9975B),
    error = Color(0xFFB42318),
    errorSoft = Color(0x1AB42318),
    neutralSoft = Color(0x145B6778),
    scrim = Color(0x99172033)
)

val LocalPmaPalette = staticCompositionLocalOf { PmaDarkPalette }

data class PmaTypography(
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
fun pmaTypography(): PmaTypography {
    val boost: TextUnit = if (Lang.bengali) 4.sp else 0.sp
    fun style(size: TextUnit, weight: FontWeight, line: TextUnit, tabular: Boolean = false) =
        defaultStyle(size, weight, (line.value + boost.value).sp, tabular)
    return PmaTypography(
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

val DefaultPmaTypography = PmaTypography(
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

val LocalPmaTypography = staticCompositionLocalOf { DefaultPmaTypography }

/** 4dp-based spacing scale, fixed radii and component metrics. */
object Ds {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 48.dp

    /** Horizontal screen margin (compact). */
    val screen = 20.dp
    /** Shape roles: inputs/chips = sm, list rows & buttons = md, content surfaces = lg. */
    val radiusSm = 8.dp
    val radiusMd = 12.dp
    val radiusLg = 16.dp

    val iconSm = 16.dp
    val icon = 20.dp
    val iconLg = 24.dp
    val touch = 48.dp
    val button = 48.dp
    val field = 56.dp
    val navRail = 80.dp
    /** Width at which the app switches from bottom navigation to a navigation rail. */
    val railBreakpoint = 600.dp

    val border = 1.dp
    val hairline = 0.5.dp
}
