package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessTransaction
import com.example.data.model.CashbookEntry
import com.example.data.model.FinanceVaultItem
import com.example.data.model.KhataParty
import com.example.data.model.PaymentCollection
import com.example.data.model.Product
import com.example.data.model.ReturnNote
import com.example.data.model.ShopDocument
import com.example.data.model.StaffAttendanceRecord
import com.example.data.model.StaffExpenseEntry
import com.example.data.model.StaffMember
import com.example.data.model.StockExchangeEntry
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates a self-contained Warm Obsidian + Mint Gold Boss Desktop Web Console (.html)
 * supporting every Android app module interactively with localStorage persistence,
 * pure-JS scannable NPCI UPI QR generation, Thermal/A4 printing, and JSON/CSV export.
 */
object DesktopConsoleHtmlBuilder {

    const val DEFAULT_PROJECT_ID = "gen-lang-client-0446652291"
    const val DEFAULT_DATABASE_ID = "ai-studio-android-vyaparfl-15442f5f-7890-4ce8-bdf2-cc40a147675e"

    fun buildSnapshotJson(
        profile: BusinessProfile,
        products: List<Product>,
        transactions: List<BusinessTransaction>,
        parties: List<KhataParty>,
        cashbook: List<CashbookEntry>,
        staff: List<StaffMember>,
        attendance: List<StaffAttendanceRecord>,
        paymentCollections: List<PaymentCollection>,
        stockExchanges: List<StockExchangeEntry> = emptyList(),
        returnNotes: List<ReturnNote> = emptyList(),
        financeVault: List<FinanceVaultItem> = emptyList(),
        shopDocuments: List<ShopDocument> = emptyList(),
        staffExpenses: List<StaffExpenseEntry> = emptyList(),
        generatedAtMs: Long = System.currentTimeMillis()
    ): String {
        val root = JSONObject()
        root.put("generatedAtMs", generatedAtMs)
        root.put(
            "generatedAtLabel",
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(generatedAtMs))
        )
        root.put("firebase", JSONObject().apply {
            put("projectId", DEFAULT_PROJECT_ID)
            put("databaseId", DEFAULT_DATABASE_ID)
            put("workspaceUid", profile.userId)
            put("shopCode", profile.shopCode)
        })
        root.put("profile", JSONObject().apply {
            put("businessName", profile.businessName.ifBlank { "VyaparFlow Wholesale" })
            put("ownerName", profile.ownerName)
            put("gstNumber", profile.gstNumber)
            put("mobileNumber", profile.mobileNumber)
            put("businessAddress", profile.businessAddress)
            put("upiId", profile.upiId)
            put("shopCode", profile.shopCode)
            put("bossPin", profile.bossPin)
            put("billCounterSale", profile.billCounterSale)
            put("billCounterPurchase", profile.billCounterPurchase)
        })
        root.put("products", JSONArray().apply {
            products.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("itemCode", p.itemCode)
                    put("name", p.name)
                    put("category", p.category)
                    put("supplierName", p.supplierName)
                    put("barcode", p.barcode)
                    put("unitLevels", p.normalizedLevels)
                    put("unit1Name", p.unit1Name)
                    put("unit2Name", p.unit2Name)
                    put("unit3Name", p.unit3Name)
                    put("unit4Name", p.unit4Name)
                    put("unit1PerUnit2", p.unit1PerUnit2)
                    put("unit2PerUnit3", p.unit2PerUnit3)
                    put("unit3PerUnit4", p.unit3PerUnit4)
                    put("highestUnitName", p.unitName(p.highestLevel()))
                    put("stockTotalPieces", p.stockTotalPieces)
                    put("lowStockThresholdPieces", p.lowStockThresholdPieces)
                    put("cp1", p.cp1)
                    put("sp1", p.sp1)
                    put("mrp1", p.mrp1)
                    put("cp2", p.effectiveCpForLevel(com.example.data.model.UnitLevel.LEVEL_2))
                    put("sp2", p.effectiveSpForLevel(com.example.data.model.UnitLevel.LEVEL_2))
                    put("cp3", p.effectiveCpForLevel(com.example.data.model.UnitLevel.LEVEL_3))
                    put("sp3", p.effectiveSpForLevel(com.example.data.model.UnitLevel.LEVEL_3))
                    put("cp4", p.effectiveCpForLevel(com.example.data.model.UnitLevel.LEVEL_4))
                    put("sp4", p.effectiveSpForLevel(com.example.data.model.UnitLevel.LEVEL_4))
                    put("totalSoldPieces", p.totalSoldPieces)
                    put("totalRevenue", p.totalRevenue)
                    put("totalProfit", p.totalProfit)
                    put("isWeightBased", p.isWeightBased)
                    put("weightMinGrams", p.weightMinGrams)
                })
            }
        })
        root.put("transactions", JSONArray().apply {
            transactions.sortedByDescending { it.effectiveBillDateMs() }.forEach { tx ->
                put(JSONObject().apply {
                    put("id", tx.id)
                    put("type", tx.type)
                    put("billNumber", tx.billNumber)
                    put("dateMs", tx.effectiveBillDateMs())
                    put("partyId", tx.partyId)
                    put("partyName", tx.partyName)
                    put("paymentMode", tx.paymentMode)
                    put("paymentStatus", tx.paymentStatus)
                    put("totalAmount", tx.totalAmount)
                    put("paidAmount", tx.paidAmount)
                    put("udharAmount", tx.udharAmount)
                    put("totalProfit", tx.totalProfit)
                    put("staffName", tx.staffName)
                    put("itemsSummary", tx.itemsSummary)
                    put("lineItemsJson", tx.lineItemsJson)
                })
            }
        })
        root.put("parties", JSONArray().apply {
            parties.forEach { pt ->
                put(JSONObject().apply {
                    put("id", pt.id)
                    put("name", pt.name)
                    put("phone", pt.phone)
                    put("partyType", pt.partyType)
                    put("routeDay", pt.routeDay)
                    put("balance", pt.balance)
                    put("gstNumber", pt.gstNumber)
                })
            }
        })
        root.put("cashbook", JSONArray().apply {
            cashbook.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("type", c.type)
                    put("amount", c.amount)
                    put("mode", c.mode)
                    put("category", c.category)
                    put("description", c.description)
                    put("staffName", c.staffName)
                    put("createdAtMs", (c.createdAt?.seconds ?: 0L) * 1000L)
                })
            }
        })
        root.put("staff", JSONArray().apply {
            staff.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("role", s.role)
                    put("phone", s.phone)
                    put("email", s.email)
                    put("status", s.verificationStatus)
                    put("isActive", s.isActive)
                    put("monthlySalary", s.monthlySalary)
                    put("salaryStartDateMs", s.salaryStartDateMs)
                    put("absentDays", s.absentDays)
                })
            }
        })
        root.put("attendance", JSONArray().apply {
            attendance.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("staffId", a.staffId)
                    put("dateKey", a.dateKey)
                    put("dateMs", a.dateMs)
                    put("status", a.status)
                    put("note", a.note)
                })
            }
        })
        root.put("staffExpenses", JSONArray().apply {
            staffExpenses.forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    put("staffId", e.staffId)
                    put("staffName", e.staffName)
                    put("entryType", e.entryType)
                    put("amount", e.amount)
                    put("note", e.note)
                    put("entryDateMs", e.entryDateMs)
                    put("settled", e.settled)
                })
            }
        })
        root.put("paymentCollections", JSONArray().apply {
            paymentCollections.sortedByDescending { it.collectedAtMs }.forEach { pc ->
                put(JSONObject().apply {
                    put("id", pc.id)
                    put("billNumber", pc.billNumber)
                    put("partyName", pc.partyName)
                    put("amount", pc.amount)
                    put("sourceApp", pc.sourceApp)
                    put("verificationMode", pc.verificationMode)
                    put("referenceNote", pc.referenceNote)
                    put("collectedAtMs", pc.collectedAtMs)
                })
            }
        })
        root.put("stockExchanges", JSONArray().apply {
            stockExchanges.sortedByDescending { it.exchangeDateMs }.forEach { ex ->
                put(JSONObject().apply {
                    put("id", ex.id)
                    put("direction", ex.direction)
                    put("counterpartyShopName", ex.counterpartyShopName)
                    put("counterpartyPhone", ex.counterpartyPhone)
                    put("productId", ex.productId)
                    put("productName", ex.productName)
                    put("unitName", ex.unitName)
                    put("quantity", ex.quantity)
                    put("piecesPerUnit", ex.piecesPerUnit)
                    put("totalPieces", ex.totalPieces)
                    put("settledPieces", ex.settledPieces)
                    put("unitValueInr", ex.unitValueInr)
                    put("totalValueInr", ex.totalValueInr)
                    put("settledCashInr", ex.settledCashInr)
                    put("status", ex.status)
                    put("exchangeDateMs", ex.exchangeDateMs)
                    put("notes", ex.notes)
                })
            }
        })
        root.put("returnNotes", JSONArray().apply {
            returnNotes.sortedByDescending { it.noteDateMs }.forEach { rn ->
                put(JSONObject().apply {
                    put("id", rn.id)
                    put("noteType", rn.noteType)
                    put("noteNumber", rn.noteNumber)
                    put("linkedBillNumber", rn.linkedBillNumber)
                    put("partyId", rn.partyId)
                    put("partyName", rn.partyName)
                    put("refundMode", rn.refundMode)
                    put("totalAmount", rn.totalAmount)
                    put("noteDateMs", rn.noteDateMs)
                    put("reason", rn.reason)
                    put("itemsSummary", rn.itemsSummary)
                    put("lineItemsJson", rn.lineItemsJson)
                })
            }
        })
        root.put("financeVault", JSONArray().apply {
            financeVault.forEach { fv ->
                put(JSONObject().apply {
                    put("id", fv.id)
                    put("itemType", fv.itemType)
                    put("institutionName", fv.institutionName)
                    put("holderName", fv.holderName)
                    put("numberOrAccount", fv.numberOrAccount)
                    put("ifscOrExpiry", fv.ifscOrExpiry)
                    put("branchOrCvv", fv.branchOrCvv)
                    put("pinCode", fv.pinCode)
                    put("upiId", fv.upiId)
                    put("creditLimit", fv.creditLimit)
                    put("billingDay", fv.billingDay)
                    put("dueDay", fv.dueDay)
                    put("notes", fv.notes)
                })
            }
        })
        root.put("shopDocuments", JSONArray().apply {
            shopDocuments.forEach { doc ->
                put(JSONObject().apply {
                    put("id", doc.id)
                    put("title", doc.title)
                    put("category", doc.category)
                    put("fileName", doc.fileName)
                    put("mimeType", doc.mimeType)
                    put("fileSizeBytes", doc.fileSizeBytes)
                    put("expiryDateMs", doc.expiryDateMs)
                    put("notes", doc.notes)
                    put("previewDataUrl", if (doc.mimeType.startsWith("image/") && doc.fileBase64.length <= 160_000 && doc.fileBase64.isNotBlank()) "data:${doc.mimeType};base64,${doc.fileBase64}" else "")
                })
            }
        })
        return root.toString().replace("</", "<\\/")
    }

    fun buildHtml(
        profile: BusinessProfile,
        products: List<Product>,
        transactions: List<BusinessTransaction>,
        parties: List<KhataParty>,
        cashbook: List<CashbookEntry>,
        staff: List<StaffMember>,
        attendance: List<StaffAttendanceRecord>,
        paymentCollections: List<PaymentCollection>,
        stockExchanges: List<StockExchangeEntry> = emptyList(),
        returnNotes: List<ReturnNote> = emptyList(),
        financeVault: List<FinanceVaultItem> = emptyList(),
        shopDocuments: List<ShopDocument> = emptyList(),
        staffExpenses: List<StaffExpenseEntry> = emptyList(),
        generatedAtMs: Long = System.currentTimeMillis()
    ): String {
        val snapshotJson = buildSnapshotJson(
            profile = profile,
            products = products,
            transactions = transactions,
            parties = parties,
            cashbook = cashbook,
            staff = staff,
            attendance = attendance,
            paymentCollections = paymentCollections,
            stockExchanges = stockExchanges,
            returnNotes = returnNotes,
            financeVault = financeVault,
            shopDocuments = shopDocuments,
            staffExpenses = staffExpenses,
            generatedAtMs = generatedAtMs
        )
        val safeTitle = escapeHtml(profile.businessName.ifBlank { "VyaparFlow" })
        return HTML_TEMPLATE_PREFIX + safeTitle + HTML_TEMPLATE_MID + snapshotJson + HTML_TEMPLATE_SUFFIX
    }

    fun exportAndShareConsoleHtml(
        context: Context,
        profile: BusinessProfile,
        products: List<Product>,
        transactions: List<BusinessTransaction>,
        parties: List<KhataParty>,
        cashbook: List<CashbookEntry>,
        staff: List<StaffMember>,
        attendance: List<StaffAttendanceRecord>,
        paymentCollections: List<PaymentCollection>,
        stockExchanges: List<StockExchangeEntry> = emptyList(),
        returnNotes: List<ReturnNote> = emptyList(),
        financeVault: List<FinanceVaultItem> = emptyList(),
        shopDocuments: List<ShopDocument> = emptyList(),
        staffExpenses: List<StaffExpenseEntry> = emptyList()
    ) {
        runCatching {
            val html = buildHtml(
                profile = profile,
                products = products,
                transactions = transactions,
                parties = parties,
                cashbook = cashbook,
                staff = staff,
                attendance = attendance,
                paymentCollections = paymentCollections,
                stockExchanges = stockExchanges,
                returnNotes = returnNotes,
                financeVault = financeVault,
                shopDocuments = shopDocuments,
                staffExpenses = staffExpenses
            )
            val dir = File(context.cacheDir, "console").apply { mkdirs() }
            val outFile = File(dir, "vyaparflow_desktop_console.html")
            outFile.writeText(html, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/html"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${profile.businessName.ifBlank { "VyaparFlow" }} Desktop Web Console")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Open vyaparflow_desktop_console.html in Chrome or Edge on your computer or laptop to run all billing, stock, khata, vault, and report tools."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open / Share Desktop Web Console (.html)"))
        }.onFailure { err ->
            Toast.makeText(
                context,
                err.message ?: "Could not export Desktop Console",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun escapeHtml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private const val HTML_TEMPLATE_PREFIX = """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>"""

    private const val HTML_TEMPLATE_MID = """ — Full Desktop Business Console</title>
<style>
  :root {
    --bg: #0E1116;
    --sidebar: #121720;
    --card: #161B22;
    --muted: #1D2430;
    --border: rgba(255,255,255,0.09);
    --text: #F3F5F7;
    --sub: #9AA4B2;
    --mint: #2AD39B;
    --mint-ink: #07231A;
    --gold: #F0B44A;
    --blue: #58B4FF;
    --coral: #FF7868;
    --red: #FF5D73;
    --shadow: 0 12px 32px rgba(0,0,0,0.34);
  }
  body.light {
    --bg: #F6F7F9;
    --sidebar: #FFFFFF;
    --card: #FFFFFF;
    --muted: #EEF1F5;
    --border: #E2E6EC;
    --text: #11161D;
    --sub: #5B6472;
    --mint: #058C65;
    --mint-ink: #FFFFFF;
    --gold: #C47F00;
    --blue: #1D6FD6;
    --coral: #D44732;
    --red: #CC293D;
    --shadow: 0 6px 20px rgba(17,22,29,0.07);
  }
  * { box-sizing: border-box; font-family: "DM Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; }
  body { margin: 0; background: var(--bg); color: var(--text); min-height: 100vh; display: flex; }
  .mono { font-family: "JetBrains Mono", ui-monospace, SFMono-Regular, Menlo, monospace; font-variant-numeric: tabular-nums; }
  .sidebar { width: 264px; background: var(--sidebar); border-right: 1px solid var(--border); padding: 18px 12px; display: flex; flex-direction: column; gap: 5px; position: sticky; top: 0; height: 100vh; overflow-y: auto; flex-shrink: 0; }
  .brand { padding: 8px 10px 14px; border-bottom: 1px solid var(--border); margin-bottom: 8px; }
  .brand-tag { font-size: 10px; letter-spacing: 1.8px; color: var(--mint); font-weight: 800; text-transform: uppercase; }
  .brand h1 { margin: 4px 0 3px; font-size: 17px; font-weight: 800; }
  .brand small { color: var(--sub); font-size: 11px; display: block; }
  .nav-group { font-size: 10px; letter-spacing: 1.4px; color: var(--sub); text-transform: uppercase; font-weight: 800; padding: 10px 10px 4px; }
  .nav-btn { background: transparent; border: 1px solid transparent; color: var(--sub); text-align: left; padding: 9px 11px; border-radius: 12px; font-weight: 700; font-size: 13px; cursor: pointer; display: flex; justify-content: space-between; align-items: center; transition: 0.15s ease; }
  .nav-btn:hover { background: var(--muted); color: var(--text); }
  .nav-btn.active { background: linear-gradient(135deg, rgba(42,211,155,0.20), rgba(240,180,74,0.12)); border-color: var(--mint); color: var(--text); }
  .nav-cnt { background: var(--muted); color: var(--sub); padding: 2px 7px; border-radius: 999px; font-size: 11px; font-weight: 800; }
  .main { flex: 1; padding: 20px 26px 40px; max-width: 1480px; width: 100%; overflow-x: hidden; }
  .topbar { display: flex; flex-wrap: wrap; gap: 10px; justify-content: space-between; align-items: center; margin-bottom: 18px; }
  .search { background: var(--card); border: 1px solid var(--border); color: var(--text); padding: 10px 14px; border-radius: 12px; min-width: 260px; flex: 1; max-width: 440px; outline: none; font-size: 13px; }
  .search:focus { border-color: var(--mint); }
  .btn { background: var(--muted); border: 1px solid var(--border); color: var(--text); padding: 9px 14px; border-radius: 11px; font-weight: 700; font-size: 12px; cursor: pointer; display: inline-flex; align-items: center; gap: 6px; }
  .btn:hover { filter: brightness(1.08); }
  .btn-mint { background: var(--mint); border-color: var(--mint); color: var(--mint-ink); }
  .btn-gold { background: var(--gold); border-color: var(--gold); color: #161004; }
  .btn-danger { background: rgba(255,93,115,0.16); border-color: rgba(255,93,115,0.4); color: var(--red); }
  .btn-sm { padding: 6px 10px; font-size: 11px; border-radius: 8px; }
  .kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 12px; margin-bottom: 18px; }
  .kpi { background: var(--card); border: 1px solid var(--border); border-radius: 18px; padding: 16px; box-shadow: var(--shadow); }
  .kpi-label { font-size: 10px; letter-spacing: 1.3px; text-transform: uppercase; color: var(--sub); font-weight: 800; }
  .kpi-val { font-size: 23px; font-weight: 900; margin-top: 6px; }
  .kpi-sub { font-size: 11px; color: var(--sub); margin-top: 4px; }
  .split { display: grid; grid-template-columns: 1.35fr 1fr; gap: 16px; align-items: start; }
  .card { background: var(--card); border: 1px solid var(--border); border-radius: 18px; padding: 16px; box-shadow: var(--shadow); margin-bottom: 16px; overflow-x: auto; }
  .card-head { display: flex; flex-wrap: wrap; gap: 8px; justify-content: space-between; align-items: center; margin-bottom: 12px; }
  .card-head h2 { margin: 0; font-size: 15px; font-weight: 800; }
  .grid-2 { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 12px; }
  .grid-3 { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 10px; }
  .sku-tile { background: var(--muted); border: 1px solid var(--border); border-radius: 14px; padding: 12px; display: flex; flex-direction: column; gap: 6px; cursor: pointer; transition: 0.14s; }
  .sku-tile:hover { border-color: var(--mint); transform: translateY(-1px); }
  .bank-card { border-radius: 20px; padding: 18px; background: linear-gradient(135deg, #16202C, #0D141C 62%, #1C2736); border: 1px solid rgba(240,180,74,0.45); color: #F7F9FC; position: relative; }
  .chip-emv { width: 40px; height: 28px; border-radius: 6px; background: linear-gradient(135deg, #F8D482, #C9912E); border: 1px solid rgba(255,255,255,0.4); display: inline-block; }
  .passbook-card { background: var(--card); border: 1px solid rgba(42,211,155,0.35); border-radius: 16px; padding: 16px; }
  table { width: 100%; border-collapse: collapse; font-size: 13px; }
  th { text-align: left; font-size: 10px; letter-spacing: 0.9px; text-transform: uppercase; color: var(--sub); padding: 9px 10px; border-bottom: 1px solid var(--border); }
  td { padding: 9px 10px; border-bottom: 1px solid rgba(255,255,255,0.05); vertical-align: middle; }
  body.light td { border-bottom-color: #EEF1F5; }
  tr:hover td { background: rgba(42,211,155,0.04); }
  .num { text-align: right; font-weight: 700; }
  .pill { display: inline-block; padding: 3px 9px; border-radius: 999px; font-size: 11px; font-weight: 800; }
  .pill-ok { background: rgba(42,211,155,0.16); color: var(--mint); }
  .pill-warn { background: rgba(240,180,74,0.18); color: var(--gold); }
  .pill-bad { background: rgba(255,93,115,0.18); color: var(--red); }
  .pill-info { background: rgba(88,180,255,0.18); color: var(--blue); }
  input.fld, select.fld, textarea.fld { width: 100%; background: var(--muted); border: 1px solid var(--border); color: var(--text); padding: 9px 11px; border-radius: 10px; font-size: 13px; outline: none; }
  input.fld:focus, select.fld:focus, textarea.fld:focus { border-color: var(--mint); }
  label.lbl { display: block; font-size: 11px; font-weight: 700; color: var(--sub); margin-bottom: 4px; text-transform: uppercase; letter-spacing: 0.6px; }
  .form-row { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; margin-bottom: 10px; }
  .modal-bg { position: fixed; inset: 0; background: rgba(0,0,0,0.68); display: none; align-items: center; justify-content: center; padding: 16px; z-index: 90; }
  .modal-bg.open { display: flex; }
  .modal-box { background: var(--card); border: 1px solid var(--border); border-radius: 20px; padding: 20px; width: 100%; max-width: 620px; max-height: 90vh; overflow-y: auto; box-shadow: var(--shadow); }
  .toast { position: fixed; bottom: 20px; right: 20px; background: var(--mint); color: var(--mint-ink); padding: 11px 16px; border-radius: 12px; font-weight: 800; font-size: 13px; z-index: 120; display: none; box-shadow: var(--shadow); }
  @media (max-width: 980px) {
    body { flex-direction: column; }
    .sidebar { width: 100%; height: auto; position: static; flex-direction: row; overflow-x: auto; padding: 10px; align-items: center; }
    .brand, .nav-group { display: none; }
    .split { grid-template-columns: 1fr; }
  }
  @media print {
    .sidebar, .topbar, .no-print, .modal-bg, .toast { display: none !important; }
    body { background: #fff !important; color: #000 !important; display: block; }
    .main { padding: 0; max-width: 100%; }
    .card, .kpi { border: 1px solid #ccc; box-shadow: none; background: #fff !important; color: #000 !important; }
  }
</style>
</head>
<body>
<aside class="sidebar">
  <div class="brand">
    <div class="brand-tag">VYAPARFLOW DESKTOP</div>
    <h1 id="shopTitle">VyaparFlow</h1>
    <small id="metaInfo">Loading workspace...</small>
  </div>
  <div class="nav-group">Command</div>
  <button class="nav-btn active" onclick="switchTab('overview', this)">Overview & Chart</button>
  <button class="nav-btn" onclick="switchTab('pos', this)">New Sale / Purchase Bill</button>
  <button class="nav-btn" onclick="switchTab('bills', this)">Bills History <span class="nav-cnt" id="cntBills">0</span></button>
  <div class="nav-group">Inventory & Parties</div>
  <button class="nav-btn" onclick="switchTab('stock', this)">Stock Inventory <span class="nav-cnt" id="cntStock">0</span></button>
  <button class="nav-btn" onclick="switchTab('khata', this)">Customers & Suppliers <span class="nav-cnt" id="cntKhata">0</span></button>
  <button class="nav-btn" onclick="switchTab('exchange', this)">B2B Stock Exchange <span class="nav-cnt" id="cntEx">0</span></button>
  <button class="nav-btn" onclick="switchTab('returns', this)">Return Notes <span class="nav-cnt" id="cntRet">0</span></button>
  <div class="nav-group">Finance & Team</div>
  <button class="nav-btn" onclick="switchTab('cashbook', this)">Cashbook (Galla)</button>
  <button class="nav-btn" onclick="switchTab('upi', this)">Custom UPI QR & Logs <span class="nav-cnt" id="cntUpi">0</span></button>
  <button class="nav-btn" onclick="switchTab('vault', this)">Bank, Cards & Papers</button>
  <button class="nav-btn" onclick="switchTab('staff', this)">Staff & Payroll <span class="nav-cnt" id="cntStaff">0</span></button>
  <button class="nav-btn" onclick="switchTab('reports', this)">Reports, Backup & Sync</button>
</aside>

<main class="main">
  <div class="topbar">
    <input id="searchBox" class="search" placeholder="Search items, #code, bills, parties, UTR..." oninput="renderActive()" />
    <div style="display:flex;gap:8px;flex-wrap:wrap;" class="no-print">
      <button class="btn" onclick="toggleTheme()">Theme</button>
      <button class="btn btn-mint" onclick="openPosQuick('SALE')">+ New Sale</button>
      <button class="btn" onclick="openPosQuick('PURCHASE')">+ Purchase</button>
      <button class="btn btn-gold" onclick="exportWorkspaceJson()">Backup JSON</button>
      <button class="btn" onclick="window.print()">Print</button>
    </div>
  </div>
  <div id="content"></div>
</main>

<div id="modalBg" class="modal-bg" onclick="if(event.target===this) closeModal()">
  <div class="modal-box" id="modalBox"></div>
</div>
<div id="toast" class="toast"></div>

<script id="snapshot-data" type="application/json">"""

    private const val HTML_TEMPLATE_SUFFIX = """</script>
<script>
const SNAPSHOT = JSON.parse(document.getElementById('snapshot-data').textContent);
const STORE_KEY = 'vyaparflow_desktop_v2_' + (SNAPSHOT.profile.shopCode || SNAPSHOT.firebase.workspaceUid || 'default');
const cloneObj = x => JSON.parse(JSON.stringify(x));
let DATA = loadWorkspace();
let ACTIVE_TAB = 'overview';
let VAULT_UNLOCKED = !(SNAPSHOT.profile && SNAPSHOT.profile.bossPin);
let POS_TYPE = 'SALE';
let POS_CART = [];
let POS_PARTY_ID = '';
let POS_PAY_MODE = 'CASH';
let POS_PAID_TEXT = '';
let KHATA_FILTER = 'CUSTOMER';

function loadWorkspace() {
  try {
    const raw = localStorage.getItem(STORE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (parsed && Array.isArray(parsed.products)) return parsed;
    }
  } catch (e) {}
  return cloneObj(SNAPSHOT);
}
function saveWorkspace() {
  try { localStorage.setItem(STORE_KEY, JSON.stringify(DATA)); } catch (e) {}
  updateBadges();
}
function resetToPhoneSnapshot() {
  if (!confirm('Reset desktop edits back to the exported phone snapshot?')) return;
  localStorage.removeItem(STORE_KEY);
  DATA = cloneObj(SNAPSHOT);
  POS_CART = [];
  saveWorkspace();
  toast('Restored phone snapshot');
  renderActive();
}
function toast(msg) {
  const el = document.getElementById('toast');
  el.textContent = msg;
  el.style.display = 'block';
  clearTimeout(window._toastTimer);
  window._toastTimer = setTimeout(() => { el.style.display = 'none'; }, 2600);
}
function toggleTheme() {
  document.body.classList.toggle('light');
}
function inr(n) {
  const num = Number(n || 0);
  const abs = Math.abs(num);
  return (num < 0 ? '-₹' : '₹') + abs.toLocaleString('en-IN', { minimumFractionDigits: abs % 1 === 0 ? 0 : 2, maximumFractionDigits: 2 });
}
function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
}
function fmtTime(ms) {
  if (!ms) return '—';
  return new Date(ms).toLocaleString('en-IN', { day:'2-digit', month:'short', hour:'2-digit', minute:'2-digit' });
}
function fmtDate(ms) {
  if (!ms) return '—';
  return new Date(ms).toLocaleDateString('en-IN', { day:'2-digit', month:'short', year:'numeric' });
}
function openModal(html) {
  document.getElementById('modalBox').innerHTML = html;
  document.getElementById('modalBg').classList.add('open');
}
function closeModal() {
  document.getElementById('modalBg').classList.remove('open');
}
function updateBadges() {
  document.getElementById('shopTitle').textContent = DATA.profile.businessName || 'VyaparFlow';
  document.getElementById('metaInfo').textContent = 'Shop ' + (DATA.profile.shopCode || '—') + ' • ' + DATA.generatedAtLabel;
  document.getElementById('cntBills').textContent = (DATA.transactions || []).length;
  document.getElementById('cntStock').textContent = (DATA.products || []).length;
  document.getElementById('cntKhata').textContent = (DATA.parties || []).length;
  document.getElementById('cntEx').textContent = (DATA.stockExchanges || []).length;
  document.getElementById('cntRet').textContent = (DATA.returnNotes || []).length;
  document.getElementById('cntUpi').textContent = (DATA.paymentCollections || []).length;
  document.getElementById('cntStaff').textContent = (DATA.staff || []).length;
}
function switchTab(tab, el) {
  ACTIVE_TAB = tab;
  document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
  if (el) el.classList.add('active');
  renderActive();
}
function openPosQuick(type) {
  POS_TYPE = type;
  POS_PARTY_ID = '';
  const nav = Array.from(document.querySelectorAll('.nav-btn')).find(b => b.textContent.includes('New Sale'));
  switchTab('pos', nav);
}

/* ==================== PURE-JS SCANNABLE QR MATRIX GENERATOR (ISO-18004 EC-M) ==================== */
const QR_RS_EXP = new Uint8Array(512), QR_RS_LOG = new Uint8Array(256);
(function initGf() {
  let x = 1;
  for (let i = 0; i < 255; i++) {
    QR_RS_EXP[i] = x; QR_RS_LOG[x] = i;
    x <<= 1; if (x & 256) x ^= 0x11d;
  }
  for (let i = 255; i < 512; i++) QR_RS_EXP[i] = QR_RS_EXP[i - 255];
})();
function qrPolyMul(a, b) {
  const res = new Uint8Array(a.length + b.length - 1);
  for (let i = 0; i < a.length; i++) for (let j = 0; j < b.length; j++)
    res[i + j] ^= QR_RS_EXP[QR_RS_LOG[a[i]] + QR_RS_LOG[b[j]]];
  return res;
}
function qrRsEc(data, ecLen) {
  let gen = new Uint8Array([1]);
  for (let i = 0; i < ecLen; i++) gen = qrPolyMul(gen, new Uint8Array([1, QR_RS_EXP[i]]));
  const msg = new Uint8Array(data.length + ecLen);
  msg.set(data);
  for (let i = 0; i < data.length; i++) {
    const coef = msg[i];
    if (coef) for (let j = 0; j < gen.length; j++) msg[i + j] ^= QR_RS_EXP[QR_RS_LOG[gen[j]] + QR_RS_LOG[coef]];
  }
  return msg.slice(data.length);
}
// Spec table for Version 1..6 EC Level M: [totalDataCodewords, ecPerBlock, blocks]
const QR_VER_M = [null, [16,10,1], [28,16,1], [44,26,1], [64,18,2], [86,24,2], [108,16,4]];
const QR_ALIGN = [null, [], [18], [22], [26], [30], [34]];
function makeQrMatrix(text) {
  const bytes = new TextEncoder().encode(text);
  let ver = 1;
  while (ver <= 6 && bytes.length + 2 > QR_VER_M[ver][0]) ver++;
  if (ver > 6) return null;
  const [dataCap, ecPerBlk, blkCount] = QR_VER_M[ver];
  const bits = [];
  const pushBits = (val, n) => { for (let i = n - 1; i >= 0; i--) bits.push((val >> i) & 1); };
  pushBits(0b0100, 4); pushBits(bytes.length, 8);
  for (const b of bytes) pushBits(b, 8);
  for (let i = 0; i < 4 && bits.length < dataCap * 8; i++) bits.push(0);
  while (bits.length % 8 !== 0) bits.push(0);
  const cw = [];
  for (let i = 0; i < bits.length; i += 8) {
    let v = 0; for (let j = 0; j < 8; j++) v = (v << 1) | bits[i + j];
    cw.push(v);
  }
  for (let p = 0; cw.length < dataCap; p++) cw.push(p % 2 === 0 ? 0xEC : 0x11);
  const blkLen = Math.floor(dataCap / blkCount);
  const dBlocks = [], eBlocks = [];
  for (let b = 0; b < blkCount; b++) {
    const slice = new Uint8Array(cw.slice(b * blkLen, (b + 1) * blkLen));
    dBlocks.push(slice); eBlocks.push(qrRsEc(slice, ecPerBlk));
  }
  const allBits = [];
  for (let i = 0; i < blkLen; i++) for (let b = 0; b < blkCount; b++) pushBitsTo(allBits, dBlocks[b][i], 8);
  for (let i = 0; i < ecPerBlk; i++) for (let b = 0; b < blkCount; b++) pushBitsTo(allBits, eBlocks[b][i], 8);
  function pushBitsTo(arr, val, n) { for (let i = n - 1; i >= 0; i--) arr.push((val >> i) & 1); }

  const size = ver * 4 + 17;
  const mat = Array.from({length: size}, () => Array(size).fill(-1));
  const res = Array.from({length: size}, () => Array(size).fill(false));
  const setMod = (r, c, v) => { if (r>=0&&c>=0&&r<size&&c<size) { mat[r][c] = v ? 1 : 0; res[r][c] = true; } };
  const drawFinder = (r0, c0) => {
    for (let dr = -1; dr <= 7; dr++) for (let dc = -1; dc <= 7; dc++) {
      const r = r0 + dr, c = c0 + dc;
      if (r < 0 || c < 0 || r >= size || c >= size) continue;
      const inB = dr >= 0 && dr <= 6 && dc >= 0 && dc <= 6;
      const v = inB && (dr === 0 || dr === 6 || dc === 0 || dc === 6 || (dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4));
      setMod(r, c, v);
    }
  };
  drawFinder(0, 0); drawFinder(0, size - 7); drawFinder(size - 7, 0);
  for (const pos of QR_ALIGN[ver]) {
    const pts = [6, pos];
    for (const r0 of pts) for (const c0 of pts) {
      if (res[r0][c0]) continue;
      for (let dr = -2; dr <= 2; dr++) for (let dc = -2; dc <= 2; dc++)
        setMod(r0 + dr, c0 + dc, Math.abs(dr) === 2 || Math.abs(dc) === 2 || (dr === 0 && dc === 0));
    }
  }
  for (let i = 8; i < size - 8; i++) {
    if (!res[6][i]) setMod(6, i, i % 2 === 0);
    if (!res[i][6]) setMod(i, 6, i % 2 === 0);
  }
  setMod(size - 8, 8, 1);
  // Reserve format info & place data with mask 0 ((r+c)%2 === 0)
  for (let i = 0; i < 9; i++) { if (i !== 6) { res[8][i] = true; res[i][8] = true; } }
  for (let i = 0; i < 8; i++) { res[8][size - 1 - i] = true; if (i < 7) res[size - 1 - i][8] = true; }
  let bi = 0, up = true;
  for (let col = size - 1; col > 0; col -= 2) {
    if (col === 6) col--;
    for (let step = 0; step < size; step++) {
      const r = up ? (size - 1 - step) : step;
      for (let dc = 0; dc < 2; dc++) {
        const c = col - dc;
        if (res[r][c]) continue;
        let bit = bi < allBits.length ? allBits[bi++] : 0;
        if ((r + c) % 2 === 0) bit ^= 1;
        mat[r][c] = bit;
      }
    }
    up = !up;
  }
  // Format bits for EC=M (00), Mask=0 (000) -> 0x5412 (MSB 14 down to LSB 0)
  const fmt = 0x5412;
  for (let i = 0; i < 6; i++) { const b = (fmt >> (14 - i)) & 1; mat[8][i] = b; mat[size - 1 - i][8] = b; }
  mat[8][7] = (fmt >> 8) & 1; mat[8][8] = (fmt >> 7) & 1; mat[7][8] = (fmt >> 6) & 1;
  mat[size - 7][8] = (fmt >> 8) & 1;
  for (let i = 0; i < 8; i++) { const b = (fmt >> (7 - i)) & 1; if (i > 0) mat[8][size - 8 + i] = b; if (i >= 2) mat[7 - i][8] = b; }
  return mat;
}
function renderQrSvg(upiUri, px = 190) {
  const mat = makeQrMatrix(upiUri);
  if (!mat) return '<div style="padding:16px;background:#fff;color:#000;border-radius:12px;">URI too long for compact QR</div>';
  const n = mat.length, pad = 2, total = n + pad * 2;
  let rects = '';
  for (let r = 0; r < n; r++) for (let c = 0; c < n; c++) if (mat[r][c] === 1)
    rects += '<rect x="' + (c + pad) + '" y="' + (r + pad) + '" width="1" height="1" fill="#0E1116"/>';
  return '<svg width="' + px + '" height="' + px + '" viewBox="0 0 ' + total + ' ' + total + '" style="background:#FFFFFF;border-radius:14px;padding:6px;display:block;margin:auto;">' + rects + '</svg>';
}
function buildUpiUri(amount, note) {
  const pa = (DATA.profile.upiId || 'shop@upi').trim();
  const pn = (DATA.profile.businessName || 'VyaparFlow').trim();
  const am = Number(amount || 0).toFixed(2);
  let uri = 'upi://pay?pa=' + encodeURIComponent(pa) + '&pn=' + encodeURIComponent(pn) + '&cu=INR';
  if (Number(amount) > 0) uri += '&am=' + am;
  if (note) uri += '&tn=' + encodeURIComponent(note);
  return uri;
}

/* ==================== OVERVIEW & 7-DAY SVG CHART ==================== */
function render7DaySvgChart() {
  const days = [];
  for (let i = 6; i >= 0; i--) {
    const d = new Date(); d.setHours(0,0,0,0); d.setDate(d.getDate() - i);
    const start = d.getTime(), end = start + 86400000;
    const label = d.toLocaleDateString('en-IN', { day:'2-digit', month:'short' });
    const dayTx = DATA.transactions.filter(t => t.dateMs >= start && t.dateMs < end);
    const s = dayTx.filter(t => t.type === 'SALE').reduce((a,b) => a + (b.totalAmount||0), 0);
    const p = dayTx.filter(t => t.type === 'PURCHASE').reduce((a,b) => a + (b.totalAmount||0), 0);
    const pr = dayTx.filter(t => t.type === 'SALE').reduce((a,b) => a + (b.totalProfit||0), 0);
    days.push({ label, s, p, pr });
  }
  const maxVal = Math.max(1000, ...days.flatMap(d => [d.s, d.p]));
  const w = 720, h = 210, padL = 46, padB = 28, padT = 16, cw = (w - padL - 16) / 7;
  let bars = '', pts = [];
  days.forEach((d, i) => {
    const x0 = padL + i * cw + 12;
    const bhS = ((d.s / maxVal) * (h - padB - padT));
    const bhP = ((d.p / maxVal) * (h - padB - padT));
    const yS = h - padB - bhS, yP = h - padB - bhP;
    bars += '<rect x="' + x0 + '" y="' + yS + '" width="18" height="' + Math.max(2, bhS) + '" rx="5" fill="var(--mint)"/>';
    bars += '<rect x="' + (x0 + 22) + '" y="' + yP + '" width="18" height="' + Math.max(2, bhP) + '" rx="5" fill="var(--blue)"/>';
    bars += '<text x="' + (x0 + 20) + '" y="' + (h - 8) + '" font-size="11" fill="var(--sub)" text-anchor="middle">' + esc(d.label) + '</text>';
    const yPr = h - padB - ((Math.max(0, d.pr) / maxVal) * (h - padB - padT));
    pts.push((x0 + 20) + ',' + yPr);
  });
  const grid = [0, 0.5, 1].map(f => {
    const y = h - padB - f * (h - padB - padT);
    const lbl = Math.round(maxVal * f / 1000) + 'k';
    return '<line x1="' + padL + '" y1="' + y + '" x2="' + (w - 10) + '" y2="' + y + '" stroke="var(--border)" stroke-dasharray="4 4"/>' +
           '<text x="' + (padL - 8) + '" y="' + (y + 4) + '" font-size="10" fill="var(--sub)" text-anchor="end">₹' + lbl + '</text>';
  }).join('');
  return '<svg viewBox="0 0 ' + w + ' ' + h + '" style="width:100%;height:auto;display:block;">' + grid + bars +
    '<polyline fill="none" stroke="var(--gold)" stroke-width="2.5" points="' + pts.join(' ') + '"/>' +
    pts.map(pt => '<circle cx="' + pt.split(',')[0] + '" cy="' + pt.split(',')[1] + '" r="4" fill="var(--gold)"/>').join('') +
    '</svg>';
}

function renderOverview(root) {
  const sales = DATA.transactions.filter(t => t.type === 'SALE');
  const totalSales = sales.reduce((a,b) => a + (b.totalAmount||0), 0);
  const totalProfit = sales.reduce((a,b) => a + (b.totalProfit||0), 0);
  const margin = totalSales > 0 ? ((totalProfit / totalSales) * 100).toFixed(1) : '0.0';
  const galla = DATA.cashbook.reduce((a,c) => a + (c.type === 'IN' ? (c.amount||0) : -(c.amount||0)), 0);
  const udhar = DATA.parties.filter(p => p.partyType === 'CUSTOMER' && p.balance > 0).reduce((a,p) => a + p.balance, 0);
  const dena = DATA.parties.filter(p => p.partyType === 'SUPPLIER' && p.balance < 0).reduce((a,p) => a + Math.abs(p.balance), 0);
  const stockVal = DATA.products.reduce((a,p) => a + Math.max(0, (p.stockTotalPieces||0) * (p.cp1||0)), 0);
  const lowItems = DATA.products.filter(p => p.stockTotalPieces <= p.lowStockThresholdPieces);

  root.innerHTML =
    '<div class="kpi-grid">' +
      kpiCard('Gross Sales', inr(totalSales), sales.length + ' sale bills', 'var(--mint)') +
      kpiCard('Net Profit (' + margin + '%)', inr(totalProfit), 'Margin earned', 'var(--gold)') +
      kpiCard('Cashbook (Galla)', inr(galla), DATA.cashbook.length + ' entries', 'var(--blue)') +
      kpiCard('Udhar / Dena Baaki', inr(udhar), 'Payable: ' + inr(dena), 'var(--coral)') +
      kpiCard('Stock Valuation', inr(stockVal), lowItems.length + ' low-stock SKUs', 'var(--text)') +
    '</div>' +
    '<div class="split">' +
      '<div class="card"><div class="card-head"><h2>7-Day Sales, Purchase & Profit Pulse</h2><div style="font-size:11px;color:var(--sub);"><span style="color:var(--mint);">● Sales</span> &nbsp; <span style="color:var(--blue);">● Purchase</span> &nbsp; <span style="color:var(--gold);">● Profit</span></div></div>' + render7DaySvgChart() + '</div>' +
      '<div class="card"><div class="card-head"><h2>Low Stock Restock (' + lowItems.length + ')</h2><button class="btn btn-sm" onclick="switchTab(\'stock\')">Manage</button></div>' +
        (lowItems.length ? '<table><thead><tr><th>Item</th><th class="num">Stock</th><th class="num">Alert</th></tr></thead><tbody>' +
          lowItems.slice(0, 7).map(p => '<tr><td><b>#' + esc(p.itemCode) + ' ' + esc(p.name) + '</b></td><td class="num" style="color:var(--red)">' + esc(p.stockTotalPieces) + ' ' + esc(p.unit1Name) + '</td><td class="num">' + esc(p.lowStockThresholdPieces) + '</td></tr>').join('') +
          '</tbody></table>' : '<p style="color:var(--mint);font-weight:700;">All SKUs are healthy.</p>') +
      '</div>' +
    '</div>' +
    '<div class="card"><div class="card-head"><h2>Recent Bills</h2><button class="btn btn-sm btn-mint" onclick="openPosQuick(\'SALE\')">+ Create Sale Bill</button></div>' + renderBillsTable(DATA.transactions.slice(0, 12)) + '</div>';
}

/* ==================== INTERACTIVE POS BILLING ==================== */
function renderPos(root, q) {
  const isSale = POS_TYPE === 'SALE';
  const parties = DATA.parties.filter(p => p.partyType === (isSale ? 'CUSTOMER' : 'SUPPLIER'));
  const skus = DATA.products.filter(p => !q || (p.name + ' #' + p.itemCode + ' ' + (p.barcode||'')).toLowerCase().includes(q));
  const cartTotal = POS_CART.reduce((a, l) => a + l.qty * l.rate, 0);
  const upiUri = DATA.profile.upiId ? buildUpiUri(cartTotal, POS_TYPE + ' POS Bill') : '';

  root.innerHTML =
    '<div class="card" style="padding:12px 16px;display:flex;flex-wrap:wrap;gap:10px;align-items:center;justify-content:space-between;">' +
      '<div style="display:flex;gap:8px;">' +
        '<button class="btn ' + (isSale ? 'btn-mint' : '') + '" onclick="POS_TYPE=\'SALE\';POS_PARTY_ID=\'\';renderActive()">SALE INVOICE</button>' +
        '<button class="btn ' + (!isSale ? 'btn-gold' : '') + '" onclick="POS_TYPE=\'PURCHASE\';POS_PARTY_ID=\'\';renderActive()">PURCHASE BILL</button>' +
      '</div>' +
      '<div style="display:flex;gap:8px;align-items:center;min-width:260px;flex:1;max-width:420px;">' +
        '<select class="fld" onchange="POS_PARTY_ID=this.value">' +
          '<option value="">' + (isSale ? 'Walk-in Cash Customer' : 'Select Supplier...') + '</option>' +
          parties.map(p => '<option value="' + esc(p.id) + '" ' + (POS_PARTY_ID === p.id ? 'selected' : '') + '>' + esc(p.name) + ' (' + inr(p.balance) + ')</option>').join('') +
        '</select>' +
      '</div>' +
    '</div>' +
    '<div class="split">' +
      '<div class="card"><div class="card-head"><h2>Product Catalog (' + skus.length + ')</h2><button class="btn btn-sm" onclick="openProductModal()">+ New SKU</button></div>' +
        '<div class="grid-3">' +
        skus.slice(0, 36).map(p => {
          const rate = isSale ? (p.sp1 || 0) : (p.cp1 || 0);
          const inCart = POS_CART.find(l => l.productId === p.id);
          return '<div class="sku-tile" onclick="addToPosCart(\'' + esc(p.id) + '\')">' +
            '<div style="display:flex;justify-content:space-between;align-items:center;"><span class="pill pill-info">#' + esc(p.itemCode) + '</span>' +
            (inCart ? '<span class="pill pill-ok">' + inCart.qty + ' in bill</span>' : '<span style="font-size:11px;color:var(--sub)">' + esc(p.stockTotalPieces) + ' ' + esc(p.unit1Name) + '</span>') +
            '</div><b>' + esc(p.name) + '</b><div class="mono" style="color:var(--mint);font-weight:800;">' + inr(rate) + ' / ' + esc(p.unit1Name) + '</div></div>';
        }).join('') +
        '</div></div>' +
      '<div class="card"><div class="card-head"><h2>Bill Cart (' + POS_CART.length + ')</h2>' +
        (POS_CART.length ? '<button class="btn btn-sm btn-danger" onclick="POS_CART=[];renderActive()">Clear</button>' : '') + '</div>' +
        (!POS_CART.length ? '<p style="color:var(--sub)">Click any item on the left to add it to this bill.</p>' :
          POS_CART.map((l, idx) => {
            const p = DATA.products.find(x => x.id === l.productId);
            const lvlOpts = [];
            if (p) {
              lvlOpts.push({ lvl:1, name: p.unit1Name, pcs: 1, rate: isSale ? p.sp1 : p.cp1 });
              if ((p.unitLevels||1) >= 2) lvlOpts.push({ lvl:2, name: p.unit2Name, pcs: p.unit1PerUnit2||1, rate: isSale ? (p.sp2||p.sp1*(p.unit1PerUnit2||1)) : (p.cp2||p.cp1*(p.unit1PerUnit2||1)) });
              if ((p.unitLevels||1) >= 3) { const p3 = (p.unit1PerUnit2||1)*(p.unit2PerUnit3||1); lvlOpts.push({ lvl:3, name: p.unit3Name, pcs: p3, rate: isSale ? (p.sp3||p.sp1*p3) : (p.cp3||p.cp1*p3) }); }
            }
            return '<div style="padding:10px;background:var(--muted);border-radius:12px;margin-bottom:8px;">' +
              '<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;"><b>' + esc(l.name) + '</b><button class="btn btn-sm btn-danger" onclick="POS_CART.splice(' + idx + ',1);renderActive()">×</button></div>' +
              '<div style="display:grid;grid-template-columns:1fr 80px 95px;gap:6px;align-items:center;">' +
                '<select class="fld" onchange="changePosLevel(' + idx + ', this.value)">' + lvlOpts.map(o => '<option value="' + o.lvl + '|' + o.pcs + '|' + o.rate + '|' + esc(o.name) + '" ' + (o.lvl === l.unitLevel ? 'selected' : '') + '>' + esc(o.name) + ' (' + o.pcs + ')</option>').join('') + '</select>' +
                '<input type="number" min="1" class="fld mono" value="' + l.qty + '" onchange="POS_CART[' + idx + '].qty=Math.max(1,Number(this.value));renderActive()"/>' +
                '<input type="number" step="0.01" class="fld mono" value="' + l.rate + '" onchange="POS_CART[' + idx + '].rate=Math.max(0,Number(this.value));renderActive()"/>' +
              '</div><div style="text-align:right;margin-top:5px;font-weight:800;color:var(--mint);" class="mono">' + inr(l.qty * l.rate) + '</div></div>';
          }).join('') +
          '<hr style="border-color:var(--border);margin:12px 0;"/>' +
          '<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;"><span style="color:var(--sub);font-weight:700;">BILL TOTAL</span><span class="mono" style="font-size:22px;font-weight:900;color:var(--mint);">' + inr(cartTotal) + '</span></div>' +
          '<div class="form-row">' +
            '<div><label class="lbl">Payment Mode</label><select class="fld" onchange="POS_PAY_MODE=this.value;renderActive()"><option ' + (POS_PAY_MODE==='CASH'?'selected':'') + '>CASH</option><option ' + (POS_PAY_MODE==='UPI'?'selected':'') + '>UPI</option><option ' + (POS_PAY_MODE==='CHEQUE'?'selected':'') + '>CHEQUE</option><option ' + (POS_PAY_MODE==='UDHAR'?'selected':'') + '>UDHAR</option></select></div>' +
            '<div><label class="lbl">Paid Amount</label><input class="fld mono" type="number" placeholder="' + cartTotal + '" value="' + esc(POS_PAID_TEXT) + '" oninput="POS_PAID_TEXT=this.value"/></div>' +
          '</div>' +
          (POS_PAY_MODE === 'UPI' && upiUri ? '<div style="text-align:center;margin:10px 0;">' + renderQrSvg(upiUri, 150) + '<small style="color:var(--sub);display:block;margin-top:4px;">Scan UPI QR • ' + esc(DATA.profile.upiId) + '</small></div>' : '') +
          '<button class="btn btn-mint" style="width:100%;justify-content:center;padding:12px;" onclick="savePosBill()">Save & Print ' + (isSale ? 'Sale Invoice' : 'Purchase Bill') + '</button>'
        ) +
      '</div>' +
    '</div>';
}
function addToPosCart(productId) {
  const p = DATA.products.find(x => x.id === productId);
  if (!p) return;
  const ex = POS_CART.find(l => l.productId === productId && l.unitLevel === 1);
  if (ex) { ex.qty += 1; } else {
    POS_CART.push({
      productId: p.id, itemCode: p.itemCode, name: p.name, unitLevel: 1,
      unitName: p.unit1Name || 'Pc', piecesPerUnit: 1, qty: 1,
      rate: POS_TYPE === 'SALE' ? (p.sp1 || 0) : (p.cp1 || 0), costRate: p.cp1 || 0, mrp: p.mrp1 || 0
    });
  }
  renderActive();
}
function changePosLevel(idx, packed) {
  const [lvl, pcs, rate, name] = packed.split('|');
  const l = POS_CART[idx];
  l.unitLevel = Number(lvl); l.piecesPerUnit = Number(pcs); l.rate = Number(rate); l.unitName = name;
  renderActive();
}
function savePosBill() {
  if (!POS_CART.length) return;
  const total = POS_CART.reduce((a,l) => a + l.qty * l.rate, 0);
  const paid = POS_PAY_MODE === 'UDHAR' ? 0 : (POS_PAID_TEXT !== '' ? Math.min(total, Number(POS_PAID_TEXT)) : total);
  const udhar = Math.max(0, total - paid);
  const isSale = POS_TYPE === 'SALE';
  const party = DATA.parties.find(p => p.id === POS_PARTY_ID);
  const count = DATA.transactions.filter(t => t.type === POS_TYPE).length + 1;
  const billNo = (isSale ? 'INV-' : 'PUR-') + String(count).padStart(4, '0');
  let profit = 0;
  POS_CART.forEach(l => {
    const p = DATA.products.find(x => x.id === l.productId);
    const pcsDelta = l.qty * l.piecesPerUnit;
    if (p) {
      p.stockTotalPieces = Math.max(0, (p.stockTotalPieces || 0) + (isSale ? -pcsDelta : pcsDelta));
      if (isSale) { p.totalSoldPieces = (p.totalSoldPieces || 0) + pcsDelta; profit += (l.rate - (p.cp1 || 0) * l.piecesPerUnit) * l.qty; }
    }
  });
  if (party) {
    party.balance = (party.balance || 0) + (isSale ? udhar : -udhar);
  }
  if (paid > 0) {
    DATA.cashbook.unshift({
      id: 'cb_' + Date.now(), type: isSale ? 'IN' : 'OUT', amount: paid,
      mode: POS_PAY_MODE === 'CASH' ? 'CASH' : 'BANK', category: POS_TYPE,
      description: billNo + ' • ' + (party ? party.name : 'Walk-in Cash'), staffName: 'Desktop', createdAtMs: Date.now()
    });
    if (POS_PAY_MODE === 'UPI') {
      DATA.paymentCollections.unshift({
        id: 'upi_' + Date.now(), billNumber: billNo, partyName: party ? party.name : 'Walk-in Cash',
        amount: paid, sourceApp: 'Desktop QR', verificationMode: 'DESKTOP_POS', referenceNote: 'Counter QR', collectedAtMs: Date.now()
      });
    }
  }
  const tx = {
    id: 'tx_' + Date.now(), type: POS_TYPE, billNumber: billNo, dateMs: Date.now(),
    partyId: party ? party.id : '', partyName: party ? party.name : (isSale ? 'Walk-in Cash' : 'Cash Supplier'),
    paymentMode: POS_PAY_MODE, paymentStatus: udhar > 0.5 ? (paid > 0 ? 'PARTIAL' : 'PENDING') : 'PAID',
    totalAmount: total, paidAmount: paid, udharAmount: udhar, totalProfit: isSale ? profit : 0,
    staffName: 'Desktop', itemsSummary: POS_CART.map(l => l.name + ' x' + l.qty + ' ' + l.unitName).join(', '),
    lineItemsJson: JSON.stringify(POS_CART.map(l => ({ productId: l.productId, itemCode: l.itemCode, productName: l.name, unitLevel: l.unitLevel, unitName: l.unitName, quantity: l.qty, piecesPerUnit: l.piecesPerUnit, rate: l.rate, lineTotal: l.qty * l.rate })))
  };
  DATA.transactions.unshift(tx);
  POS_CART = []; POS_PAID_TEXT = '';
  saveWorkspace();
  toast(billNo + ' saved!');
  openBillModal(tx.id);
  renderActive();
}

/* ==================== BILLS HISTORY & THERMAL PRINT MODAL ==================== */
function renderBillsTable(list) {
  if (!list.length) return '<p style="color:var(--sub)">No bills found.</p>';
  return '<table><thead><tr><th>Bill #</th><th>Type</th><th>Date</th><th>Party</th><th>Mode</th><th>Status</th><th class="num">Total</th><th class="num">Due</th><th>Action</th></tr></thead><tbody>' +
    list.map(t => '<tr><td><b>' + esc(t.billNumber) + '</b></td><td><span class="pill ' + (t.type==='SALE'?'pill-ok':'pill-info') + '">' + esc(t.type) + '</span></td><td>' + fmtTime(t.dateMs) + '</td><td>' + esc(t.partyName) + '</td><td>' + esc(t.paymentMode) + '</td><td><span class="pill ' + (t.paymentStatus==='PAID'?'pill-ok':'pill-warn') + '">' + esc(t.paymentStatus) + '</span></td><td class="num mono">' + inr(t.totalAmount) + '</td><td class="num mono" style="color:var(--coral)">' + inr(t.udharAmount) + '</td><td><button class="btn btn-sm" onclick="openBillModal(\'' + esc(t.id) + '\')">View / Print</button></td></tr>').join('') +
    '</tbody></table>';
}
function openBillModal(id) {
  const t = DATA.transactions.find(x => x.id === id);
  if (!t) return;
  let lines = [];
  try { lines = JSON.parse(t.lineItemsJson || '[]'); } catch(e) {}
  openModal(
    '<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;"><h3>' + esc(t.billNumber) + ' • ' + esc(t.type) + '</h3><button class="btn btn-sm" onclick="closeModal()">Close</button></div>' +
    '<div style="background:#fff;color:#111;padding:16px;border-radius:12px;font-family:monospace;font-size:12px;">' +
      '<div style="text-align:center;border-bottom:1px dashed #999;padding-bottom:8px;margin-bottom:8px;"><b style="font-size:15px;">' + esc(DATA.profile.businessName) + '</b><br>' + esc(DATA.profile.businessAddress||'') + (DATA.profile.gstNumber ? '<br>GSTIN: ' + esc(DATA.profile.gstNumber) : '') + '</div>' +
      '<div>Party: <b>' + esc(t.partyName) + '</b><br>Date: ' + fmtTime(t.dateMs) + ' • Mode: ' + esc(t.paymentMode) + '</div>' +
      '<hr style="border:none;border-top:1px dashed #999;margin:8px 0;"/>' +
      (lines.length ? lines.map(l => '<div style="display:flex;justify-content:space-between;margin:4px 0;"><span>' + esc(l.productName) + ' (' + l.quantity + ' ' + esc(l.unitName) + ' @ ' + inr(l.rate) + ')</span><b>' + inr(l.lineTotal) + '</b></div>').join('') : '<div>' + esc(t.itemsSummary) + '</div>') +
      '<hr style="border:none;border-top:1px dashed #999;margin:8px 0;"/>' +
      '<div style="display:flex;justify-content:space-between;font-size:14px;"><b>TOTAL</b><b>' + inr(t.totalAmount) + '</b></div>' +
      '<div style="display:flex;justify-content:space-between;"><span>Paid</span><span>' + inr(t.paidAmount) + '</span></div>' +
      (t.udharAmount > 0.5 ? '<div style="display:flex;justify-content:space-between;color:#c00;"><b>Balance Due</b><b>' + inr(t.udharAmount) + '</b></div>' : '') +
    '</div>' +
    '<div style="display:flex;gap:8px;margin-top:12px;">' +
      '<button class="btn btn-mint" onclick="window.print()">Print Receipt</button>' +
      (t.udharAmount > 0.5 ? '<button class="btn btn-gold" onclick="settleBill(\'' + esc(t.id) + '\')">Mark Full Paid</button>' : '') +
    '</div>'
  );
}
function settleBill(id) {
  const t = DATA.transactions.find(x => x.id === id);
  if (!t || t.udharAmount <= 0) return;
  const due = t.udharAmount;
  t.paidAmount = (t.paidAmount||0) + due; t.udharAmount = 0; t.paymentStatus = 'PAID';
  const party = DATA.parties.find(p => p.id === t.partyId || p.name === t.partyName);
  if (party) party.balance = (party.balance||0) + (t.type === 'SALE' ? -due : due);
  DATA.cashbook.unshift({ id:'cb_'+Date.now(), type: t.type==='SALE'?'IN':'OUT', amount: due, mode:'CASH', category:'SETTLEMENT', description:'Settled ' + t.billNumber, staffName:'Desktop', createdAtMs: Date.now() });
  saveWorkspace(); closeModal(); toast('Bill marked PAID'); renderActive();
}

/* ==================== STOCK INVENTORY & CRUD ==================== */
function renderStock(root, q) {
  const list = DATA.products.filter(p => !q || (p.name + ' #' + p.itemCode + ' ' + p.category + ' ' + (p.barcode||'')).toLowerCase().includes(q));
  root.innerHTML = '<div class="card"><div class="card-head"><h2>Stock Inventory (' + list.length + ' SKUs)</h2><button class="btn btn-mint" onclick="openProductModal()">+ Add New Product</button></div>' +
    '<table><thead><tr><th>Code</th><th>Product</th><th>Category</th><th>Packaging</th><th class="num">Stock</th><th class="num">Cost</th><th class="num">Sell</th><th class="num">MRP</th><th>Actions</th></tr></thead><tbody>' +
    list.map(p => {
      const low = (p.stockTotalPieces||0) <= (p.lowStockThresholdPieces||0);
      const pack = (p.unitLevels||1) > 1 ? ('1 ' + p.unit2Name + ' = ' + p.unit1PerUnit2 + ' ' + p.unit1Name) : p.unit1Name;
      return '<tr><td class="mono">#' + esc(p.itemCode) + '</td><td><b>' + esc(p.name) + '</b><br><small style="color:var(--sub)">' + esc(p.barcode||'') + '</small></td><td>' + esc(p.category) + '</td><td>' + esc(pack) + '</td>' +
        '<td class="num mono" style="color:' + (low?'var(--red)':'var(--mint)') + '">' + esc(p.stockTotalPieces) + ' ' + esc(p.unit1Name) + '</td>' +
        '<td class="num mono">' + inr(p.cp1) + '</td><td class="num mono">' + inr(p.sp1) + '</td><td class="num mono">' + inr(p.mrp1) + '</td>' +
        '<td style="white-space:nowrap;"><button class="btn btn-sm" onclick="adjStock(\'' + esc(p.id) + '\',-1)">-</button> <button class="btn btn-sm" onclick="adjStock(\'' + esc(p.id) + '\',1)">+</button> <button class="btn btn-sm" onclick="openProductModal(\'' + esc(p.id) + '\')">Edit</button></td></tr>';
    }).join('') + '</tbody></table></div>';
}
function adjStock(id, delta) {
  const p = DATA.products.find(x => x.id === id);
  if (!p) return;
  p.stockTotalPieces = Math.max(0, (p.stockTotalPieces||0) + delta);
  saveWorkspace(); renderActive();
}
function openProductModal(id) {
  const p = id ? DATA.products.find(x => x.id === id) : { id:'', name:'', itemCode: DATA.products.length + 1, category:'General', barcode:'', unitLevels:2, unit1Name:'Pc', unit2Name:'Pkt', unit1PerUnit2:12, unit3Name:'Ctn', unit2PerUnit3:12, stockTotalPieces:0, lowStockThresholdPieces:12, cp1:0, sp1:0, mrp1:0 };
  openModal(
    '<h3>' + (id ? 'Edit Product' : 'Add New Product') + '</h3>' +
    '<div class="form-row"><div><label class="lbl">Product Name *</label><input id="pm_name" class="fld" value="' + esc(p.name) + '"/></div><div><label class="lbl">#Code</label><input id="pm_code" type="number" class="fld" value="' + esc(p.itemCode) + '"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">Category</label><input id="pm_cat" class="fld" value="' + esc(p.category) + '"/></div><div><label class="lbl">Barcode</label><input id="pm_bar" class="fld" value="' + esc(p.barcode||'') + '"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">Base Unit (L1)</label><input id="pm_u1" class="fld" value="' + esc(p.unit1Name||'Pc') + '"/></div><div><label class="lbl">Pack Unit (L2)</label><input id="pm_u2" class="fld" value="' + esc(p.unit2Name||'Pkt') + '"/></div><div><label class="lbl">L1 per L2</label><input id="pm_r12" type="number" class="fld" value="' + esc(p.unit1PerUnit2||12) + '"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">Cost (CP1)</label><input id="pm_cp" type="number" step="0.01" class="fld" value="' + esc(p.cp1||0) + '"/></div><div><label class="lbl">Sell (SP1)</label><input id="pm_sp" type="number" step="0.01" class="fld" value="' + esc(p.sp1||0) + '"/></div><div><label class="lbl">MRP1</label><input id="pm_mrp" type="number" step="0.01" class="fld" value="' + esc(p.mrp1||0) + '"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">Stock (' + esc(p.unit1Name||'Pc') + ')</label><input id="pm_stk" type="number" class="fld" value="' + esc(p.stockTotalPieces||0) + '"/></div><div><label class="lbl">Low Stock Alert</label><input id="pm_low" type="number" class="fld" value="' + esc(p.lowStockThresholdPieces||12) + '"/></div></div>' +
    '<div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;"><button class="btn" onclick="closeModal()">Cancel</button><button class="btn btn-mint" onclick="saveProductModal(\'' + esc(id||'') + '\')">Save Product</button></div>'
  );
}
function saveProductModal(id) {
  const name = document.getElementById('pm_name').value.trim();
  if (!name) return alert('Enter product name');
  const obj = id ? DATA.products.find(x => x.id === id) : { id: 'p_' + Date.now(), unitLevels: 2 };
  obj.name = name; obj.itemCode = Number(document.getElementById('pm_code').value||0);
  obj.category = document.getElementById('pm_cat').value.trim() || 'General';
  obj.barcode = document.getElementById('pm_bar').value.trim();
  obj.unit1Name = document.getElementById('pm_u1').value.trim() || 'Pc';
  obj.unit2Name = document.getElementById('pm_u2').value.trim() || 'Pkt';
  obj.unit1PerUnit2 = Math.max(1, Number(document.getElementById('pm_r12').value||12));
  obj.cp1 = Number(document.getElementById('pm_cp').value||0);
  obj.sp1 = Number(document.getElementById('pm_sp').value||0);
  obj.mrp1 = Number(document.getElementById('pm_mrp').value||0);
  obj.stockTotalPieces = Math.max(0, Number(document.getElementById('pm_stk').value||0));
  obj.lowStockThresholdPieces = Math.max(0, Number(document.getElementById('pm_low').value||12));
  if (!id) DATA.products.unshift(obj);
  saveWorkspace(); closeModal(); toast('Saved ' + name); renderActive();
}

/* ==================== KHATA CUSTOMERS & SUPPLIERS ==================== */
function renderKhata(root, q) {
  const list = DATA.parties.filter(p => p.partyType === KHATA_FILTER && (!q || (p.name + ' ' + (p.phone||'') + ' ' + (p.gstNumber||'')).toLowerCase().includes(q)));
  root.innerHTML = '<div class="card"><div class="card-head"><div style="display:flex;gap:8px;"><button class="btn ' + (KHATA_FILTER==='CUSTOMER'?'btn-mint':'') + '" onclick="KHATA_FILTER=\'CUSTOMER\';renderActive()">Customers</button><button class="btn ' + (KHATA_FILTER==='SUPPLIER'?'btn-gold':'') + '" onclick="KHATA_FILTER=\'SUPPLIER\';renderActive()">Suppliers</button></div><button class="btn btn-mint" onclick="openPartyModal()">+ Add ' + KHATA_FILTER + '</button></div>' +
    '<table><thead><tr><th>Name</th><th>Phone</th><th>Route</th><th>GSTIN</th><th class="num">Balance</th><th>Action</th></tr></thead><tbody>' +
    list.map(p => '<tr><td><b>' + esc(p.name) + '</b></td><td>' + esc(p.phone||'—') + '</td><td>' + esc(p.routeDay||'—') + '</td><td>' + esc(p.gstNumber||'—') + '</td><td class="num mono" style="color:' + (p.balance===0?'var(--mint)':(p.balance>0?'var(--gold)':'var(--coral)')) + '">' + inr(p.balance) + '</td><td><button class="btn btn-sm" onclick="quickSettleParty(\'' + esc(p.id) + '\')">Jama / Udhar</button></td></tr>').join('') +
    '</tbody></table></div>';
}
function openPartyModal() {
  openModal(
    '<h3>Add ' + KHATA_FILTER + '</h3>' +
    '<div class="form-row"><div><label class="lbl">Name *</label><input id="kp_name" class="fld"/></div><div><label class="lbl">Phone</label><input id="kp_phone" class="fld"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">Route Day</label><input id="kp_route" class="fld" placeholder="MON / TUE..."/></div><div><label class="lbl">GSTIN</label><input id="kp_gst" class="fld"/></div></div>' +
    '<div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;"><button class="btn" onclick="closeModal()">Cancel</button><button class="btn btn-mint" onclick="savePartyModal()">Save Party</button></div>'
  );
}
function savePartyModal() {
  const name = document.getElementById('kp_name').value.trim();
  if (!name) return alert('Enter name');
  DATA.parties.unshift({ id:'pt_'+Date.now(), partyType: KHATA_FILTER, name, phone: document.getElementById('kp_phone').value.trim(), routeDay: document.getElementById('kp_route').value.trim().toUpperCase(), gstNumber: document.getElementById('kp_gst').value.trim().toUpperCase(), balance: 0 });
  saveWorkspace(); closeModal(); toast('Added ' + name); renderActive();
}
function quickSettleParty(id) {
  const p = DATA.parties.find(x => x.id === id);
  if (!p) return;
  const amtStr = prompt('Enter payment received/paid for ' + p.name + ' (current balance ' + inr(p.balance) + '):');
  const amt = Number(amtStr || 0);
  if (!amt) return;
  p.balance = p.partyType === 'CUSTOMER' ? (p.balance - amt) : (p.balance + amt);
  DATA.cashbook.unshift({ id:'cb_'+Date.now(), type: p.partyType==='CUSTOMER'?'IN':'OUT', amount: amt, mode:'CASH', category:'KHATA', description:'Khata settle: ' + p.name, staffName:'Desktop', createdAtMs: Date.now() });
  saveWorkspace(); toast('Updated ' + p.name + ' balance'); renderActive();
}

/* ==================== B2B STOCK EXCHANGE ==================== */
function renderExchange(root, q) {
  const list = (DATA.stockExchanges || []).filter(e => !q || JSON.stringify(e).toLowerCase().includes(q));
  root.innerHTML = '<div class="card"><div class="card-head"><h2>B2B Shop Stock Exchange (' + list.length + ')</h2><button class="btn btn-mint" onclick="openExchangeModal()">+ Log Exchange</button></div>' +
    '<table><thead><tr><th>Direction</th><th>Partner Shop</th><th>Product</th><th class="num">Qty</th><th class="num">Value</th><th>Status</th><th>Action</th></tr></thead><tbody>' +
    list.map(e => '<tr><td><span class="pill ' + (e.direction==='TAKEN_FROM_OTHER'?'pill-warn':'pill-info') + '">' + (e.direction==='TAKEN_FROM_OTHER'?'TAKEN IN':'GIVEN OUT') + '</span></td><td><b>' + esc(e.counterpartyShopName) + '</b><br><small style="color:var(--sub)">' + esc(e.counterpartyPhone||'') + '</small></td><td>' + esc(e.productName) + '</td><td class="num">' + e.quantity + ' ' + esc(e.unitName) + '</td><td class="num mono">' + inr(e.totalValueInr) + '</td><td><span class="pill ' + (e.status.startsWith('SETTLED')?'pill-ok':'pill-warn') + '">' + esc(e.status) + '</span></td><td>' +
      (!e.status.startsWith('SETTLED') ? '<button class="btn btn-sm" onclick="settleEx(\'' + esc(e.id) + '\',\'SETTLED_GOODS\')">Goods Back</button> <button class="btn btn-sm" onclick="settleEx(\'' + esc(e.id) + '\',\'SETTLED_CASH\')">Cash</button>' : 'Closed') + '</td></tr>').join('') +
    '</tbody></table></div>';
}
function openExchangeModal() {
  openModal(
    '<h3>Log B2B Stock Exchange</h3>' +
    '<div class="form-row"><div><label class="lbl">Direction</label><select id="ex_dir" class="fld"><option value="TAKEN_FROM_OTHER">Taken From Partner Shop (+Stock)</option><option value="GIVEN_TO_OTHER">Given To Partner Shop (-Stock)</option></select></div><div><label class="lbl">Partner Shop *</label><input id="ex_shop" class="fld"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">Product *</label><select id="ex_prod" class="fld">' + DATA.products.map(p => '<option value="' + esc(p.id) + '">' + esc(p.name) + ' (' + p.stockTotalPieces + ' ' + esc(p.unit1Name) + ')</option>').join('') + '</select></div><div><label class="lbl">Quantity (L1)</label><input id="ex_qty" type="number" class="fld" value="1"/></div></div>' +
    '<div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;"><button class="btn" onclick="closeModal()">Cancel</button><button class="btn btn-mint" onclick="saveExchangeModal()">Save Exchange</button></div>'
  );
}
function saveExchangeModal() {
  const shop = document.getElementById('ex_shop').value.trim();
  const pid = document.getElementById('ex_prod').value;
  const qty = Math.max(1, Number(document.getElementById('ex_qty').value||1));
  const dir = document.getElementById('ex_dir').value;
  const prod = DATA.products.find(p => p.id === pid);
  if (!shop || !prod) return alert('Select shop & product');
  prod.stockTotalPieces = Math.max(0, (prod.stockTotalPieces||0) + (dir === 'TAKEN_FROM_OTHER' ? qty : -qty));
  DATA.stockExchanges.unshift({ id:'ex_'+Date.now(), direction:dir, counterpartyShopName:shop, counterpartyPhone:'', productId:prod.id, productName:prod.name, unitName:prod.unit1Name||'Pc', quantity:qty, piecesPerUnit:1, totalPieces:qty, settledPieces:0, unitValueInr:prod.cp1||0, totalValueInr:(prod.cp1||0)*qty, status:'OPEN', exchangeDateMs:Date.now() });
  saveWorkspace(); closeModal(); toast('Exchange logged'); renderActive();
}
function settleEx(id, status) {
  const e = DATA.stockExchanges.find(x => x.id === id);
  if (!e) return;
  e.status = status; e.settledPieces = e.totalPieces;
  saveWorkspace(); toast('Exchange settled (' + status + ')'); renderActive();
}

/* ==================== CREDIT & DEBIT RETURN NOTES ==================== */
function renderReturns(root, q) {
  const list = (DATA.returnNotes || []).filter(r => !q || JSON.stringify(r).toLowerCase().includes(q));
  root.innerHTML = '<div class="card"><div class="card-head"><h2>Credit & Debit Return Notes (' + list.length + ')</h2><button class="btn btn-mint" onclick="openReturnModal()">+ Issue Return Note</button></div>' +
    '<table><thead><tr><th>Note #</th><th>Type</th><th>Date</th><th>Party</th><th>Refund Mode</th><th>Items</th><th class="num">Amount</th></tr></thead><tbody>' +
    list.map(r => '<tr><td class="mono"><b>' + esc(r.noteNumber) + '</b></td><td><span class="pill ' + (r.noteType==='SALES_RETURN'?'pill-ok':'pill-warn') + '">' + (r.noteType==='SALES_RETURN'?'CREDIT NOTE':'DEBIT NOTE') + '</span></td><td>' + fmtDate(r.noteDateMs) + '</td><td>' + esc(r.partyName) + '</td><td>' + esc(r.refundMode) + '</td><td>' + esc(r.itemsSummary) + '</td><td class="num mono">' + inr(r.totalAmount) + '</td></tr>').join('') +
    '</tbody></table></div>';
}
function openReturnModal() {
  openModal(
    '<h3>Issue Credit / Debit Return Note</h3>' +
    '<div class="form-row"><div><label class="lbl">Note Type</label><select id="rn_type" class="fld"><option value="SALES_RETURN">Sales Return (Credit Note)</option><option value="PURCHASE_RETURN">Purchase Return (Debit Note)</option></select></div><div><label class="lbl">Party Name *</label><input id="rn_party" class="fld" value="Walk-in Cash"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">Product</label><select id="rn_prod" class="fld">' + DATA.products.map(p => '<option value="' + esc(p.id) + '">' + esc(p.name) + '</option>').join('') + '</select></div><div><label class="lbl">Qty (L1)</label><input id="rn_qty" type="number" class="fld" value="1"/></div><div><label class="lbl">Refund Amount</label><input id="rn_amt" type="number" class="fld" value="0"/></div></div>' +
    '<div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;"><button class="btn" onclick="closeModal()">Cancel</button><button class="btn btn-mint" onclick="saveReturnModal()">Save Return Note</button></div>'
  );
}
function saveReturnModal() {
  const nt = document.getElementById('rn_type').value;
  const party = document.getElementById('rn_party').value.trim() || 'Walk-in Cash';
  const prod = DATA.products.find(p => p.id === document.getElementById('rn_prod').value);
  const qty = Math.max(1, Number(document.getElementById('rn_qty').value||1));
  const amt = Number(document.getElementById('rn_amt').value||0) || (prod ? (prod.sp1||0)*qty : 0);
  if (prod) prod.stockTotalPieces = Math.max(0, (prod.stockTotalPieces||0) + (nt==='SALES_RETURN'?qty:-qty));
  const num = (nt==='SALES_RETURN'?'CN-':'DN-') + String((DATA.returnNotes||[]).length + 1).padStart(4,'0');
  DATA.returnNotes.unshift({ id:'rn_'+Date.now(), noteType:nt, noteNumber:num, partyName:party, refundMode:'CASH', totalAmount:amt, noteDateMs:Date.now(), itemsSummary: (prod?prod.name:'Item') + ' x' + qty });
  saveWorkspace(); closeModal(); toast('Issued ' + num); renderActive();
}

/* ==================== CASHBOOK, CUSTOM UPI QR, VAULT, STAFF, REPORTS ==================== */
function renderCashbook(root, q) {
  const list = DATA.cashbook.filter(c => !q || JSON.stringify(c).toLowerCase().includes(q));
  const bal = DATA.cashbook.reduce((a,c) => a + (c.type==='IN'?(c.amount||0):-(c.amount||0)), 0);
  root.innerHTML = '<div class="card"><div class="card-head"><h2>Cashbook (Galla) • Balance: <span class="mono" style="color:var(--mint)">' + inr(bal) + '</span></h2><button class="btn btn-mint" onclick="openCashModal()">+ Add Cash Entry</button></div>' +
    '<table><thead><tr><th>Type</th><th>Mode</th><th>Category</th><th>Description</th><th>Staff</th><th class="num">Amount</th></tr></thead><tbody>' +
    list.map(c => '<tr><td><span class="pill ' + (c.type==='IN'?'pill-ok':'pill-bad') + '">' + esc(c.type) + '</span></td><td>' + esc(c.mode) + '</td><td>' + esc(c.category) + '</td><td>' + esc(c.description) + '</td><td>' + esc(c.staffName) + '</td><td class="num mono">' + inr(c.amount) + '</td></tr>').join('') +
    '</tbody></table></div>';
}
function openCashModal() {
  openModal(
    '<h3>Add Cashbook Entry</h3>' +
    '<div class="form-row"><div><label class="lbl">Type</label><select id="cb_type" class="fld"><option value="IN">CASH IN (+)</option><option value="OUT">CASH OUT (-)</option></select></div><div><label class="lbl">Amount *</label><input id="cb_amt" type="number" class="fld"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">Mode</label><select id="cb_mode" class="fld"><option>CASH</option><option>BANK</option></select></div><div><label class="lbl">Description</label><input id="cb_desc" class="fld"/></div></div>' +
    '<div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;"><button class="btn" onclick="closeModal()">Cancel</button><button class="btn btn-mint" onclick="saveCashModal()">Save Entry</button></div>'
  );
}
function saveCashModal() {
  const amt = Number(document.getElementById('cb_amt').value||0);
  if (amt <= 0) return alert('Enter valid amount');
  DATA.cashbook.unshift({ id:'cb_'+Date.now(), type: document.getElementById('cb_type').value, amount:amt, mode: document.getElementById('cb_mode').value, category:'MANUAL', description: document.getElementById('cb_desc').value.trim() || 'Desktop Entry', staffName:'Desktop', createdAtMs:Date.now() });
  saveWorkspace(); closeModal(); toast('Cash entry saved'); renderActive();
}

function renderUpi(root, q) {
  const amt = Number(window._customQrAmt || 0);
  const note = window._customQrNote || '';
  const uri = buildUpiUri(amt, note);
  const list = DATA.paymentCollections.filter(c => !q || JSON.stringify(c).toLowerCase().includes(q));
  root.innerHTML =
    '<div class="split">' +
      '<div class="card"><div class="card-head"><h2>Custom Amount UPI QR Generator</h2></div>' +
        '<div class="form-row"><div><label class="lbl">Amount (₹) — 0 for Open QR</label><input class="fld mono" type="number" value="' + esc(window._customQrAmt||'') + '" oninput="window._customQrAmt=this.value;document.getElementById(\'qrHolder\').innerHTML=renderQrSvg(buildUpiUri(this.value, window._customQrNote||\'\'),210)"/></div><div><label class="lbl">Note / Bill #</label><input class="fld" value="' + esc(note) + '" oninput="window._customQrNote=this.value;document.getElementById(\'qrHolder\').innerHTML=renderQrSvg(buildUpiUri(window._customQrAmt||0, this.value),210)"/></div></div>' +
        '<div id="qrHolder" style="padding:14px 0;text-align:center;">' + renderQrSvg(uri, 210) + '</div>' +
        '<p style="text-align:center;color:var(--sub);font-size:12px;" class="mono">' + esc(DATA.profile.upiId || 'Configure UPI ID in Settings') + '</p>' +
      '</div>' +
      '<div class="card"><div class="card-head"><h2>Recent UPI Collections (' + list.length + ')</h2></div>' +
        (list.length ? '<table><thead><tr><th>Time</th><th>Party</th><th>Mode</th><th class="num">Amount</th></tr></thead><tbody>' + list.map(c => '<tr><td>' + fmtTime(c.collectedAtMs) + '</td><td><b>' + esc(c.partyName) + '</b><br><small style="color:var(--sub)">' + esc(c.billNumber||'Counter') + '</small></td><td><span class="pill pill-ok">' + esc(c.verificationMode) + '</span></td><td class="num mono">' + inr(c.amount) + '</td></tr>').join('') + '</tbody></table>' : '<p style="color:var(--sub)">No UPI entries yet.</p>') +
      '</div>' +
    '</div>';
}

function renderVault(root) {
  if (!VAULT_UNLOCKED) {
    root.innerHTML = '<div class="card" style="max-width:440px;margin:40px auto;text-align:center;"><h2>Boss Vault Locked</h2><p style="color:var(--sub)">Enter your Boss PIN to view Credit Cards, CVV, ATM PINs, and Bank Passbooks.</p><input id="v_pin" type="password" class="fld mono" style="text-align:center;margin-bottom:12px;" placeholder="Enter Boss PIN"/><button class="btn btn-gold" onclick="unlockVault()">Unlock Bank & Cards Vault</button></div>';
    return;
  }
  const cards = (DATA.financeVault || []).filter(i => i.itemType !== 'BANK_ACCOUNT');
  const banks = (DATA.financeVault || []).filter(i => i.itemType === 'BANK_ACCOUNT');
  const docs = DATA.shopDocuments || [];
  root.innerHTML =
    '<div class="card"><div class="card-head"><h2>Credit & Debit Cards (' + cards.length + ')</h2><button class="btn btn-gold" onclick="openVaultModal(\'CREDIT_CARD\')">+ Add Card</button></div>' +
      '<div class="grid-2">' + (cards.length ? cards.map(c =>
        '<div class="bank-card"><div style="display:flex;justify-content:space-between;align-items:center;"><span class="chip-emv"></span><span class="pill pill-warn">' + esc(c.itemType.replace('_',' ')) + '</span></div>' +
        '<div style="font-size:18px;font-weight:800;margin-top:12px;">' + esc(c.institutionName) + '</div>' +
        '<div class="mono" style="font-size:17px;letter-spacing:2px;margin:10px 0;color:#F0B44A;">' + esc(c.numberOrAccount) + '</div>' +
        '<div style="display:flex;gap:16px;font-size:12px;color:#CBD5E1;"><span>EXP: <b class="mono">' + esc(c.ifscOrExpiry||'—') + '</b></span><span>CVV: <b class="mono">' + esc(c.branchOrCvv||'—') + '</b></span><span>PIN: <b class="mono">' + esc(c.pinCode||'—') + '</b></span></div>' +
        (c.creditLimit > 0 ? '<div style="margin-top:8px;font-size:12px;color:#2AD39B;" class="mono">Limit: ' + inr(c.creditLimit) + (c.dueDay?' • Due Day '+c.dueDay:'') + '</div>' : '') +
        '</div>').join('') : '<p style="color:var(--sub)">No Credit or Debit cards saved yet.</p>') + '</div></div>' +
    '<div class="card"><div class="card-head"><h2>Bank Accounts & IFSC (' + banks.length + ')</h2><button class="btn btn-mint" onclick="openVaultModal(\'BANK_ACCOUNT\')">+ Add Bank Account</button></div>' +
      '<div class="grid-2">' + (banks.length ? banks.map(b =>
        '<div class="passbook-card"><div style="display:flex;justify-content:space-between;"><b>' + esc(b.institutionName) + '</b><button class="btn btn-sm" onclick="copyText(\'' + esc(b.institutionName + ' A/C: ' + b.numberOrAccount + ' IFSC: ' + b.ifscOrExpiry) + '\')">Copy</button></div>' +
        '<div style="color:var(--sub);font-size:12px;margin:4px 0;">Holder: ' + esc(b.holderName) + '</div>' +
        '<div class="mono" style="font-size:15px;font-weight:800;">A/C: ' + esc(b.numberOrAccount) + '</div>' +
        '<div class="mono" style="font-size:12px;color:var(--mint);">IFSC: ' + esc(b.ifscOrExpiry) + (b.upiId ? ' • UPI: ' + esc(b.upiId) : '') + '</div></div>').join('') : '<p style="color:var(--sub)">No bank accounts saved yet.</p>') + '</div></div>' +
    '<div class="card"><div class="card-head"><h2>Shop Papers & Licenses (' + docs.length + ')</h2></div>' +
      '<table><thead><tr><th>Document</th><th>Category</th><th>File</th><th>Expiry</th><th>Preview</th></tr></thead><tbody>' +
      (docs.length ? docs.map(d => '<tr><td><b>' + esc(d.title) + '</b></td><td>' + esc(d.category) + '</td><td>' + esc(d.fileName||'—') + '</td><td>' + fmtDate(d.expiryDateMs) + '</td><td>' + (d.previewDataUrl ? '<img src="' + esc(d.previewDataUrl) + '" style="height:44px;border-radius:6px;"/>' : '—') + '</td></tr>').join('') : '<tr><td colspan="5" style="color:var(--sub)">No shop documents uploaded yet.</td></tr>') +
      '</tbody></table></div>';
}
function unlockVault() {
  const entered = document.getElementById('v_pin').value.trim();
  if (entered === String(DATA.profile.bossPin || '')) { VAULT_UNLOCKED = true; renderActive(); } else alert('Incorrect Boss PIN');
}
function copyText(txt) { navigator.clipboard?.writeText(txt); toast('Copied bank details'); }
function openVaultModal(type) {
  const isBank = type === 'BANK_ACCOUNT';
  openModal(
    '<h3>Add ' + (isBank ? 'Bank Account' : 'Credit / Debit Card') + '</h3>' +
    '<div class="form-row"><div><label class="lbl">Bank / Issuer *</label><input id="fv_inst" class="fld"/></div><div><label class="lbl">Holder Name</label><input id="fv_hold" class="fld"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">' + (isBank?'Account No *':'Card Number *') + '</label><input id="fv_num" class="fld mono"/></div><div><label class="lbl">' + (isBank?'IFSC':'Expiry MM/YY') + '</label><input id="fv_ifsc" class="fld mono"/></div></div>' +
    '<div class="form-row"><div><label class="lbl">' + (isBank?'Branch':'CVV') + '</label><input id="fv_br" class="fld mono"/></div><div><label class="lbl">' + (isBank?'UPI ID':'ATM PIN') + '</label><input id="fv_pin" class="fld mono"/></div></div>' +
    '<div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;"><button class="btn" onclick="closeModal()">Cancel</button><button class="btn btn-gold" onclick="saveVaultModal(\'' + type + '\')">Save to Vault</button></div>'
  );
}
function saveVaultModal(type) {
  const inst = document.getElementById('fv_inst').value.trim();
  const num = document.getElementById('fv_num').value.trim();
  if (!inst || !num) return alert('Fill required fields');
  const isBank = type === 'BANK_ACCOUNT';
  DATA.financeVault.unshift({ id:'fv_'+Date.now(), itemType:type, institutionName:inst, holderName:document.getElementById('fv_hold').value.trim(), numberOrAccount:num, ifscOrExpiry:document.getElementById('fv_ifsc').value.trim(), branchOrCvv:document.getElementById('fv_br').value.trim(), pinCode:isBank?'':document.getElementById('fv_pin').value.trim(), upiId:isBank?document.getElementById('fv_pin').value.trim():'', creditLimit:0 });
  saveWorkspace(); closeModal(); toast('Saved to Vault'); renderActive();
}

/* ==================== STAFF & PAYROLL ==================== */
function renderStaff(root) {
  const todayKey = new Date().toISOString().slice(0,10);
  root.innerHTML = '<div class="card"><div class="card-head"><h2>Staff & Payroll (' + DATA.staff.length + ')</h2><button class="btn btn-mint" onclick="openStaffModal()">+ Add Staff</button></div>' +
    '<table><thead><tr><th>Name</th><th>Role</th><th>Status</th><th class="num">Salary/Mo</th><th class="num">Deductions</th><th class="num">Est. Payable</th><th>Today Attendance</th></tr></thead><tbody>' +
    DATA.staff.map(s => {
      const ded = (DATA.staffExpenses||[]).filter(e => e.staffId === s.id && !e.settled).reduce((a,e)=>a+(e.amount||0),0);
      const net = Math.max(0, (s.monthlySalary||0) - ((s.monthlySalary||0)/30)*(s.absentDays||0) - ded);
      const rec = (DATA.attendance||[]).find(a => a.staffId === s.id && a.dateKey === todayKey);
      return '<tr><td><b>' + esc(s.name) + '</b><br><small style="color:var(--sub)">' + esc(s.phone||'') + '</small></td><td>' + esc(s.role) + '</td><td><span class="pill ' + (s.status==='APPROVED'?'pill-ok':'pill-warn') + '">' + esc(s.status) + '</span></td>' +
        '<td class="num mono">' + inr(s.monthlySalary) + '</td><td class="num mono" style="color:var(--coral)">' + inr(ded) + '</td><td class="num mono" style="color:var(--mint)">' + inr(net) + '</td>' +
        '<td><select class="fld" style="padding:5px;" onchange="markAtt(\'' + esc(s.id) + '\',this.value)"><option value="PRESENT" ' + (!rec||rec.status==='PRESENT'?'selected':'') + '>Present</option><option value="HALF_DAY" ' + (rec&&rec.status==='HALF_DAY'?'selected':'') + '>Half Day</option><option value="ABSENT" ' + (rec&&rec.status==='ABSENT'?'selected':'') + '>Absent</option><option value="PAID_LEAVE" ' + (rec&&rec.status==='PAID_LEAVE'?'selected':'') + '>Paid Leave</option></select></td></tr>';
    }).join('') + '</tbody></table></div>';
}
function markAtt(staffId, st) {
  const key = new Date().toISOString().slice(0,10);
  const ex = DATA.attendance.find(a => a.staffId === staffId && a.dateKey === key);
  if (ex) ex.status = st; else DATA.attendance.push({ id:'at_'+Date.now(), staffId, dateKey:key, dateMs:Date.now(), status:st });
  saveWorkspace(); toast('Attendance updated: ' + st);
}
function openStaffModal() {
  openModal(
    '<h3>Add Staff Member</h3>' +
    '<div class="form-row"><div><label class="lbl">Name *</label><input id="st_name" class="fld"/></div><div><label class="lbl">Role</label><select id="st_role" class="fld"><option>BILLING</option><option>SALES</option><option>INVENTORY</option><option>DELIVERY</option></select></div></div>' +
    '<div class="form-row"><div><label class="lbl">Phone</label><input id="st_phone" class="fld"/></div><div><label class="lbl">Monthly Salary</label><input id="st_sal" type="number" class="fld" value="12000"/></div></div>' +
    '<div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;"><button class="btn" onclick="closeModal()">Cancel</button><button class="btn btn-mint" onclick="saveStaffModal()">Save Staff</button></div>'
  );
}
function saveStaffModal() {
  const name = document.getElementById('st_name').value.trim();
  if (!name) return alert('Enter name');
  DATA.staff.push({ id:'st_'+Date.now(), name, role:document.getElementById('st_role').value, phone:document.getElementById('st_phone').value.trim(), status:'APPROVED', monthlySalary:Number(document.getElementById('st_sal').value||0), absentDays:0 });
  saveWorkspace(); closeModal(); toast('Added ' + name); renderActive();
}

/* ==================== REPORTS, BACKUP & CLOUD SYNC ==================== */
function renderReports(root) {
  root.innerHTML =
    '<div class="card"><div class="card-head"><h2>Export, Backup & Workspace Restore</h2></div>' +
      '<div style="display:flex;flex-wrap:wrap;gap:10px;">' +
        '<button class="btn btn-mint" onclick="exportBillsCsv()">Download Bills CSV</button>' +
        '<button class="btn" onclick="exportStockCsv()">Download Stock CSV</button>' +
        '<button class="btn btn-gold" onclick="exportWorkspaceJson()">Export Full Backup (.json)</button>' +
        '<label class="btn" style="cursor:pointer;">Import JSON Backup<input type="file" accept=".json" style="display:none" onchange="importWorkspaceJson(this)"/></label>' +
        '<button class="btn btn-danger" onclick="resetToPhoneSnapshot()">Reset to Phone Snapshot</button>' +
      '</div></div>' +
    '<div class="card"><div class="card-head"><h2>Firebase Cloud Workspace Config</h2></div>' +
      '<table><tbody>' +
      '<tr><th>Firebase Project ID</th><td class="mono">' + esc(DATA.firebase.projectId) + '</td></tr>' +
      '<tr><th>Firestore Database ID</th><td class="mono">' + esc(DATA.firebase.databaseId) + '</td></tr>' +
      '<tr><th>Boss Workspace UID</th><td class="mono">' + esc(DATA.firebase.workspaceUid) + '</td></tr>' +
      '<tr><th>Shop Code</th><td class="mono">' + esc(DATA.firebase.shopCode) + '</td></tr>' +
      '</tbody></table></div>';
}
function downloadFile(filename, content, mime) {
  const blob = new Blob([content], { type: mime });
  const a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = filename; a.click();
}
function exportBillsCsv() {
  const rows = [['BillNumber','Type','Party','Mode','Status','TotalAmount','PaidAmount','UdharAmount']];
  DATA.transactions.forEach(t => rows.push([t.billNumber, t.type, t.partyName, t.paymentMode, t.paymentStatus, t.totalAmount, t.paidAmount, t.udharAmount]));
  downloadFile('vyaparflow_bills.csv', rows.map(r => r.map(x => '"' + String(x??'').replace(/"/g,'""') + '"').join(',')).join('\n'), 'text/csv');
}
function exportStockCsv() {
  const rows = [['ItemCode','Name','Category','StockPieces','Unit1','CP1','SP1','MRP1']];
  DATA.products.forEach(p => rows.push([p.itemCode, p.name, p.category, p.stockTotalPieces, p.unit1Name, p.cp1, p.sp1, p.mrp1]));
  downloadFile('vyaparflow_stock.csv', rows.map(r => r.map(x => '"' + String(x??'').replace(/"/g,'""') + '"').join(',')).join('\n'), 'text/csv');
}
function exportWorkspaceJson() {
  downloadFile('vyaparflow_backup_' + (DATA.profile.shopCode||'shop') + '.json', JSON.stringify(DATA, null, 2), 'application/json');
  toast('Backup JSON downloaded');
}
function importWorkspaceJson(input) {
  const file = input.files[0]; if (!file) return;
  const reader = new FileReader();
  reader.onload = () => {
    try {
      const parsed = JSON.parse(reader.result);
      if (!Array.isArray(parsed.products)) throw new Error('Invalid backup format');
      DATA = parsed; saveWorkspace(); toast('Workspace restored from JSON'); renderActive();
    } catch (e) { alert('Could not import JSON: ' + e.message); }
  };
  reader.readAsText(file);
}

function kpiCard(label, val, sub, clr) {
  return '<div class="kpi"><div class="kpi-label">' + esc(label) + '</div><div class="kpi-val mono" style="color:' + clr + '">' + esc(val) + '</div><div class="kpi-sub">' + esc(sub) + '</div></div>';
}
function renderActive() {
  const q = (document.getElementById('searchBox').value || '').trim().toLowerCase();
  const root = document.getElementById('content');
  if (ACTIVE_TAB === 'overview') renderOverview(root);
  else if (ACTIVE_TAB === 'pos') renderPos(root, q);
  else if (ACTIVE_TAB === 'bills') root.innerHTML = '<div class="card"><div class="card-head"><h2>All Sales & Purchase Bills</h2><button class="btn btn-mint" onclick="openPosQuick(\'SALE\')">+ New Bill</button></div>' + renderBillsTable(DATA.transactions.filter(t => !q || JSON.stringify(t).toLowerCase().includes(q))) + '</div>';
  else if (ACTIVE_TAB === 'stock') renderStock(root, q);
  else if (ACTIVE_TAB === 'khata') renderKhata(root, q);
  else if (ACTIVE_TAB === 'exchange') renderExchange(root, q);
  else if (ACTIVE_TAB === 'returns') renderReturns(root, q);
  else if (ACTIVE_TAB === 'cashbook') renderCashbook(root, q);
  else if (ACTIVE_TAB === 'upi') renderUpi(root, q);
  else if (ACTIVE_TAB === 'vault') renderVault(root);
  else if (ACTIVE_TAB === 'staff') renderStaff(root);
  else renderReports(root);
}

updateBadges();
renderActive();
</script>
</body>
</html>"""
}
