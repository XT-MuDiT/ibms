package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Product
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechCanvas
import com.example.ui.theme.FintechEmerald
import com.example.ui.theme.FintechEmeraldBright
import com.example.ui.theme.FintechEmeraldInk
import com.example.ui.theme.FintechEmeraldTint
import com.example.ui.theme.FintechIndigo
import com.example.ui.theme.FintechIndigoInk
import com.example.ui.theme.FintechIndigoTint
import com.example.ui.theme.FintechIndigoVibrant
import com.example.ui.theme.FintechNavy
import com.example.ui.theme.FintechNavyDeep
import com.example.ui.theme.FintechSlateBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.util.SuccessSoundPlayer
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.CelebrationKind
import com.example.ui.viewmodel.SuccessCelebrationState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * GPay-style animated celebration overlay with radial Emerald ripple, spring badge,
 * animated SVG-path checkmark, haptic feedback, and quick receipt/done actions.
 */
@Composable
fun FintechSuccessOverlay(
    state: SuccessCelebrationState?,
    onDismiss: () -> Unit,
    onOpenInvoice: ((String) -> Unit)? = null
) {
    val visible = state != null
    val haptic = LocalHapticFeedback.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180))
    ) {
        val current = state ?: return@AnimatedVisibility
        val circleScale = remember { Animatable(0.35f) }
        val checkProgress = remember { Animatable(0f) }
        val rippleProgress = remember { Animatable(0f) }

        val palette = LocalIbmsPalette.current
        LaunchedEffect(current) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            SuccessSoundPlayer.playSuccessChime()
            launch {
                circleScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                rippleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
                )
            }
            delay(140)
            checkProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FintechNavy.copy(alpha = 0.72f))
                .clickable(onClick = onDismiss)
                .testTag("fintech_success_overlay"),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(
                    initialScale = 0.88f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = palette.card,
                    shadowElevation = 24.dp,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Storytelling Motion Stage per Workflow Kind + Bouncing Emerald Checkmark
                        val sceneProgress = remember { Animatable(0f) }
                        LaunchedEffect(current) {
                            sceneProgress.snapTo(0f)
                            sceneProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
                            )
                        }

                        if (current.kind != CelebrationKind.GENERAL) {
                            StorytellingMotionBanner(
                                kind = current.kind,
                                progress = sceneProgress.value,
                                accentEmerald = palette.accentEmerald,
                                accentBlue = palette.accentBlue,
                                accentPurple = palette.accentPurple,
                                accentAmber = palette.goldAccent,
                                surfaceMuted = palette.cardMuted
                            )
                        }

                        Box(
                            modifier = Modifier.size(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            JsonVectorAnimation(
                                rawJsonRes = com.example.R.raw.anim_success_wave,
                                centerVectorRes = null,
                                size = 120.dp
                            )
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val maxR = size.minDimension / 2f
                                val r1 = maxR * (0.55f + 0.45f * rippleProgress.value)
                                val a1 = (1f - rippleProgress.value).coerceIn(0f, 1f) * 0.35f
                                drawCircle(
                                    color = FintechEmeraldBright.copy(alpha = a1),
                                    radius = r1,
                                    center = center
                                )
                                val r2 = maxR * (0.42f + 0.35f * rippleProgress.value)
                                val a2 = (1f - rippleProgress.value * 0.7f).coerceIn(0f, 1f) * 0.25f
                                drawCircle(
                                    color = FintechEmerald.copy(alpha = a2),
                                    radius = r2,
                                    center = center
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .scale(circleScale.value)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(FintechEmerald, FintechEmeraldBright)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(34.dp)) {
                                    val fullPath = Path().apply {
                                        moveTo(size.width * 0.16f, size.height * 0.52f)
                                        lineTo(size.width * 0.42f, size.height * 0.78f)
                                        lineTo(size.width * 0.86f, size.height * 0.24f)
                                    }
                                    val measure = PathMeasure()
                                    measure.setPath(fullPath, false)
                                    val partialPath = Path()
                                    measure.getSegment(
                                        0f,
                                        measure.length * checkProgress.value,
                                        partialPath,
                                        true
                                    )
                                    drawPath(
                                        path = partialPath,
                                        color = Color.White,
                                        style = Stroke(
                                            width = 4.2.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }
                            }
                        }

                        Surface(
                            color = FintechEmeraldTint,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = current.badgeLabel,
                                style = CredOverlineStyle,
                                color = FintechEmeraldInk,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )

                        current.amount?.let { amt ->
                            Text(
                                text = formatInr(amt),
                                style = CredMonoLargeStyle,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.accentEmerald
                            )
                        }

                        if (current.subtitle.isNotBlank()) {
                            Text(
                                text = current.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!current.transactionId.isNullOrBlank() && onOpenInvoice != null) {
                                OutlinedButton(
                                    onClick = {
                                        val txId = current.transactionId
                                        onDismiss()
                                        onOpenInvoice(txId)
                                    },
                                    border = BorderStroke(1.2.dp, FintechIndigo),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("success_view_invoice_button")
                                ) {
                                    Icon(
                                        Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        tint = FintechIndigo,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Invoice PDF",
                                        color = FintechIndigo,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FintechIndigo,
                                    contentColor = ObsidianOnPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("success_done_button")
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Done", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StorytellingMotionBanner(
    kind: CelebrationKind,
    progress: Float,
    accentEmerald: Color,
    accentBlue: Color,
    accentPurple: Color,
    accentAmber: Color,
    surfaceMuted: Color
) {
    val p = progress.coerceIn(0f, 1f)
    Surface(
        color = surfaceMuted.copy(alpha = 0.72f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .testTag("storytelling_motion_${kind.name.lowercase()}")
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
            val w = size.width
            val h = size.height
            when (kind) {
                CelebrationKind.STOCK_WAREHOUSE -> {
                    // Road baseline + right-side glowing warehouse + animated truck rolling inside + lowering shutter
                    drawLine(
                        color = accentBlue.copy(alpha = 0.35f),
                        start = Offset(0f, h * 0.88f),
                        end = Offset(w, h * 0.88f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                    val whLeft = w * 0.68f
                    val whWidth = w * 0.28f
                    val whTop = h * 0.14f
                    val whHeight = h * 0.74f
                    drawRoundRect(
                        color = accentPurple.copy(alpha = 0.22f),
                        topLeft = Offset(whLeft, whTop),
                        size = Size(whWidth, whHeight),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    val roof = Path().apply {
                        moveTo(whLeft - 6f, whTop + 4f)
                        lineTo(whLeft + whWidth / 2f, 2f)
                        lineTo(whLeft + whWidth + 6f, whTop + 4f)
                    }
                    drawPath(roof, color = accentPurple, style = Stroke(width = 3.5f, cap = StrokeCap.Round))

                    // Animated shutter lowering after truck enters (p > 0.6)
                    val shutterRatio = ((p - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    drawRoundRect(
                        color = accentEmerald.copy(alpha = 0.55f),
                        topLeft = Offset(whLeft + whWidth * 0.18f, whTop + whHeight * 0.28f),
                        size = Size(whWidth * 0.64f, (whHeight * 0.70f) * shutterRatio),
                        cornerRadius = CornerRadius(4f, 4f)
                    )

                    // Delivery truck driving in from left -> warehouse door
                    val truckTravel = (p / 0.65f).coerceIn(0f, 1f)
                    val truckX = w * 0.04f + (whLeft - w * 0.16f) * truckTravel
                    val cargoW = w * 0.16f
                    val cargoH = h * 0.42f
                    val truckY = h * 0.86f - cargoH - 6f
                    drawRoundRect(
                        color = accentBlue,
                        topLeft = Offset(truckX, truckY),
                        size = Size(cargoW, cargoH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = accentAmber,
                        topLeft = Offset(truckX + cargoW - 2f, truckY + cargoH * 0.25f),
                        size = Size(cargoW * 0.44f, cargoH * 0.75f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    drawCircle(color = Color.White, radius = 6.5f, center = Offset(truckX + cargoW * 0.25f, h * 0.84f))
                    drawCircle(color = Color.White, radius = 6.5f, center = Offset(truckX + cargoW * 1.15f, h * 0.84f))
                }
                CelebrationKind.PURCHASE_RESTOCK -> {
                    // 3 rising stock crates + inbound pulse arrow
                    val crateW = w * 0.15f
                    val crateH = h * 0.34f
                    val baseY = h * 0.88f
                    listOf(0.28f to 0f, 0.46f to 0.18f, 0.64f to 0.34f).forEach { (xRatio, delayRatio) ->
                        val localP = ((p - delayRatio) / (1f - delayRatio)).coerceIn(0f, 1f)
                        val dropOffset = (1f - localP) * h * 0.45f
                        drawRoundRect(
                            color = accentAmber.copy(alpha = 0.25f + 0.75f * localP),
                            topLeft = Offset(w * xRatio, baseY - crateH - dropOffset),
                            size = Size(crateW, crateH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                    // Stacked top crate
                    val topP = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
                    if (topP > 0.01f) {
                        drawRoundRect(
                            color = accentEmerald.copy(alpha = topP),
                            topLeft = Offset(w * 0.46f, baseY - crateH * 2.08f - (1f - topP) * 18f),
                            size = Size(crateW, crateH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }
                CelebrationKind.SALE_DISPATCH -> {
                    // Receipt / Return Voucher sliding right with verified glow ribbon
                    val slide = p
                    val cardX = w * 0.12f + (w * 0.36f) * slide
                    drawRoundRect(
                        color = accentBlue.copy(alpha = 0.24f),
                        topLeft = Offset(cardX, h * 0.14f),
                        size = Size(w * 0.34f, h * 0.72f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawLine(
                        color = accentBlue,
                        start = Offset(cardX + 12f, h * 0.38f),
                        end = Offset(cardX + w * 0.26f, h * 0.38f),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = accentEmerald,
                        start = Offset(cardX + 12f, h * 0.58f),
                        end = Offset(cardX + w * 0.20f, h * 0.58f),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = accentEmerald.copy(alpha = p),
                        radius = 12f * p,
                        center = Offset(cardX + w * 0.34f, h * 0.22f)
                    )
                }
                CelebrationKind.CASH_VAULT, CelebrationKind.GENERAL -> {
                    // Gullak / Vault box + spinning ₹ coin dropping straight into top slot + sparkles
                    val vaultW = w * 0.32f
                    val vaultH = h * 0.52f
                    val vaultLeft = (w - vaultW) / 2f
                    val vaultTop = h * 0.42f
                    drawRoundRect(
                        color = accentEmerald.copy(alpha = 0.22f),
                        topLeft = Offset(vaultLeft, vaultTop),
                        size = Size(vaultW, vaultH),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawLine(
                        color = accentEmerald,
                        start = Offset(vaultLeft + vaultW * 0.25f, vaultTop + 4f),
                        end = Offset(vaultLeft + vaultW * 0.75f, vaultTop + 4f),
                        strokeWidth = 4.5f,
                        cap = StrokeCap.Round
                    )
                    val dropProgress = (p / 0.78f).coerceIn(0f, 1f)
                    val coinY = h * 0.14f + (vaultTop - h * 0.08f) * dropProgress
                    val coinAlpha = if (p < 0.8f) 1f else (1f - (p - 0.8f) / 0.2f).coerceIn(0f, 1f)
                    val spinScaleX = kotlin.math.abs(kotlin.math.cos(dropProgress * Math.PI * 2.0)).toFloat().coerceAtLeast(0.28f)
                    drawOval(
                        color = accentAmber.copy(alpha = coinAlpha),
                        topLeft = Offset(w / 2f - 14f * spinScaleX, coinY - 14f),
                        size = Size(28f * spinScaleX, 28f)
                    )
                    if (p > 0.65f) {
                        val sp = ((p - 0.65f) / 0.35f).coerceIn(0f, 1f)
                        drawCircle(color = accentAmber.copy(alpha = 1f - sp), radius = 4f + 6f * sp, center = Offset(vaultLeft - 14f, vaultTop))
                        drawCircle(color = accentPurple.copy(alpha = 1f - sp), radius = 4f + 6f * sp, center = Offset(vaultLeft + vaultW + 14f, vaultTop))
                    }
                }
            }
        }
    }
}

/**
 * Tactile Swipe-to-Confirm Checkout Slider (Indigo/Emerald pill track) with
 * haptic completion and accessible tap support.
 */
@Composable
fun SwipeToConfirmSlider(
    label: String,
    isLoading: Boolean,
    enabled: Boolean,
    accentColor: Color = FintechEmerald,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val thumbSizeDp = 50.dp
    val trackPaddingDp = 4.dp
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(FintechNavy, FintechNavyDeep))
                } else {
                    Brush.horizontalGradient(listOf(SurfaceMuted, SurfaceMuted))
                }
            )
            .clickable(enabled = enabled && !isLoading) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onConfirmed()
            }
            .testTag("swipe_to_confirm_slider"),
        contentAlignment = Alignment.CenterStart
    ) {
        val maxDragPx = with(density) {
            (maxWidth - thumbSizeDp - trackPaddingDp * 2).toPx().coerceAtLeast(1f)
        }
        val dragOffset = remember { Animatable(0f) }
        val progress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)

        // Progressive Emerald/Indigo fill behind thumb
        if (enabled && progress > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (0.18f + 0.82f * progress).coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(accentColor.copy(alpha = 0.88f))
            )
        }

        // Centered Label
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 64.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = ObsidianOnPrimary,
                    strokeWidth = 2.5.dp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Saving Bill...",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ObsidianOnPrimary
                )
            } else {
                Text(
                    text = if (progress > 0.72f) "Release to Confirm" else label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) ObsidianOnPrimary else InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Draggable Circular Thumb
        if (!isLoading) {
            val dragState = rememberDraggableState { delta ->
                if (!enabled) return@rememberDraggableState
                scope.launch {
                    val next = (dragOffset.value + delta).coerceIn(0f, maxDragPx)
                    dragOffset.snapTo(next)
                }
            }
            Surface(
                shape = CircleShape,
                color = if (enabled) accentColor else BorderHairline,
                shadowElevation = if (enabled) 6.dp else 0.dp,
                modifier = Modifier
                    .padding(start = trackPaddingDp)
                    .offset { IntOffset(dragOffset.value.roundToInt(), 0) }
                    .size(thumbSizeDp)
                    .draggable(
                        state = dragState,
                        orientation = Orientation.Horizontal,
                        enabled = enabled,
                        onDragStopped = {
                            if (dragOffset.value >= maxDragPx * 0.72f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    dragOffset.animateTo(maxDragPx, tween(120))
                                    onConfirmed()
                                    delay(350)
                                    dragOffset.snapTo(0f)
                                }
                            } else {
                                scope.launch {
                                    dragOffset.animateTo(
                                        0f,
                                        spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                    )
                                }
                            }
                        }
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (progress > 0.72f) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Slide to confirm",
                        tint = ObsidianOnPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

/**
 * Swipe-Left-to-Reveal Product Profit Row for Sales Cart & Invoice Details.
 * Swiping left (or tapping the subtle profit chip) smoothly slides the foreground card
 * to unveil an Emerald profit margin breakdown card tucked underneath.
 */
@Composable
fun SwipeToRevealProfitRow(
    costPricePerUnit: Double,
    sellPricePerUnit: Double,
    quantity: Long,
    unitName: String,
    requirePinUnlock: Boolean = false,
    onRequestPinUnlock: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable (isRevealed: Boolean, onToggleReveal: () -> Unit) -> Unit
) {
    val revealWidthDp = 156.dp
    val density = LocalDensity.current
    val maxRevealPx = with(density) { revealWidthDp.toPx() }
    var rawOffset by remember { mutableFloatStateOf(0f) }
    var isRevealed by remember { mutableStateOf(false) }

    LaunchedEffect(requirePinUnlock) {
        if (requirePinUnlock) {
            isRevealed = false
            rawOffset = 0f
        }
    }

    val animatedOffset by animateFloatAsState(
        targetValue = if (isRevealed && !requirePinUnlock) -maxRevealPx else rawOffset,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "swipe_profit_offset"
    )

    val lineProfit = (sellPricePerUnit - costPricePerUnit) * quantity
    val lineSale = sellPricePerUnit * quantity
    val marginPct = if (lineSale > 0.0) ((lineProfit / lineSale) * 100.0) else 0.0
    val isProfit = lineProfit >= 0.0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
    ) {
        // Underlay Emerald / Locked PIN Card (Right-aligned)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    when {
                        requirePinUnlock -> AuroraPurple
                        isProfit -> FintechEmerald
                        else -> LossCrimson
                    }
                )
                .clickable {
                    if (requirePinUnlock) {
                        onRequestPinUnlock?.invoke()
                    } else {
                        isRevealed = false
                        rawOffset = 0f
                    }
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.width(revealWidthDp - 20.dp)
            ) {
                if (requirePinUnlock) {
                    Text(
                        text = "PIN LOCKED",
                        style = CredOverlineStyle,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "Enter Boss PIN",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "To view CP & Profit",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isProfit) "LINE PROFIT" else "LOSS",
                            style = CredOverlineStyle,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Text(
                        text = "${if (isProfit) "+" else ""}${formatInr(lineProfit)}",
                        style = CredMonoMediumStyle,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "CP ₹${costPricePerUnit.toInt()} • ${String.format("%.1f", marginPct)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$quantity $unitName • Tap to close",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }
            }
        }

        // Foreground Draggable Row
        val dragState = rememberDraggableState { delta ->
            val base = if (isRevealed) -maxRevealPx else rawOffset
            val next = (base + delta).coerceIn(-maxRevealPx, 0f)
            isRevealed = false
            rawOffset = next
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .draggable(
                    state = dragState,
                    orientation = Orientation.Horizontal,
                    onDragStopped = { velocity ->
                        val wantOpen = rawOffset < -maxRevealPx * 0.28f || velocity < -520f
                        if (wantOpen && requirePinUnlock) {
                            isRevealed = false
                            rawOffset = 0f
                            onRequestPinUnlock?.invoke()
                        } else {
                            isRevealed = wantOpen
                            rawOffset = if (wantOpen) -maxRevealPx else 0f
                        }
                    }
                )
        ) {
            content(isRevealed && !requirePinUnlock) {
                if (requirePinUnlock) {
                    onRequestPinUnlock?.invoke()
                } else {
                    isRevealed = !isRevealed
                    rawOffset = if (isRevealed) -maxRevealPx else 0f
                }
            }
        }
    }
}

/**
 * Next-level Frosted Gradient Confirmation Modal shown before finalizing a Purchase or Sales Bill.
 * Replaces plain standard AlertDialogs with a structured 2-column executive voucher summary.
 */
@Composable
fun PremiumBillConfirmDialog(
    isSale: Boolean,
    billNumber: String,
    partyName: String,
    itemCount: Int,
    paymentMode: String,
    totalAmount: Double,
    paidAmount: Double,
    balanceDue: Double,
    couponAmount: Double = 0.0,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val excessAdvance = (paidAmount - totalAmount).coerceAtLeast(0.0)
    val gradientColors = if (isSale) {
        listOf(AuroraEmerald, AuroraBlue)
    } else {
        listOf(AuroraPurple, AuroraPink)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 24.dp,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .testTag("premium_bill_confirm_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Gradient Executive Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(gradientColors))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = if (isSale) "CONFIRM SALE INVOICE" else "CONFIRM PURCHASE VOUCHER",
                                style = CredOverlineStyle,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatInr(totalAmount),
                            style = CredMonoLargeStyle,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        if (couponAmount > 0.5) {
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Cash Coupon Deducted: -${formatInr(couponAmount)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "${billNumber.ifBlank { "AUTO" }} • $partyName • $itemCount items",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 2-Column Structured Summary Grid
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ConfirmStatPill(
                            label = if (isSale) "RECEIVED NOW" else "PAID NOW",
                            value = formatInr(paidAmount),
                            accent = palette.accentEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        ConfirmStatPill(
                            label = if (excessAdvance > 0.5) "ADVANCE CREDIT" else "BALANCE DUE",
                            value = formatInr(if (excessAdvance > 0.5) excessAdvance else balanceDue),
                            accent = when {
                                excessAdvance > 0.5 -> palette.accentEmerald
                                balanceDue > 0.5 -> palette.accentRose
                                else -> palette.textSecondary
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ConfirmStatPill(
                            label = "PAYMENT MODE",
                            value = paymentMode.replace("_", " "),
                            accent = palette.accentBlue,
                            modifier = Modifier.weight(1f)
                        )
                        ConfirmStatPill(
                            label = "STOCK IMPACT",
                            value = if (isSale) "DEDUCT STOCK" else "ADD TO STOCK",
                            accent = palette.accentPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            border = BorderStroke(1.dp, palette.border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text("Review", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onConfirm,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSale) AuroraEmerald else AuroraPurple,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.35f)
                                .height(50.dp)
                                .testTag("confirm_bill_save_cta")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isSale) "Save Invoice" else "Save Purchase",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    Surface(
        color = palette.cardMuted,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(label, style = CredOverlineStyle, color = palette.textSecondary, maxLines = 1)
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Full-height, IME-safe Interactive Product Picker Overlay for Purchase & Sales billing.
 * Prevents the soft keyboard from ever hiding matching products when searching 3–500+ items.
 */
@Composable
fun KeyboardSafeProductPickerOverlay(
    visible: Boolean,
    isSale: Boolean,
    products: List<Product>,
    initialQuery: String = "",
    onSelectProduct: (Product) -> Unit,
    onOpenScanner: () -> Unit,
    onCreateNewProduct: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    if (!visible) return

    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var selectedCategory by remember { mutableStateOf("ALL") }
    val focusRequester = remember { FocusRequester() }

    val categories = remember(products) {
        listOf("ALL") + products.map { it.category.ifBlank { "General" } }.distinct().sorted()
    }

    val filtered = remember(products, query, selectedCategory, isSale) {
        val q = query.trim().lowercase()
        products
            .filter { prod ->
                val matchesCat = selectedCategory == "ALL" ||
                    prod.category.ifBlank { "General" }.equals(selectedCategory, ignoreCase = true)
                val matchesQuery = q.isBlank() ||
                    prod.name.lowercase().contains(q) ||
                    prod.itemCode.toString().contains(q) ||
                    prod.category.lowercase().contains(q) ||
                    prod.barcode.lowercase().contains(q) ||
                    prod.sku.lowercase().contains(q)
                matchesCat && matchesQuery
            }
            .sortedWith(
                compareByDescending<Product> {
                    q.isNotBlank() && (it.itemCode.toString() == q || it.name.lowercase().startsWith(q))
                }.thenByDescending { if (isSale) it.stockTotalPieces > 0L else true }
                    .thenBy { it.itemCode }
            )
    }

    LaunchedEffect(Unit) {
        delay(80)
        runCatching { focusRequester.requestFocus() }
    }

    val palette = LocalIbmsPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = palette.canvas,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .testTag("keyboard_safe_product_picker")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Pinned Header & Search Bar
                Surface(
                    color = palette.card,
                    shadowElevation = if (palette.isDark) 0.dp else 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isSale) "SELECT ITEM FOR SALE" else "SELECT ITEM FOR PURCHASE",
                                    style = CredOverlineStyle,
                                    color = palette.accentPurple
                                )
                                Text(
                                    text = "${filtered.size} matching items",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textPrimary
                                )
                            }
                            if (onCreateNewProduct != null) {
                                Surface(
                                    onClick = {
                                        onDismiss()
                                        onCreateNewProduct()
                                    },
                                    color = palette.accentPurple.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("picker_create_new_product_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = null,
                                            tint = palette.accentPurple,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "New Item",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.accentPurple
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("picker_close_btn")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close picker", tint = palette.textPrimary)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = { Text("Search name, #code, barcode...") },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentPurple)
                                },
                                trailingIcon = {
                                    if (query.isNotBlank()) {
                                        IconButton(onClick = { query = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = palette.textSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = palette.accentPurple,
                                    unfocusedBorderColor = palette.border,
                                    focusedTextColor = palette.textPrimary,
                                    unfocusedTextColor = palette.textPrimary,
                                    focusedContainerColor = palette.cardMuted,
                                    unfocusedContainerColor = palette.cardMuted
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester)
                                    .testTag("picker_search_input")
                            )
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onOpenScanner()
                                },
                                color = palette.accentPurple,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .size(54.dp)
                                    .testTag("picker_scan_barcode_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.QrCodeScanner,
                                        contentDescription = "Scan barcode",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        if (categories.size > 2) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories) { cat ->
                                    val selected = selectedCategory == cat
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedCategory = cat },
                                        label = {
                                            Text(
                                                text = cat,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accentPurple,
                                            selectedLabelColor = Color.White,
                                            containerColor = palette.cardMuted,
                                            labelColor = palette.textPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = palette.border)

                // Full remaining height above keyboard — smoothly scrollable even with 10+ matches!
                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EmptyStateVectorCard(
                                title = "No matching items found",
                                subtitle = "Try another code/name or create a new item."
                            )
                            if (onCreateNewProduct != null) {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onCreateNewProduct()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accentPurple,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Create New Product", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("picker_results_list"),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.id }) { prod ->
                            val outOfStockForSale = isSale && prod.stockTotalPieces <= 0L
                            val topLvl = prod.highestLevel()
                            val unitRate = if (isSale) prod.effectiveSpForLevel(topLvl) else prod.effectiveCpForLevel(topLvl)

                            Surface(
                                onClick = {
                                    if (!outOfStockForSale) {
                                        onSelectProduct(prod)
                                        onDismiss()
                                    }
                                },
                                color = if (outOfStockForSale) palette.cardMuted else palette.card,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (outOfStockForSale) LossCrimson.copy(alpha = 0.28f) else palette.border
                                ),
                                shadowElevation = if (outOfStockForSale || palette.isDark) 0.dp else 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("picker_item_${prod.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (prod.itemCode > 0L) {
                                                Surface(
                                                    color = palette.accentPurple.copy(alpha = 0.14f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = "#${prod.itemCode}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = palette.accentPurple,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = prod.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (outOfStockForSale) palette.textSecondary else palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = prod.category.ifBlank { "General" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                            Surface(
                                                color = when {
                                                    outOfStockForSale -> LossCrimsonBg
                                                    prod.isLowStock -> palette.accentAmber.copy(alpha = 0.16f)
                                                    else -> palette.accentEmerald.copy(alpha = 0.16f)
                                                },
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = if (outOfStockForSale) "OUT OF STOCK" else prod.formattedStockBreakdown(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when {
                                                        outOfStockForSale -> LossCrimson
                                                        prod.isLowStock -> palette.accentAmber
                                                        else -> palette.accentEmerald
                                                    },
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.width(10.dp))

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatInr(unitRate),
                                            style = CredMonoMediumStyle,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSale) palette.accentEmerald else palette.accentPurple
                                        )
                                        Text(
                                            text = "per ${prod.unitName(topLvl)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
