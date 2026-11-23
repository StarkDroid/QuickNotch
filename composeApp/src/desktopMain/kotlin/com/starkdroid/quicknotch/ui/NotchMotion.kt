package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

// Near-critically-damped springs mirror AppKit's default view animation: a
// fast, confident response that settles without a rubbery bounce, so the notch
// never overshoots its window footprint (which would clip) yet still feels
// organic rather than linear.

internal fun notchSizeSpring() = spring(
    // A touch faster than before, still near-critical: the island lives inside
    // a fixed window, so a visible overshoot would clip at its edge.
    dampingRatio = 0.88f,
    stiffness = 420f,
    visibilityThreshold = Dp.VisibilityThreshold
)

internal fun iconSpring() = spring(
    // The fisheye is the one place a little bounce reads as "alive" rather
    // than as lag; the pointer still drives the target every frame.
    dampingRatio = 0.75f,
    stiffness = 850f,
    visibilityThreshold = 0.001f
)

internal fun pageSpring() = spring(
    // Snappy paging with a small settle. The page is clipped by the island, so
    // the overshoot reads as weight, not as a page left hanging.
    dampingRatio = 0.8f,
    stiffness = 1100f,
    visibilityThreshold = 0.001f
)

// The dock reveal is a pure layer animation (alpha + scale) over an
// always-composed, always-expanded-size dock — nothing is measured or laid out
// while the window is growing, which is what removed the open-time frame drops.
internal val DockFadeIn = tween<Float>(170, easing = FastOutSlowInEasing)
internal val DockFadeOut = tween<Float>(90)

// Idle expansion slides the quickview down while the dock rises behind
// it. Live music skips this because the shared-element morph carries the
// content.
internal val QuickViewSlideIn = spring<IntOffset>(
    dampingRatio = 0.8f,
    stiffness = 320f,
    visibilityThreshold = IntOffset.VisibilityThreshold
)
internal val QuickViewSlideOut = spring<IntOffset>(
    dampingRatio = 0.9f,
    stiffness = 380f,
    visibilityThreshold = IntOffset.VisibilityThreshold
)
internal val QuickViewFadeOut = tween<Float>(420)

/** A clip-safe scale pop for the quickview handoff (it only shrinks). */
internal fun quickViewPopSpring() = spring(
    dampingRatio = 0.9f,
    stiffness = 520f,
    visibilityThreshold = 0.001f
)
internal const val QuickViewPopScale = 0.96f

/** A gentle vertical rise for the dock content; the window clips the start. */
internal fun dockRiseSpring() = spring<IntOffset>(
    dampingRatio = 0.82f,
    stiffness = 320f,
    visibilityThreshold = IntOffset.VisibilityThreshold
)

/** Entry size for the idle dock: far enough below 1 to read as "coming to the
 * front", not so small it feels like a locket pop. Growth is anchored near the
 * top edge where the pill sits, so the apps rise from behind the quickview. */
internal const val IdleDockEntryScale = 0.82f
internal val IdleDockOrigin = TransformOrigin(0.5f, 0.08f)
internal val IdleDockFadeIn = tween<Float>(300, easing = FastOutSlowInEasing)
internal val IdleDockFadeOut = tween<Float>(180)

internal fun dockRevealSpring() = spring(
    dampingRatio = 0.86f,
    stiffness = 340f,
    visibilityThreshold = 0.001f
)

/** The idle dock's slower rise with a little more settle than the music pop. */
internal fun idleDockRevealSpring() = spring(
    dampingRatio = 0.9f,
    stiffness = 180f,
    visibilityThreshold = 0.001f
)

/**
 * The same near-critically-damped spring as the notch, so both ends of a
 * morph read as one move.
 */
internal fun sharedBoundsSpring() = spring<Rect>(dampingRatio = 0.88f, stiffness = 400f)

/** Distance from an icon centre (in multiples of icon size) the wave reaches. */
internal const val FisheyeRadiusFactor = 1.5f

/** Cross-axis travel of a fully magnified icon, in dp. */
internal val IconLift = 8.dp

/**
 * Extra tolerance around the island; the hover footprint is the island plus
 * this glow, never the window.
 */
internal val HoverGlow = 10.dp

/** Label font size as a fraction of the expanded dock height (≈11sp at 78dp). */
internal const val DockLabelFontSizeFactor = 0.145f

/**
 * Hard limit on waiting for the size spring, so an interrupted animation
 * cannot leave the notch stuck.
 */
internal const val IslandSettleTimeoutMs = 650L

/**
 * Cosine-squared falloff peaking at the cursor and easing to 1.0 at
 * radiusPx.
 */
internal fun fisheyeScale(
    pointer: Float?,
    center: Float?,
    radiusPx: Float,
    peakScale: Float
): Float {
    if (pointer == null || center == null || radiusPx <= 0f) return 1f
    val distance = abs(pointer - center)
    if (distance >= radiusPx) return 1f
    val normalized = (distance / radiusPx) * (PI.toFloat() / 2f)
    val factor = cos(normalized) * cos(normalized)
    return 1f + (peakScale - 1f) * factor
}

/**
 * Continuous animations are capped at this rate; a full overlay repaint
 * is the cost, and freezing them looked like a bug.
 */
internal const val PillAnimationFps = 30f

/** The matching [kotlinx.coroutines.delay] step, in milliseconds. */
internal val PillAnimationStepMillis = (1000L / PillAnimationFps).toLong()
