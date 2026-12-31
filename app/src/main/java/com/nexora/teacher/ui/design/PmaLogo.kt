package com.nexora.teacher.ui.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexora.teacher.R

/** Brand navy used for the logo tile in every theme (matches the launcher background). */
val PmaNavy = Color(0xFF101B2D)
private val PmaIvory = Color(0xFFF7F5F0)
private val PmaGoldMark = Color(0xFFB9975B)

/**
 * Original Prime Math Academy mark: a geometric "P" built from a stem and bowl,
 * with a single gold point. The same geometry is drawn in res/drawable/ic_launcher_foreground.xml
 * on a 108-unit grid, so the launcher icon and in-app logo match.
 */
@Composable
fun PmaLogo(modifier: Modifier = Modifier, size: Dp = 48.dp, withTile: Boolean = true) {
    val label = stringResource(R.string.app_name)
    Canvas(modifier.size(size).semantics { contentDescription = label }) {
        val u = this.size.width / 108f
        if (withTile) {
            drawRoundRect(
                color = PmaNavy,
                cornerRadius = CornerRadius(this.size.width * 0.22f),
            )
        }
        drawMark(u)
    }
}

private fun DrawScope.drawMark(u: Float) {
    val stroke = Stroke(width = 9f * u, cap = StrokeCap.Butt)
    // Stem.
    drawLine(PmaIvory, Offset(34f * u, 29.5f * u), Offset(34f * u, 76f * u), strokeWidth = 9f * u, cap = StrokeCap.Butt)
    // Bowl.
    val bowl = Path().apply {
        moveTo(34f * u, 34f * u)
        lineTo(50f * u, 34f * u)
        cubicTo(64f * u, 34f * u, 64f * u, 62f * u, 50f * u, 62f * u)
        lineTo(34f * u, 62f * u)
    }
    drawPath(bowl, PmaIvory, style = stroke)
    // Gold point: the single academic accent.
    drawCircle(PmaGoldMark, radius = 4.5f * u, center = Offset(72f * u, 72f * u))
}

/** Wordmark used on splash and onboarding. Typography is set by the caller. */
@Composable
fun PmaWordmark(modifier: Modifier = Modifier, color: Color) {
    Text(
        text = stringResource(R.string.app_name),
        modifier = modifier,
        color = color,
        style = pmaTypography().screenTitle
    )
}
