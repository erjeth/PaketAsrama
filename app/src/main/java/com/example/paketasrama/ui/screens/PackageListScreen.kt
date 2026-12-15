@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paketasrama.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.paketasrama.domain.StatusFilter
import com.example.paketasrama.ui.components.EmptyState
import com.example.paketasrama.ui.components.PackageCard
import com.example.paketasrama.viewmodel.PackageViewModel

@Composable
fun PackageListScreen(
    vm: PackageViewModel,
    onOpenDetail: (Long) -> Unit,
    onAdd: () -> Unit
) {
    val items by vm.filtered.collectAsState()
    val search by vm.search.collectAsState()
    val statusFilter by vm.statusFilter.collectAsState()
    val courierFilter by vm.courierFilter.collectAsState()
    val couriers by vm.couriers.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Daftar Paket", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Tambah paket")
            }
        },
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        Column(Modifier.padding(padding)) {
            OutlinedTextField(
                value = search,
                onValueChange = vm::setSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Cari nama, kamar, atau nomor resi") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { vm.setSearch("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true
            )
            // Filter status
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StatusFilter.entries.toList()) { f ->
                    FilterChip(
                        selected = statusFilter == f,
                        onClick = { vm.setStatusFilter(f) },
                        label = { Text(f.label) }
                    )
                }
            }
            // Filter ekspedisi
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = courierFilter == null,
                        onClick = { vm.setCourierFilter(null) },
                        label = { Text("Semua ekspedisi") }
                    )
                }
                items(couriers, key = { it.id }) { c ->
                    FilterChip(
                        selected = courierFilter == c.id,
                        onClick = { vm.setCourierFilter(c.id) },
                        label = { Text(c.name) }
                    )
                }
            }

            if (items.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Search,
                    title = "Tidak ada paket ditemukan",
                    subtitle = "Coba ubah kata kunci atau filter yang dipilih."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items, key = { it.pkg.id }) { item ->
                        PackageCard(item, onClick = { onOpenDetail(item.pkg.id) })
                    }
                }
            }
        }
    }
}
