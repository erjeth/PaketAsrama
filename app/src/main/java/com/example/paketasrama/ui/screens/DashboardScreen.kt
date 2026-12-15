@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paketasrama.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.paketasrama.domain.PackageStatus
import com.example.paketasrama.domain.status
import com.example.paketasrama.ui.components.EmptyState
import com.example.paketasrama.ui.components.PackageCard
import com.example.paketasrama.ui.components.SummaryCard
import com.example.paketasrama.ui.components.statusColor
import com.example.paketasrama.viewmodel.PackageViewModel

@Composable
fun DashboardScreen(
    vm: PackageViewModel,
    onOpenDetail: (Long) -> Unit,
    onAdd: () -> Unit,
    onSeeAll: () -> Unit
) {
    val all by vm.packages.collectAsState()
    val now = System.currentTimeMillis()
    val belum = all.count { it.pkg.status(now) == PackageStatus.BELUM_DIAMBIL }
    val sudah = all.count { it.pkg.status(now) == PackageStatus.SUDAH_DIAMBIL }
    val menumpuk = all.count { it.pkg.status(now) == PackageStatus.MENUMPUK }

    Scaffold(
        topBar = { TopAppBar(title = { Text("PaketAsrama", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Catat Paket") }
            )
        },
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Ringkasan Paket",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryCard("Belum Diambil", belum, statusColor(PackageStatus.BELUM_DIAMBIL), Modifier.weight(1f))
                    SummaryCard("Sudah Diambil", sudah, statusColor(PackageStatus.SUDAH_DIAMBIL), Modifier.weight(1f))
                    SummaryCard("Menumpuk (> 3 hari)", menumpuk, statusColor(PackageStatus.MENUMPUK), Modifier.weight(1f))
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Paket Terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = onSeeAll) { Text("Lihat semua") }
                }
            }
            if (all.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Default.Inventory2,
                        title = "Belum ada paket",
                        subtitle = "Tekan tombol “Catat Paket” untuk mencatat paket pertama."
                    )
                }
            } else {
                items(all.take(5), key = { it.pkg.id }) { item ->
                    PackageCard(item, onClick = { onOpenDetail(item.pkg.id) })
                }
            }
        }
    }
}
