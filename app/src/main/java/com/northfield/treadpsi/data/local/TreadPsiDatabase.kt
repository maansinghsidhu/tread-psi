package com.northfield.treadpsi.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context

@Database(
    entities = [
        BikeProfileEntity::class,
        DrivetrainGearEntity::class,
        ChainWearLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class TreadPsiDatabase : RoomDatabase() {
    abstract fun treadPsiDao(): TreadPsiDao

    companion object {
        fun build(context: Context): TreadPsiDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                TreadPsiDatabase::class.java,
                "treadpsi.db",
            ).build()
        }
    }
}
