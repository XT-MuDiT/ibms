package com.example

import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CashbookEntry
import com.example.data.model.ExchangeLineItem
import com.example.data.model.KhataParty
import com.example.data.model.PaymentCollection
import com.example.data.model.Product
import com.example.data.model.StaffAttendanceRecord
import com.example.data.model.StaffMember
import com.example.data.model.StockExchangeEntry
import com.example.data.model.CouponBatch
import com.example.ui.components.evaluateMathExpression
import com.example.ui.util.BarcodeBurstDetector
import com.example.ui.util.DesktopConsoleHtmlBuilder
import com.example.ui.util.UpiQrGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VyaparPosUpgradesTest {

    @Test
    fun barcodeBurstDetector_capturesRapidHidBurstAndIgnoresSlowTyping() {
        val detector = BarcodeBurstDetector(maxInterKeyGapMs = 65L, minLength = 4)
        val barcode = "8901719110016"
        var ts = 1000L
        barcode.forEach { ch ->
            detector.onCharacter(ch, ts)
            ts += 15L
        }
        val scanned = detector.onTerminator(ts + 15L)
        assertEquals(barcode, scanned)

        // Slow human typing (> 65ms per char) resets buffer and does not trigger HID burst
        val slowChars = "890123"
        var slowTs = 5000L
        slowChars.forEach { ch ->
            detector.onCharacter(ch, slowTs)
            slowTs += 180L
        }
        assertNull(detector.onTerminator(slowTs + 20L))

        // Too short burst (< 4 chars) is ignored
        detector.onCharacter('1', 9000L)
        detector.onCharacter('2', 9010L)
        detector.onCharacter('3', 9020L)
        assertNull(detector.onTerminator(9030L))
    }

    @Test
    fun upiQrAndBillingModels_supportCustomAmountUriCouponGrossAndMultiItemExchange() {
        val uri = UpiQrGenerator.buildUpiPaymentUri(
            upiId = "sharma@okaxis",
            payeeName = "Sharma Kirana",
            amount = 957.5,
            transactionNote = "INV-104"
        )
        assertTrue(uri.startsWith("upi://pay?"))
        assertTrue(uri.contains("pa=sharma%40okaxis") || uri.contains("pa=sharma@okaxis"))
        assertTrue(uri.contains("am=957.50"))
        assertTrue(uri.contains("cu=INR"))
        assertNotNull(UpiQrGenerator.generateQrBitmap(uri, sizePx = 128))

        val txnWithCoupon = BusinessTransaction(
            id = "t_cpn",
            totalAmount = 850.0,
            couponAmount = 150.0,
            paidAmount = 1000.0,
            excessAdvanceAmount = 150.0
        )
        assertEquals(1000.0, txnWithCoupon.grossTotal(), 0.01)

        val multiLines = listOf(
            ExchangeLineItem(productId = "p1", productName = "Sugar", quantity = 2, piecesPerUnit = 50, totalPieces = 100, unitValueInr = 2000.0, lineValueInr = 4000.0),
            ExchangeLineItem(productId = "p2", productName = "Oil Tin", quantity = 3, piecesPerUnit = 1, totalPieces = 3, unitValueInr = 1800.0, lineValueInr = 5400.0)
        )
        val encoded = StockExchangeEntry.encodeItems(multiLines)
        val entry = StockExchangeEntry(itemsJson = encoded, productId = "p1", totalPieces = 103, totalValueInr = 9400.0)
        val parsed = entry.parseItems()
        assertEquals(2, parsed.size)
        assertEquals("Oil Tin", parsed[1].productName)
        assertEquals(3L, parsed[1].quantity)
    }

    @Test
    fun calculatorEvaluatorAndCouponBatch_computeAccurateTotals() {
        assertEquals(250.0, evaluateMathExpression("24×10+10")!!, 0.01)
        assertEquals(118.0, evaluateMathExpression("100+18")!!, 0.01)
        assertEquals(22.5, evaluateMathExpression("(50-5)÷2")!!, 0.01)
        assertEquals(50.0, evaluateMathExpression("500×10%")!!, 0.01)
        assertNull(evaluateMathExpression("12÷0"))

        val batch = CouponBatch(
            title = "Parle Cash Scheme",
            faceValueInr = 25.0,
            couponCount = 20,
            serialPrefix = "PG-",
            startSerial = 101,
            checkedIndicesJson = CouponBatch.encodeCheckedIndices(setOf(0, 1, 5, 19))
        )
        assertEquals(500.0, batch.totalValue(), 0.01)
        assertEquals(4, batch.checkedCount())
        assertEquals(100.0, batch.verifiedValue(), 0.01)
        assertEquals("PG-101", batch.serialLabel(0))
        assertEquals("PG-120", batch.serialLabel(19))

        val multiLines = CouponBatch.encodeLines(
            listOf(
                com.example.data.model.CouponDenominationLine(500.0, 3),
                com.example.data.model.CouponDenominationLine(25.0, 100),
                com.example.data.model.CouponDenominationLine(30.0, 200),
                com.example.data.model.CouponDenominationLine(50.0, 10)
            )
        )
        val xyzBatch = CouponBatch(title = "XYZ Company Coupons", linesJson = multiLines)
        val parsed = xyzBatch.parseLines()
        assertEquals(4, parsed.size)
        // Must auto-sort lowest face value first -> highest last
        assertEquals(25.0, parsed[0].faceValueInr, 0.01)
        assertEquals(30.0, parsed[1].faceValueInr, 0.01)
        assertEquals(50.0, parsed[2].faceValueInr, 0.01)
        assertEquals(500.0, parsed[3].faceValueInr, 0.01)
        assertEquals(313, xyzBatch.effectiveTotalPieces())
        assertEquals(10500.0, xyzBatch.effectiveTotalValue(), 0.01)
        val receipt = xyzBatch.formattedReceiptText("Sharma Wholesale")
        assertTrue(receipt.contains("1. ₹25 × 100 = ₹2,500"))
        assertTrue(receipt.contains("4. ₹500 × 3 = ₹1,500"))
        assertTrue(receipt.contains("Grand Total: ₹10,500"))
    }

    @Test
    fun desktopConsoleHtmlBuilder_buildsCompleteEscapedSnapshotAndFirebaseConfig() {
        val profile = BusinessProfile(
            userId = "boss_uid_1",
            shopCode = "VYAPAR9",
            businessName = "Sharma Kirana </script> Mart",
            ownerName = "Rajesh Sharma",
            gstNumber = "24AAACC1206D1Z5",
            mobileNumber = "9876543210",
            upiId = "sharma@okaxis"
        )
        val product = Product(
            id = "p1",
            itemCode = 1L,
            name = "Sugar 50Kg",
            category = "Grocery",
            barcode = "890111222333",
            stockTotalPieces = 200L,
            cp1 = 40.0,
            sp1 = 44.0,
            mrp1 = 48.0
        )
        val txn = BusinessTransaction(
            id = "t1",
            type = "SALE",
            billNumber = "SL-001",
            billDateMs = 1_700_000_000_000L,
            partyName = "Gupta Traders",
            paymentMode = "UPI",
            paymentStatus = "PAID",
            totalAmount = 957.0,
            paidAmount = 957.0
        )
        val party = KhataParty(id = "pt1", name = "Gupta Traders", phone = "9811122233", partyType = "CUSTOMER", balance = 0.0)
        val cash = CashbookEntry(id = "c1", type = "IN", amount = 957.0, mode = "UPI", category = "SALE", description = "Bill SL-001")
        val staff = StaffMember(id = "s1", name = "Mohan", role = "CASHIER", verificationStatus = "APPROVED", monthlySalary = 12000.0)
        val collection = PaymentCollection(
            id = "pc1",
            transactionId = "t1",
            billNumber = "SL-001",
            partyName = "Gupta Traders",
            amount = 957.0,
            sourceApp = "UPI QR",
            verificationMode = "MANUAL",
            referenceNote = "UTR445566",
            collectedAtMs = 1_700_000_000_000L
        )

        val json = DesktopConsoleHtmlBuilder.buildSnapshotJson(
            profile = profile,
            products = listOf(product),
            transactions = listOf(txn),
            parties = listOf(party),
            cashbook = listOf(cash),
            staff = listOf(staff),
            attendance = listOf(StaffAttendanceRecord()),
            paymentCollections = listOf(collection)
        )
        assertTrue(json.contains(DesktopConsoleHtmlBuilder.DEFAULT_PROJECT_ID))
        assertTrue(json.contains(DesktopConsoleHtmlBuilder.DEFAULT_DATABASE_ID))
        assertTrue(json.contains("UTR445566"))
        assertFalse("JSON payload must escape </script> tags", json.contains("</script>"))

        val html = DesktopConsoleHtmlBuilder.buildHtml(
            profile = profile,
            products = listOf(product),
            transactions = listOf(txn),
            parties = listOf(party),
            cashbook = listOf(cash),
            staff = listOf(staff),
            attendance = emptyList(),
            paymentCollections = listOf(collection)
        )
        assertTrue(html.contains("<!DOCTYPE html>"))
        assertTrue(html.contains("Boss Desktop Admin Console"))
        assertTrue(html.contains("SL-001"))
    }
}
