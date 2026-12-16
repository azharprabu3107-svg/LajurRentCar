package com.lajur.rental

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VehicleAdapter(
    private val onClick: (Vehicle) -> Unit
) : RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder>() {
    private val items = mutableListOf<Vehicle>()

    fun submitList(vehicles: List<Vehicle>) {
        items.clear()
        items.addAll(vehicles)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehicleViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_vehicle, parent, false)
        return VehicleViewHolder(view)
    }

    override fun onBindViewHolder(holder: VehicleViewHolder, position: Int) = holder.bind(items[position])
    override fun getItemCount() = items.size

    inner class VehicleViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image = view.findViewById<ImageView>(R.id.vehicleImage)
        private val name = view.findViewById<TextView>(R.id.name)
        private val specs = view.findViewById<TextView>(R.id.specs)
        private val price = view.findViewById<TextView>(R.id.price)
        private val type = view.findViewById<TextView>(R.id.vehicleType)

        fun bind(vehicle: Vehicle) {
            image.setImageResource(vehicle.imageRes)
            name.text = vehicle.name
            specs.text = vehicle.specs
            price.text = "${rupiah(vehicle.pricePerDay)}  / hari"
            type.text = if (vehicle.type == Type.MOBIL) "MOBIL" else "MOTOR"
            itemView.setOnClickListener { onClick(vehicle) }
        }
    }
}
