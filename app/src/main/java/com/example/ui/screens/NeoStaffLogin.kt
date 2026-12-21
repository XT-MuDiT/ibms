package com.example.ui.screens

import com.example.ui.util.tx
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.auth.StaffAccounts
import com.example.data.model.ScreenPermission
import com.example.ui.neo.Button
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoChip
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.neoPressable
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.neoInk

/** What the boss gets back after making a staff login, to hand over to the staff. */
data class StaffLoginTicket(val staffName: String, val loginId: String, val pin: String, val shopName: String)

/** Hinglish labels for the screens a staff member may open. */
fun ScreenPermission.hinglishLabel(): String = when (name) {
    "SALES" -> tx("Bikri", "Sales")
    "PURCHASE" -> tx("Kharid", "Purchase")
    "STOCK" -> "Stock"
    "CUSTOMERS" -> "Customers"
    "SUPPLIERS" -> "Suppliers"
    "CASHBOOK" -> tx("Galla", "Cashbook")
    "REPORTS" -> "Reports"
    "PROFILE" -> "Profile"
    "DASHBOARD" -> "Dashboard"
    else -> name.lowercase().replaceFirstChar { it.uppercase() }
}

@Composable
private fun neoFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeoSun,
    focusedLabelColor = neoInk(NeoSun),
    cursorColor = NeoSun
)

/**
 * "Naya staff": name, mobile, salary, role and screens, plus (on by default) an app login made right here:
 * Login ID (the mobile number unless changed) and a 6-digit PIN the boss can regenerate.
 */
