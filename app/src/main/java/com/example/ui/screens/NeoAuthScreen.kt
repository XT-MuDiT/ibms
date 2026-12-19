package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.localization.stringsFor
import com.example.ui.neo.Button
import com.example.ui.neo.NeoOrbitHero
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoSegmented
import com.example.ui.neo.neoPressable
import com.example.ui.neo.neoRise
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSerifTagline
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.auroraMeshBackground

/**
 * Sign-in in the Neo look: slow orbiting rings, a serif tagline, one big key to press.
 * Behaviour is the same as AuthScreen: silent sign-in on open, Google sign-in on tap,
 * language switch and dark/light switch kept on the same screen.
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
            onAuthCancelled = { isLoading = false }
        )
    }

    Box(Modifier.fillMaxSize().auroraMeshBackground(palette.isDark)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth().neoRise(0), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                NeoPill("WHOLESALE SUITE", palette.accentPurple)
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
                        contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            NeoOrbitHero(icon = R.drawable.ic_nova_shield, modifier = Modifier.neoRise(1), size = 250.dp)

            Column(Modifier.neoRise(2), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Dukaan ka poora hisaab,", style = NeoSerifTagline, color = palette.textSecondary, textAlign = TextAlign.Center)
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.signInSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Row(Modifier.neoRise(3), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeoPill("Billing", NeoSun)
                NeoPill("Khata", NeoMint)
                NeoPill("Stock", NeoSky)
                NeoPill("Staff", NeoViolet)
            }

            Spacer(Modifier.height(4.dp))

            NeoSegmented(
                options = AppLanguage.entries.map {
                    when (it) {
                        AppLanguage.EN -> "English"
                        AppLanguage.HI -> "\u0939\u093F\u0928\u094D\u0926\u0940"
                        AppLanguage.HINGLISH -> "Hinglish"
                    }
                },
                selectedIndex = AppLanguage.entries.indexOf(selectedLanguage).coerceAtLeast(0),
                onSelect = { onSelectLanguage(AppLanguage.entries[it]) },
                modifier = Modifier.neoRise(4)
            )

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage!!,
                    color = LossCrimson,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LossCrimsonBg)
                        .border(1.dp, LossCrimson.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                )
            }

            Button(
                onClick = { launchGoogleAuth() },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(64.dp).neoRise(5).testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = com.example.ui.theme.NeoOnSun)
                } else {
                    Icon(painterResource(R.drawable.ic_nova_lock), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Continue with Google", style = MaterialTheme.typography.titleMedium)
                }
            }

            NeoOverline("Sirf ek tap  \u2022  Live cloud sync", color = palette.textSecondary)
            Text(
                text = "Staff joining an existing shop? Sign in above, then tap Settings \u2192 Switch Operator to enter your Boss Shop Code.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
