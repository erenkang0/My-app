package com.erenkang.momentum.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/**
 * Motion tokens following the Material 3 Expressive motion physics system.
 *
 * Spatial springs animate position, size and shape and are allowed to
 * overshoot for a lively feel. Effect springs animate color and opacity
 * and are critically damped so they settle without ever bouncing.
 */
object MomentumMotion {

    /** Default spatial spring: gentle overshoot for most movement. */
    fun <T> spatialDefault(): SpringSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 380f)

    /** Fast spatial spring: snappy response for small, frequent gestures. */
    fun <T> spatialFast(): SpringSpec<T> =
        spring(dampingRatio = 0.7f, stiffness = 800f)

    /** Bouncy spatial spring: hero moments such as a completed check. */
    fun <T> spatialBouncy(): SpringSpec<T> =
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 700f)

    /** Slow spatial spring: large progress sweeps and reveals. */
    fun <T> spatialSlow(): SpringSpec<T> =
        spring(dampingRatio = 0.85f, stiffness = 200f)

    /** Default effect spring: color and alpha changes, never bounces. */
    fun <T> effectsDefault(): SpringSpec<T> =
        spring(dampingRatio = 1f, stiffness = 1600f)

    /** Slow effect spring: softer crossfades. */
    fun <T> effectsSlow(): SpringSpec<T> =
        spring(dampingRatio = 1f, stiffness = 800f)
}
