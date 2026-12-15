package com.example.paketasrama.domain

import com.example.paketasrama.data.PackageEntity
import com.example.paketasrama.util.DAY_MS

/** Batas umur paket (hari) sebelum dianggap "Menumpuk". */
const val OVERDUE_DAYS = 3

val PACKAGE_SIZES = listOf("Kecil", "Sedang", "Besar")

enum class PackageStatus(val label: String) {
    BELUM_DIAMBIL("Belum Diambil"),
    SUDAH_DIAMBIL("Sudah Diambil"),
    MENUMPUK("Menumpuk")
}

enum class StatusFilter(val label: String) {
    SEMUA("Semua"),
    BELUM("Belum Diambil"),
    SUDAH("Sudah Diambil"),
    MENUMPUK("Menumpuk")
}

/**
 * Status turunan (tidak disimpan di database):
 *  - is_picked_up = true                      -> Sudah Diambil
 *  - belum diambil dan umur <= 3 hari         -> Belum Diambil
 *  - belum diambil dan umur  > 3 hari         -> Menumpuk
 */
fun PackageEntity.status(now: Long = System.currentTimeMillis()): PackageStatus = when {
    isPickedUp -> PackageStatus.SUDAH_DIAMBIL
    now - receivedDate > OVERDUE_DAYS * DAY_MS -> PackageStatus.MENUMPUK
    else -> PackageStatus.BELUM_DIAMBIL
}

fun PackageEntity.ageInDays(now: Long = System.currentTimeMillis()): Int =
    ((now - receivedDate) / DAY_MS).toInt().coerceAtLeast(0)
