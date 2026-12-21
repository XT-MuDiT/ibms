package com.example.ui.celebrate

import com.example.ui.util.tx
import androidx.activity.compose.BackHandler
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.ui.neo.NeoConfetti
import com.example.ui.neo.neoPressable
import com.example.ui.nova.rememberCountUp
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk
import com.example.ui.util.KhataLedger
import com.example.ui.util.SuccessSoundPlayer
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.CelebrationKind
import com.example.ui.viewmodel.SuccessCelebrationState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/** The three scenes drawn for IBMS (res/raw/ibms_*.json). */
object NeoScenes {
    /** A loaded truck drives into the godown and the shutter rolls down. */
    @get:RawRes val StockIn = R.raw.ibms_stock_truck
    /** Cartons drop onto a trolley, then a stock-up badge. */
    @get:RawRes val PurchaseIn = R.raw.ibms_purchase_in
    /** Goods drop into a bag, a rupee coin flips in, the bill prints, then a tick. */
    @get:RawRes val SaleDone = R.raw.ibms_sale_done
}

/** Plays a scene once and holds the last frame. */
@Composable
fun NeoScene(@RawRes rawRes: Int, aspect: Float, modifier: Modifier = Modifier, speed: Float = 1f) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(rawRes))
    val progress by animateLottieCompositionAsState(composition = composition, iterations = 1, speed = speed)
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier.fillMaxWidth().aspectRatio(aspect)
    )
}

/** Slides up from the bottom over a dark veil; tapping the veil does nothing (buttons decide). */
@Composable
private fun CelebrationFrame(
    visible: Boolean,
    tag: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(tween(200)), exit = fadeOut(tween(180))) {
        BackHandler(onBack = onBack)
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0xCC050507))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .testTag(tag),
            contentAlignment = Alignment.BottomCenter
        ) {
            var shown by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { shown = true }
            AnimatedVisibility(
                visible = shown,
                enter = slideInVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) { it / 2 } + fadeIn(tween(220)),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                content()
            }
        }
    }
}

@Composable
private fun SheetSurface(modifier: Modifier = Modifier, glow: Color, content: @Composable () -> Unit) {
    val palette = LocalIbmsPalette.current
    Box(
        modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(palette.card)
            .background(Brush.verticalGradient(listOf(glow.copy(alpha = if (palette.isDark) 0.16f else 0.12f), Color.Transparent), endY = 700f))
            .border(1.dp, palette.border, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
    ) { content() }
}

@Composable
private fun Grabber() {
    val palette = LocalIbmsPalette.current
    Box(Modifier.padding(top = 10.dp).size(width = 40.dp, height = 5.dp).clip(CircleShape).background(palette.border))
}

@Composable
private fun BigButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    primary: Boolean = true,
    tag: String = "",
    onClick: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    Row(
        modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (primary) Brush.verticalGradient(listOf(Color(0xFFFFD66B), NeoSun)) else Brush.verticalGradient(listOf(palette.cardMuted, palette.cardMuted)))
            .border(1.dp, if (primary) Color.White.copy(alpha = 0.35f) else palette.border, RoundedCornerShape(18.dp))
            .neoPressable(scaleTo = 0.95f, onClick = onClick)
            .padding(horizontal = 16.dp)
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (primary) NeoOnSun else palette.textPrimary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = if (primary) NeoOnSun else palette.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, maxLines = 1)
    }
}

/**
 * Stock-in and purchase celebrations: the scene, a title, the detail line, and the next step.
 * Other kinds keep the older overlay.
 */
