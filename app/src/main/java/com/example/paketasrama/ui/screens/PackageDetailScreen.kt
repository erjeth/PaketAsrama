@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paketasrama.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.paketasrama.domain.ageInDays
import com.example.paketasrama.domain.status
import com.example.paketasrama.ui.components.StatusBadge
import com.example.paketasrama.util.formatDate
import com.example.paketasrama.util.formatDateTime
import com.example.paketasrama.viewmodel.PackageViewModel

@Composable
fun PackageDetailScreen(
    vm: PackageViewModel,
    packageId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val item by remember(packageId) { vm.observePackage(packageId) }.collectAsState(initial = null)
    var showPickupDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Paket", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        val data = item
        if (data == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        val p = data.pkg
        val status = p.status()

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    p.recipientName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status)
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailRow("Nomor kamar", p.roomNumber)
                    DetailRow("Ekspedisi", data.courier.name)
                    DetailRow("Nomor resi", p.trackingNumber ?: "-")
                    DetailRow("Ukuran", p.size)
                    DetailRow("Catatan", p.notes ?: "-")
                    DetailRow("Tanggal masuk", formatDate(p.receivedDate))
                    if (p.isPickedUp) {
                        DetailRow("Diambil pada", p.pickedUpDate?.let { formatDateTime(it) } ?: "-")
                        DetailRow("Diambil oleh", p.pickedUpBy ?: "-")
                    } else {
                        DetailRow("Lama di asrama", "${p.ageInDays()} hari")
                    }
                }
            }

            if (!p.isPickedUp) {
                Button(
                    onClick = { showPickupDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Text("  Tandai Sudah Diambil")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { onEdit(p.id) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Text("  Edit")
                }
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text("  Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (showPickupDialog) {
            var pickedBy by remember { mutableStateOf(p.recipientName) }
            AlertDialog(
                onDismissRequest = { showPickupDialog = false },
                title = { Text("Tandai Sudah Diambil") },
                text = {
                    OutlinedTextField(
                        value = pickedBy,
                        onValueChange = { pickedBy = it },
                        label = { Text("Nama pengambil") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = pickedBy.isNotBlank(),
                        onClick = {
                            vm.markPickedUp(p.id, pickedBy)
                            showPickupDialog = false
                        }
                    ) { Text("Simpan") }
                },
                dismissButton = {
                    TextButton(onClick = { showPickupDialog = false }) { Text("Batal") }
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Hapus Paket") },
                text = { Text("Apakah Anda yakin ingin menghapus catatan paket ini?") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        onBack()
                        vm.deletePackage(p.id)
                    }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
                }
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}
