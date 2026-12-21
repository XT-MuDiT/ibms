package com.example.ui.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.KhataEntry
import com.example.data.model.KhataParty
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Prints straight to a Wi-Fi / LAN receipt printer (ESC/POS on TCP port 9100), so every phone in
 * the shop can use the same printer. The receipt is drawn as a picture first, which keeps Hindi
 * names and the ₹ sign intact on any printer.
 */
object NetPrinter {

    /** 80 mm paper = 576 dots, 58 mm paper = 384 dots (203 dpi heads). */
    fun dotsFor(paperMm: Int): Int = if (paperMm <= 58) 384 else 576

    /** Cleans what the user typed: "192.168.1.50", "192.168.1.50:9100". */
    fun parseAddress(raw: String): Pair<String, Int>? {
        val t = raw.trim()
        if (t.isBlank()) return null
        val host = t.substringBefore(':').trim()
        val port = t.substringAfter(':', "9100").trim().toIntOrNull() ?: 9100
        val ok = host.split('.').let { p -> p.size == 4 && p.all { it.toIntOrNull()?.let { n -> n in 0..255 } == true } } ||
            (host.isNotBlank() && host.none { it.isWhitespace() } && host.contains('.'))
        return if (ok && port in 1..65535) host to port else null
    }

    /** Sends the picture, retrying a few times if another phone is printing at that moment. */
    suspend fun printBitmap(address: String, bitmap: Bitmap, copies: Int = 1): Result<Unit> = withContext(Dispatchers.IO) {
        val (host, port) = parseAddress(address) ?: return@withContext Result.failure(IllegalArgumentException(tx("Printer ka IP sahi nahi (jaise 192.168.1.50)", "Printer IP is not valid (e.g. 192.168.1.50)")))
        val payload = escPosRaster(bitmap, copies.coerceIn(1, 3))
        var last: Throwable? = null
        repeat(4) { attempt ->
            try {
                Socket().use { s ->
                    s.connect(InetSocketAddress(host, port), 4000)
                    s.soTimeout = 8000
                    s.getOutputStream().apply {
                        write(payload)
                        flush()
                    }
                }
                return@withContext Result.success(Unit)
            } catch (t: Throwable) {
                last = t
                delay(900L * (attempt + 1))
            }
        }
        Result.failure(
            IllegalStateException(
                tx("Printer se connect nahi hua ($host:$port). Phone aur printer ek hi Wi-Fi pe hain? ", "Could not connect to printer ($host:$port). Are the phone and printer on the same Wi-Fi? ") +
                    (last?.localizedMessage ?: "")
            )
        )
    }

    /** ESC @, then the picture in bands of GS v 0 raster, then feed and a partial cut. */
    internal fun escPosRaster(src: Bitmap, copies: Int = 1): ByteArray {
        val w = src.width
        val h = src.height
        val bytesPerRow = (w + 7) / 8
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val out = ByteArrayOutputStream(bytesPerRow * h + 64)
        repeat(copies) {
            out.write(byteArrayOf(0x1B, 0x40)) // init
            var y0 = 0
            while (y0 < h) {
                val band = minOf(128, h - y0)
                out.write(byteArrayOf(0x1D, 0x76, 0x30, 0x00, (bytesPerRow and 0xFF).toByte(), ((bytesPerRow shr 8) and 0xFF).toByte(), (band and 0xFF).toByte(), ((band shr 8) and 0xFF).toByte()))
                for (y in y0 until y0 + band) {
                    for (bx in 0 until bytesPerRow) {
                        var b = 0
                        for (bit in 0 until 8) {
                            val x = bx * 8 + bit
                            if (x < w) {
                                val c = pixels[y * w + x]
                                val lum = (Color.red(c) * 299 + Color.green(c) * 587 + Color.blue(c) * 114) / 1000
                                val alpha = Color.alpha(c)
                                if (alpha > 128 && lum < 150) b = b or (0x80 shr bit)
                            }
                        }
                        out.write(b)
                    }
                }
                y0 += band
            }
            out.write(byteArrayOf(0x1B, 0x64, 0x04)) // feed 4 lines
            out.write(byteArrayOf(0x1D, 0x56, 0x42, 0x00)) // cut
        }
        return out.toByteArray()
    }
}

