package com.example.ui.brand

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalIbmsPalette

/**
 * Hand-built vector illustrations in the app's sage palette. Each one is drawn with three shades per
 * object (lit top, mid left, shaded right) so it reads as a small 3D object, the way premium finance
 * apps illustrate their cards. Pure Canvas: no image files, crisp at any size, follows light and dark.
 */
object ArtColors {
    val sageLight = Color(0xFFD7E0C6)
    val sage = Color(0xFFA9BE9F)
    val sageMid = Color(0xFF789575)
    val sageDeep = Color(0xFF4C6848)
    val forest = Color(0xFF2F4330)
    val ivory = Color(0xFFF4F5E8)
    val ivoryShade = Color(0xFFDADDC4)
    val ink = Color(0xFF14160F)
    val clay = Color(0xFFD9A07F)
    val clayDeep = Color(0xFFB0735A)
    val gold = Color(0xFFD9C27A)
    val goldDeep = Color(0xFFA9914A)
}

private fun DrawScope.shadowEllipse(cx: Float, cy: Float, w: Float, h: Float, dark: Boolean) {
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color.Black.copy(alpha = if (dark) 0.5f else 0.18f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w / 2f
        ),
        topLeft = Offset(cx - w / 2f, cy - h / 2f),
        size = Size(w, h)
    )
}

/** Isometric box: [cx],[cy] is the top corner nearest the viewer's top; a is half width, b half depth on screen, h height. */
private fun DrawScope.isoBox(cx: Float, cy: Float, a: Float, b: Float, h: Float, top: Color, left: Color, right: Color, tape: Color? = null) {
    val topFace = Path().apply {
        moveTo(cx, cy); lineTo(cx + a, cy + b); lineTo(cx, cy + 2 * b); lineTo(cx - a, cy + b); close()
    }
    val leftFace = Path().apply {
        moveTo(cx - a, cy + b); lineTo(cx, cy + 2 * b); lineTo(cx, cy + 2 * b + h); lineTo(cx - a, cy + b + h); close()
    }
    val rightFace = Path().apply {
        moveTo(cx + a, cy + b); lineTo(cx, cy + 2 * b); lineTo(cx, cy + 2 * b + h); lineTo(cx + a, cy + b + h); close()
    }
    drawPath(leftFace, left)
    drawPath(rightFace, right)
    drawPath(topFace, top)
    if (tape != null) {
        // a strip of tape across the top and down the front left face
        val t = a * 0.16f
        val tapeTop = Path().apply {
            moveTo(cx - a / 2f - t * 0.5f, cy + b / 2f + t * 0.25f)
            lineTo(cx - a / 2f + t * 0.5f, cy + b / 2f - t * 0.25f)
            lineTo(cx + a / 2f + t * 0.5f, cy + 1.5f * b - t * 0.25f)
            lineTo(cx + a / 2f - t * 0.5f, cy + 1.5f * b + t * 0.25f)
            close()
        }
        drawPath(tapeTop, tape)
    }
    val edge = Color.Black.copy(alpha = 0.08f)
    drawPath(topFace, edge, style = Stroke(width = 1.2f))
}

@Composable
private fun ArtCanvas(size: Dp, modifier: Modifier, draw: DrawScope.(dark: Boolean) -> Unit) {
    val dark = LocalIbmsPalette.current.isDark
    Canvas(modifier.size(size)) { draw(dark) }
}

/** Two stacked cartons and a small one: stock / godown. */
@Composable
fun ArtBoxes(size: Dp = 96.dp, modifier: Modifier = Modifier) = ArtCanvas(size, modifier) { dark ->
    val w = this.size.width
    shadowEllipse(w * 0.5f, w * 0.9f, w * 0.86f, w * 0.16f, dark)
    isoBox(w * 0.38f, w * 0.38f, w * 0.26f, w * 0.13f, w * 0.26f, ArtColors.sageLight, ArtColors.sage, ArtColors.sageMid, ArtColors.ivory)
    isoBox(w * 0.66f, w * 0.52f, w * 0.2f, w * 0.1f, w * 0.2f, ArtColors.clay.copy(alpha = 1f), ArtColors.clayDeep, Color(0xFF8E5B46), ArtColors.ivory)
    isoBox(w * 0.44f, w * 0.1f, w * 0.2f, w * 0.1f, w * 0.2f, ArtColors.ivory, ArtColors.ivoryShade, Color(0xFFBFC3A6), ArtColors.sageMid)
}

