package com.lajur.rental

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class BookingHistoryActivity : AppCompatActivity() {
    private lateinit var adapter: BookingAdapter
    private lateinit var database: BookingDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)
        database = BookingDatabase(this)
        adapter = BookingAdapter(
            onOpen = { booking -> startActivity(Intent(this, BookingConfirmationActivity::class.java)
                .putExtra(MainActivity.EXTRA_BOOKING_ID, booking.id)) },
            onCancel = { booking -> confirmCancellation(booking) }
        )
        findViewById<RecyclerView>(R.id.bookingList).apply {
            layoutManager = LinearLayoutManager(this@BookingHistoryActivity)
            adapter = this@BookingHistoryActivity.adapter
        }
        findViewById<BottomNavigationView>(R.id.bottomNavigation).apply {
            selectedItemId = R.id.nav_orders
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> { startActivity(Intent(this@BookingHistoryActivity, MainActivity::class.java)); true }
                    R.id.nav_orders -> true
                    R.id.nav_profile -> { startActivity(Intent(this@BookingHistoryActivity, ProfileActivity::class.java)); true }
                    else -> false
                }
            }
        }
        refreshBookings()
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) refreshBookings()
    }

    private fun refreshBookings() {
        val bookings = database.all()
        adapter.submitList(bookings)
        findViewById<View>(R.id.historyEmpty).visibility = if (bookings.isEmpty()) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.historyCount).text = if (bookings.isEmpty()) "Belum ada transaksi" else "${bookings.size} transaksi tersimpan di perangkat ini"
    }

    private fun confirmCancellation(booking: Booking) {
        AlertDialog.Builder(this)
            .setTitle("Batalkan pesanan?")
            .setMessage("Pesanan ${booking.code} akan ditandai sebagai dibatalkan.")
            .setNegativeButton("Kembali", null)
            .setPositiveButton("Batalkan pesanan") { _, _ ->
                database.cancel(booking.id)
                refreshBookings()
            }
            .show()
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }
}
