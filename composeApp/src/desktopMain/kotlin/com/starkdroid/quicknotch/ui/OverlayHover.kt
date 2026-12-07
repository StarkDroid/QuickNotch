package com.starkdroid.quicknotch.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.unit.IntSize
import java.awt.MouseInfo
import java.awt.Point


/**
 * The hover area is a sibling above the dock.
 * sharePointerInputWithSiblings keeps hover events flowing while the dock
 * keeps scroll and clicks.
 */
internal class SharingHoverNode(
    var onHoverChanged: (Boolean) -> Unit
) : Modifier.Node(), PointerInputModifierNode {

    override fun onPointerEvent(event: PointerEvent, pass: PointerEventPass, bounds: IntSize) {
        when (event.type) {
            PointerEventType.Enter -> onHoverChanged(true)
            PointerEventType.Exit -> onHoverChanged(false)
            else -> Unit
        }
    }

    override fun onCancelPointerInput() {
        // Callback-only hover tracking holds no gesture state to reset.
    }

    override fun sharePointerInputWithSiblings(): Boolean = true
}

internal class SharingHoverElement(
    private val onHoverChanged: (Boolean) -> Unit
) : ModifierNodeElement<SharingHoverNode>() {
    override fun create(): SharingHoverNode = SharingHoverNode(onHoverChanged)
    override fun update(node: SharingHoverNode) {
        node.onHoverChanged = onHoverChanged
    }

    override fun equals(other: Any?): Boolean =
        other is SharingHoverElement && other.onHoverChanged == onHoverChanged

    override fun hashCode(): Int = onHoverChanged.hashCode()
}

internal fun Modifier.sharingHover(onHoverChanged: (Boolean) -> Unit): Modifier =
    this.then(SharingHoverElement(onHoverChanged))

/**
 * True while the real cursor is inside [windowRectPx]. Collapse is gated on
 * this because resize events flap the hover region; awtDrift corrects
 * AWT's stale origin above the menu bar.
 *
 * The caller snapshots the rect's values (window-relative) at layout time
 * instead of holding a LayoutCoordinates: a stored instance can go
 * permanently detached (node replaced, then idle with no relayout to refresh
 * it), which wedged the watchdog in its not-attached branch and left the
 * notch stuck expanded. Window-relative values are also safe to snapshot
 * during the first layout, before the window is showing — screen conversion
 * happens here, at poll time, via [windowOrigin] (AWT points).
 *
 * Compose reports offsets in physical pixels while MouseInfo reports AWT
 * points, so the rect is divided by [density] (physical px per point) before
 * comparing — comparing raw units always read "outside" on a Retina display,
 * whose window sits hundreds of points from the screen origin. The drift is
 * already in points and is applied after the conversion.
 */
internal fun cursorInWindowRect(
    windowRectPx: Rect,
    windowOrigin: Point,
    awtDrift: Point?,
    density: Float
): Boolean {
    // An unreadable pointer reads as inside: collapse must never fire on a guess.
    val pointer = MouseInfo.getPointerInfo()?.location
    return if (pointer == null) {
        true
    } else {
        val scale = density.coerceAtLeast(MinDensityScale)
        val driftX = awtDrift?.x?.toFloat() ?: 0f
        val driftY = awtDrift?.y?.toFloat() ?: 0f
        val rect = Rect(
            Offset(
                windowOrigin.x + windowRectPx.left / scale + driftX,
                windowOrigin.y + windowRectPx.top / scale + driftY
            ),
            Offset(
                windowOrigin.x + windowRectPx.right / scale + driftX,
                windowOrigin.y + windowRectPx.bottom / scale + driftY
            )
        )
        rect.contains(Offset(pointer.x.toFloat(), pointer.y.toFloat()))
    }
}

/** Lower bound for the px-per-point conversion, matching the passthrough gate. */
private const val MinDensityScale = 0.25f
