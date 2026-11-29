package com.example.estatepass.database

import androidx.room.Entity
import androidx.room.PrimaryKey
// added a table for residents
@Entity(tableName = "residents")
data class Resident(
    @PrimaryKey val houseNumber: String,
    val residentName: String,
    val phoneNumber: String
)