package com.example.ui.neo

import androidx.annotation.DrawableRes
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoViolet
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** Small spaced-out caps label, used above titles and inside cards. */
@Composable
fun NeoOverline(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    val palette = LocalIbmsPalette.current
    Text(
        text = text.uppercase(),
        style = CredOverlineStyle,
        color = if (color == Color.Unspecified) palette.textSecondary else color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun NeoSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = palette.accentPurple,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .neoPressable(scaleTo = 0.94f, onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

private val avatarPalettes = listOf(
    Color(0xFFFFC53D) to Color(0xFFFF8A3D),
    Color(0xFF3DDC97) to Color(0xFF19A7CE),
    Color(0xFFA597FF) to Color(0xFF6C63FF),
    Color(0xFFFF7AB6) to Color(0xFFFF6B5E),
    Color(0xFF5CC8FF) to Color(0xFF4F7CFF),
    Color(0xFFB6E36B) to Color(0xFF3DDC97)
)

/** Round initials badge. The colour comes from the name, so a person always looks the same. */
@Composable
fun NeoAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 44.dp, ring: Color? = null) {
    val initials = name.trim().split(" ", "-", "_").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "?" }
    val pair = avatarPalettes[(name.lowercase().hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }) % avatarPalettes.size]
    Box(
        modifier = modifier
            .size(size)
            .then(if (ring != null) Modifier.border(2.dp, ring, CircleShape).padding(3.dp) else Modifier)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(pair.first, pair.second))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = NeoOnSun,
            fontFamily = NovaDisplayFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.36f).sp,
            maxLines = 1
        )
    }
}

@Composable
fun NeoPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = if (filled) (if (color.luminanceIsHigh()) NeoOnSun else Color.White) else color,
        maxLines = 1,
        modifier = modifier
            .clip(shape)
            .background(if (filled) color else color.copy(alpha = 0.14f))
            .then(if (filled) Modifier else Modifier.border(1.dp, color.copy(alpha = 0.35f), shape))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

private fun Color.luminanceIsHigh(): Boolean = (red * 0.299f + green * 0.587f + blue * 0.114f) > 0.55f

/** Vector icon on a softly lit rounded tile. */
@Composable
fun NeoIconTile(
    @DrawableRes icon: Int,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.34f))
            .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.26f), tint.copy(alpha = 0.08f))))
            .border(1.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(size * 0.34f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

/** A caps label above a big figure; the figure takes the colour that tells its story (green for money in, and so on). */
@Composable
fun NeoStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    note: String? = null
) {
    val palette = LocalIbmsPalette.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        NeoOverline(label)
        Text(value, style = com.example.ui.theme.NeoAmountLarge, color = color, maxLines = 1)
        if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 1)
    }
}

/** Search field shaped like a pill. */
@Composable
fun NeoSearchPill(
    placeholder: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardMuted)
            .border(1.dp, palette.border, RoundedCornerShape(24.dp))
            .neoPressable(scaleTo = 0.99f, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
        Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
    }
}

