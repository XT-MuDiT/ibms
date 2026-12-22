package com.example.ui.nova

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Nova brand colours that stay the same in light and dark (the hero card, the plus button). */
val NovaSaffron = Color(0xFFD9A54A)
val NovaInk = Color(0xFF1A1200)

/**
 * Staggered entrance: the element fades in while it rises a few dp.
 * `index` delays each card a little more so a screen assembles top to bottom.
 * Compose honours the system "Remove animations" setting, so this snaps when that is on.
 */
fun Modifier.novaRise(index: Int = 0, distance: Dp = 18.dp): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    val shift = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        delay(index * 55L)
        launch { alpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
        shift.animateTo(0f, tween(520, easing = FastOutSlowInEasing))
    }
    val distancePx = with(LocalDensity.current) { distance.toPx() }
    graphicsLayer {
        this.alpha = alpha.value
        translationY = shift.value * distancePx
    }
}

/** Counts a number up from zero the first time it appears, then follows later changes. */
@Composable
fun rememberCountUp(target: Double, durationMillis: Int = 1100): Double {
    val animated = remember { Animatable(0f) }
    LaunchedEffect(target) {
        animated.animateTo(target.toFloat(), tween(durationMillis, easing = FastOutSlowInEasing))
    }
    // Float is only used while moving; the final frame shows the exact Double so big amounts never drift.
    return if (animated.isRunning) animated.value.toDouble() else target
}
