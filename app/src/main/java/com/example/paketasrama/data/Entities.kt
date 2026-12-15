package com.example.paketasrama.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** Tabel referensi ekspedisi (JNE, J&T, dst). */
@Entity(
    tableName = "couriers",
    indices = [Index(value = ["name"], unique = true)]
)
data class CourierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

/** Tabel utama pencatatan paket. Satu ekspedisi (couriers) memiliki banyak paket (1-N). */
@Entity(
    tableName = "packages",
    foreignKeys = [
        ForeignKey(
            entity = CourierEntity::class,
            parentColumns = ["id"],
            childColumns = ["courier_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("courier_id"),
        Index(value = ["tracking_number"], unique = true) // NULL boleh berulang, nilai terisi harus unik
    ]
)
data class PackageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "courier_id") val courierId: Long,
    @ColumnInfo(name = "recipient_name") val recipientName: String,
    @ColumnInfo(name = "room_number") val roomNumber: String,
    @ColumnInfo(name = "tracking_number") val trackingNumber: String?,
    val size: String,
    val notes: String?,
    @ColumnInfo(name = "received_date") val receivedDate: Long,
    @ColumnInfo(name = "is_picked_up") val isPickedUp: Boolean = false,
    @ColumnInfo(name = "picked_up_date") val pickedUpDate: Long? = null,
    @ColumnInfo(name = "picked_up_by") val pickedUpBy: String? = null
)

/** Paket beserta data ekspedisinya (hasil relasi). */
data class PackageWithCourier(
    @Embedded val pkg: PackageEntity,
    @Relation(parentColumn = "courier_id", entityColumn = "id")
    val courier: CourierEntity
)
