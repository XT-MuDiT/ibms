package com.example.ui.neo

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet

/**
 * Empty-state artwork drawn in code (no image files): two tilted cards behind a sun-coloured key
 * with the screen's icon on it, a soft glow, and four twinkling sparkles. The stack bobs slowly.
 */
@Composable
fun NeoEmptyArt(@DrawableRes icon: Int, modifier: Modifier = Modifier, size: Dp = 150.dp) {
    val palette = LocalIbmsPalette.current
    val t = rememberInfiniteTransition(label = "neo_empty_art")
    val bob by t.animateFloat(-6f, 6f, infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val twinkle by t.animateFloat(0.25f, 1f, infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "twinkle")
    val twinkle2 by t.animateFloat(1f, 0.25f, infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "twinkle2")

    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(listOf(NeoSun.copy(alpha = 0.20f), Color.Transparent), center = center, radius = this.size.minDimension / 2f),
                radius = this.size.minDimension / 2f
            )
            val w = this.size.width
            val h = this.size.height
            sparkle(Offset(w * 0.16f, h * 0.26f), w * 0.055f, NeoSun.copy(alpha = twinkle))
            sparkle(Offset(w * 0.84f, h * 0.2f), w * 0.04f, NeoMint.copy(alpha = twinkle2))
            sparkle(Offset(w * 0.9f, h * 0.7f), w * 0.05f, NeoViolet.copy(alpha = twinkle))
            sparkle(Offset(w * 0.1f, h * 0.76f), w * 0.035f, NeoSky.copy(alpha = twinkle2))
        }
        val card = size * 0.5f
        val corner = RoundedCornerShape(size * 0.12f)
        Box(Modifier.offset(y = bob.dp)) {
            Box(
                Modifier
                    .size(card)
                    .offset(x = -(size * 0.07f), y = size * 0.02f)
                    .rotate(-13f)
                    .clip(corner)
                    .background(Brush.linearGradient(listOf(NeoViolet.copy(alpha = 0.55f), NeoViolet.copy(alpha = 0.16f))))
                    .border(1.dp, NeoViolet.copy(alpha = 0.45f), corner)
            )
            Box(
                Modifier
                    .size(card)
                    .offset(x = size * 0.07f, y = size * 0.0f)
                    .rotate(10f)
                    .clip(corner)
                    .background(Brush.linearGradient(listOf(NeoSky.copy(alpha = 0.5f), NeoSky.copy(alpha = 0.14f))))
                    .border(1.dp, NeoSky.copy(alpha = 0.4f), corner)
            )
            Box(
                Modifier
                    .size(card)
                    .offset(y = size * 0.03f)
                    .clip(corner)
                    .background(Brush.verticalGradient(listOf(Color(0xFFC4D6B9), NeoSun)))
                    .border(1.dp, Color.White.copy(alpha = 0.45f), corner),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(icon), contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(card * 0.46f))
            }
        }
    }
}

private fun DrawScope.sparkle(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticTo(c.x, c.y, c.x + r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y + r)
        quadraticTo(c.x, c.y, c.x - r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y - r)
        close()
    }
    drawPath(p, color)
}
