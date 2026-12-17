package com.example.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val indianLocale: Locale = Locale.Builder().setLanguage("en").setRegion("IN").build()

fun formatInr(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(indianLocale)
    formatter.maximumFractionDigits = if (abs(amount % 1.0) < 0.01) 0 else 2
    return formatter.format(amount)
}

fun formatCompactInr(amount: Double): String {
    val sign = if (amount < 0) "-" else ""
    val v = abs(amount)
    return when {
        v >= 1_00_00_000 -> "${sign}₹${String.format(Locale.US, "%.2fCr", v / 1_00_00_000.0)}"
        v >= 1_00_000 -> "${sign}₹${String.format(Locale.US, "%.2fL", v / 1_00_000.0)}"
        v >= 1_000 -> "${sign}₹${String.format(Locale.US, "%.1fK", v / 1_000.0)}"
        else -> "${sign}₹${v.toInt()}"
    }
}

fun formatTimestamp(seconds: Long?): String {
    if (seconds == null || seconds <= 0L) return "Just now"
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(seconds * 1000L))
}

fun formatDateOnly(ms: Long): String {
    if (ms <= 0L) return "-"
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(ms))
}

fun formatDateShort(ms: Long): String {
    if (ms <= 0L) return "-"
    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
    return sdf.format(Date(ms))
}

