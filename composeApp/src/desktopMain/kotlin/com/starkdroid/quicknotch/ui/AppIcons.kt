@file:Suppress("LargeClass", "MaxLineLength")

package com.starkdroid.quicknotch.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The app's glyphs: MynaUI solid icons (MIT, @mynaui/icons
 * 0.4.12, mynaui.com/icons), vendored as [ImageVector] data so
 * no icon artifact is packaged. Each glyph is the upstream
 * filled path(s); [Icon][androidx.compose.material3.Icon]
 * tints recolour the black fill.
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(13.0f, 6.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, false, -2.0f, 0.0f)
                verticalLineToRelative(5.0f)
                horizontalLineTo(6.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, false, 0.0f, 2.0f)
                horizontalLineToRelative(5.0f)
                verticalLineToRelative(5.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, false, 2.0f, 0.0f)
                verticalLineToRelative(-5.0f)
                horizontalLineToRelative(5.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, false, 0.0f, -2.0f)
                horizontalLineToRelative(-5.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.699f, 2.25f)
                curveToRelative(-0.84f, 0.0f, -1.546f, 0.0f, -2.106f, 0.075f)
                curveToRelative(-0.594f, 0.08f, -1.137f, 0.257f, -1.574f, 0.694f)
                reflectiveCurveToRelative(-0.614f, 0.98f, -0.694f, 1.574f)
                curveToRelative(-0.075f, 0.56f, -0.075f, 1.266f, -0.075f, 2.106f)
                verticalLineTo(6.8f)
                curveToRelative(0.0f, 0.84f, 0.0f, 1.546f, 0.075f, 2.106f)
                curveToRelative(0.08f, 0.594f, 0.257f, 1.137f, 0.694f, 1.574f)
                reflectiveCurveToRelative(0.98f, 0.614f, 1.574f, 0.694f)
                curveToRelative(0.56f, 0.075f, 1.266f, 0.075f, 2.106f, 0.075f)
                horizontalLineTo(6.8f)
                curveToRelative(0.84f, 0.0f, 1.546f, 0.0f, 2.106f, -0.075f)
                curveToRelative(0.594f, -0.08f, 1.137f, -0.257f, 1.574f, -0.694f)
                reflectiveCurveToRelative(0.614f, -0.98f, 0.694f, -1.574f)
                curveToRelative(0.075f, -0.56f, 0.075f, -1.266f, 0.075f, -2.106f)
                verticalLineToRelative(-0.1f)
                curveToRelative(0.0f, -0.84f, 0.0f, -1.546f, -0.075f, -2.106f)
                curveToRelative(-0.08f, -0.594f, -0.257f, -1.137f, -0.694f, -1.574f)
                reflectiveCurveToRelative(-0.98f, -0.614f, -1.574f, -0.694f)
                curveToRelative(-0.56f, -0.075f, -1.266f, -0.075f, -2.106f, -0.075f)
                close()
                moveToRelative(10.5f, 0.0f)
                curveToRelative(-0.84f, 0.0f, -1.546f, 0.0f, -2.106f, 0.075f)
                curveToRelative(-0.594f, 0.08f, -1.137f, 0.257f, -1.574f, 0.694f)
                reflectiveCurveToRelative(-0.614f, 0.98f, -0.694f, 1.574f)
                curveToRelative(-0.075f, 0.56f, -0.075f, 1.266f, -0.075f, 2.106f)
                verticalLineTo(6.8f)
                curveToRelative(0.0f, 0.84f, 0.0f, 1.546f, 0.075f, 2.106f)
                curveToRelative(0.08f, 0.594f, 0.257f, 1.137f, 0.694f, 1.574f)
                reflectiveCurveToRelative(0.98f, 0.614f, 1.574f, 0.694f)
                curveToRelative(0.56f, 0.075f, 1.266f, 0.075f, 2.106f, 0.075f)
                horizontalLineToRelative(0.102f)
                curveToRelative(0.84f, 0.0f, 1.546f, 0.0f, 2.106f, -0.075f)
                curveToRelative(0.594f, -0.08f, 1.137f, -0.257f, 1.574f, -0.694f)
                reflectiveCurveToRelative(0.614f, -0.98f, 0.694f, -1.574f)
                curveToRelative(0.075f, -0.56f, 0.075f, -1.266f, 0.075f, -2.106f)
                verticalLineToRelative(-0.1f)
                curveToRelative(0.0f, -0.84f, 0.0f, -1.546f, -0.075f, -2.106f)
                curveToRelative(-0.08f, -0.594f, -0.257f, -1.137f, -0.694f, -1.574f)
                reflectiveCurveToRelative(-0.98f, -0.614f, -1.574f, -0.694f)
                curveToRelative(-0.56f, -0.075f, -1.265f, -0.075f, -2.105f, -0.075f)
                close()
                moveToRelative(-10.5f, 10.507f)
                curveToRelative(-0.84f, 0.0f, -1.546f, 0.0f, -2.106f, 0.075f)
                curveToRelative(-0.594f, 0.08f, -1.137f, 0.257f, -1.574f, 0.694f)
                reflectiveCurveToRelative(-0.614f, 0.98f, -0.694f, 1.574f)
                curveToRelative(-0.075f, 0.56f, -0.075f, 1.266f, -0.075f, 2.106f)
                verticalLineToRelative(0.102f)
                curveToRelative(0.0f, 0.84f, 0.0f, 1.546f, 0.075f, 2.106f)
                curveToRelative(0.08f, 0.594f, 0.257f, 1.137f, 0.694f, 1.574f)
                reflectiveCurveToRelative(0.98f, 0.614f, 1.574f, 0.694f)
                curveToRelative(0.56f, 0.075f, 1.266f, 0.075f, 2.106f, 0.075f)
                horizontalLineTo(6.8f)
                curveToRelative(0.84f, 0.0f, 1.546f, 0.0f, 2.106f, -0.075f)
                curveToRelative(0.594f, -0.08f, 1.137f, -0.257f, 1.574f, -0.694f)
                reflectiveCurveToRelative(0.614f, -0.98f, 0.694f, -1.574f)
                curveToRelative(0.075f, -0.56f, 0.075f, -1.266f, 0.075f, -2.106f)
                verticalLineToRelative(-0.102f)
                curveToRelative(0.0f, -0.84f, 0.0f, -1.545f, -0.075f, -2.106f)
                curveToRelative(-0.08f, -0.594f, -0.257f, -1.137f, -0.694f, -1.574f)
                reflectiveCurveToRelative(-0.98f, -0.614f, -1.574f, -0.694f)
                curveToRelative(-0.56f, -0.075f, -1.266f, -0.075f, -2.106f, -0.075f)
                close()
                moveToRelative(10.5f, 0.0f)
                curveToRelative(-0.84f, 0.0f, -1.546f, 0.0f, -2.106f, 0.075f)
                curveToRelative(-0.594f, 0.08f, -1.137f, 0.257f, -1.574f, 0.694f)
                reflectiveCurveToRelative(-0.614f, 0.98f, -0.694f, 1.574f)
                curveToRelative(-0.075f, 0.56f, -0.075f, 1.266f, -0.075f, 2.106f)
                verticalLineToRelative(0.102f)
                curveToRelative(0.0f, 0.84f, 0.0f, 1.546f, 0.075f, 2.106f)
                curveToRelative(0.08f, 0.594f, 0.257f, 1.137f, 0.694f, 1.574f)
                reflectiveCurveToRelative(0.98f, 0.614f, 1.574f, 0.694f)
                curveToRelative(0.56f, 0.075f, 1.266f, 0.075f, 2.106f, 0.075f)
                horizontalLineToRelative(0.102f)
                curveToRelative(0.84f, 0.0f, 1.546f, 0.0f, 2.106f, -0.075f)
                curveToRelative(0.594f, -0.08f, 1.137f, -0.257f, 1.574f, -0.694f)
                reflectiveCurveToRelative(0.614f, -0.98f, 0.694f, -1.574f)
                curveToRelative(0.075f, -0.56f, 0.075f, -1.266f, 0.075f, -2.106f)
                verticalLineToRelative(-0.102f)
                curveToRelative(0.0f, -0.84f, 0.0f, -1.545f, -0.075f, -2.106f)
                curveToRelative(-0.08f, -0.594f, -0.257f, -1.137f, -0.694f, -1.574f)
                reflectiveCurveToRelative(-0.98f, -0.614f, -1.574f, -0.694f)
                curveToRelative(-0.56f, -0.075f, -1.266f, -0.075f, -2.105f, -0.075f)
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.578f, 5.487f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.06f, -0.034f)
                verticalLineToRelative(5.797f)
                horizontalLineTo(19.5f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineToRelative(-8.862f)
                verticalLineToRelative(5.797f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.06f, -0.034f)
                lineToRelative(-5.625f, -6.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, -1.026f)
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
                moveTo(2.0f, 14.6f)
                verticalLineTo(3.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 2.0f, 0.0f)
                verticalLineToRelative(11.6f)
                curveToRelative(0.0f, 1.136f, 0.0f, 1.929f, 0.05f, 2.545f)
                curveToRelative(0.05f, 0.606f, 0.143f, 0.954f, 0.277f, 1.217f)
                lineToRelative(0.115f, 0.206f)
                curveToRelative(0.289f, 0.47f, 0.702f, 0.853f, 1.196f, 1.105f)
                lineToRelative(0.103f, 0.049f)
                curveToRelative(0.251f, 0.108f, 0.584f, 0.184f, 1.113f, 0.227f)
                curveTo(7.471f, 20.0f, 8.264f, 20.0f, 9.4f, 20.0f)
                horizontalLineTo(21.0f)
                lineToRelative(0.102f, 0.005f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 0.0f, 1.99f)
                lineTo(21.0f, 22.0f)
                horizontalLineTo(9.4f)
                curveToRelative(-1.103f, 0.0f, -1.991f, 0.001f, -2.709f, -0.058f)
                curveToRelative(-0.637f, -0.052f, -1.208f, -0.154f, -1.737f, -0.381f)
                lineToRelative(-0.224f, -0.106f)
                arcToRelative(5.0f, 5.0f, 0.0f, false, true, -2.092f, -2.01f)
                lineToRelative(-0.093f, -0.175f)
                curveToRelative(-0.302f, -0.593f, -0.428f, -1.233f, -0.487f, -1.961f)
                curveTo(1.999f, 16.59f, 2.0f, 15.703f, 2.0f, 14.599f)
                moveTo(6.5f, 17.0f)
                verticalLineToRelative(-7.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 2.0f, 0.0f)
                verticalLineToRelative(7.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, -2.0f, 0.0f)
                moveToRelative(4.5f, 0.0f)
                verticalLineTo(7.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 2.0f, 0.0f)
                verticalLineToRelative(10.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, -2.0f, 0.0f)
                moveToRelative(4.5f, 0.0f)
                verticalLineToRelative(-5.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 2.0f, 0.0f)
                verticalLineToRelative(5.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, -2.0f, 0.0f)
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
                moveTo(7.5f, 2.25f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(0.253f)
                quadToRelative(0.515f, -0.004f, 1.119f, -0.003f)
                horizontalLineToRelative(5.262f)
                quadToRelative(0.604f, 0.0f, 1.119f, 0.003f)
                verticalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.5f, 0.0f)
                verticalLineToRelative(0.301f)
                quadToRelative(0.018f, 0.0f, 0.035f, 0.003f)
                curveToRelative(0.71f, 0.054f, 1.309f, 0.169f, 1.856f, 0.432f)
                arcToRelative(4.65f, 4.65f, 0.0f, false, true, 2.083f, 1.97f)
                curveToRelative(0.287f, 0.532f, 0.41f, 1.113f, 0.469f, 1.793f)
                curveToRelative(0.057f, 0.662f, 0.057f, 1.482f, 0.057f, 2.51f)
                verticalLineToRelative(4.981f)
                curveToRelative(0.0f, 1.029f, 0.0f, 1.85f, -0.057f, 2.511f)
                curveToRelative(-0.06f, 0.68f, -0.182f, 1.261f, -0.469f, 1.792f)
                arcToRelative(4.65f, 4.65f, 0.0f, false, true, -2.083f, 1.971f)
                curveToRelative(-0.547f, 0.263f, -1.146f, 0.378f, -1.856f, 0.432f)
                curveToRelative(-0.696f, 0.054f, -1.56f, 0.054f, -2.654f, 0.054f)
                horizontalLineTo(9.37f)
                curveToRelative(-1.094f, 0.0f, -1.958f, 0.0f, -2.654f, -0.054f)
                curveToRelative(-0.71f, -0.055f, -1.309f, -0.169f, -1.856f, -0.432f)
                arcToRelative(4.65f, 4.65f, 0.0f, false, true, -2.083f, -1.97f)
                curveToRelative(-0.287f, -0.532f, -0.41f, -1.113f, -0.469f, -1.793f)
                curveToRelative(-0.057f, -0.662f, -0.057f, -1.482f, -0.057f, -2.51f)
                verticalLineTo(10.01f)
                curveToRelative(0.0f, -1.029f, 0.0f, -1.85f, 0.057f, -2.511f)
                curveToRelative(0.06f, -0.68f, 0.182f, -1.261f, 0.469f, -1.792f)
                arcTo(4.65f, 4.65f, 0.0f, false, true, 4.86f, 3.736f)
                curveToRelative(0.547f, -0.263f, 1.146f, -0.378f, 1.856f, -0.432f)
                lineTo(6.75f, 3.3f)
                verticalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                moveToRelative(-0.75f, 2.556f)
                curveToRelative(-0.577f, 0.05f, -0.946f, 0.14f, -1.24f, 0.282f)
                arcToRelative(3.15f, 3.15f, 0.0f, false, false, -1.414f, 1.33f)
                curveToRelative(-0.114f, 0.212f, -0.196f, 0.466f, -0.25f, 0.832f)
                horizontalLineToRelative(16.309f)
                curveToRelative(-0.055f, -0.366f, -0.137f, -0.62f, -0.251f, -0.831f)
                arcToRelative(3.15f, 3.15f, 0.0f, false, false, -1.413f, -1.331f)
                curveToRelative(-0.295f, -0.142f, -0.664f, -0.232f, -1.241f, -0.282f)
                verticalLineTo(5.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                verticalLineToRelative(-0.247f)
                quadToRelative(-0.511f, -0.004f, -1.15f, -0.003f)
                horizontalLineTo(9.4f)
                quadToRelative(-0.639f, 0.0f, -1.15f, 0.003f)
                verticalLineTo(5.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(18.577f, 6.183f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 0.24f, 1.394f)
                lineToRelative(-5.666f, 8.02f)
                curveToRelative(-0.36f, 0.508f, -0.665f, 0.94f, -0.94f, 1.269f)
                curveToRelative(-0.287f, 0.34f, -0.61f, 0.658f, -1.038f, 0.86f)
                arcToRelative(2.83f, 2.83f, 0.0f, false, true, -2.03f, 0.153f)
                curveToRelative(-0.456f, -0.137f, -0.82f, -0.406f, -1.149f, -0.702f)
                curveToRelative(-0.315f, -0.285f, -0.672f, -0.668f, -1.09f, -1.116f)
                lineToRelative(-1.635f, -1.753f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 1.462f, -1.364f)
                lineToRelative(1.606f, 1.722f)
                curveToRelative(0.455f, 0.487f, 0.754f, 0.806f, 0.998f, 1.027f)
                curveToRelative(0.24f, 0.216f, 0.344f, 0.259f, 0.385f, 0.271f)
                curveToRelative(0.196f, 0.06f, 0.405f, 0.045f, 0.598f, -0.046f)
                curveToRelative(0.046f, -0.022f, 0.149f, -0.085f, 0.36f, -0.338f)
                curveToRelative(0.216f, -0.257f, 0.473f, -0.62f, 0.863f, -1.171f)
                lineToRelative(5.642f, -7.986f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 1.394f, -0.24f)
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.707f, 5.293f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, false, -1.414f, 1.414f)
                lineTo(10.586f, 12.0f)
                lineToRelative(-5.293f, 5.293f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, false, 1.414f, 1.414f)
                lineTo(12.0f, 13.414f)
                lineToRelative(5.293f, 5.293f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, false, 1.414f, -1.414f)
                lineTo(13.414f, 12.0f)
                lineToRelative(5.293f, -5.293f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, false, -1.414f, -1.414f)
                lineTo(12.0f, 10.586f)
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
                moveTo(10.624f, 3.416f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, -1.248f, -0.832f)
                lineToRelative(-2.0f, 3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.248f, 0.832f)
                close()
                moveToRelative(3.0f, 0.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, -1.248f, -0.832f)
                lineToRelative(-2.0f, 3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, 1.248f, 0.832f)
                close()
                moveToRelative(3.0f, 0.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, -1.248f, -0.832f)
                lineToRelative(-2.0f, 3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, 1.248f, 0.832f)
                close()
                moveTo(4.923f, 8.25f)
                curveToRelative(-0.924f, 0.0f, -1.673f, 0.749f, -1.673f, 1.673f)
                verticalLineTo(17.0f)
                arcTo(4.75f, 4.75f, 0.0f, false, false, 8.0f, 21.75f)
                horizontalLineToRelative(6.0f)
                arcTo(4.75f, 4.75f, 0.0f, false, false, 18.75f, 17.0f)
                verticalLineToRelative(-1.25f)
                horizontalLineToRelative(0.75f)
                arcToRelative(3.25f, 3.25f, 0.0f, false, false, 0.0f, -6.5f)
                horizontalLineToRelative(-0.91f)
                curveToRelative(-0.244f, -0.556f, -0.765f, -1.0f, -1.513f, -1.0f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveToRelative(15.241f, 3.721f)
                lineToRelative(0.293f, 2.029f)
                horizontalLineTo(19.5f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineToRelative(-0.769f)
                lineToRelative(-0.873f, 10.185f)
                curveToRelative(-0.053f, 0.62f, -0.096f, 1.13f, -0.165f, 1.542f)
                curveToRelative(-0.07f, 0.429f, -0.177f, 0.813f, -0.386f, 1.169f)
                arcToRelative(3.25f, 3.25f, 0.0f, false, true, -1.401f, 1.287f)
                curveToRelative(-0.372f, 0.177f, -0.764f, 0.25f, -1.198f, 0.284f)
                curveToRelative(-0.417f, 0.033f, -0.928f, 0.033f, -1.55f, 0.033f)
                horizontalLineToRelative(-2.316f)
                curveToRelative(-0.622f, 0.0f, -1.133f, 0.0f, -1.55f, -0.033f)
                curveToRelative(-0.434f, -0.034f, -0.826f, -0.107f, -1.198f, -0.284f)
                arcToRelative(3.25f, 3.25f, 0.0f, false, true, -1.401f, -1.287f)
                curveToRelative(-0.21f, -0.356f, -0.315f, -0.74f, -0.386f, -1.169f)
                curveToRelative(-0.069f, -0.413f, -0.112f, -0.922f, -0.165f, -1.542f)
                lineTo(5.269f, 7.25f)
                horizontalLineTo(4.5f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, -1.5f)
                horizontalLineToRelative(3.966f)
                lineToRelative(0.293f, -2.029f)
                lineToRelative(0.011f, -0.061f)
                curveToRelative(0.182f, -0.79f, 0.86f, -1.41f, 1.71f, -1.41f)
                horizontalLineToRelative(3.04f)
                curveToRelative(0.85f, 0.0f, 1.528f, 0.62f, 1.71f, 1.41f)
                close()
                moveTo(9.981f, 5.75f)
                horizontalLineToRelative(4.037f)
                lineToRelative(-0.256f, -1.776f)
                curveToRelative(-0.048f, -0.167f, -0.17f, -0.224f, -0.243f, -0.224f)
                horizontalLineToRelative(-3.038f)
                curveToRelative(-0.073f, 0.0f, -0.195f, 0.057f, -0.243f, 0.224f)
                close()
                moveToRelative(1.269f, 4.75f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -1.5f, 0.0f)
                verticalLineToRelative(5.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.5f, 0.0f)
                close()
                moveToRelative(3.0f, 0.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -1.5f, 0.0f)
                verticalLineToRelative(5.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.5f, 0.0f)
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
                moveTo(6.25f, 15.0f)
                verticalLineToRelative(-0.667f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.5f, 0.0f)
                verticalLineTo(15.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                moveToRelative(5.0f, 0.0f)
                verticalLineToRelative(-0.667f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.5f, 0.0f)
                verticalLineTo(15.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                moveToRelative(5.0f, 0.0f)
                verticalLineToRelative(-0.667f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.5f, 0.0f)
                verticalLineTo(15.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                moveToRelative(-10.0f, -5.333f)
                verticalLineTo(9.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.5f, 0.0f)
                verticalLineToRelative(0.667f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                moveToRelative(5.0f, 0.0f)
                verticalLineTo(9.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.5f, 0.0f)
                verticalLineToRelative(0.667f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                moveToRelative(5.0f, 0.0f)
                verticalLineTo(9.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.5f, 0.0f)
                verticalLineToRelative(0.667f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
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
                moveTo(18.53f, 9.53f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, -1.06f)
                horizontalLineTo(5.47f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, 1.06f)
                lineToRelative(6.0f, 6.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.06f, 0.0f)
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
                moveTo(5.0f, 3.25f)
                arcTo(2.75f, 2.75f, 0.0f, false, false, 2.25f, 6.0f)
                verticalLineToRelative(12.0f)
                arcTo(2.75f, 2.75f, 0.0f, false, false, 5.0f, 20.75f)
                horizontalLineToRelative(14.0f)
                arcTo(2.75f, 2.75f, 0.0f, false, false, 21.75f, 18.0f)
                verticalLineTo(9.0f)
                arcTo(2.75f, 2.75f, 0.0f, false, false, 19.0f, 6.25f)
                horizontalLineToRelative(-7.34f)
                arcToRelative(1.25f, 1.25f, 0.0f, false, true, -0.826f, -0.312f)
                lineTo(8.562f, 3.936f)
                arcToRelative(2.75f, 2.75f, 0.0f, false, false, -1.817f, -0.686f)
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
                moveTo(4.472f, 4.75f)
                curveToRelative(-0.597f, 0.0f, -1.293f, 0.166f, -1.862f, 0.519f)
                curveToRelative(-0.58f, 0.358f, -1.11f, 0.974f, -1.11f, 1.856f)
                verticalLineToRelative(9.75f)
                curveToRelative(0.0f, 0.882f, 0.53f, 1.497f, 1.11f, 1.856f)
                curveToRelative(0.57f, 0.353f, 1.265f, 0.519f, 1.862f, 0.519f)
                horizontalLineTo(14.77f)
                arcToRelative(2.75f, 2.75f, 0.0f, false, false, 1.92f, -0.781f)
                lineToRelative(5.35f, -5.216f)
                arcToRelative(1.75f, 1.75f, 0.0f, false, false, 0.0f, -2.506f)
                lineToRelative(-5.35f, -5.216f)
                arcToRelative(2.75f, 2.75f, 0.0f, false, false, -1.92f, -0.781f)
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
                moveTo(9.367f, 2.25f)
                horizontalLineTo(9.4f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                curveToRelative(-1.132f, 0.0f, -1.937f, 0.0f, -2.566f, 0.052f)
                curveToRelative(-0.62f, 0.05f, -1.005f, 0.147f, -1.31f, 0.302f)
                arcToRelative(3.25f, 3.25f, 0.0f, false, false, -1.42f, 1.42f)
                curveToRelative(-0.155f, 0.305f, -0.251f, 0.69f, -0.302f, 1.31f)
                curveToRelative(-0.051f, 0.63f, -0.052f, 1.434f, -0.052f, 2.566f)
                verticalLineToRelative(5.2f)
                curveToRelative(0.0f, 1.133f, 0.0f, 1.937f, 0.052f, 2.566f)
                curveToRelative(0.05f, 0.62f, 0.147f, 1.005f, 0.302f, 1.31f)
                arcToRelative(3.25f, 3.25f, 0.0f, false, false, 1.42f, 1.42f)
                curveToRelative(0.305f, 0.155f, 0.69f, 0.251f, 1.31f, 0.302f)
                curveToRelative(0.63f, 0.051f, 1.434f, 0.052f, 2.566f, 0.052f)
                horizontalLineToRelative(5.2f)
                curveToRelative(1.133f, 0.0f, 1.937f, 0.0f, 2.566f, -0.052f)
                curveToRelative(0.62f, -0.05f, 1.005f, -0.147f, 1.31f, -0.302f)
                arcToRelative(3.25f, 3.25f, 0.0f, false, false, 1.42f, -1.42f)
                curveToRelative(0.155f, -0.305f, 0.251f, -0.69f, 0.302f, -1.31f)
                curveToRelative(0.051f, -0.63f, 0.052f, -1.434f, 0.052f, -2.566f)
                verticalLineToRelative(-1.1f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.5f, 0.0f)
                verticalLineToRelative(1.133f)
                curveToRelative(0.0f, 1.092f, 0.0f, 1.958f, -0.057f, 2.655f)
                curveToRelative(-0.058f, 0.714f, -0.18f, 1.317f, -0.46f, 1.869f)
                arcToRelative(4.75f, 4.75f, 0.0f, false, true, -2.076f, 2.075f)
                curveToRelative(-0.552f, 0.281f, -1.155f, 0.403f, -1.869f, 0.461f)
                curveToRelative(-0.697f, 0.057f, -1.563f, 0.057f, -2.655f, 0.057f)
                horizontalLineTo(9.367f)
                curveToRelative(-1.092f, 0.0f, -1.958f, 0.0f, -2.655f, -0.057f)
                curveToRelative(-0.714f, -0.058f, -1.317f, -0.18f, -1.868f, -0.46f)
                arcToRelative(4.75f, 4.75f, 0.0f, false, true, -2.076f, -2.076f)
                curveToRelative(-0.281f, -0.552f, -0.403f, -1.155f, -0.461f, -1.869f)
                curveToRelative(-0.057f, -0.697f, -0.057f, -1.563f, -0.057f, -2.655f)
                verticalLineTo(9.367f)
                curveToRelative(0.0f, -1.092f, 0.0f, -1.958f, 0.057f, -2.655f)
                curveToRelative(0.058f, -0.714f, 0.18f, -1.317f, 0.46f, -1.868f)
                arcToRelative(4.75f, 4.75f, 0.0f, false, true, 2.077f, -2.076f)
                curveToRelative(0.55f, -0.281f, 1.154f, -0.403f, 1.868f, -0.461f)
                curveToRelative(0.697f, -0.057f, 1.563f, -0.057f, 2.655f, -0.057f)
                moveTo(13.5f, 3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                horizontalLineTo(21.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(6.75f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                verticalLineTo(4.81f)
                lineToRelative(-6.97f, 6.97f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, true, -1.06f, -1.06f)
                lineToRelative(6.97f, -6.97f)
                horizontalLineToRelative(-4.94f)
                arcTo(0.75f, 0.75f, 0.0f, false, true, 13.5f, 3.0f)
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
                moveTo(5.25f, 4.0f)
                curveToRelative(0.0f, -0.966f, 0.784f, -1.75f, 1.75f, -1.75f)
                horizontalLineToRelative(10.0f)
                curveToRelative(0.966f, 0.0f, 1.75f, 0.784f, 1.75f, 1.75f)
                verticalLineToRelative(1.25f)
                horizontalLineTo(21.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineToRelative(-2.25f)
                verticalLineToRelative(2.5f)
                horizontalLineTo(21.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineToRelative(-2.25f)
                verticalLineToRelative(2.5f)
                horizontalLineTo(21.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineToRelative(-2.25f)
                verticalLineToRelative(2.5f)
                horizontalLineTo(21.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineToRelative(-2.25f)
                verticalLineTo(20.0f)
                arcTo(1.75f, 1.75f, 0.0f, false, true, 17.0f, 21.75f)
                horizontalLineTo(7.0f)
                arcTo(1.75f, 1.75f, 0.0f, false, true, 5.25f, 20.0f)
                verticalLineToRelative(-1.25f)
                horizontalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, -1.5f)
                horizontalLineToRelative(2.25f)
                verticalLineToRelative(-2.5f)
                horizontalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, -1.5f)
                horizontalLineToRelative(2.25f)
                verticalLineToRelative(-2.5f)
                horizontalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, -1.5f)
                horizontalLineToRelative(2.25f)
                verticalLineToRelative(-2.5f)
                horizontalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, -1.5f)
                horizontalLineToRelative(2.25f)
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
                moveTo(5.0f, 12.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 1.0f, -1.0f)
                horizontalLineToRelative(12.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 0.0f, 2.0f)
                horizontalLineTo(6.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, -1.0f, -1.0f)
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
                moveTo(19.978f, 4.251f)
                curveToRelative(0.141f, -0.013f, 0.272f, 0.1f, 0.272f, 0.255f)
                verticalLineToRelative(9.07f)
                arcToRelative(3.5f, 3.5f, 0.0f, false, false, -2.062f, -0.665f)
                curveToRelative(-1.977f, 0.0f, -3.563f, 1.621f, -3.563f, 3.6f)
                reflectiveCurveToRelative(1.586f, 3.6f, 3.563f, 3.6f)
                curveToRelative(1.976f, 0.0f, 3.562f, -1.622f, 3.562f, -3.6f)
                verticalLineTo(4.506f)
                curveToRelative(0.0f, -1.029f, -0.88f, -1.843f, -1.91f, -1.749f)
                lineToRelative(-10.375f, 0.956f)
                arcToRelative(1.753f, 1.753f, 0.0f, false, false, -1.59f, 1.748f)
                verticalLineToRelative(9.254f)
                arcToRelative(3.5f, 3.5f, 0.0f, false, false, -2.062f, -0.664f)
                curveToRelative(-1.977f, 0.0f, -3.563f, 1.621f, -3.563f, 3.6f)
                curveToRelative(0.0f, 1.978f, 1.586f, 3.599f, 3.563f, 3.599f)
                curveToRelative(1.976f, 0.0f, 3.562f, -1.62f, 3.562f, -3.6f)
                verticalLineTo(5.462f)
                curveToRelative(0.0f, -0.135f, 0.102f, -0.243f, 0.228f, -0.254f)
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
                moveTo(7.195f, 2.845f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -1.467f, 0.0f)
                curveToRelative(-0.232f, 1.096f, -0.55f, 1.835f, -0.99f, 2.361f)
                curveToRelative(-0.429f, 0.516f, -1.029f, 0.893f, -1.95f, 1.166f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, 1.438f)
                curveToRelative(0.885f, 0.262f, 1.48f, 0.617f, 1.916f, 1.125f)
                curveToRelative(0.444f, 0.516f, 0.782f, 1.26f, 1.024f, 2.402f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.467f, 0.0f)
                curveToRelative(0.242f, -1.143f, 0.58f, -1.886f, 1.024f, -2.402f)
                curveToRelative(0.436f, -0.508f, 1.03f, -0.863f, 1.917f, -1.125f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, -1.438f)
                curveToRelative(-0.886f, -0.262f, -1.481f, -0.617f, -1.917f, -1.125f)
                curveToRelative(-0.444f, -0.516f, -0.782f, -1.26f, -1.024f, -2.402f)
                moveToRelative(8.303f, 3.251f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -1.458f, 0.0f)
                curveToRelative(-0.554f, 2.292f, -1.141f, 3.674f, -1.972f, 4.638f)
                curveToRelative(-0.82f, 0.952f, -1.947f, 1.576f, -3.77f, 2.192f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, 1.421f)
                curveToRelative(1.904f, 0.643f, 3.046f, 1.322f, 3.852f, 2.292f)
                curveToRelative(0.819f, 0.986f, 1.362f, 2.355f, 1.89f, 4.537f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.458f, 0.0f)
                curveToRelative(0.554f, -2.291f, 1.142f, -3.673f, 1.972f, -4.637f)
                curveToRelative(0.82f, -0.952f, 1.947f, -1.576f, 3.77f, -2.192f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, -1.421f)
                curveToRelative(-1.907f, -0.644f, -3.047f, -1.32f, -3.852f, -2.29f)
                curveToRelative(-0.818f, -0.984f, -1.36f, -2.352f, -1.89f, -4.54f)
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
                moveTo(8.0f, 5.75f)
                arcTo(1.75f, 1.75f, 0.0f, false, false, 6.25f, 7.5f)
                verticalLineToRelative(10.0f)
                curveToRelative(0.0f, 0.966f, 0.784f, 1.75f, 1.75f, 1.75f)
                horizontalLineToRelative(1.0f)
                arcToRelative(1.75f, 1.75f, 0.0f, false, false, 1.75f, -1.75f)
                verticalLineToRelative(-10.0f)
                arcTo(1.75f, 1.75f, 0.0f, false, false, 9.0f, 5.75f)
                close()
                moveToRelative(6.5f, 0.0f)
                arcToRelative(1.75f, 1.75f, 0.0f, false, false, -1.75f, 1.75f)
                verticalLineToRelative(10.0f)
                curveToRelative(0.0f, 0.966f, 0.784f, 1.75f, 1.75f, 1.75f)
                horizontalLineToRelative(1.0f)
                arcToRelative(1.75f, 1.75f, 0.0f, false, false, 1.75f, -1.75f)
                verticalLineToRelative(-10.0f)
                arcToRelative(1.75f, 1.75f, 0.0f, false, false, -1.75f, -1.75f)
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
            path(fill = SolidColor(Color.Black)) {
                moveToRelative(12.503f, 7.01f)
                lineToRelative(-0.066f, -0.04f)
                curveToRelative(-0.748f, -0.455f, -1.406f, -0.856f, -1.97f, -1.058f)
                arcToRelative(2.4f, 2.4f, 0.0f, false, false, -0.976f, -0.157f)
                arcToRelative(1.8f, 1.8f, 0.0f, false, false, -0.963f, 0.37f)
                curveToRelative(-0.579f, 0.434f, -0.829f, 1.073f, -0.966f, 1.78f)
                curveToRelative(-0.133f, 0.685f, -0.184f, 1.577f, -0.247f, 2.663f)
                lineToRelative(-0.003f, 0.056f)
                curveToRelative(-0.038f, 0.65f, -0.062f, 1.293f, -0.062f, 1.876f)
                reflectiveCurveToRelative(0.024f, 1.227f, 0.062f, 1.877f)
                lineToRelative(0.003f, 0.055f)
                curveToRelative(0.063f, 1.086f, 0.114f, 1.978f, 0.247f, 2.662f)
                curveToRelative(0.137f, 0.708f, 0.387f, 1.346f, 0.966f, 1.781f)
                curveToRelative(0.286f, 0.215f, 0.607f, 0.343f, 0.963f, 0.37f)
                curveToRelative(0.342f, 0.025f, 0.67f, -0.047f, 0.976f, -0.157f)
                curveToRelative(0.564f, -0.202f, 1.222f, -0.603f, 1.97f, -1.057f)
                lineToRelative(0.066f, -0.04f)
                curveToRelative(0.426f, -0.26f, 0.844f, -0.527f, 1.217f, -0.79f)
                arcToRelative(24.0f, 24.0f, 0.0f, false, false, 1.335f, -1.022f)
                lineToRelative(0.05f, -0.041f)
                curveToRelative(0.764f, -0.623f, 1.412f, -1.152f, 1.86f, -1.672f)
                curveToRelative(0.488f, -0.57f, 0.785f, -1.182f, 0.785f, -1.966f)
                reflectiveCurveToRelative(-0.297f, -1.397f, -0.786f, -1.966f)
                curveToRelative(-0.447f, -0.52f, -1.095f, -1.05f, -1.858f, -1.672f)
                lineToRelative(-0.05f, -0.041f)
                curveToRelative(-0.454f, -0.37f, -0.91f, -0.724f, -1.336f, -1.022f)
                arcToRelative(23.0f, 23.0f, 0.0f, false, false, -1.217f, -0.79f)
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
                moveTo(12.0f, 2.25f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(9.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                verticalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.543f, 5.812f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, -0.992f, -1.124f)
                arcTo(9.73f, 9.73f, 0.0f, false, false, 2.25f, 12.0f)
                curveToRelative(0.0f, 5.385f, 4.365f, 9.75f, 9.75f, 9.75f)
                reflectiveCurveToRelative(9.75f, -4.365f, 9.75f, -9.75f)
                arcToRelative(9.73f, 9.73f, 0.0f, false, false, -3.3f, -7.312f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -0.993f, 1.124f)
                arcToRelative(8.25f, 8.25f, 0.0f, true, true, -10.914f, 0.0f)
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
                moveTo(14.102f, 2.664f)
                curveToRelative(0.628f, -0.416f, 1.692f, -0.713f, 2.495f, 0.09f)
                lineToRelative(4.647f, 4.648f)
                curveToRelative(0.806f, 0.804f, 0.508f, 1.868f, 0.091f, 2.495f)
                arcToRelative(2.95f, 2.95f, 0.0f, false, true, -0.863f, 0.85f)
                curveToRelative(-0.334f, 0.213f, -0.756f, 0.374f, -1.211f, 0.35f)
                arcToRelative(9.0f, 9.0f, 0.0f, false, true, -0.658f, -0.071f)
                lineToRelative(-0.068f, -0.01f)
                arcToRelative(9.0f, 9.0f, 0.0f, false, false, -0.707f, -0.073f)
                curveToRelative(-0.504f, -0.025f, -0.698f, 0.06f, -0.76f, 0.12f)
                lineToRelative(-2.49f, 2.491f)
                curveToRelative(-0.08f, 0.08f, -0.18f, 0.258f, -0.256f, 0.6f)
                curveToRelative(-0.073f, 0.33f, -0.105f, 0.736f, -0.113f, 1.186f)
                curveToRelative(-0.007f, 0.432f, 0.008f, 0.874f, 0.024f, 1.3f)
                lineToRelative(0.001f, 0.047f)
                curveToRelative(0.015f, 0.423f, 0.03f, 0.855f, 0.009f, 1.194f)
                curveToRelative(-0.065f, 1.031f, -0.868f, 1.79f, -1.658f, 2.141f)
                curveToRelative(-0.79f, 0.35f, -1.917f, 0.437f, -2.7f, -0.347f)
                lineToRelative(-2.25f, -2.25f)
                lineTo(3.53f, 21.53f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, true, -1.06f, -1.06f)
                lineToRelative(4.104f, -4.105f)
                lineToRelative(-2.25f, -2.25f)
                curveToRelative(-0.783f, -0.784f, -0.697f, -1.91f, -0.346f, -2.7f)
                curveToRelative(0.35f, -0.79f, 1.11f, -1.593f, 2.14f, -1.658f)
                curveToRelative(0.34f, -0.021f, 0.772f, -0.006f, 1.195f, 0.009f)
                lineToRelative(0.047f, 0.001f)
                curveToRelative(0.426f, 0.015f, 0.868f, 0.031f, 1.3f, 0.024f)
                curveToRelative(0.45f, -0.008f, 0.856f, -0.04f, 1.186f, -0.113f)
                curveToRelative(0.342f, -0.076f, 0.52f, -0.177f, 0.6f, -0.257f)
                lineToRelative(2.49f, -2.49f)
                curveToRelative(0.061f, -0.061f, 0.146f, -0.256f, 0.12f, -0.76f)
                arcToRelative(9.0f, 9.0f, 0.0f, false, false, -0.073f, -0.707f)
                lineToRelative(-0.009f, -0.068f)
                arcToRelative(9.0f, 9.0f, 0.0f, false, true, -0.071f, -0.658f)
                curveToRelative(-0.025f, -0.455f, 0.136f, -0.877f, 0.348f, -1.211f)
                curveToRelative(0.216f, -0.34f, 0.515f, -0.64f, 0.851f, -0.863f)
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(21.074f, 12.154f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.672f, 0.82f)
                curveToRelative(-0.49f, 4.93f, -4.658f, 8.776f, -9.724f, 8.776f)
                curveToRelative(-2.724f, 0.0f, -5.364f, -0.933f, -7.238f, -2.68f)
                lineTo(3.0f, 20.85f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -0.75f, -0.75f)
                verticalLineToRelative(-3.96f)
                curveToRelative(0.0f, -0.714f, 0.58f, -1.29f, 1.291f, -1.29f)
                horizontalLineToRelative(3.97f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                lineToRelative(-2.413f, 2.407f)
                curveToRelative(1.558f, 1.433f, 3.78f, 2.243f, 6.174f, 2.243f)
                curveToRelative(4.29f, 0.0f, 7.817f, -3.258f, 8.232f, -7.424f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.82f, -0.672f)
                moveToRelative(-18.82f, -1.128f)
                curveToRelative(0.49f, -4.93f, 4.658f, -8.776f, 9.724f, -8.776f)
                curveToRelative(2.724f, 0.0f, 5.364f, 0.933f, 7.238f, 2.68f)
                lineTo(21.0f, 3.15f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(3.96f)
                curveToRelative(0.0f, 0.714f, -0.58f, 1.29f, -1.291f, 1.29f)
                horizontalLineToRelative(-3.97f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -0.75f, -0.75f)
                lineToRelative(2.413f, -2.408f)
                curveToRelative(-1.558f, -1.432f, -3.78f, -2.242f, -6.174f, -2.242f)
                curveToRelative(-4.29f, 0.0f, -7.817f, 3.258f, -8.232f, 7.424f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, true, -1.492f, -0.148f)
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
                moveTo(2.25f, 12.0f)
                curveToRelative(0.0f, -5.385f, 4.365f, -9.75f, 9.75f, -9.75f)
                reflectiveCurveToRelative(9.75f, 4.365f, 9.75f, 9.75f)
                reflectiveCurveToRelative(-4.365f, 9.75f, -9.75f, 9.75f)
                reflectiveCurveTo(2.25f, 17.385f, 2.25f, 12.0f)
                moveToRelative(10.5f, -6.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -1.5f, 0.0f)
                verticalLineToRelative(6.0f)
                curveToRelative(0.0f, 0.414f, 0.336f, 0.75f, 0.75f, 0.75f)
                horizontalLineToRelative(4.5f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, -1.5f)
                horizontalLineToRelative(-3.75f)
                close()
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
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.5f, 3.25f)
                arcToRelative(8.25f, 8.25f, 0.0f, true, false, 5.265f, 14.602f)
                lineToRelative(2.678f, 2.678f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.06f, -1.06f)
                lineToRelative(-2.675f, -2.676f)
                arcTo(8.25f, 8.25f, 0.0f, false, false, 11.5f, 3.25f)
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
                moveTo(10.292f, 2.396f)
                curveToRelative(0.124f, 0.124f, 0.206f, 0.254f, 0.258f, 0.35f)
                curveToRelative(0.079f, 0.145f, 0.138f, 0.3f, 0.185f, 0.44f)
                curveToRelative(0.09f, 0.268f, 0.182f, 0.625f, 0.287f, 1.032f)
                lineToRelative(3.68f, 14.24f)
                lineTo(16.31f, 12.4f)
                lineToRelative(0.013f, -0.05f)
                lineToRelative(0.003f, -0.011f)
                curveToRelative(0.044f, -0.17f, 0.117f, -0.454f, 0.283f, -0.693f)
                arcToRelative(1.5f, 1.5f, 0.0f, false, true, 0.599f, -0.509f)
                curveToRelative(0.191f, -0.09f, 0.369f, -0.117f, 0.5f, -0.127f)
                curveToRelative(0.105f, -0.01f, 0.22f, -0.009f, 0.308f, -0.009f)
                horizontalLineTo(21.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 0.0f, 2.0f)
                horizontalLineToRelative(-2.78f)
                lineToRelative(-1.804f, 6.795f)
                curveToRelative(-0.108f, 0.406f, -0.202f, 0.762f, -0.294f, 1.03f)
                arcToRelative(3.0f, 3.0f, 0.0f, false, true, -0.188f, 0.44f)
                arcToRelative(1.4f, 1.4f, 0.0f, false, true, -0.454f, 0.501f)
                arcToRelative(1.44f, 1.44f, 0.0f, false, true, -1.58f, -0.006f)
                arcToRelative(1.4f, 1.4f, 0.0f, false, true, -0.45f, -0.505f)
                arcToRelative(3.0f, 3.0f, 0.0f, false, true, -0.185f, -0.441f)
                curveToRelative(-0.09f, -0.268f, -0.182f, -0.625f, -0.287f, -1.032f)
                lineToRelative(-3.68f, -14.24f)
                lineTo(7.69f, 11.6f)
                lineToRelative(-0.013f, 0.05f)
                lineToRelative(-0.003f, 0.011f)
                curveToRelative(-0.044f, 0.17f, -0.118f, 0.454f, -0.283f, 0.693f)
                arcToRelative(1.5f, 1.5f, 0.0f, false, true, -0.599f, 0.509f)
                curveToRelative(-0.191f, 0.09f, -0.369f, 0.117f, -0.5f, 0.127f)
                curveToRelative(-0.105f, 0.01f, -0.22f, 0.009f, -0.308f, 0.009f)
                horizontalLineTo(3.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 0.0f, -2.0f)
                horizontalLineToRelative(2.78f)
                lineToRelative(1.804f, -6.796f)
                curveToRelative(0.108f, -0.405f, 0.202f, -0.762f, 0.294f, -1.028f)
                curveToRelative(0.048f, -0.14f, 0.108f, -0.295f, 0.188f, -0.44f)
                arcToRelative(1.4f, 1.4f, 0.0f, false, true, 0.454f, -0.502f)
                arcToRelative(1.435f, 1.435f, 0.0f, false, true, 1.772f, 0.162f)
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
                moveTo(19.5f, 2.25f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(18.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                verticalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                moveTo(3.75f, 5.08f)
                curveToRelative(0.0f, -1.467f, 1.697f, -2.283f, 2.843f, -1.366f)
                lineToRelative(8.65f, 6.92f)
                arcToRelative(1.75f, 1.75f, 0.0f, false, true, 0.0f, 2.733f)
                lineToRelative(-8.65f, 6.919f)
                curveToRelative(-1.146f, 0.917f, -2.843f, 0.1f, -2.843f, -1.367f)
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
                moveTo(4.5f, 2.25f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(18.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.5f, 0.0f)
                verticalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                moveToRelative(12.907f, 1.464f)
                curveToRelative(1.146f, -0.917f, 2.843f, -0.1f, 2.843f, 1.367f)
                verticalLineToRelative(13.838f)
                curveToRelative(0.0f, 1.468f, -1.697f, 2.284f, -2.843f, 1.367f)
                lineToRelative(-8.65f, -6.92f)
                arcToRelative(1.75f, 1.75f, 0.0f, false, true, 0.0f, -2.732f)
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
                moveTo(12.0f, 3.032f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(3.715f)
                curveToRelative(0.428f, -0.109f, 0.867f, -0.296f, 1.371f, -0.51f)
                quadToRelative(0.219f, -0.094f, 0.455f, -0.192f)
                curveToRelative(0.952f, -0.395f, 2.122f, -0.801f, 3.441f, -0.374f)
                curveToRelative(1.37f, 0.444f, 2.474f, 1.472f, 3.203f, 3.157f)
                curveToRelative(0.718f, 1.66f, 1.081f, 3.97f, 1.024f, 7.062f)
                curveToRelative(-0.023f, 1.255f, -0.34f, 3.057f, -1.996f, 3.78f)
                curveToRelative(-1.789f, 0.782f, -3.198f, -0.024f, -4.296f, -0.774f)
                quadToRelative(-0.253f, -0.174f, -0.483f, -0.337f)
                curveToRelative(-0.376f, -0.265f, -0.72f, -0.507f, -1.089f, -0.714f)
                curveToRelative(-0.499f, -0.28f, -0.957f, -0.44f, -1.431f, -0.44f)
                horizontalLineTo(11.05f)
                curveToRelative(-0.475f, 0.0f, -0.935f, 0.16f, -1.435f, 0.44f)
                curveToRelative(-0.37f, 0.207f, -0.716f, 0.45f, -1.094f, 0.716f)
                quadToRelative(-0.229f, 0.162f, -0.48f, 0.334f)
                curveToRelative(-1.097f, 0.748f, -2.506f, 1.555f, -4.29f, 0.776f)
                curveToRelative(-1.656f, -0.724f, -1.973f, -2.526f, -1.996f, -3.78f)
                curveToRelative(-0.057f, -3.093f, 0.306f, -5.403f, 1.024f, -7.063f)
                curveToRelative(0.73f, -1.685f, 1.833f, -2.713f, 3.203f, -3.157f)
                curveToRelative(1.32f, -0.427f, 2.489f, -0.02f, 3.441f, 0.374f)
                quadToRelative(0.237f, 0.098f, 0.455f, 0.192f)
                curveToRelative(0.504f, 0.214f, 0.943f, 0.401f, 1.371f, 0.51f)
                verticalLineTo(3.782f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                moveTo(8.25f, 11.5f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -1.5f, 0.0f)
                verticalLineToRelative(0.75f)
                horizontalLineTo(6.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, 1.5f)
                horizontalLineToRelative(0.75f)
                verticalLineToRelative(0.75f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.5f, 0.0f)
                verticalLineToRelative(-0.75f)
                horizontalLineTo(9.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, -1.5f)
                horizontalLineToRelative(-0.75f)
                close()
                moveToRelative(6.624f, 0.75f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, 1.5f)
                horizontalLineToRelative(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, -1.5f)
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
                moveTo(14.908f, 2.392f)
                curveToRelative(0.583f, -0.19f, 1.21f, -0.19f, 1.793f, 0.0f)
                curveToRelative(0.377f, 0.123f, 0.693f, 0.338f, 1.003f, 0.6f)
                curveToRelative(0.297f, 0.253f, 0.635f, 0.59f, 1.042f, 0.998f)
                lineToRelative(1.259f, 1.259f)
                curveToRelative(0.41f, 0.409f, 0.748f, 0.748f, 1.002f, 1.047f)
                curveToRelative(0.263f, 0.31f, 0.478f, 0.626f, 0.601f, 1.004f)
                curveToRelative(0.19f, 0.583f, 0.19f, 1.21f, 0.0f, 1.792f)
                curveToRelative(-0.123f, 0.378f, -0.338f, 0.693f, -0.6f, 1.003f)
                curveToRelative(-0.254f, 0.3f, -0.593f, 0.638f, -1.002f, 1.047f)
                lineToRelative(-8.864f, 8.864f)
                curveToRelative(-0.409f, 0.409f, -0.748f, 0.748f, -1.046f, 1.001f)
                curveToRelative(-0.31f, 0.263f, -0.626f, 0.478f, -1.004f, 0.6f)
                curveToRelative(-0.582f, 0.19f, -1.21f, 0.19f, -1.792f, 0.001f)
                curveToRelative(-0.378f, -0.123f, -0.694f, -0.338f, -1.004f, -0.6f)
                curveToRelative(-0.299f, -0.255f, -0.638f, -0.594f, -1.047f, -1.003f)
                lineToRelative(-1.26f, -1.259f)
                curveToRelative(-0.406f, -0.407f, -0.744f, -0.744f, -0.997f, -1.042f)
                curveToRelative(-0.262f, -0.31f, -0.477f, -0.626f, -0.6f, -1.003f)
                arcToRelative(2.9f, 2.9f, 0.0f, false, true, 0.0f, -1.793f)
                curveToRelative(0.123f, -0.377f, 0.338f, -0.694f, 0.6f, -1.003f)
                curveToRelative(0.254f, -0.3f, 0.593f, -0.638f, 1.002f, -1.047f)
                lineToRelative(8.864f, -8.864f)
                curveToRelative(0.409f, -0.409f, 0.748f, -0.748f, 1.047f, -1.001f)
                curveToRelative(0.31f, -0.263f, 0.626f, -0.478f, 1.003f, -0.601f)
                moveTo(6.974f, 12.0f)
                lineToRelative(-1.061f, 1.06f)
                lineToRelative(1.753f, 1.753f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.06f, -1.06f)
                close()
                moveToRelative(4.796f, -1.291f)
                lineToRelative(-1.753f, -1.753f)
                lineToRelative(-1.06f, 1.061f)
                lineToRelative(1.752f, 1.753f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, 1.06f, -1.061f)
                moveToRelative(1.29f, -4.796f)
                lineTo(12.0f, 6.973f)
                lineToRelative(1.752f, 1.753f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, 1.06f, -1.06f)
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
                moveTo(7.58f, 19.905f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 1.31f, -0.532f)
                arcTo(8.0f, 8.0f, 0.0f, false, false, 12.0f, 20.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 0.0f, 2.0f)
                arcToRelative(10.0f, 10.0f, 0.0f, false, true, -3.89f, -0.785f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, -0.53f, -1.31f)
                moveToRelative(10.077f, -2.248f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 1.414f, 1.414f)
                arcToRelative(10.0f, 10.0f, 0.0f, false, true, -3.181f, 2.144f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, -0.78f, -1.842f)
                arcToRelative(8.0f, 8.0f, 0.0f, false, false, 2.547f, -1.716f)
                moveTo(3.317f, 14.58f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 1.31f, 0.531f)
                curveToRelative(0.405f, 0.958f, 0.99f, 1.822f, 1.716f, 2.547f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, -1.414f, 1.414f)
                arcToRelative(10.0f, 10.0f, 0.0f, false, true, -2.144f, -3.181f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 0.531f, -1.31f)
                moveTo(20.0f, 12.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 2.0f, 0.0f)
                arcToRelative(10.0f, 10.0f, 0.0f, false, true, -0.785f, 3.89f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, -1.842f, -0.78f)
                arcTo(8.0f, 8.0f, 0.0f, false, false, 20.0f, 12.0f)
                moveTo(2.0f, 12.0f)
                curveToRelative(0.0f, -1.377f, 0.28f, -2.693f, 0.785f, -3.89f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 1.842f, 0.78f)
                arcTo(8.0f, 8.0f, 0.0f, false, false, 4.0f, 12.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, -2.0f, 0.0f)
                moveToRelative(15.657f, -7.071f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 1.414f, 0.0f)
                arcToRelative(10.0f, 10.0f, 0.0f, false, true, 2.144f, 3.181f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, -1.842f, 0.78f)
                arcToRelative(8.0f, 8.0f, 0.0f, false, false, -1.716f, -2.547f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 0.0f, -1.414f)
                moveTo(8.11f, 2.785f)
                arcToRelative(1.0f, 1.0f, 0.0f, false, true, 0.78f, 1.842f)
                arcToRelative(8.0f, 8.0f, 0.0f, false, false, -2.547f, 1.716f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, -1.414f, -1.414f)
                arcTo(10.0f, 10.0f, 0.0f, false, true, 8.11f, 2.785f)
                moveTo(12.0f, 2.0f)
                arcToRelative(10.0f, 10.0f, 0.0f, false, true, 3.89f, 0.785f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, -0.78f, 1.842f)
                arcTo(8.0f, 8.0f, 0.0f, false, false, 12.0f, 4.0f)
                arcToRelative(1.0f, 1.0f, 0.0f, true, true, 0.0f, -2.0f)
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
                moveTo(8.0f, 6.25f)
                arcToRelative(5.75f, 5.75f, 0.0f, true, false, 0.0f, 11.5f)
                horizontalLineToRelative(8.0f)
                arcToRelative(5.75f, 5.75f, 0.0f, false, false, 0.0f, -11.5f)
                close()
                moveTo(12.75f, 12.0f)
                arcToRelative(3.25f, 3.25f, 0.0f, true, true, 6.5f, 0.0f)
                arcToRelative(3.25f, 3.25f, 0.0f, false, true, -6.5f, 0.0f)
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
                moveTo(9.25f, 8.5f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                horizontalLineToRelative(11.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineTo(10.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -0.75f, -0.75f)
                moveToRelative(-7.0f, 7.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                horizontalLineToRelative(11.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -0.75f, -0.75f)
                moveTo(5.0f, 5.75f)
                arcToRelative(2.75f, 2.75f, 0.0f, true, false, 0.0f, 5.5f)
                arcToRelative(2.75f, 2.75f, 0.0f, false, false, 0.0f, -5.5f)
                moveToRelative(14.0f, 7.0f)
                arcToRelative(2.75f, 2.75f, 0.0f, true, false, 0.0f, 5.5f)
                arcToRelative(2.75f, 2.75f, 0.0f, false, false, 0.0f, -5.5f)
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
                moveTo(10.75f, 12.0f)
                arcToRelative(1.25f, 1.25f, 0.0f, true, true, 2.5f, 0.0f)
                arcToRelative(1.25f, 1.25f, 0.0f, false, true, -2.5f, 0.0f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(1.943f, 10.153f)
                curveTo(3.458f, 8.074f, 6.918f, 4.25f, 12.0f, 4.25f)
                reflectiveCurveToRelative(8.542f, 3.824f, 10.057f, 5.903f)
                lineToRelative(0.023f, 0.031f)
                curveToRelative(0.258f, 0.355f, 0.468f, 0.643f, 0.598f, 1.142f)
                curveToRelative(0.055f, 0.212f, 0.072f, 0.464f, 0.072f, 0.674f)
                reflectiveCurveToRelative(-0.017f, 0.462f, -0.072f, 0.674f)
                curveToRelative(-0.13f, 0.5f, -0.34f, 0.787f, -0.598f, 1.142f)
                lineToRelative(-0.023f, 0.031f)
                curveTo(20.542f, 15.926f, 17.082f, 19.75f, 12.0f, 19.75f)
                reflectiveCurveToRelative(-8.542f, -3.824f, -10.057f, -5.903f)
                lineToRelative(-0.023f, -0.031f)
                curveToRelative(-0.258f, -0.355f, -0.468f, -0.643f, -0.598f, -1.142f)
                arcTo(2.8f, 2.8f, 0.0f, false, true, 1.25f, 12.0f)
                curveToRelative(0.0f, -0.21f, 0.017f, -0.462f, 0.072f, -0.674f)
                curveToRelative(0.13f, -0.5f, 0.34f, -0.787f, 0.598f, -1.142f)
                close()
                moveTo(9.25f, 12.0f)
                arcToRelative(2.75f, 2.75f, 0.0f, true, false, 5.5f, 0.0f)
                arcToRelative(2.75f, 2.75f, 0.0f, false, false, -5.5f, 0.0f)
                moveToRelative(1.5f, 0.0f)
                arcToRelative(1.25f, 1.25f, 0.0f, true, true, 2.5f, 0.0f)
                arcToRelative(1.25f, 1.25f, 0.0f, false, true, -2.5f, 0.0f)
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
                moveTo(21.53f, 2.47f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -1.06f, 0.0f)
                lineToRelative(-3.227f, 3.227f)
                curveTo(15.762f, 4.847f, 14.007f, 4.25f, 12.0f, 4.25f)
                curveToRelative(-5.082f, 0.0f, -8.542f, 3.824f, -10.057f, 5.903f)
                lineToRelative(-0.023f, 0.031f)
                curveToRelative(-0.258f, 0.355f, -0.468f, 0.643f, -0.598f, 1.142f)
                arcTo(2.8f, 2.8f, 0.0f, false, false, 1.25f, 12.0f)
                curveToRelative(0.0f, 0.21f, 0.017f, 0.462f, 0.072f, 0.674f)
                curveToRelative(0.13f, 0.5f, 0.34f, 0.787f, 0.598f, 1.142f)
                lineToRelative(0.023f, 0.031f)
                curveToRelative(0.734f, 1.007f, 1.924f, 2.423f, 3.533f, 3.616f)
                lineTo(2.47f, 20.47f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, false, 1.06f, 1.06f)
                lineToRelative(3.227f, -3.227f)
                curveToRelative(1.481f, 0.85f, 3.236f, 1.447f, 5.243f, 1.447f)
                curveToRelative(5.082f, 0.0f, 8.542f, -3.824f, 10.057f, -5.903f)
                lineToRelative(0.023f, -0.031f)
                curveToRelative(0.258f, -0.355f, 0.468f, -0.643f, 0.598f, -1.142f)
                arcTo(2.8f, 2.8f, 0.0f, false, false, 22.75f, 12.0f)
                curveToRelative(0.0f, -0.21f, -0.017f, -0.462f, -0.072f, -0.674f)
                curveToRelative(-0.13f, -0.5f, -0.34f, -0.787f, -0.598f, -1.142f)
                lineToRelative(-0.023f, -0.031f)
                curveToRelative(-0.734f, -1.007f, -1.924f, -2.423f, -3.533f, -3.616f)
                lineTo(21.53f, 3.53f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, -1.06f)
                moveToRelative(-8.19f, 7.128f)
                lineToRelative(-3.742f, 3.743f)
                arcToRelative(2.75f, 2.75f, 0.0f, false, true, 3.742f, -3.742f)
                moveTo(14.75f, 12.0f)
                arcToRelative(2.75f, 2.75f, 0.0f, false, true, -4.09f, 2.402f)
                lineToRelative(3.742f, -3.743f)
                curveToRelative(0.222f, 0.397f, 0.348f, 0.854f, 0.348f, 1.341f)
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
                moveTo(12.0f, 2.25f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, true, -1.5f, 0.0f)
                verticalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                moveToRelative(0.0f, 16.004f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, 0.75f)
                verticalLineToRelative(2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, true, -1.5f, 0.0f)
                verticalLineToRelative(-2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                moveTo(2.25f, 12.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                horizontalLineToRelative(2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.5f)
                horizontalLineTo(3.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -0.75f, -0.75f)
                moveToRelative(16.0f, 0.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.75f, -0.75f)
                horizontalLineToRelative(2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, true, 0.0f, 1.5f)
                horizontalLineToRelative(-2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -0.75f, -0.75f)
                moveToRelative(1.28f, -7.53f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.06f)
                lineToRelative(-2.0f, 2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, true, -1.06f, -1.06f)
                lineToRelative(2.0f, -2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.06f, 0.0f)
                moveToRelative(-15.06f, 0.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.06f, 0.0f)
                lineToRelative(2.0f, 2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.06f, 1.06f)
                lineToRelative(-2.0f, -2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, -1.06f)
                moveToRelative(3.06f, 12.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, 1.06f)
                lineToRelative(-2.0f, 2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.06f, -1.06f)
                lineToRelative(2.0f, -2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.06f, 0.0f)
                moveToRelative(8.94f, 0.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 1.06f, 0.0f)
                lineToRelative(2.0f, 2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, true, true, -1.06f, 1.06f)
                lineToRelative(-2.0f, -2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, 0.0f, -1.06f)
                moveTo(12.0f, 7.25f)
                arcToRelative(4.75f, 4.75f, 0.0f, true, false, 0.0f, 9.5f)
                arcToRelative(4.75f, 4.75f, 0.0f, false, false, 0.0f, -9.5f)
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
                moveTo(3.25f, 11.5f)
                arcToRelative(8.25f, 8.25f, 0.0f, true, true, 14.578f, 5.294f)
                lineToRelative(2.675f, 2.676f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, true, -1.06f, 1.06f)
                lineToRelative(-2.678f, -2.678f)
                arcTo(8.25f, 8.25f, 0.0f, false, true, 3.25f, 11.5f)
                moveToRelative(9.0f, -2.0f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, -1.5f, 0.0f)
                verticalLineToRelative(1.25f)
                horizontalLineTo(9.5f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, 1.5f)
                horizontalLineToRelative(1.25f)
                verticalLineToRelative(1.25f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 1.5f, 0.0f)
                verticalLineToRelative(-1.25f)
                horizontalLineToRelative(1.25f)
                arcToRelative(0.75f, 0.75f, 0.0f, false, false, 0.0f, -1.5f)
                horizontalLineToRelative(-1.25f)
                close()
            }
        }.build()
    }

}
