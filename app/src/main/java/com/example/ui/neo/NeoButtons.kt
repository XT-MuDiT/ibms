package com.example.ui.neo

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoSunInk

object NeoShapes {
    val button: Shape = RoundedCornerShape(16.dp)
    val card: Shape = RoundedCornerShape(22.dp)
    val tile: Shape = RoundedCornerShape(18.dp)
    val pill: Shape = RoundedCornerShape(50)
}

/**
 * The face of a button sits on a darker "edge". Pressing pushes the face down over the edge with a spring,
 * like a physical key. The edge takes up the bottom [edgeHeight] of the space the caller gives the button.
 */
@Composable
internal fun NeoPlunk(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    shape: Shape,
    face: Color,
    edge: Color,
    contentColor: Color,
    border: BorderStroke?,
    contentPadding: PaddingValues,
    edgeHeight: Dp,
    interactionSource: MutableInteractionSource?,
    content: @Composable RowScope.() -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val travel by animateDpAsState(
        targetValue = if (pressed && enabled) edgeHeight else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "neo_plunk"
    )
    val faceBrush = remember(face) { androidx.compose.ui.graphics.SolidColor(face) }
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 900f),
        label = "neo_press_scale"
    )
    // propagateMinConstraints: when the caller forces a width (weight, fillMaxWidth) the face stretches to it
    Box(modifier = modifier.defaultMinSize(minWidth = 56.dp, minHeight = 40.dp + edgeHeight), propagateMinConstraints = true) {
        if (enabled) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(top = edgeHeight)
                    .clip(shape)
                    .background(edge)
            )
        }
        Box(
            modifier = Modifier
                .padding(bottom = edgeHeight)
                .graphicsLayer { translationY = travel.toPx(); scaleX = pressScale; scaleY = pressScale }
                .clip(shape)
                .background(faceBrush)
                .then(if (border != null) Modifier.border(border, shape) else Modifier)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                    Row(
                        modifier = Modifier.padding(contentPadding),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        content = content
                    )
                }
            }
        }
    }
}

private val NeoButtonPadding = PaddingValues(horizontal = 22.dp, vertical = 11.dp)

/** Default colours for a primary button: bright sun face, dark ink. Same in light and dark. */
object NeoButtonDefaults {
    @Composable
    fun sun(): ButtonColors = ButtonDefaults.buttonColors(containerColor = NeoSun, contentColor = NeoOnSun)
}

private fun ensureReadable(face: Color, requested: Color): Color = when {
    requested == Color.Unspecified -> if (face.luminance() > 0.42f) NeoOnSun else Color.White
    requested == Color.White && face.luminance() > 0.42f -> NeoOnSun
    else -> requested
}

private fun edgeFor(face: Color): Color = lerp(face, Color.Black, 0.46f)

/**
 * Drop-in replacement for Material3 Button with the same parameters, so only the import changes.
 * Accent buttons become a bright sun face with dark ink, other colours keep their hue and get a 3D edge.
 */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = NeoShapes.button,
    colors: ButtonColors = NeoButtonDefaults.sun(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = NeoButtonPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val rawFace = if (enabled) colors.containerColor else colors.disabledContainerColor
    val pal = LocalIbmsPalette.current
    // Every "go ahead" colour (old sun, sage, emerald, indigo) becomes the one primary key.
    val isPrimary = rawFace == NeoSun || rawFace == NeoSunInk || rawFace == pal.accentPurple || rawFace == pal.accentEmerald ||
        rawFace == com.example.ui.theme.FintechEmerald || rawFace == com.example.ui.theme.FintechIndigo || rawFace == com.example.ui.theme.ObsidianPrimary
    // Primary actions are ink-black on light and ivory on dark, like a premium card app.
    val face = if (isPrimary) (if (com.example.ui.theme.isIbmsDarkThemePublic) Color(0xFFEFF1E4) else Color(0xFF14160F)) else rawFace
    val rawContent = if (enabled) colors.contentColor else colors.disabledContentColor
    val content0 = when {
        !enabled -> rawContent
        isPrimary -> if (com.example.ui.theme.isIbmsDarkThemePublic) Color(0xFF0A0A0A) else Color(0xFFF1F2E8)
        else -> ensureReadable(face, rawContent)
    }
    val isDarkFace = face.luminance() < 0.06f
    val outline = border ?: if (isDarkFace && enabled) BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)) else null
    NeoPlunk(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        face = face,
        edge = if (isDarkFace) Color.Black.copy(alpha = 0.55f) else edgeFor(face),
        contentColor = content0,
        border = outline,
        contentPadding = contentPadding,
        edgeHeight = 0.dp,
        interactionSource = interactionSource,
        content = content
    )
}

/** Quieter sibling: a raised dark (or white) key with a hairline border. Same parameters as Material3. */
@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = NeoShapes.button,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = NeoButtonPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val palette = LocalIbmsPalette.current
    val face = if (colors.containerColor == Color.Transparent || colors.containerColor == Color.Unspecified) palette.card else colors.containerColor
    val contentColor = when {
        !enabled -> colors.disabledContentColor
        colors.contentColor == Color.Unspecified -> palette.textPrimary
        else -> colors.contentColor
    }
    val outline = border ?: BorderStroke(1.dp, palette.border)
    NeoPlunk(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        face = face,
        edge = if (palette.isDark) Color.Black.copy(alpha = 0.6f) else lerp(palette.border, Color.Black, 0.25f),
        contentColor = contentColor,
        border = outline,
        contentPadding = contentPadding,
        edgeHeight = 0.dp,
        interactionSource = interactionSource,
        content = content
    )
}

/** Primary call to action with optional leading icon. */
@Composable
fun NeoPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    colors: ButtonColors = NeoButtonDefaults.sun()
) {
    Button(onClick = onClick, modifier = modifier, enabled = enabled, colors = colors) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Box(Modifier.size(8.dp))
        }
        Text(text)
    }
}

@Composable
fun NeoSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Box(Modifier.size(8.dp))
        }
        Text(text)
    }
}
