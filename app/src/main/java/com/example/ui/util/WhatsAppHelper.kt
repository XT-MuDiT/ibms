package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.net.URLEncoder

/**
 * Direct WhatsApp opener for Customers, Suppliers, and Staff.
 * - Auto-formats 10-digit Indian phone numbers with country code 91.
 * - Opens the person's WhatsApp chat directly with pre-filled message or attached PDF.
 * - Gracefully falls back to Android Share Chooser if WhatsApp isn't installed.
 */
object WhatsAppHelper {

    fun formatIndianWhatsAppNumber(rawPhone: String?): String {
        val digits = rawPhone.orEmpty().filter { it.isDigit() }
        if (digits.isBlank()) return ""
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
            else -> digits
        }
    }

    fun openWhatsAppChat(
        context: Context,
        rawPhone: String?,
        message: String,
        fallbackChooserTitle: String = "Share via WhatsApp"
    ) {
        val cleanPhone = formatIndianWhatsAppNumber(rawPhone)
        if (cleanPhone.isBlank()) {
            // No phone number saved — open standard share chooser cleanly
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(
                Intent.createChooser(fallback, fallbackChooserTitle).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            return
        }

        val encoded = try {
            URLEncoder.encode(message, "UTF-8")
        } catch (_: Exception) {
            message
        }
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=$encoded")

        // Prefer installed WhatsApp or WhatsApp Business directly, then browser wa.me deep link
        val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in packages) {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                runCatching {
                    context.startActivity(intent)
                    return
                }
            }
        }

        runCatching {
            val webIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
        }.onFailure {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(
                Intent.createChooser(fallback, fallbackChooserTitle).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    fun sharePdfDirectToWhatsApp(
        context: Context,
        rawPhone: String?,
        pdfFile: File,
        subject: String,
        caption: String
    ): Result<Unit> {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val cleanPhone = formatIndianWhatsAppNumber(rawPhone)
            if (cleanPhone.isNotBlank()) {
                val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
                for (pkg in packages) {
                    val waIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        setPackage(pkg)
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, caption)
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra("jid", "$cleanPhone@s.whatsapp.net")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    if (waIntent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(waIntent)
                        return Result.success(Unit)
                    }
                }
                Toast.makeText(
                    context,
                    "WhatsApp not found — opening Share Menu",
                    Toast.LENGTH_SHORT
                ).show()
            }

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, subject).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
