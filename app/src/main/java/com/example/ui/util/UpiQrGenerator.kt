package com.example.ui.util

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.components.JsonVectorAnimation
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.util.Locale

/**
 * Generates NPCI-compliant dynamic UPI Payment QR codes (`upi://pay?pa=...&pn=...&am=...&cu=INR`)
 * that work directly with PhonePe, Google Pay, Paytm, and BHIM — zero payment gateway required.
 */
object UpiQrGenerator {

    fun buildUpiPaymentUri(
        upiId: String,
        payeeName: String,
        amount: Double,
        transactionNote: String = ""
    ): String {
        val cleanPa = upiId.trim()
        val cleanPn = payeeName.trim().ifBlank { "VyaparFlow Store" }
        val cleanAm = String.format(Locale.US, "%.2f", amount.coerceAtLeast(0.01))
        val builder = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", cleanPa)
            .appendQueryParameter("pn", cleanPn)
            .appendQueryParameter("am", cleanAm)
            .appendQueryParameter("cu", "INR")
        if (transactionNote.isNotBlank()) {
            builder.appendQueryParameter("tn", transactionNote.take(40))
        }
        return builder.build().toString()
    }

    fun generateQrBitmap(content: String, sizePx: Int = 560): Bitmap? {
        if (content.isBlank()) return null
        return try {
            val hints = mapOf(
                EncodeHintType.MARGIN to 2,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val pixels = IntArray(sizePx * sizePx)
            for (y in 0 until sizePx) {
                val offset = y * sizePx
                for (x in 0 until sizePx) {
                    pixels[offset + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
                }
            }
            bitmap.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            bitmap
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Custom Amount NPCI UPI QR Modal for counter checkout & standalone custom ₹ QR generation.
 * Displays an instant scan-ready QR without any payment gateway or notification listener.
 */
@Composable
fun UpiPaymentQrDialog(
    upiId: String,
    shopName: String,
    qrAmount: Double,
    totalBillAmount: Double,
    cashPaidAmount: Double,
    billNumber: String,
    onMarkPaidAndClose: (sourceApp: String, verificationMode: String, referenceNote: String) -> Unit,
    onCustomAmountPaidAndClose: ((amount: Double, sourceApp: String, verificationMode: String, referenceNote: String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var showSetupGuide by remember { mutableStateOf(upiId.isBlank()) }
    var customAmountText by remember(qrAmount, billNumber) {
        mutableStateOf(
            if (qrAmount > 0.0) {
                if (qrAmount % 1.0 == 0.0) qrAmount.toLong().toString()
                else String.format(Locale.US, "%.2f", qrAmount)
            } else ""
        )
    }
    var editingCustomAmount by remember(qrAmount, billNumber) { mutableStateOf(qrAmount <= 0.0) }
    val effectiveQrAmount = customAmountText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0
    var utrNote by remember(billNumber, qrAmount) { mutableStateOf("") }

    val upiUri = remember(upiId, shopName, effectiveQrAmount, billNumber) {
        if (effectiveQrAmount > 0.0 && upiId.isNotBlank()) {
            UpiQrGenerator.buildUpiPaymentUri(
                upiId = upiId,
                payeeName = shopName,
                amount = effectiveQrAmount,
                transactionNote = "Bill $billNumber"
            )
        } else ""
    }
    val qrBitmap = remember(upiUri) {
        if (upiUri.isBlank()) null else UpiQrGenerator.generateQrBitmap(upiUri, 540)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.2.dp, palette.border),
            shadowElevation = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("upi_payment_qr_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(AuroraPurple, AuroraBlue))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        Column {
                            Text(
                                text = "CUSTOM AMOUNT UPI QR",
                                style = CredOverlineStyle,
                                color = palette.accentPurple
                            )
                            Text(
                                text = shopName.ifBlank { "VyaparFlow Store" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = palette.textPrimary
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showSetupGuide = !showSetupGuide }) {
                            Icon(
                                Icons.Default.HelpOutline,
                                contentDescription = "UPI ID Setup Guide",
                                tint = palette.accentBlue
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                        }
                    }
                }

                if (upiId.isNotBlank()) {
                    Surface(
                        color = palette.accentBlue.copy(alpha = if (palette.isDark) 0.16f else 0.10f),
                        border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            JsonVectorAnimation(
                                rawJsonRes = R.raw.anim_qr_scan_pulse,
                                centerVectorRes = R.drawable.ic_upi_shield,
                                size = 36.dp,
                                accentColor = palette.accentBlue,
                                secondaryColor = palette.accentEmerald
                            )
                            Text(
                                text = "Direct NPCI QR locks exact ₹ in PhonePe / GPay / Paytm. Confirm below once received.",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Dynamic / Custom Amount Banner
                Surface(
                    color = palette.accentEmerald.copy(alpha = if (palette.isDark) 0.16f else 0.10f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, palette.accentEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    cashPaidAmount > 0.5 -> "REMAINING QR (BILL ${formatInr(totalBillAmount)} − CASH ${formatInr(cashPaidAmount)})"
                                    qrAmount <= 0.0 -> "CUSTOM AMOUNT UPI QR"
                                    else -> "EXACT SCAN & PAY AMOUNT"
                                },
                                style = CredOverlineStyle.copy(fontSize = 9.5.sp),
                                color = palette.accentEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = { editingCustomAmount = !editingCustomAmount },
                                color = palette.card,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("upi_qr_edit_amount_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit custom QR amount",
                                        tint = palette.accentPurple,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (editingCustomAmount) "Done" else "Custom ₹",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.accentPurple
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (effectiveQrAmount > 0.0) formatInr(effectiveQrAmount) else "₹0.00",
                            style = CredMonoLargeStyle.copy(fontSize = 30.sp),
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                        if (editingCustomAmount) {
                            OutlinedTextField(
                                value = customAmountText,
                                onValueChange = { raw ->
                                    val filtered = raw.filter { it.isDigit() || it == '.' }
                                    if (filtered.count { it == '.' } <= 1) {
                                        customAmountText = filtered.take(10)
                                    }
                                },
                                label = { Text("Enter Custom QR Amount (₹)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("upi_qr_custom_amount_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(100, 500, 1000).forEach { addAmt ->
                                    OutlinedButton(
                                        onClick = {
                                            val updated = (customAmountText.toDoubleOrNull() ?: 0.0) + addAmt
                                            customAmountText = if (updated % 1.0 == 0.0) updated.toLong().toString()
                                            else String.format(Locale.US, "%.2f", updated)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(36.dp)
                                    ) {
                                        Text("+₹$addAmt", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        customAmountText = if (qrAmount > 0.0) {
                                            if (qrAmount % 1.0 == 0.0) qrAmount.toLong().toString()
                                            else String.format(Locale.US, "%.2f", qrAmount)
                                        } else ""
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(36.dp)
                                ) {
                                    Text(if (qrAmount > 0.0) "Reset" else "Clear", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (upiId.isNotBlank()) {
                            Text(
                                text = "UPI ID: $upiId",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (showSetupGuide || upiId.isBlank()) {
                    Surface(
                        color = palette.cardMuted,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Direct Merchant UPI Setup (No Gateway)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.accentPurple
                            )
                            Text(
                                text = "Your official UPI ID (VPA) directly embeds the exact ₹ amount into every customer's PhonePe / GPay / Paytm scanner:",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                            Text(
                                text = "• PhonePe Business: Profile → Manage QR → Copy VPA (e.g. Q12345678@ybl).",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "• Google Pay for Business: My QR Code → Copy UPI ID shown below QR.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "• Save your VPA once in Settings → Business Profile → UPI ID.",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentEmerald
                            )
                        }
                    }
                }

                if (qrBitmap != null) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(2.dp, Brush.linearGradient(listOf(AuroraPurple, AuroraPink, AuroraBlue))),
                        shadowElevation = 10.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "UPI QR for ${formatInr(effectiveQrAmount)}",
                                modifier = Modifier.size(210.dp)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf("PhonePe" to Color(0xFF5F259F), "GPay" to Color(0xFF1A73E8), "Paytm" to Color(0xFF00BAF2), "BHIM" to Color(0xFF00796B)).forEach { (app, clr) ->
                                    Surface(
                                        color = clr.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = app,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = clr,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = utrNote,
                        onValueChange = { utrNote = it.take(40) },
                        label = { Text("UTR / Reference Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upi_qr_utr_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Close", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val customHandler = onCustomAmountPaidAndClose
                                if (customHandler != null) {
                                    customHandler(effectiveQrAmount, "UPI_QR", "MANUAL", utrNote.trim())
                                } else {
                                    onMarkPaidAndClose("UPI_QR", "MANUAL", utrNote.trim())
                                }
                            },
                            enabled = effectiveQrAmount > 0.0,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraEmerald,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp)
                                .testTag("upi_qr_mark_paid_btn")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(text = "Paid ✓", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                } else if (upiId.isNotBlank() && effectiveQrAmount <= 0.0) {
                    Surface(
                        color = palette.cardMuted,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Enter any ₹ amount above to generate a scan-ready Custom Amount UPI QR.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Close", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraPurple, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Got it — I'll add UPI ID in Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
