package com.nexora.teacher.ui.tutorial

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexora.teacher.R
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxSecondaryButton
import com.nexora.teacher.ui.design.NxTextButton
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatNumber


/** Window-space bounds of every registered tutorial target, written by the screens that show them. */
class TutorialAnchors {
    val bounds = mutableStateMapOf<TutorialTarget, Rect>()
}

val LocalTutorialAnchors = compositionLocalOf<TutorialAnchors?> { null }

/** Registers this element as a tutorial target. Does nothing outside the main app shell. */
fun Modifier.tutorialAnchor(target: TutorialTarget?): Modifier = if (target == null) this else composed {
    val anchors = LocalTutorialAnchors.current
    if (anchors == null) this
    else onGloballyPositioned { coords -> anchors.bounds[target] = coords.boundsInWindow() }
}

/** Keeps taps from reaching the screen underneath while the tour is open. */
private fun Modifier.blockTouches(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent().changes.forEach { it.consume() }
        }
    }
}

@Composable
fun TutorialLayer(
    state: TutorialState,
    anchors: TutorialAnchors,
    compact: Boolean,
    onGiftContinue: () -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    if (state.phase == TutorialPhase.Hidden) return
    var originInWindow by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(
        Modifier.fillMaxSize().onGloballyPositioned { originInWindow = it.positionInWindow() }
    ) {
        when (state.phase) {
            TutorialPhase.Gift -> Dimmed { GiftCard(onGiftContinue) }
            TutorialPhase.Intro -> Dimmed { IntroCard(onStart, onSkip) }
            TutorialPhase.Steps -> {
                val step = TutorialFlow.steps[state.step]
                val hole = anchors.bounds[step.target]?.translate(-originInWindow.x, -originInWindow.y)
                StepSpotlight(
                    stepIndex = state.step,
                    step = step,
                    hole = hole,
                    compact = compact,
                    onBack = onBack,
                    onNext = onNext,
                    onSkip = onSkip
                )
            }
            TutorialPhase.Hidden -> Unit
        }
    }
}

/** Full-cover scrim that swallows touches. Children are drawn on top of it. */
@Composable
private fun Dimmed(content: @Composable () -> Unit) {
    val p = palette()
    Box(
        Modifier.fillMaxSize().background(p.scrim).blockTouches(),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun GiftCard(onContinue: () -> Unit) {
    val p = palette()
    val t = type()
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 12 }
    ) {
        Surface(
            modifier = Modifier.padding(horizontal = Ds.xl).widthIn(max = 320.dp),
            shape = RoundedCornerShape(Ds.radiusLg),
            color = p.surface,
            border = BorderStroke(Ds.border, p.border)
        ) {
            Column(
                Modifier.padding(horizontal = Ds.xxl, vertical = Ds.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Ds.md)
            ) {
                Icon(
                    Icons.Outlined.CardGiftcard,
                    contentDescription = null,
                    tint = p.gold,
                    modifier = Modifier.size(Ds.iconLg)
                )
                Text(
                    stringResource(R.string.gift_eyebrow),
                    style = t.caption.copy(letterSpacing = 1.5.sp),
                    color = p.textSecondary,
                    textAlign = TextAlign.Center
                )
                Text(
                    stringResource(R.string.app_name),
                    style = t.screenTitle, color = p.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() }
                )
                Box(Modifier.size(width = 32.dp, height = 1.dp).background(p.gold))
                Text(
                    stringResource(R.string.gift_by),
                    style = t.supporting, color = p.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(Ds.xs))
                NxButton(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.gift_continue), style = t.body)
                }
            }
        }
    }
}

@Composable
private fun IntroCard(onStart: () -> Unit, onSkip: () -> Unit) {
    val p = palette()
    val t = type()
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { it / 16 }
    ) {
        Surface(
            modifier = Modifier.padding(horizontal = Ds.xl).widthIn(max = 380.dp),
            shape = RoundedCornerShape(Ds.radiusLg),
            color = p.surface,
            border = BorderStroke(Ds.border, p.border)
        ) {
            Column(
                Modifier.padding(Ds.xl).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Ds.md)
            ) {
                Text(
                    stringResource(R.string.tutorial_welcome_title),
                    style = t.screenTitle, color = p.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    stringResource(R.string.tutorial_welcome_body),
                    style = t.body, color = p.textSecondary
                )
                Spacer(Modifier.height(Ds.xs))
                NxButton(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.tutorial_start), style = t.body)
                }
                NxTextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.tutorial_skip), style = t.body)
                }
            }
        }
    }
}

