package com.example.paketasrama.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paketasrama.data.AppDatabase
import com.example.paketasrama.data.CourierEntity
import com.example.paketasrama.data.PackageEntity
import com.example.paketasrama.data.PackageRepository
import com.example.paketasrama.data.PackageWithCourier
import com.example.paketasrama.domain.PackageStatus
import com.example.paketasrama.domain.StatusFilter
import com.example.paketasrama.domain.status
import com.example.paketasrama.util.DAY_MS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Data isian form (mentah dari UI). */
data class PackageInput(
    val recipientName: String,
    val roomNumber: String,
    val courierId: Long?,
    val trackingNumber: String,
    val size: String,
    val notes: String,
    val receivedDate: Long
)

/** Pesan error per field; null berarti valid. */
data class FormErrors(
    val name: String? = null,
    val room: String? = null,
    val courier: String? = null,
    val tracking: String? = null
) {
    val hasError: Boolean get() = listOfNotNull(name, room, courier, tracking).isNotEmpty()
}

/** Data contoh untuk demo. */
private data class Sample(
    val name: String, val room: String, val courier: String,
    val tracking: String?, val size: String, val notes: String?, val ageDays: Int,
    val pickedUp: Boolean = false
)

class PackageViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)
    private val repo = PackageRepository(db.packageDao(), db.courierDao())
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // ---------- data ----------
    val packages: StateFlow<List<PackageWithCourier>> =
        repo.observePackages().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val couriers: StateFlow<List<CourierEntity>> =
        repo.observeCouriers().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ---------- pencarian & filter ----------
    private val _search = MutableStateFlow("")
    val search: StateFlow<String> = _search.asStateFlow()

    private val _statusFilter = MutableStateFlow(StatusFilter.SEMUA)
    val statusFilter: StateFlow<StatusFilter> = _statusFilter.asStateFlow()

    private val _courierFilter = MutableStateFlow<Long?>(null)
    val courierFilter: StateFlow<Long?> = _courierFilter.asStateFlow()

    fun setSearch(q: String) { _search.value = q }
    fun setStatusFilter(f: StatusFilter) { _statusFilter.value = f }
    fun setCourierFilter(id: Long?) { _courierFilter.value = id }

    /** Pencarian + filter status + filter ekspedisi digabung dalam satu state. */
    val filtered: StateFlow<List<PackageWithCourier>> = combine(
        packages, _search, _statusFilter, _courierFilter
    ) { list, query, statusF, courierF ->
        val now = System.currentTimeMillis()
        val key = query.trim().lowercase()
        list.filter { item ->
            val p = item.pkg
            val matchQuery = key.isEmpty() ||
                p.recipientName.lowercase().contains(key) ||
                p.roomNumber.lowercase().contains(key) ||
                (p.trackingNumber?.lowercase()?.contains(key) == true)
            val st = p.status(now)
            val matchStatus = when (statusF) {
                StatusFilter.SEMUA -> true
                StatusFilter.BELUM -> st == PackageStatus.BELUM_DIAMBIL
                StatusFilter.SUDAH -> st == PackageStatus.SUDAH_DIAMBIL
                StatusFilter.MENUMPUK -> st == PackageStatus.MENUMPUK
            }
            val matchCourier = courierF == null || p.courierId == courierF
            matchQuery && matchStatus && matchCourier
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ---------- mode gelap ----------
    private val _darkMode = MutableStateFlow(prefs.getBoolean(KEY_DARK, false))
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    fun setDarkMode(enabled: Boolean) {
        _darkMode.value = enabled
        prefs.edit().putBoolean(KEY_DARK, enabled).apply()
    }

    // ---------- CRUD ----------
    fun observePackage(id: Long): Flow<PackageWithCourier?> = repo.observePackage(id)

    suspend fun getPackage(id: Long): PackageEntity? = repo.getById(id)

    /**
     * Validasi lalu simpan. id = 0 berarti paket baru, selain itu mengedit paket tersebut.
     * Mengembalikan FormErrors; jika tidak ada error berarti data sudah tersimpan.
     */
    suspend fun savePackage(id: Long, input: PackageInput): FormErrors {
        val name = input.recipientName.trim()
        val room = input.roomNumber.trim().uppercase()
        val tracking = input.trackingNumber.trim().ifEmpty { null }

        var errors = FormErrors(
            name = if (name.isEmpty()) "Nama penerima wajib diisi" else null,
            room = when {
                room.isEmpty() -> "Nomor kamar wajib diisi"
                !ROOM_REGEX.matches(room) -> "Format kamar tidak valid (contoh: A-12)"
                else -> null
            },
            courier = if (input.courierId == null) "Pilih ekspedisi terlebih dahulu" else null
        )
        if (tracking != null && repo.countByTracking(tracking, id) > 0) {
            errors = errors.copy(tracking = "Nomor resi sudah terdaftar")
        }
        if (errors.hasError) return errors

        val courierId = input.courierId!!
        val notes = input.notes.trim().ifEmpty { null }
        if (id == 0L) {
            repo.insert(
                PackageEntity(
                    courierId = courierId,
                    recipientName = name,
                    roomNumber = room,
                    trackingNumber = tracking,
                    size = input.size,
                    notes = notes,
                    receivedDate = input.receivedDate
                )
            )
        } else {
            val old = repo.getById(id) ?: return errors
            repo.update(
                old.copy(
                    courierId = courierId,
                    recipientName = name,
                    roomNumber = room,
                    trackingNumber = tracking,
                    size = input.size,
                    notes = notes,
                    receivedDate = input.receivedDate
                )
            )
        }
        return errors
    }

    fun markPickedUp(id: Long, pickedUpBy: String) {
        viewModelScope.launch {
            val old = repo.getById(id) ?: return@launch
            repo.update(
                old.copy(
                    isPickedUp = true,
                    pickedUpDate = System.currentTimeMillis(),
                    pickedUpBy = pickedUpBy.trim().ifEmpty { old.recipientName }
                )
            )
        }
    }

    fun deletePackage(id: Long) {
        viewModelScope.launch { repo.deleteById(id) }
    }

    fun deleteAll() {
        viewModelScope.launch { repo.deleteAll() }
    }

    /** Data contoh untuk demo/tangkapan layar. Resi yang sudah ada dilewati otomatis. */
    fun seedSample() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val samples = listOf(
                Sample("Budi Santoso", "A-12", "JNE", "JNE0012345", "Sedang", "Fragile", 5),
                Sample("Siti Aminah", "B-204", "J&T", "JT0098765", "Kecil", null, 4),
                Sample("Rizky Pratama", "A-07", "SiCepat", "SCP556677", "Besar", "COD", 2),
                Sample("Dewi Lestari", "C-101", "Shopee", "SPX778899", "Kecil", null, 1),
                Sample("Andi Wijaya", "B-110", "Lainnya", null, "Sedang", "Titipan makanan", 0),
                Sample("Nina Kartika", "A-15", "JNE", "JNE0077811", "Kecil", null, 6, pickedUp = true)
            )
            samples.forEach { s ->
                val courier = couriers.value.firstOrNull { it.name.startsWith(s.courier) } ?: return@forEach
                runCatching {
                    repo.insert(
                        PackageEntity(
                            courierId = courier.id,
                            recipientName = s.name,
                            roomNumber = s.room,
                            trackingNumber = s.tracking,
                            size = s.size,
                            notes = s.notes,
                            receivedDate = now - s.ageDays * DAY_MS,
                            isPickedUp = s.pickedUp,
                            pickedUpDate = if (s.pickedUp) now - 5 * DAY_MS else null,
                            pickedUpBy = if (s.pickedUp) s.name else null
                        )
                    )
                }
            }
        }
    }

    companion object {
        private const val KEY_DARK = "dark_mode"
        private val ROOM_REGEX = Regex("^[A-Z]{1,2}-\\d{1,3}$")
    }
}
