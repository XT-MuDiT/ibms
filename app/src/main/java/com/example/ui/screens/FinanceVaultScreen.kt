package com.example.ui.screens

import android.content.Intent
import com.example.ui.theme.NeoOnAccent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.FinanceVaultItem
import com.example.data.model.FinanceVaultType
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.EmptyStateVectorCard
import com.example.ui.components.JsonVectorAnimation
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState

private enum class VaultTab(val label: String) {
    BANK_ACCOUNTS("Bank Accounts"),
    CARDS("Credit & Debit Cards")
}

@Composable
fun FinanceVaultScreen(
    vaultState: UiState<List<FinanceVaultItem>>,
    shopName: String,
    hasBossPin: Boolean,
    onVerifyBossPin: (String) -> Boolean,
    onSaveVaultItem: (FinanceVaultItem) -> Unit,
    onDeleteVaultItem: (String) -> Unit,
    onOpenShopDocuments: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val palette = LocalIbmsPalette.current
    val items = (vaultState as? UiState.Success)?.data.orEmpty()

    var activeTab by remember { mutableStateOf(VaultTab.BANK_ACCOUNTS) }
    var secretsUnlocked by remember { mutableStateOf(!hasBossPin) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<FinanceVaultItem?>(null) }
    var deleteTarget by remember { mutableStateOf<FinanceVaultItem?>(null) }

    val bankAccounts = remember(items) { items.filter { it.itemType == FinanceVaultType.BANK_ACCOUNT } }
    val cards = remember(items) { items.filter { it.itemType != FinanceVaultType.BANK_ACCOUNT } }
    val totalCreditLimit = remember(cards) { cards.sumOf { it.creditLimit } }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showPinDialog = false
                pinInput = ""
                pinError = null
            },
            containerColor = palette.card,
            icon = { Icon(Icons.Default.Lock, contentDescription = null, tint = palette.goldAccent) },
            title = { Text("Boss PIN Required", fontWeight = FontWeight.ExtraBold, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter your 4-digit Boss PIN to view full card numbers, CVV, and ATM/Card PINs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter(Char::isDigit).take(8); pinError = null },
                        label = { Text("Boss PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("vault_pin_input")
                    )
                    if (!pinError.isNullOrBlank()) {
                        Text(pinError!!, style = MaterialTheme.typography.labelSmall, color = LossCrimson)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onVerifyBossPin(pinInput)) {
                            secretsUnlocked = true
                            showPinDialog = false
                            pinInput = ""
                            pinError = null
                        } else {
                            pinError = "Incorrect Boss PIN."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                    modifier = Modifier.testTag("vault_pin_unlock_btn")
                ) {
                    Text("Unlock Secrets", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false; pinInput = ""; pinError = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showEditorDialog) {
        FinanceVaultEditorDialog(
            initialItem = editingItem,
            defaultType = if (activeTab == VaultTab.BANK_ACCOUNTS) FinanceVaultType.BANK_ACCOUNT else FinanceVaultType.CREDIT_CARD,
            onSave = { item ->
                showEditorDialog = false
                editingItem = null
                onSaveVaultItem(item)
            },
            onDismiss = {
                showEditorDialog = false
                editingItem = null
            }
        )
    }

    deleteTarget?.let { target ->
        CredConfirmDialog(
            title = "Delete ${target.institutionName}?",
            message = "Permanently deletes this saved Bank/Card record from your Boss Vault.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                deleteTarget = null
                onDeleteVaultItem(target.id)
            },
            onDismiss = { deleteTarget = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("finance_vault_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // HEADER VAULT HERO
            item {
                CredElevatedCard(borderColor = palette.goldAccent.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            JsonVectorAnimation(
                                rawJsonRes = R.raw.anim_vault_orbit,
                                size = 52.dp,
                                contentDescription = "Boss Bank and Cards Vault"
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "BOSS ONLY • BANK & CARDS VAULT",
                                    style = CredOverlineStyle,
                                    color = palette.goldAccent
                                )
                                Text(
                                    text = "${bankAccounts.size} Banks • ${cards.size} Cards",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = palette.textPrimary
                                )
                                if (totalCreditLimit > 0.0) {
                                    Text(
                                        text = "Total Credit Limit: ${formatInr(totalCreditLimit)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.mintInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (!secretsUnlocked && hasBossPin) showPinDialog = true
                                    else secretsUnlocked = !secretsUnlocked
                                },
                                modifier = Modifier.size(48.dp).testTag("vault_toggle_reveal_btn")
                            ) {
                                Icon(
                                    imageVector = if (secretsUnlocked) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (secretsUnlocked) "Mask sensitive details" else "Reveal sensitive details",
                                    tint = if (secretsUnlocked) palette.mintInk else palette.goldAccent
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VaultTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                Surface(
                                    onClick = { activeTab = tab },
                                    color = if (selected) palette.accentPurple else palette.cardMuted,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (selected) palette.accentPurple else palette.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("vault_tab_${tab.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) NeoOnAccent else palette.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    editingItem = null
                                    showEditorDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.3f).height(48.dp).testTag("vault_add_item_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (activeTab == VaultTab.BANK_ACCOUNTS) "Add Bank A/C" else "Add Card",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenShopDocuments,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.55f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("vault_open_shop_papers_btn")
                            ) {
                                Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Shop Papers", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = palette.goldAccent)
                            }
                        }
                    }
                }
            }

            if (activeTab == VaultTab.BANK_ACCOUNTS) {
                if (bankAccounts.isEmpty()) {
                    item {
                        EmptyStateVectorCard(
                            title = "No Bank Accounts Saved",
                            subtitle = "Save A/C No, IFSC & UPI ID here so you can 1-tap Copy or WhatsApp bank details anytime instead of asking for a cheque photo.",
                            rawJsonRes = R.raw.anim_empty_vault,
                            vectorRes = R.drawable.ic_bank_vault
                        )
                    }
                } else {
                    items(bankAccounts, key = { it.id }) { bank ->
                        CredElevatedCard(
                            borderColor = palette.accentBlue.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = palette.accentBlue.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = palette.accentBlue)
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = bank.institutionName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = palette.textPrimary
                                            )
                                            if (bank.holderName.isNotBlank()) {
                                                Text(
                                                    text = bank.holderName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary
                                                )
                                            }
                                        }
                                    }
                                    TextButton(onClick = {
                                        editingItem = bank
                                        showEditorDialog = true
                                    }) {
                                        Text("Edit", fontWeight = FontWeight.Bold, color = palette.mintInk)
                                    }
                                }

                                Surface(
                                    color = palette.cardMuted,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, palette.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(
                                            text = "A/C: ${if (secretsUnlocked) bank.numberOrAccount else bank.maskedNumber()}",
                                            style = CredMonoMediumStyle.copy(fontSize = 16.sp),
                                            fontWeight = FontWeight.Black,
                                            color = palette.textPrimary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            if (bank.ifscOrExpiry.isNotBlank()) {
                                                Text("IFSC: ${bank.ifscOrExpiry.uppercase()}", style = MaterialTheme.typography.labelMedium, color = palette.accentBlue, fontWeight = FontWeight.ExtraBold)
                                            }
                                            if (bank.branchOrCvv.isNotBlank()) {
                                                Text(bank.branchOrCvv, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                            }
                                        }
                                        if (bank.upiId.isNotBlank()) {
                                            Text("UPI: ${bank.upiId}", style = MaterialTheme.typography.bodySmall, color = palette.mintInk, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val text = bank.formattedShareableBankText(shopName)
                                            clipboardManager.setText(AnnotatedString(text))
                                            onShowMessage("Bank details copied! Ready to paste.")
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("vault_copy_bank_${bank.id}")
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Copy A/C", fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = {
                                            val text = bank.formattedShareableBankText(shopName)
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, text)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(intent, "Share Bank Details").apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("vault_share_bank_${bank.id}")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Share", fontWeight = FontWeight.ExtraBold)
                                    }
                                    IconButton(
                                        onClick = { deleteTarget = bank },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete bank account", tint = LossCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (cards.isEmpty()) {
                    item {
                        EmptyStateVectorCard(
                            title = "No Cards Saved",
                            subtitle = "Store Business Credit & Debit Cards with masked Number, CVV, PIN, Credit Limit & Due Day behind Boss PIN.",
                            rawJsonRes = R.raw.anim_empty_vault,
                            vectorRes = R.drawable.ic_bank_vault
                        )
                    }
                } else {
                    items(cards, key = { it.id }) { card ->
                        val isCredit = card.itemType == FinanceVaultType.CREDIT_CARD
                        val cardGradient = if (isCredit) {
                            listOf(Color(0xFF141820), Color(0xFF211C13), Color(0xFF17212C))
                        } else {
                            listOf(Color(0xFF101923), Color(0xFF132925), Color(0xFF161E29))
                        }
                        val accent = if (isCredit) Color(0xFFF0B44A) else Color(0xFF2AD39B)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Metallic Obsidian Virtual Card
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
                                shadowElevation = 10.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Brush.linearGradient(cardGradient))
                                        .padding(18.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        // Top Row: Card Name + Badge
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = card.institutionName.uppercase(),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (card.holderName.isNotBlank()) {
                                                    Text(
                                                        text = card.holderName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF9FB0C4)
                                                    )
                                                }
                                            }
                                            Surface(
                                                color = accent.copy(alpha = 0.18f),
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                                            ) {
                                                Text(
                                                    text = if (isCredit) "CREDIT CARD" else "DEBIT CARD",
                                                    style = CredOverlineStyle.copy(fontSize = 8.5.sp),
                                                    color = accent,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        // EMV Metallic Chip + 16-digit Mono Number
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_vault_card_chip),
                                                contentDescription = "EMV Card Chip",
                                                modifier = Modifier.size(38.dp, 28.dp)
                                            )
                                            Text(
                                                text = if (secretsUnlocked) {
                                                    card.numberOrAccount.ifBlank { "—" }.chunked(4).joinToString("  ")
                                                } else {
                                                    card.maskedNumber()
                                                },
                                                style = CredMonoMediumStyle.copy(fontSize = 17.sp, letterSpacing = 1.2.sp),
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        // Exp, CVV, PIN Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("VALID THRU", style = CredOverlineStyle.copy(fontSize = 8.sp), color = Color(0xFF708096))
                                                Text(
                                                    text = card.ifscOrExpiry.ifBlank { "—" },
                                                    style = CredMonoMediumStyle,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Column {
                                                Text("CVV", style = CredOverlineStyle.copy(fontSize = 8.sp), color = Color(0xFF708096))
                                                Text(
                                                    text = if (secretsUnlocked) card.branchOrCvv.ifBlank { "—" } else "•••",
                                                    style = CredMonoMediumStyle,
                                                    color = if (secretsUnlocked) Color(0xFFF0B44A) else Color(0xFF9FB0C4),
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("ATM / CARD PIN", style = CredOverlineStyle.copy(fontSize = 8.sp), color = Color(0xFF708096))
                                                Text(
                                                    text = if (secretsUnlocked) card.pinCode.ifBlank { "—" } else "••••",
                                                    style = CredMonoMediumStyle,
                                                    color = if (secretsUnlocked) Color(0xFFF0647A) else Color(0xFF9FB0C4),
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }

                                        // Credit Limit & Billing Cycle Strip
                                        if (card.creditLimit > 0.0 || card.dueDay > 0 || card.billingDay > 0) {
                                            Surface(
                                                color = Color.White.copy(alpha = 0.07f),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = if (card.creditLimit > 0.0) "Limit: ${formatInr(card.creditLimit)}" else "Card Cycle",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = accent
                                                        )
                                                        Text(
                                                            text = buildString {
                                                                if (card.billingDay > 0) append("Bill: ${card.billingDay}th")
                                                                if (card.dueDay > 0) {
                                                                    if (isNotEmpty()) append(" • ")
                                                                    append("Due: ${card.dueDay}th")
                                                                }
                                                            },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color(0xFFD1D9E4)
                                                        )
                                                    }
                                                    if (card.creditLimit > 0.0) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(4.dp)
                                                                .clip(CircleShape)
                                                                .background(Color.White.copy(alpha = 0.14f))
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth(0.32f)
                                                                    .height(4.dp)
                                                                    .clip(CircleShape)
                                                                    .background(accent)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Card Footer Action Strip (Unlock/Mask + Copy Last 4/Number + Edit + Delete)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (!secretsUnlocked && hasBossPin) showPinDialog = true
                                        else secretsUnlocked = !secretsUnlocked
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Icon(
                                        imageVector = if (secretsUnlocked) Icons.Default.VisibilityOff else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (secretsUnlocked) "Mask CVV/PIN" else "Unlock CVV/PIN",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        editingItem = card
                                        showEditorDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                IconButton(
                                    onClick = { deleteTarget = card },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete card", tint = LossCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceVaultEditorDialog(
    initialItem: FinanceVaultItem?,
    defaultType: String,
    onSave: (FinanceVaultItem) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var itemType by remember { mutableStateOf(initialItem?.itemType ?: defaultType) }
    var institutionName by remember { mutableStateOf(initialItem?.institutionName.orEmpty()) }
    var holderName by remember { mutableStateOf(initialItem?.holderName.orEmpty()) }
    var numberOrAccount by remember { mutableStateOf(initialItem?.numberOrAccount.orEmpty()) }
    var ifscOrExpiry by remember { mutableStateOf(initialItem?.ifscOrExpiry.orEmpty()) }
    var branchOrCvv by remember { mutableStateOf(initialItem?.branchOrCvv.orEmpty()) }
    var pinCode by remember { mutableStateOf(initialItem?.pinCode.orEmpty()) }
    var upiId by remember { mutableStateOf(initialItem?.upiId.orEmpty()) }
    var creditLimitText by remember { mutableStateOf(initialItem?.creditLimit?.takeIf { it > 0.0 }?.toLong()?.toString().orEmpty()) }
    var billingDayText by remember { mutableStateOf(initialItem?.billingDay?.takeIf { it > 0 }?.toString().orEmpty()) }
    var dueDayText by remember { mutableStateOf(initialItem?.dueDay?.takeIf { it > 0 }?.toString().orEmpty()) }
    var notes by remember { mutableStateOf(initialItem?.notes.orEmpty()) }

    val isBank = itemType == FinanceVaultType.BANK_ACCOUNT

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initialItem != null) "Edit Vault Record" else "Add to Boss Finance Vault",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        FinanceVaultType.BANK_ACCOUNT to "Bank A/C",
                        FinanceVaultType.CREDIT_CARD to "Credit Card",
                        FinanceVaultType.DEBIT_CARD to "Debit Card"
                    ).forEach { (typeKey, lbl) ->
                        val active = itemType == typeKey
                        Surface(
                            onClick = { itemType = typeKey },
                            color = if (active) palette.accentPurple else palette.cardMuted,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) palette.accentPurple else palette.border),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) NeoOnAccent else palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = institutionName,
                    onValueChange = { institutionName = it.take(100) },
                    label = { Text(if (isBank) "Bank Name (e.g. HDFC Current) *" else "Card Label (e.g. SBI Business CC) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("vault_institution_input")
                )
                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it.take(100) },
                    label = { Text(if (isBank) "Account Holder / Firm Name" else "Name on Card") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = numberOrAccount,
                    onValueChange = { numberOrAccount = it.take(40) },
                    label = { Text(if (isBank) "Account Number" else "16-Digit Card Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("vault_number_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = ifscOrExpiry,
                        onValueChange = { ifscOrExpiry = it.take(20) },
                        label = { Text(if (isBank) "IFSC Code" else "Expiry (MM/YY)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = branchOrCvv,
                        onValueChange = { branchOrCvv = it.take(if (isBank) 60 else 4) },
                        label = { Text(if (isBank) "Branch Name" else "CVV") },
                        keyboardOptions = if (isBank) KeyboardOptions.Default else KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isBank) {
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it.take(80) },
                        label = { Text("Linked UPI ID (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = pinCode,
                            onValueChange = { pinCode = it.filter(Char::isDigit).take(8) },
                            label = { Text("Card PIN") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = creditLimitText,
                            onValueChange = { creditLimitText = it.filter(Char::isDigit).take(10) },
                            label = { Text("Limit ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = billingDayText,
                            onValueChange = { billingDayText = it.filter(Char::isDigit).take(2) },
                            label = { Text("Bill Day (1-31)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dueDayText,
                            onValueChange = { dueDayText = it.filter(Char::isDigit).take(2) },
                            label = { Text("Due Day (1-31)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(200) },
                    label = { Text("Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            onSave(
                                (initialItem ?: FinanceVaultItem()).copy(
                                    itemType = itemType,
                                    institutionName = institutionName.trim(),
                                    holderName = holderName.trim(),
                                    numberOrAccount = numberOrAccount.trim(),
                                    ifscOrExpiry = ifscOrExpiry.trim(),
                                    branchOrCvv = branchOrCvv.trim(),
                                    pinCode = pinCode.trim(),
                                    upiId = upiId.trim(),
                                    creditLimit = creditLimitText.toDoubleOrNull() ?: 0.0,
                                    billingDay = (billingDayText.toIntOrNull() ?: 0).coerceIn(0, 31),
                                    dueDay = (dueDayText.toIntOrNull() ?: 0).coerceIn(0, 31),
                                    notes = notes.trim()
                                )
                            )
                        },
                        enabled = institutionName.trim().isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("vault_save_btn")
                    ) {
                        Text("Save to Vault", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
