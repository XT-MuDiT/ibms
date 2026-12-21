package com.example.ui.hub

import com.example.ui.util.tx
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.neo.neoPressable
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSerifTagline
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NovaDisplayFamily
import kotlinx.coroutines.delay

/**
 * The floating + key. Wide ("+ Naya bill") while the home sits at the top, a round orb once scrolled.
 * A thin ring of light keeps turning around it. When [open], the + turns into a ×.
 */
@Composable
fun HubFab(
    expanded: Boolean,
    open: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val turn by animateFloatAsState(
        targetValue = if (open) 135f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "hub_fab_turn"
    )
    val ring by rememberInfiniteTransition(label = "hub_fab_ring").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
        label = "hub_fab_ring_angle"
    )
    val showLabel = expanded && !open
    val height by animateDpAsState(if (open) 60.dp else 64.dp, label = "hub_fab_height")
    Box(
        modifier
            .height(height)
            .shadow(16.dp, RoundedCornerShape(99.dp), clip = false, ambientColor = NeoSun.copy(alpha = 0.5f), spotColor = NeoSun.copy(alpha = 0.7f))
            .clip(RoundedCornerShape(99.dp))
            .background(
                if (open) Brush.linearGradient(listOf(Color(0xFF26262C), Color(0xFF131316)))
                else Brush.linearGradient(listOf(Color(0xFFFFD875), Color(0xFFFFB01F)))
            )
            .neoPressable(scaleTo = 0.92f, onClick = onClick)
            .testTag("hub_fab"),
        contentAlignment = Alignment.Center
    ) {
        // Turning ring of light around the edge.
        Canvas(Modifier.matchParentSize()) {
            val stroke = 2.2.dp.toPx()
            val highlight = Color.White.copy(alpha = if (open) 0.35f else 0.9f)
            val p = ring / 360f
            val w = 0.12f
            val stops = buildList<Pair<Float, Color>> {
                add(0f to Color.Transparent)
                val a = (p - w).coerceIn(0f, 1f)
                val c = (p + w).coerceIn(0f, 1f)
                if (a > 0f) add(a to Color.Transparent)
                if (p > a && p < 1f) add(p to highlight)
                if (c > p && c < 1f) add(c to Color.Transparent)
                add(1f to Color.Transparent)
            }.distinctBy { it.first }.sortedBy { it.first }
            drawRoundRect(
                brush = Brush.sweepGradient(
                    *stops.toTypedArray(),
                    center = Offset(size.width / 2f, size.height / 2f)
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f),
                style = Stroke(stroke)
            )
        }
        Row(
            Modifier.padding(horizontal = if (showLabel) 20.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = if (open) tx("Band karo", "Close") else tx("Naya bill", "New bill"),
                tint = if (open) Color.White else NeoOnSun,
                modifier = Modifier.size(30.dp).rotate(turn)
            )
            AnimatedVisibility(
                visible = showLabel,
                enter = fadeIn(tween(200)) + expandHorizontally(tween(260)),
                exit = fadeOut(tween(120)) + shrinkHorizontally(tween(220))
            ) {
                Text(
                    text = tx("Naya bill", "New bill"),
                    color = NeoOnSun,
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 6.dp, end = 4.dp)
                )
            }
        }
    }
}

