package com.lajur.rental

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RentalTest {
    @Test fun totalTanpaDiskon() = assertEquals(2_100_000L, rentalTotal(350_000, 6))
    @Test fun diskonTujuhHari() = assertEquals(2_205_000L, rentalTotal(350_000, 7))
    @Test fun nilaiDiskonSepuluhPersen() = assertEquals(245_000L, discountAmount(350_000, 7))
    @Test fun durasiDihitungDariRentangTanggal() {
        assertEquals(3, rentalDays(LocalDate.parse("2026-12-20"), LocalDate.parse("2026-12-23")))
    }
    @Test fun filterSemuaMenampilkanMobilDanMotor() {
        val vehicles = Fleet.filter(null)
        assertEquals(5, vehicles.size)
        assertTrue(vehicles.any { it.type == Type.MOBIL })
        assertTrue(vehicles.any { it.type == Type.MOTOR })
    }

    @Test fun filterMotorHanyaMenghasilkanMotor() {
        assertTrue(Fleet.filter(Type.MOTOR).isNotEmpty())
        assertTrue(Fleet.filter(Type.MOTOR).all { it.type == Type.MOTOR })
    }
    @Test fun validasiNamaDanTelepon() {
        assertNotNull(validateBooking("", "081234567890"))
        assertNotNull(validateBooking("Budi", "12345"))
        assertNull(validateBooking("Budi", "081234567890"))
    }
    @Test fun pengembalianHarusSetelahPengambilan() {
        val pickup = LocalDate.now().plusDays(1)
        assertNotNull(validateBooking("Budi", "081234567890", pickup, pickup, "Stasiun Serang"))
    }
    @Test fun lokasiWajibDiisi() {
        assertNotNull(validateBooking("Budi", "081234567890", LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), ""))
    }
}
