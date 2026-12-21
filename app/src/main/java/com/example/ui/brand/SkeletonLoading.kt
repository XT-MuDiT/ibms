package com.example.ui.brand

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalIbmsPalette

/**
 * First-open loading: a faint drafting grid with grey blocks shaped like the home screen,
 * a soft light sweeping across them. Feels like the app is already there, just filling in.
 */
@Composable
fun SkeletonHomeLoading(caption: String, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    val t = rememberInfiniteTransition(label = "skeleton")
    val sweep by t.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "skeleton_sweep"
    )
    val base = if (palette.isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f)
    val shine = if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.85f)
    val gridLine = if (palette.isDark) Color.White.copy(alpha = 0.045f) else Color.Black.copy(alpha = 0.05f)

    Box(modifier.fillMaxSize().background(palette.canvas).testTag("skeleton_loading")) {
        // drafting grid
        Canvas(Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var x = 0f
            while (x < size.width) { drawLine(gridLine, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
            var y = 0f
            while (y < size.height) { drawLine(gridLine, Offset(0f, y), Offset(size.width, y), 1f); y += step }
        }
        // the light that slides across every block
        val brush = { w: Float ->
            Brush.linearGradient(
                colors = listOf(base, shine, base),
                start = Offset(w * sweep - 220f, 0f),
                end = Offset(w * sweep + 220f, 220f)
            )
        }
        Column(
            Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Bone(44.dp, 44.dp, CircleShape, brush)
                Bone(null, 44.dp, RoundedCornerShape(50), brush, Modifier.weight(1f))
            }
            Bone(120.dp, 12.dp, RoundedCornerShape(6.dp), brush)
            Bone(200.dp, 22.dp, RoundedCornerShape(8.dp), brush)
            Bone(null, 168.dp, RoundedCornerShape(26.dp), brush, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Bone(null, 74.dp, RoundedCornerShape(20.dp), brush, Modifier.weight(1f))
                Bone(null, 74.dp, RoundedCornerShape(20.dp), brush, Modifier.weight(1f))
            }
            Bone(90.dp, 10.dp, RoundedCornerShape(5.dp), brush)
            repeat(2) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    repeat(4) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Bone(56.dp, 56.dp, CircleShape, brush)
                            Bone(44.dp, 9.dp, RoundedCornerShape(5.dp), brush)
                        }
                    }
                }
            }
        }
        Text(
            caption,
            color = palette.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 28.dp)
        )
    }
}

@Composable
private fun Bone(width: Dp?, height: Dp, shape: Shape, brush: (Float) -> Brush, modifier: Modifier = Modifier) {
    val m = (if (width != null) modifier.width(width) else modifier).height(height).clip(shape)
    Canvas(m) { drawRect(brush(1100f)) }
}
