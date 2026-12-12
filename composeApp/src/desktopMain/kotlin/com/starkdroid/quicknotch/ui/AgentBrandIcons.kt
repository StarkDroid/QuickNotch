@file:Suppress("LargeClass", "MaxLineLength")

package com.starkdroid.quicknotch.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Agent brand marks, vendored as filled [ImageVector] paths so the tiles and
 * the collapsed ring show each agent's real logo. Path data follows the
 * Simple Icons set (CC0-1.0; the OpenAI mark is from simple-icons v13, its
 * last release before the brand was withdrawn upstream). Icon tints
 * recolour the black fill to the agent accent.
 */
internal object AgentBrandIcons {
    val BrandAnthropic: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "BrandAnthropic",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = SolidColor(Color.Black), stroke = null) {
                moveTo(17.304f, 3.541f)
                horizontalLineTo(13.632f)
                lineTo(20.328f, 20.459f)
                horizontalLineTo(24.0f)
                close()
                moveTo(6.696f, 3.541f)
                lineTo(0.0f, 20.459f)
                horizontalLineTo(3.744f)
                lineTo(5.114f, 16.906f)
                horizontalLineTo(12.119f)
                lineTo(13.488f, 20.459f)
                horizontalLineTo(17.232f)
                lineTo(10.536f, 3.541f)
                close()
                moveTo(6.325f, 13.764f)
                lineTo(8.616f, 7.819f)
                lineTo(10.907f, 13.764f)
                close()
            }
        }.build()
    }

    val BrandOpenAi: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "BrandOpenAi",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = SolidColor(Color.Black), stroke = null) {
                moveTo(22.282f, 9.821f)
                arcTo(5.985f, 5.985f, 0.0f, false, false, 21.766f, 4.91f)
                arcTo(6.046f, 6.046f, 0.0f, false, false, 15.256f, 2.01f)
                arcTo(6.065f, 6.065f, 0.0f, false, false, 4.981f, 4.182f)
                arcTo(5.985f, 5.985f, 0.0f, false, false, 0.983f, 7.082f)
                arcTo(6.046f, 6.046f, 0.0f, false, false, 1.726f, 14.178f)
                arcTo(5.98f, 5.98f, 0.0f, false, false, 2.237f, 19.089f)
                arcTo(6.051f, 6.051f, 0.0f, false, false, 8.751f, 21.989f)
                arcTo(5.985f, 5.985f, 0.0f, false, false, 13.26f, 24.0f)
                arcTo(6.056f, 6.056f, 0.0f, false, false, 19.032f, 19.794f)
                arcTo(5.989f, 5.989f, 0.0f, false, false, 23.029f, 16.894f)
                arcTo(6.056f, 6.056f, 0.0f, false, false, 22.282f, 9.821f)
                close()
                moveTo(13.26f, 22.429f)
                arcTo(4.476f, 4.476f, 0.0f, false, true, 10.383f, 21.388f)
                lineTo(10.525f, 21.308f)
                lineTo(15.304f, 18.55f)
                arcTo(0.795f, 0.795f, 0.0f, false, false, 15.696f, 17.869f)
                verticalLineTo(11.132f)
                lineTo(17.716f, 12.3f)
                arcTo(0.071f, 0.071f, 0.0f, false, true, 17.754f, 12.352f)
                verticalLineTo(17.935f)
                arcTo(4.504f, 4.504f, 0.0f, false, true, 13.26f, 22.429f)
                close()
                moveTo(3.599f, 18.304f)
                arcTo(4.471f, 4.471f, 0.0f, false, true, 3.065f, 15.29f)
                lineTo(3.207f, 15.375f)
                lineTo(7.99f, 18.134f)
                arcTo(0.771f, 0.771f, 0.0f, false, false, 8.77f, 18.134f)
                lineTo(14.613f, 14.765f)
                verticalLineTo(17.097f)
                arcTo(0.08f, 0.08f, 0.0f, false, true, 14.58f, 17.159f)
                lineTo(9.74f, 19.95f)
                arcTo(4.499f, 4.499f, 0.0f, false, true, 3.599f, 18.304f)
                close()
                moveTo(2.341f, 7.896f)
                arcTo(4.485f, 4.485f, 0.0f, false, true, 4.706f, 5.923f)
                verticalLineTo(11.6f)
                arcTo(0.766f, 0.766f, 0.0f, false, false, 5.094f, 12.277f)
                lineTo(10.909f, 15.631f)
                lineTo(8.889f, 16.799f)
                arcTo(0.076f, 0.076f, 0.0f, false, true, 8.818f, 16.799f)
                lineTo(3.987f, 14.013f)
                arcTo(4.504f, 4.504f, 0.0f, false, true, 2.341f, 7.872f)
                close()
                moveTo(18.937f, 11.751f)
                lineTo(13.104f, 8.364f)
                lineTo(15.119f, 7.2f)
                arcTo(0.076f, 0.076f, 0.0f, false, true, 15.19f, 7.2f)
                lineTo(20.02f, 9.991f)
                arcTo(4.494f, 4.494f, 0.0f, false, true, 19.344f, 18.096f)
                verticalLineTo(12.418f)
                arcTo(0.79f, 0.79f, 0.0f, false, false, 18.937f, 11.751f)
                close()
                moveTo(20.948f, 8.728f)
                lineTo(20.806f, 8.643f)
                lineTo(16.032f, 5.861f)
                arcTo(0.776f, 0.776f, 0.0f, false, false, 15.247f, 5.861f)
                lineTo(9.409f, 9.23f)
                verticalLineTo(6.897f)
                arcTo(0.066f, 0.066f, 0.0f, false, true, 9.437f, 6.836f)
                lineTo(14.268f, 4.049f)
                arcTo(4.499f, 4.499f, 0.0f, false, true, 20.948f, 8.709f)
                close()
                moveTo(8.306f, 12.863f)
                lineTo(6.287f, 11.699f)
                arcTo(0.08f, 0.08f, 0.0f, false, true, 6.248f, 11.643f)
                verticalLineTo(6.074f)
                arcTo(4.499f, 4.499f, 0.0f, false, true, 13.624f, 2.621f)
                lineTo(13.482f, 2.701f)
                lineTo(8.704f, 5.459f)
                arcTo(0.795f, 0.795f, 0.0f, false, false, 8.311f, 6.14f)
                close()
                moveTo(9.404f, 10.498f)
                lineTo(12.006f, 8.998f)
                lineTo(14.613f, 10.498f)
                verticalLineTo(13.497f)
                lineTo(12.016f, 14.997f)
                lineTo(9.409f, 13.497f)
                close()
            }
        }.build()
    }

    val BrandOpenCode: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "BrandOpenCode",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = SolidColor(Color.Black), stroke = null) {
                moveTo(22.0f, 24.0f)
                horizontalLineTo(2.0f)
                verticalLineTo(0.0f)
                horizontalLineTo(22.0f)
                close()
                moveTo(17.0f, 4.8f)
                horizontalLineTo(7.0f)
                verticalLineTo(19.2f)
                horizontalLineTo(17.0f)
                close()
            }
        }.build()
    }

    val BrandGoogleGemini: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "BrandGoogleGemini",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = SolidColor(Color.Black), stroke = null) {
                moveTo(11.04f, 19.32f)
                quadTo(12.0f, 21.51f, 12.0f, 24.0f)
                quadTo(12.0f, 21.51f, 12.93f, 19.32f)
                quadTo(13.89f, 17.13f, 15.51f, 15.51f)
                reflectiveQuadTo(19.32f, 12.96f)
                quadTo(21.51f, 12.0f, 24.0f, 12.0f)
                quadTo(21.51f, 12.0f, 19.32f, 11.07f)
                arcTo(12.3f, 12.3f, 0.0f, false, true, 15.51f, 8.49f)
                arcTo(12.3f, 12.3f, 0.0f, false, true, 12.93f, 4.68f)
                quadTo(12.0f, 2.49f, 12.0f, 0.0f)
                quadTo(12.0f, 2.49f, 11.04f, 4.68f)
                quadTo(10.11f, 6.87f, 8.49f, 8.49f)
                arcTo(12.3f, 12.3f, 0.0f, false, true, 4.68f, 11.07f)
                quadTo(2.49f, 12.0f, 0.0f, 12.0f)
                quadTo(2.49f, 12.0f, 4.68f, 12.96f)
                quadTo(6.87f, 13.89f, 8.49f, 15.51f)
                reflectiveQuadTo(11.04f, 19.32f)
            }
        }.build()
    }

    val BrandCursor: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder(
            name = "BrandCursor",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f
        ).apply {
            path(fill = SolidColor(Color.Black), stroke = null) {
                moveTo(11.503f, 0.131f)
                lineTo(1.891f, 5.678f)
                arcTo(0.84f, 0.84f, 0.0f, false, false, 1.471f, 6.404f)
                verticalLineTo(17.592f)
                curveTo(1.471f, 17.892f, 1.633f, 18.167f, 1.891f, 18.316f)
                lineTo(11.5f, 23.866f)
                arcTo(1.0f, 1.0f, 0.0f, false, false, 12.498f, 23.866f)
                lineTo(22.108f, 18.316f)
                arcTo(0.84f, 0.84f, 0.0f, false, false, 22.528f, 17.592f)
                verticalLineTo(6.404f)
                arcTo(0.84f, 0.84f, 0.0f, false, false, 22.108f, 5.678f)
                lineTo(12.497f, 0.131f)
                arcTo(1.01f, 1.01f, 0.0f, false, false, 11.501f, 0.131f)
                moveTo(2.657f, 6.338f)
                horizontalLineTo(21.207f)
                curveTo(21.47f, 6.338f, 21.637f, 6.625f, 21.504f, 6.853f)
                lineTo(12.23f, 22.918f)
                curveTo(12.168f, 23.025f, 12.001f, 22.982f, 12.001f, 22.858f)
                verticalLineTo(12.335f)
                arcTo(0.59f, 0.59f, 0.0f, false, false, 11.706f, 11.825f)
                lineTo(2.596f, 6.568f)
                curveTo(2.487f, 6.505f, 2.532f, 6.338f, 2.657f, 6.338f)
            }
        }.build()
    }
}