@Composable
fun NeoCelebrationHost(
    state: SuccessCelebrationState?,
    onDismiss: () -> Unit,
    onOpenInvoice: ((String) -> Unit)?,
    onAddAnotherProduct: (() -> Unit)?,
    fallback: @Composable (SuccessCelebrationState?) -> Unit
) {
    val kind = state?.kind
    val isOurs = kind == CelebrationKind.STOCK_WAREHOUSE || kind == CelebrationKind.PURCHASE_RESTOCK
    var last by remember { mutableStateOf<SuccessCelebrationState?>(null) }
    if (state != null && isOurs) last = state
    fallback(if (isOurs) null else state)

    val shown = last
    CelebrationFrame(visible = state != null && isOurs, tag = "neo_celebration", onBack = onDismiss) {
        if (shown != null) {
            val haptic = LocalHapticFeedback.current
            LaunchedEffect(shown) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                runCatching { SuccessSoundPlayer.playSuccessChime() }
            }
            val stock = shown.kind == CelebrationKind.STOCK_WAREHOUSE
            StockOrPurchaseCard(
                state = shown,
                stock = stock,
                onDismiss = onDismiss,
                onOpenInvoice = onOpenInvoice,
                onAddAnother = if (stock) onAddAnotherProduct else null
            )
        }
    }
}

