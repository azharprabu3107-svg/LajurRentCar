package com.lajur.rental

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class BookingConfirmationActivity : AppCompatActivity() {
    private var booking: Booking? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmation)

        val id = intent.getLongExtra(MainActivity.EXTRA_BOOKING_ID, -1L)
        booking = BookingDatabase(this).use { it.find(id) }
        val item = booking ?: run { finish(); return }

        findViewById<TextView>(R.id.confirmationCode).text = item.code
        findViewById<TextView>(R.id.confirmationStatus).text = item.status
        findViewById<TextView>(R.id.confirmationVehicle).text = item.vehicleName
        findViewById<TextView>(R.id.confirmationDates).text = "${displayDate(item.pickupDate)} — ${displayDate(item.returnDate)} (${item.days} hari)"
        findViewById<TextView>(R.id.confirmationName).text = item.renterName
        findViewById<TextView>(R.id.confirmationPhone).text = item.phone
        findViewById<TextView>(R.id.confirmationLocation).text = item.pickupLocation
        findViewById<TextView>(R.id.confirmationPrice).text = "${rupiah(item.dailyPrice)} × ${item.days} hari"
        findViewById<TextView>(R.id.confirmationTotal).text = rupiah(item.totalPrice)

        findViewById<MaterialButton>(R.id.shareBooking).setOnClickListener {
            val shareText = "Pemesanan Lajur\nKode: ${item.code}\nKendaraan: ${item.vehicleName}\nTanggal: ${displayDate(item.pickupDate)} - ${displayDate(item.returnDate)}\nTotal: ${rupiah(item.totalPrice)}\nStatus: ${item.status}"
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, shareText), "Bagikan detail pesanan"))
        }
        findViewById<MaterialButton>(R.id.viewHistory).setOnClickListener {
            startActivity(Intent(this, BookingHistoryActivity::class.java))
            finish()
        }
        findViewById<MaterialButton>(R.id.backHome).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            finish()
        }
    }
}
