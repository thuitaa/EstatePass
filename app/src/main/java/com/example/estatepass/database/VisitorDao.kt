package com.example.estatepass.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface VisitorDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertResident(resident: Resident)

    @Query("SELECT * FROM residents WHERE houseNumber = :houseNo LIMIT 1")
    suspend fun getResidentByHouse(houseNo: String): Resident?

    // Guard (login) operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuard(guard: Guard)

    @Query("SELECT * FROM guards WHERE username = :username LIMIT 1")
    suspend fun getGuardByUsername(username: String): Guard?

    // These are the visitor log operations
    @Insert
    suspend fun insertVisitor(visitor: VisitorLog)

    @Update
    suspend fun updateVisitor(visitor: VisitorLog)

    @Delete
    suspend fun deleteVisitor(visitor: VisitorLog)

    // Selecting a single record (JUnit test)
    @Query("SELECT * FROM visitor_logs WHERE logId = :id LIMIT 1")
    suspend fun getVisitorById(id: Int): VisitorLog?

    // Selecting all records (Direct list for the JUnit test)
    @Query("SELECT * FROM visitor_logs ORDER BY logId DESC")
    suspend fun getAllVisitorsList(): List<VisitorLog>

    // Select all records wrapped in LiveData for automatic UI updates
    @Query("SELECT * FROM visitor_logs ORDER BY logId DESC")
    fun getAllVisitorsLive(): LiveData<List<VisitorLog>>
}