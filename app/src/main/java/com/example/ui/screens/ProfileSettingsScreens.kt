package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.Product
import com.example.data.model.ScreenPermission
import com.example.data.model.StaffExpenseEntry
import com.example.data.model.StaffMember
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredCircleTextBadge
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.SignaturePreviewBox
import com.example.ui.components.SubScreenScaffold
import com.example.ui.components.TrainingTipBanner
import com.example.ui.localization.Strings
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderObsidian
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltOnContainer
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralOnContainer
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkMutedOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SkyPositive
import com.example.ui.theme.SkyPositiveBg
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import com.example.ui.util.GstinValidator
import com.example.ui.util.VisitingCardGenerator
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateOnly
import com.example.ui.util.formatInr
import com.example.ui.viewmodel.UiState

@Composable
fun ProfileScreen(
    strings: Strings,
    workspaceOwnerUid: String,
    profileState: UiState<BusinessProfile?>,
    staffState: UiState<List<StaffMember>>,
    activeStaff: StaffMember?,
    trainingMode: Boolean,
    onSaveProfile: (BusinessProfile) -> Unit,
    onOpenSignaturePad: (String) -> Unit,
    onOpenStaffApprovals: () -> Unit,
    onOpenSettingsTraining: () -> Unit,
    onSwitchOperator: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    val profile = (profileState as? UiState.Success)?.data
    val staffList = (staffState as? UiState.Success)?.data ?: emptyList()
    val pendingCount = staffList.count { it.verificationStatus == "PENDING" }
    val isBoss = activeStaff?.role == "BOSS" || activeStaff?.id == "boss_default"
    val shopCode = profile?.shopCode?.ifBlank { BusinessProfile.defaultShopCodeForUid(workspaceOwnerUid) }
        ?: BusinessProfile.defaultShopCodeForUid(workspaceOwnerUid)

    // Strictly manual — NO pre-filled Google email or store names!
    var businessName by remember(profile) { mutableStateOf(profile?.businessName ?: "") }
    var ownerName by remember(profile) { mutableStateOf(profile?.ownerName ?: "") }
    var businessAddress by remember(profile) { mutableStateOf(profile?.businessAddress ?: "") }
    var businessCategory by remember(profile) { mutableStateOf(profile?.businessCategory ?: "") }
    var gstNumber by remember(profile) { mutableStateOf(profile?.gstNumber ?: "") }
    var mobileNumber by remember(profile) { mutableStateOf(profile?.mobileNumber ?: "") }
    var upiId by remember(profile) { mutableStateOf(profile?.upiId ?: "") }
    var bossPin by remember(profile) { mutableStateOf(profile?.bossPin ?: "") }
    var newRangeText by remember { mutableStateOf("") }
    val ranges = remember(profile) {
        mutableStateListOf<String>().apply {
            addAll(profile?.itemCodeRanges ?: BusinessProfile.DEFAULT_ITEM_CODE_RANGES)
        }
    }

    val gstAnalysis = remember(gstNumber) { GstinValidator.analyze(gstNumber) }
    val liveDraftProfile = remember(
        profile, shopCode, businessName, ownerName, businessAddress, businessCategory, gstNumber, mobileNumber, upiId
    ) {
        (profile ?: BusinessProfile()).copy(
            shopCode = shopCode,
            businessName = businessName,
            ownerName = ownerName,
            businessAddress = businessAddress,
            businessCategory = businessCategory,
            gstNumber = gstNumber,
            mobileNumber = mobileNumber,
            upiId = upiId
        )
    }
    val cardPreviewBitmap = remember(
        liveDraftProfile.businessName,
        liveDraftProfile.ownerName,
        liveDraftProfile.businessAddress,
        liveDraftProfile.businessCategory,
        liveDraftProfile.gstNumber,
        liveDraftProfile.mobileNumber,
        liveDraftProfile.upiId,
        liveDraftProfile.shopCode
    ) {
        VisitingCardGenerator.renderCardBitmap(liveDraftProfile)
    }

    val clipboard = LocalClipboardManager.current
    var codeCopied by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (trainingMode) {
            item {
                TrainingTipBanner(
                    visible = true,
                    text = "Tip: Dukaan ki saari details (Naam, GST, Address, UPI, Signature) bharein. GSTIN auto-check hoga aur 1-tap Digital Visiting Card WhatsApp par share kar sakte hain."
                )
            }
        }

        // Midnight Obsidian Executive Shop Identity Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, Color(0xFFF5C451).copy(alpha = 0.35f)),
                shadowElevation = 14.dp,
                color = Color(0xFF0B1020),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0B1020), Color(0xFF151E38), Color(0xFF0E2430))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(AuroraPurple, AuroraCyan))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val initials = businessName.trim().split(" ").filter { it.isNotBlank() }
                                        .take(2).joinToString("") { it.first().uppercase() }.ifBlank { "VF" }
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                                Column {
                                    Text(
                                        text = businessCategory.ifBlank { "WHOLESALE BUSINESS STUDIO" }.uppercase(),
                                        style = CredOverlineStyle,
                                        color = Color(0xFFF5C451),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = businessName.ifBlank { "Set Your Shop Name" },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (ownerName.isNotBlank()) {
                                        Text(
                                            text = "Prop. $ownerName",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFCBD5E1)
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = if (gstAnalysis.isFullyValid) AuroraEmerald.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (gstAnalysis.isFullyValid) AuroraEmerald.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.2f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (gstAnalysis.isFullyValid) Icons.Default.Verified else Icons.Default.Storefront,
                                        contentDescription = null,
                                        tint = if (gstAnalysis.isFullyValid) Color(0xFF34D399) else Color(0xFFF5C451),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (gstAnalysis.isFullyValid) "GST OK" else if (isBoss) "BOSS" else "STAFF",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (isBoss) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("WHOLESALE SHOP CODE", style = CredOverlineStyle, color = Color(0xFF94A3B8))
                                    Text(
                                        text = shopCode,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                                Surface(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(shopCode))
                                        codeCopied = true
                                    },
                                    color = Color.White.copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, Color(0xFFF5C451).copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("copy_shop_code_profile")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (codeCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                            contentDescription = strings.copyShopCode,
                                            tint = Color(0xFFF5C451),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (codeCopied) "Copied!" else strings.copyShopCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFF5C451)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Digital Business Visiting Card Studio
        item {
            CredElevatedCard(elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = palette.accentPurple, modifier = Modifier.size(20.dp))
                            Column {
                                Text("DIGITAL BUSINESS VISITING CARD", style = CredOverlineStyle, color = palette.accentPurple)
                                Text(
                                    text = "Live preview with UPI QR & GST badge",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.border),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1200f / 680f)
                            .testTag("digital_visiting_card_preview")
                    ) {
                        Image(
                            bitmap = cardPreviewBitmap.asImageBitmap(),
                            contentDescription = "Digital Business Visiting Card preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                VisitingCardGenerator.saveCardPng(context, liveDraftProfile)
                                    .onSuccess { file ->
                                        VisitingCardGenerator.shareCardFile(
                                            context = context,
                                            file = file,
                                            mimeType = "image/png",
                                            caption = VisitingCardGenerator.buildTextIntro(liveDraftProfile),
                                            preferWhatsApp = true
                                        )
                                    }
                                    .onFailure {
                                        Toast.makeText(context, "Could not generate card image", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("share_card_wa_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("WhatsApp", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                VisitingCardGenerator.saveCardPng(context, liveDraftProfile)
                                    .onSuccess { file ->
                                        VisitingCardGenerator.shareCardFile(
                                            context = context,
                                            file = file,
                                            mimeType = "image/png",
                                            caption = VisitingCardGenerator.buildTextIntro(liveDraftProfile),
                                            preferWhatsApp = false
                                        )
                                    }
                                    .onFailure {
                                        Toast.makeText(context, "Could not generate PNG card", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_card_png_btn")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = palette.accentPurple, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PNG", color = palette.accentPurple, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                VisitingCardGenerator.saveCardPdf(context, liveDraftProfile)
                                    .onSuccess { file ->
                                        VisitingCardGenerator.shareCardFile(
                                            context = context,
                                            file = file,
                                            mimeType = "application/pdf",
                                            caption = VisitingCardGenerator.buildTextIntro(liveDraftProfile),
                                            preferWhatsApp = false
                                        )
                                    }
                                    .onFailure {
                                        Toast.makeText(context, "Could not generate PDF card", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_card_pdf_btn")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", color = palette.accentBlue, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Settings & Staff Verification Shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenSettingsTraining,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(52.dp).testTag("open_settings_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.navSettings, fontWeight = FontWeight.Bold)
                }
                if (isBoss) {
                    Button(
                        onClick = onOpenStaffApprovals,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f).height(52.dp).testTag("open_staff_approvals_button")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (pendingCount > 0) "Staff ($pendingCount Pending)" else "Staff Access",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Smart GSTIN Checksum & Official Portal Verification Card
        item {
            CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SMART GSTIN & TAX IDENTITY", style = CredOverlineStyle, color = palette.accentEmerald)
                        if (!gstAnalysis.isEmpty) {
                            val badgeColor = when {
                                gstAnalysis.isFullyValid -> AuroraEmerald
                                gstAnalysis.hasValidLength -> LossCrimson
                                else -> AuroraAmber
                            }
                            Surface(
                                color = badgeColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = when {
                                        gstAnalysis.isFullyValid -> "CHECKSUM VERIFIED"
                                        gstAnalysis.hasValidLength -> "INVALID CHECKSUM"
                                        else -> "${gstAnalysis.normalized.length}/15 CHARS"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = gstNumber,
                        onValueChange = { gstNumber = it.filter { ch -> ch.isLetterOrDigit() }.uppercase().take(15) },
                        label = { Text("${strings.gstNumber} (15-Char GSTIN)") },
                        placeholder = { Text("e.g. 24AAACC1206D1ZM") },
                        singleLine = true,
                        isError = gstAnalysis.hasValidLength && !gstAnalysis.isFullyValid,
                        trailingIcon = {
                            if (gstAnalysis.isFullyValid) {
                                Icon(Icons.Default.Verified, contentDescription = "Valid GSTIN", tint = AuroraEmerald)
                            } else if (gstAnalysis.hasValidLength) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = "Invalid GSTIN", tint = LossCrimson)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_gst_input")
                    )

                    Text(
                        text = gstAnalysis.helperMessage,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (gstAnalysis.isFullyValid || gstAnalysis.hasValidLength) FontWeight.SemiBold else FontWeight.Normal,
                        color = when {
                            gstAnalysis.isFullyValid -> palette.accentEmerald
                            gstAnalysis.hasValidLength -> LossCrimson
                            else -> palette.textSecondary
                        }
                    )

                    if (gstAnalysis.stateName.isNotBlank() || gstAnalysis.pan.isNotBlank() || gstAnalysis.entityTypeLabel.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (gstAnalysis.stateName.isNotBlank()) {
                                Surface(
                                    color = palette.accentBlue.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "State: ${gstAnalysis.stateCode} • ${gstAnalysis.stateName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accentBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (gstAnalysis.pan.isNotBlank()) {
                                Surface(
                                    color = palette.accentPurple.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "PAN: ${gstAnalysis.pan}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accentPurple,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (gstAnalysis.entityTypeLabel.isNotBlank()) {
                                Surface(
                                    color = palette.accentEmerald.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.accentEmerald.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = gstAnalysis.entityTypeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accentEmerald,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Business Profile Details Form
        item {
            CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.businessProfile.uppercase(),
                        style = CredOverlineStyle,
                        color = palette.accentPurple
                    )
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text(strings.businessName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_business_name")
                    )
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text(strings.ownerName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = businessAddress,
                        onValueChange = { businessAddress = it },
                        label = { Text(strings.businessAddress) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = businessCategory,
                            onValueChange = { businessCategory = it },
                            label = { Text(strings.businessCategory) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { mobileNumber = it },
                            label = { Text(strings.mobileNumber) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("${strings.upiId} (for Bill & Visiting Card QR)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_upi_input")
                    )

                    if (isBoss) {
                        OutlinedTextField(
                            value = bossPin,
                            onValueChange = { bossPin = it.filter(Char::isDigit).take(8) },
                            label = { Text("Boss Security PIN (4+ digits)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("profile_boss_pin_input")
                        )
                    }

                    Text(
                        text = strings.ownerSignature.uppercase(),
                        style = CredOverlineStyle,
                        color = palette.textSecondary
                    )
                    SignaturePreviewBox(
                        strokesData = profile?.signatureStrokes ?: "",
                        placeholderText = "Tap to draw your signature on full screen",
                        onClick = { onOpenSignaturePad(profile?.signatureStrokes ?: "") }
                    )
                    OutlinedButton(
                        onClick = { onOpenSignaturePad(profile?.signatureStrokes ?: "") },
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Draw, contentDescription = null, tint = palette.accentPurple)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.openSignaturePad, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                (profile ?: BusinessProfile()).copy(
                                    shopCode = shopCode,
                                    bossPin = bossPin,
                                    businessName = businessName.trim(),
                                    ownerName = ownerName.trim(),
                                    businessAddress = businessAddress.trim(),
                                    businessCategory = businessCategory.trim(),
                                    gstNumber = gstNumber.trim().uppercase(),
                                    mobileNumber = mobileNumber.trim(),
                                    upiId = upiId.trim(),
                                    itemCodeRanges = ranges.toList()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_profile_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.save, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Item Code Ranges Card
        item {
            CredBracketCard(bracketColor = palette.accentPurple, elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.itemCodeRangesTitle.uppercase(),
                        style = CredOverlineStyle,
                        color = palette.accentPurple
                    )
                    ranges.forEachIndexed { idx, entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = palette.cardMuted, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry,
                                    style = CredMonoMediumStyle,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            IconButton(onClick = { ranges.removeAt(idx) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove range", tint = LossCrimson)
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newRangeText,
                            onValueChange = { newRangeText = it },
                            label = { Text("Add e.g. 501-599:Cosmetics") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (newRangeText.contains(":") && newRangeText.contains("-")) {
                                    ranges.add(newRangeText.trim())
                                    newRangeText = ""
                                }
                            },
                            enabled = newRangeText.contains(":") && newRangeText.contains("-"),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Add", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Switch Operator & Disconnect Google
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSwitchOperator,
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = palette.textPrimary)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.switchOperator, maxLines = 1, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onSignOut,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LossCrimson),
                    border = BorderStroke(1.dp, LossCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.signOut, maxLines = 1, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StaffApprovalScreen(
    strings: Strings,
    language: AppLanguage,
    shopCode: String,
    staffList: List<StaffMember>,
    staffExpenses: List<StaffExpenseEntry> = emptyList(),
    activeStaffId: String?,
    onCreateDirectStaff: (
        name: String,
        phone: String,
        email: String,
        password: String,
        role: String,
        allowedScreens: List<ScreenPermission>,
        monthlySalary: Double
    ) -> Unit,
    onApproveStaff: (StaffMember, List<ScreenPermission>) -> Unit,
    onRejectStaff: (StaffMember) -> Unit,
    onDeleteStaff: (StaffMember) -> Unit,
    onUpdateSalarySetup: (StaffMember, Double, Long, Int) -> Unit = { _, _, _, _ -> },
    onAddStaffExpense: (StaffMember, String, Double, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    onDeleteStaffExpense: (String) -> Unit = {},
    onSettleSalaryCycle: (StaffMember, List<StaffExpenseEntry>, Int, Double, String, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onSwitchToStaff: (String) -> Unit,
    onBack: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var codeCopied by remember { mutableStateOf(false) }

    val nonBossStaff = remember(staffList) { staffList.filter { it.id != "boss_default" && it.role != "BOSS" } }
    var staffToDelete by remember { mutableStateOf<StaffMember?>(null) }

    // Days-Based Payroll & Kharcha Dialog States
    var salarySetupTarget by remember { mutableStateOf<StaffMember?>(null) }
    var salaryMonthlyInput by remember { mutableStateOf("") }
    var salaryDaysWorkedInput by remember { mutableStateOf("0") }
    var salaryAbsentInput by remember { mutableStateOf("0") }

    var kharchaTarget by remember { mutableStateOf<StaffMember?>(null) }
    var kharchaType by remember { mutableStateOf("ADVANCE") }
    var kharchaAmountInput by remember { mutableStateOf("") }
    var kharchaNoteInput by remember { mutableStateOf("") }
    var kharchaLogCashbook by remember { mutableStateOf(true) }

    var settleTarget by remember { mutableStateOf<StaffMember?>(null) }
    var settleNoteInput by remember { mutableStateOf("Gaav Settlement / Full Cycle Payout") }
    var settleLogCashbook by remember { mutableStateOf(true) }

    val nowMs = remember(staffList, staffExpenses) { System.currentTimeMillis() }
    val payrollTotals = remember(nonBossStaff, staffExpenses, nowMs) {
        var accrued = 0.0
        var deductions = 0.0
        var netPayable = 0.0
        nonBossStaff.forEach { m ->
            val sum = m.calculateSalarySummary(nowMs, staffExpenses)
            accrued += sum.grossEarned
            deductions += sum.totalDeductions
            netPayable += sum.netPayable
        }
        Triple(accrued, deductions, netPayable)
    }

    // 1-step Boss Direct Staff Creation state
    var showCreateForm by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newMonthlySalary by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf("BILLING") }
    val newPerms = remember {
        mutableStateListOf(ScreenPermission.SALES, ScreenPermission.STOCK, ScreenPermission.CUSTOMERS)
    }

    staffToDelete?.let { member ->
        CredConfirmDialog(
            title = "Remove Staff Account?",
            message = "Revoke access and delete \"${member.name}\" (${member.phone.ifBlank { member.email }})?",
            confirmLabel = strings.deleteProduct,
            dismissLabel = strings.cancel,
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                onDeleteStaff(member)
                staffToDelete = null
            },
            onDismiss = { staffToDelete = null }
        )
    }

    // Modal 1: Salary & Gaav Cycle Setup
    salarySetupTarget?.let { member ->
        AlertDialog(
            onDismissRequest = { salarySetupTarget = null },
            containerColor = SurfacePure,
            title = {
                Text(
                    text = "Salary & Cycle • ${member.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Set monthly salary (30-day rate) and current cycle days (e.g. 100 or 150 days before gaav settlement).",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    OutlinedTextField(
                        value = salaryMonthlyInput,
                        onValueChange = { salaryMonthlyInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Monthly Salary (₹) *") },
                        supportingText = {
                            val mVal = salaryMonthlyInput.toDoubleOrNull() ?: 0.0
                            if (mVal > 0.0) Text("Daily rate = ${formatInr(mVal / 30.0)} / day")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("staff_salary_monthly_input")
                    )
                    Text("QUICK CYCLE START PRESETS", style = CredOverlineStyle, color = InkSecondary)
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(0, 30, 90, 100, 150)) { presetDays ->
                            val selected = salaryDaysWorkedInput.toIntOrNull() == presetDays
                            FilterChip(
                                selected = selected,
                                onClick = { salaryDaysWorkedInput = presetDays.toString() },
                                label = { Text(if (presetDays == 0) "Today" else "${presetDays}d ago", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ObsidianPrimary,
                                    selectedLabelColor = ObsidianOnPrimary,
                                    containerColor = SurfaceMuted
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = salaryDaysWorkedInput,
                            onValueChange = { salaryDaysWorkedInput = it.filter(Char::isDigit).take(4) },
                            label = { Text("Elapsed Days") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("staff_cycle_days_input")
                        )
                        OutlinedTextField(
                            value = salaryAbsentInput,
                            onValueChange = { salaryAbsentInput = it.filter(Char::isDigit).take(3) },
                            label = { Text("Absent Days") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("staff_absent_days_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mSalary = (salaryMonthlyInput.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                        val elapsed = (salaryDaysWorkedInput.toIntOrNull() ?: 0).coerceAtLeast(0)
                        val absent = (salaryAbsentInput.toIntOrNull() ?: 0).coerceAtLeast(0)
                        val startMs = System.currentTimeMillis() - elapsed.toLong() * 86_400_000L
                        onUpdateSalarySetup(member, mSalary, startMs, absent)
                        salarySetupTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                    modifier = Modifier.testTag("staff_salary_save_button")
                ) {
                    Text("Save Salary", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { salarySetupTarget = null }) { Text(strings.cancel) }
            }
        )
    }

    // Modal 2: + Add Staff Kharcha / Mobile Recharge / Shop Goods / Cash Advance
    kharchaTarget?.let { member ->
        val kharchaTypes = listOf(
            "ADVANCE" to "Cash Advance",
            "RECHARGE" to "Mobile Recharge",
            "GOODS" to "Shop Goods",
            "EXPENSE" to "Other Kharcha"
        )
        AlertDialog(
            onDismissRequest = { kharchaTarget = null },
            containerColor = SurfacePure,
            title = {
                Text(
                    text = "Add Deduction • ${member.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("DEDUCTION CATEGORY", style = CredOverlineStyle, color = InkSecondary)
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(kharchaTypes) { (code, label) ->
                            FilterChip(
                                selected = kharchaType == code,
                                onClick = { kharchaType = code },
                                label = { Text(label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ObsidianPrimary,
                                    selectedLabelColor = ObsidianOnPrimary,
                                    containerColor = SurfaceMuted
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = kharchaAmountInput,
                        onValueChange = { kharchaAmountInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("staff_kharcha_amount_input")
                    )
                    OutlinedTextField(
                        value = kharchaNoteInput,
                        onValueChange = { kharchaNoteInput = it },
                        label = { Text("Note (e.g. Jio ₹299 / 2kg Sugar / Cash)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("staff_kharcha_note_input")
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = kharchaLogCashbook,
                            onCheckedChange = { kharchaLogCashbook = it }
                        )
                        Text(
                            text = "Also record as Cash Out in Galla Cashbook",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = kharchaAmountInput.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onAddStaffExpense(member, kharchaType, amt, kharchaNoteInput.trim(), kharchaLogCashbook)
                            kharchaTarget = null
                            kharchaAmountInput = ""
                            kharchaNoteInput = ""
                        }
                    },
                    enabled = (kharchaAmountInput.toDoubleOrNull() ?: 0.0) > 0.0,
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                    modifier = Modifier.testTag("staff_kharcha_save_button")
                ) {
                    Text("Save Deduction", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { kharchaTarget = null }) { Text(strings.cancel) }
            }
        )
    }

    // Modal 3: Settle Full Cycle (Gaav Hisab)
    settleTarget?.let { member ->
        val summary = member.calculateSalarySummary(System.currentTimeMillis(), staffExpenses)
        AlertDialog(
            onDismissRequest = { settleTarget = null },
            containerColor = SurfacePure,
            title = {
                Text(
                    text = "Settle Cycle (Gaav Hisab) • ${member.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = SurfaceMuted,
                        border = BorderStroke(1.dp, BorderHairline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Worked ${summary.elapsedDays} days - ${summary.absentDays} absent = ${summary.payableDays} payable days",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = "Gross Earned (@ ${formatInr(summary.dailyRate)}/day): ${formatInr(summary.grossEarned)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Text(
                                text = "Total Deductions (${summary.activeEntries.size} entries): -${formatInr(summary.totalDeductions)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = LossCrimson,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "Net Payable Now: ${formatInr(summary.netPayable)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ObsidianPrimary
                            )
                        }
                    }
                    OutlinedTextField(
                        value = settleNoteInput,
                        onValueChange = { settleNoteInput = it },
                        label = { Text("Settlement Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = settleLogCashbook,
                            onCheckedChange = { settleLogCashbook = it }
                        )
                        Text(
                            text = "Log Net Payout (${formatInr(summary.netPayable.coerceAtLeast(0.0))}) in Cashbook",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary
                        )
                    }
                    Text(
                        text = "This marks ${summary.activeEntries.size} active deductions as settled and starts a fresh salary cycle from today.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSettleSalaryCycle(
                            member,
                            summary.activeEntries,
                            summary.payableDays,
                            summary.netPayable,
                            settleNoteInput.trim(),
                            settleLogCashbook
                        )
                        settleTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                    modifier = Modifier.testTag("staff_settle_confirm_button")
                ) {
                    Text("Settle & Start Fresh", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { settleTarget = null }) { Text(strings.cancel) }
            }
        )
    }

    SubScreenScaffold(
        title = strings.staffManagement,
        subtitle = "Access, Days-Based Salary & Kharcha Ledger",
        onBack = onBack
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier.fillMaxSize().testTag("staff_approval_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total Staff Payroll Summary Card
            item {
                CredObsidianCard(elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("SHOP CODE • $shopCode", style = CredOverlineStyle, color = InkMutedOnDark)
                                Text(
                                    text = "Staff Payroll & Access",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianOnPrimary
                                )
                            }
                            Surface(
                                onClick = {
                                    clipboard.setText(AnnotatedString(shopCode))
                                    codeCopied = true
                                },
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, GoldBrightOnDark.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("copy_shop_code_staff")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (codeCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                        contentDescription = strings.copyShopCode,
                                        tint = GoldBrightOnDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (codeCopied) "Copied" else strings.copyShopCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldBrightOnDark
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, BorderObsidian),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("ACCRUED", style = CredOverlineStyle, color = InkMutedOnDark)
                                    Text(formatCompactInr(payrollTotals.first), style = CredMonoMediumStyle, color = ObsidianOnPrimary)
                                }
                            }
                            Surface(
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, BorderObsidian),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("KHARCHA", style = CredOverlineStyle, color = InkMutedOnDark)
                                    Text("-${formatCompactInr(payrollTotals.second)}", style = CredMonoMediumStyle, color = ObsidianOnPrimary)
                                }
                            }
                            Surface(
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, BorderObsidian),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("NET PAYABLE", style = CredOverlineStyle, color = InkMutedOnDark)
                                    Text(formatCompactInr(payrollTotals.third), style = CredMonoMediumStyle, color = GoldBrightOnDark)
                                }
                            }
                        }
                    }
                }
            }

            // 1-Step Boss Direct Staff Creation
            item {
                CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("INSTANT STAFF ACCOUNT", style = CredOverlineStyle, color = InkSecondary)
                                Text(
                                    text = "Create Staff & Assign Duties",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkPrimary
                                )
                            }
                            Button(
                                onClick = { showCreateForm = !showCreateForm },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ObsidianPrimary,
                                    contentColor = GoldBrightOnDark
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("toggle_create_staff_button")
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(if (showCreateForm) "Close" else "+ New Staff", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (showCreateForm) {
                            HorizontalDivider(color = BorderHairline)
                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                label = { Text("Staff Full Name *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("direct_staff_name")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newPhone,
                                    onValueChange = { newPhone = it },
                                    label = { Text("Mobile Number *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("direct_staff_phone")
                                )
                                OutlinedTextField(
                                    value = newPassword,
                                    onValueChange = { newPassword = it },
                                    label = { Text("PIN / Password *") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("direct_staff_password")
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newEmail,
                                    onValueChange = { newEmail = it },
                                    label = { Text("Email (Optional)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.2f)
                                )
                                OutlinedTextField(
                                    value = newMonthlySalary,
                                    onValueChange = { newMonthlySalary = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text("Monthly ₹") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.9f).testTag("direct_staff_salary")
                                )
                            }

                            Text("STAFF ROLE", style = CredOverlineStyle, color = InkSecondary)
                            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("BILLING", "INVENTORY", "SALES", "DELIVERY", "STAFF")) { role ->
                                    FilterChip(
                                        selected = newRole == role,
                                        onClick = {
                                            newRole = role
                                            newPerms.clear()
                                            when (role) {
                                                "INVENTORY" -> newPerms.addAll(listOf(ScreenPermission.STOCK, ScreenPermission.PURCHASE))
                                                "SALES", "BILLING" -> newPerms.addAll(listOf(ScreenPermission.SALES, ScreenPermission.STOCK, ScreenPermission.CUSTOMERS))
                                                "DELIVERY" -> newPerms.addAll(listOf(ScreenPermission.CUSTOMERS, ScreenPermission.CASHBOOK))
                                                else -> newPerms.addAll(listOf(ScreenPermission.SALES, ScreenPermission.STOCK))
                                            }
                                        },
                                        label = { Text(role, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ObsidianPrimary,
                                            selectedLabelColor = GoldBrightOnDark,
                                            containerColor = SurfaceMuted
                                        )
                                    )
                                }
                            }

                            Text("ASSIGN DUTIES / ALLOWED SCREENS", style = CredOverlineStyle, color = InkSecondary)
                            ScreenPermission.entries.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { perm ->
                                        val checked = newPerms.contains(perm)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = { nowChecked ->
                                                    if (nowChecked) {
                                                        if (!newPerms.contains(perm)) newPerms.add(perm)
                                                    } else {
                                                        newPerms.remove(perm)
                                                    }
                                                }
                                            )
                                            Text(
                                                text = perm.label(language),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onCreateDirectStaff(
                                        newName,
                                        newPhone,
                                        newEmail,
                                        newPassword,
                                        newRole,
                                        newPerms.toList(),
                                        newMonthlySalary.toDoubleOrNull() ?: 0.0
                                    )
                                    newName = ""
                                    newPhone = ""
                                    newEmail = ""
                                    newPassword = ""
                                    newMonthlySalary = ""
                                    showCreateForm = false
                                },
                                enabled = newName.isNotBlank() && (newPhone.isNotBlank() || newEmail.isNotBlank()) && newPassword.length >= 4 && newPerms.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = GoldBrightOnDark),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_create_staff_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Create & Activate Staff", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            if (nonBossStaff.isEmpty()) {
                item {
                    CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No staff accounts yet. Tap '+ New Staff' above or share Shop Code $shopCode.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(nonBossStaff, key = { it.id.ifBlank { it.authUid } }) { member ->
                    val isPending = member.verificationStatus == "PENDING"
                    val isRejected = member.verificationStatus == "REJECTED" || !member.isActive
                    val salarySummary = remember(member, staffExpenses, nowMs) {
                        member.calculateSalarySummary(nowMs, staffExpenses)
                    }
                    val selectedPerms = remember(member) {
                        mutableStateListOf<ScreenPermission>().apply {
                            val existing = member.allowedScreens.mapNotNull { name ->
                                ScreenPermission.entries.firstOrNull { it.name == name }
                            }
                            if (existing.isNotEmpty()) {
                                addAll(existing)
                            } else {
                                when (member.role) {
                                    "INVENTORY" -> addAll(listOf(ScreenPermission.STOCK, ScreenPermission.PURCHASE, ScreenPermission.SALES))
                                    "SALES", "BILLING" -> addAll(listOf(ScreenPermission.SALES, ScreenPermission.CUSTOMERS, ScreenPermission.STOCK))
                                    else -> addAll(listOf(ScreenPermission.STOCK, ScreenPermission.SALES))
                                }
                            }
                        }
                    }

                    CredBracketCard(
                        bracketColor = if (isPending) WarningAmber else ObsidianPrimary,
                        elevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CredCircleTextBadge(
                                    text = member.name.take(2).uppercase().ifBlank { "ST" },
                                    size = 38.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${member.name} (${member.role})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            member.phone.takeIf(String::isNotBlank),
                                            member.email.takeIf(String::isNotBlank)
                                        ).joinToString(" • ").ifBlank { "No contact" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                Surface(
                                    color = when {
                                        isPending -> WarningAmberBg
                                        isRejected -> LossCrimsonBg
                                        else -> SurfaceMuted
                                    },
                                    border = BorderStroke(1.dp, BorderHairline),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = when {
                                            isPending -> strings.pendingBadge
                                            isRejected -> "BLOCKED"
                                            else -> strings.approvedBadge
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isPending -> WarningAmber
                                            isRejected -> LossCrimson
                                            else -> InkPrimary
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Days-Based Salary & Kharcha Ledger Block
                            Surface(
                                color = SurfaceMuted,
                                border = BorderStroke(1.dp, BorderHairline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("DAYS-BASED SALARY & KHARCHA", style = CredOverlineStyle, color = InkSecondary)
                                            Text(
                                                text = if (member.monthlySalary > 0.0) {
                                                    "${formatInr(member.monthlySalary)}/mo • ${formatInr(salarySummary.dailyRate)}/day"
                                                } else {
                                                    "Tap Salary Setup to configure"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "Cycle: ${salarySummary.elapsedDays}d • Absent: ${salarySummary.absentDays}d • Payable: ${salarySummary.payableDays}d",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("NET PAYABLE", style = CredOverlineStyle, color = InkSecondary)
                                            Text(
                                                text = formatInr(salarySummary.netPayable),
                                                style = CredMonoMediumStyle,
                                                color = if (salarySummary.netPayable < 0) LossCrimson else ObsidianPrimary
                                            )
                                        }
                                    }

                                    if (salarySummary.totalDeductions > 0.0) {
                                        val breakdown = buildList {
                                            if (salarySummary.totalAdvance > 0) add("Advance ${formatCompactInr(salarySummary.totalAdvance)}")
                                            if (salarySummary.totalRecharge > 0) add("Recharge ${formatCompactInr(salarySummary.totalRecharge)}")
                                            if (salarySummary.totalGoods > 0) add("Shop Goods ${formatCompactInr(salarySummary.totalGoods)}")
                                            if (salarySummary.totalOtherExpense > 0) add("Other ${formatCompactInr(salarySummary.totalOtherExpense)}")
                                        }.joinToString(" • ")
                                        Text(
                                            text = "Active Deductions (-${formatInr(salarySummary.totalDeductions)}): $breakdown",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = LossCrimson
                                        )
                                    }

                                    if (salarySummary.activeEntries.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            salarySummary.activeEntries.take(4).forEach { entry ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${entry.entryType} • ${entry.note.ifBlank { formatDateOnly(entry.entryDateMs) }}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = InkPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = "-${formatInr(entry.amount)}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = LossCrimson
                                                        )
                                                        IconButton(
                                                            onClick = { onDeleteStaffExpense(entry.id) },
                                                            modifier = Modifier.size(26.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.DeleteOutline,
                                                                contentDescription = "Delete deduction",
                                                                tint = InkSecondary,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                salarySetupTarget = member
                                                salaryMonthlyInput = if (member.monthlySalary > 0) member.monthlySalary.toLong().toString() else ""
                                                salaryDaysWorkedInput = salarySummary.elapsedDays.toString()
                                                salaryAbsentInput = member.absentDays.toString()
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1f).testTag("staff_salary_setup_${member.id}")
                                        ) {
                                            Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(14.dp), tint = ObsidianPrimary)
                                            Spacer(Modifier.width(3.dp))
                                            Text("Salary", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ObsidianPrimary, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                kharchaTarget = member
                                                kharchaType = "ADVANCE"
                                                kharchaAmountInput = ""
                                                kharchaNoteInput = ""
                                                kharchaLogCashbook = true
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1f).testTag("staff_add_kharcha_${member.id}")
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = ObsidianPrimary)
                                            Spacer(Modifier.width(3.dp))
                                            Text("Kharcha", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ObsidianPrimary, maxLines = 1)
                                        }
                                        Button(
                                            onClick = {
                                                settleTarget = member
                                                settleNoteInput = "Gaav Settlement (${salarySummary.payableDays} days)"
                                                settleLogCashbook = true
                                            },
                                            enabled = member.monthlySalary > 0.0 || salarySummary.activeEntries.isNotEmpty(),
                                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1f).testTag("staff_settle_cycle_${member.id}")
                                        ) {
                                            Icon(Icons.Default.EventRepeat, contentDescription = null, modifier = Modifier.size(14.dp), tint = GoldBrightOnDark)
                                            Spacer(Modifier.width(3.dp))
                                            Text("Settle", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = BorderHairline)
                            Text(
                                text = strings.allowedScreensTitle.uppercase(),
                                style = CredOverlineStyle,
                                color = InkSecondary
                            )

                            ScreenPermission.entries.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { perm ->
                                        val checked = selectedPerms.contains(perm)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = { nowChecked ->
                                                    if (nowChecked) {
                                                        if (!selectedPerms.contains(perm)) selectedPerms.add(perm)
                                                    } else {
                                                        selectedPerms.remove(perm)
                                                    }
                                                }
                                            )
                                            Text(
                                                text = perm.label(language),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkPrimary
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
                                    onClick = { onApproveStaff(member, selectedPerms.toList()) },
                                    enabled = selectedPerms.isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldBrightOnDark, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.approveStaff, style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { onRejectStaff(member) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LossCrimson),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(0.7f)
                                ) {
                                    Text(strings.rejectStaff, style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isPending && !isRejected && activeStaffId != member.id && member.authUid.isBlank()) {
                                    OutlinedButton(onClick = { onSwitchToStaff(member.id) }) {
                                        Text("Preview as ${member.name}")
                                    }
                                } else {
                                    Spacer(Modifier.width(1.dp))
                                }
                                IconButton(onClick = { staffToDelete = member }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete staff", tint = LossCrimson)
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
fun SettingsTrainingScreen(
    strings: Strings,
    language: AppLanguage,
    trainingModeEnabled: Boolean,
    isBoss: Boolean = false,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleTrainingMode: (Boolean) -> Unit,
    onRequestResetData: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    var simLevels by remember { mutableIntStateOf(3) }
    var simU1 by remember { mutableStateOf("Pc") }
    var simU2 by remember { mutableStateOf("Pkt") }
    var simU3 by remember { mutableStateOf("Ctn") }
    var simU4 by remember { mutableStateOf("Case") }
    var sim12 by remember { mutableStateOf("24") }
    var sim23 by remember { mutableStateOf("12") }
    var sim34 by remember { mutableStateOf("5") }
    var simSellPieces by remember { mutableStateOf("290") }

    val sampleProd = Product(
        name = "Practice Item",
        unitLevels = simLevels,
        unit1Name = simU1.ifBlank { "Pc" },
        unit2Name = simU2.ifBlank { "Pkt" },
        unit3Name = simU3.ifBlank { "Ctn" },
        unit4Name = simU4.ifBlank { "Case" },
        unit1PerUnit2 = (sim12.toLongOrNull() ?: 24L).coerceAtLeast(1L),
        unit2PerUnit3 = (sim23.toLongOrNull() ?: 12L).coerceAtLeast(1L),
        unit3PerUnit4 = (sim34.toLongOrNull() ?: 5L).coerceAtLeast(1L),
        stockTotalPieces = (simSellPieces.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    )

    SubScreenScaffold(
        title = strings.settingsTitle,
        subtitle = "Language, Training & Data Controls",
        onBack = onBack
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier.fillMaxSize().testTag("settings_training_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.selectLanguage.uppercase(),
                            style = CredOverlineStyle,
                            color = InkSecondary
                        )
                        LanguageSelectorRow(
                            selected = language,
                            onSelect = onSelectLanguage
                        )
                    }
                }
            }

            item {
                CredObsidianCard(elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CredCircleBadge(
                                icon = Icons.Default.School,
                                tint = GoldBrightOnDark,
                                containerColor = ObsidianElevated,
                                size = 40.dp
                            )
                            Column {
                                Text(
                                    text = strings.trainingModeTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianOnPrimary
                                )
                                Text(
                                    text = strings.trainingModeDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMutedOnDark
                                )
                            }
                        }
                        Switch(
                            checked = trainingModeEnabled,
                            onCheckedChange = onToggleTrainingMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianPrimary,
                                checkedTrackColor = GoldBrightOnDark
                            ),
                            modifier = Modifier.testTag("training_mode_switch")
                        )
                    }
                }
            }

            if (isBoss && onRequestResetData != null) {
                item {
                    CredElevatedCard(
                        borderColor = LossCrimson.copy(alpha = 0.35f),
                        elevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CredCircleBadge(
                                    icon = Icons.Default.RestartAlt,
                                    tint = LossCrimson,
                                    containerColor = LossCrimsonBg,
                                    size = 38.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("DATA MANAGEMENT", style = CredOverlineStyle, color = LossCrimson)
                                    Text(
                                        text = "Reset Test / Fake Entries",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkPrimary
                                    )
                                }
                            }
                            Text(
                                text = "Clears Products, Bills, Cashbook, Parties, Khata & Staff Kharcha entries and resets bill numbers to #001. Keeps your Google login, Shop Profile, Staff & Unit Presets safe.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            OutlinedButton(
                                onClick = onRequestResetData,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LossCrimson),
                                border = BorderStroke(1.dp, LossCrimson),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_reset_data_button")
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Reset Business Data (Keep Login)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                CredElevatedCard(elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.openTrainingAcademy.uppercase(),
                            style = CredOverlineStyle,
                            color = InkSecondary
                        )
                        TrainingLessonRow(
                            step = "1",
                            title = "Stock 1–4 Pack Levels",
                            desc = "Har product me apni marzi se 1, 2, 3 ya 4 unit levels chunein. Base Unit MRP aur Bulk Unit CP/SP daalte hi saare chhote units ke rate auto-calculate ho jaate hain."
                        )
                        TrainingLessonRow(
                            step = "2",
                            title = "Purchase + Supplier Route Day",
                            desc = "Supplier banate waqt uska weekly Route Day (Mon–Sun) daalein. Purchase bill par Udhar Days (1, 2, 3, 7, 15) chunein."
                        )
                        TrainingLessonRow(
                            step = "3",
                            title = "3-Step Sales POS & Formal PDF Invoice",
                            desc = "Step 1 me Customer chunein, Step 2 me #Code ya Barcode se items add karein, Step 3 me Bill review karke save karein."
                        )
                        TrainingLessonRow(
                            step = "4",
                            title = "Staff Access, Days Salary & Gaav Settlement",
                            desc = "Staff ko Shop Code se jodein, screen access dein, aur unki monthly salary, absent days, recharge aur shop goods ka hisab 100/150 din par settle karein."
                        )
                    }
                }
            }

            item {
                CredBracketCard(bracketColor = ObsidianPrimary, elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "PRACTICE SANDBOX • 1–4 UNIT MATH",
                            style = CredOverlineStyle,
                            color = InkSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..4).forEach { lvl ->
                                FilterChip(
                                    selected = simLevels == lvl,
                                    onClick = { simLevels = lvl },
                                    label = { Text("${lvl}L", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ObsidianPrimary,
                                        selectedLabelColor = GoldBrightOnDark
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = simU1,
                                onValueChange = { simU1 = it },
                                label = { Text("Unit 1") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (simLevels >= 2) {
                                OutlinedTextField(
                                    value = simU2,
                                    onValueChange = { simU2 = it },
                                    label = { Text("Unit 2") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = sim12,
                                    onValueChange = { sim12 = it.filter(Char::isDigit) },
                                    label = { Text("1 $simU2 = ? $simU1") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (simLevels >= 3) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = simU3,
                                    onValueChange = { simU3 = it },
                                    label = { Text("Unit 3") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = sim23,
                                    onValueChange = { sim23 = it.filter(Char::isDigit) },
                                    label = { Text("1 $simU3 = ? $simU2") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (simLevels >= 4) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = simU4,
                                    onValueChange = { simU4 = it },
                                    label = { Text("Unit 4") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = sim34,
                                    onValueChange = { sim34 = it.filter(Char::isDigit) },
                                    label = { Text("1 $simU4 = ? $simU3") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = simSellPieces,
                            onValueChange = { simSellPieces = it.filter(Char::isDigit) },
                            label = { Text("Test Total ${simU1.ifBlank { "Pc" }} Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            color = SurfaceMuted,
                            border = BorderStroke(1.dp, BorderHairline),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Live Breakdown: ${sampleProd.formattedStockBreakdown()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainingLessonRow(step: String, title: String, desc: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        CredCircleTextBadge(
            text = step,
            size = 28.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkPrimary)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
    }
}