private class SheetAction(
    val key: String,
    val title: String,
    val sub: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

/**
 * What opens from the + key: a dark veil, a serif question, two big cards (Bikri / Kharid)
 * rising one after the other, and a row of smaller actions. Tapping outside closes it.
 */
@Composable
fun HubActionSheet(
    visible: Boolean,
    canSale: Boolean,
    canPurchase: Boolean,
    canStock: Boolean,
    canCashbook: Boolean,
    canParty: Boolean,
    onDismiss: () -> Unit,
    onSale: () -> Unit,
    onPurchase: () -> Unit,
    onCashEntry: () -> Unit,
    onAddProduct: () -> Unit,
    onAddCustomer: () -> Unit
) {
    val veil by animateFloatAsState(if (visible) 1f else 0f, tween(if (visible) 260 else 200), label = "hub_sheet_veil")
    if (veil <= 0.001f && !visible) return

    val big = buildList<SheetAction> {
        if (canSale) add(SheetAction("sale", tx("Bikri bill", "Sale bill"), tx("Customer ko maal becho", "Sell to a customer"), Icons.AutoMirrored.Filled.ReceiptLong, NeoMint, onSale))
        if (canPurchase) add(SheetAction("purchase", tx("Kharid bill", "Purchase bill"), tx("Supplier se maal aaya", "Stock from supplier"), Icons.Default.LocalShipping, NeoViolet, onPurchase))
    }
    val small = buildList<SheetAction> {
        if (canCashbook) add(SheetAction("cash", tx("Paisa aaya / gaya", "Money in / out"), "", Icons.Default.SwapVert, NeoSun, onCashEntry))
        if (canStock) add(SheetAction("product", tx("Naya product", "New product"), "", Icons.Default.AddBox, NeoSky, onAddProduct))
        if (canParty) add(SheetAction("customer", tx("Naya customer", "New customer"), "", Icons.Default.PersonAdd, NeoMint, onAddCustomer))
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = veil }
            .background(Brush.verticalGradient(listOf(Color(0xB3000000), Color(0xF2050507))))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("hub_action_sheet")
    ) {
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RisingItem(visible, 0) {
                Column {
                    Text(tx("Kya banana hai?", "What do you want to make?"), style = NeoSerifTagline.copy(fontSize = 26.sp), color = Color.White)
                    Text(tx("Ek tap me shuru karo", "Start in one tap"), color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                big.forEachIndexed { i, action ->
                    RisingItem(visible, i + 1, Modifier.weight(1f)) {
                        BigActionCard(action) {
                            onDismiss()
                            action.onClick()
                        }
                    }
                }
            }
            if (small.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    small.forEachIndexed { i, action ->
                        RisingItem(visible, i + 3, Modifier.weight(1f)) {
                            SmallActionChip(action) {
                                onDismiss()
                                action.onClick()
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Lifts a child into place with a spring, a little later for each [index]. */
@Composable
private fun RisingItem(
    visible: Boolean,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        if (visible) {
            delay(index * 55L)
            progress.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 380f))
        } else {
            progress.animateTo(0f, tween(150, easing = FastOutSlowInEasing))
        }
    }
    Box(
        modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 140f
            val sc = 0.86f + 0.14f * p
            scaleX = sc
            scaleY = sc
        }
    ) { content() }
}

@Composable
private fun BigActionCard(action: SheetAction, onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .height(168.dp)
            .shadow(18.dp, shape, clip = false, ambientColor = action.tint.copy(alpha = 0.5f), spotColor = action.tint.copy(alpha = 0.6f))
            .clip(shape)
            .background(Brush.linearGradient(listOf(action.tint, action.tint.copy(alpha = 0.72f)), start = Offset.Zero, end = Offset.Infinite))
            .border(1.dp, Color.White.copy(alpha = 0.35f), shape)
            .neoPressable(scaleTo = 0.95f, onClick = onClick)
            .padding(18.dp)
            .testTag("hub_sheet_${action.key}"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(action.icon, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(28.dp))
        }
        Column {
            Text(action.title, color = NeoOnSun, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, maxLines = 1)
            Text(action.sub, color = NeoOnSun.copy(alpha = 0.75f), fontSize = 12.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SmallActionChip(action: SheetAction, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .neoPressable(scaleTo = 0.94f, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp)
            .testTag("hub_sheet_${action.key}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(action.tint),
            contentAlignment = Alignment.Center
        ) {
            Icon(action.icon, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(20.dp))
        }
        Text(action.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
