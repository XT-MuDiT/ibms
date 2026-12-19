package com.example.ui.shots

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.neo.NeoAreaChart
import com.example.ui.neo.NeoAvatar
import com.example.ui.neo.NeoBarChart
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoDonut
import com.example.ui.neo.NeoEmptyState
import com.example.ui.neo.NeoIconTile
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoPill
import com.example.ui.neo.NeoPoint
import com.example.ui.neo.NeoRing
import com.example.ui.neo.NeoSearchPill
import com.example.ui.neo.NeoSectionHeader
import com.example.ui.neo.NeoSegmentBar
import com.example.ui.neo.NeoSegmented
import com.example.ui.neo.NeoSlice
import com.example.ui.neo.NeoSparkline
import com.example.ui.neo.NeoStat
import com.example.ui.neo.NeoSwipeToConfirm
import com.example.ui.neo.NeoTopBar
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.theme.NeoViolet
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h2300dp-xhdpi")
class NeoGallery2Test {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val week = listOf(
        NeoPoint("Mon", 12400f), NeoPoint("Tue", 18200f), NeoPoint("Wed", 9800f), NeoPoint("Thu", 22100f),
        NeoPoint("Fri", 26400f), NeoPoint("Sat", 31800f), NeoPoint("Sun", 15200f)
    )

    @Composable
    private fun Gallery() {
        val palette = LocalIbmsPalette.current
        var seg by remember { mutableIntStateOf(0) }
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NeoTopBar(title = "Insights", overline = "Hisaab ek nazar mein", onBack = {})
            NeoSearchPill("Party ya bill dhundho", onClick = {})
            NeoSegmented(listOf("Hafta", "Mahina", "Saal"), seg, { seg = it })

            NeoCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeoSectionHeader("Bikri", subtitle = "Pichhle 7 din", actionLabel = "Sab dekho", onAction = {})
                    NeoAreaChart(week, NeoSun, valueFormat = { "\u20B9" + (it / 1000).toInt() + "K" })
                }
            }
            NeoCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeoSectionHeader("Din ke hisaab se")
                    NeoBarChart(week, NeoMint, valueFormat = { "\u20B9" + (it / 1000).toInt() + "K" })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                NeoCard(Modifier.weight(1f)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeoStat("Munafa", "\u20B96.1K", NeoMint, note = "+12% kal se")
                        NeoSparkline(listOf(3f, 5f, 4f, 7f, 6f, 9f, 8f, 11f), NeoMint, Modifier.fillMaxWidth().height(36.dp))
                    }
                }
                NeoCard(Modifier.weight(1f)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeoStat("Kharcha", "\u20B91.2K", NeoCoral, note = "-4% kal se")
                        NeoSparkline(listOf(9f, 8f, 9f, 6f, 7f, 4f, 5f, 3f), NeoCoral, Modifier.fillMaxWidth().height(36.dp))
                    }
                }
            }
            NeoCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    NeoDonut(
                        listOf(NeoSlice("Cash", 54f, NeoMint), NeoSlice("UPI", 31f, NeoSky), NeoSlice("Udhar", 15f, NeoCoral)),
                        diameter = 132.dp, thickness = 16.dp, centerTop = "\u20B948K", centerBottom = "AAJ"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeoPill("Cash 54%", NeoMint)
                        NeoPill("UPI 31%", NeoSky)
                        NeoPill("Udhar 15%", NeoCoral)
                    }
                }
            }
            NeoCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeoOverline("Lena hai ki umar")
                    NeoSegmentBar(listOf(0.5f to NeoMint, 0.3f to NeoSun, 0.2f to NeoCoral))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeoPill("0-30 din", NeoMint)
                        NeoPill("31-60", NeoSun)
                        NeoPill("60+", NeoCoral, filled = true)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                NeoRing(0.72f, NeoViolet, size = 72.dp) { Text("72%", color = palette.textPrimary) }
                NeoAvatar("Rahul Provision", size = 56.dp)
                NeoAvatar("Sita Devi", size = 56.dp, ring = NeoMint)
                NeoIconTile(R.drawable.ic_nova_wallet, NeoSun)
                NeoIconTile(R.drawable.ic_nova_truck, NeoSky)
            }
            NeoSwipeToConfirm("Payment mila - swipe karo", onConfirm = {})
            NeoCard(Modifier.fillMaxWidth()) {
                NeoEmptyState("Abhi koi bill nahi", "Pehla bill banao aur yahan dikhega.", R.drawable.ic_nova_bill, actionLabel = "Bill banao", onAction = {})
            }
        }
    }

    @Test
    fun galleryChartsDark() = rule.shoot("neo_charts_dark", dark = true) { Gallery() }

    @Test
    fun galleryChartsLight() = rule.shoot("neo_charts_light", dark = false) { Gallery() }
}
