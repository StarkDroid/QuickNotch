package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.music_mute
import com.starkdroid.quicknotch.generated.resources.music_unmute
import com.starkdroid.quicknotch.generated.resources.music_volume
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.SystemVolume
import org.jetbrains.compose.resources.stringResource

@Suppress("LongParameterList")
@Composable
internal fun NowPlayingLevelRings(
    volumePercent: Int?,
    volumeMuted: Boolean?,
    battery: AudioDeviceBattery?,
    ringSize: Dp,
    interactive: Boolean,
    showVolume: Boolean,
    showBattery: Boolean,
    modifier: Modifier = Modifier,
    volumeRingModifier: Modifier = Modifier,
    batteryRingModifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showVolume && volumePercent != null) {
            val muted = volumeMuted == true
            val volumeLabel = if (interactive) {
                stringResource(if (muted) Res.string.music_unmute else Res.string.music_mute)
            } else {
                stringResource(Res.string.music_volume)
            }
            Box(
                modifier = volumeRingModifier
                    .size(ringSize)
                    .clip(CircleShape)
                    .then(
                        if (interactive) {
                            Modifier.clickable(role = Role.Button) { SystemVolume.toggleMute() }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                VolumeLevelRing(
                    volumePercent = volumePercent,
                    muted = muted,
                    contentDescription = volumeLabel,
                    modifier = Modifier.size(ringSize)
                )
            }
        }
        if (showBattery && battery != null) {
            AudioBatteryRing(battery, batteryRingModifier.size(ringSize))
        }
    }
}