/** An open ledger book with a rupee coin resting on it: khata. */
@Composable
fun ArtLedger(size: Dp = 96.dp, modifier: Modifier = Modifier) = ArtCanvas(size, modifier) { dark ->
    val w = this.size.width
    shadowEllipse(w * 0.5f, w * 0.86f, w * 0.9f, w * 0.16f, dark)
    // book cover (back)
    val cover = Path().apply {
        moveTo(w * 0.08f, w * 0.52f); lineTo(w * 0.5f, w * 0.72f); lineTo(w * 0.92f, w * 0.52f)
        lineTo(w * 0.92f, w * 0.58f); lineTo(w * 0.5f, w * 0.8f); lineTo(w * 0.08f, w * 0.58f); close()
    }
    drawPath(cover, ArtColors.forest)
    // left page block
    val leftPage = Path().apply {
        moveTo(w * 0.1f, w * 0.48f); quadraticTo(w * 0.3f, w * 0.38f, w * 0.5f, w * 0.5f)
        lineTo(w * 0.5f, w * 0.7f); quadraticTo(w * 0.3f, w * 0.58f, w * 0.1f, w * 0.54f); close()
    }
    val rightPage = Path().apply {
        moveTo(w * 0.9f, w * 0.48f); quadraticTo(w * 0.7f, w * 0.38f, w * 0.5f, w * 0.5f)
        lineTo(w * 0.5f, w * 0.7f); quadraticTo(w * 0.7f, w * 0.58f, w * 0.9f, w * 0.54f); close()
    }
    drawPath(leftPage, ArtColors.ivory)
    drawPath(rightPage, ArtColors.ivoryShade)
    // ruled lines
    for (i in 0..2) {
        val y = w * (0.5f + i * 0.04f)
        drawLine(ArtColors.sage, Offset(w * 0.17f, y - w * 0.02f), Offset(w * 0.43f, y + w * 0.03f), strokeWidth = w * 0.012f)
        drawLine(ArtColors.sage.copy(alpha = 0.7f), Offset(w * 0.57f, y + w * 0.03f), Offset(w * 0.83f, y - w * 0.02f), strokeWidth = w * 0.012f)
    }
    // coin
    val cx = w * 0.66f; val cy = w * 0.3f; val r = w * 0.17f
    drawOval(ArtColors.goldDeep, topLeft = Offset(cx - r, cy - r * 0.62f + w * 0.035f), size = Size(2 * r, 1.24f * r))
    drawOval(ArtColors.gold, topLeft = Offset(cx - r, cy - r * 0.62f), size = Size(2 * r, 1.24f * r))
    drawOval(ArtColors.goldDeep.copy(alpha = 0.6f), topLeft = Offset(cx - r * 0.7f, cy - r * 0.43f), size = Size(1.4f * r, 0.86f * r), style = Stroke(w * 0.01f))
    // rupee mark on the coin face
    val s = r * 0.42f
    drawLine(ArtColors.goldDeep, Offset(cx - s, cy - s * 0.55f), Offset(cx + s, cy - s * 0.55f), strokeWidth = w * 0.018f)
    drawLine(ArtColors.goldDeep, Offset(cx - s, cy - s * 0.1f), Offset(cx + s, cy - s * 0.1f), strokeWidth = w * 0.018f)
    drawLine(ArtColors.goldDeep, Offset(cx - s * 0.3f, cy + s * 0.05f), Offset(cx + s * 0.5f, cy + s * 0.75f), strokeWidth = w * 0.018f)
}