/** Draws receipts as black-on-white pictures the width of the paper. */
object ReceiptPainter {

    private class Pen(val width: Int) {
        val lines = mutableListOf<(Canvas, Float) -> Float>()
        val pad = (width * 0.02f)
        fun paint(size: Float, bold: Boolean = false, mono: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = size
            typeface = Typeface.create(if (mono) Typeface.MONOSPACE else Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        val base = width / 24f

        fun center(text: String, size: Float = base, bold: Boolean = false) {
            val p = paint(size, bold)
            lines += { c, y ->
                val fm = p.fontMetrics
                val t = ellipsize(text, p, width - pad * 2)
                c.drawText(t, (width - p.measureText(t)) / 2f, y - fm.ascent, p)
                y + (fm.descent - fm.ascent) + size * 0.15f
            }
        }

        fun row(left: String, right: String, size: Float = base, bold: Boolean = false) {
            val p = paint(size, bold)
            lines += { c, y ->
                val fm = p.fontMetrics
                val rw = p.measureText(right)
                val l = ellipsize(left, p, width - pad * 2 - rw - size)
                c.drawText(l, pad, y - fm.ascent, p)
                c.drawText(right, width - pad - rw, y - fm.ascent, p)
                y + (fm.descent - fm.ascent) + size * 0.12f
            }
        }

        fun text(t: String, size: Float = base, bold: Boolean = false) {
            val p = paint(size, bold)
            lines += { c, y ->
                val fm = p.fontMetrics
                c.drawText(ellipsize(t, p, width - pad * 2), pad, y - fm.ascent, p)
                y + (fm.descent - fm.ascent) + size * 0.12f
            }
        }

        fun rule(dashed: Boolean = true) {
            val p = Paint().apply { color = Color.BLACK; strokeWidth = (width / 200f).coerceAtLeast(2f) }
            lines += { c, y ->
                val mid = y + base * 0.45f
                if (dashed) {
                    var x = pad
                    while (x < width - pad) {
                        c.drawLine(x, mid, (x + base * 0.5f).coerceAtMost(width - pad), mid, p)
                        x += base * 0.8f
                    }
                } else c.drawLine(pad, mid, width - pad, mid, p)
                y + base * 0.9f
            }
        }

        fun space(f: Float = 0.5f) {
            lines += { _, y -> y + base * f }
        }

        fun render(): Bitmap {
            // measure
            val probe = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            var h = pad
            val dummy = Canvas(probe)
            lines.forEach { h = it(dummy, h) }
            val bmp = Bitmap.createBitmap(width, (h + pad * 2).toInt().coerceAtLeast(10), Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            c.drawColor(Color.WHITE)
            var y = pad
            lines.forEach { y = it(c, y) }
            return bmp
        }

        private fun ellipsize(t: String, p: Paint, max: Float): String {
            if (p.measureText(t) <= max) return t
            var s = t
            while (s.isNotEmpty() && p.measureText("$s…") > max) s = s.dropLast(1)
            return "$s…"
        }
    }

    private fun money(v: Double): String = formatInr(v)

    fun saleReceipt(
        txn: BusinessTransaction,
        profile: BusinessProfile?,
        party: KhataParty?,
        partyTransactions: List<BusinessTransaction>,
        partyEntries: List<KhataEntry>,
        paperMm: Int
    ): Bitmap {
        val pen = Pen(NetPrinter.dotsFor(paperMm))
        val b = pen.base
        val shop = profile?.businessName?.ifBlank { null } ?: tx("Meri Dukaan", "My Shop")
        pen.center(shop.uppercase(), b * 1.45f, bold = true)
        profile?.businessAddress?.takeIf { it.isNotBlank() }?.let { pen.center(it, b * 0.85f) }
        val contact = listOfNotNull(
            profile?.mobileNumber?.takeIf { it.isNotBlank() }?.let { "Ph: ${PhoneUtil.pretty(it)}" },
            profile?.gstNumber?.takeIf { it.isNotBlank() }?.let { "GSTIN: $it" }
        ).joinToString("  ")
        if (contact.isNotBlank()) pen.center(contact, b * 0.8f)
        pen.rule(dashed = false)
        val sale = txn.type != "PURCHASE"
        pen.row(if (sale) "Bill ${txn.billNumber}" else tx("Kharid ${txn.billNumber}", "Purchase ${txn.billNumber}"), SimpleDateFormat("dd/MM/yy hh:mm a", Locale("en", "IN")).format(Date(txn.effectiveBillDateMs())), b * 0.9f, bold = true)
        pen.text((if (sale) tx("Grahak: ", "Customer: ") else "Supplier: ") + txn.partyName.ifBlank { party?.name ?: "Walk-in" }, b * 0.9f)
        pen.rule()
        val lines = txn.parseLineItems()
        if (lines.isEmpty() && txn.itemsSummary.isNotBlank()) pen.text(txn.itemsSummary, b * 0.9f)
        lines.forEach { l ->
            pen.text(l.productName, b * 0.95f, bold = true)
            pen.row("  " + l.qtyRateText { money(it) }, money(l.lineTotal), b * 0.9f)
        }
        pen.rule()
        if (txn.couponAmount > 0.009) pen.row("Coupon", "- ${money(txn.couponAmount)}", b * 0.9f)
        pen.row(tx("Is bill ka total", "This bill's total"), money(txn.totalAmount), b, bold = true)
        val story = party?.let { KhataLedger.billStory(txn, it, partyTransactions.ifEmpty { listOf(txn) }, partyEntries) }
        if (story != null && abs(story.before) > 0.5) {
            if (story.before > 0) pen.row(tx("Pichhla baaki", "Previous due"), "+ ${money(story.before)}", b * 0.9f)
            else pen.row(tx("Pehle ka advance", "Earlier advance"), "- ${money(-story.before)}", b * 0.9f)
            pen.row(tx("Kul", "Total"), money(story.before + story.billTotal), b * 0.9f)
        }
        if (txn.paidAmount > 0.009) pen.row(tx("Jama (${txn.paymentMode.lowercase()})", "Paid (${txn.paymentMode.lowercase()})"), "- ${money(txn.paidAmount)}", b * 0.9f)
        pen.rule(dashed = false)
        val after = story?.after ?: (txn.totalAmount - txn.paidAmount)
        when {
            after > 0.5 -> pen.row(if (story != null) tx("AB TOTAL BAAKI", "TOTAL DUE NOW") else tx("BAAKI", "DUE"), money(after), b * 1.2f, bold = true)
            after < -0.5 -> pen.row("ADVANCE", money(-after), b * 1.2f, bold = true)
            else -> pen.row(tx("HISAAB SAAF", "ALL SETTLED"), money(0.0), b * 1.2f, bold = true)
        }
        pen.rule(dashed = false)
        profile?.upiId?.takeIf { it.isNotBlank() }?.let { pen.center("UPI: $it", b * 0.85f) }
        pen.center(tx("Dhanyawad! Phir padharein", "Thank you! Visit again"), b * 0.95f, bold = true)
        pen.center("IBMS app", b * 0.7f)
        pen.space(1f)
        return pen.render()
    }

    fun testPage(shopName: String, paperMm: Int): Bitmap {
        val pen = Pen(NetPrinter.dotsFor(paperMm))
        val b = pen.base
        pen.center("IBMS PRINTER TEST", b * 1.3f, bold = true)
        pen.center(shopName, b)
        pen.rule()
        pen.row("Hindi", "नमस्ते ₹1,234", b)
        pen.row("Paper", "$paperMm mm", b)
        pen.row(tx("Samay", "Time"), SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN")).format(Date()), b * 0.9f)
        pen.rule()
        pen.center(tx("Ye page dikha to printer taiyaar hai ✓", "If you see this page, the printer is ready ✓"), b * 0.9f)
        pen.space(1f)
        return pen.render()
    }
}