@Composable
fun NeoStaffCreateCard(
    shopCode: String,
    onCreateWithLogin: (name: String, phone: String, loginId: String, pin: String, role: String, perms: List<String>, salary: Double) -> Unit,
    onCreateWithoutLogin: (name: String, phone: String, role: String, perms: List<String>, salary: Double) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var withLogin by remember { mutableStateOf(true) }
    var loginRaw by remember { mutableStateOf("") }
    var loginTouched by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf(StaffAccounts.suggestPin()) }
    var showPin by remember { mutableStateOf(true) }
    var role by remember { mutableStateOf("CASHIER") }
    var perms by remember {
        mutableStateOf(setOf(ScreenPermission.SALES.name, ScreenPermission.STOCK.name, ScreenPermission.CUSTOMERS.name))
    }
    val effectiveLoginRaw = if (loginTouched) loginRaw else phone
    val finalLoginId = StaffAccounts.normalizeLoginId(effectiveLoginRaw, shopCode)
    val canSave = name.isNotBlank() && phone.filter(Char::isDigit).length >= 10 &&
        (!withLogin || (finalLoginId.isNotBlank() && pin.length >= StaffAccounts.MIN_SECRET))

    NeoCard(modifier.fillMaxWidth().testTag("staff_create_card"), glow = NeoSun) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    NeoOverline(tx("Naya staff", "New staff"), color = neoInk(NeoSun))
                    Text(tx("Staff jodo + app login do", "Add staff + give app login"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                TextButton(onClick = onCancel) { Text(tx("Band", "Close"), color = palette.textSecondary) }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(tx("Staff ka naam *", "Staff name *")) },
                singleLine = true,
                colors = neoFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("new_staff_name_input")
            )
            val pickStaffContact = com.example.ui.components.rememberPhoneContactPicker { pickedName, pickedPhone ->
                phone = pickedPhone
                if (name.isBlank()) name = pickedName
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = com.example.ui.util.PhoneUtil.cleanInput(it) },
                    label = { Text("Mobile *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    trailingIcon = { com.example.ui.components.ContactPickIcon(onClick = pickStaffContact) },
                    colors = neoFieldColors(),
                    modifier = Modifier.weight(1.2f).testTag("new_staff_phone_input")
                )
                OutlinedTextField(
                    value = salary,
                    onValueChange = { salary = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(tx("Salary ₹/mahina", "Salary ₹/month")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = neoFieldColors(),
                    modifier = Modifier.weight(1f).testTag("new_staff_salary_input")
                )
            }

            // ---- App login ----
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardMuted)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tx("Apne phone me app chalayega", "Will use the app on their phone"), color = palette.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(tx("Login ID + PIN yahin ban jayega", "Login ID + PIN will be created here"), color = palette.textSecondary, fontSize = 12.sp)
                }
                Switch(
                    checked = withLogin,
                    onCheckedChange = { withLogin = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = NeoSun, checkedThumbColor = NeoOnSun),
                    modifier = Modifier.testTag("new_staff_login_switch")
                )
            }
            AnimatedVisibility(visible = withLogin) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = effectiveLoginRaw,
                        onValueChange = {
                            loginTouched = true
                            loginRaw = it
                        },
                        label = { Text(tx("Login ID (mobile, naam ya email)", "Login ID (mobile, name or email)")) },
                        singleLine = true,
                        colors = neoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("new_staff_login_id_input")
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.trim().take(20) },
                        label = { Text(tx("PIN / Password (kam se kam 6)", "PIN / Password (at least 6)")) },
                        singleLine = true,
                        visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            Row {
                                IconButton(onClick = { showPin = !showPin }) {
                                    Icon(if (showPin) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = tx("PIN dikhao", "Show PIN"))
                                }
                                IconButton(onClick = { pin = StaffAccounts.suggestPin() }, modifier = Modifier.testTag("new_staff_pin_refresh")) {
                                    Icon(Icons.Default.Refresh, contentDescription = tx("Naya PIN", "New PIN"))
                                }
                            }
                        },
                        colors = neoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("new_staff_pin_input")
                    )
                    if (finalLoginId.isNotBlank()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(NeoMint.copy(alpha = 0.12f))
                                .border(1.dp, NeoMint.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = neoInk(NeoMint), modifier = Modifier.size(20.dp))
                            Column {
                                Text(tx("Staff login screen par likhega", "Staff types this on the login screen"), color = palette.textSecondary, fontSize = 12.sp)
                                Text(finalLoginId, color = palette.textPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }

            NeoOverline(tx("Kaam", "Role"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("CASHIER" to "Cashier", "MANAGER" to "Manager", "WAREHOUSE" to tx("Godown", "Warehouse")).forEach { (key, label) ->
                    NeoChip(label = label, selected = role == key, onClick = { role = key })
                }
            }
            NeoOverline(tx("Kya kya khol sakta hai", "What they can open"))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenPermission.entries.filter { it != ScreenPermission.PROFILE }.chunked(3).forEach { rowPerms ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowPerms.forEach { perm ->
                            val on = perm.name in perms
                            NeoChip(
                                label = perm.hinglishLabel(),
                                selected = on,
                                accent = NeoMint,
                                onClick = { perms = if (on) perms - perm.name else perms + perm.name }
                            )
                        }
                    }
                }
            }
            Button(
                onClick = {
                    val p = perms.toList().ifEmpty { listOf(ScreenPermission.SALES.name) }
                    val sal = salary.toDoubleOrNull() ?: 0.0
                    val cleanPhone = com.example.ui.util.PhoneUtil.forStorage(phone)
                    if (withLogin) onCreateWithLogin(name.trim(), cleanPhone, finalLoginId, pin, role, p, sal)
                    else onCreateWithoutLogin(name.trim(), cleanPhone, role, p, sal)
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("create_staff_submit_btn")
            ) {
                Text(if (withLogin) tx("Staff + login banao", "Create staff + login") else tx("Staff jodo", "Add staff"), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/** Shows the new staff's Login ID and PIN once, with copy and WhatsApp share. */
@Composable
fun StaffLoginTicketDialog(ticket: StaffLoginTicket, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val palette = LocalIbmsPalette.current
    val message = buildString {
        append("*${ticket.shopName}* — IBMS app login\n")
        append("Namaste ${ticket.staffName} 🙏\n\n")
        append(tx("1. IBMS app kholo → *Main Staff hu*\n", "1. Open IBMS app → *I am staff*\n"))
        append("2. Login ID: *${ticket.loginId}*\n")
        append("3. PIN: *${ticket.pin}*\n\n")
        append(tx("Ye PIN kisi ko mat batana.", "Do not share this PIN with anyone."))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = { Text(tx("Login ban gaya!", "Login created!"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tx("${ticket.staffName} ko ye do. Wo apne phone me \"Main Staff hu\" chunke login karega.", "Give this to ${ticket.staffName}. They pick \"I am staff\" on their phone and log in."), color = palette.textSecondary, fontSize = 13.sp)
                NeoHeroCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeoOverline("Login ID", color = NeoSun)
                        Text(ticket.loginId, color = androidx.compose.ui.graphics.Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        NeoOverline("PIN", color = NeoSun)
                        Text(ticket.pin.chunked(3).joinToString(" "), color = androidx.compose.ui.graphics.Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = 3.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(99.dp))
                            .background(palette.cardMuted)
                            .neoPressable(scaleTo = 0.95f) {
                                clipboard.setText(AnnotatedString("Login ID: ${ticket.loginId}\nPIN: ${ticket.pin}"))
                                Toast.makeText(context, tx("Copy ho gaya", "Copied"), Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(99.dp))
                            .background(NeoSun)
                            .neoPressable(scaleTo = 0.95f) {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, message)
                                }
                                runCatching { context.startActivity(Intent.createChooser(send, tx("Login bhejo", "Send login"))) }
                            }
                            .padding(vertical = 11.dp)
                            .testTag("staff_ticket_share"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tx("Bhejo", "Send"), color = NeoOnSun, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("staff_ticket_done")) { Text(tx("Ho gaya", "Done"), color = palette.textPrimary, fontWeight = FontWeight.Bold) }
        }
    )
}

/** Small "App login" tag for staff rows. */
@Composable
fun StaffLoginTag(loginId: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(99.dp))
            .background(NeoMint.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text("Login: $loginId", color = neoInk(NeoMint), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
