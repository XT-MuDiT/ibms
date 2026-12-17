package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CouponBatch
import com.example.data.model.KhataParty
import com.example.data.model.ReturnNote
import com.example.data.model.ReturnNoteType
import com.example.data.model.StaffExpenseEntry
import com.example.data.model.StaffMember
import com.example.data.model.StaffSalarySummary
import com.example.data.model.StockExchangeDirection
import com.example.data.model.StockExchangeEntry
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.math.abs

object InvoicePdfGenerator {

    fun buildThermalBillPdfFile(
        context: Context,
        txn: BusinessTransaction,
        profile: BusinessProfile?,
        party: KhataParty?,
        language: AppLanguage
    ): File {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeName = txn.billNumber.ifBlank { txn.id.take(8) }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val pdfFile = File(dir, "IBMS_Slip_$safeName.pdf")

        val lines = txn.parseLineItems()
        val rowCount = lines.size.coerceAtLeast(1)
        val extraCouponHeight = (if (txn.couponAmount > 0.01 || txn.excessAdvanceAmount > 0.01) 38 else 0) +
            (if (party != null && abs(party.balance) > 0.5) 16 else 0)
        val widthPt = 226 // Authentic 80mm thermal paper width @ 72dpi
        val heightPt = (210 + rowCount * 22 + extraCouponHeight).coerceIn(280, 1450)

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(widthPt, heightPt, 1).create()
        val page = doc.startPage(pageInfo)
        drawDmartThermalSlip(page.canvas, widthPt.toFloat(), txn, profile, party, language)
        doc.finishPage(page)

        FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
        doc.close()
        return pdfFile
    }

