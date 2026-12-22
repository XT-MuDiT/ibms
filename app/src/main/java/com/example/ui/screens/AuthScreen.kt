package com.example.ui.screens

import android.app.Activity
import com.example.ui.theme.NeoOnAccent
import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessProfile
import com.example.data.model.StaffMember
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.credDarkTextFieldColors
import com.example.ui.localization.Strings
import com.example.ui.localization.stringsFor
import com.example.ui.theme.AlabasterBg
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkMutedOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.components.JsonVectorAnimation
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.NeoOrbitHero
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoPinPad
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSun
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.auroraMeshBackground
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun InitialLanguageSetupScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit
) {
    val strings = stringsFor(selectedLanguage)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AlabasterBg)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CredObsidianCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "WHOLESALE VAULT SUITE",
                    style = CredOverlineStyle,
                    color = GoldBrightOnDark
                )
                Text(
                    text = "IBMS",
                    style = MaterialTheme.typography.displaySmall,
                    color = ObsidianOnPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = strings.appFullName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMutedOnDark
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        CredBracketCard(
            bracketColor = ObsidianPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.selectLanguage,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Select once. You can change language anytime later inside Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                AppLanguage.entries.forEach { lang ->
                    val active = selectedLanguage == lang
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        color = if (active) ObsidianPrimary else SurfaceMuted,
                        border = BorderStroke(1.dp, if (active) GoldBrightOnDark else BorderHairline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) ObsidianOnPrimary else InkPrimary
                            )
                            Text(
                                text = if (active) "ACTIVE" else "SELECT",
                                style = CredOverlineStyle,
                                color = if (active) GoldBrightOnDark else InkSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(
                containerColor = ObsidianPrimary,
                contentColor = ObsidianOnPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("language_setup_continue")
        ) {
            Text(strings.continueBtn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AuthScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    isDark: Boolean = false,
    onToggleDark: (Boolean) -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    val scope = rememberCoroutineScope()
    val authScope = remember(context, scope) {
        (context as? LifecycleOwner)?.lifecycleScope ?: scope
    }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = stringsFor(selectedLanguage)

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = authScope
        )
    }

    fun launchGoogleAuth() {
        errorMessage = null
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            scope = authScope,
            onAuthCancelled = {
                isLoading = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auroraMeshBackground(palette.isDark)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal top row: Brand badge + Theme Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = palette.accentPurple.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "WHOLESALE SUITE",
                    style = CredOverlineStyle,
                    color = palette.accentPurple,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Surface(
                onClick = { onToggleDark(!isDark) },
                color = palette.card,
                shape = androidx.compose.foundation.shape.CircleShape,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .size(42.dp)
                    .testTag("auth_theme_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                        tint = if (isDark) palette.accentAmber else palette.accentPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Animated Hero Graphic Card
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = if (palette.isDark) 4.dp else 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JsonVectorAnimation(
                    rawJsonRes = R.raw.anim_vault_orbit,
                    centerVectorRes = R.drawable.ic_hero_vault,
                    size = 112.dp,
                    accentColor = palette.accentPurple,
                    secondaryColor = palette.accentBlue,
                    contentDescription = "VyaparFlow Smart Vault"
                )
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.signInSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Compact 1-tap Language Picker directly inline (no blocking setup gate!)
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "LANGUAGE",
                    style = CredOverlineStyle,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val active = selectedLanguage == lang
                        Surface(
                            onClick = { onSelectLanguage(lang) },
                            color = if (active) palette.accentBlue else palette.cardMuted,
                            border = BorderStroke(1.dp, if (active) palette.accentBlue else palette.border),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_lang_${lang.code}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.EN -> "English"
                                        AppLanguage.HI -> "हिन्दी"
                                        AppLanguage.HINGLISH -> "Hinglish"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) NeoOnAccent else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            CredElevatedCard(
                containerColor = LossCrimsonBg,
                borderColor = LossCrimson,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage!!,
                    color = LossCrimson,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        // Single Frictionless 1-Tap Sign-In Card
        CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = palette.accentEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Instant Workspace • Live Cloud Sync",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }
                Text(
                    text = "Sign in once with Google to open your shop directly — no multi-step registration forms.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Button(
                    onClick = { launchGoogleAuth() },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(Icons.Default.Key, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Text(
                    text = "Staff joining an existing shop? Sign in above, then tap Settings → Switch Operator to enter your Boss Shop Code.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private enum class OperatorTab {
    BOSS_LOGIN, BOSS_SIGNUP, STAFF_LOGIN, STAFF_SIGNUP
}

@Composable
fun OperatorPortalScreen(
    strings: Strings,
    profile: BusinessProfile?,
    bossStaff: StaffMember?,
    errorMessage: String?,
    isBusy: Boolean,
    onBossEnter: (pin: String) -> Unit,
    onBossLogin: (identifier: String, secret: String, usePinMode: Boolean) -> Unit = { _, sec, _ -> onBossEnter(sec) },
    onBossSignUp: (bizName: String, ownerName: String, email: String, password: String, pin: String) -> Unit = { _, _, _, _, _ -> },
    onForgotBossPin: (verifyEmail: String, newPin: String, onDone: () -> Unit) -> Unit = { _, _, _ -> },
    onStaffLogin: (shopCode: String, email: String, password: String) -> Unit,
    onStaffSignUp: (shopCode: String, name: String, email: String, phone: String, password: String, role: String) -> Unit,
    onDisconnectGoogle: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val hasExistingBossProfile = profile != null && (!profile.bossPin.isNullOrBlank() || !profile.bossPasswordHash.isNullOrBlank())
    var selectedTab by remember(hasExistingBossProfile) {
        mutableStateOf(OperatorTab.BOSS_LOGIN)
    }

    // Boss Login / Sign Up State
    var bossEmail by remember { mutableStateOf("") }
    var bossPassword by remember { mutableStateOf("") }
    var bossPin by remember { mutableStateOf("") }
    var bossUseQuickPin by remember(hasExistingBossProfile) { mutableStateOf(true) }
    var bossBizName by remember { mutableStateOf(profile?.businessName ?: "") }
    var bossOwnerName by remember { mutableStateOf(profile?.ownerName ?: "") }

    // Forgot PIN Dialog
    var showForgotPinDialog by remember { mutableStateOf(false) }
    var forgotEmailInput by remember { mutableStateOf("") }
    var forgotNewPinInput by remember { mutableStateOf("") }

    // Staff Login / Sign Up State
    var shopCode by remember { mutableStateOf("") }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var staffUseQuickPin by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var requestedRole by remember { mutableStateOf("INVENTORY") }

    if (showForgotPinDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPinDialog = false },
            containerColor = palette.card,
            title = { Text(strings.forgotPin, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Verify your registered Google / Boss Email to set a new 4-digit Quick PIN.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = forgotEmailInput,
                        onValueChange = { forgotEmailInput = it },
                        label = { Text("Registered Email *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("forgot_pin_email_input")
                    )
                    OutlinedTextField(
                        value = forgotNewPinInput,
                        onValueChange = { forgotNewPinInput = it.filter(Char::isDigit).take(4) },
                        label = { Text("New 4-Digit Boss PIN *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("forgot_pin_new_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onForgotBossPin(forgotEmailInput, forgotNewPinInput) {
                            showForgotPinDialog = false
                            bossPin = forgotNewPinInput
                            forgotNewPinInput = ""
                        }
                    },
                    enabled = forgotEmailInput.isNotBlank() && forgotNewPinInput.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary),
                    modifier = Modifier.testTag("forgot_pin_submit")
                ) {
                    Text("Reset PIN", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPinDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auroraMeshBackground(palette.isDark)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        NeoHeroCard(modifier = Modifier.fillMaxWidth().neoRise(0)) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NeoOrbitHero(icon = R.drawable.ic_nova_shield, size = 92.dp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    NeoOverline("Operator access", color = NeoSun)
                    Text(
                        text = profile?.businessName?.ifBlank { strings.appTitle } ?: strings.appTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFF1F2E8),
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = strings.appFullName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB9B6AD)
                    )
                }
            }
        }

        // Clean 2x2 Role & Auth Selector (Sign Up Boss, Login Boss, Sign Up Staff, Login Staff)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PortalModeTile(
                    title = strings.bossSignupTab,
                    selected = selectedTab == OperatorTab.BOSS_SIGNUP,
                    onClick = { selectedTab = OperatorTab.BOSS_SIGNUP },
                    modifier = Modifier.weight(1f).testTag("tab_boss_signup")
                )
                PortalModeTile(
                    title = strings.bossLoginTab,
                    selected = selectedTab == OperatorTab.BOSS_LOGIN,
                    onClick = { selectedTab = OperatorTab.BOSS_LOGIN },
                    modifier = Modifier.weight(1f).testTag("tab_boss_access")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PortalModeTile(
                    title = strings.staffSignupTab,
                    selected = selectedTab == OperatorTab.STAFF_SIGNUP,
                    onClick = { selectedTab = OperatorTab.STAFF_SIGNUP },
                    modifier = Modifier.weight(1f).testTag("tab_staff_signup")
                )
                PortalModeTile(
                    title = strings.staffLoginTab,
                    selected = selectedTab == OperatorTab.STAFF_LOGIN,
                    onClick = { selectedTab = OperatorTab.STAFF_LOGIN },
                    modifier = Modifier.weight(1f).testTag("tab_staff_login")
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            CredElevatedCard(
                containerColor = LossCrimsonBg,
                borderColor = LossCrimson,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    color = LossCrimson,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        when (selectedTab) {
            OperatorTab.BOSS_LOGIN -> {
                CredObsidianCard(
                    borderColor = GoldBrightOnDark.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CredCircleBadge(
                                icon = Icons.Default.AdminPanelSettings,
                                tint = GoldBrightOnDark,
                                containerColor = ObsidianElevated,
                                size = 44.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("OWNER VAULT LOGIN", style = CredOverlineStyle, color = GoldBrightOnDark)
                                Text(
                                    text = bossStaff?.name?.ifBlank { strings.bossMode } ?: strings.bossMode,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ObsidianOnPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = bossUseQuickPin,
                                onClick = { bossUseQuickPin = true },
                                label = { Text(strings.quickPinMode, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldBrightOnDark,
                                    selectedLabelColor = ObsidianPrimary,
                                    containerColor = ObsidianElevated,
                                    labelColor = InkMutedOnDark
                                ),
                                modifier = Modifier.weight(1f).testTag("boss_pin_mode_chip")
                            )
                            FilterChip(
                                selected = !bossUseQuickPin,
                                onClick = { bossUseQuickPin = false },
                                label = { Text("Email & Password", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldBrightOnDark,
                                    selectedLabelColor = ObsidianPrimary,
                                    containerColor = ObsidianElevated,
                                    labelColor = InkMutedOnDark
                                ),
                                modifier = Modifier.weight(1f).testTag("boss_password_mode_chip")
                            )
                        }

                        if (bossUseQuickPin) {
                            Text(
                                text = if (hasExistingBossProfile) "Enter your 4-digit Quick PIN" else "Create a 4-digit Quick PIN",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFB9B6AD),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                            NeoPinPad(
                                value = bossPin,
                                onValueChange = { bossPin = it.filter(Char::isDigit).take(4) },
                                onDark = true,
                                shakeKey = errorMessage,
                                tag = "boss_pin_input"
                            )
                        } else {
                            OutlinedTextField(
                                value = bossEmail,
                                onValueChange = { bossEmail = it },
                                label = { Text("Boss Email Address *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                colors = credDarkTextFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("boss_login_email_input")
                            )
                            OutlinedTextField(
                                value = bossPassword,
                                onValueChange = { bossPassword = it },
                                label = { Text("Password *") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                colors = credDarkTextFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("boss_login_password_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { showForgotPinDialog = true },
                                modifier = Modifier.testTag("boss_forgot_pin_button")
                            ) {
                                Text(strings.forgotPin, color = GoldBrightOnDark, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                if (bossUseQuickPin) onBossEnter(bossPin)
                                else onBossLogin(bossEmail, bossPassword, false)
                            },
                            enabled = !isBusy && (if (bossUseQuickPin) bossPin.length == 4 else bossEmail.isNotBlank() && bossPassword.isNotBlank()),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBrightOnDark,
                                contentColor = ObsidianPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("boss_enter_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianPrimary, strokeWidth = 2.dp)
                            } else {
                                Text(
                                    text = "Unlock ${strings.bossMode}",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            OperatorTab.BOSS_SIGNUP -> {
                CredBracketCard(
                    bracketColor = CobaltPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CredCircleBadge(icon = Icons.Default.Business, tint = CobaltPrimary)
                            Column {
                                Text("NEW SHOP REGISTRATION", style = CredOverlineStyle, color = CobaltPrimary)
                                Text(strings.bossSignupTab, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                        OutlinedTextField(
                            value = bossBizName,
                            onValueChange = { bossBizName = it },
                            label = { Text("${strings.businessName} *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("boss_signup_biz_name")
                        )
                        OutlinedTextField(
                            value = bossOwnerName,
                            onValueChange = { bossOwnerName = it },
                            label = { Text("${strings.ownerName} *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("boss_signup_owner_name")
                        )
                        OutlinedTextField(
                            value = bossEmail,
                            onValueChange = { bossEmail = it },
                            label = { Text("Boss Email Address *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("boss_signup_email")
                        )
                        OutlinedTextField(
                            value = bossPassword,
                            onValueChange = { bossPassword = it },
                            label = { Text("Password (min 4 chars) *") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("boss_signup_password")
                        )
                        OutlinedTextField(
                            value = bossPin,
                            onValueChange = { bossPin = it.filter(Char::isDigit).take(4) },
                            label = { Text("Set 4-Digit Quick PIN *") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("boss_signup_pin")
                        )
                        Button(
                            onClick = { onBossSignUp(bossBizName, bossOwnerName, bossEmail, bossPassword, bossPin) },
                            enabled = !isBusy && bossBizName.isNotBlank() && bossOwnerName.isNotBlank() &&
                                bossEmail.isNotBlank() && bossPassword.length >= 4 && bossPin.length == 4,
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("boss_signup_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianOnPrimary, strokeWidth = 2.dp)
                            } else {
                                Text("Create Shop & Enter Boss Mode", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            OperatorTab.STAFF_LOGIN -> {
                CredBracketCard(
                    bracketColor = ObsidianPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CredCircleBadge(icon = Icons.Default.Person, tint = ObsidianPrimary)
                            Column {
                                Text("STAFF CREDENTIALS", style = CredOverlineStyle, color = InkSecondary)
                                Text(strings.staffLoginTab, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !staffUseQuickPin,
                                onClick = { staffUseQuickPin = false },
                                label = { Text("Password", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ObsidianPrimary,
                                    selectedLabelColor = GoldBrightOnDark,
                                    containerColor = SurfaceMuted
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = staffUseQuickPin,
                                onClick = { staffUseQuickPin = true },
                                label = { Text(strings.quickPinMode, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ObsidianPrimary,
                                    selectedLabelColor = GoldBrightOnDark,
                                    containerColor = SurfaceMuted
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = shopCode,
                            onValueChange = { shopCode = it.uppercase().take(10) },
                            label = { Text("Shop Code (Ask Boss if on another phone)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("staff_login_shop_code")
                        )
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            label = { Text("Staff Mobile Number or Email *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("staff_login_email")
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { raw ->
                                password = if (staffUseQuickPin) raw.filter(Char::isDigit).take(4) else raw
                            },
                            label = { Text(if (staffUseQuickPin) "4-Digit PIN *" else "Password *") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (staffUseQuickPin) KeyboardType.NumberPassword else KeyboardType.Password
                            ),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("staff_login_password")
                        )
                        Button(
                            onClick = { onStaffLogin(shopCode, identifier, password) },
                            enabled = !isBusy && identifier.isNotBlank() && password.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("staff_login_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianOnPrimary, strokeWidth = 2.dp)
                            } else {
                                Text(strings.staffLoginTab, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            OperatorTab.STAFF_SIGNUP -> {
                CredBracketCard(
                    bracketColor = CobaltPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CredCircleBadge(icon = Icons.Default.PersonAdd, tint = CobaltPrimary)
                            Column {
                                Text("NEW OPERATOR", style = CredOverlineStyle, color = CobaltPrimary)
                                Text(strings.staffSignupTab, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                        Text(
                            text = "After registering, your screen stays locked until the Boss verifies your account and assigns your modules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        OutlinedTextField(
                            value = shopCode,
                            onValueChange = { shopCode = it.uppercase().take(10) },
                            label = { Text("Boss Shop Code (Optional on owner device)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("staff_signup_shop_code")
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("staff_signup_name")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("${strings.mobileNumber} *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            label = { Text("Email Address (Optional if Phone given)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("staff_signup_email")
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password or 4-Digit Quick PIN *") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("staff_signup_password")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("INVENTORY", "BILLING", "SALES").forEach { r ->
                                FilterChip(
                                    selected = requestedRole == r,
                                    onClick = { requestedRole = r },
                                    label = { Text(r, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ObsidianPrimary,
                                        selectedLabelColor = ObsidianOnPrimary
                                    )
                                )
                            }
                        }
                        Button(
                            onClick = { onStaffSignUp(shopCode, name, identifier, phone, password, requestedRole) },
                            enabled = !isBusy && name.isNotBlank() && (identifier.isNotBlank() || phone.isNotBlank()) && password.length >= 4,
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("staff_signup_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianOnPrimary, strokeWidth = 2.dp)
                            } else {
                                Text("Register & Wait for Boss Approval", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = onDisconnectGoogle,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
            border = BorderStroke(1.dp, palette.border),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = palette.textPrimary)
            Spacer(Modifier.width(8.dp))
            Text("Switch Google Account", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PortalModeTile(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(
                if (selected) Brush.verticalGradient(listOf(Color(0xFFFFD66B), NeoSun))
                else Brush.verticalGradient(listOf(palette.card, palette.cardMuted))
            )
            .border(1.dp, if (selected) NeoSun.copy(alpha = 0.7f) else palette.border, shape)
            .neoPressable(scaleTo = 0.96f, onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) NeoOnSun else palette.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
fun PendingVerificationScreen(
    strings: Strings,
    staff: StaffMember?,
    fallbackEmail: String,
    onSwitchOperator: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val isRejected = staff?.verificationStatus == "REJECTED" || (staff != null && !staff.isActive)
    val accent = if (isRejected) NeoCoral else NeoSun
    Column(
        modifier = Modifier
            .fillMaxSize()
            .auroraMeshBackground(palette.isDark)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NeoOrbitHero(
            icon = if (isRejected) R.drawable.ic_nova_lock else R.drawable.ic_nova_shield,
            size = 220.dp,
            modifier = Modifier.neoRise(0)
        )
        Spacer(Modifier.height(10.dp))
        NeoPill(
            text = if (isRejected) "Access paused" else "Waiting for approval",
            color = accent,
            modifier = Modifier.neoRise(1)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (isRejected) "Access Paused by Owner" else strings.verificationPendingTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.neoRise(2)
        )
        Spacer(Modifier.height(18.dp))
        NeoCard(
            modifier = Modifier.fillMaxWidth().neoRise(3),
            glow = accent
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                NeoAvatar(staff?.name?.ifBlank { "Staff" } ?: "Staff", size = 48.dp, ring = accent)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${staff?.name?.ifBlank { "Staff Operator" } ?: "Staff Operator"} \u2022 ${staff?.role ?: "STAFF"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = staff?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
                        style = CredMonoMediumStyle,
                        color = palette.textSecondary
                    )
                    Text(
                        text = if (isRejected) {
                            "Your operator access has been paused by the Boss. No shop sales, profit, or inventory data is visible."
                        } else {
                            "${strings.verificationPendingDesc} Business data stays strictly hidden until approved."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onSwitchOperator,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("pending_switch_operator")
        ) {
            Text(strings.switchOperator, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FeatureBullet(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CredCircleBadge(
            icon = icon,
            tint = ObsidianPrimary,
            containerColor = SurfaceMuted,
            size = 38.dp
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = InkPrimary
        )
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                Firebase.auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

    scope.launch {
        try {
            val activity = context as? Activity ?: throw IllegalStateException("Activity context required")
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                Firebase.auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}
