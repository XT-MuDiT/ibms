package com.example.ui.neo

import android.graphics.Bitmap
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import com.example.ui.theme.DarkCanvas

private val LightCanvas = Color(0xFFECEEDC)

/** A small tile of random noise. Tiled over the whole screen it gives the surface a printed, film-like texture. */
@Composable
private fun rememberGrainBrush(): ShaderBrush = remember {
    val side = 128
    val rnd = java.util.Random(7L)
    val pixels = IntArray(side * side) {
        val v = rnd.nextInt(256)
        val a = rnd.nextInt(48)
        (a shl 24) or (v shl 16) or (v shl 8) or v
    }
    val bmp = Bitmap.createBitmap(pixels, side, side, Bitmap.Config.ARGB_8888)
    ShaderBrush(ImageShader(bmp.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
}

/**
 * The app background: a flat canvas colour, two big soft glows that drift very slowly, and fine grain.
 * It cross-fades between light and dark. All animation state is only read while drawing, so the screen
 * on top is never recomposed because of it.
 */
fun Modifier.neoBackdrop(isDark: Boolean): Modifier = composed {
    val progress by animateFloatAsState(
        targetValue = if (isDark) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "neo_backdrop_theme"
    )
    val grain = rememberGrainBrush()
    this.drawBehind {
        val p = progress.coerceIn(0f, 1f)
        drawRect(lerp(LightCanvas, DarkCanvas, p))
        // flat, quiet canvas: no colour blobs, only a fine paper grain
        drawRect(brush = grain, alpha = androidx.compose.ui.util.lerp(0.16f, 0.28f, p))
    }
}
