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
            // CRED-style key: a ring with a line icon; pinned shortcuts are solid ink discs
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(if (solid) palette.textPrimary else palette.card)
                    .border(1.dp, if (solid) palette.textPrimary else palette.border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = null,
                    tint = if (solid) palette.canvas else palette.textPrimary,
                    modifier = Modifier.size(iconBox * 0.42f)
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
            fontWeight = FontWeight.Medium,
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
    Column(modifier.fillMaxWidth().neoRise(index).testTag("hub_section_${section.key.lowercase()}")) {
        Row(Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = section.title.uppercase(),
                color = palette.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Text("${section.tiles.size}", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        HubTileGrid(section.tiles, onLongPress = onLongPress)
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border.copy(alpha = 0.6f)))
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
    Column(modifier.fillMaxWidth().testTag("hub_favourites")) {
        Row(Modifier.padding(start = 4.dp, end = 0.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = tx("AAPKE SHORTCUTS", "YOUR SHORTCUTS"),
                color = palette.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.weight(1f)
            )
            Row(
                Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(99.dp))
                    .neoPressable(scaleTo = 0.94f, onClick = onEdit)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("hub_edit_shortcuts"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(13.dp))
                Text(tx("badlo", "edit"), color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (tiles.isEmpty()) {
            Text(
                text = tx("Kisi bhi button ko dabake rakho, yahan pin ho jayega.", "Long-press any button to pin it here."),
                color = palette.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 10.dp)
            )
        } else {
            HubTileGrid(tiles, iconBox = 58.dp, solid = true)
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
