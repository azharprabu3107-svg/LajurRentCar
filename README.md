# Lajur — Aplikasi Sewa Kendaraan

Lajur adalah aplikasi Android studi kasus **E-Business** untuk pencarian kendaraan dan simulasi penyewaan mobil maupun motor.

## Arah desain

Antarmuka mempertahankan identitas Lajur: charcoal, putih hangat, dan aksen kuning. Desain menggunakan hierarki tipografi, ruang kosong yang konsisten, komponen sederhana, serta ilustrasi kendaraan vector lokal. Tidak ada aset stok eksternal atau elemen dekoratif yang tidak memiliki fungsi.

## Fitur

- Katalog mobil dan motor dengan pencarian serta filter kategori.
- Halaman detail kendaraan dan informasi spesifikasi.
- Form pemesanan dengan DatePicker untuk tanggal pengambilan dan pengembalian.
- Perhitungan durasi, subtotal, diskon 10% untuk sewa minimal 7 hari, dan total. Durasi dibatasi maksimal 30 hari per pesanan.
- Validasi nama, nomor telepon, lokasi, dan rentang tanggal.
- Penyimpanan transaksi lokal menggunakan SQLiteOpenHelper dengan pemeriksaan bentrok tanggal untuk kendaraan yang sama.
- Kode pemesanan, ringkasan konfirmasi, dan riwayat transaksi.
- Pembatalan pesanan ketika status masih menunggu konfirmasi.
- Implicit Intent untuk membuka lokasi pada aplikasi peta dan membagikan detail pesanan.
- Bottom navigation untuk Beranda, Pesanan, dan Tentang.

## Batasan versi akademik

Aplikasi menggunakan data kendaraan contoh dan database lokal pada perangkat. Aplikasi belum memiliki backend, akun pengguna sungguhan, dashboard admin, pemeriksaan ketersediaan lintas perangkat, atau payment gateway. Status transaksi merupakan simulasi untuk demonstrasi.

## Struktur penting

- `MainActivity.kt` — katalog, pencarian, filter, dan navigasi.
- `DetailActivity.kt` — detail kendaraan dan berbagi kendaraan.
- `BookingActivity.kt` — tanggal sewa, validasi, kalkulasi, dan penyimpanan transaksi.
- `BookingDatabase.kt` — database SQLite lokal.
- `BookingConfirmationActivity.kt` — ringkasan pemesanan.
- `BookingHistoryActivity.kt` — daftar transaksi dan pembatalan.
- `ProfileActivity.kt` — informasi aplikasi.
- `Rental.kt` — model, data contoh, dan fungsi perhitungan.
- `RentalTest.kt` — unit test kalkulasi dan validasi.
- `RentalUiTest.kt` — Espresso test katalog, filter, dan pencarian.

## Pengujian

- Unit test: jalankan task `test` atau `testDebugUnitTest`.
- UI test: jalankan task `connectedAndroidTest` pada emulator/perangkat. Skenario mencakup filter, pencarian, navigasi detail, dan validasi formulir.
- Instrumented database test: `BookingDatabaseTest` memeriksa insert, bentrok tanggal, dan pembatalan.
- Gunakan Logcat dengan tag `Lajur` untuk melihat aktivitas filter, keberhasilan insert transaksi, dan error penyimpanan.
