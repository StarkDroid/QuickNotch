package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.starkdroid.quicknotch.datasource.MacBackdropCapture
import com.starkdroid.quicknotch.datasource.MacBackdropFrame
import com.starkdroid.quicknotch.datasource.MacGlassPreset
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.SamplingMode

private val MacGlassEffect: RuntimeEffect by lazy {
    RuntimeEffect.makeForShader(MacGlassShader)
}

@Composable
internal fun MacGlassBackdrop(
    capture: MacBackdropCapture?,
    preset: MacGlassPreset,
    capsule: Boolean,
    cornerRadius: Dp,
    modifier: Modifier = Modifier
) {
    if (capture == null) return
    val frame by capture.frame.collectAsState()
    val density = LocalDensity.current
    val radiusPx = with(density) { cornerRadius.toPx() }
    val densityValue = density.density
    frame?.let { current ->
        Spacer(
            modifier = modifier.macGlassSurface(
                frame = current,
                preset = preset,
                capsule = capsule,
                radiusPx = radiusPx,
                density = densityValue
            )
        )
    }
}

private fun Modifier.macGlassSurface(
    frame: MacBackdropFrame,
    preset: MacGlassPreset,
    capsule: Boolean,
    radiusPx: Float,
    density: Float
): Modifier = drawBehind {
    val sharpShader = frame.sharp.asSkiaBitmap().makeShader(
        FilterTileMode.CLAMP,
        FilterTileMode.CLAMP,
        SamplingMode.LINEAR
    )
    val sameBlur = frame.blurred === frame.sharp
    val blurShader = if (sameBlur) {
        sharpShader
    } else {
        frame.blurred.asSkiaBitmap().makeShader(
            FilterTileMode.CLAMP,
            FilterTileMode.CLAMP,
            SamplingMode.LINEAR
        )
    }
    val zRadius = minOf(40f * density, size.height * 0.6f).coerceAtLeast(1f)
    val builder = RuntimeShaderBuilder(MacGlassEffect)
    builder.child("u_bg", sharpShader)
    builder.child("u_blur", blurShader)
    builder.uniform("u_size", size.width, size.height)
    builder.uniform("u_offset", frame.padPx.toFloat(), frame.padPx.toFloat())
    builder.uniform("u_radius", radiusPx)
    builder.uniform("u_capsule", if (capsule) 1f else 0f)
    builder.uniform("u_refract", Refraction)
    builder.uniform("u_chroma", ChromaticAberration)
    builder.uniform("u_edgeHL", EdgeHighlight)
    builder.uniform("u_spec", Specular)
    builder.uniform("u_fresnel", Fresnel)
    builder.uniform("u_distort", Distortion)
    builder.uniform("u_alpha", 1f)
    builder.uniform("u_sat", Saturation)
    builder.uniform("u_tint", TintStrength)
    builder.uniform("u_zRadius", zRadius)
    builder.uniform("u_brightness", preset.brightness)
    builder.uniform("u_bevelMode", 0f)
    val shader = builder.makeShader()
    val paint = Paint().apply { this.shader = shader }
    try {
        drawContext.canvas.nativeCanvas.drawRect(
            Rect.makeWH(size.width, size.height),
            paint
        )
    } finally {
        paint.close()
        shader.close()
        builder.close()
        if (!sameBlur) blurShader.close()
        sharpShader.close()
    }
}

private const val Refraction = 0.69f
private const val ChromaticAberration = 0.05f
private const val EdgeHighlight = 0.05f
private const val Specular = 0f
private const val Fresnel = 1f
private const val Distortion = 0f
private const val Saturation = 0f
private const val TintStrength = 0f

