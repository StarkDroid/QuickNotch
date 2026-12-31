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
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.datasource.MacAppKit
import com.starkdroid.quicknotch.model.NotchSurface
import java.awt.image.BufferedImage
import kotlin.math.abs

internal object IslandSurface {

    data class Style(
        val fill: Brush,
        val sheen: Brush?,
        val border: Color,
        val borderWidth: Float
    )

    private val styles: Map<NotchSurface, Style> = mapOf(
        NotchSurface.SOLID to Style(
            fill = SolidColor(Color(0xFF000000)),
            sheen = null,
            border = Color.White.copy(alpha = 0.12f),
            borderWidth = 0.5f
        ),
        NotchSurface.TRANSLUCENT to Style(
            fill = SolidColor(Color(0xB814120E)),
            sheen = null,
            border = Color.White.copy(alpha = 0.22f),
            borderWidth = 0.75f
        )
    )

    private fun blurGlass(tint: Boolean): Style = Style(
        fill = SolidColor(Color.Black.copy(alpha = if (tint) BlurTintAlpha else 0f)),
        sheen = null,
        border = Color.Transparent,
        borderWidth = 0f
    )

    private const val BlurTintAlpha = 0.44f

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

    fun grainAlpha(strength: Float): Float {
        val amplitude = GrainFloor + (1f - GrainFloor) * strength.coerceIn(0f, 1f)
        return (MaxGrainAlpha * amplitude).coerceIn(0f, 1f)
    }

    @Volatile private var accented: Style? = null
    @Volatile private var accentedFor: Color? = null

    private val gameTransparent = Style(
        fill = SolidColor(Color.Transparent),
        sheen = null,
        border = Color.Transparent,
        borderWidth = 0f
    )

    private val liquidGlassPreview = Style(
        fill = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.22f)
            )
        ),
        sheen = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.22f),
                Color.Transparent
            )
        ),
        border = Color.White.copy(alpha = 0.38f),
        borderWidth = 0.75f
    )

    private val liquidGlassNative = Style(
        fill = SolidColor(Color.Transparent),
        sheen = null,
        border = Color.Transparent,
        borderWidth = 0f
    )

    internal val shaderGlass = Style(
        fill = SolidColor(Color.Transparent),
        sheen = null,
        border = Color.Transparent,
        borderWidth = 0f
    )

    @Suppress("LongParameterList")
    fun styleFor(
        surface: NotchSurface,
        accent: Color?,
        blurred: Boolean = false,
        blurTint: Boolean = false,
        transparentInGame: Boolean = false,
        nativeLiquidGlass: Boolean = false
    ): Style =
        if (transparentInGame) {
            gameTransparent
        } else if (blurred) {
            blurGlass(blurTint)
        } else if (surface == NotchSurface.SYSTEM_ACCENT) {
            styleForAccent(accent)
        } else if (surface == NotchSurface.LIQUID_GLASS) {
            when {
                !surface.isAvailable() -> styles.getValue(NotchSurface.SOLID)
                nativeLiquidGlass -> liquidGlassNative
                else -> liquidGlassPreview
            }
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

    private fun buildAccented(accent: Color): Style {
        val accentRim = accent.copy(alpha = 0.7f)
        return Style(
            fill = SolidColor(lerp(Color(0xB814120E), accent, 0.30f)),
            sheen = null,
            border = accentRim,
            borderWidth = 0.75f
        )
    }
}

internal fun NotchSurface.isAvailable(): Boolean =
    this != NotchSurface.LIQUID_GLASS ||
        (HostPlatform.isMac && MacAppKit.liquidGlassAvailable)

internal fun availableNotchSurfaces(): List<NotchSurface> =
    NotchSurface.entries.filter { it.isAvailable() }

internal fun NotchSurface.orFallback(): NotchSurface =
    if (isAvailable()) this else NotchSurface.SOLID

@Suppress("LongParameterList")
internal fun Modifier.islandSurface(
    surface: NotchSurface,
    accent: Color? = null,
    blurred: Boolean = false,
    blurTint: Boolean = false,
    transparentInGame: Boolean = false,
    nativeLiquidGlass: Boolean = false
): Modifier = islandSurface(
    IslandSurface.styleFor(
        surface,
        accent,
        blurred,
        blurTint,
        transparentInGame,
        nativeLiquidGlass
    )
)

internal fun Modifier.islandSurface(style: IslandSurface.Style): Modifier {
    var m = this.background(style.fill)
    if (style.sheen != null) m = m.background(style.sheen)
    return m
}

internal fun Modifier.islandGrain(strength: Float): Modifier {
    val alpha = IslandSurface.grainAlpha(strength)
    return drawBehind { drawRect(brush = IslandSurface.grainBrush, alpha = alpha) }
}
