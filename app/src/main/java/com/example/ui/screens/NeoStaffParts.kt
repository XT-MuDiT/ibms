package com.example.ui.screens

import com.example.ui.util.tx
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessTransaction
import com.example.data.model.StaffAttendanceRecord
import com.example.data.model.StaffMember
import com.example.ui.neo.NeoCard
import com.example.ui.neo.NeoOverline
import com.example.ui.neo.NeoRankRow
import com.example.ui.neo.NeoSectionHeader
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.NeoCoral
import com.example.ui.theme.NeoMint
import com.example.ui.theme.NeoSky
import com.example.ui.theme.NeoSun
import com.example.ui.util.formatCompactInr
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val DAY_MS_STAFF = 24L * 60L * 60L * 1000L

/** Fourteen small squares, oldest on the left: present, half day, absent, paid leave, or nothing marked. */
@Composable
fun NeoAttendanceStrip(staffId: String, attendance: List<StaffAttendanceRecord>, modifier: Modifier = Modifier) {
    val palette = LocalIbmsPalette.current
    val statuses = remember(staffId, attendance) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val byDay = attendance.filter { it.staffId == staffId }.associateBy { it.dateKey }
        val today = System.currentTimeMillis()
        (13 downTo 0).map { back -> byDay[fmt.format(Date(today - back * DAY_MS_STAFF))]?.status }
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        NeoOverline(tx("Pichhle 14 din", "Last 14 days"))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            statuses.forEach { st ->
                val color = when (st) {
                    "PRESENT" -> NeoMint
                    "HALF_DAY" -> NeoSun
                    "ABSENT" -> NeoCoral
                    "PAID_LEAVE" -> NeoSky
                    else -> Color.Transparent
                }
                val shape = RoundedCornerShape(5.dp)
                Box(
                    Modifier
                        .weight(1f)
                        .height(16.dp)
                        .clip(shape)
                        .background(color)
                        .then(if (st == null) Modifier.border(1.dp, palette.border, shape) else Modifier)
                )
            }
        }
    }
}

/** Who billed the most in the last 30 days (counted by the staff name stored on each bill). */
@Composable
fun NeoStaffLeaderboard(staff: List<StaffMember>, transactions: List<BusinessTransaction>, modifier: Modifier = Modifier) {
    val rows = remember(staff, transactions) {
        val since = System.currentTimeMillis() - 30L * DAY_MS_STAFF
        transactions.filter { it.isSale && it.effectiveDateMs >= since && it.staffName.isNotBlank() }
            .groupBy { it.staffName }
            .map { (name, bills) -> Triple(name, bills.size, bills.sumOf { it.totalAmount }) }
            .sortedByDescending { it.third }
            .take(5)
    }
    if (rows.isEmpty()) return
    val maxV = rows.maxOf { it.third }.takeIf { it > 0.0 } ?: 1.0
    val colors = listOf(NeoSun, NeoMint, NeoSky, NeoCoral, NeoMint)
    NeoCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NeoSectionHeader(tx("Is mahine ke star", "Stars of the month"), subtitle = tx("Pichhle 30 din mein sabse zyada bikri", "Most sales in the last 30 days"))
            rows.forEachIndexed { i, (name, count, total) ->
                NeoRankRow(i + 1, "$name  \u2022  $count bill", formatCompactInr(total), (total / maxV).toFloat(), colors[i % colors.size])
            }
        }
    }
}
