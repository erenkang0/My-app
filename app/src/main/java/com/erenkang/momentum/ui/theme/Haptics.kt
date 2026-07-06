package com.erenkang.momentum.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** App-wide haptics switch, provided from user settings at the root. */
val LocalHapticsEnabled = staticCompositionLocalOf { true }

/** A haptic performer that silently no-ops when the user disabled haptics. */
@Composable
fun rememberHaptics(): (HapticFeedbackType) -> Unit {
    val enabled = LocalHapticsEnabled.current
    val haptics = LocalHapticFeedback.current
    return remember(enabled, haptics) {
        { type -> if (enabled) haptics.performHapticFeedback(type) }
    }
}
