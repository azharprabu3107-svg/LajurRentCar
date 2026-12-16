package com.lajur.rental

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Penyimpanan lokal transaksi. Tidak memerlukan akun/server untuk demonstrasi akademik. */
class BookingDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_BOOKINGS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                code TEXT NOT NULL UNIQUE,
                renter_name TEXT NOT NULL,
                phone TEXT NOT NULL,
                vehicle_id INTEGER NOT NULL,
                vehicle_name TEXT NOT NULL,
                pickup_date TEXT NOT NULL,
                return_date TEXT NOT NULL,
                days INTEGER NOT NULL,
                daily_price INTEGER NOT NULL,
                total_price INTEGER NOT NULL,
                pickup_location TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Tambahkan migrasi eksplisit di sini ketika skema database berubah.
    }

    /** Simpan pesanan hanya jika tidak bertabrakan dengan pesanan aktif kendaraan yang sama. */
    fun insertIfAvailable(booking: Booking): Long? {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val overlaps = db.rawQuery(
                "SELECT COUNT(*) FROM $TABLE_BOOKINGS WHERE vehicle_id = ? AND status != ? AND pickup_date < ? AND return_date > ?",
                arrayOf(booking.vehicleId.toString(), STATUS_CANCELLED, booking.returnDate, booking.pickupDate)
            ).use { cursor -> cursor.moveToFirst() && cursor.getInt(0) > 0 }

            if (overlaps) return null

            val values = ContentValues().apply {
                put("code", booking.code)
                put("renter_name", booking.renterName)
                put("phone", booking.phone)
                put("vehicle_id", booking.vehicleId)
                put("vehicle_name", booking.vehicleName)
                put("pickup_date", booking.pickupDate)
                put("return_date", booking.returnDate)
                put("days", booking.days)
                put("daily_price", booking.dailyPrice)
                put("total_price", booking.totalPrice)
                put("pickup_location", booking.pickupLocation)
                put("status", booking.status)
                put("created_at", booking.createdAt)
            }

            val insertedId = db.insertOrThrow(TABLE_BOOKINGS, null, values)
            db.setTransactionSuccessful()
            return insertedId
        } finally {
            db.endTransaction()
        }
    }

    fun find(id: Long): Booking? = readableDatabase.query(
        TABLE_BOOKINGS, null, "id = ?", arrayOf(id.toString()), null, null, null
    ).use { cursor -> if (cursor.moveToFirst()) cursor.toBooking() else null }

    fun all(): List<Booking> = readableDatabase.query(
        TABLE_BOOKINGS, null, null, null, null, null, "created_at DESC"
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(cursor.toBooking())
        }
    }

    fun cancel(id: Long): Boolean {
        val values = ContentValues().apply { put("status", STATUS_CANCELLED) }
        return writableDatabase.update(
            TABLE_BOOKINGS,
            values,
            "id = ? AND status = ?",
            arrayOf(id.toString(), STATUS_PENDING)
        ) > 0
    }

    private fun Cursor.toBooking() = Booking(
        id = getLong(getColumnIndexOrThrow("id")),
        code = getString(getColumnIndexOrThrow("code")),
        renterName = getString(getColumnIndexOrThrow("renter_name")),
        phone = getString(getColumnIndexOrThrow("phone")),
        vehicleId = getInt(getColumnIndexOrThrow("vehicle_id")),
        vehicleName = getString(getColumnIndexOrThrow("vehicle_name")),
        pickupDate = getString(getColumnIndexOrThrow("pickup_date")),
        returnDate = getString(getColumnIndexOrThrow("return_date")),
        days = getInt(getColumnIndexOrThrow("days")),
        dailyPrice = getLong(getColumnIndexOrThrow("daily_price")),
        totalPrice = getLong(getColumnIndexOrThrow("total_price")),
        pickupLocation = getString(getColumnIndexOrThrow("pickup_location")),
        status = getString(getColumnIndexOrThrow("status")),
        createdAt = getLong(getColumnIndexOrThrow("created_at"))
    )

    companion object {
        const val STATUS_PENDING = "Menunggu konfirmasi"
        const val STATUS_CANCELLED = "Dibatalkan"
        private const val DATABASE_NAME = "lajur_local.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_BOOKINGS = "bookings"
    }
}
