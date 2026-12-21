package com.example.ui.hub

import com.example.ui.util.tx
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.neo.NeoSegmented
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk
import com.example.ui.util.NetPrinter
import com.example.ui.util.ReceiptPainter
import kotlinx.coroutines.launch

/**
 * Set up a Wi-Fi / LAN receipt printer that every phone in the shop can print to.
 * The printer's IP is on its self-test page (hold FEED while switching it on).
 */
@Composable
fun PrinterSetupDialog(
    visible: Boolean,
    address: String,
    paperMm: Int,
    shopName: String,
    onSave: (address: String, paperMm: Int) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val palette = LocalIbmsPalette.current
    val scope = rememberCoroutineScope()
    var ip by remember(address) { mutableStateOf(address) }
    var paper by remember(paperMm) { mutableIntStateOf(if (paperMm <= 58) 58 else 80) }
    var status by remember { mutableStateOf<Pair<String, Color>?>(null) }
    var busy by remember { mutableStateOf(false) }
    val valid = ip.isBlank() || NetPrinter.parseAddress(ip) != null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = { Text("Wi-Fi printer", color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    tx("LAN/Wi-Fi wala thermal printer dukaan ke Wi-Fi se jodo. Har phone me yahi IP daalo, to kisi bhi phone se Print dabane par isi printer se bill niklega.", "Connect a LAN/Wi-Fi thermal printer to the shop Wi-Fi. Enter this same IP on every phone, and any phone can print bills on it."),
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
                Text(
                    tx("IP kaise milega: printer band karo, FEED button dabaye rakho aur on karo. Test page par \"IP Address\" likha hoga.", "Finding the IP: switch the printer off, hold FEED and switch it on. The test page shows \"IP Address\"."),
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeoSky.copy(alpha = 0.12f))
                        .padding(10.dp)
                )
                OutlinedTextField(
                    value = ip,
                    onValueChange = { ip = it.filter { c -> c.isLetterOrDigit() || c == '.' || c == ':' || c == '-' }.take(40) },
                    label = { Text(tx("Printer IP (jaise 192.168.1.50)", "Printer IP (e.g. 192.168.1.50)")) },
                    singleLine = true,
                    isError = !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth().testTag("printer_ip_input")
                )
                NeoSegmented(
                    options = listOf(tx("80 mm (bada)", "80 mm (large)"), tx("58 mm (chhota)", "58 mm (small)")),
                    selectedIndex = if (paper == 58) 1 else 0,
                    onSelect = { paper = if (it == 1) 58 else 80 }
                )
                status?.let { (msg, tint) ->
                    Text(
                        msg,
                        color = neoInk(tint),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(tint.copy(alpha = 0.13f))
                            .padding(10.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        enabled = !busy && ip.isNotBlank() && valid,
                        onClick = {
                            busy = true
                            status = tx("Test page bhej rahe hain…", "Sending test page…") to NeoSun
                            scope.launch {
                                val r = NetPrinter.printBitmap(ip, ReceiptPainter.testPage(shopName, paper))
                                status = r.fold(
                                    onSuccess = { tx("Ho gaya! Printer se test page nikla? To Save dabao.", "Done! Did the test page print? Then tap Save.") to NeoMint },
                                    onFailure = { (it.localizedMessage ?: tx("Print nahi hua", "Print failed")) to NeoCoral }
                                )
                                busy = false
                            }
                        },
                        modifier = Modifier.testTag("printer_test_button")
                    ) { Text("Test print", color = neoInk(NeoSky), fontWeight = FontWeight.Bold) }
                    if (address.isNotBlank()) {
                        TextButton(onClick = { onSave("", paper); onDismiss() }) {
                            Text(tx("Hatao", "Remove"), color = neoInk(NeoCoral), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { onSave(ip.trim(), paper); onDismiss() },
                modifier = Modifier.testTag("printer_save_button")
            ) { Text("Save", color = neoInk(NeoSun), fontWeight = FontWeight.ExtraBold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tx("Band", "Close"), color = palette.textSecondary) } }
    )
}
