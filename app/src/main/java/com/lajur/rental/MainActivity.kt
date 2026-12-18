package com.lajur.rental

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {
    private lateinit var adapter: VehicleAdapter
    private var selectedType: Type? = null
    private var query: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        adapter = VehicleAdapter { vehicle ->
            startActivity(Intent(this, DetailActivity::class.java).putExtra(EXTRA_VEHICLE_ID, vehicle.id))
        }
        findViewById<RecyclerView>(R.id.vehicleList).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            setHasFixedSize(false)
            isNestedScrollingEnabled = false
        }

        findViewById<MaterialButtonToggleGroup>(R.id.filter).addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedType = when (checkedId) {
                    R.id.all -> null
                    R.id.car -> Type.MOBIL
                    R.id.motor -> Type.MOTOR
                    else -> selectedType
                }
                renderVehicles()
            }
        }

        findViewById<TextInputEditText>(R.id.searchInput).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                renderVehicles()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        findViewById<BottomNavigationView>(R.id.bottomNavigation).setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_orders -> { startActivity(Intent(this, BookingHistoryActivity::class.java)); true }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
        findViewById<TextView>(R.id.vehicleCount).text = "${Fleet.all.size} kendaraan pilihan"
        renderVehicles()
    }

    private fun renderVehicles() {
        val filtered = Fleet.filter(selectedType).filter { it.name.contains(query.trim(), ignoreCase = true) }
        adapter.submitList(filtered)
        findViewById<TextView>(R.id.emptyState).visibility = if (filtered.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        findViewById<TextView>(R.id.vehicleCount).text = when {
            filtered.isEmpty() -> "Tidak ada kendaraan ditemukan"
            query.isNotBlank() -> "${filtered.size} hasil pencarian"
            else -> "${filtered.size} kendaraan pilihan"
        }
        Log.d("Lajur", "Daftar kendaraan diperbarui: ${filtered.size} item")
    }

    companion object {
        const val EXTRA_VEHICLE_ID = "vehicle_id"
        const val EXTRA_BOOKING_ID = "booking_id"
    }
}
