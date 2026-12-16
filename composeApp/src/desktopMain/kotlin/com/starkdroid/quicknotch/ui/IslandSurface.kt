package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.starkdroid.quicknotch.model.NotchSurface
import java.awt.image.BufferedImage
import kotlin.math.abs

/**
 * Island materials, brushes cached and size-independent because the
 * software renderer repaints every frame. TRANSLUCENT and SYSTEM_ACCENT
 * are smooth gradients, never textures; real blur comes from the window.
 */
internal object IslandSurface {

    data class Style(
        val fill: Brush,
        val sheen: Brush?,
        val border: Color,
        val borderWidth: Float
    )

    private val glassSheen = Brush.linearGradient(
        0f to Color.White.copy(alpha = 0.10f),
        0.35f to Color.White.copy(alpha = 0.025f),
        0.7f to Color.Transparent,
        1f to Color.White.copy(alpha = 0.05f)
    )

    private val styles: Map<NotchSurface, Style> = mapOf(
        NotchSurface.SOLID to Style(
            fill = SolidColor(Color(0xFF000000)),
            sheen = null,
            border = Color.White.copy(alpha = 0.12f),
            borderWidth = 0.5f
        ),
        NotchSurface.TRANSLUCENT to Style(
            fill = Brush.verticalGradient(
                0f to Color(0xC01C2637),
                0.55f to Color(0xAB101723),
                1f to Color(0xB80A0D15)
            ),
            sheen = glassSheen,
            border = Color.White.copy(alpha = 0.28f),
            borderWidth = 0.75f
        )
    )

    /**
     * The blurred surface is the captured backdrop itself. The optional black
     * tint adds contrast on bright wallpapers; with it off, the desktop's own
     * colours show through unchanged.
     */
    private fun blurGlass(tint: Boolean): Style = Style(
        fill = if (tint) {
            SolidColor(Color.Black.copy(alpha = BlurTintAlpha))
        } else {
            SolidColor(Color.Transparent)
        },
        sheen = null,
        border = Color.Transparent,
        borderWidth = 0f
    )

    /** Fixed scrim depth for the optional tint; never driven by the slider. */
    private const val BlurTintAlpha = 0.12f

    /**
     * Fine luminance grain, shared with the Windows frost: its capture bakes
     * the same hash pattern into the blurred bitmap, and the macOS native
     * blur path draws this tile instead, so both read as the same acrylic.
     * Strength follows the blur slider down to [GrainFloor] at its minimum,
     * exactly like the capture-side grain.
     */
    private const val GrainFloor = 0.25f
    private const val MaxGrainAlpha = 0.055f
    private const val GrainTileSizePx = 256

    internal val grainTile: ImageBitmap by lazy {
        val size = GrainTileSizePx
        val argb = IntArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                var h = x * 374761393 + y * 668265263
                h = h xor (h ushr 13)
                h *= 1274126177
                val delta = ((h ushr 24) and 0xFF) - 128
                val rgb = if (delta >= 0) 0xFFFFFF else 0x000000
                argb[y * size + x] = (abs(delta) shl 24) or rgb
            }
        }
        BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB).apply {
            setRGB(0, 0, size, size, argb, 0, size)
        }.toComposeImageBitmap()
    }

    internal val grainBrush: ShaderBrush by lazy {
        ShaderBrush(ImageShader(grainTile, TileMode.Repeated, TileMode.Repeated))
    }

    /** Grain overlay alpha for a blur [strength] in 0..1 (slider/max). */
    fun grainAlpha(strength: Float): Float {
        val amplitude = GrainFloor + (1f - GrainFloor) * strength.coerceIn(0f, 1f)
        return (MaxGrainAlpha * amplitude).coerceIn(0f, 1f)
    }

    // The accent style is a function of the OS accent, so it can't live in the
    // static map above; it is rebuilt only when the accent value changes (a
    // rare, user-driven event) and cached per value so steady-state rendering
    // never reallocates brushes between polls.
    @Volatile private var accented: Style? = null
    @Volatile private var accentedFor: Color? = null

    /**
     * Gaming transparency: no body, rim or shadow, only the HUD glyphs. Not
     * a NotchSurface entry because it is not a user material.
     */
    private val gameTransparent = Style(
        fill = SolidColor(Color.Transparent),
        sheen = null,
        border = Color.Transparent,
        borderWidth = 0f
    )

    fun styleFor(
        surface: NotchSurface,
        accent: Color?,
        blurred: Boolean = false,
        blurTint: Boolean = false,
        transparentInGame: Boolean = false
    ): Style =
        if (transparentInGame) {
            gameTransparent
        } else if (blurred) {
            blurGlass(blurTint)
        } else if (surface == NotchSurface.SYSTEM_ACCENT) {
            styleForAccent(accent)
        } else {
            styles.getValue(surface)
        }

    private fun styleForAccent(accent: Color?): Style {
        if (accent == null) return styles.getValue(NotchSurface.TRANSLUCENT)
        accented?.let { cached ->
            if (accentedFor == accent) return cached
        }
        return buildAccented(accent).also {
            accented = it
            accentedFor = accent
        }
    }

    /**
     * Translucent-glass body with the desktop accent blended in. The tint is
     * deliberate but restrained (roughly 15% of the full accent on the body) so
     * the notch stays glassy rather than reading as a solid colour swatch.
     */
    private fun buildAccented(accent: Color): Style {
        val accentRim = accent.copy(alpha = 0.7f)
        return Style(
            fill = Brush.verticalGradient(
                0f to lerp(Color(0xC01C2637), accent, 0.30f),
                0.55f to lerp(Color(0xAB101723), accent, 0.24f),
                1f to lerp(Color(0xB80A0D15), accent, 0.18f)
            ),
            sheen = Brush.linearGradient(
                0f to accent.copy(alpha = 0.30f),
                0.35f to Color.White.copy(alpha = 0.025f),
                0.7f to Color.Transparent,
                1f to Color.White.copy(alpha = 0.05f)
            ),
            border = accentRim,
            borderWidth = 0.75f
        )
    }
}

/** Paints body + sheen; callers apply the rim separately to match their own shape. */
internal fun Modifier.islandSurface(
    surface: NotchSurface,
    accent: Color? = null,
    blurred: Boolean = false,
    blurTint: Boolean = false,
    transparentInGame: Boolean = false
): Modifier = islandSurface(IslandSurface.styleFor(surface, accent, blurred, blurTint, transparentInGame))

internal fun Modifier.islandSurface(style: IslandSurface.Style): Modifier {
    var m = this.background(style.fill)
    if (style.sheen != null) m = m.background(style.sheen)
    return m
}

/**
 * The acrylic grain layer for the native-blur path (macOS): the same fine
 * luminance texture the Windows frost capture bakes into its bitmap, drawn
 * under the tint so both platforms frost identically. [strength] is the
 * blur slider position as a 0..1 fraction of its maximum.
 */
internal fun Modifier.islandGrain(strength: Float): Modifier {
    val alpha = IslandSurface.grainAlpha(strength)
    return drawBehind { drawRect(brush = IslandSurface.grainBrush, alpha = alpha) }
}
