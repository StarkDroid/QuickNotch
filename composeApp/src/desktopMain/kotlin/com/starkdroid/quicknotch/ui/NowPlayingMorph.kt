package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect


internal const val NowPlayingDiscKey = "nowPlayingDisc"
internal const val NowPlayingTitleKey = "nowPlayingTitle"
internal const val NowPlayingVolumeKey = "nowPlayingVolume"
internal const val NowPlayingBatteryKey = "nowPlayingBattery"

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun SharedTransitionScope.nowPlayingSharedElement(
    key: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
    enabled: Boolean = true
): Modifier = if (!enabled) Modifier else Modifier.sharedElement(
    state = rememberSharedContentState(key),
    animatedVisibilityScope = animatedVisibilityScope,
    boundsTransform = object : BoundsTransform {
        override fun transform(initialBounds: Rect, targetBounds: Rect) = sharedBoundsSpring()
    }
)
