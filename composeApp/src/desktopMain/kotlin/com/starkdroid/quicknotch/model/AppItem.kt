package com.starkdroid.quicknotch.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class AppItem(
    val id: String,
    val name: String,
    val executablePath: String,
    val arguments: String = "",
    val workingDirectory: String? = null,
    val iconPath: String? = null,
    val isUwp: Boolean = false,
    val uwpAppUserModelId: String? = null
)