private const val MacGlassShader = """
uniform shader u_bg;
uniform shader u_blur;
uniform float2 u_size;
uniform float2 u_offset;
uniform float u_radius;
uniform float u_capsule;
uniform float u_refract;
uniform float u_chroma;
uniform float u_edgeHL;
uniform float u_spec;
uniform float u_fresnel;
uniform float u_distort;
uniform float u_alpha;
uniform float u_sat;
uniform float u_tint;
uniform float u_zRadius;
uniform float u_brightness;
uniform float u_bevelMode;

float rrSDF(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + float2(r);
    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
}

float segDist(float2 p, float2 a, float2 b) {
    float2 pa = p - a;
    float2 ba = b - a;
    float h = clamp(dot(pa, ba) / max(dot(ba, ba), 1e-5), 0.0, 1.0);
    return length(pa - ba * h);
}

float2 qbez(float2 a, float2 c, float2 b, float t) {
    float u = 1.0 - t;
    return u * u * a + 2.0 * u * t * c + t * t * b;
}

float bezDist(float2 p, float2 a, float2 c, float2 b) {
    float d = 1e6;
    float2 prev = a;
    for (int i = 1; i <= 4; i++) {
        float2 cur = qbez(a, c, b, float(i) * 0.25);
        d = min(d, segDist(p, prev, cur));
        prev = cur;
    }
    return d;
}

float notchInside(float2 q, float2 size) {
    float w = size.x;
    float h = size.y;
    float s = min(w * 0.026, h * 0.28);
    float r = min(h * 0.38, min(w * 0.10, h * 0.5));
    float d = 1e6;
    d = min(d, segDist(q, float2(0.0, 0.0), float2(w, 0.0)));
    d = min(d, bezDist(q, float2(w, 0.0), float2(w - s, 0.5 * s), float2(w - s, s)));
    d = min(d, segDist(q, float2(w - s, s), float2(w - s, h - r)));
    d = min(d, bezDist(q, float2(w - s, h - r), float2(w - s, h), float2(w - s - r, h)));
    d = min(d, segDist(q, float2(w - s - r, h), float2(s + r, h)));
    d = min(d, bezDist(q, float2(s + r, h), float2(s, h), float2(s, h - r)));
    d = min(d, segDist(q, float2(s, h - r), float2(s, s)));
    d = min(d, bezDist(q, float2(s, s), float2(s, 0.5 * s), float2(0.0, 0.0)));
    return d;
}

float insideAt(float2 q, float2 p, float2 half_, float radius, float capsule) {
    if (capsule > 0.5) {
        return -rrSDF(p, half_, min(radius, min(half_.x, half_.y)));
    }
    return notchInside(q, half_ * 2.0);
}

float bevelHeight(float d, float zR) {
    if (d <= 0.0) return 0.0;
    if (d >= zR) return zR;
    return sqrt(max(d * (2.0 * zR - d), 0.0));
}

float hash(float2 p) {
    return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);
}

half4 main(float2 coord) {
    float2 half_ = u_size * 0.5;
    float2 p = coord - half_;
    float inside = insideAt(coord, p, half_, u_radius, u_capsule);
    if (inside <= 0.0) return half4(0.0);
    float maxD = min(half_.x, half_.y);
    float edge = smoothstep(maxD * 0.35, 0.0, inside);
    float zR = max(u_zRadius, 1.0);
    float e = 2.0;
    float hC = bevelHeight(inside, zR);
    float hR = bevelHeight(insideAt(coord + float2(e, 0.0), p + float2(e, 0.0), half_, u_radius, u_capsule), zR);
    float hL = bevelHeight(insideAt(coord - float2(e, 0.0), p - float2(e, 0.0), half_, u_radius, u_capsule), zR);
    float hU = bevelHeight(insideAt(coord + float2(0.0, e), p + float2(0.0, e), half_, u_radius, u_capsule), zR);
    float hD = bevelHeight(insideAt(coord - float2(0.0, e), p - float2(0.0, e), half_, u_radius, u_capsule), zR);
    float2 hGrad = float2(hR - hL, hU - hD) / (2.0 * e);
    float3 N = normalize(float3(-hGrad, 1.0));
    float depth = smoothstep(0.0, zR, inside);
    float ior = 1.5;
    float refrPow = 1.0 - 1.0 / ior;
    float thickness = hC * 2.0;
    float thickNorm = thickness / max(zR * 2.0, 1.0);
    float sizeScale = clamp(half_.y / 70.0, 0.35, 1.4);
    float2 refrPx;
    if (u_bevelMode < 0.5) {
        float2 exitRefr = hGrad * refrPow;
        float2 entryRefr = hGrad * refrPow;
        float2 throughRefr = entryRefr * thickNorm * 0.5;
        refrPx = (exitRefr + entryRefr + throughRefr) * u_refract * 30.0 * sizeScale;
        float2 centerDir = -p / max(half_, float2(1.0));
        refrPx += centerDir * u_refract * 4.0 * depth * sizeScale;
    } else {
        refrPx = -p * u_refract * depth * 0.35;
    }
    float2 ns = p * 0.08;
    float2 micro = float2(hash(ns), hash(ns + float2(37.0))) - 0.5;
    micro = micro * u_distort * 4.0;
    float caS = u_chroma * 18.0 * (edge * 0.7 + 0.3) * 2.0;
    float2 caD = N.xy * caS;
    float2 base = coord + u_offset + refrPx + micro;
    half4 bgR = u_bg.eval(base + caD);
    half4 bgG = u_bg.eval(base);
    half4 bgB = u_bg.eval(base - caD);
    float4 sharp = float4(bgR.r, bgG.g, bgB.b, 1.0);
    half4 blR = u_blur.eval(base + caD);
    half4 blG = u_blur.eval(base);
    half4 blB = u_blur.eval(base - caD);
    float4 blur = float4(blR.r, blG.g, blB.b, 1.0);
    float3 col = mix(sharp.rgb, blur.rgb, 1.0 - edge * 0.15);
    col *= 1.0 + u_brightness;
    float lum = dot(col, float3(0.299, 0.587, 0.114));
    col = mix(float3(lum), col, 1.0 + u_sat);
    col = mix(col, col * float3(0.92, 0.95, 1.05), u_tint);
    col *= 1.0 + 0.06 * depth;
    float fres = pow(1.0 - abs(N.z), 4.0) * u_fresnel;
    float3 V = float3(0.0, 0.0, 1.0);
    float3 L1 = normalize(float3(0.4, 0.7, 1.0));
    float3 H1 = normalize(L1 + V);
    float sp1 = pow(max(dot(N, H1), 0.0), 90.0);
    float3 L2 = normalize(float3(-0.3, -0.5, 1.0));
    float3 H2 = normalize(L2 + V);
    float sp2 = pow(max(dot(N, H2), 0.0), 50.0) * 0.3;
    float3 L3 = normalize(float3(0.1, 0.3, 1.0));
    float spB = pow(max(dot(N, L3), 0.0), 6.0) * 0.1;
    float3 L4 = normalize(float3(0.0, 0.9, 0.4));
    float3 H4 = normalize(L4 + V);
    float sp4 = pow(max(dot(N, H4), 0.0), 120.0) * 0.6;
    float totalSpec = (sp1 + sp2 + spB + sp4) * u_spec;
    float borderWidth = 1.5;
    float innerStroke = smoothstep(-borderWidth - 1.0, -borderWidth, -inside)
        * (1.0 - smoothstep(-1.0, 0.0, -inside));
    float topBias = 0.5 + 0.5 * (-p.y / half_.y);
    innerStroke *= (0.4 + 0.6 * topBias);
    float rim = edge * u_edgeHL * 0.22;
    float innerGlow = smoothstep(5.0, 0.0, inside) * u_edgeHL * 0.15;
    float envRefl = (N.y * 0.5 + 0.5) * fres * 0.08;
    float3 fin = col;
    fin += float3(totalSpec);
    fin += float3(rim + innerGlow);
    fin += float3(innerStroke * u_edgeHL * 0.55);
    fin += float3(envRefl);
    fin = mix(fin, float3(1.0), fres * 0.2);
    return half4(half3(fin), half(u_alpha));
}
"""
