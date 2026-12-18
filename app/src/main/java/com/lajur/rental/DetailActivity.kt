package com.lajur.rental

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val vehicleId = intent.getIntExtra(MainActivity.EXTRA_VEHICLE_ID, -1)
        val vehicle = Fleet.find(vehicleId) ?: run { finish(); return }

        findViewById<ImageView>(R.id.detailImage).setImageResource(vehicle.imageRes)
        findViewById<TextView>(R.id.detailType).text = if (vehicle.type == Type.MOBIL) "MOBIL" else "MOTOR"
        findViewById<TextView>(R.id.name).text = vehicle.name
        findViewById<TextView>(R.id.plate).text = vehicle.plate
        findViewById<TextView>(R.id.specs).text = vehicle.specs
        findViewById<TextView>(R.id.detailPrice).text = rupiah(vehicle.pricePerDay)
        findViewById<TextView>(R.id.seatValue).text = vehicle.seats
        findViewById<TextView>(R.id.transmissionValue).text = vehicle.transmission
        findViewById<TextView>(R.id.fuelValue).text = vehicle.fuel

        findViewById<MaterialButton>(R.id.book).setOnClickListener {
            startActivity(Intent(this, BookingActivity::class.java)
                .putExtra(MainActivity.EXTRA_VEHICLE_ID, vehicle.id))
        }
        findViewById<MaterialButton>(R.id.share).setOnClickListener {
            val text = "${vehicle.name} tersedia di Lajur dengan harga ${rupiah(vehicle.pricePerDay)} per hari."
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text), "Bagikan kendaraan"))
        }
    }
}
