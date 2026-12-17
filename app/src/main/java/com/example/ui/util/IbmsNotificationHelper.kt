package com.example.ui.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.Product

/**
 * Android Mobile Notifications Helper for IBMS:
 * - Low Stock Alerts
 * - Today's Arriving Supplier & Payment Due Reminders
 * - Instant Bill Saved Confirmation Alerts
 * - Daily Business Summary Notification
 */
object IbmsNotificationHelper {

    private const val CHANNEL_ALERTS = "ibms_shop_alerts"
    private const val CHANNEL_BILLING = "ibms_billing_receipts"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val alertsChannel = NotificationChannel(
                CHANNEL_ALERTS,
                "Shop Stock & Due Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Low-stock restock warnings and today's supplier payment alerts"
            }
            val billingChannel = NotificationChannel(
                CHANNEL_BILLING,
                "Billing & Cashbook Confirmations",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Instant confirmation alerts for saved Sales and Purchase bills"
            }
            mgr.createNotificationChannel(alertsChannel)
            mgr.createNotificationChannel(billingChannel)
        }
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun notifyBillSaved(
        context: Context,
        isSale: Boolean,
        billNumber: String,
        partyName: String,
        totalAmount: Double,
        udharAmount: Double
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val title = if (isSale) "Sale Bill Saved • $billNumber" else "Purchase Bill Saved • $billNumber"
        val status = if (udharAmount > 0.5) "Due: ${formatInr(udharAmount)}" else "Paid in Full"
        val body = "${partyName.ifBlank { "Counter" }} • ${formatInr(totalAmount)} ($status)"
        val notif = NotificationCompat.Builder(context, CHANNEL_BILLING)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context))
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 10000).toInt() + 200, notif)
        }
    }

    fun notifyDailyShopAlerts(
        context: Context,
        shopName: String,
        lowStockProducts: List<Product>,
        todaySupplierCount: Int,
        totalPayable: Double,
        todaySales: Double,
        cashInHand: Double,
        chequeDueCount: Int = 0
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val lowCount = lowStockProducts.size
        val lowNames = lowStockProducts.take(4).joinToString(", ") { it.name }
        val bigText = buildString {
            append("Sales Today: ${formatInr(todaySales)} • Cash Galla: ${formatInr(cashInHand)}\n")
            if (lowCount > 0) {
                append("Low Stock ($lowCount items): $lowNames")
                if (lowCount > 4) append(" +${lowCount - 4} more")
                append("\n")
            } else {
                append("All stock items are healthy.\n")
            }
            if (chequeDueCount > 0) {
                append("Cheque Clearance Due: $chequeDueCount purchase cheque(s) pending clearance!\n")
            }
            if (todaySupplierCount > 0 || totalPayable > 0.5) {
                append("Suppliers Today: $todaySupplierCount • Total Payable: ${formatInr(totalPayable)}")
            }
        }

        val notif = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("$shopName — Daily Shop Alert")
            .setContentText(
                when {
                    chequeDueCount > 0 -> "$chequeDueCount Cheque(s) due • Sales ${formatInr(todaySales)}"
                    lowCount > 0 -> "$lowCount low-stock items • Sales ${formatInr(todaySales)}"
                    else -> "Sales ${formatInr(todaySales)} • Cash ${formatInr(cashInHand)}"
                }
            )
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context))
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(101, notif)
            true
        }.getOrDefault(false)
    }
}
