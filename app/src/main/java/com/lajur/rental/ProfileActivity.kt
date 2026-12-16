package com.lajur.rental

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        findViewById<BottomNavigationView>(R.id.bottomNavigation).apply {
            selectedItemId = R.id.nav_profile
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> { startActivity(Intent(this@ProfileActivity, MainActivity::class.java)); true }
                    R.id.nav_orders -> { startActivity(Intent(this@ProfileActivity, BookingHistoryActivity::class.java)); true }
                    R.id.nav_profile -> true
                    else -> false
                }
            }
        }
        findViewById<MaterialButton>(R.id.shareApp).setOnClickListener {
            val share = Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, "Lajur — aplikasi penyewaan kendaraan untuk membantu merencanakan perjalanan.")
            startActivity(Intent.createChooser(share, "Bagikan Lajur"))
        }
    }
}
