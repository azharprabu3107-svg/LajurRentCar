package com.lajur.rental

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class BookingDatabaseTest {
    @Test fun transaksiDapatDisimpanDibacaDanDibatalkan() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = BookingDatabase(context)
        val code = "LJR-TEST-${System.currentTimeMillis()}"
        val booking = Booking(
            id = 0,
            code = code,
            renterName = "Penguji",
            phone = "081234567890",
            vehicleId = 9999,
            vehicleName = "Toyota Avanza",
            pickupDate = LocalDate.now().plusDays(1).toString(),
            returnDate = LocalDate.now().plusDays(2).toString(),
            days = 1,
            dailyPrice = 350_000,
            totalPrice = 350_000,
            pickupLocation = "Stasiun Serang",
            status = BookingDatabase.STATUS_PENDING,
            createdAt = System.currentTimeMillis()
        )
        try {
            val insertedId = requireNotNull(database.insertIfAvailable(booking))
            assertTrue(insertedId > 0)
            assertNotNull(database.find(insertedId))

            val overlapping = booking.copy(code = "$code-OVERLAP")
            assertNull(database.insertIfAvailable(overlapping))

            assertTrue(database.cancel(insertedId))
            assertEquals(BookingDatabase.STATUS_CANCELLED, database.find(insertedId)?.status)
            assertNotNull(database.insertIfAvailable(booking.copy(code = "$code-RETRY")))
        } finally {
            database.writableDatabase.delete("bookings", "code LIKE ?", arrayOf("$code%"))
            database.close()
        }
    }
}
