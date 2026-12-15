package com.example.paketasrama.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PackageDao {

    // READ: semua paket (terbaru di atas), otomatis ter-update lewat Flow
    @Transaction
    @Query("SELECT * FROM packages ORDER BY received_date DESC")
    fun observeAll(): Flow<List<PackageWithCourier>>

    @Transaction
    @Query("SELECT * FROM packages WHERE id = :id")
    fun observeById(id: Long): Flow<PackageWithCourier?>

    @Query("SELECT * FROM packages WHERE id = :id")
    suspend fun getById(id: Long): PackageEntity?

    // Cek duplikasi nomor resi (excludeId dipakai saat edit agar tidak bentrok dengan dirinya sendiri)
    @Query("SELECT COUNT(*) FROM packages WHERE tracking_number = :tracking AND id != :excludeId")
    suspend fun countByTracking(tracking: String, excludeId: Long): Int

    // CREATE
    @Insert
    suspend fun insert(item: PackageEntity): Long

    // UPDATE
    @Update
    suspend fun update(item: PackageEntity)

    // DELETE
    @Query("DELETE FROM packages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM packages")
    suspend fun deleteAll()
}

@Dao
interface CourierDao {
    @Query("SELECT * FROM couriers ORDER BY id")
    fun observeAll(): Flow<List<CourierEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<CourierEntity>)
}
