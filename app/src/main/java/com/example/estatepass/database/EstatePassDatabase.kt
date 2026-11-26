package com.example.estatepass.database


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Resident::class, VisitorLog::class, Guard::class], version = 2, exportSchema = false)
abstract class EstatePassDatabase: RoomDatabase() {
    abstract fun visitorDao(): VisitorDao

    companion object {
        @Volatile
        private var INSTANCE: EstatePassDatabase? = null

        fun getDatabase(context: Context): EstatePassDatabase {
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EstatePassDatabase::class.java,
                    "estate_pass_database"
                )
                    // Version changed (1 -> 2) because the guards table was added.
                    // For this coursework app, rebuilding the database is acceptable.
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}