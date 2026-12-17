package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.KhataParty
import com.example.data.model.ScreenPermission
import com.example.data.model.StaffAttendanceRecord
import com.example.data.model.StaffAttendanceStatus
import com.example.data.model.StaffExpenseEntry
import com.example.data.model.StaffMember
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.SubScreenScaffold
import com.example.ui.components.VicoStaffPayrollChart
import com.example.ui.localization.Strings
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechEmerald
import com.example.ui.theme.FintechEmeraldBright
import com.example.ui.theme.FintechEmeraldInk
import com.example.ui.theme.FintechEmeraldTint
import com.example.ui.theme.FintechIndigo
import com.example.ui.theme.FintechIndigoInk
import com.example.ui.theme.FintechIndigoTint
import com.example.ui.theme.FintechNavy
import com.example.ui.theme.FintechNavyDeep
import com.example.ui.theme.FintechSlateBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import com.example.ui.util.InvoicePdfGenerator
import com.example.ui.util.formatCompactInr
import com.example.ui.util.formatDateOnly
import com.example.ui.util.formatInr
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Dedicated Staff Hub:
 * - Boss Quick-Create Staff (auto-creates linked Customer account "Staff: <Name>")
 * - Pending Approvals & Screen Access Permissions
 * - Interactive Auto-Present Attendance Calendar (tap only Absent / Half-Day / Paid Leave)
 * - Automated Day-Wise Salary Calculator (Half-Day = 0.5, Absent = 0, Paid Leave = 1.0)
 * - Goods / Advance / Recharge / Expense Deductions & Vico Payroll Chart
 * - 1-Tap Staff Salary Slip PDF & WhatsApp/Text Share
 */
