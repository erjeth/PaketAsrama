package com.example.paketasrama.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CourierEntity::class, PackageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun packageDao(): PackageDao
    abstract fun courierDao(): CourierDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val DEFAULT_COURIERS =
            listOf("JNE", "J&T", "SiCepat", "Shopee Express (SPX)", "Lainnya")

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "paketasrama.db"
                ).addCallback(object : RoomDatabase.Callback() {
                    // Data awal ekspedisi diisi sekali saat database pertama kali dibuat
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        DEFAULT_COURIERS.forEach { name ->
                            db.execSQL("INSERT INTO couriers(name) VALUES (?)", arrayOf<Any>(name))
                        }
                    }
                }).build().also { INSTANCE = it }
            }
    }
}
