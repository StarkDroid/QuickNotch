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

private const val MinDensityScale = 0.25f
