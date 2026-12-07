@file:Suppress("LargeClass", "MaxLineLength")

package com.starkdroid.quicknotch.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The extended-only Material glyphs this app uses, vendored as data so the
 * 36 MB material-icons-extended artifact is not packaged for ~30 icons.
 * Path data matches the upstream filled/automirrored icons exactly.
 */
internal object AppIcons {
    val Apps: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "Apps",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4.0f, 8.0f)
                horizontalLineToRelative(4.0f)
                lineTo(8.0f, 4.0f)
                lineTo(4.0f, 4.0f)
                verticalLineToRelative(4.0f)
                close()
                moveTo(10.0f, 20.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(-4.0f)
                horizontalLineToRelative(-4.0f)
                verticalLineToRelative(4.0f)
                close()
                moveTo(4.0f, 20.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(-4.0f)
                lineTo(4.0f, 16.0f)
                verticalLineToRelative(4.0f)
                close()
                moveTo(4.0f, 14.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(-4.0f)
                lineTo(4.0f, 10.0f)
                verticalLineToRelative(4.0f)
                close()
                moveTo(10.0f, 14.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(-4.0f)
                horizontalLineToRelative(-4.0f)
                verticalLineToRelative(4.0f)
                close()
                moveTo(16.0f, 4.0f)
                verticalLineToRelative(4.0f)
                horizontalLineToRelative(4.0f)
                lineTo(20.0f, 4.0f)
                horizontalLineToRelative(-4.0f)
                close()
                moveTo(10.0f, 8.0f)
                horizontalLineToRelative(4.0f)
                lineTo(14.0f, 4.0f)
                horizontalLineToRelative(-4.0f)
                verticalLineToRelative(4.0f)
                close()
                moveTo(16.0f, 14.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(-4.0f)
                horizontalLineToRelative(-4.0f)
                verticalLineToRelative(4.0f)
                close()
                moveTo(16.0f, 20.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(-4.0f)
                horizontalLineToRelative(-4.0f)
                verticalLineToRelative(4.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(4.0f, 9.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(11.0f)
                horizontalLineToRelative(-4.0f)
                close()
                moveTo(16.0f, 13.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(7.0f)
                horizontalLineToRelative(-4.0f)
                close()
                moveTo(10.0f, 4.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(16.0f)
                horizontalLineToRelative(-4.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.0f, 4.0f)
                horizontalLineToRelative(-1.0f)
                verticalLineTo(2.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(2.0f)
                horizontalLineTo(8.0f)
                verticalLineTo(2.0f)
                horizontalLineTo(6.0f)
                verticalLineToRelative(2.0f)
                horizontalLineTo(5.0f)
                curveTo(1.0f, 3.89f, 1.0f, 4.0f, 2.0f, 3.01f)
                lineTo(3.0f, 20.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, 0.89f)
                horizontalLineToRelative(14.0f)
                curveToRelative(1.0f, 1.1f, 1.0f, 0.0f, 2.0f, 2.0f)
                verticalLineTo(6.0f)
                curveTo(1.0f, 21.0f, 1.0f, 4.9f, 2.0f, 20.1f)
                close()
                moveTo(19.0f, 20.0f)
                horizontalLineTo(5.0f)
                verticalLineTo(10.0f)
                horizontalLineToRelative(14.0f)
                verticalLineTo(20.0f)
                close()
                moveTo(9.0f, 14.0f)
                horizontalLineTo(7.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(14.0f)
                close()
                moveTo(13.0f, 14.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(14.0f)
                close()
                moveTo(17.0f, 14.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(14.0f)
                close()
                moveTo(9.0f, 18.0f)
                horizontalLineTo(7.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(18.0f)
                close()
                moveTo(13.0f, 18.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(18.0f)
                close()
                moveTo(17.0f, 18.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(18.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(18.5f, 3.0f)
                horizontalLineTo(6.0f)
                curveTo(1.0f, 4.9f, 1.0f, 3.0f, 2.0f, 4.0f)
                verticalLineToRelative(5.71f)
                curveToRelative(1.0f, 0.0f, 1.0f, 3.83f, 2.0f, 2.95f)
                curveToRelative(1.0f, 3.96f, 1.0f, 0.12f, 2.0f, 7.22f)
                verticalLineToRelative(-1.0f)
                horizontalLineToRelative(0.5f)
                curveToRelative(1.0f, 1.93f, 1.0f, 0.0f, 2.0f, 3.5f)
                reflectiveCurveTo(1.0f, 20.43f, 1.0f, 3.0f)
                close()
                moveTo(16.0f, 5.0f)
                verticalLineToRelative(3.0f)
                horizontalLineTo(6.0f)
                verticalLineTo(5.0f)
                horizontalLineTo(16.0f)
                close()
                moveTo(18.5f, 8.0f)
                horizontalLineTo(18.0f)
                verticalLineTo(5.0f)
                horizontalLineToRelative(0.5f)
                curveTo(1.0f, 19.33f, 1.0f, 5.0f, 2.0f, 20.0f)
                reflectiveCurveTo(1.0f, 19.33f, 1.0f, 8.0f)
                close()
                moveTo(4.0f, 19.0f)
                horizontalLineToRelative(16.0f)
                verticalLineToRelative(2.0f)
                horizontalLineTo(4.0f)
                verticalLineTo(19.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(20.0f, 9.0f)
                horizontalLineTo(4.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(16.0f)
                verticalLineTo(9.0f)
                close()
                moveTo(4.0f, 15.0f)
                horizontalLineToRelative(16.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineTo(4.0f)
                verticalLineTo(15.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(16.59f, 8.59f)
                lineTo(12.0f, 13.17f)
                lineTo(7.41f, 8.59f)
                lineTo(6.0f, 10.0f)
                lineToRelative(6.0f, 6.0f)
                lineToRelative(6.0f, -6.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(20.0f, 6.0f)
                horizontalLineToRelative(-8.0f)
                lineToRelative(-2.0f, -2.0f)
                lineTo(4.0f, 4.0f)
                curveToRelative(1.0f, -1.1f, 1.0f, 0.0f, 2.0f, -1.99f)
                lineTo(2.0f, 18.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, 0.9f)
                horizontalLineToRelative(16.0f)
                curveToRelative(1.0f, 1.1f, 1.0f, 0.0f, 2.0f, 2.0f)
                lineTo(22.0f, 8.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -1.1f, 2.0f, -0.9f)
                close()
                moveTo(20.0f, 18.0f)
                lineTo(4.0f, 18.0f)
                lineTo(4.0f, 8.0f)
                horizontalLineToRelative(16.0f)
                verticalLineToRelative(10.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.0f, 9.0f)
                lineTo(9.0f, 9.0f)
                verticalLineToRelative(6.0f)
                horizontalLineToRelative(6.0f)
                lineTo(15.0f, 9.0f)
                close()
                moveTo(13.0f, 13.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(2.0f)
                close()
                moveTo(21.0f, 11.0f)
                lineTo(21.0f, 9.0f)
                horizontalLineToRelative(-2.0f)
                lineTo(19.0f, 7.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -1.1f, 2.0f, -0.9f)
                horizontalLineToRelative(-2.0f)
                lineTo(15.0f, 3.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(-2.0f)
                lineTo(11.0f, 3.0f)
                lineTo(9.0f, 3.0f)
                verticalLineToRelative(2.0f)
                lineTo(7.0f, 5.0f)
                curveToRelative(1.0f, -1.1f, 1.0f, 0.0f, 2.0f, -2.0f)
                verticalLineToRelative(2.0f)
                lineTo(3.0f, 9.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(2.0f)
                lineTo(3.0f, 13.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(2.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, 0.9f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                curveToRelative(1.0f, 1.1f, 1.0f, 0.0f, 2.0f, 2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                close()
                moveTo(17.0f, 17.0f)
                lineTo(7.0f, 17.0f)
                lineTo(7.0f, 7.0f)
                horizontalLineToRelative(10.0f)
                verticalLineToRelative(10.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.0f, 19.0f)
                horizontalLineToRelative(12.0f)
                verticalLineToRelative(2.0f)
                horizontalLineTo(6.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.0f, 3.0f)
                verticalLineToRelative(10.55f)
                curveToRelative(1.0f, -0.59f, 1.0f, -0.34f, 2.0f, -1.27f)
                curveToRelative(1.0f, -2.21f, 1.0f, 0.0f, 2.0f, -4.0f)
                reflectiveCurveToRelative(1.0f, 1.79f, 1.0f, 4.0f)
                reflectiveCurveToRelative(1.0f, 4.0f, 1.0f, -1.79f)
                verticalLineTo(7.0f)
                horizontalLineToRelative(4.0f)
                verticalLineTo(3.0f)
                horizontalLineToRelative(-6.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(23.0f, 12.0f)
                lineToRelative(-2.44f, -2.78f)
                lineToRelative(0.34f, -3.68f)
                lineToRelative(-3.61f, -0.82f)
                lineToRelative(-1.89f, -3.18f)
                lineTo(12.0f, 3.0f)
                lineTo(8.6f, 1.54f)
                lineTo(6.71f, 4.72f)
                lineToRelative(-3.61f, 0.81f)
                lineToRelative(0.34f, 3.68f)
                lineTo(1.0f, 12.0f)
                lineToRelative(2.44f, 2.78f)
                lineToRelative(-0.34f, 3.69f)
                lineToRelative(3.61f, 0.82f)
                lineToRelative(1.89f, 3.18f)
                lineTo(12.0f, 21.0f)
                lineToRelative(3.4f, 1.46f)
                lineToRelative(1.89f, -3.18f)
                lineToRelative(3.61f, -0.82f)
                lineToRelative(-0.34f, -3.68f)
                lineTo(23.0f, 12.0f)
                close()
                moveTo(13.0f, 17.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(2.0f)
                close()
                moveTo(13.0f, 13.0f)
                horizontalLineToRelative(-2.0f)
                lineTo(11.0f, 7.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(6.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.0f, 19.0f)
                horizontalLineToRelative(4.0f)
                lineTo(10.0f, 5.0f)
                lineTo(6.0f, 5.0f)
                verticalLineToRelative(14.0f)
                close()
                moveTo(14.0f, 5.0f)
                verticalLineToRelative(14.0f)
                horizontalLineToRelative(4.0f)
                lineTo(18.0f, 5.0f)
                horizontalLineToRelative(-4.0f)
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(13.0f, 3.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(10.0f)
                horizontalLineToRelative(2.0f)
                lineTo(13.0f, 3.0f)
                close()
                moveTo(17.83f, 5.17f)
                lineToRelative(-1.42f, 1.42f)
                curveTo(1.0f, 17.99f, 1.0f, 7.86f, 2.0f, 19.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 3.87f, 2.0f, -3.13f)
                reflectiveCurveToRelative(1.0f, -7.0f, 1.0f, -3.13f)
                curveToRelative(1.0f, 0.0f, 1.0f, -2.19f, 2.0f, 1.01f)
                lineTo(6.17f, 5.17f)
                curveTo(1.0f, 4.23f, 1.0f, 6.82f, 2.0f, 3.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 4.97f, 2.0f, 4.03f)
                reflectiveCurveToRelative(1.0f, 9.0f, 1.0f, -4.03f)
                curveToRelative(1.0f, 0.0f, 1.0f, -2.74f, 2.0f, -1.23f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(16.0f, 9.0f)
                verticalLineTo(4.0f)
                lineToRelative(1.0f, 0.0f)
                curveToRelative(1.0f, 0.55f, 1.0f, 0.0f, 2.0f, 1.0f)
                verticalLineToRelative(0.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -0.55f, 2.0f, -0.45f)
                horizontalLineTo(7.0f)
                curveTo(1.0f, 6.45f, 1.0f, 2.0f, 2.0f, 6.0f)
                verticalLineToRelative(0.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 0.55f, 2.0f, 0.45f)
                lineToRelative(1.0f, 0.0f)
                verticalLineToRelative(5.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.66f, 2.0f, -1.34f)
                horizontalLineToRelative(0.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(5.97f)
                verticalLineToRelative(7.0f)
                lineToRelative(1.0f, 1.0f)
                lineToRelative(1.0f, -1.0f)
                verticalLineToRelative(-7.0f)
                horizontalLineTo(19.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(0.0f)
                curveTo(1.0f, 17.34f, 1.0f, 12.0f, 2.0f, 16.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.99f, 2.0f)
                curveTo(1.0f, 6.47f, 1.0f, 2.0f, 2.0f, 2.0f)
                reflectiveCurveToRelative(1.0f, 4.47f, 1.0f, 10.0f)
                curveTo(1.0f, 17.52f, 1.0f, 22.0f, 2.0f, 22.0f)
                reflectiveCurveTo(1.0f, 17.52f, 1.0f, 2.0f)
                close()
                moveTo(12.0f, 20.0f)
                curveToRelative(1.0f, -4.42f, 1.0f, 0.0f, 2.0f, -8.0f)
                reflectiveCurveToRelative(1.0f, 3.58f, 1.0f, -8.0f)
                reflectiveCurveToRelative(1.0f, 8.0f, 1.0f, 3.58f)
                reflectiveCurveToRelative(1.0f, -3.58f, 1.0f, 8.0f)
                close()
                moveTo(12.5f, 7.0f)
                horizontalLineTo(11.0f)
                verticalLineToRelative(6.0f)
                lineToRelative(5.25f, 3.15f)
                lineToRelative(0.75f, -1.23f)
                lineToRelative(-4.5f, -2.67f)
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.76f, 16.24f)
                curveTo(1.0f, 6.67f, 1.0f, 15.16f, 2.0f, 6.0f)
                reflectiveCurveToRelative(1.0f, 0.67f, 1.0f, -3.16f)
                lineToRelative(1.42f, 1.42f)
                curveTo(1.0f, 8.45f, 1.0f, 9.9f, 2.0f, 8.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, 0.45f)
                lineTo(7.76f, 16.24f)
                close()
                moveTo(16.24f, 16.24f)
                curveTo(1.0f, 17.33f, 1.0f, 15.16f, 2.0f, 18.0f)
                reflectiveCurveToRelative(1.0f, -0.67f, 1.0f, -3.16f)
                lineToRelative(-1.42f, 1.42f)
                curveTo(1.0f, 15.55f, 1.0f, 9.9f, 2.0f, 16.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, -0.45f)
                lineTo(16.24f, 16.24f)
                close()
                moveTo(12.0f, 10.0f)
                curveToRelative(1.0f, -1.1f, 1.0f, 0.0f, 2.0f, -2.0f)
                reflectiveCurveToRelative(1.0f, 0.9f, 1.0f, 2.0f)
                reflectiveCurveToRelative(1.0f, 2.0f, 1.0f, -0.9f)
                reflectiveCurveTo(1.0f, 13.1f, 1.0f, 10.0f)
                close()
                moveTo(20.0f, 12.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 2.21f, 2.0f, -0.9f)
                lineToRelative(1.42f, 1.42f)
                curveTo(1.0f, 20.88f, 1.0f, 17.26f, 2.0f, 22.0f)
                reflectiveCurveToRelative(1.0f, -1.12f, 1.0f, -5.26f)
                lineToRelative(-1.42f, 1.42f)
                curveTo(1.0f, 19.1f, 1.0f, 7.79f, 2.0f, 20.0f)
                close()
                moveTo(6.35f, 6.35f)
                lineTo(4.93f, 4.93f)
                curveTo(1.0f, 3.12f, 1.0f, 6.74f, 2.0f, 2.0f)
                reflectiveCurveToRelative(1.0f, 1.12f, 1.0f, 5.26f)
                lineToRelative(1.42f, -1.42f)
                curveTo(1.0f, 4.9f, 1.0f, 16.21f, 2.0f, 4.0f)
                reflectiveCurveTo(1.0f, 4.9f, 1.0f, 7.79f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.0f, 18.0f)
                lineToRelative(8.5f, -6.0f)
                lineTo(6.0f, 6.0f)
                verticalLineToRelative(12.0f)
                close()
                moveTo(16.0f, 6.0f)
                verticalLineToRelative(12.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(6.0f)
                horizontalLineToRelative(-2.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.0f, 6.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(12.0f)
                lineTo(6.0f, 18.0f)
                close()
                moveTo(9.5f, 12.0f)
                lineToRelative(8.5f, 6.0f)
                lineTo(18.0f, 6.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(21.58f, 16.09f)
                lineToRelative(-1.09f, -7.66f)
                curveTo(1.0f, 20.21f, 1.0f, 6.46f, 2.0f, 18.52f)
                horizontalLineTo(7.47f)
                curveTo(1.0f, 5.48f, 1.0f, 5.0f, 2.0f, 3.79f)
                lineToRelative(-1.09f, 7.66f)
                curveTo(1.0f, 2.2f, 1.0f, 17.63f, 2.0f, 3.39f)
                horizontalLineToRelative(0.0f)
                curveToRelative(1.0f, 0.68f, 1.0f, 0.0f, 2.0f, 1.32f)
                lineTo(9.0f, 16.0f)
                horizontalLineToRelative(6.0f)
                lineToRelative(2.25f, 2.25f)
                curveToRelative(1.0f, 0.48f, 1.0f, 0.48f, 2.0f, 1.13f)
                horizontalLineToRelative(0.0f)
                curveTo(1.0f, 20.61f, 1.0f, 19.0f, 2.0f, 21.8f)
                close()
                moveTo(11.0f, 11.0f)
                horizontalLineTo(9.0f)
                verticalLineToRelative(2.0f)
                horizontalLineTo(8.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineTo(6.0f)
                verticalLineToRelative(-1.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(8.0f)
                horizontalLineToRelative(1.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(11.0f)
                close()
                moveTo(15.0f, 10.0f)
                curveToRelative(1.0f, -0.55f, 1.0f, 0.0f, 2.0f, -1.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -0.55f, 2.0f, 0.45f)
                reflectiveCurveToRelative(1.0f, 1.0f, 1.0f, 0.45f)
                curveTo(1.0f, 16.0f, 1.0f, 9.55f, 2.0f, 15.55f)
                close()
                moveTo(17.0f, 13.0f)
                curveToRelative(1.0f, -0.55f, 1.0f, 0.0f, 2.0f, -1.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -0.55f, 2.0f, 0.45f)
                reflectiveCurveToRelative(1.0f, 1.0f, 1.0f, 0.45f)
                curveTo(1.0f, 18.0f, 1.0f, 12.55f, 2.0f, 17.55f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(21.0f, 6.0f)
                lineTo(3.0f, 6.0f)
                curveToRelative(1.0f, -1.1f, 1.0f, 0.0f, 2.0f, -2.0f)
                verticalLineToRelative(8.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, 0.9f)
                horizontalLineToRelative(18.0f)
                curveToRelative(1.0f, 1.1f, 1.0f, 0.0f, 2.0f, 2.0f)
                lineTo(23.0f, 8.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -1.1f, 2.0f, -0.9f)
                close()
                moveTo(21.0f, 16.0f)
                lineTo(3.0f, 16.0f)
                lineTo(3.0f, 8.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(4.0f)
                horizontalLineToRelative(2.0f)
                lineTo(7.0f, 8.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(4.0f)
                horizontalLineToRelative(2.0f)
                lineTo(11.0f, 8.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(4.0f)
                horizontalLineToRelative(2.0f)
                lineTo(15.0f, 8.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(4.0f)
                horizontalLineToRelative(2.0f)
                lineTo(19.0f, 8.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(8.0f)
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(23.0f, 8.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, -0.9f)
                curveToRelative(1.0f, -0.18f, 1.0f, 0.0f, 2.0f, -0.35f)
                lineToRelative(-3.56f, 3.55f)
                curveTo(1.0f, 16.98f, 1.0f, 13.64f, 2.0f, 17.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, -0.9f)
                reflectiveCurveToRelative(1.0f, -2.0f, 1.0f, -0.9f)
                curveToRelative(1.0f, 0.0f, 1.0f, -0.18f, 2.0f, 0.02f)
                lineToRelative(-2.55f, -2.55f)
                curveTo(1.0f, 10.36f, 1.0f, 10.98f, 2.0f, 10.18f)
                reflectiveCurveToRelative(1.0f, -0.36f, 1.0f, -0.02f)
                lineToRelative(-4.55f, 4.56f)
                curveTo(1.0f, 4.98f, 1.0f, 15.65f, 2.0f, 5.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, -0.9f)
                reflectiveCurveToRelative(1.0f, -2.0f, 1.0f, -0.9f)
                reflectiveCurveToRelative(1.0f, 0.9f, 1.0f, -2.0f)
                curveToRelative(1.0f, 0.18f, 1.0f, 0.0f, 2.0f, 0.35f)
                lineToRelative(4.56f, -4.55f)
                curveTo(1.0f, 8.02f, 1.0f, 9.36f, 2.0f, 8.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -1.1f, 2.0f, 0.9f)
                reflectiveCurveToRelative(1.0f, 2.0f, 1.0f, 0.9f)
                curveToRelative(1.0f, 0.0f, 1.0f, 0.18f, 2.0f, -0.02f)
                lineToRelative(2.55f, 2.55f)
                curveTo(1.0f, 14.64f, 1.0f, 12.02f, 2.0f, 14.82f)
                reflectiveCurveToRelative(1.0f, 0.36f, 1.0f, 0.02f)
                lineToRelative(3.55f, -3.56f)
                curveTo(1.0f, 19.02f, 1.0f, 8.35f, 2.0f, 19.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -1.1f, 2.0f, 0.9f)
                reflectiveCurveTo(1.0f, 23.0f, 1.0f, 6.9f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(17.0f, 7.0f)
                lineTo(7.0f, 7.0f)
                curveToRelative(1.0f, -2.76f, 1.0f, 0.0f, 2.0f, -5.0f)
                reflectiveCurveToRelative(1.0f, 2.24f, 1.0f, 5.0f)
                horizontalLineToRelative(10.0f)
                curveToRelative(1.0f, 2.76f, 1.0f, 0.0f, 2.0f, 5.0f)
                reflectiveCurveToRelative(1.0f, -2.24f, 1.0f, -5.0f)
                close()
                moveTo(17.0f, 15.0f)
                curveToRelative(1.0f, -1.66f, 1.0f, 0.0f, 2.0f, -3.0f)
                reflectiveCurveToRelative(1.0f, 1.34f, 1.0f, -3.0f)
                reflectiveCurveToRelative(1.0f, 3.0f, 1.0f, 1.34f)
                reflectiveCurveToRelative(1.0f, -1.34f, 1.0f, 3.0f)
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(3.0f, 17.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(6.0f)
                verticalLineToRelative(-2.0f)
                lineTo(3.0f, 17.0f)
                close()
                moveTo(3.0f, 5.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(10.0f)
                lineTo(13.0f, 5.0f)
                lineTo(3.0f, 5.0f)
                close()
                moveTo(13.0f, 21.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(8.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(-8.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(6.0f)
                horizontalLineToRelative(2.0f)
                close()
                moveTo(7.0f, 9.0f)
                verticalLineToRelative(2.0f)
                lineTo(3.0f, 11.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(2.0f)
                lineTo(9.0f, 9.0f)
                lineTo(7.0f, 9.0f)
                close()
                moveTo(21.0f, 13.0f)
                verticalLineToRelative(-2.0f)
                lineTo(11.0f, 11.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(10.0f)
                close()
                moveTo(15.0f, 9.0f)
                horizontalLineToRelative(2.0f)
                lineTo(17.0f, 7.0f)
                horizontalLineToRelative(4.0f)
                lineTo(21.0f, 5.0f)
                horizontalLineToRelative(-4.0f)
                lineTo(17.0f, 3.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(6.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.0f, 4.5f)
                curveTo(1.0f, 7.0f, 1.0f, 4.5f, 2.0f, 2.73f)
                curveToRelative(1.0f, 1.73f, 1.0f, 4.39f, 2.0f, 6.0f)
                reflectiveCurveToRelative(1.0f, 9.27f, 1.0f, -3.11f)
                curveToRelative(1.0f, -1.73f, 1.0f, -4.39f, 2.0f, -6.0f)
                close()
                moveTo(12.0f, 17.0f)
                curveToRelative(1.0f, -2.76f, 1.0f, 0.0f, 2.0f, -5.0f)
                reflectiveCurveToRelative(1.0f, 2.24f, 1.0f, -5.0f)
                reflectiveCurveToRelative(1.0f, 5.0f, 1.0f, 2.24f)
                reflectiveCurveToRelative(1.0f, -2.24f, 1.0f, 5.0f)
                close()
                moveTo(12.0f, 9.0f)
                curveToRelative(1.0f, -1.66f, 1.0f, 0.0f, 2.0f, -3.0f)
                reflectiveCurveToRelative(1.0f, 1.34f, 1.0f, 3.0f)
                reflectiveCurveToRelative(1.0f, 3.0f, 1.0f, -1.34f)
                reflectiveCurveToRelative(1.0f, -1.34f, 1.0f, -3.0f)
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.0f, 7.0f)
                curveToRelative(1.0f, 2.76f, 1.0f, 0.0f, 2.0f, 5.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 0.65f, 2.0f, -0.13f)
                lineToRelative(2.92f, 2.92f)
                curveToRelative(1.0f, 1.51f, 1.0f, -1.26f, 2.0f, 2.7f)
                curveToRelative(1.0f, -1.73f, 1.0f, -4.39f, 2.0f, -6.0f)
                curveToRelative(1.0f, -1.4f, 1.0f, 0.0f, 2.0f, -2.74f)
                lineToRelative(2.16f, 2.16f)
                curveTo(1.0f, 10.74f, 1.0f, 7.13f, 2.0f, 11.35f)
                close()
                moveTo(2.0f, 4.27f)
                lineToRelative(2.28f, 2.28f)
                lineToRelative(0.46f, 0.46f)
                curveTo(1.0f, 3.08f, 1.0f, 8.3f, 2.0f, 1.78f)
                curveToRelative(1.0f, 1.73f, 1.0f, 4.39f, 2.0f, 6.0f)
                curveToRelative(1.0f, 1.55f, 1.0f, 0.0f, 2.0f, 3.03f)
                lineToRelative(0.42f, 0.42f)
                lineTo(19.73f, 22.0f)
                lineTo(21.0f, 20.73f)
                lineTo(3.27f, 3.0f)
                lineTo(2.0f, 4.27f)
                close()
                moveTo(7.53f, 9.8f)
                lineToRelative(1.55f, 1.55f)
                curveToRelative(1.0f, -0.05f, 1.0f, 0.21f, 2.0f, -0.08f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.66f, 2.0f, 1.34f)
                curveToRelative(1.0f, 0.22f, 1.0f, 0.0f, 2.0f, 0.44f)
                lineToRelative(1.55f, 1.55f)
                curveToRelative(1.0f, -0.67f, 1.0f, 0.33f, 2.0f, -1.41f)
                curveToRelative(1.0f, -2.76f, 1.0f, 0.0f, 2.0f, -5.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, -0.79f, 2.0f, 0.2f)
                close()
                moveTo(11.84f, 9.02f)
                lineToRelative(3.15f, 3.15f)
                lineToRelative(0.02f, -0.16f)
                curveToRelative(1.0f, 0.0f, 1.0f, -1.66f, 2.0f, -1.34f)
                lineToRelative(-0.17f, 0.01f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.76f, 4.84f)
                lineToRelative(-1.8f, -1.79f)
                lineToRelative(-1.41f, 1.41f)
                lineToRelative(1.79f, 1.79f)
                lineToRelative(1.42f, -1.41f)
                close()
                moveTo(4.0f, 10.5f)
                lineTo(1.0f, 10.5f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(3.0f)
                verticalLineToRelative(-2.0f)
                close()
                moveTo(13.0f, 0.55f)
                horizontalLineToRelative(-2.0f)
                lineTo(11.0f, 3.5f)
                horizontalLineToRelative(2.0f)
                lineTo(13.0f, 0.55f)
                close()
                moveTo(20.45f, 4.46f)
                lineToRelative(-1.41f, -1.41f)
                lineToRelative(-1.79f, 1.79f)
                lineToRelative(1.41f, 1.41f)
                lineToRelative(1.79f, -1.79f)
                close()
                moveTo(17.24f, 18.16f)
                lineToRelative(1.79f, 1.8f)
                lineToRelative(1.41f, -1.41f)
                lineToRelative(-1.8f, -1.79f)
                lineToRelative(-1.4f, 1.4f)
                close()
                moveTo(20.0f, 10.5f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(3.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(-3.0f)
                close()
                moveTo(12.0f, 5.5f)
                curveToRelative(1.0f, -3.31f, 1.0f, 0.0f, 2.0f, -6.0f)
                reflectiveCurveToRelative(1.0f, 2.69f, 1.0f, 6.0f)
                reflectiveCurveToRelative(1.0f, 6.0f, 1.0f, -2.69f)
                reflectiveCurveToRelative(1.0f, -2.69f, 1.0f, -6.0f)
                close()
                moveTo(11.0f, 22.45f)
                horizontalLineToRelative(2.0f)
                lineTo(13.0f, 19.5f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(2.95f)
                close()
                moveTo(3.55f, 18.54f)
                lineToRelative(1.41f, 1.41f)
                lineToRelative(1.79f, -1.8f)
                lineToRelative(-1.41f, -1.41f)
                lineToRelative(-1.79f, 1.8f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.5f, 14.0f)
                horizontalLineToRelative(-0.79f)
                lineToRelative(-0.28f, -0.27f)
                curveTo(1.0f, 15.41f, 1.0f, 12.59f, 2.0f, 16.0f)
                curveTo(1.0f, 16.0f, 1.0f, 5.91f, 2.0f, 13.09f)
                reflectiveCurveTo(1.0f, 3.0f, 1.0f, 5.91f)
                reflectiveCurveTo(1.0f, 5.91f, 1.0f, 16.0f)
                curveToRelative(1.0f, 1.61f, 1.0f, 0.0f, 2.0f, 3.09f)
                lineToRelative(0.27f, 0.28f)
                verticalLineToRelative(0.79f)
                lineToRelative(5.0f, 4.99f)
                lineTo(20.49f, 19.0f)
                lineToRelative(-4.99f, -5.0f)
                close()
                moveTo(9.5f, 14.0f)
                curveTo(1.0f, 7.01f, 1.0f, 14.0f, 2.0f, 5.0f)
                reflectiveCurveTo(1.0f, 7.01f, 1.0f, 5.0f)
                reflectiveCurveTo(1.0f, 14.0f, 1.0f, 7.01f)
                reflectiveCurveTo(1.0f, 11.99f, 1.0f, 14.0f)
                close()
                moveTo(12.0f, 10.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(2.0f)
                horizontalLineTo(9.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineTo(7.0f)
                verticalLineTo(9.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(7.0f)
                horizontalLineToRelative(1.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(2.0f)
                verticalLineToRelative(1.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(17.63f, 5.84f)
                curveTo(1.0f, 17.27f, 1.0f, 5.33f, 2.0f, 16.67f)
                lineTo(5.0f, 5.01f)
                curveTo(1.0f, 3.9f, 1.0f, 5.01f, 2.0f, 3.0f)
                verticalLineToRelative(10.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, 0.9f)
                lineTo(16.0f, 19.0f)
                curveToRelative(1.0f, 0.67f, 1.0f, 0.0f, 2.0f, 1.27f)
                lineTo(22.0f, 12.0f)
                lineToRelative(-4.37f, -6.16f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.0f, 19.0f)
                horizontalLineTo(5.0f)
                verticalLineTo(5.0f)
                horizontalLineToRelative(7.0f)
                verticalLineTo(3.0f)
                horizontalLineTo(5.0f)
                curveToRelative(1.0f, -1.11f, 1.0f, 0.0f, 2.0f, -2.0f)
                verticalLineToRelative(14.0f)
                curveToRelative(1.0f, 0.0f, 1.0f, 1.1f, 2.0f, 0.89f)
                horizontalLineToRelative(14.0f)
                curveToRelative(1.0f, 1.1f, 1.0f, 0.0f, 2.0f, 2.0f)
                verticalLineToRelative(-7.0f)
                horizontalLineToRelative(-2.0f)
                verticalLineToRelative(7.0f)
                close()
                moveTo(14.0f, 3.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(3.59f)
                lineToRelative(-9.83f, 9.83f)
                lineToRelative(1.41f, 1.41f)
                lineTo(19.0f, 6.41f)
                verticalLineTo(10.0f)
                horizontalLineToRelative(2.0f)
                verticalLineTo(3.0f)
                horizontalLineToRelative(-7.0f)
                close()
            }
        }.build()
    }

}
