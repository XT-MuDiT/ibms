package com.example.ui.shots

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredElevatedCard
import com.example.ui.neo.Button
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoHeroCard
import com.example.ui.neo.OutlinedButton
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoAmountHuge
import com.example.ui.theme.NeoAmountLarge
import com.example.ui.theme.NeoSerifTagline
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h1900dp-xhdpi")
class NeoGalleryTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Composable
    private fun Gallery() {
        val palette = LocalIbmsPalette.current
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Namaste, Mudit", style = NeoSerifTagline, color = palette.textSecondary)
            Text("DESIGN GALLERY", style = CredOverlineStyle, color = palette.accentPurple)
            Text("Shree Ganesh Traders", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
            Text("Body text in Manrope reads calm and clear, even at small sizes.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)

            NeoHeroCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("AAJ KI BIKRI", style = CredOverlineStyle, color = Color(0xFFFFC53D))
                    Text("\u20B948,250", style = NeoAmountHuge, color = Color.White)
                    Text("14 bills  \u2022  \u20B96,120 munafa", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                NeoCard(modifier = Modifier.weight(1f), glow = AuroraEmerald) {
                    Column(Modifier.padding(16.dp)) {
                        Text("LENA HAI", style = CredOverlineStyle, color = palette.textSecondary)
                        Text("\u20B91.85L", style = NeoAmountLarge, color = AuroraEmerald)
                    }
                }
                NeoCard(modifier = Modifier.weight(1f), glow = LossCrimson) {
                    Column(Modifier.padding(16.dp)) {
                        Text("DENA HAI", style = CredOverlineStyle, color = palette.textSecondary)
                        Text("\u20B992.3K", style = NeoAmountLarge, color = LossCrimson)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Bill banao") }
                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Khata") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {}, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White)
                ) { Text("Payment mila") }
                Button(
                    onClick = {}, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = LossCrimson, contentColor = Color.White)
                ) { Text("Delete") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {}, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary)
                ) { Text("Obsidian") }
                Button(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text("Disabled") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = true, onClick = {}, label = { Text("Sab") })
                FilterChip(selected = false, onClick = {}, label = { Text("Customers") })
                FilterChip(selected = false, onClick = {}, label = { Text("Suppliers") })
            }
            OutlinedTextField(value = "Rahul Provision", onValueChange = {}, label = { Text("Party ka naam") }, modifier = Modifier.fillMaxWidth())

            CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("CredElevatedCard", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text("Every old screen that used this card now gets the new surface.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
            CredBracketCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("CredBracketCard", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text("Corner brackets stay as a signature detail.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
        }
    }

    @Test
    fun galleryDark() = rule.shoot("neo_gallery_dark", dark = true) { Gallery() }

    @Test
    fun galleryLight() = rule.shoot("neo_gallery_light", dark = false) { Gallery() }
}
