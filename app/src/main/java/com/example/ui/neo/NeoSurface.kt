package com.example.ui.neo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalIbmsPalette

/**
 * Raised card: a soft vertical gradient fill, a hairline border that is brighter on the top left
 * (as if lit from above) and, in light mode, a gentle shadow. Optional [glow] adds a coloured bloom in the top right corner.
 */
@Composable
fun NeoCard(
    modifier: Modifier = Modifier,
    shape: Shape = NeoShapes.card,
    container: Color = Color.Unspecified,
    glow: Color = Color.Unspecified,
    borderColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIbmsPalette.current
    val base = if (container == Color.Unspecified) palette.card else container
    val top = if (palette.isDark) lerp(base, Color.White, 0.05f) else base
    val bottom = if (palette.isDark) base else lerp(base, Color(0xFFF1EDE2), 0.55f)
    val hi = if (palette.isDark) Color.White.copy(alpha = 0.17f) else Color.Black.copy(alpha = 0.11f)
    val lo = if (palette.isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.05f)
    val borderBrush: Brush = if (borderColor == Color.Unspecified) {
        Brush.linearGradient(listOf(hi, lo), start = Offset.Zero, end = Offset(900f, 900f))
    } else {
        SolidColor(borderColor)
    }
    var chain = modifier
    if (!palette.isDark) {
        chain = chain.shadow(
            elevation = 7.dp,
            shape = shape,
            clip = false,
            ambientColor = Color(0x14000000),
            spotColor = Color(0x22000000)
        )
    }
    chain = chain
        .clip(shape)
        .background(Brush.verticalGradient(listOf(top, bottom)))
    if (glow != Color.Unspecified) {
        chain = chain.drawBehind {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = if (palette.isDark) 0.28f else 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.0f),
                    radius = size.width * 0.75f
                )
            )
        }
    }
    chain = chain.border(1.dp, borderBrush, shape)
    if (onClick != null) chain = chain.neoPressable(scaleTo = 0.985f, onClick = onClick)
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides palette.textPrimary
    ) {
        Column(modifier = chain, content = content)
    }
}

/**
 * Hero card: always dark, with a warm glow and a sheen of light that sweeps across it now and then.
 * Text placed on it should use light colours in both themes.
 */
@Composable
fun NeoHeroCard(
    modifier: Modifier = Modifier,
    shape: Shape = androidx.compose.foundation.shape.RoundedCornerShape(30.dp),
    accent: Color = Color(0xFFFFC53D),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIbmsPalette.current
    var chain = modifier
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(palette.heroStart, palette.heroMid, palette.heroEnd),
                start = Offset.Zero,
                end = Offset(1000f, 1400f)
            )
        )
        .drawBehind {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(size.width * 1.0f, size.height * 0.0f),
                    radius = size.width * 0.85f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.0f, size.height * 1.0f),
                    radius = size.width * 0.7f
                )
            )
        }
        .border(
            1.dp,
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.05f), accent.copy(alpha = 0.25f)),
                start = Offset.Zero,
                end = Offset(1000f, 1000f)
            ),
            shape
        )
        .neoSheen()
    if (onClick != null) chain = chain.neoPressable(scaleTo = 0.985f, onClick = onClick)
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides Color(0xFFF6F4EF)
    ) {
        Column(modifier = chain, content = content)
    }
}