@Composable
fun StaffManagementScreen(
    strings: Strings,
    language: AppLanguage,
    shopCode: String,
    profile: BusinessProfile?,
    staffList: List<StaffMember>,
    staffExpenses: List<StaffExpenseEntry>,
    staffAttendance: List<StaffAttendanceRecord>,
    parties: List<KhataParty>,
    activeStaffId: String?,
    onCreateDirectStaff: (
        name: String,
        phone: String,
        email: String,
        password: String,
        role: String,
        permissions: List<String>,
        monthlySalary: Double
    ) -> Unit,
    onApproveStaff: (StaffMember, List<String>) -> Unit,
    onRejectStaff: (StaffMember) -> Unit,
    onDeleteStaff: (String) -> Unit,
    onEnsureLinkedCustomer: (StaffMember) -> Unit,
    onOpenLinkedCustomerKhata: (String) -> Unit,
    onStartSaleForStaff: (String) -> Unit,
    onSetAttendance: (staffId: String, dateKey: String, dateMs: Long, status: String, note: String) -> Unit,
    onUpdateSalarySetup: (StaffMember, Double, Long, Int) -> Unit,
    onAddStaffExpense: (StaffMember, String, Double, String, Boolean) -> Unit,
    onDeleteStaffExpense: (String) -> Unit,
    onSettleSalaryCycle: (StaffMember, List<StaffExpenseEntry>, Int, Double, String, Boolean) -> Unit,
    onSwitchToStaff: (String) -> Unit,
    onBack: () -> Unit,
    embedded: Boolean = false
) {
    val clipboardManager = LocalClipboardManager.current
    var copiedCode by remember { mutableStateOf(false) }
    var selectedDetailStaffId by remember { mutableStateOf<String?>(null) }
    var showCreateForm by remember { mutableStateOf(false) }

    val selectedDetailStaff = staffList.firstOrNull { it.id == selectedDetailStaffId }
    if (selectedDetailStaff != null) {
        BackHandler { selectedDetailStaffId = null }
        StaffDetailPayrollScreen(
            strings = strings,
            profile = profile,
            staff = selectedDetailStaff,
            linkedParty = parties.firstOrNull { it.id == selectedDetailStaff.linkedPartyId },
            staffExpenses = staffExpenses,
            staffAttendance = staffAttendance,
            onEnsureLinkedCustomer = { onEnsureLinkedCustomer(selectedDetailStaff) },
            onOpenLinkedCustomerKhata = onOpenLinkedCustomerKhata,
            onStartSaleForStaff = onStartSaleForStaff,
            onSetAttendance = onSetAttendance,
            onUpdateSalarySetup = onUpdateSalarySetup,
            onAddStaffExpense = onAddStaffExpense,
            onDeleteStaffExpense = onDeleteStaffExpense,
            onSettleSalaryCycle = onSettleSalaryCycle,
            onBack = { selectedDetailStaffId = null }
        )
        return
    }

    // Create Staff Form State
    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("123456") }
    var newRole by remember { mutableStateOf("CASHIER") }
    var newSalaryText by remember { mutableStateOf("") }
    var newPerms by remember {
        mutableStateOf(
            setOf(
                ScreenPermission.SALES.name,
                ScreenPermission.STOCK.name,
                ScreenPermission.CUSTOMERS.name
            )
        )
    }

    var staffToDelete by remember { mutableStateOf<StaffMember?>(null) }
    val pendingStaff = remember(staffList) {
        staffList.filter { it.role != "BOSS" && it.verificationStatus == "PENDING" }
    }
    val approvedStaff = remember(staffList) {
        staffList.filter { it.role != "BOSS" && it.verificationStatus != "PENDING" }
    }
    val nowMs = remember { System.currentTimeMillis() }

    val totalPayrollDue = remember(approvedStaff, staffExpenses, staffAttendance) {
        approvedStaff.sumOf { member ->
            member.calculateSalarySummary(nowMs, staffExpenses, staffAttendance).netPayable.coerceAtLeast(0.0)
        }
    }
    val totalDeductionsAll = remember(approvedStaff, staffExpenses, staffAttendance) {
        approvedStaff.sumOf { member ->
            member.calculateSalarySummary(nowMs, staffExpenses, staffAttendance).totalDeductions
        }
    }

    staffToDelete?.let { target ->
        CredConfirmDialog(
            title = "Remove Staff Member?",
            message = "Remove \"${target.name}\" from your shop team? Past bills & linked customer ledger stay intact.",
            confirmLabel = "Remove",
            dismissLabel = strings.cancel,
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                onDeleteStaff(target.id)
                staffToDelete = null
            },
            onDismiss = { staffToDelete = null }
        )
    }

    val staffListContent: @Composable (Modifier) -> Unit = { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("staff_management_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = if (embedded) 112.dp else 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (embedded) {
                item {
                    val palette = com.example.ui.theme.LocalIbmsPalette.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ATTENDANCE • LINKED KHATA • SALARY",
                                style = CredOverlineStyle,
                                color = palette.accentPink
                            )
                            Text(
                                text = "Staff Hub & Payroll",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = palette.textPrimary
                            )
                        }
                        Surface(
                            onClick = { showCreateForm = !showCreateForm },
                            color = if (showCreateForm) palette.cardMuted else FintechIndigo,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("toggle_create_staff_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    if (showCreateForm) Icons.Default.Close else Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    tint = if (showCreateForm) palette.textPrimary else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (showCreateForm) "Close" else "+ Add Staff",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (showCreateForm) palette.textPrimary else Color.White
                                )
                            }
                        }
                    }
                }
            }
            // 1. Indigo-Navy Payroll Overview + 1-Tap Copy Shop Code
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 8.dp,
                    color = FintechNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(FintechNavy, FintechNavyDeep, FintechIndigo)))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "TEAM PAYROLL DUE",
                                        style = CredOverlineStyle,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                    Text(
                                        text = formatInr(totalPayrollDue),
                                        style = CredMonoLargeStyle,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Surface(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(shopCode))
                                        copiedCode = true
                                    },
                                    color = Color.White.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("copy_shop_code_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            if (copiedCode) Icons.Default.Check else Icons.Default.ContentCopy,
                                            contentDescription = "Copy Shop Code",
                                            tint = FintechEmeraldBright,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (copiedCode) "Copied $shopCode" else "Code: $shopCode",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("ACTIVE TEAM", style = CredOverlineStyle, color = FintechEmeraldBright)
                                        Text(
                                            "${approvedStaff.size} Staff",
                                            style = CredMonoMediumStyle,
                                            color = Color.White
                                        )
                                    }
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("ACTIVE DEDUCTIONS", style = CredOverlineStyle, color = WarningAmber)
                                        Text(
                                            formatCompactInr(totalDeductionsAll),
                                            style = CredMonoMediumStyle,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Boss Quick-Create Staff Form (auto-links Customer Account)
            if (showCreateForm) {
                item {
                    CredBracketCard(bracketColor = FintechIndigo, elevation = 5.dp) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "CREATE STAFF & AUTO-LINK CUSTOMER ACCOUNT",
                                style = CredOverlineStyle,
                                color = FintechIndigo
                            )
                            Text(
                                text = "Automatically creates a linked \"Staff: <Name>\" Customer Khata so any goods billed on Udhar deduct from their salary!",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                label = { Text("Staff Full Name *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("new_staff_name_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newPhone,
                                    onValueChange = { newPhone = it.filter(Char::isDigit).take(12) },
                                    label = { Text("Mobile Number *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("new_staff_phone_input")
                                )
                                OutlinedTextField(
                                    value = newSalaryText,
                                    onValueChange = { newSalaryText = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text("Monthly Salary (₹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("new_staff_salary_input")
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newEmail,
                                    onValueChange = { newEmail = it },
                                    label = { Text("Login Email (Optional)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier.weight(1.2f)
                                )
                                OutlinedTextField(
                                    value = newPassword,
                                    onValueChange = { newPassword = it },
                                    label = { Text("Password") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            Text("ROLE", style = CredOverlineStyle, color = InkSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("CASHIER", "MANAGER", "WAREHOUSE").forEach { r ->
                                    FilterChip(
                                        selected = newRole == r,
                                        onClick = { newRole = r },
                                        label = { Text(r, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = FintechIndigo,
                                            selectedLabelColor = Color.White,
                                            containerColor = SurfaceMuted
                                        )
                                    )
                                }
                            }

                            Text("ASSIGNED SCREEN ACCESS", style = CredOverlineStyle, color = InkSecondary)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ScreenPermission.entries
                                    .filter { it != ScreenPermission.PROFILE }
                                    .chunked(3)
                                    .forEach { rowPerms ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowPerms.forEach { perm ->
                                                val checked = newPerms.contains(perm.name)
                                                FilterChip(
                                                    selected = checked,
                                                    onClick = {
                                                        newPerms = if (checked) newPerms - perm.name else newPerms + perm.name
                                                    },
                                                    label = {
                                                        Text(
                                                            text = perm.name,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            maxLines = 1
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = FintechEmerald,
                                                        selectedLabelColor = Color.White,
                                                        containerColor = SurfaceMuted
                                                    )
                                                )
                                            }
                                        }
                                    }
                            }

                            Button(
                                onClick = {
                                    if (newName.isNotBlank() && newPhone.isNotBlank()) {
                                        onCreateDirectStaff(
                                            newName.trim(),
                                            newPhone.trim(),
                                            newEmail.trim(),
                                            newPassword.trim().ifBlank { "123456" },
                                            newRole,
                                            newPerms.toList().ifEmpty { listOf(ScreenPermission.SALES.name) },
                                            newSalaryText.toDoubleOrNull() ?: 0.0
                                        )
                                        newName = ""
                                        newPhone = ""
                                        newEmail = ""
                                        newSalaryText = ""
                                        showCreateForm = false
                                    }
                                },
                                enabled = newName.isNotBlank() && newPhone.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = FintechIndigo, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_staff_submit_btn")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Create Staff & Link Customer Account", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            // 3. Pending Staff Requests
            if (pendingStaff.isNotEmpty()) {
                item {
                    Text("PENDING APPROVALS (${pendingStaff.size})", style = CredOverlineStyle, color = WarningAmber)
                }
                items(pendingStaff, key = { "pending_${it.id}" }) { pending ->
                    CredBracketCard(bracketColor = WarningAmber, elevation = 4.dp) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pending.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        "${pending.role} • ${pending.phone.ifBlank { pending.email }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                Surface(color = WarningAmberBg, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        "PENDING",
                                        style = CredOverlineStyle,
                                        color = WarningAmber,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val defaults = pending.allowedScreens.ifEmpty {
                                            listOf(ScreenPermission.SALES.name, ScreenPermission.STOCK.name, ScreenPermission.CUSTOMERS.name)
                                        }
                                        onApproveStaff(pending, defaults)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = FintechEmerald, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Approve & Link", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onRejectStaff(pending) },
                                    border = BorderStroke(1.dp, LossCrimson),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(0.7f)
                                ) {
                                    Text("Reject", color = LossCrimson, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Staff Roster Cards
            item {
                Text("STAFF ROSTER (${approvedStaff.size})", style = CredOverlineStyle, color = InkSecondary)
            }

            if (approvedStaff.isEmpty()) {
                item {
                    CredElevatedCard(elevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CredCircleBadge(
                                icon = Icons.Default.Badge,
                                tint = FintechIndigo,
                                containerColor = FintechIndigoTint,
                                size = 48.dp
                            )
                            Text("No Staff Added Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "Tap '+ Add Staff' above to create a team member with automated attendance, salary tracking & linked Customer Khata.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(approvedStaff, key = { it.id }) { member ->
                    val summary = remember(member, staffExpenses, staffAttendance) {
                        member.calculateSalarySummary(nowMs, staffExpenses, staffAttendance)
                    }
                    val linkedParty = parties.firstOrNull { it.id == member.linkedPartyId }

                    CredElevatedCard(
                        onClick = { selectedDetailStaffId = member.id },
                        elevation = 4.dp,
                        modifier = Modifier.fillMaxWidth().testTag("staff_card_${member.id}")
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
                                        color = FintechIndigoTint,
                                        shape = CircleShape,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = member.name.take(2).uppercase(),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = FintechIndigo
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${member.role} • ₹${member.monthlySalary.toInt()}/mo • ${String.format("%.1f", summary.payableDaysExact)}d payable",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "NET DUE",
                                        style = CredOverlineStyle,
                                        color = InkSecondary
                                    )
                                    Text(
                                        text = formatInr(summary.netPayable),
                                        style = CredMonoMediumStyle,
                                        color = if (summary.netPayable >= 0) FintechEmerald else LossCrimson,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            // Attendance Mini Badges + Linked Customer Pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MiniStatusBadge("${summary.presentDays}P", FintechEmeraldTint, FintechEmeraldInk)
                                if (summary.halfDays > 0) {
                                    MiniStatusBadge("${summary.halfDays}H", WarningAmberBg, WarningAmber)
                                }
                                if (summary.absentDays > 0) {
                                    MiniStatusBadge("${summary.absentDays}A", LossCrimsonBg, LossCrimson)
                                }
                                Spacer(Modifier.weight(1f))
                                if (linkedParty != null) {
                                    Surface(
                                        onClick = { onOpenLinkedCustomerKhata(linkedParty.id) },
                                        color = FintechIndigoTint,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Link, contentDescription = null, tint = FintechIndigo, modifier = Modifier.size(13.dp))
                                            Text("Khata Linked", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = FintechIndigoInk)
                                        }
                                    }
                                } else {
                                    Surface(
                                        onClick = { onEnsureLinkedCustomer(member) },
                                        color = SurfaceMuted,
                                        border = BorderStroke(1.dp, FintechSlateBorder),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            "+ Link Khata",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = BorderHairline)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { selectedDetailStaffId = member.id },
                                    colors = ButtonDefaults.buttonColors(containerColor = FintechIndigo, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(38.dp).testTag("open_staff_detail_${member.id}")
                                ) {
                                    Icon(Icons.Default.EventAvailable, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Attendance & Salary", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (linkedParty != null) {
                                        IconButton(
                                            onClick = { onStartSaleForStaff(linkedParty.id) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Default.ShoppingBag, contentDescription = "Bill Goods to Staff", tint = FintechEmerald, modifier = Modifier.size(19.dp))
                                        }
                                    }
                                    if (activeStaffId != member.id && member.verificationStatus == "APPROVED") {
                                        IconButton(
                                            onClick = { onSwitchToStaff(member.id) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Default.SwapHoriz, contentDescription = "Switch to Staff View", tint = FintechIndigo, modifier = Modifier.size(19.dp))
                                        }
                                    }
                                    IconButton(
                                        onClick = { staffToDelete = member },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Staff", tint = LossCrimson, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (embedded) {
        staffListContent(Modifier)
    } else {
        SubScreenScaffold(
            title = "Staff Hub & Payroll",
            subtitle = "ATTENDANCE • LINKED KHATA • SALARY",
            onBack = onBack,
            actions = {
                Surface(
                    onClick = { showCreateForm = !showCreateForm },
                    color = if (showCreateForm) SurfaceMuted else FintechIndigo,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .testTag("toggle_create_staff_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            if (showCreateForm) Icons.Default.Close else Icons.Default.PersonAdd,
                            contentDescription = null,
                            tint = if (showCreateForm) InkPrimary else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (showCreateForm) "Close" else "+ Add Staff",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (showCreateForm) InkPrimary else Color.White
                        )
                    }
                }
            }
        ) { innerModifier ->
            staffListContent(innerModifier)
        }
    }
}

@Composable
private fun StaffDetailPayrollScreen(
    strings: Strings,
    profile: BusinessProfile?,
    staff: StaffMember,
    linkedParty: KhataParty?,
    staffExpenses: List<StaffExpenseEntry>,
    staffAttendance: List<StaffAttendanceRecord>,
    onEnsureLinkedCustomer: () -> Unit,
    onOpenLinkedCustomerKhata: (String) -> Unit,
    onStartSaleForStaff: (String) -> Unit,
    onSetAttendance: (staffId: String, dateKey: String, dateMs: Long, status: String, note: String) -> Unit,
    onUpdateSalarySetup: (StaffMember, Double, Long, Int) -> Unit,
    onAddStaffExpense: (StaffMember, String, Double, String, Boolean) -> Unit,
    onDeleteStaffExpense: (String) -> Unit,
    onSettleSalaryCycle: (StaffMember, List<StaffExpenseEntry>, Int, Double, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val nowMs = remember { System.currentTimeMillis() }
    val summary = remember(staff, staffExpenses, staffAttendance) {
        staff.calculateSalarySummary(nowMs, staffExpenses, staffAttendance)
    }

    val staffKey = staff.id.ifBlank { staff.authUid }
    val attendanceByDateKey = remember(staffAttendance, staffKey) {
        staffAttendance.filter { it.staffId == staffKey }.associateBy { it.dateKey }
    }

    // Calendar month state
    var displayYear by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
    var editingDateTuple by remember { mutableStateOf<Triple<String, Long, StaffAttendanceRecord?>?>(null) }

    // Dialog states
    var showAddDeductionDialog by remember { mutableStateOf(false) }
    var showEditSalaryDialog by remember { mutableStateOf(false) }
    var showSettleDialog by remember { mutableStateOf(false) }
    var shareError by remember { mutableStateOf<String?>(null) }

    // Attendance Status Picker Dialog
    editingDateTuple?.let { (dateKey, dateMs, existing) ->
        var pickedStatus by remember(dateKey) { mutableStateOf(existing?.status ?: StaffAttendanceStatus.PRESENT) }
        var noteText by remember(dateKey) { mutableStateOf(existing?.note ?: "") }
        AlertDialog(
            onDismissRequest = { editingDateTuple = null },
            containerColor = SurfacePure,
            title = {
                Column {
                    Text("Mark Attendance", fontWeight = FontWeight.ExtraBold, color = InkPrimary)
                    Text(formatDateOnly(dateMs), style = MaterialTheme.typography.labelMedium, color = FintechIndigo)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Default is Auto-Present. Tap Absent (0d), Half-Day (0.5d), or Paid Leave (1.0d) to adjust salary automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    val statuses = listOf(
                        Triple(StaffAttendanceStatus.PRESENT, "Present (1.0d)", FintechEmerald),
                        Triple(StaffAttendanceStatus.HALF_DAY, "Half-Day (0.5d)", WarningAmber),
                        Triple(StaffAttendanceStatus.ABSENT, "Absent (0d)", LossCrimson),
                        Triple(StaffAttendanceStatus.PAID_LEAVE, "Paid Leave (1.0d)", FintechIndigo)
                    )
                    statuses.forEach { (code, label, tint) ->
                        val selected = pickedStatus == code
                        Surface(
                            onClick = { pickedStatus = code },
                            color = if (selected) tint else SurfaceMuted,
                            border = BorderStroke(1.dp, if (selected) tint else FintechSlateBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("attendance_option_${code.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    label,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else InkPrimary
                                )
                                if (selected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetAttendance(staffKey, dateKey, dateMs, pickedStatus, noteText)
                        editingDateTuple = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FintechIndigo, contentColor = Color.White),
                    modifier = Modifier.testTag("attendance_save_btn")
                ) {
                    Text("Save Day", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingDateTuple = null }) { Text(strings.cancel) }
            }
        )
    }

    // Add Deduction Dialog
    if (showAddDeductionDialog) {
        var entryType by remember { mutableStateOf("ADVANCE") }
        var amtText by remember { mutableStateOf("") }
        var noteText by remember { mutableStateOf("") }
        var logCashbook by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddDeductionDialog = false },
            containerColor = SurfacePure,
            title = { Text("Add Deduction / Kharcha", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ADVANCE", "GOODS", "RECHARGE", "EXPENSE").forEach { t ->
                            FilterChip(
                                selected = entryType == t,
                                onClick = {
                                    entryType = t
                                    if (t == "GOODS") logCashbook = false
                                },
                                label = { Text(t.take(4), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FintechIndigo,
                                    selectedLabelColor = Color.White,
                                    containerColor = SurfaceMuted
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = amtText,
                        onValueChange = { amtText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Note (e.g. Tea, Mobile Recharge, Cash Advance)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = logCashbook, onCheckedChange = { logCashbook = it })
                        Text("Log Cash Out in Galla Cashbook", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amtText.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onAddStaffExpense(staff, entryType, amt, noteText, logCashbook)
                            showAddDeductionDialog = false
                        }
                    },
                    enabled = (amtText.toDoubleOrNull() ?: 0.0) > 0.0,
                    colors = ButtonDefaults.buttonColors(containerColor = FintechIndigo, contentColor = Color.White)
                ) {
                    Text("Save Deduction", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDeductionDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    // Edit Monthly Salary & Start Date Dialog
    if (showEditSalaryDialog) {
        var salText by remember(staff) { mutableStateOf(if (staff.monthlySalary > 0) staff.monthlySalary.toLong().toString() else "") }
        var startDateMs by remember(staff) { mutableLongStateOf(summary.cycleStartDateMs) }
        AlertDialog(
            onDismissRequest = { showEditSalaryDialog = false },
            containerColor = SurfacePure,
            title = { Text("Edit Salary Setup", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = salText,
                        onValueChange = { salText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Monthly Salary (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        color = SurfaceMuted,
                        border = BorderStroke(1.dp, FintechSlateBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("CYCLE START DATE", style = CredOverlineStyle, color = InkSecondary)
                                Text(formatDateOnly(startDateMs), fontWeight = FontWeight.Bold, color = InkPrimary)
                            }
                            Row {
                                IconButton(onClick = { startDateMs -= 24L * 60 * 60 * 1000L }) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev Day")
                                }
                                IconButton(onClick = { startDateMs += 24L * 60 * 60 * 1000L }) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Day")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSalarySetup(staff, salText.toDoubleOrNull() ?: 0.0, startDateMs, summary.absentDays)
                        showEditSalaryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FintechIndigo, contentColor = Color.White)
                ) {
                    Text("Update Salary", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditSalaryDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    // Settle Salary Cycle Dialog
    if (showSettleDialog) {
        var logCash by remember { mutableStateOf(true) }
        var settleNote by remember { mutableStateOf("Monthly Salary Paid") }
        AlertDialog(
            onDismissRequest = { showSettleDialog = false },
            containerColor = SurfacePure,
            title = { Text("Settle Salary Cycle?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Payable: ${formatInr(summary.netPayable)} (${String.format("%.1f", summary.payableDaysExact)} days earned - ${formatInr(summary.totalDeductions)} deductions).\nThis marks active deductions as settled and starts a fresh cycle from today.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    OutlinedTextField(
                        value = settleNote,
                        onValueChange = { settleNote = it },
                        label = { Text("Settlement Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = logCash, onCheckedChange = { logCash = it })
                        Text("Record Cash Payout in Cashbook", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSettleSalaryCycle(
                            staff,
                            summary.activeEntries,
                            summary.payableDays,
                            summary.netPayable,
                            settleNote,
                            logCash
                        )
                        showSettleDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FintechEmerald, contentColor = Color.White)
                ) {
                    Text("Confirm Payout", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettleDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    SubScreenScaffold(
        title = staff.name,
        subtitle = "${staff.role} • ₹${staff.monthlySalary.toInt()}/mo",
        onBack = onBack,
        actions = {
            IconButton(onClick = { showEditSalaryDialog = true }) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Salary", tint = FintechIndigo)
            }
        }
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("staff_detail_payroll_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!shareError.isNullOrBlank()) {
                item {
                    Surface(color = LossCrimsonBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(shareError!!, color = LossCrimson, modifier = Modifier.padding(10.dp))
                    }
                }
            }

            // 1. Live Automated Salary Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 8.dp,
                    color = FintechNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(FintechNavy, FintechNavyDeep, FintechIndigo)))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text("NET PAYABLE SALARY", style = CredOverlineStyle, color = Color.White.copy(alpha = 0.72f))
                                    Text(
                                        text = formatInr(summary.netPayable),
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (summary.netPayable >= 0) FintechEmeraldBright else LossCrimson
                                    )
                                    Text(
                                        text = "Cycle from ${formatDateOnly(summary.cycleStartDateMs)} • ₹${String.format("%.0f", summary.dailyRate)}/day",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.75f)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SalaryMetricPill("GROSS EARNED", formatCompactInr(summary.grossEarned), FintechEmeraldBright, Modifier.weight(1f))
                                SalaryMetricPill("DEDUCTIONS", formatCompactInr(summary.totalDeductions), WarningAmber, Modifier.weight(1f))
                                SalaryMetricPill("PAYABLE DAYS", "${String.format("%.1f", summary.payableDaysExact)}d", Color.White, Modifier.weight(0.9f))
                            }

                            // 1-Tap PDF & WhatsApp Share Row
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        InvoicePdfGenerator.createAndShareStaffReportPdf(
                                            context = context,
                                            staff = staff,
                                            summary = summary,
                                            expenses = summary.activeEntries,
                                            profile = profile
                                        ).onFailure { shareError = it.localizedMessage ?: "PDF failed" }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = FintechIndigo),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(42.dp).testTag("share_staff_pdf_btn")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Share PDF", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = {
                                        InvoicePdfGenerator.shareStaffReportText(
                                            context = context,
                                            staff = staff,
                                            summary = summary,
                                            profile = profile
                                        )
                                    },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(42.dp).testTag("share_staff_whatsapp_btn")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("WhatsApp", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Linked Customer Account Card (1-Tap Bill Goods / View Khata)
            item {
                CredElevatedCard(elevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("LINKED CUSTOMER KHATA", style = CredOverlineStyle, color = FintechIndigo)
                            Text(
                                text = linkedParty?.name ?: "Not linked yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary
                            )
                            Text(
                                text = if (linkedParty != null) "Udhar sales to this customer auto-deduct from salary"
                                else "Tap Link to create 'Staff: ${staff.name}' Customer account",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                        if (linkedParty != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onOpenLinkedCustomerKhata(linkedParty.id) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Khata", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onStartSaleForStaff(linkedParty.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FintechEmerald, contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Bill Goods", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = onEnsureLinkedCustomer,
                                colors = ButtonDefaults.buttonColors(containerColor = FintechIndigo, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Link Now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. Interactive Auto-Present Attendance Calendar
            item {
                AutoPresentAttendanceCalendarCard(
                    year = displayYear,
                    month = displayMonth,
                    cycleStartDateMs = summary.cycleStartDateMs,
                    attendanceMap = attendanceByDateKey,
                    presentCount = summary.presentDays,
                    halfDayCount = summary.halfDays,
                    absentCount = summary.absentDays,
                    paidLeaveCount = summary.paidLeaveDays,
                    onPrevMonth = {
                        if (displayMonth == 0) {
                            displayMonth = 11; displayYear--
                        } else displayMonth--
                    },
                    onNextMonth = {
                        if (displayMonth == 11) {
                            displayMonth = 0; displayYear++
                        } else displayMonth++
                    },
                    onTapDay = { dateKey, dateMs, rec ->
                        editingDateTuple = Triple(dateKey, dateMs, rec)
                    }
                )
            }

            // 4. Vico Payroll Breakdown Chart
            item {
                VicoStaffPayrollChart(
                    grossEarned = summary.grossEarned,
                    totalDeductions = summary.totalDeductions,
                    netPayable = summary.netPayable
                )
            }

            // 5. Deductions Ledger & Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showAddDeductionDialog = true },
                        border = BorderStroke(1.2.dp, FintechIndigo),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("add_staff_deduction_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = FintechIndigo, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Deduction", color = FintechIndigo, fontWeight = FontWeight.ExtraBold)
                    }
                    Button(
                        onClick = { showSettleDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = FintechEmerald, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("settle_staff_salary_btn")
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Settle Salary", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            item {
                Text(
                    text = "ACTIVE CYCLE DEDUCTIONS (${summary.activeEntries.size})",
                    style = CredOverlineStyle,
                    color = InkSecondary
                )
            }

            if (summary.activeEntries.isEmpty()) {
                item {
                    Surface(
                        color = SurfacePure,
                        border = BorderStroke(1.dp, FintechSlateBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No advances, goods, or expenses deducted in this salary cycle.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(summary.activeEntries, key = { it.id }) { exp ->
                    Surface(
                        color = SurfacePure,
                        border = BorderStroke(1.dp, FintechSlateBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = if (exp.entryType == "GOODS") FintechIndigoTint else WarningAmberBg,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            exp.entryType,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (exp.entryType == "GOODS") FintechIndigoInk else WarningAmber,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = formatDateOnly(if (exp.entryDateMs > 0) exp.entryDateMs else System.currentTimeMillis()),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                                if (exp.note.isNotBlank()) {
                                    Text(
                                        exp.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = "-${formatInr(exp.amount)}",
                                style = CredMonoMediumStyle,
                                color = LossCrimson,
                                fontWeight = FontWeight.ExtraBold
                            )
                            IconButton(
                                onClick = { onDeleteStaffExpense(exp.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = InkSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoPresentAttendanceCalendarCard(
    year: Int,
    month: Int,
    cycleStartDateMs: Long,
    attendanceMap: Map<String, StaffAttendanceRecord>,
    presentCount: Int,
    halfDayCount: Int,
    absentCount: Int,
    paidLeaveCount: Int,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTapDay: (dateKey: String, dateMs: Long, existing: StaffAttendanceRecord?) -> Unit
) {
    val monthCal = remember(year, month) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val monthTitle = remember(year, month) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(monthCal.time)
    }
    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Monday=0 .. Sunday=6
    val firstDayOfWeekOffset = ((monthCal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
    val todayEndMs = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.timeInMillis
    }
    val cycleStartDayMs = remember(cycleStartDateMs) {
        Calendar.getInstance().apply {
            timeInMillis = cycleStartDateMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth().testTag("attendance_calendar_card")) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("AUTO-PRESENT ATTENDANCE", style = CredOverlineStyle, color = FintechIndigo)
                    Text(monthTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = InkPrimary)
                }
                Row {
                    IconButton(onClick = onPrevMonth, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month", tint = InkPrimary)
                    }
                    IconButton(onClick = onNextMonth, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month", tint = InkPrimary)
                    }
                }
            }

            // Legend Summary Row
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniStatusBadge("P: $presentCount", FintechEmeraldTint, FintechEmeraldInk)
                MiniStatusBadge("H: $halfDayCount", WarningAmberBg, WarningAmber)
                MiniStatusBadge("A: $absentCount", LossCrimsonBg, LossCrimson)
                if (paidLeaveCount > 0) {
                    MiniStatusBadge("L: $paidLeaveCount", FintechIndigoTint, FintechIndigoInk)
                }
            }

            // Mon-Sun Header
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                    Text(
                        text = d,
                        style = CredOverlineStyle,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Weeks Grid
            val totalCells = firstDayOfWeekOffset + daysInMonth
            val rows = (totalCells + 6) / 7
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (c in 0..6) {
                        val dayNum = r * 7 + c - firstDayOfWeekOffset + 1
                        if (dayNum < 1 || dayNum > daysInMonth) {
                            Spacer(Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val cellCal = Calendar.getInstance().apply {
                                set(Calendar.YEAR, year)
                                set(Calendar.MONTH, month)
                                set(Calendar.DAY_OF_MONTH, dayNum)
                                set(Calendar.HOUR_OF_DAY, 12)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            val cellMs = cellCal.timeInMillis
                            val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayNum)
                            val record = attendanceMap[dateKey]
                            val isFuture = cellMs > todayEndMs
                            val isBeforeCycle = cellMs < cycleStartDayMs

                            val effectiveStatus = when {
                                record != null -> record.status
                                !isFuture && !isBeforeCycle -> StaffAttendanceStatus.PRESENT
                                else -> ""
                            }
                            val bgColor = when (effectiveStatus) {
                                StaffAttendanceStatus.PRESENT -> FintechEmeraldTint
                                StaffAttendanceStatus.HALF_DAY -> WarningAmberBg
                                StaffAttendanceStatus.ABSENT -> LossCrimsonBg
                                StaffAttendanceStatus.PAID_LEAVE -> FintechIndigoTint
                                else -> SurfaceMuted
                            }
                            val fgColor = when (effectiveStatus) {
                                StaffAttendanceStatus.PRESENT -> FintechEmeraldInk
                                StaffAttendanceStatus.HALF_DAY -> WarningAmber
                                StaffAttendanceStatus.ABSENT -> LossCrimson
                                StaffAttendanceStatus.PAID_LEAVE -> FintechIndigoInk
                                else -> InkSecondary.copy(alpha = 0.55f)
                            }
                            val tagChar = when (effectiveStatus) {
                                StaffAttendanceStatus.PRESENT -> "P"
                                StaffAttendanceStatus.HALF_DAY -> "½"
                                StaffAttendanceStatus.ABSENT -> "A"
                                StaffAttendanceStatus.PAID_LEAVE -> "L"
                                else -> ""
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(bgColor)
                                    .clickable(enabled = !isFuture) {
                                        onTapDay(dateKey, cellMs, record)
                                    }
                                    .testTag("cal_day_$dateKey"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = fgColor
                                    )
                                    if (tagChar.isNotEmpty()) {
                                        Text(
                                            text = tagChar,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = fgColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Tap any day to mark Absent (0d), Half-Day (0.5d), or Paid Leave (1.0d). Unmarked days count as Present.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
        }
    }
}

@Composable
private fun MiniStatusBadge(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SalaryMetricPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.11f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = CredOverlineStyle, color = Color.White.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = CredMonoMediumStyle, color = valueColor, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
