package com.lajur.rental

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class Type { MOBIL, MOTOR }

data class Vehicle(
    val id: Int,
    val name: String,
    val type: Type,
    val plate: String,
    val specs: String,
    val pricePerDay: Long,
    val seats: String,
    val transmission: String,
    val fuel: String,
    val imageRes: Int
)

object Fleet {
    val all = listOf(
        Vehicle(1, "Toyota Avanza", Type.MOBIL, "B 1284 LJR", "7 kursi · Manual · Bensin", 350_000, "7 orang", "Manual", "Bensin", R.drawable.vehicle_car),
        Vehicle(2, "Honda Brio", Type.MOBIL, "B 2041 LJR", "5 kursi · Otomatis · Bensin", 300_000, "5 orang", "Otomatis", "Bensin", R.drawable.vehicle_car),
        Vehicle(3, "Toyota Innova", Type.MOBIL, "B 1977 LJR", "7 kursi · Otomatis · Diesel", 550_000, "7 orang", "Otomatis", "Diesel", R.drawable.vehicle_car),
        Vehicle(4, "Honda Vario 160", Type.MOTOR, "B 3310 LJR", "Matik · 2 helm", 90_000, "2 orang", "Otomatis", "Bensin", R.drawable.vehicle_motorcycle),
        Vehicle(5, "Yamaha NMAX", Type.MOTOR, "B 4725 LJR", "Matik · 2 helm", 130_000, "2 orang", "Otomatis", "Bensin", R.drawable.vehicle_motorcycle)
    )

    fun find(id: Int): Vehicle? = all.firstOrNull { it.id == id }
    fun filter(type: Type?) = all.filter { type == null || it.type == type }
}

data class Booking(
    val id: Long,
    val code: String,
    val renterName: String,
    val phone: String,
    val vehicleId: Int,
    val vehicleName: String,
    val pickupDate: String,
    val returnDate: String,
    val days: Int,
    val dailyPrice: Long,
    val totalPrice: Long,
    val pickupLocation: String,
    val status: String,
    val createdAt: Long
)

// Sewa 7 hari atau lebih mendapat potongan 10%.
fun rentalTotal(pricePerDay: Long, days: Int): Long {
    require(pricePerDay >= 0) { "Harga sewa tidak boleh negatif" }
    require(days > 0) { "Durasi sewa minimal satu hari" }
    val gross = pricePerDay * days
    return if (days >= 7) gross * 90 / 100 else gross
}

fun rentalDays(pickup: LocalDate, returnDate: LocalDate): Int =
    ChronoUnit.DAYS.between(pickup, returnDate).toInt()

fun discountAmount(pricePerDay: Long, days: Int): Long =
    (pricePerDay * days) - rentalTotal(pricePerDay, days)

fun displayDate(isoDate: String): String = runCatching {
    LocalDate.parse(isoDate).format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID")))
}.getOrDefault(isoDate)

fun rupiah(value: Long): String =
    "Rp " + String.format(Locale.forLanguageTag("id-ID"), "%,d", value).replace(',', '.')

fun validateBooking(name: String, phone: String): String? = when {
    name.isBlank() -> "Nama wajib diisi"
    !phone.trim().matches(Regex("08\\d{8,11}")) -> "Gunakan nomor HP Indonesia yang diawali 08 (10–13 angka)"
    else -> null
}

fun validateBooking(
    name: String,
    phone: String,
    pickup: LocalDate,
    returnDate: LocalDate,
    location: String
): String? = when {
    validateBooking(name, phone) != null -> validateBooking(name, phone)
    location.isBlank() -> "Lokasi pengambilan wajib diisi"
    !pickup.isAfter(LocalDate.now().minusDays(1)) -> "Tanggal pengambilan tidak boleh di masa lalu"
    !returnDate.isAfter(pickup) -> "Tanggal pengembalian harus setelah pengambilan"
    else -> null
}
