package com.example.ui.nova

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaBodyFamily
import com.example.ui.theme.NovaDisplayFamily

/**
 * The menu that opens from the big plus button: a dimmed backdrop and a card that pops up
 * just above the bottom bar with four shortcuts. Tapping the backdrop closes it.
 * Same permission flags and callbacks as the old PlusActionLauncherOverlay, so it is a drop-in.
 */
@Composable
fun NovaQuickSheet(
    visible: Boolean,
    strings: NovaStrings,
    canSale: Boolean,
    canPurchase: Boolean,
    canStock: Boolean,
    canCashbook: Boolean,
    onDismiss: () -> Unit,
    onOpenSale: () -> Unit,
    onOpenPurchase: () -> Unit,
    onOpenAddStock: () -> Unit,
    onOpenCashbook: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val haptic = LocalHapticFeedback.current
    val bottomOrigin = TransformOrigin(0.5f, 1f)
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(160))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(160)) + scaleIn(
                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
                initialScale = 0.7f,
                transformOrigin = bottomOrigin
            ),
            exit = fadeOut(tween(110)) + scaleOut(
                animationSpec = tween(140),
                targetScale = 0.85f,
                transformOrigin = bottomOrigin
            )
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 124.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Brush.verticalGradient(listOf(if (palette.isDark) Color(0xFF212128) else Color.White, palette.card)))
                    .border(1.dp, Brush.verticalGradient(listOf(if (palette.isDark) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.06f), palette.border)), RoundedCornerShape(30.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.sheetTitle,
                    color = palette.textPrimary,
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NovaSheetTile(strings.sheetSale, R.drawable.ic_nova_bill, primary = true, enabled = canSale, modifier = Modifier.weight(1f)) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onDismiss(); onOpenSale()
                    }
                    NovaSheetTile(strings.sheetPurchase, R.drawable.ic_nova_cart, primary = false, enabled = canPurchase, modifier = Modifier.weight(1f)) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onDismiss(); onOpenPurchase()
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NovaSheetTile(strings.sheetAddItem, R.drawable.ic_nova_box, primary = false, enabled = canStock, modifier = Modifier.weight(1f)) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onDismiss(); onOpenAddStock()
                    }
                    NovaSheetTile(strings.sheetCash, R.drawable.ic_nova_wallet, primary = false, enabled = canCashbook, modifier = Modifier.weight(1f)) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onDismiss(); onOpenCashbook()
                    }
                }
            }
        }
    }
}

@Composable
private fun NovaSheetTile(
    label: String,
    @DrawableRes icon: Int,
    primary: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val content = if (primary) NeoOnSun else palette.textPrimary
    val tileShape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(tileShape)
            .background(
                if (primary) Brush.verticalGradient(listOf(Color(0xFFC4D6B9), NeoSun))
                else Brush.verticalGradient(listOf(palette.cardMuted, palette.cardMuted))
            )
            .border(1.dp, if (primary) NeoSun else palette.border, tileShape)
            .neoPressable(enabled = enabled, scaleTo = 0.94f, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(painter = painterResource(icon), contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        Text(
            text = label,
            color = content,
            fontFamily = NovaBodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            maxLines = 1
        )
    }
}
