package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import com.starkdroid.quicknotch.model.NotchSurface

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

/**
 * Paints the cached surface: translucent body first, then the light sheen for
 * glass. The rim is applied separately by callers so each can match its own
 * shape.
 */
internal fun Modifier.islandSurface(
    surface: NotchSurface,
    accent: Color? = null,
    blurred: Boolean = false,
    blurTint: Boolean = false,
    transparentInGame: Boolean = false
): Modifier {
    val style = IslandSurface.styleFor(surface, accent, blurred, blurTint, transparentInGame)
    var m = this.background(style.fill)
    if (style.sheen != null) m = m.background(style.sheen)
    return m
}
