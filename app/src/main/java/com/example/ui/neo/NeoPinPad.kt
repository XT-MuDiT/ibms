package com.example.ui.neo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoSun

/**
 * A PIN entry made of [length] dots and a round 3x4 keypad. It replaces the soft-keyboard text field
 * for quick PINs: bigger targets, no keyboard jumping up, and the dots never show the digits.
 * [shakeKey] changes to make the dots shake once (use it when a PIN was wrong).
 * [onDark] switches the keys to light-on-dark so the pad can sit inside an always-dark hero card.
 */
@Composable
fun NeoPinPad(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 4,
    onDark: Boolean = false,
    shakeKey: Any? = null,
    tag: String = "neo_pin_pad"
) {
    val palette = LocalIbmsPalette.current
    val shake = remember { Animatable(0f) }
    LaunchedEffect(shakeKey) {
        if (shakeKey == null) return@LaunchedEffect
        listOf(14f, -12f, 9f, -6f, 0f).forEach { shake.animateTo(it, spring(stiffness = 900f)) }
    }
    val keyFill = if (onDark) Color.White.copy(alpha = 0.08f) else palette.cardMuted
    val keyBorder = if (onDark) Color.White.copy(alpha = 0.14f) else palette.border
    val keyText = if (onDark) Color(0xFFF1F2E8) else palette.textPrimary
    val dotOff = if (onDark) Color.White.copy(alpha = 0.22f) else palette.border

    Column(
        modifier = modifier.fillMaxWidth().testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier
                .offset(x = shake.value.dp)
                .semantics { contentDescription = "PIN, ${value.length} of $length digits entered" },
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(length) { i ->
                val on = i < value.length
                val scale by animateFloatAsState(if (on) 1f else 0.62f, spring(dampingRatio = 0.5f, stiffness = 700f), label = "pin_dot")
                Box(
                    Modifier
                        .size(18.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(if (on) NeoSun else dotOff)
                )
            }
        }

        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    row.forEach { d ->
                        PadKey(d, keyFill, keyBorder, keyText) { if (value.length < length) onValueChange(value + d) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp))
                PadKey("0", keyFill, keyBorder, keyText) { if (value.length < length) onValueChange(value + "0") }
                PadKey("\u232B", Color.Transparent, Color.Transparent, keyText, description = "Delete") {
                    if (value.isNotEmpty()) onValueChange(value.dropLast(1))
                }
            }
        }
    }
}

@Composable
private fun PadKey(
    label: String,
    fill: Color,
    border: Color,
    text: Color,
    description: String = label,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(fill)
            .border(1.dp, border, CircleShape)
            .neoPressable(scaleTo = 0.9f, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall,
            color = text
        )
    }
}
