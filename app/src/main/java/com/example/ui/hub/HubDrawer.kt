package com.example.ui.hub

import com.example.ui.util.tx
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguage
import com.example.ui.brand.BrandSignature
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoSegmented
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk
import com.example.ui.util.UpiQrGenerator
import java.io.File
import java.io.FileOutputStream

/** "upi://pay" link without an amount, so the payer types it in. */
fun openAmountUpiLink(upiId: String, payeeName: String): String =
    android.net.Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", upiId.trim())
        .appendQueryParameter("pn", payeeName.trim().ifBlank { "Shop" })
        .appendQueryParameter("cu", "INR")
        .build()
        .toString()

/** Writes the QR to the share cache and opens the share sheet. */
fun shareUpiQr(context: Context, bitmap: Bitmap, shopName: String, upiId: String) {
    try {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "upi_qr.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, tx("$shopName ko UPI se payment karein\nUPI ID: $upiId", "Pay $shopName by UPI\nUPI ID: $upiId"))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, tx("QR share karo", "Share QR")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(context, e.localizedMessage ?: tx("Share nahi ho paya", "Could not share"), Toast.LENGTH_SHORT).show()
    }
}

/**
 * Left drawer: who is signed in, the shop's payment QR, theme and language, the personal rows
 * (profile, settings, ...) and Logout.
 */
@Composable
fun HubDrawerContent(
    shopName: String,
    shopInitials: String,
    operatorName: String,
    roleLabel: String,
    isBoss: Boolean,
    shopCode: String,
    upiId: String,
    isDark: Boolean,
    language: AppLanguage,
    rows: List<HubTile>,
    onToggleDark: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAddUpi: () -> Unit,
    onLogout: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val qrBitmap = remember(upiId, shopName) {
        if (upiId.isBlank()) null else UpiQrGenerator.generateQrBitmap(openAmountUpiLink(upiId, shopName), 480)
    }

    Column(
        Modifier
            .width(322.dp)
            .fillMaxHeight()
            .background(palette.canvas)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("hub_drawer"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- Who is signed in ----
        NeoHeroCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFC4D6B9), Color(0xFFD9A54A)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(shopInitials, color = NeoOnSun, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(shopName, color = Color.White, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(operatorName, color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .neoPressable(scaleTo = 0.9f, onClick = onClose)
                            .testTag("hub_drawer_close"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = tx("Band karo", "Close"), tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeoPill(roleLabel, if (isBoss) NeoSun else NeoSky)
                    if (shopCode.isNotBlank()) {
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .neoPressable(scaleTo = 0.95f) {
                                    clipboard.setText(AnnotatedString(shopCode))
                                    Toast.makeText(context, tx("Shop code copy ho gaya", "Shop code copied"), Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("Code $shopCode", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        // ---- Payment QR ----
        NeoCard(Modifier.fillMaxWidth(), glow = NeoSun) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = neoInk(NeoSun), modifier = Modifier.size(20.dp))
                    Text(tx("Mera payment QR", "My payment QR"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                if (qrBitmap == null) {
                    Text(
                        tx("UPI ID jodo, phir customer is QR ko scan karke seedha aapko paisa bhej sakta hai.", "Add your UPI ID, then customers can scan this QR and pay you directly."),
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = tx("UPI ID jodo", "Add UPI ID"),
                        color = NeoOnSun,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(NeoSun)
                            .neoPressable(scaleTo = 0.95f, onClick = onAddUpi)
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                            .testTag("hub_drawer_add_upi")
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(6.dp)
                        ) {
                            Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "UPI QR", modifier = Modifier.fillMaxWidth())
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(upiId.replace("@", "\u200B@"), color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(tx("Koi bhi UPI app se scan karke pay karein", "Scan with any UPI app to pay"), color = palette.textSecondary, fontSize = 11.5.sp)
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(NeoSun)
                                    .neoPressable(scaleTo = 0.95f) { shareUpiQr(context, qrBitmap, shopName, upiId) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                    .testTag("hub_drawer_share_qr"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(14.dp))
                                Text("Share", color = NeoOnSun, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // ---- Look ----
        NeoCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Dark mode", color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Switch(
                        checked = isDark,
                        onCheckedChange = onToggleDark,
                        colors = SwitchDefaults.colors(checkedTrackColor = NeoSun, checkedThumbColor = NeoOnSun),
                        modifier = Modifier.testTag("hub_drawer_dark_switch")
                    )
                }
                NeoSegmented(
                    options = listOf("English", "हिन्दी", "Hinglish"),
                    selectedIndex = when (language) {
                        AppLanguage.EN -> 0
                        AppLanguage.HI -> 1
                        AppLanguage.HINGLISH -> 2
                    },
                    onSelect = { i -> onSelectLanguage(listOf(AppLanguage.EN, AppLanguage.HI, AppLanguage.HINGLISH)[i]) }
                )
            }
        }

        // ---- Personal rows ----
        NeoCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 6.dp)) {
                rows.forEach { tile -> HubDrawerRow(tile) }
            }
        }

        // ---- Logout ----
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(NeoCoral.copy(alpha = 0.12f))
                .border(1.dp, NeoCoral.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                .neoPressable(scaleTo = 0.97f, onClick = onLogout)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("hub_drawer_logout"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = neoInk(NeoCoral), modifier = Modifier.size(22.dp))
            Text("Logout", color = neoInk(NeoCoral), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(4.dp))
        BrandSignature(note = "v3 · Neo")
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun HubDrawerRow(tile: HubTile) {
    val palette = LocalIbmsPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .neoPressable(scaleTo = 0.98f, onClick = tile.onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("hub_drawer_row_${tile.key.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tile.tint.copy(alpha = if (palette.isDark) 0.22f else 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(tile.icon, contentDescription = null, tint = neoInk(tile.tint), modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(tile.label, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            if (tile.hint.isNotBlank()) {
                Text(tile.hint, color = palette.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (!tile.badge.isNullOrBlank()) {
            NeoPill(tile.badge.orEmpty(), tile.badgeColor)
        }
        Text("›", color = palette.textSecondary, fontSize = 20.sp)
    }
}
