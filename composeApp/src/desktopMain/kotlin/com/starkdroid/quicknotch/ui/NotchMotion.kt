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
    expanded: Boolean = false,
    style: NotchStyle = NotchStyle.NOTCH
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

/** A clip-safe scale pop for the quickview handoff (it only shrinks). */
internal fun quickViewPopSpring() = spring(
    dampingRatio = 0.75f,
    stiffness = 460f,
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
    dampingRatio = 0.78f,
    stiffness = 330f,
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
 * Cadence of the expanded-notch cursor watchdog. It reads the real pointer
 * because a click-through window gets no mouse events, so a lost Exit would
 * otherwise leave the dock expanded forever.
 */
internal const val HoverPollMs = 100L

/**
 * When the one-shot dock warm-up runs after launch: just past the welcome
 * greeting, so the first real expansion does not pay first-composition,
 * shader, font and texture-upload costs that every later expansion skips.
 */
internal const val DockWarmDelayMs = 3_200L

/** Bounded wait inside the warm-up for favorite icons, so the pass draws real bitmaps. */
internal const val DockWarmIconWaitMs = 5_000L

/** How long the hidden warm-up composition stays up (a few dozen frames). */
internal const val DockWarmVisibleMs = 600L

/**
 * Polls to ignore right after expansion, while the size spring and first
 * layout settle, so a transient footprint read cannot retract the notch
 * under a stationary cursor.
 */
internal const val HoverExpandGracePolls = 3

/**
 * Consecutive polls allowed without any hover footprint before the watchdog
 * collapses anyway. The footprint is a snapshot rect, so this only fires if
 * the hover box somehow never lays out while expanded.
 */
internal const val HoverFootprintTimeoutPolls = 20

/** How often the OS accent is re-read while something displays it. */
internal const val SystemAccentPollMs = 3000L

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


