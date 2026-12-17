package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.BusinessProfile
import java.io.File
import java.io.FileOutputStream

/**
 * Generates an executive Midnight Obsidian & Champagne Gold Digital Business Visiting Card
 * as both high-DPI PNG image and printable PDF, ready to share with Customers & Suppliers via WhatsApp.
 */
object VisitingCardGenerator {

    private fun safeCardFileBase(profile: BusinessProfile): String {
        val base = profile.businessName.ifBlank { "VyaparFlow_Shop" }
            .replace(Regex("[^A-Za-z0-9_]+"), "_")
            .trim('_')
            .take(28)
            .ifBlank { "Shop" }
        return "${base}_VisitingCard"
    }

    fun renderCardBitmap(profile: BusinessProfile): Bitmap {
        val w = 1200
        val h = 680
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background Midnight Obsidian gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    Color.parseColor("#0B1020"),
                    Color.parseColor("#131B33"),
                    Color.parseColor("#0D2329")
                ),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), 36f, 36f, bgPaint)

        // Subtle Aurora glow orbs
        val glowPurple = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(42, 124, 92, 255)
        }
        canvas.drawCircle(w * 0.88f, h * 0.14f, 220f, glowPurple)
        val glowEmerald = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(38, 16, 185, 129)
        }
        canvas.drawCircle(w * 0.12f, h * 0.92f, 190f, glowEmerald)

        // Inner hairline gold frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.argb(80, 245, 196, 81)
        }
        canvas.drawRoundRect(RectF(18f, 18f, w - 18f, h - 18f), 28f, 28f, borderPaint)

        // Category / Tag pill (Top-Left)
        val categoryText = profile.businessCategory.trim().ifBlank { "WHOLESALE TRADE" }.uppercase()
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(40, 245, 196, 81)
        }
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5C451")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val catWidth = pillTextPaint.measureText(categoryText)
        canvas.drawRoundRect(RectF(56f, 52f, 56f + catWidth + 40f, 96f), 22f, 22f, pillPaint)
        canvas.drawText(categoryText, 76f, 82f, pillTextPaint)

        // Shop Code pill beside category if set
        if (profile.shopCode.isNotBlank()) {
            val codeText = "SHOP #${profile.shopCode.uppercase()}"
            val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(35, 16, 185, 129)
            }
            val codeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#34D399")
                textSize = 22f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val startX = 56f + catWidth + 56f
            val codeWidth = codeTextPaint.measureText(codeText)
            if (startX + codeWidth + 40f < w - 340f) {
                canvas.drawRoundRect(RectF(startX, 52f, startX + codeWidth + 36f, 96f), 22f, 22f, codePaint)
                canvas.drawText(codeText, startX + 18f, 82f, codeTextPaint)
            }
        }

        // Shop Business Name (Headline)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val shopTitle = profile.businessName.trim().ifBlank { "My Wholesale Store" }
        val maxTextWidth = 730f
        val trimmedTitle = ellipsizeText(shopTitle, titlePaint, maxTextWidth)
        canvas.drawText(trimmedTitle, 56f, 178f, titlePaint)

        // Owner Name subtitle
        val ownerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val ownerLine = if (profile.ownerName.isNotBlank()) {
            "Prop. ${profile.ownerName.trim()}"
        } else {
            "Authorized Wholesale Trade"
        }
        canvas.drawText(ellipsizeText(ownerLine, ownerPaint, maxTextWidth), 56f, 226f, ownerPaint)

        // Divider accent bar
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                56f, 0f, 380f, 0f,
                Color.parseColor("#F5C451"),
                Color.parseColor("#10B981"),
                Shader.TileMode.CLAMP
            )
            strokeWidth = 4f
        }
        canvas.drawLine(56f, 256f, 360f, 256f, dividerPaint)

        // Contact details column
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        var yPos = 314f
        // Phone
        val phoneVal = profile.mobileNumber.trim().ifBlank { "Contact on store desk" }
        canvas.drawText("MOBILE / WHATSAPP", 56f, yPos, labelPaint)
        canvas.drawText(ellipsizeText(phoneVal, valuePaint, maxTextWidth), 56f, yPos + 34f, valuePaint)
        yPos += 90f

        // Address
        val addrVal = profile.businessAddress.trim().ifBlank { "Wholesale Market Address" }
        canvas.drawText("STORE ADDRESS", 56f, yPos, labelPaint)
        val addrPaint = Paint(valuePaint).apply { textSize = 25f; color = Color.parseColor("#E2E8F0") }
        canvas.drawText(ellipsizeText(addrVal, addrPaint, maxTextWidth), 56f, yPos + 32f, addrPaint)
        yPos += 86f

        // GSTIN Badge (Bottom-Left)
        val gst = GstinValidator.analyze(profile.gstNumber)
        if (!gst.isEmpty) {
            val gstBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (gst.isFullyValid) Color.argb(46, 16, 185, 129) else Color.argb(40, 245, 158, 11)
            }
            val gstStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
                color = if (gst.isFullyValid) Color.parseColor("#34D399") else Color.parseColor("#FBBF24")
            }
            val gstTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (gst.isFullyValid) Color.parseColor("#6EE7B7") else Color.parseColor("#FDE68A")
                textSize = 23f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val stateTag = if (gst.stateName.isNotBlank()) " • ${gst.stateName}" else ""
            val gstText = "GSTIN: ${gst.normalized}$stateTag"
            val trimmedGst = ellipsizeText(gstText, gstTextPaint, 710f)
            val boxW = gstTextPaint.measureText(trimmedGst) + 40f
            val rect = RectF(56f, 548f, (56f + boxW).coerceAtMost(790f), 606f)
            canvas.drawRoundRect(rect, 16f, 16f, gstBg)
            canvas.drawRoundRect(rect, 16f, 16f, gstStroke)
            canvas.drawText(trimmedGst, 76f, 585f, gstTextPaint)
        } else {
            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            }
            canvas.drawText("Fast Billing • Genuine Wholesale Rates", 56f, 586f, notePaint)
        }

        // Right-side White QR Panel (UPI Pay QR or Shop Code QR)
        val qrCardRect = RectF(852f, 120f, 1144f, 500f)
        val qrCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        canvas.drawRoundRect(qrCardRect, 28f, 28f, qrCardPaint)

        val cleanUpi = profile.upiId.trim()
        val qrPayload = if (cleanUpi.isNotBlank()) {
            "upi://pay?pa=$cleanUpi&pn=${shopTitle.take(30)}&cu=INR"
        } else {
            "SHOP:${shopTitle}|CODE:${profile.shopCode.ifBlank { "BIZ" }}|PH:${profile.mobileNumber}"
        }
        val qrBmp = UpiQrGenerator.generateQrBitmap(qrPayload, 250)
        if (qrBmp != null) {
            canvas.drawBitmap(qrBmp, null, Rect(872, 138, 1124, 390), null)
        }

        val qrHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val qrSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 18f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            if (cleanUpi.isNotBlank()) "SCAN & PAY VIA UPI" else "SHOP IDENTITY QR",
            qrCardRect.centerX(),
            430f,
            qrHeaderPaint
        )
        canvas.drawText(
            ellipsizeText(cleanUpi.ifBlank { profile.shopCode.ifBlank { "WHOLESALE" } }, qrSubPaint, 264f),
            qrCardRect.centerX(),
            462f,
            qrSubPaint
        )

        // Bottom-right watermark caption
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 18f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Save Contact & Pay Fast", qrCardRect.centerX(), 582f, footPaint)

        return bitmap
    }

    fun saveCardPng(context: Context, profile: BusinessProfile): Result<File> = runCatching {
        val dir = File(context.cacheDir, "cards").apply { mkdirs() }
        val file = File(dir, "${safeCardFileBase(profile)}.png")
        val bmp = renderCardBitmap(profile)
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        file
    }

    fun saveCardPdf(context: Context, profile: BusinessProfile): Result<File> = runCatching {
        val dir = File(context.cacheDir, "cards").apply { mkdirs() }
        val file = File(dir, "${safeCardFileBase(profile)}.pdf")
        val bmp = renderCardBitmap(profile)

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(1240, 720, 1).create()
        val page = pdf.startPage(pageInfo)
        page.canvas.drawColor(Color.parseColor("#070B14"))
        page.canvas.drawBitmap(bmp, 20f, 20f, null)
        pdf.finishPage(page)

        FileOutputStream(file).use { out ->
            pdf.writeTo(out)
        }
        pdf.close()
        file
    }

    fun buildTextIntro(profile: BusinessProfile): String = buildString {
        appendLine("*${profile.businessName.ifBlank { "Our Wholesale Shop" }}*")
        if (profile.businessCategory.isNotBlank()) appendLine(profile.businessCategory.trim())
        if (profile.ownerName.isNotBlank()) appendLine("Contact: ${profile.ownerName.trim()}")
        if (profile.mobileNumber.isNotBlank()) appendLine("Phone: ${profile.mobileNumber.trim()}")
        if (profile.businessAddress.isNotBlank()) appendLine("Address: ${profile.businessAddress.trim()}")
        if (profile.gstNumber.isNotBlank()) appendLine("GSTIN: ${profile.gstNumber.trim().uppercase()}")
        if (profile.upiId.isNotBlank()) append("UPI ID: ${profile.upiId.trim()}")
    }.trim()

    fun shareCardFile(
        context: Context,
        file: File,
        mimeType: String,
        caption: String,
        rawPhone: String? = null,
        preferWhatsApp: Boolean = false
    ): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val cleanPhone = WhatsAppHelper.formatIndianWhatsAppNumber(rawPhone)
        if (preferWhatsApp || cleanPhone.isNotBlank()) {
            val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
            for (pkg in packages) {
                val waIntent = Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    setPackage(pkg)
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, caption)
                    if (cleanPhone.isNotBlank()) {
                        putExtra("jid", "$cleanPhone@s.whatsapp.net")
                    }
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (waIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(waIntent)
                    return@runCatching
                }
            }
            if (preferWhatsApp) {
                Toast.makeText(context, "WhatsApp not found — opening Share Menu", Toast.LENGTH_SHORT).show()
            }
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Share Shop Visiting Card").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "...") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "..."
    }
}
