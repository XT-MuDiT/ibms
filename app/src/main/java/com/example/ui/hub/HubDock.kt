package com.example.ui.hub

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.neo.NeoSearchField
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.util.tx

/** The dock is always ink-black, in light and dark, like a premium card. */
private val DockInk = Color(0xFF0A0A0A)
private val DockIdle = Color(0xFF8A8A92)

enum class DockTab { HOME, KHATA, STOCK, MORE }

/**
 * Bottom dock: four quiet outline tabs and one raised round key in the middle for "new bill".
 * Sits over the home; the home leaves room at its bottom.
 */
@Composable
fun HubDock(
    selected: DockTab,
    plusOpen: Boolean,
    onHome: () -> Unit,
    onKhata: () -> Unit,
    onPlus: () -> Unit,
    onStock: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxWidth().testTag("hub_dock"), contentAlignment = Alignment.BottomCenter) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .background(DockInk)
                .navigationBarsPadding()
                .height(66.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockItem(Icons.Default.Home, tx("home", "home"), selected == DockTab.HOME, "dock_home", Modifier.weight(1f), onHome)
            DockItem(Icons.AutoMirrored.Filled.MenuBook, tx("khata", "ledger"), selected == DockTab.KHATA, "dock_khata", Modifier.weight(1f), onKhata)
            Column(Modifier.weight(1.1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(30.dp))
                Text(
                    tx("naya bill", "new bill"),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp
                )
            }
            DockItem(Icons.Default.Inventory2, tx("maal", "stock"), selected == DockTab.STOCK, "dock_stock", Modifier.weight(1f), onStock)
            DockItem(Icons.Default.Apps, tx("sab kuch", "more"), selected == DockTab.MORE, "dock_more", Modifier.weight(1f), onMore)
        }
        // raised key
        val turn by animateFloatAsState(if (plusOpen) 45f else 0f, spring(dampingRatio = 0.55f, stiffness = 500f), label = "dock_plus_turn")
        Box(
            Modifier
                .navigationBarsPadding()
                .padding(bottom = 30.dp)
                .size(66.dp)
                .shadow(14.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
                .clip(CircleShape)
                .background(DockInk)
                .border(2.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                .padding(6.dp)
                .clip(CircleShape)
                .background(Color.White)
                .neoPressable(scaleTo = 0.9f, onClick = onPlus)
                .testTag("dock_plus"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = tx("Naya bill", "New bill"),
                tint = DockInk,
                modifier = Modifier.size(30.dp).rotate(turn)
            )
        }
    }
}

@Composable
private fun DockItem(icon: ImageVector, label: String, selected: Boolean, tag: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.neoPressable(scaleTo = 0.9f, onClick = onClick).padding(vertical = 6.dp).testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) Color.White else DockIdle, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            color = if (selected) Color.White else DockIdle,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
        Spacer(Modifier.height(3.dp))
        Box(Modifier.size(4.dp).clip(CircleShape).background(if (selected) Color.White else Color.Transparent))
    }
}

/**
 * "Sab kuch": every feature on one page, as outline icons in rings, grouped under small spaced
 * capitals, with search on top. Same tiles as the home sections.
 */
@Composable
fun HubMoreScreen(
    visible: Boolean,
    sections: List<HubSection>,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 6 },
        exit = fadeOut() + slideOutVertically { it / 6 }
    ) {
        BackHandler(onBack = onDismiss)
        HubMoreContent(sections = sections, onDismiss = onDismiss)
    }
}

@Composable
fun HubMoreContent(sections: List<HubSection>, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    var query by remember { mutableStateOf("") }
    val shown = remember(sections, query) {
        sections.map { it.copy(tiles = it.tiles.filter { t -> t.matches(query) }) }.filter { it.tiles.isNotEmpty() }
    }
    Column(modifier.fillMaxSize().background(palette.canvas).testTag("hub_more")) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 8.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("hub_more_back")) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).border(1.dp, palette.border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx("Peeche", "Back"), tint = palette.textPrimary, modifier = Modifier.size(19.dp))
                }
            }
            Spacer(Modifier.width(6.dp))
            Text(
                tx("sab kuch", "everything"),
                color = palette.textPrimary,
                fontFamily = NovaDisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            )
        }
        NeoSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = tx("Feature dhundo: bill, khata, printer…", "Search features: bill, ledger, printer…"),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp).testTag("hub_more_search")
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 140.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (shown.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        tx("‘$query’ naam ka kuch nahi mila", "Nothing called ‘$query’"),
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp)
                    )
                }
            }
            shown.forEach { section ->
                item(span = { GridItemSpan(maxLineSpan) }, key = "h_" + section.key) {
                    Text(
                        section.title.uppercase(),
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(start = 8.dp, top = 22.dp, bottom = 10.dp)
                    )
                }
                items(section.tiles, key = { "t_" + section.key + "_" + it.key }) { tile ->
                    MoreTile(tile) { onDismiss(); tile.onClick() }
                }
            }
        }
    }
}

@Composable
private fun MoreTile(tile: HubTile, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Column(
        Modifier
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .neoPressable(scaleTo = 0.92f, onClick = onClick)
            .testTag("more_tile_${tile.key}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .border(1.dp, palette.border, CircleShape)
                    .background(palette.card),
                contentAlignment = Alignment.Center
            ) {
                Icon(tile.icon, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(24.dp))
            }
            if (tile.badge != null) {
                Text(
                    tile.badge,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-2).dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (tile.badgeColor == Color.Unspecified) NeoCoral else tile.badgeColor)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            tile.label,
            color = palette.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 14.sp
        )
    }
}
