package com.example.estatepass

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.estatepass.database.EstatePassDatabase
import com.example.estatepass.database.Resident
import com.example.estatepass.database.VisitorDao
import com.example.estatepass.database.VisitorLog
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EstatePassDatabaseTest {

    private lateinit var db: EstatePassDatabase
    private lateinit var dao: VisitorDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Part 2 Guide: In-memory database discards data after test finishes
        db = Room.inMemoryDatabaseBuilder(context, EstatePassDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.visitorDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertUpdateDeleteAndSelectRecords() = runBlocking {
        // 1. Insert parent Resident first (satisfies Foreign Key)
        val resident = Resident("B12", "Mwangi Kamau", "0712345678")
        dao.insertResident(resident)

        // 2. Insert VisitorLog
        val visitor = VisitorLog(
            logId = 1,
            hostHouseNumber = "B12",
            visitorName = "Kevin Omondi",
            idOrPlate = "KDA 456B",
            visitorType = "Delivery",
            timeIn = "10:15 AM"
        )
        dao.insertVisitor(visitor)

        // 3. Select ONE record
        val fetchedOne = dao.getVisitorById(1)
        assertNotNull(fetchedOne)
        assertEquals("Kevin Omondi", fetchedOne?.visitorName)

        // 4. Update record (log Time Out)
        val updatedVisitor = fetchedOne!!.copy(timeOut = "10:45 AM")
        dao.updateVisitor(updatedVisitor)
        assertEquals("10:45 AM", dao.getVisitorById(1)?.timeOut)

        // 5. Select ALL records
        val allVisitors = dao.getAllVisitorsList()
        assertEquals(1, allVisitors.size)

        // 6. Delete record
        dao.deleteVisitor(updatedVisitor)
        assertNull(dao.getVisitorById(1))
    }
}