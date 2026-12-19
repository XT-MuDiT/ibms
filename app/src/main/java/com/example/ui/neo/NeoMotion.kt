package com.example.ui.neo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Staggered entrance: fades in while a spring lifts the element into place.
 * `index` delays each card a little more so a screen assembles from the top down.
 */
fun Modifier.neoRise(index: Int = 0, distance: Dp = 30.dp): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    val shift = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        delay(minOf(index, 12) * 60L)
        launch { alpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
        shift.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow))
    }
    val distancePx = with(LocalDensity.current) { distance.toPx() }
    graphicsLayer {
        this.alpha = alpha.value
        translationY = shift.value * distancePx
        val s = 0.97f + 0.03f * (1f - shift.value.coerceIn(0f, 1f))
        scaleX = s
        scaleY = s
    }
}

/** A tap target that dips under the finger with a spring and gives a light haptic tick on release. */
fun Modifier.neoPressable(
    enabled: Boolean = true,
    scaleTo: Float = 0.97f,
    haptic: Boolean = true,
    role: Role = Role.Button,
    onClick: () -> Unit
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) scaleTo else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 700f),
        label = "neo_press"
    )
    val feedback = LocalHapticFeedback.current
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(interactionSource = source, indication = null, enabled = enabled, role = role) {
            if (haptic) feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/** A diagonal band of light that sweeps across the element every few seconds. Draws on top of the content. */
fun Modifier.neoSheen(strength: Float = 0.16f, periodMillis: Int = 7000): Modifier = composed {
    val infinite = rememberInfiniteTransition(label = "neo_sheen")
    val sweep by infinite.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = periodMillis
                -0.4f at 0
                1.4f at 1700 using FastOutSlowInEasing
                1.4f at periodMillis
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "neo_sheen_sweep"
    )
    this.drawWithContent {
        drawContent()
        val band = size.width * 0.42f
        val x = size.width * sweep - band / 2f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = strength), Color.Transparent),
                start = Offset(x, 0f),
                end = Offset(x + band, size.height * 0.55f)
            )
        )
    }
}

/** A short burst of paper confetti. Change [burstKey] to fire it again; 0 means nothing is shown. */
@Composable
fun NeoConfetti(burstKey: Int, modifier: Modifier = Modifier) {
    val colors = listOf(Color(0xFFFFC53D), Color(0xFF3DDC97), Color(0xFFFF6B5E), Color(0xFFA597FF), Color(0xFF5CC8FF), Color(0xFFFFFFFF))
    val particles = remember(burstKey) {
        val rnd = java.util.Random(burstKey.toLong() * 31L + 5L)
        List(72) {
            ConfettiBit(
                x0 = 0.5f + (rnd.nextFloat() - 0.5f) * 0.25f,
                vx = (rnd.nextFloat() - 0.5f) * 1.5f,
                vy = -(0.9f + rnd.nextFloat() * 1.35f),
                spin = (rnd.nextFloat() - 0.5f) * 900f,
                size = 6f + rnd.nextFloat() * 8f,
                color = colors[rnd.nextInt(colors.size)]
            )
        }
    }
    val t = remember(burstKey) { Animatable(0f) }
    LaunchedEffect(burstKey) {
        if (burstKey != 0) t.animateTo(1f, tween(2300, easing = androidx.compose.animation.core.LinearEasing))
    }
    if (burstKey == 0 || t.value >= 1f) return
    Canvas(modifier.fillMaxSize()) {
        val time = t.value
        val gravity = 2.3f
        particles.forEach { p ->
            val x = size.width * (p.x0 + p.vx * time * 0.5f)
            val y = size.height * (0.62f + p.vy * time * 0.55f + 0.5f * gravity * time * time * 0.55f)
            val alpha = (1f - ((time - 0.65f) / 0.35f).coerceIn(0f, 1f))
            rotate(degrees = p.spin * time, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(x - p.size / 2f, y - p.size / 3f),
                    size = Size(p.size, p.size * 0.62f)
                )
            }
        }
    }
}

private class ConfettiBit(
    val x0: Float,
    val vx: Float,
    val vy: Float,
    val spin: Float,
    val size: Float,
    val color: Color
)
