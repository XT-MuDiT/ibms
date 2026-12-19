package com.example.ui.nova

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaBodyFamily

/** The four places the bottom bar can take you. The big plus in the middle is separate. */
enum class NovaTab(@DrawableRes val icon: Int) {
    HOME(R.drawable.ic_nova_home),
    KHATA(R.drawable.ic_nova_users),
    STOCK(R.drawable.ic_nova_box),
    MORE(R.drawable.ic_nova_grid)
}

/**
 * Nova floating bottom bar: four tabs, a raised saffron plus button in the middle, and a
 * soft highlight that slides (with a little spring) to whichever tab is active.
 * `selected = null` hides the highlight (used when the open tab is not one of the four).
 */
@Composable
fun NovaBottomBar(
    selected: NovaTab?,
    isMenuOpen: Boolean,
    strings: NovaStrings,
    onSelect: (NovaTab) -> Unit,
    onToggleMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val haptic = LocalHapticFeedback.current
    val fabRotation by animateFloatAsState(
        targetValue = if (isMenuOpen) 135f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "nova_fab_rotation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            // A soft fade so scrolling content does not show through the gap around the bar.
            .background(Brush.verticalGradient(0f to Color.Transparent, 0.5f to palette.canvas))
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 30.dp, bottom = 14.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .shadow(14.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.25f), spotColor = Color.Black.copy(alpha = 0.25f))
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(if (palette.isDark) Color(0xFF1F1F25) else Color.White, palette.card)))
                .border(1.dp, Brush.verticalGradient(listOf(if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.06f), palette.border)), CircleShape)
        ) {
            val slotWidth = maxWidth / 5
            val slotIndex = when (selected) {
                NovaTab.HOME -> 0
                NovaTab.KHATA -> 1
                NovaTab.STOCK -> 3
                NovaTab.MORE -> 4
                null -> 0
            }
            val indicatorX by animateDpAsState(
                targetValue = slotWidth * slotIndex + (slotWidth - 58.dp) / 2,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
                label = "nova_indicator_x"
            )
            val indicatorAlpha by animateFloatAsState(
                targetValue = if (selected == null) 0f else 1f,
                label = "nova_indicator_alpha"
            )
            Box(
                modifier = Modifier
                    .offset(x = indicatorX, y = 10.dp)
                    .size(width = 58.dp, height = 50.dp)
                    .graphicsLayer { alpha = indicatorAlpha }
                    .clip(RoundedCornerShape(25.dp))
                    .background(NeoSun.copy(alpha = if (palette.isDark) 0.14f else 0.30f))
                    .border(1.dp, NeoSun.copy(alpha = 0.40f), RoundedCornerShape(25.dp))
            )
            Row(modifier = Modifier.fillMaxSize()) {
                NovaTabItem(NovaTab.HOME, strings.navHome, selected == NovaTab.HOME) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSelect(NovaTab.HOME) }
                NovaTabItem(NovaTab.KHATA, strings.navKhata, selected == NovaTab.KHATA) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSelect(NovaTab.KHATA) }
                Spacer(modifier = Modifier.weight(1f))
                NovaTabItem(NovaTab.STOCK, strings.navStock, selected == NovaTab.STOCK) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSelect(NovaTab.STOCK) }
                NovaTabItem(NovaTab.MORE, strings.navMore, selected == NovaTab.MORE) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSelect(NovaTab.MORE) }
            }
        }

        // Raised plus key: a darker edge sits under the sun face so it reads like a physical button.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-24).dp)
                .size(width = 64.dp, height = 70.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(64.dp)
                    .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = NeoSun, spotColor = NeoSun)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFB07A00))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(64.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFD36E), NeoSun)))
                    .neoPressable(scaleTo = 0.92f) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleMenu()
                    }
                    .semantics { contentDescription = strings.fabLabel },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nova_plus),
                    contentDescription = null,
                    tint = NeoOnSun,
                    modifier = Modifier.size(28.dp).rotate(fabRotation)
                )
            }
        }
    }
}

@Composable
private fun RowScope.NovaTabItem(
    tab: NovaTab,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val tint by animateColorAsState(
        targetValue = if (isSelected) palette.accentPurple else palette.textSecondary,
        label = "nova_tab_tint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
        label = "nova_tab_scale"
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics(mergeDescendants = true) { selected = isSelected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(tab.icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(23.dp).graphicsLayer { scaleX = iconScale; scaleY = iconScale }
        )
        Text(
            text = label,
            color = tint,
            fontFamily = NovaBodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}
