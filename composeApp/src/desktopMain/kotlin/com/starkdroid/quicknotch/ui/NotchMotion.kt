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
import com.starkdroid.quicknotch.model.NotchStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

// Near-critically-damped springs mirror AppKit's default view animation: a
// fast, confident response that settles without a rubbery bounce, so the notch
// never overshoots its window footprint (which would clip) yet still feels
// organic rather than linear.

internal fun notchSizeSpring(
    expanded: Boolean,
    style: NotchStyle
) = spring(
    // The default flush notch gets a visibly springy character: it overshoots
    // a little on the way out and settles with a small rebound on the way in.
    // Capsule styles keep the calmer near-critical spring.
    dampingRatio = if (style == NotchStyle.NOTCH) {
        if (expanded) 0.62f else 0.72f
    } else {
        0.75f
    },
    stiffness = if (style == NotchStyle.NOTCH) 360f else 400f,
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
    dampingRatio = 0.68f,
    stiffness = 300f,
    visibilityThreshold = IntOffset.VisibilityThreshold
)
internal val QuickViewSlideOut = spring<IntOffset>(
    dampingRatio = 0.78f,
    stiffness = 340f,
    visibilityThreshold = IntOffset.VisibilityThreshold
)
internal val QuickViewFadeOut = tween<Float>(420)

internal fun quickViewPopSpring() = spring(
    dampingRatio = 0.75f,
    stiffness = 460f,
    visibilityThreshold = 0.001f
)
internal const val QuickViewPopScale = 0.96f

internal fun dockRiseSpring() = spring<IntOffset>(
    dampingRatio = 0.82f,
    stiffness = 320f,
    visibilityThreshold = IntOffset.VisibilityThreshold
)

internal const val IdleDockEntryScale = 0.82f
internal val IdleDockOrigin = TransformOrigin(0.5f, 0.08f)
internal val IdleDockFadeIn = tween<Float>(300, easing = FastOutSlowInEasing)
internal val IdleDockFadeOut = tween<Float>(180)

internal fun dockRevealSpring() = spring(
    dampingRatio = 0.78f,
    stiffness = 330f,
    visibilityThreshold = 0.001f
)

internal fun idleDockRevealSpring() = spring(
    dampingRatio = 0.9f,
    stiffness = 180f,
    visibilityThreshold = 0.001f
)

internal fun sharedBoundsSpring() = spring<Rect>(dampingRatio = 0.88f, stiffness = 400f)

internal const val FisheyeRadiusFactor = 1.5f

internal val IconLift = 8.dp

internal val HoverGlow = 10.dp

internal const val DockLabelFontSizeFactor = 0.145f

internal const val HoverPollMs = 100L

internal const val DockWarmDelayMs = 3_200L

internal const val DockWarmIconWaitMs = 5_000L

internal const val DockWarmVisibleMs = 600L

internal const val HoverExpandGracePolls = 3

internal const val HoverFootprintTimeoutPolls = 20

internal const val SystemAccentPollMs = 3000L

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


