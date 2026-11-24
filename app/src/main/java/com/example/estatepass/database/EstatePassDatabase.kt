package com.example.estatepass.database


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Resident::class, VisitorLog::class], version = 1, exportSchema = false)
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
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}