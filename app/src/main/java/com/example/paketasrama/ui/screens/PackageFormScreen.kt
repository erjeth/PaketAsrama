@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paketasrama.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.paketasrama.domain.PACKAGE_SIZES
import com.example.paketasrama.util.formatDate
import com.example.paketasrama.util.localToPickerUtc
import com.example.paketasrama.util.pickerUtcToLocalMillis
import com.example.paketasrama.viewmodel.FormErrors
import com.example.paketasrama.viewmodel.PackageInput
import com.example.paketasrama.viewmodel.PackageViewModel
import kotlinx.coroutines.launch

/** Form tambah/edit paket. packageId <= 0 berarti tambah baru. */
@Composable
fun PackageFormScreen(vm: PackageViewModel, packageId: Long, onBack: () -> Unit) {
    val isEdit = packageId > 0
    val couriers by vm.couriers.collectAsState()
    val scope = rememberCoroutineScope()

    var name by rememberSaveable { mutableStateOf("") }
    var room by rememberSaveable { mutableStateOf("") }
    var courierId by rememberSaveable { mutableStateOf<Long?>(null) }
    var tracking by rememberSaveable { mutableStateOf("") }
    var size by rememberSaveable { mutableStateOf("Sedang") }
    var notes by rememberSaveable { mutableStateOf("") }
    var receivedDate by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }

    var errors by remember { mutableStateOf(FormErrors()) }
    var courierMenu by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    // Prefill saat mode edit
    LaunchedEffect(packageId) {
        if (isEdit) {
            vm.getPackage(packageId)?.let {
                name = it.recipientName
                room = it.roomNumber
                courierId = it.courierId
                tracking = it.trackingNumber.orEmpty()
                size = it.size
                notes = it.notes.orEmpty()
                receivedDate = it.receivedDate
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEdit) "Edit Paket" else "Tambah Paket", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama penerima *") },
                isError = errors.name != null,
                supportingText = { errors.name?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = room,
                onValueChange = { room = it },
                label = { Text("Nomor kamar * (contoh: A-12)") },
                isError = errors.room != null,
                supportingText = { errors.room?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth()
            )

            // Dropdown ekspedisi (data dari tabel couriers)
            ExposedDropdownMenuBox(
                expanded = courierMenu,
                onExpandedChange = { courierMenu = it }
            ) {
                OutlinedTextField(
                    value = couriers.firstOrNull { it.id == courierId }?.name.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Ekspedisi *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courierMenu) },
                    isError = errors.courier != null,
                    supportingText = { errors.courier?.let { Text(it) } },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = courierMenu,
                    onDismissRequest = { courierMenu = false }
                ) {
                    couriers.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.name) },
                            onClick = {
                                courierId = c.id
                                courierMenu = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = tracking,
                onValueChange = { tracking = it },
                label = { Text("Nomor resi (opsional)") },
                isError = errors.tracking != null,
                supportingText = { errors.tracking?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Ukuran paket", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PACKAGE_SIZES.forEach { s ->
                    FilterChip(selected = size == s, onClick = { size = s }, label = { Text(s) })
                }
            }

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tanggal masuk: ${formatDate(receivedDate)}")
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (opsional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))
            Button(
                enabled = !saving,
                onClick = {
                    saving = true
                    scope.launch {
                        val result = vm.savePackage(
                            id = if (isEdit) packageId else 0L,
                            input = PackageInput(
                                recipientName = name,
                                roomNumber = room,
                                courierId = courierId,
                                trackingNumber = tracking,
                                size = size,
                                notes = notes,
                                receivedDate = receivedDate
                            )
                        )
                        errors = result
                        saving = false
                        if (!result.hasError) onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan")
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = localToPickerUtc(receivedDate),
            selectableDates = object : SelectableDates {
                // Tanggal masuk tidak boleh di masa depan
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= localToPickerUtc(System.currentTimeMillis())
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { receivedDate = pickerUtcToLocalMillis(it) }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
