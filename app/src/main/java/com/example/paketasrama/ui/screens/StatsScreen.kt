@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paketasrama.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.paketasrama.domain.PackageStatus
import com.example.paketasrama.domain.status
import com.example.paketasrama.ui.components.EmptyState
import com.example.paketasrama.ui.components.statusColor
import com.example.paketasrama.util.DAY_MS
import com.example.paketasrama.util.formatDayLabel
import com.example.paketasrama.util.startOfDay
import com.example.paketasrama.viewmodel.PackageViewModel

private data class Bar(val label: String, val value: Int, val color: Color)

@Composable
fun StatsScreen(vm: PackageViewModel) {
    val all by vm.packages.collectAsState()
    val now = System.currentTimeMillis()
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    // Warna status harus dibaca di konteks Composable, bukan di dalam lambda map
    val statusColors = PackageStatus.entries.associateWith { statusColor(it) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Statistik", fontWeight = FontWeight.Bold) }) },
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        if (all.isEmpty()) {
            Column(Modifier.padding(padding)) {
                EmptyState(
                    icon = Icons.Default.BarChart,
                    title = "Belum ada data",
                    subtitle = "Statistik muncul setelah ada paket yang dicatat."
                )
            }
            return@Scaffold
        }

        val perStatus = PackageStatus.entries.map { s ->
            Bar(s.label, all.count { it.pkg.status(now) == s }, statusColors.getValue(s))
        }
        val perCourier = all.groupBy { it.courier.name }
            .map { (name, list) -> Bar(name, list.size, primary) }
            .sortedByDescending { it.value }
        val today = startOfDay(now)
        val perDay = (6 downTo 0).map { i ->
            val day = startOfDay(today - i * DAY_MS)
            Bar(formatDayLabel(day), all.count { startOfDay(it.pkg.receivedDate) == day }, secondary)
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ChartCard("Paket Berdasarkan Status", perStatus)
            ChartCard("Paket per Ekspedisi", perCourier)
            ChartCard("Paket Masuk 7 Hari Terakhir", perDay)
        }
    }
}

@Composable
private fun ChartCard(title: String, bars: List<Bar>) {
    val max = (bars.maxOfOrNull { it.value } ?: 0).coerceAtLeast(1)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            bars.forEach { bar ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        bar.label,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(110.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        // fillMaxWidth(0f) valid; batang kosong otomatis tidak terlihat
                        Box(
                            Modifier
                                .fillMaxWidth(bar.value / max.toFloat())
                                .fillMaxHeight()
                                .background(bar.color)
                        )
                    }
                    Text(
                        "${bar.value}",
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .width(32.dp)
                            .padding(start = 8.dp)
                    )
                }
            }
        }
    }
}