/** Segmented control with a sun-coloured thumb that springs between options. */
@Composable
fun NeoSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val outer = RoundedCornerShape(16.dp)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(outer)
            .background(palette.cardMuted)
            .border(1.dp, palette.border, outer)
            .padding(4.dp)
    ) {
        val segment = maxWidth / options.size.coerceAtLeast(1)
        val x by animateDpAsState(segment * selectedIndex, spring(dampingRatio = 0.72f, stiffness = 650f), label = "neo_seg")
        Box(
            Modifier
                .offset(x = x)
                .width(segment)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(lerp(NeoSun, Color.White, 0.12f), NeoSun)))
        )
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, label ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .neoPressable(scaleTo = 0.97f, haptic = false) { onSelect(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (i == selectedIndex) NeoOnSun else palette.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * "Swipe to confirm": drag the round key to the right end to approve. Taking a deliberate gesture
 * instead of a tap makes money actions harder to trigger by accident. Change [resetKey] to arm it again.
 */
@Composable
fun NeoSwipeToConfirm(
    label: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = NeoMint,
    enabled: Boolean = true,
    resetKey: Any? = null
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(resetKey) {
        offset.snapTo(0f)
        done = false
    }
    val shape = RoundedCornerShape(32.dp)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(shape)
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.40f), shape)
    ) {
        val density = LocalDensity.current
        val thumb = 52.dp
        val travel = with(density) { (maxWidth - thumb - 12.dp).toPx() }.coerceAtLeast(1f)
        val fraction = (offset.value / travel).coerceIn(0f, 1f)
        Box(
            Modifier
                .fillMaxHeight()
                .width(thumb + 12.dp + with(density) { offset.value.toDp() })
                .background(color.copy(alpha = 0.22f))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = thumb)
                .graphicsLayer { alpha = (1f - fraction * 1.6f).coerceIn(0f, 1f) }
        )
        val drag = rememberDraggableState { delta ->
            scope.launch { offset.snapTo((offset.value + delta).coerceIn(0f, travel)) }
        }
        Box(
            modifier = Modifier
                .padding(6.dp)
                .offset { IntOffset(offset.value.roundToInt(), 0) }
                .size(thumb)
                .clip(CircleShape)
                .background(color)
                .draggable(
                    orientation = Orientation.Horizontal,
                    enabled = enabled && !done,
                    state = drag,
                    onDragStopped = {
                        if (offset.value > travel * 0.85f) {
                            offset.animateTo(travel)
                            done = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onConfirm()
                        } else {
                            offset.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 500f))
                        }
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (done) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = if (color.luminanceIsHigh()) NeoOnSun else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/** Friendly blank state: a softly pulsing icon, a title, one line of help and an optional action. */
@Composable
fun NeoEmptyState(
    title: String,
    subtitle: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    val pulse = rememberInfiniteTransition(label = "neo_empty")
    val scale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "neo_empty_scale"
    )
    Column(
        modifier = modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(112.dp)) {
            Box(
                Modifier
                    .size(112.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .drawBehind {
                        drawCircle(
                            Brush.radialGradient(
                                listOf(palette.accentPurple.copy(alpha = 0.22f), Color.Transparent)
                            )
                        )
                    }
            )
            NeoIconTile(icon = icon, tint = palette.accentPurple, size = 64.dp)
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary, textAlign = TextAlign.Center)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(6.dp))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

/** Title block for screens that draw their own header (a big title, an optional back key and actions). */
@Composable
fun NeoTopBar(
    title: String,
    modifier: Modifier = Modifier,
    overline: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val palette = LocalIbmsPalette.current
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onBack != null) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(palette.cardMuted)
                    .border(1.dp, palette.border, CircleShape)
                    .neoPressable(scaleTo = 0.92f, onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary, modifier = Modifier.size(20.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            if (overline != null) NeoOverline(overline, color = palette.accentPurple)
            Text(title, style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** Pill-shaped chip. The selected chip takes the sun face; the rest sit quietly on the card colour. */
@Composable
fun NeoChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = NeoSun
) {
    val palette = LocalIbmsPalette.current
    val shape = RoundedCornerShape(50)
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) (if (accent.luminanceIsHigh()) NeoOnSun else Color.White) else palette.textPrimary,
        maxLines = 1,
        modifier = modifier
            .clip(shape)
            .background(if (selected) accent else palette.cardMuted)
            .border(1.dp, if (selected) accent else palette.border, shape)
            .neoPressable(scaleTo = 0.94f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}

/** Real text input drawn as a pill with a search icon and a clear key. */
@Composable
fun NeoSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shape = RoundedCornerShape(26.dp)
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(NeoSun),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(shape)
                    .background(palette.cardMuted)
                    .border(1.dp, palette.border, shape)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = palette.textSecondary, maxLines = 1)
                    inner()
                }
                if (value.isNotEmpty()) {
                    Box(
                        Modifier.size(26.dp).clip(CircleShape).background(palette.border).neoPressable(scaleTo = 0.9f) { onValueChange("") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = palette.textPrimary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    )
}

/** Slowly turning rings with small coloured planets and a glowing key in the middle. Pure vector drawing, no files needed. */
@Composable
fun NeoOrbitHero(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp
) {
    val palette = LocalIbmsPalette.current
    val t = rememberInfiniteTransition(label = "neo_orbit")
    val a1 by t.animateFloat(0f, 360f, infiniteRepeatable(tween(16000, easing = androidx.compose.animation.core.LinearEasing)), label = "a1")
    val a2 by t.animateFloat(360f, 0f, infiniteRepeatable(tween(26000, easing = androidx.compose.animation.core.LinearEasing)), label = "a2")
    val pulse by t.animateFloat(0.95f, 1.05f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = center
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(listOf(NeoSun.copy(alpha = 0.26f), Color.Transparent), center = c, radius = r),
                radius = r
            )
            val ringColor = palette.textSecondary.copy(alpha = 0.22f)
            listOf(0.40f, 0.68f, 0.96f).forEach { f ->
                drawCircle(
                    color = ringColor,
                    radius = r * f,
                    center = c,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = if (f > 0.9f) androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 8.dp.toPx())) else null
                    )
                )
            }
            fun planet(angleDeg: Float, ring: Float, color: Color, radiusDp: Float) {
                val rad = Math.toRadians(angleDeg.toDouble())
                val p = Offset(c.x + (r * ring * kotlin.math.cos(rad)).toFloat(), c.y + (r * ring * kotlin.math.sin(rad)).toFloat())
                drawCircle(color.copy(alpha = 0.25f), radius = radiusDp.dp.toPx() * 2.2f, center = p)
                drawCircle(color, radius = radiusDp.dp.toPx(), center = p)
            }
            planet(a1, 0.68f, NeoSun, 6f)
            planet(a2 + 120f, 0.96f, NeoMint, 5f)
            planet(a1 * 1.6f + 240f, 0.40f, NeoViolet, 4.5f)
            planet(a2 * 0.7f + 40f, 0.96f, NeoSky, 3.5f)
        }
        Box(
            Modifier
                .size(size * 0.34f)
                .graphicsLayer { scaleX = pulse; scaleY = pulse }
                .clip(RoundedCornerShape(size * 0.1f))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFD36E), NeoSun)))
                .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(size * 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(size * 0.17f))
        }
    }
}
