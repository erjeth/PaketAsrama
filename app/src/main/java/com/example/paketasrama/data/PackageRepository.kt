package com.example.paketasrama.data

import kotlinx.coroutines.flow.Flow

/** Lapisan perantara antara ViewModel dan DAO. */
class PackageRepository(
    private val packageDao: PackageDao,
    private val courierDao: CourierDao
) {
    fun observePackages(): Flow<List<PackageWithCourier>> = packageDao.observeAll()
    fun observePackage(id: Long): Flow<PackageWithCourier?> = packageDao.observeById(id)
    fun observeCouriers(): Flow<List<CourierEntity>> = courierDao.observeAll()

    suspend fun getById(id: Long): PackageEntity? = packageDao.getById(id)
    suspend fun countByTracking(tracking: String, excludeId: Long): Int =
        packageDao.countByTracking(tracking, excludeId)

    suspend fun insert(item: PackageEntity): Long = packageDao.insert(item)
    suspend fun update(item: PackageEntity) = packageDao.update(item)
    suspend fun deleteById(id: Long) = packageDao.deleteById(id)
    suspend fun deleteAll() = packageDao.deleteAll()
}
