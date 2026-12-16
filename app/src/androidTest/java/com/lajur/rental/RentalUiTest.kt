package com.lajur.rental

import androidx.test.core.app.ActivityScenario
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.hasErrorText
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RentalUiTest {
    @Test fun menuSemuaMemuatMobilDanMotor() {
        ActivityScenario.launch(MainActivity::class.java).use {
            // Pilih kategori Motor terlebih dahulu, lalu kembalikan ke Semua.
            onView(withId(R.id.motor)).perform(click())
            onView(withId(R.id.vehicleList)).check { view, _ ->
                assertEquals(2, (view as RecyclerView).adapter?.itemCount)
            }

            onView(withId(R.id.all)).perform(click())
            onView(withId(R.id.vehicleList)).check { view, _ ->
                assertEquals(5, (view as RecyclerView).adapter?.itemCount)
            }
            onView(withId(R.id.vehicleCount)).check(matches(withText("5 kendaraan pilihan")))
        }
    }

    @Test fun filterMotorMenyembunyikanMobil() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.motor)).perform(click())
            onView(withText("Toyota Avanza")).check(doesNotExist())
            onView(withText("Honda Vario 160")).check(matches(isDisplayed()))
        }
    }

    @Test fun pencarianMenampilkanKendaraanYangSesuai() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.searchInput)).perform(typeText("Brio"))
            onView(withText("Honda Brio")).check(matches(isDisplayed()))
            onView(withText("Toyota Avanza")).check(doesNotExist())
        }
    }

    @Test fun detailDapatDibukaDariKatalog() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withText("Toyota Avanza")).perform(click())
            onView(withId(R.id.book)).check(matches(isDisplayed()))
        }
    }

    @Test fun formBookingMemvalidasiNamaKosong() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withText("Toyota Avanza")).perform(click())
            onView(withId(R.id.book)).perform(click())
            onView(withId(R.id.confirm)).perform(click())
            onView(withId(R.id.inputName)).check(matches(hasErrorText("Nama wajib diisi")))
        }
    }
}
