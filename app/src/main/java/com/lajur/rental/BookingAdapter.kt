package com.lajur.rental

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BookingAdapter(
    private val onOpen: (Booking) -> Unit,
    private val onCancel: (Booking) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {
    private val items = mutableListOf<Booking>()

    fun submitList(bookings: List<Booking>) {
        items.clear()
        items.addAll(bookings)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) = holder.bind(items[position])
    override fun getItemCount() = items.size

    inner class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val code = view.findViewById<TextView>(R.id.bookingCode)
        private val vehicle = view.findViewById<TextView>(R.id.bookingVehicle)
        private val dates = view.findViewById<TextView>(R.id.bookingDates)
        private val total = view.findViewById<TextView>(R.id.bookingTotal)
        private val status = view.findViewById<TextView>(R.id.bookingStatus)
        private val cancel = view.findViewById<Button>(R.id.cancelBooking)

        fun bind(booking: Booking) {
            code.text = booking.code
            vehicle.text = booking.vehicleName
            dates.text = "${displayDate(booking.pickupDate)} — ${displayDate(booking.returnDate)} · ${booking.days} hari"
            total.text = rupiah(booking.totalPrice)
            status.text = booking.status.uppercase()
            cancel.visibility = if (booking.status == BookingDatabase.STATUS_PENDING) View.VISIBLE else View.GONE
            itemView.setOnClickListener { onOpen(booking) }
            cancel.setOnClickListener { onCancel(booking) }
        }
    }
}