@Composable
internal fun StockOrPurchaseCard(
    state: SuccessCelebrationState,
    stock: Boolean,
    onDismiss: () -> Unit,
    onOpenInvoice: ((String) -> Unit)?,
    onAddAnother: (() -> Unit)?
) {
    val palette = LocalIbmsPalette.current
    val glow = if (stock) NeoSun else NeoViolet
    SheetSurface(glow = glow) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Grabber()
            Box(Modifier.fillMaxWidth().padding(top = 6.dp), contentAlignment = Alignment.Center) {
                NeoScene(
                    rawRes = if (stock) NeoScenes.StockIn else NeoScenes.PurchaseIn,
                    aspect = if (stock) 360f / 270f else 360f / 280f,
                    modifier = Modifier.widthIn(max = 380.dp).testTag(if (stock) "scene_stock_in" else "scene_purchase_in")
                )
            }
            val title = when {
                stock && state.title.contains("Updated", ignoreCase = true) -> tx("Product update ho gaya", "Product updated")
                stock && state.title.contains("Bulk", ignoreCase = true) -> tx("Saara maal godown me!", "All stock is in the godown!")
                stock && state.title.contains("Replaced", ignoreCase = true) -> tx("Purana hata, naya aa gaya", "Old out, new in")
                stock -> tx("Maal godown me pahunch gaya!", "Stock reached the godown!")
                state.title.contains("Added to Purchase", ignoreCase = true) -> tx("Kharid bill me jud gaya", "Added to the purchase bill")
                else -> tx("Kharid bill save, stock badh gaya!", "Purchase saved, stock increased!")
            }
            Text(
                title,
                color = palette.textPrimary,
                fontFamily = NovaDisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
            state.amount?.takeIf { it > 0.0 }?.let { amt ->
                val shownAmt = rememberCountUp(amt)
                Text(
                    formatInr(shownAmt),
                    color = neoInk(glow),
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 34.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (state.subtitle.isNotBlank()) {
                Text(
                    state.subtitle,
                    color = palette.textSecondary,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Text(
                state.badgeLabel.lowercase().replaceFirstChar { it.uppercase() },
                color = neoInk(NeoMint),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(NeoMint.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val txId = state.transactionId
                when {
                    onAddAnother != null -> BigButton(tx("Ek aur product", "One more product"), Modifier.weight(1f), Icons.Default.Add, primary = false, tag = "celebrate_add_another") {
                        onDismiss(); onAddAnother()
                    }
                    !txId.isNullOrBlank() && onOpenInvoice != null -> BigButton(tx("Bill dekho", "View bill"), Modifier.weight(1f), Icons.AutoMirrored.Filled.ReceiptLong, primary = false, tag = "celebrate_open_bill") {
                        onDismiss(); onOpenInvoice(txId)
                    }
                }
                BigButton(tx("Ho gaya", "Done"), Modifier.weight(1f), Icons.Default.Check, tag = "celebrate_done", onClick = onDismiss)
            }
        }
    }
}

/** Zig-zag bottom edge, like a torn thermal receipt. */
private val ReceiptShape = GenericShape { size, _ ->
    val tooth = 14f
    val r = 22f
    moveTo(0f, r)
    quadraticTo(0f, 0f, r, 0f)
    lineTo(size.width - r, 0f)
    quadraticTo(size.width, 0f, size.width, r)
    lineTo(size.width, size.height - tooth)
    var x = size.width
    var down = true
    val steps = (size.width / tooth).toInt().coerceAtLeast(2)
    val step = size.width / steps
    repeat(steps) {
        x -= step
        lineTo(x + step / 2f, if (down) size.height else size.height - tooth)
        lineTo(x, size.height - tooth)
        down = !down
    }
    close()
}

/**
 * After a sale: the bag scene, the amount, a receipt with the items, the same khata maths the
 * WhatsApp text uses, and one-tap WhatsApp / PDF / print / bill.
 */
@Composable
fun NeoSaleDoneScreen(
    txn: BusinessTransaction,
    party: KhataParty?,
    partyTransactions: List<BusinessTransaction>,
    partyEntries: List<KhataEntry>,
    profile: BusinessProfile?,
    language: AppLanguage,
    isBoss: Boolean,
    onWhatsApp: (BusinessTransaction) -> Unit,
    onSharePdf: (BusinessTransaction) -> Unit,
    onPrint: (BusinessTransaction) -> Unit,
    onOpenInvoice: (BusinessTransaction) -> Unit,
    onNextBill: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(txn.id) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        runCatching { SuccessSoundPlayer.playSuccessChime() }
    }
    BackHandler(onBack = onNextBill)
    val lines = remember(txn) { txn.parseLineItems() }
    val story = remember(txn, party, partyTransactions, partyEntries) {
        if (party != null) KhataLedger.billStory(txn, party, partyTransactions, partyEntries) else null
    }
    val partyName = txn.partyName.ifBlank { party?.name.orEmpty() }.ifBlank { tx("Walk-in grahak", "Walk-in customer") }
    val whenText = remember(txn) { SimpleDateFormat("dd MMM yyyy, h:mm a", Locale("en", "IN")).format(Date(txn.effectiveBillDateMs())) }
    var burst by remember { mutableStateOf(0) }
    LaunchedEffect(txn.id) { kotlinx.coroutines.delay(1500); burst++ }

    Box(
        Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .background(Brush.radialGradient(listOf(NeoMint.copy(alpha = if (palette.isDark) 0.22f else 0.16f), Color.Transparent), center = Offset(540f, 260f), radius = 900f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .testTag("sale_done_screen")
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NeoScene(NeoScenes.SaleDone, aspect = 360f / 280f, modifier = Modifier.widthIn(max = 300.dp).testTag("scene_sale_done"))
            Text(tx("Bikri ho gayi!", "Sale done!"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
            val shownTotal = rememberCountUp(txn.totalAmount)
            Text(
                formatInr(shownTotal),
                color = neoInk(NeoMint),
                fontFamily = NovaDisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 44.sp,
                maxLines = 1,
                modifier = Modifier.testTag("sale_done_amount")
            )
            Text(
                "${txn.billNumber.ifBlank { "Bill" }} · $partyName",
                color = palette.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(whenText, color = palette.textSecondary, fontSize = 13.sp)
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val paidFull = txn.udharAmount <= 0.5
                StatusChip(if (paidFull) tx("Pura paid", "Fully paid") else tx("Udhar ${formatInr(txn.udharAmount)}", "Credit ${formatInr(txn.udharAmount)}"), if (paidFull) NeoMint else NeoCoral)
                StatusChip(txn.paymentMode.lowercase().replaceFirstChar { it.uppercase() }, NeoSky)
                if (isBoss && txn.totalProfit > 0.5) StatusChip(tx("Munafa ${formatInr(txn.totalProfit)}", "Profit ${formatInr(txn.totalProfit)}"), NeoSun)
            }

            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionKey("WhatsApp", Icons.Default.Share, NeoMint, Modifier.weight(1f), "sale_done_whatsapp") { onWhatsApp(txn) }
                ActionKey("PDF", Icons.Default.PictureAsPdf, NeoCoral, Modifier.weight(1f), "sale_done_pdf") { onSharePdf(txn) }
                ActionKey("Print", Icons.Default.Print, NeoSky, Modifier.weight(1f), "sale_done_print") { onPrint(txn) }
                ActionKey("Bill", Icons.AutoMirrored.Filled.ReceiptLong, NeoViolet, Modifier.weight(1f), "sale_done_invoice") { onOpenInvoice(txn) }
            }
            Spacer(Modifier.height(18.dp))
            // Receipt
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(ReceiptShape)
                    .background(palette.paperBg)
                    .border(1.dp, palette.paperBorder, ReceiptShape)
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp)
                    .testTag("sale_done_receipt"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    (profile?.businessName?.ifBlank { null } ?: tx("Meri dukaan", "My shop")).uppercase(),
                    color = palette.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                DashedLine()
                val shownLines = lines.take(5)
                if (shownLines.isEmpty() && txn.itemsSummary.isNotBlank()) {
                    Text(txn.itemsSummary, color = palette.textPrimary, fontSize = 14.sp)
                }
                shownLines.forEach { l ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(l.productName, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(l.qtyRateText { formatInr(it) }, color = palette.textSecondary, fontSize = 12.sp)
                        }
                        Text(formatInr(l.lineTotal), color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (lines.size > shownLines.size) {
                    Text(tx("+ ${lines.size - shownLines.size} aur item", "+ ${lines.size - shownLines.size} more items"), color = palette.textSecondary, fontSize = 12.sp)
                }
                DashedLine()
                if (txn.couponAmount > 0.009) ReceiptRow("Coupon", "− ${formatInr(txn.couponAmount)}", palette.textSecondary)
                ReceiptRow(tx("Is bill ka total", "This bill's total"), formatInr(txn.totalAmount), palette.textPrimary, bold = true)
                if (story != null && abs(story.before) > 0.5) {
                    if (story.before > 0) ReceiptRow(tx("Pichhla baaki", "Previous due"), "+ ${formatInr(story.before)}", neoInk(NeoCoral))
                    else ReceiptRow(tx("Pehle ka advance", "Earlier advance"), "− ${formatInr(-story.before)}", neoInk(NeoSky))
                    ReceiptRow("Kul", formatInr(story.before + story.billTotal), palette.textPrimary)
                }
                if (txn.paidAmount > 0.009) ReceiptRow(tx("Jama (${txn.paymentMode.lowercase()})", "Paid (${txn.paymentMode.lowercase()})"), "− ${formatInr(txn.paidAmount)}", neoInk(NeoMint))
                DashedLine()
                val after = story?.after ?: (txn.totalAmount - txn.paidAmount)
                when {
                    after > 0.5 -> ReceiptRow(if (story != null) tx("Ab total baaki", "Total due now") else "Baaki", formatInr(after), neoInk(NeoCoral), bold = true, big = true)
                    after < -0.5 -> ReceiptRow(tx("Advance bacha", "Advance left"), formatInr(-after), neoInk(NeoSky), bold = true, big = true)
                    else -> ReceiptRow(tx("Hisaab saaf", "All settled"), "₹0 ✓", neoInk(NeoMint), bold = true, big = true)
                }
            }

        }
        NeoConfetti(burstKey = burst, modifier = Modifier.fillMaxSize())
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, palette.canvas, palette.canvas)))
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            BigButton(tx("Agla bill banao", "Make next bill"), Modifier.fillMaxWidth(), Icons.Default.Add, tag = "sale_done_next_bill", onClick = onNextBill)
        }
    }
}

@Composable
private fun StatusChip(text: String, color: Color) {
    Text(
        text,
        color = neoInk(color),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun DashedLine() {
    val palette = LocalIbmsPalette.current
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(2.dp)) {
        val dash = 10f
        var x = 0f
        while (x < size.width) {
            drawLine(palette.paperBorder, Offset(x, size.height / 2), Offset((x + dash / 1.6f).coerceAtMost(size.width), size.height / 2), strokeWidth = size.height)
            x += dash
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, valueColor: Color, bold: Boolean = false, big: Boolean = false) {
    val palette = LocalIbmsPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = if (bold) palette.textPrimary else palette.textSecondary, fontSize = if (big) 16.sp else 14.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = if (big) 20.sp else 14.sp, fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold, fontFamily = if (big) NovaDisplayFamily else null)
    }
}

@Composable
private fun ActionKey(label: String, icon: ImageVector, tint: Color, modifier: Modifier, tag: String, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .neoPressable(scaleTo = 0.95f, onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(tint.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = neoInk(tint), modifier = Modifier.size(22.dp))
        }
        Text(label, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
