package com.example.paketasrama.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val DAY_MS = 24L * 60 * 60 * 1000

private val ID = Locale.forLanguageTag("id-ID")

fun formatDate(millis: Long): String = SimpleDateFormat("dd MMM yyyy", ID).format(Date(millis))

fun formatDateTime(millis: Long): String = SimpleDateFormat("dd MMM yyyy, HH:mm", ID).format(Date(millis))

fun formatDayLabel(millis: Long): String = SimpleDateFormat("EEE, dd MMM", ID).format(Date(millis))

/** Awal hari (00:00) pada zona waktu perangkat. */
fun startOfDay(millis: Long): Long {
    val c = Calendar.getInstance().apply { timeInMillis = millis }
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

/** DatePicker Material3 bekerja dalam UTC; fungsi ini mengubahnya ke waktu lokal (jam diambil dari saat ini). */
fun pickerUtcToLocalMillis(utcMillis: Long): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
    val local = Calendar.getInstance()
    local.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
    return local.timeInMillis
}

/** Kebalikan dari fungsi di atas: tanggal lokal -> tengah malam UTC untuk DatePicker. */
fun localToPickerUtc(localMillis: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = localMillis }
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    return utc.timeInMillis
}