/** A long till receipt curling at the bottom: bills. */
@Composable
fun ArtReceipt(size: Dp = 96.dp, modifier: Modifier = Modifier) = ArtCanvas(size, modifier) { dark ->
    val w = this.size.width
    shadowEllipse(w * 0.52f, w * 0.9f, w * 0.7f, w * 0.13f, dark)
    rotate(-8f, pivot = Offset(w * 0.5f, w * 0.5f)) {
        val l = w * 0.28f; val r = w * 0.72f; val t = w * 0.1f; val b = w * 0.84f
        // back shade
        drawRoundRect(ArtColors.ivoryShade, topLeft = Offset(l + w * 0.03f, t + w * 0.03f), size = Size(r - l, b - t), cornerRadius = CornerRadius(w * 0.03f))
        val paper = Path().apply {
            moveTo(l, t); lineTo(r, t); lineTo(r, b)
            val teeth = 6; val step = (r - l) / teeth
            for (i in teeth downTo 1) {
                lineTo(l + step * (i - 0.5f), b - w * 0.035f)
                lineTo(l + step * (i - 1), b)
            }
            close()
        }
        drawPath(paper, ArtColors.ivory)
        drawRect(ArtColors.sageMid, topLeft = Offset(l, t), size = Size(r - l, w * 0.06f))
        for (i in 0..4) {
            val y = t + w * (0.15f + i * 0.09f)
            drawLine(ArtColors.ink.copy(alpha = 0.22f), Offset(l + w * 0.05f, y), Offset(l + w * (0.22f + (i % 2) * 0.06f), y), strokeWidth = w * 0.018f)
            drawLine(ArtColors.ink.copy(alpha = 0.3f), Offset(r - w * 0.12f, y), Offset(r - w * 0.05f, y), strokeWidth = w * 0.018f)
        }
        drawLine(ArtColors.ink.copy(alpha = 0.55f), Offset(l + w * 0.05f, t + w * 0.62f), Offset(r - w * 0.05f, t + w * 0.62f), strokeWidth = w * 0.026f)
    }
}

/** Three stacked coins and a note: cash / galla. */
@Composable
fun ArtCoins(size: Dp = 96.dp, modifier: Modifier = Modifier) = ArtCanvas(size, modifier) { dark ->
    val w = this.size.width
    shadowEllipse(w * 0.5f, w * 0.86f, w * 0.86f, w * 0.15f, dark)
    // folded note behind
    val note = Path().apply {
        moveTo(w * 0.14f, w * 0.5f); lineTo(w * 0.62f, w * 0.34f); lineTo(w * 0.86f, w * 0.5f); lineTo(w * 0.38f, w * 0.68f); close()
    }
    drawPath(note, ArtColors.sage)
    drawPath(note, ArtColors.sageDeep.copy(alpha = 0.5f), style = Stroke(w * 0.012f))
    drawOval(ArtColors.sageMid, topLeft = Offset(w * 0.42f, w * 0.44f), size = Size(w * 0.16f, w * 0.1f))
    // coin stack
    val cx = w * 0.4f; val r = w * 0.17f
    for (i in 0 until 4) {
        val cy = w * (0.74f - i * 0.065f)
        drawRect(ArtColors.goldDeep, topLeft = Offset(cx - r, cy - w * 0.0f), size = Size(2 * r, w * 0.065f))
        drawOval(ArtColors.goldDeep, topLeft = Offset(cx - r, cy + w * 0.065f - r * 0.5f), size = Size(2 * r, r))
        drawOval(ArtColors.gold, topLeft = Offset(cx - r, cy - r * 0.5f), size = Size(2 * r, r))
    }
}

/** Small delivery truck: purchase / stock coming in. */
@Composable
fun ArtTruck(size: Dp = 96.dp, modifier: Modifier = Modifier) = ArtCanvas(size, modifier) { dark ->
    val w = this.size.width
    shadowEllipse(w * 0.5f, w * 0.82f, w * 0.92f, w * 0.14f, dark)
    // cargo box (isometric)
    isoBox(w * 0.38f, w * 0.18f, w * 0.3f, w * 0.15f, w * 0.3f, ArtColors.ivory, ArtColors.ivoryShade, Color(0xFFBFC3A6))
    // cab
    val cab = Path().apply {
        moveTo(w * 0.68f, w * 0.48f); lineTo(w * 0.86f, w * 0.57f); lineTo(w * 0.9f, w * 0.7f)
        lineTo(w * 0.9f, w * 0.79f); lineTo(w * 0.68f, w * 0.68f); close()
    }
    drawPath(cab, ArtColors.sageMid)
    val glass = Path().apply {
        moveTo(w * 0.71f, w * 0.53f); lineTo(w * 0.84f, w * 0.6f); lineTo(w * 0.86f, w * 0.67f); lineTo(w * 0.71f, w * 0.6f); close()
    }
    drawPath(glass, ArtColors.forest)
    // wheels
    listOf(Offset(w * 0.3f, w * 0.74f), Offset(w * 0.6f, w * 0.79f), Offset(w * 0.82f, w * 0.83f)).forEach { c ->
        drawOval(ArtColors.ink, topLeft = Offset(c.x - w * 0.055f, c.y - w * 0.07f), size = Size(w * 0.11f, w * 0.14f))
        drawOval(ArtColors.ivoryShade, topLeft = Offset(c.x - w * 0.025f, c.y - w * 0.035f), size = Size(w * 0.05f, w * 0.07f))
    }
    // stripe on cargo
    drawLine(ArtColors.sageMid, Offset(w * 0.1f, w * 0.52f), Offset(w * 0.38f, w * 0.66f), strokeWidth = w * 0.03f)
}