    fun printThermalBillPdf(
        context: Context,
        txn: BusinessTransaction,
        profile: BusinessProfile?,
        party: KhataParty?,
        language: AppLanguage
    ): Result<Unit> {
        return try {
            val pdfFile = buildThermalBillPdfFile(context, txn, profile, party, language)
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                ?: return Result.failure(IllegalStateException("Print service unavailable on this device"))
            val jobName = "${profile?.businessName?.ifBlank { "VyaparFlow" } ?: "VyaparFlow"}_${txn.billNumber.ifBlank { "Slip" }}"
            val adapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    try {
                        FileInputStream(pdfFile).use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    }
                }
            }
            printManager.print(jobName, adapter, PrintAttributes.Builder().build())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Authentic DMart / Wholesale 80mm Compact Thermal Slip PDF:
     * - Adapts automatically to Boss's language choice (Hindi vs English/Hinglish)
     * - Shows Shop Name, Customer Name, Date, Compact Item Table, Net Amount & Timestamp
     * - Opens Customer/Supplier WhatsApp directly if a phone number is provided!
     */
    fun createAndShareThermalBillPdf(
        context: Context,
        txn: BusinessTransaction,
        profile: BusinessProfile?,
        party: KhataParty?,
        language: AppLanguage,
        directWhatsAppPhone: String? = null
    ): Result<Unit> {
        return try {
            val pdfFile = buildThermalBillPdfFile(context, txn, profile, party, language)

            val shop = profile?.businessName?.ifBlank { "IBMS" } ?: "IBMS"
            val subject = "$shop - ${txn.billNumber}"
            val caption = if (language == AppLanguage.HI) {
                "$shop बिल ${txn.billNumber} • कुल राशि: ${formatInr(txn.totalAmount)}"
            } else {
                "$shop Bill ${txn.billNumber} • Net Amount: ${formatInr(txn.totalAmount)}"
            }
            WhatsAppHelper.sharePdfDirectToWhatsApp(
                context = context,
                rawPhone = directWhatsAppPhone ?: party?.phone,
                pdfFile = pdfFile,
                subject = subject,
                caption = caption
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun buildReturnNotePdfFile(
        context: Context,
        note: ReturnNote,
        profile: BusinessProfile?,
        party: KhataParty?,
        language: AppLanguage
    ): File {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeName = note.noteNumber.ifBlank { note.id.take(8) }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val pdfFile = File(dir, "IBMS_Note_$safeName.pdf")

        val lines = note.parseLineItems()
        val rowCount = lines.size.coerceAtLeast(1)
        val widthPt = 226
        val heightPt = (230 + rowCount * 22).coerceIn(300, 1400)

        val isSalesReturn = note.noteType == ReturnNoteType.SALES_RETURN
        val syntheticTxn = BusinessTransaction(
            id = note.id,
            type = if (isSalesReturn) "SALE" else "PURCHASE",
            billNumber = note.noteNumber,
            billDateMs = note.noteDateMs,
            partyId = note.partyId,
            partyName = note.partyName,
            paymentMode = note.refundMode,
            paymentStatus = "PAID",
            totalAmount = note.totalAmount,
            paidAmount = note.totalAmount,
            udharAmount = 0.0,
            staffName = note.staffName,
            note = note.reason,
            itemsSummary = note.itemsSummary,
            lineItemsJson = note.lineItemsJson
        )
        val headerLabel = if (isSalesReturn) {
            if (language == AppLanguage.HI) "क्रेडिट नोट (माल वापसी)" else "CREDIT NOTE (SALES RETURN)"
        } else {
            if (language == AppLanguage.HI) "डेबिट नोट (खरीद वापसी)" else "DEBIT NOTE (PURCHASE RETURN)"
        }

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(widthPt, heightPt, 1).create()
        val page = doc.startPage(pageInfo)
        drawDmartThermalSlip(
            canvas = page.canvas,
            w = widthPt.toFloat(),
            txn = syntheticTxn,
            profile = profile,
            party = party,
            language = language,
            customDocTitle = headerLabel
        )
        doc.finishPage(page)

        FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
        doc.close()
        return pdfFile
    }

    fun printReturnNotePdf(
        context: Context,
        note: ReturnNote,
        profile: BusinessProfile?,
        party: KhataParty?,
        language: AppLanguage
    ): Result<Unit> {
        return try {
            val pdfFile = buildReturnNotePdfFile(context, note, profile, party, language)
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                ?: return Result.failure(IllegalStateException("Print service unavailable on this device"))
            val jobName = "${profile?.businessName?.ifBlank { "VyaparFlow" } ?: "VyaparFlow"}_${note.noteNumber.ifBlank { "Note" }}"
            val adapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    try {
                        FileInputStream(pdfFile).use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    }
                }
            }
            printManager.print(jobName, adapter, PrintAttributes.Builder().build())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun createAndShareReturnNotePdf(
        context: Context,
        note: ReturnNote,
        profile: BusinessProfile?,
        party: KhataParty?,
        language: AppLanguage,
        directWhatsAppPhone: String? = null
    ): Result<Unit> {
        return try {
            val pdfFile = buildReturnNotePdfFile(context, note, profile, party, language)
            val shop = profile?.businessName?.ifBlank { "IBMS" } ?: "IBMS"
            val kind = if (note.noteType == ReturnNoteType.SALES_RETURN) "Credit Note" else "Debit Note"
            val subject = "$shop - $kind ${note.noteNumber}"
            val caption = "$shop $kind ${note.noteNumber} • Return Total: ${formatInr(note.totalAmount)}"
            WhatsAppHelper.sharePdfDirectToWhatsApp(
                context = context,
                rawPhone = directWhatsAppPhone ?: party?.phone,
                pdfFile = pdfFile,
                subject = subject,
                caption = caption
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawDmartThermalSlip(
        canvas: Canvas,
        w: Float,
        txn: BusinessTransaction,
        profile: BusinessProfile?,
        party: KhataParty?,
        language: AppLanguage,
        customDocTitle: String? = null
    ) {
        val isHindi = language == AppLanguage.HI
        val ink = Color.parseColor("#111111")
        val muted = Color.parseColor("#333333")
        val paper = Color.parseColor("#FFFFFF")

        val bgPaint = Paint().apply { color = paper }
        canvas.drawRect(0f, 0f, w, canvas.height.toFloat(), bgPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            strokeWidth = 0.8f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }
        val pad = 10f
        var y = 18f

        // Top Invocation + Shop Name (Clean DMart/Wholesale slip)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        if (isHindi) {
            textPaint.textSize = 8.5f
            canvas.drawText("|| श्री गणेशाय नमः ||", w / 2f, y, textPaint)
            y += 14f
        }
        val shopName = profile?.businessName?.ifBlank { "IBMS STORE" } ?: "IBMS STORE"
        textPaint.textSize = 11.5f
        canvas.drawText(shopName.take(28), w / 2f, y, textPaint)
        y += 6f

        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 13f

        // Sale Type & Date Row (matching reference photo!)
        val saleLabel = customDocTitle ?: when {
            txn.type == "PURCHASE" -> if (isHindi) "खरीद बिल" else "PURCHASE BILL"
            txn.paymentMode == "UDHAR" || txn.udharAmount > 0.5 -> if (isHindi) "उधार बिक्री" else "CREDIT SALE"
            else -> if (isHindi) "नकद बिक्री" else "CASH SALE"
        }
        val dateStr = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(txn.effectiveBillDateMs()))
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = 8.5f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(saleLabel, pad, y, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(if (isHindi) "दि.: $dateStr" else "Dt.: $dateStr", w - pad, y, textPaint)
        y += 12f

        // Customer / Supplier Name Row (only Customer Name + Bill No, clean & compact)
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 8f
        val partyName = txn.partyName.ifBlank { party?.name.orEmpty() }.ifBlank {
            if (isHindi) "नकद ग्राहक" else "Walk-in Customer"
        }
        val partyLabel = if (isHindi) {
            if (txn.type == "SALE") "ग्राहक: $partyName" else "सप्लायर: $partyName"
        } else {
            if (txn.type == "SALE") "Customer: $partyName" else "Supplier: $partyName"
        }
        canvas.drawText(partyLabel.take(30), pad, y, textPaint)
        if (txn.billNumber.isNotBlank()) {
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("#${txn.billNumber.take(10)}", w - pad, y, textPaint)
        }
        y += 6f

        // Table Header with Top & Bottom Rules (क्रम | वस्तु | मात्रा | भाव | रकम)
        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 11f
        textPaint.textSize = 7.5f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(if (isHindi) "क्रम" else "No", pad, y, textPaint)
        canvas.drawText(if (isHindi) "वस्तु" else "Item", pad + 18f, y, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(if (isHindi) "मात्रा" else "Qty", w - pad - 82f, y, textPaint)
        canvas.drawText(if (isHindi) "भाव" else "Rate", w - pad - 42f, y, textPaint)
        canvas.drawText(if (isHindi) "रकम" else "Amt", w - pad, y, textPaint)
        y += 5f
        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 12f

        // Compact Item Rows (exact tabular layout like photo!)
        val lines = txn.parseLineItems()
        val rowRulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCCCCC")
            strokeWidth = 0.45f
        }
        if (lines.isEmpty()) {
            textPaint.textAlign = Paint.Align.LEFT
            textPaint.typeface = Typeface.DEFAULT
            textPaint.textSize = 8f
            canvas.drawText("1  ${txn.itemsSummary.ifBlank { "Items" }.take(22)}", pad, y, textPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            canvas.drawText(String.format(java.util.Locale.US, "%.2f", txn.totalAmount), w - pad, y, textPaint)
            y += 16f
        } else {
            lines.forEachIndexed { idx, line ->
                textPaint.color = ink
                textPaint.textAlign = Paint.Align.LEFT
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textPaint.textSize = 7.8f
                canvas.drawText("${idx + 1}", pad, y, textPaint)
                canvas.drawText(line.productName.take(15), pad + 16f, y, textPaint)

                textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textPaint.textSize = 7.4f
                textPaint.textAlign = Paint.Align.RIGHT
                val rateDisplay = if (line.rate > 0.0 && line.rate < 1.0) {
                    String.format(java.util.Locale.US, "%.3f", line.rate).trimEnd('0').trimEnd('.')
                } else {
                    String.format(java.util.Locale.US, "%.2f", line.rate)
                }
                canvas.drawText(line.formattedQtyDisplay().take(8), w - pad - 82f, y, textPaint)
                canvas.drawText(rateDisplay, w - pad - 42f, y, textPaint)
                canvas.drawText(String.format(java.util.Locale.US, "%.2f", line.lineTotal), w - pad, y, textPaint)

                y += 5f
                canvas.drawLine(pad, y, w - pad, y, rowRulePaint)
                y += 12f
            }
        }

        // Double Line + Bold Net Amount Row (matching reference photo!)
        y += 2f
        canvas.drawLine(pad, y, w - pad, y, linePaint)
        canvas.drawLine(pad, y + 2f, w - pad, y + 2f, linePaint)
        y += 14f

        if (txn.couponAmount > 0.01) {
            textPaint.color = muted
            textPaint.textSize = 7.8f
            textPaint.typeface = Typeface.DEFAULT
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(if (isHindi) "सब-टोटल" else "Sub-Total", pad, y, textPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("₹${formatClean(txn.grossTotal())}", w - pad, y, textPaint)
            y += 11f

            textPaint.textAlign = Paint.Align.LEFT
            val cLabel = if (txn.couponNote.isNotBlank()) "Coupon (${txn.couponNote.take(10)})" else "Cash Coupon"
            canvas.drawText(cLabel, pad, y, textPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("-₹${formatClean(txn.couponAmount)}", w - pad, y, textPaint)
            y += 13f
        } else {
            y += 2f
        }

        textPaint.color = ink
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 10.5f
        canvas.drawText(if (isHindi) "कुल राशि : ₹" else "Net Amount : ₹", pad, y, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textPaint.textSize = 11.5f
        canvas.drawText(String.format(java.util.Locale.US, "%.2f", txn.totalAmount), w - pad, y, textPaint)

        if (txn.udharAmount > 0.5) {
            y += 12f
            textPaint.textSize = 7.8f
            textPaint.typeface = Typeface.DEFAULT
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(
                if (isHindi) "जमा: ₹${formatClean(txn.paidAmount)} | बाकी: ₹${formatClean(txn.udharAmount)}"
                else "Paid: ₹${formatClean(txn.paidAmount)} | Due: ₹${formatClean(txn.udharAmount)}",
                pad,
                y,
                textPaint
            )
        } else if (txn.excessAdvanceAmount > 0.5) {
            y += 12f
            textPaint.textSize = 7.8f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(
                if (isHindi) "जमा: ₹${formatClean(txn.paidAmount)} | अतिरिक्त एडवांस: +₹${formatClean(txn.excessAdvanceAmount)}"
                else "Paid: ₹${formatClean(txn.paidAmount)} | Extra Adv: +₹${formatClean(txn.excessAdvanceAmount)}",
                pad,
                y,
                textPaint
            )
        }

        if (party != null && abs(party.balance) > 0.5) {
            y += 12f
            val isSup = party.partyType == "SUPPLIER"
            textPaint.textSize = 7.8f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(
                if (isHindi) "कुल खाता शेष: ${formatStatementBal(party.balance, isSup)}"
                else "Net A/C Balance: ${formatStatementBal(party.balance, isSup)}",
                pad,
                y,
                textPaint
            )
        }

        y += 6f
        canvas.drawLine(pad, y, w - pad, y, linePaint)
        canvas.drawLine(pad, y + 2f, w - pad, y + 2f, linePaint)
        y += 15f

        // Thank You Footer + Timestamp (HH:mm:ss)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 8.5f
        canvas.drawText(
            if (isHindi) "|| धन्यवाद • फिर पधारें ||" else "|| Thank you for shopping ||",
            w / 2f,
            y,
            textPaint
        )
        y += 12f
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = muted
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textPaint.textSize = 7.5f
        val timeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date(txn.effectiveBillDateMs()))
        canvas.drawText(timeStr, pad, y, textPaint)
    }

    fun createAndShareInvoicePdf(
        context: Context,
        txn: BusinessTransaction,
        profile: BusinessProfile?,
        party: KhataParty?,
        directWhatsAppPhone: String? = null
    ): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
            val safeName = txn.billNumber.ifBlank { txn.id.take(8) }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val pdfFile = File(dir, "IBMS_$safeName.pdf")

            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 72dpi
            val page = doc.startPage(pageInfo)
            drawInvoicePage(page.canvas, txn, profile, party)
            doc.finishPage(page)

            FileOutputStream(pdfFile).use { out ->
                doc.writeTo(out)
            }
            doc.close()

            WhatsAppHelper.sharePdfDirectToWhatsApp(
                context = context,
                rawPhone = directWhatsAppPhone ?: party?.phone,
                pdfFile = pdfFile,
                subject = "${profile?.businessName?.ifBlank { "IBMS" } ?: "IBMS"} - ${txn.billNumber}",
                caption = "Invoice ${txn.billNumber} • Total: ${formatInr(txn.totalAmount)}"
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawInvoicePage(
        canvas: Canvas,
        txn: BusinessTransaction,
        profile: BusinessProfile?,
        party: KhataParty?
    ) {
        val navy = Color.parseColor("#0F172A")
        val indigo = Color.parseColor("#4338CA")
        val indigoTint = Color.parseColor("#EEF2FF")
        val emerald = Color.parseColor("#059669")
        val emeraldTint = Color.parseColor("#ECFDF5")
        val crimson = Color.parseColor("#E11D48")
        val crimsonTint = Color.parseColor("#FFF1F2")
        val mutedInk = Color.parseColor("#475569")
        val borderSlate = Color.parseColor("#E2E8F0")
        val canvasMist = Color.parseColor("#F8FAFC")

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy }

        // Top Fintech Accent Strip (Indigo + Emerald Split)
        fillPaint.color = indigo
        canvas.drawRect(0f, 0f, 430f, 8f, fillPaint)
        fillPaint.color = emerald
        canvas.drawRect(430f, 0f, 595f, 8f, fillPaint)

        // Editorial Clean Masthead
        val shopName = profile?.businessName?.ifBlank { "IBMS Wholesale Store" } ?: "IBMS Wholesale Store"
        textPaint.color = indigo
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 9.5f
        canvas.drawText(
            if (txn.type == "SALE") "TAX / WHOLESALE INVOICE" else "PURCHASE VOUCHER",
            32f,
            34f,
            textPaint
        )

        textPaint.color = navy
        textPaint.textSize = 22f
        canvas.drawText(shopName.take(36), 32f, 58f, textPaint)

        textPaint.color = mutedInk
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 9.5f
        val addressLine = profile?.businessAddress?.ifBlank { profile.businessCategory }.orEmpty()
        if (addressLine.isNotBlank()) {
            canvas.drawText(addressLine.take(64), 32f, 75f, textPaint)
        }
        val contactLine = listOfNotNull(
            profile?.mobileNumber?.takeIf(String::isNotBlank)?.let { "Ph: $it" },
            profile?.gstNumber?.takeIf(String::isNotBlank)?.let { "GSTIN: $it" }
        ).joinToString("  •  ")
        if (contactLine.isNotBlank()) {
            canvas.drawText(contactLine.take(64), 32f, 90f, textPaint)
        }

        // Right Metadata Card
        fillPaint.color = canvasMist
        canvas.drawRoundRect(392f, 22f, 563f, 96f, 10f, 10f, fillPaint)
        strokePaint.color = borderSlate
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(392f, 22f, 563f, 96f, 10f, 10f, strokePaint)

        textPaint.color = mutedInk
        textPaint.textSize = 8.5f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("INVOICE NO", 404f, 38f, textPaint)
        textPaint.color = navy
        textPaint.textSize = 12f
        canvas.drawText(txn.billNumber.ifBlank { txn.id.take(8) }, 404f, 54f, textPaint)

        textPaint.color = mutedInk
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 9.5f
        canvas.drawText("Date: ${formatDateOnly(txn.effectiveBillDateMs())}", 404f, 70f, textPaint)

        val isPending = txn.isPending()
        fillPaint.color = if (isPending) crimsonTint else emeraldTint
        canvas.drawRoundRect(404f, 76f, 488f, 91f, 5f, 5f, fillPaint)
        textPaint.color = if (isPending) crimson else emerald
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 8.5f
        canvas.drawText(txn.paymentStatus, 412f, 86.5f, textPaint)

        // Side-by-Side Billed To & Payment Terms Cards
        var y = 114f
        fillPaint.color = canvasMist
        canvas.drawRoundRect(32f, y, 304f, y + 70f, 10f, 10f, fillPaint)
        canvas.drawRoundRect(314f, y, 563f, y + 70f, 10f, 10f, fillPaint)
        strokePaint.color = borderSlate
        canvas.drawRoundRect(32f, y, 304f, y + 70f, 10f, 10f, strokePaint)
        canvas.drawRoundRect(314f, y, 563f, y + 70f, 10f, 10f, strokePaint)

        textPaint.color = indigo
        textPaint.textSize = 8.5f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(if (txn.type == "SALE") "BILLED TO" else "SUPPLIER", 44f, y + 18f, textPaint)
        canvas.drawText("PAYMENT & TERMS", 326f, y + 18f, textPaint)

        textPaint.color = navy
        textPaint.textSize = 12.5f
        canvas.drawText(txn.partyName.ifBlank { "Walk-in Counter" }.take(30), 44f, y + 38f, textPaint)
        textPaint.textSize = 11f
        canvas.drawText("Mode: ${txn.paymentMode}", 326f, y + 38f, textPaint)

        textPaint.color = mutedInk
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 9.5f
        val partySub = listOfNotNull(
            party?.phone?.takeIf(String::isNotBlank)?.let { "Ph: $it" },
            party?.address?.takeIf(String::isNotBlank)
        ).joinToString(" • ")
        canvas.drawText(partySub.ifBlank { "Direct Counter Billing" }.take(40), 44f, y + 55f, textPaint)
        val terms = if (txn.creditDays > 0) {
            "Credit ${txn.creditDays}d • Due ${formatDateOnly(txn.effectiveDueDateMs())}"
        } else {
            "Immediate Settlement"
        }
        canvas.drawText(terms, 326f, y + 55f, textPaint)

        // Modern Multi-Unit Items Table
        y += 88f
        fillPaint.color = navy
        canvas.drawRoundRect(32f, y, 563f, y + 28f, 6f, 6f, fillPaint)
        textPaint.color = Color.WHITE
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 9.5f
        canvas.drawText("#", 42f, y + 18f, textPaint)
        canvas.drawText("ITEM DESCRIPTION", 66f, y + 18f, textPaint)
        canvas.drawText("QTY / UNIT", 286f, y + 18f, textPaint)
        canvas.drawText("MRP", 374f, y + 18f, textPaint)
        canvas.drawText("RATE", 434f, y + 18f, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("AMOUNT", 553f, y + 18f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        y += 28f
        val lines = txn.parseLineItems()
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 10f

        if (lines.isEmpty()) {
            textPaint.color = navy
            canvas.drawText("1", 42f, y + 20f, textPaint)
            canvas.drawText(txn.itemsSummary.ifBlank { "Wholesale Items" }.take(44), 66f, y + 20f, textPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(formatInr(txn.totalAmount), 553f, y + 20f, textPaint)
            textPaint.textAlign = Paint.Align.LEFT
            y += 30f
        } else {
            lines.take(18).forEachIndexed { idx, line ->
                if (idx % 2 == 1) {
                    fillPaint.color = canvasMist
                    canvas.drawRect(32f, y, 563f, y + 25f, fillPaint)
                }
                textPaint.color = mutedInk
                textPaint.typeface = Typeface.DEFAULT
                canvas.drawText("${idx + 1}", 42f, y + 16f, textPaint)

                textPaint.color = navy
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                val title = if (line.itemCode > 0) "#${line.itemCode} ${line.productName}" else line.productName
                canvas.drawText(title.take(30), 66f, y + 16f, textPaint)

                textPaint.typeface = Typeface.DEFAULT
                textPaint.color = navy
                canvas.drawText(line.formattedQtyDisplay(), 286f, y + 16f, textPaint)
                textPaint.color = mutedInk
                canvas.drawText(if (line.mrp > 0.0) "₹${formatClean(line.mrp)}" else "-", 374f, y + 16f, textPaint)
                textPaint.color = navy
                canvas.drawText("₹${formatClean(line.rate)}", 434f, y + 16f, textPaint)

                textPaint.textAlign = Paint.Align.RIGHT
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("₹${formatClean(line.lineTotal)}", 553f, y + 16f, textPaint)
                textPaint.textAlign = Paint.Align.LEFT

                strokePaint.color = borderSlate
                strokePaint.strokeWidth = 0.6f
                canvas.drawLine(32f, y + 25f, 563f, y + 25f, strokePaint)
                y += 25f
            }
        }

        // Totals & Payment Summary Panel
        y += 18f
        val totalsTop = y.coerceAtMost(640f)

        // Left: UPI / Notes Card
        fillPaint.color = indigoTint
        canvas.drawRoundRect(32f, totalsTop, 304f, totalsTop + 88f, 10f, 10f, fillPaint)
        textPaint.color = indigo
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 9f
        canvas.drawText("PAYMENT INSTRUCTIONS", 44f, totalsTop + 20f, textPaint)
        textPaint.color = navy
        textPaint.textSize = 10.5f
        val upiText = profile?.upiId?.takeIf(String::isNotBlank)?.let { "UPI ID: $it" } ?: "Thank you for your business!"
        canvas.drawText(upiText.take(38), 44f, totalsTop + 40f, textPaint)
        textPaint.color = mutedInk
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 9f
        val noteText = txn.note.takeIf(String::isNotBlank)?.let { "Note: $it" }
            ?: "Handled by: ${txn.staffName.ifBlank { "Boss" }}"
        canvas.drawText(noteText.take(44), 44f, totalsTop + 58f, textPaint)
        canvas.drawText("Items count: ${lines.size.coerceAtLeast(1)}", 44f, totalsTop + 74f, textPaint)

        // Right: Totals Card
        val totalsBoxH = if (txn.couponAmount > 0.01 || txn.excessAdvanceAmount > 0.5) 114f else 88f
        fillPaint.color = canvasMist
        canvas.drawRoundRect(318f, totalsTop, 563f, totalsTop + totalsBoxH, 10f, 10f, fillPaint)
        strokePaint.color = borderSlate
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(318f, totalsTop, 563f, totalsTop + totalsBoxH, 10f, 10f, strokePaint)

        var ty = totalsTop + 22f
        if (txn.couponAmount > 0.01) {
            textPaint.color = mutedInk
            textPaint.typeface = Typeface.DEFAULT
            textPaint.textSize = 9.5f
            canvas.drawText("Sub-Total", 332f, ty, textPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatInr(txn.grossTotal()), 550f, ty, textPaint)
            textPaint.textAlign = Paint.Align.LEFT
            ty += 16f

            canvas.drawText("Cash Coupon", 332f, ty, textPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = emerald
            canvas.drawText("-${formatInr(txn.couponAmount)}", 550f, ty, textPaint)
            textPaint.textAlign = Paint.Align.LEFT
            ty += 18f
        }

        textPaint.color = mutedInk
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 10.5f
        canvas.drawText(if (txn.couponAmount > 0.01) "Net Total" else "Grand Total", 332f, ty, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = navy
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 12.5f
        canvas.drawText(formatInr(txn.totalAmount), 550f, ty, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        ty += 20f
        textPaint.color = mutedInk
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 10.5f
        canvas.drawText("Paid Amount", 332f, ty, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.textSize = 11f
        textPaint.color = emerald
        canvas.drawText(formatInr(txn.paidAmount), 550f, ty, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        ty += 22f
        val statusColor = when {
            txn.udharAmount > 0.5 -> crimson
            else -> emerald
        }
        textPaint.color = statusColor
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 10.5f
        canvas.drawText(
            when {
                txn.udharAmount > 0.5 -> "Balance Due"
                txn.excessAdvanceAmount > 0.5 -> "Extra Advance"
                else -> "Status"
            },
            332f,
            ty,
            textPaint
        )
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.textSize = 12f
        canvas.drawText(
            when {
                txn.udharAmount > 0.5 -> formatInr(txn.udharAmount)
                txn.excessAdvanceAmount > 0.5 -> "+${formatInr(txn.excessAdvanceAmount)} Adv"
                else -> "PAID IN FULL"
            },
            550f,
            ty,
            textPaint
        )
        textPaint.textAlign = Paint.Align.LEFT
        if (party != null && abs(party.balance) > 0.5) {
            val isSup = party.partyType == "SUPPLIER"
            textPaint.color = indigo
            textPaint.textSize = 9.5f
            canvas.drawText("Net A/C Balance: ${formatStatementBal(party.balance, isSup)}", 332f, ty + 16f, textPaint)
        }

        // Authorized Signatory Box
        val sigTop = 696f
        strokePaint.color = borderSlate
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(360f, sigTop, 563f, sigTop + 76f, 8f, 8f, strokePaint)
        val rawSig = profile?.signatureStrokes.orEmpty()
        if (rawSig.isNotBlank()) {
            drawSignatureStrokes(canvas, rawSig, 368f, sigTop + 6f, 188f, 56f, navy)
        }
        textPaint.color = mutedInk
        textPaint.textSize = 9f
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(
            "Authorized Signatory (${profile?.ownerName?.ifBlank { "Owner" } ?: "Owner"})",
            461f,
            sigTop + 90f,
            textPaint
        )
        textPaint.textAlign = Paint.Align.LEFT

        // Crisp Footer
        strokePaint.color = borderSlate
        canvas.drawLine(32f, 804f, 563f, 804f, strokePaint)
        textPaint.color = mutedInk
        textPaint.textSize = 8.5f
        canvas.drawText("Generated by IBMS Wholesale Ledger • Computer Generated Invoice", 32f, 820f, textPaint)
    }

    fun createAndShareStaffReportPdf(
        context: Context,
        staff: StaffMember,
        summary: StaffSalarySummary,
        expenses: List<StaffExpenseEntry>,
        profile: BusinessProfile?
    ): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val safeName = staff.name.ifBlank { "Staff" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val pdfFile = File(dir, "IBMS_Staff_${safeName}_${System.currentTimeMillis() / 1000L}.pdf")

            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            drawStaffReportPage(page.canvas, staff, summary, expenses, profile)
            doc.finishPage(page)

            FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
            doc.close()

            WhatsAppHelper.sharePdfDirectToWhatsApp(
                context = context,
                rawPhone = staff.phone,
                pdfFile = pdfFile,
                subject = "Staff Payroll Report - ${staff.name}",
                caption = "Salary Slip for ${staff.name} • Net Payable: ${formatInr(summary.netPayable)}"
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawStaffReportPage(
        canvas: Canvas,
        staff: StaffMember,
        summary: StaffSalarySummary,
        expenses: List<StaffExpenseEntry>,
        profile: BusinessProfile?
    ) {
        val navy = Color.parseColor("#0F172A")
        val indigo = Color.parseColor("#4338CA")
        val indigoTint = Color.parseColor("#EEF2FF")
        val emerald = Color.parseColor("#059669")
        val emeraldTint = Color.parseColor("#ECFDF5")
        val amber = Color.parseColor("#D97706")
        val amberTint = Color.parseColor("#FFFBEB")
        val crimson = Color.parseColor("#E11D48")
        val crimsonTint = Color.parseColor("#FFF1F2")
        val mutedInk = Color.parseColor("#475569")
        val borderSlate = Color.parseColor("#E2E8F0")
        val mist = Color.parseColor("#F8FAFC")

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Header Banner
        fillPaint.color = navy
        canvas.drawRect(0f, 0f, 595f, 94f, fillPaint)
        fillPaint.color = emerald
        canvas.drawRect(0f, 90f, 595f, 94f, fillPaint)

        textPaint.color = Color.parseColor("#A5B4FC")
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 9.5f
        canvas.drawText("STAFF PAYROLL & ATTENDANCE STATEMENT", 32f, 32f, textPaint)

        textPaint.color = Color.WHITE
        textPaint.textSize = 20f
        canvas.drawText(staff.name.ifBlank { "Staff Member" }, 32f, 58f, textPaint)

        textPaint.color = Color.parseColor("#CBD5E1")
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 10f
        val shopName = profile?.businessName?.ifBlank { "IBMS Wholesale" } ?: "IBMS Wholesale"
        canvas.drawText("$shopName  •  Role: ${staff.role}  •  Ph: ${staff.phone.ifBlank { "-" }}", 32f, 78f, textPaint)

        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = Color.WHITE
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 11f
        canvas.drawText("Monthly: ${formatInr(staff.monthlySalary)}", 563f, 52f, textPaint)
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 9.5f
        textPaint.color = Color.parseColor("#CBD5E1")
        canvas.drawText("Cycle from: ${formatDateOnly(summary.cycleStartDateMs)}", 563f, 70f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        // Attendance KPI Strip (4 boxes)
        var y = 114f
        val boxW = 126f
        val gap = 9f
        val cards = listOf(
            Triple("PRESENT DAYS", "${summary.presentDays} d", emerald to emeraldTint),
            Triple("HALF DAYS", "${summary.halfDays} d", amber to amberTint),
            Triple("ABSENT DAYS", "${summary.absentDays} d", crimson to crimsonTint),
            Triple("PAYABLE DAYS", "${formatClean(summary.payableDaysExact)} d", indigo to indigoTint)
        )
        cards.forEachIndexed { i, (label, valText, colors) ->
            val left = 32f + i * (boxW + gap)
            fillPaint.color = colors.second
            canvas.drawRoundRect(left, y, left + boxW, y + 60f, 10f, 10f, fillPaint)
            textPaint.color = colors.first
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textPaint.textSize = 8.5f
            canvas.drawText(label, left + 12f, y + 20f, textPaint)
            textPaint.textSize = 17f
            canvas.drawText(valText, left + 12f, y + 46f, textPaint)
        }

        // Visual Earnings vs Deductions Bar
        y += 80f
        fillPaint.color = mist
        canvas.drawRoundRect(32f, y, 563f, y + 96f, 10f, 10f, fillPaint)
        strokePaint.color = borderSlate
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(32f, y, 563f, y + 96f, 10f, 10f, strokePaint)

        textPaint.color = indigo
        textPaint.textSize = 9f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("SALARY & DEDUCTION SUMMARY (@ ${formatInr(summary.dailyRate)} / DAY)", 46f, y + 20f, textPaint)

        val maxBarVal = maxOf(summary.grossEarned, summary.totalDeductions, 1.0)
        val barMaxW = 360f

        // Bar 1: Gross Earned
        val earnedW = ((summary.grossEarned / maxBarVal).toFloat() * barMaxW).coerceIn(8f, barMaxW)
        fillPaint.color = indigo
        canvas.drawRoundRect(46f, y + 32f, 46f + earnedW, y + 48f, 6f, 6f, fillPaint)
        textPaint.color = navy
        textPaint.textSize = 10f
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Earned: ${formatInr(summary.grossEarned)}", 548f, y + 44f, textPaint)

        // Bar 2: Deductions
        val dedW = ((summary.totalDeductions / maxBarVal).toFloat() * barMaxW).coerceIn(8f, barMaxW)
        fillPaint.color = crimson
        canvas.drawRoundRect(46f, y + 58f, 46f + dedW, y + 74f, 6f, 6f, fillPaint)
        textPaint.color = crimson
        canvas.drawText("Deducted: -${formatInr(summary.totalDeductions)}", 548f, y + 70f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        // Net Payable Hero Banner
        y += 112f
        fillPaint.color = if (summary.netPayable >= 0.0) emeraldTint else crimsonTint
        canvas.drawRoundRect(32f, y, 563f, y + 52f, 10f, 10f, fillPaint)
        textPaint.color = if (summary.netPayable >= 0.0) emerald else crimson
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 12f
        canvas.drawText("NET PAYABLE BALANCE", 46f, y + 31f, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.textSize = 18f
        canvas.drawText(formatInr(summary.netPayable), 548f, y + 33f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        // Itemized Deductions & Goods Table
        y += 72f
        textPaint.color = navy
        textPaint.textSize = 11f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ACTIVE DEDUCTIONS, SHOP GOODS & ADVANCES (${expenses.size})", 32f, y, textPaint)
        y += 12f

        fillPaint.color = navy
        canvas.drawRoundRect(32f, y, 563f, y + 24f, 6f, 6f, fillPaint)
        textPaint.color = Color.WHITE
        textPaint.textSize = 9f
        canvas.drawText("DATE", 42f, y + 16f, textPaint)
        canvas.drawText("TYPE", 122f, y + 16f, textPaint)
        canvas.drawText("DESCRIPTION / GOODS", 216f, y + 16f, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("AMOUNT", 550f, y + 16f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT
        y += 24f

        if (expenses.isEmpty()) {
            textPaint.color = mutedInk
            textPaint.typeface = Typeface.DEFAULT
            textPaint.textSize = 10f
            canvas.drawText("No active deductions recorded in this cycle.", 42f, y + 20f, textPaint)
        } else {
            expenses.take(14).forEachIndexed { idx, entry ->
                if (idx % 2 == 1) {
                    fillPaint.color = mist
                    canvas.drawRect(32f, y, 563f, y + 22f, fillPaint)
                }
                textPaint.color = mutedInk
                textPaint.typeface = Typeface.DEFAULT
                textPaint.textSize = 9.5f
                val dMs = if (entry.entryDateMs > 0L) entry.entryDateMs else (entry.createdAt?.seconds ?: 0L) * 1000L
                canvas.drawText(formatDateOnly(dMs), 42f, y + 15f, textPaint)

                textPaint.color = indigo
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(entry.entryType, 122f, y + 15f, textPaint)

                textPaint.color = navy
                textPaint.typeface = Typeface.DEFAULT
                canvas.drawText(entry.note.ifBlank { entry.entryType }.take(38), 216f, y + 15f, textPaint)

                textPaint.textAlign = Paint.Align.RIGHT
                textPaint.color = crimson
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("-${formatInr(entry.amount)}", 550f, y + 15f, textPaint)
                textPaint.textAlign = Paint.Align.LEFT
                y += 22f
            }
        }

        // Footer
        strokePaint.color = borderSlate
        canvas.drawLine(32f, 804f, 563f, 804f, strokePaint)
        textPaint.color = mutedInk
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 8.5f
        canvas.drawText("Generated by IBMS Staff Payroll & Attendance Engine • ${formatDateOnly(System.currentTimeMillis())}", 32f, 820f, textPaint)
    }

    fun shareStaffReportText(
        context: Context,
        staff: StaffMember,
        summary: StaffSalarySummary,
        profile: BusinessProfile?
    ) {
        val shop = profile?.businessName?.ifBlank { "IBMS Wholesale" } ?: "IBMS Wholesale"
        val deductionsBreakdown = buildString {
            if (summary.totalGoods > 0.0) append("\n• Shop Goods: -${formatInr(summary.totalGoods)}")
            if (summary.totalAdvance > 0.0) append("\n• Cash Advance: -${formatInr(summary.totalAdvance)}")
            if (summary.totalRecharge > 0.0) append("\n• Mobile Recharge: -${formatInr(summary.totalRecharge)}")
            if (summary.totalOtherExpense > 0.0) append("\n• Other Expense: -${formatInr(summary.totalOtherExpense)}")
        }
        val msg = """
            *$shop — Staff Payroll Report*
            Staff: *${staff.name}* (${staff.role})
            Cycle Start: ${formatDateOnly(summary.cycleStartDateMs)}
            Monthly Salary: ${formatInr(staff.monthlySalary)} (${formatInr(summary.dailyRate)}/day)
            ------------------------
            Attendance (Auto-Present):
            • Present: ${summary.presentDays} d
            • Half-Day: ${summary.halfDays} d
            • Absent: ${summary.absentDays} d
            • Paid Leave: ${summary.paidLeaveDays} d
            • *Payable Days: ${formatClean(summary.payableDaysExact)} d*
            ------------------------
            Gross Earned: ${formatInr(summary.grossEarned)}
            Total Deductions: -${formatInr(summary.totalDeductions)}$deductionsBreakdown
            ------------------------
            *NET PAYABLE: ${formatInr(summary.netPayable)}*
        """.trimIndent()
        WhatsAppHelper.openWhatsAppChat(context, staff.phone, msg, "Share Staff Report")
    }

    private fun drawSignatureStrokes(
        canvas: Canvas,
        raw: String,
        left: Float,
        top: Float,
        boxW: Float,
        boxH: Float,
        inkColor: Int
    ) {
        val strokes = raw.split("|").mapNotNull { s ->
            val pts = s.split(";").mapNotNull { pair ->
                val p = pair.split(",")
                val x = p.getOrNull(0)?.toFloatOrNull()
                val y = p.getOrNull(1)?.toFloatOrNull()
                if (x != null && y != null) x to y else null
            }
            if (pts.size >= 2) pts else null
        }
        if (strokes.isEmpty()) return

        val allX = strokes.flatten().map { it.first }
        val allY = strokes.flatten().map { it.second }
        val minX = allX.minOrNull() ?: 0f
        val maxX = (allX.maxOrNull() ?: 100f).coerceAtLeast(minX + 10f)
        val minY = allY.minOrNull() ?: 0f
        val maxY = (allY.maxOrNull() ?: 60f).coerceAtLeast(minY + 10f)
        val scale = minOf(boxW / (maxX - minX), boxH / (maxY - minY))

        val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            style = Paint.Style.STROKE
            strokeWidth = 2f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        strokes.forEach { pts ->
            val path = Path()
            val first = pts.first()
            path.moveTo(left + (first.first - minX) * scale, top + (first.second - minY) * scale)
            pts.drop(1).forEach { pt ->
                path.lineTo(left + (pt.first - minX) * scale, top + (pt.second - minY) * scale)
            }
            canvas.drawPath(path, sigPaint)
        }
    }

    fun shareFormattedTextBill(
        context: Context,
        txn: BusinessTransaction,
        profile: BusinessProfile?,
        language: AppLanguage,
        directWhatsAppPhone: String? = null,
        party: KhataParty? = null
    ) {
        val shop = profile?.businessName?.ifBlank { "IBMS Store" } ?: "IBMS Store"
        val lines = txn.parseLineItems()
        val itemsText = if (lines.isNotEmpty()) {
            lines.joinToString("\n") {
                "• ${it.productName} (${it.quantity} ${it.unitName} × ₹${formatClean(it.rate)}) = ${formatInr(it.lineTotal)}"
            }
        } else {
            "• ${txn.itemsSummary}"
        }
        val upiLine = if (!profile?.upiId.isNullOrBlank()) "\nUPI: ${profile!!.upiId}" else ""
        val couponLine = if (txn.couponAmount > 0.01) "\nCash Coupon: -${formatInr(txn.couponAmount)}" else ""
        val advLine = if (txn.excessAdvanceAmount > 0.5) "\nExtra Advance Credited: +${formatInr(txn.excessAdvanceAmount)}" else ""
        val isSup = (party?.partyType ?: if (txn.type == "PURCHASE") "SUPPLIER" else "CUSTOMER") == "SUPPLIER"
        val partyNetLine = if (party != null) "\nNet A/C Balance: ${formatStatementBal(party.balance, isSup)}" else ""
        val message = when (language) {
            AppLanguage.HI -> """
                *$shop*
                बिल नं: ${txn.billNumber.ifBlank { "-" }} | दिनांक: ${formatDateOnly(txn.effectiveBillDateMs())}
                पार्टी: ${txn.partyName}
                ------------------------
                $itemsText
                ------------------------$couponLine
                कुल बिल: ${formatInr(txn.totalAmount)}
                जमा किया: ${formatInr(txn.paidAmount)}
                बाकी (उधार): ${formatInr(txn.udharAmount)}$advLine$partyNetLine
                भुगतान: ${txn.paymentMode} (${txn.paymentStatus})$upiLine
            """.trimIndent()
            AppLanguage.HINGLISH -> """
                *$shop*
                Bill No: ${txn.billNumber.ifBlank { "-" }} | Date: ${formatDateOnly(txn.effectiveBillDateMs())}
                Party: ${txn.partyName}
                ------------------------
                $itemsText
                ------------------------$couponLine
                Iss Din Ka Bill: ${formatInr(txn.totalAmount)}
                Jama Kiya: ${formatInr(txn.paidAmount)}
                Baaki Udhar: ${formatInr(txn.udharAmount)}$advLine$partyNetLine
                Mode: ${txn.paymentMode} (${txn.paymentStatus})$upiLine
            """.trimIndent()
            AppLanguage.EN -> """
                *$shop*
                Bill No: ${txn.billNumber.ifBlank { "-" }} | Date: ${formatDateOnly(txn.effectiveBillDateMs())}
                Party: ${txn.partyName}
                ------------------------
                $itemsText
                ------------------------$couponLine
                Bill Amount: ${formatInr(txn.totalAmount)}
                Paid: ${formatInr(txn.paidAmount)}
                Bill Balance Due: ${formatInr(txn.udharAmount)}$advLine$partyNetLine
                Mode: ${txn.paymentMode} (${txn.paymentStatus})$upiLine
            """.trimIndent()
        }
        WhatsAppHelper.openWhatsAppChat(context, directWhatsAppPhone ?: party?.phone, message, "Share Bill")
    }

    fun shareUdharReminder(
        context: Context,
        party: KhataParty,
        pendingBills: List<BusinessTransaction>,
        profile: BusinessProfile?,
        language: AppLanguage
    ) {
        val shop = profile?.businessName?.ifBlank { "IBMS Store" } ?: "IBMS Store"
        val isPayable = party.balance < 0
        val amtText = formatInr(abs(party.balance))
        val billLines = if (pendingBills.isNotEmpty()) {
            "\nPending Bills:\n" + pendingBills.take(8).joinToString("\n") {
                "- ${it.billNumber.ifBlank { "Bill" }} (${formatDateOnly(it.effectiveBillDateMs())}): ${formatInr(it.udharAmount)} due"
            }
        } else ""
        val upiLine = if (!profile?.upiId.isNullOrBlank()) "\nUPI ID: ${profile!!.upiId}" else ""
        val phoneLine = if (!profile?.mobileNumber.isNullOrBlank()) "\nContact: ${profile!!.mobileNumber}" else ""

        val message = when (language) {
            AppLanguage.HI -> """
                नमस्ते ${party.name},
                *$shop* की ओर से खाता विवरण:
                ${if (isPayable) "हमारा बकाया (देना):" else "आपका कुल बकाया (लेना):"} *$amtText*$billLines$upiLine$phoneLine
                धन्यवाद!
            """.trimIndent()
            AppLanguage.HINGLISH -> """
                Namaste ${party.name},
                *$shop* ki taraf se Khata Summary:
                ${if (isPayable) "Dena Baaki:" else "Aapka Udhar Baaki:"} *$amtText*$billLines$upiLine$phoneLine
                Kripya samay par payment karein. Dhanyawad!
            """.trimIndent()
            AppLanguage.EN -> """
                Hello ${party.name},
                Account Statement from *$shop*:
                ${if (isPayable) "Payable Balance:" else "Total Receivable Due:"} *$amtText*$billLines$upiLine$phoneLine
                Thank you!
            """.trimIndent()
        }
        WhatsAppHelper.openWhatsAppChat(context, party.phone, message, "Share Khata Reminder")
    }

    fun createAndShareBusinessReportPdf(
        context: Context,
        periodTitle: String,
        profile: BusinessProfile?,
        totalSales: Double,
        totalPurchase: Double,
        netProfit: Double,
        cashInHand: Double,
        totalReceivable: Double,
        totalPayable: Double,
        stockValuation: Double,
        lowStockNames: List<String>,
        billCount: Int
    ): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val pdfFile = File(dir, "IBMS_Report_${System.currentTimeMillis() / 1000L}.pdf")

            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val midnightNavy = Color.parseColor("#0F172A")
            val indigo = Color.parseColor("#4338CA")
            val emerald = Color.parseColor("#059669")
            val iceIndigo = Color.parseColor("#A5B4FC")
            val darkInk = Color.parseColor("#0F172A")
            val mutedInk = Color.parseColor("#475569")
            val tintBg = Color.parseColor("#F1F5F9")

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

            fillPaint.color = midnightNavy
            canvas.drawRect(0f, 0f, 595f, 92f, fillPaint)
            fillPaint.color = indigo
            canvas.drawRect(0f, 88f, 400f, 92f, fillPaint)
            fillPaint.color = emerald
            canvas.drawRect(400f, 88f, 595f, 92f, fillPaint)

            textPaint.color = iceIndigo
            textPaint.textSize = 10f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("IBMS EXECUTIVE REPORT • $periodTitle", 32f, 34f, textPaint)

            textPaint.color = Color.WHITE
            textPaint.textSize = 20f
            val shopName = profile?.businessName?.ifBlank { "IBMS Wholesale Business" } ?: "IBMS Wholesale Business"
            canvas.drawText(shopName, 32f, 62f, textPaint)

            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.textSize = 10.5f
            textPaint.color = iceIndigo
            canvas.drawText("Bills: $billCount • Date: ${formatDateOnly(System.currentTimeMillis())}", 563f, 62f, textPaint)
            textPaint.textAlign = Paint.Align.LEFT

            var y = 122f
            val rows = listOf(
                "Gross Sales Revenue" to formatInr(totalSales),
                "Total Purchase Outflow" to formatInr(totalPurchase),
                "Net Profit (Sales - COGS)" to formatInr(netProfit),
                "Live Cashbook Balance" to formatInr(cashInHand),
                "Customer Udhar Receivable" to formatInr(totalReceivable),
                "Supplier Payable Due" to formatInr(totalPayable),
                "Inventory Stock Valuation" to formatInr(stockValuation)
            )
            rows.forEachIndexed { idx, (label, value) ->
                if (idx % 2 == 0) {
                    fillPaint.color = tintBg
                    canvas.drawRoundRect(32f, y, 563f, y + 34f, 6f, 6f, fillPaint)
                }
                textPaint.color = mutedInk
                textPaint.typeface = Typeface.DEFAULT
                textPaint.textSize = 12f
                canvas.drawText(label, 46f, y + 22f, textPaint)

                textPaint.textAlign = Paint.Align.RIGHT
                textPaint.color = if (idx == 2) emerald else darkInk
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(value, 549f, y + 22f, textPaint)
                textPaint.textAlign = Paint.Align.LEFT
                y += 40f
            }

            y += 18f
            textPaint.color = darkInk
            textPaint.textSize = 13f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Low-Stock Restock Priority (${lowStockNames.size})", 32f, y, textPaint)
            y += 18f
            textPaint.color = mutedInk
            textPaint.typeface = Typeface.DEFAULT
            textPaint.textSize = 10.5f
            if (lowStockNames.isEmpty()) {
                canvas.drawText("All inventory items are above alert thresholds.", 32f, y, textPaint)
            } else {
                lowStockNames.take(15).forEach { name ->
                    canvas.drawText("• $name", 38f, y, textPaint)
                    y += 16f
                }
            }

            textPaint.color = mutedInk
            textPaint.textSize = 8.5f
            canvas.drawText("Generated by IBMS Analytics & Reporting Engine", 32f, 814f, textPaint)

            doc.finishPage(page)
            FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
            doc.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$shopName - $periodTitle Report")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Share Business Report PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareFormattedBusinessReport(
        context: Context,
        periodTitle: String,
        profile: BusinessProfile?,
        totalSales: Double,
        totalPurchase: Double,
        netProfit: Double,
        cashInHand: Double,
        totalReceivable: Double,
        totalPayable: Double,
        stockValuation: Double
    ) {
        val shop = profile?.businessName?.ifBlank { "IBMS Wholesale" } ?: "IBMS Wholesale"
        val msg = """
            *$shop — $periodTitle Report*
            Sales: ${formatInr(totalSales)}
            Purchase: ${formatInr(totalPurchase)}
            Net Profit: ${formatInr(netProfit)}
            Cashbook Balance: ${formatInr(cashInHand)}
            Receivable (Udhar): ${formatInr(totalReceivable)}
            Payable (Supplier): ${formatInr(totalPayable)}
            Stock Valuation: ${formatInr(stockValuation)}
        """.trimIndent()
        launchTextShare(context, msg, "Share Business Report")
    }

    data class PartyStatementRow(
        val id: String,
        val timestampMs: Long,
        val title: String,
        val subtitle: String,
        val delta: Double,
        val runningBalance: Double,
        val txnId: String? = null
    )

    fun sharePartyStatementText(
        context: Context,
        party: KhataParty,
        rows: List<PartyStatementRow>,
        periodLabel: String,
        openingBalance: Double,
        closingBalance: Double,
        profile: BusinessProfile?
    ) {
        val shop = profile?.businessName?.ifBlank { "IBMS Wholesale" } ?: "IBMS Wholesale"
        val isSupplier = party.partyType == "SUPPLIER"
        val roleLbl = if (isSupplier) "Supplier Statement" else "Customer Passbook"
        val linesText = if (rows.isEmpty()) {
            "No entries in $periodLabel."
        } else {
            rows.takeLast(35).joinToString("\n") { r ->
                val sign = if (r.delta >= 0) "+" else "-"
                "• ${formatDateOnly(r.timestampMs)} | ${r.title}: $sign${formatInr(abs(r.delta))} → Bal: ${formatStatementBal(r.runningBalance, isSupplier)}"
            }
        }
        val msg = buildString {
            appendLine("*$shop — $roleLbl*")
            appendLine("Party: *${party.name}*")
            appendLine("Period: $periodLabel")
            appendLine("Opening Bal: ${formatStatementBal(openingBalance, isSupplier)}")
            appendLine("------------------------")
            appendLine(linesText)
            appendLine("------------------------")
            appendLine("*Closing Balance: ${formatStatementBal(closingBalance, isSupplier)}*")
            if (!profile?.upiId.isNullOrBlank()) appendLine("UPI ID: ${profile!!.upiId}")
        }.trim()
        WhatsAppHelper.openWhatsAppChat(context, party.phone, msg, "Share Account Statement")
    }

    fun createAndSharePartyStatementPdf(
        context: Context,
        party: KhataParty,
        rows: List<PartyStatementRow>,
        periodLabel: String,
        openingBalance: Double,
        closingBalance: Double,
        profile: BusinessProfile?
    ): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val safeName = party.name.ifBlank { "Party" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val pdfFile = File(dir, "IBMS_Passbook_${safeName}_${System.currentTimeMillis() / 1000L}.pdf")

            val doc = PdfDocument()
            val pageSizeRows = 22
            val chunks = if (rows.isEmpty()) listOf(emptyList()) else rows.chunked(pageSizeRows)
            chunks.forEachIndexed { pageIdx, pageRows ->
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageIdx + 1).create()
                val page = doc.startPage(pageInfo)
                drawPartyStatementPage(
                    canvas = page.canvas,
                    party = party,
                    rows = pageRows,
                    periodLabel = periodLabel,
                    openingBalance = openingBalance,
                    closingBalance = closingBalance,
                    profile = profile,
                    pageIndex = pageIdx + 1,
                    totalPages = chunks.size
                )
                doc.finishPage(page)
            }

            FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
            doc.close()

            val shop = profile?.businessName?.ifBlank { "IBMS" } ?: "IBMS"
            val isSupplier = party.partyType == "SUPPLIER"
            WhatsAppHelper.sharePdfDirectToWhatsApp(
                context = context,
                rawPhone = party.phone,
                pdfFile = pdfFile,
                subject = "$shop Statement - ${party.name} ($periodLabel)",
                caption = "$shop Statement ($periodLabel) • Closing: ${formatStatementBal(closingBalance, isSupplier)}"
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawPartyStatementPage(
        canvas: Canvas,
        party: KhataParty,
        rows: List<PartyStatementRow>,
        periodLabel: String,
        openingBalance: Double,
        closingBalance: Double,
        profile: BusinessProfile?,
        pageIndex: Int,
        totalPages: Int
    ) {
        val navy = Color.parseColor("#0F172A")
        val indigo = Color.parseColor("#4338CA")
        val emerald = Color.parseColor("#059669")
        val crimson = Color.parseColor("#E11D48")
        val mutedInk = Color.parseColor("#475569")
        val borderSlate = Color.parseColor("#E2E8F0")
        val mist = Color.parseColor("#F8FAFC")

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        val isSupplier = party.partyType == "SUPPLIER"
        val shopName = profile?.businessName?.ifBlank { "IBMS Wholesale" } ?: "IBMS Wholesale"

        fillPaint.color = navy
        canvas.drawRect(0f, 0f, 595f, 88f, fillPaint)
        fillPaint.color = indigo
        canvas.drawRect(0f, 84f, 595f, 88f, fillPaint)

        textPaint.color = Color.parseColor("#A5B4FC")
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 9.5f
        canvas.drawText(
            (if (isSupplier) "SUPPLIER KHATA PASSBOOK" else "CUSTOMER KHATA PASSBOOK") + " • $periodLabel",
            32f,
            30f,
            textPaint
        )
        textPaint.color = Color.WHITE
        textPaint.textSize = 18f
        canvas.drawText(party.name.take(36), 32f, 54f, textPaint)
        textPaint.color = Color.parseColor("#CBD5E1")
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 9.5f
        canvas.drawText("$shopName • Ph: ${party.phone.ifBlank { "-" }}", 32f, 72f, textPaint)

        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = Color.WHITE
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 10.5f
        canvas.drawText("Closing: ${formatStatementBal(closingBalance, isSupplier)}", 563f, 52f, textPaint)
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 9f
        textPaint.color = Color.parseColor("#CBD5E1")
        canvas.drawText("Opening: ${formatStatementBal(openingBalance, isSupplier)}", 563f, 68f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        var y = 108f
        fillPaint.color = navy
        canvas.drawRoundRect(32f, y, 563f, y + 24f, 6f, 6f, fillPaint)
        textPaint.color = Color.WHITE
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 9f
        canvas.drawText("DATE", 42f, y + 16f, textPaint)
        canvas.drawText("PARTICULARS", 118f, y + 16f, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("ENTRY", 450f, y + 16f, textPaint)
        canvas.drawText("RUNNING BAL", 553f, y + 16f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT
        y += 26f

        if (rows.isEmpty()) {
            textPaint.color = mutedInk
            textPaint.typeface = Typeface.DEFAULT
            textPaint.textSize = 10f
            canvas.drawText("No ledger entries in this period.", 42f, y + 22f, textPaint)
        } else {
            rows.forEachIndexed { idx, row ->
                if (idx % 2 == 1) {
                    fillPaint.color = mist
                    canvas.drawRect(32f, y, 563f, y + 26f, fillPaint)
                }
                textPaint.color = mutedInk
                textPaint.typeface = Typeface.DEFAULT
                textPaint.textSize = 9f
                canvas.drawText(formatDateOnly(row.timestampMs), 42f, y + 16f, textPaint)

                textPaint.color = navy
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(row.title.take(36), 118f, y + 16f, textPaint)

                textPaint.textAlign = Paint.Align.RIGHT
                val isIncreaseDue = if (isSupplier) row.delta < 0 else row.delta > 0
                textPaint.color = if (isIncreaseDue) crimson else emerald
                val prefix = if (row.delta >= 0) "+" else "-"
                canvas.drawText("$prefix${formatInr(abs(row.delta))}", 450f, y + 16f, textPaint)

                textPaint.color = navy
                canvas.drawText(formatStatementBal(row.runningBalance, isSupplier), 553f, y + 16f, textPaint)
                textPaint.textAlign = Paint.Align.LEFT

                strokePaint.color = borderSlate
                strokePaint.strokeWidth = 0.5f
                canvas.drawLine(32f, y + 26f, 563f, y + 26f, strokePaint)
                y += 26f
            }
        }

        strokePaint.color = borderSlate
        canvas.drawLine(32f, 804f, 563f, 804f, strokePaint)
        textPaint.color = mutedInk
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 8.5f
        canvas.drawText("IBMS Passbook Statement • Page $pageIndex/$totalPages", 32f, 820f, textPaint)
    }

    fun buildCouponReceiptPdfFile(
        context: Context,
        batch: CouponBatch,
        shopName: String
    ): File {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeTitle = batch.title.ifBlank { "Coupon" }.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)
        val pdfFile = File(dir, "IBMS_Coupon_${safeTitle}_${System.currentTimeMillis() / 1000L}.pdf")

        val lines = batch.parseLines()
        val widthPt = 226
        val heightPt = (200 + lines.size.coerceAtLeast(1) * 18 + (if (batch.notes.isNotBlank()) 24 else 0)).coerceIn(260, 1400)

        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(widthPt, heightPt, 1).create())
        val canvas = page.canvas
        val w = widthPt.toFloat()
        val pad = 10f
        val ink = Color.parseColor("#111111")
        val muted = Color.parseColor("#444444")

        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, w, heightPt.toFloat(), bgPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            strokeWidth = 0.8f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }
        var y = 18f

        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 11f
        canvas.drawText(shopName.ifBlank { "IBMS STORE" }.take(28), w / 2f, y, textPaint)
        y += 12f
        textPaint.textSize = 8.5f
        canvas.drawText("CASH COUPON RECEIPT", w / 2f, y, textPaint)
        y += 6f
        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 12f

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = 8.5f
        canvas.drawText(batch.title.ifBlank { "Coupon Batch" }.take(26), pad, y, textPaint)
        val ts = batch.countedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 7.5f
        canvas.drawText(formatDateOnly(ts), w - pad, y, textPaint)
        y += 6f

        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 11f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 7.5f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Sr", pad, y, textPaint)
        canvas.drawText("Coupon", pad + 18f, y, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Qty", w - pad - 54f, y, textPaint)
        canvas.drawText("Amount", w - pad, y, textPaint)
        y += 5f
        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 12f

        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCCCCC")
            strokeWidth = 0.45f
        }
        lines.forEachIndexed { idx, line ->
            textPaint.color = ink
            textPaint.textAlign = Paint.Align.LEFT
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textPaint.textSize = 8f
            canvas.drawText("${idx + 1}", pad, y, textPaint)
            canvas.drawText("₹${formatClean(line.faceValueInr)}", pad + 18f, y, textPaint)

            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("× ${line.count}", w - pad - 54f, y, textPaint)
            canvas.drawText("₹${formatClean(line.lineTotal())}", w - pad, y, textPaint)
            y += 5f
            canvas.drawLine(pad, y, w - pad, y, rulePaint)
            y += 12f
        }

        canvas.drawLine(pad, y, w - pad, y, linePaint)
        canvas.drawLine(pad, y + 2f, w - pad, y + 2f, linePaint)
        y += 14f

        textPaint.color = muted
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 8f
        canvas.drawText("Total Pieces: ${batch.effectiveTotalPieces()}", pad, y, textPaint)
        y += 14f

        textPaint.color = ink
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 10.5f
        canvas.drawText("Grand Total :", pad, y, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textPaint.textSize = 11.5f
        canvas.drawText(formatInr(batch.effectiveTotalValue()), w - pad, y, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        if (batch.notes.isNotBlank()) {
            y += 13f
            textPaint.color = muted
            textPaint.typeface = Typeface.DEFAULT
            textPaint.textSize = 7.5f
            canvas.drawText("Note: ${batch.notes.take(36)}", pad, y, textPaint)
        }

        doc.finishPage(page)
        FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
        doc.close()
        return pdfFile
    }

    fun printCouponReceiptPdf(
        context: Context,
        batch: CouponBatch,
        shopName: String
    ): Result<Unit> = runCatching {
        val pdfFile = buildCouponReceiptPdfFile(context, batch, shopName)
        printPdfFile(context, pdfFile, "${shopName.ifBlank { "IBMS" }}_Coupon_${batch.title.take(16)}")
    }

    fun createAndShareCouponReceiptPdf(
        context: Context,
        batch: CouponBatch,
        shopName: String
    ): Result<Unit> = runCatching {
        val pdfFile = buildCouponReceiptPdfFile(context, batch, shopName)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${shopName.ifBlank { "IBMS" }} - Coupon Receipt (${batch.title})")
            putExtra(Intent.EXTRA_TEXT, "Coupon Receipt: ${batch.title} • Total ${formatInr(batch.effectiveTotalValue())}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(sendIntent, "Share Coupon Receipt PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    fun shareStockExchangeText(
        context: Context,
        entry: StockExchangeEntry,
        profile: BusinessProfile?
    ) {
        val shop = profile?.businessName?.ifBlank { "IBMS Store" } ?: "IBMS Store"
        val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER
        val directionLabel = if (isTakenIn) "BORROWED STOCK (INWARD)" else "LENT STOCK (OUTWARD)"
        val lines = entry.parseItems()
        val msg = buildString {
            appendLine("*$shop — STOCK EXCHANGE CHALLAN (NIL BILL)*")
            appendLine("Partner Shop: *${entry.counterpartyShopName}*")
            appendLine("Direction: $directionLabel")
            appendLine("Date: ${formatDateOnly(entry.exchangeDateMs)}")
            appendLine("------------------------")
            lines.forEachIndexed { idx, line ->
                appendLine("${idx + 1}. ${line.productName} | ${line.quantity} ${line.unitName} (${line.totalPieces} base)")
            }
            appendLine("------------------------")
            appendLine("*Invoice Value: ₹0.00 (NIL BILL - STOCK EXCHANGE)*")
            appendLine("Ref Stock Value: ${formatInr(entry.totalValueInr)}")
            appendLine("Status: ${entry.status} • Pending: ${entry.remainingPieces()} base")
            if (entry.notes.isNotBlank()) appendLine("Note: ${entry.notes}")
        }.trim()
        WhatsAppHelper.openWhatsAppChat(context, entry.counterpartyPhone, msg, "Share Exchange Challan")
    }

    fun buildStockExchangeNilBillPdfFile(
        context: Context,
        entry: StockExchangeEntry,
        profile: BusinessProfile?
    ): File {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeShop = entry.counterpartyShopName.ifBlank { "Exchange" }.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(20)
        val pdfFile = File(dir, "IBMS_NilBill_${safeShop}_${System.currentTimeMillis() / 1000L}.pdf")

        val lines = entry.parseItems()
        val widthPt = 226
        val heightPt = (225 + lines.size.coerceAtLeast(1) * 18).coerceIn(280, 1400)

        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(widthPt, heightPt, 1).create())
        val canvas = page.canvas
        val w = widthPt.toFloat()
        val pad = 10f
        val ink = Color.parseColor("#111111")
        val muted = Color.parseColor("#444444")

        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, w, heightPt.toFloat(), bgPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            strokeWidth = 0.8f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }
        var y = 18f

        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 11f
        canvas.drawText((profile?.businessName?.ifBlank { "IBMS STORE" } ?: "IBMS STORE").take(28), w / 2f, y, textPaint)
        y += 12f
        textPaint.textSize = 8.5f
        canvas.drawText("NIL BILL • DELIVERY CHALLAN", w / 2f, y, textPaint)
        y += 6f
        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 12f

        val isTakenIn = entry.direction == StockExchangeDirection.TAKEN_FROM_OTHER
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = 8.2f
        canvas.drawText(if (isTakenIn) "BORROWED FROM:" else "LENT TO:", pad, y, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 7.5f
        canvas.drawText("Dt: ${formatDateOnly(entry.exchangeDateMs)}", w - pad, y, textPaint)
        y += 11f

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 8.5f
        canvas.drawText(entry.counterpartyShopName.take(28), pad, y, textPaint)
        y += 6f

        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 11f
        textPaint.textSize = 7.5f
        canvas.drawText("No", pad, y, textPaint)
        canvas.drawText("Item", pad + 18f, y, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Qty", w - pad - 44f, y, textPaint)
        canvas.drawText("Amt", w - pad, y, textPaint)
        y += 5f
        canvas.drawLine(pad, y, w - pad, y, linePaint)
        y += 12f

        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCCCCC")
            strokeWidth = 0.45f
        }
        lines.forEachIndexed { idx, line ->
            textPaint.color = ink
            textPaint.textAlign = Paint.Align.LEFT
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textPaint.textSize = 7.8f
            canvas.drawText("${idx + 1}", pad, y, textPaint)
            canvas.drawText(line.productName.take(18), pad + 16f, y, textPaint)

            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textPaint.textSize = 7.4f
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("${line.quantity} ${line.unitName}".take(9), w - pad - 44f, y, textPaint)
            canvas.drawText("0.00", w - pad, y, textPaint)
            y += 5f
            canvas.drawLine(pad, y, w - pad, y, rulePaint)
            y += 12f
        }

        canvas.drawLine(pad, y, w - pad, y, linePaint)
        canvas.drawLine(pad, y + 2f, w - pad, y + 2f, linePaint)
        y += 14f

        textPaint.color = ink
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 9.5f
        canvas.drawText("Invoice Value (NIL):", pad, y, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        canvas.drawText("₹0.00", w - pad, y, textPaint)
        y += 12f
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = muted
        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 7.5f
        canvas.drawText("Ref Value: ${formatInr(entry.totalValueInr)} • Pending: ${entry.remainingPieces()} base", pad, y, textPaint)

        doc.finishPage(page)
        FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
        doc.close()
        return pdfFile
    }

    fun printStockExchangePdf(
        context: Context,
        entry: StockExchangeEntry,
        profile: BusinessProfile?
    ): Result<Unit> = runCatching {
        val pdfFile = buildStockExchangeNilBillPdfFile(context, entry, profile)
        printPdfFile(context, pdfFile, "NilBill_${entry.counterpartyShopName.take(16)}")
    }

    fun createAndShareStockExchangePdf(
        context: Context,
        entry: StockExchangeEntry,
        profile: BusinessProfile?
    ): Result<Unit> = runCatching {
        val pdfFile = buildStockExchangeNilBillPdfFile(context, entry, profile)
        val shop = profile?.businessName?.ifBlank { "IBMS" } ?: "IBMS"
        WhatsAppHelper.sharePdfDirectToWhatsApp(
            context = context,
            rawPhone = entry.counterpartyPhone,
            pdfFile = pdfFile,
            subject = "$shop - Nil Bill (${entry.counterpartyShopName})",
            caption = "$shop Stock Exchange Nil Bill (${entry.counterpartyShopName}) • Ref ${formatInr(entry.totalValueInr)}"
        ).getOrThrow()
    }

    private fun printPdfFile(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: error("Print service unavailable on this device")
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    private fun formatStatementBal(balance: Double, isSupplier: Boolean): String {
        val absText = formatInr(abs(balance))
        return when {
            abs(balance) < 0.5 -> "₹0 (Clear)"
            isSupplier && balance < 0 -> "$absText Due"
            isSupplier -> "$absText Adv"
            balance > 0 -> "$absText Due"
            else -> "$absText Adv"
        }
    }

    private fun launchTextShare(context: Context, text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun formatClean(v: Double): String =
        if (abs(v % 1.0) < 0.01) v.toLong().toString() else String.format(java.util.Locale.US, "%.2f", v)
}
