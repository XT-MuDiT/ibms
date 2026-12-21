package com.example.ui.celebrate

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.util.ReceiptPainter
import com.example.ui.util.tx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Press Print → see the slip first, exactly as the thermal printer will draw it
 * (same picture that is sent to the Wi-Fi printer), then pick how to print.
 */
@Composable
fun ReceiptPreviewDialog(
    txn: BusinessTransaction,
    profile: BusinessProfile?,
    party: KhataParty?,
    partyTransactions: List<BusinessTransaction>,
    partyEntries: List<KhataEntry>,
    savedPaperMm: Int,
    printerAddress: String,
    isPrinting: Boolean,
    onPrintWifi: (Bitmap, Int) -> Unit,
    onPrintPhone: () -> Unit,
    onShare: () -> Unit,
    onSetupPrinter: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        ReceiptPreviewContent(
            txn, profile, party, partyTransactions, partyEntries, savedPaperMm, printerAddress, isPrinting,
            onPrintWifi, onPrintPhone, onShare, onSetupPrinter, onDismiss
        )
    }
}

@Composable
fun ReceiptPreviewContent(
    txn: BusinessTransaction,
    profile: BusinessProfile?,
    party: KhataParty?,
    partyTransactions: List<BusinessTransaction>,
    partyEntries: List<KhataEntry>,
    savedPaperMm: Int,
    printerAddress: String,
    isPrinting: Boolean,
    onPrintWifi: (Bitmap, Int) -> Unit,
    onPrintPhone: () -> Unit,
    onShare: () -> Unit,
    onSetupPrinter: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var paperMm by remember { mutableIntStateOf(if (savedPaperMm <= 58) 58 else 80) }
    val bitmap by produceState<Bitmap?>(null, txn, paperMm, party, partyTransactions.size, partyEntries.size) {
        value = null
        value = withContext(Dispatchers.Default) {
            runCatching { ReceiptPainter.saleReceipt(txn, profile, party, partyTransactions, partyEntries, paperMm) }.getOrNull()
        }
    }
    val desk = Color(0xFF1B1D22)

    Column(Modifier.fillMaxSize().background(desk)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("receipt_preview_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx("Peeche", "Back"), tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    tx("PRINT SE PEHLE DEKHO", "PRINT PREVIEW"),
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
                Text(
                    txn.billNumber.ifBlank { tx("Bill", "Bill") },
                    color = Color.White,
                    fontFamily = NovaDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
            }
            // paper width toggle
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.08f)).padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(58, 80).forEach { mm ->
                    val on = paperMm == mm
                    Text(
                        "${mm}mm",
                        color = if (on) NeoOnSun else Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (on) NeoSun else Color.Transparent)
                            .neoPressable(scaleTo = 0.94f) { paperMm = mm }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("receipt_paper_$mm")
                    )
                }
            }
        }

        // the slip
        Box(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val bmp = bitmap
            val slipWidth = if (paperMm <= 58) 260.dp else 330.dp
            if (bmp == null) {
                Box(Modifier.width(slipWidth).height(420.dp).background(Color.White), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF999999), strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
                }
            } else {
                Column(
                    Modifier.widthIn(max = slipWidth).shadow(18.dp, RoundedCornerShape(2.dp)).testTag("receipt_preview_slip")
                ) {
                    Image(
                        bitmap = remember(bmp) { bmp.asImageBitmap() },
                        contentDescription = tx("Bill ki parchi", "Receipt"),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.width(slipWidth).aspectRatio(bmp.width.toFloat() / bmp.height.coerceAtLeast(1))
                    )
                    TornEdge(Modifier.width(slipWidth).height(10.dp))
                }
            }
        }

        // actions
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(palette.card)
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val hasWifi = printerAddress.isNotBlank()
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.textPrimary)
                    .neoPressable(enabled = !isPrinting && bitmap != null, scaleTo = 0.97f) {
                        val b = bitmap ?: return@neoPressable
                        if (hasWifi) onPrintWifi(b, paperMm) else onPrintPhone()
                    }
                    .padding(vertical = 16.dp)
                    .testTag("receipt_print_main"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPrinting) {
                    CircularProgressIndicator(color = palette.canvas, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(if (hasWifi) Icons.Default.Wifi else Icons.Default.Print, contentDescription = null, tint = palette.canvas, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    when {
                        isPrinting -> tx("Bhej rahe hain…", "Sending…")
                        hasWifi -> tx("Printer pe chhaapo", "Print on printer")
                        else -> tx("Print karo", "Print")
                    },
                    color = palette.canvas,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (hasWifi) {
                    PreviewAction(Icons.Default.PhoneAndroid, tx("Phone se print", "Phone print"), "receipt_print_phone", Modifier.weight(1f), onPrintPhone)
                } else {
                    PreviewAction(Icons.Default.Wifi, tx("Wi-Fi printer jodo", "Add Wi-Fi printer"), "receipt_setup_printer", Modifier.weight(1f), onSetupPrinter)
                }
                PreviewAction(Icons.Default.Share, tx("Share / WhatsApp", "Share / WhatsApp"), "receipt_share", Modifier.weight(1f), onShare)
            }
            if (hasWifi) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(NeoMint))
                    Spacer(Modifier.width(6.dp))
                    Text(tx("Printer: ", "Printer: ") + printerAddress, color = palette.textSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun PreviewAction(icon: ImageVector, label: String, tag: String, modifier: Modifier, onClick: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .neoPressable(scaleTo = 0.96f, onClick = onClick)
            .padding(vertical = 13.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(7.dp))
        Text(label, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
    }
}

/** Saw-tooth bottom like paper torn off a till roll. */
@Composable
private fun TornEdge(modifier: Modifier) {
    Canvas(modifier) {
        val tooth = 12.dp.toPx()
        val n = (size.width / tooth).toInt().coerceAtLeast(1)
        val w = size.width / n
        val p = Path().apply {
            moveTo(0f, 0f)
            for (i in 0 until n) {
                lineTo(i * w + w / 2f, size.height)
                lineTo((i + 1) * w, 0f)
            }
            close()
        }
        drawPath(p, Color.White)
    }
}
