package com.example.estatepass.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
// implementing a table that records the visitors' entries
@Entity(tableName = "visitor_logs",
        foreignKeys = [
            ForeignKey(
                entity = Resident::class,
                parentColumns = ["houseNumber"],
                childColumns = ["hostHouseNumber"],
                onDelete = ForeignKey.CASCADE
            )
        ]
    )

data class VisitorLog (
    @PrimaryKey(autoGenerate = true)
    val logId: Int = 0,
    val hostHouseNumber: String,
    val visitorName: String,
    val idOrPlate: String,
    val visitorType: String,
    val timeIn: String,
    val timeOut: String? = null //can be set to null when the visitor hasn't left yet
)