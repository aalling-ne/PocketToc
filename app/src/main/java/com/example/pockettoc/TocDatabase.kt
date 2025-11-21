package com.example.pockettoc

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SecurityEventEntity::class, ScheduledEvent::class, AppSettings::class, HistoricalEventEntity::class], version = 6, exportSchema = false)
abstract class TocDatabase: RoomDatabase() {

    abstract fun tocDao(): TocDao

    companion object {

        private var INSTANCE: TocDatabase? = null

        fun getInstance(context: Context): TocDatabase {
            synchronized(this) {
                var instance = INSTANCE

                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        TocDatabase::class.java,
                        "toc_database"
                    ).fallbackToDestructiveMigration()
                        .build()

                    INSTANCE = instance
                }
                return instance
            }
        }
    }
}