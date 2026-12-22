package com.example.ui.brand

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoSerifTagline
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import kotlinx.coroutines.delay

/** Brand colours of the IBMS mark: a sun tile with a dark "check + rising arrow" and a coin. */
val BrandTileStart = Color(0xFFFFD875)
val BrandTileEnd = Color(0xFFFFB01F)
val BrandInk = Color(0xFF17130A)

const val BRAND_NAME = "IBMS"
const val BRAND_TAGLINE = "Dukaan ka smart hisaab"

/**
 * Draws the mark into the current DrawScope. The same geometry is used by the launcher icon
 * (res/drawable/ic_launcher_foreground.xml), so the app and the home-screen icon always match.
 *
 * @param stroke 0..1, how much of the check-and-arrow stroke is drawn
 * @param coin 0..1+, scale of the coin dot (springs a little past 1)
 */
fun DrawScope.drawBrandMark(stroke: Float, coin: Float, tileAlpha: Float = 1f) {
    val s = size.minDimension
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(BrandTileStart, BrandTileEnd),
            start = Offset.Zero,
            end = Offset(s, s)
        ),
        cornerRadius = CornerRadius(s * 0.30f),
        alpha = tileAlpha
    )
    // Soft highlight on the upper-left, like light falling on the tile.
    drawRoundRect(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.32f), Color.Transparent),
            center = Offset(s * 0.22f, s * 0.12f),
            radius = s * 0.75f
        ),
        cornerRadius = CornerRadius(s * 0.30f),
        alpha = tileAlpha
    )
    val pen = Stroke(width = s * 0.105f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val body = Path().apply {
        moveTo(s * 0.25f, s * 0.47f)
        lineTo(s * 0.42f, s * 0.66f)
        lineTo(s * 0.73f, s * 0.30f)
    }
    val p = stroke.coerceIn(0f, 1f)
    if (p > 0f) {
        val measure = PathMeasure()
        measure.setPath(body, false)
        val part = Path()
        measure.getSegment(0f, measure.length * p, part, true)
        drawPath(part, BrandInk, style = pen)
    }
    // Arrow head appears as the stroke reaches the top.
    val headAlpha = ((p - 0.82f) / 0.18f).coerceIn(0f, 1f)
    if (headAlpha > 0f) {
        val reach = 0.17f * headAlpha
        val head = Path().apply {
            moveTo(s * (0.73f - reach), s * 0.30f)
            lineTo(s * 0.73f, s * 0.30f)
            lineTo(s * 0.73f, s * (0.30f + reach))
        }
        drawPath(head, BrandInk, style = pen)
    }
    if (coin > 0f) {
        drawCircle(BrandInk, radius = s * 0.065f * coin, center = Offset(s * 0.74f, s * 0.74f))
    }
}

/**
 * The IBMS mark. When [animate] is on, the stroke draws itself and the coin drops in with a bounce.
 * Change [playKey] to replay the animation.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    animate: Boolean = true,
    glow: Boolean = false,
    playKey: Any = Unit
) {
    val stroke = remember(playKey) { Animatable(if (animate) 0f else 1f) }
    val coin = remember(playKey) { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(playKey, animate) {
        if (animate) {
            stroke.snapTo(0f)
            coin.snapTo(0f)
            delay(120)
            stroke.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
            coin.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 420f))
        }
    }
    Box(modifier.size(if (glow) size * 1.7f else size), contentAlignment = Alignment.Center) {
        if (glow) {
            val pulse by rememberInfiniteTransition(label = "brand_glow").animateFloat(
                initialValue = 0.55f,
                targetValue = 0.95f,
                animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
                label = "brand_glow_alpha"
            )
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(NeoSun.copy(alpha = 0.40f * pulse), Color.Transparent),
                        radius = this.size.minDimension / 2f
                    )
                )
            }
        }
        Canvas(Modifier.size(size).testTag("brand_mark")) {
            drawBrandMark(stroke.value, coin.value)
        }
    }
}

/** "IBMS" in the display face, with the serif tagline under it. */
@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    color: Color = LocalIbmsPalette.current.textPrimary,
    taglineColor: Color = LocalIbmsPalette.current.textSecondary,
    size: Float = 44f,
    showTagline: Boolean = true
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = BRAND_NAME,
            color = color,
            fontFamily = NovaDisplayFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = size.sp,
            letterSpacing = (size * 0.04f).sp,
            textAlign = TextAlign.Center
        )
        if (showTagline) {
            Text(
                text = BRAND_TAGLINE,
                style = NeoSerifTagline,
                color = taglineColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Cold-start intro: the mark draws, the name rises, the tagline fades in, then [onFinished] runs.
 * A tap skips it.
 */
@Composable
fun BrandIntro(onFinished: () -> Unit, durationMillis: Long = 1500L) {
    val finish by rememberUpdatedState(onFinished)
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(620)
        rise.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        delay((durationMillis - 1140L).coerceAtLeast(0L))
        finish()
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { finish() }
            .testTag("brand_intro"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMark(size = 104.dp, glow = true)
            Spacer(Modifier.height(6.dp))
            BrandWordmark(
                color = Color(0xFFF1F2E8),
                taglineColor = Color(0xFFA6A99B),
                modifier = Modifier.graphicsLayer {
                    alpha = rise.value
                    translationY = (1f - rise.value) * 40f
                }
            )
        }
    }
}

/** Full-screen loader used while the shop opens: the mark breathes and a thin bar sweeps under the text. */
@Composable
fun BrandLoadingScreen(subtitle: String, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    val t = rememberInfiniteTransition(label = "brand_loader")
    val breathe by t.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "brand_loader_breathe"
    )
    val sweep by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "brand_loader_sweep"
    )
    Box(
        modifier
            .fillMaxSize()
            .background(palette.canvas)
            .testTag("brand_loading_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.graphicsLayer { scaleX = breathe; scaleY = breathe }) {
                BrandMark(size = 84.dp, glow = true)
            }
            BrandWordmark(size = 30f, showTagline = false)
            Text(
                text = subtitle,
                color = palette.textSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            Box(
                Modifier
                    .width(140.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(palette.border)
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val barW = w * 0.38f
                    val x = (w + barW) * sweep - barW
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, NeoSun, Color.Transparent),
                            startX = x,
                            endX = x + barW
                        ),
                        topLeft = Offset(x, 0f),
                        size = androidx.compose.ui.geometry.Size(barW, size.height),
                        cornerRadius = CornerRadius(size.height / 2f)
                    )
                }
            }
        }
    }
}

/** Small inline mark + name for headers and footers. */
@Composable
fun BrandSignature(modifier: Modifier = Modifier, note: String = "") {
    val palette = LocalIbmsPalette.current
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BrandMark(size = 30.dp, animate = false)
        Text(
            text = if (note.isBlank()) "$BRAND_NAME · $BRAND_TAGLINE" else "$BRAND_NAME · $note",
            color = palette.textSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}
