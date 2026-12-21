package com.example.ui.hub

import com.example.ui.util.tx
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.neo.NeoCard
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSerifTagline
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk

/**
 * One button on the home screen, in the drawer, in search and in Settings.
 * MainActivity builds every tile once with its navigation lambda, so all four places stay in step.
 */
@Immutable
data class HubTile(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit,
    val hint: String = "",
    val keywords: String = "",
    val badge: String? = null,
    val badgeColor: Color = NeoCoral
) {
    fun matches(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return label.lowercase().contains(q) || hint.lowercase().contains(q) || keywords.lowercase().contains(q)
    }
}

/** A titled group of tiles ("Bikri-Kharid", "Lena-Dena", ...). */
@Immutable
data class HubSection(
    val key: String,
    val title: String,
    val tagline: String,
    val accent: Color,
    val tiles: List<HubTile>
)

private fun Color.isBright(): Boolean = (0.299f * red + 0.587f * green + 0.114f * blue) > 0.6f

/** Square-ish icon key with a soft tinted gradient, a label under it and an optional live badge. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HubTileView(
    tile: HubTile,
    modifier: Modifier = Modifier,
    iconBox: Dp = 54.dp,
    solid: Boolean = false,
    onLongPress: (() -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 650f),
        label = "hub_tile_press"
    )
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(iconBox * 0.36f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onLongClick = onLongPress?.let { action ->
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        action()
                    }
                },
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    tile.onClick()
                }
            )
            .padding(vertical = 6.dp)
            .testTag("hub_tile_${tile.key.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(iconBox).graphicsLayer { scaleX = scale; scaleY = scale }) {
            val fill = if (solid) {
                Brush.linearGradient(
                    listOf(tile.tint, tile.tint.copy(alpha = 0.78f)),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            } else {
                Brush.linearGradient(
                    listOf(tile.tint.copy(alpha = if (palette.isDark) 0.30f else 0.22f), tile.tint.copy(alpha = 0.06f)),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(fill)
                    .border(1.dp, tile.tint.copy(alpha = if (solid) 0.0f else 0.30f), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = null,
                    tint = if (solid) (if (tile.tint.isBright()) NeoOnSun else Color.White) else neoInk(tile.tint),
                    modifier = Modifier.size(iconBox * 0.46f)
                )
            }
            val badge = tile.badge
            if (!badge.isNullOrBlank()) {
                Text(
                    text = badge,
                    color = if (tile.badgeColor.isBright()) NeoOnSun else Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 10.dp, y = (-6).dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(tile.badgeColor)
                        .border(1.5.dp, palette.card, RoundedCornerShape(99.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = tile.label,
            color = palette.textPrimary,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

/** Tiles laid out [columns] to a row; short rows keep their spacing. */
@Composable
fun HubTileGrid(
    tiles: List<HubTile>,
    modifier: Modifier = Modifier,
    columns: Int = 4,
    iconBox: Dp = 54.dp,
    solid: Boolean = false,
    onLongPress: ((HubTile) -> Unit)? = null
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        tiles.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { tile ->
                    HubTileView(
                        tile = tile,
                        modifier = Modifier.weight(1f),
                        iconBox = iconBox,
                        solid = solid,
                        onLongPress = onLongPress?.let { lp -> { lp(tile) } }
                    )
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Section card: a coloured rule, the title in the display face, a serif tagline, then the grid. */
@Composable
fun HubSectionCard(
    section: HubSection,
    modifier: Modifier = Modifier,
    index: Int = 0,
    onLongPress: ((HubTile) -> Unit)? = null
) {
    val palette = LocalIbmsPalette.current
    NeoCard(modifier = modifier.fillMaxWidth().neoRise(index).testTag("hub_section_${section.key.lowercase()}")) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .width(4.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Brush.verticalGradient(listOf(section.accent, section.accent.copy(alpha = 0.25f))))
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = section.title,
                        color = palette.textPrimary,
                        fontFamily = NovaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1
                    )
                    Text(
                        text = section.tagline,
                        style = NeoSerifTagline.copy(fontSize = 14.sp),
                        color = palette.textSecondary,
                        maxLines = 1
                    )
                }
                Text(
                    text = "${section.tiles.size}",
                    color = neoInk(section.accent),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(section.accent.copy(alpha = 0.14f))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            HubTileGrid(section.tiles, onLongPress = onLongPress)
        }
    }
}

/** "Aapke shortcuts": the user's pinned tiles on solid colour keys, with an edit key. */
@Composable
fun HubFavouritesCard(
    tiles: List<HubTile>,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    NeoCard(modifier = modifier.fillMaxWidth().testTag("hub_favourites")) {
        Column(Modifier.padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = tx("Aapke shortcuts", "Your shortcuts"),
                        color = palette.textPrimary,
                        fontFamily = NovaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = tx("Kisi bhi button ko dabake rakho to yahan pin ho jayega", "Long-press any button to pin it here"),
                        color = palette.textSecondary,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(palette.cardMuted)
                        .border(1.dp, palette.border, RoundedCornerShape(99.dp))
                        .neoPressable(scaleTo = 0.94f, onClick = onEdit)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("hub_edit_shortcuts"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(14.dp))
                    Text(tx("Badlo", "Edit"), color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))
            if (tiles.isEmpty()) {
                Text(
                    text = tx("Abhi koi shortcut nahi. 'Badlo' dabake chuno.", "No shortcuts yet. Tap 'Edit' to choose."),
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            } else {
                HubTileGrid(tiles, iconBox = 56.dp, solid = true)
            }
        }
    }
}

/** Small round count used on section headers and drawer rows. */
@Composable
fun HubCountDot(count: Int, color: Color = NeoSun, modifier: Modifier = Modifier) {
    if (count <= 0) return
    Box(
        modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else "$count",
            color = if (color.isBright()) NeoOnSun else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
