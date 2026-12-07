@file:Suppress("LargeClass", "MaxLineLength")

package com.starkdroid.quicknotch.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The app's glyphs in the HugeIcons stroke-rounded style (MIT,
 * hugeicons.com; @hugeicons/core-free-icons 1.2.1), vendored as
 * [ImageVector] data so no icon artifact is packaged. Stroke
 * widths, caps and joins match the upstream SVGs per element,
 * and [Icon][androidx.compose.material3.Icon] tints recolour the
 * black stroke. The power and drag-grip glyphs are drawn in
 * the same style (the free set has no plain power symbol, and
 * its grip dots are degenerate zero-length strokes).
 */
internal object AppIcons {
    val Add: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Add",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12.001f, 5.00003f)
                verticalLineTo(19.002f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19.002f, 12.002f)
                lineTo(4.99998f, 12.002f)
            }
        }.build()
    }

    val Apps: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Apps",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.88884f, 9.66294f)
                curveTo(4.39329f, 10.0f, 5.09552f, 10.0f, 6.49998f, 10.0f)
                curveTo(7.90445f, 10.0f, 8.60668f, 10.0f, 9.11113f, 9.66294f)
                curveTo(9.32951f, 9.51702f, 9.51701f, 9.32952f, 9.66292f, 9.11114f)
                curveTo(9.99998f, 8.60669f, 9.99998f, 7.90446f, 9.99998f, 6.5f)
                curveTo(9.99998f, 5.09554f, 9.99998f, 4.39331f, 9.66292f, 3.88886f)
                curveTo(9.51701f, 3.67048f, 9.32951f, 3.48298f, 9.11113f, 3.33706f)
                curveTo(8.60668f, 3.0f, 7.90445f, 3.0f, 6.49998f, 3.0f)
                curveTo(5.09552f, 3.0f, 4.39329f, 3.0f, 3.88884f, 3.33706f)
                curveTo(3.67046f, 3.48298f, 3.48296f, 3.67048f, 3.33705f, 3.88886f)
                curveTo(2.99998f, 4.39331f, 2.99998f, 5.09554f, 2.99998f, 6.5f)
                curveTo(2.99998f, 7.90446f, 2.99998f, 8.60669f, 3.33705f, 9.11114f)
                curveTo(3.48296f, 9.32952f, 3.67046f, 9.51702f, 3.88884f, 9.66294f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.8888f, 9.66294f)
                curveTo(15.3933f, 10.0f, 16.0955f, 10.0f, 17.5f, 10.0f)
                curveTo(18.9044f, 10.0f, 19.6067f, 10.0f, 20.1111f, 9.66294f)
                curveTo(20.3295f, 9.51702f, 20.517f, 9.32952f, 20.6629f, 9.11114f)
                curveTo(21.0f, 8.60669f, 21.0f, 7.90446f, 21.0f, 6.5f)
                curveTo(21.0f, 5.09554f, 21.0f, 4.39331f, 20.6629f, 3.88886f)
                curveTo(20.517f, 3.67048f, 20.3295f, 3.48298f, 20.1111f, 3.33706f)
                curveTo(19.6067f, 3.0f, 18.9044f, 3.0f, 17.5f, 3.0f)
                curveTo(16.0955f, 3.0f, 15.3933f, 3.0f, 14.8888f, 3.33706f)
                curveTo(14.6705f, 3.48298f, 14.483f, 3.67048f, 14.337f, 3.88886f)
                curveTo(14.0f, 4.39331f, 14.0f, 5.09554f, 14.0f, 6.5f)
                curveTo(14.0f, 7.90446f, 14.0f, 8.60669f, 14.337f, 9.11114f)
                curveTo(14.483f, 9.32952f, 14.6705f, 9.51702f, 14.8888f, 9.66294f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.88884f, 20.6629f)
                curveTo(4.39329f, 21.0f, 5.09552f, 21.0f, 6.49998f, 21.0f)
                curveTo(7.90445f, 21.0f, 8.60668f, 21.0f, 9.11113f, 20.6629f)
                curveTo(9.32951f, 20.517f, 9.51701f, 20.3295f, 9.66292f, 20.1111f)
                curveTo(9.99998f, 19.6067f, 9.99998f, 18.9045f, 9.99998f, 17.5f)
                curveTo(9.99998f, 16.0955f, 9.99998f, 15.3933f, 9.66292f, 14.8889f)
                curveTo(9.51701f, 14.6705f, 9.32951f, 14.483f, 9.11113f, 14.3371f)
                curveTo(8.60668f, 14.0f, 7.90445f, 14.0f, 6.49998f, 14.0f)
                curveTo(5.09552f, 14.0f, 4.39329f, 14.0f, 3.88884f, 14.3371f)
                curveTo(3.67046f, 14.483f, 3.48296f, 14.6705f, 3.33705f, 14.8889f)
                curveTo(2.99998f, 15.3933f, 2.99998f, 16.0955f, 2.99998f, 17.5f)
                curveTo(2.99998f, 18.9045f, 2.99998f, 19.6067f, 3.33705f, 20.1111f)
                curveTo(3.48296f, 20.3295f, 3.67046f, 20.517f, 3.88884f, 20.6629f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.8888f, 20.6629f)
                curveTo(15.3933f, 21.0f, 16.0955f, 21.0f, 17.5f, 21.0f)
                curveTo(18.9044f, 21.0f, 19.6067f, 21.0f, 20.1111f, 20.6629f)
                curveTo(20.3295f, 20.517f, 20.517f, 20.3295f, 20.6629f, 20.1111f)
                curveTo(21.0f, 19.6067f, 21.0f, 18.9045f, 21.0f, 17.5f)
                curveTo(21.0f, 16.0955f, 21.0f, 15.3933f, 20.6629f, 14.8889f)
                curveTo(20.517f, 14.6705f, 20.3295f, 14.483f, 20.1111f, 14.3371f)
                curveTo(19.6067f, 14.0f, 18.9044f, 14.0f, 17.5f, 14.0f)
                curveTo(16.0955f, 14.0f, 15.3933f, 14.0f, 14.8888f, 14.3371f)
                curveTo(14.6705f, 14.483f, 14.483f, 14.6705f, 14.337f, 14.8889f)
                curveTo(14.0f, 15.3933f, 14.0f, 16.0955f, 14.0f, 17.5f)
                curveTo(14.0f, 18.9045f, 14.0f, 19.6067f, 14.337f, 20.1111f)
                curveTo(14.483f, 20.3295f, 14.6705f, 20.517f, 14.8888f, 20.6629f)
                close()
            }
        }.build()
    }

    val ArrowBack: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "ArrowBack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f,
            autoMirror = true
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15.0f, 6.0f)
                curveTo(15.0f, 6.0f, 9.00001f, 10.4189f, 9.0f, 12.0f)
                curveTo(8.99999f, 13.5812f, 15.0f, 18.0f, 15.0f, 18.0f)
            }
        }.build()
    }

    val BarChart: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "BarChart",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.0f, 9.0f)
                verticalLineTo(20.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8.0f, 4.0f)
                verticalLineTo(20.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12.0f, 11.0f)
                verticalLineTo(20.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(16.0f, 7.0f)
                verticalLineTo(20.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20.0f, 14.0f)
                verticalLineTo(20.0f)
            }
        }.build()
    }

    val CalendarMonth: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "CalendarMonth",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(16.0f, 2.0f)
                verticalLineTo(6.0f)
                moveTo(8.0f, 2.0f)
                verticalLineTo(6.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(13.0f, 4.0f)
                horizontalLineTo(11.0f)
                curveTo(7.22876f, 4.0f, 5.34315f, 4.0f, 4.17157f, 5.17157f)
                curveTo(3.0f, 6.34315f, 3.0f, 8.22876f, 3.0f, 12.0f)
                verticalLineTo(14.0f)
                curveTo(3.0f, 17.7712f, 3.0f, 19.6569f, 4.17157f, 20.8284f)
                curveTo(5.34315f, 22.0f, 7.22876f, 22.0f, 11.0f, 22.0f)
                horizontalLineTo(13.0f)
                curveTo(16.7712f, 22.0f, 18.6569f, 22.0f, 19.8284f, 20.8284f)
                curveTo(21.0f, 19.6569f, 21.0f, 17.7712f, 21.0f, 14.0f)
                verticalLineTo(12.0f)
                curveTo(21.0f, 8.22876f, 21.0f, 6.34315f, 19.8284f, 5.17157f)
                curveTo(18.6569f, 4.0f, 16.7712f, 4.0f, 13.0f, 4.0f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.0f, 10.0f)
                horizontalLineTo(21.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11.0f, 14.0f)
                horizontalLineTo(16.0f)
                moveTo(8.0f, 14.0f)
                horizontalLineTo(8.00898f)
                moveTo(13.0f, 18.0f)
                horizontalLineTo(8.0f)
                moveTo(16.0f, 18.0f)
                horizontalLineTo(15.991f)
            }
        }.build()
    }

    val Check: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Check",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.0f, 14.0f)
                lineTo(8.5f, 17.5f)
                lineTo(19.0f, 6.5f)
            }
        }.build()
    }

    val Close: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Close",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18.0f, 6.0f)
                lineTo(6.00081f, 17.9992f)
                moveTo(17.9992f, 18.0f)
                lineTo(6.0f, 6.00085f)
            }
        }.build()
    }

    val Coffee: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Coffee",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(18.2505f, 10.5f)
                horizontalLineTo(19.6403f)
                curveTo(21.4918f, 10.5f, 22.0421f, 10.7655f, 21.9975f, 12.0838f)
                curveTo(21.9237f, 14.2674f, 20.939f, 16.8047f, 17.0f, 17.5f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(5.94627f, 20.6145f)
                curveTo(2.57185f, 18.02f, 2.07468f, 14.3401f, 2.00143f, 10.5001f)
                curveTo(1.96979f, 8.8413f, 2.45126f, 8.5f, 4.65919f, 8.5f)
                horizontalLineTo(15.3408f)
                curveTo(17.5487f, 8.5f, 18.0302f, 8.8413f, 17.9986f, 10.5001f)
                curveTo(17.9253f, 14.3401f, 17.4281f, 18.02f, 14.0537f, 20.6145f)
                curveTo(13.0934f, 21.3528f, 12.2831f, 21.5f, 10.9194f, 21.5f)
                horizontalLineTo(9.08064f)
                curveTo(7.71686f, 21.5f, 6.90658f, 21.3528f, 5.94627f, 20.6145f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11.3089f, 2.5f)
                curveTo(10.7622f, 2.83861f, 10.0012f, 4.0f, 10.0012f, 5.5f)
                moveTo(7.53971f, 4.0f)
                curveTo(7.53971f, 4.0f, 7.0f, 4.5f, 7.0f, 5.5f)
                moveTo(14.0012f, 4.0f)
                curveTo(13.7279f, 4.1693f, 13.5f, 5.0f, 13.5f, 5.5f)
            }
        }.build()
    }

    val Delete: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Delete",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(19.5f, 5.5f)
                lineTo(18.8803f, 15.5251f)
                curveTo(18.7219f, 18.0864f, 18.6428f, 19.3671f, 18.0008f, 20.2879f)
                curveTo(17.6833f, 20.7431f, 17.2747f, 21.1273f, 16.8007f, 21.416f)
                curveTo(15.8421f, 22.0f, 14.559f, 22.0f, 11.9927f, 22.0f)
                curveTo(9.42312f, 22.0f, 8.1383f, 22.0f, 7.17905f, 21.4149f)
                curveTo(6.7048f, 21.1257f, 6.296f, 20.7408f, 5.97868f, 20.2848f)
                curveTo(5.33688f, 19.3626f, 5.25945f, 18.0801f, 5.10461f, 15.5152f)
                lineTo(4.5f, 5.5f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(3.0f, 5.5f)
                horizontalLineTo(21.0f)
                moveTo(16.0557f, 5.5f)
                lineTo(15.3731f, 4.09173f)
                curveTo(14.9196f, 3.15626f, 14.6928f, 2.68852f, 14.3017f, 2.39681f)
                curveTo(14.215f, 2.3321f, 14.1231f, 2.27454f, 14.027f, 2.2247f)
                curveTo(13.5939f, 2.0f, 13.0741f, 2.0f, 12.0345f, 2.0f)
                curveTo(10.9688f, 2.0f, 10.436f, 2.0f, 9.99568f, 2.23412f)
                curveTo(9.8981f, 2.28601f, 9.80498f, 2.3459f, 9.71729f, 2.41317f)
                curveTo(9.32164f, 2.7167f, 9.10063f, 3.20155f, 8.65861f, 4.17126f)
                lineTo(8.05292f, 5.5f)
            }
        }.build()
    }

    val DragHandle: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "DragHandle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round) {
                moveTo(5.0f, 9.5f)
                horizontalLineTo(19.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round) {
                moveTo(5.0f, 14.5f)
                horizontalLineTo(19.0f)
            }
        }.build()
    }

    val ExpandMore: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "ExpandMore",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18.0f, 9.00005f)
                curveTo(18.0f, 9.00005f, 13.5811f, 15.0f, 12.0f, 15.0f)
                curveTo(10.4188f, 15.0f, 6.0f, 9.0f, 6.0f, 9.0f)
            }
        }.build()
    }

    val FolderOpen: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "FolderOpen",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(2.5f, 20.0f)
                verticalLineTo(8.87695f)
                curveTo(2.5f, 7.58945f, 2.5f, 6.9457f, 2.78533f, 6.47048f)
                curveTo(2.9541f, 6.18939f, 3.18939f, 5.9541f, 3.47048f, 5.78533f)
                curveTo(3.9457f, 5.5f, 4.59449f, 5.5f, 5.89206f, 5.5f)
                curveTo(6.52339f, 5.5f, 6.83906f, 5.5f, 7.12612f, 5.58819f)
                curveTo(7.31759f, 5.64702f, 7.49914f, 5.73428f, 7.66469f, 5.84705f)
                curveTo(7.91289f, 6.01611f, 8.10859f, 6.26074f, 8.5f, 6.75f)
                curveTo(8.89141f, 7.23926f, 9.08711f, 7.48389f, 9.33531f, 7.65295f)
                curveTo(9.50086f, 7.76572f, 9.68241f, 7.85298f, 9.87388f, 7.91181f)
                curveTo(10.1609f, 8.0f, 10.4742f, 8.0f, 11.1008f, 8.0f)
                horizontalLineTo(15.0f)
                curveTo(16.4045f, 8.0f, 17.1067f, 8.0f, 17.6111f, 8.33706f)
                curveTo(17.8295f, 8.48298f, 18.017f, 8.67048f, 18.1629f, 8.88886f)
                curveTo(18.5f, 9.39331f, 18.5f, 10.0955f, 18.5f, 11.5f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(4.42028f, 14.0144f)
                lineTo(3.63368f, 16.0144f)
                curveTo(2.65618f, 18.4998f, 2.16743f, 19.7425f, 2.7524f, 20.6213f)
                curveTo(3.33737f, 21.5f, 4.65337f, 21.5f, 7.28537f, 21.5f)
                horizontalLineTo(15.1903f)
                curveTo(16.4249f, 21.5f, 17.0422f, 21.5f, 17.5295f, 21.1795f)
                curveTo(18.0169f, 20.859f, 18.2702f, 20.2865f, 18.7769f, 19.1415f)
                lineTo(19.6618f, 17.1415f)
                curveTo(20.7866f, 14.5992f, 21.349f, 13.3281f, 20.7679f, 12.4141f)
                curveTo(20.1868f, 11.5f, 18.8163f, 11.5f, 16.0752f, 11.5f)
                horizontalLineTo(8.07196f)
                curveTo(6.78232f, 11.5f, 6.1375f, 11.5f, 5.63811f, 11.8439f)
                curveTo(5.13872f, 12.1877f, 4.89924f, 12.7966f, 4.42028f, 14.0144f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11.5f, 4.51456f)
                curveTo(12.4151f, 3.28409f, 13.6662f, 2.55594f, 15.5125f, 2.50161f)
                curveTo(16.1155f, 2.48386f, 16.7152f, 2.61395f, 17.2682f, 2.85544f)
                curveTo(18.5748f, 3.42601f, 19.4185f, 4.15644f, 20.0f, 5.5f)
                lineTo(21.5f, 3.0f)
            }
        }.build()
    }

    val Label: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Label",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f,
            autoMirror = true
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19.0f, 6.50024f)
                arcTo(1.5f, 1.5f, 0.0f, false, true, 16.0f, 6.50024f)
                arcTo(1.5f, 1.5f, 0.0f, false, true, 19.0f, 6.50024f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(2.77423f, 11.1439f)
                curveTo(1.77108f, 12.2643f, 1.7495f, 13.9546f, 2.67016f, 15.1437f)
                curveTo(4.49711f, 17.5033f, 6.49674f, 19.5029f, 8.85633f, 21.3298f)
                curveTo(10.0454f, 22.2505f, 11.7357f, 22.2289f, 12.8561f, 21.2258f)
                curveTo(15.8979f, 18.5022f, 18.6835f, 15.6559f, 21.3719f, 12.5279f)
                curveTo(21.6377f, 12.2187f, 21.8039f, 11.8397f, 21.8412f, 11.4336f)
                curveTo(22.0062f, 9.63798f, 22.3452f, 4.46467f, 20.9403f, 3.05974f)
                curveTo(19.5353f, 1.65481f, 14.362f, 1.99377f, 12.5664f, 2.15876f)
                curveTo(12.1603f, 2.19608f, 11.7813f, 2.36233f, 11.472f, 2.62811f)
                curveTo(8.34412f, 5.31646f, 5.49781f, 8.10211f, 2.77423f, 11.1439f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7.00002f, 14.0002f)
                lineTo(10.0f, 17.0002f)
            }
        }.build()
    }

    val Launch: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Launch",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f,
            autoMirror = true
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.0f, 6.65032f)
                curveTo(9.0f, 6.65032f, 15.9383f, 6.10759f, 16.9154f, 7.08463f)
                curveTo(17.8924f, 8.06167f, 17.3496f, 15.0f, 17.3496f, 15.0f)
                moveTo(16.5f, 7.5f)
                lineTo(6.5f, 17.5f)
            }
        }.build()
    }

    val Memory: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Memory",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.0f, 12.0f)
                curveTo(4.0f, 8.22876f, 4.0f, 6.34315f, 5.17157f, 5.17157f)
                curveTo(6.34315f, 4.0f, 8.22876f, 4.0f, 12.0f, 4.0f)
                curveTo(15.7712f, 4.0f, 17.6569f, 4.0f, 18.8284f, 5.17157f)
                curveTo(20.0f, 6.34315f, 20.0f, 8.22876f, 20.0f, 12.0f)
                curveTo(20.0f, 15.7712f, 20.0f, 17.6569f, 18.8284f, 18.8284f)
                curveTo(17.6569f, 20.0f, 15.7712f, 20.0f, 12.0f, 20.0f)
                curveTo(8.22876f, 20.0f, 6.34315f, 20.0f, 5.17157f, 18.8284f)
                curveTo(4.0f, 17.6569f, 4.0f, 15.7712f, 4.0f, 12.0f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.5f, 2.0f)
                verticalLineTo(4.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.5f, 2.0f)
                verticalLineTo(4.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.5f, 20.0f)
                verticalLineTo(22.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.5f, 20.0f)
                verticalLineTo(22.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(13.0f, 9.0f)
                lineTo(9.0f, 13.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15.0f, 13.0f)
                lineTo(13.0f, 15.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(22.0f, 14.5f)
                lineTo(20.0f, 14.5f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.0f, 9.5f)
                lineTo(2.0f, 9.5f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.0f, 14.5f)
                lineTo(2.0f, 14.5f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(22.0f, 9.5f)
                lineTo(20.0f, 9.5f)
            }
        }.build()
    }

    val Minimize: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Minimize",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20.0f, 12.0f)
                lineTo(4.0f, 12.0f)
            }
        }.build()
    }

    val MusicNote: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "MusicNote",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12.5f, 3.0f)
                lineTo(12.5f, 17.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12.5f, 17.0f)
                curveTo(12.5f, 19.2091f, 10.7091f, 21.0f, 8.5f, 21.0f)
                curveTo(6.29086f, 21.0f, 4.5f, 19.2091f, 4.5f, 17.0f)
                curveTo(4.5f, 14.7909f, 6.29086f, 13.0f, 8.5f, 13.0f)
                curveTo(10.7091f, 13.0f, 12.5f, 14.7909f, 12.5f, 17.0f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12.5f, 3.0f)
                curveTo(16.366f, 3.0f, 19.5f, 6.13401f, 19.5f, 10.0f)
                curveTo(18.0f, 8.5f, 14.0556f, 6.26667f, 12.5f, 8.44444f)
            }
        }.build()
    }

    val NewReleases: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "NewReleases",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11.5143f, 2.09327f)
                curveTo(11.8265f, 1.96891f, 12.1735f, 1.96891f, 12.4857f, 2.09327f)
                curveTo(13.4921f, 2.49406f, 13.6887f, 4.03744f, 14.8762f, 4.12336f)
                curveTo(15.7124f, 4.18386f, 16.533f, 3.48677f, 17.3721f, 3.69574f)
                curveTo(17.7105f, 3.78003f, 18.0028f, 3.99579f, 18.186f, 4.29657f)
                curveTo(18.7472f, 5.21824f, 18.0229f, 6.57292f, 18.9383f, 7.33768f)
                curveTo(19.5743f, 7.86877f, 20.6251f, 7.80004f, 21.178f, 8.4511f)
                curveTo(21.4108f, 8.72534f, 21.5252f, 9.08303f, 21.4953f, 9.4437f)
                curveTo(21.4068f, 10.5166f, 20.0389f, 11.1876f, 20.3395f, 12.3439f)
                curveTo(20.5475f, 13.1443f, 21.4253f, 13.707f, 21.4953f, 14.5563f)
                curveTo(21.5252f, 14.917f, 21.4108f, 15.2747f, 21.178f, 15.5489f)
                curveTo(20.4832f, 16.3669f, 18.9808f, 16.0975f, 18.5476f, 17.2062f)
                curveTo(18.2434f, 17.9844f, 18.634f, 18.9677f, 18.186f, 19.7034f)
                curveTo(18.0028f, 20.0042f, 17.7105f, 20.22f, 17.3721f, 20.3043f)
                curveTo(16.3302f, 20.5637f, 15.2727f, 19.4445f, 14.2701f, 20.0758f)
                curveTo(13.5543f, 20.5264f, 13.2978f, 21.5835f, 12.4857f, 21.9067f)
                curveTo(12.1735f, 22.0311f, 11.8265f, 22.0311f, 11.5143f, 21.9067f)
                curveTo(10.7022f, 21.5835f, 10.4457f, 20.5264f, 9.72989f, 20.0758f)
                curveTo(8.73971f, 19.4524f, 7.65213f, 20.5593f, 6.62791f, 20.3043f)
                curveTo(6.28947f, 20.22f, 5.9972f, 20.0042f, 5.81405f, 19.7034f)
                curveTo(5.25286f, 18.7818f, 5.97704f, 17.427f, 5.0617f, 16.6623f)
                curveTo(4.42582f, 16.1312f, 3.37494f, 16.2f, 2.82204f, 15.5489f)
                curveTo(2.58921f, 15.2747f, 2.47484f, 14.917f, 2.50465f, 14.5563f)
                curveTo(2.57485f, 13.707f, 3.4524f, 13.1443f, 3.6605f, 12.3439f)
                curveTo(3.95808f, 11.1997f, 2.59204f, 10.5009f, 2.50465f, 9.4437f)
                curveTo(2.47484f, 9.08303f, 2.58921f, 8.72534f, 2.82204f, 8.4511f)
                curveTo(3.51676f, 7.63284f, 5.01899f, 7.90253f, 5.45238f, 6.79383f)
                curveTo(5.75662f, 6.0156f, 5.36608f, 5.03227f, 5.81405f, 4.29657f)
                curveTo(5.9972f, 3.99579f, 6.28947f, 3.78003f, 6.62791f, 3.69574f)
                curveTo(7.46705f, 3.48677f, 8.28757f, 4.18387f, 9.12378f, 4.12336f)
                curveTo(10.3113f, 4.03746f, 10.5079f, 2.49406f, 11.5143f, 2.09327f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.0f, 13.3333f)
                curveTo(9.0f, 13.3333f, 9.875f, 13.3333f, 10.75f, 15.0f)
                curveTo(10.75f, 15.0f, 13.5294f, 10.8333f, 16.0f, 10.0f)
            }
        }.build()
    }

    val Pause: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Pause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(4.0f, 7.0f)
                curveTo(4.0f, 5.58579f, 4.0f, 4.87868f, 4.43934f, 4.43934f)
                curveTo(4.87868f, 4.0f, 5.58579f, 4.0f, 7.0f, 4.0f)
                curveTo(8.41421f, 4.0f, 9.12132f, 4.0f, 9.56066f, 4.43934f)
                curveTo(10.0f, 4.87868f, 10.0f, 5.58579f, 10.0f, 7.0f)
                verticalLineTo(17.0f)
                curveTo(10.0f, 18.4142f, 10.0f, 19.1213f, 9.56066f, 19.5607f)
                curveTo(9.12132f, 20.0f, 8.41421f, 20.0f, 7.0f, 20.0f)
                curveTo(5.58579f, 20.0f, 4.87868f, 20.0f, 4.43934f, 19.5607f)
                curveTo(4.0f, 19.1213f, 4.0f, 18.4142f, 4.0f, 17.0f)
                verticalLineTo(7.0f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(14.0f, 7.0f)
                curveTo(14.0f, 5.58579f, 14.0f, 4.87868f, 14.4393f, 4.43934f)
                curveTo(14.8787f, 4.0f, 15.5858f, 4.0f, 17.0f, 4.0f)
                curveTo(18.4142f, 4.0f, 19.1213f, 4.0f, 19.5607f, 4.43934f)
                curveTo(20.0f, 4.87868f, 20.0f, 5.58579f, 20.0f, 7.0f)
                verticalLineTo(17.0f)
                curveTo(20.0f, 18.4142f, 20.0f, 19.1213f, 19.5607f, 19.5607f)
                curveTo(19.1213f, 20.0f, 18.4142f, 20.0f, 17.0f, 20.0f)
                curveTo(15.5858f, 20.0f, 14.8787f, 20.0f, 14.4393f, 19.5607f)
                curveTo(14.0f, 19.1213f, 14.0f, 18.4142f, 14.0f, 17.0f)
                verticalLineTo(7.0f)
                close()
            }
        }.build()
    }

    val Play: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Play",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18.8906f, 12.846f)
                curveTo(18.5371f, 14.189f, 16.8667f, 15.138f, 13.5257f, 17.0361f)
                curveTo(10.296f, 18.8709f, 8.6812f, 19.7884f, 7.37983f, 19.4196f)
                curveTo(6.8418f, 19.2671f, 6.35159f, 18.9776f, 5.95624f, 18.5787f)
                curveTo(5.0f, 17.6139f, 5.0f, 15.7426f, 5.0f, 12.0f)
                curveTo(5.0f, 8.2574f, 5.0f, 6.3861f, 5.95624f, 5.42132f)
                curveTo(6.35159f, 5.02245f, 6.8418f, 4.73288f, 7.37983f, 4.58042f)
                curveTo(8.6812f, 4.21165f, 10.296f, 5.12907f, 13.5257f, 6.96393f)
                curveTo(16.8667f, 8.86197f, 18.5371f, 9.811f, 18.8906f, 11.154f)
                curveTo(19.0365f, 11.7084f, 19.0365f, 12.2916f, 18.8906f, 12.846f)
                close()
            }
        }.build()
    }

    val PowerSettingsNew: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "PowerSettingsNew",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(12.0f, 2.5f)
                verticalLineTo(11.5f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17.83f, 5.17f)
                arcTo(9.0f, 9.0f, 0.0f, true, true, 6.17f, 5.17f)
            }
        }.build()
    }

    val PushPin: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "PushPin",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12.0f, 16.0f)
                verticalLineTo(21.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8.0f, 5.2918f)
                curveTo(8.0f, 5.02079f, 8.0f, 4.88529f, 8.01312f, 4.77132f)
                curveTo(8.1194f, 3.84789f, 8.84789f, 3.1194f, 9.77133f, 3.01312f)
                curveTo(9.88529f, 3.0f, 10.0208f, 3.0f, 10.2918f, 3.0f)
                horizontalLineTo(13.7082f)
                curveTo(13.9792f, 3.0f, 14.1147f, 3.0f, 14.2287f, 3.01312f)
                curveTo(15.1521f, 3.1194f, 15.8806f, 3.84789f, 15.9869f, 4.77132f)
                curveTo(16.0f, 4.88529f, 16.0f, 5.02079f, 16.0f, 5.2918f)
                curveTo(16.0f, 5.37885f, 16.0f, 5.42237f, 15.9967f, 5.46264f)
                curveTo(15.9708f, 5.78281f, 15.7927f, 6.07104f, 15.5179f, 6.2374f)
                curveTo(15.4834f, 6.25832f, 15.4444f, 6.27779f, 15.3666f, 6.31672f)
                lineTo(15.1055f, 6.44726f)
                curveTo(14.7021f, 6.64897f, 14.5003f, 6.74983f, 14.3681f, 6.90564f)
                curveTo(14.26f, 7.03286f, 14.1856f, 7.18509f, 14.1515f, 7.34846f)
                curveTo(14.1097f, 7.54854f, 14.1539f, 7.76968f, 14.2424f, 8.21197f)
                lineTo(15.0f, 12.0f)
                horizontalLineTo(15.3333f)
                curveTo(15.9533f, 12.0f, 16.2633f, 12.0f, 16.5176f, 12.0681f)
                curveTo(17.2078f, 12.2531f, 17.7469f, 12.7922f, 17.9319f, 13.4824f)
                curveTo(18.0f, 13.7367f, 18.0f, 14.0467f, 18.0f, 14.6667f)
                curveTo(18.0f, 14.9767f, 18.0f, 15.1317f, 17.9659f, 15.2588f)
                curveTo(17.8735f, 15.6039f, 17.6039f, 15.8735f, 17.2588f, 15.9659f)
                curveTo(17.1317f, 16.0f, 16.9767f, 16.0f, 16.6667f, 16.0f)
                horizontalLineTo(7.33333f)
                curveTo(7.02334f, 16.0f, 6.86835f, 16.0f, 6.74118f, 15.9659f)
                curveTo(6.39609f, 15.8735f, 6.12654f, 15.6039f, 6.03407f, 15.2588f)
                curveTo(6.0f, 15.1317f, 6.0f, 14.9767f, 6.0f, 14.6667f)
                curveTo(6.0f, 14.0467f, 6.0f, 13.7367f, 6.06815f, 13.4824f)
                curveTo(6.25308f, 12.7922f, 6.79218f, 12.2531f, 7.48236f, 12.0681f)
                curveTo(7.73669f, 12.0f, 8.04669f, 12.0f, 8.66667f, 12.0f)
                horizontalLineTo(9.0f)
                lineTo(9.75761f, 8.21197f)
                curveTo(9.84606f, 7.76968f, 9.89029f, 7.54854f, 9.84852f, 7.34846f)
                curveTo(9.81441f, 7.18509f, 9.73995f, 7.03286f, 9.63194f, 6.90564f)
                curveTo(9.49965f, 6.74983f, 9.29794f, 6.64897f, 8.89452f, 6.44726f)
                lineTo(8.63344f, 6.31672f)
                curveTo(8.55558f, 6.27779f, 8.51665f, 6.25832f, 8.48208f, 6.2374f)
                curveTo(8.20731f, 6.07104f, 8.02917f, 5.78281f, 8.00326f, 5.46264f)
                curveTo(8.0f, 5.42237f, 8.0f, 5.37885f, 8.0f, 5.2918f)
                close()
            }
        }.build()
    }

    val Refresh: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Refresh",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20.0092f, 2.0f)
                verticalLineTo(5.13219f)
                curveTo(20.0092f, 5.42605f, 19.6418f, 5.55908f, 19.4537f, 5.33333f)
                curveTo(17.6226f, 3.2875f, 14.9617f, 2.0f, 12.0f, 2.0f)
                curveTo(6.47715f, 2.0f, 2.0f, 6.47715f, 2.0f, 12.0f)
                curveTo(2.0f, 17.5228f, 6.47715f, 22.0f, 12.0f, 22.0f)
                curveTo(17.5228f, 22.0f, 22.0f, 17.5228f, 22.0f, 12.0f)
            }
        }.build()
    }

    val Schedule: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Schedule",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(22.0f, 12.0f)
                arcTo(10.0f, 10.0f, 0.0f, false, true, 2.0f, 12.0f)
                arcTo(10.0f, 10.0f, 0.0f, false, true, 22.0f, 12.0f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12.0f, 8.0f)
                verticalLineTo(12.0f)
                lineTo(14.0f, 14.0f)
            }
        }.build()
    }

    val Search: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Search",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17.0f, 17.0f)
                lineTo(21.0f, 21.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19.0f, 11.0f)
                curveTo(19.0f, 6.58172f, 15.4183f, 3.0f, 11.0f, 3.0f)
                curveTo(6.58172f, 3.0f, 3.0f, 6.58172f, 3.0f, 11.0f)
                curveTo(3.0f, 15.4183f, 6.58172f, 19.0f, 11.0f, 19.0f)
                curveTo(15.4183f, 19.0f, 19.0f, 15.4183f, 19.0f, 11.0f)
                close()
            }
        }.build()
    }

    val Sensors: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Sensors",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(16.5962f, 16.5962f)
                curveTo(14.0578f, 19.1346f, 9.94221f, 19.1346f, 7.40381f, 16.5962f)
                curveTo(4.8654f, 14.0578f, 4.8654f, 9.94221f, 7.40381f, 7.40381f)
                curveTo(8.92815f, 5.87946f, 11.0212f, 5.27051f, 13.0f, 5.57693f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(12.0f, 12.0f)
                lineTo(16.9497f, 7.05025f)
                curveTo(17.9829f, 6.01707f, 18.4995f, 5.50048f, 18.3867f, 4.75173f)
                curveTo(18.2739f, 4.00298f, 17.7382f, 3.7198f, 16.6667f, 3.15343f)
                curveTo(15.2736f, 2.41699f, 13.6855f, 2.0f, 12.0f, 2.0f)
                curveTo(6.47715f, 2.0f, 2.0f, 6.47715f, 2.0f, 12.0f)
                curveTo(2.0f, 17.5228f, 6.47715f, 22.0f, 12.0f, 22.0f)
                curveTo(17.5228f, 22.0f, 22.0f, 17.5228f, 22.0f, 12.0f)
                curveTo(22.0f, 10.5778f, 21.7031f, 9.22492f, 21.1679f, 8.0f)
            }
        }.build()
    }

    val SkipNext: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "SkipNext",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15.9351f, 12.6258f)
                curveTo(15.6807f, 13.8374f, 14.327f, 14.7077f, 11.6198f, 16.4481f)
                curveTo(8.67528f, 18.3411f, 7.20303f, 19.2876f, 6.01052f, 18.9229f)
                curveTo(5.60662f, 18.7994f, 5.23463f, 18.5823f, 4.92227f, 18.2876f)
                curveTo(4.0f, 17.4178f, 4.0f, 15.6118f, 4.0f, 12.0f)
                curveTo(4.0f, 8.38816f, 4.0f, 6.58224f, 4.92227f, 5.71235f)
                curveTo(5.23463f, 5.41773f, 5.60662f, 5.20057f, 6.01052f, 5.07707f)
                curveTo(7.20304f, 4.71243f, 8.67528f, 5.6589f, 11.6198f, 7.55186f)
                curveTo(14.327f, 9.29233f, 15.6807f, 10.1626f, 15.9351f, 11.3742f)
                curveTo(16.0216f, 11.7865f, 16.0216f, 12.2135f, 15.9351f, 12.6258f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(20.0f, 5.0f)
                verticalLineTo(19.0f)
            }
        }.build()
    }

    val SkipPrevious: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "SkipPrevious",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8.06492f, 12.6258f)
                curveTo(8.31931f, 13.8374f, 9.67295f, 14.7077f, 12.3802f, 16.4481f)
                curveTo(15.3247f, 18.3411f, 16.797f, 19.2876f, 17.9895f, 18.9229f)
                curveTo(18.3934f, 18.7994f, 18.7654f, 18.5823f, 19.0777f, 18.2876f)
                curveTo(20.0f, 17.4178f, 20.0f, 15.6118f, 20.0f, 12.0f)
                curveTo(20.0f, 8.38816f, 20.0f, 6.58224f, 19.0777f, 5.71235f)
                curveTo(18.7654f, 5.41773f, 18.3934f, 5.20057f, 17.9895f, 5.07707f)
                curveTo(16.797f, 4.71243f, 15.3247f, 5.6589f, 12.3802f, 7.55186f)
                curveTo(9.67295f, 9.29233f, 8.31931f, 10.1626f, 8.06492f, 11.3742f)
                curveTo(7.97836f, 11.7865f, 7.97836f, 12.2135f, 8.06492f, 12.6258f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(4.0f, 4.0f)
                lineTo(4.0f, 20.0f)
            }
        }.build()
    }

    val SportsEsports: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "SportsEsports",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(2.00825f, 15.8092f)
                curveTo(2.23114f, 12.3161f, 2.88737f, 9.7599f, 3.44345f, 8.27511f)
                curveTo(3.72419f, 7.5255f, 4.32818f, 6.96728f, 5.10145f, 6.78021f)
                curveTo(9.40147f, 5.73993f, 14.5986f, 5.73993f, 18.8986f, 6.78021f)
                curveTo(19.6719f, 6.96728f, 20.2759f, 7.5255f, 20.5566f, 8.27511f)
                curveTo(21.1127f, 9.7599f, 21.7689f, 12.3161f, 21.9918f, 15.8092f)
                curveTo(22.1251f, 17.8989f, 20.6148f, 19.0503f, 18.9429f, 19.8925f)
                curveTo(17.878f, 20.4289f, 17.0591f, 18.8457f, 16.5155f, 17.6203f)
                curveTo(16.2185f, 16.9508f, 15.5667f, 16.5356f, 14.8281f, 16.5356f)
                horizontalLineTo(9.17196f)
                curveTo(8.43331f, 16.5356f, 7.78158f, 16.9508f, 7.48456f, 17.6203f)
                curveTo(6.94089f, 18.8457f, 6.122f, 20.4289f, 5.05711f, 19.8925f)
                curveTo(3.40215f, 19.0588f, 1.87384f, 17.9157f, 2.00825f, 15.8092f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.0f, 4.5f)
                lineTo(6.96285f, 4.0f)
                moveTo(19.0f, 4.5f)
                lineTo(17.0f, 4.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(9.0f, 13.0f)
                lineTo(7.5f, 11.5f)
                moveTo(7.5f, 11.5f)
                lineTo(6.0f, 10.0f)
                moveTo(7.5f, 11.5f)
                lineTo(6.0f, 13.0f)
                moveTo(7.5f, 11.5f)
                lineTo(9.0f, 10.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15.9881f, 10.0f)
                horizontalLineTo(15.9971f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17.9881f, 13.0f)
                horizontalLineTo(17.9971f)
            }
        }.build()
    }

    val Straighten: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Straighten",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(17.5f, 10.5f)
                lineTo(19.5f, 12.5f)
                moveTo(14.0f, 14.0f)
                lineTo(16.0f, 16.0f)
                moveTo(10.5f, 17.5f)
                lineTo(12.5f, 19.5f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(10.5355f, 4.67767f)
                curveTo(11.9002f, 3.31296f, 12.5826f, 2.6306f, 13.3438f, 2.3153f)
                curveTo(14.3587f, 1.8949f, 15.4991f, 1.8949f, 16.5141f, 2.3153f)
                curveTo(17.2753f, 2.6306f, 17.9576f, 3.31296f, 19.3223f, 4.67767f)
                curveTo(20.687f, 6.04238f, 21.3694f, 6.72474f, 21.6847f, 7.48594f)
                curveTo(22.1051f, 8.50088f, 22.1051f, 9.64126f, 21.6847f, 10.6562f)
                curveTo(21.3694f, 11.4174f, 20.687f, 12.0998f, 19.3223f, 13.4645f)
                lineTo(13.4645f, 19.3223f)
                curveTo(12.0998f, 20.687f, 11.4174f, 21.3694f, 10.6562f, 21.6847f)
                curveTo(9.64126f, 22.1051f, 8.50088f, 22.1051f, 7.48594f, 21.6847f)
                curveTo(6.72474f, 21.3694f, 6.04238f, 20.687f, 4.67767f, 19.3223f)
                curveTo(3.31296f, 17.9576f, 2.6306f, 17.2753f, 2.3153f, 16.5141f)
                curveTo(1.8949f, 15.4991f, 1.8949f, 14.3587f, 2.3153f, 13.3438f)
                curveTo(2.6306f, 12.5826f, 3.31296f, 11.9002f, 4.67767f, 10.5355f)
                lineTo(10.5355f, 4.67767f)
                close()
            }
        }.build()
    }

    val Timeline: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Timeline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(18.001f, 20.0f)
                curveTo(16.3295f, 21.2558f, 14.2516f, 22.0f, 12.0f, 22.0f)
                curveTo(6.47715f, 22.0f, 2.0f, 17.5228f, 2.0f, 12.0f)
                curveTo(2.0f, 6.47715f, 6.47715f, 2.0f, 12.0f, 2.0f)
                curveTo(17.5228f, 2.0f, 22.0f, 6.47715f, 22.0f, 12.0f)
                curveTo(22.0f, 12.8634f, 21.8906f, 13.7011f, 21.6849f, 14.5003f)
                curveTo(21.4617f, 15.3673f, 20.5145f, 15.77f, 19.6699f, 15.4728f)
                curveTo(18.9519f, 15.2201f, 18.6221f, 14.3997f, 18.802f, 13.66f)
                curveTo(18.9314f, 13.1279f, 19.0f, 12.572f, 19.0f, 12.0f)
                curveTo(19.0f, 8.13401f, 15.866f, 5.0f, 12.0f, 5.0f)
                curveTo(8.13401f, 5.0f, 5.0f, 8.13401f, 5.0f, 12.0f)
                curveTo(5.0f, 15.866f, 8.13401f, 19.0f, 12.0f, 19.0f)
                curveTo(13.3197f, 19.0f, 14.554f, 18.6348f, 15.6076f, 18.0f)
            }
        }.build()
    }

    val ToggleOn: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "ToggleOn",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(19.0f, 12.0f)
                curveTo(19.0f, 13.6569f, 17.6569f, 15.0f, 16.0f, 15.0f)
                curveTo(14.3431f, 15.0f, 13.0f, 13.6569f, 13.0f, 12.0f)
                curveTo(13.0f, 10.3431f, 14.3431f, 9.0f, 16.0f, 9.0f)
                curveTo(17.6569f, 9.0f, 19.0f, 10.3431f, 19.0f, 12.0f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(16.0f, 6.0f)
                horizontalLineTo(8.0f)
                curveTo(4.68629f, 6.0f, 2.0f, 8.68629f, 2.0f, 12.0f)
                curveTo(2.0f, 15.3137f, 4.68629f, 18.0f, 8.0f, 18.0f)
                horizontalLineTo(16.0f)
                curveTo(19.3137f, 18.0f, 22.0f, 15.3137f, 22.0f, 12.0f)
                curveTo(22.0f, 8.68629f, 19.3137f, 6.0f, 16.0f, 6.0f)
                close()
            }
        }.build()
    }

    val Tune: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Tune",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(3.99963f, 5.00055f)
                lineTo(9.99963f, 5.00031f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(12.9996f, 5.00031f)
                lineTo(19.9996f, 5.00031f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(15.9996f, 9.00031f)
                lineTo(15.9996f, 15.0003f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(9.99963f, 2.00031f)
                lineTo(9.99963f, 8.00031f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(11.9996f, 16.0003f)
                lineTo(11.9996f, 22.0003f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(15.9996f, 12.0001f)
                lineTo(19.9996f, 12.0003f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(3.99963f, 12.0005f)
                lineTo(12.9996f, 12.0003f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(11.9996f, 19.0003f)
                lineTo(19.9996f, 19.0003f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(3.99963f, 19.0005f)
                lineTo(8.99963f, 19.0003f)
            }
        }.build()
    }

    val Visibility: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Visibility",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(21.544f, 11.045f)
                curveTo(21.848f, 11.4713f, 22.0f, 11.6845f, 22.0f, 12.0f)
                curveTo(22.0f, 12.3155f, 21.848f, 12.5287f, 21.544f, 12.955f)
                curveTo(20.1779f, 14.8706f, 16.6892f, 19.0f, 12.0f, 19.0f)
                curveTo(7.31078f, 19.0f, 3.8221f, 14.8706f, 2.45604f, 12.955f)
                curveTo(2.15201f, 12.5287f, 2.0f, 12.3155f, 2.0f, 12.0f)
                curveTo(2.0f, 11.6845f, 2.15201f, 11.4713f, 2.45604f, 11.045f)
                curveTo(3.8221f, 9.12944f, 7.31078f, 5.0f, 12.0f, 5.0f)
                curveTo(16.6892f, 5.0f, 20.1779f, 9.12944f, 21.544f, 11.045f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(15.0f, 12.0f)
                curveTo(15.0f, 10.3431f, 13.6569f, 9.0f, 12.0f, 9.0f)
                curveTo(10.3431f, 9.0f, 9.0f, 10.3431f, 9.0f, 12.0f)
                curveTo(9.0f, 13.6569f, 10.3431f, 15.0f, 12.0f, 15.0f)
                curveTo(13.6569f, 15.0f, 15.0f, 13.6569f, 15.0f, 12.0f)
                close()
            }
        }.build()
    }

    val VisibilityOff: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "VisibilityOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19.439f, 15.439f)
                curveTo(20.3636f, 14.5212f, 21.0775f, 13.6091f, 21.544f, 12.955f)
                curveTo(21.848f, 12.5287f, 22.0f, 12.3155f, 22.0f, 12.0f)
                curveTo(22.0f, 11.6845f, 21.848f, 11.4713f, 21.544f, 11.045f)
                curveTo(20.1779f, 9.12944f, 16.6892f, 5.0f, 12.0f, 5.0f)
                curveTo(11.0922f, 5.0f, 10.2294f, 5.15476f, 9.41827f, 5.41827f)
                moveTo(6.74742f, 6.74742f)
                curveTo(4.73118f, 8.1072f, 3.24215f, 9.94266f, 2.45604f, 11.045f)
                curveTo(2.15201f, 11.4713f, 2.0f, 11.6845f, 2.0f, 12.0f)
                curveTo(2.0f, 12.3155f, 2.15201f, 12.5287f, 2.45604f, 12.955f)
                curveTo(3.8221f, 14.8706f, 7.31078f, 19.0f, 12.0f, 19.0f)
                curveTo(13.9908f, 19.0f, 15.7651f, 18.2557f, 17.2526f, 17.2526f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(9.85786f, 10.0f)
                curveTo(9.32783f, 10.53f, 9.0f, 11.2623f, 9.0f, 12.0711f)
                curveTo(9.0f, 13.6887f, 10.3113f, 15.0f, 11.9289f, 15.0f)
                curveTo(12.7377f, 15.0f, 13.47f, 14.6722f, 14.0f, 14.1421f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.0f, 3.0f)
                lineTo(21.0f, 21.0f)
            }
        }.build()
    }

    val WbSunny: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "WbSunny",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                moveTo(17.0f, 12.0f)
                curveTo(17.0f, 14.7614f, 14.7614f, 17.0f, 12.0f, 17.0f)
                curveTo(9.23858f, 17.0f, 7.0f, 14.7614f, 7.0f, 12.0f)
                curveTo(7.0f, 9.23858f, 9.23858f, 7.0f, 12.0f, 7.0f)
                curveTo(14.7614f, 7.0f, 17.0f, 9.23858f, 17.0f, 12.0f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(12.0f, 2.0f)
                verticalLineTo(3.5f)
                moveTo(12.0f, 20.5f)
                verticalLineTo(22.0f)
                moveTo(19.0708f, 19.0713f)
                lineTo(18.0101f, 18.0106f)
                moveTo(5.98926f, 5.98926f)
                lineTo(4.9286f, 4.9286f)
                moveTo(22.0f, 12.0f)
                horizontalLineTo(20.5f)
                moveTo(3.5f, 12.0f)
                horizontalLineTo(2.0f)
                moveTo(19.0713f, 4.92871f)
                lineTo(18.0106f, 5.98937f)
                moveTo(5.98975f, 18.0107f)
                lineTo(4.92909f, 19.0714f)
            }
        }.build()
    }

    val ZoomIn: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "ZoomIn",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17.0f, 17.0f)
                lineTo(21.0f, 21.0f)
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19.0f, 11.0f)
                curveTo(19.0f, 6.58172f, 15.4183f, 3.0f, 11.0f, 3.0f)
                curveTo(6.58172f, 3.0f, 3.0f, 6.58172f, 3.0f, 11.0f)
                curveTo(3.0f, 15.4183f, 6.58172f, 19.0f, 11.0f, 19.0f)
                curveTo(15.4183f, 19.0f, 19.0f, 15.4183f, 19.0f, 11.0f)
                close()
            }
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7.5f, 11.0f)
                lineTo(14.5f, 11.0f)
                moveTo(11.0f, 7.5f)
                verticalLineTo(14.5f)
            }
        }.build()
    }

}