/** A shop front with an awning: the business itself. */
@Composable
fun ArtShop(size: Dp = 96.dp, modifier: Modifier = Modifier) = ArtCanvas(size, modifier) { dark ->
    val w = this.size.width
    shadowEllipse(w * 0.5f, w * 0.88f, w * 0.9f, w * 0.14f, dark)
    isoBox(w * 0.5f, w * 0.22f, w * 0.36f, w * 0.18f, w * 0.34f, ArtColors.sageLight, ArtColors.ivory, ArtColors.ivoryShade)
    // awning stripes on the left face
    val stripes = 5
    for (i in 0 until stripes) {
        val x0 = w * 0.14f + i * (w * 0.36f / stripes)
        val y0 = w * 0.4f + i * (w * 0.18f / stripes)
        val p = Path().apply {
            moveTo(x0, y0); lineTo(x0 + w * 0.36f / stripes, y0 + w * 0.18f / stripes)
            lineTo(x0 + w * 0.36f / stripes, y0 + w * 0.18f / stripes + w * 0.08f); lineTo(x0, y0 + w * 0.08f); close()
        }
        drawPath(p, if (i % 2 == 0) ArtColors.sageMid else ArtColors.ivory)
    }
    // door
    val door = Path().apply {
        moveTo(w * 0.27f, w * 0.58f); lineTo(w * 0.38f, w * 0.635f); lineTo(w * 0.38f, w * 0.8f); lineTo(w * 0.27f, w * 0.745f); close()
    }
    drawPath(door, ArtColors.forest)
    // window on right face
    val win = Path().apply {
        moveTo(w * 0.6f, w * 0.62f); lineTo(w * 0.76f, w * 0.54f); lineTo(w * 0.76f, w * 0.64f); lineTo(w * 0.6f, w * 0.72f); close()
    }
    drawPath(win, ArtColors.sage)
}

/** The metal chip of a payment card, for the shop card on home. */
@Composable
fun ArtCardChip(size: Dp = 36.dp, modifier: Modifier = Modifier) = ArtCanvas(size, modifier) { _ ->
    val w = this.size.width
    val h = w * 0.76f
    val top = (this.size.height - h) / 2f
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFFE6DCA8), Color(0xFFB79F5A), Color(0xFFE0D195)), start = Offset(0f, top), end = Offset(w, top + h)),
        topLeft = Offset(0f, top), size = Size(w, h), cornerRadius = CornerRadius(w * 0.14f)
    )
    val line = Color(0xFF8C7A3F).copy(alpha = 0.7f)
    drawLine(line, Offset(w * 0.33f, top), Offset(w * 0.33f, top + h), strokeWidth = w * 0.03f)
    drawLine(line, Offset(w * 0.67f, top), Offset(w * 0.67f, top + h), strokeWidth = w * 0.03f)
    drawLine(line, Offset(0f, top + h * 0.5f), Offset(w * 0.33f, top + h * 0.5f), strokeWidth = w * 0.03f)
    drawLine(line, Offset(w * 0.67f, top + h * 0.5f), Offset(w, top + h * 0.5f), strokeWidth = w * 0.03f)
    drawRoundRect(line, topLeft = Offset(w * 0.33f, top + h * 0.25f), size = Size(w * 0.34f, h * 0.5f), cornerRadius = CornerRadius(w * 0.06f), style = Stroke(w * 0.03f))
}

/** Picks an illustration by key, for lists that carry a key. */
@Composable
fun ArtFor(key: String, size: Dp = 56.dp, modifier: Modifier = Modifier) {
    when (key) {
        "sale", "bill", "bills" -> ArtReceipt(size, modifier)
        "purchase", "truck" -> ArtTruck(size, modifier)
        "cash", "galla" -> ArtCoins(size, modifier)
        "product", "stock", "boxes" -> ArtBoxes(size, modifier)
        "khata", "customer", "party" -> ArtLedger(size, modifier)
        else -> ArtShop(size, modifier)
    }
}