@Composable
private fun StepSpotlight(
    stepIndex: Int,
    step: TutorialStep,
    hole: Rect?,
    compact: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val p = palette()
    val density = LocalDensity.current
    val total = TutorialFlow.steps.size
    val padPx = with(density) { 8.dp.toPx() }
    val radiusPx = with(density) { 12.dp.toPx() }
    val strokePx = with(density) { 2.dp.toPx() }

    // Smooth movement between targets. Without a rect the spotlight simply fades out.
    val targetRect = hole?.inflate(padPx)
    val left by animateFloatAsState(targetRect?.left ?: 0f, tween(260), label = "hl")
    val top by animateFloatAsState(targetRect?.top ?: 0f, tween(260), label = "ht")
    val right by animateFloatAsState(targetRect?.right ?: 0f, tween(260), label = "hr")
    val bottom by animateFloatAsState(targetRect?.bottom ?: 0f, tween(260), label = "hb")
    val holeAlpha by animateFloatAsState(if (targetRect != null) 1f else 0f, tween(260), label = "ha")

    val scrim = p.scrim
    val ring = p.gold
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val screenHeight = LocalConfiguration.current.screenHeightDp

    Box(Modifier.fillMaxSize()) {
        Canvas(
            Modifier.fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .blockTouches()
        ) {
            drawRect(scrim)
            if (holeAlpha > 0f) {
                val w = right - left
                val h = bottom - top
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(radiusPx),
                    blendMode = BlendMode.Clear,
                    alpha = holeAlpha
                )
                drawRoundRect(
                    color = ring,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(radiusPx),
                    style = Stroke(strokePx),
                    alpha = holeAlpha
                )
            }
        }

        // Tooltip sits in whichever half of the screen the target is not in.
        val targetInLowerHalf = targetRect != null && (targetRect.center.y > screenHeight * density.density / 2f)
        val alignment = if (targetInLowerHalf) Alignment.TopCenter else Alignment.BottomCenter
        val bottomPad = if (compact) Ds.xl + 80.dp + navInset else Ds.xl + navInset
        Box(
            Modifier.align(alignment).fillMaxWidth()
                .padding(
                    start = Ds.lg, end = Ds.lg,
                    top = if (targetInLowerHalf) statusInset + Ds.lg else 0.dp,
                    bottom = if (targetInLowerHalf) 0.dp else bottomPad
                ),
            contentAlignment = Alignment.Center
        ) {
            TooltipCard(stepIndex, total, step, onBack, onNext, onSkip)
        }
    }
}

@Composable
private fun TooltipCard(
    stepIndex: Int,
    total: Int,
    step: TutorialStep,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val p = palette()
    val t = type()
    val isLast = stepIndex == total - 1
    val progressText = stringResource(
        R.string.tutorial_progress,
        formatNumber(stepIndex + 1),
        formatNumber(total)
    )
    Surface(
        modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()
            .heightIn(max = 360.dp)
            .semantics { contentDescription = progressText },
        shape = RoundedCornerShape(Ds.radiusLg),
        color = p.surfaceElevated,
        border = BorderStroke(Ds.border, p.border),
        shadowElevation = 2.dp
    ) {
        Column(
            Modifier.padding(Ds.lg).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Ds.sm)
        ) {
            Text(progressText, style = t.caption, color = p.textSecondary)
            LinearProgressIndicator(
                progress = { (stepIndex + 1f) / total },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = p.accent,
                trackColor = p.border
            )
            Spacer(Modifier.height(Ds.xs))
            Text(
                stringResource(step.titleRes),
                style = t.cardTitle, color = p.textPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Text(stringResource(step.bodyRes), style = t.body, color = p.textSecondary)
            Spacer(Modifier.height(Ds.sm))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Ds.sm)
            ) {
                NxTextButton(onClick = onSkip) { Text(stringResource(R.string.tutorial_skip), style = t.body) }
                Spacer(Modifier.weight(1f))
                NxSecondaryButton(onClick = onBack, enabled = stepIndex > 0) {
                    Text(stringResource(R.string.tutorial_back), style = t.body)
                }
                NxButton(onClick = onNext) {
                    Text(
                        stringResource(if (isLast) R.string.tutorial_finish else R.string.tutorial_next),
                        style = t.body
                    )
                }
            }
        }
    }
}
