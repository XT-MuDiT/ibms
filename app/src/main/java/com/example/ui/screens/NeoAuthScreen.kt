package com.example.ui.screens

import com.example.ui.util.tx
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.R
import com.example.data.auth.StaffAccounts
import com.example.data.model.AppLanguage
import com.example.ui.brand.BrandMark
import com.example.ui.brand.BrandWordmark
import com.example.ui.neo.Button
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPinPad
import com.example.ui.neo.NeoSegmented
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoOnSun
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NovaDisplayFamily
import com.example.ui.theme.auroraMeshBackground
import com.example.ui.theme.neoInk
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private enum class AuthRole { CHOOSE, BOSS, STAFF }

/**
 * Login made simple: "Aap kaun ho?"
 *  - Malik (Boss): one Google login, and the shop opens as admin.
 *  - Staff: the Login ID + PIN the boss made in Staff. No shop code, no approval wait.
 */
@Composable
fun NeoAuthScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    isDark: Boolean = false,
    onToggleDark: (Boolean) -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalIbmsPalette.current
    val scope = rememberCoroutineScope()
    val authScope = remember(context, scope) { (context as? LifecycleOwner)?.lifecycleScope ?: scope }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var role by rememberSaveable { mutableStateOf(AuthRole.CHOOSE) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            onAuthCancelled = { isLoading = false }
        )
    }

    // Returning boss: try the saved Google account quietly once "Malik" is picked.
    LaunchedEffect(role) {
        if (role == AuthRole.BOSS) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = {},
                scope = authScope
            )
        }
    }

    Box(Modifier.fillMaxSize().auroraMeshBackground(palette.isDark).testTag("auth_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ---- Language + theme ----
            Row(Modifier.fillMaxWidth().neoRise(0), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeoSegmented(
                    options = listOf("EN", "हिन्दी", "Hinglish"),
                    selectedIndex = when (selectedLanguage) {
                        AppLanguage.EN -> 0
                        AppLanguage.HI -> 1
                        AppLanguage.HINGLISH -> 2
                    },
                    onSelect = { i -> onSelectLanguage(listOf(AppLanguage.EN, AppLanguage.HI, AppLanguage.HINGLISH)[i]) },
                    modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.cardMuted)
                        .border(1.dp, palette.border, CircleShape)
                        .neoPressable(scaleTo = 0.9f) { onToggleDark(!isDark) }
                        .testTag("auth_theme_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(if (isDark) R.drawable.ic_nova_sun else R.drawable.ic_nova_moon),
                        contentDescription = if (isDark) "Light mode" else "Dark mode",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            BrandMark(size = 92.dp, glow = true, modifier = Modifier.neoRise(1))
            BrandWordmark(modifier = Modifier.neoRise(2))
            Spacer(Modifier.height(4.dp))

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage.orEmpty(),
                    color = LossCrimson,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LossCrimsonBg)
                        .border(1.dp, LossCrimson.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                        .testTag("auth_error")
                )
            }

            AnimatedContent(
                targetState = role,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    (slideInHorizontally(tween(320)) { if (forward) it / 3 else -it / 3 } + fadeIn(tween(260)) + scaleIn(tween(320), initialScale = 0.96f))
                        .togetherWith(slideOutHorizontally(tween(260)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(200)))
                },
                label = "auth_role"
            ) { current ->
                when (current) {
                    AuthRole.CHOOSE -> RoleChooser(
                        onBoss = {
                            errorMessage = null
                            role = AuthRole.BOSS
                        },
                        onStaff = {
                            errorMessage = null
                            role = AuthRole.STAFF
                        }
                    )
                    AuthRole.BOSS -> BossPanel(
                        isLoading = isLoading,
                        onGoogle = { launchGoogleAuth() },
                        onBack = {
                            errorMessage = null
                            role = AuthRole.CHOOSE
                        }
                    )
                    AuthRole.STAFF -> StaffPanel(
                        onBack = {
                            errorMessage = null
                            role = AuthRole.CHOOSE
                        },
                        onError = { errorMessage = it },
                        onSuccess = onAuthSuccess
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleChooser(onBoss: () -> Unit, onStaff: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(tx("Aap kaun ho?", "Who are you?"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RoleCard(
                title = tx("Main Malik hu", "I am the owner"),
                sub = tx("Dukaan ka admin. Google se login.", "Shop admin. Sign in with Google."),
                icon = Icons.Default.Storefront,
                tint = NeoSun,
                tag = "auth_role_boss",
                modifier = Modifier.weight(1f),
                onClick = onBoss
            )
            RoleCard(
                title = tx("Main Staff hu", "I am staff"),
                sub = tx("Malik ka diya ID aur PIN.", "ID and PIN from the owner."),
                icon = Icons.Default.Badge,
                tint = NeoMint,
                tag = "auth_role_staff",
                modifier = Modifier.weight(1f),
                onClick = onStaff
            )
        }
        Text(
            tx("Pehli baar? \"Main Malik hu\" chuno — Google login karte hi aapki dukaan ban jayegi.", "First time? Choose \"I am the owner\" — your shop is created as soon as you sign in with Google."),
            color = palette.textSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RoleCard(
    title: String,
    sub: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier
            .height(186.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = if (palette.isDark) 0.30f else 0.26f), palette.card),
                    start = Offset.Zero,
                    end = Offset(500f, 700f)
                )
            )
            .border(1.dp, tint.copy(alpha = 0.45f), shape)
            .neoPressable(scaleTo = 0.95f, onClick = onClick)
            .padding(16.dp)
            .testTag(tag),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(tint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = NeoOnSun, modifier = Modifier.size(28.dp))
        }
        Column {
            Text(title, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text(sub, color = palette.textSecondary, fontSize = 12.5.sp)
        }
    }
}

@Composable
private fun PanelBack(label: String, onBack: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Row(
        Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(palette.cardMuted)
            .border(1.dp, palette.border, RoundedCornerShape(99.dp))
            .neoPressable(scaleTo = 0.95f, onClick = onBack)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag("auth_back"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
        Text(label, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BossPanel(isLoading: Boolean, onGoogle: () -> Unit, onBack: () -> Unit) {
    val palette = LocalIbmsPalette.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PanelBack(tx("Wapas", "Back"), onBack)
        NeoOverline(tx("Malik / Admin login", "Owner / Admin login"), color = neoInk(NeoSun))
        Text(tx("Google se ek tap me andar", "One tap in with Google"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text(
            tx("Aapka Google account hi aapki dukaan ki chaabi hai. Staff ke login aap andar Staff me jaake banaoge.", "Your Google account is the key to your shop. You create staff logins inside, under Staff."),
            color = palette.textSecondary,
            fontSize = 14.sp
        )
        Button(
            onClick = onGoogle,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(62.dp).testTag("google_sign_in_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = NeoOnSun)
            } else {
                Icon(painterResource(R.drawable.ic_nova_lock), contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(tx("Google se login karo", "Sign in with Google"), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun StaffPanel(onBack: () -> Unit, onError: (String?) -> Unit, onSuccess: () -> Unit) {
    val palette = LocalIbmsPalette.current
    var loginId by rememberSaveable { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeoMint,
        focusedLabelColor = neoInk(NeoMint),
        cursorColor = NeoMint
    )

    fun submit() {
        val id = StaffAccounts.loginIdAsTyped(loginId)
        if (id.isBlank() || secret.length < StaffAccounts.MIN_SECRET) {
            onError(tx("Login ID aur ${StaffAccounts.MIN_SECRET}-digit PIN dono daalo.", "Enter both Login ID and ${StaffAccounts.MIN_SECRET}-digit PIN."))
            return
        }
        onError(null)
        busy = true
        Firebase.auth.signInWithEmailAndPassword(StaffAccounts.emailFor(id), secret)
            .addOnCompleteListener { task ->
                busy = false
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    onError(StaffAccounts.friendlyError(task.exception))
                }
            }
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PanelBack(tx("Wapas", "Back"), onBack)
        NeoOverline("Staff login", color = neoInk(NeoMint))
        Text(tx("Malik ka diya ID aur PIN", "ID and PIN from the owner"), color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        OutlinedTextField(
            value = loginId,
            onValueChange = { loginId = it.take(80) },
            label = { Text(tx("Login ID (mobile number / naam)", "Login ID (mobile number / name)")) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("staff_login_id_input")
        )
        OutlinedTextField(
            value = secret,
            onValueChange = { secret = it.trim().take(30) },
            label = { Text("PIN / Password") },
            singleLine = true,
            visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
            trailingIcon = {
                IconButton(onClick = { show = !show }) {
                    Icon(if (show) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = tx("PIN dikhao", "Show PIN"))
                }
            },
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("staff_login_pin_input")
        )
        Button(
            onClick = { submit() },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().height(62.dp).testTag("staff_login_button")
        ) {
            if (busy) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = NeoOnSun)
            } else {
                Text(tx("Login karo", "Log in"), style = MaterialTheme.typography.titleMedium)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NeoSky.copy(alpha = 0.12f))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Badge, contentDescription = null, tint = neoInk(NeoSky), modifier = Modifier.size(20.dp))
            Text(
                tx("ID aur PIN aapke malik ke phone me Staff page par banta hai. PIN bhool gaye to malik se naya login banwa lo.", "ID and PIN are made on the owner's phone in the Staff page. Forgot your PIN? Ask the owner for a new login."),
                color = palette.textSecondary,
                fontSize = 12.5.sp
            )
        }
    }
}

/**
 * Boss app lock: shown only when the boss has set a 4-digit PIN. Keypad, "PIN bhool gaye?" and Logout.
 */
@Composable
fun BossLockScreen(
    shopName: String,
    errorMessage: String?,
    isBusy: Boolean,
    onUnlock: (String) -> Unit,
    onForgotPin: () -> Unit,
    onLogout: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var pin by remember { mutableStateOf("") }
    LaunchedEffect(pin) {
        if (pin.length == 4) onUnlock(pin)
    }
    LaunchedEffect(errorMessage) {
        if (!errorMessage.isNullOrBlank()) pin = ""
    }
    Box(Modifier.fillMaxSize().auroraMeshBackground(palette.isDark).testTag("boss_lock_screen")) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
        ) {
            BrandMark(size = 72.dp, glow = true)
            Text(shopName, color = palette.textPrimary, fontFamily = NovaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, textAlign = TextAlign.Center)
            Text(tx("Boss PIN daalo", "Enter Boss PIN"), color = palette.textSecondary, fontSize = 15.sp)
            NeoPinPad(
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                length = 4,
                shakeKey = errorMessage,
                tag = "boss_pin_input"
            )
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = LossCrimson, fontSize = 13.sp, textAlign = TextAlign.Center)
            }
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp, color = NeoSun)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    tx("PIN bhool gaye?", "Forgot PIN?"),
                    color = neoInk(NeoSun),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .neoPressable(scaleTo = 0.95f, onClick = onForgotPin)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("boss_lock_forgot")
                )
                Text(
                    "Logout",
                    color = palette.textSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .neoPressable(scaleTo = 0.95f, onClick = onLogout)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("boss_lock_logout")
                )
            }
        }
    }
}
