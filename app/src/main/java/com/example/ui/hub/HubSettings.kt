package com.example.ui.hub

import com.example.ui.util.tx
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoChip
import com.example.ui.neo.NeoSearchField
import com.example.ui.neo.NeoSegmented
import com.example.ui.neo.NeoTopBar
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk

private val Languages = listOf(AppLanguage.EN, AppLanguage.HI, AppLanguage.HINGLISH)
private val LanguageNames = listOf("English", "हिन्दी", "Hinglish")

/**
 * Settings, the short way: look (theme, language) on top, a search box, then every setting
 * as a button in small groups. Nothing is hidden in long lists any more.
 */
@Composable
fun HubSettingsScreen(
    sections: List<HubSection>,
    isDark: Boolean,
    language: AppLanguage,
    onToggleDark: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var query by remember { mutableStateOf("") }
    val shown = remember(query, sections) {
        sections.map { sec -> sec.copy(tiles = sec.tiles.filter { it.matches(query) }) }.filter { it.tiles.isNotEmpty() }
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .testTag("hub_settings")
    ) {
        NeoTopBar(title = "Settings", overline = tx("Sab kuch ek jagah", "Everything in one place"), onBack = onBack)
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 60.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeoSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = tx("Setting dhundo: PIN, printer, theme…", "Search settings: PIN, printer, theme…"),
                    modifier = Modifier.testTag("hub_settings_search")
                )
            }
            if (query.isBlank()) {
                item {
                    NeoCard(Modifier.fillMaxWidth().neoRise(0)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Look", color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            NeoSegmented(
                                options = listOf("Light", "Dark"),
                                selectedIndex = if (isDark) 1 else 0,
                                onSelect = { onToggleDark(it == 1) }
                            )
                            NeoSegmented(
                                options = LanguageNames,
                                selectedIndex = Languages.indexOf(language).coerceAtLeast(0),
                                onSelect = { onSelectLanguage(Languages[it]) }
                            )
                        }
                    }
                }
            }
            shown.forEachIndexed { i, section ->
                item(key = section.key) { HubSectionCard(section = section, index = i + 1) }
            }
            if (shown.isEmpty()) {
                item {
                    Text(
                        tx("‘$query’ naam ki koi setting nahi mili.", "No setting called ‘$query’."),
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            }
        }
    }
}

/** Small picker for the app language, used by the "Bhasha" tile. */
@Composable
fun HubLanguageDialog(
    visible: Boolean,
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val palette = LocalIbmsPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = { Text(tx("App ki bhasha", "App language"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold) },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Languages.forEachIndexed { i, lang ->
                    NeoChip(
                        label = LanguageNames[i],
                        selected = lang == current,
                        onClick = {
                            onSelect(lang)
                            onDismiss()
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tx("Theek hai", "OK"), color = palette.textPrimary) }
        }
    )
}

/**
 * Picks up to [max] tiles for "Aapke shortcuts". Tiles are shown in their sections with a tick.
 */
@Composable
fun HubShortcutEditor(
    visible: Boolean,
    sections: List<HubSection>,
    selectedKeys: List<String>,
    max: Int = 8,
    onSave: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = visible, onBack = onDismiss)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + slideInVertically(tween(280)) { it / 6 },
        exit = fadeOut(tween(160)) + slideOutVertically(tween(220)) { it / 8 }
    ) {
        val palette = LocalIbmsPalette.current
        val picked = remember(selectedKeys) { mutableStateListOf<String>().apply { addAll(selectedKeys) } }
        Column(
            Modifier
                .fillMaxSize()
                .background(palette.canvas)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("hub_shortcut_editor")
        ) {
            NeoTopBar(title = tx("Shortcuts chuno", "Choose shortcuts"), overline = tx("${picked.size} / $max chune", "${picked.size} / $max picked"), onBack = onDismiss) {
                Text(
                    text = "Save",
                    color = NeoOnSun,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(NeoSun)
                        .neoPressable(scaleTo = 0.94f) {
                            onSave(picked.toList())
                            onDismiss()
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("hub_shortcut_save")
                )
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sections.forEach { section ->
                    item(key = "h_${section.key}") {
                        Text(
                            section.title.uppercase(),
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(top = 14.dp, bottom = 2.dp)
                        )
                    }
                    section.tiles.forEach { tile ->
                        item(key = "s_${section.key}_${tile.key}") {
                            val on = tile.key in picked
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (on) NeoSun.copy(alpha = 0.14f) else palette.card)
                                    .border(1.dp, if (on) NeoSun else palette.border, RoundedCornerShape(18.dp))
                                    .neoPressable(scaleTo = 0.98f) {
                                        if (on) picked.remove(tile.key) else if (picked.size < max) picked.add(tile.key)
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tile.tint.copy(alpha = if (palette.isDark) 0.22f else 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(tile.icon, contentDescription = null, tint = neoInk(tile.tint), modifier = Modifier.size(20.dp))
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(tile.label, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    if (tile.hint.isNotBlank()) {
                                        Text(tile.hint, color = palette.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Box(
                                    Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (on) NeoSun else palette.cardMuted)
                                        .border(1.dp, if (on) NeoSun else palette.border, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (on) Icon(Icons.Default.Check, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}
