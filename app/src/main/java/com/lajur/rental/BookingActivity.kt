package com.lajur.rental

import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class BookingActivity : AppCompatActivity() {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    private lateinit var vehicle: Vehicle
    private lateinit var pickupDate: LocalDate
    private lateinit var returnDate: LocalDate

    companion object { private const val MAX_RENTAL_DAYS = 30L }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        vehicle = Fleet.find(intent.getIntExtra(MainActivity.EXTRA_VEHICLE_ID, -1)) ?: run { finish(); return }
        pickupDate = LocalDate.now().plusDays(1)
        returnDate = pickupDate.plusDays(1)

        findViewById<TextView>(R.id.bookingVehicleName).text = vehicle.name
        findViewById<TextView>(R.id.bookingVehicleMeta).text = "${vehicle.plate} · ${vehicle.specs}"
        findViewById<TextView>(R.id.bookingDailyPrice).text = "${rupiah(vehicle.pricePerDay)} / hari"

        val pickupButton = findViewById<MaterialButton>(R.id.pickupDate)
        val returnButton = findViewById<MaterialButton>(R.id.returnDate)
        pickupButton.setOnClickListener { showDatePicker(pickupDate, LocalDate.now()) { selected ->
            pickupDate = selected
            if (!returnDate.isAfter(pickupDate) || returnDate.isAfter(pickupDate.plusDays(MAX_RENTAL_DAYS))) {
                returnDate = pickupDate.plusDays(1)
            }
            updateDatesAndPrice()
        } }
        returnButton.setOnClickListener { showDatePicker(
            returnDate, pickupDate.plusDays(1), pickupDate.plusDays(MAX_RENTAL_DAYS)
        ) { selected ->
            returnDate = selected
            updateDatesAndPrice()
        } }
        updateDatesAndPrice()

        findViewById<MaterialButton>(R.id.openMap).setOnClickListener {
            val location = findViewById<TextInputEditText>(R.id.inputLocation).text?.toString()?.trim().orEmpty()
            if (location.isBlank()) {
                Toast.makeText(this, "Isi lokasi pengambilan terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(location)}"))
            try {
                startActivity(mapIntent)
            } catch (error: ActivityNotFoundException) {
                Log.e("Lajur", "Tidak ada aplikasi peta yang menangani permintaan lokasi", error)
                Toast.makeText(this, "Aplikasi peta tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<MaterialButton>(R.id.confirm).setOnClickListener { createBooking() }
    }

    private fun showDatePicker(
        initial: LocalDate,
        minimum: LocalDate,
        maximum: LocalDate? = null,
        onSelected: (LocalDate) -> Unit
    ) {
        val dialog = DatePickerDialog(this, { _, year, month, day ->
            onSelected(LocalDate.of(year, month + 1, day))
        }, initial.year, initial.monthValue - 1, initial.dayOfMonth)
        dialog.datePicker.minDate = minimum.toEpochDay() * 24L * 60L * 60L * 1000L
        maximum?.let { dialog.datePicker.maxDate = it.toEpochDay() * 24L * 60L * 60L * 1000L }
        dialog.show()
    }

    private fun updateDatesAndPrice() {
        val days = rentalDays(pickupDate, returnDate).coerceAtLeast(1)
        val gross = vehicle.pricePerDay * days
        val total = rentalTotal(vehicle.pricePerDay, days)
        findViewById<MaterialButton>(R.id.pickupDate).text = pickupDate.format(dateFormatter)
        findViewById<MaterialButton>(R.id.returnDate).text = returnDate.format(dateFormatter)
        findViewById<TextView>(R.id.durationValue).text = "$days hari"
        findViewById<TextView>(R.id.subtotalValue).text = rupiah(gross)
        findViewById<TextView>(R.id.discountValue).text = "− ${rupiah(gross - total)}"
        findViewById<View>(R.id.discountRow).visibility = if (gross > total) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.totalValue).text = rupiah(total)
    }

    private fun createBooking() {
        val nameField = findViewById<TextInputEditText>(R.id.inputName)
        val phoneField = findViewById<TextInputEditText>(R.id.inputPhone)
        val locationField = findViewById<TextInputEditText>(R.id.inputLocation)
        val name = nameField.text?.toString().orEmpty().trim()
        val phone = phoneField.text?.toString().orEmpty().trim()
        val location = locationField.text?.toString().orEmpty().trim()
        nameField.error = null
        phoneField.error = null
        locationField.error = null
        val validation = validateBooking(name, phone, pickupDate, returnDate, location)
        if (validation != null) {
            when {
                name.isBlank() -> nameField.error = validation
                !phone.matches(Regex("08\\d{8,11}")) -> phoneField.error = validation
                location.isBlank() -> locationField.error = validation
                else -> Toast.makeText(this, validation, Toast.LENGTH_LONG).show()
            }
            return
        }

        val days = rentalDays(pickupDate, returnDate)
        val now = System.currentTimeMillis()
        val code = "LJR-${java.util.UUID.randomUUID().toString().take(8).uppercase(Locale.ROOT)}"
        val booking = Booking(
            id = 0,
            code = code,
            renterName = name,
            phone = phone,
            vehicleId = vehicle.id,
            vehicleName = vehicle.name,
            pickupDate = pickupDate.toString(),
            returnDate = returnDate.toString(),
            days = days,
            dailyPrice = vehicle.pricePerDay,
            totalPrice = rentalTotal(vehicle.pricePerDay, days),
            pickupLocation = location,
            status = BookingDatabase.STATUS_PENDING,
            createdAt = now
        )

        try {
            val bookingId = BookingDatabase(this).use { it.insertIfAvailable(booking) }
            if (bookingId == null) {
                Toast.makeText(this, "Kendaraan sudah memiliki pesanan pada rentang tanggal tersebut. Pilih tanggal lain.", Toast.LENGTH_LONG).show()
                return
            }
            Log.i("Lajur", "Pemesanan tersimpan: $code (id=$bookingId)")
            startActivity(Intent(this, BookingConfirmationActivity::class.java)
                .putExtra(MainActivity.EXTRA_BOOKING_ID, bookingId))
            finish()
        } catch (error: Exception) {
            Log.e("Lajur", "Gagal menyimpan pemesanan", error)
            Toast.makeText(this, "Pesanan belum tersimpan. Coba kembali.", Toast.LENGTH_LONG).show()
        }
    }
}
